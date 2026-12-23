# Kloply: listing Play Store (ID + EN)

Status: **v0.1, 19 Des 2026**. Draf siap uji. Jumlah karakter dihitung dengan skrip (spasi dan tanda baca ikut dihitung).

## 0. Aturan yang berlaku

**Bersumber (kebijakan Google Play, diakses 19 Des 2026):**
- Judul ≤30 karakter; tanpa emoji, tanpa kapital semua, tanpa simbol berulang. [Play-meta]
- Judul, ikon, nama developer tidak boleh memuat performa/peringkat toko, harga/promo, atau program Google Play: "#1", "Best of Play", "Popular", "10% off", "Editor's choice". Kata "Free" dan "No Ads" di judul juga disarankan dihindari. [Play-meta, Play-best]
- Deskripsi singkat ≤80 karakter: inti fungsi + manfaat terbesar, tanpa harga, promo, peringkat. [Play-best]
- Deskripsi panjang ≤4.000 karakter, bahasa alami, tidak mengulang deskripsi singkat kata per kata, tanpa daftar kata kunci, tanpa testimoni anonim, **tanpa membandingkan dengan aplikasi lain**. [Play-meta, Play-best]
- Screenshot: menampilkan pengalaman nyata di aplikasi, teks minim, versi terpisah per bahasa, tanpa teks peringkat/penghargaan/harga/promo. [Play-best]
- Nama atau logo merek lain tanpa izin dilarang. [Play-meta]

**Keputusan Kloply:**
- Tanpa janji angka penghematan ("hemat Rp2 juta/bulan", "kurangi bocor 50%"). Belum ada data pengguna. [K]
- Tanpa kata terlarang (00_panduan_gaya §9) dan tanpa nada menuduh, termasuk "siapa yang ambil".
- **Nama Moka, Majoo, ESB, Pawoon, Qasir tidak muncul di judul, deskripsi singkat, dan screenshot.** Di deskripsi panjang hanya boleh sebagai pernyataan kecocokan file, setelah impor tiap kasir terbukti jalan dengan file asli (lihat §5). Ini mengubah judul screenshot #5 di 00_konsep.
- Sapaan "kamu", sama dengan aplikasi.

## 1. Judul aplikasi

| Bahasa | Teks | Karakter |
|---|---|---|
| ID | **Kloply: Cek Selisih Stok Kafe** | 27 |
| EN | **Kloply: Cafe Stock Variance** | 25 |

Catatan EN: di UI berbahasa Inggris dipakai "gap"; di judul toko dipakai "variance" karena istilah itu yang dicari pengelola F&B berbahasa Inggris (*actual vs theoretical variance*). [K]

## 2. Deskripsi singkat

| Bahasa | Teks | Karakter |
|---|---|---|
| **ID (dipakai)** | **Cek selisih stok kafe tiap minggu: bahan apa yang hilang, berapa rupiahnya** | 74 |
| ID (cadangan A/B) | Lihat rupiah bahan yang hilang tiap minggu, dari laporan kasir dan hitung stok | 78 |
| **EN (dipakai)** | **See which ingredients go missing each week, in money, from your POS report** | 74 |

Alasan versi ID: memuat frasa pencarian "selisih stok kafe" di depan, lalu janji produk (bahan apa + berapa rupiah) tanpa klaim hemat. Versi cadangan untuk uji A/B di Play Console (*store listing experiments*). Draf yang ditolak karena >80 karakter ada di §7.

## 3. Deskripsi panjang (ID)

```
Ramai terus, tapi kok uangnya nggak ada?

Aplikasi kasir menghitung omzet. Kloply menghitung bahan yang hilang.

Kloply membandingkan dua angka untuk setiap bahan:
• Seharusnya terpakai: porsi terjual dari laporan kasir × resep
• Sebenarnya terpakai: stok awal + belanja − stok akhir

Selisihnya ditampilkan dalam rupiah, per bahan, lengkap dengan kemungkinan sebabnya. Misalnya: takaran resep beda dengan kebiasaan dapur, ada bahan basi yang belum dicatat, atau belanja tercatat dua kali.

APA YANG BISA DILAKUKAN KLOP
• Membaca file laporan penjualan (CSV/XLSX) dari aplikasi kasirmu, atau rekap tutup toko yang kamu isi sendiri
• Mencocokkan nama menu sekali, lalu mengingatnya
• Resep contoh untuk kafe dan resto, tinggal kamu sesuaikan
• Hitung stok di HP: Kloply memilih bahan termahal dulu, jadi tidak perlu menghitung semuanya tiap minggu
• Catat belanja dan bahan terbuang (basi, tumpah, gagal) dengan beberapa ketuk
• Status per bahan: Aman, Perhatikan, Cek
• Kartu ringkasan mingguan untuk dikirim lewat WhatsApp, ada versi untuk tim tanpa angka omzet

ADIL UNTUK TIM
Kloply menampilkan selisih per bahan, bukan per orang. Setiap angka punya jejak: dicatat siapa, kapan, dari mana. Selisih adalah petunjuk untuk diperiksa, bukan bukti untuk memotong gaji.

JUJUR SOAL ANGKA
• Empat periode pertama adalah masa kalibrasi: Kloply mempelajari angka normal usahamu sendiri sebelum memberi status Cek
• Rumus bisa diketuk dan dilihat
• Laporan menyebut berapa persen biaya bahan yang ikut dihitung

TETAP JALAN TANPA INTERNET
Data tersimpan di HP. Masuk dengan akun kalau mau cadangan atau dipakai bersama kepala cabang. Tidak perlu KTP atau rekening untuk mulai.

PAKET
• Gratis: 1 outlet, 15 bahan pantauan, semua fungsi cek selisih
• Pro: bahan tanpa batas, link hitung untuk karyawan, Rapor Menu
• Usaha: sampai 3 outlet
Pro bisa dicoba 14 hari.

Kloply tidak menggantikan aplikasi kasirmu. Tetap pakai kasir yang sekarang; Kloply membaca laporannya.

Cocok untuk kafe, kedai kopi, warung makan, dan resto kecil dengan 1–3 outlet.
```

