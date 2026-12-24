package app.kloply.mesin

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.Charset

/**
 * Excel lama (.xls), format yang masih dipakai beberapa kasir (riset ekspor kasir §4). Strukturnya menurut dokumen terbuka
 * Microsoft [MS-CFB] untuk wadahnya dan [MS-XLS] untuk isinya. Yang dibaca hanya nilai sel; rumus, warna, dan makro diabaikan.
 */
internal fun bacaXls(isi: ByteArray): List<Lembaran> {
    val wadah = WadahLama(isi)
    val buku = wadah.aliran("Workbook") ?: wadah.aliran("Book")
        ?: throw GagalBaca(if (wadah.aliran("EncryptedPackage") != null) SebabGagal.TERKUNCI else SebabGagal.TIDAK_DIKENAL)
    return BukuLama(buku).lembar()
}

private fun baca(isi: ByteArray): ByteBuffer = ByteBuffer.wrap(isi).order(ByteOrder.LITTLE_ENDIAN)
private fun ByteBuffer.pendek(di: Int) = getShort(di).toInt() and 0xFFFF
private fun ByteBuffer.bait(di: Int) = get(di).toInt() and 0xFF

/** Berkas gabungan Microsoft: file kecil berisi beberapa aliran yang potongannya tersebar. */
private class WadahLama(private val isi: ByteArray) {
    private val b = baca(isi)
    private val sektor = 1 shl b.pendek(30)
    private val sektorKecil = 1 shl b.pendek(32)
    private val batasKecil = b.getInt(56)
    private val tabel: IntArray
    private val tabelKecil: IntArray
    private val daftar = HashMap<String, Pair<Int, Int>>()
    private val aliranKecil: ByteArray

    init {
        if (sektor !in 512..4096 || sektorKecil !in 32..512) throw GagalBaca(SebabGagal.RUSAK)
        val letak = ArrayList<Int>()
        for (i in 0 until 109) b.getInt(76 + i * 4).let { if (it >= 0) letak += it }
        var lanjut = b.getInt(68)
        var sisa = b.getInt(72)
        while (lanjut >= 0 && sisa-- > 0) {
            val di = awal(lanjut)
            for (i in 0 until sektor / 4 - 1) b.getInt(di + i * 4).let { if (it >= 0) letak += it }
            lanjut = b.getInt(di + sektor - 4)
        }
        tabel = letak.flatMap { s -> List(sektor / 4) { i -> (awal(s) + i * 4).let { if (it + 4 <= isi.size) b.getInt(it) else -1 } } }.toIntArray()
        tabelKecil = baca(rantai(b.getInt(60))).let { t -> IntArray(t.capacity() / 4) { i -> t.getInt(i * 4) } }
        val entri = baca(rantai(b.getInt(48)))
        var akar = -2 to 0
        for (i in 0 until entri.capacity() / 128) {
            val di = i * 128
            val panjang = entri.pendek(di + 64)
            if (panjang < 2 || panjang > 64) continue
            val nama = String(entri.array(), di, panjang - 2, Charsets.UTF_16LE)
            val letakIsi = entri.getInt(di + 116) to entri.getInt(di + 120)
            when (entri.bait(di + 66)) { 5 -> akar = letakIsi; 2 -> daftar.putIfAbsent(nama, letakIsi) }
        }
        aliranKecil = rantai(akar.first)
    }

    private fun awal(s: Int) = (s + 1) * sektor

    private fun rantai(mulai: Int): ByteArray {
        val keluar = java.io.ByteArrayOutputStream()
        var s = mulai
        var langkah = 0
        while (s >= 0) {
            // Rantai yang berputar menandakan file rusak.
            if (langkah++ > isi.size / sektor + 1) throw GagalBaca(SebabGagal.RUSAK)
            val di = awal(s)
            if (di >= isi.size) throw GagalBaca(SebabGagal.RUSAK)
            keluar.write(isi, di, minOf(sektor, isi.size - di))
            s = tabel.getOrElse(s) { -2 }
        }
        return keluar.toByteArray()
    }

