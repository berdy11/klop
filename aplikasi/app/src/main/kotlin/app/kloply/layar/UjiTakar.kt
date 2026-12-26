package app.kloply.layar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.kloply.Bahan
import app.kloply.DaftarMenu
import app.kloply.Menu
import app.kloply.R
import app.kloply.UjiTakar
import app.kloply.mesin.SAMPEL_CEPAT
import app.kloply.mesin.SAMPEL_LENGKAP
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.jumlah
import app.kloply.mesin.rataTakar
import app.kloply.mesin.sampelJauh
import app.kloply.mesin.satuanTampil
import app.kloply.mesin.tanggal
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianTeks
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.PilihanTunggal
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca
import java.time.ZoneId
import kotlin.math.abs

/** Isian Uji takar: hasil timbang tiap porsi, apa adanya. Tetap ada saat lembarnya tertutup atau HP diputar. */
class IsianUji(val bahanId: String, menuId: String?, awal: List<String> = List(SAMPEL_CEPAT) { "" }) {
    var menuId by mutableStateOf(menuId)
    val teks = mutableStateListOf<String>().apply { addAll(awal) }

    val nilai: List<Double?> get() = teks.map { t -> bacaAngka(t)?.takeIf { it > 0 } }
    val terisi: List<Double> get() = nilai.filterNotNull()

    /** Ada yang ditulis tetapi bukan angka. */
    val salah: Int? get() = teks.indices.firstOrNull { teks[it].isNotBlank() && nilai[it] == null }
    val cukup get() = terisi.size >= SAMPEL_CEPAT && salah == null

    /** Porsi ke berapa yang angkanya jauh dari lainnya. */
    val jauh: Int? get() = sampelJauh(terisi)?.let { ke -> nilai.withIndex().filter { it.value != null }[ke].index }

    companion object {
        val Penyimpan = listSaver<IsianUji?, String?>(
            save = { i -> if (i == null) emptyList() else listOf(i.bahanId, i.menuId) + i.teks },
            restore = { l -> if (l.isEmpty()) null else IsianUji(l[0]!!, l[1], l.drop(2).map { it.orEmpty() }) },
        )
    }
}

/** Menu yang takaran bahan ini bisa diuji; yang paling banyak memakainya di laporan ada di depan. */
fun menuUntukUji(daftar: DaftarMenu, bahanId: String, urutan: List<String>): List<Menu> =
    daftar.menu.filter { m -> m.resep.any { it.bahanId == bahanId } }.sortedBy { m -> urutan.indexOf(m.id).let { if (it < 0) urutan.size else it } }

/** Takaran satu porsi yang tertulis di resep, bukan jumlah belinya. */
private fun Menu.diResep(bahanId: String): Double? = resep.find { it.bahanId == bahanId }?.let(::perPorsi)

