---
name: konsep-produk
description: Aturan untuk mengubah konsep Kloply: masalah, solusi, nama, positioning terhadap pesaing, target pengguna, peta fitur MVP/nanti/tidak dibuat, prinsip desain produk, dan akuisisi. Pakai saat menambah, membuang, atau memindahkan fitur, mengubah janji produk, atau menanggapi temuan pesaing.
---

# Skill: konsep produk

## Baca dulu

1. `G:/Klop/AGENTS.md`
2. `G:/Klop/00_konsep.md` (masalah, identitas, pengguna, posisi, kosakata §6)
3. `G:/Klop/02_rancangan_produk.md` (navigasi, peta fitur, celah & solusi, keputusan §5, lima prinsip §6, belum terbukti §7)
4. `G:/Klop/riset/ulasan_kompetitor.md` dan `G:/Klop/riset/brief_agen.md` (batasan wajib)
5. `G:/Klop/03_harga.md` bila perubahan menyentuh paket
6. `G:/Klop/01_mekanisme.md` bila fitur menyentuh hitungan (lalu pakai skill `mekanisme-rumus`)

## Aturan inti

- **Janji produk tetap:** "Berapa rupiah bahan hilang tiap minggu, bahan apa, dan kemungkinan sebabnya" dari laporan kasir + hitung stok 10 menit (`00_konsep.md` §3).
- **Posisi:** pendamping kasir, bukan pengganti. Netral merek. Iklan dan teks tidak menjelekkan merek mana pun (§5).
- **Lima prinsip desain** (`02_rancangan_produk.md` §6) dipakai sebagai saringan setiap fitur:
  1. Sedikit hitung, banyak makna.
  2. Selalu ada isian bawaan.
  3. Jujur soal ketidakpastian.
  4. Bukan alat tuduh.
  5. Mandiri dan tahan banting (offline, netral kasir, bisa dijalankan satu orang).
- **Fitur baru harus menjawab keluhan nyata** dari `riset/ulasan_kompetitor.md` atau celah di `02_rancangan_produk.md` §4. Sebut nomornya.
- **Daftar "Tidak dibuat"** (`02_rancangan_produk.md` §3) hanya boleh dibuka lagi dengan alasan tertulis dan persetujuan pemilik.
- **Solo founder:** tanpa sales, tanpa integrasi API kasir di awal, tanpa urusan hukum berat, patuh UU PDP (`brief_agen.md`).
- **Navigasi tetap 4 tab:** Beranda · Hitung · Catat · Menu. Mengubahnya butuh persetujuan pemilik.

## Checklist selesai

- [ ] Perubahan dicatat di dokumen yang tepat, dengan tanggal dan status versi diperbarui.
- [ ] Fitur ditempatkan di MVP / versi berikutnya / tidak dibuat, beserta alasan.
- [ ] Dampak ke harga (`03_harga.md`), mekanisme, desain, dan teks sudah dicek; bila ada, disebut di laporan.
- [ ] Klaim tentang pesaing punya sumber (ulasan, situs resmi) dan tanggal akses.
- [ ] Perbedaan dengan dokumen lain dicatat di `02_rancangan_produk.md` §5.
- [ ] Keputusan baru ditandai [D] (perlu disetujui pemilik).

## Larangan

- Menambah fitur yang menambah beban input tanpa menghemat di tempat lain.
- Fitur per orang (ranking karyawan, potong gaji, absensi).
- Menjanjikan penghematan tertentu (`03_harga.md` §4).
- Fitur atau kata "AI" sebagai jualan.
- Menyebut pesaing secara merendahkan, atau memakai logo pesaing.
