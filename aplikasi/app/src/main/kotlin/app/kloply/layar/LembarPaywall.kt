package app.kloply.layar

import androidx.activity.compose.LocalActivity
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.HargaToko
import app.kloply.HasilBeli
import app.kloply.Penawaran
import app.kloply.R
import androidx.compose.ui.graphics.Brush
import app.kloply.mesin.BATAS_BAHAN
import app.kloply.mesin.BATAS_CABANG_USAHA
import app.kloply.mesin.BULAN_RIWAYAT
import app.kloply.mesin.HARI_COBA
import app.kloply.mesin.Paket
import app.kloply.mesin.hematTahunan
import app.kloply.mesin.tanggalTahun
import app.kloply.tema.BilahSub
import app.kloply.tema.HurufKloply
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.Segmen
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi
import java.time.LocalDate

private val SudutHarga = RoundedCornerShape(20.dp)

/** Di bawah lebar ini nominal tahunan patah di ubin yang berdampingan [D]. */
private val LayarSempit = 360.dp

@Composable
internal fun namaPaket(p: Paket) =
    stringResource(when (p) { Paket.GRATIS -> R.string.paket_gratis; Paket.PRO -> R.string.paket_pro; Paket.USAHA -> R.string.paket_usaha })

/** Hari terakhir masa coba bila dimulai sekarang. */
private fun cobaBerakhir(akses: AksesPaket): LocalDate = akses.langganan.hariIni.plusDays(HARI_COBA)

/**
 * Paywall sesuai fitur yang diketuk (pilihan pemilik, 24 Des 2026): tiga butir atau tabel perbandingan di lembar yang sama.
 * Yang belum pernah mencoba tidak diminta memilih harga; harganya tetap tertulis (kebijakan/google_play.md BYR-3 sampai BYR-6).
 */
@Composable
fun LembarPaywall(p: Pemicu, akses: AksesPaket, onTutup: () -> Unit, onCoba: () -> Unit, /** Kalimatnya, dan apakah paketnya sudah terbuka. */ onJadi: (String, Boolean) -> Unit) {
    val w = Kloply.warna
    val l = akses.langganan
    // Tidak berganti saat lembarnya sedang turun.
    val coba = remember { l.catatan.bolehCoba }
    val selesai = remember { !coba && l.catatan.coba != null }
    var banding by rememberSaveable { mutableStateOf(false) }
    var tahunan by rememberSaveable { mutableStateOf(false) }
    val besar = hurufBesar()
    LaunchedEffect(Unit) { l.ambilHarga() }
    Lembar(
        stringResource(p.judul, BATAS_BAHAN), stringResource(if (selesai) R.string.paywall_selesai else p.keterangan, BATAS_BAHAN), onTutup,
        kaki = {
            if (coba) {
                TombolUtama(stringResource(R.string.coba_tombol, HARI_COBA), Modifier.fillMaxWidth(), onClick = onCoba)
                if (!besar) SyaratCoba(akses)
                TombolKecil(stringResource(R.string.beli_tetap), Modifier.fillMaxWidth(), onTutup)
            } else {
                KakiBeli(akses, Paket.PRO, tahunan, onJadi)
                if (besar) TombolKecil(stringResource(R.string.beli_tetap), Modifier.fillMaxWidth(), onTutup)
                else Row(Modifier.fillMaxWidth()) {
                    TombolKecil(stringResource(R.string.beli_tetap), Modifier.weight(1f), onTutup)
                    TombolPulihkan(akses, Modifier.weight(1f), onJadi)
                }
            }
        },
    ) {
        val harga = @Composable { if (coba) HargaKeterangan(akses, Paket.PRO) else HargaPilihan(akses, Paket.PRO, tahunan) { tahunan = it } }
        // Huruf besar: harga dan syaratnya paling atas, supaya terbaca sebelum tombolnya ditekan.
        if (besar) {
            harga()
            if (coba) SyaratCoba(akses) else SyaratBeli(tahunan)
        }
        if (banding) TabelPaket(R.string.paket_gratis, R.string.paket_pro, bandingPro(ringkas = true), Modifier.padding(top = 16.dp))
        else Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { butir(p).forEach { Butir(it) } }
        TombolTeks(stringResource(if (banding) R.string.paywall_ringkas else R.string.paywall_banding), Modifier.offset(x = (-12).dp).padding(vertical = 4.dp)) { banding = !banding }
        if (!besar) harga()
        if (banding) {
            if (!coba) Text(stringResource(R.string.beli_cara), Modifier.padding(top = 12.dp), style = HurufKloply.kecil, color = w.teks2)
            val adaUsaha = (l.harga as? HargaToko.Ada)?.isi.orEmpty().any { it.paket == Paket.USAHA }
            TombolTeks(stringResource(if (adaUsaha) R.string.paywall_semua else R.string.paywall_semua_paket), Modifier.offset(x = (-12).dp).padding(top = 4.dp)) {
                akses.tutup()
                akses.keHalaman()
            }
        }
        if (besar && !coba) TombolPulihkan(akses, Modifier.fillMaxWidth(), onJadi)
    }
}

