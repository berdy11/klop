# Audit "bagaimana jika": prototipe Kloply

Tanggal: 23 Des 2026. Metode: `skills/agen/audit-bagaimana-jika/SKILL.md`. Objek: salinan `prototipe/index.html`, 25 layar.

## Status perbaikan (23 Des 2026)

Pemilik menjawab "Ya, perbaiki" pada usulan di bawah. Yang sudah masuk prototipe:

| Temuan | Status |
|---|---|
| 1–34 | Sudah diperbaiki dan dijalankan ulang di browser |
| 35 (huruf 200%) | Belum: dikerjakan di aplikasi Android, karena prototipe tidak mengikuti ukuran huruf HP |

Keputusan pemilik atas lima pertanyaan (menyetujui saran):

1. Setelah masa coba, pengguna sendiri yang memilih 15 bahan.
2. Link hitung tidak wajib akun.
3. Dua orang mengisi link yang sama: tampilkan keduanya, pemilik yang memilih.
4. Tempel catatan WhatsApp masuk versi pertama, dengan konfirmasi per baris.
5. Resep bakeri bisa diisi per adonan: "satu adonan jadi berapa".

Ambang baru yang masih [D] (perlu disetujui pemilik): nota dianggap janggal bila harganya 3 kali lipat atau sepertiga belanja terakhir; kelompok Rapor muncul setelah 3 menu terjual; grafik tren setelah 3 laporan; warna status setelah 4 laporan (mengikuti masa kalibrasi `01_mekanisme.md` §3).

Menu contoh di kelompok selain Kopi sengaja tanpa harga dan resep, untuk menunjukkan keadaan belum lengkap.

Takaran contoh hanya ada untuk kopi susu (`riset/`). Jenis usaha lain mulai kosong karena belum ada sumbernya. Pembacaan file, foto, dan catatan di prototipe adalah simulasi.

## Ringkasan

- Pemakaian pertama hanya mulus untuk satu orang: pemilik kedai kopi yang sudah memegang berkas kasir yang rapi. Jalur lain buntu di Setup 3.
- Beberapa layar mengubah "belum tahu" menjadi angka: bahan yang belum dihitung menjadi 0, nota kosong menjadi Rp0, resep yang belum diisi tetap punya modal.
- Hitungan stok hilang tanpa peringatan bila pengguna keluar di tengah.
- Hasil minus dan hasil "semua pas" belum punya tampilan sendiri.
- 55 kondisi dijalankan; 10 masalah teratas diperiksa ulang (lihat "Cara uji").
- Tidak ada teks keluar layar di lebar 320, 360, dan 430 dengan huruf biasa.

**Cara membaca bukti.** *Terbukti*: dijalankan di browser. *Dari kode*: dibaca di prototipe, tidak dijalankan. *Dugaan*: belum ada bukti. Prototipe memang memakai data contoh tetap, jadi sebagian temuan berarti "keadaan ini belum dirancang", bukan "aplikasi salah hitung".

## Cara uji

- Data contoh diganti (menu, bahan, daftar hitung), tombol ditekan lewat skrip, lalu luapan, teks terpotong, dan angka aneh diukur. Sebagian dipotret.
- Prototipe berubah selama audit. Temuan 1, 3, 4, 5, 7, 8, 9, 13, dan 14 diulang di versi 23 Des pukul 18.11 dan masih terjadi (untuk nomor 5, yang diulang bagian judul resepnya). Temuan lain berasal dari salinan pukul 17.54.
- Peta Rapor Menu sudah diganti menjadi balon, jadi tumpukan nama pada peta lama tidak dicatat. Balon yang baru **belum** diuji di sini.

## Pemakaian pertama: jalur input data

### Yang dibutuhkan supaya Kloply bisa menghitung

Menurut rumus di `01_mekanisme.md` §2, selisih **satu bahan** butuh lima hal:

1. stok awal;
2. belanja selama periode;
3. stok akhir;
4. jumlah terjual per menu yang memakai bahan itu;
5. takaran bahan itu per porsi (ditambah hasil bersih bila ada sisa potongan).

Harga per kemasan baru dibutuhkan untuk mengubah selisih menjadi rupiah. Jadi pengguna tidak perlu mengisi semua menu di hari pertama.

