# Perilaku pengguna: dasar sebelum membuat layar

Status: **v0.1, 24 Des 2026.** Ditulis atas permintaan pemilik: perilaku pengguna menjadi pertimbangan utama sebelum membuat apa pun. Versi umumnya ada di `skills/agen/riset-perilaku-pengguna/SKILL.md`.

**Cara pakai:** jawab "Kartu periksa" (§3) dulu, baca baris variabel yang terkait (§2), baru mendesain.

**Label**
- **[S n]**: tertulis di sumber nomor n (§6).
- **[D]**: keputusan desain, bukan standar. Semua [D] di sini **perlu disetujui pemilik**.
- **(perkiraan)**: hitungan sendiri.

**Batas bukti.** Hampir semua penelitian ini dilakukan di luar Indonesia, bukan pada pemilik kafe. Beberapa memakai perangkat lama. Pakai sebagai titik awal, lalu uji di lapangan.

---

## 1. Ringkasnya: tujuh sifat yang selalu dianggap benar

1. Satu tangan memegang barang lain, dan jempol yang menekan.
2. Matanya hanya sebentar di layar, lalu dipanggil orang.
3. Tidak membaca petunjuk; langsung mencoba.
4. Memilih yang cukup, bukan yang terbaik. Isian yang sudah ada cenderung dibiarkan.
5. Mengetik adalah pekerjaan paling mahal.
6. Akan salah tekan, dan perlu jalan kembali yang mudah.
7. Memberi sedikit kesempatan sebelum berhenti memakai.

Ini rangkuman dari tabel di bawah [D], bukan kutipan satu sumber.

---

## 2. Temuan per variabel

### 2.1 Cara memegang HP

| Perilaku | Bukti dan angka | Artinya untuk layar | Contoh di Kloply |
|---|---|---|---|
| Banyak yang memakai satu tangan, tetapi bukan semua | 1.333 pengamatan di tempat umum, 780 sedang menyentuh layar: satu tangan 49%, ditopang tangan lain 36%, dua tangan 15% [S1] | Rancang untuk satu jempol, tetapi jangan mengunci ke satu cara pegang | Hitung bisa selesai dengan satu jempol |
| Tangan kanan lebih umum, tangan kiri tetap banyak | Dari yang satu tangan: jempol kanan 67%, jempol kiri 33% [S1] | Tombol utama selebar layar, supaya sama mudahnya untuk kanan dan kiri | "Lanjut" di bawah, selebar layar |
| Sebagian besar menyentuh dengan satu jempol | Sekitar 75%; rincian sampelnya tidak ditulis [S2] | Hindari gestur dua jari sebagai satu-satunya cara | Tidak ada cubit untuk memperbesar |
| Genggaman berganti-ganti | Bisa berubah dalam hitungan detik, sering bersama pergantian tugas [S1] | Jangan menebak tangan pengguna lalu memindahkan tombol | Letak tombol tetap |
| Bagian tengah lebih teliti daripada sudut | Target 7 mm cukup di tengah, sekitar 12 mm di sudut [S2]. Peserta uji lain juga merasa kolom tengah paling nyaman [S3] | Aksi penting tidak ditaruh kecil di sudut | Hapus dan Tutup di tepi butuh area sentuh besar |
| Titik nyaman bergeser menurut ukuran HP | 45,9 juta sentuhan dari 607 perangkat. Makin besar HP, titik nyaman cenderung bergeser ke kiri atas. Trennya lemah sampai sedang (R² sekitar 0,55–0,65) dan datanya dari gim [S4] | "Semua di pojok kanan bawah" bukan jawaban. Tengah sampai bawah lebih aman | Isi angka di tengah, tombol utama di bawah |
| Jangkauan jempol tergantung tangan dan genggaman | Model dari 20 peserta memakai ukuran layar, ukuran tangan, dan letak telunjuk [S5, ringkasan saja] | Gambar "zona jempol" yang sama untuk semua orang hanya perkiraan | Uji di HP besar dan kecil |

### 2.2 Ukuran target dan salah ketuk

