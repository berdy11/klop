package app.kloply

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import app.kloply.mesin.GagalBaca
import app.kloply.mesin.HasilBaca
import app.kloply.mesin.JualTerbaca
import app.kloply.mesin.Kotak
import app.kloply.mesin.LaporanKasir
import app.kloply.mesin.Lembaran
import app.kloply.mesin.Ragu
import app.kloply.mesin.Rentang
import app.kloply.mesin.SebabGagal
import app.kloply.mesin.awalBesar
import app.kloply.mesin.bacaMenurut
import app.kloply.mesin.banyakLaporan
import app.kloply.mesin.barisTerbaca
import app.kloply.mesin.bacaBerkas
import app.kloply.mesin.TanggalRagu
import app.kloply.mesin.bacaFoto
import app.kloply.mesin.bacaRekap
import app.kloply.mesin.bacaSemua
import app.kloply.mesin.kenaliLaporan
import app.kloply.mesin.kirimanCatatan
import app.kloply.mesin.kunciKasir
import app.kloply.mesin.meragukan
import app.kloply.mesin.tebakMenu
import java.io.File
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class AsalImpor { FILE, CATATAN, FOTO }

/** Yang dibagikan aplikasi lain ke Kloply: sebuah file, atau tulisan. */
class KirimanMasuk(val alamat: Uri?, val teks: String?)

/** [urungkan] null: hanya kabar. */
class KabarCabang(val isi: String, val urungkan: ((Usaha) -> Unit)? = null)

/** Tetap ada saat layar diputar, supaya hasil yang sudah dicek tidak hilang. */
class TitipanImpor : ViewModel() {
    var kiriman by mutableStateOf<KirimanMasuk?>(null)
    var isian by mutableStateOf<IsianImpor?>(null)
    /** Datang dari pengingat hitung stok. */
    var keHitung by mutableStateOf(false)
    /** Datang dari notifikasi hitungan karyawan. */
    var keSetuju by mutableStateOf(false)
    /** Kode undangan cabang dari link. Kosong bila linknya terpotong. */
    var undangan by mutableStateOf<String?>(null)

    /** Cabang yang harus dibuka dulu untuk [keHitung] atau [keSetuju]. */
    var keCabang by mutableStateOf<String?>(null)

    /** Untuk layar cabang yang baru dibuka, karena layar sebelumnya sudah tidak ada. */
    var kabarCabang by mutableStateOf<KabarCabang?>(null)
    private val isianCabang = HashMap<String, IsianImpor?>()

    /** Penjualan yang sedang diperiksa milik cabangnya, jadi tidak terbawa ke cabang lain dan tidak hilang. */
    fun gantiCabang(dari: String, ke: String) {
        isianCabang[dari] = isian
        isian = isianCabang.remove(ke)
    }
}

/** Selalu menyebut jalan keluarnya, bukan hanya masalahnya. */
enum class GagalImpor(@param:StringRes val judul: Int, @param:StringRes val keterangan: Int) {
    FOTO(R.string.impor_gagal_foto, R.string.impor_gagal_foto_ket),
    FOTO_RUSAK(R.string.impor_gagal_foto_buka, R.string.impor_gagal_foto_buka_ket),
    TERLALU_BESAR(R.string.impor_gagal_besar, R.string.impor_gagal_besar_ket),
    TIDAK_DIKENAL(R.string.impor_gagal_jenis, R.string.impor_gagal_jenis_ket),
    RUSAK(R.string.impor_gagal_rusak, R.string.impor_gagal_rusak_ket),
    TERKUNCI(R.string.impor_gagal_kunci, R.string.impor_gagal_kunci_ket),
    KOSONG(R.string.impor_gagal_kosong, R.string.impor_gagal_kosong_ket),
    TANPA_MENU(R.string.impor_gagal_menu, R.string.impor_gagal_menu_ket),
    TIDAK_TERBUKA(R.string.impor_gagal_buka, R.string.impor_gagal_buka_ket),
    BANTUAN_SAMBUNGAN(R.string.bantu_gagal_sambungan, R.string.bantu_gagal_sambungan_ket),
    BANTUAN_JATAH(R.string.bantu_gagal_jatah, R.string.bantu_gagal_jatah_ket),
    BANTUAN_KOSONG(R.string.impor_gagal_menu, R.string.impor_gagal_menu_ket),
    BANTUAN_TUTUP(R.string.bantu_gagal_tutup, R.string.bantu_gagal_tutup_ket);

