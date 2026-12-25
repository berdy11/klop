# Kloply: pola kalimat (mikro-copy ID + EN)

Status: **v0.1, 19 Des 2026**. Template siap pakai. `{nama}` = placeholder; di resource ditulis sebagai argumen bernomor (lihat 03_lokalisasi_teknis §3). Angka dalam contoh adalah contoh, bukan data.

Aturan dasar (ringkas dari 00_panduan_gaya §8): error = apa terjadi + cara membereskan + tombol; empty state = 3 jenis; konfirmasi = pertanyaan + tombol kata kerja hasil; notifikasi = berita dulu, tanpa Rp di layar kunci.

---

## 1. Error impor laporan kasir

Struktur: **Judul (apa terjadi)** · isi (cara membereskan) · [tombol utama] [tombol kedua]. Kode kecil di bawah hanya untuk dukungan.

| Kasus | ID | EN |
|---|---|---|
| Format tidak dikenali | **Kloply belum bisa membaca file ini.** Ekspor ulang laporan penjualan dari kasirmu dalam format CSV atau XLSX, lalu bagikan lagi ke Kloply. · [Lihat cara ekspor] [Kirim masalah ke WA] | **Kloply can't read this file yet.** Export the sales report from your POS again as CSV or XLSX, then share it to Kloply. · [See how to export] [Report on WhatsApp] |
| Kolom ragu | **Kolom mana yang berisi jumlah terjual?** Pilih sekali saja. Kloply akan mengingatnya untuk {nama_kasir}. · [Simpan pilihan] | **Which column has the quantity sold?** Pick it once. Kloply will remember it for {pos_name}. · [Save choice] |
| Tanggal di luar periode | **{jumlah} baris di luar periode ini.** Penjualan setelah jam hitung ({jam}) masuk ke periode berikutnya. · [Mengerti] | **{count} rows fall outside this period.** Sales after count time ({time}) go to the next period. · [Got it] |
| Duplikat | **Penjualan {tanggal} sudah pernah masuk.** Kloply tidak menghitungnya dua kali. · [Lihat yang sudah masuk] | **Sales for {date} are already in.** Kloply won't count them twice. · [See existing sales] |
| Total menyimpang | **Total file ini Rp{a}, tetapi ringkasan kasir Rp{b}.** Cek apakah ada filter outlet atau tanggal saat ekspor. · [Impor saja] [Batalkan impor] | **This file totals {a}, but the POS summary says {b}.** Check for an outlet or date filter when exporting. · [Import anyway] [Cancel import] |
| Sebagian baris dilewati | **{x} dari {y} baris masuk.** {z} baris dilewati karena nama menunya belum dikenal. · [Cocokkan {z} menu] | **{x} of {y} rows imported.** {z} rows were skipped because their menu names aren't matched yet. · [Match {z} items] |
| File terlalu besar | **File lebih dari {mb} MB.** Ekspor per minggu, bukan per bulan, lalu bagikan satu per satu. | **File is over {mb} MB.** Export one week at a time instead of a month. |
| Tanpa internet (hanya untuk fitur butuh server) | **Tidak ada koneksi internet.** Link hitung butuh internet untuk dikirim. Hitungan yang sudah diisi tetap tersimpan di HP. · [Coba lagi] | **No internet connection.** Count links need internet to send. Counts already entered stay on this phone. · [Try again] |

Dilarang: "Error 422", "Format salah!", "Kamu mengunggah file yang salah", "Terjadi kesalahan" tanpa langkah.

## 2. Sukses (snackbar, hilang sendiri)

| Kasus | ID | EN |
|---|---|---|
| Impor selesai | {jumlah} penjualan masuk, {tgl_awal}–{tgl_akhir} | {count} sales imported, {start}–{end} |
| Hitung stok terkirim (karyawan) | Hitungan terkirim. Hasilnya sudah terkunci. | Count sent. Results are now locked. |
| Hitungan disetujui | Hitungan {nama_panggilan} disetujui | {nickname}'s count approved |
| Resep tersimpan | Resep {menu} tersimpan | {menu} recipe saved |
| Belanja dicatat | Belanja {bahan} dicatat: Rp{total} | {ingredient} purchase logged: {total} |
| Cadangan | Semua catatan sudah terkirim, {jam} | All entries synced, {time} |
| Kartu WA | Kartu siap dibagikan | Card ready to share |

