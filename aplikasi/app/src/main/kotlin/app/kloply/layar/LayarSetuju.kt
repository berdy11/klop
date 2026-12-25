package app.kloply.layar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.BahanHitung
import app.kloply.PilihanLink
import app.kloply.R
import app.kloply.mesin.terlaluBanyak
import app.kloply.mesin.waktu
import app.kloply.teksBanyak
import app.kloply.tema.BilahSub
import app.kloply.tema.HurufKloply
import app.kloply.tema.JudulBagian
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.PilihanTunggal
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolUtama
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi
import java.time.LocalDate
import java.time.ZoneId

/**
 * Hitungan karyawan diperiksa pemilik sebelum masuk laporan. Yang janggal di atas, lalu yang belum dihitung. Bila lebih dari
 * satu orang mengisi link yang sama, angka yang berbeda dipilih satu per satu tanpa pilihan awal.
 */
@Composable
fun LayarSetuju(
    p: PilihanLink,
    zona: ZoneId,
    /** Hari penjualan terakhir yang mungkin sudah mengurangi stok ini; yang pertama pilihan awal. */
    pilihan: List<LocalDate>,
    hariIni: LocalDate,
    /** Batas hitungan terakhir. */
    terakhir: LocalDate?,
    proses: Boolean,
    onKembali: () -> Unit,
    onSetujui: (Map<Int, Int>, LocalDate) -> Unit,
    onUlang: () -> Unit,
) {
    val w = Kloply.warna
    val samping = sisi()
    val teks = LocalResources.current
    val nama = remember(p, teks) { sebutPengirim(teks, p.kiriman) }
    val banyak = p.kiriman.size > 1
    // Karyawan mengirim perbaikan selagi layar ini terbuka: angkanya langsung yang baru, dan pilihannya diulang.
    val awal = remember { p.kiriman }
    var sampai by rememberSaveable(pilihan) { mutableStateOf(pilihan.first()) }
    var pilih by rememberSaveable(p.kiriman.hashCode()) { mutableStateOf(IntArray(p.beda.size) { BELUM }) }
    var diminta by remember { mutableStateOf(false) }
    val dipilih = p.beda.indices.filter { pilih[it] != BELUM }.associate { p.beda[it] to pilih[it] }
    val belum = p.belumDipilih(dipilih)
    val siap = belum == 0 && p.terisi > 0
    val kosong = p.link.bahan.size - p.terisi
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), onKembali) {
            Text(
                judulKiriman(p.kiriman), Modifier.weight(1f).semantics { heading() },
                style = HurufKloply.layar, color = w.teks, maxLines = 2,
            )
        }
        Column(
            Modifier.weight(1f).pudarBawah().verticalScroll(rememberScrollState()).padding(start = samping, end = samping, top = 8.dp, bottom = 32.dp),
        ) {
            Text(stringResource(R.string.isi_sudah, p.terisi, p.link.bahan.size), style = HurufKloply.angka, color = w.teks)
            Text(
                listOfNotNull(
                    if (banyak) stringResource(R.string.setuju_info_banyak, sebutNama(teks, nama))
                    else stringResource(R.string.setuju_info, waktu(p.kiriman.single().saat.atZone(zona))),
                    if (kosong > 0) teksBanyak(R.plurals.setuju_kosong, kosong) else null,
                ).joinToString("\n"),
                Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = w.teks2,
            )
            if (banyak) {
                Text(
                    p.kiriman.mapIndexed { i, k -> k.jumlah.count { it != null }.let { n -> pluralStringResource(R.plurals.setuju_saat, n, nama[i], waktu(k.saat.atZone(zona)), n) } }.joinToString("\n"),
                    Modifier.padding(top = 8.dp), style = HurufKloply.keterangan, color = w.teks3,
                )
            }
            BatasPenjualan(
                pilihan, sampai, hariIni, sampai == terakhir, p.kiriman.maxOf { it.saat }.atZone(zona).toLocalDate(), R.string.setuju_ganti,
            ) { sampai = it }
            if (p.beda.isNotEmpty()) {
                JudulBagian(stringResource(R.string.setuju_beda))
                Text(stringResource(R.string.setuju_semua), Modifier.padding(bottom = 8.dp), style = HurufKloply.kecil, color = w.teks2)
                val semua = nama.indices.firstOrNull { n -> pilih.all { it == n } }
                PilihanTunggal(nama, semua?.let { nama[it] }, { x ->
                    val n = nama.indexOf(x)
                    // Yang tidak dihitung orang ini tetap dipilih satu per satu.
                    pilih = IntArray(pilih.size) { i -> if (p.kiriman[n].jumlah[p.beda[i]] == null) pilih[i] else n }
                })
                Column(Modifier.padding(top = 16.dp).fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
                    p.beda.forEachIndexed { i, b ->
                        BarisPilih(p, b, nama, pilih[i].takeIf { it != BELUM }) { n -> pilih = pilih.copyOf().also { it[i] = n } }
                    }
                }
            }
            val lainnya = p.link.bahan.indices.filter { it !in p.beda }.map { p.link.bahan[it] to p.pakai(it, dipilih)?.jumlah?.get(it) }
            if (lainnya.isNotEmpty()) {
                if (p.beda.isNotEmpty()) JudulBagian(stringResource(R.string.setuju_lainnya))
                Column(Modifier.padding(top = if (p.beda.isEmpty()) 24.dp else 0.dp).fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
                    lainnya.sortedBy { (b, x) -> if (x == null) 1 else if (terlaluBanyak(x, b.hitunganLalu)) 0 else 2 }.forEach { (b, x) -> BarisSetuju(b, x) }
                }
            }
        }
        KakiLayar {
            // Di dekat tombolnya, supaya terlihat walau layarnya sudah digulir ke bawah.
            if (p.kiriman != awal) {
                Text(
                    stringResource(R.string.setuju_baru), Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                    style = HurufKloply.kecil, color = w.sedangTeks, textAlign = TextAlign.Center,
                )
            }
            Kurangnya(
                when {
                    p.terisi == 0 -> stringResource(R.string.setuju_tanpa_isi)
                    belum > 0 -> teksBanyak(R.plurals.setuju_kurang, belum)
                    else -> null
                },
                diminta,
            )
            TombolUtama(stringResource(R.string.setuju_tombol), Modifier.fillMaxWidth(), siap = siap, proses = proses) {
                if (!siap) diminta = true else if (!proses) onSetujui(dipilih, sampai)
            }
            TombolKedua(stringResource(R.string.setuju_ulang), Modifier.fillMaxWidth(), onClick = onUlang)
        }
    }
}

