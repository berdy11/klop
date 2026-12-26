package app.kloply.mesin

import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.abs
import kotlin.math.roundToLong

/*
 * Laporan yang bentuknya belum dikenal dibaca dengan bantuan AI (server/baca). Untuk tabel, AI hanya menunjuk letaknya dan
 * angkanya dibaca di sini dari file asli. Untuk catatan dan foto, setiap angka yang ditulis AI dicocokkan dengan aslinya;
 * yang tidak ketemu ditandai supaya dicek pengguna (keputusan pemilik, 26 Des 2026).
 */

/** Banyaknya baris dan huruf yang dikirim [D]: cukup untuk mengenali bentuknya, dan biayanya tetap kecil untuk file besar. */
private const val BARIS_CONTOH = 160
private const val LEMBAR_CONTOH = 40
private const val KOLOM_CONTOH = 60
private const val HURUF_KIRIM = 55_000
private const val BARIS_CATATAN = 400

private val POLA_TOTAL_BANTUAN = Regex("^(?:grand\\s*total|sub\\s*total|total|jumlah|jml|rata.?rata|average|sum)\\b.*", RegexOption.IGNORE_CASE)
private val KATA_ORANG = setOf(
    "kasir", "cashier", "pelayan", "waiter", "waitress", "karyawan", "pegawai", "staff", "staf", "pelanggan", "customer", "member", "email", "telepon", "telp",
    "phone", "hp", "whatsapp", "alamat", "address", "operator",
)
/** Nomor Indonesia, nomor berkode negara, dan bentuk Amerika. Nomor lokal negara lain tidak semuanya dikenali. */
private val POLA_TELEPON = Regex("(?<![\\d.])(?:\\+?62|0)[ -]?8\\d(?:[ -]?\\d){6,11}(?!\\d)|\\+\\d(?:[ ()-]{0,2}\\d){7,14}(?!\\d)|(?<!\\d)\\(?\\d{3}\\)?[ .-]\\d{3}[.-]\\d{4}(?!\\d)")
private val POLA_EMAIL = Regex("[^\\s@|=]+@[^\\s@|=]+\\.[a-zA-Z]{2,}")
private val POLA_LABEL_ORANG = Regex("^\\s*(?:nama\\s+)?(?:${KATA_ORANG.joinToString("|")})\\b[^:=]{0,20}[:=].*", RegexOption.IGNORE_CASE)

private fun tanpaKontak(t: String) = POLA_EMAIL.replace(POLA_TELEPON.replace(t, "…"), "…")

private fun kata(t: String) = t.lowercase().map { if (it.isLetterOrDigit()) it else ' ' }.joinToString("").split(' ').filter { it.isNotEmpty() }

/** Isi sel seperti yang dikirim: angka tanpa pemisah ribuan, tanggal sebagai 2026-12-18. */
private fun tulisSel(k: Kotak?): String = when (k) {
    null -> ""
    is Kotak.Teks -> k.isi
    is Kotak.Angka -> if (k.isi % 1 == 0.0 && abs(k.isi) < 1e15) k.isi.toLong().toString() else k.isi.toString()
    is Kotak.Waktu -> if (k.isi.toLocalTime().toSecondOfDay() == 0) k.isi.toLocalDate().toString() else k.isi.toString()
}

/** [semua]: tidak ada baris yang ditinggalkan. */
class KirimanTabel(val isi: String, val semua: Boolean)

/** Kolom nama orang, nomor telepon, email, dan alamat tidak ikut dikirim. Hanya judul kolom yang bisa dikenali, jadi bukan jaminan. */
private fun kolomOrang(l: Lembaran): Map<Int, Int> {
    val hasil = HashMap<Int, Int>()
    l.baris.take(40).forEachIndexed { i, b ->
        if (b.count { it is Kotak.Teks } < 3) return@forEachIndexed
        b.forEachIndexed { k, s -> if (s is Kotak.Teks && s.isi.length <= 30 && s.isi.none { it.isDigit() } && kata(s.isi).any { it in KATA_ORANG }) hasil.putIfAbsent(k, i) }
    }
    return hasil
}

