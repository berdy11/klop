package app.kloply.mesin

import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor

/**
 * Bahasa yang bisa dipakai, menurut urutan di pemilihnya. [tag] dipakai di pengaturan HP dan res/xml/bahasa.xml, [nama] selalu dalam
 * bahasanya sendiri supaya yang salah pilih masih bisa kembali. Urutannya tetap: alamat kartu link memakainya (web/kartu.txt), jadi bahasa baru di belakang. Bahasa hanya menentukan kata; uang dan pemisah angka milik negara usaha.
 */
enum class Bahasa(val tag: String, val nama: String, val kananKeKiri: Boolean = false) {
    ID("id", "Bahasa Indonesia"),
    EN("en", "English"),
    ES("es", "Español"),
    PT("pt-BR", "Português (Brasil)"),
    MS("ms", "Bahasa Melayu"),
    VI("vi", "Tiếng Việt"),
    TH("th", "ไทย"),
    TR("tr", "Türkçe"),
    AR("ar", "العربية", kananKeKiri = true),
    ;

    /** Dipakai di folder `values-<kode>`, di HP, dan di link hitung. */
    val kode: String = name.lowercase()
}

/**
 * Bahasa aplikasi yang sedang dipakai: menentukan tulisan tanggal, jam, dan satuan. Diisi sebelum layar digambar. File dan catatan
 * kasir tidak mengikutinya, karena bahasanya milik kasir, bukan milik HP ini.
 */
@Volatile
var bahasa: Bahasa = Bahasa.ID

/**
 * Kelompok jumlah menurut aturan jamak CLDR (cldr-core/supplemental/plurals.json) [S], disederhanakan menjadi urutan bentuk di
 * [SATUAN]: bentuk pertama untuk satu, kedua untuk banyak. Arab punya bentuk ketiga untuk 11 sampai 99. Bahasa Melayu, Vietnam,
 * Thai, dan Turki memakai satu bentuk setelah angka.
 */
private fun bentuk(b: Bahasa, banyak: Double): Int {
    val x = abs(banyak)
    return when (b) {
        Bahasa.EN, Bahasa.ES -> if (x == 1.0) 0 else 1
        Bahasa.PT -> if (x < 2) 0 else 1
        Bahasa.AR -> if (x != floor(x)) 0 else when ((x % 100).toInt()) { in 3..10 -> 1; in 11..99 -> 2; else -> 0 }
        else -> 0
    }
}

private fun nama(vararg isi: Pair<String, String>): Map<String, List<String>> = isi.associate { (kode, bentuk) -> kode to bentuk.split('|') }

/**
 * Satuan disimpan sebagai kode berbahasa Indonesia ("botol"), jadi catatan lama dan cadangan tetap cocok setelah bahasanya diganti.
 * Yang diterjemahkan hanya tampilannya. Gram, liter, dan sendok mengikuti CLDR (cldr-units-full) [S]; yang lain dipilih sendiri dan
 * belum dicek penutur asli [D].
 */