Catatan:
- Kalimat pembuka memakai "nggak" sebagai kutipan suara pemilik (pemicu unduh di 00_konsep §4). Ini satu-satunya ragam cakap di listing; di UI tidak dipakai. [K]
- Daftar fitur hanya berisi yang ada di MVP (02_rancangan_produk §3). **Rapor Menu ada di "Versi berikutnya"**: hapus baris itu dari Paket bila Rapor Menu belum rilis. [K]
- "WhatsApp" ditulis penuh di listing (nama produk pihak ketiga yang menyebut fungsi berbagi, bukan perbandingan). Logo WhatsApp tidak dipakai. [K]
- Kata kunci yang terselip secara alami: *selisih stok, stok bahan, hitung stok, resep, HPP (lihat versi alternatif), bahan terbuang, laporan kasir, kafe, kedai kopi, resto, outlet, omzet*.

Tambahan opsional (pakai bila HPP perlu masuk pencarian): ganti baris resep menjadi
`• Resep contoh dan modal per porsi (HPP) untuk kafe dan resto, tinggal kamu sesuaikan`.

## 4. Deskripsi panjang (EN)

```
Busy every day, but where did the money go?

Your POS counts sales. Kloply counts the stock that went missing.

For each ingredient, Kloply compares two numbers:
• Should have used: servings sold from your POS report × recipe
• Actually used: opening stock + purchases − closing stock

The gap is shown in money, per ingredient, with possible causes. For example: the recipe portion differs from what the kitchen really uses, spoiled stock wasn't logged, or a purchase was entered twice.

WHAT KLOP DOES
• Reads sales report files (CSV/XLSX) exported from your POS, or an end-of-day recap you fill in yourself
• Matches menu names once and remembers them
• Sample recipes for cafes and small restaurants that you adjust
• Stock counts on your phone: Kloply starts with your costliest ingredients, so you don't count everything every week
• Log purchases and waste (spoiled, spilled, remade) in a few taps
• A status for each ingredient: OK, Watch, Check
• A weekly summary card to share on WhatsApp, with a team version that hides sales figures

FAIR TO YOUR TEAM
Kloply shows gaps per ingredient, not per person. Every number has a trail: who entered it, when, and from where. A gap is a lead to check, not proof to dock anyone's pay.

HONEST NUMBERS
• The first four periods are a learning period: Kloply learns what's normal for your place before showing any Check status
• Tap any number to see the formula
• Each report says what share of ingredient cost was counted

WORKS WITHOUT INTERNET
Data stays on your phone. Sign in if you want a backup or to share it with branch managers. No ID or bank details needed to start.

PLANS
• Free: 1 outlet, 15 tracked ingredients, every gap-checking feature
• Pro: unlimited ingredients, count links for staff, menu report card
• Business: up to 3 outlets
Try Pro for 14 days.

Kloply doesn't replace your POS. Keep using it; Kloply reads its reports.

Made for cafes, coffee shops, and small restaurants with 1–3 outlets. Amounts are shown in Indonesian rupiah.
```

Catatan EN: baris terakhir "Amounts are shown in Indonesian rupiah" wajib selama Kloply belum mendukung mata uang lain, agar listing akurat untuk pengguna luar negeri. [K; Play: listing harus mencerminkan fungsi nyata]

## 5. Nama merek kasir (opsional, deskripsi panjang saja)

Kalimat yang **boleh** ditambahkan setelah impor setiap kasir terbukti jalan dengan file ekspor asli:

- ID: `Bisa membaca file ekspor penjualan dari Moka, Majoo, ESB, Pawoon, dan Qasir. Kloply tidak berafiliasi dengan merek-merek tersebut.`
- EN: `Reads sales export files from Moka, Majoo, ESB, Pawoon, and Qasir. Kloply is not affiliated with these brands.`

