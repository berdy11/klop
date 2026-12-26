# Kloply: mekanisme

Status: **v0.2 (19 Des 2026), sudah divalidasi dengan sumber.**

Arti label di dokumen ini:
- **[S]** = sesuai sumber, rujukannya di `ilmu/`.
- **[D]** = keputusan desain Kloply. Tidak ada standar di sumber, jadi aturan ini milik Kloply dan tidak boleh disebut "standar industri" kepada pengguna.

Singkatan sumber, sama seperti di `ilmu/01_food_cost_control.md` dan `ilmu/02_menu_engineering.md`:
- [EG] Egan (Penn State, CC BY)
- [BK] BCcampus 2015 (CC BY)
- [JWU] Stuchel 2024
- [USDA] Food Buying Guide

Daftar file ada di `referensi/INDEX.md`.

## 0. Perubahan dari v0.1

| # | v0.1 | v0.2 | Dasar |
|---|---|---|---|
| 1 | Takaran resep langsung dibandingkan dengan stok | Takaran dikonversi ke satuan beli: **takaran beli = takaran bersih ÷ yield** | [S] AP/EP, yield |
| 2 | Terbuang yang tercatat tidak dihitung hilang | Basi dan tumpah **tetap uang hilang**, tetapi diberi label "sudah jelas sebabnya". Yang dikeluarkan dari biaya hanya makan karyawan dan promo/tester, dinilai dengan harga bahan | [S] net food cost [EG] |
| 3 | Tabel susut wajar per kategori (3–10%) | **Dihapus.** Toleransi diambil dari kalibrasi usaha itu sendiri, ditambah batas Rp. Angka 10% hanya dipakai sebagai batas awal, berlabel "bukan standar" | [S] "10% rule of thumb… no established guideline" [EG] |
| 4 | Metode penilaian Rp belum ditentukan | Rata-rata tertimbang per periode, dipakai secara konsisten | [S] valuation |
| 5 | Ayam: hasil bersih bawaan 70–75% | Dihapus. Ayam dihitung **per potong** (1 ekor = N potong, diisi pengguna) | [S] USDA tidak mendukung angka itu |
| 6 | Uji takar 3 gelas | Cepat: 3 sampel. Lengkap: 6 sampel | [S] USDA minimal 6 sampel |
| 7 | Tidak ada keterangan cakupan | Laporan selalu menyebut cakupannya: "bahan yang dihitung = X% biaya bahan" | [S] hitung semua barang minimal bulanan |
| 8 | — | Ditambah transfer antar-outlet, retur ke pemasok, dan aturan cut-off | [S] [EG] hlm. 255–256; [BK] hlm. 39 |
| 9 | Selisih negatif hanya dianggap salah catat | Ditambah: porsi lebih kecil dari resep dan stok akhir terhitung lebih. Uji takar berkala tetap dijalankan walau status hijau | [S] [EG] hlm. 47 |
| 10 | Rapor Menu: "rata-rata atau 70%" | Ambang 70% dan rata-rata CM tertimbang adalah satu paket, dihitung **per kelompok menu** | [S] Kasavana & Smith via literatur |
| 11 | Syarat Rapor 14 hari + 70% omzet | Syarat 70% dihapus. Diganti: semua item aktif dalam kelompok punya modal per porsi. Syarat 14 hari menjadi aturan Kloply | [D] |
| 12 | Saran "naik Rp2.000" | Ditampilkan sebagai **simulasi**, bukan perintah | [S] tidak ada model respons harga |
| 13 | "Belanja tercatat dua kali" ditulis sebagai sebab selisih negatif (§8) | Dipindah ke selisih positif; yang membuat negatif adalah belanja yang belum dicatat. Dibetulkan 25 Des 2026, [D] (perlu disetujui pemilik) | Rumus §2 |

## 1. Prinsip pemandu

Satu angka yang mudah dipahami: **"Bahan hilang minggu ini: Rp…"**. Angka ini dipecah dua:
- **Sudah jelas sebabnya:** terbuang yang tercatat (basi, tumpah, gagal).
- **Belum jelas:** selisih yang tidak terjelaskan.

## 2. Rumus inti

Satuan: per bahan, per periode, dari hitung stok ke hitung stok berikutnya.

