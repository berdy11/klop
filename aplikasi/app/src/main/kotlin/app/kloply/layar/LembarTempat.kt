package app.kloply.layar

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.kloply.Bahan
import app.kloply.R
import app.kloply.mesin.awalBesar
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.PilihanSatuan
import app.kloply.tema.TombolUtama

/** Tempat simpan tiap bahan sebelum disimpan. [tempat]: yang sedang dicentang; null sebelum memilih. */
class IsianTempat(awal: Map<String, String>, tempat: String? = null) {
    val isi = mutableStateMapOf<String, String>().apply { putAll(awal) }
    var tempat by mutableStateOf(tempat)
        private set
    val tempatAkhir get() = rapi(tempat)
    private var ditulis: String? = null

    /** [tetap]: tempat yang sudah ada namanya. Selama namanya masih diketik, yang sudah dicentang mengikuti nama barunya. */
    fun pilih(t: String, tetap: List<String>) {
        tempat = t
        val baru = tempatAkhir
        if (t in tetap) ditulis = null
        else if (baru != null) {
            isi.filterValues { it == ditulis }.keys.forEach { isi[it] = baru }
            ditulis = baru
        }
    }

    private fun rapi(t: String?) = t?.trim()?.replace(Regex("\\s+"), " ")?.takeIf { it.isNotEmpty() }?.awalBesar()

    companion object {
        fun dari(bahan: List<Bahan>) = IsianTempat(bahan.mapNotNull { b -> b.tempat?.let { b.id to it } }.toMap())

        val Penyimpan = listSaver<IsianTempat?, String?>(
            save = { i -> if (i == null) emptyList() else listOf(i.tempat) + i.isi.flatMap { (k, v) -> listOf(k, v) } },
            restore = { l -> if (l.isEmpty()) null else IsianTempat(l.drop(1).chunked(2).associate { it[0]!! to it[1]!! }, l[0]) },
        )
    }
}

/**
 * Menentukan bahan mana disimpan di mana, satu tempat sekaligus, supaya saat menghitung tidak bolak-balik
 * (01_mekanisme.md §7). Pilih tempatnya, lalu centang semua yang ada di sana.
 */
@Composable
fun LembarTempat(i: IsianTempat, bahan: List<Bahan>, dipakai: List<String>, onTutup: () -> Unit, onSimpan: () -> Unit) {
    val w = Kloply.warna
    var diminta by remember(i) { mutableStateOf(false) }
    val tempat = i.tempatAkhir
    val bawaan = stringArrayResource(R.array.tempat_bawaan).toList()
    Lembar(
        stringResource(R.string.tempat_judul), stringResource(R.string.tempat_ket), onTutup,
        kaki = {
            Kurangnya(if (tempat == null && i.isi.isEmpty()) stringResource(R.string.tempat_kurang) else null, diminta)
            TombolUtama(stringResource(R.string.umum_simpan), Modifier.fillMaxWidth(), siap = tempat != null || i.isi.isNotEmpty()) {
                if (tempat == null && i.isi.isEmpty()) diminta = true else onSimpan()
            }
        },
    ) {
        JudulIsian(stringResource(R.string.tempat_mana))
        val tetap = remember(dipakai) { (dipakai + bawaan).distinct() }
        PilihanSatuan(
            tetap, i.tempat, { i.pilih(it, tetap) }, lain = stringResource(R.string.isi_tempat_lain),
            namaLain = stringResource(R.string.tempat_nama), contohLain = stringResource(R.string.lain_tempat_contoh),
        )
        if (tempat == null) return@Lembar
        JudulIsian(stringResource(R.string.tempat_isi, tempat))
        Column {
            bahan.forEach { b ->
                val di = i.isi[b.id]
                BarisCentang(b.nama, di?.takeIf { it != tempat }?.let { stringResource(R.string.tempat_sekarang, it) }, di == tempat) {
                    if (it) i.isi[b.id] = tempat else i.isi.remove(b.id)
                }
            }
        }
        Text(stringResource(R.string.tempat_sisa), Modifier.padding(top = 12.dp), style = HurufKloply.keterangan, color = w.teks3)
    }
}

/** Baris yang bisa dicentang lebih dari satu. Seluruh barisnya bisa diketuk. */
@Composable
internal fun BarisCentang(nama: String, keterangan: String?, aktif: Boolean, modifier: Modifier = Modifier, onUbah: (Boolean) -> Unit) {
    val w = Kloply.warna
    val getar = LocalHapticFeedback.current
    Row(
        modifier.fillMaxWidth().toggleable(aktif, role = Role.Checkbox) { getar.performHapticFeedback(HapticFeedbackType.SegmentTick); onUbah(it) }.heightIn(min = 52.dp).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(nama, style = HurufKloply.isi, color = w.teks)
            if (keterangan != null) Text(keterangan, style = HurufKloply.keterangan, color = w.teks3)
        }
        Box(
            Modifier.size(24.dp).background(if (aktif) w.aksen else w.kartu, SudutCentang).border(1.5.dp, if (aktif) w.aksen else w.garisIsian, SudutCentang),
            contentAlignment = Alignment.Center,
        ) { if (aktif) Icon(painterResource(R.drawable.ic_centang), null, Modifier.size(16.dp), tint = w.diAtasAksen) }
    }
}

private val SudutCentang = RoundedCornerShape(7.dp)
