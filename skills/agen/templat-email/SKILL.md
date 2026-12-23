---
name: templat-email
description: Merancang email otomatis aplikasi (kode masuk, konfirmasi, pemberitahuan keamanan) yang profesional, seragam, terbaca di semua aplikasi email, dan tidak masuk spam. Pakai saat membuat atau mengubah templat email, memilih layanan SMTP, atau mengatur domain pengirim.
---

# Skill: templat email

Dasar: skill `email-best-practices` dan `react-email` dari Resend (MIT, https://github.com/resend/resend-skills), pedoman CSS Gmail, dan syarat pengirim Google. Dibaca 23 Des 2026. Isi di bawah adalah ringkasan, bukan salinan.

## Urutan kerja

1. **Daftar email yang benar-benar terkirim.** Cek juga email bawaan layanan akun yang bisa dipicu orang lain, walau fiturnya tidak dipakai.
2. **Cek batas layanan:** apakah templat bisa diubah di paket itu, variabel apa yang tersedia, dan berapa batas kirimnya.
3. **Satu rangka, banyak isi.** Semua email dirakit dari satu file rangka. Jangan menyalin HTML antar-email.
4. **Tulis kalimat** dengan panduan bahasa proyek.
5. **Uji,** baru pasang.

## Isi

- Satu email, satu tujuan. Tujuannya terbaca tanpa menggulir.
- Subjek menyebut nama aplikasi dan isinya. Jangan menaruh kode di subjek, karena tampil di layar kunci.
- Cuplikan (preheader) di bawah 90 karakter dan menambah informasi, bukan mengulang subjek.
- Urutan: judul, satu kalimat, kode atau tombol, masa berlaku, lalu "kalau bukan kamu".
- Untuk masuk, pilih **kode**, bukan link. Pemindai keamanan bisa membuka link lebih dulu dan menghabiskannya.
- Masa berlaku yang ditulis harus sama dengan pengaturan server.
- Jangan menyuruh membalas email bila alamatnya tidak dibaca orang.
- Email akun tidak memuat promosi.
- Hindari kalimat baku seperti "Abaikan email ini jika Anda tidak merasa…". Tulis seperti aplikasinya berbicara, tetap jelas soal akibatnya.

## Tampilan

- Tabel untuk susunan, gaya ditulis inline, satu kolom, lebar paling besar 480–600 px. Tanpa flexbox, grid, `rem`, SVG, atau WebP.
- Teks isi minimal 16 px, judul 20–24 px, kode 24–32 px dengan huruf lebar tetap. Kode ditulis tanpa spasi supaya bisa disalin.
- Tombol minimal 44 px, dengan teks yang menyebut hasilnya.
- **Ambil gaya dari aplikasinya, jangan dari templat email umum:** warna, sudut, ukuran huruf, bentuk chip, dan cara menampilkan angka utama. Tanpa logo dan ciri aplikasi, email terlihat seperti templat siapa saja.
- Gradasi dan bayangan boleh sebagai hiasan, selama ada warna latar biasa sebagai cadangan. Gradasi harus habis sebelum tepi latar supaya tidak terpotong.
- `<style>` hanya di `<head>` dan di bawah 16.384 karakter; di luar batas itu Gmail membuangnya. Tampilan harus tetap utuh tanpa `<style>`.
- Gmail membuang `prefers-color-scheme`. Pakai `<meta name="color-scheme" content="light only">`, lalu pastikan warnanya tetap terbaca bila dibalik paksa.
- Logo memakai PNG dua kali ukuran tampil, alamat HTTPS, dan `alt` yang diberi gaya, supaya nama merek tetap terbaca saat gambar diblokir. SVG dan gambar tertanam (`data:`) tidak dipakai.
- Alamat atau nama panjang dipatahkan (`word-break`, `table-layout:fixed`).

## Aksesibilitas

- `lang` dan `dir` di `<html>` **dan** di pembungkus pertama dalam `<body>`.
- `role="presentation"` di setiap tabel susunan, `<title>` sesuai isi email, satu `<h1>`.
- Kontras teks minimal 4,5:1.

## Pengiriman

- Domain sendiri dengan SPF, DKIM, dan DMARC. Mulai DMARC dari `p=none`.
- Subdomain terpisah untuk email otomatis dan email promosi.
- Pelacakan klik dimatikan untuk email akun.
- Kunci SMTP hanya disimpan di dasbor layanan.
- Tingkat laporan spam di bawah 0,1%, jangan pernah mencapai 0,3%.

## Uji sebelum serah terima

- [ ] Lebar 320, 360, dan komputer, dengan isi terpanjang.
- [ ] Warna dibalik paksa, dan gambar diblokir.
- [ ] Tidak ada variabel atau penanda yang tertinggal.
- [ ] Dikirim sungguhan ke Gmail Android, Gmail web, dan Outlook.
