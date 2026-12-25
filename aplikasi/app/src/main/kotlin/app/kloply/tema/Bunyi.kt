package app.kloply.tema

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.os.Process
import android.os.SystemClock
import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.Stable
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

private enum class Gelombang { SINUS, SEGITIGA, DESIS }

/** Satu nada: frekuensi bergerak dari [f0] ke [f1]; naik, tahan, lalu turun sampai [lama]. Waktu dalam detik. */
private data class Nada(
    val jenis: Gelombang, val f0: Double, val f1: Double, val mulai: Double,
    val naik: Double, val tahan: Double, val lama: Double, val keras: Double,
)

/**
 * Bunyi aksi. Dibuat dengan kode, tanpa berkas orang lain. Resep dan alasannya di desain/03_gerak_aksi_dan_suara.md;
 * semua angkanya [D]. [sering]: boleh berbunyi beruntun, karena menandai langkah, bukan hasil.
 */
enum class Bunyi(val getar: HapticFeedbackType? = null, val sering: Boolean = false) {
    HAPUS(HapticFeedbackType.Confirm),
    URUNGKAN(HapticFeedbackType.SegmentTick),
    TAMBAH(HapticFeedbackType.Confirm),
    SIMPAN(HapticFeedbackType.Confirm),
    KIRIM(HapticFeedbackType.Confirm),
    SETUJUI(HapticFeedbackType.Confirm),
    SALAH(HapticFeedbackType.Reject),
    /** Satu angka kode masuk terisi; nadanya naik di setiap kotak. */
    ANGKA(sering = true),
    ANGKA_HAPUS(sering = true),
    NYALA(HapticFeedbackType.ToggleOn, sering = true),
    MATI(HapticFeedbackType.ToggleOff, sering = true),
    /** Satu baris roda jam lewat. */
    RODA(HapticFeedbackType.SegmentTick, sering = true),
    ;

    private fun nada(): List<Nada> = when (this) {
        HAPUS -> listOf(Nada(Gelombang.DESIS, 1000.0, 420.0, 0.0, .08, .03, .28, .26)) // "usapan pelan", pilihan pemilik
        URUNGKAN -> listOf(Nada(Gelombang.DESIS, 500.0, 1100.0, 0.0, .06, .02, .20, .17))
        KIRIM -> listOf(Nada(Gelombang.DESIS, 450.0, 1300.0, 0.0, .10, .04, .30, .18))
        TAMBAH -> listOf(Nada(Gelombang.SINUS, 620.0, 930.0, 0.0, .006, .03, .13, .10))
        SIMPAN -> listOf(Nada(Gelombang.SINUS, 880.0, 880.0, 0.0, .008, .03, .18, .10))
        SETUJUI -> listOf(
            Nada(Gelombang.SINUS, 660.0, 660.0, 0.0, .008, .04, .13, .11),
            Nada(Gelombang.SINUS, 990.0, 990.0, .10, .008, .05, .22, .11),
        )
        SALAH -> listOf(
            Nada(Gelombang.SEGITIGA, 740.0, 740.0, 0.0, .01, .04, .12, .09),
            Nada(Gelombang.SEGITIGA, 622.0, 622.0, .11, .01, .05, .16, .09),
        )
        ANGKA -> listOf(
            Nada(Gelombang.SINUS, 523.0, 523.0, 0.0, .003, .008, .09, .09),
            Nada(Gelombang.SINUS, 1046.0, 1046.0, 0.0, .002, .004, .04, .03),
        )
        ANGKA_HAPUS -> listOf(Nada(Gelombang.SINUS, 440.0, 349.0, 0.0, .003, .008, .08, .08))
        NYALA -> listOf(Nada(Gelombang.SINUS, 494.0, 659.0, 0.0, .004, .012, .08, .08))
        MATI -> listOf(Nada(Gelombang.SINUS, 587.0, 440.0, 0.0, .004, .012, .08, .07))
        // "ketuk lembut", pilihan pemilik. Nada kedua ditambahkan karena yang pertama terlalu rendah untuk pengeras suara HP.
        RODA -> listOf(
            Nada(Gelombang.SINUS, 320.0, 220.0, 0.0, .002, .004, .035, .10),
            Nada(Gelombang.SINUS, 960.0, 660.0, 0.0, .002, .004, .035, .10),
        )
    }

    /** Berganti bila resepnya berganti. */
    internal val sidik: String get() = "$ordinal-${Integer.toHexString("${nada()} $sasaran $PUNCAK".hashCode())}"

    /** Kerasnya di rentang yang sanggup dikeluarkan pengeras suara HP, dalam dBFS. Langkah yang sering lebih pelan dari hasil aksi [D]. */
    internal val sasaran: Double get() = if (sering) -14.0 else -10.0

