package id.klop.app.tema

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** Token warna dari desain/01_visual_warna.md dan prototipe. */
@Immutable
data class WarnaKlop(
    val gelap: Boolean,
    val latar: Color,
    val kartu: Color,
    val cekung: Color,
    val garis: Color,
    val teks: Color,
    val teks2: Color,
    val teks3: Color,
    val aksen: Color,
    val diAtasAksen: Color,
    val aksenPucat: Color,
    val teksAksen: Color,
    val batangLembut: Color,
    val amanTeks: Color,
    val amanLatar: Color,
    val sedangTeks: Color,
    val sedangLatar: Color,
    val besarTeks: Color,
    val besarLatar: Color,
)

private val Terang = WarnaKlop(
    gelap = false,
    latar = Color(0xFFF8F5EC), kartu = Color(0xFFFFFFFF), cekung = Color(0xFFEFECE7), garis = Color(0xFFE4E0DA),
    teks = Color(0xFF332E29), teks2 = Color(0xFF5A534B), teks3 = Color(0xFF6F675E),
    aksen = Color(0xFFE8650F), diAtasAksen = Color(0xFF1C1916), aksenPucat = Color(0xFFFCE3D2), teksAksen = Color(0xFF9A3D06),
    batangLembut = Color(0xFFE6E0D6),
    amanTeks = Color(0xFF16704D), amanLatar = Color(0xFFDDF1E7),
    sedangTeks = Color(0xFF7A4F00), sedangLatar = Color(0xFFFBEBC4),
    besarTeks = Color(0xFFA3253C), besarLatar = Color(0xFFFADDE2),
)

private val Gelap = WarnaKlop(
    gelap = true,
    latar = Color(0xFF14110E), kartu = Color(0xFF201D1A), cekung = Color(0xFF2C2723), garis = Color(0xFF3A342E),
    teks = Color(0xFFEDE8E1), teks2 = Color(0xFFBDB5AB), teks3 = Color(0xFFA89F94),
    aksen = Color(0xFFFF8A3D), diAtasAksen = Color(0xFF1A1410), aksenPucat = Color(0xFF4A2A16), teksAksen = Color(0xFFFF8A3D),
    batangLembut = Color(0xFF38322D),
    amanTeks = Color(0xFF7FDCAE), amanLatar = Color(0xFF173A2C),
    sedangTeks = Color(0xFFF4CF6E), sedangLatar = Color(0xFF3D3115),
    besarTeks = Color(0xFFFF9EAB), besarLatar = Color(0xFF45202A),
)

private val LokalWarna = staticCompositionLocalOf { Terang }

/** Font Inter belum disertakan; cukup ganti nilai ini setelah berkasnya masuk ke res/font. */
private val Huruf: FontFamily = FontFamily.Default

/** Skala huruf tenang (aturan pemilik butir 46): hanya angka utama yang besar, bobot paling tebal 500. */
object HurufKlop {
    private fun gaya(ukuran: Int, tinggi: Int, bobot: FontWeight = FontWeight.Normal, rapat: Float = 0f) = TextStyle(
        fontFamily = Huruf,
        fontSize = ukuran.sp,
        lineHeight = tinggi.sp,
        fontWeight = bobot,
        letterSpacing = rapat.em,
        fontFeatureSettings = "tnum",
        lineBreak = LineBreak.Paragraph,
    )

    val pembuka = gaya(24, 32, FontWeight.Medium)
    val angkaUtama = gaya(36, 44, FontWeight.Medium, -0.02f)
    val angkaBesar = gaya(20, 28, FontWeight.Medium)
    val layar = gaya(20, 28, FontWeight.Medium)
    val kartu = gaya(15, 22, FontWeight.Medium)
    val isi = gaya(15, 22)
    val angka = gaya(15, 22, FontWeight.Medium)
    val kecil = gaya(14, 20)
    val keterangan = gaya(12, 18)
}

object Klop {
    val warna: WarnaKlop
        @Composable get() = LokalWarna.current
}

@Composable
fun TemaKlop(gelap: Boolean = isSystemInDarkTheme(), isi: @Composable () -> Unit) {
    val w = if (gelap) Gelap else Terang
    val skema = (if (gelap) darkColorScheme() else lightColorScheme()).copy(
        primary = w.aksen, onPrimary = w.diAtasAksen,
        background = w.latar, onBackground = w.teks,
        surface = w.kartu, onSurface = w.teks,
    )
    CompositionLocalProvider(LokalWarna provides w) {
        MaterialTheme(colorScheme = skema, content = isi)
    }
}
