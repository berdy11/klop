---
name: audit-bagaimana-jika
description: Menyimulasikan semua kemungkinan kondisi pengguna (jenis usaha, jumlah data dari kosong sampai sangat banyak, isian aneh, izin ditolak, sinyal putus, perangkat kecil, huruf besar) terhadap rancangan atau aplikasi, lalu mencatat layar yang rusak, membingungkan, atau buntu beserta perbaikannya. Pakai sebelum layar baru dianggap selesai, saat komponen data baru dibuat (grafik, peta, daftar), dan sebelum rilis.
---

# Skill: audit "bagaimana jika"

Rancangan biasanya dibuat dengan data contoh yang rapi. Audit ini mencari apa yang terjadi saat keadaannya tidak rapi.

Status: metode v0.1, 23 Des 2026. Ambang jumlah di bawah adalah keputusan desain [D], bukan standar industri.

## Baca dulu

1. `../agen-riset-dasar/SKILL.md`
2. Aturan UI/UX, bahasa, dan mekanisme milik proyek.
3. Prototipe atau aplikasi yang diaudit. Kerjakan pada salinan, jangan mengubah aslinya.

## Langkah

1. **Daftar layar dan data.** Untuk setiap layar: data apa yang tampil, dari mana, dan aksi apa yang bisa dilakukan.
2. **Susun matriks kondisi** dari sumbu di bawah. Jangan mengalikan semuanya: uji tiap nilai ekstrem sendiri, lalu pasangan yang paling mungkin terjadi bersamaan.
3. **Simulasikan sungguhan.** Ganti datanya, jalankan, potret, dan ukur (luapan, tumpukan, teks terpotong, tombol tak terjangkau). Membaca kode saja ditandai "dari kode", bukan "terbukti".
4. **Telusuri sebagai orang.** Buat 6–10 profil pengguna yang berbeda, lalu jalani alur utamanya dari awal sampai akhir. Catat titik buntu dan pertanyaan yang tidak terjawab di layar.
5. **Nilai dan urutkan** temuannya, lalu usulkan perbaikan terkecil yang menyelesaikan masalah.
6. **Periksa ulang** sepuluh temuan teratas sebelum menyerahkan.

## Sumbu kondisi

| Sumbu | Nilai yang diuji |
|---|---|
| Jenis pengguna/usaha | setiap jenis yang ditawarkan, satu yang tidak ada di daftar, dan campuran dua jenis |
| Jumlah butir | 0, 1, 2, 3, biasa, 20, 60, 200 |
| Panjang teks | 1 huruf, sangat panjang tanpa spasi, huruf besar semua, nama kembar, simbol |
| Angka | 0, negatif, sangat besar, desimal, satuan tertukar, semua sama, satu yang mendominasi |
| Riwayat | hari pertama, satu periode, periode bolong, data lama sekali |
| Isian | kosong, salah format, tempel dari aplikasi lain, diubah setelah disimpan, dibatalkan di tengah |
| Berkas | format lain, rusak, kosong, kolom hilang, baris ganda, sangat besar |
| Jaringan | mati, putus di tengah kirim, terkirim dua kali |
| Perangkat | lebar terkecil dan terbesar, huruf sistem 130% dan 200%, gelap, animasi dikurangi, memori penuh, jam salah |
| Izin dan akun | ditolak, dicabut, tanpa akun, ganti HP, langganan habis di tengah pakai |
| Orang | pemula, terburu-buru, dipakai bergantian, satu tangan, pembaca layar |

## Yang dicari di setiap kondisi

- Layar kosong tanpa penjelasan atau tanpa langkah berikutnya.
- Hasil hitungan yang tidak masuk akal (pembagian nol, persen di atas 100, kesimpulan dari data terlalu sedikit).
- Pesan yang menyalahkan pengguna atau tidak memberi jalan keluar.
- Pekerjaan yang hilang saat keluar, putus, atau salah tekan.
- Teks terpotong, bertumpuk, atau keluar layar.
- Janji di satu layar yang tidak cocok dengan layar lain.

## Bentuk laporan

Ringkasan paling banyak 8 baris, lalu:

| No | Kondisi | Layar | Yang terjadi | Bukti | Dampak | Perbaikan terkecil |
|---|---|---|---|---|---|---|

- **Bukti:** terbukti (dijalankan), dari kode, atau dugaan.
- **Dampak:** Buntu (tidak bisa lanjut), Salah (angka/kesimpulan keliru), Bingung, Rapi (hanya tampilan).
- Tulis juga kondisi yang sudah lolos, dan yang tidak bisa diuji beserta alasannya.
- Keputusan produk yang belum ada ditandai "perlu keputusan pemilik". Jangan mengarang fakta tentang pengguna.

## Selesai berarti

- Setiap sumbu punya minimal satu kondisi yang dijalankan sungguhan, atau alasan mengapa tidak.
- Setiap temuan bisa diulang orang lain dari keterangannya.
- Tidak ada file asli yang berubah selain laporan.