| Besaran | Rumus | Label |
|---|---|---|
| Takaran beli per porsi | takaran bersih resep ÷ yield bahan (yield = 100% untuk bahan tanpa sisa potongan, misalnya susu UHT) | [S] |
| Seharusnya terpakai | Σ (porsi terjual × takaran beli) + modifier | [S] (standard/theoretical usage) |
| Sebenarnya terpakai | Stok awal + Belanja + Transfer masuk − Transfer keluar − Retur ke pemasok − Stok akhir | [S] (cost of goods consumed) |
| Dikeluarkan dari biaya | Makan karyawan + Promo/tester, dinilai dengan harga bahan | [S] |
| Terbuang tercatat | Σ catatan basi/tumpah/gagal. **Tetap dihitung sebagai uang hilang** | [S] |
| Selisih tak terjelaskan | Sebenarnya − Seharusnya − Dikeluarkan − Terbuang tercatat | [S] (variance) |
| Bahan hilang (angka utama) | Terbuang tercatat + Selisih tak terjelaskan (jika positif) | [S]/[D] |
| Rp | Jumlah × harga **rata-rata tertimbang** (stok awal + belanja periode itu) | [S] |
| % | Selisih ÷ seharusnya. Setara dengan rasio actual ÷ standard | [S] |

**Aturan cut-off [S]:** hitung stok dilakukan pada titik yang sama dengan batas data penjualan, misalnya setelah tutup toko. Penjualan yang diimpor harus berhenti di titik itu juga. Aplikasi mencatat jam hitung dan memotong data penjualan di jam tersebut.

**Cakupan [S]:** setiap laporan menyebut "Bahan yang dihitung = X% biaya bahan". Aplikasi menyarankan hitung semua bahan minimal sebulan sekali.

## 3. Toleransi dan warna status [D]

- **Tidak ada standar industri** untuk toleransi selisih. Sumber hanya menyebut "10% rule of thumb" lalu langsung menambahkan bahwa tidak ada pedoman baku ([EG] hlm. 264).
- **Masa kalibrasi:** 4 periode pertama. Selama masa ini tidak ada warna merah, dan aplikasi mencari angka **normal usaha itu sendiri** per bahan (median selisih %).
- **Batas awal sebelum kalibrasi:** 10%, dengan label "batas awal, bukan standar".
- **Status setelah kalibrasi:**
  - Merah jika selisih jauh di atas normal usaha itu sendiri **dan** nilainya di atas batas Rp minimal, misalnya ≥ Rp25.000/periode. Batas Rp bisa diubah pengguna, supaya bahan murah tidak memicu alarm.
  - Kuning jika di atas normal tetapi belum memenuhi kedua syarat merah.
  - Hijau jika lainnya.

  Aturan warna ini adalah [D] dan harus disebut begitu di layar bantuan.
- **Peringatan lonjakan terbuang tercatat:** muncul jika terbuang tercatat periode ini jauh di atas rata-rata periode sebelumnya. Tujuannya agar pencatatan "basi" tidak dipakai untuk menutupi selisih.

## 4. Yield dan satuan

- **Yield [S]:** "Dari 1 kg yang dibeli, yang terpakai berapa gram?" Tidak ada angka bawaan yang dikarang.
  - **Ayam dan bahan sejenis:** dihitung per potong. Pengguna mengisi 1 ekor = N potong. Stok, resep, dan penjualan memakai satuan potong.
  - **Bahan lain yang punya sisa potongan:** pengguna menimbang sekali (yield test sederhana).
  - **Angka USDA hanya ditampilkan sebagai pembanding** di layar bantuan, dengan label sumber. Contoh: bawang bombai ±88%. USDA tidak punya angka untuk bawang merah, bawang putih, atau satuan sendok/centong lokal, jadi bahan-bahan itu wajib ditimbang sendiri.
- **Satuan beli ke satuan pakai:** karton, liter, kg, ikat → gram, ml, butir. Satuan dapur (sendok, gelas, centong) diisi gram-nya oleh pengguna dengan menimbang sekali. Aplikasi menyediakan tombol "timbang sekali", bukan angka tebakan.
- **Kemasan terbuka:** ¼ · ½ · ¾. Contoh: "3 pak + ½". [D]
- **Bahan setengah jadi** memakai resep produksi, dengan yield batch dari menimbang sekali. Yang dihitung adalah wadahnya, lalu selisih ditelusuri ke bahan mentah. [S] konsep (`ilmu/01_food_cost_control.md`: [EG] hlm. 190–191; [BK] hlm. 41, 54), [D] tampilan. Dibangun 25 Des 2026:
  - **Isi wadah dalam bahan mentah** = stok wadah ÷ hasil sekali masak × takaran bahan mentah untuk sekali masak. Dihitung di stok awal dan stok akhir, lalu ditambahkan ke stok bahan mentahnya. Bahan setengah jadi yang memakai bahan setengah jadi lain diurai sampai bahan mentah.
  - **Seharusnya terpakai:** takaran di resep menu diurai ke bahan mentah dengan cara yang sama. Terbuang dan dipakai sendiri juga.
  - **Bahan setengah jadinya sendiri tidak punya baris selisih,** supaya kerugian yang sama tidak terhitung dua kali. [D]
  - **Wadah yang baru dihitung di salah satu dari dua hitungan** membuat bahan mentahnya masuk "belum bisa dibandingkan", bukan dianggap nol. [D]
  - **Harganya** dihitung dari bahan mentahnya, jadi tidak diisi pengguna. [S] konsep, sumber yang sama
