# PROGRES.md: sisa pekerjaan Kloply

Dibaca setiap agen setelah `AGENTS.md`, di awal sesi dan **setelah percakapan dipadatkan**. Isinya hanya yang belum selesai.

- **Ada sisa atau masalah baru:** tulis satu baris saat itu juga.
- **Sudah selesai:** hapus barisnya. Jangan dicoret, jangan dicentang, dan jangan menulis log. Riwayat ada di `git log`; catatan lama yang lengkap ada di `git show f0d7e0d:PROGRES.md`.
- Batas ukuran sekitar 10 KB. Cara lengkapnya: `skills/agen/catat-sisa-kerja/SKILL.md`.
- Repo ini publik: jangan menulis isi dokumen bisnis, kunci, nomor telepon, atau alamat email pribadi.

## Posisi (26 Des 2026)

- **Aplikasi Android** (`aplikasi/`): semua fitur versi pertama sudah ditulis, termasuk cabang, kepala cabang, pindah bahan, dua HP dengan satu akun, dan bahasa Inggris. Langganan dan paywall ada di kode tetapi **mati** (`KLOPLY_LANGGANAN`), dan baru dinyalakan setelah produknya ada di Play Console.
- **Server:** akun, cadangan, dan link hitung menyala. Pembatas, cabang, dan masa coba (SQL 003) terpasang 26 Des 2026, dengan batas langganan masih mati. Perantara AI (SQL 004 dan fungsi `baca-penjualan`) menyala sejak 26 Des 2026. `server/langganan/` sudah diuji di mesin, **belum dipasang**.
- **Halaman web:** halaman karyawan di `go.kloply.cloud`. Kebijakan privasi, syarat, dan hapus akun terbit di `/privacy`, `/terms`, dan `/delete-account`, berlaku 26 Des 2026, dengan kontak `support@kloply.cloud` (ImprovMX).
- **APK terbaru untuk dicoba:** `aplikasi/build/kloply-0.1-uji.apk` (hanya di komputer pemilik).
- **Belum pernah diuji:** iPhone sungguhan, sembilan bahasa di HP sungguhan (tebal huruf Thai dan Arab, pemilih bahasa di Pengaturan Android 13, notifikasi), file dan foto dari kasir asli, pemakaian di kafe, dua HP sungguhan dengan satu akun, undangan kepala cabang lewat WhatsApp, dan pembelian sungguhan.

## Menunggu pemilik

