# Kloply: listing Play Store (ID + EN)

Status: **v0.3, 26 Des 2026** (deskripsi singkat dan tiga istilah pencarian diubah menurut riset §8; "Masuk dengan Google" dihapus karena tombolnya belum ada). Setiap kalimat dan gambar dicocokkan dengan aplikasi yang dirakit (TOK-2 di `kebijakan/google_play.md`). Jumlah karakter dihitung dengan skrip (spasi dan tanda baca ikut dihitung).

**Rilis pertama memakai versi Inggris dan Indonesia.** Bahasa bawaan listing adalah Inggris, dan negara pertamanya Indonesia dan Amerika Serikat (keputusan pemilik, 26 Des 2026). Naskah EN di §4 harus dicocokkan lagi dengan aplikasinya sebelum dipasang.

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
| ID | **Kloply: Cek Selisih Stok Kafe** | 29 |
| EN | **Kloply: Cafe Stock Variance** | 27 |

Catatan EN: di UI berbahasa Inggris nanti dipakai "gap"; di judul toko dipakai "variance" karena istilah itu yang dicari pengelola F&B berbahasa Inggris (*actual vs theoretical variance*). [K]

## 2. Deskripsi singkat

| Bahasa | Teks | Karakter |
|---|---|---|
| **ID (dipakai)** | **Hitung stok bahan, lihat yang hilang dalam rupiah, dan cek HPP tiap menu** | 72 |
| ID (cadangan A/B) | Cek selisih stok kafe tiap minggu: bahan apa yang hilang, berapa rupiahnya | 74 |
| ID (cadangan A/B) | Lihat rupiah bahan yang hilang tiap minggu, dari laporan kasir dan hitung stok | 78 |
| EN (disimpan) | See which ingredients go missing each week, in money, from your POS report | 74 |

Versi ID disetujui pemilik, 26 Des 2026. Alasannya: judulnya sudah memuat "selisih stok kafe", jadi deskripsi singkat dipakai untuk dua kebutuhan lain yang memang dicari, yaitu hitung stok dan HPP (§8), lalu janji produknya (berapa rupiah) tanpa klaim hemat. HPP di sini adalah "Modal per porsi" di aplikasi. Versi cadangan untuk uji A/B di Play Console (*store listing experiments*). Draf yang ditolak karena >80 karakter ada di §7.

## 3. Deskripsi panjang (ID)

```
Ramai terus, tapi kok uangnya nggak ada?

Aplikasi kasir menghitung omzet. Kloply menghitung bahan yang hilang.

Kloply membandingkan dua angka untuk setiap bahan:
• Seharusnya terpakai: porsi terjual × resep
• Sebenarnya terpakai: stok awal + belanja − stok akhir

Selisihnya ditampilkan dalam rupiah, per bahan, lengkap dengan kemungkinan sebabnya. Misalnya takaran lebih besar dari resep, bahan basi yang belum dicatat, atau belanja yang tercatat dua kali.

CARA KERJANYA
1. Tulis resep menu yang paling laku. Ada resep contoh yang tinggal kamu sesuaikan.
2. Masukkan penjualan. Pakai file laporan dari aplikasi kasirmu, foto laporannya, catatan tutup toko dari WhatsApp, atau ketik sendiri.
3. Hitung stok (stok opname) dari HP, lalu hitung lagi seminggu kemudian.
Setelah hitungan kedua, laporan pertamamu muncul. Mau lebih cepat? Hitung 5 bahan besoknya untuk melihat angka awal.

YANG BISA KAMU LAKUKAN
• Lihat bahan mana yang paling banyak hilang, dan berapa rupiahnya
• Cari sebabnya dari petunjuk yang bisa dicek satu per satu
• Kirim link hitung ke karyawan. Mereka menghitung dari HP sendiri, tanpa akun dan tanpa memasang aplikasi
• Catat belanja, bahan terbuang, dan makan karyawan dengan beberapa ketuk
• Lihat modal per porsi (HPP atau food cost) dan untung setiap menu
• Buka Rapor Menu: menu mana yang laris dan untung, dan mana yang laris tapi untungnya tipis
• Coba naikkan harga di simulasi sebelum mengubah harga jual
• Kirim ringkasan mingguan lewat WhatsApp. Ada versi untuk tim, tanpa angka rupiah

ADIL UNTUK TIM
Kloply menampilkan selisih per bahan, bukan per orang. Selisih adalah petunjuk untuk diperiksa, bukan bukti untuk memotong gaji.

JUJUR SOAL ANGKA
• Cara menghitungnya bisa kamu buka di setiap bahan
• Sampai empat laporan pertama, Kloply masih mengenali kebiasaan usahamu, jadi belum ada bahan yang ditandai Selisih besar
• Angka perkiraan ditulis sebagai perkiraan
• Angka yang kurang jelas di foto ditandai supaya kamu cek dulu

BISA TANPA INTERNET
Catatanmu tersimpan di HP dan bisa dipakai tanpa akun. Laporan dan fotonya dibaca di HP dulu. Kalau HP tidak bisa membacanya, kamu bisa memilih dibaca AI lewat internet; tidak ada yang dikirim sebelum kamu setuju. Masuk dengan email kalau kamu mau punya cadangan. Internet hanya diperlukan untuk masuk, cadangan, link hitung, dan bantuan AI itu.

Kloply tidak menggantikan aplikasi kasirmu. Tetap pakai kasir yang sekarang.

Cocok untuk kafe, coffee shop, kedai kopi, warung makan, dan resto kecil.
```