private const val BELUM = -1

@Composable
private fun BarisSetuju(b: BahanHitung, nilai: Double?) {
    val w = Kloply.warna
    val tumpuk = hurufBesar()
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.heightIn(min = 56.dp).padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(b.nama, style = HurufKloply.isi, color = w.teks)
            if (tumpuk) NilaiBahan(b, nilai)
            Jauh(b, nilai)
        }
        if (!tumpuk) NilaiBahan(b, nilai)
    }
}

/** Satu bahan yang angkanya berbeda. Angka lalunya ikut ditulis sebagai pembanding. */
@Composable
private fun BarisPilih(p: PilihanLink, bahan: Int, nama: List<String>, terpilih: Int?, onPilih: (Int) -> Unit) {
    val w = Kloply.warna
    val b = p.link.bahan[bahan]
    val isi = p.kiriman.indices.filter { p.kiriman[it].jumlah[bahan] != null }
    val sebutan = isi.associateWith { "${nama[it]}: ${jumlahKemasan(p.kiriman[it].jumlah[bahan]!!, b)}" }
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Text(b.nama, style = HurufKloply.isi, color = w.teks)
        b.hitunganLalu?.let {
            Text(stringResource(R.string.setuju_lalu, jumlahKemasan(it, b)), Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks3)
        }
        PilihanTunggal(
            sebutan.values.toList(), sebutan[terpilih], { x -> onPilih(sebutan.entries.first { it.value == x }.key) }, Modifier.padding(top = 8.dp),
        )
        Jauh(b, terpilih?.let { p.kiriman[it].jumlah[bahan] })
    }
}

@Composable
private fun Jauh(b: BahanHitung, nilai: Double?) {
    val lalu = b.hitunganLalu
    if (nilai != null && lalu != null && terlaluBanyak(nilai, lalu)) {
        Text(
            stringResource(R.string.setuju_jauh, jumlahKemasan(lalu, b)), Modifier.padding(top = 2.dp),
            style = HurufKloply.kecil, color = Kloply.warna.sedangTeks,
        )
    }
}
