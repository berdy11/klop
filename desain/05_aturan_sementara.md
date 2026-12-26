# Aturan sementara di aplikasi

Aturan buatan Kloply **[D]**: keputusan desain, bukan standar industri. Buka file ini hanya saat menyentuh bagiannya atau saat meminta persetujuan pemilik.

**Cara memakai:** aturan baru ditulis di "Menunggu pemilik". Bila disetujui, pindahkan ke "Sudah disetujui" dengan tanggalnya. Bila pemilik mengubahnya, ubah aplikasinya, lalu tulis aturan yang baru. Nomor yang sudah dipakai tidak dipakai lagi.

## Menunggu pemilik

Sembilan bahasa. Yang sudah diputuskan pemilik, 26 Des 2026: Inggris menjadi bahasa bawaan.

| No | Aturan |
|---|---|
| P38 | Nama bahasa yang sedang dipakai selalu tampil di pojok atas layar perkenalan dan bisa diketuk |

Negara dan mata uang. Yang sudah diputuskan pemilik, 26 Des 2026: Amerika Serikat dibuka di putaran pertama bersama Indonesia.

| No | Aturan |
|---|---|
| P40 | Negara usaha sudah terisi dari kartu SIM, jaringan, wilayah HP, lalu zona waktu, tanpa izin dan tanpa internet, dan bisa diganti di Persiapan atau Lainnya. Usaha yang sudah ada sebelum aturan ini tetap Indonesia |
| P41 | Setelah ada uang yang tersimpan, hanya bisa pindah ke negara yang mata uangnya sama. Kloply tidak pernah menghitung kurs. Untuk mata uang lain: simpan file ekspor, hapus data aplikasinya, lalu mulai usaha baru |
| P42 | Dua HP memilih mata uang berbeda saat terputus: yang uangnya sudah tersimpan di usaha dipakai. Uang yang baru ditulis di HP satunya dikosongkan dan diberitahukan; jumlah bahannya tetap |
| P43 | Batas selisih besar tiap mata uang setara Rp25.000 menurut daya beli Bank Dunia, dibulatkan (US$5, ¥500, €2,50). Mata uang tanpa data memakai 5, atau 500 bila tidak punya sen. Bisa diganti di Lainnya |
| P44 | Tanda ribuan, desimal, dan urutan tanggal di laporan mengikuti negara usaha, bukan bahasa aplikasi. Angka selalu 0–9 |
| P45 | Tanggal yang bisa dibaca dua cara dan tidak terbukti dari isi laporannya, misalnya 03/12/2026 di Kanada, ditanyakan sekali untuk seluruh laporan |
| P46 | Saat mengetik harga, titik dan koma sama-sama berarti sen. Tiga angka di belakangnya berarti ribuan. Tempelan yang artinya tidak pasti ditolak, bukan ditebak |
| P47 | Harga contoh untuk dolar Amerika: susu, kopi, dan es krim dari harga rata-rata BLS November 2026, dibulatkan; selebihnya buatan Kloply. Mata uang lain disetarakan dari contoh rupiah menurut daya beli |

## Sudah disetujui

Seluruh butir di bawah disetujui pemilik, 25 Des 2026, kecuali P1–P32 yang disetujui 26 Des 2026, dan P33–P37 serta P39 yang diputuskan 27 Des 2026.

### Baca laporan lewat internet dan bahasa
Baca laporan lewat internet (AI dari OpenAI). Diputuskan pemilik, 26 Des 2026: file dan catatan untuk semua yang masuk akun, foto untuk paket berbayar, 10 bacaan sehari, dan angkanya diperiksa sebelum disimpan.

