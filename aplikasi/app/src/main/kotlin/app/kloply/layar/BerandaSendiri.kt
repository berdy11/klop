package app.kloply.layar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.kloply.Alasan
import app.kloply.BelumBisa
import app.kloply.LangkahSetup
import app.kloply.LaporanSendiri
import app.kloply.R
import app.kloply.Usaha
import app.kloply.mesin.Modal
import app.kloply.mesin.hariTanggal
import app.kloply.mesin.hariTanggalPendek
import app.kloply.mesin.jam
import app.kloply.mesin.jumlahBaca
import app.kloply.mesin.koma
import app.kloply.mesin.ribuan
import app.kloply.teksBanyak
import app.kloply.tema.GambarKosong
import app.kloply.tema.HurufKloply
import app.kloply.tema.Ilustrasi
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.Panah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.kaca
import java.time.LocalDate

/** Yang sudah dan belum ada untuk laporan pertama, sejak aplikasinya dipasang sampai hitungan kedua. */
data class Persiapan(
    /** False: stok awalnya belum dihitung. */
    val adaStokAwal: Boolean,
    /** Terisi bila persiapannya belum selesai. */
    val langkah: Int?,
    val porsi: Long,
    val menuResep: Int,
    val bahanBerharga: Int,
    val bahan: Int,
    /** Bahan yang sudah dihitung di hitungan yang belum dikirim. */
    val terisi: Int,
    /** Kapan hitungan berikutnya; null bila jamnya belum dipilih. */
    val berikut: String?,
)

/** Null bila sudah ada dua hitungan, jadi laporannya sudah bisa ditampilkan. */
@Composable
fun persiapan(u: Usaha): Persiapan? {
    if (u.riwayat.isi.size > 1) return null
    val awal = u.riwayat.isi.firstOrNull()
    val berikut = u.riwayat.berikut
    return Persiapan(
        adaStokAwal = awal != null,
        langkah = if (u.setup.selesai) null else u.setup.langkah.nomor,
        // Untuk selisih, yang dihitung hanya penjualan setelah stok awal.
        porsi = u.jual.isi.filter { awal == null || it.rentang.sampai > awal.sampai }.sumOf { it.porsi },
        menuResep = u.daftar.menu.count { u.daftar.modal(it) != Modal.BelumAda },
        bahanBerharga = u.daftar.bahanDihitung.count { u.daftar.hargaKemasan(it) != null },
        bahan = u.hitungan.total,
        terisi = u.hitungan.terisi,
        berikut = if (awal == null) kapanPertama(u.riwayat)
        else berikut?.let { "${hariTanggal(it.toLocalDate())}\u00A0· ${jam(it.toLocalTime(), it.zone)}" },
    )
}

/** Ajakan melanjutkan persiapan yang ditunda, dari langkah terakhirnya. */
@Composable
fun KartuLanjutkan(langkah: Int, modifier: Modifier, onLanjut: () -> Unit) {
    val w = Kloply.warna
    Column(modifier.padding(top = 24.dp).fillMaxWidth().kaca(SudutKartu).padding(24.dp)) {
        Text(stringResource(R.string.setup_langkah, langkah, LangkahSetup.BANYAK), style = HurufKloply.keterangan, color = w.teks3)
        Text(stringResource(R.string.baru_lanjutkan), Modifier.padding(top = 4.dp), style = HurufKloply.kartu, color = w.teks)
        Text(stringResource(R.string.baru_lanjutkan_ket), Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = w.teks2)
        TombolUtama(stringResource(R.string.baru_lanjutkan_tombol), Modifier.padding(top = 16.dp).fillMaxWidth(), onClick = onLanjut)
    }
}

@Composable
fun DaftarPersiapan(p: Persiapan, modifier: Modifier, onJual: () -> Unit, onMenu: () -> Unit, onHitung: () -> Unit, onContoh: () -> Unit) {
    if (!p.adaStokAwal && p.langkah == null) {
        GambarKosong(Ilustrasi.AWAL, modifier.fillMaxWidth().padding(top = 24.dp))
    }
    JudulBagian(stringResource(R.string.siap_judul), modifier)
    Column(modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
        BarisSiap(
            stringResource(R.string.jual_bilah),
            when {
                p.porsi > 0 -> stringResource(if (p.adaStokAwal) R.string.siap_porsi else R.string.siap_porsi_awal, ribuan(p.porsi))
                p.adaStokAwal -> stringResource(R.string.siap_porsi_kosong)
                else -> stringResource(R.string.siap_belum)
            },
            // Penjualan sebelum stok awal tidak masuk selisih, jadi belum diberi centang.
            p.porsi > 0 && p.adaStokAwal, onJual,
        )
        // Resep dan harga awal diisi pemilik.
        if (!LokalKepala.current) BarisSiap(
            stringResource(R.string.siap_resep),
            if (p.menuResep > 0) teksBanyak(R.plurals.siap_resep_isi, p.menuResep) else stringResource(R.string.siap_resep_kosong),
            p.menuResep > 0, onMenu,
        )
        if (!LokalKepala.current) BarisSiap(
            stringResource(R.string.siap_harga),
            if (p.bahan > 0) stringResource(R.string.siap_harga_isi, p.bahanBerharga, p.bahan) else stringResource(R.string.siap_belum),
            p.bahan > 0 && p.bahanBerharga == p.bahan, onMenu,
        )
        BarisSiap(
            stringResource(if (p.adaStokAwal) R.string.siap_kedua else R.string.hitung_pertama),
            // Jam hitungan pertama sudah tertulis di kepala.
            p.berikut.takeIf { p.adaStokAwal } ?: stringResource(R.string.hitung_pertama_label), false, onHitung,
        )
    }
    if (!p.adaStokAwal) {
        Text(stringResource(R.string.baru_kapan), modifier.padding(top = 16.dp), style = HurufKloply.keterangan, color = Kloply.warna.teks3)
    }
    TombolTeks(stringResource(R.string.baru_contoh), modifier.padding(top = 4.dp).offset(x = (-12).dp), onClick = onContoh)
}

