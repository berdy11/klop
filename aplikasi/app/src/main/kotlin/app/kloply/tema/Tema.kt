package app.kloply.tema

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.kloply.PilihanGetar
import app.kloply.R
import kotlin.math.abs

/** Token warna dari desain/01_visual_warna.md dan prototipe. */
@Immutable
data class WarnaKloply(
    val gelap: Boolean,
    val latar: Color,
    val kartu: Color,
    val kaca: Color,
    val cekung: Color,
    val garis: Color,
    val garisTombol: Color,
    val garisIsian: Color,
    val teks: Color,
    val teks2: Color,
    val teks3: Color,
    val aksen: Color,
    val diAtasAksen: Color,
    val aksenPucat: Color,
    val teksAksen: Color,
    val amanTeks: Color,
    val amanLatar: Color,
    val sedangTeks: Color,
    val sedangLatar: Color,
    val besarTeks: Color,
    val besarLatar: Color,
    /** Isi tombol merah; tulisannya putih, 5,4:1. */
    val bahaya: Color,
    /** Ujung atas gradasi tombol utama. */
    val aksenAtas: Color,
    val kepalaTeks: Color,
    val kepalaTeks2: Color,
    val kepalaKaca: Color,
    /** Titik di lonceng: ada yang menunggu. */
    val kabar: Color,
    /** Cincin di sekeliling titiknya, sewarna kepala Beranda di sudut itu. */
    val kabarTepi: Color,
)

internal val Terang = WarnaKloply(
    gelap = false,
    latar = Color(0xFFF8F5EC), kartu = Color(0xFFFFFFFF), kaca = Color(0x80FFFFFF), cekung = Color(0xFFEFECE7), garis = Color(0xFFE4E0DA),
    garisTombol = Color(0xFFD9D3CB), garisIsian = Color(0xFFCFC8BF),
    teks = Color(0xFF332E29), teks2 = Color(0xFF514A42), teks3 = Color(0xFF5F574E),
    aksen = Color(0xFFE8650F), diAtasAksen = Color(0xFF1C1916), aksenPucat = Color(0xFFFCE3D2), teksAksen = Color(0xFF9A3D06),
    amanTeks = Color(0xFF16704D), amanLatar = Color(0xFFDDF1E7),
    sedangTeks = Color(0xFF7A4F00), sedangLatar = Color(0xFFFBEBC4),
    besarTeks = Color(0xFFA3253C), besarLatar = Color(0xFFFADDE2), bahaya = Color(0xFFC4314B),
    aksenAtas = Color(0xFFF27A28),
    kepalaTeks = Color(0xFF1C1916), kepalaTeks2 = Color(0xD61C1916), kepalaKaca = Color(0x6BFFFFFF),
    kabar = Color(0xFFB3261E), kabarTepi = Color(0xFFFFCF9F),
)

private val Gelap = WarnaKloply(
    gelap = true,
    latar = Color(0xFF14110E), kartu = Color(0xFF201D1A), kaca = Color(0x733E3731), cekung = Color(0xFF2C2723), garis = Color(0xFF3A342E),
    garisTombol = Color(0xFF4A433C), garisIsian = Color(0xFF554D45),
    teks = Color(0xFFEDE8E1), teks2 = Color(0xFFBDB5AB), teks3 = Color(0xFFA89F94),
    aksen = Color(0xFFFF8A3D), diAtasAksen = Color(0xFF1A1410), aksenPucat = Color(0xFF4A2A16), teksAksen = Color(0xFFFF8A3D),
    amanTeks = Color(0xFF7FDCAE), amanLatar = Color(0xFF173A2C),
    sedangTeks = Color(0xFFF4CF6E), sedangLatar = Color(0xFF3D3115),
    besarTeks = Color(0xFFFF9EAB), besarLatar = Color(0xFF45202A), bahaya = Color(0xFFC4314B),
    aksenAtas = Color(0xFFFF9A57),
    kepalaTeks = Color(0xFFFFF3E6), kepalaTeks2 = Color(0xDBFFF3E6), kepalaKaca = Color(0x21FFF3E6),
    kabar = Color(0xFFFFB4A8), kabarTepi = Color(0xFF683012),
)

private val LokalWarna = staticCompositionLocalOf { Terang }
private val LokalKaca = staticCompositionLocalOf { true }
private val LokalUmpan = staticCompositionLocalOf { Umpan({ _, _ -> }, null) }

/**
 * Inter. Lisensi SIL OFL 1.1 ada di assets/lisensi/Inter-OFL.txt. Satu berkas untuk tiap ketebalan: sebagian HP mengabaikan
 * pengaturan tebal di berkas variabel, sehingga semua tulisannya tampil tipis (laporan pemilik, 26 Des 2026). Berkas "besar" memakai
 * potongan untuk huruf 24 sp ke atas (opsz 28). Dibuat dari Inter variabel dengan fonttools: `varLib.instancer opsz=.. wght=.. --static`.
 */
private val HurufTeks = FontFamily(
    Font(R.font.inter_teks_400, FontWeight.Normal), Font(R.font.inter_teks_500, FontWeight.Medium), Font(R.font.inter_teks_600, FontWeight.SemiBold),
)
private val HurufBesar = FontFamily(
    Font(R.font.inter_besar_500, FontWeight.Medium), Font(R.font.inter_besar_600, FontWeight.SemiBold), Font(R.font.inter_besar_800, FontWeight.ExtraBold),
)

