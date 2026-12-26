package app.kloply.layar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kloply.DuaSisi
import app.kloply.DugaPindah
import app.kloply.PilihanCepat
import app.kloply.R
import app.kloply.Usaha
import app.kloply.batalkanPindah
import app.kloply.bolehHapus
import app.kloply.bolehKirim
import app.kloply.bolehTerima
import app.kloply.catatPindah
import app.kloply.hapusPindah
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.duaDesimal
import app.kloply.mesin.jumlah
import app.kloply.mesin.uang
import app.kloply.mesin.waktu
import app.kloply.stokTerakhir
import app.kloply.tema.BarisSakelar
import app.kloply.tema.Bunyi
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.LembarUntuk
import app.kloply.tema.PengaturJumlah
import app.kloply.tema.PilihanCari
import app.kloply.tema.PilihanTunggal
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.kaca
import app.kloply.terimaPindah
import app.kloply.ubahPindah
import java.time.Instant
import java.time.LocalDate
import kotlin.math.roundToLong

/** Isian pindah bahan. Tetap ada saat lembarnya tertutup sebelum disimpan (butir 86) atau HP diputar. */
class IsianPindah(val ubahId: String?, dari: String, ke: String?, /** Dari petunjuk di Semua cabang: saat di dalam kedua laporannya. */ val saat: Instant? = null) {
    var dari by mutableStateOf(dari)
        private set
    var ke by mutableStateOf(ke)
        private set
    var pilihan by mutableStateOf<PilihanCepat?>(null)
    var jumlah by mutableStateOf("1")
    var sampai by mutableStateOf(saat != null)
        private set
    private var sampaiDipilih = false

    /** Null: hari ini, atau tanggal aslinya. */
    var tanggal by mutableStateOf<LocalDate?>(null)
    val nilai get() = bacaAngka(jumlah)?.takeIf { it > 0 }
    val kurang: Int?
        get() = when {
            ke == null -> R.string.pindah_kurang_tujuan
            pilihan == null -> R.string.kurang_bahan
            nilai == null -> R.string.kurang_jumlah
            else -> null
        }
    private val awal = isi()
    var asli: String = awal

    fun isi() = listOf(this.dari, this.ke, pilihan?.nama, jumlah, sampai, tanggal).joinToString("|")
    val berubah get() = isi() != asli

    /** Cabang yang sama tidak bisa menjadi asal sekaligus tujuan. [semua]: cabang yang buka; [aktif]: yang sedang dibuka. */
    fun pilihDari(id: String, semua: List<String>, aktif: String) {
        if (ke == id) ke = dari
        dari = id
        lengkapi(semua, aktif)
    }

    fun pilihKe(id: String, semua: List<String>, aktif: String) {
        if (dari == id) dari = ke ?: semua.first { it != id }
        ke = id
        lengkapi(semua, aktif)
    }

    fun pilihSampai(ya: Boolean) {
        sampai = ya
        sampaiDipilih = true
    }

    /** Dicatat dari cabang tujuan berarti bahannya sudah di depan mata [D]. */
    private fun lengkapi(semua: List<String>, aktif: String) {
        if (semua.size == 2) ke = semua.first { it != dari }
        if (!sampaiDipilih && saat == null) sampai = ke == aktif
    }

    companion object {
        fun baru(u: Usaha): IsianPindah {
            val lain = u.cabangBuka.map { it.id }.filter { it != u.cabang }
            return IsianPindah(null, u.cabang, lain.singleOrNull())
        }

        fun dari(d: DuaSisi) = IsianPindah(d.id, d.dari, d.ke).apply {
            pilihan = PilihanCepat(d.nama, d.satuan, null)
            jumlah = angka(d.jumlah)
            asli = isi()
        }

        /** Yang lebih di satu cabang dan kurang di cabang lain. Jumlahnya yang paling kecil dari keduanya; masih bisa diubah. */
        fun dari(d: DugaPindah, harga: Double?) = IsianPindah(null, d.dari.id, d.ke.id, d.saat).apply {
            pilihan = PilihanCepat(d.bahan.nama, d.bahan.kemasan, harga)
            jumlah = angka(duaDesimal(minOf(d.lebih, d.kurang) / d.bahan.isi))
            asli = isi()
        }

        val Penyimpan = listSaver<IsianPindah?, String?>(
            save = { i ->
                if (i == null) emptyList() else listOf(
                    i.ubahId, i.dari, i.ke, i.saat?.toEpochMilli()?.toString(), i.pilihan?.nama, i.pilihan?.satuan, i.pilihan?.harga?.toString(), i.jumlah,
                    i.sampai.toString(), i.sampaiDipilih.toString(), i.tanggal?.toString(), i.asli,
                )
            },
            restore = { l ->
                if (l.isEmpty()) null else IsianPindah(l[0], l[1]!!, l[2], l[3]?.toLong()?.let(Instant::ofEpochMilli)).apply {
                    pilihan = l[4]?.let { PilihanCepat(it, l[5].orEmpty(), l[6]?.toDouble()) }
                    jumlah = l[7].orEmpty()
                    sampai = l[8].toBoolean()
                    sampaiDipilih = l[9].toBoolean()
                    tanggal = l[10]?.let(LocalDate::parse)
                    asli = l[11].orEmpty()
                }
            },
        )
    }
}

