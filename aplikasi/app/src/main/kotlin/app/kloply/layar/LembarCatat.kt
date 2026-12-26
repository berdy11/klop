package app.kloply.layar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.PilihanCepat
import app.kloply.R
import app.kloply.mesin.NilaiHarga
import app.kloply.mesin.angka
import app.kloply.mesin.hurufKecil
import app.kloply.mesin.koma
import app.kloply.mesin.nilaiHarga
import app.kloply.mesin.satuanTampil
import app.kloply.mesin.setara
import app.kloply.mesin.uang
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianTeks
import app.kloply.tema.IsianUang
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.LokalSempit
import app.kloply.tema.PengaturJumlah
import app.kloply.tema.PilihanCari
import app.kloply.tema.PilihanSatuan
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.goyang
import java.time.LocalDate
import kotlin.math.roundToLong

internal val satuanUmum = listOf("pak", "kg", "liter", "botol", "butir", "ikat")

@Composable
fun LembarCatat(
    b: Borang,
    pilihan: List<PilihanCepat>,
    /** Yang sudah tersimpan lewat "Simpan, lalu catat lagi". */
    tercatat: List<String>,
    onTutup: () -> Unit,
    onSimpan: () -> Unit,
    onLagi: () -> Unit = {},
    /** Dibuka dari rincian satu bahan: bahannya sudah pasti, dan tertulis ke mana catatannya masuk. */
    untuk: String? = null,
    onHapus: (() -> Unit)? = null,
    /** Tanggal catatannya sebelum diubah, dan hari ini. Null: tanggalnya tidak bisa dipilih. */
    tanggal: Pair<LocalDate, LocalDate>? = null,
    /** Bahan ini sudah ada di belanja rutin. Null: tidak ditawarkan. */
    sudahRutin: ((String, String) -> Boolean)? = null,
    /** Beralih dari belanja ke bahan yang dikembalikan. Null: tidak ditawarkan. */
    onRetur: (() -> Unit)? = null,
) {
    val w = Kloply.warna
    val kurang = b.kurang
    var diminta by remember(b) { mutableStateOf(false) }
    val jenis = stringResource(b.jenis.nama)
    Lembar(
        when {
            b.ubahId != null || untuk != null -> b.namaAkhir
            b.belanja -> stringResource(R.string.belanja_judul)
            b.jenis.terbuang -> stringResource(R.string.terbuang_judul, jenis.hurufKecil())
            else -> stringResource(R.string.dipakai_judul, jenis.hurufKecil())
        },
        when {
            untuk != null -> "$jenis. $untuk"
            b.ubahId != null -> if (b.jenis.terbuang) stringResource(R.string.catat_terbuang_jenis, jenis.hurufKecil()) else jenis
            b.belanja -> null
            b.jenis.terbuang -> stringResource(R.string.catat_terbuang_ket)
            b.jenis.pemasok -> stringResource(R.string.catat_retur_ket)
            else -> stringResource(R.string.catat_dipakai_ket)
        },
        onTutup,
        kaki = {
            if (kurang != null) {
                Text(
                    stringResource(
                        when (kurang) {
                            Kurang.BAHAN -> R.string.kurang_bahan
                            Kurang.NAMA -> R.string.kurang_nama
                            Kurang.SATUAN -> R.string.kurang_satuan
                            Kurang.JUMLAH -> R.string.kurang_jumlah
                            Kurang.TOTAL -> R.string.kurang_total
                        }, angka(1.5),
                    ),
                    Modifier.fillMaxWidth().goyang(diminta).semantics { if (diminta) liveRegion = LiveRegionMode.Polite },
                    style = HurufKloply.kecil, color = if (diminta) w.sedangTeks else w.teks2, textAlign = TextAlign.Center,
                )
            }
            val total = if (b.belanja) b.nilaiTotal else null
            TombolUtama(
                if (total != null) stringResource(R.string.catat_simpan_total, uang(total)) else stringResource(R.string.umum_simpan),
                Modifier.fillMaxWidth(), siap = kurang == null,
            ) { if (kurang == null) onSimpan() else diminta = true }
            if (!b.belanja && b.ubahId == null && untuk == null && !LokalSempit.current) {
                TombolKedua(stringResource(R.string.catat_lagi), Modifier.fillMaxWidth()) {
                    if (kurang == null) onLagi() else diminta = true
                }
            }
        },
    ) {
        if (tercatat.isNotEmpty()) {
            Text(
                stringResource(R.string.catat_tercatat, tercatat.size, tercatat.joinToString(koma)),
                Modifier.padding(top = 12.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = HurufKloply.kecil, color = w.amanTeks,
            )
        }
        if (b.ubahId == null && untuk == null) PilihNama(b, pilihan)
        Label(stringResource(if (b.belanja) R.string.belanja_jumlah else R.string.catat_jumlah))
        PengaturJumlah(b.jumlah, b.satuan, b::ubahJumlah)
        if (b.belanja) {
            IsianUang(
                stringResource(R.string.belanja_total), stringResource(R.string.belanja_total_contoh, uang(setara(390_000))), b.total, b::ubahTotal,
                Modifier.padding(top = 20.dp),
            )
            val lihat = remember { BringIntoViewRequester() }
            Column(Modifier.bringIntoViewRequester(lihat)) {
                TanyaHarga(b, lihat)
            }
        }
        if (tanggal != null) PilihTanggal(b.tanggal ?: tanggal.first, tanggal.second) { b.tanggal = it }
        if (sudahRutin != null && b.belanja && b.ubahId == null && b.namaAkhir.isNotEmpty() && b.satuan.isNotEmpty() && !sudahRutin(b.namaAkhir, b.satuan)) {
            BarisCentang(stringResource(R.string.rutin_ikut), stringResource(R.string.rutin_ikut_ket), b.rutin, Modifier.padding(top = 12.dp)) { b.rutin = it }
        }
        // Jarang terjadi, dan selalu soal belanja, jadi tidak memakan tempat di tab Catat.
        if (onRetur != null && b.belanja && b.ubahId == null) {
            TombolTeks(stringResource(R.string.jenis_retur), Modifier.padding(top = 12.dp).offset(x = (-12).dp), onClick = onRetur)
        }
        if (onHapus != null) {
            TombolTeks(stringResource(R.string.rincian_hapus), Modifier.padding(top = 12.dp).offset(x = (-12).dp), onClick = onHapus)
        }
    }
}

@Composable
private fun PilihNama(b: Borang, pilihan: List<PilihanCepat>) {
    val lainnya = stringResource(R.string.catat_lainnya)
    Label(stringResource(if (b.jenis.pemasok) R.string.belanja_bahan else R.string.catat_bahan))
    PilihanCari(
        pilihan.map { it.nama },
        if (b.lainnya) lainnya else b.pilihan?.nama,
        { nama -> b.pilih(pilihan.find { it.nama == nama }) }, akhir = lainnya,
    )
    AnimatedVisibility(b.lainnya) {
        Column {
            IsianTeks(
                stringResource(R.string.catat_nama), stringResource(R.string.catat_nama_contoh), b.nama, { b.nama = it },
                KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, autoCorrectEnabled = false, imeAction = ImeAction.Done), Modifier.padding(top = 16.dp),
            )
            Label(stringResource(R.string.catat_satuan))
            PilihanSatuan(remember { (satuanUmum + pilihan.map { it.satuan }.filter { it != "porsi" }).distinct() }, b.satuanLain, { b.satuanLain = it })
        }
    }
}

