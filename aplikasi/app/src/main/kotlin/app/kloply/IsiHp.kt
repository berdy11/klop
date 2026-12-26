package app.kloply

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.kloply.mesin.GagalBaca
import app.kloply.mesin.Lembaran
import app.kloply.mesin.Salinan
import app.kloply.mesin.bacaBerkas
import app.kloply.mesin.bacaSemua
import app.kloply.mesin.bukaSalinan
import app.kloply.mesin.negara
import java.io.IOException
import java.io.InputStream
import java.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

/** Isi file ekspor yang siap dimasukkan lagi. */
class IsiFile(val dibuat: Instant, val isi: IsiCadangan)

sealed interface HasilBuka {
    class Siap(val file: IsiFile) : HasilBuka
    data class Gagal(val sebab: Int) : HasilBuka
}

fun IsiCadangan.jadiTeks(dibuat: Instant): String =
    JSONObject().put("dibuat", dibuat.toEpochMilli()).put("isi", JSONObject().also { o -> butir().forEach { o.put(it.kunci, it.data) } }).toString()

fun bukaEkspor(dari: InputStream): HasilBuka = try {
    bukaEkspor(bacaBerkas(dari.use(::bacaSemua))) ?: HasilBuka.Gagal(R.string.masukkan_bukan)
} catch (_: GagalBaca) {
    HasilBuka.Gagal(R.string.masukkan_bukan)
} catch (_: IOException) {
    HasilBuka.Gagal(R.string.masukkan_gagal)
} catch (_: SecurityException) {
    HasilBuka.Gagal(R.string.masukkan_gagal)
}

/** Null bila bukan file ekspor Kloply. */
fun bukaEkspor(lembar: List<Lembaran>): HasilBuka? = try {
    when (val s = bukaSalinan(lembar)) {
        is Salinan.Ada -> JSONObject(s.isi).let { o ->
            val isi = o.getJSONObject("isi")
            HasilBuka.Siap(IsiFile(Instant.ofEpochMilli(o.getLong("dibuat")), IsiCadangan.dari(isi.keys().asSequence().associateWith(isi::getJSONObject))))
        }
        Salinan.LebihBaru -> HasilBuka.Gagal(R.string.masukkan_lebih_baru)
        Salinan.TidakAda -> null
    }
} catch (_: IOException) {
    HasilBuka.Gagal(R.string.masukkan_bukan)
} catch (_: JSONException) {
    HasilBuka.Gagal(R.string.masukkan_bukan)
}

/**
 * Mengganti seluruh isi HP dengan isi file ekspor, dan mengembalikannya bila diurungkan. Bila akunnya tersambung, yang berubah
 * dikirim sebagai perubahan biasa: tanda kirimannya tidak disentuh.
 */
class IsiHp(
    private val basis: BasisData,
    private val setup: SimpananDraf,
    private val setelan: Setelan,
    /** Mengosongkan isian yang belum disimpan. Hasilnya menuliskannya kembali. */
    private val kosongkanDraf: () -> () -> Unit,
    private val latar: CoroutineDispatcher = Dispatchers.IO,
    /** Dipanggil tepat sebelum isinya diganti, supaya penyamaan antar-HP tidak menulis isi yang lama. */
    private val akanDiganti: () -> Unit = {},
) {
    /** Bertambah setiap isinya diganti, supaya semua layar membaca ulang. */
    var diganti by mutableIntStateOf(0)
        private set

    /** Isi sebelum diganti, sampai dikabarkan satu kali. */
    var sebelum by mutableStateOf<IsiCadangan?>(null)

    /** Isian yang belum disimpan sebelum isinya diganti, misalnya hitungan yang baru separuh. */
    private var kembalikanDraf: (() -> Unit)? = null

    /** [lama] null: mengurungkan penggantian terakhir. */
    suspend fun ganti(baru: IsiCadangan, lama: IsiCadangan?) = withContext(NonCancellable) {
        akanDiganti()
        withContext(latar) { basis.gantiSemua(baru, basis.bacaTanda()) }
        val tulisLagi = kosongkanDraf()
        if (lama == null) kembalikanDraf?.invoke()
        kembalikanDraf = tulisLagi.takeIf { lama != null }
        setup.tulis(baru.setup + ("kenal" to "1"))
        // Lebih dulu dari batasnya: angka awalnya mengikuti mata uang.
        negara = negaraDari(baru.setup)
        setelan.batasRp = baru.batasRp
        sebelum = lama
        diganti++
    }
}
