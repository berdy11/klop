# Aturan pengembangan aplikasi Android untuk Google Play

Status: **berlaku**, v1.1, 26 Des 2026 (AKN-1 sampai AKN-4, PRV-2, PRV-6, dan §12–§13 disesuaikan dengan akun organisasi dan halaman yang akan terbit; v1.0: 23 Des 2026). Dicek ulang ke halaman Google oleh pemeriksa kedua: BYR-2, BYR-6, BYR-9, PRV-6, TOK-1, TEK-1, TEK-4, TEK-7, AKN-1. Aturan lain baru dibuka oleh penyusunnya; buka lagi sumbernya sebelum dipakai untuk keputusan rilis.

Dibuat 23 Des 2026. Semua sumber dibuka 23 Des 2026. **Tinjau ulang 23 Mar 2027 [D]** dan sebelum setiap rilis besar; tenggat di §9 bisa lebih dulu.

## Cara memakai

- **WAJIB**: kebijakan atau syarat Google Play. Pelanggaran bisa berujung penolakan, penghapusan, atau penangguhan.
- **MUTU**: pedoman resmi. Memengaruhi mutu dan peluang promosi, tetapi bukan kewajiban kebijakan.
- **SARAN**: turunan kami dari sumber, ditandai [D].
- **Info** dan **Teknis** bukan tingkat kewajiban: Info menjelaskan cakupan, Teknis adalah perilaku sistem Android yang pasti terjadi dan harus ditangani.
- Kode dalam kurung siku merujuk ke daftar sumber di §11. Nomor aturan tetap; aturan yang dicabut tidak dipakai ulang nomornya.
- Aturan ini tidak memutuskan hal hukum. Tanda **[AHLI]** berarti perlu dicek ahli.

---

## 1. Pembayaran dan langganan (BYR)

| No | Tingkat | Boleh / harus | Tidak boleh | Cara memeriksa | Sumber |
|---|---|---|---|---|---|
| BYR-1 | WAJIB | Fitur digital yang dijual di aplikasi, termasuk perangkat lunak usaha, dibayar lewat Google Play Billing | Metode bayar sendiri di luar program resmi | Coba setiap tombol beli | [P1] |
| BYR-2 | WAJIB | Tautan ke kebijakan privasi, bantuan, dan akun, selama halamannya tidak berujung ke pembayaran lain | Tautan, webview, teks, alur daftar, atau **listing** yang mengarahkan ke pembayaran luar, kecuali ikut program negara (BYR-13) | Buka semua tautan keluar dan ikuti sampai ujung | [P1][P2] |
| BYR-3 | WAJIB | Layar beli menampilkan harga, frekuensi tagihan, perpanjangan otomatis, dan apakah aplikasi bisa dipakai tanpa langganan | Menyembunyikan syarat di balik ketukan tambahan | Baca layar tanpa mengetuk apa pun | [P3] |
| BYR-4 | WAJIB | Nominal yang ditagih paling menonjol. Paket tahunan menulis harga setahun | Harga per bulan paling menonjol untuk paket tahunan | Bandingkan ukuran dan posisi angka | [P3] |
| BYR-5 | WAJIB | Tombol tutup atau "tetap gratis" terlihat jelas | Menyamarkan tombol tutup; beberapa layar berurutan dengan tombol di tempat sama yang membuat orang tidak sengaja berlangganan | Uji di layar kecil dan huruf besar | [P3] |
| BYR-6 | WAJIB | Uji coba menyebut lama, isi yang terbuka, apa yang terjadi sesudahnya, harga sesudahnya, dan cara berhenti | Menonjolkan "gratis" tanpa menjelaskan tagihan otomatis, bila ada | Cocokkan lima hal itu di layar | [P3] |
| BYR-7 | WAJIB | Harga dan syarat dalam bahasa dan mata uang pengguna, seluruhnya | Lokalisasi separuh | Uji tiap bahasa dan negara rilis | [P3] |
| BYR-8 | WAJIB | Harga di aplikasi sama dengan jendela bayar Play | Harga ditulis tetap di kode | Ambil harga terformat dari `ProductDetails`, lalu bandingkan | [P1][B1] |
| BYR-9 | WAJIB | Halaman pengaturan akun punya tautan **kelola atau berhenti langganan** ke Pusat Langganan Google Play | Hanya menjelaskan caranya lewat teks | Ketuk dari pengaturan; harus membuka halaman langganan | [P3][B2] |
| BYR-10 | WAJIB | Nama produk langganan menggambarkan paketnya | Nama produk "Uji coba gratis" untuk langganan berulang | Cek nama produk di Play Console | [P3] |
| BYR-11 | WAJIB | Langganan memberi manfaat berkelanjutan, dan janji manfaatnya benar | Mengurangi manfaat setelah orang membayar | Cocokkan daftar fitur dengan versi yang dirilis | [P3] |
| BYR-12 | MUTU | Pembelian diverifikasi, status tertunda ditangani, dan **di-acknowledge dalam 3 hari**; bila tidak, uang dikembalikan otomatis | Membuka fitur saat status masih PENDING | Uji kartu tes, pembayaran tertunda, dan pasang ulang | [B1] |
| BYR-13 | WAJIB bila dipakai | Pembayaran alternatif atau tautan luar hanya setelah mendaftar program, hanya untuk negara yang didukung, memakai API resminya, dan membayar biaya layanan | Memakainya untuk semua negara sekaligus | Uji dengan akun dari negara lain | [P4][P5][P6][P7] |
| BYR-14 | WAJIB (mulai 27 Jan 2027) | Potongan berdasar kelayakan (misal pelajar) menyebut syarat, cara verifikasi, dan harga setelah tidak layak | – | Hanya bila potongan itu ada | [T1] |
| BYR-15 | SARAN [D] | Tombol "Pulihkan pembelian" yang memanggil `queryPurchasesAsync()`, dan pemeriksaan yang sama saat aplikasi dibuka | – | Pasang ulang, lalu cek status | [B1] |

