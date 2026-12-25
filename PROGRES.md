# PROGRES.md: sisa pekerjaan Kloply

Dibaca setiap agen setelah `AGENTS.md`, di awal sesi dan **setelah percakapan dipadatkan**. Isinya hanya yang belum selesai.

- **Ada sisa atau masalah baru:** tulis satu baris saat itu juga.
- **Sudah selesai:** hapus barisnya. Jangan dicoret, jangan dicentang, dan jangan menulis log. Riwayat ada di `git log`; catatan lama yang lengkap ada di `git show f0d7e0d:PROGRES.md`.
- Batas ukuran sekitar 10 KB. Cara lengkapnya: `skills/agen/catat-sisa-kerja/SKILL.md`.
- Repo ini publik: jangan menulis isi dokumen bisnis, kunci, nomor telepon, atau alamat email pribadi.

## Posisi (25 Des 2026)

- **Aplikasi Android** (`aplikasi/`): semua fitur inti untuk satu usaha sudah ada dan lolos uji di emulator Android 9, 13, dan 16. Prototipe layarnya di `prototipe/index.html`.
- **Server:** akun, cadangan, dan link hitung menyala. Halaman karyawan di `go.kloply.cloud`.
- **APK terbaru untuk dicoba:** `aplikasi/build/kloply-0.1-uji.apk` (hanya di komputer pemilik), nomor 144 (rakitan 51815290456).
- **Belum pernah diuji:** iPhone sungguhan, file dan foto dari kasir asli, dan pemakaian di kafe. APK setelah 24 Des belum dilaporkan hasilnya dari HP sungguhan.

## Menunggu pemilik

**Keputusan**
1. Dua aturan baru di `desain/05_aturan_sementara.md`: lama layar pembuka (P1) dan bunyi yang diam selama HP memutar musik (P2).
2. Listing Play Store v0.2 (`bahasa/04_listing_play_store.md`, gambar di `desain/toko/hasil/`) dan isian formulirnya (`kebijakan/isian_play_console.md`).
3. AI untuk impor memakai OpenAI (pilihan pemilik). Usulannya aturan biasa dulu, AI hanya saat ragu, dan AI tidak pernah menulis angka. Baru bisa dinilai setelah ada contoh nyata. Rinciannya di dokumen lokal.
4. Delapan keputusan satuan dan negara, bahasa awal, dan mata uang, sebelum dibuka di luar Indonesia (`riset/satuan_dan_variabel_negara.md`, lokal).
5. Pelacakan pemakaian: apa arti "pengguna aktif", datanya disimpan di mana, dan izinnya mati sejak awal.
6. Paywall di aplikasi: menunggu perintah. Setelah masa coba, siapa yang memilih 15 bahan yang tetap dipantau?

**Yang harus dilakukan pemilik supaya bisa rilis**
1. Isi nama pengembang, email untuk umum, dan tanggal berlaku di `web/identitas.properties`. Kebijakan privasi, syarat, dan halaman hapus akun terbit setelah itu; sebaiknya dibaca orang hukum dulu.
2. Akun pengembang Google Play (pribadi atau organisasi), lalu kunci unggah sebagai rahasia GitHub `KLOPLY_RILIS_KUNCI` dan `KLOPLY_RILIS_SANDI`.
3. Google Cloud untuk tombol Google (`server/usaha/README.md`). Peninjau Play juga memakainya untuk masuk (AKN-7).
4. Nomor WhatsApp bantuan sebagai variabel GitHub `KLOPLY_BANTUAN_WA`. Nomornya terlihat semua pengguna. Tanpa itu, "Kirim masalah" tidak tampil.
5. Dengarkan bunyi di APK 144. Getarnya sudah baik. Bunyinya dipindah ke volume media dan dikeraskan, karena sebelumnya terlalu pelan (laporan 26 Des 2026). Bila masih tidak terdengar, dibutuhkan merek HP dan tulisan di bawah "Suara" di tab Lainnya. Selesai bila terdengar jelas, juga saat Getaran dimatikan.
6. Coba APK di HP: papan ketik, dan ganti HP lewat masuk email. Coba kolom nama di link hitung, juga di iPhone bila ada.
7. Kumpulkan file ekspor dan foto laporan dari kasir asli, lalu pakai di satu kafe.
8. Uji tertutup: 12 penguji selama 14 hari (AKN-1).
9. Cek merek "Kloply" di DJKI dan WIPO, dan kemiripan logonya. `kloply.com` milik pihak lain.
10. Supabase berbayar sebelum ada pelanggan, karena proyek gratis dijeda bila sepi seminggu.

## Sedang dikerjakan (26 Des 2026, terhenti karena batas pemakaian)

