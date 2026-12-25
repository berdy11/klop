package app.kloply.layar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import app.kloply.DugaPindah
import app.kloply.DuaSisi
import app.kloply.R
import app.kloply.RingkasCabang
import app.kloply.Usaha
import app.kloply.mesin.duaDesimal
import app.kloply.mesin.jumlah
import app.kloply.mesin.persen
import app.kloply.mesin.rupiah
import app.kloply.mesin.tanggalRentang
import app.kloply.persenHilang
import app.kloply.tema.BilahSub
import app.kloply.tema.HurufKloply
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.LembarUntuk
import app.kloply.tema.Panah
import app.kloply.tema.PesanBawah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi

private const val PINDAH_TERLIHAT = 5
private const val DUGA_TERLIHAT = 3

/** Ke mana tombol di Semua cabang membawa pengguna. */
class AksiSemua(
    val kembali: () -> Unit, val cabang: (String) -> Unit, val pindah: (DuaSisi) -> Unit, val semuaPindah: () -> Unit, val catat: (DugaPindah) -> Unit,
    val bukan: (DugaPindah) -> Unit,
)

/**
 * Bahan hilang tiap cabang dan jumlahnya. Urutannya selalu dari cabang yang pertama dibuat: bukan peringkat, dan tidak ada yang
 * ditandai paling buruk. Cabang yang belum dihitung disebut belum dihitung, tidak dijumlah sebagai nol.
 */
@Composable
fun LayarSemuaCabang(usaha: Usaha, pesan: SnackbarHostState, aksi: AksiSemua) {
    val w = Kloply.warna
    val samping = sisi()
    val r = usaha.ringkasan
    val buka = r.cabang.filter { it.cabang.ditutup == null }
    val tutup = r.cabang.filter { it.cabang.ditutup != null }
    var dilihat by rememberSaveable { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), aksi.kembali) {
            Text(stringResource(R.string.cabang_semua), Modifier.weight(1f).semantics { heading() }, style = HurufKloply.layar, color = w.teks)
        }
        Column(
            Modifier.weight(1f).pudarBawah().verticalScroll(rememberScrollState())
                .padding(start = samping, end = samping, top = 8.dp, bottom = 32.dp).windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            Total(r.totalRp.takeIf { r.ikut.isNotEmpty() }, r.rentang?.let(::tanggalRentang), r.ikut.count { it.cabang.ditutup == null }, buka.size, r.ikut.count { it.cabang.ditutup != null })
            r.duga.take(DUGA_TERLIHAT).forEach { d -> KartuDuga(d, { aksi.catat(d) }) { aksi.bukan(d) } }
            JudulBagian(stringResource(R.string.cabang_per))
            Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                buka.forEach { c -> BarisLaporan(c) { aksi.cabang(c.cabang.id) } }
            }
            if (r.ikut.any { it.laporan?.persenHilang != null }) {
                Text(stringResource(R.string.cabang_persen_ket), Modifier.padding(top = 12.dp), style = HurufKloply.keterangan, color = w.teks3)
            }
            val pindah = usaha.tambahan.semuaPindah
            if (pindah.isNotEmpty()) {
                JudulBagian(stringResource(R.string.pindah_judul))
                Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                    DaftarPindah(usaha, pindah.take(PINDAH_TERLIHAT), aksi.pindah)
                    if (pindah.size > PINDAH_TERLIHAT) {
                        TombolTeks(stringResource(R.string.catat_lihat_lagi, pindah.size - PINDAH_TERLIHAT), Modifier.padding(horizontal = 8.dp), onClick = aksi.semuaPindah)
                    }
                }
            }
            if (tutup.isNotEmpty()) {
                JudulBagian(stringResource(R.string.cabang_bagian_tutup))
                Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                    tutup.forEach { c -> BarisLaporan(c, if (c.laporan == null) null else ({ dilihat = c.cabang.id })) }
                }
            }
        }
        PesanBawah(pesan, Modifier.align(Alignment.CenterHorizontally).navigationBarsPadding().padding(horizontal = samping, vertical = 12.dp))
    }
    LembarUntuk(r.cabang.find { it.cabang.id == dilihat && it.laporan != null }) { c -> LembarLaporanTutup(c) { dilihat = null } }
}