**Usulan isian minimal [D] (perlu disetujui pemilik):** satu menu paling laris dan satu bahan utamanya. Karena bahan itu bisa dipakai menu lain, layar wajib menyebut menu mana yang belum punya resep. Selama masih ada, selisihnya ditulis "belum lengkap".

### Telusur layar demi layar

| Layar | Yang diketuk atau diketik | Yang terjadi sekarang |
|---|---|---|
| Pembuka, Perkenalan | 1–2 ketukan | Lancar |
| Masuk | Email/nomor HP, Google, atau "Lanjut tanpa akun" | "abc" dan "081" diterima: "Kode masuk dikirim ke abc". Tidak ada kolom untuk mengisi kode. Jalan yang benar-benar tersambung: Google dan tanpa akun |
| Setup 1 | Jenis usaha, nama usaha, jam hitung | Nama kosong, "Jenis lain" kosong, dan jam "99.99" lolos. Nama dan jam yang diisi tidak terbawa ke layar berikutnya |
| Setup 2 | Cari kasir atau pilih 1 dari 4 cara | Kolom cari tidak menyaring. Semua pilihan menuju layar berkas yang sama |
| Setup 3 | "Baca file ini" | **Buntu tanpa berkas.** Tidak ada "nanti saja". "Pilih file lain" tidak bereaksi |
| Setup 4 | Cocok, Ubah, Abaikan | "Ubah" tidak bereaksi. "Cocok" tidak bisa diurungkan |
| Setup 5 | Takaran +/− | Selalu "Resep kopi susu gula aren", juga untuk bakeri. Hanya satu resep |
| Setup 6 | Harga per kemasan | Kolom dikosongkan, keterangan tetap "Rp18,5 per ml" |
| Aha | Membaca hasil | Lima menu punya modal, padahal baru satu resep yang diisi. Angkanya tidak ikut berubah saat takaran diubah |
| Beranda | Membaca laporan | Langsung berisi Rp412.000 dan tren 6 minggu, padahal stok belum pernah dihitung |
| Hitung | Jumlah per bahan | Tidak ada pembeda antara hitungan pertama (stok awal) dan berikutnya |

### Jalur 1: tidak punya data sama sekali

| Yang dimiliki | Yang diminta Kloply sekarang | Isian minimal supaya bisa mulai | Yang rusak | Perbaikan terkecil [D] |
|---|---|---|---|---|
| Tanpa kasir, masih ingat kira-kira yang terjual | Berkas penjualan | Nama menu paling laris; jumlah terjual dicatat mulai malam ini | Pilihan "Tanpa kasir" membuka layar berkas (terbukti) | "Tanpa kasir" membuka daftar menu dengan tombol − dan +, sesuai `01_mekanisme.md` §5 |
| Tanpa catatan penjualan apa pun | Berkas penjualan | Hitung 1–5 bahan malam ini, catat belanja, hitung lagi | Tidak ada jalan melewati Setup 3 | Tombol "Nanti saja, mulai dari hitung stok". Hasil pertamanya "terpakai", belum "selisih" |
| Tanpa resep tertulis | Takaran satu menu | Takaran bahan utama saja, ditimbang sekali | Tombol "Timbang sekali" tidak punya lanjutan (dari kode) | Izinkan takaran kosong dengan label "belum diisi". Jangan memakai angka contoh sebagai hasil |
| Tidak tahu harga beli | Harga 4 bahan | Boleh kosong; selisih tampil dalam satuan bahan | Kosong tidak dikenali | Tulis "Isi harga untuk melihat rupiahnya" |

Jangan meminta pengguna menebak penjualan 7 hari ke belakang. Tebakan itu akan menjadi angka "seharusnya" dan membuat selisihnya tidak bisa dipercaya.

### Jalur 2: punya data dari aplikasi kasir

Nama kolom di bawah adalah contoh umum. **Semua angka dan baris contoh adalah buatan**, bukan data sumber. Dasar bentuk berkas: catatan lokal pemilik tentang ekspor kasir (dokumentasi publik, bukan berkas asli yang kami keluarkan sendiri).

**Kolom**

