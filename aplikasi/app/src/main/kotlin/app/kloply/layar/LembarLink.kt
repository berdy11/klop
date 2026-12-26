package app.kloply.layar

import android.content.ActivityNotFoundException
import android.content.res.Resources
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.kloply.BahanHitung
import app.kloply.Gangguan
import app.kloply.KirimanLink
import app.kloply.LinkAktif
import app.kloply.LinkHitung
import app.kloply.R
import app.kloply.Setelan
import app.kloply.bagikanTeks
import app.kloply.mesin.koma
import app.kloply.mesin.waktu
import app.kloply.salinRahasia
import app.kloply.teksBanyak
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.Panah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolBahaya
import app.kloply.tema.TombolIkon
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolTeks
import app.kloply.tema.TombolUtama
import app.kloply.tema.kaca
import java.time.ZoneId
import kotlinx.coroutines.launch

/** "Dimas", "Dimas dan Rina", atau "Dimas, Rina, dan Budi". */
internal fun sebutNama(teks: Resources, nama: List<String>): String = when {
    nama.size < 2 -> nama.firstOrNull().orEmpty()
    nama.size == 2 -> teks.getString(R.string.sebut_dua, nama[0], nama[1])
    else -> teks.getString(R.string.sebut_banyak, nama.dropLast(1).joinToString(koma), nama.last())
}

/** Sebutan yang berbeda untuk setiap pengirim, juga bila namanya kosong atau sama: "Karyawan", "Dimas", "Dimas 2". */
internal fun sebutPengirim(teks: Resources, kiriman: List<KirimanLink>): List<String> {
    val nama = kiriman.map { it.nama.ifEmpty { teks.getString(R.string.setuju_karyawan) } }
    return nama.mapIndexed { i, n -> nama.take(i).count { it == n }.let { if (it == 0) n else "$n ${it + 1}" } }
}

@Composable
internal fun judulKiriman(kiriman: List<KirimanLink>): String = when {
    kiriman.size > 1 -> stringResource(R.string.setuju_banyak, kiriman.size)
    kiriman.single().nama.isEmpty() -> stringResource(R.string.setuju_tanpa_nama)
    else -> stringResource(R.string.setuju_judul, kiriman.single().nama)
}

/** Hitungan karyawan belum masuk laporan sampai pemilik menyetujuinya. */
@Composable
internal fun KartuMenunggu(kiriman: List<KirimanLink>, modifier: Modifier, onBuka: () -> Unit) {
    val w = Kloply.warna
    val teks = LocalResources.current
    Row(
        modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).clickable(role = Role.Button, onClick = onBuka)
            .heightIn(min = 72.dp).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(judulKiriman(kiriman), style = HurufKloply.label, color = w.teks)
            Text(
                if (kiriman.size > 1) stringResource(R.string.setuju_menunggu_banyak, sebutNama(teks, sebutPengirim(teks, kiriman)))
                else teksBanyak(R.plurals.setuju_menunggu, kiriman.single().jumlah.count { it != null }),
                Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks3,
            )
        }
        Panah()
    }
}

@Composable
internal fun KartuLinkAktif(link: LinkHitung, zona: ZoneId, modifier: Modifier, setelan: Setelan?, onBatal: () -> Unit) {
    val w = Kloply.warna
    val l = link.aktif ?: return
    Column(modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 12.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.link_aktif), style = HurufKloply.label, color = w.teks)
                Text(
                    stringResource(R.string.link_sampai, waktu(l.sampai.atZone(zona))), Modifier.padding(top = 2.dp),
                    style = HurufKloply.kecil, color = w.teks3,
                )
            }
            TombolTeks(stringResource(R.string.link_batal), onClick = onBatal)
        }
        if (setelan != null) BarisKabari(setelan)
    }
}

@Composable
internal fun LembarBatalLink(onTutup: () -> Unit, onBatal: () -> Unit) = Lembar(
    stringResource(R.string.link_batal_judul), stringResource(R.string.link_batal_isi), onTutup,
    kaki = {
        TombolBahaya(stringResource(R.string.link_batal_tombol), Modifier.fillMaxWidth(), onClick = onBatal)
        TombolKedua(stringResource(R.string.umum_kembali), Modifier.fillMaxWidth(), onClick = onTutup)
    },
) {}

/**
 * Linknya baru dibuat saat salah satu tombol diketuk, jadi membuka lembar ini saja tidak meninggalkan link yang aktif.
 * Pesan dan penerimanya terlihat di WhatsApp sebelum dikirim (kebijakan IZN-9).
 */
