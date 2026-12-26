# PROGRES.md: sisa pekerjaan Kloply

Dibaca setiap agen setelah `AGENTS.md`, di awal sesi dan **setelah percakapan dipadatkan**. Isinya hanya yang belum selesai.

- **Ada sisa atau masalah baru:** tulis satu baris saat itu juga.
- **Sudah selesai:** hapus barisnya. Jangan dicoret, jangan dicentang, dan jangan menulis log. Riwayat ada di `git log`; catatan lama yang lengkap ada di `git show f0d7e0d:PROGRES.md`.
- Batas ukuran sekitar 10 KB. Cara lengkapnya: `skills/agen/catat-sisa-kerja/SKILL.md`.
- Repo ini publik: jangan menulis isi dokumen bisnis, kunci, nomor telepon, atau alamat email pribadi.

## Posisi (26 Des 2026)

- **Aplikasi Android** (`aplikasi/`): semua fitur versi pertama sudah ditulis, termasuk cabang, kepala cabang, pindah bahan, dua HP dengan satu akun, dan bahasa Inggris. Langganan dan paywall ada di kode tetapi **mati** (`KLOPLY_LANGGANAN`), dan baru dinyalakan setelah produknya ada di Play Console.
- **Server:** akun, cadangan, dan link hitung menyala. `server/usaha/003_batas_dan_langganan.sql` dan `server/langganan/` sudah diuji di mesin, **belum dipasang**.
- **Halaman web:** halaman karyawan di `go.kloply.cloud`. Kebijakan privasi, syarat, dan hapus akun sudah ditulis, **belum terbit** (tanggal berlakunya sengaja kosong).
- **APK terbaru untuk dicoba:** `aplikasi/build/kloply-0.1-uji.apk` (hanya di komputer pemilik).
- **Belum pernah diuji:** iPhone sungguhan, file dan foto dari kasir asli, pemakaian di kafe, dua HP sungguhan dengan satu akun, undangan kepala cabang lewat WhatsApp, dan pembelian sungguhan.

## Menunggu pemilik

**Persetujuan**
1. Menerbitkan kebijakan privasi, syarat, dan hapus akun atas nama PT Vitalog Digital Nusantara. Caranya: isi `berlaku` di `web/identitas.properties`, lalu dorong ke `main`. Sebaiknya dibaca orang hukum dulu.
2. Memasang SQL 003 ke Supabase. Tanpa itu, catatan tim dan belanja rutin dari kepala cabang tertahan di HP-nya, dan pembatas permintaan belum ada. Setelahnya: cek Security Advisor, dan tambahkan pencatat jumlah permintaan (sekitar 2 hari) ke kebijakan privasi.
3. Menempel ulang delapan templat email dari `server/email/salin.html` di Supabase, dan memastikan "Secure email change" menyala. `server/email/gambar/` baru boleh dihapus setelah itu.
4. Aturan sementara di `desain/05_aturan_sementara.md` bagian "Menunggu pemilik".
5. Listing Play Store (`bahasa/04_listing_play_store.md`, gambar di `desain/toko/hasil/`), isian formulirnya (`kebijakan/isian_play_console.md`), dan ID produk langganan (`server/langganan/README.md`).
6. AI untuk impor memakai OpenAI (pilihan pemilik). Usulannya aturan biasa dulu, AI hanya saat ragu, dan AI tidak pernah menulis angka. Baru bisa dinilai setelah ada contoh nyata. Rinciannya di dokumen lokal.
7. Delapan keputusan satuan, negara, dan mata uang, sebelum dibuka di luar Indonesia (`riset/satuan_dan_variabel_negara.md`, lokal).
8. Pelacakan pemakaian: apa arti "pengguna aktif", datanya disimpan di mana, dan izinnya mati sejak awal.