/** Isian "Sudah sampai di …?" untuk satu pemindahan. */
class IsianTerima(val id: String, jumlah: String) {
    var jumlah by mutableStateOf(jumlah)
    var tanggal by mutableStateOf<LocalDate?>(null)
    var asli: String = jumlah
    val nilai get() = bacaAngka(jumlah)?.takeIf { it > 0 }
    val berubah get() = jumlah != asli || tanggal != null

    companion object {
        fun dari(d: DuaSisi) = IsianTerima(d.id, angka(d.terima?.jumlah?.takeIf { it > 0 } ?: d.jumlah))

        val Penyimpan = listSaver<IsianTerima?, String?>(
            save = { i -> if (i == null) emptyList() else listOf(i.id, i.jumlah, i.tanggal?.toString(), i.asli) },
            restore = { l -> if (l.isEmpty()) null else IsianTerima(l[0]!!, l[1].orEmpty()).apply { tanggal = l[2]?.let(LocalDate::parse); asli = l[3].orEmpty() } },
        )
    }
}

/** Membuka lembar pindah bahan dari layar mana pun: Catat, Pindah bahan, dan Semua cabang. */
class AturPindah(private val usaha: Usaha, isian: MutableState<IsianPindah?>, terima: MutableState<IsianTerima?>) {
    var isian by isian
    var terima by terima

    fun baru() { isian = IsianPindah.baru(usaha) }
    fun dari(d: DugaPindah) { isian = IsianPindah.dari(d, usaha.hargaDi(d.dari.id, d.bahan.nama, d.bahan.kemasan)) }

    /** Kepala cabang asal membuka catatan kirimnya; yang menandai sampai cabang tujuannya. */
    fun buka(d: DuaSisi) {
        if (usaha.bolehTerima(d)) terima = IsianTerima.dari(d) else if (usaha.bolehKirim(d)) isian = IsianPindah.dari(d)
    }
}

@Composable
internal fun ingatPindah(u: Usaha): AturPindah {
    val isian = rememberSaveable(stateSaver = IsianPindah.Penyimpan) { mutableStateOf<IsianPindah?>(null) }
    val terima = rememberSaveable(stateSaver = IsianTerima.Penyimpan) { mutableStateOf<IsianTerima?>(null) }
    return remember(u) { AturPindah(u, isian, terima) }
}

