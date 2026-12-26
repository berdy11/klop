package app.kloply.mesin

import kotlin.math.pow
import kotlin.math.roundToLong

/** Sistem ukuran sehari-hari [S]: CLDR measurementData. */
enum class Ukuran { METRIK, INGGRIS, AMERIKA }

/**
 * [desimal]: banyaknya angka sen. Uang disimpan sebagai Long dalam satuan terkecilnya, jadi angka ini tidak boleh diubah setelah dirilis.
 * [batas]: selisih sekecil ini belum perlu diberi merah, senilai kira-kira Rp25.000 menurut daya beli belanja rumah tangga setempat [D].
 */
class MataUang internal constructor(val kode: String, val desimal: Int, val batas: Long) {
    /** Banyaknya satuan terkecil dalam satu dolar, rupiah, dan seterusnya. */
    val pecah: Long = 10.0.pow(desimal).roundToLong()

    /** Harga satu porsi atau satu kemasan tidak wajar di bawah ini [D]; Rp100. Juga dasar langkah penggeser harga. */
    val terkecil: Long = batas / 250

    /** Satu langkah penggeser harga: Rp100, $0.05, atau ¥5 [D]. */
    val langkah: Long = generateSequence(1L) { it * 10 }.flatMap { sequenceOf(it, it * 5) }.first { it >= terkecil && (desimal == 0 || it >= 5) }

    /** Di bawah ini hampir pasti kurang tiga nol: Rp500 [D]. 0 untuk mata uang yang harganya memang ditulis kecil, seperti $4.50. */
    val kurangNol: Long = if (batas >= 1000 * pecah) batas / 50 else 0

    override fun toString() = kode
}

/**
 * Negara usaha, bukan bahasa atau letak HP. Menentukan mata uang, pemisah angka, jam 12/24, dan ukuran bawaan.
 * Disimpan bersama usahanya. Kata-katanya tetap mengikuti [bahasa].
 */
class Negara internal constructor(
    /** ISO 3166-1, misalnya "ID". */
    val kode: String,
    val mataUang: MataUang,
    val simbol: String,
    val simbolDepan: Boolean,
    val spasi: Boolean,
    val ribuan: Char,
    val tandaDesimal: Char,
    /** 12,34,567: tiga angka terakhir, lalu dua-dua. */
    val india: Boolean,
    /** Banyaknya angka di depan pemisah pertama: di Spanyol "1234", lalu "12.345". */
    val minRibuan: Int,
    val jam12: Boolean,
    val ukuran: Ukuran,
) {
    /** "Rp", tetapi "$ (COP)" karena simbolnya dipakai banyak negara. */
    val simbolJelas: String get() = if (simbol.any { it.isLetter() } && simbol.length > 1) simbol else "$simbol (${mataUang.kode})"

    /** 12/18/2026. Null di Kanada, yang memakai dua-duanya: urutannya selalu ditanyakan. */
    val bulanDulu: Boolean? get() = if (kode == "CA") null else kode in BULAN_DULU

    /** 18.12.26, bukan jam 18:12:26. */
    internal val tanggalBertitik: Boolean get() = kode in TANGGAL_BERTITIK

    override fun toString() = kode

    companion object {
        /** CLDR dateFormats short [S]: Amerika Serikat, wilayahnya, dan Filipina. */
        private val BULAN_DULU = "US AS GU MP PR VI MH PH".split(' ').toSet()
        private val TANGGAL_BERTITIK = "TR DE AT CH LI LU RU UA BY PL CZ SK HU RO MD BG NO SJ FI AX EE LV RS HR SI BA MK ME XK AL GE AZ KZ KG AM IS TM".split(' ').toSet()
        private val uang: Map<String, MataUang> = MATA_UANG.kata().associate { b ->
            val (kode, desimal, batas) = b.split(':')
            // Tanpa data daya beli: 5 satuan bila punya sen, 500 bila tidak [D]. Pengguna bisa menggantinya di Lainnya.
            kode to MataUang(kode, desimal.toInt(), batas.toLongOrNull() ?: if (desimal == "0") 500 else 5 * 10.0.pow(desimal.toInt()).roundToLong())
        }

        /** Semua negara dan wilayah berpenduduk, menurut kodenya. */
        val semua: Map<String, Negara> = NEGARA.kata().associate { b ->
            val (kode, u, simbol, cara) = b.split(':')
            val spasi = cara[1] == 's'
            val sisa = cara.substring(if (spasi) 2 else 1)
            val tanda = sisa.drop(2)
            kode to Negara(
                kode, uang.getValue(u), simbol, cara[0] == 'd', spasi, if (sisa[0] == '_') '\u00A0' else sisa[0], sisa[1], 'i' in tanda, if ('2' in tanda) 2 else 1, 'h' in tanda,
                if ('U' in tanda) Ukuran.AMERIKA else if ('K' in tanda) Ukuran.INGGRIS else Ukuran.METRIK,
            )
        }

        val INDONESIA: Negara = semua.getValue("ID")

        /** Kode yang tidak dikenal, misalnya dari aplikasi yang lebih baru: null, supaya tidak ditebak diam-diam. */
        fun dari(kode: String?): Negara? = kode?.let { semua[it.trim().uppercase(java.util.Locale.ROOT)] }

        private fun String.kata() = split(Regex("\\s+")).filter { it.isNotEmpty() }
    }
}

