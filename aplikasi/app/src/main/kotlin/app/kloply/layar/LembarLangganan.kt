package app.kloply.layar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.Langganan
import app.kloply.PRODUK
import app.kloply.R
import app.kloply.mesin.BATAS_BAHAN
import app.kloply.mesin.BULAN_RIWAYAT
import app.kloply.mesin.Berbayar
import app.kloply.mesin.KabarPaket
import app.kloply.mesin.Paket
import app.kloply.mesin.StatusLangganan
import app.kloply.mesin.rupiah
import app.kloply.mesin.tanggalTahun
import app.kloply.tema.Bunyi
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.goyang
import app.kloply.tema.kaca
import java.time.Instant
import kotlin.math.roundToLong

private fun Langganan.tanggal(t: Instant) = tanggalTahun(t.atZone(zona).toLocalDate())

private fun Langganan.sudahLewat(b: Berbayar) = b.sampai?.let { it <= kini } == true

/** Isi baris "Langganan" di Lainnya: paketnya, dan sampai kapan. */
@Composable
internal fun sebutLangganan(akses: AksesPaket): String {
    val l = akses.langganan
    val b = l.berbayar
    if (b != null) {
        val nama = namaPaket(b.paket)
        val sampai = b.sampai?.let(l::tanggal)
        return when (b.status) {
            StatusLangganan.TENGGANG, StatusLangganan.DITAHAN -> stringResource(R.string.paket_baris_bayar, nama)
            StatusLangganan.JEDA -> stringResource(R.string.paket_baris_jeda, nama)
            StatusLangganan.TERTUNDA -> stringResource(R.string.paket_baris_tunggu, nama)
            StatusLangganan.BERHENTI -> if (sampai == null) nama else stringResource(R.string.paket_baris_sampai, nama, sampai)
            else -> if (sampai == null || l.sudahLewat(b)) nama else stringResource(R.string.paket_baris_lanjut, nama, sampai)
        }
    }
    val coba = l.cobaSampai
    return when {
        l.hak.coba && coba != null -> stringResource(R.string.paket_baris_coba, tanggalTahun(coba))
        coba != null -> stringResource(R.string.paket_baris_selesai)
        else -> stringResource(R.string.paket_baris_gratis, BATAS_BAHAN)
    }
}

/** Judul dan penjelasan paket yang sekarang, termasuk cara berhentinya (BYR-9). */
@Composable
private fun keadaanSekarang(l: Langganan): Pair<String, String> {
    val b = l.berbayar
    if (b != null) {
        val sampai = b.sampai?.takeIf { it > l.kini }?.let(l::tanggal)
        return namaPaket(b.paket) to when (b.status) {
            StatusLangganan.TENGGANG -> stringResource(R.string.langganan_tenggang)
            StatusLangganan.DITAHAN -> stringResource(R.string.langganan_ditahan)
            StatusLangganan.JEDA -> stringResource(R.string.langganan_jeda)
            StatusLangganan.TERTUNDA -> stringResource(R.string.langganan_tertunda)
            StatusLangganan.BERHENTI -> if (sampai == null) stringResource(R.string.langganan_sampai_play) else stringResource(R.string.langganan_sampai, sampai)
            else -> if (sampai == null) stringResource(R.string.langganan_lanjut_play) else stringResource(R.string.langganan_lanjut, sampai)
        }
    }
    val coba = l.cobaSampai
    return if (l.hak.coba && coba != null) stringResource(R.string.langganan_uji) to stringResource(R.string.langganan_coba, tanggalTahun(coba))
    else stringResource(R.string.paket_gratis) to stringResource(R.string.langganan_gratis, BATAS_BAHAN, BULAN_RIWAYAT)
}

/** Pusat langganan Google Play, langsung ke langganan Kloply bila produknya diketahui (BYR-9). */
internal fun alamatLangganan(paket: Paket?, aplikasi: String): String {
    val produk = PRODUK.entries.find { it.value == paket }?.key ?: return "https://play.google.com/store/account/subscriptions"
    return "https://play.google.com/store/account/subscriptions?sku=$produk&package=$aplikasi"
}

