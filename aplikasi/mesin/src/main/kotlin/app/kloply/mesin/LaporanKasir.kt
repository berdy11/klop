package app.kloply.mesin

import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.math.abs
import kotlin.math.roundToLong

/** Isi kolom yang dikenali di laporan kasir. */
enum class Kolom { MENU, VARIAN, JUMLAH, KEMBALI, HARGA, NILAI, TANGGAL, JAM, KEJADIAN, KELOMPOK, EKSTRA }

/** Nama kolom dalam bahasa lain [D], diturunkan dari istilah umum aplikasi kasir dan belum dicek penutur asli. Yang tidak dikenal ditanyakan. */
private val NAMA_KOLOM_LAIN: Map<Kolom, List<String>> = mapOf(
    Kolom.MENU to listOf("produto", "nome do produto", "producto", "nombre del producto", "artículo", "descripción", "tên món", "tên mặt hàng", "tên sản phẩm", "tên hàng", "sản phẩm", "món", "mặt hàng", "ürün", "ürün adı", "menü", "ชื่อสินค้า", "สินค้า", "ชื่อเมนู", "เมนู", "รายการ", "المنتج", "اسم المنتج", "الصنف", "اسم الصنف", "nama hidangan"),
    Kolom.VARIAN to listOf("variação", "variante", "varyant", "phân loại", "ตัวเลือก", "الخيار", "size"),
    Kolom.EKSTRA to listOf("adicionais", "adicional", "complementos", "modificadores", "ekstralar"),
    Kolom.JUMLAH to listOf("quantidade", "qtd", "qtde", "quantidade vendida", "cantidad", "cant", "cantidad vendida", "unidades vendidas", "số lượng", "số lượng bán", "sl", "sl bán", "adet", "miktar", "satılan adet", "satış adedi", "จำนวน", "จำนวนที่ขาย", "จํานวน", "الكمية", "الكمية المباعة", "كمية", "kuantiti", "net quantity", "count"),
    Kolom.KEMBALI to listOf("iade adedi", "quantidade devolvida", "cantidad devuelta", "refunded quantity", "số lượng trả"),
    Kolom.HARGA to listOf("preço", "preço unitário", "valor unitário", "precio", "precio unitario", "đơn giá", "giá bán", "giá", "fiyat", "birim fiyat", "satış fiyatı", "ราคา", "ราคาต่อหน่วย", "السعر", "سعر الوحدة"),
    Kolom.NILAI to listOf("net sales", "amount", "valor", "valor total", "faturamento", "importe", "monto", "ventas", "ventas brutas", "thành tiền", "doanh thu", "tutar", "toplam tutar", "ciro", "toplam", "ยอดขาย", "จำนวนเงิน", "รวม", "المبلغ", "الإجمالي", "المبيعات", "jualan", "jumlah jualan", "amaun"),
    Kolom.TANGGAL to listOf("data", "data da venda", "fecha", "fecha de venta", "ngày", "ngày bán", "tarih", "วันที่", "التاريخ", "تاريخ", "tarikh"),
    Kolom.JAM to listOf("hora", "giờ", "saat", "เวลา", "الوقت", "masa"),
    Kolom.KEJADIAN to listOf("estado", "situação", "trạng thái", "durum", "สถานะ", "الحالة"),
    Kolom.KELOMPOK to listOf("categoria", "categoría", "nhóm hàng", "danh mục", "kategorisi", "หมวดหมู่", "الفئة", "القسم", "kategori hidangan"),
)

/**
 * Nama kolom yang lazim, dari yang paling jelas. Sumbernya laporan Moka, Majoo, Pawoon, ESB, Kasir Pintar, iSeller, dan Loyverse
 * (riset ekspor kasir §2b dan §3), ditambah nama yang wajar di tabel buatan sendiri [D].
 */
