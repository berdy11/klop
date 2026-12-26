package app.kloply.mesin

import java.time.LocalDate
import kotlin.math.abs

/** Satu kata yang terbaca di foto. [yakin] 0–100 dan [baris] menurut pembacanya; letaknya dalam titik gambar. */
class KataFoto(val teks: String, val yakin: Float, val kiri: Int, val atas: Int, val kanan: Int, val bawah: Int, val baris: Int) {
    internal val x get() = (kiri + kanan) / 2.0
    internal val y get() = (atas + bawah) / 2.0
    internal val tinggi get() = bawah - atas
}

/** Bagian foto yang ditunjukkan di samping angka yang terbaca: sekitar angkanya, atau selebar tulisannya bila angkanya tidak ditemukan. */
data class Letak(val kiri: Int, val atas: Int, val kanan: Int, val bawah: Int)

/**
 * Di bawah ini fotonya ditolak, dan di bawah [YAKIN_ANGKA] angkanya ditandai supaya dicek [D]. Diukur 25 Des 2026 dengan
 * gambar tiruan, bukan foto kasir sungguhan: foto yang angkanya salah tanpa tanda selalu di bawah 75, dan angka yang salah
 * di foto yang lebih jelas paling tinggi 82. Perlu diukur ulang dengan foto dari kafe.
 */
private const val YAKIN_FOTO = 75.0
internal const val YAKIN_ANGKA = 85f

/** Banyaknya angka terbaca sebelum letak kolomnya dipercaya [D]. */
private const val MIN_SEKOLOM = 3


private val POLA_ANGKA_SENDIRI = Regex("(?:(?:qty|jumlah|terjual)\\b[\\s:]*)?x?\\s*(\\d{1,4})\\s*(?:x|terjual|porsi|pcs|item|produk|cup|gelas)?", RegexOption.IGNORE_CASE)
private val POLA_TOTAL = Regex("^(?:(?:grand\\s*)?total|(?:genel )?toplam|tổng(?: cộng)?|รวม|المجموع|الإجمالي)(?:\\s+(?:item|porsi|qty|produk|terjual|menu|jumlah))*[\\s:=]+(\\d{1,5})(?![\\d.,]*\\d)", RegexOption.IGNORE_CASE)
private val POLA_JAM_HP = Regex("\\d{1,2}[.:]\\d{2}")
private val POLA_MIRIP_ANGKA = Regex("[\\dOoIl|]+[xX×]?")

/**
 * Membaca laporan penjualan per menu dari kata-kata di foto. Null bila fotonya kurang jelas untuk dipercaya.
 * Tanggalnya hanya usulan di [HasilBaca.rentang], karena satu angka yang salah terbaca bisa memindahkan harinya.
 * [adaMenu] menandai nama yang memang menu walau angkanya tidak terbaca, supaya barisnya tidak hilang.
 */
