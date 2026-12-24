package app.kloply.layar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** Satu gelembung. Semua ukuran dalam dp; nilai Compose hanya diterbitkan sekali per bingkai. */
class Gelembung(val kunci: String, internal var tuju: Float, urutan: Int) {
    internal var x = 0f
    internal var y = 0f
    internal var vx = 0f
    internal var vy = 0f
    internal var r = tuju
    internal var k = 0f
    internal var kv = 0f
    internal var ditarik = false
    internal val fase = urutan * 1.7f

    var pusat by mutableStateOf(Offset.Zero)
        private set
    var jari by mutableFloatStateOf(tuju)
        private set

    /** Penyok sebentar saat bertabrakan: besarnya, dan arahnya dalam radian. */
    var penyok by mutableFloatStateOf(0f)
        private set
    var arah = 0f
        internal set

    internal fun terbitkan() {
        pusat = Offset(x, y)
        jari = r
        penyok = if (abs(k) < 0.002f) 0f else k.coerceIn(-0.05f, 0.16f)
    }
}

/**
 * Gelembung yang melayang pelan, memantul satu sama lain dan pada dinding, dan tidak pernah bertumpuk
 * (aturan pemilik butir 54; gerakannya di 02_motion_interaksi.md §3.18). Angkanya sama dengan prototipe.
 */
class ArenaBalon {
    var isi: List<Gelembung> by mutableStateOf(emptyList())
        private set
    private var lebar = 0f
    private var tinggi = 0f
    private var jam = 0f

    /** Memasang ukuran baru. Gelembung yang sudah ada tetap di tempatnya, lalu membesar atau mengecil. */
    fun pasang(ukuran: List<Pair<String, Float>>, lebar: Float, tinggi: Float, bergerak: Boolean) {
        val lama = isi.associateBy { it.kunci }
        val ulang = this.lebar != lebar || this.tinggi != tinggi || isi.isEmpty()
        this.lebar = lebar
        this.tinggi = tinggi
        var baru = ulang
        isi = ukuran.mapIndexed { i, (kunci, jari) ->
            val ada = lama[kunci]?.also { it.tuju = jari }
            (ada ?: Gelembung(kunci, jari, i).also { baru = true }).also { b ->
                if (ulang || ada == null) {
                    val sudut = i * 2.4f
                    b.x = lebar / 2 + cos(sudut) * (6 + i * 5)
                    b.y = tinggi / 2 + sin(sudut) * (6 + i * 5)
                    val laju = 90f + (i * 37) % 60
                    b.vx = cos(sudut) * laju
                    b.vy = sin(sudut) * laju
                }
            }
        }
        if (baru || !bergerak) {
            // Dipisahkan dulu pada ukuran penuh, supaya tidak pernah terlihat bertumpuk.
            isi.forEach { it.r = it.tuju }
            repeat(if (bergerak) 160 else 420) { langkah(0.012f) }
            isi.forEach { it.r = it.tuju; it.k = 0f; it.kv = 0f }
        }
        terbitkan()
    }

    fun terbitkan() = isi.forEach { it.terbitkan() }

    /** Gelembung di titik itu, untuk ditarik. */
    fun di(titik: Offset): Gelembung? = isi.find { hypot(it.x - titik.x, it.y - titik.y) <= it.r }

    fun tarik(b: Gelembung, geser: Offset, dt: Float) {
        val lama = maxOf(dt, 0.008f)
        b.ditarik = true
        b.x += geser.x
        b.y += geser.y
        b.vx = (b.vx * 0.4f + geser.x / lama * 0.6f).coerceIn(-520f, 520f)
        b.vy = (b.vy * 0.4f + geser.y / lama * 0.6f).coerceIn(-520f, 520f)
    }

    fun lepas(b: Gelembung) {
        b.ditarik = false
    }

    private fun kena(b: Gelembung, arah: Float, laju: Float) {
        b.arah = arah
        b.kv = min(4.2f, maxOf(b.kv, laju * 0.045f))
    }

    fun langkah(dt: Float) {
        val isi = isi
        jam += dt
        isi.forEach { b ->
            b.r += (b.tuju - b.r) * min(1f, dt * 5)
            b.kv += (-b.k * 420 - b.kv * 15) * dt
            b.k += b.kv * dt
            if (b.ditarik) return@forEach
            val laju = hypot(b.vx, b.vy)
            if (laju < 3) {
                b.vx += cos(b.fase + jam) * 20 * dt
                b.vy += sin(b.fase + jam) * 20 * dt
            }
            // Laju tenangnya 18 dp per detik.
            val g = if (laju > LAJU) exp(-dt * 0.8f) else 1 + dt * 0.9f
            b.vx *= g
            b.vy *= g
            val belok = sin(jam * 0.5f + b.fase) * 0.35f * dt
            val vx = b.vx
            b.vx = vx * cos(belok) - b.vy * sin(belok)
            b.vy = vx * sin(belok) + b.vy * cos(belok)
            b.x += b.vx * dt
            b.y += b.vy * dt
        }
        repeat(8) { putaran ->
            for (i in isi.indices) for (j in i + 1..isi.lastIndex) tabrak(isi[i], isi[j], putaran == 0)
            isi.forEach(::dinding)
        }
    }

