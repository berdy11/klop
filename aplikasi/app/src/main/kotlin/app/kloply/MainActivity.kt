package app.kloply

import android.app.UiModeManager
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.createLifecycleAwareWindowRecomposer
import androidx.core.content.IntentCompat
import androidx.core.graphics.drawable.toDrawable
import app.kloply.mesin.bahasa
import app.kloply.tema.Bunyi
import app.kloply.tema.PemutarBunyi
import app.kloply.tema.SkalaGerak
import app.kloply.tema.TemaKloply
import app.kloply.tema.skalaGerakHp

class MainActivity : ComponentActivity() {
    private lateinit var pemutar: PemutarBunyi
    private val titipan: TitipanImpor by viewModels()
    // Dibaca saat layarnya dibuat, karena nilai bersamanya sudah berganti ketika layar lama ditutup.
    private val bahasaLayar by lazy { bahasa.kode }

    override fun attachBaseContext(dasar: Context) {
        super.attachBaseContext(dasar)
        bahasa = bahasaAplikasi(dasar)
        applyOverrideConfiguration(aturanBahasa(bahasa))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(BAHASA, bahasaLayar)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Angka yang sedang diketik ditulis dengan tanda baca bahasa lama, jadi tidak ikut dipulihkan ke bahasa yang baru.
        val bahasaSama = bahasaDipilihDiSini || savedInstanceState?.getString(BAHASA) == bahasaLayar
        bahasaDipilihDiSini = false
        super.onCreate(savedInstanceState.takeIf { bahasaSama })
        enableEdgeToEdge()
        // Diputar atau dibuka lagi: kirimannya sudah pernah diterima.
        if (savedInstanceState == null) terima(intent)
        // Tombol volume mengatur bunyi Kloply sejak layar pertama, juga di Android 8 yang bawaannya volume dering.
        volumeControlStream = AudioManager.STREAM_MUSIC
        val setelan = Setelan(DrafHp(applicationContext, "setelan"))
        pindahkanPilihanLama(setelan)
        listOf(Pengingat(applicationContext).kanal, KabarLink(applicationContext, null).kanal).forEach(Kanal::segarkan)
        pemutar = PemutarBunyi(applicationContext) { setelan.suara }
        tampilkan(setelan, pemutar::putar) { AplikasiKloply(setelan, titipan = titipan) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        terima(intent)
    }

    private fun terima(i: Intent) {
        // Notifikasinya milik satu cabang: cabang itu dibuka lebih dulu.
        if (i.action == AKSI_HITUNG || i.action == AKSI_SETUJU) titipan.keCabang = i.getStringExtra(TUJUAN_CABANG)
        if (i.action == AKSI_HITUNG) titipan.keHitung = true
        if (i.action == AKSI_SETUJU) titipan.keSetuju = true
        val undangan = undanganDari(i)
        if (undangan != null) titipan.undangan = undangan else kirimanDari(i, packageName)?.let { titipan.kiriman = it }
    }

    override fun onDestroy() {
        pemutar.lepas()
        super.onDestroy()
    }
}

private const val BAHASA = "bahasa"

/** File atau pesan yang dibagikan dari aplikasi lain. Alamat ke file milik Kloply sendiri tidak pernah dibuka. */
internal fun kirimanDari(i: Intent, paket: String): KirimanMasuk? {
    if (i.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) return null
    val alamat = when (i.action) {
        Intent.ACTION_SEND -> IntentCompat.getParcelableExtra(i, Intent.EXTRA_STREAM, Uri::class.java)
        Intent.ACTION_VIEW -> i.data
        else -> return null
    }?.takeIf { it.scheme == ContentResolver.SCHEME_CONTENT && it.authority?.startsWith(paket) == false }
    if (alamat != null) return KirimanMasuk(alamat, null)
    return i.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()?.takeIf { it.isNotBlank() }?.let { KirimanMasuk(null, it) }
}

// Alas bilah navigasi tiga tombol di Android 8 dan 9; nilainya sama dengan bawaan enableEdgeToEdge.
private val ALAS_TERANG = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val ALAS_GELAP = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

// Terlihat sekejap sebelum layar pertama digambar; nilainya sama dengan warna latar di colors.xml.
private val LATAR_TERANG = Color.rgb(0xF8, 0xF5, 0xEC)
private val LATAR_GELAP = Color.rgb(0x14, 0x11, 0x0E)

/**
 * Android 8 memberi fokus ke isian pertama begitu layarnya terbuka, sehingga papan ketiknya naik sendiri. Fokus awalnya ditahan di
 * wadah layar; isian tetap terpilih saat disentuh. Mulai Android 9 fokus awal itu tidak ada lagi.
 */
private fun ComponentActivity.tahanFokusAwal() {
    findViewById<ViewGroup>(android.R.id.content).apply {
        isFocusable = true
        isFocusableInTouchMode = true
        descendantFocusability = ViewGroup.FOCUS_BEFORE_DESCENDANTS
        defaultFocusHighlightEnabled = false
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
}

/** Memasang tema, bunyi, dan skala gerak menurut [setelan], dan menyesuaikan ikon bilah sistem dengan mode yang dipilih. */
fun ComponentActivity.tampilkan(setelan: Setelan, bunyi: (Bunyi, Int) -> Unit = { _, _ -> }, isi: @Composable () -> Unit) {
    val gerak = SkalaGerak({ setelan.kurangiGerak }) { skalaGerakHp(this) }
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) tahanFokusAwal()
    setContent(window.decorView.createLifecycleAwareWindowRecomposer(gerak, lifecycle)) {
        val gelap = setelan.mode == ModeTampilan.GELAP
        LaunchedEffect(gelap) {
            // Layar pembuka dari sistem ikut mode yang dipilih saat aplikasi dibuka lagi.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(UiModeManager::class.java)
                    .setApplicationNightMode(if (gelap) UiModeManager.MODE_NIGHT_YES else UiModeManager.MODE_NIGHT_NO)
            }
            window.setBackgroundDrawable((if (gelap) LATAR_GELAP else LATAR_TERANG).toDrawable())
            enableEdgeToEdge(
                SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { gelap },
                SystemBarStyle.auto(ALAS_TERANG, ALAS_GELAP) { gelap },
            )
        }
        TemaKloply(gelap, setelan.kaca, { setelan.getar }, bunyi, isi)
    }
}