fun bacaFoto(kata: List<KataFoto>, hariIni: LocalDate, adaMenu: (String) -> Boolean = { false }): HasilBaca? {
    val isi = kata.filter { k -> k.teks.any { it.isLetterOrDigit() } }
    if (isi.isEmpty() || isi.map { it.yakin.toDouble() }.average() < YAKIN_FOTO) return null

    val baris = ArrayList<JualTerbaca>()
    val sisa = ArrayList<Sisa>()
    val angkaTerbaca = ArrayList<KataFoto>()
    val tanggal = ArrayList<LocalDate>()
    var total: Long? = null
    // Sebagian aplikasi kasir menulis jumlahnya di bawah nama menu.
    var nama: Pair<String, List<KataFoto>>? = null
    var setelahMenu = false
    val tepiKiri = isi.minOf { it.kiri }
    val tepiKanan = isi.maxOf { it.kanan }

    fun selebar(b: List<KataFoto>) = Letak(tepiKiri, b.minOf { it.atas }, tepiKanan, b.maxOf { it.bawah })

    fun lepas() {
        val (teks, letak) = nama ?: return
        nama = null
        if (adaMenu(teks) && baris.none { kunciKasir(it.nama) == kunciKasir(teks) }) baris += JualTerbaca(teks, 0, ragu = Ragu.TakTerbaca, letak = selebar(letak))
        else sisa += Sisa(teks, letak)
    }

    fun tambah(j: JualTerbaca, b: List<KataFoto>) {
        val angka = b.lastOrNull { k -> angkaRapi(k.teks).filter { it.isDigit() } == j.jumlah.toString() }
        angka?.let(angkaTerbaca::add)
        val samar = angka == null || angka.yakin < YAKIN_ANGKA || angkaRapi(angka.teks) != angka.teks
        val ragu = if (samar && j.ragu !is Ragu.Dibulatkan) Ragu.KurangJelas else j.ragu
        val baru = j.copy(ragu = ragu, letak = angka?.sekitar(tepiKiri, tepiKanan) ?: selebar(b))
        val ada = baris.indexOfFirst { kunciKasir(it.nama) == kunciKasir(j.nama) }
        if (ada < 0) baris += baru else baris[ada] = baris[ada].let { it.copy(jumlah = it.jumlah + j.jumlah, ragu = Ragu.Dijumlahkan) }
        setelahMenu = true
    }

    val barisnya = susunBaris(isi)
    val bulanDulu = urutanTanggal(barisnya.map(::rapikan), hariIni).bulanDulu
    barisnya.forEach { b ->
        val teks = rapikan(b)
        val sebelumnyaMenu = setelahMenu
        setelahMenu = false
        val t = tanggalBaris(teks, hariIni, bulanDulu)
        if (t.isNotEmpty()) { lepas(); tanggal += t; return@forEach }
        POLA_TOTAL.find(teks)?.let { m -> lepas(); total = m.groupValues[1].toLong(); return@forEach }

        val tanpaUang = teks.replace(polaUang(negara), " ").trim()
        if (tanpaUang.none { it.isLetterOrDigit() }) {
            // Omzet menu di atasnya, bukan baris yang tertinggal.
            if (nama == null && !sebelumnyaMenu) sisa += Sisa(teks, b, uang = true)
            setelahMenu = sebelumnyaMenu
            return@forEach
        }
        val sendiri = POLA_ANGKA_SENDIRI.matchEntire(tanpaUang)
        val diAtas = nama
        if (sendiri != null && diAtas != null) {
            val j = satuMenu("${diAtas.first} ${sendiri.groupValues[1]} porsi")
            if (j != null && j.jumlah > 0) { nama = null; tambah(j, diAtas.second + b); return@forEach }
        }
        lepas()
        val j = satuMenu(teks)?.takeIf { it.jumlah > 0 && Regex("\\p{L}{2}").containsMatchIn(it.nama) }
        when {
            j != null -> tambah(j, b)
            teks.count { it.isLetter() } >= 3 && !BUKAN_MENU.containsMatchIn(teks) && teks.none { it.isDigit() } -> nama = teks to b
            else -> sisa += Sisa(teks, b)
        }
    }
    lepas()

    // Angka yang terbaca sebagai huruf, misalnya "41" menjadi "A1": letaknya sekolom dengan angka lain, jadi barisnya
    // ditanyakan dengan potongan fotonya, tidak dianggap bukan menu.
    val tepiAngka = angkaTerbaca.map { it.kanan }.sorted().takeIf { it.size >= MIN_SEKOLOM }?.let { it[it.size / 2] }
    if (tepiAngka != null) {
        sisa.toList().forEachIndexed { i, s ->
            val n = s.namaTanpaAngka(tepiAngka)?.takeIf { n -> !BUKAN_MENU.containsMatchIn(n) && baris.none { kunciKasir(it.nama) == kunciKasir(n) } } ?: return@forEachIndexed
            val tebakan = angkaDariHuruf(s.ujung.teks)
            baris += JualTerbaca(n, tebakan ?: 0, ragu = if (tebakan == null) Ragu.TakTerbaca else Ragu.KurangJelas, letak = s.ujung.sekitar(tepiKiri, tepiKanan))
            sisa -= s
            // Omzetnya di baris berikutnya ikut milik menu ini.
            sisa.filter { it.uang && it.kata.minOf { k -> k.atas } - s.ujung.bawah in -s.ujung.tinggi..s.ujung.tinggi * 2 }.forEach { sisa -= it }
        }
    }

    val terbaca = baris.sumOf { it.jumlah }
    return HasilBaca(
        baris, sisa.map { it.teks },
        if (tanggal.isEmpty() || tanggal.max() > hariIni) null else Rentang(tanggal.min(), tanggal.max()),
        // "Total 10" di bawah sepuluh menu lebih mungkin banyaknya menu, bukan porsi.
        total?.takeIf { it != terbaca && it > baris.size }?.let { it to terbaca },
    )
}

