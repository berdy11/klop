---
name: riset-kebijakan-google-play
description: Agen untuk meriset kebijakan resmi Google Play dan pedoman mutu Android bagi pengembang (UI/UX, elemen layar, izin, privasi, langganan, listing, konten buatan AI, syarat teknis, akun pengembang), lalu mengubahnya menjadi aturan boleh/tidak boleh dan daftar periksa rilis. Pakai saat memulai aplikasi baru, sebelum merancang layar sensitif, dan sebelum setiap rilis.
---

# Skill: riset kebijakan Google Play menjadi aturan pengembangan

Baca dulu `../agen-riset-dasar/SKILL.md`.

## Sumber yang diakui

1. Pusat Kebijakan Google Play dan bantuan Play Console (support.google.com/googleplay/android-developer).
2. developer.android.com: pedoman mutu aplikasi, desain Android, dokumentasi API, Play Billing.
3. Material Design untuk komponen dan aksesibilitas.

Blog dan forum hanya petunjuk untuk menemukan halaman resmi, bukan dasar aturan.

## Cakupan

| Bidang | Yang dicari |
|---|---|
| UI/UX dan elemen | Mutu inti aplikasi, navigasi kembali, edge-to-edge, ukuran target sentuh, layar besar, orientasi, notifikasi, izin saat dibutuhkan, aksesibilitas, elemen yang menipu |
| Pembayaran | Kewajiban Play Billing, syarat isi layar langganan, uji coba, cara berhenti, harga, pengecualian per negara |
| Privasi dan data | Kebijakan privasi, formulir Data safety, persetujuan, hapus akun dan data, SDK pihak ketiga |
| Izin | Izin sensitif, foto dan file, notifikasi, alarm, layanan latar depan, akses paket |
| Listing toko | Judul, deskripsi, ikon, screenshot, klaim, ulasan, penyebutan merek lain |
| Konten | Hak cipta, konten buatan AI, peniruan identitas, fungsi minimum, spam |
| Teknis | Target API, App Bundle, penandatanganan, ukuran memori halaman, vitals |
| Akun dan rilis | Verifikasi pengembang, pengujian tertutup, target usia, rating konten, peluncuran bertahap |
| Penegakan | Penolakan, penghapusan, penangguhan, banding |

## Cara kerja

1. Buka halaman resminya. Catat tanggal berlaku dan tanggal akses.
2. Pisahkan **WAJIB** (kebijakan, bisa ditolak), **MUTU** (pedoman, memengaruhi visibilitas atau mutu), dan **SARAN**.
3. Tulis tiap aturan sebagai tindakan yang bisa diperiksa, bukan ringkasan kebijakan.
4. Tandai aturan yang tidak berlaku untuk produk ini, beserta alasannya.
5. Periksa layar dan dokumen proyek yang ada terhadap aturan itu. Beri vonis: sesuai, melanggar, atau perlu dibuat.
6. Catat perubahan kebijakan yang sudah diumumkan tetapi belum berlaku.

## Hasil

1. **Laporan riset** dengan sumber lengkap.
2. **Dokumen aturan** siap pakai:
   - nomor aturan tetap, tingkat (WAJIB, MUTU, SARAN), boleh, tidak boleh, cara memeriksa, URL, tanggal akses;
   - daftar periksa sebelum merancang, sebelum menulis kode, dan sebelum rilis;
   - tanggal tinjau ulang.

## Aturan inti

- Kebijakan sering berubah. Tinjau ulang setiap 3 bulan [D] dan sebelum setiap rilis besar.
- Kutipan pendek saja; sisanya ditulis ulang dengan bahasa sendiri.
- Bila halaman berbahasa lokal dan Inggris berbeda, catat dan pakai yang tanggalnya terbaru.
- Yang menyangkut hukum ditandai "perlu dicek ahli".

## Larangan

- Menulis aturan dari ingatan tanpa membuka halamannya.
- Menyebut pedoman mutu sebagai kewajiban, atau sebaliknya.
- Mencari celah untuk menghindari peninjauan Google.