private val SATUAN: Map<Bahasa, Map<String, List<String>>> = mapOf(
    Bahasa.ID to emptyMap(),
    Bahasa.EN to nama(
        "gram" to "g", "ml" to "ml", "kg" to "kg", "liter" to "L", "pak" to "pack|packs", "botol" to "bottle|bottles", "kotak" to "carton|cartons",
        "butir" to "pc|pcs", "buah" to "pc|pcs", "potong" to "piece|pieces", "lembar" to "sheet|sheets", "ikat" to "bunch|bunches", "set" to "set|sets",
        "bak" to "tub|tubs", "kaleng" to "can|cans", "porsi" to "serving|servings", "bahan" to "ingredient|ingredients",
        "sendok teh" to "teaspoon|teaspoons", "sendok makan" to "tablespoon|tablespoons", "centong" to "ladle|ladles", "gelas" to "cup|cups",
    ),
    Bahasa.ES to nama(
        "gram" to "g", "ml" to "ml", "kg" to "kg", "liter" to "L", "pak" to "paquete|paquetes", "botol" to "botella|botellas", "kotak" to "caja|cajas",
        "butir" to "pieza|piezas", "buah" to "pieza|piezas", "potong" to "trozo|trozos", "lembar" to "hoja|hojas", "ikat" to "manojo|manojos",
        "set" to "juego|juegos", "bak" to "bote|botes", "kaleng" to "lata|latas", "porsi" to "porción|porciones", "bahan" to "insumo|insumos",
        "sendok teh" to "cucharadita|cucharaditas", "sendok makan" to "cucharada|cucharadas", "centong" to "cucharón|cucharones", "gelas" to "vaso|vasos",
    ),
    Bahasa.PT to nama(
        "gram" to "g", "ml" to "ml", "kg" to "kg", "liter" to "L", "pak" to "pacote|pacotes", "botol" to "garrafa|garrafas", "kotak" to "caixa|caixas",
        "butir" to "unidade|unidades", "buah" to "unidade|unidades", "potong" to "pedaço|pedaços", "lembar" to "folha|folhas", "ikat" to "maço|maços",
        "set" to "conjunto|conjuntos", "bak" to "pote|potes", "kaleng" to "lata|latas", "porsi" to "porção|porções", "bahan" to "insumo|insumos",
        "sendok teh" to "colher de chá|colheres de chá", "sendok makan" to "colher de sopa|colheres de sopa", "centong" to "concha|conchas",
        "gelas" to "copo|copos",
    ),
    Bahasa.MS to nama(
        "gram" to "g", "ml" to "ml", "kg" to "kg", "liter" to "liter", "pak" to "pek", "botol" to "botol", "kotak" to "kotak", "butir" to "biji",
        "buah" to "biji", "potong" to "potong", "lembar" to "helai", "ikat" to "ikat", "set" to "set", "bak" to "bekas", "kaleng" to "tin",
        "porsi" to "hidangan", "bahan" to "bahan", "sendok teh" to "sudu teh", "sendok makan" to "sudu besar", "centong" to "senduk", "gelas" to "gelas",
    ),
    Bahasa.VI to nama(
        "gram" to "g", "ml" to "ml", "kg" to "kg", "liter" to "lít", "pak" to "gói", "botol" to "chai", "kotak" to "hộp", "butir" to "cái",
        "buah" to "cái", "potong" to "miếng", "lembar" to "tờ", "ikat" to "bó", "set" to "bộ", "bak" to "thùng", "kaleng" to "lon", "porsi" to "phần",
        "bahan" to "nguyên liệu", "sendok teh" to "muỗng cà phê", "sendok makan" to "muỗng canh", "centong" to "vá", "gelas" to "ly",
    ),
    Bahasa.TH to nama(
        "gram" to "กรัม", "ml" to "มล.", "kg" to "กก.", "liter" to "ลิตร", "pak" to "แพ็ก", "botol" to "ขวด", "kotak" to "กล่อง", "butir" to "อัน",
        "buah" to "ใบ", "potong" to "ชิ้น", "lembar" to "แผ่น", "ikat" to "มัด", "set" to "ชุด", "bak" to "ถัง", "kaleng" to "กระป๋อง", "porsi" to "ที่",
        "bahan" to "วัตถุดิบ", "sendok teh" to "ช้อนชา", "sendok makan" to "ช้อนโต๊ะ", "centong" to "ทัพพี", "gelas" to "แก้ว",
    ),
    Bahasa.TR to nama(
        "gram" to "g", "ml" to "ml", "kg" to "kg", "liter" to "litre", "pak" to "paket", "botol" to "şişe", "kotak" to "kutu", "butir" to "adet",
        "buah" to "adet", "potong" to "parça", "lembar" to "yaprak", "ikat" to "demet", "set" to "takım", "bak" to "kova", "kaleng" to "teneke",
        "porsi" to "porsiyon", "bahan" to "malzeme", "sendok teh" to "çay kaşığı", "sendok makan" to "yemek kaşığı", "centong" to "kepçe", "gelas" to "bardak",
    ),
    Bahasa.AR to nama(
        "gram" to "جرام", "ml" to "مل", "kg" to "كجم", "liter" to "لتر", "pak" to "عبوة|عبوات|عبوة", "botol" to "زجاجة|زجاجات|زجاجة",
        "kotak" to "كرتونة|كراتين|كرتونة", "butir" to "حبة|حبات|حبة", "buah" to "حبة|حبات|حبة", "potong" to "قطعة|قطع|قطعة",
        "lembar" to "ورقة|أوراق|ورقة", "ikat" to "حزمة|حزم|حزمة", "set" to "طقم|أطقم|طقمًا", "bak" to "دلو|دلاء|دلوًا", "kaleng" to "علبة|علب|علبة",
        "porsi" to "حصة|حصص|حصة", "bahan" to "مكون|مكونات|مكونًا", "sendok teh" to "ملعقة صغيرة|ملاعق صغيرة|ملعقة صغيرة",
        "sendok makan" to "ملعقة كبيرة|ملاعق كبيرة|ملعقة كبيرة", "centong" to "مغرفة|مغارف|مغرفة", "gelas" to "كوب|أكواب|كوبًا",
    ),
)