/** Baris yang belum dibaca sebagai penjualan. [uang]: isinya hanya rupiah. */
private class Sisa(val teks: String, val kata: List<KataFoto>, val uang: Boolean = false) {
    val ujung = kata.maxBy { it.kanan }

    /** Nama menunya bila kata paling kanan berada di kolom angka dan mirip angka; null bila bukan. */
    fun namaTanpaAngka(tepiAngka: Int): String? {
        val awal = kata.filter { it !== ujung }
        if (uang || awal.isEmpty() || abs(ujung.kanan - tepiAngka) > ujung.tinggi * 3 / 2) return null
        if (ujung.kiri - awal.maxOf { it.kanan } < ujung.tinggi * 2) return null
        // Judul kolom seperti "Qty" berupa kata; angka yang salah baca tinggal satu atau dua huruf, atau bercampur angka.
        if (ujung.teks.length > 2 && ujung.teks.none { it.isDigit() }) return null
        return rapikan(awal).takeIf { n -> n.count { it.isLetter() } >= 3 }
    }
}

/** Cukup lebar supaya barisnya dikenali, cukup sempit supaya angkanya terlihat besar di layar HP [D]. */
internal fun KataFoto.sekitar(tepiKiri: Int, tepiKanan: Int): Letak {
    val lebar = maxOf(tinggi * 9, kanan - kiri)
    val awal = (kanan - lebar * 2 / 3).coerceAtMost(tepiKanan - lebar).coerceAtLeast(tepiKiri)
    return Letak(awal, atas, maxOf(kanan, awal + lebar), bawah)
}

/** Huruf yang mirip angka di dalam sebuah angka: "4l" menjadi "41". */
internal fun angkaRapi(t: String): String =
    if (t.any { it.isDigit() } && POLA_MIRIP_ANGKA.matches(t)) t.replace('O', '0').replace('o', '0').replace(Regex("[Il|]"), "1") else t

/**
 * Angka yang bentuknya mirip huruf, hanya untuk kata di kolom angka: "A1" menjadi 41. Hasilnya selalu ditandai samar, jadi
 * pengguna memastikannya di samping potongan fotonya. Pasangan hurufnya [D]; "4" menjadi "A" terjadi di uji emulator.
 */
private fun angkaDariHuruf(t: String): Long? =
    t.map { c -> HURUF_MIRIP_ANGKA[c] ?: c }.joinToString("").takeIf { s -> s.length <= 4 && s.all { it in '0'..'9' } }?.toLong()?.takeIf { it > 0 }

private val HURUF_MIRIP_ANGKA = mapOf('A' to '4', 'O' to '0', 'o' to '0', 'I' to '1', 'l' to '1', '|' to '1', 'S' to '5', 's' to '5', 'B' to '8', 'G' to '6', 'Z' to '2', 'z' to '2')

/** Tanggal lengkap di mana pun di barisnya, atau tanggal pendek yang berdiri sendiri. "Ayam 1/2 ekor 12" bukan tanggal. */
internal fun tanggalBaris(teks: String, hariIni: LocalDate, bulanDulu: Boolean = negara.bulanDulu ?: false): List<LocalDate> {
    cariTanggal(teks, bulanDulu).ifEmpty { null }?.let { return it }
    val m = POLA_AWAL_TANGGAL.find(teks) ?: return emptyList()
    return if (teks.substring(m.range.last + 1).none { it.isLetter() }) cariTanggal(teks, bulanDulu, hariIni) else emptyList()
}