| Perilaku | Bukti dan angka | Artinya untuk layar | Contoh di Kloply |
|---|---|---|---|
| Target kecil lebih sering meleset | 20 peserta, semuanya tidak kidal, berdiri, satu jempol. Anjuran: 9,2 mm untuk satu ketukan, 9,6 mm untuk ketukan beruntun [S3] | Tombol yang ditekan berulang harus paling besar | Tombol + dan − 56 px sudah mendekati |
| Batas minimal resmi lebih kecil dari anjuran itu | Google: minimal 48×48 dp, jarak 8 dp [S8]. WCAG 2.2 AA: 24×24 px, dengan pengecualian jarak [S9] | 48 dp adalah lantai, bukan sasaran. Aksi beruntun: 56–60 dp [D] | Isian jumlah, pecahan, Lanjut |
| Sentuhan melenceng secara teratur | 120,6 juta sentuhan dari 91.731 pemasangan. Menggeser titik sentuh menurunkan kesalahan 7,79% [S6] | Area sentuh boleh lebih besar dari gambarnya | Ikon hapus kecil dengan area 48 dp |
| Layar basah kacau | Air terbaca sebagai sentuhan. Perbaikan perangkat lunak menaikkan ketelitian 47,9% [S7] | Aksi yang berakibat besar tidak boleh terjadi dari satu sentuhan nyasar | Hapus selalu bisa diurungkan |
| Tangan berminyak atau bersarung | **Belum ada bukti** yang terbuka | Anggap sama sulitnya dengan basah [D] | Uji di dapur |
| Tepi melengkung dan pelindung layar | **Belum ada bukti** yang terbuka | Beri jarak dari tepi [D] | Tepi 24 dp sudah ada |

Catatan ukuran: 9,2 mm setara sekitar 58 dp, dan 48 dp setara 7,6 mm menurut definisi 160 dp per inci (perkiraan). Google menulis 48 dp sekitar 9 mm. Ukuran nyatanya berbeda di tiap HP, jadi ukur di perangkat.

### 2.3 Malas: upaya sekecil mungkin

| Perilaku | Bukti dan angka | Artinya untuk layar | Contoh di Kloply |
|---|---|---|---|
| Orang membiarkan pilihan yang sudah ada | Gabungan 58 kumpulan data, 73.675 peserta: d = 0,68. Untuk pilihan ya/tidak kira-kira naik 27 poin persen. Hasil antarstudi sangat beragam; 2 berbalik arah [S10] | Isian bawaan sangat kuat, **termasuk bila isinya salah**. Bawaan harus berasal dari data pengguna atau ditandai sebagai tebakan | Harga terakhir terisi setelah bahan dipilih |
| Memilih yang cukup | Orang berhenti mencari saat merasa sudah cukup [S11] | Pilihan paling sering ditaruh pertama | Bahan yang sering dibeli di depan |
| Setiap baca, ketik, gulir, tunggu, dan ingat adalah biaya | Definisi biaya interaksi [S12] | Hitung ketukan dan ketikan sebelum mendesain | Kartu periksa nomor 5 |
| Lebih baik tidak ditanya | Isian yang tidak perlu dihapus, sisanya diisi dari riwayat atau dihitung [S26] | Tanya hanya saat jawabannya langsung dipakai | Nama tempat simpan boleh kosong |

### 2.4 Ingin cepat

| Perilaku | Bukti dan angka | Artinya untuk layar | Contoh di Kloply |
|---|---|---|---|
| Sesi pendek | 4.125 pengguna Android, 2010–2011: rata-rata 71,56 detik sekali buka [S14]. Data lama; jenis aplikasi sudah banyak berubah | Satu tugas kecil selesai dalam satu kali buka | Catat belanja di bawah 20 detik [D] |
| Batas sabar menunggu | 0,1 detik terasa langsung; 1 detik pikiran belum putus; 10 detik batas perhatian [S13]. Pedoman dari penelitian 1968–1991 | Simpan ke HP dulu, kirim belakangan | Butir 61 sudah sesuai |
| Target besar dan dekat lebih cepat | Hukum Fitts [S16] | Tombol berikutnya dekat dengan tombol terakhir | Lanjut tidak berpindah tempat |
| Banyak pilihan memperlambat | Hukum Hick, penelitian 1952 [S15] | Tampilkan sedikit dulu, sisanya lewat cari | 5–6 bahan, lalu "Cari" |
| Tugas yang sama berulang | Riwayat dan nilai yang sering dipakai menjadi bawaan [S26] | Sediakan "ulangi yang terakhir" [D] | Belanja rutin |

### 2.5 Kemudahan dan ingatan