@Composable
private fun BarisSiap(nama: String, keterangan: String, sudah: Boolean, onClick: () -> Unit) {
    val w = Kloply.warna
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).heightIn(min = 60.dp).padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(nama, style = HurufKloply.isi, color = w.teks)
            Text(keterangan, style = HurufKloply.keterangan, color = w.teks3)
        }
        if (sudah) {
            Icon(painterResource(R.drawable.ic_centang), stringResource(R.string.siap_sudah), Modifier.size(20.dp), tint = w.amanTeks)
        } else {
            Panah()
        }
    }
}

/** Yang membuat angkanya kurang tepat, ditulis sebelum angkanya dibaca, dengan jalan membetulkannya. */
@Composable
fun CatatanLaporan(l: LaporanSendiri, adaHasil: Boolean, modifier: Modifier, onJual: () -> Unit, onMenu: () -> Unit, onCocok: () -> Unit) {
    val kepala = LokalKepala.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (l.angkaAwal && adaHasil) CatatanInfo(stringResource(R.string.lapor_angka_awal), null) {}
        if (l.belumCocok.isNotEmpty()) CatatanInfo(stringResource(R.string.lapor_belum_cocok, sebut(l.belumCocok)), R.string.impor_tertinggal, onCocok)
        if (l.hariKosong.isNotEmpty()) {
            CatatanInfo(stringResource(if (adaHasil) R.string.lapor_hari_kosong else R.string.lapor_hari_kosong_singkat, sebutHari(l.hariKosong)), R.string.jual_judul, onJual)
        } else if (!adaHasil) {
            CatatanInfo(stringResource(R.string.lapor_periksa), R.string.jual_judul, onJual)
        }
        if (l.tanpaResep.isNotEmpty()) {
            CatatanInfo(stringResource(R.string.lapor_tanpa_resep, sebut(l.tanpaResep)), R.string.menu_isi_resep.takeIf { !kepala }, onMenu)
        }
        if (l.ekstra.isNotEmpty()) CatatanInfo(stringResource(R.string.lapor_ekstra, sebut(l.ekstra)), null) {}
        if (l.resepContoh) CatatanInfo(stringResource(R.string.lapor_resep_contoh), R.string.lapor_buka_menu.takeIf { !kepala }, onMenu)
        if (l.dibagiRata) CatatanInfo(stringResource(R.string.lapor_dibagi), null) {}
    }
}

@Composable
fun sebutHari(hari: List<LocalDate>) = sebut(hari.map(::hariTanggalPendek))

/** Tiga pertama saja, sisanya disebut jumlahnya. */
@Composable
internal fun sebut(isi: List<String>) =
    if (isi.size <= 3) isi.joinToString(koma) else stringResource(R.string.lapor_dan_lain, isi.take(3).joinToString(koma), isi.size - 3)

@Composable
internal fun CatatanInfo(teks: String, tombol: Int?, onClick: () -> Unit) {
    val w = Kloply.warna
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(painterResource(R.drawable.ic_info), null, Modifier.padding(top = 1.dp).size(18.dp), tint = w.teks2)
        Column {
            Text(teks, style = HurufKloply.kecil, color = w.teks2)
            if (tombol != null) TombolTeks(stringResource(tombol), Modifier.offset(x = (-12).dp), onClick = onClick)
        }
    }
}

/** Bahan yang belum bisa dibandingkan, dengan alasannya. */
@Composable
fun BarisBelumBisa(b: BelumBisa, onBuka: () -> Unit) {
    val w = Kloply.warna
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onBuka).padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(b.nama, style = HurufKloply.isi, color = w.teks2)
            Text(alasanBelum(b), Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks3)
        }
        Panah()
    }
}

@Composable
fun alasanBelum(b: BelumBisa): String {
    val jumlah = jumlahBaca(b.jumlah, b.takar)
    return when (b.alasan) {
        Alasan.BELUM_DUA_KALI -> stringResource(R.string.belum_dua_kali)
        Alasan.WADAH_BELUM -> stringResource(R.string.belum_wadah, b.karena.orEmpty())
        Alasan.BERTAMBAH -> stringResource(R.string.belum_bertambah, jumlah)
        Alasan.TANPA_RESEP -> stringResource(R.string.belum_resep, jumlah)
        Alasan.TANPA_PENJUALAN -> stringResource(R.string.belum_penjualan, jumlah)
        Alasan.SATUAN_BEDA -> stringResource(R.string.belum_satuan)
        Alasan.TANPA_HARGA ->
            if (b.jumlah > 0) stringResource(R.string.belum_harga, jumlah) else stringResource(R.string.belum_harga_pas)
    }
}