/** Jam dan persen baterai di bilah atas HP tidak ikut, huruf yang mirip angka dibetulkan, dan rupiahnya disamakan menjadi 738.000. */
internal fun rapikan(b: List<KataFoto>): String = b.map { it.teks }.filterNot { it.endsWith("%") || POLA_JAM_HP.matches(it) }.joinToString(" ") { angkaRapi(it).replace('|', ' ') }.replace('×', 'x').let(::pemisahRapi)
    .replace(Regex("\\s+"), " ").trim()

/** Spasi di sekitar pemisah ribuan dibuang. Koma yang seharusnya titik hanya dibetulkan bila mata uangnya tanpa sen, jadi tidak mungkin desimal. */
private fun pemisahRapi(t: String): String {
    val r = negara.ribuan
    if (r != '.' && r != ',') return t
    val rapat = t.replace(Regex("(?<=\\d) ?\\$r ?(?=\\d{3}(?!\\d))"), "$r")
    return if (r == '.' && negara.mataUang.desimal == 0) rapat.replace(Regex("(?<=\\d),(?=\\d{3}(?!\\d))"), ".") else rapat
}

private class Lereng(val y: Double, val miring: Double, val lebar: Double)

/**
 * Menyusun kata menjadi baris dari letaknya, dari atas ke bawah. Foto yang diambil agak menyerong membuat garisnya miring
 * berbeda di atas dan di bawah, jadi kemiringannya dihitung sebagai garis lurus menurut tingginya.
 */
internal fun susunBaris(kata: List<KataFoto>): List<List<KataFoto>> {
    if (kata.isEmpty()) return emptyList()
    val tinggi = kata.map { it.tinggi }.sorted()[kata.size / 2].coerceAtLeast(1)
    val tengah = (kata.minOf { it.kiri } + kata.maxOf { it.kanan }) / 2.0
    val lereng = kata.groupBy { it.baris }.values.mapNotNull { b ->
        val a = b.minBy { it.x }
        val z = b.maxBy { it.x }
        val lebar = z.x - a.x
        if (lebar < 4 * tinggi) null else Lereng((a.y + z.y) / 2, (z.y - a.y) / lebar, lebar)
    }.filter { abs(it.miring) < 0.2 }
    val (dasar, tambah) = garisLurus(lereng)
    val urut = kata.map { k ->
        val x = k.x - tengah
        k to (k.y - dasar * x) / (1 + tambah * x)
    }.sortedBy { it.second }
    val baris = ArrayList<ArrayList<Pair<KataFoto, Double>>>()
    urut.forEach { k ->
        val akhir = baris.lastOrNull()
        if (akhir != null && k.second - akhir.sumOf { it.second } / akhir.size <= tinggi * 0.6) akhir += k else baris += arrayListOf(k)
    }
    return baris.map { b -> b.map { it.first }.sortedBy { it.kiri } }
}

/** Kemiringan = dasar + tambah × y, dengan baris yang lebih lebar lebih dipercaya. */
private fun garisLurus(l: List<Lereng>): Pair<Double, Double> {
    if (l.isEmpty()) return 0.0 to 0.0
    val bobot = l.sumOf { it.lebar * it.lebar }
    val y = l.sumOf { it.lebar * it.lebar * it.y } / bobot
    val m = l.sumOf { it.lebar * it.lebar * it.miring } / bobot
    val sebar = l.sumOf { it.lebar * it.lebar * (it.y - y) * (it.y - y) }
    if (l.size < 3 || sebar <= 0) return m to 0.0
    val tambah = l.sumOf { it.lebar * it.lebar * (it.y - y) * (it.miring - m) } / sebar
    return m - tambah * y to tambah
}
