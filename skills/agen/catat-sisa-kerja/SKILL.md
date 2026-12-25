---
name: catat-sisa-kerja
description: Cara mencatat sisa pekerjaan supaya tidak ada yang terlupakan, walau percakapan dipadatkan, terputus, atau dilanjutkan agen lain. Pakai di awal sesi, setiap kali satu masalah selesai, saat pemilik menempelkan daftar sisa kerja, setelah percakapan dipadatkan (compacted), dan sebelum menyerahkan hasil.
---

# Catat sisa kerja

Konteks agen terbatas, dan pemilik tidak bisa membaca ulang riwayat. Yang tidak tertulis di catatan proyek dianggap hilang.

**Satu catatan saja:** `PROGRES.md` di akar proyek (nama bisa berbeda di proyek lain). Isinya hanya yang masih harus dikerjakan atau diputuskan. Yang sudah selesai dihapus.

## Kapan dan apa

| Saat | Yang dilakukan |
|---|---|
| Awal sesi | Baca aturan proyek, `PROGRES.md`, lalu skill yang sesuai pekerjaannya |
| Setelah percakapan dipadatkan | Ulangi langkah awal sesi: buka lagi `PROGRES.md` dan `SKILL.md` yang terkait. Ringkasan percakapan bukan pengganti skill |
| Menemukan masalah atau menunda sesuatu | Langsung tulis satu baris, saat itu juga |
| Satu butir selesai | Hapus barisnya di commit yang sama dengan pekerjaannya |
| Pemilik memutuskan | Pindahkan keputusannya ke dokumen bidangnya, lalu hapus dari daftar tunggu |
| Pemilik menempelkan daftar | Cocokkan setiap butir dengan kode dan dokumen sekarang, bukan dengan ingatan. Lihat di bawah |
| Sebelum menyerahkan | Jalankan daftar periksa di bawah |

## Mengerjakan satu butir sampai tuntas

Satu butir selesai bila semuanya sudah:
1. hasilnya jadi dan diuji, bukan hanya ditulis;
2. hal lain yang ikut berubah sudah disesuaikan: teks, tes, dokumen, dan skill yang menyebutnya;
3. sisanya, kalau ada, sudah menjadi baris baru yang jelas;
4. barisnya sudah dihapus dari `PROGRES.md`.

Jangan membuka butir baru selama butir yang sekarang masih menggantung, kecuali sedang menunggu mesin atau jawaban orang.

## Menulis satu baris

- Tulis **apa yang kurang**, **di mana** (file atau layar), **menunggu apa**, dan **selesai bila apa**. Agen yang belum pernah membaca percakapannya harus bisa langsung mengerjakannya.
- Satu butir satu tempat. Rincian panjang ditaruh di dokumen bidangnya, dan barisnya cukup menunjuk ke sana.
- Yang diuji mesin, dicoba di perangkat sungguhan, dan yang hanya diduga tidak boleh tercampur.
- Jangan menulis rahasia, kunci, atau data pribadi.

## Yang tidak ditulis di sana

- Cerita pekerjaan yang sudah selesai. Tempatnya di pesan commit, dan bisa dicari dengan `git log`.
- Coretan (`~~selesai~~`), kotak centang yang sudah terisi, dan tanggal lama.
- Pelajaran teknis yang berlaku seterusnya. Tempatnya di skill bidangnya.
- Aturan yang sudah ada di dokumen lain.

Batas ukurannya sekitar 10 KB. Bila lewat, pindahkan rinciannya ke dokumen bidang; jangan memotong butir yang belum selesai.

## Saat pemilik menempelkan daftar sisa kerja

1. Pecah menjadi butir satu per satu, tanpa ada yang dilewati.
2. Golongkan: sudah selesai (sebut buktinya), bisa dikerjakan sekarang, menunggu keputusan pemilik, atau menunggu hal lain.
3. Kerjakan yang bisa dikerjakan sampai tuntas.
4. Catat sisanya, lalu laporkan hasil penggolongannya dengan singkat.

## Merapikan catatan yang sudah terlalu panjang

1. Baca seluruhnya dulu. Catatan yang belum dibaca tidak boleh dihapus.
2. Pindahkan pelajaran teknis ke skill, dan keputusan ke dokumen bidangnya.
3. Tulis ulang sisa kerjanya, lalu hapus sisanya.
4. Sebut commit terakhir yang masih memuat versi lengkapnya, supaya tetap bisa dibuka.

## Daftar periksa sebelum menyerahkan

- [ ] Setiap permintaan pemilik di sesi ini selesai, atau punya baris di `PROGRES.md`.
- [ ] Baris yang sudah selesai sudah dihapus.
- [ ] Butir yang menunggu pemilik disebut juga di laporan akhir.
- [ ] Tidak ada janji di laporan akhir yang tidak ada di `PROGRES.md`.
- [ ] Skill yang terkait sudah diperbarui bila ada pelajaran baru.
