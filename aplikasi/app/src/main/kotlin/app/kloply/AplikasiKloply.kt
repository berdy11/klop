package app.kloply

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import app.kloply.layar.AksiRapor
import app.kloply.layar.AksiRincian
import app.kloply.layar.AksiSemua
import app.kloply.layar.BagianKepalaCabang
import app.kloply.layar.CabangAktif
import app.kloply.layar.DenganPaket
import app.kloply.layar.LayarBeranda
import app.kloply.layar.LayarBuatan
import app.kloply.layar.LayarCabang
import app.kloply.layar.LayarCatat
import app.kloply.layar.LayarHitung
import app.kloply.layar.LayarImpor
import app.kloply.layar.LayarIsiHitung
import app.kloply.layar.LayarKirimHitung
import app.kloply.layar.LayarLainnya
import app.kloply.layar.LayarMasuk
import app.kloply.layar.LayarMenu
import app.kloply.layar.LayarPaket
import app.kloply.layar.LayarPembuka
import app.kloply.layar.LayarPenjualan
import app.kloply.layar.LayarPerkenalan
import app.kloply.layar.LayarPindah
import app.kloply.layar.LayarRapor
import app.kloply.layar.LayarResep
import app.kloply.layar.LayarRincian
import app.kloply.layar.LayarSemuaCabang
import app.kloply.layar.LayarSetuju
import app.kloply.layar.LayarSetup
import app.kloply.layar.LayarTerkirim
import app.kloply.layar.PilihanCepatHasil
import app.kloply.layar.LayarUndangan
import app.kloply.layar.LembarDilepas
import app.kloply.layar.LembarLembarPaket
import app.kloply.layar.LembarLembarPindah
import app.kloply.layar.LembarLink
import app.kloply.layar.LembarPakaiCabang
import app.kloply.layar.LembarPerluCocok
import app.kloply.layar.LembarPilihCabang
import app.kloply.layar.LokalKepala
import app.kloply.layar.LokalPaket
import app.kloply.layar.Pemicu
import app.kloply.layar.PenyimpanRentang
import app.kloply.layar.PindahDiCatat
import app.kloply.layar.ingatPindah
import app.kloply.layar.ingatUndangan
import app.kloply.layar.jaga
import app.kloply.layar.pemilihBerkas
import app.kloply.layar.pemilihFoto
import app.kloply.layar.pengaturPengingat
import app.kloply.layar.persiapan
import app.kloply.layar.sebutNama
import app.kloply.mesin.Rentang
import app.kloply.mesin.hariTanggal
import app.kloply.mesin.jam
import app.kloply.mesin.ribuan
import app.kloply.mesin.tanggalRentang
import app.kloply.mesin.tanggalTahun
import app.kloply.tema.Bunyi
import app.kloply.tema.GambarTab
import app.kloply.tema.IkonTab
import app.kloply.tema.Kloply
import app.kloply.tema.LembarUntuk
import app.kloply.tema.PesanBawah
import app.kloply.tema.bilahSistem
import app.kloply.tema.diamSaatKeluar
import app.kloply.tema.gantiHalaman
import app.kloply.tema.gantiTab
import app.kloply.tema.geserMaju
import app.kloply.tema.jarakBawah
import app.kloply.tema.latarCahaya
import app.kloply.tema.papanKetik
import app.kloply.tema.sisi
import app.kloply.tema.tanya
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

enum class Tab(@param:StringRes val nama: Int, val ikon: IkonTab) {
    BERANDA(R.string.tab_beranda, IkonTab.BERANDA),
    HITUNG(R.string.tab_hitung, IkonTab.HITUNG),
    CATAT(R.string.tab_catat, IkonTab.CATAT),
    MENU(R.string.tab_menu, IkonTab.MENU),
    LAINNYA(R.string.tab_lainnya, IkonTab.LAINNYA),
}

/** [dalam] menentukan arah gerakannya: lebih dalam berarti maju. */
private enum class Halaman(val dalam: Int) {
    TAB(0), CABANG(1), SEMUA(1), PINDAH(2), SETUP(1), ISI(1), KIRIM(2), TERKIRIM(3), RINCIAN(1), RAPOR(1), PAKET(1), MASUK(1), SETUJU(1), RESEP(2), JUAL(2), IMPOR(3), BUATAN(3)
}

/** Paling lama menunggu kiriman terbaru sebelum hitungan karyawan disetujui [D]. */
private const val TUNGGU_KIRIMAN = 4_000L

private enum class Pintu { PEMBUKA, KENAL, MASUK, UTAMA, UNDANGAN }

@Composable
fun AplikasiKloply(setelan: Setelan, sambungan: Sambungan? = remember { sambunganServer() }, titipan: TitipanImpor = remember { TitipanImpor() }) {
    val konteks = LocalContext.current.applicationContext
    val basis = remember { BasisData(konteks) }
    val semuaCabang = { basis.bacaTambahan().filterIsInstance<Cabang>().mapTo(linkedSetOf(Cabang.PERTAMA)) { it.id } }
    val kosongkanDraf: () -> () -> Unit = {
        val kembalikan = semuaCabang().map { c ->
            val hitungan = SimpananHp(konteks, c)
            val penjualan = DrafHp(konteks, perCabang("draf_penjualan", c))
            val lama = hitungan.baca() to penjualan.baca()
            hitungan.kosongkan()
            penjualan.tulis(emptyMap())
            // Link hitung tidak ikut dikembalikan: isinya di server mungkin sudah dihapus.
            LinkHitung.lupakan(DrafHp(konteks, perCabang("link", c)));
            {
                lama.first.forEach { (id, n) -> hitungan.tulis(id, n) }
                penjualan.tulis(lama.second)
            }
        };
        { kembalikan.forEach { it() } }
    }
    val cadangan = remember {
        sambungan?.let {
            Cadangan(
                Akun(it, DrafHp(konteks, "akun")), DrafHp(konteks, "cadangan"), basis, DrafHp(konteks, "setup"), setelan,
                kosongkanDraf = { kosongkanDraf() }, pindahkanDraf = { ke -> semuaCabang().forEach { SimpananHp(konteks, it).pindahkan(ke) } },
            )
        }
    }
    val isiHp = remember { IsiHp(basis, DrafHp(konteks, "setup"), setelan, kosongkanDraf, akanDiganti = { cadangan?.isiAkanDiganti() }) }
    val langganan = remember { if (BuildConfig.LANGGANAN) Langganan(DrafHp(konteks, "langganan"), tokoPlay(konteks), cadangan) else null }
    // Isi HP diganti cadangan atau file ekspor, atau cabangnya diganti: semua layar dibangun ulang dari isi yang baru.
    // Mengganti cabang tetap di tab yang sama, dan yang sedang diisi di cabang sebelumnya kembali saat cabang itu dibuka lagi.
    val tab = rememberSaveable(cadangan?.dikembalikan, isiHp.diganti) { mutableStateOf(Tab.BERANDA) }
    val simpanan = rememberSaveableStateHolder()
    val kunci = "${cadangan?.dikembalikan}|${isiHp.diganti}|${setelan.cabang}"
    key(kunci) { simpanan.SaveableStateProvider(kunci) { IsiAplikasi(basis, setelan, cadangan, sambungan, titipan, isiHp, langganan, tab) } }
}