**Yang harus dilakukan pemilik supaya bisa rilis**
1. Di Play Console: buat aplikasi Kloply dan ikuti `kebijakan/isian_play_console.md` §0. Kunci unggah disimpan sebagai rahasia GitHub `KLOPLY_RILIS_KUNCI` dan `KLOPLY_RILIS_SANDI`.
2. Google Cloud untuk tombol Google (`server/usaha/README.md`). Peninjau Play juga memakainya untuk masuk (AKN-7).
3. Langganan: produk di Play Console, akun layanan, dan pemberitahuan Google (`server/langganan/README.md`, urut).
4. Nomor WhatsApp bantuan sebagai variabel GitHub `KLOPLY_BANTUAN_WA`. Nomornya terlihat semua pengguna. Tanpa itu, "Kirim masalah" tidak tampil.
5. Dengarkan bunyi di APK terbaru. Bila masih tidak terdengar, dibutuhkan merek HP dan tulisan di bawah "Suara" di tab Lainnya. Selesai bila terdengar jelas, juga saat Getaran dimatikan.
6. Coba APK di HP: papan ketik, ganti HP lewat masuk email, dua HP dengan satu akun, dan mengundang kepala cabang. Coba kolom nama di link hitung, juga di iPhone bila ada.
7. Kumpulkan file ekspor dan foto laporan dari kasir asli, lalu pakai di satu kafe.
8. Cek merek "Kloply" di DJKI dan WIPO, dan kemiripan logonya. `kloply.com` milik pihak lain.
9. Supabase berbayar sebelum ada pelanggan, karena proyek gratis dijeda bila sepi seminggu.

## Sedang dikerjakan (26 Des 2026)

- Agen di `.claude/worktrees/pindah-kepala` (cabang git `pindah-kepala`): kepala cabang mencatat dan menerima pindah bahan, dan harga bahan buatan yang dipindah.
- Setelah itu: gabungkan ke `cabang`, jalankan `fitur.yml` lengkap, gabungkan ke `main`, lalu rakit APK akhir. Mendorong `web/**` ke `main` langsung menerbitkannya, dan halaman link berbahasa Inggris harus terbit sebelum atau bersama APK.

## Bisa dikerjakan agen

**Sebelum langganan dinyalakan**
- Di 320 × 640 dengan huruf 200%, syarat perpanjangan di paywall baru terbaca setelah digulir. Cocokkan dengan BYR-3 (`kebijakan/google_play.md`).
- Pilihan 15 bahan di paket Gratis belum ikut cadangan, jadi harus dipilih lagi setelah ganti HP.
- `fitur.yml` belum pernah dijalankan dengan saklar langganan menyala.

**Sesudah pemilik memasang SQL 003**
- Coba undangan, pindah bahan, dan catatan tim dengan Supabase sungguhan memakai akun uji.

**Ada tenggatnya**
- Pemulihan status masuk di HP baru (TEK-7): wajib mulai April 2027.

**Setelah versi pertama**
- Usaha dengan satu tempat mengundang kepala cabang; sekarang harus menambah cabang kedua dulu.
- Satu file kasir berisi beberapa cabang, dan resep yang berbeda di satu cabang (`desain/04_banyak_cabang.md`).
- Email kode masuk berbahasa Inggris, uang berdesimal, nama zona waktu di luar Indonesia, dan tombol "minta link baru" selain lewat WhatsApp.
- Dapur pusat dan gudang.

## Batas yang sudah diketahui

- Pembacaan foto baru diukur dengan gambar buatan, dan bentuk file kasir berasal dari riset publik.
- Isian yang masih terpilih setelah papan ketik ditutup, lalu tergulir keluar layar, baru kembali terlihat saat diketik.
- Isian di lembar yang ditutup sebelum disimpan bisa dibuka lagi selama pesannya tampil (sekitar 10 detik). Setelah itu hilang.
- Mengurungkan "Masukkan file ekspor" mengembalikan semua catatan, tetapi link hitung yang sedang dibagikan harus dibuat lagi.
- Catatan dari HP lain diambil saat aplikasi terbuka, tiap menit; tidak ada pemberitahuan saat aplikasinya tertutup.
- Kepala cabang yang dikeluarkan kehilangan catatan yang belum terkirim, dan kabarnya hilang bila aplikasinya mati sebelum dibaca.
- Bahan dan menu contoh yang sudah terpasang tidak berganti nama saat bahasa diganti.
- Di 320 dp dengan huruf 200%, tombol "Utuh" patah dua baris dan nama di gelembung Rapor Menu terpotong; nama lengkapnya ada di daftarnya.
- Di emulator ada jeda gelap sekitar satu detik setelah logo pembuka; penyebabnya kartu grafis tiruan. Perlu dilihat di HP.
- Yang masih terbuka di rumus: `01_mekanisme.md` §13.
- Papan ketik tertentu bisa "membetulkan" nama usaha saat diketik ("Kedai" menjadi "Kendal", terlihat di emulator Android 16). Compose tidak punya cara mematikannya sepenuhnya.
- Saat pertama kali dibuka di HP bertema gelap, logo pembukanya sempat berlatar gelap sebelum aplikasi tampil terang. Berikutnya sudah mengikuti pilihan di aplikasi.
