package app.kloply.layar

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.BahanHitung
import app.kloply.PilihAngka
import app.kloply.PilihanLink
import app.kloply.R
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.satuanTampil
import app.kloply.mesin.terlaluBanyak
import app.kloply.mesin.waktu
import app.kloply.teksBanyak
import app.kloply.tema.BilahSub
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianLangkah
import app.kloply.tema.JudulBagian
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.LembarUntuk
import app.kloply.tema.Panah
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
    onSetujui: (Map<Int, PilihAngka>, LocalDate) -> Unit,
    onUlang: () -> Unit,
    /** Null bila usahanya hanya punya satu tempat. */
    cabang: String? = null,
) {
    val w = Kloply.warna
    val samping = sisi()
    val teks = LocalResources.current
    val nama = remember(p, teks) { sebutPengirim(teks, p.kiriman) }
    val banyak = p.kiriman.size > 1
    // Karyawan mengirim perbaikan selagi layar ini terbuka: angkanya langsung yang baru, dan pilihannya diulang.
    val awal = remember { p.kiriman }
    var sampai by rememberSaveable(pilihan) { mutableStateOf(pilihan.first()) }
    var pilih by rememberSaveable(p.kiriman.hashCode(), stateSaver = PilihAngka.Penyimpan) { mutableStateOf(emptyMap<Int, PilihAngka>()) }
    var membetulkan by rememberSaveable(p.kiriman.hashCode()) { mutableStateOf<Int?>(null) }
    var ketikan by rememberSaveable { mutableStateOf("") }
    var diminta by remember { mutableStateOf(false) }
    val terisi = p.terisi(pilih)
    val belum = p.belumDipilih(pilih)
    val siap = belum == 0 && terisi > 0
    val kosong = p.link.bahan.size - terisi

    fun betulkan(bahan: Int) {
        ketikan = p.nilai(bahan, pilih)?.let(::angka).orEmpty()
        membetulkan = bahan
    }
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
            if (cabang != null) Text(stringResource(R.string.cabang_di, cabang), Modifier.padding(bottom = 4.dp), style = HurufKloply.kecil, color = w.teks2)
            Text(stringResource(R.string.isi_sudah, terisi, p.link.bahan.size), style = HurufKloply.label, color = w.teks)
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
                Text(stringResource(R.string.setuju_beda_ket), Modifier.padding(bottom = 16.dp), style = HurufKloply.kecil, color = w.teks2)
                Text(stringResource(R.string.setuju_semua), Modifier.padding(bottom = 8.dp), style = HurufKloply.kecil, color = w.teks2)
                val semua = nama.indices.firstOrNull { n -> p.beda.all { pilih[it] == PilihAngka.Dari(n) } }
                PilihanTunggal(nama, semua?.let { nama[it] }, { x ->
                    val n = nama.indexOf(x)
                    // Yang tidak dihitung orang ini tetap dipilih satu per satu.
                    pilih = pilih + p.beda.filter { p.kiriman[n].jumlah[it] != null }.associateWith { PilihAngka.Dari(n) }
                })
                Column(Modifier.padding(top = 16.dp).fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
                    p.beda.forEach { b -> BarisPilih(p, b, nama, pilih, { betulkan(b) }) { pilih = pilih + (b to it) } }
                }
            }
            // Urutannya menurut angka karyawan, supaya barisnya tidak berpindah saat dibetulkan.
            val lainnya = p.link.bahan.indices.filter { it !in p.beda }
                .sortedBy { i -> p.asli(i).let { x -> if (x == null) 1 else if (terlaluBanyak(x, p.link.bahan[i].hitunganLalu)) 0 else 2 } }
            if (lainnya.isNotEmpty()) {
                if (p.beda.isNotEmpty()) JudulBagian(stringResource(R.string.setuju_lainnya))
                Text(
                    stringResource(R.string.setuju_betulkan_ket), Modifier.padding(top = if (p.beda.isEmpty()) 24.dp else 0.dp, bottom = 12.dp),
                    style = HurufKloply.kecil, color = w.teks2,
                )
                Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                    lainnya.forEach { i -> BarisSetuju(p.link.bahan[i], p.nilai(i, pilih), p.asli(i)) { betulkan(i) } }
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
                    terisi == 0 -> stringResource(R.string.setuju_tanpa_isi)
                    belum > 0 -> teksBanyak(R.plurals.setuju_kurang, belum)
                    else -> null
                },
                diminta,
            )
            TombolUtama(stringResource(R.string.setuju_tombol), Modifier.fillMaxWidth(), siap = siap, proses = proses) {
                if (!siap) diminta = true else if (!proses) onSetujui(pilih, sampai)
            }
            TombolKedua(stringResource(R.string.setuju_ulang), Modifier.fillMaxWidth(), onClick = onUlang)
        }
    }

    LembarUntuk(membetulkan) { i ->
        LembarBetulkan(
            p.link.bahan[i], p.asli(i), if (i in p.beda) null else pilih[i], i in p.beda, ketikan, { ketikan = it }, { membetulkan = null },
            onKembalikan = {
                pilih = pilih - i
                membetulkan = null
            },
        ) { x ->
            // Angka yang sama dengan hitungan karyawan bukan pembetulan.
            pilih = if (x == p.asli(i)) pilih - i else pilih + (i to PilihAngka.Ditulis(x))
            membetulkan = null
        }
    }
}

