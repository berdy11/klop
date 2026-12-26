package app.kloply.layar

import androidx.annotation.StringRes
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kloply.R
import app.kloply.RaporKelompok
import app.kloply.mesin.Golongan
import app.kloply.mesin.NilaiMenu
import app.kloply.mesin.bacaUang
import app.kloply.mesin.batasAman
import app.kloply.mesin.negara
import app.kloply.mesin.ribuan
import app.kloply.mesin.tanggalRentang
import app.kloply.mesin.uang
import app.kloply.teksPorsi
import app.kloply.tema.HurufKloply
import app.kloply.tema.IsianUang
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.Penggeser
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.hurufBesar
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@get:StringRes
val Golongan.nama: Int
    get() = when (this) {
        Golongan.ANDALAN -> R.string.rapor_andalan
        Golongan.LARIS_TIPIS -> R.string.rapor_laris
        Golongan.UNTUNG_KURANG_LAKU -> R.string.rapor_untung
        Golongan.KURANG_SEMUA -> R.string.rapor_kurang
    }

/** Arah yang disebut literatur untuk tiap golongan [S] (ilmu/02_menu_engineering.md §3); bukan perintah. */
@get:StringRes
private val NilaiMenu.arah: Int
    get() = when (golongan) {
        Golongan.ANDALAN -> R.string.simulasi_arah_andalan
        // Terlalu jauh dari rata-rata untuk dikejar lewat harga saja, misalnya es teh (ilmu/02 §8c).
        Golongan.LARIS_TIPIS -> if ((rasio ?: 0.0) < 0.6) R.string.simulasi_arah_jauh else R.string.simulasi_arah_laris
        Golongan.UNTUNG_KURANG_LAKU -> R.string.simulasi_arah_untung
        Golongan.KURANG_SEMUA -> R.string.simulasi_arah_kurang
    }

/** Bagaimana kalau harganya diganti. Semuanya hitungan; tidak ada tebakan berapa pembeli yang bertahan. */
@Composable
fun LembarSimulasi(n: NilaiMenu, r: RaporKelompok, hargaKini: Long, adaPromo: Boolean = false, onPromo: (() -> Unit)? = null, onTutup: () -> Unit) {
    val w = Kloply.warna
    val m = n.menu
    val rata = r.hasil.rataUntung.roundToLong()
    // Harga yang ditulis di daftar menu, dikurangi potongan pesan antar bila ada.
    fun bersih(harga: Long) = (harga * r.sisa).roundToLong()
    val untungKini = bersih(hargaKini) - m.modal
    val perlu = if (r.belum == null) ceil(maxOf(0L, rata - untungKini) / r.sisa).toLong() else 0L
    val tercatat = r.hargaTercatat[m.id] ?: m.harga
    // Rp100, Rp500, Rp1.000, dan Rp5.000 untuk rupiah; mata uang lain sebanding dengan batasnya [D].
    val u = negara.mataUang
    val besar = u.batas / 25
    val terbesar = maxOf(u.batas / 5, ceil(perlu * 1.2 / besar).toLong() * besar).toFloat()
    var geser by rememberSaveable { mutableFloatStateOf(if (perlu > 0) ceil(perlu / (u.batas / 50.0)).toFloat() * (u.batas / 50) else besar.toFloat()) }
    var ketik by rememberSaveable { mutableStateOf("") }
    val harga = bacaUang(ketik) ?: (hargaKini + (geser / u.langkah).roundToInt() * u.langkah)
    val beda = harga - hargaKini
    val bedaTeks = (if (beda < 0) "−" else "+") + uang(abs(beda))
    val judulHarga = stringResource(R.string.simulasi_harga)

    val golongan = if (r.belum == null) stringResource(n.golongan.nama) else null
    val terjual = stringResource(R.string.simulasi_terjual, ribuan(m.terjual.roundToLong()), tanggalRentang(r.rentang))
    Lembar(
        m.nama, if (golongan == null) terjual else stringResource(R.string.simulasi_ket, golongan, terjual), onTutup,
        kaki = { TombolKedua(stringResource(R.string.umum_tutup), Modifier.fillMaxWidth(), onClick = onTutup) },
    ) {
        Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (m.harga != tercatat) Nilai(stringResource(R.string.simulasi_bersih), uang(m.harga), stringResource(R.string.simulasi_bersih_ket, uang(tercatat)))
            Nilai(stringResource(if (m.untung < 0) R.string.simulasi_rugi else R.string.simulasi_untung), uang(abs(m.untung)))
            if (golongan != null) {
                Nilai(
                    stringResource(R.string.simulasi_rata, stringResource(r.kelompok.nama)), uang(rata),
                    n.rasio?.takeIf { m.untung > 0 }?.let { stringResource(R.string.simulasi_rasio, (it * 100).roundToInt()) },
                )
                if (perlu > 0) Nilai(stringResource(R.string.simulasi_perlu), uang(perlu))
            }
        }
        if (onPromo != null && m.terjual > 0) {
            TombolTeks(stringResource(if (adaPromo) R.string.promo_ubah else R.string.promo_catat), Modifier.padding(top = 4.dp).offset(x = (-12).dp), onClick = onPromo)
        }
        if (hargaKini != tercatat) {
            Text(
                stringResource(R.string.simulasi_harga_beda, uang(hargaKini), uang(tercatat)), Modifier.padding(top = 8.dp),
                style = HurufKloply.kecil, color = w.teks2,
            )
        }
        if (golongan != null) {
            Text(stringResource(R.string.simulasi_arah), Modifier.padding(top = 20.dp), style = HurufKloply.angka, color = w.teks)
            Text(stringResource(n.arah), Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks2)
        }

        FlowRow(Modifier.fillMaxWidth().padding(top = 24.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(judulHarga, style = HurufKloply.angka, color = w.teks)
            Text(bedaTeks, style = HurufKloply.angka, color = w.teksAksen)
        }
        Penggeser(
            if (ketik.isBlank()) geser else beda.toFloat().coerceIn(0f, terbesar), terbesar, judulHarga, bedaTeks,
            { geser = it; ketik = "" },
        )
        Row(Modifier.fillMaxWidth().clearAndSetSemantics {}, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(uang(0), style = HurufKloply.keterangan, color = w.teks3)
            Text(uang(terbesar.toLong()), style = HurufKloply.keterangan, color = w.teks3)
        }
        IsianUang(stringResource(R.string.simulasi_ketik), uang(hargaKini), ketik, { ketik = it }, Modifier.padding(top = 16.dp))
        Hasil(n, harga, bersih(harga) - m.modal, beda)
        Text(stringResource(R.string.simulasi_catatan), Modifier.padding(top = 12.dp), style = HurufKloply.kecil, color = w.teks3)
    }
}