    private fun tabrak(u: Gelembung, v: Gelembung, pantul: Boolean) {
        var dx = v.x - u.x
        val dy = v.y - u.y
        var jarak = hypot(dx, dy)
        if (jarak < 0.01f) {
            dx = 0.01f
            jarak = 0.01f
        }
        val tindih = u.r + v.r + 1 - jarak
        if (tindih <= 0) return
        val nx = dx / jarak
        val ny = dy / jarak
        val mu = if (u.ditarik) 1e6f else u.tuju * u.tuju
        val mv = if (v.ditarik) 1e6f else v.tuju * v.tuju
        val m = mu + mv
        u.x -= nx * tindih * mv / m
        u.y -= ny * tindih * mv / m
        v.x += nx * tindih * mu / m
        v.y += ny * tindih * mu / m
        val dekat = (u.vx - v.vx) * nx + (u.vy - v.vy) * ny
        if (dekat <= 0 || !pantul) return
        val p = 1.92f * dekat / m
        if (!u.ditarik) {
            u.vx -= p * mv * nx
            u.vy -= p * mv * ny
        }
        if (!v.ditarik) {
            v.vx += p * mu * nx
            v.vy += p * mu * ny
        }
        if (dekat > 5) {
            val arah = atan2(ny, nx)
            kena(u, arah, dekat)
            kena(v, arah, dekat)
        }
    }

    private fun dinding(b: Gelembung) {
        val x = b.x.coerceIn(b.r, maxOf(b.r, lebar - b.r))
        if (x != b.x) {
            if ((x > b.x) == (b.vx < 0)) {
                kena(b, 0f, abs(b.vx))
                b.vx *= -0.95f
            }
            b.x = x
        }
        val y = b.y.coerceIn(b.r, maxOf(b.r, tinggi - b.r))
        if (y != b.y) {
            if ((y > b.y) == (b.vy < 0)) {
                kena(b, (PI / 2).toFloat(), abs(b.vy))
                b.vy *= -0.95f
            }
            b.y = y
        }
    }
}

private const val LAJU = 18f

/** Bidang sentuh terkecil 48 dp. */
private const val JARI_TERKECIL = 24f

/**
 * Luas gelembung mengikuti untung totalnya. Yang terkecil dibesarkan supaya namanya terbaca dan mudah diketuk [D],
 * dan semuanya bersama-sama paling banyak mengisi separuh bidang.
 */
fun jariBalon(untung: List<Double>, lebar: Float, tinggi: Float): List<Float> {
    val besar = maxOf(1.0, untung.maxOrNull() ?: 0.0)
    var kecil = 27f
    var batas = lebar * 0.185f
    fun jari() = untung.map { (kecil + (batas - kecil) * sqrt(maxOf(0.0, it) / besar)).toFloat() }
    var hasil = jari()
    while (hasil.sumOf { PI * it * it } > lebar * tinggi * 0.5 && (batas > kecil + 4 || kecil > JARI_TERKECIL)) {
        if (batas > kecil + 4) batas -= 1 else { kecil -= 1; batas = kecil + 4 }
        hasil = jari()
    }
    return hasil
}

/** Nama yang sudah dibagi supaya muat di dalam lingkaran; [ukuran] dalam dp. */
data class NamaBalon(val baris: List<String>, val ukuran: Float)

/**
 * Huruf terbesar dan pembagian baris terpendek yang masih muat. [lebar] mengukur teks pada ukuran tertentu, dalam dp.
 * Bila tidak ada yang muat, namanya dipotong; nama lengkapnya selalu ada di daftar.
 */
fun susunNama(nama: String, jari: Float, skala: Float, lebar: (String, Float) -> Float): NamaBalon {
    val kata = nama.split(' ').filter { it.isNotEmpty() }
    fun bagi(k: List<String>, n: Int): List<List<String>> =
        if (n == 1) listOf(listOf(k.joinToString(" ")))
        else (1..k.size - n + 1).flatMap { a -> bagi(k.drop(a), n - 1).map { listOf(k.take(a).joinToString(" ")) + it } }
    fun muat(baris: List<String>, ukuran: Float): Boolean {
        val tinggi = ukuran * TINGGI_BARIS
        return baris.withIndex().all { (i, t) ->
            val y = maxOf(abs(i - baris.size / 2f), abs(i + 1 - baris.size / 2f)) * tinggi
            y < jari && lebar(t, ukuran) + 10 <= 2 * sqrt(jari * jari - y * y)
        }
    }
    val pilihan = (if (jari >= 46) listOf(14f, 12f, 11f) else listOf(12f, 11f)).map { it * skala }
    for (ukuran in pilihan) for (n in 1..min(3, kata.size)) {
        bagi(kata, n).filter { muat(it, ukuran) }.minByOrNull { b -> b.maxOf { lebar(it, ukuran) } }?.let { return NamaBalon(it, ukuran) }
    }
    var potong = kata.joinToString(" ")
    while (potong.length > 2 && !muat(listOf("$potong…"), pilihan.last())) potong = potong.dropLast(1)
    return NamaBalon(listOf(potong.trim() + "…"), pilihan.last())
}

const val TINGGI_BARIS = 1.25f
