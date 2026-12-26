package app.kloply

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.icu.util.TimeZone
import android.os.Build
import android.os.LocaleList
import android.telephony.TelephonyManager
import androidx.annotation.PluralsRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import app.kloply.mesin.Bahasa
import app.kloply.mesin.bahasa
import app.kloply.mesin.bahasaDari
import app.kloply.mesin.bahasaNegara
import app.kloply.mesin.bahasaUntuk
import app.kloply.mesin.ribuan
import java.time.ZoneId
import java.util.Locale

/** [HP]: ada di daftar bahasa HP. [NEGARA]: tidak ada, jadi mengikuti tempatnya. [BAWAAN]: bahasa negaranya juga belum dipunyai. */
enum class SumberBahasa { PILIHAN, HP, NEGARA, BAWAAN }

/** Yang dipakai, dari mana asalnya, daftar bahasa HP yang terbaca, dan negaranya. Alamat internet tidak pernah dilihat, jadi VPN tidak berpengaruh. */
class BahasaTerpilih(val bahasa: Bahasa, val sumber: SumberBahasa, val hp: List<Locale>, val negara: String?)

private fun LocaleList.daftar() = List(size()) { get(it) }

private fun pengaturBahasa(konteks: Context): LocaleManager? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) konteks.getSystemService(LocaleManager::class.java) else null

/**
 * Bahasa HP menurut urutannya. Sejak Android 13 `Resources.getSystem()` ikut berganti bila aplikasinya punya bahasa sendiri, jadi yang
 * ditanya pengaturnya. Sebelum itu selalu bahasa HP, dan ikut diperbarui saat diganti selagi aplikasinya hidup.
 */
private fun bahasaHp(konteks: Context): List<Locale> {
    val sistem = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) runCatching { pengaturBahasa(konteks)?.systemLocales }.getOrNull() else null
    return (sistem?.takeIf { !it.isEmpty } ?: Resources.getSystem().configuration.locales).daftar()
}

/**
 * Kode negara tempat HP ini dipakai: kartu SIM, jaringan, wilayah HP, lalu zona waktu. Tanpa izin dan tanpa internet;
 * simCountryIso dan networkCountryIso boleh dibaca semua aplikasi. Null bila tidak ada petunjuk.
 */
fun negaraHp(konteks: Context): String? {
    val telepon = konteks.getSystemService(TelephonyManager::class.java)
    fun coba(baca: () -> String?) = runCatching(baca).getOrNull()?.uppercase(Locale.ROOT)?.takeIf { it.length == 2 && it.all(Char::isLetter) }
    return coba { telepon?.simCountryIso } ?: coba { telepon?.networkCountryIso } ?: bahasaHp(konteks).firstNotNullOfOrNull { l -> coba { l.country } }
        ?: coba { TimeZone.getRegion(ZoneId.systemDefault().id) }
}

/** Pilihan pengguna untuk aplikasi ini. Yang disimpan sistem bisa berisi bahasa yang tidak dipunyai aplikasi; itu dianggap tidak memilih. */
private fun pilihanBahasa(konteks: Context): Bahasa? {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val sistem = pengaturBahasa(konteks)?.applicationLocales
        if (sistem != null && !sistem.isEmpty) return sistem.daftar().firstNotNullOfOrNull(::bahasaUntuk)
    }
    return Setelan(DrafHp(konteks, "setelan")).bahasa
}

fun bacaBahasa(konteks: Context): BahasaTerpilih {
    val hp = bahasaHp(konteks)
    val negara = negaraHp(konteks)
    pilihanBahasa(konteks)?.let { return BahasaTerpilih(it, SumberBahasa.PILIHAN, hp, negara) }
    val sumber = if (hp.any { bahasaUntuk(it) != null }) SumberBahasa.HP else if (bahasaNegara(negara) != null) SumberBahasa.NEGARA else SumberBahasa.BAWAAN
    return BahasaTerpilih(bahasaDari(hp, negara), sumber, hp, negara)
}

fun bahasaAplikasi(konteks: Context): Bahasa = bacaBahasa(konteks).bahasa

/**
 * Bahasa Arab memakai ar-MA: isinya tetap dari values-ar, tetapi `%d` di getString menulis 0–9 (CLDR, angka bawaan ar-MA) [S].
 * Penanda `-u-nu-latn` tidak dipakai karena Android 8 salah membacanya sebagai wilayah dan skrip (ResourceTypes.cpp, setBcp47Locale).
 */
private val Bahasa.locale: Locale get() = Locale.forLanguageTag(if (this == Bahasa.AR) "ar-MA" else tag)

/** Yang ditimpa hanya bahasanya dan arah bacanya; ukuran huruf dan lainnya tetap mengikuti HP. */
fun aturanBahasa(b: Bahasa) = Configuration().apply {
    fontScale = 0f
    setLocale(b.locale)
}

/** Teks untuk yang berjalan di luar layar, misalnya notifikasi. Prosesnya bisa baru saja lahir, jadi [bahasa] ikut dipasang. */
fun teksBerbahasa(konteks: Context): Resources {
    bahasa = bahasaAplikasi(konteks)
    return konteks.createConfigurationContext(aturanBahasa(bahasa)).resources
}

/**
 * Null: mengikuti bahasa HP lagi. Layarnya dibangun ulang dalam bahasa yang baru; di Android 13 ke atas sistem yang melakukannya, dan
 * pilihannya sama dengan yang ada di pengaturan HP.
 */
fun Activity.pakaiBahasa(b: Bahasa?, setelan: Setelan) {
    val lama = bahasa
    val baru = b ?: bahasaDari(bahasaHp(this), negaraHp(this))
    bahasaDipilihDiSini = baru != lama
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        setelan.bahasa = null
        getSystemService(LocaleManager::class.java).applicationLocales =
            if (b == null) LocaleList.getEmptyLocaleList() else LocaleList(Locale.forLanguageTag(b.tag))
    } else {
        setelan.bahasa = b
        if (baru != lama) recreate()
    }
}

/**
 * HP yang naik dari Android 12 ke 13 masih menyimpan pilihan lamanya di sini. Dipindahkan sekali ke pengaturan HP; bila tidak, memilih
 * "bawaan sistem" di pengaturan tidak pernah berlaku.
 */
fun Activity.pindahkanPilihanLama(setelan: Setelan) {
    val lama = setelan.bahasa
    if (lama == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    val pengatur = getSystemService(LocaleManager::class.java)
    setelan.bahasa = null
    if (pengatur.applicationLocales.isEmpty) pengatur.applicationLocales = LocaleList(Locale.forLanguageTag(lama.tag))
}

/** Bahasanya baru diganti dari dalam aplikasi: tidak ada isian yang terbuka, jadi tabnya boleh tetap. */
internal var bahasaDipilihDiSini = false

/** [banyak] selalu isian pertama kalimatnya. */
@Composable
fun teksBanyak(@PluralsRes id: Int, banyak: Int, vararg lain: Any): String = pluralStringResource(id, banyak, banyak, *lain)

fun Resources.teksBanyak(@PluralsRes id: Int, banyak: Int, vararg lain: Any): String = getQuantityString(id, banyak, banyak, *lain)

@Composable
fun teksPorsi(n: Long): String = pluralStringResource(R.plurals.jual_porsi, if (n == 1L) 1 else 2, ribuan(n))
