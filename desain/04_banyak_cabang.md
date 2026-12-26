# Lebih dari satu cabang: konsep dan simulasi

Status: rancangan 23 Des 2026, atas permintaan pemilik. Semua butir **[D] (perlu disetujui pemilik)** kecuali yang bertanda [S]. Bisa dicoba di `prototipe/index.html`: panel peninjau, "Jumlah cabang (uji)" = 3. Risetnya ada di dokumen lokal pemilik.

## Inti

1. **Setiap cabang dihitung sendiri.** Stok, belanja, penjualan, hitungan, dan laporannya terpisah. Selisih gabungan bisa menutupi masalah: lebih 6 L di satu cabang dan kurang 6 L di cabang lain terlihat seperti nol.
2. **Menu dan resep boleh dipakai bersama.** Harga beli tetap mengikuti belanja tiap cabang.
3. **Pemilik satu cabang tidak melihat apa pun tentang cabang,** kecuali satu baris di Lainnya.

## Rumus

| Hal | Cara | Dasar |
|---|---|---|
| Sebenarnya terpakai per cabang | stok awal + belanja + pindah masuk − pindah keluar − retur − stok akhir | [S] `01_mekanisme.md` §2; sudah ada di `aplikasi/mesin` |
| Pembanding antar cabang | bahan hilang ÷ modal bahan yang seharusnya terpakai | [D], turunan dari rumus % di `01_mekanisme.md` §2 |
| Nilai bahan yang dipindah | jumlah × harga di cabang pengirim, jadi total semua cabang tidak berubah. Bahan buatan sendiri: per bahan mentahnya | [D], belum ada sumber |
| Total semua cabang | jumlah cabang yang sudah dihitung, selalu menyebut "2 dari 3 cabang" | [D] |

Rupiah dan persen ditampilkan bersama. Cabang kecil bisa hilang lebih sedikit dalam rupiah, tetapi lebih banyak menurut ukurannya. Cabang tidak diberi peringkat, juara, atau warna merah.

## Simulasi angka

Angka contoh, bukan data nyata.

| | Dago | Buah Batu | Antapani | Total |
|---|---|---|---|---|
| Seharusnya terpakai | Rp10.050.000 | Rp3.960.000 | belum dihitung | |
| Bahan hilang | Rp412.000 (4,1%) | Rp217.750 (5,5%) | belum dihitung | Rp629.750, 2 dari 3 cabang |
| Susu UHT | lebih 10,5 L | kurang 6 L | | |
| Setelah pindah 6 kotak dicatat | Rp301.000 (3,0%) | Rp217.750 (5,5%) | belum dihitung | Rp518.750 |

6 kotak × Rp18.500 = Rp111.000. Jadi Rp111.000 "bahan hilang" di Dago sebenarnya cuma susu yang lupa dicatat pindah.

## Alur

1. **Tambah cabang:** Lainnya → Cabang → Tambah. isi nama, lalu hitung stok awalnya. Menu dan resepnya sama.
2. **Ganti cabang:** nama cabang di bawah judul Beranda, Hitung, dan Catat. Semua yang dicatat masuk ke cabang yang tertulis di sana.
3. **Semua cabang:** total, daftar cabang, dan bahan yang dipindah.
4. **Pindah bahan:** dari, ke, bahan, jumlah. Bisa "sudah sampai" atau "masih di jalan".
5. **Petunjuk otomatis:** bahan yang sama lebih di satu cabang dan kurang di cabang lain pada minggu yang sama, tanpa catatan pindah → "Mungkin ada bahan yang pindah". Pengguna yang memutuskan; tidak pernah dicatat otomatis.

## Bagaimana jika

| Keadaan | Yang terjadi |
|---|---|
| Satu cabang belum dihitung | Ditulis "Belum dihitung", bukan Rp0; total menyebut berapa cabang yang masuk |
| Hari hitung berbeda | Boleh. Total hanya menjumlah laporan minggu yang sama; aplikasi menyarankan hari yang sama |
| Yang diterima lebih sedikit | Kekurangannya ditulis terpisah sebagai kurang di jalan, tidak dibebankan ke cabang mana pun |
| Kiriman tidak sampai | "Tidak sampai"; stok tujuan tidak bertambah |
| Masih di jalan saat hitung stok | Sudah keluar dari cabang asal, belum masuk ke tujuan, dan terlihat di daftar |
| Satu file kasir berisi semua cabang | Dibaca dari kolom cabang, lalu pengguna mencocokkan namanya sekali. **Belum ada di prototipe** |
| Resep satu cabang berbeda | Menu itu dilepas dari resep bersama. **Belum ada di prototipe** |
| Harga beli berbeda | Modal per porsi dihitung per cabang |
| Cabang tutup | Tidak bisa dicatat dan tidak bisa dibuka lagi; laporannya tetap tersimpan. Salah tekan: "Urungkan" di pesan bawah, sebelum penutupannya dikirim. Catatan pindah dengan cabang itu hanya bisa dibaca |
| Bahan datang tapi cabang asal lupa mencatat | Dicatat dari cabang asal atau oleh pemilik. Kepala cabang tujuan mencatat lalu cabang asal mengiyakan: **belum ada** (P30) |
| Karyawan membuka link | Link milik satu cabang dan namanya tertulis di atas |
| Langganan berakhir | Yang dipakai adalah cabang yang sedang dibuka; berpindah ditanyakan dulu. Cabang lain hanya bisa dilihat, catatannya tetap ada (P32) |

## Tahap

| Tahap | Isi |
|---|---|
| Pertama | Cabang terpisah, resep bersama, pindah bahan, perbandingan, link per cabang. Kepala cabang memakai HP dan akun sendiri lewat Supabase |
| Nanti | Gudang: tempat tanpa penjualan, hanya menerima dan mengirim |
| Nanti, perlu riset | Dapur pusat yang membuat saus atau adonan, karena bahan mentah berubah menjadi bahan jadi |