    companion object {
        fun dari(s: SebabGagal) = entries.firstOrNull { it.name == s.name } ?: RUSAK
    }
}

sealed interface TahapImpor {
    data object Tempel : TahapImpor
    data object Membaca : TahapImpor
    data class Gagal(val sebab: GagalImpor) : TahapImpor
    /** File ekspor Kloply sendiri, misalnya dibuka dari WhatsApp di HP baru. Isinya catatan, bukan laporan penjualan. */
    class FileKloply(val hasil: HasilBuka) : TahapImpor
    /** Lebih dari satu kolom mungkin berisi jumlah terjual. */
    class PilihKolom(val laporan: LaporanKasir) : TahapImpor
    /** Tanggalnya bisa dibaca dua cara, misalnya 03/12/2026. [lanjut]: true untuk [dipakai], false untuk [lain]. */
    class PilihTanggal(val tulisan: String, val dipakai: LocalDate, val lain: LocalDate, val lanjut: suspend (Boolean) -> TahapImpor) : TahapImpor
    class Cek(val isi: CekImpor) : TahapImpor
    /** Dibaca AI. [semula] dipakai lagi bila bacaannya gagal. */
    class Bantuan(val semula: TahapImpor) : TahapImpor
}

/** Satu kali memasukkan penjualan, dari memilih file atau menempel catatan sampai hasilnya dicek. */
class IsianImpor(asal: AsalImpor, val alamat: Uri? = null, teks: String = "") {
    /** Menjadi FOTO bila file yang dipilih atau dibagikan ternyata foto. */
    var asal by mutableStateOf(asal)
    var teks by mutableStateOf(teks)
    var nama by mutableStateOf("")
    var tahap by mutableStateOf<TahapImpor>(if (asal == AsalImpor.CATATAN) TahapImpor.Tempel else TahapImpor.Membaca)

    /** Yang bisa dikirim untuk dibaca AI. Null bila tidak ada isinya yang bisa dibantu. */
    var bahan by mutableStateOf<BahanBantuan?>(null)

    /** HP ini tidak yakin dengan bacaannya sendiri. */
    var perluBantuan = false

    /** Hasil yang tampil sudah dibaca AI. */
    var dibantu by mutableStateOf(false)
}

enum class Putusan { COCOK, BARU, ABAIKAN, BELUM }

/** Satu nama di laporan, dengan keputusan mau masuk ke menu mana. */
class BarisImpor(isi: List<JualTerbaca>, /** Menu yang mungkin dimaksud; belum dihitung sebelum diiyakan (butir 87). */ val tebakan: Menu?, putusan: Putusan, menuId: String?) {
    val isi = isi.sortedByDescending { it.tanggal }
    val nama: String = isi.first().nama
    val kunci: String = kunciKasir(nama)
    var putusan by mutableStateOf(putusan)
        private set
    var menuId by mutableStateOf(menuId)
        private set

    /** Jumlah yang dibetulkan pengguna. */
    var betul by mutableStateOf<Long?>(null)

    /** Yang datang dari beberapa tanggal dibetulkan setelah tersimpan, tanggal per tanggal. */
    val bisaDibetulkan get() = isi.size == 1
    val harga: Long? = isi.firstNotNullOfOrNull { it.harga }
    val ragu = isi.firstNotNullOfOrNull { it.ragu }
    val kembali = isi.sumOf { it.kembali }
    val letak = isi.firstNotNullOfOrNull { it.letak }

