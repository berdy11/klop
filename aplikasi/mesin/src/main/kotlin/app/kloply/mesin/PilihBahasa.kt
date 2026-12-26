package app.kloply.mesin

import java.util.Locale

/** Kode lama "in" masih dipakai sebagian Android untuk bahasa Indonesia. */
private val LANGSUNG: Map<String, Bahasa> = Bahasa.entries.associateBy { it.kode } + ("in" to Bahasa.ID)

private fun Bahasa.untuk(kode: String) = kode.split(' ').associateWith { this }

/** Ragam yang ditulis dengan kodenya sendiri: Arab sehari-hari dan Melayu, menurut CLDR (jarak 10) [S]. */
private val RAGAM: Map<String, Bahasa> =
    Bahasa.AR.untuk("acm acq acw acx adf aeb afb apc apd arq ars ary arz ayh ayl ayn ayp shu ssh") + Bahasa.MS.untuk("zlm zsm meo mfa msi kxd zmi")

/**
 * Bahasa yang paling dekat menurut CLDR (common/supplemental/languageInfo.xml, languageMatching) [S]. Hanya dipakai bila tidak ada satu
 * pun bahasa di HP itu yang dipunyai aplikasi, jadi bahasa kedua yang dipilih pengguna sendiri selalu menang.
 */
private val KERABAT: Map<String, Bahasa> =
    Bahasa.ES.untuk("ca gl eu gn ay qu") + Bahasa.TR.untuk("ku") + Bahasa.MS.untuk("min bjn") + Bahasa.AR.untuk("ckb")

/** Jawa dan Sunda menurut CLDR; bahasa daerah lain dikenali dari negaranya. */
private val DAERAH = setOf("jv", "jw", "su")

/** Null bila aplikasinya belum punya bahasa itu. */
fun bahasaUntuk(l: Locale): Bahasa? {
    val kode = l.language.lowercase()
    return LANGSUNG[kode] ?: RAGAM[kode] ?: Bahasa.ID.takeIf { kode in DAERAH || l.country.equals("ID", ignoreCase = true) }
}

/**
 * Bahasa untuk yang belum memilih, dari daftar bahasa di HP menurut urutannya:
 * 1. yang pertama dipunyai aplikasi; wilayahnya tidak dilihat (es-MX dan es-ES sama-sama Spanyol), dan bahasa daerah di Indonesia
 *    memakai bahasa Indonesia;
 * 2. bila tidak ada satu pun, kerabat terdekatnya menurut CLDR;
 * 3. selain itu bahasa Inggris [D].
 *
 * Alamat internet tidak pernah dilihat: VPN tidak mengubah bahasa.
 */
fun bahasaDari(hp: List<Locale>): Bahasa =
    hp.firstNotNullOfOrNull(::bahasaUntuk) ?: hp.firstNotNullOfOrNull { KERABAT[it.language.lowercase()] } ?: Bahasa.EN
