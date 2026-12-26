package app.kloply.layar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import app.kloply.R
import app.kloply.mesin.Negara
import app.kloply.namaNegara
import app.kloply.sebutNegara
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianTeks
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import java.text.Collator
import java.text.Normalizer
import java.util.Locale

/** "Indonesia, Rp" dalam bahasa yang sedang tampil. */
@Composable
internal fun sebutNegara(g: Negara): String = sebutNegara(g, LocalConfiguration.current.locales[0])

/** Satu baris di daftar. [kunci]: semua tulisan yang bisa dicari, tanpa huruf besar dan aksen. */
internal class PilihanNegara(val negara: Negara, val nama: String, val kunci: List<String>)

private fun polos(t: String) = Normalizer.normalize(t, Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "").lowercase(Locale.ROOT).replace('ı', 'i').trim()

/** Yang sedang dipakai di atas, lalu menurut abjad bahasanya. [mataUang] terisi: hanya negara dengan mata uang itu. */
internal fun daftarNegara(kini: Negara, l: Locale, mataUang: String?): List<PilihanNegara> {
    val abjad = Collator.getInstance(l)
    return Negara.semua.values.filter { mataUang == null || it.mataUang.kode == mataUang }
        .map { g -> namaNegara(g, l).let { n -> PilihanNegara(g, n, listOf(n, namaNegara(g, Locale.ENGLISH), g.kode, g.mataUang.kode, g.simbol).map(::polos)) } }
        .sortedWith(compareBy<PilihanNegara> { it.negara != kini }.thenBy(abjad) { it.nama })
}

/** Nama yang diawali tulisannya didahulukan, lalu yang memuatnya. Kode dan mata uang cukup awalnya. */
internal fun cariNegara(semua: List<PilihanNegara>, tulisan: String): List<PilihanNegara> {
    val t = polos(tulisan)
    if (t.isEmpty()) return semua
    fun nilai(p: PilihanNegara) = when {
        p.kunci.any { it == t } || p.kunci.take(2).any { it.startsWith(t) } -> 0
        p.kunci.drop(2).any { it.startsWith(t) } -> 1
        p.kunci.take(2).any { t in it } -> 2
        else -> null
    }
    return semua.mapNotNull { p -> nilai(p)?.let { it to p } }.sortedBy { it.first }.map { it.second }
}

private const val PERLU_CARI = 8

/** [terkunci]: sudah ada uang yang tersimpan, jadi mata uangnya tetap. */
@Composable
internal fun LembarNegara(kini: Negara, terkunci: Boolean, onTutup: () -> Unit, onPilih: (Negara) -> Unit) {
    val w = Kloply.warna
    val l = LocalConfiguration.current.locales[0]
    val semua = remember(kini, l, terkunci) { daftarNegara(kini, l, kini.mataUang.kode.takeIf { terkunci }) }
    var cari by rememberSaveable { mutableStateOf("") }
    val tampil = remember(semua, cari) { cariNegara(semua, cari) }
    Lembar(stringResource(R.string.negara_judul), stringResource(R.string.negara_ket), onTutup) {
        // Semuanya ikut tergulir, supaya daftarnya tetap kebagian tempat saat hurufnya besar atau papan ketiknya terbuka.
        // Tingginya tetap selama mencari, supaya barisnya tidak lompat turun saat hasilnya tinggal sedikit.
        LazyColumn(if (semua.size > PERLU_CARI) Modifier.fillMaxSize() else Modifier.fillMaxWidth(), contentPadding = PaddingValues(bottom = 24.dp)) {
            if (terkunci) item("terkunci") {
                Column(Modifier.padding(top = 4.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.negara_terkunci, kini.mataUang.kode), style = HurufKloply.kecil, color = w.teks)
                    Text(stringResource(R.string.negara_mulai_baru), style = HurufKloply.kecil, color = w.teks2)
                }
            }
            if (semua.size > PERLU_CARI) item("cari") {
                IsianTeks(
                    stringResource(R.string.negara_cari), stringResource(R.string.negara_cari_contoh, kini.mataUang.kode), cari, { cari = it },
                    KeyboardOptions(KeyboardCapitalization.Words, autoCorrectEnabled = false, imeAction = ImeAction.Search), Modifier.padding(top = 4.dp, bottom = 8.dp),
                )
            }
            if (tampil.isEmpty()) item("kosong") { Text(stringResource(R.string.negara_tak_ada), Modifier.padding(vertical = 16.dp), style = HurufKloply.kecil, color = w.teks2) }
            items(tampil, { it.negara.kode }) { p -> BarisNegara(p, p.negara == kini) { onPilih(p.negara) } }
        }
    }
}

@Composable
private fun BarisNegara(p: PilihanNegara, dipakai: Boolean, onPilih: () -> Unit) {
    val w = Kloply.warna
    Row(
        Modifier.fillMaxWidth().selectable(dipakai, role = Role.RadioButton, onClick = onPilih).heightIn(min = 56.dp).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(p.nama, Modifier.weight(1f), style = if (dipakai) HurufKloply.label else HurufKloply.isi, color = w.teks)
        Text(p.negara.simbolJelas, style = HurufKloply.kecil, color = w.teks3)
        if (dipakai) Icon(painterResource(R.drawable.ic_centang), null, Modifier.size(20.dp), tint = w.teksAksen)
    }
}
