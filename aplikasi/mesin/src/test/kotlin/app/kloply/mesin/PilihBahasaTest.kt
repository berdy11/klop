package app.kloply.mesin

import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tanpa Android sama sekali: daftar bahasa seperti yang ditulis pengaturan HP, dari berbagai negara dan merek. */
class PilihBahasaTest {
    @AfterTest fun kembali() { bahasa = Bahasa.ID; pilihanJam12 = null }

    private fun dari(daftar: String) = bahasaDari(daftar.split(',').filter { it.isNotBlank() }.map { Locale.forLanguageTag(it.trim()) })

    @Test fun bahasaDariDaftarHp() {
        val harapan = mapOf(
            // Indonesia: bawaan pabrik, kode lama, skrip dan angka tambahan, bahasa daerah.
            "id-ID" to Bahasa.ID, "id" to Bahasa.ID, "in-ID" to Bahasa.ID, "id-Latn-ID" to Bahasa.ID, "id-ID-u-mu-celsius" to Bahasa.ID, "id-ID,en-US" to Bahasa.ID,
            "id-ID,en-ID" to Bahasa.ID, "id-SG" to Bahasa.ID, "jv-ID" to Bahasa.ID, "jv" to Bahasa.ID, "jv-Latn-ID,en-US" to Bahasa.ID, "su-ID" to Bahasa.ID,
            "su-Latn-ID" to Bahasa.ID, "ban-ID" to Bahasa.ID, "bug-ID" to Bahasa.ID, "ace-ID" to Bahasa.ID, "min-ID" to Bahasa.ID, "ms-ID" to Bahasa.MS,
            // Inggris: negaranya tidak dilihat, juga bila HP-nya dipakai di Indonesia.
            "en-US" to Bahasa.EN, "en-GB,id-ID" to Bahasa.EN, "en-ID" to Bahasa.EN, "en-ID,id-ID" to Bahasa.EN, "en-AU" to Bahasa.EN, "en-IN,hi-IN" to Bahasa.EN,
            "en-PH,fil-PH" to Bahasa.EN, "en-XA" to Bahasa.EN, "en-US-u-fw-mon-mu-celsius" to Bahasa.EN, "en-SA,ar-SA" to Bahasa.EN,
            // Spanyol dan Portugis dari negara mana pun.
            "es-ES" to Bahasa.ES, "es-MX" to Bahasa.ES, "es-US,en-US" to Bahasa.ES, "es-419" to Bahasa.ES, "es-AR" to Bahasa.ES, "ca-ES,es-ES" to Bahasa.ES,
            "ca-ES" to Bahasa.ES, "gl-ES" to Bahasa.ES, "qu-PE,es-PE" to Bahasa.ES, "eu-ES,en-GB" to Bahasa.EN,
            "pt-BR" to Bahasa.PT, "pt-PT" to Bahasa.PT, "pt-AO,en-US" to Bahasa.PT, "pt" to Bahasa.PT,
            // Melayu, Vietnam, Thai, Turki.
            "ms-MY" to Bahasa.MS, "ms-MY,en-US" to Bahasa.MS, "ms-SG" to Bahasa.MS, "ms-BN" to Bahasa.MS, "zsm-MY" to Bahasa.MS, "zh-Hans-MY,ms-MY" to Bahasa.MS,
            "vi-VN" to Bahasa.VI, "vi" to Bahasa.VI, "vi-US,en-US" to Bahasa.VI, "th-TH" to Bahasa.TH, "th-TH-u-nu-thai" to Bahasa.TH, "th-TH-u-ca-buddhist,en-US" to Bahasa.TH,
            "tr-TR" to Bahasa.TR, "tr-CY" to Bahasa.TR, "tr-DE,de-DE" to Bahasa.TR, "ku-TR" to Bahasa.TR, "kmr-TR,tr-TR" to Bahasa.TR,
            // Arab dari negara mana pun, dengan angka apa pun, dan ragam sehari-hari.
            "ar-SA" to Bahasa.AR, "ar-EG" to Bahasa.AR, "ar-AE,en-AE" to Bahasa.AR, "ar-MA,fr-MA" to Bahasa.AR, "ar-XB" to Bahasa.AR, "ar-SA-u-nu-arab" to Bahasa.AR,
            "arz-EG" to Bahasa.AR, "ary-MA,fr-MA" to Bahasa.AR, "ckb-IQ" to Bahasa.AR, "fr-MA,ar-MA" to Bahasa.AR,
            // Belum dipunyai: bahasa berikutnya di daftar, lalu Inggris.
            "zh-Hans-CN" to Bahasa.EN, "zh-Hant-TW" to Bahasa.EN, "zh-Hans-ID" to Bahasa.ID, "zh-Hans-CN,id-ID" to Bahasa.ID, "zh-CN,en-US,id-ID" to Bahasa.EN,
            "de-DE" to Bahasa.EN, "de-DE,tr-TR" to Bahasa.TR, "fr-FR,es-ES,en-GB" to Bahasa.ES, "ja-JP,th-TH" to Bahasa.TH, "ko-KR,vi-VN" to Bahasa.VI,
            "fil-PH" to Bahasa.EN, "tl-PH,en-PH" to Bahasa.EN, "hi-IN" to Bahasa.EN, "he-IL" to Bahasa.EN, "iw-IL,ar-IL" to Bahasa.AR, "ru-RU" to Bahasa.EN,
            "fa-IR" to Bahasa.EN, "ur-PK" to Bahasa.EN, "" to Bahasa.EN, "und" to Bahasa.EN,
        )
        assertTrue(harapan.size >= 85, "${harapan.size}")
        assertEquals(harapan, harapan.mapValues { dari(it.key) })
    }