private val NAMA_KOLOM: Map<Kolom, List<String>> = mapOf(
    Kolom.MENU to listOf(
        "nama menu", "menu", "menu name", "nama produk", "produk", "product", "product name", "product title", "nama item", "items", "item", "item name",
        "nama barang", "barang", "nama", "name", "makanan minuman",
    ),
    Kolom.VARIAN to listOf("variant", "varian", "variant title", "variant name", "nama varian", "ukuran"),
    Kolom.JUMLAH to listOf(
        "jumlah terjual", "qty terjual", "terjual", "items sold", "item sold", "unit sold", "units sold", "quantity sold", "qty sold", "sold", "total terjual",
        "quantity", "qty", "kuantitas", "laku", "porsi", "jumlah porsi", "jumlah item", "jumlah produk", "jumlah barang", "jml", "pcs", "jumlah",
    ),
    Kolom.KEMBALI to listOf(
        "jumlah refund", "qty refund", "refund qty", "items refunded", "item refunded", "quantity refunded", "jumlah retur", "qty retur", "void qty", "qty void",
        "jumlah void", "cancel qty", "jumlah batal",
    ),
    Kolom.HARGA to listOf("harga jual", "harga satuan", "unit price", "harga", "price", "item price"),
    Kolom.NILAI to listOf("gross sales", "penjualan kotor", "subtotal", "sub total", "total penjualan", "penjualan", "total harga", "total"),
    Kolom.TANGGAL to listOf(
        "tanggal transaksi", "tanggal", "sales date", "transaction date", "date", "timestamp", "waktu transaksi", "order date", "tgl", "tanggal waktu", "created at",
        "waktu", "order time",
    ),
    // Moka "Modifier Applied", Pawoon "Nama Opsi Tambahan", Majoo "EKSTRA" (riset ekspor kasir §2b).
    Kolom.EKSTRA to listOf(
        "modifier applied", "modifiers applied", "modifier", "modifiers", "nama opsi tambahan", "opsi tambahan", "ekstra", "extra", "extras", "add on", "add ons",
        "addon", "addons", "topping", "toppings", "tambahan",
    ),
    Kolom.JAM to listOf("time", "jam", "waktu", "order time", "jam transaksi"),
    Kolom.KEJADIAN to listOf("event type", "status", "status transaksi", "status pesanan", "tipe transaksi"),
    Kolom.KELOMPOK to listOf("menu category", "category", "kategori", "kategori produk", "kategori menu", "kelompok", "kategori barang"),
)

private val POLA_TOTAL = Regex("^(?:grand\\s*total|sub\\s*total|total|jumlah|total keseluruhan|(?:genel |ara )?toplam|tổng(?: cộng)?|รวม(?:ทั้งหมด|ทั้งสิ้น)?|ยอดรวม|المجموع|الإجمالي|الاجمالي)(?![\\p{L}\\p{M}\\d]).*", RegexOption.IGNORE_CASE)
private val POLA_REFUND_NAMA = Regex("^(?:full|partial)\\s+refund\\s+for\\s*:?\\s*", RegexOption.IGNORE_CASE)
private val POLA_REFUND = Regex("refund|retur|dikembalikan|iade|devol|devuel|reembols|trả hàng|hoàn tiền|คืนเงิน|استرداد|مرتجع", RegexOption.IGNORE_CASE)
private val POLA_BATAL = Regex("void|batal|cancel|iptal|anulad|hủy|ยกเลิก|ملغ", RegexOption.IGNORE_CASE)
/** Pilihan yang tidak menambah bahan, misalnya "Less sugar", "50%", "Iced", atau "16 oz" [D]. */
private val POLA_BUKAN_EKSTRA = Regex(
    "(?:less|no|non|tanpa|sedikit|kurang|normal|regular|reguler)\\b.*|hot|iced?|cold|panas|dingin|standard?|standar|-+|\\d+\\s*(?:%|oz|ml|cc)?|.*\\d\\s*%.*", RegexOption.IGNORE_CASE,
)
private val POLA_KALI_EKSTRA = Regex("^\\d+\\s*[x×]\\s*|\\s*(?:\\(\\d+\\)|[x×]\\s*\\d+)$", RegexOption.IGNORE_CASE)
private val VARIAN_BIASA = setOf("", "-", "regular", "reguler", "default", "tanpa varian")

/** Baris judul laporan dicari sampai sini; ada laporan yang judulnya baru di baris ke-13 (riset ekspor kasir §4). */
private const val CARI_JUDUL = 40

