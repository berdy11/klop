package app.kloply.layar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kloply.BelumRapor
import app.kloply.BukuPenjualan
import app.kloply.DaftarMenu
import app.kloply.HARI_RAPOR
import app.kloply.Kelompok
import app.kloply.Kurang
import app.kloply.MenuKurang
import app.kloply.R
import app.kloply.RaporKelompok
import app.kloply.hariJualan
import app.kloply.mesin.Dekat
import app.kloply.mesin.Golongan
import app.kloply.mesin.NilaiMenu
import app.kloply.mesin.PesanAntar
import app.kloply.mesin.Rentang
import app.kloply.mesin.angka
import app.kloply.mesin.persen
import app.kloply.mesin.rentangHari
import app.kloply.mesin.ribuan
import app.kloply.mesin.rupiah
import app.kloply.mesin.tanggal
import app.kloply.mesin.tanggalRentang
import app.kloply.Promo
import app.kloply.SetelanAntar
import app.kloply.BukuTambahan
import app.kloply.susunRapor
import app.kloply.teksBanyak
import app.kloply.tema.Bunyi
import app.kloply.tema.PesanBawah
import app.kloply.tema.tanya
import app.kloply.tema.BilahSub
import app.kloply.tema.ChipPilihan
import app.kloply.tema.GambarKosong
import app.kloply.tema.HurufKloply
import app.kloply.tema.Ilustrasi
import app.kloply.tema.IsianTeks
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.LembarBila
import app.kloply.tema.LembarUntuk
import app.kloply.tema.Panah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.bolehBergerak
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca
import app.kloply.tema.papanKetik
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToLong

/** Gelembung terbanyak di satu peta [D]; sisanya menjadi "+3 lagi". */
private const val BALON_TERBANYAK = 10

/** Baris per golongan sebelum "Lihat semua" [D]. */
private const val BARIS_GOLONGAN = 6

/** Ke mana tombol di Rapor membawa pengguna. */
class AksiRapor(val kembali: () -> Unit, val penjualan: () -> Unit, val menu: (String?) -> Unit)

/** Dihitung ulang hanya bila penjualan, menu, atau harganya berubah. */
@Composable
private fun ingatRapor(kelompok: Kelompok, rentang: Rentang?, jual: BukuPenjualan, daftar: DaftarMenu, tambahan: BukuTambahan): RaporKelompok =
    remember(kelompok, rentang, jual, daftar, tambahan) {
        derivedStateOf { susunRapor(kelompok, rentang ?: Rentang(jual.terakhir()), jual.isi, daftar, tambahan.antar, tambahan.promo, tambahan.gantiResep.associate { it.id to it.saat.atZone(jual.zona).toLocalDate() }) }
    }.value