- **Es batu dan bahan murah curah:** tidak dihitung, masuk biaya lain-lain. [D]

## 5. Data penjualan masuk [D]

- **Impor ekspor kasir** (CSV/XLSX) dari Moka, Majoo, ESB, Pawoon, Qasir, serta format umum.
  - Kolom ditebak dari isinya.
  - Jika ragu, aplikasi menampilkan pratinjau 3 baris dan bertanya satu kali, lalu pemetaan disimpan per kasir.
  - Impor yang gagal selalu terlihat.
  - Ada validasi untuk total yang menyimpang.
  - Ada deduplikasi.
  - Data dipotong sesuai jam cut-off.
- **Nama menu:** pencocokan fuzzy, konfirmasi sekali, lalu masuk antrean "Perlu dicocokkan". Ada opsi "abaikan" untuk barang titipan.
- **Varian, modifier, dan paket:**
  - Varian dihitung sebagai pengali resep induk.
  - Modifier dihitung sebagai resep mini (+/−).
  - Paket dipecah menjadi isinya.
  - Bila data modifier tidak diekspor, hasilnya diberi label "keyakinan rendah".
  - Di aplikasi (27 Des 2026): tambahan yang tertulis di laporan kasir (Moka `Modifier Applied`, Pawoon `Nama Opsi Tambahan`, Majoo `EKSTRA`) disebut saat laporannya diperiksa dan di atas laporan selisih. Setelah dibuat sebagai menu dengan nama yang sama, tambahannya ikut dihitung menurut resepnya. Pilihan yang tidak menambah bahan ("Less sugar", "50%", "Iced") dilewati [D].
- **Void dan refund:**
  - Dipisah dari penjualan.
  - Pengguna memilih per kasir apakah void berarti "sudah dibuat" (bahan terpakai) atau "belum dibuat". Bawaannya: belum dibuat.
  - Jumlah void tetap ditampilkan sebagai petunjuk.
- **Tanpa kasir:** rekap tutup toko berupa grid menu −/+.
- **Cadangan:** foto layar ringkasan kasir dibaca OCR lalu dikonfirmasi pengguna. Nota tulisan tangan tidak diandalkan.

## 6. Belanja, transfer, retur, terbuang

- **Belanja cepat:** pilih bahan → jumlah kemasan → total Rp. Bisa disimpan sebagai belanja rutin. Foto nota hanya disimpan sebagai bukti.
- **Peringatan harga:** muncul jika harga bahan naik melebihi ambang yang bisa diatur, bawaannya 10%. [D]
- **Retur ke pemasok** (semua paket) dan **transfer antar-outlet** (paket Usaha). [S] Retur dicatat di tab Catat, dinilai dengan harga terakhir, dan mengurangi yang terpakai; bukan bahan hilang.
- **Pindah bahan antar cabang:**
  - Terpakai = stok awal + belanja + pindah masuk − pindah keluar − retur − stok akhir. [S] §2
  - Pindah keluar dihitung sejak dikirim, pindah masuk sejak ditandai sampai, dengan jumlah yang benar-benar diterima. [D]
  - Nilainya jumlah × harga di cabang asal, dan ikut rata-rata harga cabang tujuan seperti belanja. Bahan buatan sendiri dinilai per bahan mentahnya, juga dengan harga cabang asal. [D]
  - Kekurangan di jalan = dikirim − diterima. Ditulis terpisah, tidak masuk selisih cabang mana pun. [D]
  - Pembanding antar cabang: bahan hilang ÷ modal bahan yang seharusnya terpakai. [D]
