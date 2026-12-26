package app.kloply.layar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.kloply.Bahan
import app.kloply.Menu
import app.kloply.R
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.jumlah
import app.kloply.mesin.ribuan
import app.kloply.mesin.satuanBaku
import app.kloply.mesin.satuanSah
import app.kloply.mesin.satuanTampil
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianTeks
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.PilihanSatuan
import app.kloply.tema.PilihanTunggal
import app.kloply.tema.Segmen
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.hurufBesar
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private fun papanAngka(terakhir: Boolean) = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = if (terakhir) ImeAction.Done else ImeAction.Next)

/** 0,824 ditulis "82". */
internal fun bulatPersen(bagian: Double) = (bagian * 100).roundToInt()

/**
 * Resep untuk satu porsi atau sekali buat banyak, misalnya adonan roti atau seteko teh (01_mekanisme.md §4).
 * [tampak]: pilihannya selalu terlihat. Untuk minuman baru muncul setelah diminta.
 */
@Composable
internal fun TakaranUntuk(menu: Menu, tampak: Boolean, onHasil: (Double?) -> Unit) {
    val banyak = menu.hasil != null
    // Kembali ke "Satu porsi" tidak membuang jumlah jadi yang sudah ditulis.
    var isian by rememberSaveable(menu.id) { mutableStateOf(menu.hasil?.takeIf { it > 0 }?.let(::angka).orEmpty()) }
    val nilai = bacaAngka(isian)?.takeIf { it > 0 }
    if (tampak || banyak) {
        Segmen(
            listOf(stringResource(R.string.resep_satu_porsi), stringResource(R.string.resep_sekali_buat)), if (banyak) 1 else 0,
            { onHasil(if (it == 0) null else nilai ?: 0.0) }, Modifier.padding(top = 20.dp),
        )
    }
    AnimatedVisibility(banyak, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
        Column(Modifier.padding(top = 16.dp)) {
            IsianTeks(
                stringResource(R.string.resep_hasil), stringResource(R.string.resep_hasil_contoh), isian,
                { isian = it; onHasil(bacaAngka(it)?.takeIf { v -> v > 0 } ?: 0.0) }, papanAngka(true), Modifier,
            )
            Text(
                stringResource(if (isian.isNotBlank() && nilai == null) R.string.isi_salah else R.string.resep_hasil_ket, angka(1.5)), Modifier.padding(top = 8.dp),
                style = HurufKloply.kecil, color = if (isian.isNotBlank() && nilai == null) Kloply.warna.sedangTeks else Kloply.warna.teks3,
            )
        }
    }
}

/** Dua kolom bersebelahan; bertumpuk bila hurufnya besar. */
@Composable
private fun DuaKolom(modifier: Modifier, isi: @Composable (Modifier) -> Unit) {
    if (hurufBesar()) Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) { isi(Modifier.fillMaxWidth()) }
    else Row(modifier, verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(12.dp)) { isi(Modifier.weight(1f)) }
}

/** Isian "Takaran sendok". Berat satu sendok yang sudah pernah ditimbang dipakai lagi, jadi cukup menulis jumlah sendoknya. */
class IsianSendok(
    bahanId: String?,
    alat: String? = null,
    banyak: String = "",
    berat: String = "",
    pakai: String = "1",
    ulang: Boolean = false,
) {
    var bahanId by mutableStateOf(bahanId)
    var alat by mutableStateOf(alat)
    var banyak by mutableStateOf(banyak)
    var berat by mutableStateOf(berat)
    var pakai by mutableStateOf(pakai)
    /** Menimbang lagi walau beratnya sudah tersimpan. */
    var ulang by mutableStateOf(ulang)

    val alatAkhir get() = alat?.let(::satuanBaku)?.takeIf(::satuanSah)

    fun tersimpan(b: Bahan?): Double? = if (ulang) null else alatAkhir?.let { b?.ukuran?.get(it) }

    /** Isi satu sendok dalam satuan takar bahannya. */
    fun satu(b: Bahan?): Double? = tersimpan(b) ?: run {
        val n = bacaAngka(banyak)?.takeIf { it > 0 }
        val g = bacaAngka(berat)?.takeIf { it > 0 }
        if (n == null || g == null) null else g / n
    }

    val nilaiPakai get() = bacaAngka(pakai)?.takeIf { it > 0 }

    /** Dua angka di belakang koma sudah lebih teliti daripada timbangan dapur [D]. */
    fun hasil(b: Bahan?): Double? = satu(b)?.let { s -> nilaiPakai?.let { (s * it * 100).roundToLong() / 100.0 } }?.takeIf { it > 0 }

    companion object {
        val Penyimpan = listSaver<IsianSendok?, String?>(
            save = { i -> if (i == null) emptyList() else listOf(i.bahanId, i.alat, i.banyak, i.berat, i.pakai, i.ulang.toString()) },
            restore = { l -> if (l.isEmpty()) null else IsianSendok(l[0], l[1], l[2].orEmpty(), l[3].orEmpty(), l[4].orEmpty(), l[5].toBoolean()) },
        )
    }
}

private val alatDapur = listOf("sendok teh", "sendok makan", "centong", "gelas")

