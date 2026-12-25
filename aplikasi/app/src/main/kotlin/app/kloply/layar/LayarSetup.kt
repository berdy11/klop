package app.kloply.layar

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.IsianJual
import app.kloply.JenisUsaha
import app.kloply.LangkahSetup
import app.kloply.Penjualan
import app.kloply.R
import app.kloply.Usaha
import app.kloply.gabungkan
import app.kloply.mesin.Modal
import app.kloply.tema.HurufKloply
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.LembarUntuk
import app.kloply.tema.PesanBawah
import app.kloply.tema.TombolIkon
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.hurufBesar
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi

/**
 * Persiapan pengguna baru: usaha, penjualan, resep, dan harga, lalu hasil pertamanya.
 * Bingkainya diam: hanya isinya yang berganti dan bilah progresnya bergeser (butir 9 sampai 11).
 */
@Composable
fun LayarSetup(
    usaha: Usaha,
    pesan: SnackbarHostState,
    /** Kembali dari langkah pertama sebelum ada yang disiapkan. */
    onPerkenalan: () -> Unit,
    onNanti: () -> Unit,
    onSelesai: () -> Unit,
    onFile: () -> Unit = {},
    onFoto: () -> Unit = {},
    onTempel: () -> Unit = {},
) {
    val setup = usaha.setup
    val jual = usaha.jual
    val langkah = setup.langkah
    fun isianBaru() = setup.penjualan(usaha)?.let(IsianJual::dari) ?: jual.mulai()
    var isianTersimpan by rememberSaveable(stateSaver = IsianJual.Penyimpan) { mutableStateOf<IsianJual?>(isianBaru()) }
    val isian = isianTersimpan ?: return
    // Bertambah setiap tombol yang belum siap ditekan: isinya bergulir ke bagian yang kurang (butir 62).
    var diminta by remember { mutableIntStateOf(0) }
    var bentrok by remember { mutableStateOf<List<Penjualan>>(emptyList()) }
    val transisi = updateTransition(langkah, label = "langkah")

    val lama = jual.isi.find { it.id == isian.ubahId }
    val terjual = terjual(barisJual(usaha.daftar, lama), isian)
    val porsi = terjual.sumOf { it.jumlah }
    val menu = setup.menu(usaha)
    val adaTakaran = menu != null && usaha.daftar.modal(menu) != Modal.BelumAda
    val kurang = when (langkah) {
        LangkahSetup.USAHA -> when {
            setup.jenis == null -> stringResource(R.string.setup_kurang_jenis)
            setup.jenis == JenisUsaha.LAIN && setup.jenisLain.isBlank() -> stringResource(R.string.setup_kurang_jenis_lain)
            setup.nama.isBlank() -> stringResource(R.string.setup_kurang_nama)
            setup.jam == null -> stringResource(R.string.setup_kurang_jam)
            else -> null
        }
        LangkahSetup.JUAL -> kurangJual(setup.tanpaPenjualan, usaha, isian, lama, porsi)
        else -> null
    }

    fun pindah(ke: LangkahSetup) {
        pesan.currentSnackbarData?.dismiss()
        diminta = 0
        if (ke == LangkahSetup.JUAL) isianTersimpan = isianBaru()
        setup.langkah = ke
    }

    fun simpanJual(buang: List<Penjualan>, tambahkan: Boolean = false) {
        val isi = if (tambahkan) gabungkan(buang.single().isi, terjual) else terjual
        if (lama == null || buang.isNotEmpty() || lama.isi != isi || lama.rentang != isian.rentang) {
            val belum = (if (tambahkan) buang.single().belum else emptyList()) + lama?.belum.orEmpty()
            val baru = jual.baru(isian.rentang, isi, belum).let { if (lama == null) it else it.copy(id = lama.id, saat = lama.saat) }
            val diganti = buang + listOfNotNull(lama)
            jual.simpan(baru, diganti)
            usaha.tambahan.diubah(diganti, listOf(baru))
            if (lama == null) jual.hapusDraf()
            setup.jualId = baru.id
        }
    }

    /** Penjualan yang tadi disimpan lalu dinyatakan belum pernah dicatat kembali menjadi isian yang bisa dilanjutkan. */
    fun batalkanJual() {
        if (lama != null) {
            jual.hapus(lama)
            usaha.tambahan.diubah(listOf(lama), emptyList())
            jual.simpanDraf(IsianJual(null, isian.rentang, isian.teks))
        }
        setup.jualId = null
    }

    /** Membetulkan angka yang sudah disimpan lalu keluar tidak menghilangkan pembetulannya (butir 56). */
    fun tinggalkan() {
        if (langkah == LangkahSetup.JUAL && lama != null && kurang == null && setup.tanpaPenjualan == false &&
            jual.bentrok(isian.rentang, lama.id).isEmpty()
        ) simpanJual(emptyList())
    }

    /** Menu yang resepnya diisi ditetapkan di sini, supaya tidak berganti sendiri saat takarannya diubah. */
    fun keResep() {
        val laku = setup.penjualan(usaha)?.isi.orEmpty().filter { it.jumlah > 0 }.map { it.menuId }
        if (laku.isNotEmpty() && setup.menuId !in laku) setup.menuId = null
        setup.menuId = setup.menu(usaha)?.id
        pindah(LangkahSetup.RESEP)
    }

    fun lanjut() {
        // Ketukan kedua saat layarnya sedang berganti tidak melompati satu langkah (butir 87).
        if (transisi.isRunning) return
        if (kurang != null) {
            diminta++
            return
        }
        when (langkah) {
            LangkahSetup.USAHA -> {
                setup.pasangContoh(usaha.daftar)
                pindah(LangkahSetup.JUAL)
            }
            LangkahSetup.JUAL -> {
                val ada = jual.bentrok(isian.rentang, lama?.id)
                if (setup.tanpaPenjualan == true) batalkanJual() else if (ada.isEmpty()) simpanJual(emptyList()) else { bentrok = ada; return }
                keResep()
            }
            LangkahSetup.RESEP -> pindah(if (adaTakaran) LangkahSetup.HARGA else LangkahSetup.HASIL)
            else -> pindah(LangkahSetup.HASIL)
        }
    }

    fun nanti() {
        tinggalkan()
        pesan.currentSnackbarData?.dismiss()
        onNanti()
    }

    fun kembali() {
        when (langkah) {
            LangkahSetup.USAHA -> if (setup.berjalan) nanti() else onPerkenalan()
            LangkahSetup.JUAL -> { tinggalkan(); pindah(LangkahSetup.USAHA) }
            LangkahSetup.RESEP -> pindah(LangkahSetup.JUAL)
            LangkahSetup.HARGA -> pindah(LangkahSetup.RESEP)
            LangkahSetup.HASIL -> pindah(if (adaTakaran) LangkahSetup.HARGA else LangkahSetup.RESEP)
        }
    }

    BackHandler(onBack = ::kembali)
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BilahSetup(langkah, ::kembali, if (setup.berjalan && langkah != LangkahSetup.HASIL) ::nanti else null)
        val geser = with(LocalDensity.current) { 16.dp.roundToPx() }
        transisi.AnimatedContent(
            Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = {
                val arah = if (targetState > initialState) geser else -geser
                (fadeIn(tween(220, 120)) + slideInHorizontally(tween(220, 120)) { arah }) togetherWith fadeOut(tween(120))
            },
        ) { l ->
            val gulir = rememberScrollState()
            Column(Modifier.fillMaxSize().pudarBawah().verticalScroll(gulir).padding(horizontal = sisi()).padding(top = 12.dp, bottom = 32.dp)) {
                when (l) {
                    LangkahSetup.USAHA -> LangkahUsaha(setup, jual.zona, gulir, diminta)
                    LangkahSetup.JUAL -> LangkahJual(usaha, isian, lama, gulir, diminta, onFile, onFoto, onTempel)
                    LangkahSetup.RESEP -> LangkahResep(usaha, menu, pesan)
                    LangkahSetup.HARGA -> if (menu != null) LangkahHarga(usaha.daftar, menu, pesan)
                    LangkahSetup.HASIL -> LangkahHasil(usaha, { pindah(LangkahSetup.RESEP) }, onSelesai)
                }
            }
        }
        if (langkah != LangkahSetup.HASIL) {
            PesanBawah(pesan, Modifier.align(Alignment.CenterHorizontally).padding(horizontal = sisi()))
            KakiLayar {
                val w = Kloply.warna
                if (kurang != null) {
                    Text(
                        kurang, Modifier.fillMaxWidth(), style = HurufKloply.kecil,
                        color = if (diminta > 0) w.sedangTeks else w.teks2, textAlign = TextAlign.Center,
                    )
                }
                // Melewati langkah tidak terlihat sama dengan menyimpan (04_perilaku_pengguna.md §4 no. 3).
                if (langkah == LangkahSetup.RESEP && !adaTakaran) {
                    TombolKedua(stringResource(R.string.setup_lewati), Modifier.fillMaxWidth(), onClick = ::lanjut)
                } else {
                    TombolUtama(
                        stringResource(
                            when (langkah) {
                                LangkahSetup.HARGA -> R.string.setup_lihat_hasil
                                LangkahSetup.RESEP -> R.string.resep_simpan
                                else -> R.string.umum_lanjut
                            },
                        ),
                        Modifier.fillMaxWidth(), siap = kurang == null, onClick = ::lanjut,
                    )
                }
            }
        }
    }

    LembarUntuk(bentrok.takeIf { it.isNotEmpty() }) { ada ->
        fun pakai(tambahkan: Boolean) {
            val b = bentrok
            if (b.isEmpty()) return
            bentrok = emptyList()
            simpanJual(b, tambahkan)
            keResep()
        }
        LembarBentrok(ada, isian.rentang, porsi, { bentrok = emptyList() }, { pakai(false) }) { if (bentrok.size == 1) pakai(true) }
    }
}

