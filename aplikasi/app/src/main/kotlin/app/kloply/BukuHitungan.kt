package app.kloply

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import app.kloply.mesin.Hak
import app.kloply.mesin.Modal
import app.kloply.mesin.Rentang
import app.kloply.mesin.awalBesar
import app.kloply.mesin.isiPasti
import app.kloply.mesin.jadwalBerikut
import app.kloply.mesin.jadwalPertama
import app.kloply.mesin.jumlahBaca
import app.kloply.mesin.tanggalHitung
import app.kloply.mesin.tebakMenu
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.UUID

/** Stok satu bahan. [isi] dan [harga] per kemasan disimpan apa adanya saat dihitung. */
data class IsiHitungan(
    val bahanId: String,
    val nama: String,
    val jumlah: Double,
    val kemasan: String,
    val isi: Double,
    val takar: String,
    val harga: Double?,
    /** Belanja sebelum saat ini sudah ada di stoknya. */
    val saat: Instant,
) {
    /** Stok dalam satuan takar. */
    val takaran get() = jumlah * isi
}

/** Hitungan yang sudah dikirim. Penjualan sampai [sampai] sudah mengurangi stok ini. */
data class Hitungan(
    val id: String,
    val sampai: LocalDate,
    val saat: Instant,
    val isi: List<IsiHitungan>,
    /** Nama panggilan yang menghitung lewat link. Hanya tersimpan di HP ini, supaya bisa benar-benar dihapus [D]. */
    val oleh: List<String> = emptyList(),
    val cabang: String = Cabang.PERTAMA,
)

/** Banyaknya bahan di hitungan singkat (01_mekanisme.md §11). */
const val BAHAN_CEPAT = 5

/** Hitungan singkat harus selesai dalam sekian hari setelah stok awal; lewat dari itu, jadwalnya kembali mingguan [D]. */
private const val HARI_CEPAT = 2L

/**
 * Hitungan singkat setelah stok awal, dikenali dari isinya supaya sama di semua HP. Laporannya hanya angka awal: setelah ada
 * hitungan berikutnya, laporan dihitung lagi dari stok awal supaya semua bahan ikut dibandingkan.
 */
fun hitunganCepat(riwayat: List<Hitungan>): Hitungan? {
    val awal = riwayat.firstOrNull() ?: return null
    return riwayat.getOrNull(1)?.takeIf { it.isi.size <= BAHAN_CEPAT && it.isi.size < awal.isi.size && it.sampai <= awal.sampai.plusDays(HARI_CEPAT) }
}

/** Bahan stok awal yang nilainya paling besar. Bahan buatan sendiri dan isinya dilewati, karena harus dihitung bersamaan. */
fun bahanCepat(awal: Hitungan, daftar: DaftarMenu, dipantau: Set<String>? = null): List<Bahan> {
    val wadah = daftar.bahan.mapNotNull { b -> daftar.mentah(b)?.let { it.keys + b.id } }.flatten().toSet()
    val resep = daftar.bahanMenu(daftar.menu)
    return awal.isi.filter { it.jumlah > 0 && (dipantau == null || it.bahanId in dipantau) && it.bahanId in resep && it.bahanId !in wadah }
        .mapNotNull { i -> daftar.bahan(i.bahanId)?.let { b -> daftar.hargaKemasan(b)?.let { b to i.takaran / b.isi * it } } }
        .sortedByDescending { it.second }.take(BAHAN_CEPAT).map { it.first }
}

interface SimpananRiwayat {
    fun bacaHitungan(): List<Hitungan>
    fun simpanHitungan(h: Hitungan)
    fun hapusHitungan(id: String)
}

