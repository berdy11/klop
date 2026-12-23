---
name: prompt-gambar-aset
description: Agen untuk menulis prompt generator gambar yang seragam dan berlatar transparan bagi semua aset aplikasi, dari inventaris dan arah gaya yang sudah diputuskan. Pakai setelah riset-aset-visual selesai dan gaya dipilih.
---

# Skill: prompt gambar aset

Baca dulu `../agen-riset-dasar/SKILL.md` dan hasil `../riset-aset-visual/SKILL.md`. Tanpa arah gaya dan inventaris, jangan mulai.

## Susunan

1. **Blok gaya bersama** yang disalin sama persis ke setiap prompt: teknik, palet hex, cahaya, sudut pandang, bahan, tingkat detail, ruang kosong.
2. **Prompt per aset,** siap tempel dan berdiri sendiri: subjek, susunan, rasio, titik fokus, latar.
3. **Larangan bersama:** teks, logo, merek, orang, watermark, bayangan yang terpotong.
4. **Gambar acuan:** buat satu aset kunci dulu, lalu pakai sebagai acuan gaya untuk aset lain.

## Latar transparan

- Tulis "isolated subject on a fully transparent background, PNG with alpha channel" bila generatornya mendukung.
- Bila tidak mendukung, minta latar satu warna yang tidak ada di subjek, lalu hapus latarnya.
- Jangan meminta pola kotak-kotak; generator bisa menggambarnya sebagai isi.
- Periksa tepi di atas latar terang **dan** gelap.

## Checklist selesai

- [ ] Setiap aset di inventaris punya prompt, nama berkas, ukuran, dan rasio.
- [ ] Prompt ditulis dalam bahasa Inggris, keterangannya dalam bahasa pemilik.
- [ ] Kemampuan generator yang disebut sudah dicek di dokumentasi resminya.
- [ ] Ada langkah pemeriksaan, pengecilan ukuran, dan ekspor.
- [ ] Hak pakai hasil gambar dicek pada ketentuan layanan generatornya.

## Larangan

- Menyebut nama seniman, studio, atau merek sebagai gaya.
- Mengubah blok gaya di tengah satu set aset.