    /** Tulisan aslinya, untuk dibandingkan dengan yang ditulis AI. */
    val asal = isi.firstOrNull { it.asal.isNotEmpty() }?.asal.orEmpty()

    /** Angkanya samar atau tidak terbaca di foto, dan belum dipastikan pengguna. */
    val angkaRagu get() = betul == null && (ragu == Ragu.KurangJelas || ragu == Ragu.TakTerbaca || ragu == Ragu.TakCocok)
    val tanpaAngka get() = betul == null && ragu == Ragu.TakTerbaca

    fun cocok(m: Menu) { putusan = Putusan.COCOK; menuId = m.id }
    fun baru() { putusan = Putusan.BARU; menuId = null }
    fun abaikan() { putusan = Putusan.ABAIKAN; menuId = null }

    /** Porsi yang uangnya dikembalikan dikurangkan dari tanggalnya; kalau tidak cukup, dari tanggal sebelumnya. */
    fun perTanggal(kembaliDibuat: Boolean): List<Pair<LocalDate?, Long>> {
        betul?.let { return listOf(isi.first().tanggal to it) }
        var kurangi = 0L
        return isi.map { j ->
            if (!kembaliDibuat) kurangi += j.kembali
            val pakai = (j.jumlah - kurangi).coerceAtLeast(0)
            kurangi -= j.jumlah - pakai
            j.tanggal to pakai
        }
    }

    fun porsi(kembaliDibuat: Boolean) = perTanggal(kembaliDibuat).sumOf { it.second }
}

