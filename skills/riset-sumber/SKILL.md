---
name: riset-sumber
description: Cara meriset untuk Kloply: memilih sumber legal, mengunduh PDF dengan benar, menyitasi dengan halaman, memeriksa ulang kutipan, mencatat yang tidak ditemukan, dan tidak mengarang. Pakai untuk riset ilmu F&B, pesaing dan ulasan Play Store, harga, pedoman desain (Material, WCAG, Android), atau kebijakan Google Play.
---

# Skill: riset dan sumber

## Baca dulu

1. `G:/Klop/AGENTS.md`
2. `G:/Klop/referensi/INDEX.md` dan `G:/Klop/referensi/INDEX_menu_engineering.md` (format indeks dan daftar sumber yang sudah ada)
3. Satu catatan `G:/Klop/ilmu/*.md` sebagai contoh format (tabel kode sumber, kutipan + halaman, bagian "Yang TIDAK ditemukan")
4. `G:/Klop/riset/ulasan_kompetitor.md` (contoh metode riset ulasan)

## Aturan inti

- **Sumber legal saja.**
  - Boleh diunduh: penerbit resmi, open textbook (CC BY dsb.), repositori kampus, situs pemerintah, jurnal akses terbuka.
  - Berhak cipta atau berbayar: cukup disitasi, tidak diunduh.
  - Dilarang: libgen, z-library, anna's archive, pdfdrive, scribd, dan salinan yang status izinnya tidak jelas (contoh: salinan bab Dopson & Hayes di situs sekolah).
- **Setiap file baru dicatat di indeks** (`referensi/INDEX*.md`): nama file, judul, penulis/penerbit, tahun, lisensi, URL sumber, ukuran byte, tanggal unduh. Lisensi yang melarang distribusi ulang ditulis jelas.
- **Sitasi dengan halaman.** Pakai nomor halaman cetak. Kutipan langsung ditulis dalam bahasa aslinya dengan tanda kutip.
- **Spot-check kutipan:** sebelum selesai, buka ulang PDF/halaman dan cocokkan minimal 3 kutipan atau semua angka penting. Tulis bahwa pengecekan dilakukan.
- **URL hanya disebut bila benar-benar dibuka.** Tulis tanggal akses. Bila halaman gagal dimuat, tulis "tidak bisa dibuka" dan pakai sumber lain.
- **Pisahkan tiga hal:** isi sumber, turunan logika ([turunan] atau (perkiraan)), dan keputusan Kloply ([D]).
- **Bagian "Yang tidak ditemukan" wajib ada.** Ketiadaan bukti adalah temuan.
- **Sumber lemah disebut lemah:** blog vendor, ringkasan survei tertutup, keluaran AI, folklore desain (misalnya klaim psikologi warna).
- **Ulasan Play Store:** sebut locale, urutan, jumlah terbaca, dan sebaran bintang. Kampanye ulasan yang mencurigakan diabaikan dengan alasan. Kutipan pengguna disalin persis.
- **Privasi:** jangan menyalin nama pengulas atau data pribadi.

## Checklist selesai

- [ ] Semua file unduhan legal dan tercatat di indeks.
- [ ] Setiap klaim punya sumber + halaman/URL + tanggal akses.
- [ ] Spot-check kutipan sudah dilakukan.
- [ ] Ada bagian "Yang tidak ditemukan" atau "Yang belum pasti".
- [ ] Hasil riset ditaruh di `ilmu/` (ilmu dasar) atau `riset/` (pasar dan pesaing), bukan langsung mengubah dokumen keputusan.
- [ ] Usulan perubahan ke dokumen lain ditulis sebagai usulan, dengan label [D] (perlu disetujui pemilik).

## Larangan

- Mengarang kutipan, halaman, URL, angka, atau judul karya.
- Menyajikan hasil AI atau blog vendor sebagai standar.
- Mengunduh dari shadow library, atau menyebarkan ulang file yang lisensinya melarang.
- Menyimpan kunci API atau kredensial akun riset di proyek.