/** Pemilik membetulkan angka yang jelas salah ketik, tanpa meminta karyawan menghitung ulang. */
@Composable
private fun LembarBetulkan(
    b: BahanHitung,
    asli: Double?,
    /** Terisi bila sudah pernah dibetulkan. */
    lama: PilihAngka?,
    /** Angka karyawannya berbeda-beda dan sudah terlihat di layar. */
    beda: Boolean,
    teks: String,
    onUbah: (String) -> Unit,
    onTutup: () -> Unit,
    onKembalikan: () -> Unit,
    onSimpan: (Double) -> Unit,
) {
    val w = Kloply.warna
    val x = bacaAngka(teks)
    var diminta by remember { mutableStateOf(false) }
    Lembar(
        b.nama,
        listOfNotNull(
            when {
                beda -> null
                asli == null -> stringResource(R.string.setuju_angka_kosong)
                else -> stringResource(R.string.setuju_angka_karyawan, jumlahKemasan(asli, b))
            },
            b.hitunganLalu?.let { stringResource(R.string.setuju_lalu, jumlahKemasan(it, b)) },
        ).joinToString("\n").ifEmpty { null },
        onTutup,
        kaki = {
            Kurangnya(if (x == null) stringResource(if (teks.isBlank()) R.string.setuju_isi_angka else R.string.isi_salah, angka(1.5)) else null, diminta)
            TombolUtama(stringResource(R.string.setuju_pakai), Modifier.fillMaxWidth(), siap = x != null) { if (x == null) diminta = true else onSimpan(x) }
            if (lama != null) {
                TombolKedua(
                    if (asli == null) stringResource(R.string.setuju_kosongkan) else stringResource(R.string.setuju_kembalikan, jumlahKemasan(asli, b)),
                    Modifier.fillMaxWidth(), onClick = onKembalikan,
                )
            }
        },
    ) {
        IsianLangkah(
            teks, onUbah, stringResource(R.string.isi_jumlah, b.nama, satuanTampil(b.kemasan, 2.0)), b.kemasan, stringResource(R.string.resep_kurangi, b.nama),
            stringResource(R.string.resep_tambahkan, b.nama), { onUbah(angka(maxOf(0.0, (x ?: 0.0) + it))) }, Modifier.padding(top = 20.dp).fillMaxWidth(),
            bisaKurang = (x ?: 0.0) > 0, terakhir = true,
        )
        if (x != null && b.hitunganLalu != null && terlaluBanyak(x, b.hitunganLalu)) {
            Text(stringResource(R.string.setuju_jauh_lalu), Modifier.padding(top = 12.dp), style = HurufKloply.kecil, color = w.sedangTeks)
        }
    }
}

@Composable
private fun BarisSetuju(b: BahanHitung, nilai: Double?, asli: Double?, onBetulkan: () -> Unit) {
    val w = Kloply.warna
    val tumpuk = hurufBesar()
    Row(
        Modifier.fillMaxWidth().clickable(onClickLabel = stringResource(R.string.setuju_betulkan), role = Role.Button, onClick = onBetulkan)
            .heightIn(min = 56.dp).padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(b.nama, style = HurufKloply.isi, color = w.teks)
            if (tumpuk) NilaiBahan(b, nilai)
            if (nilai != asli) Text(
                if (asli == null) stringResource(R.string.setuju_ditulis) else stringResource(R.string.setuju_dibetulkan, jumlahKemasan(asli, b)),
                Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks2,
            )
            Jauh(b, nilai)
        }
        if (!tumpuk) NilaiBahan(b, nilai)
        Panah()
    }
}

/** Satu bahan yang angkanya berbeda. Angka lalunya ikut ditulis sebagai pembanding. */
@Composable
private fun BarisPilih(
    p: PilihanLink, bahan: Int, nama: List<String>, pilih: Map<Int, PilihAngka>, onTulis: () -> Unit, onPilih: (PilihAngka) -> Unit,
) {
    val w = Kloply.warna
    val b = p.link.bahan[bahan]
    val terpilih = pilih[bahan]
    val isi = p.kiriman.indices.filter { p.kiriman[it].jumlah[bahan] != null }
    val ditulis = (terpilih as? PilihAngka.Ditulis)?.let { stringResource(R.string.setuju_angkamu, jumlahKemasan(it.jumlah, b)) }
    val tulis = ditulis ?: stringResource(R.string.setuju_tulis)
    val sebutan = isi.associate<Int, PilihAngka, String> { PilihAngka.Dari(it) to "${nama[it]}: ${jumlahKemasan(p.kiriman[it].jumlah[bahan]!!, b)}" } +
        (PilihAngka.Dijumlah to stringResource(R.string.setuju_dijumlah, jumlahKemasan(p.dijumlah(bahan), b)))
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Text(b.nama, style = HurufKloply.label, color = w.teks)
        b.hitunganLalu?.let {
            Text(stringResource(R.string.setuju_lalu, jumlahKemasan(it, b)), Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks3)
        }
        PilihanTunggal(
            sebutan.values.toList() + tulis, ditulis ?: sebutan[terpilih],
            { x -> if (x == tulis) onTulis() else onPilih(sebutan.entries.first { it.value == x }.key) }, Modifier.padding(top = 8.dp),
        )
        Jauh(b, p.nilai(bahan, pilih))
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