| Peran | Kolom | Bila tidak ada |
|---|---|---|
| Wajib | Nama menu, jumlah terjual | Tidak bisa dihitung; minta pengguna menunjuk kolomnya |
| Wajib, boleh diisi pengguna | Periode (tanggal awal dan akhir) | Tanyakan sekali |
| Perlu untuk memotong di jam hitung | Jam transaksi | Jangan memotong; minta tanggalnya disamakan dengan periode hitung |
| Sering ada | Nomor struk, varian, tambahan, harga, diskon, pajak, total, kategori, status pengembalian | Jalan terus |
| Tidak perlu | Nama dan email pelanggan, nama kasir | Dibuang sebelum disimpan [D] |

**Bentuk A: laporan per transaksi** (satu baris = satu menu di satu struk)

| No Struk | Tanggal | Jam | Nama Produk | Varian | Jumlah | Harga | Status |
|---|---|---|---|---|---|---|---|
| 0412 | 18/12/2026 | 19.05 | Es Kopi Susu Aren | Besar | 2 | 22.000 | Lunas |
| 0412 | 18/12/2026 | 19.05 | Es Kopi Susu Aren | Besar | 1 | 22.000 | Lunas |
| 0413 | 18/12/2026 | 19.11 | Cafe Latte | Panas | 1 | 25.000 | Lunas |
| 0409 | 18/12/2026 | 19.20 | Cafe Latte | Panas | 1 | 25.000 | Dikembalikan |
| 0431 | 18/12/2026 | 22.14 | Americano | Dingin | 1 | 18.000 | Lunas |

Cara memetakan: jumlahkan per menu dan varian. Baris 1 dan 2 bisa sama-sama sah, jadi **jangan dibuang hanya karena mirip**. Baris 4 dipisah, lalu tanyakan sekali apakah minumannya sudah dibuat. Baris 5 masuk periode berikutnya bila lewat jam hitung.

**Bentuk B: ringkasan per menu** (satu baris = satu menu untuk seluruh periode)

| Laporan Penjualan Produk | | | |
|---|---|---|---|
| Tanggal: 12/12/2026 – 18/12/2026 | | | |
| **Produk** | **Jumlah** | **Jumlah Refund** | **Total** |
| Es Kopi Susu Aren | 312 | 3 | 6.240.000 |
| Cafe Latte | 148 | 0 | 3.700.000 |
| Grand Total | 460 | 3 | 9.940.000 |

Cara memetakan: lewati baris judul, baca periode dari atas tabel, pakai "Jumlah", dan **buang baris Grand Total**. Bila ikut terhitung, penjualan menjadi dua kali lipat (perkiraan). Tidak ada jam, jadi tidak bisa dipotong. Apakah "Jumlah" sudah dikurangi refund: **belum ada bukti**, tanyakan sekali.

**Bentuk C: pemisah dan format angka berbeda**

```
Tanggal;Menu;Qty;Subtotal
18-12-2026;KOPI PANDAN ICE;3;84.000,00
18-12-2026;ROTI BAKAR COKLAT;1;18000.00
18-12-2026;BIAYA LAYANAN;1;5.000,00
```

Cara memetakan: kenali koma, titik koma, tab, dan garis tegak. Tentukan arti titik dan koma dari seluruh kolom, bukan per baris; bila bercampur seperti contoh ini, tanyakan. Baris biaya ditawarkan "Abaikan".

**Per cara datang**