**Uji coba yang diatur aplikasi sendiri:** tidak ditemukan larangan tertulis di kebijakan yang dibaca. BYR-6 tetap dipakai. Jika tidak ada tagihan otomatis, tulis itu dengan jelas dan pastikan memang tidak ada.

**"Pulihkan pembelian":** tidak ditemukan sebagai kewajiban di halaman kebijakan langganan.

### Pengecualian pembayaran per negara, per 23 Des 2026

| Wilayah | Pilihan resmi | Sumber |
|---|---|---|
| Inggris, EEA | Billing choice: Play Billing berdampingan dengan pembayaran alternatif atau tautan luar (sejak 30 Jun 2026). EEA juga punya program terpisah tanpa Play Billing | [P4][P5] |
| Australia, Jepang | Billing choice sejak 30 Sep 2026 | [P4] |
| Korea Selatan, Turki, Afrika Selatan | Billing choice dijadwalkan 31 Des 2026 | [P4] |
| Amerika Serikat | Dua program terpisah: pembayaran alternatif dan tautan luar. Bergantung pada putusan pengadilan dan bisa berubah. Transaksi wajib dilaporkan sejak 1 Okt 2026 | [P6][P7] |
| Indonesia, Brasil | Uji coba user choice billing untuk aplikasi nongim; pengembang harus terdaftar sebagai bisnis | [P5][P8] |
| India | User choice billing | [P5] |
| Lainnya | Jadwal umum 30 Sep 2027; sampai saat itu BYR-1 dan BYR-2 penuh | [P9] |

Semua pilihan ini sukarela. Biaya layanan tetap berlaku.

## 2. Privasi dan data (PRV)

| No | Tingkat | Boleh / harus | Tidak boleh | Cara memeriksa | Sumber |
|---|---|---|---|---|---|
| PRV-1 | WAJIB | Kebijakan privasi di Play Console **dan** di dalam aplikasi, walau tidak mengumpulkan data | Tautan kosong, PDF, halaman yang bisa diedit umum, atau dibatasi wilayah | Buka dari luar negeri dan tanpa login | [D1][D2] |
| PRV-2 | WAJIB | Isinya: pengembang dan kontak privasi, jenis data, pihak penerima, keamanan, lama simpan, dan cara hapus. Nama aplikasi atau pengembang disebut | – | Cocokkan poin satu per satu | [D1] |
| PRV-3 | WAJIB | Formulir Data safety diisi, termasuk untuk pengujian tertutup dan untuk aplikasi tanpa pengumpulan data | Isi yang berbeda dari perilaku aplikasi atau SDK | Rekam lalu lintas jaringan, lalu bandingkan | [D3] |
| PRV-4 | WAJIB | "Dikumpulkan" berarti data **keluar dari HP**. Data berpseudonim tetap dinyatakan. Nama panggilan masuk kategori Name | Menganggap ID acak tidak perlu dinyatakan | Tabel data per fitur | [D3] |
| PRV-5 | Info | Tidak perlu dinyatakan sebagai pengumpulan: data yang hanya diproses di HP; unggahan pengguna langsung ke Drive miliknya, selama pengembang tidak pernah mengaksesnya | – | Periksa bahwa cadangan tidak lewat server sendiri | [D3] |
| PRV-6 | WAJIB | Bila akun bisa dibuat dari aplikasi, **meski opsional**, sediakan cara mudah meminta hapus akun di dalam aplikasi **dan** lewat halaman web | Hanya menonaktifkan akun; menyuruh orang memasang ulang aplikasi | Hapus akun uji dari dua jalur | [D1][D4] |
| PRV-7 | WAJIB | Data yang terkait akun ikut dihapus, juga di penyedia layanan. Data yang harus disimpan dijelaskan | – | Cek basis data setelah penghapusan | [D4] |
| PRV-8 | WAJIB | Bila data pribadi atau sensitif dipakai di luar dugaan wajar pengguna, tampilkan penjelasan di layar lalu minta persetujuan aktif **sebelum** mengumpulkan | Persetujuan lewat menutup layar, tombol kembali, atau pesan yang hilang sendiri | Tolak persetujuan; pastikan tidak ada kiriman | [D1] |
| PRV-9 | WAJIB | Data dikirim terenkripsi dan hanya untuk fungsi yang dijelaskan | Menjual data pribadi | Cek semua alamat tujuan | [D1] |
| PRV-10 | WAJIB | Pengembang bertanggung jawab atas SDK pihak ketiga, termasuk layanan AI | Memasang SDK tanpa memeriksa datanya | Daftar SDK dan datanya sebelum tiap rilis | [D1] |
| PRV-11 | MUTU | Data sensitif di penyimpanan internal; tidak ada data pribadi di log | – | Periksa log versi rilis | [M1] |
| PRV-12 | SARAN [D] | Halaman web milik produk yang meminta data orang lain, misal karyawan, juga memuat tautan privasi dan menyebut semua yang disimpan | "Hanya X yang disimpan" bila ada data lain | Bandingkan kalimat dengan isi server | turunan [D1] |