@Composable
private fun IsiAplikasi(basis: BasisData, setelan: Setelan, cadangan: Cadangan?, sambungan: Sambungan?, titipan: TitipanImpor, isiHp: IsiHp, langganan: Langganan?, tab: MutableState<Tab>) {
    val konteks = LocalContext.current.applicationContext
    // Cabang yang terakhir dibuka bisa sudah ditutup di HP lain, atau tidak ada lagi setelah isi HP diganti.
    val semuaCabang = remember { basis.bacaTambahan().filterIsInstance<Cabang>().filter { it.ditutup == null } }
    val cabang = remember { if (cadangan?.peran == Peran.KEPALA) setelan.cabang else (semuaCabang.find { it.id == setelan.cabang } ?: semuaCabang.find { it.id == Cabang.PERTAMA } ?: semuaCabang.firstOrNull())?.id ?: Cabang.PERTAMA }
    val link = remember { linkHitung(sambungan, DrafHp(konteks, perCabang("link", cabang))) }
    val linkLain = remember {
        semuaCabang.filter { it.id != cabang }.mapNotNull { c -> linkHitung(sambungan, DrafHp(konteks, perCabang("link", c.id)))?.let { c.id to it } }.toMap()
    }
    val usaha = remember {
        val buku = BukuCatatan(basis, cabang)
        val jual = BukuPenjualan(basis, DrafHp(konteks, perCabang("draf_penjualan", cabang)), cabang = cabang)
        val daftar = DaftarMenu(basis, buku, jual::pernah)
        val setup = SetupAwal(DrafHp(konteks, "setup")) { negaraHp(konteks) }
        val riwayat = BukuHitungan(basis, jamHitung = { setup.jam }, cabang = cabang, cepat = { setelan.hitungCepat })
        val tambahan = BukuTambahan(basis, cabang)
        val pantauan = langganan?.let { Pantauan(it, daftar, buku, tambahan) }
        Usaha(
            HitunganStok(SimpananHp(konteks, cabang)) { bahanHitung(daftar, riwayat, pantauan?.dipantau) }, buku, daftar, jual, riwayat, setup, setelan, cadangan, link, tambahan, isiHp, pantauan, linkLain = linkLain,
        ).also(setup::sesuaikan)
    }
    LaunchedEffect(Unit) {
        val pengingat = Pengingat(konteks)
        snapshotFlow { usaha.jadwalIngat().takeIf { setelan.ingatkan } to usaha.hitungan.total }
            .collect { (jadwal, bahan) -> pengingat.atur(jadwal?.saat, bahan, jadwal?.cabang.orEmpty()) }
    }
    LaunchedEffect(Unit) {
        val dipakai = usaha.tambahan.semua.mapNotNullTo(HashSet()) { (it as? CatatanTim)?.foto }
        withContext(Dispatchers.IO) { Foto(konteks).bersihkan(dipakai) }
    }
    val hidup = LocalLifecycleOwner.current.lifecycle
    if (langganan != null) LaunchedEffect(hidup) { hidup.repeatOnLifecycle(Lifecycle.State.RESUMED) { langganan.ikuti() } }
    if (cadangan != null) {
        LaunchedEffect(Unit) { cadangan.ikuti(usaha) }
        LaunchedEffect(hidup) { hidup.repeatOnLifecycle(Lifecycle.State.STARTED) { cadangan.jaga(usaha) } }
    }
    if (link != null) {
        LaunchedEffect(hidup) { hidup.repeatOnLifecycle(Lifecycle.State.STARTED) { (linkLain.values + link).forEach { launch { it.ikuti() } } } }
        LaunchedEffect(Unit) {
            val kabar = KabarLink(konteks, sambungan)
            snapshotFlow {
                val nama = usaha.cabangBuka.takeIf { usaha.bercabang }.orEmpty().associate { it.id to it.nama }
                setelan.kabari to (linkLain + (cabang to link)).filterKeys { it == cabang || it in nama }.map { (id, l) -> LinkDiperiksa(id, nama[id], l.aktif, l.kiriman.size) }
            }.collect { (nyala, semua) -> kabar.atur(nyala, semua, cabang) }
        }
    }
    var masuk by rememberSaveable { mutableStateOf(false) }
    // Hanya sekali, untuk pengguna baru. Kembali dari persiapan ke perkenalan tidak mengulangnya.
    var dibuka by rememberSaveable { mutableStateOf(usaha.setup.kenal || (cadangan?.dikembalikan ?: 0) > 0) }
    // Undangan cabang bisa datang kapan saja lewat link. Kosong berarti kodenya ditempel sendiri.
    var undangan by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(titipan.undangan) {
        titipan.undangan?.let { undangan = it }
        titipan.undangan = null
    }
    val kode = undangan
    val pintu = when {
        cadangan != null && kode != null -> Pintu.UNDANGAN
        usaha.setup.kenal -> Pintu.UTAMA
        !dibuka -> Pintu.PEMBUKA
        // Yang ganti HP bisa mengambil catatannya sebelum persiapan.
        cadangan != null && masuk -> Pintu.MASUK
        else -> Pintu.KENAL
    }
    val geser = geserMaju(30.dp)
    val layar = LocalActivity.current
    // Yang sedang dikerjakan tetap ada setelah undangannya ditutup.
    val simpan = rememberSaveableStateHolder()
    CompositionLocalProvider(LokalKepala provides usaha.kepalaCabang) { AnimatedContent(pintu, Modifier.background(Kloply.warna.latar), { gantiHalaman(targetState > initialState, geser) }, label = "pintu") { p ->
        when (p) {
            Pintu.PEMBUKA -> LayarPembuka { dibuka = true }
            Pintu.UTAMA -> simpan.SaveableStateProvider(p) { AlurUtama(usaha, titipan, tab, onUndangan = if (cadangan == null) null else ({ undangan = "" })) }
            Pintu.MASUK -> cadangan?.let { c ->
                LayarMasuk(c, usaha::untukCadangan, onTutup = { masuk = false }, onSelesai = { usaha.setup.kenal = true })
            }
            Pintu.KENAL -> LayarPerkenalan(
                onBahasa = { layar?.pakaiBahasa(it, setelan) },
                onMulai = { usaha.setup.kenal = true }, onMasuk = if (cadangan == null) null else ({ masuk = true }),
                onUndangan = if (cadangan == null) null else ({ undangan = "" }),
            )
            Pintu.UNDANGAN -> cadangan?.let { c ->
                // Setelah ditutup, isinya tetap terlihat sampai layarnya selesai bergeser.
                val tampil = remember { arrayOf("") }
                if (kode != null) tampil[0] = kode
                LayarUndangan(usaha, c, ingatUndangan(c), tampil[0]) { undangan = null }
            }
        }
    } }
    LembarUntuk(cadangan?.dikeluarkan) { nama -> LembarDilepas(nama) { cadangan?.dikeluarkan = null } }
}

@Composable
fun AlurUtama(
    usaha: Usaha, titipan: TitipanImpor = remember { TitipanImpor() }, tabDipilih: MutableState<Tab> = rememberSaveable { mutableStateOf(Tab.BERANDA) },
    onUndangan: (() -> Unit)? = null,
) = DenganPaket(usaha) { IsiAlur(usaha, titipan, tabDipilih, onUndangan) }