| Perilaku | Bukti dan angka | Artinya untuk layar | Contoh di Kloply |
|---|---|---|---|
| Mengenali lebih mudah daripada mengingat | Daftar pilihan memberi lebih banyak petunjuk [S17] | Tampilkan nama, satuan, dan nilai terakhir | Satuan selalu di samping angka |
| Panduan umum mudah lupa | Petunjuk di tempat lebih membantu daripada tur [S17] | Satu kalimat pada saat dibutuhkan | "Tekan lama untuk cepat" di layar Hitung |
| Gestur tersembunyi harus diingat | Termasuk antarmuka yang bergantung pada ingatan [S17] | Setiap gestur punya tombol yang terlihat | Geser kartu dan "Lihat semua" |

### 2.6 Membaca

| Perilaku | Bukti dan angka | Artinya untuk layar | Contoh di Kloply |
|---|---|---|---|
| Memindai, bukan membaca | 79% memindai, 16% membaca kata demi kata [S18]. Web tahun 1997, jumlah peserta tidak ditulis di halaman itu | Kata penting di depan; satu gagasan per kalimat | "Susu UHT hilang Rp194.250" |
| Tidak membaca panduan | Pengguna langsung memakai [S20]. Dasarnya pengamatan IBM awal 1980-an | Layar harus jelas tanpa paragraf pembuka | Contoh di dalam isian |
| Yang mirip iklan dilewati | Masih terjadi di penelitian 2018; di HP gambar besar bisa dikira iklan [S19] | Pemberitahuan penting tidak dibuat seperti spanduk | Peringatan muncul di dekat angkanya |

### 2.7 Terputus dan terbagi perhatian

| Perilaku | Bukti dan angka | Artinya untuk layar | Contoh di Kloply |
|---|---|---|---|
| Perhatian terpotong pendek | 28 peserta di kota, 2005: perhatian di HP terpecah menjadi 4–8 detik. Saat menunggu halaman, mata berpindah sampai 8 kali [S21] | Satu langkah selesai dalam sekali lirik. Nama bahan dan angka terlihat bersama | Hitung: satu bahan per layar |
| Gangguan jarang, tetapi mahal | 3.600 pengguna: paling banyak 10% pemakaian harian, tetapi tugas bisa sampai 4 kali lebih lama [S22] | Kembali ke tempat yang sama, dengan tanda sampai mana | "Lanjutkan hitungan, 9 dari 15" |
| Pengguna mengira keadaannya tetap ada | Android bisa mematikan aplikasi di belakang; simpanan di memori saja bisa hilang [S28] | Simpan ke HP setiap angka berubah, bukan saat Simpan ditekan | Juga berlaku untuk lembar Belanja |
| Berjalan atau membawa barang | Penelitian Glasgow melaporkan ketelitian turun saat membawa barang; naskahnya tidak bisa dibuka [N2] | Jangan mengandalkan ketepatan tinggi | Tombol besar, jarak cukup |

### 2.8 Kesalahan

| Perilaku | Bukti dan angka | Artinya untuk layar | Contoh di Kloply |
|---|---|---|---|
| Salah tekan berbeda dengan salah paham | Salah tekan terjadi saat tidak fokus; salah paham karena tujuan atau bayangannya keliru [S23] | Salah tekan: batasi, bawaan baik, urungkan. Salah paham: perbaiki kata dan contoh | "18 L" vs "18 ml" adalah salah paham satuan |
| Pertanyaan "yakin?" lama-lama diabaikan | Terlalu sering bertanya membuat orang menekan tanpa membaca [S24] | Urungkan untuk yang bisa dibalik. Konfirmasi hanya untuk yang permanen | Hapus catatan vs hapus akun |
| Takut salah | Urungkan mengurangi rasa cemas [S24] | Tulis bahwa bisa diubah | "Bisa kamu ubah nanti" |

### 2.9 Mengetik dan mengisi angka

| Perilaku | Bukti dan angka | Artinya untuk layar | Contoh di Kloply |
|---|---|---|---|
| Mengetik cukup cepat, tetapi biasanya dua jempol | 37.370 relawan: 36,2 kata per menit, 2,3% salah tersisa, 74% memakai dua jempol [S25]. Banyak perempuan muda dari AS, jadi bukan gambaran umum | Mengetik butuh dua tangan. Tugas yang sering harus bisa tanpa keyboard | Pilih bahan dari daftar |
| Papan ketik harus cocok | Sesuaikan jenisnya, terima berbagai format, izinkan salin tempel [S26] | Angka desimal menerima koma dan titik | "1,5" dan "1.5" sama |
| Tombol tambah-kurang cocok untuk perubahan kecil | Cocok bila ada nilai umum. Untuk angka yang lebar, sediakan ketik dan tekan lama [S27] | Selalu dua cara: tekan dan ketik | Sudah ada di Hitung |
| Salah nol atau koma menjadi salah 10 kali | Dikenal sebagai "salah 10 kali" pada penelitian alat medis; naskahnya tidak bisa dibuka [N3] | Tanyakan angka yang jauh dari biasanya, beri tebakan perbaikan | "Maksudnya Rp390.000?" sudah ada |

