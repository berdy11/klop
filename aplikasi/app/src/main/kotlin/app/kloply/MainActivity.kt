package app.kloply

import android.app.UiModeManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.createLifecycleAwareWindowRecomposer
import androidx.core.graphics.drawable.toDrawable
import app.kloply.tema.Bunyi
import app.kloply.tema.PemutarBunyi
import app.kloply.tema.SkalaGerak
import app.kloply.tema.TemaKloply
import app.kloply.tema.skalaGerakHp

class MainActivity : ComponentActivity() {
    private lateinit var pemutar: PemutarBunyi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val setelan = Setelan(DrafHp(applicationContext, "setelan"))
        pemutar = PemutarBunyi(applicationContext) { setelan.suara }
        tampilkan(setelan, pemutar::putar) { AplikasiKloply(setelan) }
    }

    override fun onDestroy() {
        pemutar.lepas()
        super.onDestroy()
    }
}

// Alas bilah navigasi tiga tombol di Android 8 dan 9; nilainya sama dengan bawaan enableEdgeToEdge.
private val ALAS_TERANG = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val ALAS_GELAP = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

// Terlihat sekejap sebelum layar pertama digambar; nilainya sama dengan warna latar di colors.xml.
private val LATAR_TERANG = Color.rgb(0xF8, 0xF5, 0xEC)
private val LATAR_GELAP = Color.rgb(0x14, 0x11, 0x0E)

/** Memasang tema, bunyi, dan skala gerak menurut [setelan], dan menyesuaikan ikon bilah sistem dengan mode yang dipilih. */
fun ComponentActivity.tampilkan(setelan: Setelan, bunyi: (Bunyi, Int) -> Unit = { _, _ -> }, isi: @Composable () -> Unit) {
    val gerak = SkalaGerak({ setelan.kurangiGerak }) { skalaGerakHp(this) }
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
        TemaKloply(gelap, setelan.kaca, setelan.getar, bunyi, isi)
    }
}
