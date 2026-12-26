package app.kloply.layar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import app.kloply.Alasan
import app.kloply.BarisBahan
import app.kloply.BelumBisa
import app.kloply.BukuCatatan
import app.kloply.BukuTambahan
import app.kloply.UjiTakar
import app.kloply.Catatan
import app.kloply.CatatanTim
import app.kloply.DaftarMenu
import app.kloply.JenisCatatan
import app.kloply.Laporan
import app.kloply.PilihanCepat
import app.kloply.R
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import app.kloply.RincianBahan
import app.kloply.mesin.PetunjukData
import app.kloply.mesin.Sebab
import app.kloply.mesin.angka
import app.kloply.mesin.jumlah
import app.kloply.mesin.kemungkinanSebab
import app.kloply.mesin.nilaiStatus
import app.kloply.mesin.persen
import app.kloply.mesin.rupiah
import app.kloply.mesin.waktu
import app.kloply.samaNama
import app.kloply.tema.BilahSub
import app.kloply.tema.Bunyi
import app.kloply.tema.ButirWaktu
import app.kloply.tema.HurufKloply
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.LembarUntuk
import app.kloply.tema.Panah
import app.kloply.tema.PesanBawah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolTeks
import app.kloply.tema.hurufBesar
import app.kloply.tema.kaca
import app.kloply.tema.pudarBawah
import app.kloply.tema.searahBaca
import app.kloply.tema.sisi
import app.kloply.tema.tanya
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

/** Ke mana tombol di rincian membawa pengguna. Kembalinya selalu ke rincian ini, kecuali pindah tab. */
class AksiRincian(
    val kembali: () -> Unit,
    val penjualan: () -> Unit,
    val resep: (String) -> Unit,
    val menu: () -> Unit,
    val hitung: () -> Unit,
)

/**
 * Rincian satu bahan: berapa, dari mana angkanya, dan apa yang bisa dicek.
 * Catatan yang terlupa ditambahkan ke laporan ini juga, jadi angkanya langsung berubah di layar ini.
 */
