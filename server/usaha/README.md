# Data usaha bersama

> Status: **terpasang di Supabase** sejak 23 Des 2026 (proyek Kloply, Singapura, paket gratis) sebagai migrasi `001_usaha`, dan `002_akun_cadangan` sejak 24 Des 2026. SQL diuji lebih dulu di Postgres sementara (`tes.sql`, GitHub Actions). Perubahan berikutnya ditulis sebagai file baru; jangan mengubah file yang sudah terpasang.
>
> `002_akun_cadangan.sql` berisi ganti nama usaha, hapus akun, jenis catatan `setelan`, dan indeks `kejadian.oleh`. Disetujui pemilik dan dipasang 24 Des 2026.

Dasar: keputusan pemilik 23 Des 2026 (kepala cabang memakai HP sendiri), `desain/04_banyak_cabang.md`, `01_mekanisme.md` §12, `kebijakan/google_play.md` PRV-6 dan PRV-7.

## Siapa bisa apa

| | Pemilik | Kepala cabang | Karyawan |
|---|---|---|---|
| Akun | Perlu bila mau cadangan atau lebih dari satu orang | Perlu | Tidak, cukup link hitung (`server/relay`) |
| Hitung, belanja, terbuang, pindah bahan | Semua cabang | Cabangnya | Hitung lewat link |
| Menu dan resep | Ubah | Dipakai menghitung, tidak bisa diubah | – |
| Laporan bahan | Semua cabang | Cabangnya | – |
| Harga jual, Rapor Menu, langganan, cabang, undangan | Ya | – | – |

Pembatasan ada di database (RLS dan fungsi), bukan hanya di tampilan.

## Alur

1. Tanpa akun, semua data tetap di HP dan fungsi inti berjalan.
2. Setelah pemilik masuk, HP mengirim catatannya lewat `kejadian_kirim`. Itu sekaligus menjadi cadangan.
3. Pemilik membuat undangan untuk satu cabang. Kode acak dikirim lewat WA, berlaku 3 hari [D], sekali pakai. Server hanya menyimpan hash-nya.
4. Kepala cabang masuk dengan akunnya, melihat undangan, lalu menerima.
5. Tiap HP meminta catatan "setelah nomor sekian". Nomor urut dibuat server per usaha.

## Cadangan dari HP

Dikerjakan `aplikasi/app/src/main/kotlin/app/kloply/` (`Sambungan.kt`, `Akun.kt`, `IsiCadangan.kt`, `Cadangan.kt`).

- Setiap bahan, menu, resep, harga jual, penjualan, belanja, hitungan, dan setelan punya kunci sendiri. Yang berubah dikirim sebagai kejadian baru dengan kunci yang sama; yang dihapus dikirim sebagai `batal`, atau dengan tanda `hapus` untuk menu dan bahan.
- Id kejadian dihitung dari HP, kunci, versi, dan isinya, jadi kiriman yang diulang tidak tercatat dua kali.
- Harga jual selalu dikirim terpisah (`harga_jual`), supaya nanti tidak terbaca kepala cabang.
- Dikirim 3 detik setelah ada perubahan [D] dan dicoba lagi tiap 60 detik bila tidak tersambung [D], selama aplikasinya terbuka.
- Isi HP hanya diganti cadangan bila HP itu masih kosong, atau bila pengguna memilihnya sendiri.
- **Batas sekarang:** dua HP dengan akun yang sama sama-sama mengirim, tetapi belum saling mengambil catatan. Itu dikerjakan bersama fitur cabang.

## Keadaan khusus

| Keadaan | Yang terjadi |
|---|---|
| Tanpa sinyal | Catatan menunggu di HP, lalu terkirim. Kiriman ulang tidak tercatat dua kali |
| Dua HP mencatat bersamaan | Keduanya masuk; tidak ada yang tertimpa |
| Salah catat | Catatan `batal`, bukan mengubah catatan lama |
| Kepala cabang dikeluarkan | Akses server langsung hilang; aplikasinya wajib menghapus salinan di HP itu saat tersambung |
| Kepala cabang pindah cabang | HP mengambil ulang dari nomor 0 |
| Cabang ditutup | Tidak menerima catatan baru; catatan lama tetap ada |
| Akun pemilik dihapus | Semua datanya di server ikut terhapus; catatan di HP tetap ada |
| Server dijeda atau rusak | Aplikasi tetap berjalan; catatan menunggu di HP dan keadaannya tertulis di Lainnya |
| Sesi berakhir | Cadangan berhenti, pengguna diminta masuk lagi, catatan di HP tetap ada |

## Data yang disimpan

Nama usaha, cabang, dan panggilan; email di Supabase Auth; bahan, menu, resep, harga, penjualan, belanja, dan hitungan stok; jenis usaha, jam hitung, dan batas selisih. Tidak ada data pembeli. Semuanya baru dikirim setelah pengguna masuk.

