package app.kloply.layar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kloply.BelanjaRutin
import app.kloply.BukuCatatan
import app.kloply.R
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.uang
import app.kloply.mesin.satuanTampil
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianLangkah
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.TombolIkon
import app.kloply.tema.TombolUtama
import java.time.LocalDate
import kotlin.math.roundToLong

/** Satu belanja yang siap dicatat. [harga]: per satuan, dari belanja terakhir. */
class RutinSiap(val rutin: BelanjaRutin, val jumlah: Double, val harga: Double)

/** Belanja rutin dengan jumlah dan harga dari belanja terakhirnya, jadi isian bawaannya mengikuti kebiasaan terbaru. */
fun siapkanRutin(rutin: List<BelanjaRutin>, buku: BukuCatatan): List<RutinSiap> = rutin.map { r ->
    val akhir = buku.belanjaTerakhir(r.nama, r.satuan)
    RutinSiap(r, akhir?.jumlah ?: r.jumlah, if (akhir == null) r.nilaiRp / r.jumlah else akhir.nilaiRp!! / akhir.jumlah)
}

/** Isian belanja rutin. Semuanya tercentang dari awal; yang tidak dibeli tinggal dilepas. */
class IsianRutin(tanggal: LocalDate? = null, lepas: List<String> = emptyList(), jumlah: Map<String, String> = emptyMap()) {
    var tanggal by mutableStateOf(tanggal)
    private val dilepas = mutableStateMapOf<String, Unit>().apply { lepas.forEach { put(it, Unit) } }
    private val teks = mutableStateMapOf<String, String>().apply { putAll(jumlah) }

    val berubah get() = tanggal != null || dilepas.isNotEmpty() || teks.isNotEmpty()

    fun dibeli(r: RutinSiap) = r.rutin.id !in dilepas
    fun centang(r: RutinSiap, ya: Boolean) { if (ya) dilepas.remove(r.rutin.id) else dilepas[r.rutin.id] = Unit }
    fun teks(r: RutinSiap) = teks[r.rutin.id] ?: angka(r.jumlah)
    fun tulis(r: RutinSiap, t: String) { teks[r.rutin.id] = t }
    fun nilai(r: RutinSiap): Double? = bacaAngka(teks(r))?.takeIf { it > 0 }
    fun total(r: RutinSiap): Long? = nilai(r)?.let { (it * r.harga).roundToLong() }

    companion object {
        val Penyimpan = listSaver<IsianRutin?, String?>(
            save = { i -> if (i == null) emptyList() else listOf(i.tanggal?.toString(), i.dilepas.size.toString()) + i.dilepas.keys + i.teks.flatMap { (k, v) -> listOf(k, v) } },
            restore = { l ->
                if (l.isEmpty()) null else l[1]!!.toInt().let { n ->
                    IsianRutin(l[0]?.let(LocalDate::parse), l.subList(2, 2 + n).map { it!! }, l.drop(2 + n).chunked(2).associate { it[0]!! to it[1]!! })
                }
            },
        )
    }
}

@Composable
fun LembarRutin(i: IsianRutin, rutin: List<RutinSiap>, hariIni: LocalDate, onTutup: () -> Unit, onKeluarkan: (RutinSiap) -> Unit, onSimpan: () -> Unit) {
    val w = Kloply.warna
    var diminta by remember(i) { mutableStateOf(false) }
    val dibeli = rutin.filter(i::dibeli)
    val kurang = if (dibeli.isEmpty()) R.string.rutin_kurang else if (dibeli.any { i.nilai(it) == null }) R.string.kurang_jumlah else null
    Lembar(
        stringResource(R.string.rutin_judul), stringResource(R.string.rutin_ket), onTutup,
        kaki = {
            Kurangnya(kurang?.let { stringResource(it, angka(1.5)) }, diminta)
            TombolUtama(
                if (kurang == null) stringResource(R.string.catat_simpan_total, uang(dibeli.sumOf { i.total(it) ?: 0 })) else stringResource(R.string.umum_simpan),
                Modifier.fillMaxWidth(), siap = kurang == null,
            ) { if (kurang == null) onSimpan() else diminta = true }
        },
    ) {
        Column(Modifier.padding(top = 12.dp)) {
            rutin.forEach { r ->
                val beli = i.dibeli(r)
                BarisCentang(r.rutin.nama, if (beli) i.total(r)?.let(::uang) else stringResource(R.string.rutin_lewati), beli) { i.centang(r, it) }
                AnimatedVisibility(beli) {
                    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IsianLangkah(
                            i.teks(r), { i.tulis(r, it) }, stringResource(R.string.resep_takaran, r.rutin.nama, satuanTampil(r.rutin.satuan, 2.0)), r.rutin.satuan,
                            stringResource(R.string.resep_kurangi, r.rutin.nama), stringResource(R.string.resep_tambahkan, r.rutin.nama),
                            { arah -> i.tulis(r, angka(maxOf(1.0, (i.nilai(r) ?: 0.0) + arah))) }, Modifier.weight(1f), bisaKurang = (i.nilai(r) ?: 0.0) > 1,
                        )
                        TombolIkon(R.drawable.ic_hapus, stringResource(R.string.rutin_keluarkan, r.rutin.nama)) { onKeluarkan(r) }
                    }
                }
            }
        }
        PilihTanggal(i.tanggal ?: hariIni, hariIni) { i.tanggal = it }
        Text(stringResource(R.string.rutin_harga), Modifier.padding(top = 16.dp), style = HurufKloply.kecil, color = w.teks3)
    }
}
