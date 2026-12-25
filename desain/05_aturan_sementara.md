# Aturan sementara di aplikasi

Semua butir di sini **[D] (perlu disetujui pemilik)**: sudah berjalan di aplikasi, dibuat Kloply, dan bukan standar industri. Buka file ini hanya saat menyentuh bagiannya atau saat meminta persetujuan pemilik.

**Cara memakai:** bila pemilik menyetujui sebuah butir, pindahkan ke "Sudah disetujui" di bawah dengan tanggalnya. Bila pemilik mengubahnya, ubah aplikasinya, lalu tulis aturan yang baru. Nomor yang sudah dipakai tidak dipakai lagi.

Diperiksa terhadap kode pada 25 Des 2026.

## Yang disarankan diubah

Bukti di `desain/04_perilaku_pengguna.md` berbeda dengan yang berjalan sekarang.

| No | Sekarang | Saran | Kalau tetap |
|---|---|---|---|
| U1 | Nama usaha dan jam hitung wajib di persiapan awal (aturan pemilik, butir 62) | Boleh dilewati, dan ditanyakan lagi setelah laporan pertama | Pengguna mengetik dulu sebelum merasakan manfaatnya |
| U2 | "Lewati dulu" dan "Lanjut" memakai tombol utama yang sama di tempat yang sama saat menghitung stok | "Lewati dulu" memakai gaya tombol kedua | Orang yang menekan cepat bisa melewati bahan. Daftar sebelum kirim tetap menyebut yang kosong |
| U3 | ¼ ½ ¾ **menambah** jumlah di Hitung stok, tetapi **mengganti** pecahannya di Catat | Satu arti di semua layar: menambah | Pengguna harus mengingat dua arti |
| U4 | Keterangan kecil memakai huruf 12 sp di banyak tempat | Yang memengaruhi angka, misalnya satuan, dinaikkan ke 14 sp | Sulit dibaca di HP kecil dan di dapur yang redup |

## Yang disarankan tetap

### Hitung stok dan jadwal
| No | Aturan |
|---|---|
| H1 | Hitungan mulai jam 15.00 dianggap setelah tutup toko, sebelumnya dianggap sebelum buka. Bisa diganti sebelum dikirim |
| H2 | Hitungan berikutnya seminggu setelah yang terakhir, di jam yang dipilih. Roda jam mulai dari 22.00, menit per 5 |
| H3 | Jumlah lebih dari 3 kali hitungan lalu ditanya ulang |
| H4 | Bahan yang dikeluarkan dari daftar hitung tetap ada di resep dan bisa dipilih lagi |
| H5 | Bahan yang belum ada di resep dihitung stoknya, tetapi selisihnya ditulis "belum bisa dibandingkan" |
| H6 | Petunjuk "Tahan tombolnya supaya lebih cepat" muncul setelah lima ketukan |

### Laporan dan sebab selisih
| No | Aturan |
|---|---|
| L1 | Resep yang dibetulkan ikut mengubah laporan lama |
| L2 | Total penjualan beberapa hari yang melewati tanggal hitung dibagi rata per hari dan ditandai perkiraan |
| L3 | "Naik" atau "Turun" hanya ditampilkan bila lama kedua laporan berbeda paling banyak satu hari |
| L4 | Beberapa laporan digabung dari stok awal pertama ke stok akhir terakhir, dan batas rupiahnya dikalikan banyaknya laporan. Grafiknya paling banyak 12 laporan |
| L5 | Batas selisih besar mulai dari Rp25.000. "Jauh di atas biasanya" berarti 2 kali biasanya |
| L6 | Sebab dicari hanya bila selisihnya di luar batas biasanya, paling banyak tiga, yang ada petunjuknya lebih dulu. "Mungkin" berarti ada petunjuk di data, selain itu "Cek dulu" |
| L7 | Belanja mungkin dobel bila jumlah dan totalnya sama dalam 24 jam |
| L8 | Takaran dicurigai bila dua laporan sebelumnya juga lebih |
| L9 | Bahan terbuang disebut melonjak bila 2 kali rata-ratanya dan bedanya minimal sebesar batas rupiah |
| L10 | Uji takar: hasil timbang yang lebih dari 2 kali atau kurang dari setengah nilai tengahnya diminta dicek |
| L11 | Belanja dobel ditulis sebagai sebab selisih **lebih**, bukan kurang. `01_mekanisme.md` §8 sudah dibetulkan, karena dulu bertentangan dengan rumus §2 |

### Catat, harga, dan penjualan
| No | Aturan |
|---|---|
| C1 | Delapan pilihan bahan tampil dulu, yang terakhir dipakai di depan; sisanya lewat kolom cari. Daftar menampilkan 20 baris, lalu "Lihat lagi" |
| C2 | Harga 3 kali lipat atau sepertiga harga lama ditanya ulang dengan usul angka. Naik lebih dari 10% diberi tahu. Total di bawah Rp500 ditanya ulang |
| C3 | Modal memakai harga yang lebih baru antara belanja dan resep |
| C4 | Isi kemasan di bawah 100 gram atau ml ditanya ulang, karena biasanya maksudnya kg atau liter |
| C5 | Belanja yang menyusul dicatat dianggap terjadi tengah hari |
| C6 | Penjualan yang dicatat sebelum 04.00 pilihan awalnya "Kemarin". Di atas 9.999 porsi per menu ditanya ulang |
| C7 | Foto laporan dengan keyakinan rata-rata di bawah 75 ditolak; angka di bawah 85 ditandai "kurang jelas" |
| C8 | Nama menu dari file yang tidak cukup mirip dianggap menu berbeda dan ditanyakan |