/** Tempat menyimpan [negara]. Aplikasi menggantinya dengan yang membuat layar ikut digambar ulang. */
interface TempatNegara {
    var isi: Negara
}

@Volatile
var tempatNegara: TempatNegara = object : TempatNegara {
    @Volatile override var isi: Negara = Negara.INDONESIA
}

/** Negara usaha yang sedang dibuka. Usaha lama yang belum menyimpannya berarti Indonesia. */
var negara: Negara
    get() = tempatNegara.isi
    set(v) {
        pilihanJam12 = v.jam12
        tempatNegara.isi = v
    }

/**
 * Mata uang, banyaknya angka sen, dan batas selisih dalam satuan terkecil.
 * Angka sen [S]: CLDR 49 currencyData (https://github.com/unicode-org/cldr-json). ISO 4217 menulis 2 angka untuk rupiah dan peso Kolombia; CLDR 0, sesuai pemakaiannya.
 * Batas [D]: 25.000 ÷ 5.065,97 (Indonesia) × daya beli negaranya, dibulatkan ke 1, 2, 2,5, atau 5. Daya beli belanja rumah tangga [S]: Bank Dunia PA.NUS.PRVT.PP,
 * tahun terakhir yang ada (2021–2025), nilai tengah bila dipakai banyak negara. ARS, TWD, VES: perbandingan harga Big Mac, The Economist, 1 Juli 2026
 * (https://github.com/TheEconomist/big-mac-data). FKP, GIP, dan SHP mengikuti GBP karena nilainya disamakan. "?": datanya tidak ada atau sudah usang.
 */