/** Tabel yang panjang dikirim sebagian: awal, beberapa di tengah, dan akhirnya. */
fun kirimanTabel(lembar: List<Lembaran>): KirimanTabel {
    val isi = StringBuilder()
    var semua = lembar.size <= LEMBAR_CONTOH
    val jatah = maxOf(8, BARIS_CONTOH / minOf(lembar.size, LEMBAR_CONTOH).coerceAtLeast(1))
    lembar.take(LEMBAR_CONTOH).forEachIndexed { n, l ->
        val orang = kolomOrang(l)
        val ada = l.baris.indices.filter { i -> l.baris[i].any { it != null } }
        val pilih = if (ada.size <= jatah) ada else {
            semua = false
            val ujung = maxOf(1, jatah / 8)
            val awal = jatah - ujung * 2
            val sela = ada.subList(awal, ada.size - ujung)
            (ada.take(awal) + List(ujung) { sela[(it * sela.size.toLong() / ujung).toInt()] } + ada.takeLast(ujung)).distinct()
        }
        isi.append("Sheet ${n + 1}: ${tanpaKontak(l.nama.takeIf { lembar.size > 1 }.orEmpty())}\n")
        var lalu = -1
        for (i in pilih) {
            val b = l.baris[i]
            val sel = b.indices.filter { k -> b[k] != null && orang[k].let { it == null || i <= it } }.take(KOLOM_CONTOH)
                .map { k -> k to tulisSel(b[k]) }.filterNot { POLA_LABEL_ORANG.matches(it.second) }
                .map { (k, t) -> "${hurufKolom(k)}=${tanpaKontak(t.take(80)).replace('|', '/').replace('\n', ' ')}" }
            if (sel.isEmpty()) continue
            val teks = "${i + 1}: ${sel.joinToString(" | ")}\n"
            if (isi.length + teks.length > HURUF_KIRIM) return KirimanTabel(isi.toString(), false)
            if (lalu >= 0 && ada.indexOf(i) != ada.indexOf(lalu) + 1) isi.append("…\n")
            isi.append(teks)
            lalu = i
        }
    }
    return KirimanTabel(isi.toString(), semua)
}

/** Baris catatan tanpa jam, nama, dan nomor pengirimnya. Null bila terlalu panjang untuk dibaca sekali jalan. */
fun kirimanCatatan(teks: String): List<String>? =
    teks.lineSequence().map { tanpaKontak(bersihkan(it)) }.filter { it.isNotBlank() && !POLA_LABEL_ORANG.matches(it) }.toList()
        .takeIf { l -> l.isNotEmpty() && l.size <= BARIS_CATATAN && l.sumOf { it.length + 6 } <= HURUF_KIRIM }

fun bernomor(baris: List<String>) = baris.mapIndexed { i, t -> "${i + 1}: $t" }.joinToString("\n")

// ---------- Jawabannya ----------

/** Satu baris atau satu kolom di lembar, dihitung dari nol. */
class Sumbu private constructor(val baris: Int?, val kolom: Int?) {
    companion object {
        /** "C" menjadi kolom, "3" menjadi baris. */
        fun dari(t: String?): Sumbu? {
            val s = t?.trim()?.uppercase().orEmpty()
            return when {
                Regex("[A-Z]{1,2}").matches(s) -> Sumbu(null, nomorKolom(s))
                Regex("[1-9]\\d{0,5}").matches(s) -> Sumbu(s.toInt() - 1, null)
                else -> null
            }
        }
    }
}

/** Letak tabel yang setiap barisnya satu menu atau satu transaksi. [awal] dan [akhir] nomor baris seperti di Excel. */
class LetakDaftar(
    val lembar: Int, val awal: Int, val akhir: Int?, val menu: Int, val menuSekali: Boolean, val jumlah: List<Int>,
    val kolom: Map<Kolom, Int>, val tanggalSemua: LocalDate?,
)

/** Letak tabel yang porsinya ada di persilangan nama menu dengan tanggal, sif, atau cabang. */
class LetakSilang(
    val lembar: Int, val awal: Int, val akhir: Int?, val kolomAwal: Int, val kolomAkhir: Int?, val menu: Sumbu, val tanggal: Sumbu?,
    val bulan: YearMonth?, val tanggalSemua: LocalDate?,
)