/** Paket sekarang, sampai kapan, dan ke mana mengaturnya. */
@Composable
fun LembarLangganan(akses: AksesPaket, onTutup: () -> Unit, onPulih: (String) -> Unit) {
    val w = Kloply.warna
    val l = akses.langganan
    val konteks = LocalContext.current
    val (judul, isi) = keadaanSekarang(l)
    LaunchedEffect(Unit) { akses.gangguan = null }

    fun atur() {
        if (!konteks.bukaAlamat(alamatLangganan(l.berbayar?.paket, konteks.packageName))) akses.gangguan = R.string.langganan_atur_gagal
    }
    Lembar(
        stringResource(R.string.paket_langganan), null, onTutup,
        kaki = {
            Kabar(akses.gangguan, Proses.PERIKSA.takeIf { akses.proses == ProsesPaket.PULIHKAN })
            if (l.berbayar != null) TombolUtama(stringResource(R.string.langganan_atur), Modifier.fillMaxWidth(), onClick = ::atur)
            else TombolUtama(stringResource(R.string.paywall_semua_paket), Modifier.fillMaxWidth()) { onTutup(); akses.keHalaman() }
            if (l.berbayar == null) TombolPulihkan(akses, Modifier.fillMaxWidth()) { teks, _ -> onPulih(teks) }
        },
    ) {
        Text(judul, Modifier.padding(top = 12.dp).semantics { heading() }, style = HurufKloply.angkaBesar, color = w.teks)
        Text(isi, Modifier.padding(top = 4.dp), style = HurufKloply.isi, color = w.teks2)
        if (akses.pantauan.terkunci > 0) CatatanPantau(Modifier.padding(top = 20.dp))
        if (l.berbayar != null) TombolKedua(stringResource(R.string.paywall_semua_paket), Modifier.padding(top = 20.dp).fillMaxWidth()) { onTutup(); akses.keHalaman() }
    }
}

/** Kabar paket di Beranda: masa coba yang hampir habis atau sudah habis, dan pembayaran yang gagal. Bisa ditutup, tidak menghalangi apa pun. */
@Composable
internal fun KartuPaket(akses: AksesPaket, kabar: KabarPaket, modifier: Modifier) {
    val w = Kloply.warna
    val l = akses.langganan
    val konteks = LocalContext.current
    // Selama masa coba belum ada yang terkunci, jadi jumlahnya dihitung dari semua bahan.
    val lebih = akses.pantauan.nilai.size > BATAS_BAHAN
    val (judul, isi) = when (kabar) {
        KabarPaket.BAYAR -> stringResource(R.string.kabar_bayar) to
            stringResource(if (l.berbayar?.status == StatusLangganan.TENGGANG) R.string.langganan_tenggang else R.string.langganan_ditahan)
        KabarPaket.AKAN_HABIS -> stringResource(R.string.kabar_akan, l.cobaSampai?.let(::tanggalTahun).orEmpty()) to
            stringResource(if (lebih) R.string.kabar_akan_bahan else R.string.kabar_akan_isi, BATAS_BAHAN)
        KabarPaket.HABIS -> stringResource(R.string.kabar_habis) to stringResource(if (lebih) R.string.kabar_habis_bahan else R.string.kabar_habis_isi, BATAS_BAHAN)
    }
    Column(modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(top = 20.dp, bottom = 8.dp)) {
        Text(judul, Modifier.padding(horizontal = 20.dp).semantics { heading() }, style = HurufKloply.kartu, color = w.teks)
        Text(isi, Modifier.padding(horizontal = 20.dp, vertical = 4.dp), style = HurufKloply.kecil, color = w.teks2)
        val tombol = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp).fillMaxWidth()
        if (kabar == KabarPaket.BAYAR) {
            TombolKedua(stringResource(R.string.langganan_atur), tombol) {
                if (!konteks.bukaAlamat(alamatLangganan(l.berbayar?.paket, konteks.packageName))) akses.lembar = LembarPaket.LANGGANAN
            }
        } else {
            if (lebih) TombolKedua(stringResource(R.string.pantau_judul, BATAS_BAHAN), tombol) { akses.lembar = LembarPaket.BAHAN }
            TombolKedua(stringResource(R.string.paywall_semua_paket), if (lebih) tombol.padding(top = 0.dp) else tombol) { akses.keHalaman() }
        }
        TombolTeks(stringResource(R.string.kabar_tutup), Modifier.padding(horizontal = 8.dp)) { l.tutupKabar(kabar) }
    }
}

/** Bahan yang tidak dipantau disebut jumlahnya, supaya totalnya tidak disangka lengkap. */
@Composable
internal fun CatatanPantau(modifier: Modifier) {
    val akses = LokalPaket.current ?: return
    val n = akses.pantauan.terkunci
    if (n > 0) Column(modifier) { CatatanInfo(stringResource(R.string.pantau_catatan, n), R.string.pantau_ganti) { akses.lembar = LembarPaket.BAHAN } }
}