/** Seberapa laku dan seberapa untung tiap menu, dibandingkan dengan kelompoknya sendiri (01_mekanisme.md §10). */
@Composable
fun LayarRapor(
    daftar: DaftarMenu,
    jual: BukuPenjualan,
    kelompok: Kelompok,
    onKelompok: (Kelompok) -> Unit,
    aksi: AksiRapor,
    tambahan: BukuTambahan = remember { BukuTambahan() },
    pesan: SnackbarHostState = remember { SnackbarHostState() },
) {
    val umpan = Kloply.umpan
    val teks = LocalResources.current
    var antar by rememberSaveable(stateSaver = IsianAntar.Penyimpan) { mutableStateOf<IsianAntar?>(null) }
    var promo by rememberSaveable(stateSaver = IsianPromo.Penyimpan) { mutableStateOf<IsianPromo?>(null) }
    val w = Kloply.warna
    val s = sisi()
    val tepi = Modifier.padding(horizontal = s)
    val hari = remember(jual) { derivedStateOf { hariJualan(jual.isi) } }.value
    // Tanpa dipilih, rentangnya selalu 14 hari jualan terakhir.
    var dipilih by rememberSaveable(stateSaver = PenyimpanRentang) { mutableStateOf<Rentang?>(null) }
    val rentang = dipilih?.takeIf { hari.isNotEmpty() && it.dari >= hari.first() && it.sampai <= hari.last() } ?: rentangHari(hari, HARI_RAPOR)
    val rapor = ingatRapor(kelompok, rentang, jual, daftar, tambahan)
    var pilihRentang by rememberSaveable { mutableStateOf(false) }
    var cara by rememberSaveable { mutableStateOf(false) }
    var simulasi by rememberSaveable { mutableStateOf<String?>(null) }
    val boleh = bolehBergerak()
    var bergerak by rememberSaveable { mutableStateOf(boleh) }
    var cari by rememberSaveable(kelompok) { mutableStateOf("") }
    val gulir = rememberLazyListState()
    val lingkup = rememberCoroutineScope()
    val navigasi = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    fun onKabar(isi: Int, urungkan: () -> Unit) {
        lingkup.launch { if (pesan.tanya(teks.getString(isi), teks.getString(R.string.umum_urungkan))) urungkan() }
    }

    // Kolom "Cari menu" ada di tengah daftar, jadi daftarnya menyempit saat papan ketik terbuka.
    Column(Modifier.fillMaxSize().statusBarsPadding().windowInsetsPadding(papanKetik())) {
        BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), aksi.kembali) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.rapor_judul), Modifier.semantics { heading() }, style = HurufKloply.layar, color = w.teks)
                Text("${teksBanyak(R.plurals.jual_menu, rapor.hasil.menu.size)}\u00A0· ${stringResource(R.string.rapor_ket)}", style = HurufKloply.keterangan, color = w.teks3)
            }
        }
        LazyColumn(Modifier.weight(1f).pudarBawah(), gulir, PaddingValues(bottom = navigasi + 40.dp)) {
            item {
                Row(
                    Modifier.padding(top = 8.dp).horizontalScroll(rememberScrollState()).padding(horizontal = s).selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) { Kelompok.entries.forEach { k -> ChipPilihan(stringResource(k.nama), k == kelompok, ringkas = true) { onKelompok(k) } } }
            }
            if (rentang != null) {
                item { BilahRentang(rentang, hari, { dipilih = it }, { pilihRentang = true }, tepi.padding(top = 16.dp)) }
            }
            item { CatatanRapor(rapor, tepi, aksi) }
            if (rapor.belum == null) {
                item(key = "peta") {
                    Peta(
                        rapor, bergerak && simulasi == null && !cara && !pilihRentang, tepi.padding(top = 20.dp),
                        onPilih = { id -> if (id != null) simulasi = id else lingkup.launch { gulir.animateScrollToItem(PETA + 2) } },
                    )
                }
                item {
                    Column(Modifier.padding(top = 12.dp)) {
                        Text(stringResource(R.string.rapor_ukuran), tepi, style = HurufKloply.keterangan, color = w.teks2)
                        // Jarak tepinya dikurangi 12 dp, sebesar bantalan tombolnya, supaya tulisannya sejajar walau barisnya turun.
                        FlowRow(Modifier.fillMaxWidth().padding(horizontal = s - 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            TombolGerak(bergerak) { bergerak = !bergerak }
                            TombolTeks(stringResource(R.string.rapor_cara), gaya = HurufKloply.label) { cara = true }
                        }
                    }
                }
            } else {
                item { BelumBisaRapor(rapor, hari.isEmpty(), tepi.padding(top = 20.dp), aksi) }
            }
            val semua = rapor.hasil.menu.sortedByDescending { it.menu.untungTotal }
            if (semua.size > 20) {
                item {
                    IsianTeks(
                        stringResource(R.string.menu_cari), stringResource(R.string.menu_nama_contoh), cari, { cari = it },
                        KeyboardOptions(imeAction = ImeAction.Search), tepi.padding(top = 20.dp),
                    )
                }
            }
            val kunci = cari.trim()
            if (semua.size > 20 && kunci.isNotEmpty()) {
                item { HasilCari(semua.filter { it.menu.nama.contains(kunci, ignoreCase = true) }, rapor, tepi.padding(top = 16.dp)) { simulasi = it } }
            } else if (rapor.belum != null) {
                if (semua.any { it.menu.terjual > 0 }) item { Bagian(stringResource(R.string.rapor_semua), semua, false, tepi) { simulasi = it } }
            } else {
                Golongan.entries.forEach { g ->
                    val isi = semua.filter { it.golongan == g }
                    if (isi.isNotEmpty()) item(key = g.name) { Bagian(stringResource(g.nama), isi, true, tepi) { simulasi = it } }
                }
            }
            if (rapor.hasil.terjual > 0) item { BarisAntar(tambahan.antar, tepi.padding(top = 24.dp)) { antar = IsianAntar.dari(tambahan.antar) } }
            if (rapor.hasil.terjual > 0) item { KakiRapor(rapor, tepi.padding(top = 24.dp)) }
        }
        PesanBawah(pesan, Modifier.align(Alignment.CenterHorizontally).navigationBarsPadding().padding(horizontal = s, vertical = 12.dp))
    }

    LembarUntuk(rentang.takeIf { pilihRentang }) { r ->
        LembarRentang(r, hari, jual.hariIni(), { pilihRentang = false }) { dipilih = it; pilihRentang = false }
    }
    LembarBila(cara) { LembarCaraRapor(rapor) { cara = false } }
    LembarUntuk(simulasi) { id ->
        val n = rapor.hasil.menu.find { it.menu.id == id }
        fun promoKini() = tambahan.promo.find { it.menuId == id && it.rentang.bentrok(rapor.rentang) }
        if (n != null) LembarSimulasi(
            n, rapor, daftar.menu(id)?.hargaJual ?: rapor.hargaTercatat[id] ?: n.menu.harga, promoKini() != null,
            // Satu lembar pada satu waktu: simulasinya ditutup dulu.
            onPromo = { if (simulasi == id) { simulasi = null; promo = IsianPromo.dari(id, promoKini()) } },
        ) { simulasi = null }
    }
    LembarUntuk(promo) { i ->
        val lama = remember(i) { tambahan.promo.find { it.id == i.lama } }
        val n = remember(i) { rapor.hasil.menu.find { it.menu.id == i.menuId } } ?: return@LembarUntuk
        // Promo lama tetap di rentangnya sendiri, walau Rapor sedang menampilkan rentang lain.
        val r = lama?.rentang ?: rapor.rentang
        LembarPromo(
            i, n.menu.nama, tanggalRentang(r), n.menu.terjual, rapor.hargaTercatat[i.menuId] ?: n.menu.harga,
            onTutup = { if (promo === i) { promo = null; simulasi = i.menuId } },
            onHapus = lama?.let { p ->
                {
                    if (promo === i) {
                        promo = null
                        tambahan.hapus(p)
                        umpan(Bunyi.HAPUS)
                        onKabar(R.string.promo_dihapus) { tambahan.simpan(p) }
                    }
                }
            },
        ) { porsi, harga ->
            if (promo === i) {
                promo = null
                val baru = Promo(lama?.id ?: tambahan.idBaru(), tambahan.sekarang(), i.menuId, r, porsi, harga)
                tambahan.simpan(baru)
                umpan(Bunyi.SIMPAN)
                onKabar(R.string.promo_tersimpan) { if (lama == null) tambahan.hapus(baru) else tambahan.simpan(lama) }
            }
        }
    }
    LembarUntuk(antar) { i ->
        fun ganti(baru: PesanAntar?, kabar: Int) {
            if (antar !== i) return
            antar = null
            val lama = tambahan.antar
            fun pasang(p: PesanAntar?) = SetelanAntar(tambahan.sekarang(), p ?: PesanAntar(0.0, 0.0)).let { if (p == null) tambahan.hapus(it) else tambahan.simpan(it) }
            pasang(baru)
            umpan(if (baru == null) Bunyi.HAPUS else Bunyi.SIMPAN)
            onKabar(kabar) { pasang(lama) }
        }
        LembarAntar(
            i, { if (antar === i) antar = null }, if (tambahan.antar == null) null else ({ ganti(null, R.string.antar_dihapus) }),
        ) { ganti(it, R.string.antar_tersimpan) }
    }
}