Berbeda dengan relay, isinya terbaca oleh server karena harus dibagi per cabang. Ini wajib ditulis di kebijakan privasi dan formulir Data safety.

## Hasil periksa di Supabase, 23 Des 2026

- Tanpa akun: tidak bisa membaca, menulis, atau menjalankan fungsi apa pun. Dengan akun: tidak bisa menulis langsung ke tabel.
- Peringatan "SECURITY DEFINER" pada 10 fungsi memang disengaja: fungsi itu satu-satunya jalan menulis dan masing-masing memeriksa hak pemanggil.
- `inti.undangan` tanpa aturan baca juga disengaja: tidak boleh dibaca siapa pun.
- Indeks pada `kejadian.oleh`, supaya hapus akun tetap cepat, ada di `002_akun_cadangan.sql`.

## Hasil periksa di Supabase, 24 Des 2026 (setelah 002)

- Isi ketiga fungsi di server sama dengan file di repo. Tanpa akun, tidak satu pun bisa dijalankan.
- Dicoba dengan akun buatan di dalam transaksi yang dibatalkan: membuat usaha, mengirim `setelan` dan `belanja`, mengganti nama, lalu menghapus akun. Tidak ada sisa di tabel mana pun, dan akun lain tidak tersentuh.
- Peringatan "SECURITY DEFINER" menjadi 12 fungsi; alasannya sama seperti di atas. Peringatan kata sandi bocor tidak berlaku, karena masuknya tanpa kata sandi.

## Sebelum dipakai pengguna

- [x] Pemilik menyetujui rancangan ini (23 Des 2026).
- [x] Terpasang di proyek Kloply.
- [x] Cara masuk dipilih pemilik, 23 Des 2026: Google dan email. Pengaturannya di bawah.
- [x] `002_akun_cadangan.sql` disetujui pemilik dan dipasang (24 Des 2026).
- [x] Kunci server untuk aplikasi ditempel pemilik di GitHub (24 Des 2026).
- [ ] Paket Pro sebelum ada pelanggan: proyek gratis bisa dijeda bila sepi.
- [ ] Halaman web untuk meminta hapus akun (PRV-6).
- [ ] `batas_cabang` diisi oleh verifikasi langganan.
- [ ] Pembatas jumlah permintaan per akun.

## Kunci server untuk aplikasi

Aplikasi memakai kunci **publik** (publishable, berawalan `sb_publishable_`). Kunci itu tetap tidak ditulis di repo. Rakitan mengambilnya dari rahasia GitHub Actions; tanpa kunci, baris akun dan cadangan tidak ditampilkan.

1. Pemilik menyalin kunci publishable dari Supabase: Project Settings, lalu API Keys.
2. Pemilik menempelkannya di GitHub: Settings, Secrets and variables, Actions, New repository secret, dengan nama `KLOPLY_SERVER_KUNCI`.
3. Jalankan ulang alur "Aplikasi Kloply". APK berikutnya sudah bisa masuk.

Jangan memakai kunci `sb_secret_` atau `service_role`; rakitannya akan menolak.

## Pengujian

`.github/workflows/usaha.yml` menjalankan `tes.sql` (hak akses), lalu menjalankan kode cadangan aplikasi yang sebenarnya lewat PostgREST dan Postgres sementara (`uji_postgrest.sql`). Supabase Auth ditiru di sana.

## Pengaturan masuk

Sumber: dokumentasi Supabase [Login with Google](https://supabase.com/docs/guides/auth/social-login/auth-google), [Passwordless email](https://supabase.com/docs/guides/auth/auth-email-passwordless), dan [Custom SMTP](https://supabase.com/docs/guides/auth/auth-smtp), dibuka 23 Des 2026.

**Email (kode 6 angka, tanpa kata sandi)**

- [ ] SMTP, domain pengirim, lalu templat: ikuti `server/email/README.md`. SMTP harus lebih dulu, karena templat proyek ini terkunci sebelum SMTP terpasang.
- Akun dibuat otomatis saat kode pertama cocok, jadi daftar dan masuk memakai langkah yang sama.

**Google**

- [ ] Google Cloud: dua OAuth client ID, Web dan Android. Yang Android memakai sidik jari SHA-1 kunci penanda tangan; versi uji dan versi rilis masing-masing didaftarkan.
- [ ] Data Access: tambahkan `openid` (email dan profil sudah bawaan). Lengkapi Branding; peninjauan merek bisa beberapa hari kerja.
- [ ] Supabase: isi semua client ID di penyedia Google, yang Web paling depan.
- Aplikasi memakai client ID **Web** dan mengirim nonce. "Skip Nonce Check" tetap mati.
- Tombol Google belum ditampilkan di aplikasi sampai langkah di atas selesai.
- Client secret diisi pemilik langsung di dasbor Supabase bila diminta; jangan masuk ke repo atau chat.