    fun aliran(nama: String): ByteArray? {
        val (mulai, ukuran) = daftar[nama] ?: return null
        if (ukuran >= batasKecil) return rantai(mulai).copyOf(ukuran)
        val keluar = ByteArray(ukuran)
        var s = mulai
        var di = 0
        while (s >= 0 && di < ukuran) {
            val n = minOf(sektorKecil, ukuran - di)
            aliranKecil.copyInto(keluar, di, s * sektorKecil, s * sektorKecil + n)
            di += n
            s = tabelKecil.getOrElse(s) { -2 }
        }
        return keluar
    }
}

private class BukuLama(private val isi: ByteArray) {
    private val b = baca(isi)
    /** Excel 5 dan 95 menulis teks satu bait per huruf, tanpa tanda. */
    private val tua = b.pendek(0) == 0x809 && b.pendek(4) == 0x0500
    private val hurufTua: Charset = Charset.forName("windows-1252")

    private fun rekaman(mulai: Int, kerja: (jenis: Int, di: Int, panjang: Int) -> Boolean) {
        var di = mulai
        while (di + 4 <= isi.size) {
            val jenis = b.pendek(di)
            val panjang = b.pendek(di + 2)
            if (di + 4 + panjang > isi.size || !kerja(jenis, di + 4, panjang)) return
            di += 4 + panjang
        }
    }

    /** Teks dengan panjang di [di]; [lebar] adalah banyaknya bait untuk panjangnya. */
    private fun teks(di: Int, lebar: Int): String {
        val n = if (lebar == 1) b.bait(di) else b.pendek(di)
        if (tua) return String(isi, di + lebar, n, hurufTua)
        val tanda = b.bait(di + lebar)
        var awal = di + lebar + 1
        if (tanda and 8 != 0) awal += 2
        if (tanda and 4 != 0) awal += 4
        return if (tanda and 1 != 0) String(isi, awal, n * 2, Charsets.UTF_16LE) else String(isi, awal, n, Charsets.ISO_8859_1)
    }

    fun lembar(): List<Lembaran> {
        val daftar = ArrayList<Pair<String, Int>>()
        val teksBersama = ArrayList<IntRange>()
        val format = HashMap<Int, Boolean>()
        val gaya = ArrayList<Int>()
        var sejak1904 = false
        var diTeks = false
        rekaman(0) { jenis, di, panjang ->
            when (jenis) {
                0x2F -> throw GagalBaca(SebabGagal.TERKUNCI)
                0x85 -> if (b.bait(di + 4) == 0 && b.bait(di + 5) == 0) daftar += teks(di + 6, 1) to b.getInt(di)
                0x22 -> sejak1904 = b.pendek(di) == 1
                0x41E -> if (!tua) format[b.pendek(di)] = formatTanggal(teks(di + 2, 2)) else format[b.pendek(di)] = formatTanggal(teks(di + 2, 1))
                0xE0 -> gaya += b.pendek(di + 2)
            }
            if (jenis == 0xFC || jenis == 0x3C && diTeks) { teksBersama += di until di + panjang; diTeks = true } else diTeks = false
            jenis != 0x0A
        }
        val kata = if (teksBersama.isEmpty()) emptyList() else TeksLama(isi, teksBersama).semua()
        val tanggal = gaya.map { format[it] ?: formatBawaanTanggal(it) }
        return daftar.map { (nama, di) -> Lembaran(nama, satuLembar(di, kata, tanggal, sejak1904)) }
    }