@Composable
fun LayarRincian(nama: String, laporan: Laporan, buku: BukuCatatan, daftar: DaftarMenu, zona: ZoneId, pesan: SnackbarHostState, aksi: AksiRincian, tambahan: BukuTambahan = remember { BukuTambahan() }, namaCabang: (String) -> String? = { it }) {
    val w = Kloply.warna
    val kepala = LokalKepala.current
    val teks = LocalResources.current
    val lingkup = rememberCoroutineScope()
    val umpan = Kloply.umpan
    val bahan = laporan.bahan.find { it.nama == nama }
    val belum = laporan.sendiri?.belumBisa?.find { it.nama == nama }
    val rincian = bahan?.rincian ?: belum?.rincian
    var cara by rememberSaveable { mutableStateOf(false) }
    var borang by rememberSaveable(stateSaver = Borang.Penyimpan) { mutableStateOf<Borang?>(null) }

    var uji by rememberSaveable(stateSaver = IsianUji.Penyimpan) { mutableStateOf<IsianUji?>(null) }
    // Null di laporan contoh: tidak ada bahan sungguhan di belakangnya.
    val isiBahan = (bahan?.rincian ?: belum?.rincian)?.akhir?.bahanId?.let(daftar::bahan)
    // Uji takar mengubah resep, dan resep hanya diatur pemilik.
    val menuUji = isiBahan?.takeIf { !kepala }?.let { b -> menuUntukUji(daftar, b.id, rincian?.menu.orEmpty().map { it.menuId }) }.orEmpty()

    fun kabari(isi: String, tombol: Int = R.string.umum_urungkan, urungkan: () -> Unit) {
        lingkup.launch { if (pesan.tanya(isi, teks.getString(tombol))) urungkan() }
    }

    fun buka(b: Borang) {
        pesan.currentSnackbarData?.dismiss()
        borang = b
    }

    fun catat(jenis: JenisCatatan) {
        val r = rincian ?: return
        val pilihan = daftar.pilihanCatat(true).find { samaNama(it.nama, nama) } ?: PilihanCepat(nama, r.akhir.kemasan, r.akhir.harga)
        buka(Borang(jenis).apply { pilih(pilihan) })
    }

    var tim by rememberSaveable(stateSaver = IsianTim.Penyimpan) { mutableStateOf<IsianTim?>(null) }
    fun bukaTim(i: IsianTim) {
        pesan.currentSnackbarData?.dismiss()
        tim = i
    }

    val mulaiUji = {
        if (isiBahan != null && menuUji.isNotEmpty()) {
            pesan.currentSnackbarData?.dismiss()
            uji = IsianUji(isiBahan.id, menuUji.first().id)
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            BilahSub(R.drawable.ic_kembali, stringResource(R.string.umum_kembali), aksi.kembali) {
                Column(Modifier.weight(1f)) {
                    Text(nama, Modifier.semantics { heading() }, style = HurufKloply.layar, color = w.teks, maxLines = 2)
                    Text(
                        listOfNotNull(laporan.rentang, isiBahan?.tempat).joinToString("\u00A0· "), style = HurufKloply.keterangan, color = w.teks3,
                    )
                }
            }
            Column(
                Modifier
                    .weight(1f)
                    .pudarBawah()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(start = sisi(), end = sisi(), top = 8.dp, bottom = 96.dp),
            ) {
                if (laporan.sendiri == null) Text(stringResource(R.string.lapor_contoh), style = HurufKloply.keterangan, color = w.teks3)
                if (bahan != null) {
                    Angka(bahan)
                    Perbandingan(bahan) { cara = true }
                    // Pencatatan "basi" yang melonjak perlu dilihat, bukan dituduhkan (01_mekanisme.md §3).
                    bahan.terbuangBiasa?.let {
                        Column(Modifier.padding(top = 16.dp)) {
                            CatatanInfo(stringResource(R.string.rincian_lonjakan, rupiah(bahan.hasil.sudahJelasRp ?: 0), rupiah(it)), null) {}
                        }
                    }
                    DaftarSebab(bahan, laporan, daftar, aksi, mulaiUji.takeIf { menuUji.isNotEmpty() }, ::catat)
                } else if (belum != null) {
                    BelumDibandingkan(belum, aksi, ::catat)
                }
                if (isiBahan != null && !kepala) {
                    BagianUji(tambahan.uji(isiBahan.id), isiBahan, menuUji, zona, mulaiUji) { u, m ->
                        // Resepnya untuk sekali buat: takaran satu porsi dikali jumlah jadinya.
                        daftar.ubahMenu(m.copy(resep = m.resep.map { if (it.bahanId == u.bahanId) it.copy(jumlah = u.rata * (m.hasil?.takeIf { h -> h > 0 } ?: 1.0)) else it }))
                        umpan(Bunyi.SIMPAN)
                        kabari(teks.getString(R.string.uji_dipakai, m.nama, jumlah(u.rata, u.satuan))) { daftar.taruh(m) }
                    }
                }
                if (isiBahan != null) BagianTim(tambahan.tim(isiBahan.id), zona, { bukaTim(IsianTim(null)) }) { bukaTim(IsianTim.dari(it)) }
                if (rincian != null) CatatanDipakai(rincian, zona, namaCabang) { buka(Borang.dari(it)) }
                val perubahan = tambahan.perubahan.filter { samaNama(it.nama, nama) }
                if (laporan.sendiri != null && perubahan.isNotEmpty()) {
                    JudulBagian(stringResource(R.string.ubah_bahan))
                    Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu)) { DaftarPerubahan(perubahan, zona, false, 3) }
                }
                Text(
                    stringResource(R.string.beranda_petunjuk), Modifier.padding(top = 32.dp),
                    style = HurufKloply.kecil, color = w.teks2,
                )
            }
        }
        PesanBawah(pesan, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = sisi(), vertical = 16.dp))
    }

    LembarUntuk(bahan.takeIf { cara }) { LembarCara(it, laporan.rentang, zona) { cara = false } }

    LembarUntuk(uji) { i ->
        if (isiBahan != null) {
            LembarUji(
                i, isiBahan, menuUji,
                onTutup = {
                    if (uji === i) {
                        uji = null
                        if (i.teks.any { it.isNotBlank() }) kabari(teks.getString(R.string.catat_belum_disimpan), R.string.catat_buka_lagi) { uji = i }
                    }
                },
            ) { m, resep ->
                if (uji === i) {
                    uji = null
                    val u = UjiTakar(tambahan.idBaru(), tambahan.sekarang(), m.id, m.nama, isiBahan.id, isiBahan.nama, isiBahan.takar, resep, i.terisi)
                    tambahan.simpan(u)
                    umpan(Bunyi.SIMPAN)
                    kabari(teks.getString(R.string.uji_tersimpan)) { tambahan.hapus(u) }
                }
            }
        }
    }

    LembarUntuk(tim) { i ->
        if (isiBahan != null) {
            val lama = remember(i) { tambahan.tim(isiBahan.id).find { it.id == i.lama } }
            LembarTim(
                i, nama, onGagal = { lingkup.launch { pesan.tanya(teks.getString(it), teks.getString(R.string.umum_tutup)) } },
                onTutup = {
                    if (tim === i) {
                        tim = null
                        if (i.isi != lama?.isi.orEmpty() || i.foto != lama?.foto) kabari(teks.getString(R.string.catat_belum_disimpan), R.string.catat_buka_lagi) { tim = i }
                    }
                },
                onHapus = lama?.let { c ->
                    {
                        if (tim === i) {
                            tim = null
                            tambahan.hapus(c)
                            umpan(Bunyi.HAPUS)
                            kabari(teks.getString(R.string.tim_dihapus)) { tambahan.simpan(c) }
                        }
                    }
                },
            ) {
                if (tim === i) {
                    tim = null
                    val baru = CatatanTim(lama?.id ?: tambahan.idBaru(), lama?.saat ?: tambahan.sekarang(), isiBahan.id, i.isi.trim(), i.foto)
                    tambahan.simpan(baru)
                    umpan(Bunyi.SIMPAN)
                    kabari(teks.getString(R.string.tim_tersimpan)) { if (lama == null) tambahan.hapus(baru) else tambahan.simpan(lama) }
                }
            }
        }
    }

    LembarUntuk(borang) { b ->
        val lama = remember(b) { b.ubahId?.let { id -> buku.isi.find { it.id == id } } }
        LembarCatat(
            b, emptyList(), emptyList(), untuk = stringResource(R.string.rincian_masuk, laporan.rentang),
            tanggal = lama?.let { it.saat.atZone(zona).toLocalDate() to buku.sekarang().atZone(zona).toLocalDate() },
            onTutup = {
                if (borang === b) {
                    borang = null
                    if (!b.jumlahBaru || b.totalDiketik) kabari(teks.getString(R.string.catat_belum_disimpan), R.string.catat_buka_lagi) { borang = b }
                }
            },
            onSimpan = {
                if (borang === b && b.kurang == null) {
                    borang = null
                    if (lama != null) {
                        val baru = lama.copy(jumlah = b.nilaiJumlah!!, nilaiRp = b.nilaiAkhir(), saat = saatCatatan(b.tanggal, lama.saat, buku.sekarang().atZone(zona)))
                        buku.simpan(baru)
                        val lepasJejak = tambahan.diubah(lama, baru, zona)
                        umpan(Bunyi.SIMPAN)
                        kabari(teks.getString(R.string.catat_diperbarui)) { buku.simpan(lama); lepasJejak() }
                    } else {
                        // Tepat saat stok dihitung: masih masuk laporan ini, bukan laporan berikutnya.
                        val c = buku.tambah(b.jenis, b.namaAkhir, b.nilaiJumlah!!, b.satuan, b.nilaiAkhir(), rincian?.akhir?.saat ?: buku.sekarang())
                        umpan(Bunyi.TAMBAH)
                        kabari(teks.getString(R.string.catat_tersimpan, c.nama, jumlah(c.jumlah, c.satuan))) { buku.hapus(c) }
                    }
                }
            },
            onHapus = lama?.let { c ->
                {
                    if (borang === b) {
                        borang = null
                        buku.hapus(c)
                        val lepasJejak = tambahan.diubah(c, null, zona)
                        umpan(Bunyi.HAPUS)
                        kabari(teks.getString(R.string.catat_dihapus, c.nama)) { buku.simpan(c); lepasJejak() }
                    }
                }
            },
        )
    }
}