@Composable
private fun kurangJual(tanpaPenjualan: Boolean?, usaha: Usaha, isian: IsianJual, lama: Penjualan?, porsi: Long): String? {
    val salah = barisJual(usaha.daftar, lama).firstOrNull { isian.salah(it.id) }
    return when {
        tanpaPenjualan == null -> stringResource(R.string.setup_kurang_hari)
        tanpaPenjualan -> null
        salah != null -> stringResource(R.string.jual_kurang_angka, salah.nama)
        porsi == 0L -> stringResource(R.string.jual_kurang_isi)
        else -> null
    }
}

@Composable
private fun BilahSetup(langkah: LangkahSetup, onKembali: () -> Unit, onNanti: (() -> Unit)?) {
    val w = Kloply.warna
    val s = sisi()
    val hasil = langkah == LangkahSetup.HASIL
    val bagian by animateFloatAsState(langkah.nomor / LangkahSetup.BANYAK.toFloat(), tween(450), label = "progres")
    Row(
        Modifier.fillMaxWidth().padding(start = s - 12.dp, end = if (onNanti != null) s - 12.dp else s, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TombolIkon(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), onClick = onKembali)
        if (hurufBesar()) {
            Spacer(Modifier.weight(1f))
        } else {
            Box(Modifier.weight(1f).height(6.dp).background(w.teks3.copy(alpha = 0.16f), CircleShape)) {
                Box(Modifier.fillMaxWidth(bagian).fillMaxHeight().background(w.aksen, CircleShape))
            }
        }
        if (!hasil) {
            val baca = stringResource(R.string.setup_langkah, langkah.nomor, LangkahSetup.BANYAK)
            Text(
                stringResource(R.string.isi_dari, langkah.nomor, LangkahSetup.BANYAK), Modifier.semantics { contentDescription = baca },
                style = HurufKloply.keterangan, color = w.teks2, maxLines = 1,
            )
        }
        if (onNanti != null) TombolTeks(stringResource(R.string.setup_nanti), Modifier.heightIn(min = 48.dp), onNanti)
    }
}

@Composable
internal fun JudulLangkah(judul: String, keterangan: String?) {
    val w = Kloply.warna
    Text(judul, Modifier.semantics { heading() }, style = HurufKloply.layar, color = w.teks)
    if (keterangan != null) Text(keterangan, Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = w.teks2)
}