@Composable
private fun IsiAlur(usaha: Usaha, titipan: TitipanImpor, tabDipilih: MutableState<Tab>, onUndangan: (() -> Unit)?) {
    val konteks = LocalContext.current
    val paket = LokalPaket.current
    // Layar yang dibuka lagi setelah "Pilih paket" ditutup.
    var sebelumPaket by rememberSaveable { mutableStateOf(Halaman.TAB) }
    val hitungan = usaha.hitungan
    val daftar = usaha.daftar
    val jual = usaha.jual
    val setup = usaha.setup
    var tab by tabDipilih
    var halaman by rememberSaveable { mutableStateOf(if (setup.selesai || setup.ditunda || usaha.kepalaCabang) Halaman.TAB else Halaman.SETUP) }
    var posisi by rememberSaveable { mutableIntStateOf(0) }
    var membetulkan by rememberSaveable { mutableStateOf(false) }
    var kosong by rememberSaveable { mutableIntStateOf(0) }
    var adaLaporan by rememberSaveable { mutableStateOf(false) }
    var rincianNama by rememberSaveable { mutableStateOf("") }
    // Null: laporan terbaru.
    var rincianPeriode by rememberSaveable(stateSaver = PenyimpanRentang) { mutableStateOf<Rentang?>(null) }
    // Resep dan penjualan yang dibuka dari rincian bahan kembali ke rincian itu.
    var kembaliKe by rememberSaveable { mutableStateOf(Halaman.TAB) }
    // Beranda tetap di posisi gulirnya setelah rincian ditutup.
    val simpan = rememberSaveableStateHolder()
    var resepId by rememberSaveable { mutableStateOf("") }
    var lihatContoh by rememberSaveable { mutableStateOf(false) }
    // Tab Menu dan Rapor Menu membuka kelompok yang sama. Bakeri dan warung tidak dibukakan kelompok Kopi yang kosong.
    var kelompokPilihan by rememberSaveable { mutableStateOf<Kelompok?>(null) }
    val kelompok = kelompokPilihan ?: daftar.menu.firstOrNull()?.kelompok ?: Kelompok.KOPI
    var bukaMenu by rememberSaveable { mutableStateOf<String?>(null) }
    // Menu sebelum resepnya dibuka, untuk "Urungkan".
    var sebelumResep by remember { mutableStateOf<Menu?>(null) }
    // Resep masak yang sedang dibuka; yang terakhir yang tampil, karena saus bisa dibuat dari bahan buatan sendiri juga.
    var buatanId by rememberSaveable { mutableStateOf(emptyList<String>()) }
    val sebelumBuatan = remember { HashMap<String, Bahan>() }
    var isianJual by rememberSaveable(stateSaver = IsianJual.Penyimpan) { mutableStateOf<IsianJual?>(null) }
    // Layar yang dibuka lagi bila memasukkan penjualan dibatalkan.
    var imporDari by rememberSaveable { mutableStateOf(Halaman.TAB) }
    // Layar yang dibuka lagi setelah masuk akun; laporan yang sedang dibaca tidak hilang.
    var masukDari by rememberSaveable { mutableStateOf(Halaman.TAB) }
    var mencocokkan by rememberSaveable { mutableStateOf(false) }
    // Lembar link hitung: false untuk membagikan, true untuk minta hitung ulang.
    var membagikan by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var menyetujui by remember { mutableStateOf(false) }
    var pilihCabang by rememberSaveable { mutableStateOf(false) }
    val pindah = ingatPindah(usaha)
    // Halaman yang dibuka lagi setelah Pindah bahan ditutup.
    var pindahDari by rememberSaveable { mutableStateOf(Halaman.TAB) }
    val pesan = remember { SnackbarHostState() }
    val teks = LocalResources.current
    val lingkup = rememberCoroutineScope()
    val tersimpan = stringResource(R.string.isi_tersimpan, hitungan.terisi)
    val dikosongkan = stringResource(R.string.hitung_dikosongkan)
    val urungkan = stringResource(R.string.umum_urungkan)
    val umpan = Kloply.umpan
    val cabang = if (usaha.bercabang) usaha.namaCabang() else null

    fun kabari(teks: String, onUrungkan: (() -> Unit)? = null): Job = lingkup.launch {
        if (onUrungkan == null) {
            pesan.currentSnackbarData?.dismiss()
            pesan.showSnackbar(teks)
        } else if (pesan.tanya(teks, urungkan)) {
            onUrungkan()
        }
    }

    fun mulai() {
        pesan.currentSnackbarData?.dismiss()
        // Tanpa bahan, tab Hitung menjelaskan apa yang harus diisi dulu.
        if (hitungan.total == 0) {
            tab = Tab.HITUNG
            return
        }
        posisi = hitungan.lanjutDari()
        membetulkan = false
        halaman = Halaman.ISI
    }

    fun tutupIsi() {
        pesan.currentSnackbarData?.dismiss()
        if (membetulkan) {
            halaman = Halaman.KIRIM
        } else {
            tab = Tab.HITUNG
            halaman = Halaman.TAB
            if (hitungan.terisi > 0) kabari(tersimpan)
        }
    }

    fun selesai() {
        simpan.removeState(Tab.BERANDA)
        tab = if (adaLaporan) Tab.BERANDA else Tab.HITUNG
        halaman = Halaman.TAB
    }

    fun bukaResep(id: String) {
        pesan.currentSnackbarData?.dismiss()
        resepId = id
        kembaliKe = halaman
        sebelumResep = daftar.menu(id)
        halaman = Halaman.RESEP
    }

    fun tutupResep() {
        halaman = kembaliKe
        val lama = sebelumResep
        val kini = daftar.menu(resepId) ?: return
        if (lama == null || lama.resep == kini.resep && lama.hasil == kini.hasil) return
        umpan(Bunyi.SIMPAN)
        val lepasTanda = usaha.tandaiResep(listOf(lama))
        kabari(teks.getString(R.string.resep_tersimpan, kini.nama)) {
            lepasTanda()
            daftar.menu(lama.id)?.let { daftar.taruh(it.copy(resep = lama.resep, hasil = lama.hasil, contoh = lama.contoh)) }
        }
    }

    fun bukaBuatan(id: String) {
        pesan.currentSnackbarData?.dismiss()
        daftar.bahan(id)?.let { sebelumBuatan[id] = it }
        buatanId = buatanId - id + id
        halaman = Halaman.BUATAN
    }

    fun tutupBuatan() {
        val id = buatanId.lastOrNull()
        buatanId = buatanId.dropLast(1)
        if (buatanId.isEmpty()) halaman = Halaman.RESEP
        val lama = id?.let(sebelumBuatan::remove) ?: return
        val kini = daftar.bahan(id) ?: return
        if (lama.buatan == kini.buatan) return
        umpan(Bunyi.SIMPAN)
        val lepasTanda = usaha.tandaiResep(daftar.menu.filter { m -> m.resep.any { it.bahanId == id } })
        kabari(teks.getString(R.string.resep_tersimpan, kini.nama)) {
            lepasTanda()
            daftar.taruh(lama)
        }
    }

    fun bukaJual(i: IsianJual) {
        pesan.currentSnackbarData?.dismiss()
        isianJual = i
        if (halaman != Halaman.JUAL) kembaliKe = halaman
        halaman = Halaman.JUAL
    }

    fun tutupJual() {
        val i = isianJual
        isianJual = null
        halaman = kembaliKe
        val lama = i?.ubahId?.let { id -> jual.isi.find { it.id == id } }
        if (i == null) return
        if (lama != null) {
            if (IsianJual.dari(lama).teks == i.teks) return
            lingkup.launch { if (pesan.tanya(teks.getString(R.string.catat_belum_disimpan), teks.getString(R.string.catat_buka_lagi))) bukaJual(i) }
        } else {
            val terisi = jual.terisiDraf { daftar.menu(it) != null }
            if (terisi > 0) kabari(teks.teksBanyak(R.plurals.jual_tertunda, terisi))
        }
    }

    fun bukaImpor(i: IsianImpor) {
        pesan.currentSnackbarData?.dismiss()
        titipan.isian = i
        if (halaman != Halaman.IMPOR) imporDari = halaman
        halaman = Halaman.IMPOR
    }

    val pilihFile = pemilihBerkas(::bukaImpor)
    val bukaFoto = pemilihFoto(pesan, ::bukaImpor)

    /** Persiapan pertama tidak pernah tertahan paywall [D] (desain/05_aturan_sementara.md P7). */
    fun jagaFoto(aksi: () -> Unit) =
        if (halaman == Halaman.SETUP || halaman == Halaman.IMPOR && imporDari == Halaman.SETUP) aksi() else paket.jaga(Pemicu.FOTO, aksi)
    val pilihFoto = { jagaFoto(bukaFoto) }

    /** Catatan yang sudah ditempel tetapi belum disimpan dibuka lagi, bukan diganti kolom kosong. */
    fun tempelCatatan() = bukaImpor(titipan.isian?.takeIf { it.asal == AsalImpor.CATATAN && it.teks.isNotBlank() } ?: IsianImpor(AsalImpor.CATATAN))

    fun tutupImpor() {
        val i = titipan.isian
        halaman = imporDari
        if (i?.tahap is TahapImpor.Cek || i?.tahap is TahapImpor.PilihTanggal) {
            lingkup.launch { if (pesan.tanya(teks.getString(R.string.impor_belum_disimpan), teks.getString(R.string.catat_buka_lagi))) bukaImpor(i) }
        }
    }

    fun imporTersimpan(h: HasilImpor) {
        titipan.isian = null
        when (imporDari) {
            Halaman.SETUP -> { jual.hapusDraf(); setup.pakaiJual(usaha, h.penjualan); halaman = Halaman.SETUP }
            Halaman.JUAL -> { isianJual = null; halaman = kembaliKe }
            else -> halaman = imporDari
        }
        umpan(Bunyi.SIMPAN)
        if (h.penjualan.isEmpty()) return
        val r = tanggalRentang(Rentang(h.penjualan.minOf { it.rentang.dari }, h.penjualan.maxOf { it.rentang.sampai }))
        kabari(
            if (h.menunggu > 0) teks.getString(R.string.impor_tersimpan_tahan, r, ribuan(h.menunggu)) else teks.getString(R.string.impor_tersimpan, r, ribuan(h.porsi)),
            h.urungkan,
        )
    }

    // File atau pesan yang dibagikan dari aplikasi lain, misalnya WhatsApp.
    LaunchedEffect(titipan.kiriman) {
        val k = titipan.kiriman ?: return@LaunchedEffect
        titipan.kiriman = null
        val buka = { bukaImpor(if (k.alamat != null) IsianImpor(AsalImpor.FILE, k.alamat) else IsianImpor(AsalImpor.CATATAN, teks = k.teks.orEmpty()).also { it.tahap = TahapImpor.Membaca }) }
        if (k.alamat != null && konteks.contentResolver.getType(k.alamat)?.startsWith("image/") == true) jagaFoto(buka) else buka()
    }

    fun pindahTab(t: Tab) {
        pesan.currentSnackbarData?.dismiss()
        tab = t
        halaman = Halaman.TAB
    }

    fun tanya(isi: String, tombol: Int, aksi: () -> Unit) {
        lingkup.launch { if (pesan.tanya(isi, teks.getString(tombol))) aksi() }
    }

    // Paketnya hanya untuk satu cabang, padahal cabang yang buka lebih dari satu, misalnya setelah berhenti dari paket Usaha.
    val satuCabang = paket != null && usaha.bercabang && !usaha.hak.bolehTambahCabang(1)
    var pakaiCabang by rememberSaveable { mutableStateOf<String?>(null) }

    /** Seluruh layarnya dibangun ulang dari catatan cabang itu, di tab yang sama. */
    fun gantiCabang(id: String, kabar: KabarCabang? = null, disetujui: Boolean = false) {
        pesan.currentSnackbarData?.dismiss()
        pilihCabang = false
        if (satuCabang && id != usaha.cabang && kabar == null && !disetujui) {
            titipan.keCabang = null
            pakaiCabang = id
            return
        }
        halaman = Halaman.TAB
        if (id == usaha.cabang) return
        titipan.gantiCabang(usaha.cabang, id)
        titipan.kabarCabang = kabar ?: KabarCabang(teks.getString(R.string.cabang_sekarang, usaha.namaCabang(id)))
        usaha.setelan.cabang = id
    }

    LaunchedEffect(titipan.kabarCabang) {
        val kabar = titipan.kabarCabang ?: return@LaunchedEffect
        titipan.kabarCabang = null
        kabari(kabar.isi, kabar.urungkan?.let { urungkanCabang -> { urungkanCabang(usaha) } })
    }

    // Notifikasi milik satu cabang: cabangnya dibuka dulu, lalu layar yang baru meneruskannya. Yang sedang mengisi sesuatu tidak dipindahkan.
    LaunchedEffect(titipan.keCabang) {
        val id = titipan.keCabang ?: return@LaunchedEffect
        if (id != usaha.cabang && halaman == Halaman.TAB && usaha.cabangBuka.any { it.id == id }) gantiCabang(id) else titipan.keCabang = null
    }

    // Dari pengingat. Yang sedang mengisi sesuatu tidak dipindahkan.
    LaunchedEffect(titipan.keHitung, titipan.keCabang) {
        if (titipan.keCabang != null) return@LaunchedEffect
        if (titipan.keHitung) {
            titipan.keHitung = false
            if (halaman == Halaman.TAB) pindahTab(Tab.HITUNG)
        }
    }

    // Dari notifikasi hitungan karyawan. Kirimannya baru diambil begitu aplikasinya terbuka.
    LaunchedEffect(titipan.keSetuju, titipan.keCabang) {
        if (titipan.keCabang != null) return@LaunchedEffect
        val link = usaha.link
        if (titipan.keSetuju && link != null) {
            if (halaman == Halaman.TAB) {
                pindahTab(Tab.HITUNG)
                val ada = withTimeoutOrNull(TUNGGU_KIRIMAN) { snapshotFlow { link.kiriman.isNotEmpty() }.first { it } }
                if (ada == true && halaman == Halaman.TAB && tab == Tab.HITUNG) halaman = Halaman.SETUJU
            }
        }
        titipan.keSetuju = false
    }

    fun tampilkanContoh(ya: Boolean) {
        simpan.removeState(Tab.BERANDA)
        lihatContoh = ya
    }

    fun keluarSetup(selesai: Boolean) {
        setup.ditunda = !selesai
        setup.selesai = selesai
        pindahTab(Tab.BERANDA)
        if (selesai) umpan(Bunyi.SETUJUI) else kabari(teks.getString(R.string.setup_tersimpan))
    }

    fun lanjutkanSetup() {
        pesan.currentSnackbarData?.dismiss()
        setup.lanjutkan(usaha)
        halaman = Halaman.SETUP
    }

    /** Server menolak perubahan apa pun untuk cabang yang sudah ditutup, dan untuk sisi cabang lain dari kepala cabang, jadi catatannya hanya bisa dibaca. */
    fun selamaBuka(d: DuaSisi, aksi: () -> Unit) {
        val tutup = usaha.sudahDitutup(d)
        when {
            tutup != null -> kabari(teks.getString(R.string.pindah_tutup, tutup.nama))
            !usaha.bolehTerima(d) && !usaha.bolehKirim(d) -> kabari(teks.getString(R.string.pindah_dari_tujuan, usaha.namaCabang(d.ke)))
            else -> aksi()
        }
    }

    fun bukaPindah() {
        pesan.currentSnackbarData?.dismiss()
        pindahDari = halaman
        halaman = Halaman.PINDAH
    }

    fun tutupRincian() {
        halaman = Halaman.TAB
    }

    fun setujui(p: PilihanLink, pilih: Map<Int, PilihAngka>, sampai: LocalDate) {
        val link = usaha.link ?: return
        menyetujui = true
        lingkup.launch {
            // Perbaikan yang baru dikirim karyawan tidak boleh terlewat. Tanpa sinyal, yang sudah ada di HP ini yang dipakai.
            val ambil = lingkup.launch { link.ambil() }
            withTimeoutOrNull(TUNGGU_KIRIMAN) { ambil.join() }
            menyetujui = false
            if (halaman != Halaman.SETUJU || link.aktif?.token != p.link.token || link.kiriman != p.kiriman) return@launch
            val hasil = p.hasil(pilih)
            val lama = usaha.riwayat.untuk(sampai)
            val baru = usaha.riwayat.setujui(hasil, sampai)
            val lepasJejak = listOfNotNull(
                lama?.let { usaha.tambahan.diubah(it, baru) },
                // Angka karyawan yang dibetulkan sebelum disetujui ikut tercatat di riwayat perubahan.
                hasil.dibetulkan.takeIf { it.isNotEmpty() }?.let { asli ->
                    usaha.tambahan.diubah(baru.copy(isi = baru.isi.mapNotNull { b -> asli[b.bahanId]?.let { b.copy(jumlah = it) } }), baru)
                },
            )
            val dilepas = link.lepas()
            lingkup.launch { link.bersihkan() }
            simpan.removeState(Tab.BERANDA)
            tab = if (usaha.riwayat.isi.size > 1) Tab.BERANDA else Tab.HITUNG
            halaman = Halaman.TAB
            umpan(Bunyi.SETUJUI)
            kabari(if (hasil.oleh.isEmpty()) teks.getString(R.string.setuju_jadi_tanpa_nama) else teks.getString(R.string.setuju_jadi, sebutNama(teks, hasil.oleh))) {
                if (lama == null) usaha.riwayat.hapus(baru) else usaha.riwayat.taruh(lama)
                lepasJejak.forEach { it() }
                dilepas?.let(link::kembalikan)
            }
        }
    }

    fun tutupRapor() {
        simpan.removeState(Halaman.RAPOR)
        tab = Tab.MENU
        halaman = Halaman.TAB
    }

    // Dikabarkan di sini, karena layar masuknya ikut hilang saat isinya diganti.
    val dikembalikan = usaha.cadangan?.kabar
    LaunchedEffect(dikembalikan) {
        if (dikembalikan != null) {
            usaha.cadangan?.kabar = null
            kabari(
                if (usaha.kepalaCabang) teks.getString(R.string.undang_diterima, usaha.namaCabang(usaha.cabang)) else teks.getString(R.string.masuk_kembali, dikembalikan),
            )
        }
    }

    val dikosongkanUang = usaha.cadangan?.uangDikosongkan ?: 0
    LaunchedEffect(dikosongkanUang) {
        if (dikosongkanUang > 0) {
            usaha.cadangan?.uangDikosongkan = 0
            kabari(teks.getString(R.string.negara_uang_kosong, setup.negara.mataUang.kode, ribuan(dikosongkanUang.toLong())))
        }
    }

    val sebelum = usaha.isiHp?.sebelum
    LaunchedEffect(sebelum) {
        if (sebelum != null) {
            usaha.isiHp?.sebelum = null
            kabari(teks.getString(R.string.masukkan_jadi)) { lingkup.launch { usaha.isiHp?.ganti(sebelum, null) } }
        }
    }

    // Yang sedang menghitung, memasukkan, atau membuka resep tidak dipindahkan ke bahan lain oleh perubahan dari HP lain.
    val memakaiMenu = pindah.isian != null || pindah.terima != null ||
        halaman !in setOf(Halaman.TAB, Halaman.TERKIRIM, Halaman.RINCIAN, Halaman.RAPOR, Halaman.MASUK, Halaman.CABANG, Halaman.SEMUA, Halaman.PINDAH, Halaman.PAKET)
    SideEffect { usaha.cadangan?.tahanMenu = memakaiMenu }

    // Gestur kembali: isi yang sudah diketik tidak pernah hilang (kebijakan/google_play.md UIX-1).
    BackHandler(halaman != Halaman.TAB || tab != Tab.BERANDA || lihatContoh) {
        when (halaman) {
            // Persiapan mengatur langkah mundurnya sendiri.
            Halaman.SETUP -> Unit
            Halaman.TAB -> if (tab != Tab.BERANDA) tab = Tab.BERANDA else tampilkanContoh(false)
            Halaman.ISI -> tutupIsi()
            Halaman.KIRIM -> { membetulkan = false; halaman = Halaman.ISI }
            Halaman.TERKIRIM -> selesai()
            Halaman.RESEP -> tutupResep()
            Halaman.BUATAN -> tutupBuatan()
            Halaman.JUAL -> tutupJual()
            Halaman.RINCIAN -> tutupRincian()
            Halaman.RAPOR -> tutupRapor()
            Halaman.IMPOR -> tutupImpor()
            Halaman.PINDAH -> halaman = pindahDari
            Halaman.PAKET -> halaman = sebelumPaket
            Halaman.MASUK -> { halaman = masukDari; masukDari = Halaman.TAB }
            Halaman.SETUJU, Halaman.CABANG, Halaman.SEMUA -> halaman = Halaman.TAB
        }
    }

    val geser = geserMaju(30.dp)
    AnimatedContent(
        halaman, Modifier.fillMaxSize().latarCahaya(), { gantiHalaman(targetState.dalam >= initialState.dalam, geser) }, label = "halaman",
    ) { h ->
        Box(Modifier.fillMaxSize().diamSaatKeluar(h != halaman)) { when (h) {
            Halaman.SETUP -> LayarSetup(
                usaha, pesan, onPerkenalan = { setup.kenal = false }, onNanti = { keluarSetup(false) }, onSelesai = { keluarSetup(true) },
                onFile = pilihFile, onFoto = pilihFoto, onTempel = ::tempelCatatan,
            )
            Halaman.TAB -> KerangkaTab(
                tab, usaha, pesan, { tab = it }, ::mulai, ::bukaResep,
                onJual = { p -> bukaJual(if (p == null) jual.mulai() else IsianJual.dari(p)) },
                onBahan = { nama, periode ->
                    pesan.currentSnackbarData?.dismiss()
                    rincianNama = nama
                    rincianPeriode = periode
                    halaman = Halaman.RINCIAN
                },
                simpan = simpan, kelompok = kelompok, onKelompok = { kelompokPilihan = it },
                bukaMenu = bukaMenu, onMenuTerbuka = { bukaMenu = null },
                onRapor = {
                    pesan.currentSnackbarData?.dismiss()
                    paket.jaga(Pemicu.RAPOR) { halaman = Halaman.RAPOR }
                },
                onLanjutkan = ::lanjutkanSetup, lihatContoh = lihatContoh, onContoh = ::tampilkanContoh,
                onMasuk = {
                    pesan.currentSnackbarData?.dismiss()
                    halaman = Halaman.MASUK
                },
                onBagikan = {
                    pesan.currentSnackbarData?.dismiss()
                    // Link yang sudah dibagikan tetap bisa dibagikan lagi sampai habis waktunya.
                    if (usaha.link?.berlaku == true) membagikan = false else paket.jaga(Pemicu.LINK) { membagikan = false }
                },
                onSetuju = {
                    pesan.currentSnackbarData?.dismiss()
                    halaman = Halaman.SETUJU
                },
                onCocok = {
                    pesan.currentSnackbarData?.dismiss()
                    mencocokkan = true
                },
                onCabang = {
                    pesan.currentSnackbarData?.dismiss()
                    pilihCabang = true
                },
                onKelolaCabang = { halaman = Halaman.CABANG },
                onPindah = ::bukaPindah, onBukaPindah = { d -> selamaBuka(d) { pindah.buka(d) } },
                onHapusPindah = { d ->
                    selamaBuka(d) {
                        umpan(Bunyi.HAPUS)
                        kabari(teks.getString(R.string.pindah_dihapus, d.nama), usaha.hapusPindah(d))
                    }
                },
                onUndangan = onUndangan,
            ) {
                val lama = hitungan.bahan.associateWith { hitungan[it] }
                hitungan.kosongkan()
                umpan(Bunyi.HAPUS)
                kabari(dikosongkan) { lama.forEach { (b, n) -> hitungan[b] = n } }
            }
            Halaman.ISI -> LayarIsiHitung(
                hitungan, posisi, membetulkan, pesan,
                onPindah = { posisi = it },
                onSelesai = { membetulkan = false; pesan.currentSnackbarData?.dismiss(); halaman = Halaman.KIRIM },
                onTutup = ::tutupIsi,
                cabang = cabang,
            )
            Halaman.KIRIM -> LayarKirimHitung(
                hitungan, usaha.riwayat.pilihanSampai(), usaha.riwayat.sekarang().toLocalDate(), usaha.riwayat.terakhir?.sampai,
                onKembali = { membetulkan = false; halaman = Halaman.ISI },
                onBetulkan = { posisi = it; membetulkan = true; halaman = Halaman.ISI },
                onKirim = { sampai ->
                    val lama = usaha.riwayat.untuk(sampai)
                    // Setelah hitungan singkat dikirim, daftarnya kembali berisi semua bahan.
                    kosong = hitungan.total - hitungan.terisi
                    val baru = usaha.riwayat.kirim(hitungan, sampai)
                    if (lama != null) usaha.tambahan.diubah(lama, baru)
                    adaLaporan = usaha.riwayat.isi.size > 1
                    hitungan.kosongkan()
                    umpan(Bunyi.KIRIM)
                    halaman = Halaman.TERKIRIM
                },
                cabang = cabang,
            )
            Halaman.TERKIRIM -> LayarTerkirim(
                kosong, adaLaporan, usaha.riwayat.berikut?.let { "${hariTanggal(it.toLocalDate())}\u00A0· ${jam(it.toLocalTime(), it.zone)}" },
                usaha.setelan.ingatkan, pengaturPengingat(usaha.setelan),
                cepat = usaha.riwayat.isi.singleOrNull()?.let { a ->
                    PilihanCepatHasil(bahanCepat(a, usaha.daftar, usaha.pantauan?.dipantau).map { it.nama }, usaha.riwayat.awalCepat() != null) { usaha.setelan.hitungCepat = a.id }
                },
                onSelesai = ::selesai,
            )
            Halaman.CABANG -> LayarCabang(
                usaha, onKembali = { halaman = Halaman.TAB }, onBuka = { id -> tab = Tab.BERANDA; gantiCabang(id) },
                onDitutup = { kabar, urungkanTutup -> usaha.cabangBuka.firstOrNull()?.let { gantiCabang(it.id, KabarCabang(kabar, urungkanTutup)) } },
                kabari = ::tanya, pesan = pesan,
                kepala = usaha.cadangan?.let { c ->
                    { cb ->
                        BagianKepalaCabang(ingatUndangan(c), cb.id, cb.nama, setup.nama, usaha.riwayat.zona, pesan) {
                            pesan.currentSnackbarData?.dismiss()
                            halaman = Halaman.MASUK
                        }
                    }
                },
            )
            Halaman.SEMUA -> LayarSemuaCabang(
                usaha, pesan,
                AksiSemua(
                    kembali = { halaman = Halaman.TAB }, cabang = { id -> tab = Tab.BERANDA; gantiCabang(id) }, pindah = { d -> selamaBuka(d) { pindah.buka(d) } }, semuaPindah = ::bukaPindah,
                    catat = { d -> if (satuCabang) paket?.keHalaman?.invoke() else pindah.dari(d) },
                    bukan = { d ->
                        val lama = usaha.setelan.bukanPindah
                        usaha.setelan.bukanPindah = lama + d.kunci
                        kabari(teks.getString(R.string.duga_beres)) { usaha.setelan.bukanPindah = lama }
                    },
                ),
            )
            Halaman.PINDAH -> LayarPindah(usaha, pesan, { halaman = pindahDari }, { d -> selamaBuka(d) { pindah.buka(d) } }) { if (satuCabang) paket?.keHalaman?.invoke() else pindah.baru() }
            Halaman.RESEP -> LayarResep(daftar, resepId, pesan, ::bukaBuatan, ::tutupResep)
            Halaman.BUATAN -> {
                // Diingat sejak dibuka, supaya layarnya tidak kosong saat sedang bergeser keluar.
                val terbuka = remember { mutableStateOf("") }
                buatanId.lastOrNull()?.let { terbuka.value = it }
                key(terbuka.value) { LayarBuatan(daftar, terbuka.value, pesan, ::bukaBuatan, ::tutupBuatan) }
            }
            Halaman.RINCIAN -> {
                // Catatan yang dibetulkan di rincian langsung mengubah laporan periode itu juga.
                val lama = remember(rincianPeriode) { derivedStateOf { rincianPeriode?.let(usaha::laporanUntuk) } }.value
                LayarRincian(
                    rincianNama, lama ?: usaha.laporan ?: rincianPeriode?.let(Contoh::laporanUntuk) ?: Contoh.laporan, usaha.buku, daftar, usaha.riwayat.zona, pesan,
                    tambahan = usaha.tambahan, aksi =
                    AksiRincian(
                        kembali = ::tutupRincian, penjualan = { bukaJual(jual.mulai()) }, resep = ::bukaResep,
                        menu = { pindahTab(Tab.MENU) }, hitung = { pindahTab(Tab.HITUNG) },
                    ), namaCabang = { id -> if (usaha.semuaCabang.any { it.id == id }) usaha.namaCabang(id) else null },
                )
            }
            Halaman.RAPOR -> simpan.SaveableStateProvider(Halaman.RAPOR) {
                LayarRapor(
                    daftar, jual, kelompok, { kelompokPilihan = it },
                    AksiRapor(::tutupRapor, { bukaJual(jual.mulai()) }) { id -> bukaMenu = id; tutupRapor() }, usaha.tambahan, pesan,
                )
            }
            Halaman.PAKET -> paket?.let { p ->
                LayarPaket(
                    p, onTutup = { halaman = sebelumPaket },
                    onCoba = {
                        val sampai = p.langganan.mulaiCoba()
                        halaman = sebelumPaket
                        if (sampai != null) {
                            umpan(Bunyi.SETUJUI)
                            kabari(teks.getString(R.string.coba_mulai, tanggalTahun(sampai)))
                        }
                    },
                ) { isi, terbuka ->
                    halaman = sebelumPaket
                    if (terbuka) umpan(Bunyi.SETUJUI)
                    kabari(isi)
                }
            }
            Halaman.MASUK -> usaha.cadangan?.let { c ->
                LayarMasuk(c, usaha::untukCadangan, onTutup = { halaman = masukDari; masukDari = Halaman.TAB }) {
                    halaman = masukDari
                    masukDari = Halaman.TAB
                    kabari(
                        teks.getString(
                            when (c.keadaan) {
                                KeadaanCadangan.MEMILIH -> R.string.masuk_memilih
                                KeadaanCadangan.MENUNGGU, KeadaanCadangan.MASALAH -> R.string.masuk_menyusul
                                else -> R.string.masuk_beres
                            },
                        ),
                    )
                }
            }
            Halaman.SETUJU -> {
                val link = usaha.link
                val kini = link?.aktif?.let { l -> link.kiriman.takeIf { it.isNotEmpty() }?.let { remember(l, it) { PilihanLink(l, it) } } }
                // Setelah disetujui, isinya tetap terlihat sampai layarnya selesai bergeser.
                val tampil = remember { arrayOfNulls<PilihanLink>(1) }
                if (kini != null) tampil[0] = kini
                LaunchedEffect(kini == null) { if (kini == null && halaman == Halaman.SETUJU) halaman = Halaman.TAB }
                tampil[0]?.let { p ->
                    val riwayat = usaha.riwayat
                    val dihitung = p.kiriman.maxOf { it.saat }.atZone(riwayat.zona)
                    LayarSetuju(
                        p, riwayat.zona, remember(p) { riwayat.pilihanSampai(dihitung) }, riwayat.sekarang().toLocalDate(), remember(p) { riwayat.terakhir?.sampai },
                        menyetujui, onKembali = { halaman = Halaman.TAB }, onSetujui = { pilih, sampai -> setujui(p, pilih, sampai) }, onUlang = { membagikan = true },
                        cabang = cabang,
                    )
                }
            }
            Halaman.JUAL -> isianJual?.let { i ->
                LayarPenjualan(jual, daftar, i, pesan, ::tutupJual, pilihFile, pilihFoto, ::tempelCatatan, usaha.tambahan) { p, urungkanJual ->
                    if (isianJual === i) {
                        isianJual = null
                        halaman = kembaliKe
                        umpan(Bunyi.SIMPAN)
                        kabari(teks.getString(R.string.jual_tersimpan, tanggalRentang(p.rentang), ribuan(p.porsi)), urungkanJual)
                    }
                }
            }
            Halaman.IMPOR -> {
                // Setelah disimpan, isinya tetap terlihat sampai layarnya selesai bergeser.
                val tampil = remember { arrayOfNulls<IsianImpor>(1) }
                titipan.isian?.let { tampil[0] = it }
                LaunchedEffect(Unit) { if (titipan.isian == null && halaman == Halaman.IMPOR) halaman = Halaman.TAB }
                tampil[0]?.let { i ->
                    LayarImpor(
                        i, pilihFile, pilihFoto, usaha, pesan, ::tutupImpor,
                        onKetik = { if (imporDari == Halaman.TAB) { halaman = Halaman.TAB; bukaJual(jual.mulai()) } else halaman = imporDari },
                        onMasuk = { masukDari = Halaman.IMPOR; halaman = Halaman.MASUK },
                    ) { h -> if (halaman == Halaman.IMPOR) imporTersimpan(h) }
                }
            }
        } }
    }

    if (paket != null) LembarLembarPaket(paket, { isi, urung -> kabari(isi, urung) }) {
        pesan.currentSnackbarData?.dismiss()
        if (halaman != Halaman.PAKET) sebelumPaket = halaman
        halaman = Halaman.PAKET
    }

    LembarLembarPindah(usaha, pindah, ::tanya)

    LembarUntuk(pakaiCabang) { id ->
        LembarPakaiCabang(
            usaha.namaCabang(id), usaha.namaCabang(), onTutup = { pakaiCabang = null },
            onPaket = { if (pakaiCabang != null) { pakaiCabang = null; paket?.keHalaman?.invoke() } },
        ) { if (pakaiCabang == id) { pakaiCabang = null; gantiCabang(id, disetujui = true) } }
    }

    LembarUntuk(Unit.takeIf { pilihCabang }) {
        LembarPilihCabang(usaha, { pilihCabang = false }, onSemua = { if (pilihCabang) { pilihCabang = false; halaman = Halaman.SEMUA } }) { id -> if (pilihCabang) gantiCabang(id) }
    }

    LembarUntuk(Unit.takeIf { mencocokkan }) {
        LembarPerluCocok(usaha) { dijawab ->
            if (mencocokkan) {
                mencocokkan = false
                if (dijawab.isNotEmpty()) kabari(teks.teksBanyak(R.plurals.impor_nama_beres, dijawab.size)) { dijawab.reversed().forEach { it() } }
            }
        }
    }

    LembarUntuk(membagikan) { ulang ->
        usaha.link?.let { link ->
            LembarLink(link, usaha.namaLengkap, remember { hitungan.bahan }, usaha.riwayat.zona, ulang, onTutup = { membagikan = null }) { kabar ->
                membagikan = null
                if (ulang) pindahTab(Tab.HITUNG)
                if (kabar != null) kabari(teks.getString(kabar))
            }
        }
    }
}