### 2.10 Lingkungan dan tubuh

| Perilaku | Bukti dan angka | Artinya untuk layar | Contoh di Kloply |
|---|---|---|---|
| Mode terang umumnya lebih mudah dibaca | Beberapa penelitian; selisihnya lebih terasa pada huruf kecil. Pada satu uji, selisih itu hilang di cahaya siang simulasi [S29] | Terang sebagai awal, gelap sebagai pilihan. Huruf kecil dihindari di mode gelap | Angka Hitung 28 sp ke atas [D] |
| Layar di bawah matahari langsung | **Belum ada bukti** yang terbuka | Kontras tinggi di layar kerja [D] | Hitung tetap padat, tanpa kaca |
| Huruf diperbesar | Android 14 mendukung sampai 200% [S30]. Porsi penggunanya: hanya data pihak ketiga yang tidak bisa dibuka [N5] | Uji 200% di setiap layar | Temuan audit nomor 35 |
| Usia | 7 orang usia 60+ memilih target terkecil bermedian 13 mm; 12 orang lebih muda memilih 4 mm lalu sering meleset [S40]. Sampel sangat kecil | Jangan percaya kata orang muda bahwa tombol kecil cukup | Uji, bukan tanya |
| Bising | **Belum ada bukti** khusus kafe | Suara tidak pernah satu-satunya tanda | Butir 69 sudah sesuai |
| Sinyal buruk dan HP murah | Laporan jaringan tidak bisa dibuka [N4] | Semua pekerjaan inti jalan tanpa internet | Aturan offline sudah ada |

### 2.11 Kepercayaan, akun, izin, uang

| Perilaku | Bukti dan angka | Artinya untuk layar | Contoh di Kloply |
|---|---|---|---|
| Dinding masuk terasa mahal | Beri manfaat dulu, baru minta. Tanpa ukuran sampel; pengamatan ahli, 2014 [S31] | Akun ditawarkan setelah ada hasil yang layak disimpan | Tawarkan setelah layar hasil pertama |
| Izin diterima bila masuk akal | 157 peserta, 6 minggu: 84% diterima; ditolak 10% (kalender) sampai 23% (mikrofon) [S32] | Minta izin saat fiturnya dipakai | Izin galeri saat memilih foto |
| Notifikasi mati sejak awal di Android 13+ | Google menyarankan menunggu sampai pengguna mengenal aplikasinya [S33] | Jangan minta di pembukaan | Minta setelah jam hitung diatur |
| Takut soal uang dan data | **Belum ada bukti** khusus pemilik kafe Indonesia | Tulis kapan ditagih dan data disimpan di mana [D] | Layar paket |

### 2.12 Kebiasaan dan lupa

| Perilaku | Bukti dan angka | Artinya untuk layar | Contoh di Kloply |
|---|---|---|---|
| Berharap sama dengan aplikasi lain | Hukum Jakob [S36] | Pakai pola umum untuk kembali, cari, bagikan | Tombol bagikan bawaan Android |
| Banjir notifikasi | 15 peserta, seminggu: rata-rata 63,5 per hari. Pesan dibuka dalam 3,5–6,6 menit (median) [S34] | Pengingat sedikit, jelas, dan bisa langsung dikerjakan | "Waktunya hitung, 15 bahan" |
| Notifikasi mengganggu dimatikan | 30 peserta mencoba sehari tanpa notifikasi: 73,3% berniat mematikan sebagian; dua tahun kemudian separuh masih melakukannya [S35] | Satu pengingat yang berguna lebih baik daripada tiga | Batas 3 per minggu adalah atap |
| Banyak yang berhenti di awal | Android: 20,3% kembali di hari 1, 5,6% hari 7, 2,1% hari 30 [S37]. Data vendor lewat blog vendor lain | Hasil pertama harus muncul pada hari pertama | Hasil tanpa hitung stok sudah dirancang |

Angka kembali harian tidak cocok dibandingkan langsung dengan aplikasi yang dipakai mingguan.

### 2.13 Indonesia