| Yang dimiliki | Yang diminta Kloply sekarang | Isian minimal | Yang rusak atau belum ada | Perbaikan terkecil [D] |
|---|---|---|---|---|
| CSV atau XLSX per transaksi | "Baca file ini" | 1 berkas, lalu cocokkan menu | Baris kembar langsung disebut "12 baris ganda" dan dibuang; ini bisa membuang penjualan sah | Buang hanya bila berkas atau tanggalnya sudah pernah masuk |
| Ringkasan per menu | Sama | 1 berkas + periode | Langkah "Memotong di jam hitung" selalu tampil, padahal tidak ada jam | Ganti: "Laporan ini tidak mencatat jam. Pastikan tanggalnya sama dengan periode hitungmu." |
| XLS lama atau ZIP | Setup 2 hanya menyebut CSV atau XLSX | 1 berkas | Belum disebut | Terima juga, atau tolak dengan petunjuk mengekspor ulang |
| PDF | Tidak disebut | Ketik 5 menu terlaris dari PDF | Tidak ada pesan apa pun. Pembacaan PDF belum ada di mekanisme | "PDF belum bisa dibaca. Pilih ekspor Excel atau CSV, atau ketik 5 menu terlaris." |
| Tangkapan layar | Pilihan "Foto layar" | Foto + periode | Membuka layar berkas CSV (terbukti) | Buka galeri, lalu tampilkan hasil baca untuk dikonfirmasi per baris |
| Berkas di WhatsApp atau email | "Ketuk Bagikan lalu pilih Kloply" | Buka berkas, bagikan ke Kloply | Petunjuk hanya menyebut aplikasi kasir. Jenis berkas yang benar-benar dikirim: belum ada bukti, perlu diuji di HP | Tambah "Berkas ada di WhatsApp? Buka, ketuk Bagikan, pilih Kloply." |
| Dua kasir sekaligus | Satu pilihan, satu berkas | 1 berkas per kasir, periode sama | Tidak ada "tambah sumber lain". Belum jelas apakah penjualan pada tanggal yang sama dijumlahkan atau dianggap ganda | Setelah berhasil: "Tambah laporan dari kasir lain". Beda sumber dijumlahkan; sumber dan tanggal sama tidak dihitung dua kali |

### Jalur 3: punya data sendiri

| Yang dimiliki | Yang diminta Kloply sekarang | Isian minimal | Yang rusak | Perbaikan terkecil [D] |
|---|---|---|---|---|
| Excel atau Google Sheets buatan sendiri | "Kasir lain atau format umum" | Kolom nama menu dan jumlah | Tabel melebar (tanggal ke samping) belum dirancang | Tampilkan 3 baris pertama, minta tunjuk kolom nama dan jumlah. Sediakan contoh tabel 2 kolom |
| Buku tulis | Tidak ada pilihannya | Total per menu untuk satu periode | Harus memilih "Tanpa kasir", lalu buntu | Satu kotak jumlah per menu, dengan pilihan "per hari" atau "total seminggu" |
| Foto nota belanja | Tidak ada di Setup | Bahan, jumlah kemasan, total | Tombol foto nota tidak ada di Belanja cepat | Foto disimpan sebagai bukti, angka tetap diketik (`01_mekanisme.md` §5–6) |
| Catatan WhatsApp | Tidak disebut | Teks seperti di bawah | Tidak ada kolom tempel | Kolom "Tempel catatan", satu menu per baris, lalu konfirmasi |

Contoh catatan WhatsApp (buatan):

```
Jumat 18/12
kopsu aren 41
latte 18, americano 12
roti bakar 9 (1 buat anak2)
```

Baris terakhir menunjukkan kenapa hasil baca harus dikonfirmasi: satu porsi mungkin makan karyawan, bukan penjualan.

### Jalur 4: campuran dan terputus

| Keadaan | Yang diminta Kloply sekarang | Isian minimal | Yang rusak | Perbaikan terkecil [D] |
|---|---|---|---|---|
| Penjualan ada, resep tidak | Satu resep contoh | Takaran satu bahan pada menu terlaris | Aha tetap menampilkan modal lima menu (terbukti) | Menu tanpa resep ditulis "belum ada resep". Sementara itu tampilkan belanja dibanding omzet (`01_mekanisme.md` §11) |
| Resep ada, harga bahan tidak | Harga 4 bahan | Tidak ada; boleh menyusul | Harga kosong tetap dianggap terisi | Selisih dalam liter, kilogram, atau butir dulu |
| Berhenti di tengah Setup, kembali besok | Tidak ada tanda | Tidak ada; lanjut dari langkah terakhir | Tidak ada ajakan melanjutkan di Beranda maupun Beranda kosong (terbukti) | Simpan tiap langkah. Di Beranda: "Lanjutkan persiapan, langkah 4 dari 6" |
| Salah pilih jenis usaha | Tidak ada jalan ubah selain tombol kembali | 1 ketukan | "Bisa kamu ubah nanti" dijanjikan, tetapi barisnya tidak ada di Lainnya | Tambah "Jenis usaha" di Lainnya. Mengganti jenis tidak menghapus resep yang sudah diisi |