/** Potongan aplikasi pesan antar berlaku untuk semua menu, jadi pengaturannya cukup satu. */
@Composable
private fun BarisAntar(isi: PesanAntar?, modifier: Modifier, onClick: () -> Unit) {
    val w = Kloply.warna
    Row(
        modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).clickable(role = Role.Button, onClick = onClick).heightIn(min = 64.dp).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.antar_judul), style = HurufKloply.label, color = w.teks)
            Text(
                if (isi == null) stringResource(R.string.antar_kosong) else stringResource(R.string.antar_isi, persen(isi.bagian, 0), persen(isi.potongan)),
                Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks3,
            )
        }
        Panah()
    }
}

/** Letak peta di daftar yang tergulir: kelompok, rentang, catatan, lalu peta. Daftar menunya dua butir setelah peta. */
private const val PETA = 3

@Composable
private fun TombolGerak(bergerak: Boolean, onClick: () -> Unit) {
    val w = Kloply.warna
    Row(
        Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = onClick).heightIn(min = 48.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(painterResource(if (bergerak) R.drawable.ic_jeda else R.drawable.ic_putar), null, Modifier.size(18.dp), tint = w.teksAksen)
        Text(stringResource(if (bergerak) R.string.rapor_hentikan else R.string.rapor_gerakkan), style = HurufKloply.label, color = w.teksAksen)
    }
}