    /** Gelombangnya sebagai contoh 16-bit mono. */
    internal fun rakit(laju: Int = LAJU): ShortArray {
        val nada = nada()
        val hasil = DoubleArray(((nada.maxOf { it.mulai + it.lama } + EKOR) * laju).roundToInt())
        val acak = Random(7)
        nada.forEach { n ->
            var fase = 0.0
            val rendah = Saringan(false, laju)
            val tinggi = Saringan(true, laju).apply { atur(180.0, 1.0) }
            val awal = (n.mulai * laju).roundToInt()
            for (i in 0 until minOf(((n.lama + EKOR) * laju).roundToInt(), hasil.size - awal)) {
                val t = i.toDouble() / laju
                val f = n.f0 * (n.f1 / n.f0).pow((t / n.lama).coerceAtMost(1.0))
                val isi = if (n.jenis == Gelombang.DESIS) {
                    if (i % 32 == 0) rendah.atur(f, 0.3)
                    tinggi.saring(rendah.saring(acak.nextDouble(-1.0, 1.0)))
                } else {
                    fase += 2 * PI * f / laju
                    if (n.jenis == Gelombang.SINUS) sin(fase) else 2 / PI * asin(sin(fase))
                }
                hasil[awal + i] += isi * kuat(n, t)
            }
        }
        return samakanKeras(hasil, laju)
    }

    /**
     * Dikeraskan sampai [sasaran], supaya semua bunyi terdengar sama jelas. Desis punya puncak tinggi tetapi rata-ratanya pelan, jadi
     * puncaknya dilengkungkan, bukan dipotong.
     */
    private fun samakanKeras(isi: DoubleArray, laju: Int): ShortArray {
        val puncak = isi.maxOf { abs(it) }
        fun dorong(d: Double) = DoubleArray(isi.size) { PUNCAK * tanh(isi[it] / puncak * d) }
        var pelan = .05
        var keras = 6.0
        repeat(12) {
            val d = (pelan + keras) / 2
            if (kerasDiHp(dorong(d), laju) < sasaran) pelan = d else keras = d
        }
        return dorong(keras).let { x -> ShortArray(x.size) { (x[it] * Short.MAX_VALUE).roundToInt().toShort() } }
    }

    private fun kuat(n: Nada, t: Double): Double {
        val turun = n.naik + n.tahan
        return when {
            t < n.naik -> n.keras * t / n.naik
            t < turun -> n.keras
            t < n.lama -> n.keras * 0.01.pow((t - turun) / (n.lama - turun))
            else -> n.keras * 0.01 * (1 - (t - n.lama) / EKOR).coerceAtLeast(0.0)
        }
    }

    internal companion object {
        const val LAJU = 48_000
        private const val EKOR = .01

        /** Disisakan sedikit ruang supaya tidak pecah. */
        private const val PUNCAK = .89
    }
}

/** Bagian 30 ms yang paling keras setelah nada di bawah 700 Hz dikurangi, meniru pengeras suara HP yang kecil [D]; dalam dBFS. */
internal fun kerasDiHp(isi: DoubleArray, laju: Int): Double {
    val s = Saringan(true, laju).apply { atur(700.0, -3.01) }
    val kuadrat = DoubleArray(isi.size) { s.saring(isi[it]).let { y -> y * y } }
    val lebar = (.03 * laju).roundToInt()
    var jumlah = 0.0
    var terbesar = 0.0
    kuadrat.forEachIndexed { i, x ->
        jumlah += x - if (i >= lebar) kuadrat[i - lebar] else 0.0
        terbesar = maxOf(terbesar, jumlah)
    }
    return 10 * log10(terbesar / lebar + 1e-12)
}

/** Penyaring dua kutub dengan rumus yang sama seperti BiquadFilterNode di peramban (W3C Web Audio API §1.13.6). */
private class Saringan(private val tinggi: Boolean, private val laju: Int) {
    private var b0 = 0.0; private var b1 = 0.0; private var b2 = 0.0; private var a1 = 0.0; private var a2 = 0.0
    private var x1 = 0.0; private var x2 = 0.0; private var y1 = 0.0; private var y2 = 0.0

    fun atur(f: Double, qDb: Double) {
        val w = 2 * PI * f / laju
        val alfa = sin(w) / (2 * 10.0.pow(qDb / 20))
        val a0 = 1 + alfa
        b1 = (if (tinggi) -(1 + cos(w)) else 1 - cos(w)) / a0
        b0 = (if (tinggi) -b1 else b1) / 2
        b2 = b0
        a1 = -2 * cos(w) / a0
        a2 = (1 - alfa) / a0
    }

