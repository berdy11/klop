package app.kloply

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.LocaleList
import androidx.annotation.PluralsRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import app.kloply.mesin.Bahasa
import app.kloply.mesin.ribuan
import java.util.Locale

/** Kode lama "in" masih dipakai sebagian Android untuk bahasa Indonesia. */
private val INDONESIA = setOf("id", "in")

val Bahasa.kode get() = name.lowercase(Locale.ROOT)

/**
 * Bahasa untuk yang belum memilih. Bahasa HP yang paling atas menang bila aplikasinya punya; HP berbahasa daerah di Indonesia
 * memakai bahasa Indonesia; selain itu bahasa Inggris [D] (perlu disetujui pemilik).
 */
fun bahasaDari(hp: List<Locale>): Bahasa = hp.firstNotNullOfOrNull {
    when {
        it.language in INDONESIA -> Bahasa.ID
        it.language == "en" -> Bahasa.EN
        it.country == "ID" -> Bahasa.ID
        else -> null
    }
} ?: Bahasa.EN

private fun LocaleList.daftar() = List(size()) { get(it) }

/** Pilihan pengguna: di pengaturan HP sejak Android 13, di [Setelan] sebelum itu. Tanpa pilihan, mengikuti bahasa HP. */
fun bahasaAplikasi(konteks: Context): Bahasa {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val dipilih = konteks.getSystemService(LocaleManager::class.java)?.applicationLocales
        if (dipilih != null && !dipilih.isEmpty) return bahasaDari(dipilih.daftar())
    }
    return Setelan(DrafHp(konteks, "setelan")).bahasa ?: bahasaDari(Resources.getSystem().configuration.locales.daftar())
}

/** Yang ditimpa hanya bahasanya; ukuran huruf dan lainnya tetap mengikuti HP. */
fun aturanBahasa(b: Bahasa) = Configuration().apply {
    fontScale = 0f
    setLocale(Locale.forLanguageTag(b.kode))
}

/** Teks untuk yang berjalan di luar layar, misalnya notifikasi. */
fun teksBerbahasa(konteks: Context): Resources = konteks.createConfigurationContext(aturanBahasa(bahasaAplikasi(konteks))).resources

/** Layarnya dibangun ulang dalam bahasa yang baru; di Android 13 ke atas sistem yang melakukannya. */
fun Activity.pakaiBahasa(b: Bahasa, setelan: Setelan) {
    bahasaDipilihDiSini = true
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        setelan.bahasa = null
        getSystemService(LocaleManager::class.java).applicationLocales = LocaleList(Locale.forLanguageTag(b.kode))
    } else {
        setelan.bahasa = b
        recreate()
    }
}

/** Bahasanya baru diganti dari Lainnya: tidak ada isian yang terbuka, jadi tabnya boleh tetap. */
internal var bahasaDipilihDiSini = false

/** [banyak] selalu isian pertama kalimatnya. */
@Composable
fun teksBanyak(@PluralsRes id: Int, banyak: Int, vararg lain: Any): String = pluralStringResource(id, banyak, banyak, *lain)

fun Resources.teksBanyak(@PluralsRes id: Int, banyak: Int, vararg lain: Any): String = getQuantityString(id, banyak, banyak, *lain)

@Composable
fun teksPorsi(n: Long): String = pluralStringResource(R.plurals.jual_porsi, if (n == 1L) 1 else 2, ribuan(n))
