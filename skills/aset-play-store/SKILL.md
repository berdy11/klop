---
name: aset-play-store
description: Aturan membuat aset toko Google Play untuk Kloply: screenshot ponsel (ukuran resmi, 5–8 gambar, urutan cerita), feature graphic 1024×500, ikon 512×512, alt text, headline dari panduan listing, gaya visual Kloply, larangan klaim menurut kebijakan Play, dan uji keterbacaan thumbnail. Pakai saat mendesain, menulis, atau memeriksa aset dan listing Play Store.
---

# Skill: aset Play Store

## Baca dulu

1. `G:/Klop/AGENTS.md`
2. **`G:/Klop/bahasa/SKILL.md` (wajib) dan `G:/Klop/bahasa/04_listing_play_store.md`**: sumber semua headline, judul, deskripsi singkat, dan alt text
3. `G:/Klop/00_konsep.md` §3 (judul aplikasi, tagline, 5 judul screenshot), §5 (netral merek), §8.5 (ASO)
4. `G:/Klop/desain/00_desain_sistem.md` dan `G:/Klop/desain/01_visual_warna.md` (warna, tipografi, komponen, anti AI-slop §7)
5. `G:/Klop/skills/ui-visual/SKILL.md` (layar yang ditampilkan harus mengikuti sistem desain)
6. Dokumentasi resmi, buka ulang sebelum mulai karena bisa berubah: https://support.google.com/googleplay/android-developer/answer/9866151 (dibuka 19 Des 2026)

## Spesifikasi resmi Google Play [S]

Dari halaman Play Console Help di atas (dibuka 19 Des 2026):

| Aset | Aturan |
|---|---|
| Ikon | PNG 32-bit dengan alpha, 512 × 512 px, maks 1024 KB. Tanpa badge atau teks peringkat, harga, atau kategori Play |
| Feature graphic | JPEG atau PNG 24-bit tanpa alpha, 1024 × 500 px |
| Screenshot ponsel | 2–8 gambar, PNG/JPEG maks 8 MB, sisi 320–3.840 px, sisi panjang ≤ 2,3× sisi pendek, 9:16 atau 16:9 |
| Syarat layak dipromosikan | Minimal 4 screenshot, resolusi minimal 1080 px: potret 9:16 minimal 1080 × 1920 |
| Alt text | ≤ 140 karakter, tidak diawali "photo of" / "image of" (padanan Indonesia: "foto…", "gambar…") |

Keputusan Kloply: screenshot potret **1080 × 1920 px**, PNG [D].

## Aturan inti

- **Jumlah 5–8 screenshot** dengan urutan cerita dari `00_konsep.md` §3:
  1. Bahan hilang dalam Rp (gula aren / kopi susu) → layar Beranda.
  2. Selisih per bahan (ayam geprek kurang 9 potong) → detail bahan.
  3. Bukan alat tuduh (siapa ganti minus) → kemungkinan penyebab + kalimat "bukan bukti".
  4. Untung atau nombok (es teh manis) → Rapor Menu.
  5. Netral kasir (impor laporan kasir atau rekap manual) → layar impor.
  6–8 (opsional) [D] (perlu disetujui pemilik): hitung stok <7 menit, kartu WA mingguan, offline + cadangan Drive.
- **Headline diambil dari `bahasa/04_listing_play_store.md`**, bukan ditulis ulang di sini. Bila berbeda dengan `00_konsep.md` §3, ikuti `bahasa/` dan catat perbedaannya.
- **Dua screenshot pertama** harus menjelaskan Kloply tanpa membaca deskripsi: angka Rp hilang + per bahan.
- **Teks headline ≤ 20% luas gambar**, besar dan tidak padat [S].
- **Gaya visual mengikuti `desain/`:** latar batu hangat, satu aksen jingga, kaca hanya pada kartu yang memang kaca, status warna + bentuk + kata, angka Rp bertinta netral.
- **Data contoh rekaan yang wajar** dan konsisten antar-screenshot (nama kedai fiktif, harga masuk akal), bukan data pengguna asli.
- **Uji thumbnail [D]:** perkecil setiap screenshot ke lebar 200 px dan ke grayscale. Headline dan angka utama harus tetap terbaca dan status tetap bisa dibedakan.
- **Feature graphic:** satu pesan (tagline atau janji), logo Kloply, tanpa layar penuh yang padat teks.

## Cara merakit

1. Layarnya dari aplikasi yang sebenarnya: tes `toko*` di `aplikasi/app/src/test/kotlin/app/kloply/LayarTest.kt`, dirakit GitHub Actions. Hasil unduhannya disimpan di `desain/toko/layar/`.
2. Susunan gambar, judul, grafis fitur, dan ikon: `desain/toko/gambar.html`, `grafis-fitur.html`, dan `ikon.html`.
3. `bash desain/toko/rakit.sh` menulis semuanya ke `desain/toko/hasil/` dengan ukuran resmi.
4. Lihat setiap gambar pada ukuran penuh, lebar 200 px, dan abu-abu sebelum dipakai. Jawaban isian Play Console ada di `kebijakan/isian_play_console.md`.

## Checklist selesai

- [ ] Ukuran, format, dan jumlah sesuai tabel di atas, dicek ulang di halaman resmi pada hari pengerjaan.
- [ ] Urutan cerita 1–5 terpenuhi; tambahan 6–8 disetujui pemilik.
- [ ] Semua teks berasal dari `bahasa/04_listing_play_store.md` dan lolos `bahasa/SKILL.md`.
- [ ] Alt text ditulis untuk setiap gambar.
- [ ] Lolos uji thumbnail 200 px dan grayscale.
- [ ] Tidak ada satu pun pelanggaran di daftar Larangan.
- [ ] File sumber desain dan ekspor disimpan di folder proyek, tanpa font atau gambar berlisensi tidak jelas.

## Larangan

Dari kebijakan Play [S]:
- Kata "Best", "#1", "Top", "New", "Free", "Discount", "Sale", "Million Downloads" dan padanannya ("Terbaik", "No. 1", "Baru", "Gratis", "Diskon", "Promo"). Di feature graphic "Gratis" juga dilarang.
- Klaim peringkat, penghargaan, testimoni, harga, atau promosi di screenshot.
- Ajakan "Unduh sekarang", "Pasang sekarang", "Coba sekarang".
- Badge Google Play atau toko lain, **gambar perangkat (bingkai HP)**, dan merek dagang pihak ketiga tanpa izin.
- Teks yang cepat basi (tanggal, "akhir tahun").

Dari aturan Kloply:
- Logo atau tampilan aplikasi kasir lain (Moka, Majoo, dll.).
- Janji penghematan tertentu ("hemat Rp2 juta").
- Kata "pencurian", gambar yang menyudutkan karyawan, merah dominan.
- Emoji, sparkle/AI, gradien ungu-biru, mockup 3D melayang.