## Kepala cabang

Keputusan pemilik, 23 Des 2026: **memakai HP dan akun sendiri**. Karyawan lain tetap memakai link hitung tanpa akun.

- Diundang pemilik lewat WA; satu orang untuk satu cabang, dan tidak membayar.
- Melihat dan mencatat cabangnya saja. Tidak melihat cabang lain, harga jual, Rapor Menu, dan langganan. Tab Menu tidak ditampilkan [D].
- Bisa menyetujui hitungan karyawan di cabangnya [D].
- Pemilik bisa mengeluarkannya kapan saja; catatannya tetap ada.
- Aturan akses di database: `server/usaha/README.md`.

## Masih menunggu pemilik

1. Dapur pusat: disarankan setelah versi pertama.

## Rancangan data (26 Des 2026) [D]

Sudah ada di kode: basis data versi 10, buku per cabang, layar cabang, pindah bahan, Semua cabang, ekspor, pengingat, dan kabar link per cabang. Aturan kecilnya di `desain/05_aturan_sementara.md` P20–P27. Menyamakan dua HP ada di `Cadangan.kt`.


- **Basis data HP versi 10:** kolom `cabang` di `catatan`, `penjualan`, dan `hitungan` (bawaan "pertama"); batas unik hitungan menjadi (cabang, sampai), jadi tabelnya dibuat ulang lewat salinan sementara; kolom `cabang` dan `ke` di tabel tanda `cadangan`. Tes kenaikannya di `BasisLama.kt`.
- **`Cabang`, `Pindah`, dan `Terima`** menjadi jenis baru di `Tambahan.kt`. Id cabang di HP sama dengan di server, kecuali "pertama" = cabang tertua di server, termasuk yang sudah ditutup.
- **Buku** (`BukuCatatan`, `BukuPenjualan`, `BukuHitungan`, `BukuTambahan`) menyimpan semua cabang, tetapi `isi`-nya hanya cabang yang sedang dibuka; cadangan memakai semuanya. Hitungan yang sedang berjalan, isian penjualan, dan link hitung punya simpanan sendiri per cabang.
- **Dua HP** (`Cadangan.samakan`, `Gabung.kt`): ambil kejadian setelah nomor `urut` terakhir, gabungkan, simpan, baru kirim. Berjalan saat aplikasi terlihat, setelah ada perubahan, dan tiap 60 detik [D]. Per kunci, perubahan di HP ini yang belum terkirim menang; selain itu yang terakhir di server. Sidiknya dihitung ulang dari `IsiCadangan`, karena Postgres mengubah urutan isi JSON. Data yang belum dikenal versi ini dibiarkan, dan ditarik ulang setelah aplikasinya diperbarui.
- **Setelan usaha** digabung per isian, dibandingkan dengan yang terakhir sama dengan server. Nama yang diganti di satu HP dan jam yang diganti di HP lain sama-sama tetap.
- **Selama menghitung, mencatat penjualan, atau membuka resep,** daftar bahan dan menu di layar tidak berganti; perubahan dari HP lain masuk setelah layarnya ditutup. Kirimannya tetap jalan.
- **Bentrok** (`Rapikan.kt`), hasilnya sama di semua HP, dan angka yang tidak dipakai ditulis di riwayat perubahan:
  - hitungan dengan cabang dan batas yang sama digabung per bahan; angka yang lebih baru dipakai;
  - penjualan yang tanggalnya bertindih memakai yang lebih baru;
  - bahan dengan nama dan satuan takar yang sama menjadi satu, beserta resep, hitungan, dan catatannya. Bila satuan takarnya berbeda, keduanya dibiarkan;
  - bahan atau menu yang dihapus di satu HP tetapi baru dipakai di HP lain kembali lagi;
  - cabang bernama sama diberi angka.
- **Pindah bahan** masuk laporan sebagai catatan masuk dan keluar. Penghapusannya dikirim sebagai jenis aslinya dengan tanda `hapus`, bukan `batal`.
- **Pindah bahan di HP kepala cabang** (P28–P30) hanya menulis sisi cabangnya: `pindah` dari cabangnya, dan `terima` di cabangnya. Cukup dengan SQL 001 dan 002. Nama cabang lain sampai lewat catatan cabang dari pemilik (`setelan:cabang:…`), yang berlaku untuk semua cabang.
- **`Pindah.hargaMentah`** membawa harga bahan mentah di cabang asal (P31), jadi laporan cabang tujuan sama di HP pemilik dan HP kepala cabangnya.
- **Yang memuat harga jual** (promo, pesan antar, jejak perubahan penjualan) dikirim sebagai `harga_jual`, supaya tidak terbaca kepala cabang.
- **Menutup cabang** dikirim setelah semua catatannya sampai, karena server menolak catatan untuk cabang yang sudah ditutup. Dikirim paling cepat 60 detik setelah ditutup [D], karena server tidak bisa membuka cabang lagi. Catatan dari HP yang terlambat tersambung tetap ada di HP itu, tetapi tidak terkirim.
- **Kepala cabang di HP:** hanya mengirim catatan cabangnya; menu, bahan, dan resep selalu mengikuti server. Salinannya dihapus dari HP bila ia dikeluarkan, keluar dari akun, atau akun lain masuk [D]. Tanpa internet, salinannya tetap ada.
- Kepala cabang bisa mencatat dengan SQL 001 dan 002. Keterangan cabangnya (catatan tim, belanja rutin, jejak perubahan) baru terkirim setelah `server/usaha/003_batas_dan_langganan.sql` terpasang; sebelum itu tertahan di HP-nya.