/** Yang membuat angkanya kurang tepat, dengan jalan membetulkannya (butir 79: bukan kartu). */
@Composable
private fun CatatanRapor(r: RaporKelompok, modifier: Modifier, aksi: AksiRapor) {
    if (r.hasil.terjual <= 0 || !r.resepContoh && !r.dibagiRata && r.resepDiganti.isEmpty()) return
    Column(modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (r.resepContoh) CatatanInfo(stringResource(R.string.rapor_contoh), R.string.lapor_buka_menu) { aksi.menu(null) }
        if (r.resepDiganti.isNotEmpty()) {
            CatatanInfo(stringResource(R.string.rapor_resep_diganti, r.resepDiganti.joinToString(", ") { (nama, tgl) -> "$nama (${tanggal(tgl)})" }), null) {}
        }
        if (r.dibagiRata) CatatanInfo(stringResource(R.string.rapor_dibagi), null) {}
    }
}

/** Sepuluh gelembung saja: satu dari tiap golongan dulu, lalu yang untung totalnya terbesar. */
internal fun pilihBalon(menu: List<NilaiMenu>): Pair<List<NilaiMenu>, Int> {
    val urut = menu.sortedByDescending { it.menu.untungTotal }
    if (urut.size <= BALON_TERBANYAK) return urut to 0
    val wakil = Golongan.entries.mapNotNull { g -> urut.find { it.golongan == g } }
    val isi = (wakil + urut).distinct().take(BALON_TERBANYAK - 1)
    return isi to urut.size - isi.size
}

@Composable
private fun Peta(r: RaporKelompok, bergerak: Boolean, modifier: Modifier, onPilih: (String?) -> Unit) {
    val (menu, sisa) = pilihBalon(r.hasil.menu)
    val isi = menu.map { n ->
        val golongan = stringResource(n.golongan.nama)
        IsiBalon(n.menu.id, n.menu.nama, stringResource(R.string.rapor_sebutan, n.menu.nama, golongan, ribuan(n.menu.terjual.roundToLong())), n.golongan, n.menu.untungTotal)
    } + if (sisa == 0) emptyList() else listOf(
        IsiBalon("", stringResource(R.string.rapor_lagi, sisa), teksBanyak(R.plurals.rapor_lagi_sebutan, sisa), null, 0.0),
    )
    Column(modifier.fillMaxWidth().kaca(SudutKartu).padding(8.dp)) {
        // Ganti kelompok: menunya berbeda, jadi memudar masuk lagi, bukan bergerak.
        key(r.kelompok) { BalonRapor(isi, bergerak, { onPilih(it.kunci.ifEmpty { null }) }) }
        Keterangan(Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp))
    }
}

/** Arti warna. Golongannya juga selalu tertulis di daftar, jadi warna bukan satu-satunya tanda. */
@Composable
private fun Keterangan(modifier: Modifier) {
    val w = Kloply.warna
    val nama = mapOf(
        Golongan.ANDALAN to R.string.rapor_andalan, Golongan.LARIS_TIPIS to R.string.rapor_laris_pendek,
        Golongan.UNTUNG_KURANG_LAKU to R.string.rapor_untung_pendek, Golongan.KURANG_SEMUA to R.string.rapor_kurang_pendek,
    )
    FlowRow(
        modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
        maxItemsInEachRow = 2,
    ) {
        nama.forEach { (g, teks) ->
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(12.dp).background(warnaBalon(g, w.gelap).badan, CircleShape))
                Text(stringResource(teks), style = HurufKloply.keterangan, color = w.teks2)
            }
        }
    }
}