/** [kabari]: pesan, tombolnya, dan yang dilakukan bila ditekan. */
@Composable
internal fun LembarLembarPindah(usaha: Usaha, atur: AturPindah, kabari: (String, Int, () -> Unit) -> Unit) {
    val teks = LocalResources.current
    val umpan = Kloply.umpan
    val zona = usaha.riwayat.zona
    fun saat(tanggal: LocalDate?, lama: Instant?) = saatCatatan(tanggal, lama, usaha.riwayat.sekarang())
    fun cari(id: String?) = usaha.tambahan.semuaPindah.find { it.id == id }

    LembarUntuk(atur.isian) { i ->
        // Bisa berubah selama lembarnya terbuka, misalnya sudah ditandai sampai di HP cabang tujuan.
        val semula = remember(i) { cari(i.ubahId) }
        val d = cari(i.ubahId) ?: semula
        LembarPindah(
            usaha, i, d,
            onTutup = {
                if (atur.isian === i) {
                    atur.isian = null
                    if (i.berubah) kabari(teks.getString(R.string.catat_belum_disimpan), R.string.catat_buka_lagi) { atur.isian = i }
                }
            },
            onHapus = {
                if (atur.isian === i && d != null && usaha.bolehHapus(d)) {
                    atur.isian = null
                    umpan(Bunyi.HAPUS)
                    kabari(teks.getString(R.string.pindah_dihapus, d.nama), R.string.umum_urungkan, usaha.hapusPindah(d))
                }
            },
        ) {
            val p = i.pilihan
            val n = i.nilai
            val ke = i.ke
            if (atur.isian === i && i.kurang == null && p != null && n != null && ke != null) {
                atur.isian = null
                if (d != null) {
                    umpan(Bunyi.SIMPAN)
                    kabari(teks.getString(R.string.pindah_diperbarui), R.string.umum_urungkan, usaha.ubahPindah(d, n, saat(i.tanggal, d.saat)))
                } else {
                    val baru = usaha.catatPindah(i.dari, ke, p.nama, n, p.satuan, saat(i.tanggal, i.saat), i.sampai)
                    umpan(Bunyi.TAMBAH)
                    val isi = if (baru.terima != null) teks.getString(R.string.pindah_tersimpan, p.nama)
                    else teks.getString(if (usaha.kepalaCabang) R.string.pindah_tersimpan_kepala else R.string.pindah_tersimpan_jalan, usaha.namaCabang(ke))
                    kabari(isi, R.string.umum_urungkan) { usaha.batalkanPindah(baru) }
                }
            }
        }
    }

    LembarUntuk(atur.terima) { i ->
        val d = remember(i) { cari(i.id) }
        if (d != null) {
            fun simpan(jumlah: Double?) {
                if (atur.terima !== i) return
                atur.terima = null
                umpan(Bunyi.SIMPAN)
                val isi = teks.getString(if (jumlah == null) R.string.pindah_kembali_jalan else R.string.pindah_diterima_jadi, d.nama)
                kabari(isi, R.string.umum_urungkan, usaha.terimaPindah(d, jumlah, saat(i.tanggal, d.terima?.saat)))
            }
            LembarTerima(
                usaha, i, d,
                onTutup = {
                    if (atur.terima === i) {
                        atur.terima = null
                        if (i.berubah) kabari(teks.getString(R.string.catat_belum_disimpan), R.string.catat_buka_lagi) { atur.terima = i }
                    }
                },
                onUbahKirim = { if (atur.terima === i) { atur.terima = null; atur.isian = IsianPindah.dari(d) } },
                onSimpan = ::simpan,
            )
        }
    }
}

@Composable
private fun LembarPindah(usaha: Usaha, i: IsianPindah, lama: DuaSisi?, onTutup: () -> Unit, onHapus: () -> Unit, onSimpan: () -> Unit) {
    val w = Kloply.warna
    val kurang = i.kurang
    var diminta by remember(i) { mutableStateOf(false) }
    val zona = usaha.riwayat.zona
    val kepala = usaha.kepalaCabang
    Lembar(
        lama?.nama ?: stringResource(R.string.pindah_judul),
        if (lama == null) stringResource(if (kepala) R.string.pindah_ket_kepala else R.string.pindah_ket) else stringResource(R.string.pindah_antara, usaha.namaCabang(lama.dari), usaha.namaCabang(lama.ke)),
        onTutup,
        kaki = {
            Kurangnya(kurang?.let { stringResource(it, angka(1.5)) }, diminta)
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), siap = kurang == null) { if (kurang == null) onSimpan() else diminta = true }
        },
    ) {
        val p = i.pilihan
        if (lama == null) {
            val buka = usaha.cabangBuka
            val id = buka.map { it.id }
            JudulIsian(stringResource(R.string.pindah_asal))
            if (kepala) Text(usaha.namaCabang(i.dari), style = HurufKloply.isi, color = w.teks)
            else PilihanTunggal(buka.map { it.nama }, usaha.namaCabang(i.dari), { n -> i.pilihDari(buka.first { it.nama == n }.id, id, usaha.cabang) })
            JudulIsian(stringResource(R.string.pindah_tujuan))
            PilihanTunggal(buka.filter { !kepala || it.id != i.dari }.map { it.nama }, i.ke?.let(usaha::namaCabang), { n -> i.pilihKe(buka.first { it.nama == n }.id, id, usaha.cabang) })
            JudulIsian(stringResource(R.string.pindah_bahan))
            val pilihan = remember(i) { usaha.daftar.pilihanCatat(false).filter { it.satuan != "porsi" } }
            PilihanCari(pilihan.map { it.nama }, p?.nama, { n -> i.pilihan = pilihan.find { it.nama == n } })
        }
        JudulIsian(stringResource(R.string.catat_jumlah))
        PengaturJumlah(i.jumlah, p?.satuan.orEmpty(), { i.jumlah = it })
        val n = i.nilai
        if (p != null && n != null) {
            val stok = remember(i.dari, p) { usaha.stokTerakhir(i.dari, p.nama, p.satuan) }
            if (stok != null && n > stok) {
                Text(
                    stringResource(R.string.pindah_stok, usaha.namaCabang(i.dari), jumlah(stok, p.satuan)), Modifier.padding(top = 8.dp),
                    style = HurufKloply.kecil, color = w.sedangTeks,
                )
            }
            val harga = remember(i.dari, p) { usaha.hargaDi(i.dari, p.nama, p.satuan) }
            Text(
                if (harga == null) stringResource(R.string.pindah_tanpa_harga, usaha.namaCabang(i.dari))
                else stringResource(R.string.pindah_nilai, uang((harga * n).roundToLong()), usaha.namaCabang(i.dari)),
                Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = w.teks3,
            )
        }
        // Yang dari petunjuk tanggalnya sudah pasti: di antara dua hitungan stok yang dibandingkan.
        if (i.saat == null) {
            val hariIni = usaha.riwayat.sekarang().toLocalDate()
            PilihTanggal(i.tanggal ?: lama?.saat?.atZone(zona)?.toLocalDate() ?: hariIni, hariIni) { i.tanggal = it }
        }
        if (lama == null) {
            // Yang menandai sampai cabang tujuannya, jadi kepala cabang tidak ditanya.
            if (!kepala) Column(Modifier.padding(top = 20.dp).fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 4.dp)) {
                BarisSakelar(
                    stringResource(R.string.pindah_sampai), stringResource(if (i.sampai) R.string.pindah_sampai_ya else R.string.pindah_sampai_belum),
                    i.sampai, i::pilihSampai,
                )
            }
        } else if (!usaha.bolehHapus(lama)) {
            Text(stringResource(R.string.pindah_sudah_diterima, usaha.namaCabang(lama.ke)), Modifier.padding(top = 20.dp), style = HurufKloply.kecil, color = w.teks2)
        } else {
            TombolTeks(stringResource(R.string.pindah_hapus), Modifier.padding(top = 12.dp).offset(x = (-12).dp), onClick = onHapus)
        }
    }
}

