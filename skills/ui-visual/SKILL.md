---
name: ui-visual
description: Aturan visual Kloply: token warna (terang/gelap), kaca glassmorphism dan fallback kaca palsu, tingkat perangkat, tipografi dan format Rp, ikon, ruang, komponen (bottom nav pil, kartu Bahan hilang, chip, tombol, sheet, input hitung), kontras WCAG, dan daftar anti AI-slop. Pakai saat mendesain layar, membuat mockup, menulis token tema, atau membangun komponen UI.
---

# Skill: UI visual

## Baca dulu

1. `G:/Klop/AGENTS.md`
2. **`G:/Klop/desain/04_perilaku_pengguna.md`: jawab kartu periksa §3 sebelum membuat apa pun** (keputusan pemilik, 24 Des 2026). Perilaku pengguna adalah pertimbangan utama.
2. **`G:/Klop/desain/00_aturan_tertinggi_uiux.md`: wajib paling awal.** Berisi aturan tertinggi (Apple HIG), aturan tertinggi kedua (Laws of UX, NN/g, principles.design), aturan pemilik, dan daftar periksa sebelum menyerahkan. Sebelum membuat komponen, cek "Catatan HIG per topik" di `00_desain_sistem.md`; bila topiknya belum ada, buka situs HIG, catat, lalu terapkan.
3. `G:/Klop/desain/00_desain_sistem.md` (ringkasan dan keputusan; menang bila bertentangan dengan dokumen detail)
3. `G:/Klop/desain/01_visual_warna.md` (token §2, kaca §3, tipografi §4, ruang §5, komponen §6, anti AI-slop §7)
4. `G:/Klop/desain/00_brief_desain.md` (batasan wajib)
5. `G:/Klop/desain/02_motion_interaksi.md` §5 (tingkat perangkat dan aturan blur)
6. `G:/Klop/02_rancangan_produk.md` §1 (isi 4 tab) dan `G:/Klop/00_konsep.md` §6 (kosakata)

**Baca juga: `G:/Klop/bahasa/SKILL.md` untuk semua teks** (label, tombol, judul, pesan kosong, error).

## Aturan inti

- **Arah:** "Jingga Senja di atas Batu Hangat". Latar `#F3F1ED` / gelap `#13110F`, maksimal 2 blob statis per layar.
- **Jingga `#E8650F` hanya untuk aksi dan posisi:** tab aktif, tombol utama, chip terpilih, cincin progres. Tidak untuk makna data, angka Rp, atau status. Teks di atas jingga memakai tinta `#1C1916`; putih hanya untuk ikon.
- **Status selalu warna + bentuk + kata:** Aman ●✓ hijau tua, Perhatikan ▲ oker, Cek dulu ◆ merah mawar. Merah maksimal pil dan garis tepi 3 dp.
- **Angka "Bahan hilang" bertinta netral**, bukan merah, selalu dengan konteks (periode, perbandingan). Rupiah dulu, baru persen.
- **Kaca:** 3 tingkat (L1 kartu, L2 kontrol mengambang, L3 sheet/dialog). Tidak ada kaca di atas kaca. Daftar panjang, form hitung stok, tabel, input, layar impor/error memakai permukaan solid.
- **Blur sungguhan hanya di tingkat Penuh** (API ≥31, RAM ≥6 GB, bukan low-RAM, tidak hemat baterai), maksimal 2 lapis (pil nav + sheet). Selain itu kaca palsu. Blob tidak pernah di-blur realtime.
- **Kontras WCAG AA:** 4,5:1 teks normal, 3:1 teks besar, ikon, dan batas input. Hitung dengan rumus di `01_visual_warna.md` §2.6 pada komposit terburuk (blob + isi kaca), bukan di latar polos.
- **Tipografi:** Inter (sans serif modern, keputusan pemilik 20 Des 2026); angka `tnum`. Tidak ada teks < 12 sp. Teks ≤14 sp di atas kaca minimal Medium 500. Uji font scale 200%.
- **Format angka:** `Rp1.240.000`, desimal koma hanya untuk satuan (`1,5 kg`). Selisih ditulis dengan kata ("kurang 9 potong").
- **Ruang dan sentuh:** grid 4 dp, radius kartu 24, sentuh minimal 48 dp, tombol −/+ hitung 56 dp.
- **Pembaca layar:** isian atau tombol tidak disembunyikan dengan `alpha(0f)`, karena Android menganggapnya tidak ada; beningkan hurufnya saja. Kepala yang menempel tidak digambar di atas daftar (`zIndex`), karena TalkBack melewatkannya beserta tombolnya. Jadikan isinya bagian dari daftar, lalu gambar latarnya di belakang (contoh: `KepalaBeranda.kt`). Urutan bacanya diperiksa oleh "Uji di beberapa Android", 25 Des 2026.
- **Ikon:** Phosphor, Regular untuk UI, Fill hanya tab aktif. Tanpa emoji, 3D, atau ikon warna-warni.
- **Token netral platform** (`kategori.peran.varian`) dengan catatan untuk Flutter dan Compose.

## Checklist selesai

- [ ] Hanya token dari `01_visual_warna.md` yang dipakai; token baru ditandai [D] (perlu disetujui pemilik) dengan rasio kontras hasil hitung.
- [ ] Setiap pasangan teks/latar baru dihitung kontrasnya, terang dan gelap.
- [ ] Layar diperiksa terhadap 16 butir anti AI-slop (§7).
- [ ] Jingga dipakai sesuai peta per layar (§2.5).
- [ ] Ada versi kaca palsu dan versi mode gelap.
- [ ] Tata letak tahan teks Indonesia panjang dan font scale 200%.
- [ ] Semua teks lolos `bahasa/SKILL.md`.

## Tombol dan bilah atas

- **Menunggu:** warna tombol tetap, spinner 18 dp garis 2 dp di kiri label, lebar tidak berubah (butir 61 di `desain/00_aturan_tertinggi_uiux.md`).
- **Belum siap:** latar `sunk`, teks `t2`, tanpa bayangan, kontras minimal 4,5:1. Jangan memakai opacity. Kalimat yang kurang 14 sp di atas tombol (butir 62).
- **Bilah atas sub halaman:** menempel, ikon dan judul sejajar tengah (selisih maksimal 1 px), latar pekat hanya saat isi lewat di belakangnya (butir 64).

## Slider dan gelembung

- **Slider:** jalur 8 dp tanpa garis tepi, bagian terisi jingga, tombol geser putih 28 dp berbayang lembut. Nilai tampil di kanan judul, batas bawah dan atas di bawah jalur. Jangan memakai tampilan bawaan sistem, karena jalurnya menghitam.
- **Gelembung:** kaca tembus pandang, cahaya dari kiri atas, tepi halus sewarna gelembungnya, tanpa bayangan jatuh. Warna rata hanya bila "Efek kaca" dimatikan (butir 68). Teks minimal 4,5:1 di titik terburuk.

## Larangan

- Gradien ungu-biru, kartu premium holografis, tombol sparkle/AI, glow/neon, emoji, ilustrasi 3D (kecuali satu gambar di `01_visual_warna.md` §6.10), maskot.
- Merah dominan: angka hero merah, banner merah, tombol merah solid.
- Teks langsung di atas blob, atau teks abu terang di atas kaca.
- Grid kartu seragam tanpa hierarki; kaca di semua permukaan.
- Istilah Inggris di UI ("Dashboard", "Insight", "Upgrade").
- Warna status di chip, palet grafik, atau label Rapor Menu.