@Composable
private fun Label(teks: String) =
    Text(teks, Modifier.padding(top = 20.dp, bottom = 4.dp), style = HurufKloply.label, color = Kloply.warna.teks)

/** Hanya bertanya; pengguna tetap boleh menyimpan angkanya. */
@Composable
private fun TanyaHarga(b: Borang, lihat: BringIntoViewRequester) {
    val w = Kloply.warna
    val total = b.nilaiTotal ?: return
    val jumlah = b.nilaiJumlah ?: return
    if (b.satuan.isEmpty()) return
    val lama = b.pilihan?.harga
    val hargaLama = lama?.let { uang(it.roundToLong()) }.orEmpty()
    // Peringatan harga naik ada di paket Pro. Angka yang janggal tetap ditanyakan di semua paket.
    val hasil = nilaiHarga(total, jumlah, lama).let { if (it is NilaiHarga.Naik && LokalPaket.current?.langganan?.hak?.peringatanHarga == false) NilaiHarga.Wajar else it }
    // Pertanyaannya tidak boleh tersembunyi di bawah tombol simpan atau papan ketik.
    if (hasil != NilaiHarga.Wajar) LaunchedEffect(hasil) { withFrameNanos {}; lihat.bringIntoView() }
    Text(
        when (hasil) {
            NilaiHarga.Wajar -> stringResource(R.string.harga_per, uang((total / jumlah).roundToLong()), satuanTampil(b.satuan))
            is NilaiHarga.Naik -> stringResource(R.string.harga_naik, hasil.persen, hargaLama, satuanTampil(b.satuan))
            is NilaiHarga.Jauh ->
                if (lama == null) stringResource(R.string.harga_kecil) else stringResource(R.string.harga_jauh, hargaLama, satuanTampil(b.satuan))
        },
        Modifier.padding(top = 8.dp).semantics { if (hasil != NilaiHarga.Wajar) liveRegion = LiveRegionMode.Polite },
        style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading),
        color = if (hasil == NilaiHarga.Wajar) w.teks3 else w.sedangTeks,
    )
    (hasil as? NilaiHarga.Jauh)?.usul?.let { usul ->
        TombolKedua(stringResource(R.string.harga_usul, uang(usul)), Modifier.padding(top = 8.dp)) { b.ubahTotal(uang(usul)) }
    }
    if (hasil != NilaiHarga.Wajar) Spacer(Modifier.height(24.dp))
}