private const val MATA_UANG = """
    AED:2:1000 AFN:0:50 ALL:0:250 AMD:2:100000 AOA:2:200000 ARS:2:500000 AUD:2:500 AWG:2:1000 AZN:2:250 BAM:2:500 BBD:2:1000 BDT:2:20000 BHD:3:1000
    BIF:0:5000 BMD:2:1000 BND:2:250 BOB:2:1000 BRL:2:1000 BSD:2:500 BTN:2:10000 BWP:2:2500 BYN:2:500 BZD:2:500 CAD:2:500 CDF:2:500000 CHF:2:500 CLP:0:2500
    CNY:2:2000 COP:0:10000 CRC:2:200000 CUP:2:? CVE:2:25000 CZK:2:10000 DJF:0:500 DKK:2:2500 DOP:2:10000 DZD:2:20000 EGP:2:5000 ERN:2:2500 ETB:2:10000
    EUR:2:250 FJD:2:500 FKP:2:250 GBP:2:250 GEL:2:500 GHS:2:2500 GIP:2:250 GMD:2:10000 GNF:0:20000 GTQ:2:2000 GYD:2:50000 HKD:2:2500 HNL:2:5000 HTG:2:50000
    HUF:0:1000 IDR:0:25000 ILS:2:500 INR:2:10000 IQD:0:2500 IRR:0:1000000 ISK:0:1000 JMD:2:50000 JOD:3:2000 JPY:0:500 KES:2:20000 KGS:2:20000 KHR:2:1000000
    KMF:0:1000 KPW:0:? KRW:0:5000 KWD:3:1000 KYD:2:500 KZT:2:100000 LAK:0:25000 LBP:0:250000 LKR:2:50000 LRD:2:? LYD:3:10000 MAD:2:2000 MDL:2:5000
    MGA:0:5000 MKD:2:10000 MMK:0:2500 MNT:2:500000 MOP:2:2500 MRU:2:5000 MUR:2:10000 MVR:2:5000 MWK:2:250000 MXN:2:5000 MYR:2:500 MZN:2:10000 NAD:2:5000
    NGN:2:200000 NIO:2:5000 NOK:2:5000 NPR:2:20000 NZD:2:1000 OMR:3:1000 PAB:2:250 PEN:2:1000 PGK:2:1000 PHP:2:10000 PKR:2:25000 PLN:2:1000 PYG:0:20000
    QAR:2:1000 RON:2:1000 RSD:2:25000 RUB:2:20000 RWF:0:2000 SAR:2:1000 SBD:2:5000 SCR:2:5000 SDG:2:100000 SEK:2:5000 SGD:2:500 SHP:2:250 SLE:2:2500
    SOS:0:? SRD:2:10000 SSP:2:? STN:2:10000 SYP:0:? SZL:2:2500 THB:2:5000 TJS:2:2000 TMT:2:1000 TND:3:5000 TOP:2:1000 TRY:2:10000 TTD:2:2000 TWD:2:5000
    TZS:2:250000 UAH:2:5000 UGX:0:5000 USD:2:500 UYU:2:20000 UZS:2:2000000 VES:2:200000 VND:0:50000 VUV:0:500 WST:2:1000 XAF:0:1000 XCD:2:1000 XCG:2:500
    XOF:0:1000 XPF:0:500 YER:0:? ZAR:2:2500 ZMW:2:5000 ZWG:2:?
"""

/**
 * Kode:mata uang:simbol:cara menulis. Cara menulis: d depan atau b belakang, s bila berspasi, pemisah ribuan ("_" spasi), tanda desimal,
 * lalu i India, 2 minimal dua angka di depan pemisah, h jam 12, U ukuran Amerika, K ukuran Inggris.
 * [S]: CLDR 49, bahasa utama tiap wilayah. [D]: aksara selain Latin dan bahasa kanan-ke-kiri memakai simbol dan letak versi Inggris atau Prancisnya,
 * atau kode ISO bila tidak ada; pemisah angka biasa disamakan dengan pemisah uang; rupiah tanpa spasi (Ejaan yang Disempurnakan).
 */
