# Catatan awal backend

> **Diperbarui 23 Des 2026:** pengguna yang masuk dengan akun menyimpan datanya di Supabase (`server/usaha/README.md`). Bagian "tidak disimpan permanen" dan "cadangan di Google Drive" di bawah sudah tidak berlaku.

Status: belum final. Backend dibahas setelah UI/UX selesai. Dibuat 19 Des 2026.

## Seberapa banyak data di server?

**Sedikit.** Kloply dirancang offline-first (lihat `01_mekanisme.md` §12):
- Data utama ada di HP pengguna: resep, penjualan, hitung stok, dan riwayat.
- Cadangannya disimpan di Google Drive milik pengguna sendiri.
- Server hanya dibutuhkan untuk dua hal:
  1. **Relay link hitung karyawan.** Isinya hasil hitung puluhan bahan per kiriman, berlaku 12 jam, lalu dihapus setelah diterima pemilik.
  2. **Verifikasi langganan Google Play:** cek token pembelian dan notifikasi status langganan. Rinciannya di tahap paywall.

Perkiraan kasar, perlu dihitung ulang saat skema dibuat:
- Satu kiriman hitung (15–50 baris) ≈ beberapa KB.
- Seribu outlet aktif × 7 kiriman per minggu ≈ di bawah 100 MB per bulan, dan sebagian besar dihapus setelah diterima.

## Supabase gratis (dicek 19 Des 2026, wajib cek ulang di supabase.com/pricing)

| Batas | Paket gratis |
|---|---|
| Proyek aktif | 2 |
| Database | 500 MB per proyek |
| Pengguna aktif bulanan (MAU) Auth | 50.000 |
| Egress | 5 GB |
| Penyimpanan file | 1 GB |
| Jeda otomatis | Proyek dijeda setelah 1 minggu tidak aktif |
| Pro | US$25 per bulan per organisasi |

**Kesimpulan:** paket gratis cukup untuk tahap uji dan awal peluncuran, karena server Kloply hanya relay kecil.

Risikonya ada pada jeda otomatis. Kalau sepi seminggu, misalnya saat uji coba, link hitung bisa gagal sampai proyek dibangunkan. Karena itu, sebelum dipakai pelanggan berbayar, pindah ke Pro.

Hitungan titik impas (perkiraan): US$25 ≈ Rp400 ribu. Itu setara pendapatan bersih dari sekitar 14 pelanggan Pro bulanan, dengan asumsi ±Rp29.900 per pelanggan setelah potongan Google dan PPN.

## Keputusan

Kandidat utama adalah Supabase, mengikuti preferensi pemilik. Aturannya:
- Data usaha pengguna tidak disimpan permanen di server.
- Kunci dan rahasia tidak pernah masuk ke folder proyek.