/** Hasil baca yang menunggu dicek. Hanya nama yang sudah diputuskan yang ikut dihitung. */
class CekImpor(
    val asal: AsalImpor,
    baris: List<BarisImpor>,
    sisa: List<String>,
    rentang: Rentang?,
    /** Total di file dan jumlah yang terbaca, hanya bila berbeda. */
    val bedaTotal: Pair<Long, Long>? = null,
    /** Terisi bila kolom jumlahnya dipilih pengguna, supaya bisa diganti. */
    val laporan: LaporanKasir? = null,
    val foto: FotoBaca? = null,
    val ekstra: List<JualTerbaca> = emptyList(),
    /** Dijalankan setelah pengguna menyimpannya, yaitu setelah hasilnya dianggap benar. */
    val ingat: () -> Unit = {},
) {
    val baris = mutableStateListOf<BarisImpor>().apply { addAll(baris) }

    /** Baris yang tidak dibaca sebagai penjualan; selalu terlihat. */
    val sisa = mutableStateListOf<String>().apply { addAll(sisa) }

    /** Tanggal untuk baris yang tidak menulis tanggalnya sendiri. */
    var rentang by mutableStateOf(rentang)
    var kembaliDibuat by mutableStateOf(false)

    val kembali get() = baris.filter { it.betul == null }.sumOf { it.kembali }
    val tanpaTanggal get() = baris.any { b -> b.isi.any { it.tanggal == null } }
    val bertanggal get() = baris.any { b -> b.isi.any { it.tanggal != null } }

    fun porsi(vararg p: Putusan) = baris.filter { it.putusan in p }.sumOf { it.porsi(kembaliDibuat) }

    /** Tanggal yang akan disimpan. Yang tertulis di laporan disimpan sehari-sehari. */
    fun semuaRentang(): List<Rentang> =
        (baris.flatMap { b -> b.isi.mapNotNull { it.tanggal } }.distinct().sorted().map { Rentang(it) } + listOfNotNull(rentang.takeIf { tanpaTanggal })).distinct()

    /**
     * Menyimpan semuanya sekaligus: menu baru, penjualan per tanggal, dan jawaban supaya nama yang sama tidak ditanya lagi.
     * [ganti]: catatan lama yang digantikan. [lewati]: tanggal yang sudah tercatat tidak disentuh. [tambahkan]: digabung ke catatan itu.
     */
    fun simpan(daftar: DaftarMenu, jual: BukuPenjualan, ganti: List<Penjualan> = emptyList(), lewati: List<Penjualan> = emptyList(), tambahkan: Penjualan? = null): HasilImpor {
        val menuBaru = baris.filter { it.putusan == Putusan.BARU }.associate { b ->
            b.kunci to daftar.tambahMenu(b.nama.awalBesar(), tebakKelompok(b.nama, b.isi.first().kelompok), b.harga)
        }
        val cocok = HashMap<Rentang, LinkedHashMap<String, Terjual>>()
        val belum = HashMap<Rentang, ArrayList<BelumCocok>>()
        baris.forEach { b ->
            val menu = menuBaru[b.kunci] ?: b.menuId?.let(daftar::menu)
            b.perTanggal(kembaliDibuat).forEach { (t, n) ->
                val r = t?.let { Rentang(it) } ?: rentang
                if (n <= 0 || r == null) return@forEach
                if (menu == null) {
                    belum.getOrPut(r) { ArrayList() } += BelumCocok(b.nama, n, b.harga)
                } else {
                    cocok.getOrPut(r) { LinkedHashMap() }.merge(menu.id, Terjual(menu.id, menu.nama, n, menu.hargaJual ?: b.harga)) { a, c -> a.copy(jumlah = a.jumlah + c.jumlah) }
                }
            }
        }
        ingat()
        val saat = jual.saatIni()
        val baru = semuaRentang().filter { r -> lewati.none { it.rentang.bentrok(r) } && (r in cocok || r in belum) }.map { r ->
            val isi = cocok[r]?.values?.toList().orEmpty()
            jual.baru(r, tambahkan?.let { gabungkan(it.isi, isi) } ?: isi, tambahkan?.belum.orEmpty() + belum[r].orEmpty(), saat, tambahkan?.ekstra.orEmpty() + ekstra.map { it.nama })
        }
        val urungkanJual = jual.simpan(baru, ganti + listOfNotNull(tambahkan))
        // Nama yang memang sama dengan menunya tidak perlu diingat.
        val lupakan = baris.filter { it.putusan != Putusan.BELUM }.mapNotNull { b ->
            val id = menuBaru[b.kunci]?.id ?: b.menuId
            if (b.putusan == Putusan.COCOK && id?.let(daftar::menu)?.let { kunciKasir(it.nama) == b.kunci } == true) null else jual.ingat(Padanan(b.nama, id))
        }
        val ditahan = baris.filter { it.putusan == Putusan.BELUM }.map { it.nama }.toSet()
        return HasilImpor(baru, baru.sumOf { p -> p.belum.filter { it.nama in ditahan }.sumOf { it.jumlah } }) {
            urungkanJual()
            lupakan.forEach { it() }
            menuBaru.values.forEach { m -> daftar.menu(m.id)?.let(daftar::hapusMenu) }
        }
    }
}

/** [menunggu]: porsi yang tersimpan tetapi belum dihitung karena namanya belum dicocokkan. */
class HasilImpor(val penjualan: List<Penjualan>, val menunggu: Long, val urungkan: () -> Unit) {
    val porsi get() = penjualan.sumOf { it.porsi }
}