/** Yang diketuk disebut paling atas, lalu dua isi Pro yang lain. */
@Composable
private fun butir(p: Pemicu): List<String> = listOfNotNull(
    p.isi, R.string.paywall_link_isi, R.string.paywall_bahan_isi, if (p == Pemicu.RAPOR) R.string.paywall_harga_isi else R.string.paywall_laporan_isi,
).distinct().take(3).map { stringResource(it, BATAS_BAHAN) }

@Composable
private fun Butir(teks: String) {
    val w = Kloply.warna
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(painterResource(R.drawable.ic_centang), null, Modifier.padding(top = 1.dp).size(20.dp), tint = w.teksAksen)
        Text(teks, style = HurufKloply.isi, color = w.teks)
    }
}

/** Tombol bayar dengan harganya, dan syaratnya persis di bawahnya (BYR-3). Huruf besar: syaratnya di dekat harga, supaya isinya kebagian tempat. */
@Composable
private fun ColumnScope.KakiBeli(akses: AksesPaket, paket: Paket, tahunan: Boolean, onJadi: (String, Boolean) -> Unit) {
    val teks = LocalResources.current
    val layar = LocalActivity.current
    val nama = namaPaket(paket)
    val pilihan = (akses.langganan.harga as? HargaToko.Ada)?.cari(paket, tahunan)
    val membeli = akses.proses == ProsesPaket.BELI
    Kabar(akses.gangguan, Proses.PERIKSA.takeIf { akses.proses == ProsesPaket.PULIHKAN })
    TombolUtama(
        when {
            membeli -> stringResource(R.string.beli_membuka)
            pilihan == null -> stringResource(R.string.beli_belum)
            else -> stringResource(if (tahunan) R.string.beli_tahun else R.string.beli_bulan, pilihan.harga)
        },
        Modifier.fillMaxWidth(), siap = pilihan != null, proses = akses.proses != null,
    ) {
        if (pilihan != null) akses.beli(layar, pilihan) { h ->
            if (h == HasilBeli.BERHASIL) onJadi(teks.getString(R.string.beli_jadi, nama), true)
            if (h == HasilBeli.MENUNGGU) onJadi(teks.getString(R.string.beli_menunggu, nama), false)
        }
    }
    if (!hurufBesar()) SyaratBeli(tahunan)
}

@Composable
private fun SyaratBeli(tahunan: Boolean) = SyaratBayar(stringResource(if (tahunan) R.string.beli_syarat_tahun else R.string.beli_syarat_bulan))

@Composable
private fun SyaratCoba(akses: AksesPaket) = SyaratBayar(stringResource(R.string.coba_syarat, tanggalTahun(cobaBerakhir(akses))))

@Composable
internal fun TombolPulihkan(akses: AksesPaket, modifier: Modifier, onJadi: (String, Boolean) -> Unit) {
    val teks = LocalResources.current
    val nama = Paket.entries.associateWith { namaPaket(it) }
    TombolKecil(stringResource(if (akses.proses == ProsesPaket.PULIHKAN) R.string.beli_memeriksa else R.string.beli_pulihkan), modifier) {
        akses.pulihkan { onJadi(teks.getString(R.string.pulih_jadi, nama.getValue(it)), true) }
    }
}

