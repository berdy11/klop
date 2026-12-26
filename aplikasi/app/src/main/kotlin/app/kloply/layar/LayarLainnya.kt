package app.kloply.layar

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kloply.BuildConfig
import app.kloply.HasilBuka
import app.kloply.JenisUsaha
import app.kloply.KeadaanCadangan
import app.kloply.ModeTampilan
import app.kloply.PilihanGetar
import app.kloply.R
import app.kloply.Setelan
import app.kloply.SetupAwal
import app.kloply.Usaha
import app.kloply.adaUang
import app.kloply.bukaEkspor
import app.kloply.gantiNegara
import app.kloply.mesin.bacaUang
import app.kloply.mesin.bahasa
import app.kloply.mesin.jam
import app.kloply.mesin.koma
import app.kloply.mesin.namaHari
import app.kloply.mesin.uang
import app.kloply.pakaiBahasa
import app.kloply.sebutNegara
import app.kloply.tema.BarisSakelar
import app.kloply.tema.Bunyi
import app.kloply.tema.HurufKloply
import app.kloply.tema.JudulBagian
import app.kloply.tema.Kloply
import app.kloply.tema.LembarUntuk
import app.kloply.tema.Panah
import app.kloply.tema.SudutKartu
import app.kloply.tema.TombolBahaya
import app.kloply.tema.TombolTeks
import app.kloply.tema.adaMotorGetar
import app.kloply.tema.bunyiTertahan
import app.kloply.tema.getarSentuhanHp
import app.kloply.tema.hematBaterai
import app.kloply.tema.kaca
import app.kloply.tema.sisi
import app.kloply.tema.skalaGerakHp
import app.kloply.tema.tanya
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class LembarLain { NAMA, JENIS, JAM, BATAS, PANGGILAN, CADANGAN, PILIH, EKSPOR, MASUKKAN, PERUBAHAN, TENTANG, EMAIL, KELUAR, HAPUS, BAHASA, BACA, NEGARA }

/**
 * Akun, usaha, tampilan, suara, dan data. Hanya berisi yang benar-benar berjalan (butir 86): langganan tampil bila dinyalakan
 * (KLOPLY_LANGGANAN); bantuan dan kebijakan privasi tampil setelah nomor dan halamannya ada.
 */
