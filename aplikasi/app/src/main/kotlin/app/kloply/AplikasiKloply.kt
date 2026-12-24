package app.kloply

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.kloply.layar.LayarBeranda
import app.kloply.layar.LayarCatat
import app.kloply.layar.LayarHitung
import app.kloply.layar.LayarIsiHitung
import app.kloply.layar.LayarKirimHitung
import app.kloply.layar.LayarPerkenalan
import app.kloply.layar.LayarTerkirim
import app.kloply.tema.GambarTab
import app.kloply.tema.HurufKloply
import app.kloply.tema.IkonTab
import app.kloply.tema.Kloply
import app.kloply.tema.PesanBawah
import app.kloply.tema.latarCahaya
import app.kloply.tema.sisi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.time.LocalTime

enum class Tab(@param:StringRes val nama: Int, val ikon: IkonTab) {
    BERANDA(R.string.tab_beranda, IkonTab.BERANDA),
    HITUNG(R.string.tab_hitung, IkonTab.HITUNG),
    CATAT(R.string.tab_catat, IkonTab.CATAT),
    MENU(R.string.tab_menu, IkonTab.MENU),
    LAINNYA(R.string.tab_lainnya, IkonTab.LAINNYA),
}

private enum class Halaman { TAB, ISI, KIRIM, TERKIRIM }

@Composable
fun AplikasiKloply() {
    var sudahKenal by rememberSaveable { mutableStateOf(false) }
    if (!sudahKenal) {
        LayarPerkenalan(onMulai = { sudahKenal = true })
        return
    }
    val konteks = LocalContext.current.applicationContext
    val hitungan = remember { HitunganStok(Contoh.hitungan, SimpananHp(konteks)) }
    val buku = remember { BukuCatatan(CatatanHp(konteks)) }
    AlurUtama(hitungan, buku)
}

@Composable
fun AlurUtama(hitungan: HitunganStok, buku: BukuCatatan) {
    var tab by rememberSaveable { mutableStateOf(Tab.BERANDA) }
    var halaman by rememberSaveable { mutableStateOf(Halaman.TAB) }
    var posisi by rememberSaveable { mutableIntStateOf(0) }
    var membetulkan by rememberSaveable { mutableStateOf(false) }
    var kosong by rememberSaveable { mutableIntStateOf(0) }
    val pesan = remember { SnackbarHostState() }
    val lingkup = rememberCoroutineScope()
    val tersimpan = stringResource(R.string.isi_tersimpan, hitungan.terisi)
    val dikosongkan = stringResource(R.string.hitung_dikosongkan)
    val urungkan = stringResource(R.string.umum_urungkan)

    fun kabari(teks: String, onUrungkan: (() -> Unit)? = null): Job = lingkup.launch {
        pesan.currentSnackbarData?.dismiss()
        val hasil = pesan.showSnackbar(teks, if (onUrungkan == null) null else urungkan)
        if (hasil == SnackbarResult.ActionPerformed) onUrungkan?.invoke()
    }

    fun mulai() {
        pesan.currentSnackbarData?.dismiss()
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
        tab = Tab.HITUNG
        halaman = Halaman.TAB
    }

    // Gestur kembali: isi yang sudah diketik tidak pernah hilang (kebijakan/google_play.md UIX-1).
    BackHandler(halaman != Halaman.TAB || tab != Tab.BERANDA) {
        when (halaman) {
            Halaman.TAB -> tab = Tab.BERANDA
            Halaman.ISI -> tutupIsi()
            Halaman.KIRIM -> { membetulkan = false; halaman = Halaman.ISI }
            Halaman.TERKIRIM -> selesai()
        }
    }

    Box(Modifier.fillMaxSize().latarCahaya()) {
        when (halaman) {
            Halaman.TAB -> KerangkaTab(tab, hitungan, buku, pesan, { tab = it }, ::mulai) {
                val lama = hitungan.bahan.associateWith { hitungan[it] }
                hitungan.kosongkan()
                kabari(dikosongkan) { lama.forEach { (b, n) -> hitungan[b] = n } }
            }
            Halaman.ISI -> LayarIsiHitung(
                hitungan, posisi, membetulkan, pesan,
                onPindah = { posisi = it },
                onSelesai = { membetulkan = false; pesan.currentSnackbarData?.dismiss(); halaman = Halaman.KIRIM },
                onTutup = ::tutupIsi,
            )
            Halaman.KIRIM -> LayarKirimHitung(
                hitungan,
                onKembali = { membetulkan = false; halaman = Halaman.ISI },
                onBetulkan = { posisi = it; membetulkan = true; halaman = Halaman.ISI },
                onKirim = {
                    kosong = hitungan.total - hitungan.terisi
                    hitungan.kosongkan()
                    halaman = Halaman.TERKIRIM
                },
            )
            Halaman.TERKIRIM -> LayarTerkirim(kosong, ::selesai)
        }
    }
}