@Composable
private fun Hasil(n: NilaiMenu, harga: Long, untung: Long, beda: Long) {
    val w = Kloply.warna
    val m = n.menu
    val aman = batasAman(m.terjual, m.untung, untung)
    Column(
        Modifier.padding(top = 16.dp).fillMaxWidth().border(1.dp, w.garisTombol, SudutKartu).padding(20.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Nilai(stringResource(R.string.simulasi_harga_baru), uang(harga))
        Nilai(stringResource(if (untung < 0) R.string.simulasi_rugi else R.string.simulasi_untung), uang(abs(untung)))
        if (aman != null && m.terjual > 0) Nilai(stringResource(R.string.simulasi_aman), teksPorsi(aman))
        val penjelasan = when {
            untung < 0 -> stringResource(R.string.simulasi_masih_rugi, uang(-untung))
            untung == 0L -> stringResource(R.string.simulasi_balik_modal)
            m.untung <= 0 -> stringResource(R.string.simulasi_mulai_untung, uang(untung))
            aman == null || m.terjual <= 0 -> null
            else -> stringResource(
                if (beda < 0) R.string.simulasi_aman_turun else R.string.simulasi_aman_naik, ribuan(aman), ribuan(m.terjual.roundToLong()),
            )
        }
        if (penjelasan != null) Text(penjelasan, style = HurufKloply.kecil, color = if (untung < 0) w.sedangTeks else w.teks2)
    }
}

/** Nama di kiri, angka di kanan; bertumpuk saat hurufnya besar. */
@Composable
private fun Nilai(nama: String, nilai: String, keterangan: String? = null) {
    val w = Kloply.warna
    FlowRow(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(12.dp), maxItemsInEachRow = if (hurufBesar()) 1 else 2,
    ) {
        Column(Modifier.weight(1f)) {
            Text(nama, style = HurufKloply.kecil, color = w.teks2)
            if (keterangan != null) Text(keterangan, style = HurufKloply.kecil, color = w.teks3)
        }
        Text(nilai, style = HurufKloply.angka, color = w.teks)
    }
}
