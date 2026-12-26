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

/** Bahasa resmi yang dipakai sehari-hari menurut CLDR (territoryInfo) [S], hanya untuk negara yang bahasanya dipunyai aplikasi. */
private val BAHASA_NEGARA: Map<String, Bahasa> =
    Bahasa.ID.untuk("ID") + Bahasa.ES.untuk("ES MX AR BO CL CO CR CU DO EC GQ GT HN NI PA PE PR PY SV UY VE") + Bahasa.PT.untuk("BR PT AO CV GW MZ ST") +
        Bahasa.MS.untuk("MY BN") + Bahasa.VI.untuk("VN") + Bahasa.TH.untuk("TH") + Bahasa.TR.untuk("TR") +
        Bahasa.AR.untuk("AE BH DJ DZ EG IQ JO KW LB LY MA MR OM PS QA SA SD SY TN YE")

/** Null bila aplikasinya belum punya bahasa negara itu. */
fun bahasaNegara(kode: String?): Bahasa? = BAHASA_NEGARA[kode?.uppercase(Locale.ROOT)]

/**
 * Bahasa untuk yang belum memilih, dari daftar bahasa di HP menurut urutannya, dan [negara] tempat HP itu dipakai:
 * 1. yang pertama dipunyai aplikasi; wilayahnya tidak dilihat (es-MX dan es-ES sama-sama Spanyol), dan bahasa daerah di Indonesia
 *    memakai bahasa Indonesia;
 * 2. bila tidak ada satu pun, bahasa negaranya (keputusan pemilik, 27 Des 2026);
 * 3. kerabat terdekatnya menurut CLDR;
 * 4. selain itu bahasa Inggris [D].
 *
 * Alamat internet tidak pernah dilihat: VPN tidak mengubah bahasa.
 */
fun bahasaDari(hp: List<Locale>, negara: String? = null): Bahasa =
    hp.firstNotNullOfOrNull(::bahasaUntuk) ?: bahasaNegara(negara ?: hp.firstNotNullOfOrNull { it.country.ifEmpty { null } })
        ?: hp.firstNotNullOfOrNull { KERABAT[it.language.lowercase()] } ?: Bahasa.EN