@Composable
internal fun LembarLink(
    link: LinkHitung,
    usaha: String,
    bahan: List<BahanHitung>,
    zona: ZoneId,
    /** Hitungan yang sudah masuk tidak dipakai, dan karyawan mengulang lewat link baru. */
    ulang: Boolean,
    onTutup: () -> Unit,
    /** Terisi bila ada yang perlu dikabarkan setelah lembarnya tertutup. */
    onJadi: (Int?) -> Unit,
) {
    val w = Kloply.warna
    val konteks = LocalContext.current
    val teks = LocalResources.current
    val lingkup = rememberCoroutineScope()
    var proses by remember { mutableStateOf<Int?>(null) }
    var gagal by remember { mutableStateOf<Int?>(null) }
    // Gagal membuka pilihan berbagi tidak membuat link kedua.
    var sudahBaru by rememberSaveable { mutableStateOf(false) }
    val pakaiLama = (!ulang || sudahBaru) && link.berlaku
    // Diingat sejak dibuka, supaya kalimatnya tidak berganti saat lembarnya turun.
    val lama = remember { link.aktif.takeIf { pakaiLama } }

    fun jalankan(tombol: Int, kabar: Int?, aksi: (LinkAktif) -> Unit) {
        if (proses != null) return
        proses = tombol
        gagal = null
        lingkup.launch {
            val g = if (pakaiLama) null else link.buat(usaha, bahan)
            proses = null
            val l = link.aktif
            if (g != null || l == null) {
                gagal = if (g == Gangguan.SAMBUNGAN) R.string.link_putus else (g ?: Gangguan.SERVER).teks
                return@launch
            }
            sudahBaru = true
            try {
                aksi(l)
                onJadi(kabar)
            } catch (_: ActivityNotFoundException) {
                gagal = R.string.link_tanpa_aplikasi
            }
        }
    }

    Lembar(
        stringResource(if (ulang) R.string.setuju_ulang else R.string.link_bagikan),
        stringResource(if (ulang) R.string.setuju_ulang_ket else R.string.link_ket), onTutup,
        kaki = {
            Kurangnya(gagal?.let { stringResource(it) }, true)
            TombolUtama(
                stringResource(if (proses == R.string.kartu_kirim) R.string.link_proses else R.string.kartu_kirim), Modifier.fillMaxWidth(),
                proses = proses == R.string.kartu_kirim,
            ) { jalankan(R.string.kartu_kirim, null) { bagikanTeks(konteks, pesanLink(teks, usaha, it, link.bagikan(it), zona), teks.getString(R.string.link_bagikan)) } }
            TombolKedua(stringResource(if (proses == R.string.link_salin) R.string.link_proses else R.string.link_salin), Modifier.fillMaxWidth()) {
                // Android 13 ke atas sudah menampilkan tandanya sendiri.
                jalankan(R.string.link_salin, R.string.link_disalin.takeIf { Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU }) {
                    salinRahasia(konteks, teks.getString(R.string.link_nama), link.bagikan(it))
                }
            }
        },
    ) {
        Text(
            if (lama != null) stringResource(R.string.link_masih, waktu(lama.sampai.atZone(zona)))
            else teksBanyak(R.plurals.link_isi, bahan.size, menit(bahan.size)),
            Modifier.padding(top = 16.dp), style = HurufKloply.kecil, color = w.teks2,
        )
        if (lama != null && lama.bahan.map { it.id to it.kemasan } != bahan.map { it.id to it.kemasan }) {
            Text(stringResource(R.string.link_berubah), Modifier.padding(top = 12.dp), style = HurufKloply.kecil, color = w.sedangTeks)
        }
    }
}

internal fun pesanLink(teks: Resources, usaha: String, l: LinkAktif, tautan: String, zona: ZoneId): String = teks.getString(
    R.string.link_pesan, if (usaha.isBlank()) "" else teks.getString(R.string.link_untuk, usaha), l.bahan.size, menit(l.bahan.size), tautan, waktu(l.sampai.atZone(zona)),
)

/** Nama panggilan dari link hitung. Halaman karyawan menjanjikan namanya bisa dihapus kapan saja. */
@Composable
internal fun LembarPanggilan(nama: List<String>, onTutup: () -> Unit, onHapus: (String) -> Unit) = Lembar(
    stringResource(R.string.panggilan_judul), stringResource(R.string.panggilan_ket), onTutup,
) {
    Column(Modifier.padding(top = 12.dp)) {
        nama.forEach { n ->
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(n, Modifier.weight(1f), style = HurufKloply.isi, color = Kloply.warna.teks)
                TombolIkon(R.drawable.ic_hapus, stringResource(R.string.panggilan_hapus, n)) { onHapus(n) }
            }
        }
    }
}