@Composable
private fun LembarTerima(usaha: Usaha, i: IsianTerima, d: DuaSisi, onTutup: () -> Unit, onUbahKirim: () -> Unit, onSimpan: (Double?) -> Unit) {
    val w = Kloply.warna
    var diminta by remember(i) { mutableStateOf(false) }
    val zona = usaha.riwayat.zona
    val n = i.nilai
    Lembar(
        if (d.diJalan) stringResource(R.string.pindah_terima_judul, usaha.namaCabang(d.ke)) else d.nama,
        stringResource(R.string.pindah_terima_ket, "${jumlah(d.jumlah, d.satuan)} ${d.nama}", usaha.namaCabang(d.dari), waktu(d.saat.atZone(zona))),
        onTutup,
        kaki = {
            Kurangnya(if (n == null) stringResource(R.string.kurang_jumlah, angka(1.5)) else null, diminta)
            TombolUtama(stringResource(if (d.diJalan) R.string.pindah_terima_simpan else R.string.umum_simpan), Modifier.fillMaxWidth(), siap = n != null) {
                if (n != null) onSimpan(n) else diminta = true
            }
        },
    ) {
        JudulIsian(stringResource(R.string.pindah_terima_jumlah))
        PengaturJumlah(i.jumlah, d.satuan, { i.jumlah = it })
        if (n != null && d.pindah != null && n != d.jumlah) {
            Text(
                if (n < d.jumlah) stringResource(R.string.pindah_kurang_jalan, jumlah(duaDesimal(d.jumlah - n), d.satuan)) else stringResource(R.string.pindah_lebih_jalan),
                Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = if (n < d.jumlah) w.teks2 else w.sedangTeks,
            )
        }
        val hariIni = usaha.riwayat.sekarang().toLocalDate()
        PilihTanggal(i.tanggal ?: d.terima?.saat?.atZone(zona)?.toLocalDate() ?: hariIni, hariIni) { i.tanggal = it }
        Column(Modifier.padding(top = 12.dp).offset(x = (-12).dp)) {
            if (d.terima?.jumlah != 0.0) TombolTeks(stringResource(R.string.pindah_nihil)) { onSimpan(0.0) }
            if (!d.diJalan && d.pindah != null) TombolTeks(stringResource(R.string.pindah_belum)) { onSimpan(null) }
            if (usaha.bolehKirim(d)) TombolTeks(stringResource(R.string.pindah_ubah_kirim), onClick = onUbahKirim)
        }
    }
}