| Hal | Bukti | Artinya |
|---|---|---|
| Internet belum merata | APJII 2025, 8.700 responden: 80,66%; Jawa 84,69%, Papua 69,26% [S38, lewat berita] | Jangan mengandalkan internet |
| Usaha mikro mencatat secara sederhana | Studi kualitatif Gorontalo 2026, hanya 2 usaha: buku kas urut waktu tanpa pengelompokan [S39] | Ikuti urutan nota, jangan meminta istilah akuntansi |
| Cara memegang HP, jempol, atau kebiasaan mengetik orang Indonesia | **Belum ada bukti** | Amati langsung |
| Perilaku pemilik kafe saat menghitung stok | **Belum ada bukti** | Uji lapangan |

### 2.14 Variabel tambahan yang ditemukan

| Variabel | Dasar | Artinya |
|---|---|---|
| Terlalu percaya diri pada ketelitian sendiri | [S40] | Ukur kesalahan, jangan hanya bertanya |
| Isian bawaan dianggap anjuran aplikasi | [S10] | Beri tanda "perkiraan" bila memang tebakan |
| Menekan otomatis tanpa melihat | [S23], [S24] | Tombol di tempat yang sama tidak boleh berganti arti |
| HP dipakai bergantian oleh pemilik dan karyawan | Belum ada bukti | Pertimbangkan; tanyakan saat uji lapangan [D] |

---

## 3. Kartu periksa sebelum membuat

Wajib dijawab tertulis, satu baris per nomor, sebelum mendesain layar, alur, atau komponen. Sertakan di serah terima.

1. **Siapa?** Pemilik, kepala cabang, atau karyawan? Pertama kali atau sudah ke-50 kali?
2. **Di mana dan sedang apa?** Duduk, berdiri di dapur, di depan kulkas, atau di gudang tanpa sinyal?
3. **Tangan mana?** Bisa selesai dengan satu jempol, kanan maupun kiri? Bagaimana kalau tangannya basah?
4. **Seberapa terburu?** Berapa detik yang ia punya? Bisa dipahami dalam sekali lirik?
5. **Berapa ketukan dan ketikan?** Tulis angkanya untuk jalur tersering. Mana yang bisa dihapus?
6. **Kalau malas?** Apa yang terjadi bila ia menerima semua isian bawaan atau melewati langkah? Apakah hasilnya tetap jujur?
7. **Kalau tidak membaca?** Masih benar bila hanya judul, angka, dan tombol yang dilihat?
8. **Kalau harus mengingat?** Apa yang bisa ditampilkan supaya tidak perlu diingat?
9. **Kalau terputus?** Layar terkunci, ada telepon, aplikasi mati: apa yang tersimpan dan di mana ia kembali?
10. **Kalau salah?** Salah tekan atau salah paham? Bisa diurungkan? Berapa lama?
11. **Kalau kondisinya buruk?** Tanpa sinyal, HP murah, huruf 200%, silau, bising?
12. **Kenapa ia percaya?** Mengapa akun, izin, atau uang diminta sekarang, dan apa yang sudah ia dapat?
13. **Kalau sering dipakai?** Apa jalan pintas untuk yang ke-50 kali?
14. **Apa buktinya?** Baris mana di §2 yang dipakai, dan apa yang masih dugaan?

Bila nomor 5, 9, atau 10 belum bisa dijawab, desainnya belum siap [D].

---

## 4. Celah pada layar sekarang

Dibaca dari kode `prototipe/index.html`, 24 Des 2026, tanpa menjalankannya. Berkas itu sedang diedit, jadi periksa ulang sebelum memperbaiki. Semua usulan adalah [D].