**Persetujuan**
1. Pasang lagi catatan TXT `_dmarc` berisi `v=DMARC1; p=reject` di DNS Hostinger; terhapus saat MX diganti, 26 Des 2026. Selesai bila `nslookup -type=TXT _dmarc.kloply.cloud` menjawab.
2. Tanda tangani perjanjian data ImprovMX (https://improvmx.com/transparency/gdpr-compliance/), lalu masukkan ImprovMX ke kalimat "menurut perjanjian pemrosesan datanya" di `web/hitung/privacy.html`. Kebijakannya juga sebaiknya dibaca orang hukum.
3. Menempel ulang delapan templat email dari `server/email/salin.html` di Supabase, dan memastikan "Secure email change" menyala. `server/email/gambar/` baru boleh dihapus setelah itu.
4. Listing Play Store selain deskripsi singkatnya (`bahasa/04_listing_play_store.md`, gambar di `desain/toko/hasil/`), isian formulirnya (`kebijakan/isian_play_console.md`), dan ID produk langganan (`server/langganan/README.md`).
5. Coba baca laporan lewat AI di APK terbaru: masuk akun, tempel catatan penjualan di Penjualan, setujui "Baca laporan lewat internet". Dari HP sampai OpenAI belum pernah dicoba dengan akun sungguhan. Selesai bila angkanya muncul di "Sudah benar?". Aturan P33–P39 di `desain/05_aturan_sementara.md` juga menunggu persetujuan.
6. Mata uang masih rupiah saja: `rupiah()` di `Format.kt`, `bacaRupiah()` di `Harga.kt`, uang disimpan tanpa sen, dan ambang seperti Rp25.000 tetap. Sebelum dibuka di luar Indonesia: satu pertanyaan negara di awal, mata uang dan sennya, serta keputusan satuan dan negara lain (`riset/satuan_dan_variabel_negara.md` §11, lokal). Sedang dikerjakan (lihat "Sedang berjalan"). Sampai itu selesai, di Play Console pilih Indonesia saja.
7. Pelacakan pemakaian: apa arti "pengguna aktif", datanya disimpan di mana, dan izinnya mati sejak awal.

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

## Bisa dikerjakan agen

**Sedang berjalan sejak 26 Des 2026: Kloply untuk semua negara** (perintah pemilik; cabang gabungan `global-negara`)
- Agen dijalankan **bergiliran** supaya hemat (permintaan pemilik, 26 Des 2026). Urutannya: `bahasa-otomatis`, `uang-negara`, lalu satuan. Hasil dan catatan penerjemah: `hasil-agen.md` di folder catatan sesi.
- `samakan-prototipe`: tampilan disamakan dengan prototipe. Tinggal menunggu `fitur.yml` 51942614289 lolos, lalu digabung ke `main` dan APK-nya dikirim ke pemilik.
- `bahasa-otomatis`: selesai dan lolos uji mesin, menunggu digabung ke `global-negara`.
- Teks baru yang belum diterjemahkan ke tujuh bahasa: `aplikasi/alat/menunggu_terjemahan.txt`. Jangan rilis selama masih berisi, karena tampilnya dalam bahasa Indonesia.
- Setelah `uang-negara` selesai: isi `pilihanJam12` dari negaranya, tanda minus di teks Arab, tanggal Turki `18.12.26`, dan `BahasaTest.yangDitulisTerbacaLagi` untuk semua bahasa.
- `uang-negara`: negara usaha, mata uang dan sennya, pembaca uang, impor dan ekspor.
- `values-es, pt, ms, vi, th, tr, ar` dan `web/hitung/teks-*.js`: lengkap, dibuat AI, belum dicek penutur asli. Periksa dengan `perl aplikasi/alat/cek_terjemahan.pl <bahasa>`. Setelah cabang lain digabung, teks barunya harus diterjemahkan juga.
- Satuan setempat (jerigen, dus isi N, galon, dan lainnya): auditnya selesai di `riset/audit_input_global.md` (lokal). Kodenya ditulis setelah `bahasa-otomatis` dan `uang-negara`. Yang juga salah di Indonesia: mengganti isi botol ikut mengubah belanja lama, mengganti kemasan di tengah hitungan, dan saran ×1.000.
- Uji akhir juga di Android 8, karena belum pernah diuji padahal `minSdk` 26.
- **Keputusan pemilik, 26 Des 2026:** Amerika Serikat dibuka di putaran pertama, jadi satuannya (lb, oz, fl oz, pint, quart, galon) dan dolar wajib ada. Bahasa bawaan Inggris, diatur pemilik di Play Console; di aplikasi, HP berbahasa lain yang belum didukung juga memakai Inggris.
- Harga langganan per negara: sudah disetujui pemilik (27 Des 2026, `03_harga.md` dan `riset/harga_lintas_negara.md` §0, lokal). Sisanya: pemilik mengisinya manual per negara di Play Console saat produk langganan dibuat.
- `fokus-android8`: papan ketik naik sendiri di Android 8. Tinggal menunggu `aplikasi.yml` dan `fitur.yml` 51973735343 lolos, lalu digabung.
- Listing Play Store berbahasa Inggris: cocokkan `bahasa/04_listing_play_store.md` §4 dengan isi aplikasi, lalu buat screenshot Inggris dengan dolar. Sesudah mata uang digabung.
- Setelah semuanya digabung: tes layar dan emulator, uji silang tanpa emulator, APK, lalu perbarui butir mata uang di bawah.

**Ada tenggatnya**
- Pemulihan status masuk di HP baru (TEK-7): wajib mulai April 2027.

**Menunggu persetujuan pemilik (hasil membandingkan dengan rancangan awal, 26 Des 2026; rinciannya di dokumen lokal pemilik)**
- Beri tahu saat tambahan menu (misalnya extra shot) di laporan kasir tidak ikut dihitung.
- Hitungan 0 atau yang jauh lebih kecil dari biasanya ditanyakan lagi.
- Kata "HPP" di samping "Modal per porsi", karena deskripsi Play Store menyebutnya.
- Mencatat bahan yang dikembalikan ke pemasok. Server sudah menerima jenis `retur`, aplikasinya belum.
- Cara mengambil laporan untuk tiap aplikasi kasir.
- Hasil pertama dalam 1–2 hari lewat 5 bahan, tidak menunggu seminggu.

**Setelah versi pertama**
- Usaha dengan satu tempat mengundang kepala cabang; sekarang harus menambah cabang kedua dulu.
- Satu file kasir berisi beberapa cabang, dan resep yang berbeda di satu cabang (`desain/04_banyak_cabang.md`).
- Email kode masuk berbahasa Inggris, uang berdesimal, nama zona waktu di luar Indonesia, dan tombol "minta link baru" selain lewat WhatsApp.
- Dapur pusat dan gudang.

## Batas yang sudah diketahui

- Di 320 × 640 dengan huruf 200%, syarat perpanjangan di paywall terbaca setelah digulir, tanpa ketukan. BYR-3 hanya melarang syarat di balik ketukan; di ukuran lain syaratnya langsung terlihat.
- Pembacaan foto baru diukur dengan gambar buatan, dan bentuk file kasir berasal dari riset publik.
- Ketepatan AI baru diukur dengan 36 bentuk laporan buatan (110 dari 110 angka benar, tiga putaran, 26 Des 2026), belum dengan laporan asli. Bacaan yang gagal ikut mengurangi jatah 10 kali sehari, dan PDF hanya dibaca sampai 5 halaman.
- Isian yang masih terpilih setelah papan ketik ditutup, lalu tergulir keluar layar, baru kembali terlihat saat diketik.
- Isian di lembar yang ditutup sebelum disimpan bisa dibuka lagi selama pesannya tampil (sekitar 10 detik). Setelah itu hilang.
- Mengurungkan "Masukkan file ekspor" mengembalikan semua catatan, tetapi link hitung yang sedang dibagikan harus dibuat lagi.
- Catatan dari HP lain diambil saat aplikasi terbuka, tiap menit; tidak ada pemberitahuan saat aplikasinya tertutup.
- Kepala cabang yang dikeluarkan kehilangan catatan yang belum terkirim, dan kabarnya hilang bila aplikasinya mati sebelum dibaca.
- Kartu link di WhatsApp untuk tujuh bahasa baru masih bertulisan Inggris; halamannya sudah berbahasa sendiri.
- Bahan dan menu contoh yang sudah terpasang tidak berganti nama saat bahasa diganti.
- Di 320 dp dengan huruf 200%, nama di gelembung Rapor Menu terpotong; nama lengkapnya ada di daftarnya.
- Kiriman bahan yang lupa dicatat cabang asalnya belum bisa dicatat kepala cabang tujuan (P30).
- Di emulator ada jeda gelap sekitar satu detik setelah logo pembuka; penyebabnya kartu grafis tiruan. Perlu dilihat di HP.
- Yang masih terbuka di rumus: `01_mekanisme.md` §13.
- Papan ketik tertentu bisa "membetulkan" nama usaha saat diketik ("Kedai" menjadi "Kendal", terlihat di emulator Android 16). Compose tidak punya cara mematikannya sepenuhnya.
- Saat pertama kali dibuka di HP bertema gelap, logo pembukanya sempat berlatar gelap sebelum aplikasi tampil terang. Berikutnya sudah mengikuti pilihan di aplikasi.