@Composable
private fun Angka(b: BarisBahan) {
    val w = Kloply.warna
    val h = b.hasil
    val kurang = h.belumJelas < 0 && h.hilang == 0.0
    Column(Modifier.padding(top = 12.dp)) {
        if (kurang) Text(stringResource(R.string.rincian_kurang_label), style = HurufKloply.kecil, color = w.teks2) else Pil(b.status)
        FlowRow(Modifier.padding(top = 8.dp).semantics(mergeDescendants = true) {}, horizontalArrangement = Arrangement.spacedBy(8.dp), itemVerticalAlignment = Alignment.Bottom) {
            Text(
                if (kurang) jumlah(-h.belumJelas, b.satuan) else rupiah(h.hilangRp ?: 0),
                style = HurufKloply.angkaRincian, color = w.teks,
            )
            if (!kurang) Text(stringResource(R.string.rincian_hilang_kata), Modifier.padding(bottom = 3.dp), style = HurufKloply.label, color = w.teks2)
        }
        val s = nilaiStatus(h, b.riwayat, b.aturan)
        val rasio = h.rasio
        Text(
            listOfNotNull(
                when {
                    kurang -> stringResource(R.string.rincian_kurang)
                    h.hilang > 0 -> stringResource(R.string.rincian_lebih, jumlah(h.hilang, b.satuan))
                    else -> stringResource(R.string.rincian_pas)
                },
                when {
                    h.belumJelas <= 0 || rasio == null -> null
                    s.masihKalibrasi -> stringResource(R.string.rincian_batas_awal, persen(rasio), persen(s.normal, 0))
                    else -> stringResource(R.string.rincian_biasanya, persen(rasio), persen(s.normal))
                },
            ).joinToString(" "),
            Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = w.teks2,
        )
    }
}