| No | Layar | Celah | Dasar | Usulan |
|---|---|---|---|---|
| 1 | Lembar Belanja cepat, Terbuang, Tambah bahan | Satu ketukan di luar lembar langsung menutupnya. Isinya dibuat baru saat dibuka lagi, jadi ketikan hilang. Bertentangan dengan butir 56 | [S21] [S28] | Simpan draf otomatis, lalu tampilkan lagi saat dibuka |
| 2 | Hitung aktif dan Catat | Tombol ¼, ½, ¾, Utuh berarti "tambahkan" di Hitung, tetapi "jadikan pecahannya" di Catat. Di Hitung tombolnya juga ditandai seperti pilihan, padahal menekan lagi menambah lagi | [S23] | Satu arti di semua layar. Bila menambah, tulis "+¼" dan jangan ditandai terpilih |
| 3 | Hitung aktif | "Lewati dulu" dan "Lanjut" memakai tombol utama yang sama di tempat yang sama. Orang yang menekan cepat bisa melewati bahan. Daftar akhir memang menyebut yang kosong | [S23] [S24] | "Lewati dulu" bergaya sekunder. Tombol utama aktif setelah ada angka |
| 4 | Catat | Judul menulis "satu ketuk", padahal paling sedikit tiga: alasan, bahan, Simpan | [S12] | Tampilkan 3 catatan terakhir sebagai satu ketukan dengan Urungkan, atau ganti kalimatnya |
| 5 | Masuk | Akun diminta sebelum ada manfaat. "Lanjut tanpa akun" berada paling bawah, di dalam kartu | [S31] | Setelah perkenalan langsung ke persiapan. Tawarkan akun setelah hasil pertama |
| 6 | Setup 1; "Ada di tempat lain" | Nama usaha dan jam hitung wajib diisi di layar pertama, padahal kode sudah punya nama pengganti. Nama tempat simpan juga wajib diketik | [S26] | Tanya hanya jenis usaha. Nama dan jam menyusul. Tempat simpan berupa pilihan dan boleh kosong |
| 7 | Belanja cepat | Hanya empat bahan yang bisa dipilih; bahan lain harus diketik beserta satuannya, padahal daftarnya sudah ada. Sakelar "Simpan sebagai belanja rutin" belum menghasilkan apa pun | [S17] [S26] | Pilih dari daftar bahan lengkap dengan cari, urut yang tersering. "Ulangi belanja terakhir" satu ketuk |
| 8 | Banyak layar | Keterangan penting memakai 12 px, misalnya satuan di Hitung dan "Yang belum kamu cek…" di Cocokkan | [S29] [S30] | Keterangan yang memengaruhi angka minimal 14 sp. 12 sp hanya untuk pelengkap |
| 9 | Menu bawah | Lima ikon tanpa nama. Pengguna harus mengingat artinya | [S17] | Tampilkan nama selama beberapa kali pakai pertama, atau pada tab aktif saja. Ini keputusan pemilik (butir 24) |
| 10 | Pemberitahuan Urungkan | Tombolnya setinggi 40 px dan hilang setelah 6 detik, sedangkan perhatian bisa sedang di tempat lain | [S8] [S21] | Tinggi 48 dp. Tampil 10 detik, dan catatan yang dihapus masih bisa dipulihkan hari itu |

**Sudah baik, jangan diubah:** satu bahan per layar, tekan atau ketik, tekan lama, papan angka yang tetap terbuka, tebakan harga salah nol, tombol utama di bawah, urungkan setelah hapus, dan konfirmasi hanya untuk hapus akun.

---

## 5. Pertentangan

**Antar-penelitian**

| Hal | Temuan | Sikap |
|---|---|---|
| Berapa besar tombol | 9,2–9,6 mm [S3]; 7 mm di tengah dan 12 mm di sudut [S2]; 48 dp [S8]; 24 px [S9] | Lantai 48 dp; 56–60 dp untuk aksi beruntun; lebih longgar di sudut [D] |
| Satu tangan atau tidak | 49% satu tangan di tempat umum, 2013 [S1]; 74% dua jempol saat mengetik, 2019 [S25] | Tugasnya berbeda. Mengetuk: satu tangan. Mengetik: dua tangan |
| Terlalu banyak pilihan | Hukum Hick [S15] berbeda dengan satu meta-analisis yang rata-rata efeknya mendekati nol; meta-analisis lain menemukan efek dalam kondisi tertentu [N1] | Jangan memotong pilihan asal-asalan. Urutkan dan beri cari |
| Terang atau gelap | Terang umumnya unggul, tetapi hilang di siang simulasi, dan sebagian orang bermata keruh lebih cepat membaca di mode gelap [S29] | Sediakan keduanya |

**Dengan aturan sekarang**

| Aturan | Pertentangan | Usulan [D] |
|---|---|---|
| Butir 62 (tidak ada pilihan awal) vs `AGENTS.md` §1.4 (selalu ada isian bawaan) | Bukti mendukung keduanya: bawaan mengurangi kerja [S26], tetapi bawaan yang salah cenderung dibiarkan [S10] | Bawaan dari data pengguna: isi. Tebakan yang mengubah laporan: jangan ditandai, cukup taruh paling atas |
| Butir 62: nama usaha dan jam wajib | Menambah ketikan sebelum ada manfaat [S26] [S31] | Boleh dilewati |
| Butir 24: ikon tanpa nama | Mengenali lebih mudah dengan petunjuk [S17] | Uji lapangan, lihat celah 9 |
| Butir 22: tombol kartu rata kanan karena dekat jempol kanan | Satu dari tiga pengguna satu tangan memakai jempol kiri [S1], dan sudut kurang teliti [S2] | Boleh untuk aksi kecil. Aksi utama selebar layar |
| Butir 45: area 44 px di prototipe | Di bawah 48 dp [S8] | Samakan menjadi 48 |
| Butir 46: keterangan 12 sp | Huruf kecil lebih sulit, apalagi di mode gelap [S29] | Lihat celah 8 |

