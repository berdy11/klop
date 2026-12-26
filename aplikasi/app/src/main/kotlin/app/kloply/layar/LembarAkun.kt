package app.kloply.layar

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.Cadangan
import app.kloply.IsiCadangan
import app.kloply.KeadaanCadangan
import app.kloply.Peran
import app.kloply.R
import app.kloply.mesin.jam
import app.kloply.mesin.tanggal
import app.kloply.teksBanyak
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolBahaya
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolUtama
import app.kloply.tema.kaca
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

private const val HP_INI = ""

private fun saatPendek(t: Instant, zona: ZoneId): String = t.atZone(zona).let { "${tanggal(it.toLocalDate())}, ${jam(it.toLocalTime(), zona)}" }

/** Keadaan cadangan dalam satu baris, selalu menurut yang benar-benar sudah sampai di server. */
@Composable
internal fun sebutCadangan(c: Cadangan, zona: ZoneId): String {
    val terakhir = c.terakhir
    return when {
        c.akun.terputus -> stringResource(R.string.cadang_terputus)
        !c.akun.masuk -> stringResource(R.string.cadang_belum)
        c.keadaan == KeadaanCadangan.MEMILIH -> stringResource(R.string.cadang_memilih)
        c.keadaan == KeadaanCadangan.MENGIRIM -> stringResource(R.string.cadang_mengirim)
        c.keadaan == KeadaanCadangan.MASALAH -> stringResource(c.sebab ?: R.string.cadang_masalah)
        c.keadaan == KeadaanCadangan.MENUNGGU ->
            if (c.tertunda > 0) teksBanyak(R.plurals.cadang_menunggu_isi, c.tertunda) else stringResource(R.string.cadang_menunggu)
        terakhir != null -> stringResource(R.string.cadang_beres, saatPendek(terakhir, zona))
        else -> stringResource(R.string.cadang_kosong)
    }
}

@Composable
internal fun LembarCadangan(c: Cadangan, isi: () -> IsiCadangan, zona: ZoneId, onTutup: () -> Unit, onMasuk: () -> Unit) {
    val w = Kloply.warna
    val lingkup = rememberCoroutineScope()
    var mencoba by remember { mutableStateOf(false) }
    val gagal = c.keadaan == KeadaanCadangan.MENUNGGU || c.keadaan == KeadaanCadangan.MASALAH
    Lembar(
        stringResource(R.string.cadang_judul), sebutCadangan(c, zona), onTutup,
        kaki = {
            when {
                !c.akun.masuk -> TombolUtama(stringResource(R.string.masuk_tombol), Modifier.fillMaxWidth(), onClick = onMasuk)
                gagal || mencoba -> TombolUtama(stringResource(if (mencoba) R.string.cadang_mengirim else R.string.umum_coba_lagi), Modifier.fillMaxWidth(), proses = mencoba) {
                    mencoba = true
                    lingkup.launch {
                        c.selaraskan(isi())
                        mencoba = false
                    }
                }
                else -> TombolKedua(stringResource(R.string.umum_tutup), Modifier.fillMaxWidth(), onClick = onTutup)
            }
        },
    ) {
        Text(
            stringResource(
                when {
                    c.akun.terputus -> R.string.cadang_ket_terputus
                    !c.akun.masuk -> R.string.cadang_ket_belum
                    gagal -> R.string.cadang_ket_gagal
                    else -> R.string.cadang_ket
                },
            ),
            Modifier.padding(top = 16.dp), style = HurufKloply.kecil, color = w.teks,
        )
        Text(stringResource(R.string.masuk_data), Modifier.padding(top = 12.dp), style = HurufKloply.kecil, color = w.teks2)
    }
}

