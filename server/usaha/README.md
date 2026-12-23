# Data usaha bersama

> Status: **terpasang di Supabase** sejak 23 Des 2026 (proyek Kloply, Singapura, paket gratis) sebagai migrasi `001_usaha`. SQL diuji lebih dulu di Postgres sementara (`tes.sql`, GitHub Actions). Perubahan berikutnya ditulis sebagai file baru `002_...sql`; jangan mengubah `001_usaha.sql`.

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

## Keadaan khusus

| Keadaan | Yang terjadi |
|---|---|
| Tanpa sinyal | Catatan menunggu di HP, lalu terkirim. Kiriman ulang tidak tercatat dua kali |
| Dua HP mencatat bersamaan | Keduanya masuk; tidak ada yang tertimpa |
| Salah catat | Catatan `batal`, bukan mengubah catatan lama |
| Kepala cabang dikeluarkan | Akses server langsung hilang; aplikasinya wajib menghapus salinan di HP itu saat tersambung |
| Kepala cabang pindah cabang | HP mengambil ulang dari nomor 0 |
| Cabang ditutup | Tidak menerima catatan baru; catatan lama tetap ada |
| Akun pemilik dihapus | Semua datanya di server ikut terhapus |

## Data yang disimpan

Nama usaha, cabang, dan panggilan; email di Supabase Auth; bahan, menu, resep, harga, penjualan, belanja, dan hitungan stok. Tidak ada data pembeli.

Berbeda dengan relay, isinya terbaca oleh server karena harus dibagi per cabang. Ini wajib ditulis di kebijakan privasi dan formulir Data safety.

## Hasil periksa di Supabase, 23 Des 2026

- Tanpa akun: tidak bisa membaca, menulis, atau menjalankan fungsi apa pun. Dengan akun: tidak bisa menulis langsung ke tabel.
- Peringatan "SECURITY DEFINER" pada 10 fungsi memang disengaja: fungsi itu satu-satunya jalan menulis dan masing-masing memeriksa hak pemanggil.
- `inti.undangan` tanpa aturan baca juga disengaja: tidak boleh dibaca siapa pun.
- Saran untuk migrasi berikutnya: indeks pada `kejadian.oleh`, supaya hapus akun tetap cepat.

## Sebelum dipakai pengguna

- [x] Pemilik menyetujui rancangan ini (23 Des 2026).
- [x] Terpasang di proyek Kloply.
- [x] Cara masuk dipilih pemilik, 23 Des 2026: Google dan email. Pengaturannya di bawah.
- [ ] Paket Pro sebelum ada pelanggan: proyek gratis bisa dijeda bila sepi.
- [ ] Halaman web untuk meminta hapus akun (PRV-6).
- [ ] `batas_cabang` diisi oleh verifikasi langganan.
- [ ] Pembatas jumlah permintaan per akun.

## Pengaturan masuk

Sumber: dokumentasi Supabase [Login with Google](https://supabase.com/docs/guides/auth/social-login/auth-google), [Passwordless email](https://supabase.com/docs/guides/auth/auth-email-passwordless), dan [Custom SMTP](https://supabase.com/docs/guides/auth/auth-smtp), dibuka 23 Des 2026.

**Email (kode 6 angka, tanpa kata sandi)**

- [ ] Templat "Magic link or OTP" **dan** "Confirm sign up" memakai `{{ .Token }}` tanpa tautan. Bila salah satu terlewat, pengguna baru menerima tautan, bukan kode.
- [ ] SMTP sendiri sebelum dipakai pengguna. Pengirim bawaan hanya mengirim ke anggota tim proyek, 2 email per jam. Setelah SMTP dipasang, batas awalnya 30 per jam dan bisa dinaikkan.
- [ ] Domain untuk alamat pengirim, misalnya `kloply.app`.
- Akun dibuat otomatis saat kode pertama cocok, jadi daftar dan masuk memakai langkah yang sama.

**Google**

- [ ] Google Cloud: dua OAuth client ID, Web dan Android. Yang Android memakai sidik jari SHA-1 kunci penanda tangan; versi uji dan versi rilis masing-masing didaftarkan.
- [ ] Data Access: tambahkan `openid` (email dan profil sudah bawaan). Lengkapi Branding; peninjauan merek bisa beberapa hari kerja.
- [ ] Supabase: isi semua client ID di penyedia Google, yang Web paling depan.
- Aplikasi memakai client ID **Web** dan mengirim nonce. "Skip Nonce Check" tetap mati.
- Client secret diisi pemilik langsung di dasbor Supabase bila diminta; jangan masuk ke repo atau chat.