@Composable
private fun Bagian(judul: String, isi: List<NilaiMenu>, digolongkan: Boolean, modifier: Modifier, onPilih: (String) -> Unit) {
    var buka by rememberSaveable { mutableStateOf(false) }
    // Dua baris lebih tidak pantas disembunyikan di balik tombol.
    val tampil = if (buka || isi.size <= BARIS_GOLONGAN + 2) isi else isi.take(BARIS_GOLONGAN)
    JudulBagian(judul, modifier)
    Column(modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
        tampil.forEach { n -> BarisRapor(n, if (digolongkan) n.dekat else null, null) { onPilih(n.menu.id) } }
        if (tampil.size < isi.size) {
            TombolTeks(stringResource(R.string.rapor_lihat_semua, isi.size), Modifier.padding(horizontal = 8.dp)) { buka = true }
        }
    }
}

@Composable
private fun HasilCari(isi: List<NilaiMenu>, r: RaporKelompok, modifier: Modifier, onPilih: (String) -> Unit) {
    if (isi.isEmpty()) {
        Text(stringResource(R.string.menu_tidak_ketemu), modifier, style = HurufKloply.kecil, color = Kloply.warna.teks2)
        return
    }
    Column(modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
        isi.take(30).forEach { n -> BarisRapor(n, null, if (r.belum == null) stringResource(n.golongan.nama) else null) { onPilih(n.menu.id) } }
    }
}

@Composable
private fun BarisRapor(n: NilaiMenu, dekat: Dekat?, golongan: String?, onClick: () -> Unit) {
    val w = Kloply.warna
    val m = n.menu
    val tanda = when {
        m.untung < 0 -> R.string.rapor_masih_rugi
        m.untung == 0L -> R.string.rapor_belum_untung
        else -> when (dekat) {
            Dekat.NYARIS_ANDALAN -> R.string.rapor_nyaris_andalan
            Dekat.NYARIS_LARIS -> R.string.rapor_nyaris_laris
            Dekat.NYARIS_UNTUNG -> R.string.rapor_nyaris_untung
            Dekat.RAWAN_TURUN -> R.string.rapor_rawan
            null -> null
        }
    }
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).heightIn(min = 60.dp).padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), itemVerticalAlignment = Alignment.CenterVertically) {
                Text(m.nama, style = HurufKloply.isi, color = w.teks)
                // Netral, bukan warna status: Rapor Menu bukan peringatan (01_visual_warna.md).
                if (tanda != null) {
                    Text(
                        stringResource(tanda), Modifier.background(w.cekung, CircleShape).padding(horizontal = 10.dp, vertical = 2.dp),
                        style = HurufKloply.keterangan, color = w.teks2,
                    )
                }
            }
            val untung = stringResource(if (m.untung < 0) R.string.rapor_baris_rugi else R.string.rapor_baris, ribuan(m.terjual.roundToLong()), rupiah(abs(m.untung)))
            Text(if (golongan == null) untung else "$golongan\n$untung", style = HurufKloply.kecil, color = w.teks3)
        }
        Panah()
    }
}

@Composable
private fun KakiRapor(r: RaporKelompok, modifier: Modifier) {
    val w = Kloply.warna
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (r.belum == null) {
            Text(stringResource(R.string.rapor_kaki, stringResource(r.kelompok.nama)), style = HurufKloply.keterangan, color = w.teks3)
        }
        if (r.tanpaCatatan.isNotEmpty()) {
            Text(stringResource(R.string.rapor_tanpa_catatan, sebut(r.tanpaCatatan)), style = HurufKloply.keterangan, color = w.teks3)
        }
    }
}