/** Semua hitungan stok, dari yang terlama. Di satu cabang, satu batas penjualan hanya punya satu hitungan. */
class BukuHitungan(
    private val simpanan: SimpananRiwayat,
    val zona: ZoneId = ZoneId.systemDefault(),
    /** Jam hitung stok yang dipilih saat persiapan. */
    private val jamHitung: () -> LocalTime? = { null },
    val cabang: String = Cabang.PERTAMA,
    /** Stok awal yang dilanjutkan dengan hitungan singkat ([Setelan.hitungCepat]). */
    private val cepat: () -> String? = { null },
    private val jam: () -> Instant = Instant::now,
) {
    private val daftar = mutableStateListOf<Hitungan>().apply { addAll(simpanan.bacaHitungan().sortedBy { it.sampai }) }

    /** Semua cabang, untuk dicadangkan dan dibandingkan. */
    val semua: List<Hitungan> get() = daftar

    /** Hitungan cabang yang sedang dibuka. */
    val isi: List<Hitungan> by derivedStateOf { daftar.filter { it.cabang == cabang } }
    val terakhir: Hitungan? get() = isi.lastOrNull()

    /** Mengganti isinya dengan yang sudah tersimpan di basis data. */
    internal fun pasang(baru: List<Hitungan>) {
        daftar.clear()
        daftar.addAll(baru.sortedBy { it.sampai })
    }

    fun sekarang(): ZonedDateTime = jam().atZone(zona)

    /** Hari dan jam yang sama seminggu lagi (01_mekanisme.md §7). Tanpa jam pilihan, mengikuti jam hitungan terakhir. */
    fun berikut(cabang: String): ZonedDateTime? {
        val isi = daftar.filter { it.cabang == cabang }
        val akhir = isi.lastOrNull() ?: return null
        // Hitungan singkat tidak menggeser jadwal mingguannya, karena bahan lain masih menunggu.
        val dasar = if (akhir === hitunganCepat(isi)) isi.first() else akhir
        val seminggu = jamHitung()?.let { jadwalBerikut(dasar.sampai, it).atZone(zona) } ?: dasar.saat.atZone(zona).plusWeeks(1)
        return if (awalCepat(cabang) == null) seminggu else seminggu.minusDays(6)
    }

    /** Stok awal yang menunggu hitungan singkatnya. Null bila tidak dipilih, sudah dihitung, atau sudah lewat. */
    fun awalCepat(cabang: String = this.cabang): Hitungan? =
        daftar.filter { it.cabang == cabang }.singleOrNull()?.takeIf { it.id == cepat() && tanggalHitung(sekarang()) <= it.sampai.plusDays(HARI_CEPAT) }

    val berikut: ZonedDateTime? get() = berikut(cabang)

    /** Hitungan pertama: jam pilihan yang paling dekat. */
    val pertama: ZonedDateTime? get() = jamHitung()?.let { jadwalPertama(sekarang(), it) }

    /** Batas penjualan yang mungkin untuk stok yang dihitung pada [kini]; tidak pernah mundur dari hitungan terakhir. Yang pertama adalah pilihan awal. */
    fun pilihanSampai(kini: ZonedDateTime = sekarang()): List<LocalDate> {
        val awal = tanggalHitung(kini)
        val hariIni = kini.toLocalDate()
        val batas = terakhir?.sampai
        return listOfNotNull(awal, hariIni.takeIf { kini.hour >= 4 }, hariIni.minusDays(1)).distinct()
            .filter { batas == null || it >= batas }
            .ifEmpty { listOf(batas ?: awal) }
    }

    /** Batas yang sama berarti membetulkan: bahan yang diisi sekarang menggantikan angka lamanya, sisanya tetap. */
    fun kirim(hitungan: HitunganStok, sampai: LocalDate): Hitungan {
        val kini = Instant.ofEpochMilli(jam().toEpochMilli())
        return gabung(hitungan.bahan.mapNotNull { b -> hitungan[b]?.let { Terhitung(b, it, kini) } }, sampai, kini, emptyList())
    }

    /** Hitungan dari link yang disetujui. Saatnya mengikuti saat dihitung, bukan saat disetujui. */
    fun setujui(hasil: HasilLink, sampai: LocalDate): Hitungan = gabung(hasil.isi, sampai, hasil.isi.maxOf { it.saat }, hasil.oleh)

    private fun gabung(isi: List<Terhitung>, sampai: LocalDate, saat: Instant, oleh: List<String>): Hitungan {
        val ada = isi.map { it.bahan.id }.toSet()
        val lama = untuk(sampai)
        val baru = isi.map { (b, jumlah, dihitung) -> IsiHitungan(b.id, b.nama, jumlah, b.kemasan, b.isiTakar, b.takar, b.harga, dihitung) }
        return Hitungan(
            lama?.id ?: UUID.randomUUID().toString(), sampai, maxOf(saat, lama?.saat ?: saat),
            lama?.isi.orEmpty().filter { it.bahanId !in ada } + baru, (lama?.oleh.orEmpty() + oleh).distinct(), cabang,
        ).also(::taruh)
    }

    fun taruh(h: Hitungan) {
        simpanan.simpanHitungan(h)
        daftar.removeAll { it.id == h.id }
        daftar.add(h)
        daftar.sortBy { it.sampai }
    }

    fun hapus(h: Hitungan) {
        simpanan.hapusHitungan(h.id)
        daftar.removeAll { it.id == h.id }
    }

    /** Hitungan dengan batas ini, sebelum diganti atau ditambah. */
    fun untuk(sampai: LocalDate): Hitungan? = isi.find { it.sampai == sampai }

    /** Nama panggilan yang pernah menghitung lewat link. */
    val nama: List<String> get() = isi.flatMap { it.oleh }.distinct().sortedBy { it.lowercase() }

    /** Namanya hilang, hitungannya tetap ada. Hasilnya untuk mengurungkan. */
    fun hapusNama(nama: String): List<Hitungan> =
        isi.filter { nama in it.oleh }.onEach { taruh(it.copy(oleh = it.oleh - nama)) }
}