    /** Bahasa yang belum dipunyai mengikuti tempatnya; yang dipilih pengguna di HP-nya tetap menang di mana pun ia berada. */
    @Test fun negaraHanyaUntukBahasaYangBelumAda() {
        val harapan = mapOf(
            ("fr-FR" to "ID") to Bahasa.ID, ("zh-Hans-CN" to "id") to Bahasa.ID, ("zh-Hans-CN" to "MY") to Bahasa.MS, ("de-DE" to "ES") to Bahasa.ES, ("ru-RU" to "TR") to Bahasa.TR,
            ("ja-JP" to "TH") to Bahasa.TH, ("ko-KR" to "VN") to Bahasa.VI, ("hi-IN" to "AE") to Bahasa.AR, ("fr-FR" to "MA") to Bahasa.AR, ("ca-ES" to "BR") to Bahasa.PT,
            // Negaranya juga belum dipunyai: kerabatnya, lalu Inggris.
            ("ca-ES" to "FR") to Bahasa.ES, ("fr-FR" to "FR") to Bahasa.EN, ("de-DE" to "US") to Bahasa.EN, ("und" to null) to Bahasa.EN, ("fr-MA" to null) to Bahasa.AR,
            // Bahasa yang dipunyai tidak ikut berganti, juga dengan kartu SIM negara lain.
            ("id-ID" to "US") to Bahasa.ID, ("en-US" to "ID") to Bahasa.EN, ("tr-TR" to "SA") to Bahasa.TR, ("fr-FR,en-GB" to "ID") to Bahasa.EN,
        )
        assertEquals(harapan, harapan.mapValues { (k, _) -> bahasaDari(listOf(k.first).flatMap { it.split(',') }.map(Locale::forLanguageTag), k.second) })
        assertNull(bahasaNegara("XX"))
    }

    /** Android lama menulis Locale tanpa tag, dan sebagian HP mengosongkannya. */
    @Test fun localeBuatanAndroidLama() {
        @Suppress("DEPRECATION")
        listOf(Locale("in", "ID") to Bahasa.ID, Locale("id") to Bahasa.ID, Locale("ES", "mx") to Bahasa.ES, Locale("", "") to Bahasa.EN, Locale("ar", "EG", "POSIX") to Bahasa.AR)
            .forEach { (l, b) -> assertEquals(b, bahasaDari(listOf(l)), "$l") }
        assertEquals(Bahasa.EN, bahasaDari(emptyList()))
        assertNull(bahasaUntuk(Locale.JAPAN))
    }

