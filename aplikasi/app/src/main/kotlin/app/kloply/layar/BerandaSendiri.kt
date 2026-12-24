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
import app.kloply.LaporanSendiri
import app.kloply.R
import app.kloply.Usaha
import app.kloply.mesin.Modal
import app.kloply.mesin.hariTanggal
import app.kloply.mesin.hariTanggalPendek
import app.kloply.mesin.jam
import app.kloply.mesin.jumlahBaca
import app.kloply.mesin.ribuan
import app.kloply.tema.HurufKloply
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.Panah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolTeks
import app.kloply.tema.kaca
import java.time.LocalDate

/** Yang sudah dan belum ada untuk laporan pertama, setelah stok awal dihitung. */
data class Persiapan(
    val porsi: Long,
    val menuResep: Int,
    val bahanBerharga: Int,
    val bahan: Int,
    val berikut: String,
)

fun persiapan(u: Usaha): Persiapan? {
    val awal = u.riwayat.isi.singleOrNull() ?: return null
    val berikut = u.riwayat.berikut ?: return null
    return Persiapan(
        porsi = u.jual.isi.filter { it.rentang.sampai > awal.sampai }.sumOf { it.porsi },
        menuResep = u.daftar.menu.count { u.daftar.modal(it) != Modal.BelumAda },
        bahanBerharga = u.daftar.bahanDipakai.count { u.daftar.hargaKemasan(it) != null },
        bahan = u.daftar.bahanDipakai.size,
        berikut = "${hariTanggal(berikut.toLocalDate())}\u00A0· ${jam(berikut.toLocalTime(), berikut.zone)}",
    )
}

@Composable
fun DaftarPersiapan(p: Persiapan, modifier: Modifier, onJual: () -> Unit, onMenu: () -> Unit, onHitung: () -> Unit) {
    JudulBagian(stringResource(R.string.siap_judul), modifier)
    Column(modifier.fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
        BarisSiap(
            stringResource(R.string.jual_bilah),
            if (p.porsi > 0) stringResource(R.string.siap_porsi, ribuan(p.porsi)) else stringResource(R.string.siap_porsi_kosong), p.porsi > 0, onJual,
        )
        BarisSiap(
            stringResource(R.string.siap_resep),
            if (p.menuResep > 0) stringResource(R.string.siap_resep_isi, p.menuResep) else stringResource(R.string.siap_resep_kosong),
            p.menuResep > 0, onMenu,
        )
        BarisSiap(
            stringResource(R.string.siap_harga), stringResource(R.string.siap_harga_isi, p.bahanBerharga, p.bahan),
            p.bahan > 0 && p.bahanBerharga == p.bahan, onMenu,
        )
        BarisSiap(stringResource(R.string.siap_kedua), p.berikut, false, onHitung)
    }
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
fun CatatanLaporan(l: LaporanSendiri, adaHasil: Boolean, modifier: Modifier, onJual: () -> Unit, onMenu: () -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (l.hariKosong.isNotEmpty()) {
            CatatanInfo(stringResource(if (adaHasil) R.string.lapor_hari_kosong else R.string.lapor_hari_kosong_singkat, sebutHari(l.hariKosong)), R.string.jual_judul, onJual)
        } else if (!adaHasil) {
            CatatanInfo(stringResource(R.string.lapor_periksa), R.string.jual_judul, onJual)
        }
        if (l.tanpaResep.isNotEmpty()) {
            CatatanInfo(stringResource(R.string.lapor_tanpa_resep, sebut(l.tanpaResep)), R.string.menu_isi_resep, onMenu)
        }
        if (l.resepContoh) CatatanInfo(stringResource(R.string.lapor_resep_contoh), R.string.lapor_buka_menu, onMenu)
        if (l.dibagiRata) CatatanInfo(stringResource(R.string.lapor_dibagi), null) {}
    }
}

@Composable
fun sebutHari(hari: List<LocalDate>) = sebut(hari.map(::hariTanggalPendek))

/** Tiga pertama saja, sisanya disebut jumlahnya. */
@Composable
internal fun sebut(isi: List<String>) =
    if (isi.size <= 3) isi.joinToString(", ") else stringResource(R.string.lapor_dan_lain, isi.take(3).joinToString(", "), isi.size - 3)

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

/** Bahan yang belum bisa dibandingkan, masing-masing dengan alasannya. */
@Composable
fun DaftarBelumBisa(isi: List<BelumBisa>, modifier: Modifier, onBuka: (String) -> Unit) {
    val w = Kloply.warna
    Column(modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
        isi.forEach { b ->
            Row(
                Modifier.fillMaxWidth().clickable(role = Role.Button) { onBuka(b.nama) }.padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(b.nama, style = HurufKloply.isi, color = w.teks2)
                    Text(alasanBelum(b), Modifier.padding(top = 2.dp), style = HurufKloply.keterangan, color = w.teks3)
                }
                Panah()
            }
        }
    }
}

@Composable
fun alasanBelum(b: BelumBisa): String {
    val jumlah = jumlahBaca(b.jumlah, b.takar)
    return when (b.alasan) {
        Alasan.BELUM_DUA_KALI -> stringResource(R.string.belum_dua_kali)
        Alasan.BERTAMBAH -> stringResource(R.string.belum_bertambah, jumlah)
        Alasan.TANPA_PENJUALAN -> stringResource(R.string.belum_penjualan, jumlah)
        Alasan.SATUAN_BEDA -> stringResource(R.string.belum_satuan)
        Alasan.TANPA_HARGA ->
            if (b.jumlah > 0) stringResource(R.string.belum_harga, jumlah) else stringResource(R.string.belum_harga_pas)
    }
}
