package app.kloply.layar

import android.app.Activity
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalResources
import app.kloply.HasilBeli
import app.kloply.Langganan
import app.kloply.Pantauan
import app.kloply.Penawaran
import app.kloply.R
import app.kloply.Usaha
import app.kloply.mesin.Paket
import app.kloply.mesin.tanggalTahun
import app.kloply.tema.Bunyi
import app.kloply.tema.Kloply
import app.kloply.tema.LembarUntuk
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Yang diketuk saat paywall muncul. Paywall hanya muncul karena ketukan, tidak pernah sendiri. */
enum class Pemicu(@param:StringRes val judul: Int, @param:StringRes val keterangan: Int, @param:StringRes val isi: Int?) {
    LINK(R.string.paywall_link, R.string.paywall_link_ket, R.string.paywall_link_isi),
    RAPOR(R.string.paywall_rapor, R.string.paywall_rapor_ket, R.string.paywall_rapor_isi),
    BAHAN(R.string.paywall_bahan, R.string.paywall_bahan_ket, R.string.paywall_bahan_isi),
    FOTO(R.string.paywall_foto, R.string.paywall_foto_ket, R.string.paywall_foto_isi),
    UMUM(R.string.paywall_umum, R.string.paywall_umum_ket, null),
}

enum class LembarPaket { LANGGANAN, BAHAN }

enum class ProsesPaket { BELI, PULIHKAN }

/** Jeda supaya lembar yang lama selesai turun sebelum yang baru naik [D]. */
private const val JEDA_LEMBAR = 300L

/** Pintu ke semua yang berhubungan dengan paket, dan keadaan lembarnya. */
class AksesPaket(
    val langganan: Langganan,
    val pantauan: Pantauan,
    private val usaha: Usaha,
    private val lingkup: CoroutineScope,
    terbuka: MutableState<Pemicu?>,
    lembarnya: MutableState<LembarPaket?>,
) {
    var paywall by terbuka
        private set
    var lembar by lembarnya
    var proses by mutableStateOf<ProsesPaket?>(null)
        private set
    var gangguan by mutableStateOf<Int?>(null)
    private var lanjut: (() -> Unit)? = null

    /** Halaman "Pilih paket"; diisi oleh alur utama. */
    var keHalaman: () -> Unit = {}

    /** Ada catatan yang tidak tampil karena lebih lama daripada riwayat paketnya. */
    val adaLama: Boolean get() = langganan.sejak?.let { s ->
        usaha.riwayat.isi.any { it.sampai < s } || usaha.jual.isi.any { it.rentang.sampai < s } ||
            usaha.buku.isi.any { it.saat.atZone(langganan.zona).toLocalDate() < s }
    } == true

    fun buka(p: Pemicu, sesudah: (() -> Unit)? = null) {
        lanjut = sesudah
        gangguan = null
        paywall = p
    }

    fun tutup(teruskan: Boolean = false) {
        paywall = null
        val aksi = lanjut
        lanjut = null
        // Setelah paketnya terbuka, langsung ke yang tadi diketuk.
        if (teruskan && aksi != null) lingkup.launch { delay(JEDA_LEMBAR); aksi() }
    }

    fun boleh(p: Pemicu): Boolean = when (p) {
        Pemicu.LINK -> langganan.hak.bolehLink
        Pemicu.RAPOR -> langganan.hak.bolehRapor
        Pemicu.BAHAN -> !pantauan.penuh
        Pemicu.FOTO -> langganan.hak.bolehFoto
        Pemicu.UMUM -> false
    }

    fun beli(layar: Activity?, p: Penawaran, onJadi: (HasilBeli) -> Unit) = kerjakan(ProsesPaket.BELI) {
        val h = if (layar == null) HasilBeli.GAGAL else langganan.beli(layar, p)
        gangguan = when (h) {
            HasilBeli.SUDAH_PUNYA -> R.string.beli_punya
            HasilBeli.SAMBUNGAN -> R.string.beli_sambungan
            HasilBeli.TIDAK_ADA -> R.string.beli_tidak_ada
            HasilBeli.GAGAL -> R.string.beli_gagal
            else -> null
        }
        onJadi(h)
    }

    /** [onJadi] menerima paket yang ditemukan, atau null bila tidak ada. */
    fun pulihkan(onJadi: (Paket) -> Unit) = kerjakan(ProsesPaket.PULIHKAN) {
        val sampai = langganan.selaraskan(pindah = true)
        val paket = langganan.berbayar?.takeIf { it.berlaku(langganan.kini) }?.paket
        gangguan = if (paket != null) null else if (sampai) R.string.pulih_kosong else R.string.beli_sambungan
        if (paket != null) onJadi(paket)
    }

    fun ambilHarga() {
        lingkup.launch { langganan.ambilHarga() }
    }

    private fun kerjakan(p: ProsesPaket, kerja: suspend () -> Unit) {
        if (proses != null) return
        proses = p
        gangguan = null
        lingkup.launch {
            try {
                kerja()
            } finally {
                proses = null
            }
        }
    }
}

