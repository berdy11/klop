package app.kloply

import app.kloply.mesin.PesanAntar
import app.kloply.mesin.Rentang
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class CabangTest {
    private val konteks get() = RuntimeEnvironment.getApplication()
    private val zona = ZoneId.of("Asia/Makassar")
    private val kini = Instant.parse("2026-12-18T14:00:00Z")
    private val jumat = LocalDate.of(2026, 12, 18)
    private val dua = "6f1c3b52-1c7e-4b0a-9a57-2f0f6f3a9d11"

    @Before fun bersihkan() {
        konteks.deleteDatabase("kloply.db")
    }

    private fun gula(n: Double, cabang: String = Cabang.PERTAMA, id: String = "g$n") =
        Catatan(id, kini, JenisCatatan.BELANJA, "Gula", n, "pak", 15_000, cabang)

    private fun hitungan(id: String, cabang: String, n: Double, saat: Instant = kini) = Hitungan(
        id, jumat, saat, listOf(IsiHitungan("gula", "Gula", n, "pak", 1.0, "pak", 15_000.0, saat)), cabang = cabang,
    )

    @Test fun catatanLamaMenjadiMilikCabangPertama() {
        val basis = BasisData(konteks)
        basis.simpan(gula(1.0))
        basis.simpanHitungan(hitungan("h", Cabang.PERTAMA, 3.0).copy(oleh = listOf("Rina", "Dimas")))
        basis.simpanTanda(mapOf("belanja:g1.0" to Tanda("a", 2, Cabang.PERTAMA), "bahan:gula" to Tanda("b", 1)))
        val catatan = basis.baca()
        val lama = basis.bacaHitungan()
        val tanda = basis.bacaTanda()
        basis.writableDatabase.turunkan(9)
        basis.close()
        BasisData(konteks).use {
            assertEquals(catatan, it.baca())
            assertEquals(lama, it.bacaHitungan())
            assertEquals(tanda, it.bacaTanda())
            // Tanggal yang sama boleh dihitung di tiap cabang.
            it.simpanHitungan(hitungan("h2", dua, 5.0))
            assertEquals(setOf("h", "h2"), it.bacaHitungan().map { h -> h.id }.toSet())
        }
    }

    @Test fun tiapCabangHanyaMelihatCatatannya() {
        val basis = BasisData(konteks)
        BukuCatatan(basis) { kini }.tambah(JenisCatatan.BELANJA, "Gula", 1.0, "pak", 15_000)
        val buku = BukuCatatan(basis, dua) { kini }
        assertTrue(buku.isi.isEmpty())
        buku.tambah(JenisCatatan.BELANJA, "Gula", 2.0, "pak", 30_000)
        assertEquals(listOf(2.0), buku.isi.map { it.jumlah })
        assertEquals(listOf(1.0), buku.untuk(Cabang.PERTAMA).isi.map { it.jumlah })
        assertEquals(2, buku.semua.size)

        val riwayat = BukuHitungan(basis, zona, { LocalTime.of(22, 0) }, dua) { kini }
        basis.simpanHitungan(hitungan("h", Cabang.PERTAMA, 3.0))
        assertTrue(riwayat.isi.isEmpty())

        val tambahan = BukuTambahan(basis, dua) { kini }
        tambahan.simpan(CatatanTim("t", kini, "gula", "Simpan di rak"))
        tambahan.simpan(Cabang(Cabang.PERTAMA, kini, "Panakkukang"))
        assertEquals(dua, tambahan.tim("gula").single().cabang)
        val pertama = BukuTambahan(basis) { kini }
        assertTrue(pertama.tim("gula").isEmpty())
        assertEquals(1, pertama.isi.filterIsInstance<Cabang>().size)
    }

    @Test fun cadanganMembawaCabangnya() {
        val hari = LocalDate.of(2026, 12, 14)
        val r = Rentang(hari, hari.plusDays(6))
        val pindah = Pindah("x", kini, Cabang.PERTAMA, dua, "Gula", 2.0, "pak", 30_000)
        val isi = IsiCadangan(
            emptyList(), emptyList(), listOf(gula(1.0), gula(2.0, dua)), listOf(Penjualan("j", r, kini, listOf(Terjual("m", "Kopi", 3, 20_000)), cabang = dua)),
            listOf(hitungan("h", Cabang.PERTAMA, 3.0), hitungan("h2", dua, 5.0)), emptyMap(), 50_000,
            tambahan = listOf(
                Cabang(Cabang.PERTAMA, kini, "Panakkukang"), Cabang(dua, kini, "Hertasning", kini), pindah, Terima("x", kini, Cabang.PERTAMA, dua, "Gula", 1.5, "pak"),
                CatatanTim("t", kini, "gula", "Simpan di rak", cabang = dua), Promo("o", kini, "m", r, 30.0, 8_000, dua), SetelanAntar(kini, PesanAntar(0.4, 0.2, 0.1)),
                Perubahan("p", kini, Perubahan.JUAL, "Kopi", Keadaan(2.0, "porsi", 40_000, hari), null, dua),
            ),
        )
        val butir = isi.butir()
        val kembali = IsiCadangan.dari(butir.associate { it.kunci to it.data })
        assertEquals(isi.copy(tambahan = emptyList()), kembali.copy(tambahan = emptyList()))
        assertEquals(isi.tambahan.toSet(), kembali.tambahan.toSet())

        val kiriman = susun(isi, emptyMap(), "hp", kini).associate { it.kunci to it.json("PUSAT") }
        fun tempat(kunci: String) = kiriman.getValue(kunci).run { listOf(getString("jenis"), kata("cabang_id"), kata("cabang_ke")) }
        assertEquals(listOf("belanja", "PUSAT", null), tempat("belanja:g1.0"))
        assertEquals(listOf("belanja", dua, null), tempat("belanja:g2.0"))
        assertEquals(listOf("pindah", "PUSAT", dua), tempat("pindah:x"))
        assertEquals(listOf("terima", "PUSAT", dua), tempat("terima:x"))
        assertEquals(listOf("setelan", dua, null), tempat("setelan:tim:t"))
        assertEquals(listOf("setelan", null, null), tempat("setelan:cabang:$dua"))
        // Semua yang memuat harga jual dikirim sebagai harga jual, yang tidak terbaca kepala cabang.
        listOf("harga_jual:promo:o", "harga_jual:antar:pesan", "harga_jual:ubah:p").forEach { assertEquals(listOf("harga_jual", null, null), tempat(it)) }

        // Kabar penghapusannya sampai di cabang yang sama.
        val tanda = butir.associate { it.kunci to Tanda(it.sidik, 1, it.cabang, it.ke) }
        val hapus = susun(isi.copy(catatan = emptyList(), tambahan = emptyList()), tanda, "hp", kini).associate { it.kunci to it.json("PUSAT") }
        assertEquals(listOf("batal", dua), hapus.getValue("belanja:g2.0").run { listOf(getString("jenis"), getString("cabang_id")) })
        assertEquals(listOf("pindah", "PUSAT", dua), hapus.getValue("pindah:x").run { listOf(getString("jenis"), getString("cabang_id"), getString("cabang_ke")) })
        assertTrue(hapus.getValue("pindah:x").getJSONObject("isi").getBoolean("hapus"))
    }

    @Test fun hanyaYangBerbedaDitulis() {
        val basis = BasisData(konteks)
        val kosong = IsiCadangan(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyMap(), 50_000)
        val b = Bahan("gula", "Gula", "gram", "pak", 1000.0, 15_000, kini, false)
        val m = Menu("m", "Teh", Kelompok.entries.first(), 5_000, listOf(IsiResep("gula", 10.0)), 0, false)
        val satu = kosong.copy(
            bahan = listOf(b), menu = listOf(m), catatan = listOf(gula(1.0), gula(2.0, dua)), hitungan = listOf(hitungan("a", Cabang.PERTAMA, 1.0), hitungan("b", dua, 2.0)),
            tambahan = listOf(Cabang(dua, kini, "Hertasning")),
        )
        basis.terapkan(kosong, satu, mapOf("bahan:gula" to Tanda("s", 1)))
        assertEquals(satu.catatan.toSet(), basis.baca().toSet())
        assertEquals(satu.menu, basis.bacaMenu())
        // Bahannya dilepas bersama resepnya, dan dua hitungan bertukar tempat di tanggal yang sama.
        val lain = satu.copy(
            bahan = emptyList(), menu = listOf(m.copy(resep = emptyList())), catatan = listOf(gula(1.0).copy(jumlah = 4.0)),
            hitungan = listOf(hitungan("a", dua, 1.0), hitungan("b", Cabang.PERTAMA, 2.0)), tambahan = emptyList(),
        )
        basis.terapkan(satu, lain, emptyMap())
        assertEquals(lain.catatan, basis.baca())
        assertTrue(basis.bacaBahan().isEmpty())
        assertEquals(lain.menu, basis.bacaMenu())
        assertEquals(lain.hitungan.toSet(), basis.bacaHitungan().toSet())
        assertTrue(basis.bacaTambahan().isEmpty())
        assertNull(basis.bacaTanda()["bahan:gula"]!!.cabang)
    }
}