@Composable
private fun BelumBisaRapor(r: RaporKelompok, belumPernah: Boolean, modifier: Modifier, aksi: AksiRapor) {
    val w = Kloply.warna
    val (judul, isi) = alasanRapor(r, belumPernah)
    Column(modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 20.dp)) {
        GambarKosong(Ilustrasi.RAPOR, Modifier.align(Alignment.CenterHorizontally).padding(bottom = 16.dp))
        Text(judul, Modifier.padding(horizontal = 20.dp).semantics { heading() }, style = HurufKloply.kartu, color = w.teks)
        Text(isi, Modifier.padding(horizontal = 20.dp, vertical = 4.dp), style = HurufKloply.kecil, color = w.teks2)
        when (r.belum) {
            BelumRapor.BELUM_LENGKAP -> Column(Modifier.padding(top = 8.dp)) { r.belumLengkap.forEach { k -> BarisKurang(k) { aksi.menu(k.id) } } }
            BelumRapor.NOL, BelumRapor.SEDIKIT ->
                TombolUtama(stringResource(R.string.jual_judul), Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp), onClick = aksi.penjualan)
            BelumRapor.TANPA_MENU ->
                TombolKedua(stringResource(R.string.lapor_buka_menu), Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp)) { aksi.menu(null) }
            else -> Unit
        }
    }
}

@Composable
private fun alasanRapor(r: RaporKelompok, belumPernah: Boolean): Pair<String, String> {
    val nama = stringResource(r.kelompok.nama)
    return when (r.belum) {
        BelumRapor.TANPA_MENU -> stringResource(R.string.rapor_tanpa_menu, nama) to stringResource(R.string.rapor_tanpa_menu_isi)
        BelumRapor.BELUM_LENGKAP -> teksBanyak(R.plurals.rapor_belum_lengkap, r.belumLengkap.size) to stringResource(R.string.rapor_belum_lengkap_isi)
        BelumRapor.SEDIKIT -> stringResource(R.string.rapor_sedikit) to stringResource(R.string.rapor_sedikit_isi)
        BelumRapor.HARGA_BERUBAH ->
            stringResource(R.string.rapor_harga) to stringResource(R.string.rapor_harga_isi, sebut(r.hargaBerubah), HARI_RAPOR)
        BelumRapor.PENDEK -> teksBanyak(R.plurals.rapor_pendek, r.hariJualan) to stringResource(R.string.rapor_pendek_isi, HARI_RAPOR)
        BelumRapor.SAMA -> stringResource(R.string.rapor_sama) to stringResource(R.string.rapor_sama_isi)
        BelumRapor.NOL, null ->
            if (belumPernah) stringResource(R.string.rapor_nol) to stringResource(R.string.rapor_nol_isi)
            else stringResource(R.string.rapor_nol_kelompok, nama) to stringResource(R.string.rapor_nol_kelompok_isi)
    }
}

@Composable
private fun BarisKurang(k: MenuKurang, onClick: () -> Unit) {
    val w = Kloply.warna
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).heightIn(min = 60.dp).padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(k.nama, style = HurufKloply.isi, color = w.teks)
            Text(
                stringResource(
                    when (k.kurang) {
                        Kurang.HARGA -> R.string.menu_tanpa_harga
                        Kurang.RESEP -> R.string.menu_tanpa_resep
                        Kurang.HARGA_BAHAN -> R.string.menu_harga_kurang
                    },
                ),
                style = HurufKloply.kecil, color = w.teks3,
            )
        }
        Panah()
    }
}

/** Arti ukuran, warna, dan batasnya. Dibuka bila perlu, tidak dipajang (butir 77). */
@Composable
fun LembarCaraRapor(r: RaporKelompok, onTutup: () -> Unit) {
    val w = Kloply.warna
    val h = r.hasil
    Lembar(
        stringResource(R.string.rapor_cara), null, onTutup,
        kaki = { TombolKedua(stringResource(R.string.umum_tutup), Modifier.fillMaxWidth(), onClick = onTutup) },
    ) {
        Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            listOf(
                stringResource(R.string.cara_ukuran) to stringResource(R.string.cara_ukuran_isi),
                stringResource(R.string.cara_laku) to stringResource(
                    R.string.cara_laku_isi, h.menu.size, persen(h.batasLaku), angka(h.batasLaku * h.terjual, 0),
                ),
                stringResource(R.string.cara_untung) to stringResource(R.string.cara_untung_isi, rupiah(h.rataUntung.roundToLong())),
                stringResource(R.string.cara_tipis) to stringResource(R.string.cara_tipis_isi),
                stringResource(R.string.cara_belum) to stringResource(R.string.cara_belum_isi),
            ).forEach { (judul, isi) ->
                Column {
                    Text(judul, Modifier.semantics { heading() }, style = HurufKloply.angka, color = w.teks)
                    Text(isi, Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks2)
                }
            }
        }
    }
}