/** Hanya bila memang ada catatan yang tidak tampil. */
@Composable
internal fun CatatanRiwayat(modifier: Modifier, /** Di dalam lembar cukup keterangannya. */ tombol: Boolean = true) {
    val akses = LokalPaket.current ?: return
    if (akses.adaLama) Column(modifier) { CatatanInfo(stringResource(R.string.riwayat_catatan, BULAN_RIWAYAT), R.string.paywall_semua_paket.takeIf { tombol }) { akses.keHalaman() } }
}

private val PenyimpanPilihan = listSaver<MutableList<String>, String>(save = { it.toList() }, restore = { it.toMutableStateList() })

/** Bahan yang tetap dipantau di paket Gratis. Terisi dari yang belanjanya terbesar, jadi cukup dikoreksi [D] (P3). */
@Composable
fun LembarPantau(akses: AksesPaket, onTutup: () -> Unit, /** Pilihan sebelumnya untuk mengurungkan, dan jumlah yang dipilih. */ onJadi: (List<String>?, Int) -> Unit) {
    val w = Kloply.warna
    val umpan = Kloply.umpan
    val l = akses.langganan
    // Urutannya tidak berubah selama lembarnya terbuka.
    val bahan = remember { akses.pantauan.nilai }
    val nama = remember { akses.pantauan.namaBahan() }
    val dipilih = rememberSaveable(saver = PenyimpanPilihan) {
        val lama = l.pilihan?.filter { id -> bahan.any { it.id == id } }?.take(BATAS_BAHAN)
        mutableStateListOf<String>().apply { addAll(if (lama.isNullOrEmpty()) bahan.take(BATAS_BAHAN).map { it.id } else lama) }
    }
    var cari by rememberSaveable { mutableStateOf("") }
    var ditolak by remember { mutableIntStateOf(0) }
    val penuh = dipilih.size >= BATAS_BAHAN
    Lembar(
        stringResource(R.string.pantau_judul, BATAS_BAHAN), stringResource(R.string.pantau_ket, BATAS_BAHAN), onTutup,
        kaki = {
            Text(
                stringResource(
                    when { dipilih.isEmpty() -> R.string.pantau_kosong; ditolak > 0 && penuh -> R.string.pantau_penuh; else -> R.string.pantau_jumlah },
                    if (ditolak > 0 && penuh) BATAS_BAHAN else dipilih.size, BATAS_BAHAN,
                ),
                Modifier.fillMaxWidth().goyang(ditolak % 2 == 1).semantics { liveRegion = LiveRegionMode.Polite }, style = HurufKloply.kecil,
                color = if (dipilih.isEmpty() || ditolak > 0 && penuh) w.sedangTeks else w.teks2, textAlign = TextAlign.Center,
            )
            TombolUtama(stringResource(R.string.pantau_simpan), Modifier.fillMaxWidth(), siap = dipilih.isNotEmpty()) {
                if (dipilih.isNotEmpty() && akses.lembar == LembarPaket.BAHAN) {
                    val lama = l.pilihan
                    l.pilih(dipilih.toList())
                    onJadi(lama, dipilih.size)
                }
            }
        },
    ) {
        if (bahan.size > BANYAK_CARI) CariBahan(cari, { cari = it }, Modifier.padding(top = 16.dp))
        val kunci = if (bahan.size > BANYAK_CARI) cari.trim() else ""
        val tampil = bahan.filter { nama[it.id].orEmpty().contains(kunci, ignoreCase = true) }
        if (tampil.isEmpty()) TidakKetemu(Modifier.padding(vertical = 20.dp))
        Column(Modifier.padding(top = 8.dp)) {
            tampil.forEach { b ->
                val keterangan = if (b.belanja > 0) stringResource(R.string.pantau_belanja, BULAN_RIWAYAT, rupiah(b.belanja.roundToLong())) else stringResource(R.string.pantau_tanpa)
                BarisCentang(nama[b.id].orEmpty(), keterangan, b.id in dipilih) { ya ->
                    when {
                        !ya -> { dipilih -= b.id; ditolak = 0 }
                        dipilih.size >= BATAS_BAHAN -> { ditolak++; umpan(Bunyi.SALAH) }
                        else -> dipilih += b.id
                    }
                }
            }
        }
    }
}