/** Null selama langganan belum dinyalakan di rakitannya: tidak ada batas, dan tidak ada yang ditampilkan. */
val LokalPaket = staticCompositionLocalOf<AksesPaket?> { null }

/** Menjalankan [aksi] bila paketnya mengizinkan. Bila tidak, paywall-nya dibuka dan [aksi] menyusul setelah paketnya terbuka. */
fun AksesPaket?.jaga(p: Pemicu, aksi: () -> Unit) = if (this == null || boleh(p)) aksi() else buka(p, aksi)

@Composable
fun DenganPaket(usaha: Usaha, isi: @Composable () -> Unit) {
    val pantauan = usaha.pantauan ?: return isi()
    val terbuka = rememberSaveable { mutableStateOf<Pemicu?>(null) }
    val lembar = rememberSaveable { mutableStateOf<LembarPaket?>(null) }
    val lingkup = rememberCoroutineScope()
    val akses = remember(usaha) { AksesPaket(pantauan.langganan, pantauan, usaha, lingkup, terbuka, lembar) }
    LaunchedEffect(pantauan) { snapshotFlow { pantauan.dipantau }.collect { pantauan.tetapkan() } }
    CompositionLocalProvider(LokalPaket provides akses, isi)
}

/** Semua lembar paket, di atas layar mana pun yang sedang dibuka. */
@Composable
fun LembarLembarPaket(akses: AksesPaket, kabari: (String, (() -> Unit)?) -> Unit, onHalaman: () -> Unit) {
    val teks = LocalResources.current
    val umpan = Kloply.umpan
    SideEffect { akses.keHalaman = onHalaman }

    LembarUntuk(akses.paywall) { p ->
        LembarPaywall(
            p, akses, onTutup = { akses.tutup() },
            onCoba = {
                if (akses.paywall == p) {
                    val sampai = akses.langganan.mulaiCoba()
                    akses.tutup(teruskan = sampai != null)
                    if (sampai != null) {
                        umpan(Bunyi.SETUJUI)
                        kabari(teks.getString(R.string.coba_mulai, tanggalTahun(sampai)), null)
                    }
                }
            },
            onJadi = { isi, terbuka -> akses.tutup(teruskan = terbuka); if (terbuka) umpan(Bunyi.SETUJUI); kabari(isi, null) },
        )
    }
    LembarUntuk(akses.lembar) { l ->
        when (l) {
            LembarPaket.LANGGANAN -> LembarLangganan(akses, onTutup = { akses.lembar = null }) { isi ->
                akses.lembar = null
                umpan(Bunyi.SETUJUI)
                kabari(isi, null)
            }
            LembarPaket.BAHAN -> LembarPantau(akses, onTutup = { akses.lembar = null }) { lama, jumlah ->
                akses.lembar = null
                umpan(Bunyi.SIMPAN)
                kabari(teks.getString(R.string.pantau_jadi, jumlah)) { akses.langganan.pilih(lama) }
            }
        }
    }
}