/** Angka yang ditulis AI sendiri. [baris] nomor baris di kiriman. [harga] dalam satuan biasa, misalnya 4.5 dolar. */
class Tertulis(val baris: Int, val nama: String, val jumlah: Long, val tanggal: LocalDate?, val harga: Double?) {
    /** Dalam satuan terkecil, bila angkanya memang tertulis di [teks]. */
    fun hargaDi(teks: List<String>): Long? = harga?.takeIf { h -> h > 0 && h < 1e12 && teks.any { t -> POLA_ANGKA_DI.findAll(t).any { m -> nilaiUang(m.value.trimEnd('.', ','), negara)?.toDouble() == h || angkaBerkas(Kotak.Teks(m.value.trimEnd('.', ','))) == h } } }
        ?.times(negara.mataUang.pecah)?.takeIf { it >= negara.mataUang.terkecil }?.roundToLong()
}

class JawabanBantuan(val daftar: List<LetakDaftar>, val silang: List<LetakSilang>, val tulis: List<Tertulis>)

/** Null bila letaknya tidak masuk akal, sehingga hasilnya tidak bisa dipakai. */
fun bacaMenurut(lembar: List<Lembaran>, j: JawabanBantuan, hariIni: LocalDate, urutan: Boolean? = null): HasilBaca? {
    val bagian = j.daftar.mapNotNull { bacaDaftar(lembar, it, hariIni, urutan) } + j.silang.mapNotNull { bacaSilang(lembar, it, hariIni, urutan) }
    if (bagian.isEmpty() && j.tulis.isNotEmpty()) {
        val sumber = lembar.flatMap { l -> l.baris.mapIndexed { i, b -> i + 1 to b.filterNotNull().joinToString(" | ", transform = ::tulisSel) } }.filter { it.second.isNotEmpty() }
        return periksaTulisan(sumber, j.tulis, hariIni, lembar.map { it.nama })
    }
    val gabung = LinkedHashMap<Pair<String, LocalDate?>, JualTerbaca>()
    bagian.flatMap { it.baris }.forEach { b ->
        gabung.merge(kunciKasir(b.nama) to b.tanggal, b) { a, c -> a.copy(jumlah = a.jumlah + c.jumlah, kembali = a.kembali + c.kembali, harga = a.harga ?: c.harga) }
    }
    val baris = gabung.values.filter { it.jumlah > 0 || it.kembali > 0 }
    // Kolom yang isinya ribuan di hampir semua baris adalah uang, bukan porsi.
    if (baris.isEmpty() || baris.map { it.jumlah }.sorted()[baris.size / 2] >= 1_000 && baris.size > 1) return null
    // Laporan untuk tanggal yang belum terjadi pasti salah baca.
    if (baris.any { b -> b.tanggal.let { it != null && it > hariIni.plusDays(1) } }) return null
    return HasilBaca(baris, bagian.flatMap { it.sisa }.distinct(), bagian.mapNotNull { it.rentang }.takeIf { r -> r.isNotEmpty() && baris.any { it.tanggal == null } }
        ?.let { r -> Rentang(r.minOf { it.dari }, r.maxOf { it.sampai }) }?.takeIf { it.sampai <= hariIni }, bagian.singleOrNull()?.bedaTotal,
        bagian.firstNotNullOfOrNull { it.raguTanggal }?.let { r -> TanggalRagu(r.tulisan, r.dipakai, r.lain, r.bulanDulu) { bacaMenurut(lembar, j, hariIni, !r.bulanDulu) ?: HasilBaca(baris, emptyList()) } })
}

/** Angka di sel jumlah, juga yang ditulis dengan satuannya: "12 cup". */
private fun porsiSel(k: Kotak?): Double? = angkaBerkas(k) ?: (k as? Kotak.Teks)?.let { t -> angkaDi(t.isi).singleOrNull() }