/** Satu batang atau satu baris di bagian perbandingan. Warna dan arsirannya sama di keduanya. */
private class Batang(val nama: String, val jumlah: Double, val warna: Color, val arsir: Boolean = false)

/** Seharusnya, sebenarnya, dan yang sudah dicatat, dengan skala yang sama. Lebihnya dirinci satu per satu di bawahnya. */
@Composable
private fun Perbandingan(b: BarisBahan, onCara: () -> Unit) {
    val w = Kloply.warna
    val h = b.hasil
    val p = b.periode
    val batang = listOfNotNull(
        Batang(stringResource(R.string.rincian_batang_seharusnya), p.seharusnya, w.teks3.copy(alpha = 0.35f)),
        Batang(stringResource(R.string.rincian_batang_sebenarnya), h.sebenarnya, w.aksen),
        if (p.terbuang > 0) Batang(stringResource(R.string.rincian_batang_terbuang), p.terbuang, w.teks3, arsir = true) else null,
        if (p.dikeluarkan > 0) Batang(stringResource(R.string.rincian_dipakai), p.dikeluarkan, w.teks3) else null,
    )
    Column(Modifier.padding(top = 20.dp).fillMaxWidth().kaca(SudutKartu).padding(20.dp)) {
        Text(stringResource(R.string.rincian_grafik), style = HurufKloply.label, color = w.teks)
        if (hurufBesar()) {
            Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                batang.forEach { Bilah(it, jumlah(it.jumlah, b.satuan), batang.maxOf { x -> x.jumlah }) }
            }
        } else {
            GrafikBatang(batang, b.satuan, Modifier.padding(top = 16.dp))
        }
        if (h.hilang > 0) {
            Text(
                stringResource(R.string.rincian_selisih, jumlah(h.hilang, b.satuan), rupiah(h.hilangRp ?: 0)), Modifier.padding(top = 12.dp),
                style = HurufKloply.label, color = w.teks,
            )
        }
    }
    val belum = maxOf(h.belumJelas, 0.0)
    Column(Modifier.padding(top = 12.dp).fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
        if (belum > 0) {
            BarisBagian(w.aksen, false, stringResource(R.string.beranda_belum), stringResource(R.string.beranda_lebih, jumlah(belum, b.satuan)), rupiah(h.belumJelasRp ?: 0))
        }
        if (p.terbuang > 0) {
            BarisBagian(w.teks3, true, stringResource(R.string.beranda_jelas), stringResource(R.string.rincian_terbuang, jumlah(p.terbuang, b.satuan)), rupiah(h.sudahJelasRp ?: 0))
        }
        if (p.dikeluarkan > 0) {
            BarisBagian(w.teks3, false, stringResource(R.string.rincian_dipakai), stringResource(R.string.rincian_bukan_hilang), jumlah(p.dikeluarkan, b.satuan))
        }
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onCara).heightIn(min = 52.dp).padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.cara_buka), Modifier.weight(1f), style = HurufKloply.label, color = w.teks)
            Panah()
        }
    }
}