@Composable
fun KerangkaTab(
    tab: Tab,
    hitungan: HitunganStok,
    buku: BukuCatatan,
    pesan: SnackbarHostState,
    onPilih: (Tab) -> Unit,
    onMulai: () -> Unit,
    jam: LocalTime = LocalTime.now(),
    onUlang: () -> Unit,
) {
    val aman = WindowInsets.safeDrawing.asPaddingValues()
    val atas = aman.calculateTopPadding()
    val bawah = aman.calculateBottomPadding()
    val ruang = PaddingValues(top = atas + 24.dp, bottom = bawah + 120.dp)
    var bukaBelanja by rememberSaveable { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        when (tab) {
            Tab.BERANDA -> LayarBeranda(
                Contoh.laporan, atas, bawah + 120.dp,
                onProfil = { onPilih(Tab.LAINNYA) }, onHitung = onMulai, onCatat = { bukaBelanja = true; onPilih(Tab.CATAT) }, jam = jam,
            )
            Tab.HITUNG -> LayarHitung(hitungan, Contoh.hitungBerikut, Contoh.riwayat, ruang, onMulai, onUlang)
            Tab.CATAT -> LayarCatat(buku, pesan, ruang, bukaBelanja) { bukaBelanja = false }
            else -> LayarSegera(tab, Modifier.padding(ruang).padding(horizontal = sisi()))
        }
        // Isi memudar di belakang navbar, supaya tidak bertabrakan dengan ikonnya.
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(bawah + 104.dp)
                .background(Brush.verticalGradient(0f to Kloply.warna.latar.copy(alpha = 0f), 0.6f to Kloply.warna.latar)),
        )
        PesanBawah(pesan, Modifier.align(Alignment.BottomCenter).padding(start = sisi(), end = sisi(), bottom = bawah + 92.dp))
        BilahTab(tab, onPilih, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun LayarSegera(tab: Tab, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(tab.nama), style = HurufKloply.layar, color = Kloply.warna.teks)
        Text(stringResource(R.string.segera_isi), style = HurufKloply.isi, color = Kloply.warna.teks2)
    }
}

/** Ikon saja tanpa nama (aturan pemilik butir 24); namanya tetap dibacakan pembaca layar. */
@Composable
private fun BilahTab(tab: Tab, onPilih: (Tab) -> Unit, modifier: Modifier) {
    val w = Kloply.warna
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
        val lebar = maxWidth / Tab.entries.size
        val geser by animateDpAsState(lebar * tab.ordinal, spring(dampingRatio = 0.85f, stiffness = 500f), label = "penanda")
        Box(Modifier.offset { IntOffset(geser.roundToPx(), 0) }.size(lebar, 56.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(48.dp, 36.dp).background(w.aksenPucat, CircleShape))
        }
        Row(Modifier.fillMaxSize().selectableGroup()) {
            Tab.entries.forEach { t ->
                val aktif = t == tab
                val nama = stringResource(t.nama)
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .selectable(aktif, role = Role.Tab, onClick = { onPilih(t) })
                        .semantics { contentDescription = nama },
                    contentAlignment = Alignment.Center,
                ) { GambarTab(t.ikon, if (aktif) w.teksAksen else w.teks3, w.aksen, Modifier.size(24.dp)) }
            }
        }
    }
}