Tanpa "Berhasil!", "Sukses!", atau tanda seru.

## 3. Konfirmasi hapus

Hanya untuk penghapusan yang **tidak bisa diurungkan**. Selain itu, pakai snackbar Urungkan (§4).

| Kasus | ID | EN |
|---|---|---|
| Hapus resep | **Hapus resep {menu}?** Laporan lama tetap memakai takaran yang berlaku saat itu. · [Batal] [Hapus resep] | **Delete the {menu} recipe?** Past reports keep the portions used at the time. · [Cancel] [Delete recipe] |
| Hapus bahan | **Hapus {bahan} dari daftar?** Riwayat selisihnya tetap tersimpan, tetapi bahan ini tidak dihitung lagi mulai sekarang. · [Batal] [Hapus bahan] | **Remove {ingredient}?** Its gap history stays, but it won't be counted from now on. · [Cancel] [Remove ingredient] |
| Hapus semua data (UU PDP) | **Hapus semua data Kloply di HP ini?** Resep, hitungan, dan riwayat terhapus dan tidak bisa dipulihkan, kecuali yang sudah terkirim ke akunmu. · [Batal] [Hapus semua data] | **Delete all Kloply data on this phone?** Recipes, counts, and history will be erased and can't be recovered, except for entries already synced to your account. · [Cancel] [Delete all data] |
| Hapus nama panggilan karyawan | **Hapus nama {nama_panggilan}?** Hitungan lama tetap ada, tercatat sebagai "Penghitung". · [Batal] [Hapus nama] | **Remove {nickname}?** Past counts stay, labelled "Counter". · [Cancel] [Remove name] |

Catatan: akibat yang ditulis harus sesuai perilaku aplikasi yang sudah dibangun. Jika perilakunya berubah, kalimatnya wajib diubah. Jangan menebak.

## 4. Snackbar Urungkan

Pola: **{benda} {kata kerja pasif}** · [Urungkan]. Durasi panjang (bukan pendek), karena pengguna sering di dapur.

| ID | EN |
|---|---|
| Catatan terbuang dihapus · [Urungkan] | Waste entry deleted · [Undo] |
| 2 belanja dihapus · [Urungkan] | 2 purchases deleted · [Undo] |
| {menu} diabaikan · [Urungkan] | {menu} ignored · [Undo] |
| Bahan dipindah ke rak kering · [Urungkan] | Moved to dry shelf · [Undo] |
| Hitungan diminta diulang · [Urungkan] | Recount requested · [Undo] |

## 5. Empty state per tab

Tiga jenis: **(a) belum ada data**, **(b) pencarian/filter kosong**, **(c) gagal dimuat**.

**Beranda**
| | ID | EN |
|---|---|---|
| a | **Belum ada laporan minggu ini.** Masukkan penjualan 7 hari terakhir dari kasirmu. Kloply langsung menghitung bahan yang seharusnya terpakai. · [Masukkan penjualan] | **No report this week yet.** Bring in the last 7 days of sales from your POS. Kloply will work out what you should have used. · [Add sales] |
| a2 (sudah ada penjualan, belum hitung stok) | **Bahan seharusnya terpakai sudah terhitung.** Untuk melihat yang hilang, hitung 5 bahan malam ini di jam tutup. · [Mulai hitung] | **Expected usage is ready.** To see what's missing, count 5 ingredients tonight at closing. · [Start count] |
| c | **Laporan belum bisa ditampilkan.** Datanya tetap aman di HP. Tutup lalu buka lagi Kloply. · [Muat ulang] | **The report can't be shown right now.** Your data is still on this phone. Close and reopen Kloply. · [Reload] |

**Hitung**
| | ID | EN |
|---|---|---|
| a | **Belum ada hitung stok.** Kloply sudah memilih {n} bahan termahal untuk dihitung. Sekitar 7 menit. · [Mulai hitung] [Bagikan link hitung] | **No counts yet.** Kloply picked your {n} costliest ingredients. About 7 minutes. · [Start count] [Share count link] |
| b | **Tidak ada bahan yang cocok dengan "{kata}".** · [Hapus pencarian] | **No ingredients match "{query}".** · [Clear search] |