private fun bacaDaftar(lembar: List<Lembaran>, d: LetakDaftar, hariIni: LocalDate, urutan: Boolean?): HasilBaca? {
    // Nama menunya di judul kolom: AI kadang menunjuk kolom yang sama sebagai nama dan jumlah, satu tabel per menu.
    if (d.jumlah.distinct() == listOf(d.menu)) {
        val judul = Sumbu.dari("${d.awal - 1}") ?: return null
        return bacaSilang(lembar, LetakSilang(d.lembar, d.awal, d.akhir, d.menu, d.menu, judul, d.kolom[Kolom.TANGGAL]?.let { Sumbu.dari(hurufKolom(it)) }, null, d.tanggalSemua), hariIni, urutan)
    }
    val l = lembar.getOrNull(d.lembar - 1) ?: return null
    val akhir = minOf(d.akhir ?: l.baris.size, l.baris.size)
    val jumlah = d.jumlah.distinct().filter { it != d.menu }
    if (d.awal !in 1..akhir || jumlah.isEmpty()) return null
    var nama: Kotak? = null
    val baris = l.baris.take(akhir).mapIndexed { i, b ->
        if (i < d.awal - 1) return@mapIndexed b
        val baru = b.toMutableList()
        fun taruh(k: Int, s: Kotak?) { while (baru.size <= k) baru += null; baru[k] = s }
        jumlah.forEach { k -> porsiSel(b.getOrNull(k))?.let { taruh(k, Kotak.Angka(it)) } }
        val ada = b.getOrNull(d.menu)
        if (ada != null) nama = ada else if (d.menuSekali && jumlah.any { b.getOrNull(it) != null }) taruh(d.menu, nama)
        baru
    }
    val salinan = Lembaran(l.nama, baris)
    val satu = jumlah.size == 1
    val hasil = jumlah.mapIndexed { i, k ->
        // Yang dikembalikan hanya dihitung sekali, dan nilai uangnya milik semua kolom jumlah bersama-sama.
        val peta = d.kolom.filter { (jenis, x) -> x !in jumlah && x != d.menu && jenis != Kolom.MENU && jenis != Kolom.JUMLAH && (satu || jenis != Kolom.NILAI && (i == 0 || jenis != Kolom.KEMBALI)) }
        LaporanKasir(salinan, d.awal - 2, peta + (Kolom.MENU to d.menu) + (Kolom.JUMLAH to k), listOf(k)).baca(hariIni, urutan)
    }
    val semua = d.tanggalSemua?.takeIf { adaTanggal(l, it, hariIni) }
    return HasilBaca(
        hasil.flatMap { it.baris }.map { if (it.tanggal == null) it.copy(tanggal = semua) else it },
        hasil.map { it.sisa.toSet() }.reduce(Set<String>::intersect).toList(),
        hasil.first().rentang.takeIf { !hasil.first().perHari }, hasil.first().bedaTotal.takeIf { satu },
        hasil.firstNotNullOfOrNull { it.raguTanggal }?.let { r -> TanggalRagu(r.tulisan, r.dipakai, r.lain, r.bulanDulu) { HasilBaca(emptyList(), emptyList()) } },
    )
}