private fun rapi(k: Kotak?): String = when (k) {
    null -> ""
    is Kotak.Teks -> rapi(k.isi)
    is Kotak.Angka -> angka(k.isi, g = Negara.INDONESIA)
    is Kotak.Waktu -> k.isi.toString()
}

/** Titik gabungan "İ" dibuang, supaya "MİKTAR" sama dengan "miktar". */
private fun rapi(t: String): String =
    t.lowercase().filter { it != '\u0307' }.replace('ı', 'i').map { if (it.isLetterOrDigit()) it else ' ' }.joinToString("").replace(Regex("\\s+"), " ").trim()

private fun tulis(k: Kotak?): String = when (k) {
    null -> ""
    is Kotak.Teks -> k.isi
    is Kotak.Angka -> angka(k.isi)
    is Kotak.Waktu -> k.isi.toString()
}

/**
 * Tanda desimal satu kolom, dari semua isinya: dua tanda berarti yang terakhir desimalnya, tanda yang berulang berarti pemisah ribuan, dan
 * yang tidak diikuti tepat tiga angka berarti desimal. Null bila tidak ada buktinya; "12.500" lalu dibaca menurut jumlah sen mata uangnya.
 */
internal fun desimalKolom(isi: Iterable<Kotak?>): Char? = isi.firstNotNullOfOrNull { k ->
    val t = (k as? Kotak.Teks)?.isi?.let { tanpaLambang(angkaLatin(it)) }?.takeIf { s -> s.any { it.isDigit() } && s.none { it.isLetter() } } ?: return@firstNotNullOfOrNull null
    val tanda = t.filter { it == '.' || it == ',' }
    val belakang = t.substringAfterLast(tanda.lastOrNull() ?: return@firstNotNullOfOrNull null).takeWhile { it.isDigit() }
    when {
        tanda.toSet().size == 2 -> tanda.last()
        tanda.length > 1 -> if (tanda[0] == '.') ',' else '.'
        belakang.isNotEmpty() && belakang.length != 3 -> tanda[0]
        else -> null
    }
}

/** Tiga angka di belakang satu tanda berarti ribuan, kecuali di mata uang yang sennya memang tiga angka (12.500 dinar Kuwait). */
internal fun uangBerkas(k: Kotak?, desimal: Char?): Double? =
    angkaBerkas(k, desimal ?: negara.tandaDesimal.takeIf { negara.mataUang.desimal == 3 })

/** Angka di file bisa memakai titik atau koma sebagai desimal; yang terakhir muncul dianggap desimalnya, kecuali [desimal] sudah diketahui. */
internal fun angkaBerkas(k: Kotak?, desimal: Char? = null): Double? = when (k) {
    null, is Kotak.Waktu -> null
    is Kotak.Angka -> k.isi
    is Kotak.Teks -> {
        var t = tanpaLambang(angkaLatin(k.isi)).filterNot { it.isWhitespace() || it == '\'' || it == '’' }.removeSuffix(",-")
        val minus = t.startsWith("-") || t.startsWith("−") || t.startsWith("(") && t.endsWith(")")
        t = t.trim('-', '−', '(', ')')
        val titik = t.lastIndexOf('.')
        val koma = t.lastIndexOf(',')
        val baku = when {
            t.isEmpty() || t.any { it !in "0123456789.," } -> null
            desimal != null && t.count { it == desimal } <= 1 && t.substringAfterLast(desimal, "").none { it == '.' || it == ',' } ->
                t.filter { it.isDigit() || it == desimal }.replace(',', '.')
            titik >= 0 && koma >= 0 -> if (titik > koma) t.replace(",", "") else t.replace(".", "").replace(',', '.')
            Regex("\\d{1,3}([.,]\\d{3})+").matches(t) -> t.filter { it.isDigit() }
            else -> t.replace(',', '.')
        }
        baku?.toDoubleOrNull()?.let { if (minus) -it else it }
    }
}

/**
 * Laporan yang kolomnya sudah dikenali. [ragu] berisi kolom yang mungkin jumlah terjual; bila lebih dari satu, pengguna
 * ditanya sekali dan jawabannya diingat menurut [sidik].
 */
