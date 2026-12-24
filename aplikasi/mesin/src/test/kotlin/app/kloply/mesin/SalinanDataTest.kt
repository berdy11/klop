package app.kloply.mesin

import java.io.ByteArrayOutputStream
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SalinanDataTest {
    // Acak supaya tidak bisa dipadatkan menjadi satu potong saja.
    private val isi = "Kopi “susu” 🥛 = 1+1\n" + Random(7).let { r -> CharArray(90_000) { 'a' + r.nextInt(26) }.concatToString() }
    private fun berkas(vararg t: Tabel) = ByteArrayOutputStream().also { tulisExcel(t.toList(), it) }.toByteArray()
    private val catatan = Tabel("Catatan", listOf("Nama"), listOf(listOf(Sel.Teks("Susu"))))

    @Test fun kembaliUtuhLewatFileExcel() {
        val salinan = lembarSalinan("Salinan", "Jangan diubah", isi)
        assertTrue(salinan.baris.size > 3)
        assertTrue(salinan.baris.all { (it.single() as Sel.Teks).isi.length <= 32_767 })
        assertEquals(Salinan.Ada(isi), bukaSalinan(bacaBerkas(berkas(catatan, salinan))))
    }

    @Test fun yangTerpotongAtauBukanEksporDitolak() {
        val s = lembarSalinan("Salinan", "Jangan diubah", isi)
        assertEquals(Salinan.TidakAda, bukaSalinan(bacaBerkas(berkas(catatan))))
        assertEquals(Salinan.TidakAda, bukaSalinan(bacaBerkas(berkas(Tabel(s.nama, s.kolom, s.baris.dropLast(1))))))
        assertEquals(Salinan.LebihBaru, bukaSalinan(bacaBerkas(berkas(Tabel(s.nama, s.kolom, listOf(listOf(Sel.Teks("kloply-data-2"))) + s.baris.drop(1))))))
    }
}