| No | Aturan |
|---|---|
| P33 | HP selalu membaca sendiri dulu. Setelah pengguna setuju sekali, laporan yang meragukan langsung dikirim tanpa ditanya lagi, dan bisa dimatikan di Lainnya. Yang sudah terbaca jelas tidak dikirim, tetapi tombolnya tetap ada di bawah |
| P34 | Angka yang tidak ketemu di laporan aslinya tampil paling atas dengan tulisan aslinya, dan tidak menghalangi Simpan |
| P35 | Letak kolom yang sudah disimpan diingat di HP, jadi laporan berikutnya dengan judul kolom yang sama tidak dikirim lagi |
| P36 | Bacaan yang gagal ikut mengurangi jatah 10 kali sehari. PDF dibaca sampai 5 halaman pertama. Isi yang tidak beraturan dibaca sampai 160 baris file atau 400 baris catatan; tabel biasa tidak dibatasi |
| P37 | HP yang bahasanya belum dipunyai Kloply (misalnya Jawa, Katalan, atau Prancis) memakai bahasa negara tempat HP itu dipakai: kartu SIM, jaringan, wilayah HP, lalu zona waktu. Bila negaranya belum punya bahasa di Kloply, dipakai kerabat bahasanya menurut CLDR, selain itu Inggris. Bahasa yang dipunyai Kloply dan dipilih di HP selalu menang, dan VPN tidak berpengaruh |
| P39 | Kartu link di WhatsApp, untuk hitungan dan undangan cabang, memakai bahasa aplikasi yang membagikannya, di sembilan bahasa. WhatsApp mengambil kartunya di HP pengirim, jadi bahasa penerimanya tidak bisa diketahui |