class LaporanKasir internal constructor(
    private val lembar: Lembaran,
    /** Baris nama kolom; -1 bila tabelnya tanpa nama kolom. */
    private val judul: Int,
    private val peta: Map<Kolom, Int>,
    val ragu: List<Int>,
    /** Nama kolomnya dikenal dan kolom jumlahnya hanya satu, jadi tidak perlu ditanyakan. */
    val yakin: Boolean = false,
) {
    val nama get() = lembar.nama
    val kolomJumlah: Int? get() = peta[Kolom.JUMLAH]

    /** Sama untuk setiap laporan dari kasir yang sama. */
    val sidik: String get() = if (judul < 0) "tanpa judul:${lembar.baris.maxOf { it.size }}" else sidikBaris(lembar.baris[judul])

    /** Nama kolom, atau null bila tabelnya tanpa nama kolom. */
    fun namaKolom(i: Int): String? = lembar.baris.getOrNull(judul)?.getOrNull(i)?.let(::tulis)?.takeIf { it.isNotBlank() }

    /** Tiga menu pertama dengan isi [ragu], untuk pertanyaan kolom. */
    fun contoh(): List<Pair<String, List<String>>> = isi().take(3).map { b -> tulis(b.getOrNull(peta.getValue(Kolom.MENU))) to ragu.map { tulis(b.getOrNull(it)) } }.toList()

    fun pilihJumlah(kolom: Int) = LaporanKasir(lembar, judul, peta + (Kolom.JUMLAH to kolom), listOf(kolom))

    private fun isi() = lembar.baris.asSequence().drop(judul + 1).filter { b ->
        tulis(b.getOrNull(peta.getValue(Kolom.MENU))).let { it.isNotBlank() && !POLA_TOTAL.matches(it) }
    }

    /** Laporan per transaksi memuat tanggal di setiap baris; rekap per produk tidak. */
    val bertanggal: Boolean get() = Kolom.TANGGAL in peta

    /** [urutan]: jawaban pengguna bila tanggalnya bisa dibaca dua cara; true berarti bulan di depan. */
    fun baca(hariIni: LocalDate, urutan: Boolean? = null): HasilKasir {
        val urut = peta[Kolom.TANGGAL]?.let { k -> urutanTanggal(isi().map { b -> (b.getOrNull(k) as? Kotak.Teks)?.isi.orEmpty() }.filter { it.isNotEmpty() }.toList(), hariIni, urutan) }
        val bulanDulu = urut?.bulanDulu ?: false
        val pecah = negara.mataUang.pecah
        fun desimal(k: Kolom) = peta[k]?.let { i -> desimalKolom(isi().map { it.getOrNull(i) }.asIterable()) }
        val desimalHarga = desimal(Kolom.HARGA)
        val desimalNilai = desimal(Kolom.NILAI)
        val kolomJumlah = peta.getValue(Kolom.JUMLAH)
        val gabung = LinkedHashMap<Pair<String, LocalDate?>, JualTerbaca>()
        val harga = HashMap<String, HashMap<Long, Int>>()
        val sisa = ArrayList<String>()
        var berjam = false
        val ekstra = LinkedHashMap<Pair<String, LocalDate?>, JualTerbaca>()
        isi().forEach { b ->
            fun sel(k: Kolom) = peta[k]?.let(b::getOrNull)
            var nama = tulis(sel(Kolom.MENU)).trim()
            val jumlah = angkaBerkas(b.getOrNull(kolomJumlah))
            if (jumlah == null || abs(jumlah) >= 1e9) {
                if (sisa.size < 200) sisa += nama
                return@forEach
            }
            val kejadian = tulis(sel(Kolom.KEJADIAN))
            val refund = jumlah < 0 || POLA_REFUND.containsMatchIn(kejadian) || POLA_REFUND_NAMA.containsMatchIn(nama)
            val batal = !refund && POLA_BATAL.containsMatchIn(kejadian)
            nama = POLA_REFUND_NAMA.replace(nama, "")
            tulis(sel(Kolom.VARIAN)).trim().let { v -> if (v.lowercase() !in VARIAN_BIASA && !nama.contains(v, ignoreCase = true)) nama = "$nama ($v)" }
            val saat = waktu(sel(Kolom.TANGGAL), sel(Kolom.JAM), bulanDulu)
            if (saat?.second == true) berjam = true
            val hari = saat?.first
            val n = abs(jumlah).roundToLong()
            val kembali = (angkaBerkas(sel(Kolom.KEMBALI))?.let { abs(it).roundToLong() } ?: 0) + if (refund || batal) n else 0
            // Pesanan yang batal pernah masuk sebagai penjualan; barisnya hanya satu.
            val terjual = if (refund) 0 else n
            if (terjual > 0 && !batal) tulis(sel(Kolom.EKSTRA)).split(',', ';', '|', '\n').map { POLA_KALI_EKSTRA.replace(it.trim(), "").trim() }
                .filter { it.any(Char::isLetter) && !POLA_BUKAN_EKSTRA.matches(it) && !nama.contains(it, ignoreCase = true) }.distinctBy(::kunciKasir)
                .forEach { x -> ekstra.merge(kunciKasir(x) to hari, JualTerbaca(x, terjual, hari)) { p, q -> p.copy(jumlah = p.jumlah + q.jumlah) } }
            val per = (uangBerkas(sel(Kolom.HARGA), desimalHarga) ?: uangBerkas(sel(Kolom.NILAI), desimalNilai)?.takeIf { n > 0 }?.div(n))?.times(pecah)
            val kunci = kunciKasir(nama)
            if (!refund && per != null && per >= negara.mataUang.terkecil) harga.getOrPut(kunci) { HashMap() }.merge(per.roundToLong(), 1, Int::plus)
            val lama = gabung[kunci to hari]
            gabung[kunci to hari] = lama?.copy(jumlah = lama.jumlah + terjual, kembali = lama.kembali + kembali)
                ?: JualTerbaca(nama, terjual, hari, kembali, kelompok = tulis(sel(Kolom.KELOMPOK)).trim().takeIf { it.isNotEmpty() })
        }
        val baris = gabung.map { (k, b) -> b.copy(harga = harga[k.first]?.maxByOrNull { it.value }?.key) }.filter { it.jumlah > 0 || it.kembali > 0 }
        val hari = baris.mapNotNull { it.tanggal }
        val (rentang, ragu) = if (hari.isNotEmpty()) Rentang(hari.min(), hari.max()) to urut?.tanyakan { baca(hariIni, it) } else periodeTertulis(hariIni, urutan)
        return HasilKasir(baris, sisa, rentang, hari.isNotEmpty(), berjam, bedaTotal(kolomJumlah, baris), raguTanggal = ragu, ekstra = ekstra.values.toList())
    }

    /** Tanggal penjualan dan apakah jamnya tertulis. Yang lewat tengah malam masih penjualan hari sebelumnya. */
    private fun waktu(t: Kotak?, j: Kotak?, bulanDulu: Boolean): Pair<LocalDate, Boolean>? {
        val hari = when (t) {
            is Kotak.Waktu -> t.isi.toLocalDate()
            is Kotak.Angka -> (waktuExcel(t.isi, false) as? Kotak.Waktu)?.isi?.toLocalDate()?.takeIf { it.year in 2015..2099 }
            is Kotak.Teks -> cariTanggal(t.isi, bulanDulu).firstOrNull()
            null -> null
        } ?: return null
        val jam = when {
            j is Kotak.Teks -> cariJam(j.isi)
            j is Kotak.Waktu -> j.isi.toLocalTime()
            j is Kotak.Angka && j.isi in 0.0..1.0 -> java.time.LocalTime.ofSecondOfDay((j.isi * 86_399).toLong())
            t is Kotak.Waktu -> t.isi.toLocalTime().takeIf { it.toSecondOfDay() != 0 }
            t is Kotak.Teks -> cariJam(t.isi)
            else -> null
        }
        return if (jam == null) hari to false else tanggalJual(LocalDateTime.of(hari, jam)) to true
    }

    /** Rekap menulis tanggalnya di atas tabel atau di nama filenya. */
    private fun periodeTertulis(hariIni: LocalDate, urutan: Boolean?): Pair<Rentang?, TanggalRagu<HasilKasir>?> {
        val atas = lembar.baris.take(maxOf(judul, 0)).joinToString("\n") { b -> b.joinToString(" ") { tulis(it) } }
        return listOf(atas, lembar.nama.replace('_', ' ')).firstNotNullOfOrNull { t ->
            val urut = urutanTanggal(listOf(t), hariIni, urutan)
            val ada = cariTanggal(t, urut.bulanDulu).filter { it <= hariIni.plusDays(1) }
            if (ada.isEmpty()) null else Rentang(ada.min(), ada.max()).takeIf { it.lama <= 366 }?.let { it to urut.tanyakan { x -> baca(hariIni, x) } }
        } ?: (null to null)
    }

    /** Total di file dan jumlah yang terbaca, hanya bila berbeda. */
    private fun bedaTotal(kolom: Int, baris: List<JualTerbaca>): Pair<Long, Long>? {
        val total = lembar.baris.drop(judul + 1).lastOrNull { b -> b.take(kolom).any { POLA_TOTAL.matches(tulis(it).trim()) } }
            ?.let { angkaBerkas(it.getOrNull(kolom)) }?.roundToLong() ?: return null
        val terbaca = baris.sumOf { it.jumlah }
        return if (total == terbaca || total == terbaca - baris.sumOf { it.kembali }) null else total to terbaca
    }
}