@Composable
private fun SyaratBayar(teks: String) {
    val besar = hurufBesar()
    Text(
        teks, Modifier.fillMaxWidth().padding(top = if (besar) 8.dp else 0.dp), style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = Kloply.warna.teks2,
        textAlign = if (besar) TextAlign.Start else TextAlign.Center,
    )
}

/** Tombol teks di bawah tombol utama. Tulisannya di tengah, bidang sentuhnya 48 dp. */
@Composable
private fun TombolKecil(teks: String, modifier: Modifier, onClick: () -> Unit) = Box(
    modifier.clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button, onClick = onClick).heightIn(min = 48.dp).padding(horizontal = 4.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
) { Text(teks, style = HurufKloply.kecil.copy(fontWeight = HurufKloply.angka.fontWeight), color = Kloply.warna.teksAksen, textAlign = TextAlign.Center) }

/** Selama harganya belum ada: sedang diambil, gagal dengan jalan keluarnya, atau memang belum dijual. */
@Composable
private fun HargaBelumAda(akses: AksesPaket, paket: Paket): Boolean {
    val harga = akses.langganan.harga
    if (harga is HargaToko.Ada && harga.isi.any { it.paket == paket }) return false
    Column(Modifier.padding(top = 8.dp)) {
        CatatanInfo(
            stringResource(
                when (harga) {
                    HargaToko.Memuat -> R.string.harga_memuat
                    HargaToko.Gagal -> R.string.harga_gagal
                    is HargaToko.Ada -> R.string.harga_belum
                },
            ),
            R.string.umum_coba_lagi.takeIf { harga == HargaToko.Gagal }, akses::ambilHarga,
        )
    }
    return true
}

private fun hemat(harga: HargaToko, paket: Paket): Int? {
    val ada = harga as? HargaToko.Ada ?: return null
    return hematTahunan(ada.cari(paket, false)?.mikro ?: return null, ada.cari(paket, true)?.mikro ?: return null)
}

/** Belum ada yang dipilih: harganya hanya keterangan, supaya yang mau mencoba tahu harga sesudahnya. */
@Composable
private fun HargaKeterangan(akses: AksesPaket, paket: Paket) {
    if (HargaBelumAda(akses, paket)) return
    val ada = akses.langganan.harga as HargaToko.Ada
    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ada.cari(paket, false)?.let { BarisHarga(stringResource(R.string.harga_mau_bulanan), null, it.harga) }
        ada.cari(paket, true)?.let { BarisHarga(stringResource(R.string.harga_mau_tahunan), hemat(ada, paket)?.let { n -> stringResource(R.string.harga_hemat, n) }, it.harga) }
    }
}

@Composable
private fun BarisHarga(nama: String, keterangan: String?, harga: String) {
    val w = Kloply.warna
    if (hurufBesar()) return Column(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}) {
        Text(nama, style = HurufKloply.kecil, color = w.teks)
        Text(harga, style = HurufKloply.angka, color = w.teks)
        if (keterangan != null) Text(keterangan, style = HurufKloply.kecil, color = w.teks2)
    }
    Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(nama, style = HurufKloply.kecil, color = w.teks)
            if (keterangan != null) Text(keterangan, style = HurufKloply.kecil, color = w.teks2)
        }
        Text(harga, style = HurufKloply.angka, color = w.teks)
    }
}

/** Dua pilihan yang terlihat bersama; bulanan terpilih sejak awal. Nominal yang ditagih selalu yang paling besar (BYR-4). */
@Composable
private fun HargaPilihan(akses: AksesPaket, paket: Paket, tahunan: Boolean, baris: Boolean = false, onPilih: (Boolean) -> Unit) {
    if (HargaBelumAda(akses, paket)) return
    val ada = akses.langganan.harga as HargaToko.Ada
    val bulan = ada.cari(paket, false)
    val tahun = ada.cari(paket, true)
    val n = hemat(ada, paket)
    val kelompok = stringResource(R.string.harga_pilihan)

    val sempit = !hurufBesar() && (baris || with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() } < LayarSempit)

    @Composable
    fun Satu(p: Penawaran, m: Modifier) = UbinHarga(
        stringResource(if (p.tahunan) R.string.harga_tahunan else R.string.harga_bulanan), p.harga,
        when {
            !p.tahunan -> stringResource(R.string.harga_tiap_bulan)
            n == null -> stringResource(R.string.harga_setahun)
            else -> stringResource(R.string.harga_setahun_hemat, n)
        },
        tahunan == p.tahunan, sempit, m,
    ) { onPilih(p.tahunan) }

    val alas = Modifier.fillMaxWidth().padding(top = 4.dp).selectableGroup().semantics { contentDescription = kelompok }
    // Dua ubin berdampingan tidak muat nominalnya di layar sempit; di sana namanya di kiri dan nominalnya di kanan.
    if (sempit || hurufBesar()) Column(alas, verticalArrangement = Arrangement.spacedBy(8.dp)) { listOfNotNull(bulan, tahun).forEach { Satu(it, Modifier.fillMaxWidth()) } }
    else Row(alas.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOfNotNull(bulan, tahun).forEach { Satu(it, Modifier.weight(1f).fillMaxHeight()) }
    }
}