private val TinggiBatang = 120.dp

/** Garis takar jingga menandai batas "seharusnya" di batang "sebenarnya" (butir 43). */
@Composable
private fun GrafikBatang(batang: List<Batang>, satuan: String, modifier: Modifier) {
    val w = Kloply.warna
    val puncak = batang.maxOf { it.jumlah }.takeIf { it > 0 } ?: 1.0
    val takar = (batang.first().jumlah / puncak).toFloat()
    val dibaca = batang.joinToString(", ") { "${it.nama} ${jumlah(it.jumlah, satuan)}" }
    var tampil by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { tampil = true }
    val tumbuh by animateFloatAsState(if (tampil) 1f else 0f, tween(350), label = "batang")
    val jarak = Arrangement.spacedBy(8.dp)
    Column(modifier.clearAndSetSemantics { contentDescription = dibaca }) {
        Row(
            Modifier.fillMaxWidth().drawBehind { drawLine(w.garisTombol, Offset(0f, size.height), Offset(size.width, size.height), 1.5.dp.toPx()) }
                .padding(horizontal = 8.dp),
            horizontalArrangement = jarak, verticalAlignment = Alignment.Bottom,
        ) {
            batang.forEachIndexed { i, x ->
                val bagian = (x.jumlah / puncak).toFloat()
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(jumlah(x.jumlah, satuan), Modifier.padding(bottom = 4.dp), style = HurufKloply.keterangan, color = w.teks, textAlign = TextAlign.Center)
                    Box(
                        Modifier.widthIn(max = 56.dp).fillMaxWidth().height(maxOf(TinggiBatang * bagian, 2.dp)).drawBehind {
                            // Hanya gambarnya yang tumbuh; tempatnya tetap, supaya angkanya tidak ikut bergeser.
                            val tinggi = size.height * tumbuh
                            if (!x.arsir) drawRoundRect(x.warna, Offset(0f, size.height - tinggi), Size(size.width, tinggi), sudutBatang(tinggi))
                            else gambarArsir(x.warna, Offset(0f, size.height - tinggi), Size(size.width, tinggi))
                            if (i == 1 && takar < 1f && tumbuh == 1f) {
                                val y = size.height - TinggiBatang.toPx() * takar
                                drawLine(w.kartu, Offset(0f, y), Offset(size.width, y), 2.dp.toPx())
                                searahBaca { drawLine(w.aksen, Offset(-22.dp.toPx(), y), Offset(-4.dp.toPx(), y), 2.dp.toPx()) }
                            }
                        },
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 6.dp), horizontalArrangement = jarak) {
            batang.forEach { Text(it.nama, Modifier.weight(1f), style = HurufKloply.keterangan, color = w.teks3, textAlign = TextAlign.Center) }
        }
    }
}

private fun DrawScope.sudutBatang(tinggi: Float) = CornerRadius(minOf(6.dp.toPx(), tinggi / 2))

/** Garis miring, untuk yang sudah dicatat: bedanya tidak hanya dari warna. */
private fun DrawScope.gambarArsir(warna: Color, letak: Offset, bidang: Size) = clipRect(letak.x, letak.y, letak.x + bidang.width, letak.y + bidang.height) {
    val jarak = 5.dp.toPx()
    var x = letak.x - bidang.height
    while (x < letak.x + bidang.width) {
        drawLine(warna, Offset(x, letak.y + bidang.height), Offset(x + bidang.height, letak.y), 1.5.dp.toPx())
        x += jarak
    }
    drawRect(warna, letak, bidang, style = Stroke(1.dp.toPx()))
}

/** Untuk huruf besar: tiap batang rebah dan mendapat baris sendiri. */
@Composable
private fun Bilah(x: Batang, nilai: String, puncak: Double) {
    val w = Kloply.warna
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(x.nama, style = HurufKloply.kecil, color = w.teks2)
            Text(nilai, style = HurufKloply.angka, color = w.teks)
        }
        Box(
            Modifier.padding(top = 6.dp).fillMaxWidth().height(10.dp).drawBehind {
                val bidang = Size(size.width * (x.jumlah / puncak).toFloat(), size.height)
                searahBaca { if (x.arsir) gambarArsir(x.warna, Offset.Zero, bidang) else drawRoundRect(x.warna, Offset.Zero, bidang, CornerRadius(size.height / 2)) }
            },
        )
    }
}