class HasilKasir(
    val baris: List<JualTerbaca>,
    val sisa: List<String>,
    /** Null bila laporannya tidak menulis tanggal sama sekali. */
    val rentang: Rentang?,
    val perHari: Boolean,
    val berjam: Boolean,
    val bedaTotal: Pair<Long, Long>?,
    val raguTanggal: TanggalRagu<HasilKasir>? = null,
    /** Tambahan menu seperti "Extra shot" dan banyaknya. Bukan menu yang terjual, jadi tidak ada di [baris] (01_mekanisme.md §5). */
    val ekstra: List<JualTerbaca> = emptyList(),
) {
    val porsi get() = baris.sumOf { it.jumlah }
    val kembali get() = baris.sumOf { it.kembali }
}

/** Lebih dari satu berarti penjualannya terbagi, misalnya satu lembar per hari. */
fun banyakLaporan(lembar: List<Lembaran>): Int = lembar.count { l -> kenali(l)?.second?.kolomJumlah != null }

/** Sama untuk setiap laporan yang nama kolomnya sama. */
fun sidikBaris(b: List<Kotak?>): String = b.joinToString("|") { rapi(it) }

/** Lembar yang paling jelas berisi penjualan per menu, atau null bila tidak ada yang bisa dikenali. */
fun kenaliLaporan(lembar: List<Lembaran>): LaporanKasir? =
    lembar.mapNotNull { l -> kenali(l) }.maxByOrNull { (nilai, _) -> nilai }?.second

