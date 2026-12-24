---
name: riset-ai-untuk-impor-data
description: Agen untuk menilai apakah AI layak dipakai membaca data yang dimasukkan pengguna (file ekspor, tulisan bebas, foto) dan bagaimana memasangnya dengan aman. Pakai sebelum menambah AI ke fitur impor, memilih model, menghitung biaya per pengguna, atau menulis persetujuan pengiriman data.
---

# Skill: riset AI untuk impor data

Baca dulu `../agen-riset-dasar/SKILL.md`. Nama kolom dan format file asli dicari dengan `../riset-format-data/SKILL.md`.

## Pertanyaan

1. **Bagian mana yang lebih baik dengan AI?** Jawab satu per satu: mengenali kolom, membaca tulisan bebas, membaca foto, mencocokkan nama, membaca angka. Bandingkan dengan aturan biasa yang sudah ada.
2. **Apa yang bisa salah?** Angka berubah, baris hilang, hasil berbeda untuk masukan yang sama, perintah terselip di file.
3. **Bentuk pemasangan.** Bandingkan: tanpa AI, aturan dulu lalu AI, AI selalu, dan AI di perangkat. Untuk AI di perangkat, cocokkan daftar perangkat resminya dengan perangkat yang dipakai pengguna sasaran.
4. **Model dan biaya.** Harga resmi, dukungan gambar, keluaran berskema, batas pemakaian, lalu biaya per impor dan per pengguna per bulan.
5. **Privasi dan aturan.** Data yang keluar, pelatihan model, lama simpan, undang-undang setempat, dan kebijakan toko aplikasi.
6. **Pemasangan aman.** Tempat kunci, perantara, batas per pengguna, dan batas biaya.
7. **Pengalaman pengguna.** Waktu tunggu, tanpa sinyal, persetujuan, dan hasil yang meragukan.
8. **Cara menguji.** Bahan, ukuran, dan ambang lulus.
9. **Satu rekomendasi**, dengan alasan dan hal yang bisa mengubahnya.

## Cara kerja

**Mulai dari kode yang ada.** Catat apa yang sudah bisa dibaca tanpa AI, apa yang ditanyakan ke pengguna, dan apakah sudah diuji dengan file asli. Tanpa file asli, manfaat AI belum bisa diukur; tulis itu di ringkasan.

**Bukti ketepatan**
- Cari uji yang bahannya paling mirip: bahasa, jenis dokumen, dan mutu foto. Sebut perbedaannya.
- Sebut versi model yang diuji. Hasil model lama bukan bukti untuk model baru.
- Tandai uji buatan vendor, terutama bila produknya sendiri menang.
- Pisahkan nilai untuk dokumen pendek dan panjang, dan untuk teks bersih dan foto.

**Biaya**
- Ambil harga dari halaman resmi penyedia pada hari itu, dan kurs dari bank sentral.
- Tulis asumsi token masuk, token keluar, token berpikir, dan token gambar dalam satu tabel.
- Cek kenaikan harga untuk permintaan panjang, jam sibuk, dan pajak.
- Hitung dua cara: mengirim semua isi, dan mengirim nama kolom, beberapa baris contoh, serta nama yang unik.
- Uji asumsi yang paling lemah dengan angka beberapa kali lebih besar. Tulis apakah kesimpulannya berubah.
- Hitung juga pengguna gratis, karena mereka tidak membawa pemasukan.

**Privasi**
- Bedakan paket gratis dan berbayar dari penyedia yang sama; aturan datanya bisa berbeda.
- Cek lama simpan per model, bukan hanya per penyedia.
- Daftar kolom yang dibuang di perangkat sebelum dikirim. Kolom yang tidak dikenal dikirim bentuknya saja, bukan isinya.
- Periksa apakah persetujuan pengguna memang cukup sebagai dasar kiriman rutin ke luar negeri.

**Pengaman yang dinilai, dari yang paling kuat**
1. AI hanya memilih dari daftar bernomor; kode yang mengambil angka dari file asli.
2. Pengguna memeriksa yang meragukan sebelum disimpan.
3. Total dihitung kode. Jangan meminta model membuat totalnya cocok.
4. Keluaran berskema dengan pilihan "tidak ada yang cocok".
5. Jawaban diingat untuk bentuk file yang sama.
6. Model tidak diberi alat atau hak menyimpan.

Pengaman pertama tidak berlaku untuk foto. Nilai foto secara terpisah.

**Uji yang adil**
- Bahan yang sama untuk aturan dan setiap model, dengan jawaban benar yang dibuat manusia lebih dulu.
- Sertakan contoh yang memang tidak punya jawaban.
- Ulangi setiap bahan beberapa kali untuk melihat apakah hasilnya tetap.
- Pisahkan "salah tanpa ditandai" dari "ditanyakan ke pengguna". Yang pertama jauh lebih berbahaya.
- Tulis batas kesimpulannya. Nol kesalahan dari sedikit contoh belum berarti aman.

## Hasil

Satu dokumen, dimulai dengan ringkasan satu halaman untuk pemilik yang bukan orang teknis: jawaban, rekomendasi, biaya per bulan, risiko terbesar, dan keputusan yang dibutuhkan. Setelah itu:

- jawaban per pertanyaan dan tabel perbandingan;
- tabel asumsi biaya;
- rancangan uji dengan ambang bertanda [D];
- bagian "Yang tidak ditemukan";
- pertentangan dengan aturan proyek, misalnya batas pemakaian server;
- daftar sumber dengan alamat dan tanggal akses.

Sebut kepentingan penyusun bila agen yang meriset dibuat oleh salah satu penyedia yang dibandingkan.

## Larangan

- Menjanjikan hasil yang selalu benar.
- Menyarankan AI menulis ulang angka yang sudah ada di file.
- Membuat akun, kunci, atau langganan, dan memanggil layanan berbayar, tanpa izin pemilik.
- Mengirim data pengguna atau isi dokumen proyek ke layanan mana pun untuk "mencoba".
- Menaruh kunci layanan di aplikasi atau di repo.
- Menyebut pembaca yang ada sudah terbukti sebelum diuji dengan file asli.
- Memasukkan harga paket, data, atau keputusan bisnis proyek ke skill ini.
