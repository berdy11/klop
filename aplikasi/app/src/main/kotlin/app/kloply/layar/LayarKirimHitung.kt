package app.kloply.layar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kloply.HitunganStok
import app.kloply.R
import app.kloply.mesin.hariTanggalPendek
import app.kloply.mesin.koma
import app.kloply.mesin.perluDicek
import app.kloply.teksBanyak
import app.kloply.tema.BarisSakelar
import app.kloply.tema.BilahSub
import app.kloply.tema.HurufKloply
import app.kloply.tema.KakiLayar
import app.kloply.tema.Kloply
import app.kloply.tema.Panah
import app.kloply.tema.PilihanTunggal
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolKedua
import app.kloply.tema.TombolUtama
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca
import app.kloply.tema.pudarBawah
import app.kloply.tema.sisi
import java.time.LocalDate

/** Periksa sebelum dikirim: yang belum dihitung di atas, dan tidak pernah dianggap 0. */
@Composable
fun LayarKirimHitung(
    hitungan: HitunganStok,
    /** Hari penjualan terakhir yang mungkin sudah mengurangi stok ini; yang pertama pilihan awal. */
    pilihan: List<LocalDate>,
    hariIni: LocalDate,
    /** Batas hitungan terakhir. Memilih batas yang sama berarti membetulkannya. */
    terakhir: LocalDate?,
    onKembali: () -> Unit,
    onBetulkan: (Int) -> Unit,
    onKirim: (LocalDate) -> Unit,
    /** Null bila usahanya hanya punya satu tempat. */
    cabang: String? = null,
) {
    val w = Kloply.warna
    val samping = sisi()
    val kosong = hitungan.total - hitungan.terisi
    val siap = hitungan.terisi > 0
    val tumpuk = hurufBesar()
    var sampai by rememberSaveable { mutableStateOf(pilihan.first()) }
    var diminta by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), onKembali) {
            Text(
                stringResource(R.string.kirim_judul), Modifier.weight(1f).semantics { heading() },
                style = HurufKloply.layar, color = w.teks, maxLines = 2,
            )
        }
        Column(
            Modifier
                .weight(1f)
                .pudarBawah()
                .verticalScroll(rememberScrollState())
                .padding(start = samping, end = samping, top = 8.dp, bottom = 32.dp),
        ) {
            if (cabang != null) Text(stringResource(R.string.cabang_di, cabang), Modifier.padding(bottom = 4.dp), style = HurufKloply.kecil, color = w.teks2)
            Text(stringResource(R.string.isi_sudah, hitungan.terisi, hitungan.total), style = HurufKloply.label, color = w.teks)
            Text(
                if (kosong > 0) stringResource(R.string.kirim_kosong, kosong) else stringResource(R.string.kirim_lengkap),
                Modifier.padding(top = 4.dp), style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.teks2,
            )
            BatasPenjualan(pilihan, sampai, hariIni, sampai == terakhir) { sampai = it }
            Column(Modifier.padding(top = 24.dp).fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
                // Yang belum dihitung di atas, lalu yang angkanya perlu dicek.
                hitungan.bahan.withIndex().sortedBy { (_, b) -> hitungan[b].let { x -> if (x == null) 0 else if (perluDicek(x, b.hitunganLalu)) 1 else 2 } }.forEach { (i, b) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { onBetulkan(i) }
                            .heightIn(min = 56.dp)
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(b.nama, style = HurufKloply.isi, color = w.teks)
                            if (tumpuk) NilaiBahan(b, hitungan[b])
                            CekLagi(b, hitungan[b])
                        }
                        if (!tumpuk) NilaiBahan(b, hitungan[b])
                        Panah()
                    }
                }
            }
        }
        KakiLayar {
            if (!siap) {
                Text(
                    stringResource(R.string.kirim_kurang), Modifier.fillMaxWidth(),
                    style = HurufKloply.kecil, color = if (diminta) w.sedangTeks else w.teks2, textAlign = TextAlign.Center,
                )
            }
            TombolUtama(stringResource(R.string.kirim_kirim), Modifier.fillMaxWidth(), siap = siap) {
                if (siap) onKirim(sampai) else diminta = true
            }
        }
    }
}