    fun saring(x: Double): Double {
        val y = b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1; x1 = x; y2 = y1; y1 = y
        return y
    }
}

/** Bunyi yang sama paling banyak dua kali berturut-turut dalam 10 detik; langkah yang [Bunyi.sering] berjarak 25 ms [D]. */
internal class BatasUlang {
    private var akhir: Bunyi? = null
    private var kali = 0
    private var saat = 0L

    fun boleh(b: Bunyi, kini: Long): Boolean {
        val sama = b == akhir
        if (b.sering) {
            if (sama && kini - saat < 25) return false
        } else if (sama && kini - saat < 10_000) {
            if (kali >= 2) return false
            kali++
        } else {
            kali = 1
        }
        akhir = b
        saat = kini
        return true
    }
}

/**
 * Memutar [Bunyi] di jalur media, yang volumenya diatur tombol volume HP. Jalur sistem dibatasi lebih pelan oleh Android dan tidak ikut
 * naik dengan tombol itu (laporan pemilik, 26 Des 2026). Jalur media tidak ikut diam saat HP senyap, jadi diperiksa sendiri.
 */
class PemutarBunyi(konteks: Context, private val aktif: () -> Boolean) {
    private val utas = Executors.newSingleThreadExecutor()
    private val suara = konteks.getSystemService(AudioManager::class.java)
    private val bantuan = konteks.getSystemService(AccessibilityManager::class.java)
    private val nomor = ConcurrentHashMap<Bunyi, Int>()
    private val batas = BatasUlang()
    private val kolam = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build(),
    ).build()

    init {
        val folder = File(konteks.cacheDir, "bunyi")
        utas.execute {
            // Layar pertama didahulukan: bunyinya disiapkan dengan sisa tenaga prosesor.
            Process.setThreadPriority(Process.THREAD_PRIORITY_BACKGROUND)
            // Tanpa bunyi, aplikasinya tetap berjalan; hasil aksinya selalu tertulis juga.
            runCatching {
                folder.mkdirs()
                val berkas = Bunyi.entries.associateWith { File(folder, "${it.sidik}.wav") }
                folder.listFiles()?.filter { it !in berkas.values }?.forEach { it.delete() }
                berkas.forEach { (b, f) ->
                    // Dirakit sekali; setelah itu tinggal dibaca. Ditulis lewat berkas lain supaya yang setengah jadi tidak terpakai.
                    if (!f.exists()) File(folder, "baru").apply { writeBytes(wav(b.rakit())) }.renameTo(f)
                    nomor[b] = kolam.load(f.path, 1)
                }
            }
            Process.setThreadPriority(Process.THREAD_PRIORITY_DEFAULT)
        }
    }

    /** [langkah] menaikkan nadanya, dalam setengah nada. */
    fun putar(b: Bunyi, langkah: Int = 0) {
        if (!aktif() || !batas.boleh(b, SystemClock.uptimeMillis())) return
        utas.execute {
            // Pembaca layar sedang bicara: jangan ditimpa.
            if (suara.ringerMode != AudioManager.RINGER_MODE_NORMAL || musikBerjalan(suara) || bantuan.isTouchExplorationEnabled) return@execute
            nomor[b]?.let { kolam.play(it, 1f, 1f, 1, 0, 2f.pow(langkah / 12f)) }
        }
    }

    fun lepas() {
        utas.execute { kolam.release() }
        utas.shutdown()
    }
}

/** Musik dari HP ini mungkin sedang terdengar di pengeras suara kafe, dan bunyi Kloply akan ikut keluar di sana. */
internal fun musikBerjalan(suara: AudioManager) =
    suara.activePlaybackConfigurations.any { it.audioAttributes.usage == AudioAttributes.USAGE_MEDIA }

internal fun wav(isi: ShortArray, laju: Int = Bunyi.LAJU): ByteArray {
    val panjang = isi.size * 2
    return ByteBuffer.allocate(44 + panjang).order(ByteOrder.LITTLE_ENDIAN).apply {
        put("RIFF".toByteArray()).putInt(36 + panjang).put("WAVEfmt ".toByteArray()).putInt(16)
        putShort(1).putShort(1).putInt(laju).putInt(laju * 2).putShort(2).putShort(16)
        put("data".toByteArray()).putInt(panjang)
        isi.forEach(::putShort)
    }.array()
}

/** Bunyi dan getar satu aksi, selalu bersamaan. Didapat dari [Kloply.umpan]. */
@Stable
class Umpan(private val putar: (Bunyi, Int) -> Unit, private val getar: HapticFeedback?) {
    operator fun invoke(b: Bunyi, langkah: Int = 0) {
        putar(b, langkah)
        b.getar?.let { getar?.performHapticFeedback(it) }
    }
}