/** Akunnya sudah punya cadangan, dan HP ini sudah punya catatan. Tidak ada yang diganti sebelum dipilih. */
@Composable
internal fun LembarPilih(c: Cadangan, isi: () -> IsiCadangan, zona: ZoneId = ZoneId.systemDefault(), onTutup: () -> Unit, onSelesai: () -> Unit) {
    val w = Kloply.warna
    val lingkup = rememberCoroutineScope()
    val punya = remember { isi().milikSendiri }
    var pilih by rememberSaveable { mutableStateOf<String?>(null) }
    var proses by remember { mutableStateOf(false) }
    var gangguan by remember { mutableStateOf<Int?>(null) }
    var diminta by remember { mutableStateOf(false) }
    val terpilih = c.pilihan.find { it.id == pilih }
    Lembar(
        stringResource(R.string.pilih_judul), stringResource(R.string.pilih_ket), onTutup,
        kaki = {
            val salah = gangguan
            if (salah != null) Galat(salah) else Kurangnya(if (pilih == null) stringResource(R.string.pilih_kurang) else null, diminta)
            TombolUtama(
                stringResource(if (!proses) R.string.pilih_tombol else if (terpilih != null) R.string.pilih_mengambil else R.string.masuk_menyambung),
                Modifier.fillMaxWidth(), siap = pilih != null, proses = proses,
            ) {
                if (pilih == null) {
                    diminta = true
                } else {
                    proses = true
                    gangguan = null
                    lingkup.launch {
                        if (terpilih != null) {
                            gangguan = c.kembalikan(terpilih)?.teks
                        } else if (c.pakaiHpIni(isi())) {
                            onSelesai()
                        } else {
                            gangguan = R.string.ganggu_sambungan
                        }
                        proses = false
                    }
                }
            }
        },
    ) {
        Column(Modifier.padding(top = 20.dp).selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            c.pilihan.forEach { ada ->
                KartuPilih(
                    if (ada.cabang == null) ada.nama else stringResource(R.string.undang_sebut_kepala, ada.nama), ada.terakhir?.let { stringResource(R.string.pilih_terakhir, saatPendek(it, zona)) } ?: stringResource(R.string.pilih_cadangan),
                    pilih == ada.id,
                ) { if (!proses) pilih = ada.id }
            }
            KartuPilih(
                stringResource(if (punya) R.string.pilih_hp else R.string.pilih_awal), stringResource(R.string.pilih_hp_ket), pilih == HP_INI,
            ) { if (!proses) pilih = HP_INI }
        }
        if (punya && terpilih != null) {
            Text(
                stringResource(R.string.pilih_akibat), Modifier.padding(top = 16.dp).semantics { liveRegion = LiveRegionMode.Polite },
                style = HurufKloply.kecil, color = w.teks,
            )
        }
    }
}

@Composable
private fun KartuPilih(nama: String, isi: String, aktif: Boolean, onPilih: () -> Unit) {
    val w = Kloply.warna
    Column(
        Modifier
            .fillMaxWidth()
            .kaca(SudutKartu)
            .clip(SudutKartu)
            .then(if (aktif) Modifier.border(2.dp, w.aksen, SudutKartu) else Modifier)
            .selectable(aktif, role = Role.RadioButton, onClick = onPilih)
            .heightIn(min = 64.dp)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(nama, style = HurufKloply.angka, color = w.teks)
        Text(isi, style = HurufKloply.keterangan, color = w.teks3)
    }
}

@Composable
private fun Galat(teks: Int) = Text(
    stringResource(teks), Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
    style = HurufKloply.kecil, color = Kloply.warna.sedangTeks, textAlign = TextAlign.Center,
)

@Composable
internal fun LembarKeluar(c: Cadangan, onTutup: () -> Unit, onKeluar: () -> Unit) {
    Lembar(
        stringResource(R.string.keluar_judul), stringResource(if (c.peran == Peran.KEPALA) R.string.kepala_keluar_isi else R.string.keluar_isi), onTutup,
        kaki = {
            TombolBahaya(stringResource(R.string.keluar_tombol), Modifier.fillMaxWidth(), onClick = onKeluar)
            TombolKedua(stringResource(R.string.umum_batal), Modifier.fillMaxWidth(), onClick = onTutup)
        },
    ) {
        if (c.tertunda > 0) {
            val isi = if (c.peran == Peran.KEPALA) stringResource(R.string.kepala_keluar_tertunda, c.tertunda) else teksBanyak(R.plurals.keluar_tertunda, c.tertunda)
            Text(isi, Modifier.padding(top = 16.dp), style = HurufKloply.kecil, color = Kloply.warna.teks)
        }
    }
}

@Composable
internal fun LembarHapusAkun(c: Cadangan, onTutup: () -> Unit, onTerhapus: () -> Unit) {
    val lingkup = rememberCoroutineScope()
    var proses by remember { mutableStateOf(false) }
    var gangguan by remember { mutableStateOf<Int?>(null) }
    Lembar(
        stringResource(R.string.hapus_akun_judul), stringResource(if (c.peran == Peran.KEPALA) R.string.kepala_hapus_akun_isi else R.string.hapus_akun_isi), onTutup,
        kaki = {
            gangguan?.let { Galat(it) }
            TombolBahaya(stringResource(if (proses) R.string.hapus_akun_proses else R.string.hapus_akun), Modifier.fillMaxWidth(), proses) {
                proses = true
                gangguan = null
                lingkup.launch {
                    val g = c.hapusAkun()
                    proses = false
                    if (g == null) onTerhapus() else gangguan = g.teks
                }
            }
            TombolKedua(stringResource(R.string.umum_batal), Modifier.fillMaxWidth(), aktif = !proses, onClick = onTutup)
        },
    ) {}
}