@Composable
fun KerangkaTab(
    tab: Tab,
    usaha: Usaha,
    pesan: SnackbarHostState,
    onPilih: (Tab) -> Unit,
    onMulai: () -> Unit,
    onResep: (String) -> Unit,
    onJual: (Penjualan?) -> Unit,
    jam: LocalTime = LocalTime.now(),
    onBahan: (String, Rentang?) -> Unit = { _, _ -> },
    simpan: SaveableStateHolder = rememberSaveableStateHolder(),
    kelompok: Kelompok = Kelompok.KOPI,
    onKelompok: (Kelompok) -> Unit = {},
    bukaMenu: String? = null,
    onMenuTerbuka: () -> Unit = {},
    onRapor: () -> Unit = {},
    onLanjutkan: () -> Unit = {},
    lihatContoh: Boolean = false,
    onContoh: (Boolean) -> Unit = {},
    onMasuk: () -> Unit = {},
    onBagikan: () -> Unit = {},
    onSetuju: () -> Unit = {},
    onCocok: () -> Unit = {},
    onCabang: () -> Unit = {},
    onKelolaCabang: () -> Unit = {},
    onPindah: () -> Unit = {},
    onBukaPindah: (DuaSisi) -> Unit = {},
    onHapusPindah: (DuaSisi) -> Unit = {},
    onUndangan: (() -> Unit)? = null,
    onUlang: () -> Unit,
) {
    // Tanpa papan ketik: bilah tab dan pita pudarnya diam di tempatnya, di belakang papan ketik.
    val aman = bilahSistem()
    val atas = aman.calculateTopPadding()
    val bawah = aman.calculateBottomPadding()
    val ruang = PaddingValues(top = atas + 24.dp, bottom = bawah + 120.dp)
    val cabang = if (usaha.bercabang) CabangAktif(usaha.namaCabang(), onCabang) else null
    var bukaBelanja by rememberSaveable { mutableStateOf(false) }
    // Catatan baru terbang ke tab Catat (butir 69). Angkanya bertambah di setiap catatan.
    var terbang by remember { mutableIntStateOf(0) }
    var tiba by remember { mutableIntStateOf(0) }
    var letakCatat by remember { mutableStateOf(Offset.Unspecified) }
    Box(Modifier.fillMaxSize()) {
        AnimatedContent(tab, Modifier.fillMaxSize().windowInsetsPadding(papanKetik()), { gantiTab() }, label = "tab") { t ->
            Box(Modifier.fillMaxSize().diamSaatKeluar(t != tab)) { simpan.SaveableStateProvider(t) { when (t) {
                Tab.BERANDA -> LayarBeranda(
                    usaha.laporan ?: Contoh.laporan, if (lihatContoh) null else persiapan(usaha), usaha.setup.nama, atas, bawah + 120.dp,
                    onProfil = { onPilih(Tab.LAINNYA) }, onHitung = onMulai, onCatat = { bukaBelanja = true; onPilih(Tab.CATAT) },
                    onJual = { onJual(null) }, onMenu = { onPilih(Tab.MENU) }, onBahan = onBahan,
                    onLanjutkan = onLanjutkan, onContoh = onContoh, jam = jam, periode = usaha.periode, laporanUntuk = usaha::laporanUntuk,
                    kiriman = usaha.link?.kiriman.orEmpty(), onSetuju = onSetuju, onCocok = onCocok, setup = usaha.setup,
                    onMasuk = onMasuk.takeIf { usaha.cadangan?.akun?.masuk == false }, cabang = cabang,
                )
                Tab.HITUNG -> LayarHitung(
                    usaha.hitungan, usaha.riwayat, usaha.daftar, pesan, ruang, onMulai, onUlang, onMenu = { onPilih(Tab.MENU) },
                    link = usaha.link, onBagikan = onBagikan, onSetuju = onSetuju, tambahan = usaha.tambahan, setelan = usaha.setelan, cabang = cabang,
                )
                Tab.CATAT -> LayarCatat(
                    usaha.buku, usaha.daftar, usaha.jual, pesan, ruang, bukaBelanja, { bukaBelanja = false }, onJual, onTercatat = { terbang++ }, onCocok = onCocok,
                    tambahan = usaha.tambahan, cabang = cabang, pindah = if (usaha.adaCabangLain) pindahDiCatat(usaha, onPindah, onBukaPindah, onHapusPindah) else null,
                )
                Tab.MENU -> LayarMenu(usaha.daftar, usaha.jual, pesan, ruang, kelompok, onKelompok, bukaMenu, onMenuTerbuka, onRapor, onResep, usaha.tambahan)
                Tab.LAINNYA -> LayarLainnya(usaha, pesan, ruang, onMasuk, onCabang = onKelolaCabang, onUndangan = onUndangan)
            } } }
        }
        // Isi memudar di belakang navbar, supaya tidak bertabrakan dengan ikonnya.
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(bawah + 104.dp)
                .background(Brush.verticalGradient(0f to Kloply.warna.latar.copy(alpha = 0f), 0.6f to Kloply.warna.latar)),
        )
        PesanBawah(
            pesan, Modifier.align(Alignment.BottomCenter).windowInsetsPadding(jarakBawah(0.dp, 92.dp)).padding(horizontal = sisi()),
        )
        BilahTab(tab, if (usaha.kepalaCabang) Tab.entries - Tab.MENU else Tab.entries, onPilih, Modifier.align(Alignment.BottomCenter), tiba) { letakCatat = it }
        if (terbang > tiba && letakCatat.isSpecified) key(terbang) { CatatanTerbang(letakCatat, Modifier.align(AbsoluteAlignment.TopLeft)) { tiba = terbang } }
    }
}