/** Bahan yang dihitung di rak, beserta hitungan terakhirnya. [dipantau] null: semuanya. */
fun bahanHitung(daftar: DaftarMenu, riwayat: BukuHitungan, dipantau: Set<String>? = null): List<BahanHitung> {
    // Yang tidak ikut hitungan singkat dibandingkan dengan stok awalnya.
    val lalu = listOfNotNull(riwayat.isi.firstOrNull()?.takeIf { hitunganCepat(riwayat.isi) === riwayat.terakhir }, riwayat.terakhir)
        .flatMap { it.isi }.associateBy { it.bahanId }
    val singkat = riwayat.awalCepat()?.let { bahanCepat(it, daftar, dipantau) }?.takeIf { it.isNotEmpty() }?.mapTo(HashSet()) { it.id }
    // Yang disimpan di tempat yang sama dihitung berurutan; yang belum ditentukan paling akhir (01_mekanisme.md §7).
    val tempat = daftar.tempatDipakai
    return daftar.bahanDihitung.filter { (dipantau == null || it.id in dipantau) && (singkat == null || it.id in singkat) }.sortedBy { b -> b.tempat?.let(tempat::indexOf) ?: tempat.size }.map { b ->
        BahanHitung(
            b.nama, b.kemasan, if (isiPasti(b.kemasan, b.takar) == null) jumlahBaca(b.isi, b.takar) else null, b.tempat,
            lalu[b.id]?.let { it.takaran / b.isi }, b.id, b.isi, b.takar, daftar.hargaKemasan(b),
        )
    }
}