    @Test fun semuaBahasaPunyaTataSendiri() {
        assertEquals(listOf("id", "en", "es", "pt", "ms", "vi", "th", "tr", "ar"), Bahasa.entries.map { it.kode })
        val kode = listOf(
            "gram", "ml", "kg", "liter", "pak", "botol", "kotak", "butir", "buah", "potong", "lembar", "ikat", "set", "bak", "kaleng", "porsi", "bahan",
            "sendok teh", "sendok makan", "centong", "gelas",
        )
        val hari = LocalDate.of(2026, 12, 18)
        Bahasa.entries.forEach { b ->
            bahasa = b
            assertEquals(b, bahasaDari(listOf(Locale.forLanguageTag(b.tag))), "tag $b")
            // Digambar sekali per hari dan bulan: tidak ada yang kosong atau tertinggal polanya.
            (0L..366L).forEach { n ->
                val t = hari.plusDays(n)
                listOf(tanggal(t), namaHari(t), hariTanggal(t), hariTanggalPendek(t), tanggalTahun(t), tanggalPanjang(t), bulanTahun(YearMonth.from(t))).forEach { s ->
                    assertTrue(s.isNotBlank() && '{' !in s, "$b $s")
                    assertFalse(s.any { it.isDigit() && it !in '0'..'9' }, "$b $s")
                }
            }
            assertEquals(7, HARI_PENDEK.toSet().size, "$b")
            if (b != Bahasa.ID) kode.forEach { k ->
                listOf(0.0, 0.5, 1.0, 2.0, 5.0, 11.0, 100.0).forEach { n ->
                    val s = satuanTampil(k, n)
                    // "buah" dan "butir" bernama sama di sebagian bahasa, jadi yang dibaca kembali boleh salah satunya.
                    val kembali = satuanBaku(s)
                    assertTrue(kembali == k || setOf(kembali, k) == setOf("buah", "butir"), "$b $k $n $s $kembali")
                }
            }
        }
    }