- **Catatan satu ketuk:**
  - *Basi / tumpah / gagal* → terbuang tercatat. Tetap dihitung hilang, tetapi sudah jelas sebabnya. [S]
  - *Makan karyawan / promo / tester* → dikeluarkan dari biaya. [S]

## 7. Hitung stok

- **Daftar otomatis memakai analisis ABC [S]:** bahan kelas A, yaitu yang menyumbang biaya terbesar (biasanya 10–15 bahan), dihitung mingguan atau harian. Daftar dievaluasi ulang setiap bulan.
- **Hitung lengkap minimal sebulan sekali** untuk semua bahan. [S]
- **Frekuensi bawaan:** bahan A dihitung mingguan. Jika bahan berstatus merah dua periode berturut-turut, aplikasi menyarankan hitung harian dengan mode singkat (3–5 bahan). [S] untuk A sering, [D] untuk pemicunya
- **Hari dan jam hitung selalu sama** setiap periode, sesuai cut-off. [S]
- **Urutan hitung mengikuti lokasi**, misalnya kulkas bar → rak kering → freezer. [D]
- **Hitung buta [D]:** penghitung tidak melihat angka "seharusnya". Hasil terkunci setelah dikirim, lengkap dengan nama panggilan dan jam.
- **Link hitung tanpa akun [D]:** berlaku 12 jam dan dibagikan lewat WA. Hasilnya masuk ke pemilik dengan status "Menunggu disetujui". Bisa diisi offline.
- **Cek silang [D]:** sesekali pemilik menghitung ulang 1 bahan acak.
- **Target waktu:** kurang dari 7 menit untuk 15 bahan. [D]

## 8. Kemungkinan penyebab

Disusun dengan aturan sederhana, maksimal 3 penyebab per bahan, dengan bahasa awam.

| Pola | Penjelasan | Dasar |
|---|---|---|
| Selisih positif stabil beberapa periode | Takaran resep mungkin tidak sesuai kebiasaan dapur. Jalankan **Uji takar** (3 sampel cepat / 6 sampel lengkap) | [S] standard portion, [D] aturannya |
| Lonjakan di satu periode | Cek hari itu: ada acara, menu baru, atau bahan rusak? | [D] |
| Void tinggi | Minuman yang di-void mungkin sudah telanjur dibuat | [D] |
| Bahan mudah rusak tanpa catatan terbuang | Mungkin ada yang basi tapi tidak dicatat | [S] waste log |
| Selisih positif, dan ada dua belanja dengan jumlah dan total yang sama dalam 24 jam | Belanjanya mungkin tercatat dua kali. Belanja dobel menambah "sebenarnya terpakai" (§2), jadi selisihnya naik, bukan turun | Arahnya mengikuti rumus §2; batas 24 jam [D] |
| Selisih negatif | Ada belanja yang belum dicatat, stok awal atau akhir salah hitung, **atau porsi lebih kecil dari resep** | Porsi [S] [EG] hlm. 47; belanja mengikuti rumus §2 |
| Selisih positif yang tersisa | "Bahan keluar tanpa tercatat penjualannya." Kata *pencurian* tidak pernah dipakai | [D] |

**Batas kemampuan yang harus diakui di layar bantuan [S]:** jika takaran dikurangi diam-diam sambil ada penjualan yang tidak dicatat, keduanya bisa saling menutupi sehingga selisih tampak nol ([EG] hlm. 47). Karena itu Uji takar berkala tetap disarankan walaupun status hijau.

Label keyakinan: **Pasti / Mungkin / Cek dulu**. [D]

## 9. Keadilan dan bukti [D]

- Hasil ditampilkan per bahan, bukan per orang.
- Setiap angka punya jejak: siapa, kapan, dari mana. Revisi tercatat, termasuk revisi oleh pemilik.
- Ada catatan tim dan foto.
- Ada versi laporan untuk Tim yang tidak menampilkan omzet dan laba.
- Kalimat tetap di layar: *"Selisih adalah petunjuk untuk diperiksa, bukan bukti untuk memotong gaji."*
- UU PDP: hanya nama panggilan yang disimpan, dan datanya bisa dihapus.

## 10. Rapor Menu (menu engineering)

Rinciannya di `ilmu/02_menu_engineering.md`.