/** Memasangkan setiap nama dengan menu: yang sama atau pernah dijawab langsung cocok, selebihnya hanya tebakan. */
fun susunCek(
    asal: AsalImpor,
    terbaca: List<JualTerbaca>,
    sisa: List<String>,
    rentang: Rentang?,
    daftar: DaftarMenu,
    jual: BukuPenjualan,
    bedaTotal: Pair<Long, Long>? = null,
    laporan: LaporanKasir? = null,
    foto: FotoBaca? = null,
    ekstra: List<JualTerbaca> = emptyList(),
    ingat: () -> Unit = {},
): CekImpor {
    val calon = daftar.menu.map { it.nama to it }
    // Tambahan yang sudah dibuat sebagai menu dihitung menurut resepnya; yang lain hanya disebut.
    val menuAda = daftar.menu.mapTo(HashSet()) { kunciKasir(it.nama) }
    val (dihitung, tidak) = ekstra.partition { kunciKasir(it.nama) in menuAda }
    val baris = (terbaca + dihitung).groupBy { kunciKasir(it.nama) }.values.map { l ->
        val nama = l.first().nama
        val dulu = jual.padanan(nama)
        val menuDulu = dulu?.menuId?.let(daftar::menu)
        val tebakan = tebakMenu(nama, calon)
        when {
            dulu != null && dulu.menuId == null -> BarisImpor(l, null, Putusan.ABAIKAN, null)
            menuDulu != null -> BarisImpor(l, menuDulu, Putusan.COCOK, menuDulu.id)
            tebakan?.pasti == true -> BarisImpor(l, tebakan.isi, Putusan.COCOK, tebakan.isi.id)
            else -> BarisImpor(l, tebakan?.isi, Putusan.BELUM, null)
        }
    }
    // Yang perlu dicek di atas, dari yang paling laris. Urutannya tetap walau nanti sudah dijawab.
    return CekImpor(asal, baris.sortedWith(compareBy<BarisImpor>({ it.putusan != Putusan.BELUM }, { it.putusan == Putusan.ABAIKAN }, { -it.porsi(false) })), sisa, rentang, bedaTotal, laporan, foto, tidak.groupBy { kunciKasir(it.nama) }.values.map { l -> l.first().copy(jumlah = l.sumOf { it.jumlah }) }.sortedByDescending { it.jumlah }, ingat)
}

/** Tanggal yang tidak pasti ditanyakan dulu, bukan disimpan ke hari yang ditebak. */
internal suspend fun <T> tanyaTanggal(ragu: TanggalRagu<T>?, hasil: T, lanjut: suspend (T) -> TahapImpor): TahapImpor =
    if (ragu == null) lanjut(hasil)
    else TahapImpor.PilihTanggal(ragu.tulisan, ragu.dipakai, ragu.lain) { benar -> lanjut(if (benar) hasil else withContext(Dispatchers.Default) { ragu.ganti() }) }

