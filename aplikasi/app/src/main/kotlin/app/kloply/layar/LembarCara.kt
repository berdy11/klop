package app.kloply.layar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.BarisBahan
import app.kloply.DiWadah
import app.kloply.IsiHitungan
import app.kloply.Laporan
import app.kloply.R
import app.kloply.RincianBahan
import app.kloply.mesin.angka
import app.kloply.mesin.hariTanggalPendek
import app.kloply.mesin.AturanStatus
import app.kloply.mesin.jumlah
import app.kloply.mesin.persen
import app.kloply.mesin.rupiah
import app.kloply.mesin.satuanTampil
import app.kloply.teksBanyak
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.TombolKedua
import app.kloply.tema.hurufBesar
import java.time.ZoneId
import kotlin.math.roundToLong

/** Menu setelah yang ini digabung menjadi satu baris [D]. */
private const val BANYAK_MENU = 10

/** Satu langkah satu judul, satu baris satu angka (butir 77). Tandanya selalu cocok dengan hasil di bawahnya. */
@Composable
fun LembarCara(b: BarisBahan, rentang: String, zona: ZoneId, onTutup: () -> Unit) {
    val p = b.periode
    val h = b.hasil
    val r = b.rincian
    val s = b.satuan
    Lembar(
        stringResource(R.string.cara_judul), "${b.nama}, $rentang", onTutup,
        kaki = { TombolKedua(stringResource(R.string.umum_tutup), Modifier.fillMaxWidth(), onClick = onTutup) },
    ) {
        Langkah(stringResource(R.string.cara_sebenarnya), stringResource(R.string.cara_sebenarnya_ket), garis = false) {
            Baris("", stringResource(R.string.cara_awal), r?.let { ketStok(it, it.awal, zona) { d -> d.awal } }, jumlah(p.stokAwal, s))
            if (p.belanja.isNotEmpty()) {
                Baris("+", stringResource(R.string.jenis_belanja), teksBanyak(R.plurals.cara_kali, p.belanja.size), jumlah(p.belanja.sumOf { it.jumlah }, s))
            }
            if (p.transferMasuk > 0) Baris("+", stringResource(R.string.cara_pindah_masuk), null, jumlah(p.transferMasuk, s))
            if (p.transferKeluar > 0) Baris("−", stringResource(R.string.cara_pindah_keluar), null, jumlah(p.transferKeluar, s))
            if (p.retur > 0) Baris("−", stringResource(R.string.jenis_retur), null, jumlah(p.retur, s))
            Baris("−", stringResource(R.string.cara_akhir), r?.let { ketStok(it, it.akhir, zona) { d -> d.akhir } }, jumlah(p.stokAkhir, s))
            Baris("=", stringResource(R.string.cara_terpakai), null, jumlah(h.sebenarnya, s), hasil = true)
        }
        Langkah(stringResource(R.string.cara_seharusnya), stringResource(R.string.cara_seharusnya_ket)) {
            if (r != null) {
                val laku = r.menu.filter { it.porsi > 0 }
                val sisa = laku.drop(BANYAK_MENU)
                laku.take(BANYAK_MENU).forEachIndexed { i, m ->
                    Baris(if (i == 0) "" else "+", m.nama, stringResource(R.string.cara_porsi, angka(m.porsi), jumlah(m.takaran, r.takar)), r.tulis(m.jumlah))
                }
                if (sisa.isNotEmpty()) Baris("+", teksBanyak(R.plurals.cara_menu_lain, sisa.size), null, r.tulis(sisa.sumOf { it.jumlah }))
            }
            Baris("=", stringResource(R.string.cara_jumlah), null, jumlah(p.seharusnya, s), hasil = true)
        }
        val kurang = h.belumJelas < 0
        Langkah(stringResource(R.string.cara_selisih), null) {
            Baris("", stringResource(R.string.cara_sebenarnya), null, jumlah(h.sebenarnya, s))
            Baris("−", stringResource(R.string.cara_seharusnya), null, jumlah(p.seharusnya, s))
            if (p.dikeluarkan > 0) Baris("−", stringResource(R.string.rincian_dipakai), stringResource(R.string.rincian_bukan_hilang), jumlah(p.dikeluarkan, s))
            if (p.terbuang > 0) Baris("−", stringResource(R.string.cara_terbuang), null, jumlah(p.terbuang, s))
            Baris("=", stringResource(if (kurang) R.string.cara_kurang else R.string.beranda_belum), null, jumlah(if (kurang) -h.belumJelas else h.belumJelas, s), hasil = true)
        }
        val harga = h.hargaRata
        if (harga != null) {
            val per = stringResource(R.string.cara_harga, rupiah(harga.roundToLong()), satuanTampil(s))
            Langkah(stringResource(R.string.cara_rupiah), stringResource(R.string.cara_rupiah_ket, per)) {
                Baris(
                    "", stringResource(R.string.beranda_belum),
                    if (kurang) stringResource(R.string.cara_kurang_ket) else stringResource(R.string.cara_kali_harga, jumlah(h.belumJelas, s), per),
                    rupiah(h.belumJelasRp ?: 0),
                )
                if (p.terbuang > 0) {
                    Baris("+", stringResource(R.string.cara_terbuang), stringResource(R.string.cara_kali_harga, jumlah(p.terbuang, s), per), rupiah(h.sudahJelasRp ?: 0))
                }
                Baris("=", stringResource(R.string.rincian_hilang), null, rupiah(h.hilangRp ?: 0), hasil = true)
            }
        }
    }
}