---

## 6. Sumber

Semua dibuka 24 Des 2026, kecuali yang ditandai.

| No | Judul, penerbit, tahun | URL |
|---|---|---|
| S1 | How Do Users Really Hold Mobile Devices?, UXmatters (Hoober), 2013. Penulis kemudian menyatakan sebagian gambar zonanya tidak akurat | https://www.uxmatters.com/mt/archives/2013/02/how-do-users-really-hold-mobile-devices.php |
| S2 | Design for Fingers, Touch, and People, Part 1, UXmatters (Hoober), 2017 | https://www.uxmatters.com/mt/archives/2017/03/design-for-fingers-touch-and-people-part-1.php |
| S3 | Target Size Study for One-Handed Thumb Use, Parhi, Karlson, Bederson, MobileHCI 2006. PDA layar 8,9 cm | https://www.microsoft.com/en-us/research/?p=155150 dan https://www.telerik.com/docs/default-source/blogs-docs/parhi-mobilehci06-pdf |
| S4 | Finding the Sweet Spot, Mayer dkk., ISS 2019 | https://www.medien.ifi.lmu.de/pubdb/publications/pub/mayer2019findingthe/mayer2019findingthe.pdf |
| S5 | Modeling the Functional Area of the Thumb, Bergstrom-Lehtovirta dan Oulasvirta, CHI 2014. **Hanya abstrak dari hasil pencarian; naskah tidak dibuka** | DOI 10.1145/2556288.2557354 |
| S6 | 100,000,000 Taps, Henze, Rukzio, Boll, MobileHCI 2011 (abstrak) | https://www.offis.de/offis/publikation/100000000-taps-analysis-and-improvement-of-touch-performance-in-the-large.html |
| S7 | RainCheck, ICMI 2018 (abstrak; jumlah peserta tidak tertulis) | https://mynkgoel.github.io/publications/raincheck |
| S8 | Touch target size, Google | https://support.google.com/accessibility/android/answer/7101858?hl=en |
| S9 | Understanding SC 2.5.8 Target Size (Minimum), W3C | https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum.html |
| S10 | When and why defaults influence decisions, Jachimowicz dkk., Behavioural Public Policy, 2019 | https://www.cambridge.org/core/product/67AF6972CFB52698A60B6BD94B70C2C0/core-reader |
| S11 | Satisficing, NN/g, 2014 | https://www.nngroup.com/articles/satisficing/ |
| S12 | Interaction Cost, NN/g, 2013 | https://www.nngroup.com/articles/interaction-cost-definition/ |
| S13 | Response Times: The 3 Important Limits, NN/g, 1993 | https://www.nngroup.com/articles/response-times-3-important-limits/ |
| S14 | Falling Asleep with Angry Birds, Facebook and Kindle, Böhmer dkk., MobileHCI 2011 | https://www.brenthecht.com/papers/bhecht_mobilehci2011_sleepbirds.pdf |
| S15 | Hick's Law, Laws of UX | https://lawsofux.com/hicks-law/ |
| S16 | Fitts's Law, Laws of UX | https://lawsofux.com/fittss-law/ |
| S17 | Recognition vs Recall, NN/g, 2024 | https://www.nngroup.com/articles/recognition-and-recall/ |
| S18 | How Users Read on the Web, NN/g, 1997 | https://www.nngroup.com/articles/how-users-read-on-the-web/ |
| S19 | Banner Blindness Revisited, NN/g, 2018 | https://www.nngroup.com/articles/banner-blindness-old-and-new-findings/ |
| S20 | Paradox of the Active User, NN/g (Carroll dan Rosson, 1987) | https://www.nngroup.com/articles/paradox-of-the-active-user/ |
| S21 | Interaction in 4-Second Bursts, Oulasvirta dkk., CHI 2005 | https://www.interruptions.net/literature/Oulasvirta-CHI05-p919-oulasvirta.pdf |
| S22 | Back to the App, Leiva dkk., MobileHCI 2012 | https://interruptions.net/literature/Leiva-MobileHCI12.pdf |
| S23 | Preventing User Errors: Slips, NN/g | https://www.nngroup.com/articles/slips/ |
| S24 | Confirmation Dialogs, NN/g | https://www.nngroup.com/articles/confirmation-dialog/ |
| S25 | How do People Type on Mobile Devices?, Palin dkk., MobileHCI 2019 | https://userinterfaces.aalto.fi/typing37k |
| S26 | Mobile Input Checklist, NN/g, 2015 | https://www.nngroup.com/articles/mobile-input-checklist/ |
| S27 | Input Steppers, NN/g, 2018 | https://www.nngroup.com/articles/input-steppers/ |
| S28 | Save UI states, Android Developers | https://developer.android.com/topic/libraries/architecture/saving-states |
| S29 | Dark Mode vs. Light Mode, NN/g (rangkuman beberapa penelitian) | https://www.nngroup.com/articles/dark-mode/ |
| S30 | Android 14 features, font scaling | https://developer.android.com/about/versions/14/features |
| S31 | Login Walls, NN/g, 2014 | https://www.nngroup.com/articles/login-walls/ |
| S32 | Android's Runtime Permission Dialogs, Bonné dkk., SOUPS 2017 (abstrak) | https://research.google/pubs/exploring-decision-making-with-androids-runtime-permission-dialogs-using-in-context-surveys/ |
| S33 | Notification runtime permission, Android Developers | https://developer.android.com/develop/ui/views/notifications/notification-permission |
| S34 | An In-Situ Study of Mobile Phone Notifications, Pielot dkk., MobileHCI 2014 | https://ic.unicamp.br/~oliveira/doc/MHCI2014_An-in-situ-study-of-mobile-phone-notifications.pdf |
| S35 | Productive, Anxious, Lonely, Pielot dan Rello, 2017 | https://arxiv.org/pdf/1612.02314 |
| S36 | Jakob's Law, Laws of UX | https://lawsofux.com/jakobs-law/ |
| S37 | App retention guide, Stream, mengutip AppsFlyer kuartal 3 2024. **Sumber vendor** | https://getstream.io/blog/app-retention-guide |
| S38 | Survei APJII 2025, detikInet. **Berita, bukan laporan aslinya** | https://inet.detik.com/telecommunication/d-8047759/survei-apjii-pengguna-internet-indonesia-2025-tembus-229-juta-jiwa |
| S39 | Implementasi Pencatatan Akuntansi Usaha Mikro di Kota Gorontalo, Jambura JIMB 8(3), 2026 | https://ejurnal.ung.ac.id/index.php/JIMB/article/download/36731/12396 |
| S40 | Just Ask Me, ASSETS 2019. 19 peserta | https://faculty.washington.edu/wobbrock/pubs/assets-19.06.pdf |