### Layar pembuka, langganan, dan cabang
| No | Aturan |
|---|---|
| P1 | Layar pembuka untuk pengguna baru tampil 2,2 detik lalu lanjut sendiri, dan bisa dilewati dengan ketukan. Yang sudah memakai Kloply hanya melihat logo dari sistem, tanpa ditahan |
| P2 | Bunyi Kloply diam selama HP memutar musik, supaya tidak ikut keluar di pengeras suara kafe |
| P3 | Paket Gratis memantau 15 bahan. Setelah masa coba, 15 bahan dengan belanja 3 bulan terakhir terbesar terpilih sendiri (yang tanpa belanja diurutkan menurut harga kemasannya), lalu pengguna bebas menggantinya kapan saja. Hitung stok dan semua laporan, termasuk yang lama, hanya memakai bahan yang dipantau. Yang lain hanya tidak dihitung, tidak dihapus. Pilihannya ikut cadangan |
| P4 | Riwayat 3 bulan di paket Gratis hanya menyaring yang tampil. Laporan terbaru selalu bisa dibuka, ekspor data tetap lengkap, dan semuanya tampil lagi setelah berlangganan |
| P5 | Tanpa internet, langganan yang terakhir diketahui aktif tetap berlaku 7 hari. Jam HP yang dimundurkan tidak memperpanjang masa coba |
| P6 | Masa coba Pro 14 hari dimulai dari ketukan pengguna, sekali per akun. Tanpa akun dihitung per HP, jadi bisa terulang bila aplikasinya dipasang ulang. Kartu di Beranda muncul 2 hari sebelum habis, sesudah habis, dan saat pembayaran gagal; semuanya bisa ditutup |
| P7 | Yang tidak pernah tertahan paywall: baca foto selama persiapan awal, link hitung yang sudah dibagikan sampai habis waktunya, dan menutup paywall. Paywall hanya muncul karena ketukan |
| P8 | Langganan bisa dibeli tanpa akun Kloply. Bila masuk akun, langganannya tercatat untuk usahanya di server. Bila server tidak menjawab selama sehari, HP sendiri yang mengakui pembeliannya ke Google supaya uangnya tidak dikembalikan otomatis |
| P9 | Naik ke Usaha berlaku saat itu juga dan Google Play menagih selisihnya. Turun ke Pro berlaku di perpanjangan berikutnya. Paket Usaha tidak ditampilkan selama produknya belum dijual |
| P10 | Satu cabang boleh punya lebih dari satu kepala cabang, dan pemilik bisa mengundang lagi kapan saja. Undangan baru membatalkan undangan sebelumnya untuk cabang yang sama |
| P11 | Kode undangan yang belum diterima disimpan di HP pemilik, supaya undangan yang sama bisa dikirim lagi selama 3 hari |
| P12 | Undangan yang salah, lewat 3 hari, atau sudah dipakai memakai satu kalimat, karena server sengaja tidak membedakannya |
| P13 | HP kepala cabang yang dikeluarkan menghapus salinannya saat tersambung. Catatan yang belum terkirim ikut hilang, dan itu ditulis di kabarnya |
| P14 | Keluar dari akun atau menghapus akun di HP kepala cabang juga menghapus salinan catatan cabangnya dari HP itu |
| P15 | Kepala cabang tidak bisa mengubah daftar bahan, tempat simpan, resep, uji takar, jam hitung, batas selisih, dan nama usaha, dan tidak bisa mengekspor atau memasukkan file. Semua itu berlaku untuk seluruh usaha |
| P16 | Kepala cabang mencatat jumlah porsi yang terjual, tetapi nilai rupiah penjualannya tidak ditampilkan |
| P17 | HP yang sudah berisi catatan memakai satu usaha pada satu waktu: menerima undangan mengganti isinya, setelah diberi tahu dan ditawari menyimpan ke file |
| P18 | Halaman undangan menulis "Tidak terbuka?" bila aplikasinya tidak terbuka dalam 2,5 detik |
| P19 | HP kepala cabang mengikuti paket pemiliknya: tidak ada batas, baris Langganan, atau paywall di sana. Cabang di luar batas paket dijaga server |
| P20 | Paling banyak 3 cabang yang buka. Cabang tidak bisa dihapus, hanya ditutup. Yang ditutup tidak bisa dibuka lagi (hanya "Urungkan" tepat sesudahnya), laporannya tetap ada |
| P21 | Saat menambah cabang kedua, tempat yang pertama ikut diberi nama. Sebelum itu, satu-satunya hal tentang cabang yang tampil adalah satu baris di Lainnya |
| P22 | Mengganti cabang tetap di tab yang sama. Isian yang belum disimpan ditahan per cabang, dan kembali saat cabang itu dipilih lagi |
| P23 | Bahan yang dipindah dinilai dengan harga di cabang asal. Stok asal berkurang saat dikirim, stok tujuan bertambah saat ditandai sampai. Kekurangan di jalan ditulis terpisah dan tidak masuk selisih cabang mana pun |
| P24 | "Sudah sampai" mati bila dicatat dari cabang asal, dan menyala bila dicatat dari cabang tujuan atau dari petunjuk. Mengubah jumlah yang dikirim ikut mengubah yang diterima bila tadinya sama |
| P25 | "Mungkin ada bahan yang pindah" muncul bila bahan yang sama lebih di satu cabang dan kurang di cabang lain, hitungannya berjarak kurang dari 7 hari, dan nilai yang saling menutupi minimal sebesar batas selisih rupiah. "Bukan pindah bahan" menghilangkannya untuk laporan itu |
| P26 | Persen tiap cabang = bahan hilang ÷ modal bahan yang seharusnya terpakai. Total menjumlah laporan yang hitungannya berjarak kurang dari 7 hari dari yang terbaru, dan selalu menyebut "2 dari 3 cabang". Cabang yang ditutup minggu itu tetap ikut. Tidak ada peringkat |
| P27 | Pengingat hitung untuk beberapa cabang digabung menjadi satu notifikasi yang menyebut nama cabangnya, tetap paling banyak 2 kali seminggu untuk seluruh usaha |
| P28 | Kepala cabang memakai Pindah bahan dari Catat: mencatat yang keluar dari cabangnya, dan menandai yang sampai di sana. Cabang asalnya terkunci, dan "Sudah sampai" tidak ditanyakan karena yang menandai cabang tujuan. Ia melihat nama cabang lain, tetapi tidak melihat stok, laporan, atau pindahan yang tidak menyangkut cabangnya |
| P29 | Kepala cabang asal bisa membetulkan jumlah dan tanggal kirimannya kapan saja, tetapi hanya bisa menghapusnya selama belum ditandai sampai. Angka yang diterima milik cabang tujuan, jadi tidak ikut berubah. Pemilik tetap bisa mengubah keduanya (P24) |
| P30 | Kiriman yang lupa dicatat cabang asalnya belum bisa dicatat oleh kepala cabang tujuan; dicatat dari cabang asal atau oleh pemilik |
| P31 | Bahan buatan sendiri yang dipindah dinilai per bahan mentahnya dengan harga cabang asal saat dicatat. Bila harga itu tidak tercatat, dipakai harga cabang tujuan |
| P32 | Di paket untuk satu cabang, cabang yang sedang dibuka pemilik adalah yang dipakai. Berpindah cabang ditanyakan dulu. Cabang lain hanya bisa dilihat, catatannya tidak dihapus, dan Pindah bahan mengarah ke Pilih paket. Boleh berpindah lagi kapan saja |

