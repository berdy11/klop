# Kloply

Aplikasi Android untuk kafe dan resto kecil Indonesia. Kloply menghitung selisih stok bahan:

- **Seharusnya terpakai** = porsi terjual menurut laporan kasir × resep
- **Sebenarnya terpakai** = stok awal + belanja − stok akhir

Selisih ditampilkan dalam rupiah per bahan, beserta kemungkinan sebabnya. Kloply netral terhadap merek aplikasi kasir.

## Isi folder

| File/folder | Isi |
|---|---|
| `00_konsep.md` | Masalah, solusi, nama, posisi, pengguna, kosakata UI, draf harga, akuisisi |
| `01_mekanisme.md` | Rumus, alur data, hitung stok, penyebab, keadilan, Rapor Menu, onboarding |
| `02_rancangan_produk.md` | Navigasi, peta fitur MVP/nanti/tidak, celah & solusi, keputusan, prinsip |
| `03_harga.md` | Keputusan harga v1.0 (Gratis 15 bahan · Pro Rp39rb · Usaha Rp89rb) |
| `ilmu/` | Catatan ilmu dasar dari sumber asli: food cost control, menu engineering, riset harga |
| `referensi/` | PDF sumber yang legal dan bebas diunduh, plus `INDEX.md` |
| `riset/` | Ulasan pesaing, screenshot UI pesaing, brief untuk agen |
| `AGENTS.md` | Aturan wajib untuk semua agen, urutan prioritas dokumen, peta skill (`CLAUDE.md` mengimpornya) |
| `skills/` | Satu `SKILL.md` per jenis pekerjaan, plus `README.md` daftar skill |
| `bahasa/` | Panduan bahasa UI dan listing Play Store, skill `bahasa-kloply` |
| `desain/` | Desain sistem: brief, visual dan warna, motion dan interaksi |

## Urutan kerja

1. **Konsep dan mekanisme**, divalidasi dengan sumber asli (v0.2 selesai, tinggal uji lapangan)
2. UI/UX
3. Backend dan paywall

## Aturan

- Setiap rumus dan angka bawaan harus punya sumber. Kalau tidak ada sumbernya, angka itu dikalibrasi oleh pengguna, bukan dikarang.
- Hanya memakai PDF yang legal. Buku berhak cipta cukup disitasi, tidak diunduh.
- Bahasa: Indonesia alami. Istilah teknis tetap dalam bentuk aslinya di dokumen; di UI diganti kata sehari-hari.