@Composable
private fun BarisBagian(warna: Color, arsir: Boolean, nama: String, keterangan: String, nilai: String) {
    val w = Kloply.warna
    Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}.padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).drawBehind {
                if (arsir) gambarArsir(warna, Offset.Zero, size) else drawRect(warna)
            },
        )
        FlowRow(
            Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp), itemVerticalAlignment = Alignment.CenterVertically,
            maxItemsInEachRow = if (hurufBesar()) 1 else 2,
        ) {
            Column(Modifier.weight(1f)) {
                Text(nama, style = HurufKloply.label, color = w.teks)
                Text(keterangan, Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks3)
            }
            Text(nilai, style = HurufKloply.angka, color = w.teks)
        }
    }
}

@Composable
private fun DaftarSebab(b: BarisBahan, l: Laporan, daftar: DaftarMenu, aksi: AksiRincian, onUji: (() -> Unit)?, onCatat: (JenisCatatan) -> Unit) {
    val r = b.rincian
    val kosong = l.sendiri?.hariKosong.orEmpty()
    val isi = kemungkinanSebab(
        b.periode, b.hasil, b.riwayat, PetunjukData(kosong.isNotEmpty(), r?.resepContoh == true, r?.belanjaKembar == true),
    )
    JudulBagian(stringResource(R.string.sebab_judul))
    if (isi.isEmpty()) {
        Text(stringResource(R.string.sebab_wajar), style = HurufKloply.kecil, color = Kloply.warna.teks2)
        return
    }
    // Menu yang paling banyak memakai bahan ini, karena takarannya paling berpengaruh.
    val menu = r?.menu?.firstNotNullOfOrNull { daftar.menu(it.menuId) }
    Column(Modifier.fillMaxWidth().kaca(SudutKartu).padding(vertical = 8.dp)) {
        isi.forEach { (sebab, mungkin) ->
            KartuSebab(
                stringResource(namaSebab(sebab)), mungkin,
                when (sebab) {
                    Sebab.BELANJA_DOBEL -> stringResource(R.string.sebab_dobel_isi)
                    Sebab.PENJUALAN_KOSONG -> stringResource(R.string.lapor_hari_kosong_singkat, sebutHari(kosong))
                    Sebab.RESEP_CONTOH -> stringResource(R.string.sebab_contoh_isi)
                    Sebab.TAKARAN -> stringResource(if (mungkin) R.string.sebab_takaran_stabil else R.string.sebab_takaran_isi)
                    Sebab.LONJAKAN -> stringResource(R.string.sebab_lonjakan_isi)
                    Sebab.TERBUANG_BELUM_DICATAT -> stringResource(R.string.sebab_terbuang_isi)
                    Sebab.PENJUALAN_TIDAK_TERCATAT -> stringResource(R.string.sebab_penjualan_isi)
                    Sebab.BELANJA_BELUM_DICATAT -> stringResource(R.string.sebab_belanja_isi)
                    Sebab.SALAH_HITUNG -> stringResource(R.string.sebab_hitung_isi)
                    Sebab.PORSI_KECIL -> stringResource(R.string.sebab_porsi_isi)
                },
            ) {
                // Data contoh tidak punya catatan untuk dibetulkan.
                if (r != null) when (sebab) {
                    Sebab.PENJUALAN_KOSONG -> Langkah(stringResource(R.string.jual_judul), aksi.penjualan)
                    Sebab.RESEP_CONTOH, Sebab.TAKARAN, Sebab.PORSI_KECIL -> {
                        if (menu != null && !LokalKepala.current) Langkah(stringResource(R.string.sebab_buka_resep, menu.nama)) { aksi.resep(menu.id) }
                        if (onUji != null && sebab != Sebab.RESEP_CONTOH) Langkah(stringResource(R.string.uji_mulai), onUji)
                    }
                    Sebab.TERBUANG_BELUM_DICATAT -> JenisCatatan.entries.filter { it.terbuang }.forEach { j ->
                        Langkah(stringResource(j.nama)) { onCatat(j) }
                    }
                    Sebab.BELANJA_BELUM_DICATAT -> Langkah(stringResource(R.string.kepala_catat)) { onCatat(JenisCatatan.BELANJA) }
                    Sebab.SALAH_HITUNG -> Langkah(stringResource(R.string.sebab_buka_hitung), aksi.hitung)
                    Sebab.BELANJA_DOBEL, Sebab.LONJAKAN, Sebab.PENJUALAN_TIDAK_TERCATAT -> Unit
                }
            }
        }
    }
}