## Temuan, diurutkan menurut dampak

| No | Kondisi | Layar | Yang terjadi | Bukti | Dampak | Perbaikan terkecil |
|---|---|---|---|---|---|---|
| 1 | Pilih "Tanpa kasir" atau "Foto layar" | Setup 2 ke 3 | Keduanya membuka layar berkas CSV | Terbukti | Buntu | Arahkan tiap pilihan ke layarnya sendiri |
| 2 | Tidak punya berkas; berkas rusak, kosong, PDF, atau tanpa kolom jumlah | Setup 3 | "Pilih file lain" tidak bereaksi, tidak ada "nanti saja", tidak ada pesan gagal baca. Satu-satunya masalah yang dirancang adalah memilih kolom | Terbukti (tombol); dari kode (pesan gagal) | Buntu | Tambah "Nanti saja" dan satu layar gagal: sebabnya, pilih berkas lain, ketik manual |
| 3 | Bahan dilewati saat menghitung | Hitung, Kirim | Ketuk "Lanjut" 7 kali tanpa mengisi: semua terkirim sebagai 0, tanpa peringatan | Terbukti | Salah | Bedakan "belum dihitung" dari 0. Di layar Kirim: "3 bahan belum dihitung" |
| 4 | Keluar di tengah hitungan | Hitung | Isian hilang dan mulai dari awal, tanpa pertanyaan | Terbukti | Salah | Simpan tiap angka. Saat kembali: "Lanjutkan hitungan" |
| 5 | Bakeri, warung, resto, atau jenis lain | Setup 5, Aha | Resep kopi susu untuk semua jenis; modal tampil untuk menu yang resepnya belum pernah diisi | Terbukti | Salah | Judul dan bahan mengikuti menu terlaris pengguna. Tanpa resep: "belum ada resep" |
| 6 | Pengguna baru selesai Setup | Aha ke Beranda | Langsung melihat Rp412.000, "turun Rp76.000", dan tren 6 minggu | Terbukti | Salah | Arahkan ke keadaan "Hitungan pertama malam ini". Tren muncul setelah 3 periode [D] |
| 7 | Harga jual di bawah modal | Rapor Menu, simulasi | Untung −Rp6.000, dinaikkan Rp5.000, muncul "batas aman 3720 porsi" dan "total untung tidak turun". Penggeser berhenti di Rp5.000, padahal butuh Rp12.315 untuk setara rata-rata | Terbukti | Salah | Bila untung ≤ 0, sembunyikan batas aman. Tulis "Setiap porsi masih rugi Rp1.000". Batas penggeser mengikuti kebutuhan |
| 8 | Stok terpakai lebih sedikit dari seharusnya | Beranda | "Bahan bocor terbesar", "Rp-120.000", "Lebih -6,5 L"; bilah takar 250% | Terbukti | Salah | Judul "Perlu dicek", teks "Kurang 6,5 L dari seharusnya", dan kemungkinan salah catat dari `01_mekanisme.md` §8 |
| 9 | Total nota kosong, atau kelebihan satu nol | Belanja cepat | Kosong tersimpan sebagai Rp0. Rp3.900.000 hanya memunculkan "naik 1021%" lalu boleh disimpan. "Rp390.000,00" terbaca 39 juta | Terbukti | Salah | Kosong tidak bisa disimpan. Bila 3 kali harga lama: "Maksudnya Rp390.000?" [D]. Abaikan ",00" |
| 10 | Laporan ringkas, baris total, refund, baris kembar | Setup 3 | Selalu memotong di jam hitung dan membuang "baris ganda" | Dari kode | Salah | Ikuti pemetaan Bentuk A–C di atas |
| 11 | Ketuk + pada belanja | Belanja cepat | Total diganti otomatis dengan harga lama ditambah 12%, menimpa yang sudah diketik | Terbukti | Salah | Jangan mengubah total yang sudah diketik |
| 12 | Semua bahan pas | Beranda | Masih ada "Bahan bocor terbesar" berisi tiga kartu Rp0 | Terbukti | Bingung | Satu kartu: "Semua bahan pas minggu ini" |
| 13 | Harga jual 0 atau belum diisi | Menu | "modal Rp9.405 (Infinity%)" | Terbukti | Salah | Tulis "harga jual belum diisi" |
| 14 | "Cocok" diketuk berkali-kali | Setup 4 | Penghitung menjadi "84 dari 52 cocok" | Terbukti | Salah | Setelah diketuk, ganti tombolnya dengan "Urungkan" |
| 15 | Angka 3 digit + pecahan, lebar 320 atau huruf 130% | Hitung | 123,75 tampil terpotong menjadi "12 + ¾" | Terbukti | Salah | Pecahan dan satuan turun ke baris bawah; angka tidak boleh terpotong |
| 16 | Hitungan nol penjualan, 1 menu, atau semua menu sama | Rapor Menu | 1 menu langsung disebut "Andalan". Semua sama: tujuh-tujuhnya "Andalan" dan "di perbatasan". Nol penjualan: rata-rata "RpNaN" di salinan awal; versi baru sudah mencegah pembagian nol (dari kode) | Terbukti | Salah | Jangan memberi label bila tidak ada penjualan atau menu kurang dari 3 [D]. Semua sama: "Belum ada beda yang jelas" |
| 17 | Mengetik 1.500 | Hitung | Terbaca 1,5 | Terbukti | Salah | Titik diikuti tiga angka dibaca ribuan; tampilkan hasil bacanya |
| 18 | Mengetik −5 atau huruf | Hitung | −5 menjadi 0, huruf diabaikan, tanpa penjelasan | Terbukti | Bingung | "Jumlah tidak bisa kurang dari 0" |
| 19 | Catat terbuang atau belanja bahan lain | Catat | Hanya 4 pilihan, tanpa cari atau "bahan lain". Minimal 1 kemasan, tidak bisa setengah | Terbukti | Buntu | Tambah "Bahan lain" dan pecahan ¼ ½ ¾ |
| 20 | Makan karyawan dicatat | Catat | Pesannya "Terbuang dicatat", padahal ini dikeluarkan dari biaya | Terbukti | Salah | Pesan mengikuti jenis catatan |
| 21 | Masa coba selesai, lebih dari 15 bahan | Hitung, Beranda | Tidak ada tanda perubahan paket atau bahan mana yang tetap dipantau | Terbukti (tanpa tanda); dugaan (dampaknya) | Bingung | Pengguna memilih 15 bahan; sisanya "disimpan, tidak dipantau". Perlu keputusan pemilik |
| 22 | Link hitung tanpa akun | Lainnya, Hitung | Layar Masuk mengatakan akun dipakai untuk link, tetapi link bisa dibuat saat "Belum masuk" | Terbukti | Bingung | Samakan salah satunya. Perlu keputusan pemilik |
| 23 | Link kedaluwarsa, dibuka dua orang, atau perlu dibatalkan | Link hitung | Belum ada layarnya. Karyawan juga tidak diberi tahu bahwa link harus terbuka sekali saat ada sinyal | Dari kode | Buntu | Satu layar "Link sudah tidak berlaku, minta yang baru" dan baris "Link aktif · Batalkan" |
| 24 | Karyawan selesai mengirim | Link hitung | "Selesai" membawa ke layar pembuka aplikasi | Terbukti | Bingung | Tetap di "Terima kasih, boleh ditutup" |
| 25 | Kembali dari layar Kirim | Hitung | Isian masih ada, tetapi daftar tidak bisa diketuk; koreksi bahan pertama butuh mundur satu per satu | Terbukti (kembali); dari kode (daftar) | Bingung | Baris di layar Kirim bisa diketuk |
| 26 | Buka 24 jam atau tutup lewat tengah malam | Setup 1, Setup 3 | "Biasanya setelah tutup" tidak berlaku; jam bebas diketik, "99.99" lolos | Terbukti (99.99); dari kode | Bingung | Pemilih jam. "Pilih jam paling sepi, dan selalu di jam yang sama" |
| 27 | Stok di dua tempat | Hitung | Satu bahan hanya punya satu lokasi, jadi stok gudang bisa terlewat | Dari kode | Salah | Bahan boleh ada di beberapa lokasi; jumlahnya digabung |
| 28 | 200 bahan | Hitung | Daftar tetap ringkas dan bisa dicari, tetapi judul masih "15 bahan · 7 menit". Hasil cari kosong tanpa pesan; mengetik tanda kutip menghapus isi pencarian | Terbukti | Bingung | Jumlah mengikuti data. "Tidak ada bahan bernama …" |
| 29 | 0 menu | Menu, Aha | Daftar kosong tanpa penjelasan; kartu Rapor tetap berkata kopi susu laris | Terbukti | Bingung | "Belum ada menu" dengan tombol "Tambah menu" |
| 30 | Pindah kelompok menu | Menu | Memilih "Makanan" tetap menampilkan daftar kopi | Terbukti | Salah | Saring daftar; kelompok kosong diberi penjelasan |
| 31 | Angka antar layar tidak cocok | Setup 3, 4, Aha | 49 cocok lalu 34 dari 52; 412 terjual lalu 312 gelas | Terbukti | Bingung | Pakai satu sumber data contoh |
| 32 | Belum masuk, tetapi ada cadangan | Lainnya | "Data hanya di HP ini" bersama "Cadangan terakhir 18 Des" | Terbukti | Bingung | Bila belum masuk: "Belum aktif" |
| 33 | Isi catatan kosong, tab Belanja | Catat | Pesannya tentang bahan terbuang | Terbukti | Rapi | Pesan sendiri untuk Belanja |
| 34 | Pembaca layar | Setup 2 | Pilihan kasir yang aktif hanya ditandai garis, tidak dibacakan | Dari kode | Bingung | Tambah status terpilih seperti pilihan paket |
| 35 | Huruf 200% | Paket, Lainnya, Detail | Tabel paket dan pilihan mode terpotong. Tombol bayar beserta keterangannya menutup sekitar 40% layar (perkiraan) | Terbukti | Rapi | Di huruf besar, tombol ikut tergulir dan tabel menjadi daftar |

