package app.kloply

import app.kloply.mesin.Bahasa
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Setiap teks punya versi di semua folder `values-xx` dengan isian yang sama, jadi teks baru yang belum diterjemahkan langsung ketahuan. */
class TerjemahanTest {
    private class Isi(val bentuk: List<String>, val jamak: List<String>)

    private val res = File("src/main/res")

    /** Folder terjemahan yang ada, menurut enum Bahasa. */
    private val bahasa = Bahasa.entries.filter { it != Bahasa.ID && File(res, "values-${it.kode}/strings.xml").exists() }

    private fun teks(folder: String): Map<String, Isi> {
        val akar = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(res, "$folder/strings.xml")).documentElement
        fun Element.anak() = (0 until childNodes.length).mapNotNull { childNodes.item(it) as? Element }
        return akar.anak().filter { it.getAttribute("translatable") != "false" }.associate { e ->
            "${e.tagName} ${e.getAttribute("name")}" to
                if (e.tagName == "string") Isi(listOf(e.textContent), emptyList()) else Isi(e.anak().map { it.textContent }, e.anak().map { it.getAttribute("quantity") })
        }
    }

    private val id = teks("values")

    /** Kunci yang sudah ditulis dalam bahasa Indonesia dan Inggris, dan menunggu penerjemah. Kosong bila semuanya selesai. */
    private val menunggu = File("../alat/menunggu_terjemahan.txt").readLines().map { it.substringBefore('#').trim() }.filter { it.isNotEmpty() }.toSet()

    private fun isian(teks: String) = Regex("%(\\d+\\$)?[-,.0-9]*[a-z%]").findAll(teks).map { it.value }.sorted().toList()

    /** Bentuk jamak yang harus ada (cldr-core/supplemental/plurals.json) [S]. Vietnam boleh memakai `one`, yang baru ada di CLDR terbaru. */
    private val jamak = mapOf(
        Bahasa.EN to "one other", Bahasa.ES to "one many other", Bahasa.PT to "one many other", Bahasa.MS to "other", Bahasa.VI to "other", Bahasa.TH to "other",
        Bahasa.TR to "one other", Bahasa.AR to "zero one two few many other",
    ).mapValues { it.value.split(' ').toSet() }

    @Test fun semuaTeksAda() {
        assertTrue(id.size > 1000, "${id.size}")
        assertTrue(Bahasa.EN in bahasa)
        bahasa.forEach { b ->
            val t = teks("values-${b.kode}")
            val boleh = if (b == Bahasa.EN) emptySet() else id.keys.filterTo(HashSet()) { it.substringAfter(' ') in menunggu }
            assertEquals(emptySet(), id.keys - t.keys - boleh, "Belum ada di values-${b.kode}")
            assertEquals(emptySet(), t.keys - id.keys, "values-${b.kode} berisi teks yang tidak ada di values")
        }
    }

    @Test fun isiannyaSama() = bahasa.forEach { b ->
        val beda = teks("values-${b.kode}").filter { (nama, t) ->
            val asal = id[nama] ?: return@filter false
            if ("isian ${nama.substringAfter(' ')}" in menunggu) return@filter false
            if (t.jamak.any { it.isNotEmpty() }) {
                // Bentuk tunggal boleh menulis angkanya sebagai kata.
                isian(asal.bentuk.last()) != isian(t.bentuk.last()) || t.bentuk.any { !isian(asal.bentuk.last()).containsAll(isian(it)) }
            } else {
                asal.bentuk.map(::isian) != t.bentuk.map(::isian)
            }
        }
        assertEquals(emptySet(), beda.keys, "Isiannya berbeda di values-${b.kode}")
    }

    @Test fun bentukJamakLengkap() = bahasa.forEach { b ->
        val harus = jamak.getValue(b)
        val kurang = teks("values-${b.kode}").filterKeys { it.startsWith("plurals ") }.filterValues { t -> (t.jamak.toSet() - if (b == Bahasa.VI) setOf("one") else emptySet()) != harus }
        assertEquals(emptyMap(), kurang.mapValues { it.value.jamak }, "Bentuk jamak di values-${b.kode}")
    }

    /** Kalimat yang masih sama persis dengan bahasa Indonesia berarti lupa diterjemahkan. Melayu memang sering sama. */
    @Test fun tidakAdaKalimatIndonesia() = (bahasa - Bahasa.MS).forEach { b ->
        val sama = teks("values-${b.kode}").filter { (nama, t) -> t.bentuk.any { s -> s.split(' ').size >= 3 && s.count(Char::isLetter) > 10 && s in id.getValue(nama).bentuk } }
        assertEquals(emptyMap(), sama.mapValues { it.value.bentuk }, "values-${b.kode}")
    }

    /**
     * Isian di kalimat Arab bisa berhuruf Latin atau diawali tanda kurang. Tanpa pembungkus U+2068 dan U+2069, tanda bacanya meloncat ke
     * sisi yang salah (Unicode TR9). Dipasang dengan `perl aplikasi/alat/bungkus_arab.pl`.
     */
    @Test fun isianArabTerbungkus() {
        if (Bahasa.AR !in bahasa) return
        val telanjang = Regex("(?<!\u2068)%\\d+\\\$s|%\\d+\\\$s(?!\u2069)")
        // Teks Android menulisnya sebagai kode, bukan hurufnya.
        val sisa = teks("values-ar").filterValues { t -> t.bentuk.any { telanjang.containsMatchIn(it.replace("\\u2068", "\u2068").replace("\\u2069", "\u2069")) } }
        assertEquals(emptySet(), sisa.keys, "Jalankan perl aplikasi/alat/bungkus_arab.pl")
    }

    @Test fun kataYangTidakDipakaiDiInggris() {
        val dilarang = Regex("\\b(theft|thie(f|ves)|steal\\w*|stolen|fraud|culprit|variance|yield|cogs)\\b", RegexOption.IGNORE_CASE)
        assertEquals(emptyMap(), teks("values-en").mapValues { it.value.bentuk }.filterValues { v -> v.any { dilarang.containsMatchIn(it) } })
    }
}