@Composable
private fun Total(rp: Long?, rentang: String?, dihitung: Int, semua: Int, tutup: Int) {
    val w = Kloply.warna
    Column(Modifier.fillMaxWidth().kaca(SudutKartu).padding(24.dp)) {
        Text(
            stringResource(if (rp == null) R.string.cabang_semua_belum else R.string.beranda_hilang), style = if (rp == null) HurufKloply.kartu else HurufKloply.kecil,
            color = if (rp == null) w.teks else w.teks2,
        )
        if (rp != null) Text(rupiah(rp), Modifier.padding(top = 2.dp), style = HurufKloply.angkaKepala, color = w.teks)
        rentang?.let { Text(it, Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks3) }
        Text(
            listOfNotNull(
                when {
                    rp == null -> stringResource(R.string.cabang_semua_belum_ket)
                    dihitung < semua -> stringResource(R.string.cabang_semua_sebagian, dihitung, semua)
                    else -> stringResource(R.string.cabang_semua_lengkap)
                },
                if (tutup > 0) stringResource(R.string.cabang_termasuk_tutup, tutup) else null,
            ).joinToString("\n"),
            Modifier.padding(top = if (rp == null) 4.dp else 12.dp), style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.teks2,
        )
    }
}

/** Yang belum ikut dijumlah menulis keadaannya, bukan angka. */
@Composable
private fun BarisLaporan(r: RingkasCabang, onBuka: (() -> Unit)?) {
    val w = Kloply.warna
    val besar = hurufBesar()
    val rp = r.laporan?.takeIf { r.ikut }?.let { rupiah(it.hilangRp) }
    Row(
        Modifier.fillMaxWidth()
            .then(if (onBuka != null) Modifier.clickable(role = Role.Button, onClick = onBuka) else Modifier.semantics(mergeDescendants = true) {})
            .heightIn(min = 60.dp).padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(r.cabang.nama, style = HurufKloply.isi, color = w.teks)
            if (besar && rp != null) Text(rp, style = HurufKloply.angka, color = w.teks)
            val ket = if (r.ikut) r.laporan?.persenHilang?.let { stringResource(R.string.cabang_persen, persen(it)) } else sebutKeadaan(r)
            if (ket != null) Text(ket, Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks3)
        }
        if (!besar && rp != null) Text(rp, style = HurufKloply.angka, color = w.teks)
        if (onBuka != null) Panah()
    }
}

/** Petunjuk, bukan kesimpulan: pengguna yang tahu apakah bahannya memang dipindah. */
@Composable
private fun KartuDuga(d: DugaPindah, onCatat: () -> Unit, onBukan: () -> Unit) {
    val w = Kloply.warna
    fun sebut(x: Double) = jumlah(duaDesimal(x / d.bahan.isi), d.bahan.kemasan)
    Column(Modifier.padding(top = 16.dp).fillMaxWidth().kaca(SudutKartu).padding(20.dp)) {
        Text(stringResource(R.string.duga_judul), Modifier.semantics { heading() }, style = HurufKloply.isi, color = w.teks)
        Text(
            stringResource(R.string.duga_isi, d.bahan.nama, sebut(d.lebih), d.dari.nama, sebut(d.kurang), d.ke.nama), Modifier.padding(top = 4.dp),
            style = HurufKloply.kecil, color = w.teks2,
        )
        TombolKedua(stringResource(R.string.pindah_catat), Modifier.padding(top = 16.dp).fillMaxWidth(), onClick = onCatat)
        TombolTeks(stringResource(R.string.duga_bukan), Modifier.padding(top = 4.dp).align(Alignment.CenterHorizontally), onClick = onBukan)
    }
}

/** Cabang yang ditutup tidak bisa dibuka seperti cabang lain, jadi laporan terakhirnya diringkas di sini. */
@Composable
private fun LembarLaporanTutup(r: RingkasCabang, onTutup: () -> Unit) {
    val w = Kloply.warna
    val l = r.laporan ?: return
    val hilang = l.bahan.filter { (it.hasil.hilangRp ?: 0) > 0 }.sortedByDescending { it.hasil.hilangRp }
    Lembar(r.cabang.nama, stringResource(R.string.cabang_laporan_ket, tanggalRentang(l.sendiri!!.rentang)), onTutup, kaki = {}) {
        Text(stringResource(R.string.cabang_laporan), Modifier.padding(top = 20.dp), style = HurufKloply.kecil, color = w.teks2)
        Text(rupiah(l.hilangRp), style = HurufKloply.angkaKepala, color = w.teks)
        l.persenHilang?.let { Text(stringResource(R.string.cabang_persen, persen(it)), style = HurufKloply.kecil, color = w.teks3) }
        Column(Modifier.padding(top = 20.dp).fillMaxWidth().kaca(SudutKartu).padding(vertical = 12.dp)) {
            if (hilang.isEmpty()) Text(stringResource(R.string.cabang_laporan_pas), Modifier.padding(horizontal = 20.dp, vertical = 8.dp), style = HurufKloply.kecil, color = w.teks2)
            hilang.forEach { b ->
                Row(
                    Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(b.nama, Modifier.weight(1f), style = HurufKloply.kecil, color = w.teks)
                    Text(rupiah(b.hasil.hilangRp ?: 0), style = HurufKloply.kecil, color = w.teks)
                }
            }
        }
    }
}