- **Cabang git `lanjut`:** tujuh fitur kecil sudah ditulis: ajakan akun, ganti email, membetulkan dan menjumlahkan hitungan karyawan, kabar hitungan masuk, tanda resep diganti, dan grafik huruf besar. Rakitan 51828131066: APK dan mesin lolos, satu tes layar gagal karena data tesnya salah. Tesnya sudah dibetulkan, tetapi belum dirakit ulang. Sisanya: rakit ulang, lihat potretnya, jalankan `fitur.yml` lengkap, gabungkan ke `main`, lalu hapus tujuh butirnya di "Lebih kecil" (termasuk "Tawarkan akun").
- **Tiga cabang agen, belum ditinjau dan belum digabung:** `bahasa-inggris`, `kebijakan-terbit`, dan `server-langganan`. Agennya dihentikan di tengah jalan, jadi tidak satu pun dianggap selesai; `bahasa-inggris` belum pernah dirakit. Semuanya sudah di-commit di komputer pemilik (`.claude/worktrees/`); `bahasa-inggris` hanya ada di sana. Riset kata kunci toko ada di `riset/` di folder agen kebijakan dan diabaikan git: salin dulu ke `G:/Klop/riset/` sebelum foldernya dihapus. Mendorong `web/**` ke `main` langsung menerbitkan halaman kebijakan, jadi baca dulu. Teks baru di `lanjut` belum ada bahasa Inggrisnya.
- **SQL 003 dan fungsi server** hanya dipasang dengan izin pemilik.
- **Cabang dan dua HP:** rancangan datanya di `desain/04_banyak_cabang.md`; kodenya belum dimulai.

## Bisa dikerjakan agen

**Fitur besar yang belum ada**
- **Cabang dan kepala cabang:** ganti cabang, Pindah bahan, undangan. Rancangan di `desain/04_banyak_cabang.md`. Butuh data per cabang di HP dan server; cabang dirujuk dengan ID dan ditandai tutup, bukan dihapus. Belum diputuskan: catatan kepala cabang langsung mengubah stok, atau menunggu cabang asal? Membukanya bergantung pada paket.
- **Langganan:** setelah ada perintah pemilik. Termasuk verifikasi di server, `batas_cabang`, cegah uji coba berulang, pengingat 2 hari sebelum masa coba selesai, dan masa tenggang.
- **Dua HP dengan satu akun** saling mengambil catatan. Dikerjakan bersama cabang.
- **Bahasa lain:** teks aplikasi dan halaman karyawan, tanda desimal, uang berdesimal (`Format.kt`), nama zona waktu, dan tombol "minta link baru" selain WhatsApp.

**Lebih kecil**
- Tawarkan akun satu kali setelah laporan pertama jadi.
- Ganti alamat email akun.
- Membetulkan satu angka karyawan sebelum disetujui; sekarang hanya sesudahnya lewat Riwayat.
- Menjumlahkan hitungan dua orang yang masing-masing menghitung sebagian dari satu bahan.
- Pemberitahuan hitungan masuk saat aplikasi tertutup.
- Rapor Menu: resep yang diganti di tengah rentang belum diketahui aplikasi; modalnya memakai resep sekarang.
- Grafik batang mendatar untuk huruf sangat besar.

**Sebelum rilis**
- Email: uji "Magic link or OTP" dan templat lain, SPF/DKIM/DMARC, dan pindahkan gambarnya dari repo ke domain sendiri (`server/email/README.md` §3).
- Server: pembatas jumlah permintaan per akun, dan cek berapa lama log Supabase serta Cloudflare menyimpan alamat IP untuk kebijakan privasi.
- Riset kata kunci Play Store (`bahasa/04_listing_play_store.md` §8).

**Ada tenggatnya**
- Pemulihan status masuk di HP baru (TEK-7): wajib mulai April 2027.

**Setelah versi pertama**
- Dapur pusat dan gudang.

## Batas yang sudah diketahui

- Pembacaan foto baru diukur dengan gambar buatan, dan bentuk file kasir berasal dari riset publik.
- Isian yang masih terpilih setelah papan ketik ditutup, lalu tergulir keluar layar, baru kembali terlihat saat diketik.
- Isian di lembar yang ditutup sebelum disimpan bisa dibuka lagi selama pesannya tampil (sekitar 10 detik). Setelah itu hilang.
- Mengurungkan "Masukkan file ekspor" mengembalikan semua catatan, tetapi link hitung yang sedang dibagikan harus dibuat lagi.
- Di emulator ada jeda gelap sekitar satu detik setelah logo pembuka; penyebabnya kartu grafis tiruan. Perlu dilihat di HP.
- Yang masih terbuka di rumus: `01_mekanisme.md` §13.
- Papan ketik tertentu bisa "membetulkan" nama usaha saat diketik ("Kedai" menjadi "Kendal", terlihat di emulator Android 16). Compose tidak punya cara mematikannya sepenuhnya.
- Saat pertama kali dibuka di HP bertema gelap, logo pembukanya sempat berlatar gelap sebelum aplikasi tampil terang. Berikutnya sudah mengikuti pilihan di aplikasi.