- **Dianalisis per kelompok menu** [S], misalnya minuman kopi, non-kopi, makanan berat, dan camilan. Pengelompokan sangat mempengaruhi hasil: di studi Horton, 61,5% item berganti kategori hanya karena kelompoknya diubah. Karena itu kelompok bawaan disusun dari jenis menu, dan pengguna diberi peringatan sebelum mengubahnya.
- **Rumus [S], dihitung per kelompok:**
  - Menu mix % = terjual item ÷ total terjual kelompok.
  - Ambang popularitas = (1/n) × 70%, dengan n = jumlah item aktif di kelompok. **Yang dibandingkan dengan ambang adalah persentase, bukan jumlah porsi** (kesalahan Kotschevar 1987).
  - CM (untung per porsi) = **harga jual bersih** − modal resep.
    - Harga jual bersih = tanpa pajak, dan dikurangi komisi aplikasi ojol untuk pesanan ojol.
    - Modal resep sudah termasuk kemasan.
    - Yang dipakai adalah modal **resep**, bukan modal aktual, supaya Rapor tidak ikut naik-turun karena kebocoran.
  - Acuan CM = rata-rata tertimbang Σ(CM × terjual) ÷ Σ terjual. Ambang 70% dan acuan ini **satu paket**.
- **Syarat tampil [D]:**
  - Data penjualan ≥14 hari, dengan harga dan isi menu tidak berubah selama periode itu.
  - Semua item aktif di kelompok sudah punya modal per porsi.
  - Kedua syarat ini adalah aturan Kloply, bukan standar.
- **Label (setia pada arti aslinya):**

  | Kategori asli | Label Kloply |
  |---|---|
  | Star | **Andalan** |
  | Plowhorse | **Laris, untung tipis** (selalu dengan angka pembanding rata-rata kelompok) |
  | Puzzle | **Untung besar, kurang laku** |
  | Dog | **Kurang laku, untung kecil** |

- **Tanda "nyaris {kelompok}" atau "rawan turun":** muncul jika item dekat ambang (sebelumnya "di perbatasan"). Rasio CM ÷ acuan kelompok (profit factor) juga ditampilkan.
- **Saran tindakan berupa simulasi, bukan perintah [S]:**
  - Arah tindakan per kategori mengikuti literatur.
  - Angka yang ditampilkan:
    - kenaikan harga yang dibutuhkan agar CM melewati acuan kelompok;
    - **batas aman penjualan** = terjual × CM lama ÷ CM baru;
    - ajakan menguji selama 2 minggu.
  - Tidak ada janji "omzet +Rp…", karena literatur tidak punya model respons harga.

## 11. Onboarding

1. Pilih jenis usaha. Aplikasi memuat resep contoh yang ditandai "perkiraan, sesuaikan".
2. Pilih kasir. Muncul langkah mengambil laporannya, dalam tulisan.
3. Masukkan data penjualan 7 hari terakhir lewat tombol Bagikan Android.
4. Cocokkan nama menu. Mulai dari menu yang paling laris.
5. Isi resep cepat dari template.
6. Isi harga per kemasan.

- **Aha #1:** layar "seharusnya terpakai", HPP, dan margin.
- **Aha #2:** Setelah stok awal, tawaran menghitung 5 bahan yang nilainya paling besar besok pada jam cut-off yang sama. Hasilnya ditulis "angka awal", dan laporan mingguannya tetap dihitung dari stok awal. [D]
- **Tanpa resep:** aplikasi menampilkan rasio belanja per bahan terhadap omzet.
- **Tidak diminta:** akun, KTP, rekening. [D]

## 12. Notifikasi, data, perangkat [D]

- Notifikasi maksimal 3 kali per minggu, tanpa promo.
- Kartu JPG untuk WA dalam versi Pemilik dan versi Tim.
- Aplikasi tetap berfungsi tanpa internet. Data disimpan sebagai rangkaian kejadian yang hanya bertambah, tidak pernah ditimpa.
- Cadangan otomatis ke server untuk pengguna yang masuk dengan akun. Menggantikan Google Drive, 23 Des 2026, karena data bersama kepala cabang sudah menjadi cadangannya.
- Satu relay kecil untuk link hitung karyawan. Rinciannya dibahas di tahap backend.

## 13. Yang masih terbuka

- Aturan warna, batas Rp, dan panjang masa kalibrasi perlu diuji dengan data nyata dari kedai.
- Format ekspor tiap kasir perlu diverifikasi dengan contoh file asli.
- Kebiasaan void di tiap kasir (apakah void berarti minuman sudah dibuat) perlu dicek ke pengguna.
- Nomor halaman langsung dari buku Kasavana & Smith (1982) belum bisa diperiksa, karena isinya disusun ulang dari artikel yang mengutipnya.