/** Membaca file, catatan, atau foto sampai tahap berikutnya. [kolomDulu]: kolom yang pernah dipilih untuk laporan yang sama. */
suspend fun bacaImpor(
    isian: IsianImpor,
    isi: ContentResolver,
    daftar: DaftarMenu,
    jual: BukuPenjualan,
    pembaca: PembacaFoto = PembacaFoto { emptyList() },
    pdf: PembacaPdf = PembacaPdf { _, _ -> throw GagalBaca(SebabGagal.RUSAK) },
    peta: PetaKasir? = null,
    kolomDulu: (String) -> Int?,
): TahapImpor {
    isian.bahan = null
    isian.perluBantuan = false
    isian.dibantu = false
    if (isian.asal == AsalImpor.CATATAN) {
        val hasil = withContext(Dispatchers.Default) { bacaRekap(isian.teks, jual.hariIni()) }
        siapkanBantuan(isian, hasil, daftar) { kirimanCatatan(isian.teks)?.let { BahanBantuan.Catatan(it) } }
        if (hasil.baris.isEmpty()) return TahapImpor.Gagal(GagalImpor.TANPA_MENU)
        return tanyaTanggal(hasil.raguTanggal, hasil) { h -> TahapImpor.Cek(susunCek(isian.asal, h.baris, h.sisa, null, daftar, jual)) }
    }
    val alamat = isian.alamat ?: return TahapImpor.Gagal(GagalImpor.TIDAK_TERBUKA)
    if (isian.asal == AsalImpor.FOTO || jenisIsi(isi, alamat).startsWith("image/")) return bacaDariFoto(isian, alamat, isi, daftar, jual, pembaca)
    var mentah = ByteArray(0)
    val lembar: List<Lembaran> = try {
        withContext(Dispatchers.IO) {
            isian.nama = namaBerkas(isi, alamat)
            mentah = isi.openInputStream(alamat)?.use(::bacaSemua) ?: throw IOException("kosong")
            bacaBerkas(mentah, isian.nama)
        }
    } catch (e: GagalBaca) {
        if (e.sebab == SebabGagal.PDF) return bacaDariPdf(isian, mentah, daftar, jual, pembaca, pdf)
        // Aplikasi pengirimnya tidak menyebut bahwa ini foto.
        if (e.sebab == SebabGagal.FOTO) return bacaDariFoto(isian, alamat, isi, daftar, jual, pembaca)
        return TahapImpor.Gagal(GagalImpor.dari(e.sebab))
    } catch (_: IOException) {
        return TahapImpor.Gagal(GagalImpor.TIDAK_TERBUKA)
    } catch (_: SecurityException) {
        return TahapImpor.Gagal(GagalImpor.TIDAK_TERBUKA)
    }
    withContext(Dispatchers.Default) { bukaEkspor(lembar) }?.let { return TahapImpor.FileKloply(it) }
    isian.bahan = BahanBantuan.Tabel(lembar)
    peta?.cari(lembar)?.let { j -> withContext(Dispatchers.Default) { bacaMenurut(lembar, j, jual.hariIni()) } }?.let { hasil ->
        return tanyaTanggal(hasil.raguTanggal, hasil) { h -> TahapImpor.Cek(susunCek(isian.asal, h.baris, h.sisa, h.rentang, daftar, jual, h.bedaTotal)) }
    }
    val laporan = withContext(Dispatchers.Default) { kenaliLaporan(lembar) }
    if (laporan == null) {
        // Rekap yang disimpan sebagai file teks tetap bisa dibaca baris per baris.
        val teks = lembar.singleOrNull()?.baris?.joinToString("\n") { b -> b.filterNotNull().joinToString(" ") { if (it is Kotak.Teks) it.isi else "" } }
        val hasil = teks?.let { withContext(Dispatchers.Default) { bacaRekap(it, jual.hariIni()) } }
        isian.perluBantuan = hasil?.meragukan != false && lembar.any { l -> l.baris.any { b -> b.any { it != null && (it !is Kotak.Teks || it.isi.any(Char::isDigit)) } } }
        if (hasil == null || hasil.baris.isEmpty()) return TahapImpor.Gagal(GagalImpor.TANPA_MENU)
        return tanyaTanggal(hasil.raguTanggal, hasil) { h -> TahapImpor.Cek(susunCek(isian.asal, h.baris, h.sisa, null, daftar, jual)) }
    }
    if (laporan.ragu.size > 1) {
        val dulu = kolomDulu(laporan.sidik)?.takeIf { it in laporan.ragu } ?: run {
            isian.perluBantuan = true
            return TahapImpor.PilihKolom(laporan)
        }
        return cekLaporan(laporan, dulu, daftar, jual)
    }
    val tahap = cekLaporan(laporan, null, daftar, jual)
    isian.perluBantuan = !laporan.yakin || tahap is TahapImpor.Gagal || tahap is TahapImpor.Cek && tahap.isi.sisa.size > tahap.isi.baris.size || withContext(Dispatchers.Default) { banyakLaporan(lembar) } > 1
    return tahap
}