@Composable
private fun UbinHarga(nama: String, harga: String, tiap: String, aktif: Boolean, mendatar: Boolean, modifier: Modifier, onPilih: () -> Unit) {
    val w = Kloply.warna
    val alas = modifier
        .clip(SudutHarga)
        .background(if (aktif) w.aksenPucat else w.kartu)
        .border(if (aktif) 2.dp else 1.dp, if (aktif) w.aksen else w.garisIsian, SudutHarga)
        .selectable(aktif, role = Role.RadioButton, onClick = onPilih)
    if (mendatar) return Row(alas.padding(horizontal = 14.dp, vertical = 8.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Bulatan(aktif)
        Column(Modifier.weight(1f)) {
            Text(nama, style = HurufKloply.angka, color = w.teks)
            Text(tiap, style = HurufKloply.kecil, color = if (aktif) w.teks else w.teks2)
        }
        Text(harga, style = HurufKloply.layar, color = w.teks)
    }
    Column(alas.padding(horizontal = 14.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(nama, Modifier.weight(1f), style = HurufKloply.kecil, color = if (aktif) w.teks else w.teks2)
            Bulatan(aktif)
        }
        Text(harga, style = HurufKloply.layar, color = w.teks)
        Text(tiap, style = HurufKloply.kecil, color = if (aktif) w.teks else w.teks2)
    }
}

/** Satu baris perbandingan. Null: tidak ada di paket itu. */
internal class BarisBanding(val nama: String, val kiri: String?, val kanan: String?)

@Composable
private fun bandingPro(ringkas: Boolean): List<BarisBanding> {
    val ya = stringResource(R.string.banding_ya)
    return listOfNotNull(
        BarisBanding(stringResource(R.string.banding_selisih), ya, ya),
        BarisBanding(stringResource(R.string.banding_bahan), BATAS_BAHAN.toString(), stringResource(R.string.banding_semua)),
        BarisBanding(stringResource(R.string.banding_riwayat), stringResource(R.string.banding_bulan, BULAN_RIWAYAT), stringResource(R.string.banding_penuh)),
        BarisBanding(stringResource(R.string.banding_link), null, ya),
        BarisBanding(stringResource(R.string.banding_rapor), null, ya),
        BarisBanding(stringResource(R.string.banding_harga), null, ya),
        if (ringkas) null else BarisBanding(stringResource(R.string.banding_foto), null, ya),
    )
}

@Composable
private fun bandingUsaha(): List<BarisBanding> {
    val ya = stringResource(R.string.banding_ya)
    return listOf(
        BarisBanding(stringResource(R.string.banding_cabang), "1", stringResource(R.string.banding_sampai, BATAS_CABANG_USAHA)),
        BarisBanding(stringResource(R.string.banding_pindah), null, ya),
        BarisBanding(stringResource(R.string.banding_antar), null, ya),
        BarisBanding(stringResource(R.string.banding_semua_pro), ya, ya),
    )
}

/**
 * Kolom paket yang ditawarkan berlatar jingga muda, tanpa garis antar baris; kolom pembandingnya tetap terbaca (butir 51).
 * [kiri] null: hanya satu kolom. Huruf besar: nilainya turun ke bawah namanya.
 */
@Composable
private fun TabelPaket(@StringRes kiri: Int?, @StringRes kanan: Int, baris: List<BarisBanding>, modifier: Modifier = Modifier) {
    val w = Kloply.warna
    val tidak = stringResource(R.string.banding_tidak)
    val namaKiri = kiri?.let { stringResource(it) }
    val namaKanan = stringResource(kanan)
    val besar = hurufBesar()

    @Composable
    fun baca(b: BarisBanding) = listOfNotNull(
        b.nama, namaKiri?.let { stringResource(R.string.banding_dua, it, b.kiri ?: tidak) }, stringResource(R.string.banding_dua, namaKanan, b.kanan ?: tidak),
    )
    if (besar) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            baris.forEach { b ->
                val isi = baca(b)
                Column(Modifier.semantics(mergeDescendants = true) {}) {
                    Text(isi.first(), style = HurufKloply.angka, color = w.teks)
                    isi.drop(1).forEachIndexed { i, t -> Text(t, style = HurufKloply.kecil, color = if (i == isi.size - 2) w.teksAksen else w.teks2) }
                }
            }
        }
        return
    }

    @Composable
    fun Baris(nama: String, a: String?, b: String, kepala: Boolean, atas: Boolean, bawah: Boolean, dibaca: String?) = Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).then(if (dibaca != null) Modifier.clearAndSetSemantics { contentDescription = dibaca } else Modifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val gaya = if (kepala) HurufKloply.angka else HurufKloply.kecil
        Text(nama, Modifier.weight(1f).padding(top = 10.dp, bottom = 10.dp, end = 8.dp), style = HurufKloply.kecil, color = w.teks)
        if (kiri != null) Text(a.orEmpty(), Modifier.width(72.dp), style = gaya, color = w.teks2, textAlign = TextAlign.Center)
        val sudut = RoundedCornerShape(
            topStart = if (atas) 16.dp else 0.dp, topEnd = if (atas) 16.dp else 0.dp, bottomStart = if (bawah) 16.dp else 0.dp, bottomEnd = if (bawah) 16.dp else 0.dp,
        )
        Box(Modifier.width(84.dp).fillMaxHeight().background(w.aksenPucat, sudut).padding(horizontal = 4.dp, vertical = if (kepala) 10.dp else 0.dp), contentAlignment = Alignment.Center) {
            if (kepala) Text(
                b, Modifier.background(Brush.verticalGradient(listOf(w.aksenAtas, w.aksen)), RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 4.dp),
                style = HurufKloply.label, color = w.diAtasAksen,
            ) else Text(b, style = gaya.copy(fontWeight = HurufKloply.angka.fontWeight), color = w.teksAksen, textAlign = TextAlign.Center)
        }
    }
    Column(modifier.fillMaxWidth()) {
        Baris("", namaKiri, namaKanan, kepala = true, atas = true, bawah = false, dibaca = null)
        baris.forEachIndexed { i, b ->
            Baris(b.nama, b.kiri ?: "–", b.kanan ?: "–", kepala = false, atas = false, bawah = i == baris.lastIndex, dibaca = baca(b).joinToString(", "))
        }
    }
}