**Catat**
| | ID | EN |
|---|---|---|
| a (Belanja) | **Belum ada belanja dicatat.** Catat belanja agar stok awal dan akhir bisa dibandingkan. · [Catat belanja] | **No purchases logged.** Log purchases so stock can be compared. · [Log purchase] |
| a (Terbuang) | **Belum ada yang terbuang minggu ini.** Basi, tumpah, atau gagal? Catat dengan satu ketuk. · [Catat terbuang] | **Nothing wasted this week.** Spoiled, spilled, or remade? Log it in one tap. · [Log waste] |
| a (Perlu dicocokkan) | **Semua nama menu sudah cocok.** | **All menu names are matched.** |
| b | **Tidak ada catatan pada {tanggal}.** · [Hapus filter] | **No entries on {date}.** · [Clear filter] |

**Menu**
| | ID | EN |
|---|---|---|
| a | **Belum ada resep.** Mulai dari menu paling laris. Kloply menyiapkan takaran contoh; kamu tinggal menyesuaikan. · [Tambah resep] | **No recipes yet.** Start with your best seller. Kloply fills in sample portions; you just adjust. · [Add recipe] |
| Rapor Menu belum bisa | **Rapor Menu muncul setelah {hari} hari lagi.** Butuh penjualan 14 hari dan modal per porsi untuk semua menu di kelompok ini. Masih kurang: {daftar}. | **Menu report card unlocks in {days} days.** It needs 14 days of sales and a cost per serving for every item in this group. Still missing: {list}. |

## 6. Notifikasi (maksimal 3/minggu)

Tiap notifikasi punya **versi layar kunci** (tanpa Rp, tanpa nama bahan sensitif) dan **versi terbuka**. [K, 00_panduan_gaya §8]

| Jenis | Layar kunci (ID) | Terbuka (ID) | Terbuka (EN) |
|---|---|---|---|
| Ringkasan mingguan | Laporan minggu ini siap | **Bahan hilang minggu ini: Rp{x}.** Terbesar: {bahan1}, {bahan2}. | **Stock lost this week: {x}.** Biggest: {ing1}, {ing2}. |
| Ringkasan, semua aman | Laporan minggu ini siap | **Minggu ini {p}% klop.** Tidak ada bahan yang perlu dicek. | **{p}% matched this week.** Nothing to check. |
| Pengingat hitung (jam tutup) | Waktunya hitung stok | **Hitung {n} bahan sebelum tutup.** Sekitar {m} menit. | **Count {n} ingredients before closing.** About {m} min. |
| Hitungan karyawan masuk | Ada hitungan yang menunggu | **Hitungan dari {nama_panggilan} menunggu disetujui.** | **{nickname}'s count is waiting for approval.** |
| Peringatan harga | Ada harga bahan yang naik | **Harga {bahan} naik {p}% dari belanja terakhir.** | **{ingredient} price is up {p}% from your last purchase.** |
| Cadangan lama | Cadangan perlu diperbarui | **Cadangan terakhir {hari} hari lalu.** Cadangkan sekarang agar data aman bila HP hilang. | **Last backup {days} days ago.** Back up now in case you lose this phone. |

Dilarang: "Selamat!", "Hai Bos!", emoji, "Jangan sampai rugi!", nama orang di judul, angka Rp di layar kunci.

## 7. Status bahan

Status selalu **bentuk + warna + kata** (00_desain_sistem). Teks pendek di pil, kalimat penjelas di bawahnya.

| Status | Pil ID / EN | Kalimat penjelas ID | EN |
|---|---|---|---|
| Aman ● | **Aman** / OK | Selisih {bahan} masih dalam normal usahamu. | {ingredient} gap is within your usual range. |
| Perhatikan ▲ | **Perhatikan** / Watch | {bahan} keluar {jumlah} lebih banyak dari catatan (Rp{x}). Masih di bawah batas Rp{batas}. | {ingredient}: {qty} more used than recorded ({x}). Still under your {limit} limit. |
| Cek ◆ | **Cek** / Check | {bahan} keluar {jumlah} lebih banyak dari catatan (Rp{x}), jauh di atas normal usahamu. Lihat kemungkinan sebabnya. · [Lihat kemungkinan sebab] | {ingredient}: {qty} more used than recorded ({x}), well above your usual. See possible causes. · [See possible causes] |
| Selisih negatif | **Perhatikan** | {bahan} terpakai lebih sedikit dari resep. Kemungkinan: ada belanja yang belum dicatat, stok akhir terhitung lebih, atau porsi lebih kecil dari resep. | {ingredient}: less used than the recipe says. Maybe a purchase wasn't logged, closing stock was overcounted, or portions were smaller. |