/** Mengubah "2 sendok" menjadi gram dengan sekali timbang. Tidak ada berat bawaan, karena tidak ada sumbernya (01_mekanisme.md §4). */
@Composable
fun LembarSendok(
    i: IsianSendok,
    bahan: List<Bahan>,
    sekaliBuat: Boolean,
    onTutup: () -> Unit,
    onPakai: (Bahan, Pair<String, Double>, Double) -> Unit,
) {
    val w = Kloply.warna
    var diminta by remember(i) { mutableStateOf(false) }
    val b = bahan.find { it.id == i.bahanId }
    val alat = i.alatAkhir
    val lama = i.tersimpan(b)
    val satu = i.satu(b)
    val hasil = i.hasil(b)
    val kurang = when {
        b == null -> R.string.kurang_bahan
        i.alat == null -> R.string.sendok_kurang_alat
        alat == null -> R.string.kurang_satuan_nama
        satu == null -> R.string.sendok_kurang_berat
        hasil == null -> R.string.sendok_kurang_pakai
        else -> null
    }
    Lembar(
        stringResource(R.string.sendok_judul), stringResource(R.string.sendok_ket), onTutup,
        kaki = {
            Kurangnya(kurang?.let { stringResource(it) }, diminta)
            TombolUtama(
                if (hasil != null && b != null) stringResource(R.string.sendok_pakai, jumlah(hasil, b.takar)) else stringResource(R.string.sendok_pakai_saja),
                Modifier.fillMaxWidth(), siap = kurang == null,
            ) { if (b != null && alat != null && satu != null && hasil != null) onPakai(b, alat to satu, hasil) else diminta = true }
        },
    ) {
        if (bahan.size > 1) {
            JudulIsian(stringResource(R.string.sendok_bahan))
            PilihanTunggal(bahan.map { it.nama }, b?.nama, { n -> i.bahanId = bahan.first { it.nama == n }.id; i.ulang = false })
        }
        JudulIsian(stringResource(R.string.sendok_alat))
        val pilihan = remember(b?.id) { (alatDapur + b?.ukuran.orEmpty().keys).distinct() }
        key(b?.id) { PilihanSatuan(pilihan, i.alat, { i.alat = it; i.ulang = false }) }
        if (b == null || alat == null) return@Lembar
        if (lama != null) {
            Text(stringResource(R.string.sendok_satu, satuanTampil(alat), jumlah(lama, b.takar)), Modifier.padding(top = 20.dp), style = HurufKloply.isi, color = w.teks)
            TombolTeks(stringResource(R.string.sendok_ulang), Modifier.offset(x = (-12).dp)) { i.ulang = true }
        } else {
            DuaKolom(Modifier.padding(top = 20.dp)) { m ->
                IsianTeks(stringResource(R.string.sendok_banyak, satuanTampil(alat, 2.0)), stringResource(R.string.sendok_banyak_contoh), i.banyak, { i.banyak = it }, papanAngka(false), m)
                IsianTeks(
                    stringResource(if (b.takar == "ml") R.string.sendok_isi_semua else R.string.sendok_berat_semua), stringResource(R.string.sendok_berat_contoh),
                    i.berat, { i.berat = it }, papanAngka(false), m,
                )
            }
            if (satu != null) {
                Text(
                    stringResource(R.string.sendok_satu, satuanTampil(alat), jumlah(satu, b.takar)), Modifier.padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
                    style = HurufKloply.kecil, color = w.teks2,
                )
            }
        }
        IsianTeks(
            stringResource(if (sekaliBuat) R.string.sendok_pakai_banyak else R.string.sendok_pakai_porsi, satuanTampil(alat, 2.0)), "1", i.pakai, { i.pakai = it }, papanAngka(true),
            Modifier.padding(top = 20.dp),
        )
    }
}

/** Sekali timbang sebelum dan sesudah dibersihkan. Bahan yang terpakai semua tidak perlu diisi. */
@Composable
internal fun HasilBersih(isian: IsianHarga) {
    val w = Kloply.warna
    val bersih = isian.bersih
    if (!isian.menimbang) {
        if (bersih != null) Text(stringResource(R.string.bersih_ada, bulatPersen(bersih)), Modifier.padding(top = 20.dp), style = HurufKloply.kecil, color = w.teks)
        FlowRow(Modifier.padding(top = if (bersih == null) 12.dp else 0.dp).offset(x = (-12).dp)) {
            TombolTeks(stringResource(if (bersih == null) R.string.bersih_buka else R.string.sendok_ulang)) { isian.menimbang = true }
            if (bersih != null) TombolTeks(stringResource(R.string.bersih_hapus)) { isian.bersih = null }
        }
        return
    }
    JudulIsian(stringResource(R.string.bersih_judul))
    Text(stringResource(R.string.bersih_ket), style = HurufKloply.kecil, color = w.teks2)
    DuaKolom(Modifier.padding(top = 12.dp)) { m ->
        IsianTeks(stringResource(R.string.bersih_sebelum), stringResource(R.string.bersih_sebelum_contoh, ribuan(1_000)), isian.sebelum, { isian.sebelum = it }, papanAngka(false), m)
        IsianTeks(stringResource(R.string.bersih_sesudah), stringResource(R.string.bersih_sesudah_contoh), isian.sesudah, { isian.sesudah = it }, papanAngka(true), m)
    }
    isian.hasilTimbang?.let {
        Text(
            stringResource(R.string.bersih_hasil, bulatPersen(it)), Modifier.padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
            style = HurufKloply.kecil, color = w.teks,
        )
    }
}