@Composable
fun LayarLainnya(
    usaha: Usaha, pesan: SnackbarHostState, ruang: PaddingValues, onMasuk: () -> Unit, bantuan: String = BuildConfig.BANTUAN_WA,
    kebijakan: Boolean = BuildConfig.KEBIJAKAN,
    onCabang: () -> Unit = {},
    onUndangan: (() -> Unit)? = null,
) {
    val w = Kloply.warna
    // Nama, jenis, jam, dan batas selisih berlaku untuk semua cabang, jadi hanya diatur pemilik. File ekspornya juga memuat menu.
    val kepala = usaha.kepalaCabang
    val tepi = Modifier.padding(horizontal = sisi())
    val setup = usaha.setup
    val setelan = usaha.setelan
    val cadangan = usaha.cadangan
    val akun = cadangan?.akun
    val zona = usaha.riwayat.zona
    val teks = LocalResources.current
    val konteks = LocalContext.current
    val layar = LocalActivity.current
    val lingkup = rememberCoroutineScope()
    val umpan = Kloply.umpan
    val versiAplikasi = versiAplikasi()
    var terbuka by rememberSaveable { mutableStateOf<LembarLain?>(null) }
    // Ketikan nama atau batas. Tetap ada setelah lembarnya tertutup, supaya bisa dibuka lagi (butir 86).
    var ketikan by rememberSaveable { mutableStateOf("") }

    var gantiEmail by rememberSaveable(stateSaver = IsianGantiEmail.Penyimpan) { mutableStateOf<IsianGantiEmail?>(null) }

    // Null selama filenya dibaca.
    var dibaca by remember { mutableStateOf<HasilBuka?>(null) }
    val pilihEkspor = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { alamat ->
        if (alamat != null) {
            dibaca = null
            terbuka = LembarLain.MASUKKAN
            lingkup.launch {
                dibaca = withContext(Dispatchers.IO) {
                    try {
                        konteks.contentResolver.openInputStream(alamat)?.let(::bukaEkspor)
                    } catch (_: IOException) {
                        null
                    } catch (_: SecurityException) {
                        null
                    } ?: HasilBuka.Gagal(R.string.masukkan_gagal)
                }
            }
        }
    }

    fun kabari(isi: String, tombol: Int = R.string.umum_urungkan, aksi: () -> Unit) {
        lingkup.launch { if (pesan.tanya(isi, teks.getString(tombol))) aksi() }
    }

    fun buka(l: LembarLain, awal: String = "") {
        pesan.currentSnackbarData?.dismiss()
        ketikan = awal
        terbuka = l
    }

    fun tutupIsian(l: LembarLain, awal: String) {
        terbuka = null
        val sama = if (l == LembarLain.BATAS) bacaUang(ketikan) == bacaUang(awal) else ketikan.trim() == awal
        if (!sama) kabari(teks.getString(R.string.catat_belum_disimpan), R.string.catat_buka_lagi) { terbuka = l }
    }

    /** Ketukan kedua saat lembarnya sedang menutup diabaikan (butir 86). */
    fun simpan(l: LembarLain, aksi: () -> Unit) {
        if (terbuka != l) return
        terbuka = null
        aksi()
    }

    fun tersimpan(isi: String, urungkan: () -> Unit) {
        umpan(Bunyi.SIMPAN)
        kabari(isi, aksi = urungkan)
    }

    LazyColumn(contentPadding = ruang) {
        item {
            Column(tepi) {
                Text(stringResource(R.string.tab_lainnya), Modifier.semantics { heading() }, style = HurufKloply.layar, color = w.teks)
                Text(stringResource(R.string.lain_ket), Modifier.padding(top = 2.dp), style = HurufKloply.keterangan, color = w.teks3)
            }
        }
        item {
            Wadah(tepi.padding(top = 20.dp)) {
                if (kepala) {
                    BarisBuka(stringResource(R.string.kepala_cabangmu), stringResource(R.string.undang_sebut_cabang, setup.nama, usaha.namaCabang(usaha.cabang)), null)
                } else BarisBuka(stringResource(R.string.setup_nama), setup.nama.ifEmpty { stringResource(R.string.lain_belum) }) { buka(LembarLain.NAMA, setup.nama) }
                if (akun != null) {
                    BarisBuka(
                        stringResource(R.string.akun_judul), akun.email.takeIf { akun.masuk } ?: stringResource(R.string.akun_belum),
                        if (akun.masuk) ({ gantiEmail = gantiEmail ?: IsianGantiEmail(); buka(LembarLain.EMAIL) }) else onMasuk,
                    )
                }
                LokalPaket.current?.takeUnless { kepala }?.let { p ->
                    BarisBuka(stringResource(R.string.paket_langganan), sebutLangganan(p)) { pesan.currentSnackbarData?.dismiss(); p.lembar = LembarPaket.LANGGANAN }
                }
                if (!kepala) BarisBuka(stringResource(R.string.cabang_judul), sebutCabang(usaha)) {
                    pesan.currentSnackbarData?.dismiss()
                    onCabang()
                }
                if (onUndangan != null && !kepala) BarisBuka(stringResource(R.string.kenal_undangan), stringResource(R.string.undang_buka_isi), onUndangan)
                if (!kepala) BarisBuka(stringResource(R.string.lain_jenis), sebutJenis(setup) ?: stringResource(R.string.lain_belum)) { buka(LembarLain.JENIS) }
                BarisBuka(stringResource(R.string.negara_judul), sebutNegara(setup.negara), if (kepala) null else ({ buka(LembarLain.NEGARA) }))
                if (!kepala) BarisBuka(stringResource(R.string.lain_jam), sebutJam(usaha)) { buka(LembarLain.JAM) }
                BarisPengingat(setelan)
                if (usaha.link != null) BarisKabari(setelan)
                if (!kepala) BarisBuka(
                    stringResource(R.string.lain_batas),
                    stringResource(if (setelan.batasRp == Setelan.BATAS_AWAL) R.string.lain_batas_awal else R.string.lain_batas_isi, uang(setelan.batasRp)),
                ) { buka(LembarLain.BATAS, uang(setelan.batasRp)) }
                val nama = usaha.riwayat.nama
                if (nama.isNotEmpty()) BarisBuka(stringResource(R.string.panggilan_judul), nama.joinToString(koma)) { buka(LembarLain.PANGGILAN) }
            }
        }
        item { JudulBagian(stringResource(R.string.lain_tampilan), tepi) }
        item {
            Wadah(tepi) {
                val gelap = setelan.mode == ModeTampilan.GELAP
                BarisSakelar(
                    stringResource(R.string.lain_mode), stringResource(if (gelap) R.string.lain_mode_gelap else R.string.lain_mode_terang),
                    gelap, { setelan.mode = if (it) ModeTampilan.GELAP else ModeTampilan.TERANG },
                )
                val konteks = LocalContext.current
                // Dibaca lagi setiap kali layarnya kembali di depan, misalnya setelah tombol senyap ditekan.
                val didepan = LocalWindowInfo.current.isWindowFocused
                val bunyiDiam = remember(didepan) { bunyiTertahan(konteks) }
                val getarHp = remember(didepan) { getarSentuhanHp(konteks) }
                val hemat = remember(didepan) { hematBaterai(konteks) }
                BarisSakelar(
                    stringResource(R.string.lain_suara),
                    stringResource(if (setelan.suara) bunyiDiam ?: R.string.lain_suara_aktif else R.string.lain_suara_mati),
                    setelan.suara, { setelan.suara = it },
                )
                if (remember { adaMotorGetar(konteks) }) {
                    val nyala = setelan.getar == PilihanGetar.NYALA || setelan.getar == PilihanGetar.IKUT_HP && getarHp
                    BarisSakelar(
                        stringResource(R.string.lain_getar),
                        stringResource(
                            when {
                                setelan.getar == PilihanGetar.MATI -> R.string.lain_getar_mati
                                !nyala -> R.string.lain_getar_hp
                                hemat -> R.string.lain_getar_hemat
                                else -> R.string.lain_getar_aktif
                            },
                        ),
                        nyala, { setelan.getar = if (it) PilihanGetar.NYALA else PilihanGetar.MATI },
                    )
                }
                val dariHp = skalaGerakHp(LocalContext.current) == 0f
                BarisSakelar(
                    stringResource(R.string.lain_gerak),
                    stringResource(
                        when {
                            dariHp -> R.string.lain_gerak_hp
                            setelan.kurangiGerak -> R.string.lain_gerak_aktif
                            else -> R.string.lain_gerak_mati
                        },
                    ),
                    setelan.kurangiGerak || dariHp, { setelan.kurangiGerak = it }, bisaDiubah = !dariHp,
                )
                BarisSakelar(
                    stringResource(R.string.lain_kaca), stringResource(if (setelan.kaca) R.string.lain_kaca_aktif else R.string.lain_kaca_mati),
                    setelan.kaca, { setelan.kaca = it },
                )
                BarisBuka(stringResource(R.string.lain_bahasa), bahasa.nama) { buka(LembarLain.BAHASA) }
            }
        }
        item { JudulBagian(stringResource(R.string.lain_data), tepi) }
        item {
            Wadah(tepi) {
                if (cadangan != null) {
                    BarisBuka(stringResource(R.string.cadang_judul), sebutCadangan(cadangan, zona)) {
                        buka(if (cadangan.keadaan == KeadaanCadangan.MEMILIH) LembarLain.PILIH else LembarLain.CADANGAN)
                    }
                }
                if (!kepala) BarisBuka(stringResource(R.string.lain_ekspor), stringResource(R.string.lain_ekspor_isi)) { buka(LembarLain.EKSPOR) }
                if (usaha.isiHp != null && !kepala) {
                    BarisBuka(stringResource(R.string.lain_masukkan), stringResource(R.string.lain_masukkan_isi)) { pilihEkspor.launch(arrayOf("*/*")) }
                }
                if (akun?.masuk == true) {
                    BarisSakelar(
                        stringResource(R.string.lain_baca), stringResource(if (setelan.bacaInternet) R.string.lain_baca_aktif else R.string.lain_baca_mati),
                        setelan.bacaInternet, { if (it) buka(LembarLain.BACA) else setelan.bacaInternet = false },
                    )
                }
                if (usaha.tambahan.perubahan.isNotEmpty()) {
                    BarisBuka(stringResource(R.string.ubah_judul), stringResource(R.string.ubah_ket)) { buka(LembarLain.PERUBAHAN) }
                }
            }
        }
        if (akun?.masuk != true) {
            item { Column(tepi.padding(top = 12.dp)) { CatatanInfo(stringResource(R.string.lain_data_ket), null) {} } }
        }
        item { JudulBagian(stringResource(R.string.lain_tentang), tepi) }
        item {
            Wadah(tepi) {
                if (bantuan.isNotEmpty()) {
                    BarisBuka(stringResource(R.string.lain_masalah), stringResource(R.string.lain_masalah_isi)) {
                        val isi = teks.getString(R.string.masalah_teks, versiAplikasi, "${Build.MANUFACTURER} ${Build.MODEL}", Build.VERSION.RELEASE)
                        if (!konteks.bukaAlamat("https://wa.me/$bantuan?text=${Uri.encode(isi)}")) {
                            lingkup.launch { pesan.showSnackbar(teks.getString(R.string.masalah_gagal)) }
                        }
                    }
                }
                if (kebijakan) {
                    fun halaman(alamat: String) {
                        if (!konteks.bukaAlamat(alamat)) lingkup.launch { pesan.showSnackbar(teks.getString(R.string.alamat_gagal)) }
                    }
                    BarisBuka(stringResource(R.string.privasi_judul), stringResource(R.string.privasi_isi)) { halaman(ALAMAT_PRIVASI) }
                    BarisBuka(stringResource(R.string.syarat_judul), stringResource(R.string.syarat_isi)) { halaman(ALAMAT_SYARAT) }
                }
                BarisBuka(stringResource(R.string.tentang_judul), stringResource(R.string.tentang_versi, versiAplikasi)) { buka(LembarLain.TENTANG) }
            }
        }
        if (akun?.masuk == true) {
            item {
                Column(tepi.padding(top = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    TombolBahaya(stringResource(R.string.keluar_tombol), Modifier.fillMaxWidth()) { buka(LembarLain.KELUAR) }
                    TombolTeks(stringResource(R.string.hapus_akun), Modifier.padding(top = 8.dp)) { buka(LembarLain.HAPUS) }
                }
            }
        }
    }

    LembarUntuk(terbuka) { l -> when (l) {
        LembarLain.NAMA -> LembarNamaUsaha(ketikan, { ketikan = it }, { tutupIsian(LembarLain.NAMA, setup.nama) }) {
            simpan(LembarLain.NAMA) {
                val lama = setup.nama
                val baru = ketikan.trim()
                if (baru != lama) {
                    setup.nama = baru
                    tersimpan(teks.getString(R.string.lain_nama_jadi, setup.nama)) { setup.nama = lama }
                }
            }
        }
        LembarLain.JENIS -> LembarJenis(setup, usaha.daftar.menuContoh.isNotEmpty(), { terbuka = null }) { jenis, tulisan ->
            simpan(LembarLain.JENIS) {
                if (jenis != setup.jenis || jenis == JenisUsaha.LAIN && tulisan.trim() != setup.jenisLain) {
                    val kembalikan = setup.gantiJenis(jenis, tulisan, usaha.daftar)
                    tersimpan(teks.getString(R.string.lain_jenis_jadi, setup.jenisLain.ifEmpty { teks.getString(jenis.nama) }), kembalikan)
                }
            }
        }
        LembarLain.NEGARA -> LembarNegara(setup.negara, remember { usaha.untukCadangan().adaUang }, { terbuka = null }) { baru ->
            simpan(LembarLain.NEGARA) {
                val lama = setup.negara
                val batas = setelan.batasRp
                if (baru != lama && usaha.gantiNegara(baru)) {
                    tersimpan(teks.getString(R.string.negara_jadi, sebutNegara(baru, teks.configuration.locales[0]))) {
                        if (usaha.gantiNegara(lama)) setelan.batasRp = batas
                    }
                }
            }
        }
        LembarLain.JAM -> LembarJam(setup.jam ?: AWAL_RODA, { terbuka = null }) { baru ->
            simpan(LembarLain.JAM) {
                val lama = setup.jam
                if (baru != lama) {
                    setup.jam = baru
                    tersimpan(teks.getString(R.string.lain_jam_jadi, jam(baru, zona))) { setup.jam = lama }
                }
            }
        }
        LembarLain.BATAS -> LembarBatas(ketikan, { ketikan = it }, { tutupIsian(LembarLain.BATAS, uang(setelan.batasRp)) }) {
            simpan(LembarLain.BATAS) {
                val lama = setelan.batasRp
                val baru = bacaUang(ketikan)
                if (baru != null && baru != lama) {
                    setelan.batasRp = baru
                    tersimpan(teks.getString(R.string.lain_batas_jadi, uang(baru))) { setelan.batasRp = lama }
                }
            }
        }
        LembarLain.PANGGILAN -> LembarPanggilan(remember { usaha.riwayat.nama }, { terbuka = null }) { nama ->
            simpan(LembarLain.PANGGILAN) {
                val lama = usaha.riwayat.hapusNama(nama)
                umpan(Bunyi.HAPUS)
                kabari(teks.getString(R.string.panggilan_dihapus, nama)) { lama.forEach(usaha.riwayat::taruh) }
            }
        }
        LembarLain.CADANGAN -> if (cadangan != null) {
            LembarCadangan(cadangan, usaha::untukCadangan, zona, { terbuka = null }) { simpan(LembarLain.CADANGAN, onMasuk) }
        }
        LembarLain.PILIH -> if (cadangan?.keadaan == KeadaanCadangan.MEMILIH) {
            LembarPilih(cadangan, usaha::untukCadangan, zona, { terbuka = null }) { terbuka = null }
        }
        LembarLain.EMAIL -> gantiEmail?.let { i ->
            if (cadangan != null) LembarGantiEmail(
                cadangan, i,
                onTutup = {
                    terbuka = null
                    if (i.email.isBlank()) gantiEmail = null
                    else kabari(teks.getString(R.string.ganti_email_belum), R.string.catat_buka_lagi) { terbuka = LembarLain.EMAIL }
                },
            ) { baru ->
                terbuka = null
                umpan(Bunyi.SETUJUI)
                lingkup.launch { pesan.showSnackbar(teks.getString(R.string.ganti_email_jadi, baru)) }
            }
        }
        LembarLain.KELUAR -> if (cadangan != null) {
            LembarKeluar(cadangan, { terbuka = null }) {
                simpan(LembarLain.KELUAR) {
                    // Keluar langsung berlaku di HP ini; servernya diberi tahu di belakang.
                    lingkup.launch { cadangan.keluar() }
                    lingkup.launch { pesan.showSnackbar(teks.getString(R.string.keluar_jadi)) }
                }
            }
        }
        LembarLain.HAPUS -> if (cadangan != null) {
            LembarHapusAkun(cadangan, { terbuka = null }) {
                simpan(LembarLain.HAPUS) { lingkup.launch { pesan.showSnackbar(teks.getString(R.string.hapus_akun_jadi)) } }
            }
        }
        LembarLain.EKSPOR -> LembarEkspor(usaha, { terbuka = null }) { isi ->
            terbuka = null
            lingkup.launch { pesan.showSnackbar(isi) }
        }
        LembarLain.MASUKKAN -> LembarMasukkan(usaha, dibaca, { terbuka = null }) { pilihEkspor.launch(arrayOf("*/*")) }
        LembarLain.PERUBAHAN -> LembarPerubahan(usaha.tambahan.perubahan, zona) { terbuka = null }
        LembarLain.TENTANG -> LembarTentang { terbuka = null }
        LembarLain.BACA -> LembarBacaInternet(emptyList(), R.string.bantu_setuju, false, { terbuka = null }) { setelan.bacaInternet = true; terbuka = null }
        LembarLain.BAHASA -> LembarBahasa({ terbuka = null }) { baru -> simpan(LembarLain.BAHASA) { layar?.pakaiBahasa(baru, setelan) } }
    } }
}

@Composable
private fun sebutCabang(u: Usaha): String {
    val buka = u.cabangBuka.size
    val tutup = u.semuaCabang.size - buka
    return if (tutup > 0) stringResource(R.string.cabang_banyak_tutup, buka, tutup) else stringResource(R.string.cabang_banyak, maxOf(buka, 1))
}

@Composable
private fun sebutJenis(s: SetupAwal): String? = s.jenis?.let { if (it == JenisUsaha.LAIN && s.jenisLain.isNotBlank()) s.jenisLain else stringResource(it.nama) }

/** Harinya baru diketahui setelah hitungan pertama. */
@Composable
private fun sebutJam(u: Usaha): String {
    val pilihan = u.setup.jam ?: return stringResource(R.string.lain_jam_belum)
    val pukul = jam(pilihan, u.riwayat.zona)
    return u.riwayat.berikut?.let { stringResource(R.string.lain_jam_hari, namaHari(it.toLocalDate()), pukul) } ?: pukul
}

@Composable
internal fun Wadah(modifier: Modifier, isi: @Composable () -> Unit) =
    Column(modifier.fillMaxWidth().kaca(SudutKartu).clip(SudutKartu).padding(vertical = 8.dp)) { isi() }

internal const val ALAMAT_PRIVASI = BuildConfig.HITUNG_ALAMAT + "/privacy"
private const val ALAMAT_SYARAT = BuildConfig.HITUNG_ALAMAT + "/terms"

/** False bila tidak ada aplikasi yang bisa membukanya. */
internal fun Context.bukaAlamat(alamat: String): Boolean = try {
    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(alamat)))
    true
} catch (_: ActivityNotFoundException) {
    false
}

@Composable
internal fun BarisBuka(nama: String, isi: String, /** Null bila barisnya hanya untuk dibaca. */ onClick: (() -> Unit)?) {
    val w = Kloply.warna
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier.semantics(mergeDescendants = true) {})
            .heightIn(min = 60.dp)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(nama, style = HurufKloply.label, color = w.teks)
            Text(isi, Modifier.padding(top = 2.dp), style = HurufKloply.kecil, color = w.teks3)
        }
        if (onClick != null) Panah()
    }
}