## Delapan profil pengguna

**Semua profil rekaan**, dipakai untuk menguji alur, bukan data pengguna. Alurnya disusun dari hasil uji di atas.

| Profil (rekaan) | Titik berhenti | Pertanyaan yang tidak terjawab |
|---|---|---|
| Kedai kopi, ada berkas per transaksi | Bisa sampai Beranda | "Kenapa sudah ada Rp412.000? Aku belum menghitung." (6) |
| Warung makan, buku tulis | Setup 3 (1, 2) | "Aku tidak punya file. Lalu bagaimana?" |
| Bakeri, produksi borongan | Setup 5 (5) | "Satu adonan jadi 40 roti, diisi di mana?" |
| Kafe dan makanan, dua kasir | Setelah berkas pertama | "Laporan pesan antar dimasukkan ke mana?" |
| Angkringan, sendirian, tutup pukul 02.00 | Setup 1–3 (1, 26) | "Pukul 02.00 itu masuk hari yang mana?" |
| Kedai dengan karyawan bergantian | Link (22, 23) | "Dua orang membuka link yang sama, hitungan siapa yang dipakai?" |
| Resto, 97 bahan, gudang terpisah | Hitung (27, 28) | "Beras di gudang dihitung juga?" |
| Pemilik terburu-buru, HP 320, huruf besar | Hitung (3, 4, 15) | "Tadi ada telepon, hitunganku ke mana?" |