private fun bacaSilang(lembar: List<Lembaran>, s: LetakSilang, hariIni: LocalDate, urutan: Boolean?): HasilBaca? {
    val l = lembar.getOrNull(s.lembar - 1) ?: return null
    val akhir = minOf(s.akhir ?: l.baris.size, l.baris.size)
    if (s.awal !in 1..akhir) return null
    val kolomAkhir = minOf(s.kolomAkhir ?: Int.MAX_VALUE, l.baris.subList(s.awal - 1, akhir).maxOf { it.size } - 1)
    if (s.kolomAwal !in 0..kolomAkhir) return null
    fun sel(b: Int, k: Int) = l.baris.getOrNull(b)?.getOrNull(k)
    val barisnya = s.awal - 1 until akhir
    val kolomnya = s.kolomAwal..kolomAkhir
    val bulan = s.bulan?.takeIf { b -> adaBulan(lembar, l, b) && !b.isAfter(YearMonth.from(hariIni)) }
    val semua = s.tanggalSemua?.takeIf { adaTanggal(l, it, hariIni) }
    fun total(k: Kotak?) = k is Kotak.Teks && POLA_TOTAL_BANTUAN.matches(k.isi.trim())

    // AI kadang lupa menyebut letak tanggalnya: dicari di judul seberang nama menu, dan dipakai hanya bila semua isinya tanggal yang berbeda.
    fun semuaTanggal(isi: List<Kotak?>): Boolean {
        val ada = isi.filter { it != null && !total(it) }
        val hari = ada.map { tanggalSel(it!!, bulan, false, hariIni) }
        return ada.isNotEmpty() && null !in hari && hari.distinct().size == hari.size
    }
    val tanggal = s.tanggal ?: if (s.menu.kolom != null) (s.awal - 2 downTo maxOf(0, s.awal - 4)).firstOrNull { b -> semuaTanggal(kolomnya.map { sel(b, it) }) }?.let { Sumbu.dari("${it + 1}") }
    else (s.kolomAwal - 1 downTo 0).firstOrNull { k -> semuaTanggal(barisnya.map { sel(it, k) }) }?.let { Sumbu.dari(hurufKolom(it)) }
    val urut = tanggal?.let { t -> urutanTanggal((if (t.baris != null) kolomnya.map { sel(t.baris, it) } else barisnya.map { sel(it, t.kolom!!) }).filterIsInstance<Kotak.Teks>().map { it.isi }, hariIni, urutan, pendek = true) }
    val bulanDulu = urut?.bulanDulu ?: false

    /** Tanggal tiap kolom atau baris. Judul yang digabung untuk beberapa kolom hanya tertulis sekali. */
    fun tanggalDi(letak: IntRange, isi: (Int) -> Kotak?): Map<Int, LocalDate> {
        val hasil = HashMap<Int, LocalDate>()
        var lalu: LocalDate? = null
        letak.forEach { i ->
            val k = isi(i)
            if (k != null) lalu = tanggalSel(k, bulan, bulanDulu, hariIni)
            lalu?.let { hasil[i] = it }
        }
        return hasil
    }
    val menurutKolom = tanggal?.baris?.let { b -> tanggalDi(kolomnya) { sel(b, it) } }
    val menurutBaris = tanggal?.kolom?.let { k -> tanggalDi(barisnya) { sel(it, k) } }
    val bertanggal = !menurutKolom.isNullOrEmpty() || !menurutBaris.isNullOrEmpty()
    val kolomTotal = kolomnya.filter { k -> (0 until s.awal - 1).any { total(sel(it, k)) } }.toSet()

    val gabung = LinkedHashMap<Pair<String, LocalDate?>, JualTerbaca>()
    barisnya.forEach { b ->
        if ((0 until s.kolomAwal).any { total(sel(b, it)) }) return@forEach
        kolomnya.forEach kolom@{ k ->
            if (k in kolomTotal) return@kolom
            val nama = tulisSel(if (s.menu.kolom != null) sel(b, s.menu.kolom) else sel(s.menu.baris!!, k)).trim()
            val n = porsiSel(sel(b, k))?.takeIf { it > 0 && it < 1e9 }?.roundToLong() ?: return@kolom
            if (nama.none { it.isLetter() } || POLA_TOTAL_BANTUAN.matches(nama)) return@kolom
            val hari = menurutKolom?.get(k) ?: menurutBaris?.get(b)
            // Kolom di luar tanggalnya, misalnya "Rata-rata", bukan penjualan satu hari.
            if (bertanggal && hari == null) return@kolom
            gabung.merge(kunciKasir(nama) to (hari ?: semua), JualTerbaca(nama, n, hari ?: semua)) { x, y -> x.copy(jumlah = x.jumlah + y.jumlah) }
        }
    }
    return if (gabung.isEmpty()) null else HasilBaca(gabung.values.toList(), emptyList(), raguTanggal = urut?.tanyakan { HasilBaca(emptyList(), emptyList()) })
}