Catatan:
- Kalimat pembuka memakai "nggak" sebagai kutipan suara pemilik (pemicu unduh di 00_konsep §4). Ini satu-satunya ragam cakap di listing; di UI tidak dipakai. [K]
- **Paket dan harga belum disebut**, karena layar belinya belum ada di aplikasi (TOK-2). Setelah paywall dirilis, tambahkan bagian PAKET dan sebut fitur mana yang berbayar (TOK-3).
- **Belum disebut karena belum ada di aplikasi:** masuk dengan Google, beberapa cabang, dan kepala cabang.
- Dihapus dari v0.1 karena tidak cocok dengan aplikasinya: "Kloply memilih bahan termahal dulu", status "Aman, Perhatikan, Cek", dan "dicatat siapa, kapan, dari mana".
- "WhatsApp" ditulis penuh di listing (nama produk pihak ketiga yang menyebut fungsi berbagi, bukan perbandingan). Logo WhatsApp tidak dipakai. [K]
- Kata kunci yang terselip secara alami: *selisih stok, stok bahan, hitung stok, stok opname, resep, modal per porsi, HPP, food cost, bahan terbuang, laporan kasir, kafe, coffee shop, kedai kopi, resto*.

## 4. Deskripsi panjang (EN, bahasa bawaan listing)

```
Busy every day, but where did the money go?

Your POS counts sales. Kloply counts the stock that went missing.

For each ingredient, Kloply compares two numbers:
• Should have used: servings sold × recipe
• Actually used: opening stock + purchases − closing stock

The gap is shown in money, per ingredient, with possible causes. For example: portions larger than the recipe, spoiled stock that wasn't logged, or a purchase entered twice.

HOW IT WORKS
1. Write the recipes of your best-selling items. Sample recipes are there to adjust.
2. Add your sales. Use the report file from your POS, a photo of the report, an end-of-day message from WhatsApp, or type it in.
3. Count your stock on your phone, then count again a week later.
Your first report appears after the second count. Want it sooner? Count 5 ingredients the next day for an early number.

WHAT YOU CAN DO
• See which ingredients go missing most, and what they cost
• Look for the cause with clues you can check one by one
• Send a count link to staff. They count on their own phones, with no account and no app to install
• Log purchases, waste, and staff meals in a few taps
• See the cost per serving and the profit of every menu item
• Open the menu report card: what sells and earns, and what sells but earns little
• Try a price increase in a simulation before changing your price
• Share a weekly summary on WhatsApp, with a team version that hides money

FAIR TO YOUR TEAM
Kloply shows gaps per ingredient, not per person. A gap is a lead to check, not proof to dock anyone's pay.

HONEST NUMBERS
• Open the calculation behind every ingredient
• For the first four reports, Kloply is still learning what's normal for your place, so nothing is marked as a large gap yet
• Estimates are labelled as estimates
• Unclear numbers in a photo are flagged for you to check

WORKS WITHOUT INTERNET
Your records stay on your phone and you can use the app without an account. Reports and photos are read on the phone first. If the phone can't read one, you can choose to have AI read it online; nothing is sent until you agree. Sign in with email if you want a backup. Internet is only needed for signing in, backups, count links, and that AI help.

Kloply doesn't replace your POS. Keep using it.

Made for cafes, coffee shops, and small restaurants. Pick your country at the start, and Kloply uses its currency.
```

Catatan EN: baris terakhir baru benar setelah pilihan negara (cabang `uang-negara`) ada di aplikasi yang dirilis. [K; Play: listing harus mencerminkan fungsi nyata]

## 5. Nama merek kasir (opsional, deskripsi panjang saja)

Kalimat yang **boleh** ditambahkan setelah impor setiap kasir terbukti jalan dengan file ekspor asli:

- ID: `Bisa membaca file ekspor penjualan dari Moka, Majoo, ESB, Pawoon, dan Qasir. Kloply tidak berafiliasi dengan merek-merek tersebut.`
- EN: `Reads sales export files from Moka, Majoo, ESB, Pawoon, and Qasir. Kloply is not affiliated with these brands.`

Status: **belum pasti.** Play melarang perbandingan dengan aplikasi lain dan penggunaan merek yang menyesatkan; pernyataan kecocokan faktual + penafian kemungkinan besar aman, tetapi tidak ada contoh tertulis di halaman kebijakan yang dibaca. Putuskan setelah cek ulang kebijakan dan, bila ragu, hapus. Merek **tidak pernah** masuk judul, deskripsi singkat, atau screenshot. [K]

## 6. Gambar toko

Sumbernya di `desain/toko/`: `gambar.html?n=1` sampai `8` untuk screenshot, `grafis-fitur.html`, dan `ikon.html`. Hasil jadinya di `desain/toko/hasil/`, dibuat dengan `desain/toko/rakit.sh`. Layarnya potret dari aplikasi yang sebenarnya (`LayarTest.kt`, tes berawalan `toko`), bukan gambar tangan. Kalau tampilan aplikasinya berubah, jalankan lagi tesnya, salin potretnya ke `desain/toko/layar/`, lalu rakit ulang.

Aturan [K, dari Play-best "teks minim"]: ≤6 kata, paling banyak dua baris; semua angka milik satu usaha rekaan (Kedai Teduh) yang cocok antar gambar, dan setiap gambar diberi tulisan kecil **"Contoh data"**. Tanpa harga, tanpa "gratis", tanpa "#1", tanpa bingkai HP, tanpa logo pihak lain.

Urutan: 3 pertama paling penting (terlihat di hasil pencarian).

| # | Layar | Headline ID | Kata | Teks alternatif (≤140) | Karakter |
|---|---|---|---|---|---|
| 1 | Beranda | **Bahan hilang minggu ini, dalam rupiah** | 6 | Beranda Kloply: bahan hilang Rp336.400 pada 12–18 Des, turun dari laporan sebelumnya, dengan garis tren lima minggu | 115 |
| 2 | Beranda, daftar bahan | **Tahu bahan mana yang bocor** | 5 | Daftar bahan bocor terbesar: gula aren cair Rp130.500, lalu susu, sirup pandan, gelas, dan es krim, masing-masing dengan nilainya | 129 |
| 3 | Rincian satu bahan | **Petunjuk sebab, bukan tuduhan** | 4 | Rincian gula aren cair: seharusnya terpakai 7,75 liter, sebenarnya 10 liter, diikuti kemungkinan sebabnya | 105 |
| 4 | Hitung stok | **Hitung stok cukup dari HP** | 5 | Layar hitung stok susu: tombol kurang dan tambah yang besar, pilihan seperempat sampai utuh, terisi 7¼ kotak | 108 |
| 5 | Penjualan | **Dari file kasir, foto, atau catatan** | 6 | Layar penjualan dengan pilihan dari file kasir, dari foto, dan tempel catatan WhatsApp, lalu jumlah porsi setiap menu | 117 |
| 6 | Kartu WA | **Kirim ringkasan lewat WhatsApp** | 4 | Kartu ringkasan 12–18 Des untuk dikirim lewat WhatsApp, dengan pilihan Versi Pemilik dan Versi Tim | 98 |
| 7 | Cara hitungnya | **Angka bisa dicek, rumus terbuka** | 5 | Cara menghitung gula aren cair: stok awal ditambah belanja, dikurangi stok akhir, lalu dibandingkan dengan resep | 112 |
| 8 | Rapor Menu | **Menu laris belum tentu untung** | 5 | Rapor Menu kopi: gelembung setiap menu dikelompokkan menjadi andalan, laris, untung besar, dan kurang laku | 106 |

Grafis fitur (1024 × 500): **Lihat bahan yang hilang tiap minggu**. Teks alternatif: "Logo Kloply dan dua toples biji kopi. Isi toples kanan lebih sedikit daripada garis tandanya" (92 karakter).

Yang berubah dari v0.1:
- #4 "Cukup hitung bahan termahal" diganti, karena aplikasinya menghitung semua bahan yang dipilih pengguna.
- #5 menyebut foto dan catatan, karena keduanya sekarang bisa dibaca.
- Headline bahasa Inggris disimpan sampai aplikasinya berbahasa Inggris: See weekly stock loss in money · Know which ingredient is leaking · Clues to the cause, not blame · Count stock on your phone · From a POS file, photo, or notes · Share a summary on WhatsApp · Every number shows its formula · Best sellers aren't always profitable.