    @Test fun tanggalMenurutBahasa() {
        val t = ZonedDateTime.of(2026, 12, 18, 21, 48, 0, 0, ZoneId.of("Asia/Jakarta"))
        fun semua(b: Bahasa): List<String> {
            bahasa = b
            return listOf(
                waktu(t), hariTanggal(t.toLocalDate()), tanggalRentang(Rentang(LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 24))),
                tanggalRentang(Rentang(LocalDate.of(2026, 11, 29), LocalDate.of(2026, 12, 5))), bulanTahun(YearMonth.of(2026, 12)), tanggalTahun(t.toLocalDate()),
            ).map { it.replace('\u00A0', ' ') }
        }
        assertEquals(listOf("Jum 18 Des, 21.48 WIB", "Jumat, 18 Des", "18–24 Des", "29 Nov–5 Des", "Desember 2026", "18 Des 2026"), semua(Bahasa.ID))
        assertEquals(listOf("vie 18 dic, 9:48 p.m. WIB", "viernes, 18 dic", "18–24 dic", "29 nov – 5 dic", "Diciembre de 2026", "18 dic 2026"), semua(Bahasa.ES))
        assertEquals(listOf("sex, 18 de dez, 21:48 WIB", "sexta-feira, 18 de dez", "18–24 de dez", "29 de nov – 5 de dez", "Dezembro de 2026", "18 de dez de 2026"), semua(Bahasa.PT))
        assertEquals(listOf("Jum, 18 Dis, 9:48 PTG WIB", "Jumaat, 18 Dis", "18–24 Dis", "29 Nov – 5 Dis", "Disember 2026", "18 Dis 2026"), semua(Bahasa.MS))
        assertEquals(listOf("Thứ 6, 18 thg 12, 21:48 WIB", "Thứ Sáu, 18 thg 12", "18–24 thg 12", "29 thg 11 – 5 thg 12", "Tháng 12 năm 2026", "18 thg 12, 2026"), semua(Bahasa.VI))
        assertEquals(listOf("ศุกร์ 18 ธ.ค. 21:48 น. WIB", "วันศุกร์ 18 ธ.ค.", "18–24 ธ.ค.", "29 พ.ย. – 5 ธ.ค.", "ธันวาคม 2026", "18 ธ.ค. 2026"), semua(Bahasa.TH))
        assertEquals(listOf("18 Ara Cum 21:48 WIB", "18 Ara Cuma", "18–24 Ara", "29 Kas – 5 Ara", "Aralık 2026", "18 Ara 2026"), semua(Bahasa.TR))
        assertEquals(listOf("الجمعة، 18 ديسمبر، 9:48 م WIB", "الجمعة، 18 ديسمبر", "18–24 ديسمبر", "29 نوفمبر – 5 ديسمبر", "ديسمبر 2026", "18 ديسمبر 2026"), semua(Bahasa.AR))
    }

    /** Negara usaha bisa menggantinya tanpa mengubah bahasanya. */
    @Test fun jamDuaBelasBisaDigantiNegara() {
        val zona = ZoneId.of("Asia/Jakarta")
        fun j(b: Bahasa, dua: Boolean?): String { bahasa = b; pilihanJam12 = dua; return jam(LocalTime.of(13, 5), zona).replace('\u00A0', ' ') }
        assertEquals("1:05 PM WIB", j(Bahasa.EN, null))
        assertEquals("13:05 WIB", j(Bahasa.EN, false))
        assertEquals("13.05 WIB", j(Bahasa.ID, null))
        assertEquals("ÖS 1:05 WIB", j(Bahasa.TR, true))
        assertEquals("13:05 WIB", j(Bahasa.TR, null))
    }

    @Test fun jamakSatuan() {
        fun s(b: Bahasa, n: Double): String { bahasa = b; return satuanTampil("botol", n) }
        assertEquals(listOf("botellas", "botella", "botellas"), listOf(0.0, 1.0, 1.5).map { s(Bahasa.ES, it) })
        assertEquals(listOf("garrafa", "garrafa", "garrafa", "garrafas"), listOf(0.0, 1.0, 1.5, 2.0).map { s(Bahasa.PT, it) })
        assertEquals(listOf("زجاجة", "زجاجات", "زجاجة", "زجاجة"), listOf(1.0, 3.0, 11.0, 2.5).map { s(Bahasa.AR, it) })
        bahasa = Bahasa.MS
        assertEquals("kotak 1 liter", kemasanBerisi("kotak", "1 liter"))
        bahasa = Bahasa.EN
        assertEquals("carton (1 L)", kemasanBerisi("kotak", "1 L"))
    }

    private val hariIni = LocalDate.of(2026, 12, 26)

    /** Sebutan siang yang tidak dikenali membuat 13.30 terbaca 01.30, dan penjualannya pindah ke hari sebelumnya. */
    @Test fun jamDenganSebutanBahasaLain() {
        listOf(
            "1:30 pm", "1:30 PM", "1:30 p.m.", "1:30 p. m.", "1:30\u00A0p.\u00A0m.", "1:30\u202FPM", "1:30 PTG", "1:30 م", "1:30 مساءً", "\u200F1:30\u00A0م", "١:٣٠ م",
            "م 1:30", "ÖS 1:30", "ös 1:30", "1:30 ÖS", "1:30 CH", "1:30 chiều", "1:30 หลังเที่ยง", "18/12/2026 1:30:15 p. m.", "13.30", "13:30 น.", "๑๓:๓๐", "13:30 CH",
        ).forEach { assertEquals(LocalTime.of(13, 30), cariJam(it), it) }
        listOf("1:30 a. m.", "1:30 PG", "1:30 ص", "ÖÖ 1:30", "1:30 SA", "1:30 ก่อนเที่ยง", "1:30", "1:30 mocha", "1:30 pizza").forEach { assertEquals(LocalTime.of(1, 30), cariJam(it), it) }
        assertEquals(LocalTime.of(0, 15), cariJam("12:15 a. m."))
        assertEquals(LocalTime.of(12, 15), cariJam("12:15 م"))
        // Kata yang berakhir dengan huruf yang sama bukan sebutan siang.
        assertEquals(LocalTime.of(1, 30), cariJam("اليوم 1:30"))
    }

    @Test fun tahunBuddhaDanAngkaSetempat() {
        val d = LocalDate.of(2026, 12, 18)
        listOf("18/12/2569", "18/12/69", "2569-12-18", "18/12/2026", "18/12/26", "๑๘/๑๒/๒๕๖๙", "١٨/١٢/٢٠٢٦", "۱۸/۱۲/۲۰۲۶", "\u200F18/12/2026").forEach {
            assertEquals(listOf(d), cariTanggal(it, hariIni = hariIni), it)
        }
        assertEquals(listOf(LocalDate.of(2027, 1, 2)), cariTanggal("02/01/27", hariIni = hariIni))
        assertEquals(12.0, bacaAngka("١٢"))
        assertEquals(12.0, bacaAngka("๑๒"))
        assertEquals("kopi 12 é", angkaLatin("kopi\u00A0١٢ é"))
        assertEquals(12L, bacaRekap("لاتيه ١٢", hariIni).baris.single().jumlah)
    }

    @Test fun namaDicocokkanDalamSemuaBahasa() {
        assertEquals(kunciKasir("iskender"), kunciKasir("İSKENDER"))
        assertEquals(kunciKasir("Ph\u1EDF b\u00F2"), kunciKasir("PHO\u031B\u0309 BO\u0300"))
        assertNotEquals(kunciKasir("ไข่"), kunciKasir("ไข้"))
        assertEquals(kunciKasir("Es Kopi"), kunciKasir("iced coffee"))
        bahasa = Bahasa.TR
        assertEquals(listOf("ikram", "İslak", "ısı"), listOf("İkram".hurufKecil(), "islak".awalBesar(), "Isı".awalKecil()))
    }
}