/** Isi setiap paket berdampingan (butir 50 dan 51). Paket yang belum dijual di Google Play tidak ditampilkan. */
@Composable
fun LayarPaket(akses: AksesPaket, onTutup: () -> Unit, onCoba: () -> Unit, onJadi: (String, Boolean) -> Unit) {
    val w = Kloply.warna
    val l = akses.langganan
    val harga = l.harga
    val sekarang = l.hak.paket ?: Paket.GRATIS
    val dibayar = l.berbayar?.takeIf { it.berlaku(l.kini) }?.paket
    val coba = remember { l.catatan.bolehCoba }
    val pilihan = listOfNotNull(Paket.GRATIS, Paket.PRO, Paket.USAHA.takeIf { harga is HargaToko.Ada && harga.isi.any { p -> p.paket == Paket.USAHA } })
    var dilihat by rememberSaveable { mutableStateOf(Paket.PRO) }
    var tahunan by rememberSaveable { mutableStateOf(false) }
    val besar = hurufBesar()
    LaunchedEffect(Unit) { akses.gangguan = null; l.ambilHarga() }
    val kini = if (dilihat == Paket.GRATIS) dibayar == null && sekarang == Paket.GRATIS else dilihat == dibayar
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BilahSub(R.drawable.ic_tutup, stringResource(R.string.umum_tutup), onTutup) {
            Text(stringResource(R.string.pilih_paket), Modifier.weight(1f).semantics { heading() }, style = HurufKloply.layar, color = w.teks)
        }
        Column(Modifier.weight(1f).fillMaxWidth().pudarBawah().verticalScroll(rememberScrollState()).padding(horizontal = sisi()).padding(bottom = 32.dp)) {
            Text(stringResource(R.string.pilih_paket_ket), style = HurufKloply.kecil, color = w.teks2)
            Segmen(pilihan.map { namaPaket(it) }, pilihan.indexOf(dilihat).coerceAtLeast(0), { dilihat = pilihan[it] }, Modifier.padding(top = 12.dp))
            Text(
                if (dilihat == Paket.GRATIS) stringResource(R.string.pilih_paket_nol) else namaPaket(dilihat),
                Modifier.padding(top = 20.dp).semantics { heading() }, style = if (dilihat == Paket.GRATIS) HurufKloply.angkaBesar else HurufKloply.judul, color = w.teks,
            )
            Text(
                if (dilihat == Paket.USAHA) stringResource(R.string.pilih_paket_banyak, BATAS_CABANG_USAHA) else stringResource(R.string.pilih_paket_satu),
                style = HurufKloply.kecil, color = w.teks2,
            )
            if (kini) Text(stringResource(R.string.pilih_paket_kini), Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = w.teksAksen)
            else if (dilihat != Paket.GRATIS) Column(Modifier.padding(top = 12.dp)) {
                val mencoba = coba && dilihat == Paket.PRO
                if (mencoba) HargaKeterangan(akses, dilihat) else HargaPilihan(akses, dilihat, tahunan, baris = true) { tahunan = it }
                if (besar) { if (mencoba) SyaratCoba(akses) else SyaratBeli(tahunan) }
            }
            Column(Modifier.padding(top = 20.dp).fillMaxWidth().kaca(SudutKartu).padding(horizontal = 16.dp, vertical = 12.dp)) {
                when (dilihat) {
                    Paket.GRATIS -> TabelPaket(null, R.string.paket_gratis, isiGratis())
                    Paket.PRO -> TabelPaket(R.string.paket_gratis, R.string.paket_pro, bandingPro(ringkas = false))
                    Paket.USAHA -> TabelPaket(R.string.paket_pro, R.string.paket_usaha, bandingUsaha())
                }
            }
            if (dilihat != Paket.GRATIS) Text(stringResource(R.string.beli_cara), Modifier.padding(top = 16.dp), style = HurufKloply.kecil, color = w.teks2)
        }
        KakiLayar {
            when {
                kini || dilihat == Paket.GRATIS -> TombolKedua(
                    stringResource(if (dibayar == null && dilihat == Paket.GRATIS) R.string.beli_tetap else R.string.umum_kembali), Modifier.fillMaxWidth(), onClick = onTutup,
                )
                coba && dilihat == Paket.PRO -> {
                    TombolUtama(stringResource(R.string.coba_tombol, HARI_COBA), Modifier.fillMaxWidth(), onClick = onCoba)
                    if (!besar) SyaratCoba(akses)
                }
                else -> {
                    val sampai = l.cobaSampai.takeIf { l.hak.coba }
                    if (sampai != null) SyaratBayar(stringResource(R.string.beli_saat_coba, tanggalTahun(sampai)))
                    KakiBeli(akses, dilihat, tahunan, onJadi)
                    TombolPulihkan(akses, Modifier.fillMaxWidth(), onJadi)
                }
            }
        }
    }
}

@Composable
private fun isiGratis(): List<BarisBanding> {
    val ya = stringResource(R.string.banding_ya)
    return listOf(R.string.banding_jual, R.string.banding_selisih, R.string.banding_sebab, R.string.banding_kartu).map { BarisBanding(stringResource(it), null, ya) } +
        BarisBanding(stringResource(R.string.banding_bahan), null, BATAS_BAHAN.toString()) +
        BarisBanding(stringResource(R.string.banding_riwayat), null, stringResource(R.string.banding_bulan, BULAN_RIWAYAT))
}