Analitik dari server sendiri tetap termasuk pengumpulan. Dasar hukum per negara (misal GDPR) **[AHLI]**.

## 3. Izin (IZN)

| No | Tingkat | Aturan | Cara memeriksa | Sumber |
|---|---|---|---|---|
| IZN-1 | MUTU | Izin diminta saat fiturnya dipakai, bukan saat aplikasi dibuka | Pasang baru; tidak ada dialog izin di awal | [M1][I1] |
| IZN-2 | MUTU | Penolakan tidak memblokir aplikasi. Sebut fitur mana yang tidak jalan. Setelah dua kali ditolak, dialog sistem tidak muncul lagi | Tolak dua kali | [I1] |
| IZN-3 | WAJIB | Hanya izin yang dibutuhkan fungsi inti. Kloply memakai `INTERNET`, `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, dan `VIBRATE`; tidak pernah lokasi; alasannya di `AndroidManifest.xml`. `RECEIVE_BOOT_COMPLETED` dipakai pengingat dan pengecekan hitungan karyawan (`JobScheduler`), keduanya mati sejak awal | Baca manifest **gabungan** versi rilis (`rilis.txt` di hasil "Uji di beberapa Android") | [I2] |
| IZN-4 | WAJIB | Berkas umum: pakai pemilih berkas sistem. `MANAGE_EXTERNAL_STORAGE` hanya bila pemilih sistem tidak cukup, dengan deklarasi | Izin itu tidak ada di manifest | [I2][I3] |
| IZN-5 | WAJIB | Foto sesekali: pakai pemilih foto. `READ_MEDIA_IMAGES/VIDEO` hanya untuk akses luas yang jadi fungsi inti, dengan deklarasi | Izin itu tidak ada di manifest | [I2] |
| IZN-6 | MUTU | Ambil foto lewat aplikasi kamera bawaan (`ACTION_IMAGE_CAPTURE`) tanpa izin CAMERA. Bila izin CAMERA ditulis di manifest, izinnya harus diminta | Uji foto tanpa izin | [I4] |
| IZN-7 | MUTU | Notifikasi (Android 13+): mati secara bawaan. Tunggu pengguna mengenal aplikasi, lalu minta saat ia menyalakan pengingat atau kabar hitungan karyawan. Cek `areNotificationsEnabled()` | Tolak, lalu pastikan ada pengingat di dalam aplikasi | [I5] |
| IZN-8 | WAJIB | `USE_EXACT_ALARM` hanya untuk alarm, timer, atau kalender. Pengingat biasa memakai alarm tidak tepat | Izin itu tidak ada di manifest | [I2][I6] |
| IZN-9 | WAJIB | Pesan atas nama pengguna selalu memberi kesempatan melihat isi dan penerima. Pakai lembar Bagikan | Ketuk Bagikan; tidak ada yang terkirim otomatis | [K1][M1] |

Berkas yang diterima dari luar harus dianggap tidak tepercaya dan diperiksa isinya [M1].

## 4. Tampilan dan perilaku Android (UIX)

| No | Tingkat | Aturan | Cara memeriksa | Sumber |
|---|---|---|---|---|
| UIX-1 | MUTU | Gestur dan tombol kembali sistem berjalan di setiap layar, termasuk alur bertahap, sheet, dan halaman paket. Isian tidak hilang | Kembali dari setiap layar | [M1] |
| UIX-2 | Teknis | Target API 36: kembali prediktif aktif bawaan; `onBackPressed` tidak dipanggil lagi | Uji di Android 16+ | [U1] |
| UIX-3 | Teknis | Target API 36: isi tampil sampai tepi layar dan tidak bisa menolak. Terapkan insets pada nav bawah, tombol mengambang, dan sheet | Uji gestur, tombol 3 navigasi, dan poni layar | [U1][U2] |
| UIX-4 | Teknis | Target API 36: di layar ≥600 dp, kunci orientasi diabaikan | Uji tablet, HP lipat, dan putar layar | [U1] |
| UIX-5 | MUTU | Target sentuh minimal 48 × 48 dp; gambar boleh lebih kecil asal area sentuhnya 48 | Accessibility Scanner | [M1][U3] |
| UIX-6 | MUTU | Kontras 4,5:1 untuk teks kecil; 3:1 untuk teks besar dan grafik | Alat kontras, di titik terburuk | [M1] |
| UIX-7 | MUTU | Teks dalam sp dan tetap terpakai pada ukuran huruf 200% | Setel huruf maksimum | [U4] |
| UIX-8 | MUTU | Setiap elemen nonteks punya keterangan pembaca layar | TalkBack | [M1][U3] |
| UIX-9 | MUTU | Navigasi bawah untuk 3–5 tujuan setara. Label di komponen Compose bersifat opsional | – | [U5] |
| UIX-10 | MUTU | Mode terang dan gelap didukung, termasuk isi web | Ganti tema | [M1] |
| UIX-11 | Teknis | Android 12+ sudah menampilkan layar pembuka sistem. Gabungkan layar pembuka sendiri supaya tidak dobel | Buka aplikasi dari kondisi mati | [U6] |
| UIX-12 | WAJIB bila dipakai | Tombol Masuk dengan Google mengikuti pedoman mereknya: logo G berwarna standar di latar putih | Bandingkan dengan aset resmi | [U7] |
| UIX-13 | WAJIB | Tidak meniru peringatan sistem atau aplikasi lain, dan tidak mengubah setelan HP tanpa persetujuan | Tinjau semua dialog | [K2] |
| UIX-14 | MUTU | Notifikasi relevan, memakai kanal, dan tidak mempromosikan produk lain | Tinjau daftar notifikasi | [M1] |

## 5. Listing toko (TOK)

| No | Tingkat | Aturan | Sumber |
|---|---|---|---|
| TOK-1 | WAJIB | Judul maksimal 30 karakter. Judul, ikon, dan nama pengembang tanpa emoji, peringkat, harga, promosi, atau huruf besar semua (kecuali nama merek) | [L1] |
| TOK-2 | WAJIB | Deskripsi, gambar, dan video sesuai fungsi versi yang dirilis. Fitur yang belum ada tidak disebut | [L1][K2] |
| TOK-3 | WAJIB | Bila deskripsi menyebut fitur berbayar, tulis bahwa fitur itu perlu membayar | [P1] |
| TOK-4 | WAJIB | Tanpa testimoni anonim, daftar kata kunci, atau perbandingan dengan aplikasi atau merek lain | [L1] |
| TOK-5 | WAJIB | Tidak memakai merek atau logo pihak lain secara menyesatkan atau tanpa izin; tidak mengesankan kerja sama | [K3][K4] |
| TOK-6 | WAJIB | Fungsi inti yang berbeda per negara atau perangkat dijelaskan di listing | [K2] |
| TOK-7 | WAJIB | Deskripsi singkat maksimal 80 karakter; ikon 512 × 512 PNG; gambar fitur 1024 × 500 tanpa alpha; 2–8 screenshot ponsel | [L2] |
| TOK-8 | MUTU | Hindari di gambar dan deskripsi singkat: "Gratis", "Terbaik", ajakan pasang, bingkai perangkat, dan logo pihak ketiga. Tagline maksimal 20% luas gambar | [L2] |
| TOK-9 | MUTU | Minimal 4 screenshot, sisi 1080 px ke atas, 9:16 atau 16:9, supaya layak dipromosikan. Screenshot berteks dibuat per bahasa | [L2][L3] |
| TOK-10 | WAJIB | Rating dan ulasan tanpa imbalan dan tanpa paksaan | [L4] |

**Klaim uang:** tidak ditemukan aturan khusus untuk aplikasi stok. Yang berlaku adalah larangan klaim menyesatkan [K2]. Karena itu [D]: sebut angka sebagai selisih atau perkiraan, jangan menjanjikan penghematan, dan simpan rumusnya di tempat yang mudah dibuka.

**Menyebut kecocokan dengan merek lain:** tidak ditemukan contoh yang mengizinkan maupun melarang pernyataan faktual. Risikonya belum nol. Paling aman menyebut format berkas (CSV, XLSX).

## 6. Konten dan AI (KON)

| No | Tingkat | Aturan | Sumber |
|---|---|---|---|
| KON-1 | WAJIB | Pengembang punya hak atas semua gambar, huruf, ikon, dan teks, serta bisa menunjukkan buktinya | [K3] |
| KON-2 | WAJIB bila berlaku | Aplikasi yang **menghasilkan** konten dengan AI harus punya tombol lapor di dalam aplikasi dan mencegah konten terlarang | [K5] |
| KON-3 | Info | Kebijakan itu mengatur konten yang dibuat AI dari perintah pengguna. Ilustrasi yang dibuat dengan AI sebelum rilis tidak tercantum di cakupannya, tetapi KON-1, TOK-2, dan TOK-5 tetap berlaku | [K5][K6] |
| KON-4 | SARAN [D] | Gambar AI tidak meniru gaya, merek, atau orang nyata, dan tidak menampilkan layar atau hasil yang tidak ada di aplikasi. Simpan prompt, alat, tanggal, dan syarat lisensinya | turunan [K3] |
| KON-5 | WAJIB | Aplikasi stabil, tidak macet, dan punya fungsi nyata. Tidak ada tombol mati atau layar kosong | [K7] |
| KON-6 | WAJIB | Tidak ada fitur tersembunyi, dan tidak ada kode dari luar yang mengubah fungsi setelah ditinjau | [K2] |

## 7. Teknis (TEK)

| No | Tingkat | Aturan | Sumber |
|---|---|---|---|
| TEK-1 | WAJIB | Aplikasi baru dan pembaruan menarget Android 16 (API 36), sejak 31 Agu 2026 | [T2] |
| TEK-2 | WAJIB | Format Android App Bundle | [M1] |
| TEK-3 | WAJIB | Kode native mendukung 64-bit dan halaman memori 16 KB. Pembaruan tanpa dukungan 16 KB ditolak mulai 1 Feb 2027 | [T3][T4] |
| TEK-4 | WAJIB | Pustaka Play Billing minimal versi 8. Versi 8 diterima sampai 31 Agu 2027 | [B3] |
| TEK-5 | WAJIB | Macet (crash) yang terasa pengguna di bawah 1,09% dan ANR di bawah 0,47%, serta di bawah 8% per model HP. Melewatinya menurunkan visibilitas | [T3] |
| TEK-6 | WAJIB mulai 15 Feb 2027 | Bila dilanggar, visibilitas dan hak merilis bisa terpengaruh. Memori di bawah ambang per kelas RAM. DEX di atas 10 MB: minimal 25% optimasi, penyusutan, dan penyamaran | [T5] |
| TEK-7 | WAJIB mulai Apr 2027 | Aplikasi dengan fitur masuk, wajib atau opsional, memulihkan status masuk di HP baru (Restore Credentials). Masuk dengan Google saja tidak cukup | [T3] |

## 8. Akun, rilis, dan penegakan (AKN)

| No | Tingkat | Aturan | Sumber |
|---|---|---|---|
| AKN-1 | **Tidak berlaku untuk Kloply** selama memakai akun organisasi (§12). WAJIB untuk akun pribadi | Akun pribadi yang dibuat setelah 13 Nov 2023: uji tertutup dengan minimal **12 penguji** yang ikut terus-menerus **14 hari**, lalu ajukan akses produksi | [A1] |
| AKN-2 | WAJIB, **berlaku untuk Kloply** | Akun organisasi butuh nomor D-U-N-S; pengurusannya bisa sampai 30 hari. Google menyarankan akun organisasi untuk kegiatan usaha. Yang tampil ke umum: nama badan hukum, nomor D-U-N-S, alamat badan hukum, email, dan telepon pengembang. Yang diverifikasi: identitas, situs, lalu email dan telepon dengan kode sekali pakai. Email atau telepon yang tidak bisa dihubungi bisa membuat aplikasi dihapus | [A2][A3][A13] |
| AKN-3 | Info; tidak berlaku untuk akun organisasi, yang alamatnya selalu tampil (AKN-2) | Akun pribadi yang menghasilkan uang menampilkan **alamat lengkap** di Google Play | [A2] |
| AKN-4 | WAJIB, **berlaku untuk Kloply** | Pernyataan status pedagang (trader): akun baru langsung saat dibuat, akun lama paling lambat 1 Feb 2027, di mana pun aplikasinya diedarkan. Nomor D-U-N-S dan niat mendapat bayaran termasuk ciri pedagang menurut halaman itu. Kalau tidak beredar di EEA dan Inggris, boleh menyatakan bukan pedagang. Jangan salah mengaku bukan pedagang **[AHLI]** | [A4] |
| AKN-5 | WAJIB | Nama paket didaftarkan untuk verifikasi pengembang Android | [A5][T1] |
| AKN-6 | WAJIB | Sebelum rilis: kebijakan privasi, iklan, akses aplikasi, target usia, rating konten, Data safety, dan **deklarasi fitur keuangan** (juga bila tidak punya) | [A6][A7][A8] |
| AKN-7 | WAJIB | Peninjau bisa membuka semua fitur, termasuk yang berbayar. Akun demo berlaku terus, tanpa kode sekali pakai, dengan petunjuk berbahasa Inggris | [A9] |
| AKN-8 | WAJIB | Target usia hanya kelompok yang memang dituju. Memilih kelompok anak memicu kebijakan Families | [A10] |
| AKN-9 | WAJIB | Menjual ke konsumen Jepang: nama, telepon, dan alamat usaha ditampilkan **[AHLI]** | [A11] |
| AKN-10 | WAJIB | Aplikasi ditolak: perbaiki semua masalah dulu, baru kirim ulang. Penangguhan dihitung sebagai pelanggaran akun; pelanggaran berulang bisa menutup akun terkait. Ada jalur banding | [A12] |

## 9. Tenggat

| Tanggal | Perubahan |
|---|---|
| 31 Des 2026 | Billing choice di Korea Selatan, Turki, Afrika Selatan |
| 27 Jan 2027 | Syarat potongan berdasar kelayakan; aturan izin kontak dan lokasi baru |
| 1 Feb 2027 | Pernyataan status pedagang; pembaruan wajib mendukung 16 KB |
| 15 Feb 2027 | Ambang memori dan optimasi DEX |
| 1 Mar 2027 | Info pedagang tampil di Google Play |
| Apr 2027 | Pemulihan status masuk tanpa ketukan |
| 25 Agu 2027 | Deklarasi izin jaringan lokal dan kelola kontak |
| 31 Agu 2027 | Play Billing versi 8 tidak lagi diterima |

## 10. Daftar periksa

**Sebelum merancang**
- [ ] Layar beli memenuhi BYR-3 sampai BYR-7; pengaturan memuat kelola langganan (BYR-9).
- [ ] Ada layar kebijakan privasi dan hapus akun (PRV-1, PRV-6).
- [ ] Tiap izin punya momen, alasan, dan jalan bila ditolak (IZN-1, IZN-2, IZN-7).
- [ ] Kembali, insets, 48 dp, dan huruf 200% sudah dirancang (UIX-1, 3, 5, 7).
- [ ] Setiap janji di layar bisa ditepati saat luring dan saat izin ditolak.

**Sebelum menulis kode**
- [ ] Tabel data: apa, keluar dari HP atau tidak, tujuan, lama simpan, cara hapus.
- [ ] Daftar SDK, izinnya, dan datanya.
- [ ] Target API 36, App Bundle, 16 KB, Play Billing 8 atau 9, dan R8.
- [ ] Harga dibaca dari Google Play.

**Sebelum rilis**
- [ ] Buka ulang halaman tenggat [T1] dan aturan WAJIB yang terkait perubahan.
- [ ] Manifest gabungan tidak memuat izin di luar rencana.
- [ ] Data safety cocok dengan lalu lintas jaringan dan kebijakan privasi.
- [ ] Hapus akun berjalan dari aplikasi dan web.
- [ ] Listing tiap bahasa lolos TOK-1 sampai TOK-6.
- [ ] Semua deklarasi AKN-6 dan akses peninjau AKN-7 terisi.
- [ ] Uji tertutup selesai bila AKN-1 berlaku (tidak untuk akun organisasi, §12).

**Tidak berlaku, dengan alasan fiturnya tidak ada:** iklan, lokasi, kontak, SMS dan log panggilan, VPN, kesehatan, pinjaman, mata uang kripto, perjudian, dan konten buatan pengguna untuk umum. Families tidak berlaku selama target usia hanya dewasa. Periksa ulang bila salah satunya ditambahkan.

### Cara memeriksa aturan §5 sampai §8

| Aturan | Cara memeriksa |
|---|---|
| TOK-1, TOK-7, TOK-9 | Hitung karakter tiap bahasa; periksa ukuran dan jenis berkas gambar |
| TOK-2, TOK-3, TOK-6 | Cocokkan setiap kalimat dan gambar dengan versi rilis; tandai fitur berbayar dan fitur per negara |
| TOK-4, TOK-5, TOK-8 | Cari nama merek lain, perbandingan, testimoni, kata promosi, dan ajakan pasang di teks dan gambar |
| TOK-10 | Tinjau semua ajakan memberi ulasan; tidak ada hadiah atau syarat |
| KON-1, KON-4 | Setiap aset punya catatan asal dan lisensi |
| KON-2 | Bila ada fitur AI, coba tombol lapor dari dalam aplikasi |
| KON-5, KON-6 | Ketuk semua tombol di versi rilis; pastikan tidak ada kode yang diunduh dari luar |
| TEK-1, TEK-2, TEK-4 | Baca konfigurasi build dan berkas AAB |
| TEK-3 | App bundle explorer dan emulator 16 KB |
| TEK-5, TEK-6 | Android vitals dan App bundle explorer di Play Console |
| TEK-7 | Pindahkan data ke HP kedua; status masuk harus pulih |
| AKN-1 sampai AKN-9 | Cek jenis akun di Manage account, Account details; tinjau halaman akun, App content, dan pengujian di Play Console |
| AKN-10 | Baca email keputusan; daftar semua masalah sebelum mengirim ulang |

## 11. Sumber

Awalan `GP` = https://support.google.com/googleplay/android-developer/answer/ · `AD` = https://developer.android.com/ · semua dibuka 23 Des 2026 dalam bahasa Inggris.

| Kode | Halaman |
|---|---|
| P1 | Payments: GP 9858738 |
| P2 | Memahami kebijakan Payments: GP 10281818 |
| P3 | Subscriptions: GP 9900533 |
| P4 | Billing choice: GP 17161464 |
| P5 | User choice billing per wilayah: GP 13821247 |
| P6 | Pembayaran alternatif AS: GP 16497028 |
| P7 | Tautan luar AS: GP 16470497 |
| P8 | Uji coba user choice billing: GP 12570971 |
| P9 | Biaya layanan dan jadwal wilayah: GP 16954621 |
| B1 | AD google/play/billing/integrate |
| B2 | AD google/play/billing/subscriptions |
| B3 | AD google/play/billing/deprecation-faq |
| D1 | User Data: GP 10144311 |
| D2, A6 | Persiapan tinjauan: GP 9859455 |
| D3 | Data safety: GP 10787469 |
| D4 | Penghapusan akun: GP 13327111 |
| M1 | AD docs/quality-guidelines/core-app-quality |
| I1 | AD training/permissions/requesting |
| I2 | Permissions and APIs: GP 16558241 |
| I3 | AD training/data-storage/shared/documents-files |
| I4 | AD training/permissions/evaluating |
| I5 | AD develop/ui/views/notifications/notification-permission |
| I6 | AD develop/background-work/services/alarms |
| U1 | AD about/versions/16/behavior-changes-16 |
| U2 | AD develop/ui/views/layout/edge-to-edge |
| U3 | AD guide/topics/ui/accessibility/apps |
| U4 | AD about/versions/14/features |
| U5 | AD develop/ui/compose/components/navigation-bar |
| U6 | AD develop/ui/views/launch/splash-screen |
| U7 | https://developers.google.com/identity/branding-guidelines |
| K1 | Spam: GP 9899034 |
| K2 | Deceptive Behavior: GP 9888077 |
| K3 | Intellectual Property: GP 9888072 |
| K4 | Impersonation: GP 9888374 |
| K5 | AI-Generated Content: GP 13985936 |
| K6 | Memahami kebijakan AI: GP 14094294 |
| K7 | Functionality: GP 9898783 |
| L1 | Metadata: GP 9898842 |
| L2 | Aset pratinjau: GP 9866151 |
| L3 | Praktik terbaik listing: GP 13393723 |
| L4 | Rating dan ulasan: GP 9898684 |
| T1 | Tenggat: https://support.google.com/googleplay/android-developer/table/12921780 |
| T2 | Target API: GP 11926878 |
| T3 | Syarat mutu teknis: GP 17492799 |
| T4 | AD guide/practices/page-sizes |
| T5 | Memori dan DEX: GP 18852573 |
| A1 | Uji tertutup: GP 14151465 |
| A2 | Data akun pengembang: GP 13628312 |
| A3 | Jenis akun: GP 13634885 |
| A4 | Status pedagang: GP 17594752 |
| A5 | Syarat Play Console: GP 10788890 |
| A7 | Rating konten: GP 9898843 |
| A8 | Fitur keuangan: GP 13849271 |
| A9 | Akses peninjau: GP 15748846 |
| A10 | Target usia: GP 9867159 |
| A11 | Syarat per negara: GP 6223646 |
| A12 | Penegakan: GP 9899234 |
| A13 | Verifikasi identitas pengembang: GP 10841920 (dibuka 26 Des 2026) |

D1, D4, A1, A2, A3, A4, dan A5 dibuka ulang 26 Des 2026.

## 12. Akun organisasi, dan akibatnya

Pemilik memakai akun Google Play **organisasi** milik PT Vitalog Digital Nusantara, dengan nama pengembang "Vitalog Digital Nusantara" (catatan pemilik, 26 Des 2026).

- **Uji 12 penguji selama 14 hari tidak berlaku.** Judul halamannya "App testing requirements for new personal developer accounts" dan isinya hanya menyebut akun pribadi yang dibuat setelah 13 November 2023 [A1]. Halaman itu tidak menulis kalimat khusus tentang akun organisasi, jadi pastikan di Play Console: tombol Production bisa dibuka tanpa permintaan akses produksi. Uji tertutup tetap berguna, tetapi lamanya bebas.
- **Yang tampil di Google Play** lebih banyak daripada akun pribadi: nama badan hukum, nomor D-U-N-S, alamat, email, dan telepon [A2]. Email dan teleponnya sebaiknya milik perusahaan, bukan pribadi; Google meminta alamat yang terkait dengan organisasinya.
- **Email dan situs bantuan bisa dibuat khusus untuk Kloply** di Store settings, tanpa mengubah profil pengembang [A2].
- **Kalau akunnya ternyata pribadi,** AKN-1 dan AKN-3 berlaku lagi.

## 13. Halaman privasi, syarat, dan hapus akun

Halamannya `web/hitung/privacy.html`, `terms.html`, dan `delete-account.html`. Isinya dicocokkan dengan SQL di server dan kode aplikasi, termasuk cabang `lanjut`, 26 Des 2026. Belum dibaca orang hukum, jadi tabel di bawah hanya menunjukkan letak kalimatnya, bukan pernyataan bahwa hukumnya sudah terpenuhi.

**Yang diminta Google (dibuka 26 Des 2026):**

| Syarat | Ditulis di |
|---|---|
| Diberi label kebijakan privasi, menyebut nama aplikasi atau pengembang, kontak, jenis data, penerima, keamanan, lama simpan, dan cara hapus [D1] | `privacy` |
| Alamatnya aktif, terbuka tanpa masuk, tidak dibatasi wilayah, bukan PDF, tidak bisa diedit umum [D1] | Cloudflare Pages |
| Halaman hapus akun menyebut nama aplikasi atau pengembang seperti di toko, jalurnya mudah terlihat, dan orang bisa meminta langsung dari sana [D4] | `delete-account` |
| Data yang disimpan lebih lama disebutkan [D4] | `privacy` "Lama simpan", dan langkah pertama `delete-account` |
| Langkah tambahan dijelaskan, misalnya langganan yang harus dihentikan dulu [D4] | `delete-account` dan `terms` |
| Tautan syarat untuk pedagang [A4] | `terms` |

**Lama simpan di penyedia, dibuka 26 Des 2026:**

| Penyedia | Yang disimpan | Lama | Sumber |
|---|---|---|---|
| Supabase, log API dan masuk | IP, tipe HP (user agent), dan perkiraan kota dari IP | paket gratis 1 hari, Pro 7 hari, Team 28 hari | https://supabase.com/pricing, https://supabase.com/docs/guides/telemetry/logs, https://supabase.com/docs/guides/observability/log-field-reference |
| Supabase, cadangan database | seluruh isi | paket gratis tidak ada, Pro 7 hari, Team 14 hari | https://supabase.com/docs/guides/platform/backups |
| Supabase, sesi masuk (`auth.sessions`) | IP dan user agent | sampai keluar atau akunnya dihapus; ikut terhapus bersama akun (dicek di database) | https://supabase.com/docs/guides/auth/audit-logs |
| Supabase, email lama setelah ganti email (`raw_user_meta_data`) | alamat lama. Kode Supabase memperbarui `email` dan identitasnya, tetapi tidak menyentuh kolom itu; belum dicoba dengan akun sungguhan | sampai akunnya dihapus | https://github.com/supabase/auth/blob/master/internal/api/verify.go, https://github.com/supabase/auth/blob/master/internal/models/user.go |
| Resend | email yang terkirim, juga ke alamat lama saat ganti email | 30 hari di semua paket selain Enterprise | https://resend.com/pricing |
| ImprovMX | surat ke `support@kloply.cloud`, diteruskan ke Gmail pemilik | isi surat dihapus setelah diteruskan, catatan pengiriman 7 hari; perjanjian datanya perlu ditandatangani pemilik | https://improvmx.com/transparency/what-do-we-log/ dan https://improvmx.com/transparency/gdpr-compliance/ (dibuka 26 Des 2026) |
| Cloudflare Pages | log pembukaan halaman, termasuk IP | **tidak ditemukan angka resmi yang masih berlaku.** Tulisan blog tahun 2013 menyebut kurang dari 4 jam | https://www.cloudflare.com/privacypolicy/, https://www.cloudflare.com/cloudflare-customer-dpa/, https://blog.cloudflare.com/what-cloudflare-logs/ |

Karena itu halamannya menulis "paling lama 7 hari" untuk Supabase dan "waktu terbatas" untuk Cloudflare. **Kalau pindah ke paket Team, angka 7 hari harus diganti.** Tabel `auth.audit_log_entries` kosong; biarkan "Write audit logs to the database" mati, supaya email tidak tertinggal setelah akun dihapus.

**Janji di halaman yang harus dijaga saat fiturnya dibuat:**
- Langganan: halamannya mengikuti `server/usaha/003_batas_dan_langganan.sql` (terpasang 26 Des 2026) dan `server/langganan/` (belum dipasang) (tanda pembelian hanya disimpan sebagai hash, awal masa coba disimpan per akun, nomor usaha dan hash nomor akun dititipkan ke Google Play). Cocokkan lagi sebelum langganan dibuka. Semuanya harus ikut terhapus oleh `akun_hapus`, dan aplikasinya punya tautan kelola langganan (BYR-9).
- Cabang: hak baca tetap seperti `server/usaha/001_usaha.sql`. Catatan tim dan riwayat perubahan memakai jenis `setelan` tanpa cabang, jadi terbaca kepala cabang; halamannya menulis begitu. Kalau itu tidak diinginkan, ubah SQL-nya sebelum fitur cabang dibuka. Kalimat `masuk_data` di aplikasi ("Pengguna lain tidak bisa melihatnya") juga perlu diubah saat itu.
- Pembatas permintaan per akun menyimpan jumlah permintaan selama sekitar 2 hari (`inti.bersihkan`). Sudah ditulis di "Catatan teknis".
- Kabar hitungan karyawan: mati sejak awal, hanya mengecek selama linknya masih menerima hitungan (24 jam), dan notifikasinya tanpa nama dan angka (`KabarLink.kt`).
- Ganti email: "Secure email change" di Supabase harus tetap menyala, karena halamannya menulis bahwa kodenya dikirim ke email baru dan email lama.
- Email bantuan dijawab paling lambat 3 × 24 jam.

**Hukum Indonesia, perlu dicek ahli [AHLI].** Dibaca dari naskah UU dan ringkasan pihak lain, bukan nasihat hukum:
- UU 27/2022: permintaan akses dan pembetulan 3 × 24 jam, pemberitahuan kebocoran 3 × 24 jam (Pasal 46), dan syarat pengiriman ke luar negeri (Pasal 56). https://id.wikisource.org/wiki/Undang-Undang_Republik_Indonesia_Nomor_27_Tahun_2022
- PP 33/2026 berlaku 16 Januari 2027: catatan pemrosesan, perjanjian dengan pemroses, dan urutan syarat pengiriman ke luar negeri (Pasal 165). Naskah lengkapnya belum bisa dibuka; yang dibaca ringkasan https://siplawfirm.id/resources/pp-33-2026-pelindungan-data-pribadi dan client alert RSM Indonesia 18 September 2026.
- Pendaftaran PSE lingkup privat (Permenkominfo 5/2020): layanan yang memproses data pribadi untuk transaksi elektronik atau menjual konten digital termasuk kategorinya. https://www.hukumonline.com/berita/a/tak-semua-pse-wajib-daftar--simak-kategorinya-lt63088cd2de81c/
- Alamat dan telepon tidak ditulis di halaman. Google Play tidak memintanya di halaman ini, dan keduanya sudah tampil di profil pengembang. Kewajiban menurut aturan perdagangan elektronik Indonesia belum dipastikan.