## Yang sudah lolos

- Lebar 320, 360, dan 430 dengan huruf biasa di 24 layar: tidak ada teks keluar atau terpotong yang terdeteksi.
- Huruf 130% di 23 layar pada lebar 360: tidak ada luapan yang terdeteksi, kecuali angka 3 digit di Hitung (temuan 15). Pada lebar 320, tabel paket juga terpotong.
- Nama bahan sangat panjang dan rupiah miliaran di Beranda.
- Koma desimal (1,5) dan titik desimal (2.5) di Hitung.
- Peringatan angka lebih dari 3 kali hitungan lalu.
- Tombol kirim ditekan dua kali: hanya satu pengiriman.
- Hitungan saat luring: pesannya jelas dan tidak meminta mengisi ulang.
- Nama panggilan kosong: memakai "Penghitung".
- Alur berjalan dengan "Kurangi animasi" aktif.
- Kata "pencurian" tidak muncul di layar yang diuji, dan hasil tetap per bahan.

## Aturan yang diusulkan

Semua **[D] (perlu disetujui pemilik)**. Ambang angkanya keputusan desain, bukan standar.

1. **Kosong bukan nol.** Yang belum diisi ditulis "belum dihitung", "belum ada resep", atau "harga belum diisi", dan tidak ikut dihitung.
2. **Setiap langkah persiapan bisa dilewati** dan dilanjutkan nanti dari tempat yang sama.
3. **Setiap pilihan cara input punya layarnya sendiri:** berkas, ketik per menu, tempel catatan, foto.
4. **Setiap angka tersimpan saat diketik.** Keluar tidak pernah menghapus pekerjaan.
5. **Batas tampilan menurut jumlah data:**

   | Data | 0 | 1–2 | 3–20 | Lebih dari 20 |
   |---|---|---|---|---|
   | Menu di Rapor | Ajakan menambah menu | Angka saja, tanpa label | Penuh | Peta 10 teratas, sisanya di daftar |
   | Bahan di Beranda | Ajakan menghitung | Tanpa kartu geser | 3 kartu + 5 baris | Sama + "Lihat semua" dan cari |
   | Periode di tren | Tidak tampil | Angka saja | Garis | Garis; periode bolong terputus, tidak disambung |

