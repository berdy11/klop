package app.kloply.layar

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.kloply.R
import app.kloply.mesin.angka
import app.kloply.mesin.bacaAngka
import app.kloply.mesin.isiPasti
import app.kloply.mesin.jumlah
import app.kloply.mesin.ribuan
import app.kloply.mesin.satuanBaku
import app.kloply.mesin.satuanSah
import app.kloply.mesin.satuanTampil
import app.kloply.mesin.usulIsiKemasan
import app.kloply.samaNama
import app.kloply.tema.IsianTeks
import app.kloply.tema.Lembar
import app.kloply.tema.PilihanCari
import app.kloply.tema.PilihanSatuan
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolUtama

/** Bahan baru di tab Hitung: dihitung per [kemasan] yang isinya [isi] dalam [takar], satuan yang nanti dipakai resep. */
class IsianBahanHitung(nama: String = "", kemasan: String? = null, isi: String = "", takar: String? = null) {
    var nama by mutableStateOf(nama)
    var kemasan by mutableStateOf(kemasan)
    var isi by mutableStateOf(isi)
    var takar by mutableStateOf(takar)

    /** Kg selalu berisi gram, liter berisi ml, butir dan ikat dihitung apa adanya. Null: isi kemasannya harus ditulis. */
    val takarPasti
        get() = when (val k = satuan) {
            "kg" -> "gram"
            "liter" -> "ml"
            in satuanTakar -> k
            else -> null
        }
    val satuan get() = kemasan?.let(::satuanBaku)
    val takarAkhir get() = takarPasti ?: takar?.let(::satuanBaku)?.takeIf(::satuanSah)
    val isiAkhir get() = satuan?.takeIf(::satuanSah)?.let { k -> takarAkhir?.let { isiPasti(k, it) } ?: bacaAngka(isi)?.takeIf { it > 0 } }
    val terisi get() = nama.isNotBlank()

    companion object {
        val Penyimpan = listSaver<IsianBahanHitung?, String?>(
            save = { i -> if (i == null) emptyList() else listOf(i.nama, i.kemasan, i.isi, i.takar) },
            restore = { l -> if (l.isEmpty()) null else IsianBahanHitung(l[0].orEmpty(), l[1], l[2].orEmpty(), l[3]) },
        )
    }
}

/**
 * Menambah bahan ke daftar hitung. Bahan yang sudah dikenal cukup diketuk sekali. Isi kemasan hanya ditanyakan bila belum pasti,
 * karena tanpa itu stoknya tidak bisa dibandingkan dengan resep.
 */
@Composable
fun LembarBahanHitung(
    i: IsianBahanHitung,
    /** Bahan yang sudah ada tetapi belum ikut dihitung. */
    tersedia: List<String>,
    sudahAda: Boolean,
    onTutup: () -> Unit,
    onPakai: (String) -> Unit,
    onBaru: () -> Unit,
    kemasanLain: List<String> = emptyList(),
    takarLain: List<String> = emptyList(),
) {
    var diminta by remember(i) { mutableStateOf(false) }
    val cocok = tersedia.filter { it.contains(i.nama.trim(), ignoreCase = true) }
    val sama = tersedia.find { samaNama(it, i.nama) }
    val kemasan = i.satuan
    val kurang = when {
        i.nama.isBlank() -> if (tersedia.isEmpty()) R.string.kurang_nama else R.string.bahan_pilih
        sudahAda -> R.string.hitung_sudah_ada
        sama != null -> null
        kemasan == null -> R.string.kurang_satuan
        !satuanSah(kemasan) -> R.string.kurang_satuan_nama
        i.isiAkhir == null -> R.string.kurang_isi
        i.takarAkhir == null -> R.string.kurang_satuan_isi
        else -> null
    }
    Lembar(
        stringResource(R.string.resep_tambah), stringResource(R.string.hitung_tambah_ket), onTutup,
        kaki = {
            Kurangnya(kurang?.let { stringResource(it) }, diminta || kurang == R.string.hitung_sudah_ada)
            TombolUtama(stringResource(R.string.umum_tambah), Modifier.fillMaxWidth(), siap = kurang == null) {
                if (kurang != null) diminta = true else if (sama != null) onPakai(sama) else onBaru()
            }
        },
    ) {
        IsianTeks(
            stringResource(R.string.bahan_nama), stringResource(R.string.bahan_nama_contoh), i.nama, { i.nama = it },
            papanNama, Modifier.padding(top = 20.dp),
        )
        if (cocok.isNotEmpty()) {
            JudulIsian(stringResource(R.string.bahan_tersedia))
            PilihanCari(cocok, null, onPakai, cari = false)
        }
        if (i.nama.isBlank() || sama != null || sudahAda) return@Lembar
        JudulIsian(stringResource(R.string.hitung_per_apa))
        PilihanSatuan((satuanUmum + kemasanLain).distinct(), i.kemasan, { i.kemasan = it })
        if (kemasan == null || !satuanSah(kemasan) || i.takarPasti != null) return@Lembar
        IsianTeks(
            stringResource(R.string.hitung_isi_kemasan, satuanTampil(kemasan)), stringResource(R.string.bahan_isi_contoh, ribuan(1_000)), i.isi, { i.isi = it },
            KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done), Modifier.padding(top = 20.dp),
        )
        PilihanSatuan((satuanTakar + takarLain).distinct(), i.takar, { i.takar = it }, Modifier.padding(top = 12.dp))
        val takar = i.takarAkhir
        if (takar != null) i.isiAkhir?.let { usulIsiKemasan(it, takar) }?.let { usul ->
            TombolKedua(stringResource(R.string.harga_usul, jumlah(usul, takar)), Modifier.padding(top = 8.dp)) { i.isi = angka(usul) }
        }
    }
}