/** Asal angka utama di Beranda: jumlah semua bahan, pembandingnya, dan batas ketelitiannya. */
@Composable
fun LembarCaraSemua(l: Laporan, onTutup: () -> Unit) {
    val w = Kloply.warna
    val s = l.sendiri
    fun nilai(isi: (BarisBahan) -> Double) = rupiah(l.bahan.sumOf { isi(it) * (it.hasil.hargaRata ?: 0.0) }.roundToLong())
    Lembar(
        stringResource(R.string.cara_judul), stringResource(R.string.cara_semua, l.rentang), onTutup,
        kaki = { TombolKedua(stringResource(R.string.umum_tutup), Modifier.fillMaxWidth(), onClick = onTutup) },
    ) {
        Langkah(stringResource(R.string.rincian_hilang), null, garis = false) {
            Baris("", stringResource(R.string.beranda_jelas), stringResource(R.string.cara_semua_jelas), rupiah(l.sudahJelasRp))
            Baris("+", stringResource(R.string.beranda_belum), stringResource(R.string.cara_semua_belum), rupiah(l.belumJelasRp))
            Baris("=", stringResource(R.string.rincian_hilang), null, rupiah(l.hilangRp), hasil = true)
        }
        Langkah(stringResource(R.string.cara_banding), null) {
            Baris("", stringResource(R.string.cara_modal), stringResource(R.string.cara_modal_ket), nilai { it.periode.seharusnya })
            if (l.bahan.any { it.periode.dikeluarkan > 0 }) {
                Baris("", stringResource(R.string.cara_bukan), stringResource(R.string.cara_bukan_ket), nilai { it.periode.dikeluarkan })
            }
        }
        Langkah(stringResource(R.string.cara_tahu), null) {
            listOfNotNull(
                stringResource(R.string.cara_harga_ket),
                l.cakupan?.let { stringResource(R.string.cara_cakupan, persen(it, 0)) },
                stringResource(if (s != null && s.ke <= AturanStatus().periodeKalibrasi) R.string.lapor_kalibrasi else R.string.cara_status),
            ).forEach { Text(it, Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = w.teks2) }
        }
    }
}

/** Kapan dihitung, dan bagian yang ada di dalam bahan buatan sendiri. */
@Composable
private fun ketStok(r: RincianBahan, stok: IsiHitungan, zona: ZoneId, isi: (DiWadah) -> Double): String {
    val bagian = r.diWadah.filter { isi(it) > 0 }.map { stringResource(R.string.cara_di_wadah, r.tulis(isi(it)), it.nama) }
    return (listOf(hariTanggalPendek(stok.saat.atZone(zona).toLocalDate())) + bagian).joinToString("\n")
}

@Composable
private fun Langkah(judul: String, keterangan: String?, garis: Boolean = true, isi: @Composable () -> Unit) {
    val w = Kloply.warna
    if (garis) HorizontalDivider(color = w.garis)
    Column(Modifier.fillMaxWidth().padding(top = if (garis) 16.dp else 0.dp, bottom = 16.dp)) {
        Text(judul, Modifier.semantics { heading() }, style = HurufKloply.bagian, color = w.teks)
        if (keterangan != null) Text(keterangan, Modifier.padding(top = 2.dp), style = HurufKloply.keterangan, color = w.teks3)
        Column { isi() }
    }
}

/** Tanda di kiri, nama dan keterangan, angka rata kanan. Huruf besar: angkanya turun ke bawah namanya. */
@Composable
private fun Baris(tanda: String, nama: String, keterangan: String?, nilai: String, hasil: Boolean = false) {
    val w = Kloply.warna
    val gaya = if (hasil) HurufKloply.hasil else HurufKloply.isi
    if (hasil) HorizontalDivider(Modifier.padding(top = 12.dp), color = w.garis)
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(tanda, Modifier.widthIn(min = 20.dp), style = gaya, color = w.teks2, textAlign = TextAlign.Center)
        FlowRow(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp), maxItemsInEachRow = if (hurufBesar()) 1 else 2) {
            Column(Modifier.weight(1f)) {
                Text(nama, style = gaya, color = w.teks)
                if (keterangan != null) Text(keterangan, Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks3)
            }
            Text(nilai, style = gaya, color = w.teks)
        }
    }
}