private fun tanggalSel(k: Kotak, bulan: YearMonth?, bulanDulu: Boolean, hariIni: LocalDate): LocalDate? {
    if (k is Kotak.Waktu) return k.isi.toLocalDate()
    val teks = tulisSel(k)
    cariTanggal(teks, bulanDulu, hariIni).firstOrNull()?.let { return it }
    val angka = Regex("\\d+").findAll(teks).singleOrNull()?.value?.toIntOrNull() ?: return null
    if (k is Kotak.Angka) (waktuExcel(k.isi, false) as? Kotak.Waktu)?.isi?.toLocalDate()?.takeIf { it.year in 2015..2099 }?.let { return it }
    return bulan?.takeIf { angka in 1..it.lengthOfMonth() }?.atDay(angka)
}

private fun tulisanDi(l: Lembaran): Sequence<String> = sequenceOf(l.nama.replace('_', ' ')) + l.baris.asSequence().flatten().filter { it != null && it !is Kotak.Angka }.map(::tulisSel)

/** Tanggal dari AI hanya dipakai bila memang tertulis di lembarnya. Lembar per hari sering hanya dinamai "18". */
private fun adaTanggal(l: Lembaran, t: LocalDate, hariIni: LocalDate): Boolean = t <= hariIni.plusDays(1) &&
    (Regex("\\d+").findAll(l.nama).any { it.value.toIntOrNull() == t.dayOfMonth } || tulisanDi(l).any { s -> t in cariTanggal(s, false, hariIni) || t in cariTanggal(s, true, hariIni) })

private fun adaBulan(semua: List<Lembaran>, l: Lembaran, b: YearMonth): Boolean = (tulisanDi(l) + semua.asSequence().flatMap { x -> listOf(x.nama) + x.baris.take(10).flatten().filterIsInstance<Kotak.Teks>().map { it.isi } })
    .any { s -> bulanDi(s) == b.monthValue || Regex("(?<!\\d)0?${b.monthValue}[-/. ]${b.year}|${b.year}[-/. ]0?${b.monthValue}(?!\\d)").containsMatchIn(s) }

// ---------- Angka yang ditulis AI ----------

private val POLA_ANGKA_DI = Regex("\\d[\\d.,]*")
private val ANGKA_KATA = mapOf(
    "satu" to 1L, "dua" to 2L, "tiga" to 3L, "empat" to 4L, "lima" to 5L, "enam" to 6L, "tujuh" to 7L, "delapan" to 8L, "sembilan" to 9L, "sepuluh" to 10L, "sebelas" to 11L,
    "selusin" to 12L, "one" to 1L, "two" to 2L, "three" to 3L, "four" to 4L, "five" to 5L, "six" to 6L, "seven" to 7L, "eight" to 8L, "nine" to 9L, "ten" to 10L, "dozen" to 12L,
)

private fun angkaDi(t: String): List<Double> = POLA_ANGKA_DI.findAll(t).mapNotNull { angkaBerkas(Kotak.Teks(it.value.trimEnd('.', ','))) }.toList()

private fun banyakAngka(t: String, n: Long): Int = angkaDi(t).count { it == n.toDouble() } + kata(t).count { ANGKA_KATA[it] == n }

/** Setidaknya separuh kata di namanya ada di [t]. Ejaan yang dirapikan AI tetap dikenali dari kata lainnya. */
private fun namaDi(t: String, nama: String): Boolean {
    val cari = kunciKasir(nama).split(' ').filter { k -> k.any { it.isLetter() } }
    val ada = kunciKasir(t).let { k -> k.split(' ').toSet() to k.replace(" ", "") }
    return cari.isNotEmpty() && cari.count { it in ada.first || it.length >= 4 && it in ada.second } * 2 >= cari.size
}

/**
 * Mencocokkan yang ditulis AI dengan [sumber], yaitu nomor baris dan isinya. Angkanya harus ada di baris yang disebut, dan
 * namanya di baris itu atau paling jauh dua baris di atasnya. [samar]: angka yang kurang jelas dibaca dari PDF, per nomor baris.
 */