6. **Tidak ada kesimpulan dari data yang tidak lengkap.** Layar menyebut apa yang kurang.
7. **Hasil minus memakai kata "kurang dari seharusnya"**, bukan tanda minus dan bukan kata "bocor".
8. **Angka yang janggal ditanyakan dengan tebakan perbaikannya**, misalnya "Maksudnya 1,5 L?". Pengguna tetap boleh menyimpan.
9. **Berkas gagal dibaca selalu punya tiga jalan:** pilih berkas lain, ketik manual, nanti saja.
10. **Duplikat dinilai dari sumber dan tanggal**, bukan dari kemiripan baris.
11. **Satuan selalu tampil bersama angka**, dan pergantian g ke kg atau ml ke L memakai pilihan, bukan ketikan.
12. **Persen tidak ditampilkan** bila pembaginya 0.

## Perlu keputusan pemilik

- Setelah masa coba, siapa yang memilih 15 bahan yang tetap dipantau?
- ~~Apakah link hitung wajib akun?~~ Tidak (pemilik, 24 Des 2026).
- ~~Bila dua orang mengisi link yang sama, hitungan mana yang dipakai?~~ Keduanya ditampilkan, pemilik yang memilih (pemilik, 24 Des 2026).
- Apakah menempel catatan WhatsApp masuk versi pertama?
- Bagaimana bakeri mengisi resep per adonan? Konsepnya ada di `01_mekanisme.md` §4, layarnya belum.

## Yang tidak bisa diuji

| Kondisi | Alasan |
|---|---|
| Membaca CSV, XLSX, ZIP, PDF, atau foto sungguhan | Prototipe tidak punya pembaca berkas |
| Berbagi dari WhatsApp atau email di Android | Perlu aplikasi asli dan HP |
| Harga berubah di tengah periode, satuan tertukar, periode bolong | Hitungan di prototipe tetap; tidak ada data masukannya |
| Ganti HP, pemulihan cadangan, izin ditolak, memori penuh, jam HP salah | Belum ada layar atau fungsinya |
| Link gagal kirim di tengah dan link kedaluwarsa | Belum ada layarnya |
| TalkBack | Hanya dibaca dari kode |
| Mode gelap | Hanya satu layar dipotret (Paket); kontras tidak diukur |
| Huruf besar sistem Android | Ditiru dengan memperbesar huruf di browser; hasil di HP bisa berbeda |
| Balon Rapor Menu yang baru | Dibuat saat audit berjalan |
| Perilaku pengguna sungguhan | Perlu uji dengan pemilik usaha |