/** Pintu ke Rapor Menu di tab Menu, dengan satu kalimat yang paling berguna untuk kelompok yang sedang dibuka. */
@Composable
fun KartuRapor(daftar: DaftarMenu, jual: BukuPenjualan, tambahan: BukuTambahan, kelompok: Kelompok, modifier: Modifier, onBuka: () -> Unit) {
    val w = Kloply.warna
    val hari = remember(jual) { derivedStateOf { hariJualan(jual.isi) } }.value
    val rentang = rentangHari(hari, HARI_RAPOR)
    val rapor = ingatRapor(kelompok, rentang, jual, daftar, tambahan)
    Column(
        modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).clickable(role = Role.Button, onClick = onBuka).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.rapor_judul), style = HurufKloply.judul, color = w.teks)
            if (rentang != null) Text("${tanggalRentang(rentang)}\u00A0· ${teksBanyak(R.plurals.rentang_hari, hari.didalam(rentang))}", style = HurufKloply.keterangan, color = w.teks3)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Huruf besar butuh seluruh lebarnya untuk kalimatnya.
            if (rapor.belum == null && !hurufBesar()) BalonKecil(pilihBalon(rapor.hasil.menu).first.take(4), 88.dp)
            Text(
                if (rapor.belum == null) kalimatRapor(rapor) else if (hari.isEmpty()) stringResource(R.string.rapor_ajakan) else alasanRapor(rapor, false).first,
                Modifier.weight(1f), style = HurufKloply.kecil, color = if (rapor.belum == null) w.teks else w.teks2,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.rapor_buka), Modifier.weight(1f), style = HurufKloply.label, color = w.teksAksen)
            Panah(warna = w.teksAksen)
        }
    }
}

/** Yang rugi lebih dulu, lalu yang laris tetapi tipis, karena itu yang paling cepat terasa di kas. */
@Composable
private fun kalimatRapor(r: RaporKelompok): String {
    val urut = r.hasil.menu.filter { it.menu.terjual > 0 }.sortedByDescending { it.menu.terjual }
    urut.find { it.menu.untung < 0 }?.let { return stringResource(R.string.rapor_kalimat_rugi, it.menu.nama, rupiah(-it.menu.untung)) }
    urut.find { it.golongan == Golongan.LARIS_TIPIS }?.let { return stringResource(R.string.rapor_kalimat_laris, it.menu.nama) }
    urut.find { it.golongan == Golongan.UNTUNG_KURANG_LAKU }?.let { return stringResource(R.string.rapor_kalimat_untung, it.menu.nama) }
    return stringResource(R.string.rapor_kalimat_andalan, urut.maxBy { it.menu.untungTotal }.menu.nama)
}

/** Peta mini dari empat menu yang untung totalnya terbesar. Letaknya tetap; hanya warna dan urutannya yang mengikuti data. */
@Composable
private fun BalonKecil(menu: List<NilaiMenu>, lebar: Dp) {
    val gelap = Kloply.warna.gelap
    val kaca = Kloply.kaca
    val letak = listOf(Triple(0.50f, 0.36f, 0.50f), Triple(0.04f, 0.08f, 0.44f), Triple(0.56f, 0.02f, 0.28f), Triple(0.22f, 0.64f, 0.24f))
    Box(Modifier.size(lebar, lebar * 0.84f).clearAndSetSemantics {}) {
        menu.zip(letak).forEach { (n, l) ->
            Box(
                Modifier.offset(lebar * l.first, lebar * 0.84f * l.second).size(lebar * l.third)
                    .kacaBulat(warnaBalon(n.golongan, gelap), kaca),
            )
        }
    }
}
