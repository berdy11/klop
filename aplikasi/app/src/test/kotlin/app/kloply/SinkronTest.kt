package app.kloply

import app.kloply.mesin.Negara
import app.kloply.mesin.Rentang
import app.kloply.mesin.negara
import java.time.LocalDate
import java.time.LocalTime
import java.util.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Dua HP atau lebih dengan satu server tiruan. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SinkronTest {
    private val server = ServerTiruan()
    private val jumat = LocalDate.of(2026, 12, 18)
    private val dua = "6f1c3b52-1c7e-4b0a-9a57-2f0f6f3a9d11"
    private val orangKepala = "20000000-0000-0000-0000-000000000000"

    /** Satu HP dan buku yang tampil di layarnya. */
    private inner class Pegangan(val hp: Hp, var u: Usaha) {
        val c get() = hp.cadangan
        suspend fun samakan() = c.samakan(u)

        /** Tanpa internet selama [kerja]. */
        suspend fun luring(kerja: () -> Unit) {
            server.putus = true
            kerja()
            samakan()
            server.putus = false
        }

        /** Seperti menutup lalu membuka aplikasinya: semuanya dibaca lagi dari simpanan. */
        fun bukaLagi() = Pegangan(Hp(server, nama).also { it.kini = hp.kini }, hp.usaha(u.cabang)).also { it.u = it.hp.usaha(u.cabang) }
        val nama get() = (hp.konteks as KonteksHp).getDatabasePath("").name
    }

    private suspend fun pertama(nama: String = "a"): Pegangan = Hp(server, nama).let { hp ->
        Pegangan(hp, hp.berisi()).also {
            hp.masuk()
            it.samakan()
            assertEquals(KeadaanCadangan.BERES, hp.cadangan.keadaan)
        }
    }

    private suspend fun kedua(nama: String = "b"): Pegangan = Hp(server, nama).let { hp ->
        hp.masuk()
        assertEquals(HasilSambung.DIKEMBALIKAN, hp.cadangan.setelahMasuk(hp.usaha().untukCadangan()))
        Pegangan(hp, hp.usaha())
    }

    private fun kejadian() = server.tempat.first().kejadian

    private fun isi(u: Usaha) = u.untukCadangan().butir().associate { it.kunci to it.data.toString() }.toSortedMap()

    /** Setelah beberapa putaran, isinya sama persis di layar dan di basis data, dan tidak ada yang dikirim lagi. */
    private suspend fun tuntas(vararg hp: Pegangan, putaran: Int = 4) {
        repeat(putaran) { hp.forEach { it.samakan() } }
        val sudah = kejadian().size
        repeat(2) { hp.forEach { it.samakan() } }
        assertEquals(emptyList(), kejadian().drop(sudah).map { it.getJSONObject("isi").toString() }, "masih saling membalas")
        hp.forEach {
            assertEquals(KeadaanCadangan.BERES, it.c.keadaan)
            assertEquals(0, it.c.tertunda)
            assertEquals(isi(it.u), isi(it.hp.usaha()), "layar dan basis data")
        }
        val a = isi(hp.first().u)
        hp.drop(1).forEach { b -> isi(b.u).let { x -> assertEquals(a.filter { x[it.key] != it.value } to emptyMap(), x.filter { it.key in a && a[it.key] != it.value } to x.filterKeys { it !in a }) } }
    }

    private fun Usaha.belanja(n: Double, nama: String = "Gula aren cair") = buku.tambah(JenisCatatan.BELANJA, nama, n, "botol", 58_000)

    @Test fun halYangBerbedaMasukKeKeduanya() = runBlocking<Unit> {
        val a = pertama()
        val b = kedua()
        val sudah = kejadian().size
        repeat(2) { b.samakan(); a.samakan() }
        // jsonb mengubah urutan kuncinya; itu bukan perubahan.
        assertEquals(sudah, kejadian().size)
        val beli = a.u.belanja(2.0)
        a.u.setup.nama = "Kedai Senja"
        a.u.daftar.ubahHarga(a.u.daftar.cariBahan("Gula aren cair")!!, "botol", 1000.0, 38_500)
        b.u.setup.jam = LocalTime.of(20, 0)
        b.u.setelan.batasRp = 50_000
        val es = b.u.daftar.tambahMenu("Es jeruk", Kelompok.NON_KOPI, 10_000)
        a.samakan()
        tuntas(b, a)
        assertTrue(beli in b.u.buku.semua)
        assertEquals(es, a.u.daftar.menu(es.id))
        assertEquals(38_500, b.u.daftar.cariBahan("Gula aren cair")!!.harga)
        // Nama dari satu HP dan jam dari HP lain sama-sama tetap.
        listOf(a, b).forEach { assertEquals(listOf<Any?>("Kedai Senja", LocalTime.of(20, 0), 50_000L), listOf(it.u.setup.nama, it.u.setup.jam, it.u.setelan.batasRp)) }
        assertEquals("Kedai Senja", server.tempat.single().nama)
    }

    /** Pilihan bahan paket Gratis (P3) ikut cadangan, dan perubahan terakhir berlaku di kedua HP. */
    @Test fun pilihanBahanYangDipantauIkutKeHpLain() = runBlocking<Unit> {
        val a = pertama()
        val id = a.u.daftar.bahanDihitung.map { it.id }
        a.u.tambahan.simpan(Dipantau(a.u.tambahan.sekarang(), id.take(2)))
        a.samakan()
        val b = kedua()
        tuntas(a, b)
        assertEquals(id.take(2), b.u.tambahan.dipantau?.isi)
        b.u.tambahan.simpan(Dipantau(b.u.tambahan.sekarang(), id.drop(1).take(2)))
        tuntas(b, a)
        assertEquals(id.drop(1).take(2), a.u.tambahan.dipantau?.isi)
        assertEquals(id.drop(1).take(2), a.hp.usaha().tambahan.dipantau?.isi)
    }

    @Test fun halYangSamaMemakaiYangBelumTerkirimLaluYangTerakhir() = runBlocking<Unit> {
        val a = pertama()
        val b = kedua()
        val beli = a.u.buku.semua.first { it.jenis == JenisCatatan.BELANJA }
        a.u.buku.simpan(beli.copy(jumlah = 7.0))
        a.samakan()
        b.u.buku.simpan(beli.copy(jumlah = 8.0))
        tuntas(b, a)
        assertEquals(8.0, a.u.buku.semua.first { it.id == beli.id }.jumlah)
        // Isi yang kembali ke semula tetap sampai.
        a.u.buku.simpan(beli)
        tuntas(a, b)
        assertEquals(beli, b.u.buku.semua.first { it.id == beli.id })
    }

    @Test fun yangDihapusTidakMenghilangkanYangBaruDiubah() = runBlocking<Unit> {
        val a = pertama()
        val b = kedua()
        val beli = a.u.buku.semua.first { it.jenis == JenisCatatan.BELANJA }
        val latte = a.u.daftar.cariMenu("Cafe latte")!!
        val tubruk = a.u.daftar.cariMenu("Americano")!!
        a.u.buku.hapus(beli)
        a.u.daftar.hapusMenu(latte)
        a.samakan()
        // Belum terkirim: jumlah belanja dan harga jual saja. Resepnya ikut kembali.
        b.u.buku.simpan(beli.copy(jumlah = 9.0))
        b.u.daftar.ubahMenu(latte.copy(hargaJual = 27_000))
        b.u.daftar.hapusMenu(tubruk)
        a.u.daftar.ubahMenu(tubruk.copy(hargaJual = 19_000))
        b.samakan()
        tuntas(a, b)
        assertEquals(9.0, a.u.buku.semua.first { it.id == beli.id }.jumlah)
        assertEquals(latte.resep, a.u.daftar.menu(latte.id)!!.resep)
        assertEquals(27_000, a.u.daftar.menu(latte.id)!!.hargaJual)
        // Yang diubah di sini setelah dihapus di sana juga kembali utuh.
        assertEquals(tubruk.resep, b.u.daftar.menu(tubruk.id)!!.resep)
        // Yang dihapus dan sudah sampai tetap terhapus.
        a.u.buku.hapus(a.u.buku.semua.first { it.id == beli.id })
        tuntas(a, b)
        assertTrue(b.u.buku.semua.none { it.id == beli.id })
    }

    @Test fun bahanYangDihapusKembaliBilaBaruDipakaiResepDiHpLain() = runBlocking<Unit> {
        val a = pertama()
        val tisu = a.u.daftar.tambahBahanHitung("Tisu", "lembar", "pak", 250.0)
        a.samakan()
        val b = kedua()
        a.u.daftar.batalTambah(a.u.daftar.bahan(tisu.id)!!)
        a.samakan()
        assertNull(a.u.daftar.bahan(tisu.id))
        val latte = b.u.daftar.cariMenu("Cafe latte")!!
        b.u.daftar.ubahMenu(latte.copy(resep = latte.resep + IsiResep(tisu.id, 2.0)))
        // Kirimannya sampai sebelum b tahu bahannya sudah dihapus.
        b.c.selaraskan(b.u.untukCadangan())
        tuntas(a, b)
        assertEquals(2.0, a.u.daftar.menu(latte.id)!!.resep.last().jumlah)
        assertEquals("Tisu", a.u.daftar.bahan(tisu.id)!!.nama)
    }

    @Test fun hitunganTanggalYangSamaDigabungPerBahan() = runBlocking<Unit> {
        val a = pertama()
        val b = kedua()
        val besok = jumat.plusDays(1)
        listOf(a to listOf(3.0, 4.0, null), b to listOf(null, 5.0, 6.0)).forEachIndexed { i, (p, n) ->
            p.hp.kini = p.hp.kini.plusSeconds(86_400L + i * 60)
            val h = p.u.hitungan
            n.forEachIndexed { j, x -> h[h.bahan[j]] = x }
            p.u.riwayat.kirim(h, besok)
            h.kosongkan()
        }
        a.u.riwayat.taruh(a.u.riwayat.untuk(besok)!!.copy(oleh = listOf("Rina")))
        val id = minOf(a.u.riwayat.untuk(besok)!!.id, b.u.riwayat.untuk(besok)!!.id)
        a.samakan()
        tuntas(b, a)
        val jadi = a.u.riwayat.semua.single { it.sampai == besok }
        assertEquals(id, jadi.id)
        assertEquals(setOf(3.0, 5.0, 6.0), jadi.isi.map { it.jumlah }.toSet())
        // Angka yang tidak dipakai tetap terbaca di riwayat perubahan, satu kali.
        val jejak = b.u.tambahan.perubahan.single()
        assertEquals(listOf(4.0, 5.0), listOf(jejak.lama.jumlah, jejak.baru!!.jumlah))
        assertEquals(Perubahan.HITUNG, jejak.jenis)
        if (id == jadi.id && a.u.riwayat.untuk(besok)!!.oleh.isNotEmpty()) assertEquals(listOf("Rina"), jadi.oleh)
        assertTrue(kejadian().none { "Rina" in it.toString() })
    }

    @Test fun penjualanYangBertindihMemakaiYangLebihBaru() = runBlocking<Unit> {
        val a = pertama()
        val b = kedua()
        val kopi = a.u.daftar.cariMenu("Kopi susu gula aren")!!
        val r = Rentang(jumat.plusDays(1), jumat.plusDays(3))
        a.u.jual.simpan(a.u.jual.baru(r, listOf(Terjual(kopi.id, kopi.nama, 30, 18_000))), emptyList())
        b.hp.kini = b.hp.kini.plusSeconds(600)
        val baru = b.u.jual.baru(Rentang(jumat.plusDays(3)), listOf(Terjual(kopi.id, kopi.nama, 12, 18_000)))
        b.u.jual.simpan(baru, emptyList())
        b.samakan()
        tuntas(a, b)
        assertEquals(listOf(baru.id), a.u.jual.semua.filter { it.rentang.bentrok(r) }.map { it.id })
        assertEquals(30.0 to 12.0, a.u.tambahan.perubahan.single().let { it.lama.jumlah to it.baru!!.jumlah })
    }

    @Test fun bahanBernamaSamaDigabungOlehHpYangBahannyaDipakai() = runBlocking<Unit> { gabungTisu(false) }

    @Test fun bahanBernamaSamaDigabungOlehHpYangBahannyaDilepas() = runBlocking<Unit> { gabungTisu(true) }

    private suspend fun gabungTisu(dilepas: Boolean) {
        val a = pertama()
        val b = kedua()
        val milik = listOf(a to "Tisu", b to "tisu ").map { (p, nama) -> p.u.daftar.tambahBahanHitung(nama, "lembar", "pak", 250.0) }
        val latte = b.u.daftar.cariMenu("Cafe latte")!!
        b.u.daftar.ubahMenu(latte.copy(resep = latte.resep + IsiResep(milik[1].id, 2.0)))
        a.u.daftar.ubahMenu(a.u.daftar.cariMenu("Americano")!!.let { it.copy(resep = it.resep + IsiResep(milik[0].id, 1.0)) })
        a.u.daftar.ubahHarga(a.u.daftar.bahan(milik[0].id)!!, "pak", 250.0, 9_000)
        listOf(a, b).forEachIndexed { i, p ->
            p.u.tambahan.simpan(CatatanTim("tim$i", p.hp.kini, milik[i].id, "Simpan di rak"))
            p.u.riwayat.taruh(Hitungan("h$i", jumat.plusDays(2L + i), p.hp.kini, listOf(IsiHitungan(milik[i].id, "Tisu", 2.0, "pak", 250.0, "lembar", null, p.hp.kini))))
            // Hitungan yang sedang berjalan.
            p.u.hitungan[p.u.hitungan.bahan.first { it.id == milik[i].id }] = 7.0 + i
        }
        // Yang menggabungkan adalah HP yang mengambil belakangan.
        val (dulu, lalu) = if ((milik[0].id < milik[1].id) == dilepas) a to b else b to a
        dulu.samakan()
        tuntas(lalu, dulu)
        val id = milik.minOf { it.id }
        listOf(a, b).forEachIndexed { i, p ->
            assertEquals(listOf(id), p.u.daftar.bahan.filter { samaNama(it.nama, "Tisu") }.map { it.id })
            assertEquals(9_000, p.u.daftar.bahan(id)!!.harga)
            assertEquals(listOf(id, id), listOf("Cafe latte", "Americano").map { p.u.daftar.cariMenu(it)!!.resep.last().bahanId })
            assertEquals(listOf(id, id), p.u.riwayat.semua.takeLast(2).map { it.isi.single().bahanId })
            assertEquals(2, p.u.tambahan.tim(id).size)
            assertEquals(7.0 + i, p.u.hitungan[p.u.hitungan.bahan.single { it.id == id }])
            assertEquals(mapOf(id to 7.0 + i), SimpananHp(p.hp.konteks).baca())
        }
    }

    @Test fun lamaTanpaInternetLaluTersambung() = runBlocking<Unit> {
        val a = pertama()
        val b = kedua()
        b.luring {
            repeat(30) { b.u.belanja(1.0 + it) }
            b.u.daftar.tambahMenu("Es jeruk", Kelompok.NON_KOPI, 10_000)
        }
        assertEquals(KeadaanCadangan.MENUNGGU, b.c.keadaan)
        assertTrue(b.c.tertunda > 30)
        repeat(20) { a.u.belanja(100.0 + it) }
        a.u.buku.hapus(a.u.buku.semua.last())
        a.samakan()
        // Aplikasinya sempat ditutup sebelum tersambung lagi.
        val lagi = b.bukaLagi()
        tuntas(lagi, a)
        assertEquals(50, a.u.buku.semua.count { it.satuan == "botol" })
    }

    @Test fun terputusDiTengahHalamanTidakMengubahApaPun() = runBlocking<Unit> {
        val a = pertama()
        val b = kedua()
        repeat(20) { a.u.belanja(100.0 + it) }
        a.samakan()
        val sebelum = isi(b.u)
        val beli = b.u.belanja(1.0)
        for (n in 0..2) {
            server.putusSetelah = n
            b.samakan()
            assertEquals(KeadaanCadangan.MENUNGGU, b.c.keadaan)
            assertEquals(sebelum, isi(b.u).filterKeys { beli.id !in it })
            assertEquals(isi(b.u), isi(b.hp.usaha()))
        }
        // Semua sudah ditarik, tetapi kirimannya terputus.
        server.putusSetelah = 4
        b.samakan()
        assertEquals(20, b.u.buku.semua.count { it.jumlah >= 100 })
        assertEquals(1, b.c.tertunda)
        tuntas(b, a)
    }

    @Test fun jawabanYangHilangTidakMenimpaPerubahanHpLain() = runBlocking<Unit> {
        val a = pertama()
        val b = kedua()
        val beli = a.u.buku.semua.first { it.jenis == JenisCatatan.BELANJA }
        a.u.buku.simpan(beli.copy(jumlah = 7.0))
        // Kirimannya sampai di server, tetapi jawabannya tidak pernah sampai.
        server.sebelum["kejadian_kirim"] = { server.jawabanHilang = true }
        a.samakan()
        server.jawabanHilang = false
        assertEquals(1, a.c.tertunda)
        b.samakan()
        assertEquals(7.0, b.u.buku.semua.first { it.id == beli.id }.jumlah)
        b.u.buku.simpan(beli.copy(jumlah = 8.0))
        b.samakan()
        val sudah = kejadian().size
        tuntas(a, b)
        assertEquals(8.0, a.u.buku.semua.first { it.id == beli.id }.jumlah)
        assertEquals(sudah, kejadian().size)
    }

    @Test fun kejadianDariVersiLebihBaruDibiarkan() = runBlocking<Unit> {
        val a = pertama()
        val b = kedua()
        fun sisip(jenis: String, kunci: String, data: JSONObject) {
            kejadian() += JSONObject().put("id", "asing-$kunci").put("urut", kejadian().size + 1).put("jenis", jenis).put("cabang_id", JSONObject.NULL)
                .put("cabang_ke", JSONObject.NULL).put("oleh", "x").put("isi", JSONObject().put("kunci", kunci).put("data", data))
        }
        val gula = b.u.daftar.cariBahan("Gula aren cair")!!
        sisip("setelan", "setelan:ramalan:x", JSONObject().put("saat", 1).put("hari", 7))
        sisip("bahan", "bahan:${gula.id}", JSONObject().put("bentuk", "baru"))
        val sudah = kejadian().size
        tuntas(a, b)
        assertEquals(sudah, kejadian().size)
        assertEquals(gula, b.u.daftar.bahan(gula.id))
        // Setelah aplikasinya diperbarui, semuanya ditarik ulang, supaya yang kini dikenal ikut masuk.
        val simpanan = DrafHp(b.hp.konteks, "cadangan")
        assertEquals(BuildConfig.VERSION_CODE.toString(), simpanan.baca()["asing"])
        simpanan.tulis(simpanan.baca() + ("asing" to "0"))
        val lagi = b.bukaLagi()
        val halaman = server.panggilan.count { it == "kejadian" }
        lagi.samakan()
        assertTrue(server.panggilan.count { it == "kejadian" } - halaman > 2)
        tuntas(lagi, a)
        assertEquals(sudah, kejadian().size)
    }

    @Test fun penggunaLamaTidakKehilanganYangBelumTerkirim() = runBlocking<Unit> {
        // Versi lama hanya mengirim, tidak pernah mengambil, dan tidak mengingat nomor urut.
        val hp = Hp(server, "a")
        val a = Pegangan(hp, hp.berisi())
        hp.masuk()
        hp.kirim(a.u)
        val b = kedua()
        b.u.belanja(3.0)
        b.u.setup.nama = "Kedai Senja"
        b.c.selaraskan(b.u.untukCadangan())
        val belum = a.u.belanja(4.0)
        val dihapus = a.u.buku.semua.first { it.jenis == JenisCatatan.BASI }
        a.u.buku.hapus(dihapus)
        val simpanan = DrafHp(hp.konteks, "cadangan")
        simpanan.tulis(simpanan.baca() - "urut" - "dasar")
        val lagi = a.bukaLagi()
        lagi.samakan()
        assertTrue(belum in lagi.u.buku.semua)
        assertTrue(dihapus !in lagi.u.buku.semua)
        assertEquals(1, lagi.u.buku.semua.count { it.jumlah == 3.0 })
        assertEquals("Kedai Senja", lagi.u.setup.nama)
        tuntas(lagi, b)
    }

    /** HP baru menebak Amerika, tetapi usahanya dibuat aplikasi versi lama yang tidak menyimpan negaranya: tetap rupiah. */
    @Test fun hpBaruIkutNegaraUsahanya() = runBlocking<Unit> {
        val a = pertama()
        assertTrue(kejadian().none { "\"negara\"" in it.toString() })
        val hp = Hp(server, "b")
        DrafHp(hp.konteks, "setup").tulis(mapOf(KUNCI_NEGARA to "US"))
        hp.masuk()
        assertEquals(HasilSambung.DIKEMBALIKAN, hp.cadangan.setelahMasuk(hp.usaha().untukCadangan()))
        val b = Pegangan(hp, hp.usaha())
        assertEquals("ID", b.u.setup.negara.kode)
        assertEquals(isi(a.u), isi(b.u))
        tuntas(a, b)
    }

    /** Dua HP memilih negara berbeda saat terputus: uang yang sudah tersimpan di usaha yang dipakai, dan yang lain dikosongkan, bukan dicampur. */
    @Test fun duaMataUangTidakPernahDicampur() = runBlocking<Unit> {
        val hp = Hp(server, "a")
        val a = Pegangan(hp, hp.usaha().apply { setup.nama = "Shade Coffee"; setup.jenis = JenisUsaha.KOPI; setup.selesai = true })
        hp.masuk()
        a.samakan()
        val b = kedua()
        a.luring {
            assertTrue(a.u.gantiNegara(Negara.dari("US")!!))
            a.u.belanja(1.0)
        }
        b.luring { b.u.belanja(2.0) }
        a.samakan()
        b.samakan()
        tuntas(a, b)
        listOf(a, b).forEach {
            assertEquals("US", it.u.setup.negara.kode)
            assertEquals(500L, it.u.setelan.batasRp)
            assertEquals(mapOf(1.0 to 58_000L, 2.0 to null), it.u.buku.semua.associate { c -> c.jumlah to c.nilaiRp })
        }
        assertEquals(1, b.c.uangDikosongkan)
        assertEquals(0, a.c.uangDikosongkan)
        negara = Negara.INDONESIA
    }

    @Test fun mengulangTarikanTidakMengubahApaPun() = runBlocking<Unit> {
        val a = pertama()
        val b = kedua()
        a.u.belanja(2.0)
        b.u.buku.hapus(b.u.buku.semua.first())
        b.u.daftar.hapusMenu(b.u.daftar.cariMenu("Cafe latte")!!)
        tuntas(a, b)
        val sudah = kejadian().size
        // Aplikasinya mati tepat setelah basis datanya tertulis, sebelum nomor urutnya sempat disimpan.
        val simpanan = DrafHp(b.hp.konteks, "cadangan")
        simpanan.tulis(simpanan.baca() - "urut")
        val lagi = b.bukaLagi()
        val sebelum = isi(lagi.u)
        lagi.samakan()
        assertEquals(sebelum, isi(lagi.u))
        assertEquals(sudah, kejadian().size)
        tuntas(lagi, a)
    }

    @Test fun daftarBahanTidakBergantiSelamaMenghitung() = runBlocking<Unit> {
        val a = pertama()
        val b = kedua()
        a.u.daftar.tambahBahanHitung("Tisu", "lembar", "pak", 250.0)
        a.samakan()
        b.c.tahanMenu = true
        val beli = b.u.belanja(2.0)
        b.samakan()
        assertNull(b.u.daftar.cariBahan("Tisu"))
        a.samakan()
        // Yang dicatat selama itu tetap terkirim.
        assertTrue(beli in a.u.buku.semua)
        b.c.tahanMenu = false
        tuntas(b, a)
        assertNotNull(b.u.daftar.cariBahan("Tisu"))
    }

    @Test fun isiYangBerubahSaatDigabungTidakTertimpa() = runBlocking<Unit> {
        val a = pertama()
        val b = kedua()
        a.u.belanja(2.0)
        a.samakan()
        var beli: Catatan? = null
        server.sebelum["kejadian"] = { beli = b.u.belanja(5.0) }
        b.samakan()
        assertTrue(beli in b.u.buku.semua)
        assertEquals(1, b.u.buku.semua.count { it.jumlah == 2.0 })
        // Isi HP yang diganti dari luar tidak ditulis lagi oleh penyamaan yang masih berjalan.
        a.u.belanja(3.0)
        a.samakan()
        server.sebelum["kejadian"] = { b.c.isiAkanDiganti() }
        b.samakan()
        assertEquals(0, b.hp.usaha().buku.semua.count { it.jumlah == 3.0 })
        tuntas(b, a)
    }

    // ---------- Cabang ----------

    private fun cabang(u: Usaha, id: String, nama: String) = u.tambahan.simpan(Cabang(id, u.buku.sekarang(), nama))
    private fun diServer() = server.tempat.first().semuaCabang.map { it.nama to (it.ditutup != null) }

    @Test fun cabangDibuatDinamaiDanDitutupSetelahCatatannyaSampai() = runBlocking<Unit> {
        val a = pertama()
        val b = kedua()
        cabang(a.u, Cabang.PERTAMA, "Dago")
        cabang(a.u, dua, "Antapani")
        val u2 = a.hp.usaha(dua)
        u2.belanja(2.0)
        a.u = u2
        tuntas(a, b)
        assertEquals(listOf("Dago" to false, "Antapani" to false), diServer())
        assertEquals(1, b.hp.usaha(dua).buku.isi.size)
        assertEquals(2, b.u.cabangBuka.size)

        // Dua cabang bertukar nama.
        cabang(a.u, Cabang.PERTAMA, "Antapani")
        cabang(a.u, dua, "Dago")
        tuntas(a, b)
        assertEquals(listOf("Antapani" to false, "Dago" to false), diServer())

        val terakhir = a.u.belanja(9.0)
        a.u.tambahan.simpan(a.u.semuaCabang.last().copy(ditutup = a.hp.kini))
        a.samakan()
        // Masih bisa diurungkan; server tidak bisa membuka cabang lagi.
        assertEquals(false, diServer().last().second)
        a.hp.kini = a.hp.kini.plusSeconds(61)
        a.samakan()
        assertEquals(true, diServer().last().second)
        assertTrue(kejadian().any { terakhir.id in it.toString() })
        tuntas(b, a)

        // HP lain yang terlambat: catatannya tidak bisa masuk lagi, tetapi antreannya tidak macet.
        val b2 = Pegangan(b.hp, b.hp.usaha(dua))
        b2.u.belanja(4.0)
        val lain = b2.hp.usaha().belanja(6.0)
        b2.u = b2.hp.usaha(dua)
        b2.samakan()
        assertEquals(KeadaanCadangan.BERES, b2.c.keadaan)
        a.samakan()
        assertTrue(lain in a.u.buku.semua)
        assertTrue(a.u.buku.semua.none { it.jumlah == 4.0 })
        assertEquals(1, b2.hp.usaha(dua).buku.isi.count { it.jumlah == 4.0 })
    }

    @Test fun cabangBernamaSamaDariDuaHpTetapBerbeda() = runBlocking<Unit> {
        val a = pertama()
        cabang(a.u, Cabang.PERTAMA, "Dago")
        a.samakan()
        val b = kedua()
        val id = listOf("7f1c3b52-1c7e-4b0a-9a57-2f0f6f3a9d11", "8f1c3b52-1c7e-4b0a-9a57-2f0f6f3a9d11")
        cabang(a.u, id[0], "Antapani")
        b.hp.kini = b.hp.kini.plusSeconds(5)
        server.tempat.single().batas = 5
        // Keduanya dikirim sebelum saling tahu: nama di server diberi angka lebih dulu.
        a.samakan()
        cabang(b.u, id[1], "antapani")
        b.c.selaraskan(b.u.untukCadangan())
        assertEquals(3, diServer().map { it.first.lowercase() }.distinct().size)
        tuntas(b, a)
        assertEquals(listOf("Dago", "Antapani", "antapani 2"), a.u.semuaCabang.map { it.nama })
        assertEquals(a.u.semuaCabang.map { it.nama to false }, diServer())
    }

    @Test fun batasDanKunciCabangTidakMenghentikanCabangLain() = runBlocking<Unit> {
        val a = pertama()
        server.tempat.single().batas = 1
        cabang(a.u, Cabang.PERTAMA, "Dago")
        cabang(a.u, dua, "Antapani")
        val u2 = a.hp.usaha(dua)
        u2.belanja(2.0)
        a.u = a.hp.usaha()
        val beli = a.u.belanja(3.0)
        a.samakan()
        assertEquals(KeadaanCadangan.MASALAH, a.c.keadaan)
        assertEquals(R.string.cadang_batas_cabang, a.c.sebab)
        assertEquals(1, a.c.tertunda)
        assertTrue(kejadian().any { beli.id in it.toString() })
        server.tempat.single().batas = 3
        a.samakan()
        assertEquals(KeadaanCadangan.BERES, a.c.keadaan)

        // SQL 003: cabang di luar batas paket hanya bisa dibaca.
        server.tiga = true
        server.tempat.single().terkunci += dua
        a.u = a.hp.usaha(dua)
        a.u.belanja(4.0)
        a.u = a.hp.usaha()
        val lain = a.u.belanja(5.0)
        a.samakan()
        assertEquals(R.string.cadang_cabang_dikunci, a.c.sebab)
        assertEquals(1, a.c.tertunda)
        assertTrue(kejadian().any { lain.id in it.toString() })
        server.tempat.single().terkunci.clear()
        a.samakan()
        val b = kedua()
        tuntas(a, b)
    }

    @Test fun cabangYangDibukaPemilikMenjadiYangDipakai() = runBlocking<Unit> {
        val a = bercabang()
        server.tiga = true
        val t = server.tempat.single()
        t.terkunci += dua
        a.hp.setelan.cabang = dua
        a.u = a.hp.usaha(dua)
        val beli = a.u.belanja(4.0)
        a.samakan()
        assertEquals(KeadaanCadangan.BERES, a.c.keadaan)
        assertTrue(kejadian().any { beli.id in it.toString() })
        assertEquals(setOf(t.semuaCabang.first().id), t.terkunci.toSet())
    }

    // ---------- Kepala cabang ----------

    private suspend fun kepala(nama: String = "k"): Pegangan {
        val hp = Hp(server, nama)
        server.orang = orangKepala
        hp.masuk()
        assertNull(hp.cadangan.sambungAnggota(server.tempat.first().id))
        server.orang = server.tempat.first().pemilik
        return Pegangan(hp, hp.usaha(hp.setelan.cabang))
    }

    private suspend fun bercabang() = pertama().also { a ->
        cabang(a.u, Cabang.PERTAMA, "Dago")
        cabang(a.u, dua, "Antapani")
        a.u = a.hp.usaha(dua).also { it.belanja(2.0) }
        a.u = a.hp.usaha()
        a.samakan()
        server.tempat.single().anggota[orangKepala] = dua
    }

    @Test fun kepalaCabangHanyaMenerimaDanMengirimCabangnya() = runBlocking<Unit> {
        val a = bercabang()
        val k = kepala()
        assertEquals(Peran.KEPALA, k.c.peran)
        assertEquals(dua, k.c.cabangKu)
        assertEquals(dua, k.u.cabang)
        assertEquals(listOf(2.0), k.u.buku.semua.map { it.jumlah })
        assertTrue(k.u.jual.semua.isEmpty())
        assertTrue(k.u.daftar.semuaMenu.isNotEmpty() && k.u.daftar.semuaMenu.all { it.hargaJual == null })
        val sudah = kejadian().size
        repeat(2) { k.samakan() }
        assertEquals(sudah, kejadian().size)

        val beli = k.u.belanja(5.0)
        k.u.riwayat.taruh(Hitungan("hk", jumat, k.hp.kini, listOf(IsiHitungan("x", "Gula aren cair", 1.0, "botol", 1000.0, "ml", null, k.hp.kini)), cabang = dua))
        k.u.tambahan.simpan(CatatanTim("tk", k.hp.kini, "x", "Simpan di rak", cabang = dua))
        // Menu, bahan, dan setelan bersama tidak pernah ditulis dari sini: server yang dipakai.
        val latte = k.u.daftar.cariMenu("Cafe latte")!!
        k.u.daftar.ubahMenu(latte.copy(nama = "Latte", hargaJual = 1))
        k.u.daftar.tambahBahanHitung("Tisu", "lembar", "pak", 250.0)
        k.u.setelan.batasRp = 1
        k.samakan()
        assertEquals(KeadaanCadangan.BERES, k.c.keadaan)
        assertEquals(latte, k.u.daftar.menu(latte.id))
        assertNull(k.u.daftar.cariBahan("Tisu"))
        // Tanpa SQL 003 keterangan cabangnya ditahan, dan yang lain tetap terkirim.
        assertEquals(setOf("belanja", "hitung"), kejadian().drop(sudah).map { it.getString("jenis") }.toSet())
        server.tiga = true
        val lagi = k.bukaLagi()
        lagi.samakan()
        assertEquals("setelan", kejadian().last().getString("jenis"))
        val akhir = kejadian().size
        repeat(3) { lagi.samakan() }
        assertEquals(akhir, kejadian().size)

        a.samakan()
        assertTrue(beli in a.u.buku.semua)
        assertEquals("Cafe latte", a.u.daftar.menu(latte.id)!!.nama)
        assertTrue(a.u.setelan.batasRp != 1L)
        // Resep yang diubah pemilik sampai di sana.
        a.u.daftar.ubahMenu(latte.copy(nama = "Latte panas"))
        a.samakan()
        lagi.samakan()
        assertEquals("Latte panas", lagi.u.daftar.menu(latte.id)!!.nama)
    }

    /** Kedua sisinya sudah ada di kedua HP; yang dibetulkan dan yang dihapus harus sampai, bukan dikirim balik yang lama. */
    @Test fun pindahanYangDibetulkanAtauDihapusSampaiDiHpLain() = runBlocking<Unit> {
        val a = bercabang()
        val b = kedua()
        val susu = "Susu UHT full cream"
        val satu = a.u.catatPindah(Cabang.PERTAMA, dua, susu, 4.0, "kotak", a.hp.kini, sampai = true)
        val lain = a.u.catatPindah(Cabang.PERTAMA, dua, susu, 2.0, "kotak", a.hp.kini, sampai = true)
        tuntas(a, b)
        fun Pegangan.pindah(id: String) = u.tambahan.semuaPindah.find { it.id == id }
        assertEquals(satu, b.pindah(satu.id))
        a.u.ubahPindah(satu, 3.0, satu.saat)
        val kembalikan = b.u.hapusPindah(b.pindah(lain.id)!!)
        tuntas(a, b)
        listOf(a, b).forEach { x ->
            assertEquals(listOf<Any?>(3.0, 3.0), x.pindah(satu.id)!!.let { listOf(it.jumlah, it.terima!!.jumlah) })
            assertNull(x.pindah(lain.id))
        }
        kembalikan()
        b.u.terimaPindah(b.pindah(satu.id)!!, null, b.hp.kini)
        tuntas(b, a)
        assertEquals(lain, a.pindah(lain.id))
        assertTrue(a.pindah(satu.id)!!.diJalan)
    }

    /** Semuanya berjalan dengan SQL 001 dan 002. Yang menunggu 003 hanya jejak perubahannya. */
    @Test fun kepalaCabangMenandaiYangSampaiDanMengirimBahan() = runBlocking<Unit> {
        val a = bercabang()
        val tiga = "7a2d4c63-2d8f-4c1b-8b68-3a1a7a4b0e22"
        val susu = "Susu UHT full cream"
        val gula = "Gula aren cair"
        cabang(a.u, tiga, "Buah Batu")
        a.u.catatPindah(Cabang.PERTAMA, dua, susu, 4.0, "kotak", a.hp.kini, sampai = false)
        a.u.catatPindah(Cabang.PERTAMA, tiga, susu, 9.0, "kotak", a.hp.kini, sampai = false)
        a.samakan()
        val k = kepala()
        fun Pegangan.pindah(id: String) = u.tambahan.semuaPindah.find { it.id == id }
        fun boleh(d: DuaSisi) = listOf(k.u.bolehKirim(d), k.u.bolehTerima(d), k.u.bolehHapus(d))

        // Nama cabang lain sampai di HP-nya, kiriman antar cabang lain tidak.
        assertEquals(listOf("Dago", "Antapani", "Buah Batu"), k.u.semuaCabang.map { it.nama })
        assertTrue(k.u.adaCabangLain && !k.u.bercabang)
        val masuk = k.u.tambahan.semuaPindah.single()
        assertEquals(listOf<Any?>(4.0, 74_000L, "Dago", true), listOf(masuk.jumlah, masuk.pindah!!.nilaiRp, k.u.namaCabang(masuk.dari), masuk.diJalan))
        assertEquals(listOf(masuk), k.u.menujuSini)
        assertEquals(listOf(masuk), k.u.pindahTampil)
        assertEquals(listOf(false, true, false), boleh(masuk))

        var sudah = kejadian().size
        val urungkan = k.u.terimaPindah(masuk, 3.0, k.hp.kini)
        k.samakan()
        assertEquals(listOf("terima"), kejadian().drop(sudah).map { it.getString("jenis") })
        a.samakan()
        assertEquals(1.0, a.pindah(masuk.id)!!.kurang)
        urungkan()
        k.samakan()
        a.samakan()
        assertTrue(a.pindah(masuk.id)!!.diJalan)

        // Dari cabangnya sendiri, dan tidak pernah langsung sampai.
        val keluar = k.u.catatPindah(dua, tiga, gula, 2.0, "botol", k.hp.kini, sampai = true)
        assertNull(keluar.terima)
        assertEquals(58_000L, keluar.pindah!!.nilaiRp)
        assertEquals(listOf(true, false, true), boleh(keluar))
        val salah = k.u.catatPindah(dua, tiga, gula, 7.0, "botol", k.hp.kini, sampai = false)
        k.samakan()
        a.samakan()
        assertEquals(7.0, a.pindah(salah.id)!!.jumlah)
        k.u.hapusPindah(salah)
        k.samakan()
        a.samakan()
        assertNull(a.pindah(salah.id))
        a.u.terimaPindah(a.pindah(keluar.id)!!, 2.0, a.hp.kini)
        a.samakan()
        k.samakan()
        val sampai = k.pindah(keluar.id)!!
        assertEquals(listOf(true, false, false), boleh(sampai))
        // Angka yang diterima milik cabang tujuan: tidak ikut berubah walau tadinya sama.
        k.u.ubahPindah(sampai, 5.0, sampai.saat)
        sudah = kejadian().size
        k.samakan()
        assertEquals(KeadaanCadangan.BERES, k.c.keadaan)
        assertEquals(listOf("pindah"), kejadian().drop(sudah).map { it.getString("jenis") })
        a.samakan()
        a.pindah(keluar.id)!!.let { assertEquals(listOf<Any?>(5.0, 145_000L, 2.0), listOf(it.jumlah, it.pindah!!.nilaiRp, it.terima!!.jumlah)) }

        // Dihapus di cabang asal tepat saat ditandai sampai di cabang tujuan: sisa catatannya hanya bisa dibaca.
        val balapan = k.u.catatPindah(dua, tiga, gula, 1.0, "botol", k.hp.kini, sampai = false)
        k.samakan()
        a.samakan()
        a.u.terimaPindah(a.pindah(balapan.id)!!, 1.0, a.hp.kini)
        a.samakan()
        k.u.hapusPindah(balapan)
        k.samakan()
        a.samakan()
        val sisa = k.pindah(balapan.id)!!
        assertNull(sisa.pindah)
        assertEquals(listOf(false, false, false), boleh(sisa))
        assertEquals(sisa, a.pindah(balapan.id))

        // Dengan SQL 003, jejak perubahannya menyusul.
        server.tiga = true
        val lagi = k.bukaLagi()
        lagi.samakan()
        a.samakan()
        val jejak = a.u.tambahan.semua.filterIsInstance<Perubahan>().filter { it.jenis == Perubahan.PINDAH && it.baru != null }
        assertEquals(listOf(dua to 5.0), jejak.map { it.cabang to it.baru!!.jumlah })
        assertEquals(isi(lagi.u), isi(lagi.hp.usaha(dua)))
        sudah = kejadian().size
        repeat(3) { lagi.samakan(); a.samakan() }
        assertEquals(sudah, kejadian().size)
    }

    @Test fun hargaBahanMentahIkutTerkirimBersamaBahanBuatan() = runBlocking<Unit> {
        val a = bercabang()
        val d = a.u.daftar
        val gula = d.tambahBahanHitung("Gula aren", "gram", "kg", 1000.0)
        d.ubahHarga(gula, "kg", 1000.0, 30_000)
        d.ubahBuatan(d.tambahBahanHitung("Sirup aren", "ml", "botol", 1000.0), Buatan(listOf(IsiResep(gula.id, 500.0)), 1000.0))
        val kirim = a.u.catatPindah(Cabang.PERTAMA, dua, "Sirup aren", 2.0, "botol", a.hp.kini, sampai = true)
        assertEquals(30_000L, kirim.pindah!!.nilaiRp)
        assertEquals(mapOf("gula aren" to 30.0), kirim.pindah!!.hargaMentah)
        a.samakan()
        val k = kepala()
        assertEquals(kirim, k.u.tambahan.semuaPindah.single())
        // Dibaca ulang dari basis data.
        assertEquals(kirim.pindah!!.hargaMentah, bahanPindah(k.hp.usaha(dua).tambahan.semua, dua).single().hargaMentah)
        val sudah = kejadian().size
        repeat(2) { k.samakan(); a.samakan() }
        assertEquals(sudah, kejadian().size)
    }

    @Test fun kepalaCabangYangDikeluarkanKehilanganSalinannya() = runBlocking<Unit> {
        val a = bercabang()
        val k = kepala()
        val nama = server.tempat.single().nama
        val isinya = isi(k.u)
        server.tempat.single().anggota.clear()
        // Tanpa internet, salinannya belum disentuh.
        k.luring {}
        assertEquals(isinya, isi(k.hp.usaha(dua)))
        val lama = k.u
        k.samakan()
        assertEquals(nama, k.c.dikeluarkan)
        assertEquals(1, k.c.dikembalikan - 1)
        assertEquals(Peran.PEMILIK, k.c.peran)
        assertFalse(k.hp.usaha().untukCadangan().milikSendiri)
        assertTrue(k.hp.usaha().daftar.semuaMenu.isEmpty())
        // Yang tadi tampil di layar tidak ikut terkirim ke mana pun.
        val sudah = kejadian().size
        k.c.samakan(k.hp.usaha())
        assertEquals(1, server.tempat.size)
        assertEquals(sudah, kejadian().size)
        assertNotNull(lama)
        a.samakan()
        assertEquals(KeadaanCadangan.BERES, a.c.keadaan)
    }

    @Test fun salinanKepalaCabangTidakMenjadiCadanganAkunLain() = runBlocking<Unit> {
        bercabang()
        val k = kepala()
        k.c.keluar()
        assertFalse(k.hp.usaha().untukCadangan().milikSendiri)
        // Masuk lagi: usahanya ditemukan lagi walau bukan miliknya.
        server.orang = orangKepala
        k.hp.masuk()
        assertEquals(HasilSambung.DIKEMBALIKAN, k.c.setelahMasuk(k.hp.usaha().untukCadangan()))
        assertEquals(Peran.KEPALA, k.c.peran)
        // Sesinya berakhir, lalu orang lain yang masuk.
        server.orang = "30000000-0000-0000-0000-000000000000"
        k.hp.masuk()
        assertEquals(HasilSambung.DICADANGKAN, k.c.setelahMasuk(k.hp.usaha(dua).untukCadangan()))
        k.c.samakan(k.hp.usaha())
        assertEquals(1, server.tempat.size)
        assertFalse(k.hp.usaha().untukCadangan().milikSendiri)
    }

    @Test fun kepalaCabangYangDipindahMengambilUlang() = runBlocking<Unit> {
        bercabang()
        val k = kepala()
        server.tempat.single().anggota[orangKepala] = server.tempat.single().cabang
        k.samakan()
        assertEquals(Cabang.PERTAMA, k.c.cabangKu)
        val u = k.hp.usaha(k.hp.setelan.cabang)
        assertTrue(u.buku.semua.isNotEmpty() && u.buku.semua.all { it.cabang == Cabang.PERTAMA })
        assertNull(k.c.dikeluarkan)
    }

    // ---------- Acak ----------

    /** Apa pun urutan kejadiannya, kedua HP berakhir sama persis tanpa saling membalas. */
    @Test fun urutanAcakSelaluBerakhirSama() {
        for (biji in 1L..30L) try {
            runBlocking { satuAcak(biji) }
        } catch (e: Throwable) {
            throw AssertionError("biji $biji: ${e.message}", e)
        }
    }

    private suspend fun satuAcak(biji: Long) {
        val acak = Random(biji)
        server.tempat.clear()
        val hp = listOf(pertama("a$biji"), kedua("b$biji"))
        server.tempat.single().batas = 50
        fun <T> List<T>.salahSatu(): T? = if (isEmpty()) null else this[acak.nextInt(size)]
        repeat(80) { langkah ->
            val p = hp[acak.nextInt(2)]
            val u = p.u
            val d = u.daftar
            // Kadang keduanya mencatat pada saat yang sama persis.
            if (acak.nextInt(3) > 0) p.hp.kini = p.hp.kini.plusSeconds(60)
            val n = 1.0 + acak.nextInt(9)
            when (acak.nextInt(22)) {
                0, 1 -> u.belanja(n)
                2 -> u.buku.semua.salahSatu()?.let { u.buku.simpan(it.copy(jumlah = n)) }
                3 -> u.buku.semua.filter { it.jenis != JenisCatatan.BELANJA }.salahSatu()?.let { u.buku.simpan(it.copy(jenis = JenisCatatan.entries.drop(1).salahSatu()!!)) }
                4 -> u.buku.semua.salahSatu()?.let { u.buku.hapus(it) }
                5, 6 -> listOf("Gula", "gula ", "Garam", "Tisu").salahSatu()!!.let { if (d.cariBahan(it) == null) d.tambahBahanHitung(it, "gram", "pak", listOf(250.0, 500.0).salahSatu()!!) }
                7 -> d.bahan.salahSatu()?.let { d.ubahHarga(it, it.kemasan, it.isi, 1_000L * n.toLong()) }
                8 -> d.bahan.filter { b -> d.semuaMenu.none { m -> m.resep.any { it.bahanId == b.id } } }.salahSatu()?.let(d::batalTambah)
                9 -> d.taruh(d.tambahMenu("Menu $langkah", Kelompok.KOPI, 10_000).copy(resep = listOfNotNull(d.bahan.salahSatu()).map { IsiResep(it.id, n) }))
                10, 11 -> d.menu.salahSatu()?.let { m -> d.ubahMenu(m.copy(resep = d.bahan.shuffled(acak).take(3).map { IsiResep(it.id, n) }, hargaJual = if (n > 5) m.hargaJual else 1_000L * n.toLong())) }
                12 -> d.menu.salahSatu()?.let(d::hapusMenu)
                13, 14 -> {
                    d.bahanDihitung.shuffled(acak).take(3).forEach { b -> u.hitungan.bahan.find { it.id == b.id }?.let { u.hitungan[it] = n } }
                    if (u.hitungan.terisi > 0) u.riwayat.kirim(u.hitungan, jumat.plusDays(acak.nextInt(3).toLong()))
                    u.hitungan.kosongkan()
                }
                15, 16 -> {
                    val r = jumat.plusDays(acak.nextInt(6).toLong()).let { Rentang(it, it.plusDays(acak.nextInt(3).toLong())) }
                    d.menu.salahSatu()?.let { m -> u.jual.simpan(u.jual.baru(r, listOf(Terjual(m.id, m.nama, n.toLong(), m.hargaJual))), u.jual.bentrok(r, null)) }
                }
                17 -> if (n > 5) u.setelan.batasRp = 10_000L * n.toLong() else u.setup.nama = "Kedai $langkah"
                18 -> d.bahan.salahSatu()?.let { u.tambahan.simpan(CatatanTim("t$biji-$langkah", p.hp.kini, it.id, "Pesan $langkah")) }
                19 -> u.tambahan.semua.filterIsInstance<CatatanTim>().salahSatu()?.let(u.tambahan::hapus)
                20 -> d.hapusContoh()
                21 -> listOf("Dago", "dago", "Antapani").salahSatu()!!.let { nama ->
                    val id = java.util.UUID.nameUUIDFromBytes("$biji-$langkah".toByteArray()).toString()
                    if (u.semuaCabang.none { samaNama(it.nama, nama) }) cabang(u, id, nama)
                }
            }
            when (acak.nextInt(8)) {
                0, 1 -> p.samakan()
                2 -> { server.putusSetelah = acak.nextInt(4); p.samakan(); server.putusSetelah = null }
                3 -> { server.sebelum["kejadian_kirim"] = { server.jawabanHilang = true }; p.samakan(); server.jawabanHilang = false; server.sebelum.clear() }
                // Kiriman tanpa mengambil dulu, seperti dua HP yang mengirim bersamaan.
                4 -> p.c.selaraskan(u.untukCadangan())
            }
        }
        tuntas(*hp.toTypedArray(), putaran = 6)
    }
}