private fun pindahDiCatat(u: Usaha, onHalaman: () -> Unit, onBuka: (DuaSisi) -> Unit, onHapus: (DuaSisi) -> Unit) = PindahDiCatat(
    u.cabang, { u.namaCabang(it) }, u.tambahan.semuaPindah.filter { it.dari == u.cabang || it.ke == u.cabang }, u.menujuSini.size, onHalaman, onBuka, onHapus, u::bolehHapus,
)

/** Catatan kecil yang terbang dari tombol simpan ke tab Catat, seperti barang yang masuk keranjang. Hanya hiasan. */
@Composable
private fun CatatanTerbang(tujuan: Offset, modifier: Modifier, onTiba: () -> Unit) {
    val w = Kloply.warna
    val jalan = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        jalan.animateTo(1f, tween(460, easing = CubicBezierEasing(0.3f, 0f, 0.4f, 1f)))
        onTiba()
    }
    val layar = LocalWindowInfo.current.containerSize
    val setengah = with(LocalDensity.current) { 20.dp.toPx() }
    val naik = with(LocalDensity.current) { 130.dp.toPx() }
    Box(
        modifier
            .graphicsLayer {
                val k = jalan.value
                val awal = Offset(layar.width / 2f, tujuan.y - setengah * 2)
                val tengah = Offset((awal.x + tujuan.x) / 2, minOf(awal.y, tujuan.y) - naik)
                val titik = awal * ((1 - k) * (1 - k)) + tengah * (2 * k * (1 - k)) + tujuan * (k * k)
                translationX = titik.x - setengah
                translationY = titik.y - setengah
                val besar = if (k < 0.2f) 0.6f + k * 2 else 1f - (k - 0.2f) * 0.65f
                scaleX = besar
                scaleY = besar
                alpha = if (k > 0.85f) 1f - (k - 0.85f) * 5 else 1f
            }
            .size(40.dp)
            .background(w.aksen, CircleShape),
        contentAlignment = Alignment.Center,
    ) { Icon(painterResource(R.drawable.ic_nota), null, Modifier.size(20.dp), tint = w.diAtasAksen) }
}