private fun namaSebab(s: Sebab) = when (s) {
    Sebab.BELANJA_DOBEL -> R.string.sebab_dobel
    Sebab.PENJUALAN_KOSONG -> R.string.sebab_kosong
    Sebab.RESEP_CONTOH -> R.string.sebab_contoh
    Sebab.TAKARAN -> R.string.sebab_takaran
    Sebab.LONJAKAN -> R.string.sebab_lonjakan
    Sebab.TERBUANG_BELUM_DICATAT -> R.string.sebab_terbuang
    Sebab.PENJUALAN_TIDAK_TERCATAT -> R.string.sebab_penjualan
    Sebab.BELANJA_BELUM_DICATAT -> R.string.sebab_belanja
    Sebab.SALAH_HITUNG -> R.string.sebab_hitung
    Sebab.PORSI_KECIL -> R.string.sebab_porsi
}

@Composable
private fun KartuSebab(judul: String, mungkin: Boolean, isi: String, langkah: @Composable () -> Unit) {
    val w = Kloply.warna
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
        // Pilnya di kanan; huruf besar menurunkannya ke bawah judul.
        FlowRow(
            Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp), itemVerticalAlignment = Alignment.CenterVertically,
            maxItemsInEachRow = if (hurufBesar()) 1 else 2,
        ) {
            Text(judul, Modifier.weight(1f), style = HurufKloply.isi, color = w.teks)
            Text(
                stringResource(if (mungkin) R.string.sebab_mungkin else R.string.sebab_cek),
                Modifier.background(w.teks3.copy(alpha = 0.14f), CircleShape).padding(horizontal = 10.dp, vertical = 3.dp),
                style = HurufKloply.keterangan, color = w.teks2, maxLines = 1,
            )
        }
        Text(isi, Modifier.padding(top = 4.dp), style = HurufKloply.kecil, color = w.teks2)
    }
    KananBawah { langkah() }
}

@Composable
private fun Langkah(teks: String, onClick: () -> Unit) = TombolTeks(teks, onClick = onClick)