private fun kenali(l: Lembaran): Pair<Int, LaporanKasir>? {
    var terbaik: Pair<Int, LaporanKasir>? = null
    for (i in 0 until minOf(CARI_JUDUL, l.baris.size)) {
        val peta = petakan(l.baris[i])
        if (Kolom.MENU !in peta || peta.size < 2) continue
        val calon = calonJumlah(l, i, peta)
        if (calon.isEmpty()) continue
        val nilai = peta.size * 10 + (if (Kolom.JUMLAH in peta) 50 else 0) + minOf(l.baris.size - i, 40)
        if (terbaik == null || nilai > terbaik.first) {
            val pilih = calon.first()
            terbaik = nilai to LaporanKasir(l, i, peta + (Kolom.JUMLAH to pilih) - Kolom.entries.filter { k -> k != Kolom.JUMLAH && peta[k] == pilih }.toSet(), calon, calon.size == 1 && peta[Kolom.JUMLAH] == pilih)
        }
    }
    return terbaik ?: tanpaJudul(l)
}

/** Satu kolom hanya punya satu arti; nama yang persis sama didahulukan dari yang hanya mengandung katanya. */
private fun petakan(baris: List<Kotak?>): Map<Kolom, Int> {
    val nama = baris.map { if (it is Kotak.Teks) rapi(it) else "" }
    val peta = LinkedHashMap<Kolom, Int>()
    Kolom.entries.forEach { k ->
        (NAMA_KOLOM.getValue(k) + NAMA_KOLOM_LAIN.getValue(k).map(::rapi)).firstNotNullOfOrNull { n -> nama.indices.firstOrNull { nama[it] == n && it !in peta.values } }?.let { peta[k] = it }
    }
    if (Kolom.JUMLAH !in peta) {
        nama.indices.firstOrNull { i -> i !in peta.values && nama[i].split(' ').any { it == "qty" || it == "terjual" || it == "quantity" } && "refund" !in nama[i] }
            ?.let { peta[Kolom.JUMLAH] = it }
    }
    return peta
}