@Composable
fun LembarUji(i: IsianUji, bahan: Bahan, menu: List<Menu>, onTutup: () -> Unit, onSimpan: (Menu, Double?) -> Unit) {
    val w = Kloply.warna
    var diminta by remember(i) { mutableStateOf(false) }
    val m = menu.find { it.id == i.menuId }
    val resep = m?.diResep(bahan.id)
    val salah = i.salah
    val jauh = i.jauh
    Lembar(
        stringResource(R.string.uji_judul), stringResource(R.string.uji_ket, bahan.nama), onTutup,
        kaki = {
            val rata = i.terisi.takeIf { i.cukup }?.let(::rataTakar)
            val hasil = if (rata == null) null else if (resep == null) stringResource(R.string.uji_rata_saja, jumlah(rata, bahan.takar))
            else stringResource(R.string.uji_rata, jumlah(rata, bahan.takar), jumlah(resep, bahan.takar))
            if (hasil != null && m != null) {
                Text(
                    hasil, Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                    style = HurufKloply.kecil, color = w.teks,
                )
            } else {
                Kurangnya(stringResource(if (m == null) R.string.uji_kurang_menu else if (salah != null) R.string.isi_salah else R.string.uji_kurang, angka(1.5)), diminta)
            }
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), siap = hasil != null && m != null) {
                if (m != null && i.cukup) onSimpan(m, resep) else diminta = true
            }
        },
    ) {
        if (menu.size > 1) {
            JudulIsian(stringResource(R.string.uji_menu))
            PilihanTunggal(menu.map { it.nama }, m?.nama, { n -> i.menuId = menu.first { it.nama == n }.id })
        }
        Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            i.teks.forEachIndexed { ke, teks ->
                IsianTeks(
                    stringResource(R.string.uji_porsi, ke + 1, satuanTampil(bahan.takar, 2.0)), "", teks, { i.teks[ke] = it },
                    KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = if (ke == i.teks.lastIndex) ImeAction.Done else ImeAction.Next), Modifier,
                )
            }
        }
        if (jauh != null) {
            Text(
                stringResource(R.string.uji_jauh, jauh + 1, jumlah(i.nilai[jauh] ?: 0.0, bahan.takar)),
                Modifier.padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Polite }, style = HurufKloply.kecil, color = w.sedangTeks,
            )
        }
        if (i.teks.size < SAMPEL_LENGKAP) {
            TombolTeks(stringResource(R.string.uji_lebih), Modifier.offset(x = (-12).dp)) { repeat(SAMPEL_LENGKAP - i.teks.size) { i.teks.add("") } }
        }
    }
}

/** Hasil Uji takar terakhir per menu. Resep hanya berubah bila pengguna memintanya di sini. */
@Composable
fun BagianUji(uji: List<UjiTakar>, bahan: Bahan, menu: List<Menu>, zona: ZoneId, onMulai: () -> Unit, onPakai: (UjiTakar, Menu) -> Unit) {
    val w = Kloply.warna
    if (menu.isEmpty()) return
    JudulBagian(stringResource(R.string.uji_judul))
    Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
        if (uji.isEmpty()) {
            Text(stringResource(R.string.uji_ajak), Modifier.padding(horizontal = 20.dp, vertical = 10.dp), style = HurufKloply.kecil, color = w.teks2)
        }
        uji.forEach { u ->
            val m = menu.find { it.id == u.menuId }
            val resep = m?.diResep(bahan.id)
            // Selisih kurang dari ketelitian hasilnya sendiri dianggap sama.
            val sama = resep != null && abs(resep - u.rata) < 0.05
            Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(horizontal = 20.dp, vertical = 10.dp)) {
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(m?.nama ?: u.menu, style = HurufKloply.isi, color = w.teks)
                    Text(jumlah(u.rata, u.satuan), style = HurufKloply.angka, color = w.teks)
                }
                Text(
                    when {
                        sama -> stringResource(R.string.uji_sama)
                        resep != null -> stringResource(R.string.uji_resep, jumlah(resep, bahan.takar))
                        else -> stringResource(R.string.uji_belum_resep)
                    },
                    Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks2,
                )
                Text(
                    stringResource(R.string.uji_kapan, tanggal(u.saat.atZone(zona).toLocalDate()), u.isi.size),
                    style = HurufKloply.kecil, color = w.teks3,
                )
            }
            if (m != null && !sama && u.satuan == bahan.takar) {
                KananBawah { TombolTeks(stringResource(R.string.uji_pakai, jumlah(u.rata, u.satuan))) { onPakai(u, m) } }
            }
        }
        KananBawah { TombolTeks(stringResource(if (uji.isEmpty()) R.string.uji_mulai else R.string.uji_lagi), onClick = onMulai) }
    }
}

/** Tombol aksi di dalam kartu rata kanan (butir 22). Di huruf besar kalimatnya butuh seluruh lebar. */
@Composable
internal fun KananBawah(modifier: Modifier = Modifier, isi: @Composable () -> Unit) = FlowRow(
    modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = if (hurufBesar()) Arrangement.Start else Arrangement.End,
) { isi() }
