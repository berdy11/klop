# PROGRES.md: sisa pekerjaan Kloply

Dibaca setiap agen setelah `AGENTS.md`, di awal sesi dan **setelah percakapan dipadatkan**. Isinya hanya yang belum selesai.

- **Ada sisa atau masalah baru:** tulis satu baris saat itu juga.
- **Sudah selesai:** hapus barisnya. Jangan dicoret, jangan dicentang, dan jangan menulis log. Riwayat ada di `git log`; catatan lama yang lengkap ada di `git show f0d7e0d:PROGRES.md`.
- Batas ukuran sekitar 10 KB. Cara lengkapnya: `skills/agen/catat-sisa-kerja/SKILL.md`.
- Repo ini publik: jangan menulis isi dokumen bisnis, kunci, nomor telepon, atau alamat email pribadi.

## Posisi (25 Des 2026)

- **Aplikasi Android** (`aplikasi/`): semua fitur inti untuk satu usaha sudah ada dan lolos uji di emulator Android 9, 13, dan 16. Prototipe layarnya di `prototipe/index.html`.
- **Server:** akun, cadangan, dan link hitung menyala. Halaman karyawan di `go.kloply.cloud`.
- **APK terbaru untuk dicoba:** `aplikasi/build/kloply-0.1-uji.apk` (hanya di komputer pemilik), nomor 140 (rakitan 51806818685).
- **Belum pernah diuji:** iPhone sungguhan, file dan foto dari kasir asli, dan pemakaian di kafe. APK setelah 24 Des belum dilaporkan hasilnya dari HP sungguhan.

## Menunggu pemilik

**Keputusan**
1. Aturan sementara di `desain/05_aturan_sementara.md`: empat disarankan diubah (U1–U4), sisanya disarankan tetap. Cukup jawab "setuju semua" atau sebut nomornya.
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
5. Bunyi dan getar tidak terasa di HP pemilik (dilaporkan 25 Des 2026). Getarnya sudah dibuat sendiri dan sakelarnya diperbaiki; bunyinya belum diketahui sebabnya. Dibutuhkan: merek HP dan tulisan di bawah "Suara" dan "Getaran" di tab Lainnya. Selesai bila keduanya terasa di HP itu.
6. Coba APK di HP: papan ketik, dan ganti HP lewat masuk email. Coba kolom nama di link hitung, juga di iPhone bila ada.
7. Kumpulkan file ekspor dan foto laporan dari kasir asli, lalu pakai di satu kafe.
8. Uji tertutup: 12 penguji selama 14 hari (AKN-1).
9. Cek merek "Kloply" di DJKI dan WIPO, dan kemiripan logonya. `kloply.com` milik pihak lain.
10. Supabase berbayar sebelum ada pelanggan, karena proyek gratis dijeda bila sepi seminggu.

## Bisa dikerjakan agen

**Sedang berjalan:** uji lengkap di `main` untuk APK 140, rakitan 51806818675. Betulkan bila ada yang gagal, lalu hapus baris ini.

**Fitur besar yang belum ada**
- **Cabang dan kepala cabang:** ganti cabang, Pindah bahan, undangan. Rancangan di `desain/04_banyak_cabang.md`. Butuh data per cabang di HP dan server; cabang dirujuk dengan ID dan ditandai tutup, bukan dihapus. Belum diputuskan: catatan kepala cabang langsung mengubah stok, atau menunggu cabang asal? Membukanya bergantung pada paket.
- **Langganan:** setelah ada perintah pemilik. Termasuk verifikasi di server, `batas_cabang`, cegah uji coba berulang, pengingat 2 hari sebelum masa coba selesai, dan masa tenggang.
- **Dua HP dengan satu akun** saling mengambil catatan. Dikerjakan bersama cabang.
- **Bahasa lain:** teks aplikasi dan halaman karyawan, tanda desimal, uang berdesimal (`Format.kt`), nama zona waktu, dan tombol "minta link baru" selain WhatsApp.

**Lebih kecil**
- Takaran contoh untuk menu warung, bakeri, dan makanan kafe: belum ada sumber yang bisa dibuka, jangan dikarang. Dicoba 25 Des 2026: buku SMK Restoran di `mirror.unpad.ac.id` sudah hilang; PDF "Roti manis" di `repository.ipb.ac.id` servernya sedang mati, coba lagi. Selesai bila tiap takaran punya sumber dan jumlah porsinya, atau pemilik memilih tetap kosong (M3).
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