private val JUDUL_MENDUA = setOf("jumlah", "jml", "total terjual", rapi("จำนวน"))

/** Kolom yang isinya wajar sebagai jumlah porsi, yang paling mungkin di depan. */
private fun calonJumlah(l: Lembaran, judul: Int, peta: Map<Kolom, Int>): List<Int> {
    val isi = l.baris.asSequence().drop(judul + 1).filter { b -> tulis(b.getOrNull(peta.getValue(Kolom.MENU))).let { it.isNotBlank() && !POLA_TOTAL.matches(it) } }.take(300).toList()
    if (isi.isEmpty()) return emptyList()
    /** Kolom "Jumlah" di tabel buatan sendiri sering berisi rupiah; "Terjual" dan "Qty" tidak. */
    fun batas(k: Int) = if (k != peta[Kolom.JUMLAH] || rapi(l.baris[judul].getOrNull(k)) in JUDUL_MENDUA) 1_000 else 100_000

    fun wajar(k: Int): Boolean {
        val angka = isi.mapNotNull { angkaBerkas(it.getOrNull(k)) }
        if (angka.size * 2 < isi.size || angka.any { it % 1 != 0.0 }) return false
        // "36.00" di kolom yang namanya tidak jelas adalah uang, walau nilainya bulat.
        if (batas(k) == 1_000 && desimalKolom(isi.map { it.getOrNull(k) }).let { d -> d != null && negara.mataUang.desimal > 0 && isi.count { (it.getOrNull(k) as? Kotak.Teks)?.isi?.contains(Regex("\\$d\\d{2}(?!\\d)")) == true } * 2 > isi.size }) return false
        return angka.map(::abs).sorted()[(angka.size - 1) / 2] < batas(k)
    }
    val pasti = peta[Kolom.JUMLAH]
    val lain = (0 until isi.maxOf { it.size }).filter { k -> k != pasti && k !in peta.values && wajar(k) }
    if (pasti != null && wajar(pasti)) return listOf(pasti)
    // Nomor urut (1, 2, 3, …) bukan jumlah terjual.
    return lain.filterNot { k -> isi.take(20).mapIndexed { i, b -> angkaBerkas(b.getOrNull(k)) == i + 1.0 }.all { it } && isi.size > 2 }
}

/** Tabel buatan sendiri tanpa nama kolom: kolom tulisan pertama adalah menunya. */
private fun tanpaJudul(l: Lembaran): Pair<Int, LaporanKasir>? {
    val lebar = l.baris.maxOfOrNull { it.size } ?: return null
    val menu = (0 until lebar).firstOrNull { k -> l.baris.count { it.getOrNull(k).let { s -> s is Kotak.Teks && angkaBerkas(s) == null } } * 2 >= l.baris.size } ?: return null
    // Baris pertama tanpa angka adalah nama kolom yang tidak dikenal.
    val judul = if (l.baris.size > 1 && l.baris[0].none { angkaBerkas(it) != null } && l.baris[1].any { angkaBerkas(it) != null }) 0 else -1
    val peta = mapOf(Kolom.MENU to menu)
    val calon = calonJumlah(l, judul, peta)
    return if (calon.isEmpty()) null else l.baris.size.coerceAtMost(9) to LaporanKasir(l, judul, peta + (Kolom.JUMLAH to calon.first()), calon)
}