    private fun satuLembar(mulai: Int, kata: List<String>, tanggal: List<Boolean>, sejak1904: Boolean): List<List<Kotak?>> {
        val susun = SusunBaris()
        var rumus: Pair<Int, Int>? = null
        var dalam = 0
        fun angka(x: Double, gaya: Int): Kotak = if (tanggal.getOrElse(gaya) { false }) waktuExcel(x, sejak1904) else Kotak.Angka(x)
        rekaman(mulai) { jenis, di, panjang ->
            when (jenis) {
                // Grafik di dalam lembar membawa awal dan akhirnya sendiri.
                0x809 -> dalam++
                0x0A -> dalam--
                0xFD -> susun.taruh(b.pendek(di), b.pendek(di + 2), kata.getOrNull(b.getInt(di + 6))?.let(::kotakTeks))
                0x204, 0xD6 -> susun.taruh(b.pendek(di), b.pendek(di + 2), kotakTeks(teks(di + 6, 2)))
                0x203 -> susun.taruh(b.pendek(di), b.pendek(di + 2), angka(b.getDouble(di + 6), b.pendek(di + 4)))
                0x27E -> susun.taruh(b.pendek(di), b.pendek(di + 2), angka(angkaPadat(b.getInt(di + 6)), b.pendek(di + 4)))
                0xBD -> for (i in 0 until (panjang - 6) / 6) {
                    susun.taruh(b.pendek(di), b.pendek(di + 2) + i, angka(angkaPadat(b.getInt(di + 6 + i * 6)), b.pendek(di + 4 + i * 6)))
                }
                0x06 -> if (b.pendek(di + 12) != 0xFFFF) susun.taruh(b.pendek(di), b.pendek(di + 2), angka(b.getDouble(di + 6), b.pendek(di + 4)))
                else if (b.bait(di + 6) == 0) rumus = b.pendek(di) to b.pendek(di + 2)
                0x207 -> rumus?.let { (r, k) -> susun.taruh(r, k, kotakTeks(teks(di, 2))); rumus = null }
            }
            dalam > 0
        }
        return susun.baris
    }

    /** Bilangan yang dipadatkan menjadi 4 bait. */
    private fun angkaPadat(rk: Int): Double {
        val x = if (rk and 2 != 0) (rk shr 2).toDouble() else Double.fromBits((rk.toLong() and 0xFFFFFFFCL) shl 32)
        return if (rk and 1 != 0) x / 100 else x
    }
}

/** Daftar teks yang bisa terpotong di tengah kata; potongan berikutnya diawali tanda hurufnya lagi. */
private class TeksLama(private val isi: ByteArray, private val potong: List<IntRange>) {
    private val b = baca(isi)
    private var p = 0
    private var di = potong[0].first

    private fun pastikan() { while (di > potong[p].last && p < potong.lastIndex) { p++; di = potong[p].first } }

    private fun bait(): Int { pastikan(); return b.bait(di++) }
    private fun pendek(): Int = bait() or (bait() shl 8)
    private fun utuh(): Int = pendek() or (pendek() shl 16)
    private fun lompat(n: Int) { var sisa = n; while (sisa > 0) { pastikan(); val x = minOf(sisa, potong[p].last - di + 1); di += x; sisa -= x } }

    fun semua(): List<String> {
        utuh()
        val banyak = utuh()
        val hasil = ArrayList<String>(minOf(banyak, 10_000).coerceAtLeast(0))
        repeat(banyak) {
            if (p == potong.lastIndex && di > potong[p].last) return hasil
            hasil += satu()
        }
        return hasil
    }

    private fun satu(): String {
        val n = pendek()
        val tanda = bait()
        val gaya = if (tanda and 8 != 0) pendek() else 0
        val lain = if (tanda and 4 != 0) utuh() else 0
        var lebar = tanda and 1 != 0
        val keluar = StringBuilder(n)
        while (keluar.length < n) {
            if (di > potong[p].last) {
                if (p == potong.lastIndex) break
                p++
                di = potong[p].first
                lebar = b.bait(di++) and 1 != 0
            }
            if (lebar) { keluar.append(b.pendek(di).toChar()); di += 2 } else keluar.append(b.bait(di++).toChar())
        }
        lompat(gaya * 4 + lain)
        return keluar.toString()
    }
}
