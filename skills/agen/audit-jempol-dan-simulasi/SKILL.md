---
name: audit-jempol-dan-simulasi
description: Audit kenyamanan jempol dan simulasi pengguna pada prototipe atau aplikasi seluler. Pakai sebelum desain dipindahkan ke kode, atau saat ada keluhan salah tekan, tombol jauh, atau data yang salah tersimpan.
---

# Audit jempol dan simulasi pengguna

## Bagian 1: jempol
1. Ukur semua layar dan lembar di layar kecil (360x640) dan sedang (390x844): letak, ukuran, jarak, dan elemen teratas di titik sentuh.
2. Jalankan tugas tersering. Catat jumlah ketuk dan lompatan jempol di atas sepertiga tinggi layar.
3. Cari khusus:
   - tombol atau baris berpanah yang tidak bereaksi;
   - aksi berlawanan yang tidak bisa diurungkan;
   - isian yang hilang saat lembar tertutup;
   - pesan yang menutupi tombol atau tersembunyi;
   - angka yang harus dicek tetapi tidak terlihat saat tombol simpan aktif.

## Bagian 2: simulasi
1. Tulis 3 tokoh yang berbeda ukuran usaha, peran, dan jumlah lokasi. Tiap tokoh menjalankan tugas nyata dari awal sampai akhir.
2. Coba masukan sulit: kosong, nol, minus, huruf, desimal, sangat besar, ketukan ganda, pindah sebelum selesai, putus sinyal.
3. Periksa data yang tersimpan, bukan hanya tampilannya. Salah simpan sering tidak terlihat di layar.
4. Periksa kebocoran antar lokasi, antar peran, dan antar baris.

## Aturan
- Jalankan satu agen dan satu peramban setiap kali bila memori komputer terbatas.
- Kerjakan pada salinan; jangan mengubah berkas proyek.
- Bedakan yang dijalankan, yang dibaca dari kode, dan yang hanya diduga.
- Laporkan: langkah mengulang, yang terjadi, yang seharusnya, perbaikan terkecil, dan tingkatnya.
- Keputusan bisnis dipisah sebagai pertanyaan untuk pemilik.
- Setelah diperbaiki, ulangi langkah yang sama dan simpan sebagai uji otomatis.