Status: **belum pasti.** Play melarang perbandingan dengan aplikasi lain dan penggunaan merek yang menyesatkan; pernyataan kecocokan faktual + penafian kemungkinan besar aman, tetapi tidak ada contoh tertulis di halaman kebijakan yang dibaca. Putuskan setelah cek ulang kebijakan dan, bila ragu, hapus. Merek **tidak pernah** masuk judul, deskripsi singkat, atau screenshot. [K]

## 6. Teks headline screenshot

Aturan [K, dari Play-best "teks minim"]: ≤6 kata, satu baris di thumbnail bila bisa, maksimal dua baris; angka contoh di layar adalah data demo yang realistis dan **diberi label kecil "Contoh data"** di pojok bila angkanya mencolok. Tanpa harga, tanpa "gratis", tanpa "#1".

Urutan: 3 pertama paling penting (terlihat di hasil pencarian).

| # | Layar yang ditampilkan | Headline ID | Kata | Headline EN | Kata |
|---|---|---|---|---|---|
| 1 | Beranda: angka "Bahan hilang minggu ini" + batang seharusnya vs sebenarnya | **Bahan hilang minggu ini, dalam rupiah** | 6 | **See weekly stock loss in money** | 6 |
| 2 | Daftar 3 bahan bocor terbesar | **Tahu bahan mana yang bocor** | 5 | **Know which ingredient is leaking** | 5 |
| 3 | Detail bahan: kemungkinan sebab + label keyakinan + kalimat "bukan bukti" | **Petunjuk sebab, bukan tuduhan** | 4 | **Clues to the cause, not blame** | 6 |
| 4 | Layar hitung stok dengan tombol −/+ besar | **Cukup hitung bahan termahal** | 4 | **Count only your costliest ingredients** | 5 |
| 5 | Impor laporan: langkah "Membaca 412 baris…" + rekap manual | **Pakai laporan kasir atau rekap manual** | 6 | **Use your POS report or notes** | 6 |
| 6 | Kartu WA versi Pemilik & Tim | **Kirim ringkasan mingguan lewat WhatsApp** | 5 | **Share a weekly summary on WhatsApp** | 6 |
| 7 | Masa kalibrasi + rumus yang diketuk | **Angka bisa dicek, rumus terbuka** | 5 | **Every number shows its formula** | 5 |
| 8 | (setelah Rapor Menu rilis) Rapor Menu 4 label | **Menu laris belum tentu untung** | 5 | **Best sellers aren't always profitable** | 5 |

Hubungan dengan 5 judul pertanyaan di 00_konsep §3:
- Judul pertanyaan itu (10–13 kata) **terlalu panjang untuk thumbnail**. Pakai sebagai: grafis fitur (feature graphic), pembuka video promo, dan konten TikTok/Reels.
- #3 "Siapa yang harus ganti minus?" diubah menjadi "Petunjuk sebab, bukan tuduhan", karena teks screenshot tidak boleh terkesan mencari orang.
- #5 "Pakai Moka, Majoo, atau nota tulis tangan?" diubah karena nama merek lain tidak masuk screenshot.

## 7. Hitungan karakter (skrip)

Dihitung dengan `printf '%s' "teks" | wc -m` (karakter Unicode, spasi ikut).

| Teks | Karakter | Status |
|---|---|---|
| Kloply: Cek Selisih Stok Kafe | 27 | lolos (≤30) |
| Kloply: Cafe Stock Variance | 25 | lolos |
| Cek selisih stok kafe tiap minggu: bahan apa yang hilang, berapa rupiahnya | 74 | lolos (≤80) |
| Lihat rupiah bahan yang hilang tiap minggu, dari laporan kasir dan hitung stok | 78 | lolos |
| See which ingredients go missing each week, in money, from your POS report | 74 | lolos |
| Lihat berapa rupiah bahan hilang tiap minggu, dari laporan kasir dan hitung stok. | 81 | **ditolak** |
| Cek selisih stok kafe dalam rupiah: bahan apa yang hilang dan kemungkinan sebabnya | 82 | **ditolak** |
| See how much stock goes missing each week, from your POS report and a quick count | 81 | **ditolak** |

Deskripsi panjang: ID 2.034 karakter, EN 2.009 karakter (jauh di bawah batas 4.000); hitung ulang bila diubah.

## 8. Kata kunci yang wajar (riset belum ada)

Daftar ini **tebakan berbasis bahasa pengguna di ulasan pesaing** (riset/ulasan_kompetitor.md), belum diverifikasi dengan volume pencarian:
- Inti: selisih stok, hitung stok, stok bahan, stok opname kafe, bahan baku kafe
- Biaya: HPP, hitung HPP, modal per porsi, food cost
- Jenis usaha: kafe, kedai kopi, coffee shop, warung makan, resto
- Masalah: bahan hilang, stok minus, laporan kasir

Aturan: kata kunci masuk lewat kalimat alami, tidak diulang berderet, tidak ditaruh di daftar di akhir deskripsi. [Play-meta: keyword stuffing dilarang]

Langkah lanjut (belum dikerjakan): cek saran pencarian Play Store dan Google Trends untuk istilah di atas, lalu sesuaikan deskripsi singkat.