private suspend fun bacaDariFoto(isian: IsianImpor, alamat: Uri, isi: ContentResolver, daftar: DaftarMenu, jual: BukuPenjualan, pembaca: PembacaFoto): TahapImpor {
    isian.asal = AsalImpor.FOTO
    val calon = daftar.menu.map { it.nama to it }
    val (abu, foto) = withContext(Dispatchers.IO) { siapkanFoto(isi, alamat) } ?: return TahapImpor.Gagal(GagalImpor.FOTO_RUSAK)
    val hasil = try {
        withContext(Dispatchers.Default) {
            val kata = pembaca.baca(abu)
            isian.bahan = BahanBantuan.Gambar(abu, kata, foto)
            bacaFoto(kata, jual.hariIni()) { tebakMenu(it, calon) != null }
        }
    } catch (_: IOException) {
        return TahapImpor.Gagal(GagalImpor.FOTO_RUSAK)
    }
    isian.perluBantuan = hasil?.meragukan != false
    // Hasil jepretan hanya dipakai sekali ini, jadi tidak ditinggal di HP.
    if (alamat.scheme == ContentResolver.SCHEME_FILE) alamat.path?.let { File(it).delete() }
    if (hasil == null) return TahapImpor.Gagal(GagalImpor.FOTO)
    if (hasil.baris.isEmpty()) return TahapImpor.Gagal(GagalImpor.TANPA_MENU)
    return tanyaTanggal(hasil.raguTanggal, hasil) { h -> TahapImpor.Cek(susunCek(AsalImpor.FOTO, h.baris, h.sisa, h.rentang, daftar, jual, h.bedaTotal, foto = foto)) }
}

/**
 * Bahan untuk AI hanya disiapkan bila isinya memang menyebut angka. Catatan bergaya obrolan ("tadi rame bgt latte sampe 41 loh")
 * terbaca di HP, tetapi namanya berupa kalimat: minimal dua kata lebih panjang dari menu yang paling mirip. Bila lebih dari
 * separuhnya begitu [D], HP dianggap tidak yakin.
 */
private fun siapkanBantuan(isian: IsianImpor, hasil: HasilBaca, daftar: DaftarMenu, bahan: () -> BahanBantuan?) {
    val calon = daftar.menu.map { it.nama to it }
    isian.bahan = bahan()?.takeIf { hasil.baris.isNotEmpty() || isian.teks.any(Char::isDigit) }
    fun kata(t: String) = t.trim().split(' ').size
    val kalimat = hasil.baris.count { b -> kata(b.nama) >= 4 && tebakMenu(b.nama, calon).let { it == null || !it.pasti && kata(b.nama) - kata(it.isi.nama) >= 2 } }
    isian.perluBantuan = isian.bahan != null && (hasil.meragukan || kalimat * 2 > hasil.baris.size)
}

/** Halamannya digambar dan dibaca di HP dulu, seperti foto yang sangat jelas. */
private suspend fun bacaDariPdf(isian: IsianImpor, isi: ByteArray, daftar: DaftarMenu, jual: BukuPenjualan, pembaca: PembacaFoto, pdf: PembacaPdf): TahapImpor {
    val calon = daftar.menu.map { it.nama to it }
    val h = try {
        withContext(Dispatchers.Default) { bacaHalaman(isi, pdf, pembaca) }
    } catch (e: GagalBaca) {
        return TahapImpor.Gagal(GagalImpor.dari(e.sebab))
    } catch (_: OutOfMemoryError) {
        return TahapImpor.Gagal(GagalImpor.TERLALU_BESAR)
    }
    val baris = barisTerbaca(h.kata)
    if (baris.any { b -> b.teks.any(Char::isDigit) } && baris.size <= BARIS_PDF) isian.bahan = BahanBantuan.Catatan(baris.map { it.teks }, baris, h.foto)
    val hasil = withContext(Dispatchers.Default) { bacaFoto(h.kata, jual.hariIni()) { tebakMenu(it, calon) != null } }
    isian.perluBantuan = isian.bahan != null && hasil?.meragukan != false
    if (hasil == null || hasil.baris.isEmpty()) return TahapImpor.Gagal(GagalImpor.TANPA_MENU)
    return tanyaTanggal(hasil.raguTanggal, hasil) { b -> TahapImpor.Cek(susunCek(isian.asal, b.baris, b.sisa, b.rentang, daftar, jual, b.bedaTotal, foto = h.foto)) }
}

/** Sama dengan batas catatan di mesin (Bantuan.kt) [D]. */
private const val BARIS_PDF = 400