**Tidak bisa dibuka.** Hanya terlihat dari ringkasan hasil pencarian, jadi jangan dipakai sebagai dasar tunggal:

| No | Sumber | Kendala |
|---|---|---|
| N1 | Scheibehenne dkk. 2010 (50 eksperimen) dan Chernev dkk. 2015, tentang terlalu banyak pilihan | 404 dan halaman pemeriksa peramban |
| N2 | Ng, Brewster, Williamson, CHI 2014, membawa barang | Waktu habis |
| N3 | Oladimeji, Thimbleby, Cox 2011, cara mengisi angka | Akses ditolak |
| N4 | Opensignal Indonesia | 403 |
| N5 | Appt.org, porsi pengguna yang memperbesar huruf | Gagal tersambung |

**Pengecekan ulang:** angka S3, S4, S14, S21, S22, S34, dan S40 dibaca langsung dari teks PDF. Sumber web lain dibaca lewat alat perangkum halaman, jadi buka ulang sebelum mengutip kata per kata.

## 7. Yang belum terbukti

- Cara memegang dan mengetik pengguna Indonesia.
- Perilaku pemilik kafe atau karyawan saat menghitung stok, termasuk berapa sering terputus.
- Pengaruh minyak, sarung tangan, dan pelindung layar.
- Terbaca atau tidaknya layar di bawah matahari langsung.
- Alasan pemilik kafe Indonesia menolak akun, izin, atau langganan.
- Waktu baku tiap ketukan (model KLM): halamannya tidak ditemukan, jadi tidak ada angka detik di sini.
- Lama tampil Urungkan yang ideal. Angka 10 detik di celah 10 adalah [D].

**Cara membuktikannya [D]:** amati 5 pemilik atau karyawan menghitung 15 bahan di tempatnya sendiri. Catat tangan yang dipakai, jumlah terputus, salah ketuk, dan waktunya.
