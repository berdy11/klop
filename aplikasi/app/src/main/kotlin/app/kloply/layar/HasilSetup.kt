package app.kloply.layar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.BukuHitungan
import app.kloply.DaftarMenu
import app.kloply.Menu
import app.kloply.R
import app.kloply.Usaha
import app.kloply.mesin.Modal
import app.kloply.mesin.awalKecil
import app.kloply.mesin.hariTanggal
import app.kloply.mesin.jadwalBerikut
import app.kloply.mesin.jam
import app.kloply.mesin.jumlahBaca
import app.kloply.mesin.persen
import app.kloply.mesin.ribuan
import app.kloply.mesin.rupiah
import app.kloply.mesin.tanggalHitung
import app.kloply.mesin.tanggalRentang
import app.kloply.teksBanyak
import app.kloply.tema.HurufKloply
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolUtama
import app.kloply.tema.denganHpp
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca

/** Hasil pertama, hanya dari yang benar-benar diisi (butir 56). Tombolnya di akhir isi (butir 11). */
@Composable
internal fun LangkahHasil(usaha: Usaha, onResep: () -> Unit, onSelesai: () -> Unit) {
    val w = Kloply.warna
    val daftar = usaha.daftar
    val penjualan = usaha.setup.penjualan(usaha)
    val porsi = penjualan?.isi.orEmpty().filter { it.jumlah > 0 }.associate { it.menuId to it.jumlah }
    val laku = porsi.keys.mapNotNull(daftar::menu).sortedByDescending { porsi[it.id] }
    val utama = usaha.setup.menu(usaha)
    val adaTakaran = { m: Menu -> daftar.modal(m) != Modal.BelumAda }
    val dihitung = utama?.takeIf { it in laku && adaTakaran(it) } ?: laku.firstOrNull(adaTakaran)
    // Daftar yang semuanya belum ada resepnya tidak memberi tahu apa-apa.
    val modalnya = laku.take(5).takeIf { it.any(adaTakaran) } ?: listOfNotNull(utama?.takeIf(adaTakaran))

    JudulLangkah(
        when {
            penjualan != null -> stringResource(R.string.hasil_jual, tanggalRentang(penjualan.rentang))
            modalnya.isNotEmpty() -> stringResource(R.string.hasil_resep)
            else -> stringResource(R.string.hasil_siap)
        },
        null,
    )
    Column(Modifier.padding(top = 20.dp).fillMaxWidth().kaca(SudutKartu).padding(24.dp)) {
        if (dihitung != null) {
            val jumlah = porsi.getValue(dihitung.id)
            Text(
                stringResource(R.string.hasil_seharusnya, dihitung.nama, seharusnya(daftar, dihitung, jumlah).joinToString(stringResource(R.string.hasil_dan))),
                style = HurufKloply.kartu, color = w.teks,
            )
            Text(
                stringResource(if (dihitung.contoh) R.string.hasil_dari_perkiraan else R.string.hasil_dari, ribuan(jumlah)),
                Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = w.teks3,
            )
        } else if (penjualan != null) {
            Text(pluralStringResource(R.plurals.hasil_tercatat, laku.size, ribuan(penjualan.porsi), laku.size), style = HurufKloply.kartu, color = w.teks)
            Text(stringResource(R.string.hasil_isi_resep), Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = w.teks2)
            TombolKedua(stringResource(R.string.menu_isi_resep), Modifier.padding(top = 16.dp).fillMaxWidth(), onClick = onResep)
        } else {
            Text(stringResource(R.string.hasil_tanpa_jual), style = HurufKloply.kartu, color = w.teks)
            Text(stringResource(R.string.hasil_tanpa_jual_ket), Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = w.teks2)
        }
    }
    if (modalnya.isNotEmpty()) {
        JudulBagian(denganHpp(stringResource(R.string.hasil_modal)))
        Column(Modifier.fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) { modalnya.forEach { BarisHasil(it, daftar.modal(it)) } }
    }
    JudulBagian(stringResource(R.string.hasil_berikutnya))
    Text(ajakanHitung(usaha), style = HurufKloply.isi, color = w.teks2)
    TombolUtama(
        stringResource(R.string.hasil_beranda), Modifier.padding(top = 32.dp, bottom = 8.dp).navigationBarsPadding().fillMaxWidth(), onClick = onSelesai,
    )
}

/** Dua bahan pertama di resep, tanpa gelas dan kemasan sekali pakai. */
private fun seharusnya(daftar: DaftarMenu, m: Menu, porsi: Long): List<String> =
    daftar.takaran(m).mapNotNull { (id, n) -> daftar.bahan(id)?.let { it to n * porsi } }
        .let { semua -> semua.filter { it.first.takar != "set" }.ifEmpty { semua } }.take(2)
        .map { (b, n) -> "${jumlahBaca(n, b.takar)} ${b.nama.awalKecil()}" }

@Composable
private fun BarisHasil(m: Menu, modal: Modal) {
    val w = Kloply.warna
    val tumpuk = hurufBesar()
    val nilai = when (modal) {
        is Modal.Ada -> rupiah(modal.rp)
        is Modal.HargaKurang -> teksBanyak(R.plurals.hasil_harga_kurang, modal.bahan.size)
        Modal.BelumAda -> stringResource(R.string.hasil_belum_resep)
    }
    val tulis: @Composable () -> Unit = {
        Text(
            nilai, style = if (modal is Modal.Ada) HurufKloply.angka else HurufKloply.kecil, color = if (modal is Modal.Ada) w.teks else w.teks3,
            textAlign = if (tumpuk) TextAlign.Start else TextAlign.End,
        )
    }
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(m.nama, style = HurufKloply.isi, color = w.teks)
            val harga = m.hargaJual
            if (modal is Modal.Ada && harga != null && harga > 0) {
                Text(stringResource(R.string.hasil_dari_harga, persen(modal.rp / harga.toDouble(), 0)), style = HurufKloply.kecil, color = w.teks3)
            }
            if (tumpuk) tulis()
        }
        if (!tumpuk) tulis()
    }
}

/** Kapan menghitung, berapa lama, dan kapan yang kedua. */
@Composable
private fun ajakanHitung(usaha: Usaha): String {
    val total = usaha.hitungan.total
    if (total == 0) return stringResource(R.string.hasil_tanpa_bahan)
    val pertama = usaha.riwayat.pertama
    val kedua = jadwalBerikut(tanggalHitung(pertama ?: usaha.riwayat.sekarang()), (pertama ?: usaha.riwayat.sekarang()).toLocalTime())
    return pluralStringResource(
        R.plurals.hasil_ajakan, total, kapanPertama(usaha.riwayat) ?: stringResource(R.string.hasil_kapan_saja), total, menit(total), hariTanggal(kedua.toLocalDate()),
    )
}

/** "Hari ini jam 22.00 WIB"; null bila jam hitungnya belum dipilih. */
@Composable
internal fun kapanPertama(riwayat: BukuHitungan): String? = riwayat.pertama?.let { p ->
    stringResource(
        if (p.toLocalDate() == riwayat.sekarang().toLocalDate()) R.string.kapan_hari_ini else R.string.kapan_besok, jam(p.toLocalTime(), p.zone),
    )
}