/** Skala huruf tenang (aturan pemilik butir 46): hanya angka utama yang besar, nama dan angka di kepala Beranda serta nama bahan yang dihitung 600. */
object HurufKloply {
    private fun gaya(ukuran: Int, tinggi: Int, bobot: FontWeight = FontWeight.Normal, rapat: Float = 0f) = TextStyle(
        fontFamily = if (ukuran >= 24) HurufBesar else HurufTeks,
        fontSize = ukuran.sp,
        lineHeight = tinggi.sp,
        fontWeight = bobot,
        letterSpacing = rapat.em,
        fontFeatureSettings = "tnum",
        lineBreak = LineBreak.Paragraph,
        // Tinggi baris utuh seperti di prototipe. Bawaannya memotong sisi atas dan bawah, sehingga semua jarak 3 dp lebih rapat.
        // Boleh lebih tinggi untuk huruf Thai, Arab, dan Vietnam dari HP: tanda di atas dan bawahnya tidak terpotong.
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None, LineHeightStyle.Mode.Minimum),
    )

    val pembuka = gaya(24, 32, FontWeight.Medium)
    val angkaKepala = gaya(36, 44, FontWeight.SemiBold, -0.02f)
    val namaKepala = gaya(17, 22, FontWeight.SemiBold)
    val namaHitung = gaya(24, 32, FontWeight.SemiBold, -0.01f)
    val angkaIsian = gaya(28, 36, FontWeight.Medium)
    /** Angka di enam kotak kode masuk (permintaan pemilik, butir 60). */
    val angkaKode = gaya(28, 36, FontWeight.ExtraBold)
    val angkaBesar = gaya(24, 32, FontWeight.Medium)
    val layar = gaya(20, 28, FontWeight.Medium)
    val kartu = gaya(15, 22, FontWeight.Medium)
    val isi = gaya(15, 22)
    val angka = gaya(15, 22, FontWeight.Medium)
    val kecil = gaya(14, 20)
    /** Nama baris yang membuka sesuatu, sakelar, dan tombol tulisan. */
    val label = gaya(14, 20, FontWeight.Medium)
    /** Judul di dalam kartu. */
    val judul = gaya(16, 24, FontWeight.Medium)
    val pecahan = gaya(16, 22)
    /** Judul bagian dan baris hasil di lembar "Cara menghitungnya". */
    val bagian = gaya(16, 22, FontWeight.SemiBold)
    val hasil = gaya(15, 20, FontWeight.SemiBold)
    val angkaRincian = gaya(28, 36, FontWeight.Medium, -0.01f)
    val keterangan = gaya(12, 18)
}

object Kloply {
    val warna: WarnaKloply
        @Composable get() = LokalWarna.current

    /** False bila "Efek kaca" dimatikan di Lainnya: permukaannya menjadi polos. */
    val kaca: Boolean
        @Composable get() = LokalKaca.current

    /** Bunyi dan getar untuk satu aksi, menurut setelan Suara dan Getaran. */
    val umpan: Umpan
        @Composable get() = LokalUmpan.current
}

/** Isian yang disentuh berhenti di luar pudaran tepi bawah, bukan di baliknya. Hitungannya sama dengan bawaan, ditambah [tepi]. */
@OptIn(ExperimentalFoundationApi::class)
private class BeriJarak(private val tepi: Float) : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
        val jarak = tepi.coerceAtMost(((containerSize - size) / 2).coerceAtLeast(0f))
        val lewatAtas = offset - jarak
        val lewatBawah = offset + size - (containerSize - jarak)
        return when {
            lewatAtas >= 0f && lewatBawah <= 0f -> 0f
            lewatAtas < 0f && lewatBawah > 0f -> 0f
            abs(lewatAtas) < abs(lewatBawah) -> lewatAtas
            else -> lewatBawah
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TemaKloply(
    gelap: Boolean = isSystemInDarkTheme(),
    kaca: Boolean = true,
    getar: () -> PilihanGetar = { PilihanGetar.IKUT_HP },
    bunyi: (Bunyi, Int) -> Unit = { _, _ -> },
    isi: @Composable () -> Unit,
) {
    val w = if (gelap) Gelap else Terang
    val bawaan = LocalHapticFeedback.current
    val konteks = LocalContext.current
    // Dibaca saat bergetar, bukan saat layarnya disusun: sakelar yang baru dinyalakan harus langsung terasa.
    val pilihan by rememberUpdatedState(getar)
    val getarnya = remember(konteks, bawaan) {
        val motor = MotorGetar(konteks)
        GetarHp(bawaan, { pilihan() }, { getarSentuhanHp(konteks) }, motor::mainkan)
    }
    val umpan = remember(bunyi, getarnya) { Umpan(bunyi, getarnya) }
    val skema = (if (gelap) darkColorScheme() else lightColorScheme()).copy(
        primary = w.aksen, onPrimary = w.diAtasAksen,
        background = w.latar, onBackground = w.teks,
        surface = w.kartu, onSurface = w.teks,
    )
    // Setinggi pudarBawah, dan tidak boleh melebihi ruang bawah wadahnya (24 dp di Lembar): kalau lebih, isian terakhir selalu
    // dianggap sudah tertutup, dan Compose tidak menggulirnya saat papan ketik naik (ContentInViewNode.onRemeasured).
    val tepi = with(LocalDensity.current) { 24.dp.toPx() - 1f }
    CompositionLocalProvider(
        LocalBringIntoViewSpec provides remember(tepi) { BeriJarak(tepi) },
        LokalWarna provides w, LokalKaca provides kaca, LokalUmpan provides umpan, LocalHapticFeedback provides getarnya,
    ) {
        MaterialTheme(colorScheme = skema, content = isi)
    }
}