/** Sebutan lain yang lazim diketik, di luar yang ditampilkan. */
private val SEBUTAN_LAIN: Map<Bahasa, Map<String, String>> = mapOf(
    Bahasa.EN to mapOf("litre" to "liter", "litres" to "liter", "liters" to "liter", "grams" to "gram", "kilos" to "kg"),
    Bahasa.ES to mapOf("litro" to "liter", "litros" to "liter", "gramos" to "gram", "kilo" to "kg", "kilos" to "kg"),
    Bahasa.PT to mapOf("litro" to "liter", "litros" to "liter", "gramas" to "gram", "quilo" to "kg", "quilos" to "kg"),
    Bahasa.TH to mapOf("กิโล" to "kg", "กิโลกรัม" to "kg", "มิลลิลิตร" to "ml"),
    Bahasa.AR to mapOf("غرام" to "gram", "كيلو" to "kg", "ملليلتر" to "ml"),
)

/** Satuan yang ditulis dalam bahasa aplikasi dikembalikan ke kodenya, supaya "bottle" dan "botol" tidak menjadi dua satuan. */
private val KODE: Map<Bahasa, Map<String, String>> = SATUAN.mapValues { (b, isi) ->
    val hasil = HashMap<String, String>()
    // Dua kode bisa bernama sama ("pc"); yang lebih dulu di daftar yang dipakai.
    isi.forEach { (kode, bentuk) -> bentuk.forEach { hasil.putIfAbsent(it.lowercase(), kode) } }
    SEBUTAN_LAIN[b].orEmpty().forEach { (sebutan, kode) -> hasil.putIfAbsent(sebutan, kode) }
    hasil
}

internal fun kodeSatuan(teks: String): String? = KODE.getValue(bahasa)[teks]

/** "botol" → "bottle" atau "bottles" menurut [banyak]. Satuan buatan sendiri tampil seperti yang ditulis pengguna. */
fun satuanTampil(kode: String, banyak: Double = 1.0): String =
    SATUAN.getValue(bahasa)[kode]?.let { it.getOrNull(bentuk(bahasa, banyak)) ?: it.first() } ?: kode

/** Kemasan dan isinya, sudah diterjemahkan: "kotak 1 liter", atau "carton (1 L)" di bahasa yang tidak menyambungnya begitu saja. */
fun kemasanBerisi(kemasan: String, isi: String): String =
    if (bahasa == Bahasa.ID || bahasa == Bahasa.MS) "${satuanTampil(kemasan)} $isi" else "${satuanTampil(kemasan)} ($isi)"

/** Huruf kecil menurut bahasa aplikasi, untuk teks yang tampil: "İkram" menjadi "ikram" di bahasa Turki. Kunci pencocokan tetap memakai lowercase(). */
fun String.hurufKecil(): String = lowercase(Locale.forLanguageTag(bahasa.tag))

/** "ıslak" → "Islak", dan "islak" → "İslak" di bahasa Turki. */
fun String.awalBesar(): String = Locale.forLanguageTag(bahasa.tag).let { l -> replaceFirstChar { it.titlecase(l) } }

/** Kebalikannya, untuk nama di tengah kalimat. */
fun String.awalKecil(): String = Locale.forLanguageTag(bahasa.tag).let { l -> replaceFirstChar { it.lowercase(l) } }