### Menu, resep, dan persiapan awal
| No | Aturan |
|---|---|
| M1 | Menu contoh terisi di awal menurut jenis usaha. Yang sudah diubah atau sudah terjual tidak ikut terhapus |
| M2 | Mengganti jenis usaha mengganti menu contoh yang belum disentuh; contoh yang sudah dihapus tidak muncul lagi |
| M3 | Harga contoh tidak dipasang, dan menu contoh warung, bakeri, serta makanan kafe tanpa takaran, karena belum ada sumbernya |
| M4 | Tombol + dan − mengubah takaran 1, atau 5 bila takarannya di atas 20 gram atau ml |
| M5 | Bahan buatan sendiri diatur dari lembar harga bahan, dihitung dalam kg, liter, atau kemasan yang sudah dipilih. Belanja lamanya tidak diurai, dan Uji takar hanya memuat menu yang memakai bahan mentahnya langsung |

### Rapor Menu
| No | Aturan |
|---|---|
| R1 | Muncul setelah 14 hari yang ada catatan penjualannya, bukan hari kalender, dan minimal 3 menu terjual |
| R2 | Menu yang tidak pernah ditulis jumlahnya tidak ikut dibandingkan dan disebut namanya; yang ditulis 0 tetap ikut |
| R3 | "Nyaris" berarti kurang dari 25% di bawah batas laku, atau 5% di bawah rata-rata untung. "Rawan turun" berarti sedekat itu di atasnya |
| R4 | Harga yang berubah di tengah rentang: untungnya tetap tampil sebagai rata-rata, tetapi menunya tidak dibandingkan (`01_mekanisme.md` §10). `ilmu/02_menu_engineering.md` §4 membolehkan cara yang lebih longgar |
| R5 | Paling banyak 10 gelembung, sisanya "+N lagi". Di lembar simulasi ada satu baris "Yang biasa dicoba" dari `ilmu/02_menu_engineering.md` §3 |

### Link hitung dan kartu WA
| No | Aturan |
|---|---|
| W1 | Satu link pada satu waktu, diisi paling banyak lima orang |
| W2 | Hitungan yang terlambat diterima sampai 24 jam, dan ditahan di server paling lama 7 hari |
| W3 | Karyawan tidak melihat angka lalu, hanya diminta mengecek lagi bila isiannya lebih dari 3 kalinya |
| W4 | Setelah disetujui, hanya angka yang dipilih yang disimpan. Nama panggilan hanya ada di HP pemilik, tidak ikut cadangan |
| W5 | Kartu WA: Versi Pemilik terbuka lebih dulu, "Angka sementara" ditulis bila catatannya belum lengkap, laporan contoh tidak bisa dikirim, dan gambarnya selalu terang dengan ukuran 4:5 |

### Akun, setelan, dan tampilan
| No | Aturan |
|---|---|
| A1 | Masuk tidak wajib. Di perkenalan hanya ada teks kecil "Sudah punya akun? Masuk" |
| A2 | Catatan langsung dikembalikan hanya bila HP masih kosong dan cadangannya satu; selain itu pengguna memilih. Keluar tidak menghapus catatan di HP |
| A3 | Cadangan dikirim 3 detik setelah ada perubahan dan dicoba lagi tiap 60 detik, selama aplikasinya terbuka. Foto di Catatan tim tidak ikut |
| A4 | Baris yang fiturnya belum ada disembunyikan, bukan ditulis "menyusul" |
| A5 | Sakelar Getaran tampil di HP yang punya motor getar. Sampai disentuh, ia mengikuti getar sentuhan HP; dinyalakan sendiri, Kloply tetap bergetar walau getar sentuhan HP mati. "Kurangi animasi" tetap ada, dan bila dimatikan mengikuti HP |
| A6 | Batas selisih di atas Rp1.000.000 diberi peringatan, tetapi boleh disimpan |
| A7 | Nama tab kelima "Lainnya". Kata status: Aman, Selisih sedang, Selisih besar. Setelah disetujui, perbarui `00_konsep.md` §6 |
| A8 | Huruf Inter. Android 8.0 ke atas. Gestur kembali, bilah sistem, dan pemilih file mengikuti Android |
| A9 | Suara aktif sejak awal, tetapi selalu diam saat HP mode senyap atau getar, supaya tidak mengganggu di kafe atau rapat; volume, nada, dan lama geraknya masih dugaan sampai dicoba di HP |
| A10 | Daftar sapaan di kepala Beranda (butir 76) |

## Sudah disetujui

Belum ada.