/** Semua catatan usaha di HP ini, dan laporan yang dihitung darinya. */
class Usaha(
    val hitungan: HitunganStok,
    val buku: BukuCatatan,
    val daftar: DaftarMenu,
    val jual: BukuPenjualan,
    val riwayat: BukuHitungan,
    val setup: SetupAwal,
    val setelan: Setelan,
    /** Null bila aplikasinya dirakit tanpa server. */
    val cadangan: Cadangan? = null,
    /** Null bila halaman hitungnya belum terpasang. */
    val link: LinkHitung? = null,
    val tambahan: BukuTambahan = BukuTambahan(),
    /** Null di contoh layar: isinya tidak bisa diganti. */
    val isiHp: IsiHp? = null,
    /** Null selama langganan belum dinyalakan di rakitan ini: tidak ada batas apa pun. */
    val pantauan: Pantauan? = null,
    /** Link hitung cabang lain yang buka; tetap diperiksa walau cabangnya tidak sedang dibuka. */
    val linkLain: Map<String, LinkHitung> = emptyMap(),
) {
    /** Yang boleh dipakai di paket sekarang. */
    val hak: Hak get() = pantauan?.langganan?.hak ?: Hak.TERBUKA

    /** Batas aplikasinya ([BATAS_CABANG]) dan batas paketnya; yang lebih kecil yang berlaku. */
    fun bolehTambahCabang(jumlah: Int): Boolean = jumlah < BATAS_CABANG && hak.bolehTambahCabang(jumlah)

    /** Hari terlama yang ditampilkan paketnya. Null: semuanya. */
    private val sejak: LocalDate? get() = pantauan?.langganan?.sejak

    /** HP ini milik kepala cabang, bukan pemilik usaha. Semua pembatasannya membaca ini. */
    val kepalaCabang: Boolean get() = cadangan?.peran == Peran.KEPALA

    /** Cabang yang sedang dibuka. */
    val cabang: String get() = buku.cabang

    /** Dari yang pertama dibuat. Kosong selama usahanya hanya punya satu tempat. */
    val semuaCabang: List<Cabang> by derivedStateOf { tambahan.semua.filterIsInstance<Cabang>().sortedWith(compareBy({ it.id != Cabang.PERTAMA }, { it.saat }, { it.id })) }

    /** Yang masih bisa dicatat. */
    val cabangBuka: List<Cabang> get() = semuaCabang.filter { it.ditutup == null }

    /** Usahanya punya lebih dari satu tempat, jadi bahan bisa dipindah. Kepala cabang juga tahu, karena nama cabang dikirim ke HP-nya. */
    val adaCabangLain: Boolean get() = semuaCabang.size > 1

    /** Bisa berganti cabang, jadi nama cabang perlu ditulis di layar. Kepala cabang hanya memegang satu. */
    val bercabang: Boolean get() = adaCabangLain && !kepalaCabang

    /** Ada hitungan karyawan di cabang [id] yang belum disetujui. */
    fun kirimanMenunggu(id: String): Boolean = (if (id == cabang) link else linkLain[id])?.kiriman.orEmpty().isNotEmpty()

    fun namaCabang(id: String = cabang): String = semuaCabang.find { it.id == id }?.nama ?: Cabang.NAMA_PERTAMA

    /** Bahan yang masuk ke cabang ini atau keluar dari sini. */
    private val pindah: List<BahanPindah> by derivedStateOf { bahanPindah(tambahan.semua, cabang) }

    /** Nama yang tampil di luar aplikasi: di link hitung dan notifikasi. */
    val namaLengkap: String get() = if (bercabang) listOf(setup.nama.trim(), namaCabang()).filter { it.isNotEmpty() }.joinToString(", ") else setup.nama

    /** Null sebelum ada dua hitungan. Dihitung ulang hanya bila datanya berubah. */
    val laporan: Laporan? by derivedStateOf {
        susunLaporan(riwayat.isi, buku.isi, jual.isi, daftar, setelan.aturan, diabaikan = jual::diabaikan, dipantau = pantauan?.dipantau, sejak = sejak, pindah = pindah)
    }

    /** Periode yang bisa dipilih di Beranda, dari yang terlama. */
    val periode: List<Rentang> by derivedStateOf {
        val semua = periodeLaporan(riwayat.isi)
        // Laporan terbaru selalu bisa dilihat, walau sudah lama tidak menghitung.
        sejak?.let { s -> semua.filterIndexed { i, r -> i == semua.lastIndex || r.sampai >= s } } ?: semua
    }

    /** Satu periode lama, atau beberapa periode digabung. Null bila hitungannya sudah dihapus. */
    fun laporanUntuk(r: Rentang): Laporan? =
        susunLaporan(riwayat.isi, buku.isi, jual.isi, daftar, setelan.aturan, r, jual::diabaikan, pantauan?.dipantau, sejak, pindah)

    /** Laporan terbaru satu cabang, dengan harga belanja cabang itu sendiri. */
    private fun laporanCabang(id: String): Laporan? {
        if (id == cabang) return laporan
        val catatan = buku.untuk(id)
        return susunLaporan(
            riwayat.semua.filter { it.cabang == id }, catatan.isi, jual.semua.filter { it.cabang == id }, daftar.untuk(catatan), setelan.aturan,
            diabaikan = jual::diabaikan, dipantau = pantauan?.dipantau, sejak = sejak, pindah = bahanPindah(tambahan.semua, id),
        )
    }

    /** Untuk halaman Semua cabang; hanya dihitung selama halamannya terbuka. */
    val ringkasan: RingkasSemua by derivedStateOf {
        ringkasSemua(
            semuaCabang, semuaCabang.associate { it.id to laporanCabang(it.id) }, riwayat.semua.mapTo(HashSet()) { it.cabang }, tambahan.semua, daftar,
            setelan.batasRp, setelan.bukanPindah,
        )
    }

    /** Harga satu [satuan] menurut belanja terakhir di cabang [id], lalu menurut resep. Null bila belum diketahui. */
    fun hargaDi(id: String, nama: String, satuan: String): Double? {
        val catatan = if (id == cabang) buku else buku.untuk(id)
        catatan.hargaTerakhir(nama, satuan)?.let { return it }
        val menu = if (id == cabang) daftar else daftar.untuk(catatan)
        val b = menu.cariBahan(nama) ?: return null
        val isi = if (satuan == b.kemasan) b.isi else b.ukuran[satuan] ?: isiPasti(satuan, b.takar) ?: return null
        return menu.hargaKemasan(b)?.let { it / b.isi * isi }
    }

    /** Harga bahan mentah di dalam bahan buatan sendiri [nama] di cabang [id], lihat [Pindah.hargaMentah]. */
    fun hargaMentahDi(id: String, nama: String): Map<String, Double> {
        val menu = if (id == cabang) daftar else daftar.untuk(buku.untuk(id))
        return menu.cariBahan(nama)?.let(menu::hargaMentah).orEmpty()
    }

    /** Menu yang mungkin dimaksud nama di laporan kasir. */
    fun tebakan(nama: String): Menu? = tebakMenu(nama, daftar.menu.map { it.nama to it })?.isi

    /** Menjawab nama yang tertinggal; penjualannya langsung ikut dihitung. Hasilnya mengembalikan keadaan semula. */
    fun cocokkan(nama: String, putusan: Putusan, menu: Menu?): () -> Unit = when (putusan) {
        Putusan.COCOK -> if (menu == null) ({}) else jual.cocokkan(nama, menu)
        Putusan.ABAIKAN -> jual.cocokkan(nama, null)
        Putusan.BELUM -> ({})
        Putusan.BARU -> {
            val baru = daftar.tambahMenu(nama.awalBesar(), tebakKelompok(nama, null), jual.hargaKasir(nama))
            val lepas = jual.cocokkan(nama, baru);
            { lepas(); daftar.menu(baru.id)?.let(daftar::hapusMenu) }
        }
    }

    /**
     * Mencatat bahwa resep [menu], sebelum diubah, baru saja diganti. Resep yang baru pertama kali diisi, atau yang menunya
     * belum pernah terjual, bukan pergantian. Hasilnya untuk mengurungkan.
     */
    fun tandaiResep(menu: List<Menu>): () -> Unit =
        tambahan.tandaiResep(menu.filter { !it.contoh && jual.pernah(it.id) && daftar.modal(it) !is Modal.BelumAda }.map { it.id })

    /** Yang ikut dicadangkan; berubah setiap ada catatan, menu, atau pilihan yang berubah. */
    fun untukCadangan() = IsiCadangan(
        daftar.bahan.toList(), daftar.semuaMenu.toList(), buku.semua.toList(), jual.semua.toList(), riwayat.semua.toList(), setup.semua, setelan.batasRp,
        jual.semuaPadanan, tambahan.semua.toList(),
    )
}