fun periksaTulisan(
    sumber: List<Pair<Int, String>>, tulis: List<Tertulis>, hariIni: LocalDate, judul: List<String> = emptyList(), samar: Map<Int, Set<Long>> = emptyMap(), letak: Map<Int, Letak> = emptyMap(),
): HasilBaca {
    val tulisan = sumber.map { it.second } + judul
    val bulanDulu = urutanTanggal(tulisan, hariIni).bulanDulu
    val tanggal = tulisan.flatMap { cariTanggal(it, bulanDulu, hariIni) }.filter { it <= hariIni.plusDays(1) }.toSet()
    val terpakai = HashMap<Pair<Int, Long>, Int>()
    val dipakai = HashSet<Int>()

    /** Letak di [sumber] yang memuat angka dan namanya, dengan angka yang belum dipakai menu lain. */
    fun cocok(i: Int, t: Tertulis): Boolean {
        val (_, isi) = sumber.getOrNull(i) ?: return false
        if (banyakAngka(isi, t.jumlah) <= (terpakai[i to t.jumlah] ?: 0)) return false
        val nama = (i downTo maxOf(0, i - 2)).firstOrNull { namaDi(sumber[it].second, t.nama) } ?: return false
        dipakai += nama
        return true
    }
    val gabung = LinkedHashMap<Pair<String, LocalDate?>, JualTerbaca>()
    tulis.filter { t -> t.jumlah in 1 until 1_000_000_000 && t.nama.any { it.isLetter() } }.forEach { t ->
        val disebut = sumber.indices.filter { sumber[it].first == t.baris }
        // AI kadang meleset satu atau dua baris saat menyebut nomornya.
        val i = disebut.firstOrNull { cocok(it, t) } ?: disebut.flatMap { listOf(it - 1, it + 1, it - 2, it + 2) }.firstOrNull { cocok(it, t) }
        val asal = i ?: disebut.firstOrNull()
        if (i != null) terpakai.merge(i to t.jumlah, 1, Int::plus)
        asal?.let(dipakai::add)
        val isi = asal?.let { sumber[it].second }.orEmpty()
        val ragu = when {
            i == null -> Ragu.TakCocok
            t.jumlah in samar[sumber[i].first].orEmpty() -> Ragu.KurangJelas
            t.jumlah >= 1_000 -> Ragu.Besar
            else -> null
        }
        val b = JualTerbaca(
            t.nama.trim().replaceFirstChar { it.uppercase() }, t.jumlah, t.tanggal?.takeIf { it in tanggal }, harga = t.hargaDi(listOf(isi)), ragu = ragu,
            asal = isi.take(120), letak = asal?.let { letak[sumber[it].first] },
        )
        gabung.merge(kunciKasir(b.nama) to b.tanggal, b) { x, y ->
            x.copy(jumlah = x.jumlah + y.jumlah, ragu = listOf(x.ragu, y.ragu).firstOrNull { it == Ragu.TakCocok || it == Ragu.KurangJelas } ?: Ragu.Dijumlahkan, asal = "${x.asal}; ${y.asal}".take(120))
        }
    }
    val baris = gabung.values.toList()
    val terbaca = baris.sumOf { it.jumlah }
    val total = sumber.map { it.second }.lastOrNull { POLA_TOTAL_BANTUAN.matches(it) && !polaUang(negara).containsMatchIn(it) }?.let { angkaDi(it).singleOrNull() }?.takeIf { it % 1 == 0.0 && it < 10_000 && it > baris.size }?.toLong()
    return HasilBaca(
        baris,
        sumber.filterIndexed { i, (_, t) -> i !in dipakai && t.any { it.isDigit() } && t.any { it.isLetter() } && cariTanggal(t, hariIni = hariIni).isEmpty() }.map { it.second.take(120) },
        tanggal.takeIf { it.isNotEmpty() && baris.all { b -> b.tanggal == null } }?.let { Rentang(it.min(), it.max()) }?.takeIf { it.sampai <= hariIni && it.lama <= 366 },
        total?.takeIf { it != terbaca }?.let { it to terbaca },
    )
}

// ---------- Foto dan PDF ----------

/** Satu baris yang terbaca di HP dari halaman PDF. [samar]: angka di baris ini yang kurang jelas. */
class BarisTerbaca(val teks: String, val letak: Letak, val samar: Set<Long>)