### Yang diubah
| No | Aturan |
|---|---|
| U1 | Nama usaha dan jam hitung boleh dilewati di persiapan awal. Setelah laporan pertama, Beranda menanyakannya satu kali lewat kartu "Lengkapi usahamu"; "Tidak usah" menghilangkannya |
| U2 | "Lewati dulu" memakai gaya tombol kedua, "Lanjut" tombol utama. Berlaku di aplikasi dan di halaman karyawan |
| U3 | ¼ ½ ¾ dan "Utuh" selalu **menambah**, di Hitung stok dan di Catat. Menguranginya lewat tombol − atau mengetik |
| U4 | Keterangan yang memengaruhi angka (satuan, isi kemasan, harga, alasan, peringatan) minimal 14 sp. Huruf 12 sp hanya untuk label sumbu, pil, waktu, dan penghitung langkah |

### Hitung stok dan jadwal
| No | Aturan |
|---|---|
| H1 | Hitungan mulai jam 15.00 dianggap setelah tutup toko, sebelumnya dianggap sebelum buka. Bisa diganti sebelum dikirim |
| H2 | Hitungan berikutnya seminggu setelah yang terakhir, di jam yang dipilih. Roda jam mulai dari 22.00, menit per 5 |
| H3 | Jumlah lebih dari 3 kali hitungan lalu, nol, atau di bawah seperempat hitungan lalu ditanya ulang, tanpa menahan. Nol tidak ditanya bila hitungan lalunya juga nol. Yang terlalu sedikit baru ditanya setelah 0,7 detik, karena menambah satu per satu selalu melewati angka kecil. Karyawan tidak diberi tahu hitungan lalunya. Bagian nol dan sedikit: disetujui 27 Des 2026; angka seperempat dan 0,7 detik [D] |
| H2b | Pengecualian H2: setelah stok awal, pengguna boleh memilih menghitung besok 5 bahan yang nilai stoknya paling besar dan dipakai resep. Hasilnya ditulis "angka awal". Berlaku sampai 2 hari setelah stok awal; jadwal mingguannya tidak bergeser, dan laporan mingguan tetap dihitung dari stok awal. Fiturnya disetujui 27 Des 2026; batas 2 hari dan cara memilih bahannya [D] |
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
| A7 | Nama tab kelima "Lainnya". Kata status: Aman, Selisih sedang, Selisih besar. |
| A8 | Huruf Inter. Android 8.0 ke atas. Gestur kembali, bilah sistem, dan pemilih file mengikuti Android |
| A9 | Suara aktif sejak awal, tetapi selalu diam saat HP mode senyap atau getar, supaya tidak mengganggu di kafe atau rapat. Kerasnya mengikuti volume media (laporan pemilik, 26 Des 2026) |
| A10 | Daftar sapaan di kepala Beranda (butir 76) |

