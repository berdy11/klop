---
name: uji-tanpa-bergantung-emulator
description: Cara membuktikan aplikasi HP benar tanpa hanya mengandalkan emulator atau simulator. Berisi tabel jenis masalah dan bukti lain yang wajib ada, kasus nyata yang lolos di emulator tetapi rusak di HP, dan cara menulis status "teruji di mana". Pakai sebelum menyatakan perbaikan selesai, saat keluhan pengguna tidak terlihat di emulator, dan saat menyusun rencana uji.
---

# Uji tanpa bergantung pada emulator

**Aturannya:** emulator tidak boleh menjadi satu-satunya bukti. Setiap perbaikan butuh paling sedikit satu bukti lain dari tabel di bawah, dan laporannya menyebut apa yang belum pernah dilihat di HP sungguhan.

Emulator memakai kartu grafis tiruan, satu susunan huruf, satu papan ketik, tanpa pengeras suara, tanpa penghemat baterai milik merek, dan biasanya bahasa bawaan. Yang bergantung pada hal-hal itu bisa lolos di emulator dan tetap rusak di HP.

## Urutan kerja

1. **Tulis penyebab yang mungkin** sebelum mengubah kode, termasuk yang berasal dari HP, sistem, toko, server, dan pengguna.
2. **Baca sumbernya.** Perilaku sistem dibaca di dokumentasi atau kode sumbernya, untuk versi terendah dan tertinggi yang didukung. Catat alamat dan tanggalnya.
3. **Pisahkan keputusan dari sistem.** Aturan yang bisa dihitung ("daftar bahasa ini menghasilkan bahasa apa") dipindahkan ke fungsi murni, lalu diuji dengan puluhan masukan nyata tanpa emulator.
4. **Periksa barang jadinya.** Buka APK, AAB, atau berkas yang benar-benar dibagikan dan pastikan isinya ada. Tes kode tidak melihat yang dibuang saat merakit.
5. **Baru emulator**, untuk alur lengkap dan sambungan ke sistem.
6. **Minta satu langkah kecil di HP asli** untuk sisanya: singkat, bisa dikerjakan pemula, dengan hasil yang diharapkan.

## Jenis masalah dan bukti lain yang wajib

| Jenis masalah | Mengapa emulator tidak cukup | Bukti lain yang wajib |
|---|---|---|
| Bahasa, tanggal, angka, arah baca | Bahasa emulator hanya satu, dan daftar bahasa HP nyata bercampur | Tes murni dengan daftar bahasa nyata; tes layar tiap bahasa; isi APK dan AAB; kode sumber sistem untuk versi terendah dan tertinggi |
| Huruf: tebal, tinggi, tulisan terpotong | Huruf cadangan berbeda tiap merek | Potret tiap bahasa di layar tersempit dan huruf terbesar; pemeriksaan "…" otomatis; foto dari HP asli |
| Bunyi dan getar | Tidak ada pengeras suara dan motor getar | Ukur keras dan panjang berkasnya; periksa jalur volume yang dipakai; dengarkan di HP asli |
| Papan ketik | Papan ketik emulator tidak mengoreksi seperti yang di HP | Periksa pengaturan isiannya; tes dengan teks yang dikoreksi, ditempel, dan diketik cepat; coba dua papan ketik di HP asli |
| Kelancaran dan warna | Kartu grafisnya tiruan | Ukur di HP asli kelas bawah; jangan menyimpulkan dari emulator |
| Notifikasi dan kerja di latar | Penghemat baterai merek tidak ada | Tes jadwalnya sebagai fungsi murni; baca aturan sistemnya; tunggu satu jadwal sungguhan di HP asli |
| Kamera, foto, dan berkas | Isinya buatan sendiri | Kumpulan berkas asli yang sudah dihapus data pribadinya; tes pembacanya tanpa layar |
| Jaringan dan server | Selalu cepat dan tersambung | Server tiruan yang lambat, putus, dan menolak; server sungguhan di lingkungan uji |
| Halaman web di HP | Mesin perambannya bisa berbeda | Jalankan di Chromium dan WebKit; buka dari aplikasi pesan di HP asli |
| Pembelian dan masuk akun | Toko dan akun uji berperilaku lain | Tes keadaan (gagal, tertunda, batal) dengan toko tiruan; jalur uji resmi milik toko |

## Kasus nyata

Semuanya lolos di emulator lebih dulu.

- **Huruf variabel tampil tipis.** Di emulator tebalnya terbaca, di HP sungguhan tidak. Yang menyelesaikan: satu berkas huruf untuk tiap tebal.
- **Bunyi tidak terdengar.** Tes hanya memastikan bunyinya diputar. Yang mengubahnya: mengukur keras berkasnya dan memeriksa jalur volumenya. Hasilnya tetap harus didengar di HP asli.
- **Papan ketik mengganti nama yang diketik.** Baru terlihat setelah membandingkan yang diketik dengan yang tersimpan.
- **Bahasa tidak berubah setelah memakai VPN.** Tidak ada yang rusak di emulator, karena aplikasinya memang mengikuti bahasa HP, bukan lokasi. Penyebabnya baru jelas setelah kode sumber sistem dibaca. Yang menyelesaikan: pemilih bahasa di layar pertama, keterangan, dan tes daftar bahasa.
- **Pemeriksa yang salah.** Tes "tulisan terpotong" menandai semua tulisan karena pembulatan satu piksel. Bila sebuah pemeriksa menandai semuanya atau tidak pernah menandai apa pun, periksa dulu pemeriksanya.

## Menulis statusnya

Jangan menulis "sudah teruji" saja. Sebutkan tempatnya:

| Kata | Artinya |
|---|---|
| Teruji di mesin | Tes murni atau tes layar tanpa HP |
| Teruji di berkas jadi | Isi APK, AAB, atau halaman terbitnya diperiksa |
| Teruji di emulator | Sebutkan versi sistem dan ukuran layarnya |
| Teruji di HP asli | Sebutkan merek, versi sistem, dan siapa yang mencoba |
| Belum pernah di HP asli | Tulis di daftar sisa kerja, beserta langkah mencobanya |

Sediakan juga informasi HP yang bisa disalin pengguna di dalam aplikasi (versi, merek, sistem, bahasa, dan asal pilihannya). Satu salinan itu lebih berguna daripada menebak dari emulator.

## Sebelum menyerahkan

- [ ] Penyebabnya dibuktikan, bukan hanya gejalanya hilang.
- [ ] Ada bukti selain emulator untuk setiap perbaikan.
- [ ] Versi terendah dan tertinggi yang didukung sama-sama diperiksa.
- [ ] Yang belum terbukti di HP asli ditulis, dengan langkah mencobanya.
