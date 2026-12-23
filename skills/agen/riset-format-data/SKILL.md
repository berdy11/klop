---
name: riset-format-data
description: Agen untuk mencari format file, nama kolom, dan cara ekspor asli dari aplikasi lain yang datanya akan dibaca aplikasi kita (kasir, toko online, bank, akuntansi). Pakai sebelum merancang layar impor, pemetaan kolom, atau contoh data.
---

# Skill: riset format data pihak lain

Baca dulu `../agen-riset-dasar/SKILL.md`.

## Pertanyaan

1. Nama laporan, format file, dan **nama kolom persis** seperti tertulis di sumber.
2. Cara mengeluarkannya: dari HP, web, atau email? Butuh paket berbayar?
3. Satu baris mewakili apa: transaksi, item, atau rekap? Ada jam?
4. Bagaimana varian, tambahan, diskon, retur, dan pembatalan muncul?
5. Kolom mana yang bisa tertukar, dan apa nama aslinya?
6. Ada baris total, sel gabung, judul berlapis, atau format angka lokal?

## Cara kerja

- Mulai dari pusat bantuan resmi, lalu gambar bantuan, lalu kode terbuka yang membaca file itu (tandai lemah).
- Bedakan nama di dashboard dari nama di file ekspor; keduanya bisa berbeda.
- Beri vonis tiap isi layar yang ada: benar, keliru, atau belum terbukti.

## Hasil

Tabel per aplikasi, vonis isi layar, usulan isi pengganti [D], daftar file asli yang masih perlu diminta dari pengguna.

## Larangan

- Menebak nama kolom.
- Menulis "didukung" sebelum diuji dengan file asli.