Kemungkinan sebab (maksimal 3, dengan label keyakinan):
- ID: "**Mungkin** · Takaran di resep lebih kecil dari kebiasaan dapur. Coba Uji takar 3 gelas."
- ID: "**Cek dulu** · Bahan keluar tanpa tercatat penjualannya."
- EN: "**Likely** · The recipe portion may be smaller than what the kitchen actually uses. Try a 3-cup portion check."

Kalimat tetap di layar detail selisih: "Selisih adalah petunjuk untuk diperiksa, bukan bukti untuk memotong gaji."

## 8. Masa kalibrasi

| Tempat | ID | EN |
|---|---|---|
| Pita di Beranda | **Masa kalibrasi: periode {k} dari 4.** Kloply sedang mempelajari angka normal usahamu, jadi belum ada status Cek. | **Learning period: {k} of 4.** Kloply is learning what's normal for your place, so there's no Check status yet. |
| Tooltip batas awal | Batas awal 10% dipakai sampai kalibrasi selesai. Ini batas awal, bukan standar industri. | A starting limit of 10% applies until learning ends. It's a starting point, not an industry standard. |
| Selesai | **Kalibrasi selesai.** Mulai minggu ini, status dihitung dari normal usahamu sendiri. · [Lihat angka normal] | **Learning complete.** From this week, status is based on your own normal. · [See your normal] |
| Resep mungkin meleset | Selisih {bahan} stabil 3 periode. Ini biasanya tanda takaran resep, bukan bahan hilang. · [Uji takar] | {ingredient} gap has held steady for 3 periods. That usually points to the recipe portion, not missing stock. · [Portion check] |

## 9. Paywall lembut

Prinsip [K, 03_harga]: fungsi inti tidak dikunci; paywall muncul saat batas volume atau fitur server tersentuh; selalu ada jalan keluar "Nanti saja"; tanpa hitung mundur palsu, tanpa harga coret, tanpa "Penawaran terbatas!".

| Pemicu | ID | EN |
|---|---|---|
| Bahan ke-16 | **Paket Gratis memantau 15 bahan.** Itu biasanya sudah mencakup bahan termahal. Pro memantau semua bahan dan menyimpan riwayat tanpa batas. · [Coba Pro gratis 14 hari] [Nanti saja] | **Free tracks 15 ingredients.** That usually covers your costliest ones. Pro tracks every ingredient with unlimited history. · [Try Pro free for 14 days] [Not now] |
| Link hitung karyawan | **Link hitung ada di Pro.** Karyawan bisa menghitung dari HP mereka tanpa akun. Selama Gratis, kamu tetap bisa menghitung sendiri. · [Coba Pro gratis 14 hari] [Hitung sendiri] | **Count links are part of Pro.** Staff can count from their own phones, no account needed. On Free, you can still count yourself. · [Try Pro free for 14 days] [Count myself] |
| Akhir uji coba (3 hari sebelum) | **Uji coba Pro berakhir {tanggal}.** Setelah itu Kloply kembali ke Gratis. Data tidak hilang; bahan di atas 15 berhenti dipantau. · [Langganan Pro Rp39.000/bulan] [Tetap Gratis] | **Pro trial ends {date}.** After that, Kloply goes back to Free. No data is lost; ingredients beyond 15 stop being tracked. · [Subscribe to Pro, IDR 39,000/month] [Stay on Free] |
| Halaman Gratis vs Pro | Judul: **Gratis atau Pro** · Sub: "Cek selisih tetap gratis selamanya. Pro untuk yang ingin memantau lebih banyak bahan dan melibatkan tim." | Title: **Free or Pro** · Sub: "Checking gaps stays free forever. Pro is for tracking more ingredients and involving your team." |

Larangan paywall: "Jangan sampai rugi jutaan!", angka hemat yang dihitung dari data pengguna lain, "Hanya hari ini", tombol tutup tersembunyi.

Boleh (bila datanya milik pengguna sendiri dan nyata): "Bulan lalu Kloply menemukan Rp{x} bahan hilang di dapurmu. Pro Rp39.000/bulan." Angka harus dari data periode yang sudah lewat, bukan proyeksi.
