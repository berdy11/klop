package app.kloply.layar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kloply.JenisCatatan
import app.kloply.Keadaan
import app.kloply.Perubahan
import app.kloply.R
import app.kloply.mesin.hariTanggalPendek
import app.kloply.mesin.jumlah
import app.kloply.mesin.koma
import app.kloply.mesin.uang
import app.kloply.mesin.waktu
import app.kloply.tema.ButirWaktu
import app.kloply.tema.Lembar
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolTeks
import app.kloply.tema.kaca
import java.time.ZoneId

/** Hanya yang berbeda yang ditulis: jumlahnya, rupiahnya, atau tanggalnya. */
private fun sebut(k: Keadaan, lain: Keadaan?) = listOfNotNull(
    jumlah(k.jumlah, k.satuan).takeIf { lain == null || k.jumlah != lain.jumlah || k.satuan != lain.satuan },
    k.nilaiRp?.let(::uang)?.takeIf { lain == null || k.nilaiRp != lain.nilaiRp },
    hariTanggalPendek(k.tanggal).takeIf { lain == null || k.tanggal != lain.tanggal },
).joinToString(koma).ifEmpty { jumlah(k.jumlah, k.satuan) }

@Composable
private fun judul(p: Perubahan, pakaiNama: Boolean): String {
    val jenis = when (p.jenis) {
        Perubahan.HITUNG -> stringResource(R.string.ubah_hitung)
        Perubahan.JUAL -> stringResource(R.string.ubah_jual)
        Perubahan.PINDAH -> stringResource(R.string.pindah_judul)
        Perubahan.TERIMA -> stringResource(R.string.pindah_diterima)
        else -> JenisCatatan.entries.find { it.kode == p.jenis }?.let { stringResource(it.nama) } ?: stringResource(R.string.ubah_catatan)
    }
    val nama = if (pakaiNama && p.nama.isNotEmpty()) "$jenis ${p.nama}" else jenis
    val baru = p.baru
    return if (baru == null) stringResource(R.string.ubah_hapus, nama, sebut(p.lama, null)) else stringResource(R.string.ubah_jadi, nama, sebut(p.lama, baru), sebut(baru, p.lama))
}

/** Apa yang berubah dan kapan. Tidak menyebut siapa: jejaknya untuk mencocokkan angka, bukan mengawasi orang. */
@Composable
fun DaftarPerubahan(isi: List<Perubahan>, zona: ZoneId, pakaiNama: Boolean, awal: Int) {
    var banyak by rememberSaveable { mutableIntStateOf(awal) }
    val tampil = isi.take(banyak)
    Column(Modifier.padding(vertical = 8.dp)) {
        tampil.forEachIndexed { i, p ->
            ButirWaktu(judul(p, pakaiNama), waktu(p.saat.atZone(zona)), "", pertama = i == 0, terakhir = i == tampil.lastIndex, namaBuka = "", onBuka = null)
        }
        if (isi.size > banyak) {
            TombolTeks(stringResource(R.string.catat_lihat_lagi, minOf(LANGKAH, isi.size - banyak)), Modifier.padding(horizontal = 8.dp)) { banyak += LANGKAH }
        }
    }
}

private const val LANGKAH = 20

@Composable
fun LembarPerubahan(isi: List<Perubahan>, zona: ZoneId, onTutup: () -> Unit) =
    Lembar(stringResource(R.string.ubah_judul), stringResource(R.string.ubah_ket), onTutup) {
        Column(Modifier.padding(top = 20.dp).fillMaxWidth().kaca(SudutKartu).clip(SudutKartu)) { DaftarPerubahan(isi, zona, true, LANGKAH) }
    }
