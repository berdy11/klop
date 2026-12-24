package app.kloply

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.createLifecycleAwareWindowRecomposer
import app.kloply.tema.SkalaGerak
import app.kloply.tema.TemaKloply
import app.kloply.tema.skalaGerakHp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val setelan = Setelan(DrafHp(applicationContext, "setelan"))
        tampilkan(setelan) { AplikasiKloply(setelan) }
    }
}

// Alas bilah navigasi tiga tombol di Android 8 dan 9; nilainya sama dengan bawaan enableEdgeToEdge.
private val ALAS_TERANG = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
private val ALAS_GELAP = Color.argb(0x80, 0x1b, 0x1b, 0x1b)

/** Memasang tema dan skala gerak menurut [setelan], dan menyesuaikan ikon bilah sistem dengan mode yang dipilih. */
fun ComponentActivity.tampilkan(setelan: Setelan, isi: @Composable () -> Unit) {
    val gerak = SkalaGerak({ setelan.kurangiGerak }) { skalaGerakHp(this) }
    setContent(window.decorView.createLifecycleAwareWindowRecomposer(gerak, lifecycle)) {
        val gelap = when (setelan.mode) {
            ModeTampilan.TERANG -> false
            ModeTampilan.GELAP -> true
            ModeTampilan.IKUT -> isSystemInDarkTheme()
        }
        LaunchedEffect(gelap) {
            enableEdgeToEdge(
                SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { gelap },
                SystemBarStyle.auto(ALAS_TERANG, ALAS_GELAP) { gelap },
            )
        }
        TemaKloply(gelap, setelan.kaca, setelan.getar, isi)
    }
}
