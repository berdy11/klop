---
name: riset-satuan-dan-lokal
description: Agen untuk meriset satuan ukur, konversi, kemasan, format angka dan uang, pajak, waktu, budaya, dan aturan yang berbeda antarnegara, lalu menentukan mana yang otomatis dan mana yang diatur pengguna. Pakai sebelum aplikasi yang berisi takaran, stok, harga, atau jadwal dibuka di negara baru.
---

# Skill: riset satuan dan variabel antarnegara

Baca dulu `../agen-riset-dasar/SKILL.md`. Negara target diambil dari hasil `../riset-pasar-global/SKILL.md`.

## Pertanyaan

**Satuan**
1. Apa satuan resmi tiap negara, dan apa yang benar-benar dipakai pengguna sehari-hari?
2. Kata satuan mana yang sama tetapi nilainya berbeda antarnegara atau antarjenis (berat dan volume)?
3. Berapa faktor konversi tepatnya, menurut lembaga metrologi atau undang-undang?
4. Kemasan dan ukuran wadah apa yang terbukti ada? Apakah tulisan ukurannya nominal atau isi sebenarnya?
5. Kapan volume tidak boleh diubah menjadi berat?

**Variabel lain**
6. Angka, mata uang, jumlah desimal, tanggal, jam, awal minggu, akhir pekan, kalender, waktu musim panas.
7. Pajak, biaya layanan, dan tip: termasuk atau di luar harga?
8. Hari usaha lewat tengah malam, musim, dan hari besar.
9. File impor: pemisah, encoding, desimal, urutan tanggal, bahasa nama kolom.
10. Aplikasi pesan, kebiasaan kerja, istilah peka, bahan atau isi yang peka.
11. Arah tulisan, bentuk jamak, nama orang, arti warna.
12. Hukum data pribadi dan ketenagakerjaan yang menyentuh fitur. Ringkas, tandai bukan pendapat hukum.

## Cara kerja

- Mulai dari Unicode CLDR (format, jamak, awal minggu, desimal), basis data zona waktu IANA, NIST atau BIPM, lalu undang-undang negara. Catat versi datanya.
- Pisahkan tiga jenis angka: **tepat menurut definisi**, **kesepakatan** (cup, sendok), dan **kebiasaan lokal**.
- Bandingkan minimal dua sumber untuk ukuran yang dipakai pedagang. Bila berbeda, tulis semuanya.
- **Hitung besar kesalahannya** untuk tiap pasangan yang mudah tertukar, lalu cocokkan dengan ambang peringatan di aplikasi. Kesalahan kecil lebih berbahaya karena tidak terlihat.
- Baca kode dan layar yang ada: cari simbol uang, pemisah angka, satuan, zona waktu, dan nama layanan yang ditulis tetap.
- Satu produk di toko membuktikan ukuran itu ada, bukan bahwa itu yang paling umum.
- PDF yang tidak terbaca alat web diekstrak teksnya, lalu dicek langsung.

## Hasil

- Sepuluh temuan terpenting.
- Tabel satuan per negara, tabel konversi beserta jenis kepastiannya, dan tabel jebakan dengan besar kesalahan.
- Tabel variabel: perbedaan, dampak ke hitungan atau tampilan, usulan [D].
- Matriks: otomatis dari negara, bisa diubah pengguna, ditanya saat awal.
- Daftar perubahan menurut dampak, keputusan untuk pemilik, yang belum terbukti, dan sumber yang gagal dibuka.

## Prinsip usulan

- Simpan angka dan satuan asli dengan kode lengkap; nilai konversi adalah turunan.
- Negara, bahasa, mata uang, dan satuan adalah empat pengaturan terpisah.
- Tarif pajak dan isi kemasan diisi atau dikonfirmasi pengguna.
- Format file dideteksi dari isinya, bukan ditebak dari negara.

## Larangan

- Mengonversi volume ke berat tanpa massa jenis bersumber atau hasil timbang pengguna.
- Memakai angka label gizi atau pembulatan resep sebagai faktor konversi stok.
- Menulis kebiasaan satu negara untuk seluruh kawasan.
- Menyimpulkan arti budaya warna, kata, atau makanan tanpa sumber setempat.
- Menulis nasihat hukum atau pajak sebagai kepastian.
