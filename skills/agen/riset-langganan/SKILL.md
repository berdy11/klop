---
name: riset-langganan
description: Agen untuk mengumpulkan tolok ukur langganan aplikasi dan aturan paywall dari RevenueCat dan sumber sejenis, dipisah menurut toko, kategori, dan wilayah, lalu dicek dengan kebijakan Google Play atau App Store. Pakai sebelum menentukan paket, uji coba, harga, atau isi paywall.
---

# Skill: riset data langganan

Baca dulu `../agen-riset-dasar/SKILL.md`.

## Pertanyaan

1. Unduh ke uji coba, uji coba ke bayar, unduh ke bayar, perpanjangan, refund: median dan kuartil, dipisah menurut toko, kategori, wilayah.
2. Paywall wajib vs gratis dengan batas: konversi **dan** retensinya.
3. Lama uji coba, dan apakah toko mensyaratkan metode bayar.
4. Jumlah paket, pilihan bawaan, dan cara menulis harga tahunan.
5. Gagal bayar, masa tenggang, pembatalan, dan pemulihan pembelian.
6. Kebijakan toko yang membatasi isi paywall.
7. Berapa pemasangan yang dibutuhkan agar uji A/B berarti?

## Hasil

Tolok ukur, aturan paywall dengan kekuatan bukti (kuat, sedang, lemah), pertentangan dengan harga dan nilai proyek, dan usulan [D].

## Larangan

- Menjadikan median global sebagai target.
- Menyarankan pola gelap walau konversinya tinggi.
- Menyebut cara bayar yang tidak berlaku untuk langganan.

## Menentukan harga lintas negara

**Prinsip:** harga di satu negara tidak diturunkan dari kurs, dan tidak dikalikan mentah dengan PDB per orang. Kurs membuat harga di negara kaya terlalu murah. PDB per orang memberi angka tidak masuk akal di negara yang ekonominya ditopang keuangan, teknologi, atau minyak.

### Urutan kerja

1. **Tetapkan jangkar:** harga di negara asal, dan berapa persen dari omzet (aplikasi usaha) atau belanja (aplikasi perorangan) pengguna khasnya. Tulis apakah omzet itu data atau anggapan.
2. **Hitung PPP:** harga jangkar × (PPP negara ÷ PPP negara asal). Hasilnya langsung dalam mata uang setempat, tanpa kurs. Sumber: Bank Dunia `PA.NUS.PPP`; bandingkan dengan `PA.NUS.PRVT.PP` bila hasilnya aneh.
3. **Hitung dari omzet:** persen jangkar × omzet resmi usaha terkecil di negara itu. Sumber yang bisa dibuka: Sensus AS (SUSB, menurut jumlah pegawai), Eurostat `sbs_sc_ovw`, ONS, dan kantor statistik setempat.
4. **Cari faktornya:** hasil langkah 3 ÷ langkah 2, ambil mediannya. Pakai untuk negara sekelompok yang datanya tidak ada. PDB per orang hanya untuk memilih kelompok.
5. **Periksa dengan pesaing:** harga alat sejenis termurah dan termahal menjadi batas.
6. **Periksa rasa mahal-murah:** harga kopi, Big Mac, dan median langganan per wilayah. Ini pemeriksa, bukan penentu.
7. **Tambah pajak, lalu bulatkan** ke pola harga setempat.
8. **Uji kepekaan:** ulangi dengan omzet jangkar lebih rendah dan lebih tinggi. Laporkan rentangnya, bukan hanya satu angka.

### Harga pesaing per negara tanpa akun

- Google Play: halaman aplikasi dengan `gl=<negara>` menampilkan rentang "per item". Tidak menyebut bulanan atau tahunan, dan kosong di sebagian negara Eropa.
- App Store: `apps.apple.com/<negara>/app/id<nomor>` menampilkan nama paket dan harganya.
- Bandingkan **satu aplikasi yang sama** di banyak negara. Dari situ terlihat apakah pengembangnya memakai kurs atau harga setempat, dan mata uang mana yang harganya lupa diperbarui.

### Aturan toko yang wajib dicek ulang

- Batas harga terendah dan tertinggi per mata uang.
- Konversi otomatis: kapan terjadi, dan apakah bisa berjalan sendiri kemudian hari.
- Negara yang harganya harus termasuk pajak, dan siapa yang menyetor. Negara yang membebankannya ke pengembang ditunda dulu.
- Aturan menaikkan harga pelanggan lama: persetujuan, batas kenaikan, jeda, dan isi syarat layanan yang diwajibkan.
- Apakah uji harga bawaan toko berlaku untuk langganan.
- Syarat pengguna pindah negara akun.

### Hasil yang diminta

- Tabel siap salin: negara, mata uang, tiap paket, bulanan, tahunan, status pajak, alasan, keyakinan.
- Tabel kedua: angka sebelum pajak, karena konsol toko bisa meminta itu.
- Tabel pembanding semua cara hitung, kurs beserta tanggalnya, dan pendapatan bersih.
- Untuk pasar utama: harga rendah, sedang, tinggi, lalu satu rekomendasi.
- Rencana uji: apa yang diukur, ambang, dan tindakannya.
- Aturan kelompok untuk negara yang belum dihitung.

### Larangan harga lintas negara

- Memakai median langganan semua kategori sebagai harga jadi.
- Menyebut aturan angka akhir (.99) atau "terlalu murah membuat ragu" sebagai fakta tanpa bukti untuk jenis produknya.
- Memakai kelompok pendapatan Bank Dunia tanpa melihat PDB per orangnya. Satu kelompok bisa berisi negara yang kemampuan bayarnya sangat berbeda.
- Membandingkan harga termasuk pajak dengan harga belum termasuk pajak.
- Membiarkan harga di negara berinflasi tinggi tanpa jadwal peninjauan.