/** Batas ini harus sama dengan saat stok dihitung, kalau tidak selisihnya meleset (cut-off, 01_mekanisme.md §2). */
@Composable
internal fun BatasPenjualan(
    pilihan: List<LocalDate>,
    sampai: LocalDate,
    hariIni: LocalDate,
    membetulkan: Boolean,
    /** Hari stoknya dihitung; hitungan dari link bisa disetujui besoknya. */
    hariHitung: LocalDate = hariIni,
    ganti: Int = R.string.batas_ganti,
    onPilih: (LocalDate) -> Unit,
) {
    val w = Kloply.warna
    Text(stringResource(R.string.batas_judul), Modifier.padding(top = 24.dp, bottom = 4.dp), style = HurufKloply.label, color = w.teks)
    val nama = pilihan.associateWith {
        when (it) {
            hariIni -> stringResource(R.string.batas_hari_ini)
            hariIni.minusDays(1) -> stringResource(R.string.batas_kemarin)
            else -> hariTanggalPendek(it)
        }
    }
    if (pilihan.size > 1) PilihanTunggal(nama.values.toList(), nama[sampai], { p -> onPilih(nama.entries.first { it.value == p }.key) })
    Text(
        stringResource(
            when {
                membetulkan -> ganti
                sampai == hariHitung -> R.string.batas_ket_hari_ini
                else -> R.string.batas_ket_kemarin
            },
            hariTanggalPendek(sampai),
        ),
        Modifier.padding(top = if (pilihan.size > 1) 8.dp else 0.dp), style = HurufKloply.kecil, color = if (membetulkan) w.sedangTeks else w.teks3,
    )
}

/** Tawaran melihat hasil besok lewat beberapa bahan saja ([app.kloply.bahanCepat]). */
class PilihanCepatHasil(val bahan: List<String>, val dipilih: Boolean, val onPilih: () -> Unit)

@Composable
fun LayarTerkirim(
    kosong: Int,
    adaLaporan: Boolean,
    /** Kapan hitungan berikutnya. */
    berikut: String?,
    ingatkan: Boolean,
    onIngatkan: (Boolean) -> Unit,
    cepat: PilihanCepatHasil? = null,
    onSelesai: () -> Unit,
) {
    val w = Kloply.warna
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = sisi(), vertical = 48.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.size(72.dp).background(w.amanLatar, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_centang), null, Modifier.size(32.dp), tint = w.amanTeks)
            }
            Text(
                stringResource(R.string.terkirim_judul), Modifier.padding(top = 24.dp).semantics { heading() },
                style = HurufKloply.layar, color = w.teks, textAlign = TextAlign.Center,
            )
            Text(
                stringResource(if (adaLaporan) R.string.terkirim_laporan else R.string.terkirim_awal) + if (kosong > 0) " " + stringResource(R.string.terkirim_sisa, kosong) else "",
                Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = w.teks2, textAlign = TextAlign.Center,
            )
            if (berikut != null) {
                Column(Modifier.padding(top = 32.dp).fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
                        Text(stringResource(R.string.hitung_berikut), style = HurufKloply.kecil, color = w.teks2)
                        Text(berikut, Modifier.padding(top = 2.dp), style = HurufKloply.angka, color = w.teks)
                    }
                    BarisSakelar(stringResource(R.string.terkirim_ingatkan), stringResource(R.string.lain_ingat_aktif), ingatkan, onIngatkan)
                }
            }
            if (cepat != null && cepat.bahan.isNotEmpty()) {
                Column(Modifier.padding(top = 12.dp).fillMaxWidth().kaca(SudutKartu).padding(20.dp)) {
                    Text(stringResource(if (cepat.dipilih) R.string.cepat_dipilih else R.string.cepat_tanya), style = HurufKloply.kartu, color = w.teks)
                    Text(if (cepat.dipilih) stringResource(R.string.cepat_dipilih_ket) else teksBanyak(R.plurals.cepat_ket, cepat.bahan.size), Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = w.teks2)
                    if (cepat.dipilih) Text(cepat.bahan.joinToString(koma), Modifier.padding(top = 8.dp), style = HurufKloply.kecil, color = w.teks)
                    else TombolKedua(stringResource(R.string.cepat_mau), Modifier.padding(top = 16.dp).fillMaxWidth(), onClick = cepat.onPilih)
                }
            }
        }
        KakiLayar { TombolUtama(stringResource(if (adaLaporan) R.string.terkirim_lihat else R.string.umum_selesai), Modifier.fillMaxWidth(), onClick = onSelesai) }
    }
}