Judul berbentuk pertanyaan di 00_konsep §3 terlalu panjang untuk thumbnail; tetap dipakai untuk video dan konten.

## 7. Hitungan karakter (skrip)

Dihitung sebagai karakter Unicode, spasi ikut.

| Teks | Karakter | Status |
|---|---|---|
| Kloply: Cek Selisih Stok Kafe | 29 | lolos (≤30) |
| Kloply: Cafe Stock Variance | 27 | lolos |
| Hitung stok bahan, lihat yang hilang dalam rupiah, dan cek HPP tiap menu | 72 | lolos (≤80) |
| Cek selisih stok kafe tiap minggu: bahan apa yang hilang, berapa rupiahnya | 74 | lolos |
| Lihat rupiah bahan yang hilang tiap minggu, dari laporan kasir dan hitung stok | 78 | lolos |
| See which ingredients go missing each week, in money, from your POS report | 74 | lolos |

Deskripsi panjang: ID 2488 karakter, EN 2374 karakter (batas 4.000); hitung ulang bila diubah.

## 8. Kata kunci (riset 26 Des 2026)

**Cara dan batasnya.** Hasil pencarian Play Store dibuka satu per satu dengan `hl=id&gl=ID`, tanpa akun, di https://play.google.com/store/search?q=…&c=apps. Minat pencarian dilihat di Google Trends (https://trends.google.com, Indonesia, 12 bulan sampai 25 Des 2026). Keduanya dibuka 26 Des 2026. Trends mengukur pencarian web, bukan Play Store, dan angkanya **perbandingan 0–100, bukan jumlah pencarian**. Volume pencarian Play Store tidak ditemukan di sumber umum, jadi tidak ditulis. Saran otomatis Play Store tidak bisa dibaca tanpa aplikasinya.

| Istilah | Yang ditemukan | Keputusan |
|---|---|---|
| stok opname, stock opname | Hasil Play-nya tepat, berisi aplikasi hitung stok. Di Trends ejaan "stock opname" sekitar tiga kali "stok opname" (23 banding 7). Kedua ejaan memunculkan aplikasi yang hampir sama di Play | Masuk deskripsi panjang satu kali, dengan ejaan Indonesia |
| HPP, hitung HPP | Hasil Play-nya khusus alat hitung modal. Di Trends "hpp" jauh di atas "stock opname" (63 banding 15), tetapi singkatan itu punya makna lain. Yang lebih pasti, "cara menghitung hpp" dan "rumus hpp" juga dicari (18 dan 19, saat "stock opname" 70) | Masuk deskripsi singkat dan panjang |
| food cost | Hasil Play-nya tepat. Di Trends setara "stock opname" (26 banding 23) | Masuk deskripsi panjang satu kali |
| modal per porsi | Hampir tidak dicari (0), dan hasil Play-nya tercampur pinjaman modal | Tetap dipakai sebagai kata di aplikasi, selalu didampingi HPP di listing |
| stok kafe | Hasil Play-nya campuran kasir dan permainan kafe; di Trends 0 | Tetap di judul karena menjelaskan gunanya, bukan karena banyak dicari |
| selisih stok | Hasil Play-nya tepat, berisi aplikasi stok; di Trends 1 | Tetap di judul: itulah yang dikerjakan Kloply |
| stok bahan | Di Trends 18, saat "stock opname" 70 | Masuk deskripsi singkat |
| kafe | Sendirian memunculkan permainan. Ejaan "cafe" jauh lebih sering dicari (76 banding 5), sebagian karena nama tempat dan bahasa lain; untuk kasir, "kasir cafe" 31 banding "kasir kafe" 1. Play menampilkan hasil berbeda untuk kedua ejaan | Ejaan "kafe" tetap menurut aturan bahasa. Lihat pilihan di bawah |
| resep | Memunculkan resep masakan rumah | Hanya di kalimat biasa, tidak dikejar |
| kasir | Memunculkan aplikasi kasir, dan Kloply bukan kasir | Hanya di kalimat "laporan kasir". Tidak dikejar, supaya tidak menyesatkan |

**Pilihan untuk pemilik [D] (perlu disetujui pemilik):** uji judul "Kloply: Cek Stok Bahan Cafe" (27 karakter) melawan judul sekarang di *store listing experiments* setelah ada pengunjung. Alasannya ejaan "cafe" lebih banyak dicari. Itu menyimpang dari ejaan KBBI, jadi judulnya belum diubah.

**Aturan:** kata kunci masuk lewat kalimat alami, tidak diulang berderet, dan tidak ditaruh sebagai daftar di akhir deskripsi [Play-meta].

**Ulangi risetnya** setelah listing terbit, dengan laporan istilah pencarian di Play Console, karena itu data Play Store yang sebenarnya.