fun barisTerbaca(kata: List<KataFoto>): List<BarisTerbaca> {
    val isi = kata.filter { k -> k.teks.any { it.isLetterOrDigit() } }
    if (isi.isEmpty()) return emptyList()
    val (kiri, kanan) = isi.minOf { it.kiri } to isi.maxOf { it.kanan }
    return susunBaris(isi).map { b ->
        val samar = b.filter { k -> k.teks.any { it.isDigit() } && (k.yakin < YAKIN_ANGKA || angkaRapi(k.teks) != k.teks) }.flatMap { angkaDi(angkaRapi(it.teks)) }.map { it.toLong() }.toSet()
        BarisTerbaca(tanpaKontak(rapikan(b)), Letak(kiri, b.minOf { it.atas }, kanan, b.maxOf { it.bawah }), samar)
    }.filter { it.teks.isNotBlank() }
}

/**
 * Mencocokkan yang dibaca AI dari foto dengan yang terbaca di HP. Yang angkanya sama dan sebaris dengan namanya dianggap cocok;
 * selebihnya ditandai, dengan potongan fotonya bila letaknya diketahui. Tanggalnya hanya usulan, dan hanya bila terbaca di HP juga.
 */
fun periksaFoto(kata: List<KataFoto>, tulis: List<Tertulis>, hariIni: LocalDate): HasilBaca {
    val isi = kata.filter { k -> k.teks.any { it.isLetterOrDigit() } }
    val baris = susunBaris(isi)
    val teks = baris.map(::rapikan)
    val kiri = isi.minOfOrNull { it.kiri } ?: 0
    val kanan = isi.maxOfOrNull { it.kanan } ?: 0
    val terpakai = HashSet<KataFoto>()
    val gabung = LinkedHashMap<String, JualTerbaca>()
    tulis.filter { t -> t.jumlah in 1 until 1_000_000_000 && t.nama.any { it.isLetter() } }.forEach { t ->
        val diNama = teks.indices.filter { namaDi(teks[it], t.nama) }
        val angka = diNama.flatMap { listOf(it, it + 1) }.firstNotNullOfOrNull { i ->
            baris.getOrNull(i)?.lastOrNull { k -> k !in terpakai && angkaRapi(k.teks).trimEnd('x', 'X', '×') == t.jumlah.toString() }
        }
        angka?.let(terpakai::add)
        val cocok = angka != null && angka.yakin >= YAKIN_ANGKA && angkaRapi(angka.teks) == angka.teks
        val letak = angka?.sekitar(kiri, kanan) ?: diNama.firstOrNull()?.let { i -> Letak(kiri, baris[i].minOf { it.atas }, kanan, baris[i].maxOf { it.bawah }) }
        val b = JualTerbaca(t.nama.trim().replaceFirstChar { it.uppercase() }, t.jumlah, ragu = if (cocok) null else Ragu.KurangJelas, harga = t.hargaDi(teks), letak = letak)
        gabung.merge(kunciKasir(b.nama), b) { x, y -> x.copy(jumlah = x.jumlah + y.jumlah, ragu = if (x.ragu == Ragu.KurangJelas || y.ragu == Ragu.KurangJelas) Ragu.KurangJelas else Ragu.Dijumlahkan) }
    }
    val hasil = gabung.values.toList()
    val terbaca = hasil.sumOf { it.jumlah }
    val hari = teks.flatMap { tanggalBaris(it, hariIni) }
    val total = teks.firstOrNull { POLA_TOTAL_BANTUAN.matches(it) && !polaUang(negara).containsMatchIn(it) }?.let { angkaDi(it).singleOrNull() }?.takeIf { it % 1 == 0.0 && it < 10_000 && it > hasil.size }?.toLong()
    return HasilBaca(
        hasil, emptyList(), if (hari.isEmpty() || hari.max() > hariIni) null else Rentang(hari.min(), hari.max()),
        total?.takeIf { it != terbaca }?.let { it to terbaca },
    )
}

/** Baris yang sepertinya penjualan tetapi tidak terbaca lebih dari separuh banyaknya yang terbaca [D]. */
val HasilBaca.meragukan: Boolean
    get() = baris.isEmpty() || sisa.count { s -> s.any { it.isDigit() } && s.any { it.isLetter() } && !BUKAN_MENU.containsMatchIn(s) } * 2 > baris.size