/** Alasannya, dan satu jalan untuk membetulkannya. */
@Composable
private fun BelumDibandingkan(b: BelumBisa, aksi: AksiRincian, onCatat: (JenisCatatan) -> Unit) {
    val w = Kloply.warna
    Column(Modifier.padding(top = 20.dp)) {
        Text(stringResource(R.string.lapor_belum_bisa), style = HurufKloply.namaHitung, color = w.teks)
        Text(alasanBelum(b), Modifier.padding(top = 4.dp), style = HurufKloply.kecil.copy(lineBreak = LineBreak.Heading), color = w.teks2)
        Box(Modifier.offset(x = (-12).dp)) {
            when (b.alasan) {
                Alasan.BELUM_DUA_KALI, Alasan.WADAH_BELUM -> Langkah(stringResource(R.string.sebab_buka_hitung), aksi.hitung)
                Alasan.BERTAMBAH -> Langkah(stringResource(R.string.kepala_catat)) { onCatat(JenisCatatan.BELANJA) }
                Alasan.TANPA_PENJUALAN -> Langkah(stringResource(R.string.jual_judul), aksi.penjualan)
                Alasan.TANPA_RESEP, Alasan.SATUAN_BEDA, Alasan.TANPA_HARGA -> if (!LokalKepala.current) Langkah(stringResource(R.string.lapor_buka_menu), aksi.menu)
            }
        }
    }
}

private class Jejak(val saat: Instant, val judul: String, val kanan: String, val catatan: Catatan?)

/** Asal angkanya, terbaru di atas. Belanja dan yang terbuang bisa dibetulkan atau dihapus dari sini. */
@Composable
private fun CatatanDipakai(r: RincianBahan, zona: ZoneId, namaCabang: (String) -> String?, onBuka: (Catatan) -> Unit) {
    val teks = LocalResources.current
    var semua by rememberSaveable { mutableStateOf(false) }
    val jejak = buildList {
        add(Jejak(r.akhir.saat, teks.getString(R.string.cara_akhir), jumlah(r.akhir.jumlah, r.akhir.kemasan), null))
        r.diWadah.forEach { add(Jejak(r.akhir.saat, teks.getString(R.string.cara_akhir_wadah, it.nama), r.tulis(it.akhir), null)) }
        val catatan = (r.belanja + r.retur).map { c ->
            Jejak(c.saat, "${teks.getString(c.jenis.nama)} ${jumlah(c.jumlah, c.satuan)}", c.nilaiRp?.let(::rupiah).orEmpty(), c)
        } + r.keluar.map { (c, n) ->
            // Menu yang terbuang ditulis bersama bahan yang ikut terpakai.
            val namanya = if (samaNama(c.nama, r.akhir.nama)) "" else " ${c.nama}"
            Jejak(c.saat, "${teks.getString(c.jenis.nama)}$namanya ${jumlah(c.jumlah, c.satuan)}", r.tulis(n), c)
        } + r.pindah.map { (p, n) ->
            // Cabang yang namanya belum sampai di HP ini ditulis "cabang lain".
            val arah = namaCabang(p.lawan)?.let { teks.getString(if (p.masuk) R.string.pindah_dari else R.string.pindah_ke, it) }
                ?: teks.getString(if (p.masuk) R.string.cara_pindah_masuk else R.string.cara_pindah_keluar)
            val namanya = if (samaNama(p.nama, r.akhir.nama)) "" else ", ${p.nama}"
            Jejak(p.saat, "$arah$namanya", (if (p.masuk) "+" else "−") + r.tulis(n), null)
        }
        addAll(catatan.sortedByDescending { it.saat })
        add(Jejak(r.awal.saat, teks.getString(R.string.cara_awal), jumlah(r.awal.jumlah, r.awal.kemasan), null))
        r.diWadah.forEach { add(Jejak(r.awal.saat, teks.getString(R.string.cara_awal_wadah, it.nama), r.tulis(it.awal), null)) }
    }
    val tampil = if (semua) jejak else jejak.take(BANYAK_JEJAK)
    JudulBagian(stringResource(R.string.rincian_jejak))
    Column(Modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) {
        tampil.forEachIndexed { i, j ->
            ButirWaktu(
                j.judul, waktu(j.saat.atZone(zona)), j.kanan, pertama = i == 0, terakhir = i == tampil.lastIndex,
                namaBuka = stringResource(R.string.catat_ubah), onBuka = j.catatan?.let { c -> { onBuka(c) } },
            )
        }
        if (jejak.size > tampil.size) {
            TombolTeks(stringResource(R.string.catat_lihat_lagi, jejak.size - tampil.size), Modifier.padding(horizontal = 8.dp)) { semua = true }
        }
    }
}

private const val BANYAK_JEJAK = 8
