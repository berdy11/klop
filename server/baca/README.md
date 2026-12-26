# Membaca laporan dengan AI

Untuk laporan penjualan yang bentuknya tidak dikenali HP: file kasir, PDF, catatan WhatsApp, dan foto. Keputusan pemilik, 26 Des 2026: memakai OpenAI, file dan catatan untuk semua yang masuk akun, foto untuk paket berbayar (selama batas langganan menyala).

## Cara kerjanya

1. HP selalu membaca sendiri dulu. Bila hasilnya meragukan dan pengguna sudah menyetujui "Baca laporan lewat internet", isinya dikirim ke fungsi `baca-penjualan`.
2. Fungsi ini memeriksa akun, jatah, dan belanja harian (`baca_mulai`), lalu meneruskannya ke OpenAI.
3. Jawabannya tidak dipercaya begitu saja (`aplikasi/mesin/.../Bantuan.kt`):

| Bentuk | Yang dijawab AI | Angkanya dari mana |
|---|---|---|
| Tabel (Excel, CSV, ODS, tabel di Word) | Letak kolom dan barisnya saja | Dibaca aplikasi dari file asli, jadi file ribuan baris tetap utuh |
| Catatan, PDF, isi yang tidak beraturan | Nama, angka, dan nomor barisnya | Harus ketemu di baris itu; kalau tidak, ditandai dan tampil di atas |
| Foto | Nama dan angkanya | Dibandingkan dengan bacaan HP; yang berbeda ditandai bersama potongan fotonya |

4. Pengguna memeriksa hasilnya di "Sudah benar?". Setelah disimpan, letak kolomnya diingat di HP, sehingga laporan berikutnya dari kasir yang sama tidak dikirim lagi.

## Data yang keluar dari HP

- File: paling banyak 160 baris contoh. Kolom yang judulnya menyebut kasir, pelanggan, telepon, email, atau alamat dibuang; nomor telepon dan email di sel lain juga.
- Catatan dan PDF: paling banyak 400 baris tulisan, tanpa nama pengirim WhatsApp, nomor telepon, dan email.
- Foto: JPEG hitam putih, lebar 1600 titik, utuh.
- Server Kloply tidak menyimpan isinya; hanya banyak dan biaya per hari (`inti.baca`). OpenAI menyimpan catatan penyalahgunaan paling lama 30 hari dan tidak melatih AI dengannya (https://developers.openai.com/api/docs/guides/your-data, dibuka 26 Des 2026).

## Batas [D]

10 bacaan per akun per hari (yang gagal ikut dihitung). Belanja semua pengguna paling banyak US$0,33 per hari, di `inti.setelan.baca_harian`; 0 mematikannya tanpa memasang ulang. Model `gpt-5.6-luna`, bisa diganti dengan rahasia `OPENAI_MODEL` ke model yang tarifnya ada di `alur.ts`.

## Memasang

1. `server/usaha/004_bantuan_baca.sql`, setelah 003.
2. Fungsi `baca-penjualan` dari folder ini, dengan pemeriksaan JWT menyala (`supabase/config.toml`).
3. **Pemilik sendiri**: buat kunci khusus Kloply di https://platform.openai.com/api-keys, beri batas belanja, lalu tempel di Supabase, Edge Functions, Secrets, dengan nama `OPENAI_API_KEY`. Sampai itu diisi, fungsinya menjawab `belum_siap` dan aplikasi memakai bacaan HP.

## Menguji

- `deno test --no-lock uji/`: tanpa AI sungguhan, dijalankan `usaha.yml`.
- `ketepatan.yml` (dijalankan dengan tangan): 36 bentuk laporan buatan dibaca AI sungguhan lewat kode aplikasi. Butuh rahasia GitHub `KLOPLY_OPENAI_KUNCI`. Syarat lolosnya: tidak ada angka salah yang lewat tanpa ditandai, dan minimal 90% benar. Jalankan tiga kali setiap kali petunjuk atau modelnya berubah: jawaban AI bisa berbeda, dan satu putaran yang lolos belum membuktikan apa-apa. Satu putaran sekitar US$0,015. Setelah itu pasang ulang fungsinya.