/** Ikon saja tanpa nama (aturan pemilik butir 24); namanya tetap dibacakan pembaca layar. */
@Composable
private fun BilahTab(tab: Tab, semua: List<Tab>, onPilih: (Tab) -> Unit, modifier: Modifier, tiba: Int, onLetakCatat: (Offset) -> Unit) {
    val w = Kloply.warna
    // Tab Catat berdenyut sekali saat catatan barunya tiba.
    val denyut = remember { Animatable(1f) }
    LaunchedEffect(tiba) {
        if (tiba > 0) {
            denyut.animateTo(1.3f, tween(90))
            denyut.animateTo(1f, tween(150))
        }
    }
    BoxWithConstraints(
        modifier
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .height(56.dp)
            .shadow(if (w.gelap) 0.dp else 3.dp, CircleShape, ambientColor = w.teks2, spotColor = w.teks2)
            .background(w.kartu, CircleShape),
    ) {
        val lebar = maxWidth / semua.size
        val geser by animateDpAsState(lebar * semua.indexOf(tab), spring(dampingRatio = 0.85f, stiffness = 500f), label = "penanda")
        Box(Modifier.offset { IntOffset(geser.roundToPx(), 0) }.size(lebar, 56.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(48.dp, 36.dp).background(w.aksenPucat, CircleShape))
        }
        Row(Modifier.fillMaxSize().selectableGroup()) {
            semua.forEach { t ->
                val aktif = t == tab
                val nama = stringResource(t.nama)
                val warna by animateColorAsState(if (aktif) w.teksAksen else w.teks3, tween(200), label = "ikon tab")
                val gerak = if (t != Tab.CATAT) Modifier else Modifier.graphicsLayer { scaleX = denyut.value; scaleY = denyut.value }
                    .onGloballyPositioned { onLetakCatat(it.boundsInRoot().center) }
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .selectable(aktif, role = Role.Tab, onClick = { onPilih(t) })
                        .semantics { contentDescription = nama },
                    contentAlignment = Alignment.Center,
                ) { GambarTab(t.ikon, warna, w.aksen, gerak.size(24.dp)) }
            }
        }
    }
}