private fun jenisIsi(isi: ContentResolver, alamat: Uri): String = try {
    isi.getType(alamat).orEmpty()
} catch (_: RuntimeException) {
    ""
}

/** [kolom] terisi bila kolom jumlahnya dipilih pengguna. */
suspend fun cekLaporan(laporan: LaporanKasir, kolom: Int?, daftar: DaftarMenu, jual: BukuPenjualan): TahapImpor {
    val hasil = withContext(Dispatchers.Default) { (if (kolom == null) laporan else laporan.pilihJumlah(kolom)).baca(jual.hariIni()) }
    if (hasil.baris.isEmpty()) return TahapImpor.Gagal(GagalImpor.KOSONG)
    return tanyaTanggal(hasil.raguTanggal, hasil) { h ->
        // Rekap untuk tanggal yang belum terjadi pasti salah baca.
        val rentang = h.rentang?.takeIf { !h.perHari && it.sampai <= jual.hariIni() }
        TahapImpor.Cek(susunCek(AsalImpor.FILE, h.baris, h.sisa, rentang, daftar, jual, h.bedaTotal, laporan.takeIf { kolom != null }, ekstra = h.ekstra))
    }
}

private fun namaBerkas(isi: ContentResolver, alamat: Uri): String = try {
    isi.query(alamat, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { k -> if (k.moveToFirst()) k.getString(0) else null }
} catch (_: RuntimeException) {
    // Sebagian aplikasi tidak memberi tahu nama filenya.
    null
} ?: alamat.lastPathSegment?.substringAfterLast('/').orEmpty()

/** Kolom jumlah yang pernah dipilih, menurut susunan kolom laporannya. */
class KolomKasir(konteks: Context) {
    private val simpanan = DrafHp(konteks, "kolom_kasir")
    private var isi = simpanan.baca()

    operator fun get(sidik: String): Int? = isi[sidik]?.toIntOrNull()

    operator fun set(sidik: String, kolom: Int) {
        isi = isi + (sidik to kolom.toString())
        simpanan.tulis(isi)
    }
}

private val KATA_KELOMPOK = listOf(
    Kelompok.KOPI to "kopi|coffee|coffe|kopsu|espresso|americano|cappuc+ino|mocha|macchiato|affogato|v60|vietnam",
    Kelompok.NON_KOPI to "teh|tea|matcha|taro|cokelat|coklat|chocolate|jus|juice|jeruk|lemon|susu|milk|red velvet|squash|soda|air mineral|smoothie|wedang|minuman|drink|beverage|non coffee|non kopi",
    Kelompok.KOPI to "latte",
    Kelompok.CAMILAN to "roti|toast|kentang|fries|pisang|donat|croissant|cake|kue|brownies|cookies|tahu|tempe|cireng|risol|dimsum|snack|camilan|cemilan|dessert|pastry|waffle|pancake",
    Kelompok.MAKANAN to "nasi|mie|mi|ayam|bebek|ikan|sapi|sate|soto|bakso|rice|noodle|pasta|spaghetti|burger|steak|sup|sop|makanan|food|telur|sambal|lauk",
).map { (k, p) -> k to Regex("\\b(?:$p)\\b", RegexOption.IGNORE_CASE) }

/** Dari nama menunya, lalu dari kategori di laporan [D]. Bisa diganti di tab Menu. */
fun tebakKelompok(nama: String, kelompokKasir: String?): Kelompok {
    fun dari(t: String) = KATA_KELOMPOK.firstOrNull { (_, p) -> p.containsMatchIn(t) }?.first
    val tanpaKopi = Regex("\\bnon[ -]?(?:kopi|coffee)\\b", RegexOption.IGNORE_CASE)
    return when {
        kelompokKasir != null && tanpaKopi.containsMatchIn(kelompokKasir) -> Kelompok.NON_KOPI
        else -> dari(nama) ?: kelompokKasir?.let(::dari) ?: Kelompok.MAKANAN
    }
}