private const val NEGARA = """
    AD:EUR:€:bs., AE:AED:AED:ds,.h AF:AFN:AFN:ds,. AG:XCD:$:d,.h AI:XCD:$:d,. AL:ALL:Lekë:bs_,2h AM:AMD:֏:bs_,2 AO:AOA:Kz:bs_, AR:ARS:$:ds., AS:USD:$:d,.h
    AT:EUR:€:ds., AU:AUD:$:d,.h AW:AWG:Afl.:ds., AX:EUR:€:bs_, AZ:AZN:₼:bs., BA:BAM:KM:bs., BB:BBD:$:d,.h BD:BDT:৳:b,.ih BE:EUR:€:ds., BF:XOF:FCFA:bs_,
    BG:EUR:€:bs_,2 BH:BHD:BHD:ds,.h BI:BIF:FBu:bs., BJ:XOF:FCFA:bs_, BL:EUR:€:bs_, BM:BMD:$:d,.h BN:BND:$:ds.,h BO:BOB:Bs:ds.,h BQ:USD:$:ds.,
    BR:BRL:R$:ds., BS:BSD:$:d,.h BT:BTN:Nu.:ds,.ih BW:BWP:P:ds,. BY:BYN:Br:bs_, BZ:BZD:$:d,. CA:CAD:$:d,.h CC:AUD:$:d,. CD:CDF:FC:bs_, CF:XAF:FCFA:ds.,
    CG:XAF:FCFA:bs_, CH:CHF:Fr.:ds'. CI:XOF:FCFA:bs_, CK:NZD:$:d,. CL:CLP:$:d., CM:XAF:FCFA:bs_, CN:CNY:¥:d,. CO:COP:$:ds.,h CR:CRC:₡:d_,h CU:CUP:$:d,.h
    CV:CVE:CVE:bs_,2 CW:XCG:Cg.:ds., CX:AUD:$:d,. CY:EUR:€:bs.,h CZ:CZK:Kč:bs_, DE:EUR:€:bs., DJ:DJF:Fdj:bs_,h DK:DKK:kr.:bs., DM:XCD:$:d,.h
    DO:DOP:RD$:d,.h DZ:DZD:DA:bs_,h EC:USD:$:d.,h EE:EUR:€:bs_,2 EG:EGP:EGP:ds,.h EH:MAD:MAD:ds,.h ER:ERN:Nfk:ds,.h ES:EUR:€:bs.,2 ET:ETB:ETB:ds,.h
    FI:EUR:€:bs_, FJ:FJD:$:d,.h FK:FKP:£:d,. FM:USD:US$:d,.h FO:DKK:kr:bs., FR:EUR:€:bs_, GA:XAF:FCFA:bs_, GB:GBP:£:d,.K GD:XCD:$:d,.h GE:GEL:₾:bs_,2
    GF:EUR:€:bs_, GG:GBP:£:d,. GH:GHS:GH₵:d,.h GI:GIP:£:d,. GL:DKK:kr.:ds., GM:GMD:D:ds,.h GN:GNF:FG:bs_, GP:EUR:€:bs_, GQ:XAF:FCFA:ds.,2 GR:EUR:€:bs.,h
    GT:GTQ:Q:ds,.h GU:USD:$:d,.h GW:XOF:FCFA:bs_,2 GY:GYD:$:d,.h HK:HKD:HK$:d,.h HN:HNL:L:ds,.h HR:EUR:€:bs., HT:HTG:G:bs_, HU:HUF:Ft:bs_,2 ID:IDR:Rp:d.,
    IE:EUR:€:d,. IL:ILS:₪:d,. IM:GBP:£:d,. IN:INR:₹:d,.ih IO:USD:US$:d,. IQ:IQD:IQD:ds,.h IR:IRR:IRR:ds,. IS:ISK:kr.:bs., IT:EUR:€:bs.,2 JE:GBP:£:d,.
    JM:JMD:$:d,.h JO:JOD:JOD:ds,.h JP:JPY:¥:d,. KE:KES:Ksh:ds,. KG:KGS:KGS:bs_, KH:KHR:៛:b,.h KI:AUD:$:d,.h KM:KMF:CF:bs_, KN:XCD:$:d,.h KP:KPW:₩:d,.h
    KR:KRW:₩:d,.h KW:KWD:KWD:ds,.h KY:KYD:$:d,.h KZ:KZT:₸:bs_, LA:LAK:₭:d., LB:LBP:LBP:ds,.h LC:XCD:$:d,.h LI:CHF:Fr.:ds'. LK:LKR:Rs:ds,. LR:LRD:$:d,.hU
    LS:ZAR:R:ds,.h LT:EUR:€:bs_, LU:EUR:€:bs., LV:EUR:€:bs_,2 LY:LYD:LYD:ds,.h MA:MAD:MAD:bs., MC:EUR:€:bs_, MD:MDL:L:bs., ME:EUR:€:bs., MF:EUR:€:bs_,
    MG:MGA:Ar:ds,. MH:USD:$:d,.h MK:MKD:MKD:bs., ML:XOF:FCFA:ds,. MM:MMK:K:bs,.K MN:MNT:₮:ds,. MO:MOP:MOP$:d,.h MP:USD:$:d,.h MQ:EUR:€:bs_, MR:MRU:UM:bs_,h
    MS:XCD:$:d,. MT:EUR:€:d,. MU:MUR:Rs:bs_, MV:MVR:Rf:ds,. MW:MWK:MK:ds,.h MX:MXN:$:d,.h MY:MYR:RM:ds,.h MZ:MZN:MTn:bs_,2 NA:NAD:$:d_,h NC:XPF:FCFP:bs_,
    NE:XOF:FCFA:ds,. NF:AUD:$:d,. NG:NGN:₦:d,. NI:NIO:C$:d,.h NL:EUR:€:ds., NO:NOK:kr:bs_, NP:NPR:Rs:ds,.i NR:AUD:$:d,. NU:NZD:$:d,. NZ:NZD:$:d,.h
    OM:OMR:OMR:ds,.h PA:PAB:B/.:ds,.h PE:PEN:S/:ds,.h PF:XPF:FCFP:bs_, PG:PGK:K:ds,.h PH:PHP:₱:d,.h PK:PKR:Rs:ds,.h PL:PLN:zł:bs_,2 PM:EUR:€:bs_,
    PN:NZD:$:d,. PR:USD:$:d,.h PS:ILS:₪:d,.h PT:EUR:€:bs_,2 PW:USD:US$:d,.h PY:PYG:Gs.:ds., QA:QAR:QAR:ds,.h RE:EUR:€:bs_, RO:RON:lei:bs., RS:RSD:RSD:bs.,
    RU:RUB:₽:bs_, RW:RWF:RF:ds., SA:SAR:SAR:ds,.h SB:SBD:$:d,.h SC:SCR:SR:bs_, SD:SDG:SDG:ds,.h SE:SEK:kr:bs_, SG:SGD:$:d,.h SH:SHP:£:d,. SI:EUR:€:bs.,2
    SJ:NOK:kr:bs_, SK:EUR:€:bs_, SL:SLE:Le:ds,.h SM:EUR:€:bs.,2 SN:XOF:FCFA:ds., SO:SOS:S:ds,.h SR:SRD:$:ds., SS:SSP:£:d,.h ST:STN:Db:bs_,2 SV:USD:$:d,.h
    SX:XCG:Cg.:ds,. SY:SYP:LS:bs_,h SZ:SZL:E:ds,.h TC:USD:US$:d,.h TD:XAF:FCFA:bs_,h TG:XOF:FCFA:bs_, TH:THB:฿:d,. TJ:TJS:TJS:bs_, TK:NZD:$:d,.
    TL:USD:US$:bs_,2 TM:TMT:TMT:bs_, TN:TND:DT:bs_,h TO:TOP:T$:ds_.h TR:TRY:₺:d., TT:TTD:$:d,.h TV:AUD:$:d,. TW:TWD:$:d,.h TZ:TZS:TSh:ds,. UA:UAH:₴:bs_,
    UG:UGX:USh:ds,. US:USD:$:d,.hU UY:UYU:$:ds., UZ:UZS:UZS:bs_, VA:EUR:€:bs.,2 VC:XCD:$:d,.h VE:VES:Bs.S:ds.,h VG:USD:US$:d,.h VI:USD:$:d,.h VN:VND:₫:bs.,
    VU:VUV:VT:bs_,h WF:XPF:FCFP:bs_, WS:WST:WS$:d,.h XK:EUR:€:bs_,2 YE:YER:YER:ds,.h YT:EUR:€:bs_, ZA:ZAR:R:ds_, ZM:ZMW:K:ds,. ZW:ZWG:ZWG:ds,.
"""
