# PROGRES.md: status kerja proyek Kloply

**Setiap agen yang membuka G:\Klop wajib membaca file ini setelah `AGENTS.md`, dan memperbaruinya sebelum selesai bekerja** (lihat `AGENTS.md`, bagian awal). Tujuannya agar agen berikutnya langsung tahu posisi pekerjaan tanpa membaca riwayat percakapan.

Cara memperbarui:
- Tambah entri baru di "Log" (paling atas = terbaru). Isinya: tanggal, apa yang dikerjakan, file yang diubah, dan status commit.
- Perbarui "Posisi sekarang" dan "Langkah berikutnya".
- Jangan menulis isi dokumen bisnis di sini (repo publik, `AGENTS.md` §1.10). Cukup sebut nama filenya.

---

## Posisi sekarang (per 25 Des 2026)

- **Nama:** **Kloply** (pemilik, 23 Des 2026), satu aplikasi universal. ID paket `app.kloply`. Folder dan repo masih memakai nama lama.
- **Tahap proyek:** kode aplikasi dimulai 23 Des 2026 (`aplikasi/`). Konsep, mekanisme v0.2, dan prototipe layar selesai. Backend memakai Supabase (instruksi pemilik, 23 Des 2026); skema bersama sudah ditulis dan diuji (`server/usaha/`) dan sudah terpasang.
- **Prototipe layar:** `prototipe/index.html`, satu file HTML/CSS/JS mandiri, bingkai ponsel 390×844. Lebar bisa diganti 320–430 lewat panel peninjau.
  - Buka langsung di browser. Font Inter dimuat dari Google Fonts, jadi perlu internet; tanpa internet font jatuh ke system-ui.
  - Layar: perkenalan, masuk, Setup 1–6, Aha, Beranda, kosong, rincian bahan, Hitung, Hitung aktif, kirim hitung, karyawan, setuju, Catat, cocokkan, Menu, rincian menu, Rapor Menu, Paket, Pengaturan, dan sheet (rumus, simulasi, belanja, paywall).
  - Panel peninjau: mode gelap, tingkat kaca (Penuh/Hemat), kurangi gerak, lebar ponsel, paket contoh.
- **Status git:** pemilik mengizinkan commit dan push ke `main` pada 23 Des 2026, dan pengerjaan kode dirakit di GitHub Actions (tanpa alat Android di komputer pemilik).

- **Aplikasi Android:** tema, perkenalan, persiapan pengguna baru (Setup), Beranda (kepala Madu), menu bar, alur Hitung stok sampai kirim, Catat (belanja, terbuang, dipakai sendiri), Penjualan (porsi per menu per tanggal), Menu (resep, harga bahan, modal per porsi), Lainnya (data usaha, tampilan, ekspor Excel, lisensi), dan Masuk (kode email, cadangan otomatis, keluar, hapus akun) sudah mengikuti prototipe dan lolos tes di GitHub Actions. Link hitung untuk karyawan sudah menyala di aplikasi lewat `go.kloply.cloud` (25 Des 2026), dan sudah lancar dicoba pemilik lewat WhatsApp. Penjualan bisa dimasukkan dari file kasir, foto laporan, atau catatan WhatsApp (25 Des 2026). Tab Lainnya hanya berisi yang benar-benar berjalan; cabang dan langganan menyusul bersama fiturnya. Database dan kunci server sudah siap (24 Des 2026), jadi akun dan cadangan tampil di APK rakitan `ef904e5` dan sesudahnya. Laporan di Beranda dihitung dari data pengguna setelah dua kali hitung stok; setiap bahannya bisa dibuka rinciannya (cara menghitung, kemungkinan sebab, catatan yang dipakai). Sebelum stok pertama dihitung, Beranda menampilkan jadwal hitungan pertama dan apa saja yang masih kurang; laporan contohnya dibuka lewat "Lihat contoh laporan". Semua datanya tersimpan di HP. Suara, getaran, mode gelap, dan format Rupiah saat mengetik sudah ada. Pemilik sudah mencoba APK pertama di HP (24 Des 2026); catatannya sudah dikerjakan dan APK perbaikannya menunggu dicoba. Semua fitur inti yang direncanakan sudah ada dan lolos uji di emulator Android 9, 13, dan 16 (25 Des 2026). APK untuk dicoba diambil dari jenis rakitan `uji`, bukan debug.

## Aturan UI/UX yang berlaku (ringkas; rinciannya di dokumen)

1. **Baca `desain/00_aturan_tertinggi_uiux.md` paling awal** untuk pekerjaan UI/UX.
2. **Aturan UI tertinggi:** Apple HIG. Aturan UX tertinggi kedua: Laws of UX, NN/g, principles.design.
3. **Alur HIG:** cek tabel "Catatan HIG per topik" di `desain/00_desain_sistem.md`. Bila topiknya belum ada, buka situs HIG, catat barisnya di tabel, lalu terapkan.
4. **Aturan tampilan dari pemilik** (`00_aturan_tertinggi_uiux.md` §3):
   - kartu berefek kaca dan semua sudut halus;
   - tidak ada garis tepi berwarna;
   - jarak rapat;
   - teks rata kiri dan mengisi ruang;
   - judul dan subjudul jelas bedanya;
   - grafik dasbor berupa tren dengan batang ramping;
   - header penting menempel saat digulir;
   - chips digulir mendatar;
   - bingkai alur bertahap tetap, tombol utama menempel di bawah;
   - ilustrasi profesional;
   - font Inter.
5. **Bahasa:** santai, ramah, dan menyapa langsung (`bahasa/00_panduan_gaya.md`).
6. **Cek visual sebelum menyerahkan:**
   - tangkapan layar di lebar 320/360/390/412/430, mode terang dan gelap;
   - audit kontras AA dan audit luberan.

## Menunggu keputusan pemilik

- **Supaya bisa rilis, perlu dari pemilik:**
  - nama pengembang, email kontak untuk umum, dan tanggal berlaku, diisi di `web/identitas.properties`. Setelah itu kebijakan privasi, syarat, dan halaman hapus akun terbit sendiri. Isinya draf [D]; sebaiknya dibaca orang hukum;
  - akun pengembang Google Play dan kunci unggah (rahasia GitHub `KLOPLY_RILIS_KUNCI` dan `KLOPLY_RILIS_SANDI`);
  - pengaturan Google Cloud untuk tombol Google, yang juga dipakai peninjau Play untuk masuk tanpa kode (AKN-7);
  - nomor WhatsApp bantuan, diisi sebagai variabel GitHub `KLOPLY_BANTUAN_WA`. Nomor itu terlihat oleh semua pengguna.
- **Listing Play Store ([D], perlu disetujui pemilik):** naskah v0.2 di `bahasa/04_listing_play_store.md`, gambarnya di `desain/toko/hasil/`, dan isian formulirnya di `kebijakan/isian_play_console.md`. Rilis pertama hanya berbahasa Indonesia, dan paket berbayar tidak disebut selama layar belinya belum ada.
- **AI untuk impor:** memakai OpenAI (pemilik, 25 Des 2026). Usulan [D]: aturan biasa dulu, AI hanya saat ragu, dan AI tidak pernah menulis angka. Belum dibangun; butuh contoh nyata lebih dulu (rinciannya di dokumen lokal).
- Fitur 25 Des 2026 ([D], perlu disetujui pemilik): (1) foto dengan keyakinan rata-rata di bawah 75 ditolak, dan angka di bawah 85 ditandai; (2) dua nama menu yang kemiripannya di bawah batas dianggap menu berbeda; (3) belanja yang menyusul dicatat ditulis tengah hari; (4) bahan terbuang disebut melonjak bila dua kali rata-ratanya dan bedanya minimal sebesar batas rupiah; (5) hasil timbang yang lebih dari dua kali atau kurang dari setengah nilai tengahnya diminta dicek; (6) foto di Catatan tim hanya ada di HP, tidak ikut cadangan; (7) sakelar Getaran tampil di semua Android yang punya motor getar, menggantikan butir (5) di Lainnya.
- **Link hitung untuk negara lain:** alamatnya `go.kloply.cloud` (pilihan pemilik, 25 Des 2026; `hitung.kloply.cloud` dibatalkan sebelum terpasang karena Kloply ditargetkan global), aktif di Cloudflare Pages dengan akun pemilik. Sebelum dibuka di negara lain, halaman karyawan masih perlu: terjemahan, tanda desimal dan nama zona waktu menurut negara, dan tombol "minta link baru" yang tidak hanya WhatsApp.
- Link hitung ([D], perlu disetujui pemilik): (1) satu link pada satu waktu; (2) link diisi paling banyak lima orang; (3) hitungan yang terlambat diterima sampai 24 jam, dan ditahan di server paling lama 7 hari; (4) karyawan tidak melihat angka lalu, hanya diminta mengecek lagi kalau isiannya lebih dari tiga kalinya; (5) pemilik belum bisa membetulkan satu angka sebelum menyetujui, hanya sesudahnya lewat Riwayat; (6) tidak ada pemberitahuan saat aplikasi tertutup; (7) setelah disetujui, hanya angka yang dipilih yang disimpan, sedangkan prototipe menulis keduanya tersimpan; (8) dua orang yang masing-masing menghitung sebagian dari satu bahan belum bisa dijumlahkan otomatis; (9) nama panggilan tidak ikut cadangan akun.
- Dari simulasi cabang dan tim: bahan yang dicatat kepala cabang langsung mengubah stok, atau menunggu cabang asal?
- Kepala Beranda: setujui daftar sapaannya (butir 76). Isi lonceng baru satu contoh.
- **Database `server/usaha/`:** terpasang di Supabase 23 Des 2026 (proyek baru "Kloply", Singapura, gratis). Cara masuk: Google dan email (pemilik, 23 Des 2026). Berikutnya: selesaikan uji email masuk (`server/email/README.md` §3; SMTP dan email pendaftaran sudah jalan, 23 Des 2026) (`server/email/README.md`), atur Google (`server/usaha/README.md`), pasang relay (`server/relay/`), lalu sambungkan aplikasi Android.
- Dapur pusat: disarankan setelah versi pertama.
- Riset satuan dan variabel antarnegara **selesai** (23 Des 2026), di `riset/satuan_dan_variabel_negara.md` (lokal). Menunggu 8 keputusan: satuan dasar, volume ke berat, satuan sendiri, negara di awal persiapan, pajak, ambang uang, alergen, dan pembukaan negara bertahap. Yang harus diperbaiki sebelum dibuka di negara lain: pembacaan angka bertitik desimal, uang berdesimal, dan `Format.kt`.
- Kloply: `kloply.com` dimiliki pihak lain (terdaftar 28 Nov 2026); cek merek di DJKI dan WIPO sebelum rilis. Bahasa awal dan mata uang belum diputuskan.
- Akun pengembang Google Play: pribadi atau organisasi.
- Corong: definisi aktivasi, tempat data, izin bawaan mati.
- Logo: cek kemiripan dengan merek lain sebelum dipakai di Play Store.
- Koreksi isi layar berdasarkan riset 23 Des 2026 (kartu pilih kolom, instruksi ekspor, cara bayar, jalur tanpa kasir, angka contoh): lihat usulan [D] di tiga file `riset/fakta_*.md`.
- Kata status baru: Aman / Selisih sedang / Selisih besar (menggantikan Perhatikan / Cek); bila disetujui, perbarui `00_konsep.md` §6.
- Navbar ikon saja berbeda dengan saran HIG Tab bars (label tiap tab). Mengikuti pemilik; dievaluasi saat uji lapangan.
- Nama tab kelima "Lainnya" ([D]).
- Pilihan font **Inter** sebagai sans serif modern ([D]).
- HIG diterapkan pada aplikasi Android: gestur kembali, bilah sistem, dan pemilih berkas tetap mengikuti Android ([D]).

- Angka untuk "jauh di atas normal" (status merah): sementara 2 kali normal ([D], `kaliJauh` di `aplikasi/mesin`).
- ID paket `app.kloply`: tidak bisa diganti setelah unggahan pertama ke Play Console.
- Android minimal 8.0 / minSdk 26 ([D]).
- Catat dan resep: 8 pilihan tampil dulu, sisanya lewat kolom cari; yang terakhir dipakai di depan; daftar menampilkan 20 catatan lalu "Lihat lagi"; total di bawah Rp500 ditanya ulang ([D]).
- Menu: menu contoh terisi di awal dan bisa dihapus sekaligus; yang sudah diubah dianggap milik pengguna. Harga bahan mengikuti yang lebih baru antara belanja di Catat dan harga di resep. Langkah + dan − 1, atau 5 bila takarannya di atas 20 gram/ml ([D]).
- Laporan ([D], perlu disetujui pemilik): (1) hitungan dari jam 15.00 dianggap setelah tutup toko, sebelumnya dianggap sebelum buka, dan bisa diganti sebelum dikirim; (2) resep yang dibetulkan ikut mengubah laporan lama; (3) total penjualan yang melewati tanggal hitung dibagi rata per hari dan ditandai perkiraan; (4) hitungan berikutnya seminggu setelah yang terakhir; (5) laporan sebelumnya hanya dibandingkan bila lama harinya beda paling banyak satu hari.
- Periode laporan dan daftar hitung ([D], perlu disetujui pemilik): (1) beberapa laporan digabung dari stok awal pertama ke stok akhir terakhir, dan batas rupiahnya dikalikan banyaknya laporan; (2) kata "laporan" menggantikan "minggu"; (3) grafik menampilkan paling banyak 12 laporan; (4) bahan yang dikeluarkan dari daftar hitung tetap ada di resep, dan bisa dipilih lagi; (5) bahan yang belum ada di resep dihitung stoknya, tetapi selisihnya ditulis "belum bisa dibandingkan"; (6) petunjuk "Tahan tombolnya supaya lebih cepat" muncul setelah lima ketukan.
- Kartu WA ([D], perlu disetujui pemilik): (1) Versi Pemilik yang terbuka lebih dulu, seperti di prototipe; (2) lembarnya tetap terbuka setelah dikirim, supaya versi satunya bisa langsung menyusul; (3) kartu menulis "Angka sementara" bila catatan penjualan atau resepnya belum lengkap; (4) laporan contoh tidak bisa dikirim; (5) gambarnya selalu terang, 1080 piksel lebar, perbandingan 4:5.
- Rincian bahan ([D], perlu disetujui pemilik): (1) urutan sebab: yang ada petunjuknya di data lebih dulu, paling banyak tiga; (2) "Mungkin" berarti ada petunjuk di data, selain itu "Cek dulu"; (3) belanja dianggap mungkin dobel bila jumlah dan totalnya sama dalam 24 jam; (4) lonjakan berarti 2 kali biasanya; takaran dicurigai bila dua laporan sebelumnya juga lebih; (5) sebab tidak dicari bila selisihnya masih dalam batas biasanya.
- Rapor Menu ([D], perlu disetujui pemilik): (1) 14 hari dihitung dari hari yang ada catatan penjualannya, bukan hari kalender; (2) minimal 3 menu yang terjual; (3) menu yang tidak pernah ditulis jumlahnya di rentang itu tidak ikut dibandingkan dan disebut namanya, yang ditulis 0 tetap ikut; (4) "nyaris" berarti kurang dari 25% di bawah batas laku atau 5% di bawah batas untung; (5) satu baris "Yang biasa dicoba" ditambahkan di lembar simulasi, isinya dari `ilmu/02_menu_engineering.md` §3; (6) paling banyak 10 gelembung, sisanya "+N lagi".
- Persiapan pengguna baru ([D], perlu disetujui pemilik): (1) nama usaha dan jam hitung wajib diisi menurut butir 62, sedangkan `desain/04_perilaku_pengguna.md` §4 no. 6 dan §5 menyarankan boleh dilewati; aplikasi mengikuti butir 62; (2) harga contoh tidak dipasang, supaya angka contoh tidak terbaca sebagai hasil usaha pengguna; (3) menu contoh warung, kafe, dan bakeri tanpa takaran, karena belum ada sumbernya; (4) "Lihat contoh laporan" menggantikan laporan contoh yang dulu langsung tampil di Beranda; (5) roda jam mulai dari 22.00 dengan menit per 5; (6) hitungan berikutnya memakai jam yang dipilih, dan jam sebelum 15.00 jatuh sehari sesudah penjualan terakhirnya; (7) menu contoh yang sudah ada penjualannya tidak ikut terhapus saat contohnya dihapus.
- **Tombol Google di layar masuk:** menunggu pengaturan Google Cloud oleh pemilik (`server/usaha/README.md`). Jangan mengirim kunci lewat chat.
- Masuk dan cadangan ([D], perlu disetujui pemilik): (1) masuk tidak wajib; di perkenalan hanya teks kecil "Sudah punya akun? Masuk", selebihnya di Lainnya; (2) tombol Google disembunyikan sampai diatur; (3) catatan langsung dikembalikan hanya bila HP masih kosong dan cadangannya satu, selain itu pengguna memilih; (4) dikirim 3 detik setelah ada perubahan dan dicoba lagi tiap 60 detik, hanya selama aplikasinya terbuka; (5) keluar tidak menghapus catatan di HP; (6) dua HP dengan akun yang sama belum saling mengambil catatan; (7) usulan: menawarkan akun satu kali setelah laporan pertama jadi, saat manfaatnya sudah terasa.
- Lainnya ([D], perlu disetujui pemilik): (1) baris yang fiturnya belum ada disembunyikan, bukan ditulis "menyusul"; (2) jenis usaha, jam hitung, dan batas selisih dikumpulkan di kartu pertama bersama nama usaha, sedangkan di prototipe ada di Data; (3) mengganti jenis usaha ikut mengganti menu contoh yang belum disentuh, dan contoh yang sudah dihapus tidak muncul lagi; (4) ekspor mendahulukan "Bagikan file", lalu "Simpan di HP ini"; (5) sakelar Getaran hanya tampil di Android 14 ke atas, karena getar halusnya baru dipasang di sana; (6) "Kurangi animasi" tetap ada walau HIG menyarankan tidak menyalin pengaturan HP (`desain/00_desain_sistem.md`, baris Settings); (7) batas selisih di atas Rp1.000.000 diberi peringatan, tetapi tetap boleh disimpan.
- **Harga berubah di tengah rentang:** `01_mekanisme.md` §10 mensyaratkan harga tidak berubah, sedangkan `ilmu/02_menu_engineering.md` §4 membolehkan harga jual rata-rata. Aplikasi mengikuti mekanisme: untungnya tetap tampil sebagai rata-rata, tetapi menunya tidak dibandingkan. Pemilik boleh memilih yang lebih longgar.
- **Perbedaan di `01_mekanisme.md` §8:** "belanja tercatat dua kali" ditulis sebagai sebab selisih negatif. Menurut rumus §2, belanja dobel menambah jumlah terpakai, jadi selisihnya positif; yang membuat negatif adalah belanja yang belum dicatat. Sumber [EG] hlm. 257 dan 264 hanya menyebut stok akhir terhitung lebih dan porsi kecil. Aplikasi sudah memakai arah yang benar; dokumennya belum diubah, menunggu persetujuan.

## Langkah berikutnya (usulan)

- **Rilis:** isi empat hal di "Menunggu keputusan pemilik" paling atas, lalu uji tertutup dengan 12 penguji selama 14 hari (AKN-1).
- **Uji lapangan:** pasang APK di HP pemilik (yang lama dihapus sekali lagi, sesudah itu tidak perlu), coba suara, getar, dan papan ketik, lalu kumpulkan file ekspor dan foto laporan dari kasir asli.
- Belum dibangun: cabang dan kepala cabang, langganan (paywall menunggu perintah pemilik), dua HP dengan satu akun, ganti email, dan bahasa selain Indonesia. Pemulihan status masuk di HP baru (TEK-7) wajib mulai Apr 2027.
- Link hitung: lancar dicoba pemilik lewat WhatsApp (25 Des 2026). Berikutnya: pemilik mencoba lagi kolom nama. Ketiga kartu link di WhatsApp sudah disetujui. iPhone sungguhan belum dicoba; di simulator sudah lancar. Coba masuk dan ganti HP dengan APK `aplikasi/build/kloply-0.1-uji.apk` (hanya di komputer pemilik). Butir 60–87 yang belum ada mengikuti layarnya masing-masing.
- Yang ditunda dari Beranda dan Hitung stok: ganti cabang. Tombolnya sengaja belum dipasang supaya tidak ada yang tidak bereaksi (butir 86). **Ganti cabang** menunggu tiga hal: data per cabang di HP dan server, undangan kepala cabang, dan paket yang membukanya (paywall menunggu perintah pemilik). Selama usahanya satu cabang, butir 76 memang meminta tanpa pilihan.
- Coba APK uji berikutnya di HP pemilik: papan ketik, volume suara, dan pembukaan aplikasi (log 24 Des 2026, "hasil coba di HP pemilik").
- Backend: cegah uji coba berulang lewat pasang ulang tanpa mewajibkan akun; pengingat 2 hari sebelum masa coba selesai; masa tenggang saat gagal bayar.
- Paywall memakai harga rupiah.
- Uji ukuran huruf sistem 130% di prototipe (belum dikerjakan).
- Terapkan aturan baru (header tetap, chips gulir, teks rata) ke layar yang belum dicek satu per satu: rincian menu, Paket, sheet.

---

## Log (terbaru di atas)

### 25 Des 2026: bahan setengah jadi, dan sisa isian yang belum diuji

**Bahan setengah jadi** (saus, sirup, kaldu, atau kopi seduh buatan sendiri) sekarang punya resep sekali masak. Stok di wadahnya ditelusuri ke bahan mentah. Dasar: `01_mekanisme.md` §4 dan `ilmu/01_food_cost_control.md` ([EG] hlm. 190–191; [BK] hlm. 41, 54). Cara hitungnya ditulis di `01_mekanisme.md` §4.
- Jalannya: Menu, resep, ketuk bahannya, "Dibuat sendiri? Isi resepnya". Diisi dua hal: sekali masak jadi berapa, dan bahan untuk sekali masak.
- Kode: `Buatan` di `DaftarMenu.kt`, `SusunLaporan.kt`, `layar/LayarBuatan.kt`. Basis data di HP naik ke versi 9 (kolom `bahan.buatan`). Cadangan dan file ekspor ikut membawanya.
- **[D] (perlu disetujui pemilik):** letak tombolnya di lembar harga bahan; stok wadah dihitung dalam kg atau liter, atau kemasan yang sudah dipilih; tidak ditawarkan di persiapan awal; belanja lama untuk bahan yang baru diganti menjadi buatan sendiri tidak diurai; Uji takar hanya memuat menu yang memakai bahan mentahnya langsung.

**Kartu periksa perilaku** (`desain/04_perilaku_pengguna.md` §3) untuk layar "Resep sekali masak":

| No | Jawaban |
|---|---|
| 1 | Pemilik, sekali per bahan buatan sendiri. Setelah itu hanya saat resepnya berubah. |
| 2 | Duduk, saat mengisi resep menu. Hasil sekali masaknya bisa disusulkan setelah menimbang di dapur. |
| 3 | Tombol simpan di bawah, satu jempol. Isian minimal 48 dp. |
| 4 | Satu kalimat di atas menjelaskan gunanya: harganya dihitung dari sini. |
| 5 | Dari resep menu: 2 ketukan sampai layarnya, 1 angka hasil, lalu 2 ketukan dan 1 angka per bahan mentah. |
| 6 | Bila dilewati, bahannya tetap dianggap dibeli dan laporannya sama seperti sebelumnya. |
| 7 | Tombolnya menyebut yang kurang: "Isi dulu, sekali masak jadi berapa gram". |
| 8 | Bahan yang pernah dipakai tampil sebagai pilihan. Lembar bahannya menulis "Buatan sendiri. Sekali masak jadi …". |
| 9 | Setiap takaran langsung tersimpan. Resep yang belum lengkap tidak ikut dihitung dan ditandai. |
| 10 | "Ternyata dibeli" dan hapus bahan bisa diurungkan. Bahan yang berputar ke dirinya sendiri tidak bisa dipilih. |
| 11 | Huruf 200% di 320 dp dipotret. Papan ketik diuji di layar 360 × 640. Tidak butuh internet. |
| 12 | Tidak meminta izin, akun, atau uang. |
| 13 | Hitung stok tetap satu angka per wadah, tanpa langkah tambahan. |
| 14 | Konsepnya dari buku rujukan. Belum ada bukti dari kafe bahwa letak tombolnya mudah ditemukan. |

**Ditemukan karena menguji sisa isian, lalu diperbaiki:**
- **Rapor Menu tidak menyisakan ruang untuk papan ketik,** jadi "Cari menu" bisa tertutup. Kolom itu baru muncul di atas 20 menu lengkap, sehingga lolos dari uji sebelumnya.
- **Rekap dengan puluhan nama baru:** tombol "Jadikan {n} nama ini menu baru" ada di bawah semua barisnya. Sekarang di atas.
- **Kotak kode masuk di layar pendek:** "Tempel kode" terdorong keluar layar selama papan ketik terbuka. Sekarang "Kirim ulang" yang menyingkir dan kembali saat papan ketiknya ditutup (butir 72).
- Penjualan yang diganti atau dibatalkan di persiapan awal sekarang masuk riwayat perubahan.
- Mengurungkan "Masukkan file ekspor" sekarang mengembalikan hitungan dan penjualan yang belum disimpan.

**APK uji:** menunggu rakitan di `main`.

**Belum diperiksa:** sama dengan log di bawah, yaitu HP sungguhan, iPhone sungguhan, data kasir asli, dan pemakaian di kafe.

### 25 Des 2026: semua fitur inti, uji di emulator, dan bahan listing

Perintah pemilik (`/goal`): kunci APK tetap, lalu fitur inti yang belum ada dan yang belum diuji, listing paling akhir. Dasar: `01_mekanisme.md` §3–§5 dan §8, `prototipe/index.html`, `bahasa/`, `kebijakan/google_play.md`, dan riset lokal tentang ekspor kasir. Pustaka baru dan alasannya: `aplikasi/catatan_pustaka.md`.

**Yang baru di aplikasi:**
- **Penjualan masuk lewat tiga jalan:** file kasir (CSV, Excel baru dan lama, ZIP), foto laporan, dan catatan yang ditempel dari WhatsApp. File dan foto juga bisa dibagikan ke Kloply dari aplikasi lain. Nama menu dicocokkan sekali lalu diingat; yang belum dijawab tetap tersimpan dan ditagih di Beranda.
- **Foto dibaca di HP** dengan Tesseract, tanpa dikirim ke mana pun. Angka yang kurang jelas ditandai bersama potongan fotonya, dan foto yang terlalu buram ditolak.
- **Resep:** sekali buat jadi beberapa porsi, takaran sendok, hasil bersih, dan satuan buatan sendiri.
- **Catat:** belanja rutin, tanggal belanja, dan "Perlu dicocokkan". **Hitung:** tempat simpan bahan. **Rincian:** Uji takar yang hasilnya disimpan, catatan tim dengan foto, riwayat perubahan, dan tanda bila bahan terbuang melonjak. **Rapor Menu:** potongan aplikasi pesan antar, promo, dan peringatan sebelum menu pindah kelompok.
- **Lainnya:** pengingat hitung stok, masukkan file ekspor, dan kirim masalah lewat WhatsApp (baru tampil setelah nomornya diisi).
- **Getar** terasa di semua Android yang punya motor getar. Bila HP diam karena mode senyap atau pengaturannya, Lainnya menyebut sebabnya.
- **APK uji** memakai satu kunci tetap, jadi bisa dipasang di atas yang lama. Rakitan rilisnya App Bundle.
- **Web:** kebijakan privasi, syarat, dan hapus akun sudah ditulis, tetapi baru terbit setelah `web/identitas.properties` diisi.

**Kartu periksa perilaku (`desain/04_perilaku_pengguna.md` §3):**

| No | Jawaban |
|---|---|
| 1 | Pemilik: memasukkan penjualan dan membaca laporan. Catatan tim dan Uji takar juga untuk yang menyiapkan bahan. |
| 2 | Duduk setelah tutup, atau berdiri di dapur saat menimbang. Semuanya jalan tanpa sinyal. |
| 3 | Tombol utama di bawah dan bisa satu jempol; bidang sentuh minimal 48 dp, diperiksa otomatis di setiap layar yang dipotret. |
| 4 | Hasil impor diringkas satu kalimat: berapa porsi yang ikut dihitung dan berapa yang menunggu. |
| 5 | File atau foto: 3 ketukan sampai layar pemeriksaan, 1 lagi untuk menyimpan. Dibagikan dari aplikasi lain: 2. Belanja rutin: centang lalu simpan. Uji takar: 3 angka. |
| 6 | Bila langsung disimpan, yang belum cocok tidak ikut dihitung dan laporannya menyebut hal itu. Angka kurang jelas tetap ditandai. |
| 7 | Bagian "Perlu dicocokkan" dan "Cek angkanya" tampil lebih dulu, dengan warna dan kata, bukan warna saja. |
| 8 | Nama menu yang pernah dicocokkan diingat. Pengingat menyebut jam yang dipilih sendiri. |
| 9 | Uji takar dan resep tetap terisi bila aplikasinya tertutup. Impor yang belum disimpan harus dipilih lagi file atau fotonya; pasangan nama yang sudah tersimpan tidak hilang. |
| 10 | Semua simpan dan hapus bisa diurungkan. Mengganti isi HP dengan file ekspor ditanya dulu dan menyebut jumlah catatannya. |
| 11 | Huruf 200% di layar 320 dp, mode gelap, dan Android 9 diuji. Foto tidak butuh internet. |
| 12 | Izin notifikasi baru diminta saat pengingat dinyalakan. Foto dipilih lewat pemilih sistem, jadi tanpa izin galeri atau kamera. |
| 13 | Bagikan langsung dari aplikasi kasir atau WhatsApp; belanja rutin sekali centang. |
| 14 | Bentuk file kasir dari riset publik, belum dari file ekspor asli. Ketepatan foto baru diukur pada gambar buatan, bukan foto dari kafe. |

**Sudah diperiksa mesin** (commit `7702b7f` dan sesudahnya):
- Tes otomatis aplikasi, mesin hitung, server, dan halaman karyawan lolos semua (rakitan 51669959979 dan 51669982694).
- **Emulator Android 9, 13, dan 16, ditambah rakitan rilis di Android 16** (51669987088): bunyi, getar (Android 9 dilewati, emulatornya tidak punya motor getar), pengingat dari izin sampai membuka Hitung, catatan tetap ada setelah dipasang ulang, belanja dan nama usaha kembali dari file ekspor, dan 10 menu terbaca dari foto buatan.
- **Tekan lama:** tombol tambah yang ditahan dua detik menambah 1 menjadi 9 atau 10, bergetar mengikuti, dan berhenti begitu dilepas.
- **Papan ketik di HP berlayar kecil (360 × 640):** hampir semua isian di setiap layar dan lembar disentuh satu per satu di Android 13 dan 16, dan semuanya terlihat utuh di atas papan ketik (51762780204). Pembetulan angka di cek foto, kolom "Cari" di Menu dan Penjualan, dan resep sekali masak menyusul (51775736642, 51778439195, 51781396186). Dua yang tidak terjangkau emulator dijaga tes layar: kotak kode masuk (`MasukTest`) dan "Cari menu" di Rapor Menu (`LayarTest`).
- **Laporan sungguhan:** dua hitungan dibuat di emulator dengan jam dimajukan seminggu; laporan, catatan tim, dan Uji takarnya terbuka dari sana.
- **TalkBack di Android 16:** kelima tab dibacakan, tidak ada tombol tanpa nama. Emulator Android 13 tidak bisa digerakkan dan Android 9 tidak memilikinya.
- **Halaman karyawan** lolos tes yang sama di Chrome dan di WebKit, mesin yang juga dipakai Safari iPhone. Di simulator iPhone SE (iOS 18.6) dan iPhone 17 Pro (iOS 26.2) seluruh alurnya dijalankan dengan XCUITest: mengetuk, mengetik di papan ketik iOS, menahan tombol, "Di tempat lain", sampai terkirim dengan angka yang sama, dua kali berturut-turut (51685859507 dan 51687632738). Sekali, di rakitan sebelumnya (51683319235), satu ketukan di iOS 26 tidak berefek; sebabnya belum pasti, diduga jeda alat ujinya, jadi perhatikan saat mencoba di iPhone sungguhan.
- **Rakitan terakhir di `main`** (51762780203 dan 51762780204, `f620203`): semua tes lolos, dan ketujuh uji emulator lolos dalam satu putaran (inti di Android 9, 13, 16, dan 16 rilis; isian di 13, 16, dan 16 rilis). Emulatornya kadang mati sendiri (`bad color buffer handle`). Bila muncul "emulator mati" di catatannya, ulangi saja; bila "emulator masih hidup", periksa aplikasinya.
- **Uji isian** memakai layar 720 x 1280 sejak dinyalakan dan penggambar `swangle_indirect`; penggambar biasa mati saat laporan contoh dibuka di layar sekecil itu. Bisa disaring: `gh workflow run fitur.yml -f hanya="promo|rutin"`.
- **APK uji:** `aplikasi/build/kloply-0.1-uji.apk` (nomor 121, rakitan 51762780203, hanya di komputer pemilik).
- **Rakitan rilis:** izinnya hanya `INTERNET`, `POST_NOTIFICATIONS`, dan `RECEIVE_BOOT_COMPLETED`; kode bawaannya rata 16 KB; App Bundle 21,7 MB.

**Ditemukan dan diperbaiki karena diuji di emulator:**
- File ekspor Kloply yang dibuka langsung, misalnya dari WhatsApp, terbaca sebagai laporan penjualan. Sekarang dikenali dan ditawarkan untuk dimasukkan.
- Angka di foto yang terbaca huruf ("41" menjadi "A1") membuat menunya hilang tanpa pemberitahuan. Sekarang ditebak dan selalu ditanyakan.
- TalkBack tidak membacakan kotak angka di layar hitung, karena isiannya dibuat tembus pandang (`alpha(0f)`) selama belum disentuh. Sekarang hurufnya yang dibuat bening, dan pemeriksa layar (`Bacaan.kt`) menolak tombol atau isian ber-alpha 0.
- TalkBack melewatkan kepala Beranda, termasuk tombol Hitung stok. Kepalanya sekarang isi pertama daftar (`KepalaBeranda.kt`); potretnya sama persis dengan sebelumnya. Jangan dikembalikan menjadi lapisan di atas daftar.
- **Isian terakhir di lembar tertutup papan ketik**, misalnya "Harga jual" di Tambah menu. Jarak gulirnya (32 dp) lebih besar dari ruang bawah lembar (24 dp), sehingga Compose tidak menggulirnya. Diperbaiki di `tema/Tema.kt`, dijaga `GulirIsianTest`.
- **Kolom nama hilang di "Catat terbuang"** saat papan ketik terbuka di layar 360 × 640: judul dan dua tombolnya menghabiskan tempat. Sekarang di layar di bawah 720 dp, keterangan di bawah judul dan tombol kedua menyingkir selama papan ketik terbuka (butir 72, batasnya [D]). Judulnya jangan dipindah ke dalam guliran: sudah dicoba, dan isian di banyak lembar lain terdorong keluar layar. Uji lama sempat meloloskannya di Android 16 karena hanya membaca letak dari sistem; sekarang bingkai isiannya dibaca dari gambar layar (`isianUtuh` di `aplikasi/alat/fitur.py`).
- **Harga baru menyambung harga lama:** 85000 yang diketik di atas Rp60.000 menjadi Rp6.000.085.000. Butir 72 sudah mengatur isi lama terpilih saat disentuh, tetapi `IsianUang` dan jumlah yang memakai `IsianTeks` terlewat. Sekarang semua isian angka mengikutinya, dijaga `UmpanTest`.
- Di iPhone, menahan tombol + di halaman karyawan menyeleksi teks dan memunculkan menu Salin. Teks di layar hitung sekarang tidak bisa diseleksi, dan kolom nama tidak dikoreksi otomatis.

**Belum diperiksa:** HP sungguhan (kerasnya suara, rasa getar, papan ketik), iPhone sungguhan, foto dan file ekspor dari kasir asli, dan pemakaian di kafe. Uji mesin tidak menggantikannya.

**Batas yang diketahui:** "Pindah bahan" menunggu fitur cabang. Mengurungkan "Masukkan file ekspor" mengembalikan hitungan dan penjualan yang belum disimpan, tetapi link hitung yang sedang dibagikan harus dibuat lagi. Isian yang masih terpilih setelah papan ketik ditutup, lalu digulir sampai terpotong tepi atas dan disentuh lagi, baru bergeser saat angkanya diketik (`GulirIsianTest`).

### 25 Des 2026: kartu link WhatsApp bergantian, dengan logo lengkap

Permintaan pemilik: pakai ketiga kartu bergantian, tambahkan logo lengkap (dengan tulisan kloply) di semuanya tanpa mengubah yang lain di kartu ketiga, dan tanyakan apakah link bisa diganti tombol. Dasar: panduan Meta tentang pratinjau link, tombol link, dan harga (`server/relay/README.md` bagian Kartu di WhatsApp). File: `web/hitung/` (`index.html`, `sw.js`, `kartu-*.jpg`), `web/rakit.sh`, `web/uji/`, `aplikasi/` (`LinkHitung.kt`, `LembarLink.kt`), `desain/kartu-link/`.

- **Bergantian:** kartu 1, 2, 3, lalu 1 lagi, setiap kali link dibagikan atau disalin. Urutannya diingat setelah aplikasinya ditutup. Link yang sama tetap membuka hitungan yang sama.
- **Sudah terbit dan diperiksa:** ketiga alamat di `go.kloply.cloud` menyebut gambarnya masing-masing, dan ketiga gambarnya terbuka. APK: rakitan 51636506375 (commit `b963c12`), semua tes lolos. Tampilannya di WhatsApp sudah dilihat pemilik: "sudah bagus" (25 Des 2026).
- **Tombol:** tidak bisa di WhatsApp biasa. Sebagai gantinya, judul kartunya "Ketuk untuk mulai hitung" dan keterangannya "Cukup dari HP-mu, tanpa akun dan tanpa aplikasi." (ikut dilihat pemilik, 25 Des 2026).
- **Kartu periksa perilaku:** (1) karyawan yang menerima chat; (2) di mana saja; (3) seluruh kartu bisa diketuk satu jempol; (4) dipahami sekali lirik; (5) satu ketukan, sama seperti sebelumnya; (6) dan (7) tanpa membaca pun kartunya bisa diketuk; (8) tidak ada yang perlu diingat; (9) dan (10) tidak berubah; (11) gambarnya sekitar 60 KB, dan bila tidak termuat, link di pesannya tetap ada; (12) logo dan alamatnya terlihat; (13) gambarnya berganti supaya tidak membosankan; (14) dasarnya panduan Meta, sedangkan apakah kartu tampil besar atau kecil ditentukan WhatsApp.

### 25 Des 2026: papan ketik di halaman karyawan, dan tiga ide kartu link

Pemilik mencoba link hitung lewat WhatsApp sungguhan: lancar. Dua permintaannya: kolom nama tertutup papan ketik, dan pratinjau link di WhatsApp memakai kartu visual (desain tiga ide dulu). Dasar: `desain/00_aturan_tertinggi_uiux.md` butir 72 dan 88; panduan Chrome dan Android tentang papan ketik; panduan Meta tentang pratinjau link. File: `web/hitung/hitung.js`, `web/hitung/hitung.css`, `web/uji/`, `.github/workflows/ponsel.yml`, `server/relay/README.md`, `desain/kartu-link/`.

- **Papan ketik:** isian yang disentuh sekarang selalu digulir ke atas papan ketik dan tombol bawah, juga di lembar "Di tempat lain". Tiga perilaku browser ditangani (`server/relay/README.md`).
- **Diuji:** tiga perilaku itu di simulasi, dan Chrome 124 di emulator dengan papan ketik sungguhan. Di emulator, halaman lama menutupi isian **jumlah** di layar pendek; kolom **nama** tetap terlihat, jadi keluhan pemilik kemungkinan dari browser yang tidak memberi tahu tinggi papan ketiknya. Perlu dicoba lagi di HP pemilik.
- **Kartu link:** tiga ide di `desain/kartu-link/` (toples dan centang, layar hitung, label Kloply), menunggu pilihan pemilik. Gambarnya tanpa kata, karena satu gambar dipakai di semua negara (`AGENTS.md` §2). Syarat Meta: di bawah 600 KB, lebar minimal 300 piksel, perbandingan paling lebar 4:1 (https://developers.facebook.com/documentation/business-messaging/whatsapp/link-previews/, dibuka 25 Des 2026). Beberapa sumber lain menyebut 300 KB, jadi targetnya di bawah 300 KB [D].
- **Kartu periksa perilaku:** (1) karyawan, sering kali baru pertama kali; (2) berdiri di depan rak atau kulkas; (3) satu jempol, tombolnya tetap di atas papan ketik; (4) sekali lirik; (5) nama boleh dilewati, jadi tidak ada ketukan tambahan; (6) dilewati pun hitungannya tetap sah; (7) isian dan tombolnya cukup dilihat; (8) nama bahan tetap terlihat saat mengetik di layar biasa; (9) isian tersimpan di setiap ketikan; (10) bisa dibetulkan sebelum dan sesudah dikirim; (11) dites di layar 320 dan HP yang dimiringkan; (12) tidak ada izin baru; (13) tombol "berikutnya" di papan ketik pindah bahan tanpa menutupnya; (14) dasarnya temuan pemilik dan panduan di atas, dan tinggi separuh layar masih dugaan.

### 25 Des 2026: link hitung menyala lewat go.kloply.cloud

Pemilik memilih `go.kloply.cloud`, lalu memasangnya di Cloudflare Pages dan Hostinger. Dasar: `server/relay/README.md` bagian Memasang; `AGENTS.md` §2 (alamat netral bahasa). File: `aplikasi/app/build.gradle.kts` (`HITUNG_ALAMAT`), `server/relay/README.md`, `PROGRES.md`.

- **Alamatnya diperiksa:** HTTPS aktif, `http` dialihkan ke `https`, header pengamannya ada, dan file yang dicek sama dengan yang di repo. Catatan DNS untuk email (Resend) masih ada.
- **Satu pengisian lengkap lewat alamat itu berhasil:** link dibuat, dibuka, diisi, terkirim, dan terbaca lagi dengan kunci pemilik. Data ujinya sudah dihapus.
- **APK:** rakitan 51627719943 (commit `c3ad6e7`), semua tes lolos. Di dalamnya hanya ada kunci publik.
- **Belum diuji:** link yang dibuat dari aplikasi di HP sungguhan, WhatsApp dan browser di dalamnya, Safari di iPhone, dan TalkBack.

### 25 Des 2026: relay link hitung dipasang di Supabase

Permintaan pemilik ("Ya, pasang"). Dasar: `server/relay/README.md`; batas paket gratis Supabase dicek ulang 24 Des 2026. File: `server/relay/README.md`, `PROGRES.md`. Tidak ada kode yang berubah.

- **Terpasang di proyek Kloply:** `001_relay.sql` dan `002_jadwal.sql`. Tabel usaha dan catatan yang sudah ada tidak disentuh. Penjadwal `pg_cron` menyala dengan dua jadwal: pembersih link tiap jam dan pembersih catatan jadwal tiap hari.
- **Diuji di server sungguhan:** halaman karyawan dijalankan dari komputer ini, mengisi satu link percobaan, dan hasilnya terbaca lagi dengan kunci pemilik. Link yang sudah dihapus tidak bisa dibuka lagi. Tabel dan pembersihnya tertutup dari luar. Jadwalnya terbukti berjalan. Data uji dan jadwal uji sudah dihapus.
- **Belum bisa dipakai:** halaman karyawan belum punya hosting. Langkahnya di `server/relay/README.md`, bagian Memasang.

### 24 Des 2026: link hitung untuk karyawan

Permintaan pemilik ("Ya, link hitung"). Dasar: `01_mekanisme.md` §7, §9, §12; `prototipe/index.html` (layar Karyawan dan Setuju); `desain/03_audit_bagaimana_jika.md` (keputusan pemilik: tanpa akun, dan dua hitungan ditampilkan keduanya); `kebijakan/google_play.md` IZN-9; HIG Activity views; panduan salin-tempel Android (dibaca 24 Des 2026). Rinciannya di `server/relay/README.md`. File: `server/relay/`, `web/`, `aplikasi/`, `.github/workflows/relay.yml`, `bahasa/01_glosarium_ui.md` no. 184–188.

- **Belum bisa dipakai.** SQL relay belum dipasang di Supabase dan halamannya belum punya hosting. Selama `HITUNG_ALAMAT` kosong, aplikasi tidak menampilkan apa pun tentang link hitung.
- **Pemilik** mengetuk "Bagikan link hitung" di tab Hitung, lalu mengirimnya lewat lembar Bagikan atau menyalin linknya. Link berlaku 12 jam, bisa dibagikan ulang, dan bisa dibatalkan.
- **Karyawan** membukanya di browser HP sendiri, tanpa aplikasi dan akun. Bahannya satu per satu, angka lalunya tidak ditampilkan, dan nama panggilannya boleh kosong. Tetap jalan tanpa sinyal, dan angkanya bisa dibetulkan setelah terkirim.
- **Persetujuan:** hitungan menunggu di Hitung dan Beranda, lalu disetujui, diminta ulang, atau diurungkan. Sebelum disetujui tidak masuk laporan. Kalau diisi dua orang, pemilik hanya memilih bahan yang angkanya berbeda.
- **Kerahasiaan:** isi link dan hasilnya disandikan di HP; server tidak bisa membacanya, dan kuncinya tidak pernah dikirim ke server.
- **Nama panggilan** hanya disimpan di HP pemilik dan bisa dihapus lewat Lainnya. Database HP naik ke versi 7.
- **Pustaka baru:** tidak ada di aplikasi maupun halaman. `playwright-core` (Apache-2.0) hanya untuk tes halaman di GitHub.
- **Tes:** SQL di Postgres sungguhan, halaman di Chrome sungguhan, dan satu tes bersama (link dari aplikasi, diisi kode halaman, diambil aplikasi).

**Kartu periksa perilaku (`desain/04_perilaku_pengguna.md` §3):**

1. Siapa: karyawan yang menutup toko, dan pemilik yang tidak sedang di tempat.
2. Di mana: karyawan di depan kulkas atau rak; pemilik di rumah atau di jalan.
3. Tangan: angka, tombol, dan Lanjut ada di separuh bawah layar.
4. Terburu: satu bahan satu layar; pemilik cukup melihat yang janggal di urutan atas.
5. Ketukan: pemilik dua ketukan sampai lembar Bagikan.
6. Malas: bahan bisa dilewati dan ditulis belum dihitung, bukan 0. Nama tidak wajib.
7. Tidak membaca: tombol utamanya selalu langkah berikutnya.
8. Mengingat: hitungan yang menunggu muncul sendiri di Beranda dan Hitung.
9. Terputus: isian karyawan tersimpan di HP-nya dan terkirim sendiri saat ada sinyal.
10. Salah: angka yang jauh dari hitungan lalu ditanyakan ke karyawan, lalu ditandai untuk pemilik. Persetujuan bisa diurungkan.
11. Kondisi buruk: 320 piksel, huruf 200%, mode gelap, tanpa sinyal, dan link yang sudah mati.
12. Percaya: karyawan membaca bahwa hasilnya dilihat per bahan, bukan per orang, dan bukan bukti untuk memotong gaji.
13. Sering dipakai: nama diingat di HP karyawan, dan link yang masih berlaku dibagikan ulang.
14. Bukti: apakah karyawan mau memakai HP dan kuotanya sendiri belum ada buktinya; dugaan [D].

**Status:** semua tes lolos di GitHub Actions (rakitan 51618330632 dan 51618682065), sudah di `main`. APK belum dikirim ke pemilik, karena tampilannya belum berubah sampai `HITUNG_ALAMAT` diisi.

**Belum diperiksa:** link sungguhan lewat WhatsApp (server belum terpasang), Safari di iPhone, browser bawaan WhatsApp, TalkBack, dan HP sungguhan.

### 24 Des 2026: Kirim ke WA (kartu laporan)

Permintaan pemilik ("Ya, Kirim ke WA"). Dasar: `prototipe/index.html` (lembar "Kartu WA"); `01_mekanisme.md` §12 (kartu JPG, versi Pemilik dan Tim); `bahasa/01_glosarium_ui.md` no. 168–169; `kebijakan/google_play.md` IZN-9; HIG Activity views dan panduan Sharesheet Android (dibaca 24 Des 2026, dicatat di `desain/00_desain_sistem.md`). File: `aplikasi/`, `desain/`, `bahasa/01_glosarium_ui.md`.

- **Tombol "Kirim ke WA"** ada di bawah laporan di Beranda dan mengikuti periode yang sedang dilihat.
- **Versi Pemilik:** total bahan hilang, bandingannya, dan tiga bahan terbesar dalam rupiah.
- **Versi Tim:** judul "Yang perlu kita cek bareng" dan jumlah lebihnya per bahan, tanpa rupiah. Tesnya memeriksa bahwa "Rp" tidak pernah ada di versi ini.
- **Keduanya** tidak memuat nama orang, dan selalu menulis bahwa selisih adalah petunjuk, bukan bukti untuk memotong gaji.
- **Pengiriman** lewat lembar Bagikan bawaan Android, jadi WhatsApp dan WhatsApp Business sama-sama bisa. Tidak ada izin baru, tidak ada pustaka baru, dan tidak ada yang terkirim tanpa memilih penerima.
- **Kepala kartunya bergradasi Madu** seperti Beranda, bukan polos seperti di prototipe. Keputusan pemilik, 24 Des 2026 ("Pakai Madu").
- **Gambar** digambar di HP tanpa internet, disimpan sementara di cache, dan yang lama dihapus saat membagikan lagi.

**Kartu periksa perilaku (`desain/04_perilaku_pengguna.md` §3):**

1. Siapa: pemilik yang melapor ke rekan usaha atau mengajak karyawan mengecek bersama.
2. Di mana: di sela kerja, setelah membaca laporan.
3. Tangan: tombol kirim di bawah lembar, dalam jangkauan jempol.
4. Terburu: kartunya sudah jadi saat lembarnya terbuka.
5. Ketukan: Versi Pemilik dua ketukan sampai lembar Bagikan, Versi Tim tiga.
6. Malas: tidak ada yang perlu diketik.
7. Tidak membaca: gambar yang terlihat adalah gambar yang dikirim.
8. Mengingat: kegunaan tiap versi ditulis di bawah pilihannya.
9. Terputus: batal memilih penerima kembali ke lembar yang sama.
10. Salah: rupiah terkirim ke grup karyawan adalah salah kirim yang paling merugikan. Isi kartunya terlihat sebelum dikirim, dan Versi Tim tidak pernah memuat rupiah.
11. Kondisi buruk: dilihat di 320 dp, huruf 200%, mode gelap, dan nama bahan yang panjang.
12. Percaya: angka yang belum lengkap disebut di kartunya, karena penerimanya tidak melihat catatan di Beranda.
13. Sering dipakai: tidak ada langkah tambahan pada pemakaian berikutnya.
14. Bukti: kebiasaan pemilik kafe mengirim laporan stok lewat WA belum ada buktinya; dugaan [D].

**Belum diperiksa:** kirim sungguhan ke WhatsApp dari HP, dan TalkBack. Uji emulator tidak dijalankan untuk perubahan ini, karena skripnya belum membuat laporan sendiri.

**Status:** di `main`, lolos semua tes, lint, dan pemeriksaan kunci (diuji di `08fa8ea`). APK-nya `aplikasi/build/kloply-0.1-uji.apk` (hanya di komputer pemilik); APK lama harus dihapus dulu sebelum memasangnya.

### 24 Des 2026: periode laporan di Beranda, serta cari dan tambah bahan di Hitung

Permintaan pemilik ("Beranda dan Hitung"). Dasar: `prototipe/index.html`; `desain/00_aturan_tertinggi_uiux.md` butir 34, 76, 81, 86, 87; `desain/02_motion_interaksi.md` (tekan lama, jeda 400 ke 80 ms); `desain/04_perilaku_pengguna.md` §3 dan baris "Panduan umum mudah lupa"; `01_mekanisme.md` §2; HIG Steppers, Search fields, dan Pickers (dibaca 24 Des 2026, dicatat di `desain/00_desain_sistem.md`). File: `aplikasi/`, `desain/`, `bahasa/01_glosarium_ui.md`.

- **Periode laporan:** tulisan kecil di kanan judul "Laporan" bisa diketuk bila sudah ada dua laporan. Pilihannya: terbaru, sebelumnya, 2 atau 4 laporan terakhir, semua, atau tanggal sendiri lewat kalender. Satu ketukan di kalender memilih seluruh periodenya.
- **Laporan lama:** total dan bandingannya muncul di bagian laporan, rentangnya ditandai di grafik, dan bahannya membuka rincian periode itu. Kepala Beranda tetap laporan terbaru.
- **Tambah bahan di Hitung:** bahan yang sudah dikenal cukup diketuk. Bahan baru diisi nama, satuan hitung, dan isinya bila belum pasti (kg dan liter tidak ditanya lagi).
- **Keluarkan bahan dari daftar hitung**, bisa diurungkan. Resepnya tidak berubah.
- **Cari bahan** muncul bila bahannya lebih dari 20, di daftar Hitung dan di "Pilih bahan" saat menghitung.
- **Tekan lama + dan −** mengulang makin cepat, di Hitung, Catat, resep, dan Penjualan. Mengangkat jari tidak menambah satu langkah lagi.
- **Beranda** menampilkan lima baris per daftar, sisanya lewat "Lihat semua".
- **Data:** SQLite naik ke versi 6 (pilihan dihitung atau tidak, per bahan); data lama tetap ada. Cadangan ikut membawanya; server tidak perlu diubah.

**Kartu periksa perilaku (`desain/04_perilaku_pengguna.md` §3):**

1. Siapa: pemilik yang menghitung sendiri di rak, dan melihat laporan lama saat ada yang janggal.
2. Di mana: gudang dan dapur, satu tangan memegang barang.
3. Tangan: + dan − di tengah bawah; pilihan periode di lembar bawah.
4. Terburu: pencarian langsung menyaring sejak huruf pertama.
5. Ketukan: 18 kotak cukup satu tekanan sekitar 3 detik (perkiraan dari jeda di atas), bukan 18 ketukan. Laporan sebelumnya dua ketukan.
6. Malas: tidak ada yang wajib diatur; daftar hitung tetap mengikuti resep.
7. Tidak membaca: yang kurang disebut di atas tombolnya, satu per satu.
8. Mengingat: bahan yang pernah dipakai tampil sebagai pilihan.
9. Terputus: isian bahan baru bisa dibuka lagi; periode yang dipilih tetap setelah membuka rincian.
10. Salah: menambah dan mengeluarkan bahan bisa diurungkan; nama yang sama ditolak.
11. Kondisi buruk: dilihat di 320 dp, huruf 200%, mode gelap, dan 100 bahan.
12. Percaya: periode gabungan menulis bahwa totalnya bisa sedikit berbeda dari jumlah tiap laporan.
13. Sering dipakai: petunjuk tekan lama berhenti muncul setelah dicoba.
14. Bukti: ambang lima ketukan dan 12 laporan masih dugaan [D].

**Belum diperiksa:** tekan lama dan getarnya di HP sungguhan, serta TalkBack. Uji emulator belum menyentuh pilihan periode dan tambah bahan; keduanya baru diuji lewat tes layar.

**Uji emulator:** "baru" dan "terolah" putus sambungannya ("device offline") di langkah Lainnya, lalu lolos saat diulang dengan APK yang sama. Putus yang sama sudah terjadi di `7bb4603`, sebelum perubahan ini. Sebabnya belum diketahui; kemungkinan emulatornya sendiri yang berhenti. Bila terulang, simpan log sistem emulatornya lebih dulu.

**Status:** di `main` (`18e5417`), lolos semua tes, lint, pemeriksaan kunci, dan uji emulator. APK-nya `aplikasi/build/kloply-0.1-uji.apk` (hanya di komputer pemilik); APK lama harus dihapus dulu sebelum memasangnya.

### 24 Des 2026: hasil coba di HP pemilik (papan ketik, suara, mode, Rp, gambar)

Permintaan pemilik setelah memasang APK pertama (11 butir). Dasar: `prototipe/index.html`; `desain/03_gerak_aksi_dan_suara.md` §3, §4, §6; `desain/00_aturan_tertinggi_uiux.md` butir 17, 61, 62, 69, 84; HIG Dark Mode (dibaca 24 Des 2026); dokumentasi Android: [kinerja Compose](https://developer.android.com/develop/ui/compose/performance), [baseline profile](https://developer.android.com/topic/performance/baselineprofiles/overview), dibuka 24 Des 2026. Keputusannya tercatat di butir 88.

**Sebab tersendat: kode dan jenis APK-nya, bukan HP pemilik.**

- APK pertama adalah versi debug, yang memang lambat. Sekarang APK uji dirakit seperti versi rilis (jenis rakitan `uji`: R8, tanpa kode debug).
- Tinggi papan ketik dihitung dua kali di lembar dan di kerangka tab, jadi jaraknya melebar.
- Latar, pudaran, dan kaca digambar ulang dari nol di setiap bingkai.
- Papan ketik dibuka saat lembarnya masih naik.
- Layar di belakang lembar ikut bergeser dan digambar ulang selama papan ketik naik. Ini sebab terberat di lembar belanja dan lembar menu.
- Kepala Beranda digambar menempel ke bilah status, lalu turun mendadak, karena tinggi bilahnya belum diketahui di bingkai pertama.

**Ukuran di emulator** (Pixel 6, Android 15, papan ketik Google, tanpa kartu grafis; dua kali jalan, 24 Des 2026). Angkanya jumlah bingkai yang terlambat (lewat 16,7 ms) dari semua bingkai. Yang berlaku adalah perbandingannya, bukan angkanya di HP.

| Kejadian | APK pertama | Sekarang |
|---|---|---|
| Papan ketik: total belanja | 20 dari 83; 25 dari 80 | 0 dari 76; 0 dari 73 |
| Papan ketik: harga menu | 18 dari 72; 18 dari 69 | 0 dari 79; 0 dari 76 |
| Papan ketik: nama usaha | 12 dari 84; 27 dari 82 | 4 dari 84; 1 dari 80 |
| Papan ketik: email masuk | 10 dari 88; 16 dari 76 | 0 dari 90; 2 dari 87 |
| Roda jam | 5 dari 42; 10 dari 35 | 4 dari 55; 2 dari 48 |
| Ganti tab | 5 dari 63; 5 dari 54 | 1 dari 59; 1 dari 58 |
| Gulir Beranda | 2 dari 89; 8 dari 70 | 1 dari 91; 0 dari 83 |
| Buka aplikasi pertama kali | 3,3 dan 4,8 detik | 2,5 dan 2,3 detik |

Android mengolah aplikasi yang dipasang dari file saat HP menganggur (biasanya semalam), jadi pembukaannya bisa lebih cepat keesokan harinya. Dari Play Store, pengolahannya terjadi saat dipasang.

**Yang dikerjakan:**

- **Gambar:** perkenalan memakai grafik dua garis kiriman pemilik. Enam ilustrasi lain terpasang di layar kosong (Catat, Menu, Hitung, Rapor Menu, lonceng, Beranda sebelum stok awal).
- **Suara dan getar:** dua sakelar di Lainnya → Tampilan dan suara. Rinciannya di `desain/03_gerak_aksi_dan_suara.md` §10. Roda jam memakai "ketuk lembut", pilihan pemilik.
- **Mode:** satu sakelar "Mode gelap", bawaan terang, diingat.
- **Harga:** "Rp" dan titik ribuan tertulis sendiri di semua isian harga.
- **Keluar:** tombol merah.
- **Gerak:** pindah halaman dan tab, daftar, lembar yang turun saat ditutup, catatan yang terbang ke tab Catat, dan grafik Beranda.
- **Alat ukur:** `aplikasi/alat/perangkat.py`, dijalankan `.github/workflows/perangkat.yml` di emulator dengan papan ketik sungguhan.
- **Ditemukan saat diuji:** contoh laporan kadang terbuka dengan kepala menciut, karena urutan ukurnya tidak tentu. Sudah dibetulkan.

**Kartu periksa perilaku (`desain/04_perilaku_pengguna.md` §3):**

1. Siapa: pemilik kafe, setiap hari, sering sambil berdiri.
2. Di mana: kafe yang ramai, jadi suara tidak pernah menjadi satu-satunya tanda.
3. Tangan: tombol simpan tetap di atas papan ketik, terjangkau jempol.
4. Terburu: papan ketik angka terbuka langsung; ketukan berikutnya tidak menunggu animasi selesai.
5. Ketukan: tidak bertambah; titik ribuan tidak perlu diketik.
6. Malas: mode dan suara sudah punya bawaan, tidak perlu diatur.
7. Tidak membaca: angka yang tampil sudah berbentuk rupiah, jadi nol yang kurang langsung terlihat.
8. Mengingat: pilihan mode dan suara diingat aplikasi.
9. Terputus: isian yang sedang diketik tetap ada saat lembar ditutup.
10. Salah: harga janggal tetap ditanyakan ("Maksudnya Rp19.000?"); hapus bisa diurungkan.
11. Kondisi buruk: dilihat di 320 dp, huruf 200%, dan mode gelap; semua gerak diam bila "Kurangi animasi" aktif.
12. Percaya: tombol merah hanya untuk keluar dan hapus akun.
13. Sering dipakai: bunyi aksi yang sama paling banyak dua kali berturut-turut.
14. Bukti: volume, nada, dan lama gerak masih dugaan [D] sampai dicoba di HP.

**Belum diperiksa:** suara dan getar di HP sungguhan (emulator tanpa suara), HP kelas bawah, dan TalkBack. Di emulator ada jeda gelap sekitar satu detik setelah logo pembuka, juga di APK pertama. Profilnya menunjukkan 97% waktu itu dipakai menunggu kartu grafis tiruan emulator (menyiapkan program gambar pertama kali), jadi kemungkinan besar tidak terlihat di HP; tetap perlu dilihat di HP sungguhan.

**Status:** di `main`, lolos semua tes, lint, dan pemeriksaan kunci. APK-nya `aplikasi/build/kloply-0.1-uji.apk` (3 MB, hanya di komputer pemilik). APK lama harus dihapus dulu sebelum memasang yang baru, karena kunci tanda tangannya berbeda.

### 24 Des 2026: masuk, cadangan otomatis, dan hapus akun di aplikasi Android

Permintaan pemilik ("Ya, lanjut masuk"). Dasar: `prototipe/index.html` (`#s-masuk`, `#s-pengaturan`); keputusan pemilik 23 Des 2026 tentang cara masuk; `desain/00_aturan_tertinggi_uiux.md` butir 60, 61, 86; `skills/backend-data/SKILL.md`; `kebijakan/google_play.md` PRV-1, PRV-6, PRV-7; HIG Managing accounts dan Text fields (dibaca 24 Des 2026, dicatat di `desain/00_desain_sistem.md`); dokumentasi Supabase Auth: [kode galat](https://supabase.com/docs/guides/auth/debugging/error-codes), [sesi](https://supabase.com/docs/guides/auth/sessions), [data pengguna](https://supabase.com/docs/guides/auth/managing-user-data), [batas permintaan](https://supabase.com/docs/guides/auth/rate-limits), dibuka 24 Des 2026. File: `aplikasi/`, `server/usaha/`, `desain/00_desain_sistem.md`, `.github/workflows/`.

- **Masuk:** email, lalu kode 6 angka. Daftar memakai langkah yang sama. Kodenya bisa ditempel sekaligus. Kode yang baru dikirim tidak diminta dua kali.
- **Bukan syarat:** semua fungsi tetap berjalan tanpa akun. Yang ganti HP bisa masuk dari perkenalan, sebelum persiapan.
- **Cadangan otomatis:** setiap perubahan dikirim ke akun pengguna, dan keadaannya tertulis di Lainnya menurut yang benar-benar diterima server.
- **Ganti HP:** catatan, resep, penjualan, hitungan, dan setelan kembali utuh. Catatan di HP tidak pernah diganti tanpa dipilih.
- **Keluar dan hapus akun:** catatan di HP tetap ada. Hapus akun menghapus email dan semua catatannya di server.
- **Izin baru:** `INTERNET`, alasannya tertulis di manifest. Tidak ada pustaka baru di aplikasi.
- **Server:** `002_akun_cadangan.sql` ditulis, diuji, lalu dipasang di Supabase setelah disetujui pemilik (24 Des 2026). Hasil periksanya di `server/usaha/README.md`.
- **Diuji:** kode cadangan aplikasi yang sebenarnya dijalankan ke PostgREST dan Postgres sementara di GitHub Actions; Supabase Auth ditiru.
- **Ditemukan saat diuji:** alamat email terpotong di tengah dan tombol kode belum menyebut yang kurang. Keduanya sudah dibetulkan.

**Kartu periksa perilaku (`desain/04_perilaku_pengguna.md` §3):**

1. Siapa: pemilik, sekali per HP; paling penting saat ganti HP.
2. Di mana: duduk, sambil membuka email di HP yang sama.
3. Tangan: tombol selebar layar di bawah, "Tempel kode" di kanan.
4. Terburu: satu isian per layar.
5. Ketukan: dari perkenalan, 5 ketukan dan satu email bila kodenya ditempel (perkiraan, dihitung dari alurnya).
6. Malas: tidak masuk pun tidak apa-apa; Lainnya jujur menulis "catatan hanya di HP ini".
7. Tidak membaca: judul, isian, dan tombol sudah cukup; tombol yang belum siap menyebut yang kurang.
8. Mengingat: tidak ada kata sandi; email tujuan kode tetap tertulis.
9. Terputus: email dan kode yang diketik tetap ada; kode yang sudah cocok tetap diproses walau layarnya ditutup.
10. Salah: kode salah bisa langsung diketik ulang. Mengganti catatan HP dan menghapus akun diberi tahu akibatnya dulu, karena tidak bisa diurungkan.
11. Kondisi buruk: tanpa sinyal ada penjelasan dan catatan menunggu di HP; diuji di 320 dp, huruf 200%, dan mode gelap.
12. Percaya: manfaat dan data yang dikirim tertulis sebelum email diminta.
13. Sering dipakai: sesinya diperbarui sendiri, jadi tidak perlu masuk lagi.
14. Bukti: HIG Managing accounts. Jeda 3 dan 60 detik serta penempatan tawaran akun masih dugaan.

**APK dengan kunci server** (24 Des 2026, rakitan `ef904e5`): kunci publiknya ikut, tidak ada kunci rahasia di dalamnya, tidak muncul di catatan rakitan, dan diterima server. Masuk lewat email aktif; fungsi hapus akun ditolak bila belum masuk.

**Belum diperiksa:** masuk ke Supabase yang sebenarnya dari HP, isian otomatis email dan kode dari papan ketik, TalkBack, dan HP sungguhan. Status: sudah di-commit ke `main`.

### 24 Des 2026: layar Lainnya di aplikasi Android

Permintaan pemilik ("Lanjut Lainnya"). Dasar: `prototipe/index.html` (`#s-pengaturan`); `desain/00_aturan_tertinggi_uiux.md` butir 50, 56, 61, 62, 67–69, 73, 86; `desain/01_visual_warna.md` §2.3; `desain/02_motion_interaksi.md` §5.5; `01_mekanisme.md` §3; HIG Settings (dibaca 24 Des 2026, dicatat di `desain/00_desain_sistem.md`); panduan Android untuk [berbagi file](https://developer.android.com/training/secure-file-sharing/setup-sharing) dan [menyimpan dokumen](https://developer.android.com/training/data-storage/shared/documents-files); susunan file [SpreadsheetML](https://learn.microsoft.com/en-us/office/open-xml/spreadsheet/structure-of-a-spreadsheetml-document). File: `aplikasi/`, `desain/00_desain_sistem.md`, `.github/workflows/aplikasi.yml`.

- **Usaha:** nama, jenis usaha, jam hitung stok, dan batas selisih besar bisa diganti. Semuanya bisa diurungkan. Nama atau batas yang belum disimpan bisa dibuka lagi.
- **Batas selisih besar** langsung dipakai di laporan dan rincian. Angka awalnya Rp25.000 [D], dan di layar disebut "angka awal dari Kloply", bukan standar.
- **Tampilan:** mode Terang, Gelap, atau Ikuti HP; Kurangi animasi; Getaran; Efek kaca. Semuanya langsung berlaku dan tersimpan.
- **Animasi yang dimatikan di HP** selalu dihormati: sakelarnya menyala, tidak bisa diubah, dan alasannya tertulis.
- **Ekspor data:** satu file Excel berisi hitungan stok, belanja dan bahan terbuang, penjualan, menu dan resep, serta harga bahan. Dibuat tanpa pustaka tambahan dan tanpa izin penyimpanan. Yang belum diisi dibiarkan kosong, bukan 0. Menu contoh diberi keterangan "Contoh dari Kloply".
- **Tentang Kloply:** versi aplikasi dan teks lisensi Inter, Phosphor, Compose, dan Kotlin.
- **Ditemukan saat diuji:** satu uji mode tampilan gagal karena antrean gambar Compose yang tertinggal dari uji lain. Setelah diberi ruang uji sendiri, mode, animasi, dan ikon bilah sistem terbukti berganti saat layar terbuka.

**Kartu periksa perilaku (`desain/04_perilaku_pengguna.md` §3):**

1. Siapa: pemilik, sesekali.
2. Di mana: di sela kerja atau saat tutup buku.
3. Tangan: seluruh baris bisa diketuk, sakelarnya di kanan, tombol Simpan selebar layar di bawah.
4. Terburu: nilai yang sekarang sudah terbaca di setiap baris, jadi tidak perlu dibuka untuk mengeceknya.
5. Ketukan: tampilan satu ketukan; ganti nama atau batas tiga ketukan dan sekali mengetik; ekspor tiga ketukan sampai pilihan berbagi (perkiraan, dihitung dari alurnya).
6. Malas: semuanya punya nilai bawaan; tidak ada yang wajib dibuka.
7. Tidak membaca: keadaan sakelar tertulis "Aktif" atau "Nonaktif", dan tombol yang belum siap menyebut yang kurang.
8. Mengingat: isian lama sudah terisi saat dibuka.
9. Terputus: pilihan tersimpan saat diketuk; ketikan nama dan batas bisa dibuka lagi.
10. Salah: ada "Urungkan", termasuk untuk menu contoh yang ikut berganti; "50" ditawari menjadi Rp50.000; akibat mengganti jenis usaha ditulis sebelum disimpan.
11. Kondisi buruk: seluruhnya tanpa internet; dicek di lebar 320, 360, dan 800, huruf 200%, terang, gelap, dan tanpa efek kaca. Gagal membuat file disebut sebabnya dan bisa langsung diulang.
12. Percaya: ditulis terang bahwa catatan hanya ada di HP ini dan file ekspor belum bisa dimasukkan lagi. File hanya bisa dibaca aplikasi yang dipilih pengguna.
13. Sering dipakai: jarang, jadi letaknya di tab terakhir.
14. Bukti: lihat Dasar di atas; yang masih dugaan ada di "Menunggu keputusan pemilik".

File ekspor hasil uji sudah dibuka dengan Excel di komputer dan terbaca benar.

**Belum diperiksa:** HP sungguhan, membuka file ekspor di HP, papan ketik yang menutupi isian, dan pembaca layar TalkBack.

**Status:** digabung ke `main` setelah lolos uji di GitHub Actions.

### 24 Des 2026: persiapan pengguna baru (Setup) di aplikasi Android

Permintaan pemilik ("Setup"). Dasar: `prototipe/index.html` (`#s-setup1` sampai `#s-setup6`, `#s-kosong`); `desain/00_aturan_tertinggi_uiux.md` butir 9–11, 35, 49, 56, 57, 61–66, 72, 77, 79, 82, 84, 86, 87; `desain/02_motion_interaksi.md` §3.17; `desain/04_perilaku_pengguna.md` §4 dan §5; `desain/03_audit_bagaimana_jika.md`; `01_mekanisme.md` §7 dan §11. File: `aplikasi/`.

- **Empat langkah, lalu hasil:** jenis usaha, nama, dan jam hitung; jumlah terjual; resep satu menu; harga belanja (boleh kosong). Hasilnya hanya memakai yang benar-benar diisi.
- **Jam hitung** dipilih lewat roda jam sendiri dan dipakai untuk jadwal hitungan pertama dan berikutnya.
- **Jumlah terjual** masuk ke catatan Penjualan yang sama dengan tab Catat. Mundur lalu membetulkan tidak mencatat dua kali. Yang belum pernah mencatat bisa memilih "Belum pernah dicatat".
- **Menu contoh** mengikuti jenis usaha. Mengganti jenis hanya mengganti contoh yang belum disentuh; menu yang sudah diubah atau sudah terjual tetap ada.
- **"Nanti"** ada di setiap langkah setelah langkah pertama. Semua isian tersimpan, juga saat aplikasi ditutup, dan Beranda menampilkan "Lanjutkan persiapan" dari langkah terakhir.
- **Beranda sebelum hitungan pertama:** nama usaha, jadwal hitungan pertama, banyaknya bahan, dan daftar yang dibutuhkan untuk menghitung selisih. Penjualan sebelum stok awal tidak diberi centang, karena tidak ikut dihitung.
- **Pengguna lama** yang sudah punya catatan tidak disuruh mengulang.
- **Data contoh tidak lagi dipasang otomatis** saat basis data dibuat; sekarang dipasang setelah jenis usahanya dipilih.
- **Dibetulkan saat melihat potret layar:** daftar harga yang kurang di layar Hasil diringkas menjadi jumlahnya, daftar modal yang semuanya kosong disembunyikan, inisial usaha tidak lagi keluar dari lingkarannya di huruf 200%, isian yang teksnya dua baris diberi jarak, dan "Lewati dulu" dibuat putih supaya tidak tertukar dengan "Simpan resep".

**Kartu periksa perilaku (`desain/04_perilaku_pengguna.md` §3):**

1. Siapa: pemilik, pertama kali.
2. Di mana: duduk atau di sela kerja, sering tanpa nota di tangan. Karena itu harga boleh kosong.
3. Tangan: tombol utama selebar layar di bawah; pilihan jenis berupa kartu lebar; jam digeser, bukan diketik.
4. Terburu: satu pertanyaan per layar, dan yang kurang disebut di atas tombol.
5. Ketukan: jalur tercepat sekitar 12 ketukan dan satu kali mengetik nama (perkiraan, dihitung dari alurnya).
6. Malas: "Belum pernah dicatat", "Lewati dulu", dan harga kosong tetap menghasilkan layar yang jujur, tanpa angka contoh.
7. Tidak membaca: judul, isian, dan tombol cukup; menekan tombol yang belum siap menggulir ke isian yang kurang.
8. Mengingat: hari penjualan ditulis tanggalnya, takaran contoh sudah terisi untuk kopi.
9. Terputus: isian baru langsung tersimpan dan dibuka lagi di langkah yang sama. Pembetulan angka penjualan yang sudah disimpan baru tercatat saat keluar dari langkahnya.
10. Salah: panah kembali di setiap langkah; menghapus bahan bisa diurungkan; harga yang kurang nol ditawari pembetulan.
11. Kondisi buruk: seluruhnya tanpa internet; dicek di lebar 320 dan huruf 200%, terang dan gelap.
12. Percaya: tidak meminta akun, izin, atau data pribadi.
13. Sering dipakai: hanya sekali; sesudahnya memakai tab Catat dan Menu.
14. Bukti: lihat Dasar di atas; yang masih dugaan ada di "Menunggu keputusan pemilik".

**Belum diperiksa:** HP sungguhan, papan ketik yang menutupi isian, dan pembaca layar TalkBack.

**Status:** digabung ke `main` setelah lolos uji di GitHub Actions.

### 24 Des 2026: Rapor Menu di aplikasi Android

Permintaan pemilik ("Rapor Menu"). Dasar: `01_mekanisme.md` §10; `ilmu/02_menu_engineering.md` §3 dan §4; `prototipe/index.html` (`#s-rapor`, `simSheet`, `rtPilih`, `rtKalender`); `desain/00_aturan_tertinggi_uiux.md` butir 54, 68, 70, 77, 79, 82, 84, 86, 87; `desain/02_motion_interaksi.md` §3.11 dan §3.18. File: `aplikasi/`.

- **Pintunya di tab Menu:** satu kartu dengan satu kalimat yang paling berguna untuk kelompok yang sedang dibuka. Tab Menu dan Rapor selalu membuka kelompok yang sama, dan posisi gulir tab Menu tetap setelah kembali.
- **Hitungannya** di `mesin/Rapor.kt`: laku bila porsinya minimal 70% dari jatah rata [S], untung besar bila untung per porsinya minimal rata-rata tertimbang kelompoknya [S]. Menu yang nyaris atau rawan pindah golongan diberi tanda.
- **Gelembung kaca** bergerak pelan, tidak bertumpuk, bisa digeser, dan bisa dihentikan. Kalau animasi dimatikan di pengaturan HP, awalnya diam. Isi yang sama selalu ada di daftar di bawahnya.
- **Rentang waktu:** bawaannya 14 hari jualan terakhir. Ada panah, pilihan siap pakai, dan kalender sendiri.
- **Kalau belum bisa dibandingkan,** alasannya ditulis dan jalannya diberikan: catat penjualan, lengkapi menu yang disebut namanya, atau pilih rentang lain. Jumlah terjual dan untungnya tetap tampil.
- **Simulasi harga:** digeser atau diketik. Yang ditampilkan harga baru, untung per porsi, dan minimal porsi supaya untungnya tetap. Tidak ada tebakan omzet.

**Keterbatasan:** resep yang diganti di tengah rentang tidak diketahui aplikasi. Modalnya memakai resep dan harga bahan yang sekarang untuk seluruh rentang; ini ditulis di "Cara membaca". `01_mekanisme.md` §10 juga meminta peringatan sebelum menu dipindah kelompok, dan itu belum dibuat.

**Kartu periksa** (`desain/04_perilaku_pengguna.md` §3): (1) pemilik, sesekali, saat menimbang harga atau isi menu. (2) Duduk, tanpa sinyal. (3) Satu jempol; bidang sentuh minimal 48 dp, termasuk gelembung terkecil. (4) Satu kalimat di kartu tab Menu sudah cukup. (5) Dua ketukan dari tab Menu ke simulasi, tanpa mengetik. (6) Kalau semua bawaan diterima, rentangnya 14 hari jualan terakhir dan angkanya apa adanya. (7) Judul golongan dan ukuran gelembung cukup; cara membacanya disembunyikan. (8) Batas, rata-rata, dan jumlah hari ditampilkan. (9) Rentang dan kelompok yang dipilih bertahan saat layar diputar. (10) Simulasi tidak mengubah harga apa pun. (11) Dilihat di 320 dp, 800 dp, gelap, huruf 200%, dan 100 menu. (12) Tidak meminta apa pun. (13) Menu yang belum lengkap langsung membuka lembarnya. (14) Bukti di `ilmu/02_menu_engineering.md`; yang [D] ada di "Menunggu keputusan pemilik".

**Belum diperiksa:** HP sungguhan (kelancaran gerakan gelembung), TalkBack, dan papan ketik asli.

### 24 Des 2026: rincian per bahan

Permintaan pemilik ("Ya, lanjut rincian"). Dasar: `01_mekanisme.md` §2, §3, §8, §9; `prototipe/index.html` (`#s-detail`, `caraBtn`); `desain/00_aturan_tertinggi_uiux.md` butir 48, 64, 77–80, 84, 86. File: `aplikasi/`.

- **Dibuka dari Beranda:** kartu bahan, daftar bahan lainnya, dan daftar "Belum bisa dibandingkan" bisa diketuk. Setelah kembali, posisi gulir Beranda tetap.
- **Isi:** rupiah yang hilang, dua bilah seharusnya dan sebenarnya, bagian yang belum jelas, yang sudah jelas, dan yang dipakai sendiri. "Lihat cara menghitungnya" membuka hitungan langkah demi langkah, termasuk porsi dan takaran tiap menu.
- **Kemungkinan sebab:** aturannya di `mesin/Sebab.kt`, paling banyak tiga, tentang bahan dan catatan, tidak tentang orang. Sebab yang bisa dibetulkan punya tombolnya.
- **Catatan yang terlupa masuk ke laporan yang sama:** belanja atau bahan terbuang yang ditambahkan dari rincian memakai waktu hitungan stoknya, bukan waktu sekarang. Ini mengurangi keterbatasan di entri sebelumnya; dari tab Catat, waktunya tetap saat dicatat.
- **Catatan yang dihitung:** belanja dan bahan terbuang bisa dibetulkan, dihapus, dan diurungkan dari rincian.
- **Data contoh** hanya bisa dibaca.

**Kartu periksa** (`desain/04_perilaku_pengguna.md` §3): (1) pemilik, setelah laporan keluar. (2) Duduk atau berdiri, tanpa sinyal. (3) Satu jempol; semua bidang sentuh minimal 48 dp. (4) Rupiah dan status terbaca sekali lirik. (5) Satu ketukan dari Beranda; mencatat bahan basi yang terlupa tiga ketukan tanpa mengetik bila jumlahnya satu kemasan. (6) Kalau tidak dibetulkan, angkanya tetap apa adanya dan sebabnya ditulis sebagai kemungkinan. (7) Judul, angka, dan tombol cukup; rumus disembunyikan. (8) Catatan, porsi, dan takaran ditampilkan. (9) Isian yang tertutup bisa dibuka lagi. (10) Semua perubahan bisa diurungkan. (11) Dilihat di 320 dp, gelap, dan huruf 200%. (12) Tidak meminta apa pun. (13) Posisi gulir Beranda tetap. (14) Sebab dari `01_mekanisme.md` §8; urutan dan batasnya masih [D].

**Belum diperiksa:** HP sungguhan, TalkBack, dan papan ketik asli.

### 24 Des 2026: laporan dihitung dari data pengguna

Permintaan pemilik ("Ya, hubungkan"). Dasar: `01_mekanisme.md` §2 (rumus, cut-off, cakupan), §3 (kalibrasi 4 periode), §7, §8; `prototipe/index.html` (`hasilBaru`, `laporanBaru`, `kosongRender`); `desain/00_aturan_tertinggi_uiux.md` butir 76, 78, 84–87. File: `aplikasi/`.

- **Hitung stok:** daftarnya mengikuti bahan di resep pengguna. Hitungan yang dikirim disimpan bersama isi kemasan dan harganya, supaya hitungan lama tidak berubah saat kemasannya diganti. Yang kosong tidak dianggap 0. Riwayatnya bisa dibuka, dibetulkan, dihapus, dan diurungkan.
- **Batas penjualan:** sebelum dikirim, pengguna memastikan penjualan sampai hari mana yang sudah mengurangi stok. Batas yang sama dengan hitungan terakhir berarti membetulkan hitungan itu.
- **Laporan:** dibandingkan dari hitungan ke hitungan. Belanja, makan karyawan, promo, dan bahan terbuang ikut dihitung; menu yang terbuang diurai lewat resepnya. Bahan yang belum bisa dibandingkan tetap tampil dengan alasannya (belum dihitung dua kali, stok bertambah, belum ada penjualannya, satuan beda, harga kosong).
- **Keterangan sebelum angka dibaca:** hari tanpa catatan penjualan, menu terjual tanpa resep, resep yang masih contoh, dan total yang dibagi rata (perkiraan). Masing-masing punya tombol untuk membetulkannya, kecuali yang dibagi rata.
- **Kalibrasi:** tidak ada status "Selisih besar" pada empat laporan pertama. Cakupan ikut menghitung bahan yang tidak dibandingkan, dinilai dari belanja atau resepnya, mana yang lebih besar (perkiraan).
- **Menu yang dihapus** tetapi pernah terjual hanya diarsipkan, supaya laporannya tetap benar.
- **Basis data versi 4:** tabel `hitungan`, `hitungan_isi`, dan kolom `menu.arsip`. Kenaikan dari versi 1, 2, dan 3 diuji.

**Keterbatasan:** belanja dan bahan terbuang masuk periode menurut jam dicatat, bukan jam kejadian. Belanja yang dicatat setelah stok dihitung akan terbaca sebagai belanja periode berikutnya.

**Kartu periksa** (`desain/04_perilaku_pengguna.md` §3): (1) pemilik; pertama kali dan rutin mingguan. (2) Di dapur atau dekat kulkas, tanpa sinyal. (3) Tombol utama di bawah, satu jempol. (4) Angka hilang dan rentang tanggalnya terbaca sekali lirik. (5) Mengirim hitungan tetap satu ketukan; batas penjualan sudah terpilih. (6) Kalau semua bawaan diterima, hasilnya jujur: yang kosong tidak menjadi 0 dan yang belum bisa dihitung disebut. (7) Judul dan angka cukup; data contoh diberi tulisan. (8) Bahan, kemasan, dan jadwal berikutnya ditampilkan. (9) Isian hitungan tersimpan per bahan. (10) Hitungan lama bisa dibetulkan, dihapus, dan diurungkan. (11) Tanpa server; dilihat di 320 dp dan huruf 200%. (12) Tidak meminta akun atau izin. (13) Tombol Hitung stok di Beranda membuka bahan yang belum terisi. (14) Bukti di §2 dokumen itu; angka [D] ada di "Menunggu keputusan pemilik".

**Belum diperiksa:** HP sungguhan, TalkBack, dan papan ketik asli.

### 24 Des 2026: Penjualan di aplikasi Android

Permintaan pemilik ("Ya, lanjut Penjualan"). Dasar: `prototipe/index.html` (layar ketik per menu, `jualCatat`), `01_mekanisme.md` §2 (cut-off) dan §5 ("Tanpa kasir"), `desain/00_aturan_tertinggi_uiux.md` butir 61, 62, 65, 66, 86, 87. File: `aplikasi/`.

- **Rekap per menu:** ketik porsinya atau pakai − dan +. Kosong berarti tidak tahu; 0 berarti memang tidak terjual. Total porsi dan perkiraan rupiahnya terlihat di atas tombol Simpan, supaya bisa dibandingkan dengan uang di kasir. Rupiah tidak ditampilkan bila ada menu terjual yang harganya kosong.
- **Tanggal:** hari ini, kemarin, total seminggu, atau hari lain dalam seminggu terakhir.
- **Satu tanggal tidak pernah terhitung dua kali:** tanggal yang persis sama bisa diganti atau ditambahkan (untuk dua shift); total seminggu yang menimpa catatan harian hanya bisa mengganti.
- **Isian yang ditunda tidak hilang,** juga bila aplikasinya ditutup, dan tanggalnya tetap yang asli.
- **Penyimpanan:** basis data HP naik ke versi 3. Nama dan harga jual ikut disimpan, jadi catatan lama tidak berubah saat menunya diubah atau dihapus. Resepnya belum ikut disimpan; perlu diputuskan saat laporan dihubungkan.
- **Perlu disetujui pemilik ([D]):** sebelum jam 04.00 pilihan awalnya kemarin; di atas 9.999 porsi per menu ditanya ulang; 20 menu per halaman.
- **Diuji:** ditunda lalu dilanjutkan, simpan, ganti, tambahkan, ubah, hapus, urungkan, menu yang sudah dihapus, dan kenaikan basis data dari versi 2. Potret layar dilihat di 320 dan 360 dp, terang dan gelap, huruf 200%, dan 100 menu. HP sungguhan, TalkBack, dan papan ketik asli belum.
- **Kartu periksa** (`desain/04_perilaku_pengguna.md` §3):
  1. Pemilik atau kasir; sekali sehari setelah tutup, atau sekali seminggu.
  2. Malam, lelah, sambil melihat rekap kasir; bisa tanpa sinyal.
  3. Tombol Simpan di bawah; − dan + di sisi kanan dekat jempol.
  4. Yang dilihat sekilas: tanggal, jumlah, total porsi.
  5. Dua ketukan untuk mulai, satu ketikan per menu, satu ketukan simpan; tombol "berikutnya" di papan ketik pindah ke menu berikut.
  6. Boleh hanya menu yang diketahui; layar meminta tidak menebak.
  7. Tombolnya menyebut akibatnya, dan yang kurang disebut di atasnya.
  8. Tanggal yang sudah tercatat diberitahukan sebelum mengetik.
  9. Setiap angka langsung tersimpan sebagai isian.
  10. Simpan, kosongkan, dan hapus bisa diurungkan; mengurungkan simpan mengembalikan angkanya.
  11. Tanpa sinyal tetap jalan; huruf 200% menumpuk nama dan jumlahnya.
  12. Tidak meminta akun, izin, atau uang.
  13. Daftar menunya dari tab Menu; menu baru bisa ditambah di tempat.
  14. Bukti: §2 dokumen itu dan `01_mekanisme.md` §5. Dugaan: batas jam 04.00 dan 9.999 porsi.

### 24 Des 2026: layar Menu dan resep di aplikasi Android

Permintaan pemilik ("Ya, lanjut Menu"). Dasar: `prototipe/index.html` bagian Menu dan resep, `01_mekanisme.md` §4 dan bagian Rapor Menu, `desain/00_aturan_tertinggi_uiux.md` butir 61, 62, 65, 66, 72, 79, 86, 87. File: `aplikasi/`.

- **Menu:** daftar per kelompok dengan harga jual, modal, dan persen modal; rincian untung per porsi dan asal modalnya; tambah, ubah nama atau kelompok, dan hapus. Nama yang sama ditolak tanpa membedakan huruf besar.
- **Resep:** takaran per porsi bisa diketik, langsung tersimpan, dan modalnya langsung terlihat. Bahan yang pernah dipakai cukup diketuk sekali.
- **Harga bahan:** satu harga untuk semua resep, ditulis seperti di nota. Isi kemasan di bawah 100 gram/ml dan harga di bawah Rp500 dijawab dengan usul.
- **Modal tidak ditampilkan bila ada harga yang kosong,** supaya tidak terlihat lebih murah dari sebenarnya.
- **Terhubung dengan Catat:** belanja baru memperbarui modal, dan pilihan bahan atau menu di Catat memakai daftar milik pengguna.
- **Penyimpanan:** basis data HP naik ke versi 2 (`BasisData.kt`) tanpa menghapus catatan lama; ada tesnya.
- **Diuji:** menu baru sampai modalnya muncul, urungkan, hapus, hapus contoh, kenaikan basis data, dan hitungan modal. Potret layar dilihat di 320 dan 360 dp, terang dan gelap, huruf sampai 200%. Daftar 100 menu bisa dicari. HP sungguhan, TalkBack, dan papan ketik asli belum.
- **Kartu periksa** (`desain/04_perilaku_pengguna.md` §3):
  1. Pemilik; mengisi sekali di awal, lalu sesekali saat harga atau menu berubah.
  2. Duduk dengan nota atau di depan bar; bisa tanpa sinyal.
  3. Tombol simpan dan tambah ada di bawah; satu jempol cukup.
  4. Yang dilihat sekilas: harga jual, modal, persen.
  5. Ubah harga jual: 2 ketukan dan satu ketikan. Resep 4 bahan yang sudah ada: 2 ketukan dan 1 ketikan per bahan.
  6. Takaran dan harga boleh kosong; modalnya baru muncul setelah lengkap, jadi hasilnya tetap jujur.
  7. Tombolnya menyebut akibatnya, dan yang kurang disebut di atasnya.
  8. Bahan, kemasan, dan harga terakhir diingat aplikasi.
  9. Setiap takaran langsung tersimpan; lembar yang tertutup bisa dibuka lagi selama pesannya tampil.
  10. Simpan, ubah, dan hapus bisa diurungkan sekitar 10 detik.
  11. Tanpa sinyal tetap jalan; pada huruf 200% harga pindah ke bawah nama.
  12. Tidak meminta akun, izin, atau uang.
  13. Harga dari belanja masuk sendiri, jadi tidak perlu diketik dua kali.
  14. Bukti: §2 dokumen itu dan `01_mekanisme.md`. Dugaan: ambang harga dan isi kemasan, langkah + dan −.

### 24 Des 2026: layar Catat di aplikasi Android

Permintaan pemilik ("Ya, lanjut Catat"). Dasar: `prototipe/index.html` bagian Catat, `01_mekanisme.md` §6, `desain/00_aturan_tertinggi_uiux.md` butir 61–63, 66, 72, 78, 86, 87. File: `aplikasi/`.

- **Belanja cepat:** pilih bahan, jumlah, dan total di nota yang sudah terisi dari harga terakhir. "Catat belanja" di Beranda langsung membuka lembarnya.
- **Terbuang atau dipakai sendiri:** enam sebab dan "Simpan, lalu catat lagi". Basi, tumpah, dan gagal dipisahkan dari makan karyawan, promo, dan tester, sesuai mekanisme.
- **Daftar:** Hari ini, Belanja, Terbuang; ketuk untuk mengubah, hapus bisa diurungkan.
- **Harga janggal:** 3 kali lipat atau sepertiga harga lama ditanya ulang dengan usul angka, misalnya "Maksudnya Rp215.000?". Naik lebih dari 10% diberi tahu. Ambangnya [D].
- **Penyimpanan:** SQLite bawaan Android (`BukuCatatan.kt`), tanpa pustaka baru; waktu disimpan sebagai UTC. Harga terakhir hanya dibandingkan bila satuannya sama.
- **Batas:** catatan belum mengubah laporan di Beranda. Pilihan bahan dan harga awalnya masih contoh sampai pemakai mencatat belanjanya sendiri.
- **Data contoh:** harga es krim vanila di laporan contoh disamakan menjadi Rp95.000, sama dengan prototipe; selisih contohnya tetap nol.
- **Diuji:** simpan, urungkan, hapus, isian yang tertutup sebelum disimpan, basis data yang ditutup lalu dibuka lagi, dan total yang kurang nol. Potret layar dilihat di 320 dan 360 dp, terang dan gelap, huruf sampai 200%. Belum di HP sungguhan, dengan TalkBack, atau dengan papan ketik asli.
- **Kartu periksa** (`desain/04_perilaku_pengguna.md` §3):
  1. Pemilik atau kepala cabang, sering kali yang ke-50 kali.
  2. Berdiri di dapur atau baru pulang belanja, bisa tanpa sinyal; semuanya berjalan di HP.
  3. Lembar terbuka dari bawah dan tombol simpan tetap di bawah, jadi cukup satu jempol.
  4. Yang dilihat sekilas: nama bahan, jumlah, total pada tombol simpan.
  5. Belanja dari Beranda dengan harga dan jumlah bawaan: 3 ketukan tanpa mengetik. Terbuang dari tab Catat: 3 ketukan.
  6. Isian bawaannya 1 kemasan dan harga terakhir; bahannya wajib dipilih, jadi tidak ada catatan yang tersimpan tanpa sengaja.
  7. Tombol simpan menyebut totalnya, dan kalimat di atasnya menyebut satu hal yang masih kurang.
  8. Harga terakhir dan bahan yang terakhir dipakai diingat aplikasi.
  9. Isian bertahan saat HP diputar; lembar yang tertutup bisa dibuka lagi lewat "Buka lagi" selama pesannya tampil. Setelah itu isian yang belum disimpan hilang.
  10. Simpan, ubah, dan hapus bisa diurungkan selama pesannya tampil; sesudahnya masih bisa diubah atau dihapus dari daftar.
  11. Tanpa sinyal tetap jalan. Pada huruf 200% pilihan ditumpuk dan kepala lembar ikut tergulir.
  12. Tidak meminta akun, izin, atau uang.
  13. Jalan pintas di Beranda, bahan terakhir di depan, dan catat beruntun tanpa menutup lembar.
  14. Bukti: §2 dokumen itu. Dugaan: batas 8 bahan, ambang harga, dan urutan pilihan.

### 24 Des 2026: desain prototipe mulai dipindahkan ke aplikasi Android

Permintaan pemilik. Dasar: `prototipe/index.html`, `desain/00_aturan_tertinggi_uiux.md` butir 59–87, `02_motion_interaksi.md`, `kebijakan/google_play.md` UIX-1 sampai UIX-8. File: `aplikasi/`.

- **Beranda:** kepala Madu yang mengecil saat digulir, sapaan menurut jam HP, dan jalan pintas Hitung stok dan Catat belanja. Menu bar memakai ikon pilihan D dengan penanda yang bergeser.
- **Hitung stok:** kartu utama, bahan per tempat, riwayat bergaris tegak, isi jumlah satu bahan per layar, pilih bahan, "Di tempat lain", daftar sebelum kirim, dan layar selesai.
- **Mesin:** membaca angka dengan koma atau titik, pecahan seperempatan, jumlah janggal (lebih dari 3 kali hitungan lalu [D]), dan waktu menurut zona HP. Ada tesnya.
- **Font Inter** (Google Fonts, SIL OFL 1.1, diunduh 24 Des 2026 dengan izin pemilik) disertakan sebagai satu berkas variabel, 877 KB; lisensinya di `aplikasi/app/src/main/assets/lisensi/`.
- **Diuji:** alur dari Beranda sampai terkirim, isian bukan angka, dan hitungan yang dilanjutkan setelah ditutup. Potret layar dilihat di 320, 360, dan 800 dp, terang dan gelap, huruf sampai 200%. Belum di HP sungguhan, dengan TalkBack, atau dengan papan ketik asli.
- **Kartu periksa** (`desain/04_perilaku_pengguna.md` §3), untuk Hitung stok:
  1. Pemilik; bisa pertama kali atau ke-50 kali. Tampilan karyawan lewat link belum dibuat.
  2. Berdiri di depan kulkas atau rak, bisa tanpa sinyal; semuanya berjalan di HP.
  3. Alat hitung dan Lanjut ada di sepertiga bawah layar, jadi cukup satu jempol.
  4. Yang dilihat sekilas: nama bahan, angka, kemasan.
  5. Jalur tersering per bahan: ketik angka lalu "berikutnya", 1 sentuhan dan 1–3 ketikan. "Hitung stok" dari Beranda 1 ketukan.
  6. Bahan yang dilewati tetap "Belum dihitung", tidak pernah menjadi 0.
  7. Tombolnya menyebut akibatnya: "Lewati dulu", "Lanjut", "Selesai".
  8. Kemajuan, tempat, dan kemasan selalu terlihat; stok yang tersebar dijumlahkan aplikasi.
  9. Setiap angka langsung tersimpan di HP; "Lanjutkan hitungan" kembali ke bahan pertama yang kosong.
  10. "Stoknya habis" dan "Mulai dari awal" bisa diurungkan; semua angka bisa dibetulkan sebelum dikirim.
  11. Tanpa sinyal tetap jalan. Huruf 200% diperiksa di 320 dp; layar isi perlu digulir.
  12. Tidak meminta akun, izin, atau uang.
  13. Papan ketik tetap terbuka saat pindah bahan, dan bahan mana pun bisa dipilih langsung.
  14. Bukti: §2 dokumen itu. Dugaan: batas 3 kali, perkiraan 7 menit untuk 15 bahan.

### 24 Des 2026: paywall lembar singkat dipasang di prototipe

Pemilik memilih gabungan templat 4 (Lembar singkat) dan 2 (Bandingkan). Dasar: `riset/referensi_paywall.md` (lokal), `kebijakan/google_play.md` BYR-3 sampai BYR-7. File: `prototipe/index.html`, `skills/harga-paywall/SKILL.md`.

- Layar penuh "Coba Pro" yang lama dihapus. Paywall sekarang lembar dari bawah sesuai fitur yang diketuk; tabel Gratis dan Pro terbuka di lembar yang sama.
- Sesudah "Coba Pro gratis 14 hari", pengguna langsung sampai ke fitur yang tadi diketuk.
- Dibetulkan juga: galat pemilih jam saat lembarnya ditutup ketika roda masih bergulir.
- Uji tanpa galat. Dilihat di 390 (terang), 360 (gelap), dan 320×640 (terang). HP sungguhan dan huruf 200% belum.
- Kartu periksa perilaku, ringkas: pemilik yang sedang bekerja; 1 ketukan untuk menutup, 1 untuk mencoba; tidak membaca pun tetap benar karena harga dan nominal ada di dekat tombol; salah tekan aman karena masa coba tidak menagih; bukti dari riset templat, belum dari pengguna.
- Paywall di aplikasi Android tetap menunggu perintah pemilik.

### 24 Des 2026: temuan simulasi A, B, dan C diperbaiki di prototipe

Pemilik: "Ya, perbaiki". File: `prototipe/index.html`, aturan butir 87. Dasar: `riset/simulasi_a.md`, `simulasi_b.md`, `simulasi_c.md` (lokal).

- **Angka yang salah atau hilang:** resep per menu; pembacaan rekap tempel; tebakan menu yang belum dicek ditahan; "Ganti kolom" setelah impor; usul untuk isi kemasan dan harga; penjualan per tanggal; kartu WA mengikuti periode; ketukan ganda antar layar; laporan pertama setelah hitungan kedua; stok awal bisa dibetulkan.
- **Yang tadinya belum ada:** harga jual di lembar menu, ubah nama dan hapus menu, bahan sesuai usaha sendiri, satuan "ikat" dan tulis sendiri, kolom cari dan loncat bahan saat menghitung, Rapor Menu per kelompok, Versi Tim tanpa rupiah, ekspor data, ubah nama usaha, status di halaman link hitung, pilihan per bahan saat ada dua hitungan, dan cabang yang ditutup tetap punya laporan.
- **Bug lain yang ditemukan saat uji:** catatan yang dihapus bisa tidak jadi terhapus bila layar berganti di tengah animasi; lembar yang dibuka tepat setelah lembar lain ditutup bisa hilang. Keduanya sudah dibetulkan.
- **Uji:** 15 uji lama dan 4 uji baru di Edge tanpa layar, tanpa galat. Tangkapan layar yang disentuh dilihat di 320 dan 360 (terang) serta 360 (gelap). Lebar 390, 412, dan 430 tidak dilihat ulang untuk layar baru; HP sungguhan dan huruf 200% juga belum.
- **Belum selesai:** empat temuan simulasi B menunggu keputusan pemilik (lihat di atas); isi kemasan memakai usul, bukan pilihan satuan; telur per kg belum bisa; lima jenis roti sisa masih dicatat satu per satu, hanya tanpa menutup lembar.
- **[D] (perlu disetujui pemilik):** ambang di butir 87, isi Versi Tim, dan isi file Ekspor data.

Kartu periksa perilaku (`desain/04_perilaku_pengguna.md` §3), ringkas: (1) pemilik baru, pemilik lama, kepala cabang, karyawan; (2) berdiri di dapur dan gudang; (3) usul angka dan tombol simpan tetap di jangkauan jempol; (4) satu pesan pendek per isian; (5) membetulkan angka janggal 1 ketukan, loncat ke bahan 2 ketukan, catat terbuang berikutnya 2 ketukan lebih sedikit; (6) melewati cek menu tidak lagi menghasilkan angka palsu; (7) alasan ditulis di baris yang bermasalah; (8) angka Jumat lalu tampil saat memilih hitungan; (9) isian karyawan tersimpan dan halaman link menyebut kemajuannya; (10) hapus, ubah nama, ganti jenis usaha, dan tutup cabang bisa diurungkan; (11) tanpa sinyal: diminta membiarkan halaman terbuka, perilaku setelah ditutup belum ada bukti; (12) tidak ada permintaan akun baru; (13) "Simpan, lalu catat lagi" dan kolom cari; (14) bukti dari tiga simulasi, belum dari pengguna sungguhan.

### 24 Des 2026: simulasi toko roti, resto, dan pemilik yang ragu (35 temuan, belum diperbaiki)

Ketiga simulasi pengguna sudah selesai. Laporan lengkap (lokal): `riset/simulasi_a.md`, `simulasi_b.md`, `simulasi_c.md`, `audit_jempol.md`, `audit_lebar.md`.

Yang tinggi: harga jual tidak punya isian (Rapor Menu membutuhkannya); tebakan menu yang belum dicek tetap dihitung; salah pilih kolom tidak bisa dibetulkan; ketuk dua kali melewati satu layar persiapan; angka rupiah di rekap dibaca sebagai porsi; isi kemasan "25" (maksudnya kg) menghasilkan modal yang salah tanpa peringatan.

Yang sedang: pembacaan rekap tempel, daftar panjang tanpa cari, Rapor Menu hanya untuk satu kelompok, menu tidak bisa diganti nama atau dihapus, roti sisa dicatat satu per satu tanpa harga, ekspor data, tombol akun yang tampil sebelum masuk, dan tanda masa coba selesai.

### 24 Des 2026: simulasi kedai kopi dan warung (29 temuan, belum diperbaiki)

Diuji di prototipe versi hari ini. Yang tinggi:
1. Kartu WA memakai judul dan total minggu ini, tetapi daftarnya mengikuti periode yang dipilih.
2. Ganti menu memindahkan takaran ke menu lain; resep harus disimpan per menu.
3. Pengguna baru: tab Menu selalu membuka resep yang sama; Tambah menu tidak menanyakan nama.
4. Memilih ulang jenis usaha yang sama mengosongkan penjualan.
5. Ketukan ganda pada "Selesai" langsung mengirim hitungan yang belum lengkap.
6. Belanja dan terbuang menampilkan bahan kedai kopi untuk warung.
7. Tempel rekap: baris total dan omzet menjadi menu.
8. Tempel rekap: menu yang didahului tanggal hilang.
9. Laporan pertama tidak muncul setelah hitungan kedua (bisa jadi batas prototipe).

Yang sedang: desimal tidak tampil di angka besar Hitung, 1.500 kg tidak ditanyakan, harga per gram yang janggal tidak diperingatkan, satuan "ikat" belum ada, Penjualan hari kedua menimpa hari pertama, dan stok awal tidak bisa dibetulkan.

Riset templat paywall ditambah di `riset/referensi_paywall.md` (lokal); lima templat menunggu pilihan pemilik.

### 24 Des 2026: temuan jempol, periode laporan, elemen modern, garis riwayat, latar kepala

- Audit jempol (20 temuan): semuanya ditangani di prototipe, kecuali yang hanya bisa dikerjakan di Android (gestur kembali, `imePadding`) dan "Kirim ke WA" yang tetap di bawah Beranda. Aturan: butir 86.
- Simulasi pemilik banyak cabang (28 temuan): sudah dibetulkan angka yang ikut ke bahan berikutnya, hitungan bocor antar cabang, simpan ganda, ajakan bayar di kepala cabang, persen di pilihan cabang, nama cabang di Belanja dan lonceng, ganti cabang tetap di layar yang sama.
- **Belum dibetulkan dari simulasi itu:** menutup cabang merusak riwayat pindah bahan (cabang harus dirujuk dengan ID dan ditandai ditutup), catatan bahan datang dari kepala cabang tidak tersimpan, satu angka janggal tidak bisa dibetulkan saat menyetujui, status link hitung yang dibuka lagi, dan temuan kecil lain.
- Baru: periode laporan di Beranda (butir 81), penanda gulir dan pemilih jam sendiri (82), garis riwayat di empat daftar (83), jarak tombol (84), latar kepala Madu, dipilih pemilik (85).
- Skill baru: `skills/agen/audit-jempol-dan-simulasi/SKILL.md`.
- Belum dicoba di HP sungguhan. Simulasi kedai kopi/warung dan toko roti/resto belum dijalankan ulang.

### 24 Des 2026: kepala Beranda, cara hitung, riwayat, perilaku pengguna

- **Kepala Beranda** dirancang ulang mengikuti contoh pemilik: profil, sapaan menurut jam HP, lonceng, angka utama, ganti cabang, dan dua aksi dalam satu bidang jingga yang mengecil saat digulir (butir 76). Bilah status tiruan ditambahkan di prototipe.
- **Audit lebar layar** selesai: 21 temuan, sebagian besar perbaikannya sudah dipasang (butir 80). Belum: grafik batang mendatar untuk huruf besar, dan uji huruf 200% ulang.
- Cara menghitung pindah ke lembar dengan susunan per langkah, di rincian bahan dan Beranda (butir 77).
- Riwayat perubahan memakai garis waktu (butir 78); catatan informasi tidak lagi dibungkus kartu (butir 79).
- Riset perilaku pengguna selesai: `desain/04_perilaku_pengguna.md` dan `skills/agen/riset-perilaku-pengguna/`. Kartu periksanya menjadi aturan pertama untuk semua agen (`AGENTS.md` §0 butir 8). Sepuluh celah di §4 dokumen itu belum diperbaiki.
- Audit jangkauan jempol selesai: 20 temuan, belum diperbaiki. Dua yang menghambat: layar tergulir saat isian wajib kosong di Setup 1, dan tombol "Ubah" di Perlu dicocokkan tidak bereaksi. Simulasi beberapa jenis pemilik usaha dijalankan satu per satu; perbaikan digabung sesudahnya.

### 24 Des 2026: waktu, proses tombol, bilah atas, layar sempit, gelembung, rentang waktu, efek aksi

Semua di `prototipe/index.html`; belum ada yang dipindahkan ke aplikasi Android. Aturannya butir 61–75 di `desain/00_aturan_tertinggi_uiux.md`.

- Jam mengikuti zona waktu HP (WIB, WITA, WIT, atau GMT±n) tanpa izin lokasi.
- Tombol yang menunggu hasil menampilkan proses; tombol yang belum siap menyebut yang kurang. Pilihan di persiapan tidak lagi terisi sejak awal.
- Bilah atas sub halaman menempel dan judulnya sejajar dengan ikon kembali. Semua daftar diuji dengan 100 baris.
- Layar 320 dan 360 diperbaiki: harga, satuan, dan tombol tidak pecah baris; nama di atas isian.
- Gelembung bergerak sejak awal dengan tombol "Hentikan gerakan"; tetap kaca, tepi halus, tanpa bayangan.
- Rapor Menu: rentang waktu siap pakai dan kalender. Kurang dari 14 hari tidak dikelompokkan.
- Efek hapus, tambah, setujui, kirim, dan salah isi, dengan bunyi buatan sendiri. Sakelar Suara dan Getaran di Lainnya. Riset: `desain/03_gerak_aksi_dan_suara.md`, skill `skills/agen/riset-gerak-dan-suara/`.
- Ikon menu bar: pemilik memilih set D (garis dengan aksen). Ikon Hitung diganti toples berisi; versi kotak bisa dicoba di panel. Titik penanda dihapus; logo sebagai ikon tengah dicoba lalu ditolak (butir 71).
- Gambar perkenalan diganti grafik dua garis di papan (`desain/gambar/hero-dua-garis.webp`), lebarnya mengikuti layar dengan jarak tepi tetap (butir 74).
- Suara hapus final: usapan pelan (pilihan pemilik).
- Bahan hilang turun = hijau, naik = merah (keputusan pemilik).
- Isian angka: semua jumlah bisa diketik dengan papan angka, sakelar pindah ke kanan, satuan g dan L ditulis gram dan liter (butir 72–75). Contoh di aplikasi Android ikut memakai "liter".
- Belum dicek: bunyi dan getar di HP sungguhan.
- Menunggu keputusan pemilik [D]: bawaan suara aktif, lama gerak hapus dan tambah, dan ikon Hitung (toples atau kotak).

### 24 Des 2026: isian kode enam kotak

- Kode masuk di prototipe memakai enam kotak dengan satu isian asli dan tombol "Tempel kode" (butir 60 di `desain/00_aturan_tertinggi_uiux.md`). Belum dibuat di aplikasi Android.
- `server/email/uji-masuk.html` hanya ada di komputer pemilik, untuk menguji kode sungguhan.

### 23 Des 2026: logo final dan ilustrasi layar kosong

- Logo lengkap final dari pemilik dijiplak menjadi vektor (`desain/logo/kloply-logo-lengkap*.svg`), lalu dipasang di 8 email, layar pembuka, dan layar masuk prototipe. Belum dipasang di aplikasi Android.
- Sembilan ilustrasi dari pemilik disimpan di `desain/gambar/kosong/` dan dipasang di prototipe.
- Dua domain gratis dibandingkan di `server/email/README.md`. Pemilik memilih `kloply.cloud`, sudah terdaftar di Hostinger.

### 23 Des 2026: templat email dan rencana SMTP

- Skill baru `skills/agen/templat-email/`, disusun dari skill email Resend (MIT) dan pedoman Gmail.
- Delapan email dari satu rangka di `server/email/`, rata tengah dan bergaya aplikasi dengan logo (permintaan pemilik). Diperiksa di Edge; belum dikirim sungguhan.
- Langkah SMTP (Resend) ditulis. Menunggu pemilik membeli domain dan membuat akun Resend.

### 23 Des 2026: cara masuk Google dan email

- Prototipe: kolom masuk hanya menerima email; tautan "Daftar" kini menjelaskan bahwa akun dibuat saat kode cocok.
- Daftar pengaturan masuk ditulis di `server/usaha/README.md`. Belum ada yang diatur di Supabase atau Google Cloud.

### 23 Des 2026: database terpasang di Supabase

- Pemilik memilih membuat proyek baru; proyek lama tidak bisa dijangkau konektor dan tidak dipakai.
- `001_usaha` terpasang; hak akses dan pemeriksa keamanan Supabase sudah dicek (`server/usaha/README.md`). Belum ada data, cara masuk belum diatur, relay belum dipasang.

### 23 Des 2026: nama Kloply dan kepala cabang

- Nama diganti di aplikasi (ID paket `app.kloply`), prototipe, dokumen, dan nama berkas logo.
- Kepala cabang memakai HP dan akun sendiri. Prototipe: undangan, menerima undangan, tampilan kepala cabang, mengeluarkan, menutup cabang, hapus akun (panel "Masuk sebagai (uji)").
- Database bersama di `server/usaha/`, diuji `.github/workflows/usaha.yml`. Dipasang kemudian, lihat entri di atas.
- Cadangan Google Drive diganti cadangan di server bagi yang punya akun.

### 23 Des 2026: ilustrasi layar kosong dan konsep banyak cabang

- Prototipe: 9 tempat ilustrasi memakai bentuk pengganti; layar Semua cabang, Atur cabang, ganti cabang, dan Pindah bahan (panel "Jumlah cabang (uji)").
- Petunjuk "Mungkin ada bahan yang pindah" dari pola lebih dan kurang antar cabang.
- Diuji di browser pada lebar 320 dan 430; dilihat di 360 terang dan gelap. Belum dicoba di HP.
- File: `desain/04_banyak_cabang.md` (baru), aturan butir 57–58, `01_visual_warna.md` §6.10, glosarium no. 173; lokal: `riset/banyak_cabang.md`, `riset/prompt_ilustrasi_kosong.md`.

### 23 Des 2026: sisa temuan audit di prototipe

- Beranda punya lima keadaan laporan: biasa, ada yang kurang, semua pas, laporan pertama, laporan kedua. Bisa dicoba lewat panel "Keadaan laporan (uji)".
- Rapor Menu dan simulasi: menu rugi, belum terjual, kurang dari 3 menu, dan semua sama.
- Belanja dan catatan: total kosong ditolak, angka janggal ditanyakan, pecahan kemasan, bahan lainnya.
- Hitung: stok di tempat lain, link aktif bisa dibatalkan, link tidak berlaku, dua hitungan untuk satu link, dan pilihan 15 bahan setelah masa coba.
- Diuji di browser pada lebar 320, 360, dan 430 tanpa luapan atau galat. Belum dicoba di HP.
- File: `prototipe/index.html`, `desain/03_audit_bagaimana_jika.md`, `desain/00_aturan_tertinggi_uiux.md`.

### 23 Des 2026: jalur input pengguna baru di prototipe

- Setup 2 punya enam cara catat; tiap cara punya layarnya sendiri: file, ketik per menu, tempel catatan, foto, atau langsung hitung stok. Tombol "Nanti" ada di setiap langkah.
- Resep mengikuti menu yang dipilih; menu tanpa resep ditulis "Belum ada resep". Bakeri bisa per adonan.
- Hitung: yang belum dihitung bukan 0, isian tersimpan, dan daftar di layar kirim bisa diketuk.
- Beranda pengguna baru menampilkan apa yang kurang, bukan angka contoh.
- Diuji di browser: enam cara input, lima jenis usaha, lebar 320–430. Belum diuji dengan file sungguhan atau di HP.
- File: `prototipe/index.html`, `desain/03_audit_bagaimana_jika.md`, `desain/00_aturan_tertinggi_uiux.md`, `skills/ux-interaksi/SKILL.md`, `AGENTS.md`.

**23 Des 2026 (lanjutan): balon kaca, slider, istilah, dan audit bagaimana-jika**
- **Isi:** Rapor Menu menjadi balon kaca satu area yang bergerak dan memantul; slider baru yang mengalir; istilah kaku diganti ("di perbatasan", "hitung buta", dan lainnya).
- **Aturan:** butir 54 di `desain/00_aturan_tertinggi_uiux.md`, `desain/02_motion_interaksi.md` §3.18, `bahasa/00_panduan_gaya.md`, skill `ux-interaksi` dan `ui-visual`.
- **Skill baru:** `skills/agen/audit-bagaimana-jika`. Hasil auditnya di `desain/03_audit_bagaimana_jika.md`: 55 kondisi, 35 temuan, 12 aturan usulan [D]. Belum ada temuan yang diperbaiki, dan balon yang baru belum ikut diaudit.
- **Status:** baru di prototipe; belum ada di aplikasi Android.

**23 Des 2026 (lanjutan): gerakan, ikon berlebihan, tombol Google, dan gaya peta**
- **Isi:** gerakan dipasang di sakelar, segmen, navbar, buka-tutup, sheet, dan kartu gulir; ikon yang mengulang teks dihapus; tombol Google pindah ke bawah email; empat gaya peta Rapor dalam satu kartu.
- **Aturan:** butir 50–55 di `desain/00_aturan_tertinggi_uiux.md`, `desain/02_motion_interaksi.md` §3.18.
- **Cek:** gerakan diukur per langkah di browser; 25 layar tidak meluber di 320 dan 430; nama menu tidak bertumpuk di 320–430 pada semua gaya dan kedua periode.
- **Status:** baru di prototipe. Belum ada di aplikasi Android dan belum dicoba di HP sungguhan.

**23 Des 2026 (lanjutan): rancangan kontrol jingga dan tabel paket**
- **Isi:** sakelar di Pengaturan, pilihan aktif jingga, tombol utama berdimensi, kolom Pro/Usaha yang menonjol. Aturan 50–51.
- **Status:** baru di prototipe, menunggu persetujuan pemilik. Belum ada di aplikasi Android, dan paywall aplikasi tetap menunggu perintah pemilik.
- **Pilihan "Ikuti sistem" untuk animasi:** kini bawaan sakelar, bukan tombol sendiri; setelah diubah belum ada cara kembali mengikuti HP.

**23 Des 2026 (lanjutan): desain lega, kartu baru, dan efek kaca kembali**
- **Keluhan pemilik:** layar sesak, huruf besar dan hitam, grafik batang berjarak lebar, isi kartu bertumpuk, efek kaca hilang.
- **Hasil:** aturan 46–49 di `desain/00_aturan_tertinggi_uiux.md`, diterapkan ke semua layar prototipe dan ke Beranda aplikasi (`tema/Kaca.kt`, `layar/LayarBeranda.kt`).
- **Dasar riset:** NN/g (Cards, Glassmorphism), Figma, dan Uxcel; tautannya di butir 48–49.
- **Cek:** prototipe tidak meluber di 320, 360, 390, dan 430. Tangkapan layar aplikasi dibuat GitHub Actions; belum dicoba di HP sungguhan.
- **Supabase:** proyek pemilik sudah ada, tetapi konektor masih memakai akun lain, jadi belum ada yang dipasang.

**23 Des 2026 (lanjutan): rancangan relay link hitung**
- `server/relay/`: rancangan, SQL, dan tes di GitHub Actions. Isi dienkripsi di HP; server tidak bisa membacanya.
- Belum dipasang di Supabase: menunggu persetujuan pemilik dan akses konektor ke proyeknya.

**23 Des 2026 (lanjutan): repo pindah akun**
- Repo sekarang di `github.com/berdy11/klop`; akun lama tidak dipakai lagi untuk Klop.
- Perakitan pertama yang lolos: tes mesin hitung, tes layar, lint, dan APK. `compileSdk` 37.1 karena syarat Compose 1.13.

**23 Des 2026 (lanjutan): kode aplikasi pertama** (commit `d28a53b`)
- **Isi:** `aplikasi/` (modul `:mesin` Kotlin murni dan `:app` Compose) dan `.github/workflows/aplikasi.yml`.
- **Mesin hitung:** selisih, rata-rata tertimbang, dan status menurut `01_mekanisme.md` §2-3, dengan tes dari contoh susu di prototipe.
- **Belum terbukti:** belum ada tes yang dijalankan, karena perakitan pertama ditolak GitHub sebelum mulai.
- **Backend:** pemilik memilih Supabase; `AGENTS.md` §4 dan skill `backend-data` disesuaikan.

**23 Des 2026 (lanjutan): audit dan perbaikan desain dengan unslop** (belum di-commit)
- **Arahan pemilik:** nama tetap Klop, Indonesia saja. Pasar global menyusul sebagai aplikasi lain setelah Klop tampil di Play Store. Kode aplikasi ditunda sampai desain selesai dicek.
- **Acuan:** github.com/heydamir/unslop (Damir Sokolovsky, @heydamir, CC BY 4.0).
- **Hasil:** tanda "AI" ringan. Semua usulan disetujui pemilik dan sudah dikerjakan (aturan 35, 39–45): cahaya jingga dihapus dari layar kerja (mengubah butir 35), judul "Halo, Kedai Teduh" jadi periode laporan, tiga bahan yang tampil dua kali di Beranda, garis tegak grafik yang memotong nama menu, cincin progres ganda di Hitung, warna grafik rincian bahan, dan tombol setinggi kurang dari 44 px di 9 layar.
- **Cek:** tidak ada luberan di 320, 360, 390, dan 430; kontras 4,5:1 lolos, terang dan gelap.
- **Kode:** Kotlin + Jetpack Compose, dirakit di GitHub Actions; lihat folder `aplikasi/`.

**23 Des 2026 (lanjutan): riset nama dan bahasa Asia, Turki, Arab** (belum di-commit)
- **Gambar perkenalan:** versi baru dengan garis jingga lebih panjang, `desain/gambar/hero-dua-wadah-v2.webp`.
- **Nama:** riset nama untuk aplikasi global disimpan di `riset/nama_global.md` (lokal).
- **Bahasa:** `riset/bahasa_asia_turki_arab.md` selesai, belum dicek penutur asli. Menurut riset pasar, Vietnam, Thailand, Turki, dan Arab belum menjadi tahap awal, jadi bahannya disimpan dulu. Inter tidak mendukung huruf Thai dan Arab.
- **Skill bahasa GitHub:** `riset/skill_bahasa_github.md` selesai. Tidak ada glosarium dapur/stok yang siap pakai; struktur `bahasa/<kode>/` masih [D] (perlu disetujui pemilik).
- **Inggris, Spanyol, Portugis:** `riset/bahasa_en_es_pt.md` selesai, belum dicek penutur asli.

**23 Des 2026 (lanjutan): gambar perkenalan, tanpa emoji, riset pasar** (belum di-commit)
- **Gambar:** dua gambar pemilik disimpan di `desain/gambar/` (1024 px, transparan) dan terpasang di prototipe. Pemilik memilih **dua wadah**; baki disimpan sebagai cadangan. Untuk feature graphic perlu versi 2048 px.
- **Tanpa emoji:** aturan 38. Panah ketikan dan huruf G diganti ikon.
- **Pasar global:** `riset/pasar_global_google_play.md`; usulan urutan di sana belum disetujui.

**23 Des 2026 (lanjutan): perkenalan satu layar, aturan Google Play, riset nama** (belum di-commit)
- **Perkenalan:** empat kartu dan ilustrasinya dihapus. Tempat gambar diisi potongan kartu asli sampai gambar 3D lolos pemeriksaan (`HERO` di prototipe).
- **Aturan Google Play:** `kebijakan/google_play.md` berlaku; laporan di `riset/kebijakan_google_play.md`. Prototipe masih kurang: kelola langganan, hapus akun, isi kebijakan privasi, dan harga dari Google Play.
- **Nama:** `riset/nama_global.md` menyarankan ganti nama sebelum rilis. Cek merek resmi belum dilakukan.

**23 Des 2026 (lanjutan): corong konversi dan aset visual selesai diriset** (belum di-commit)
- **Corong:** `riset/corong_dan_pelacakan.md`. Skill `analisa-performa-apps` diuji buta dengan tiga paket tiruan: A dan B lulus, C gagal, skill diperbaiki, lalu C lulus. A dan B belum diulang dengan skill versi akhir.
- **Aset visual:** `riset/aset_visual.md`; dua prompt uji di `riset/prompt_gambar.md`.
- **Agen lain:** nama global dan kebijakan Google Play berjalan; pasar global dan skill GitHub dilanjutkan; dua agen bahasa menunggu.

**23 Des 2026 (lanjutan): kebijakan Google Play dan nama global** (riset berjalan, belum di-commit)
- **Kebijakan Google Play:** laporan di `riset/kebijakan_google_play.md`, aturan pengembangan di `kebijakan/google_play.md` (draf sampai diperiksa).
- **Nama global:** `riset/nama_global.md`. Logo, ikon, dan listing jangan difinalkan sebelum nama diputuskan.

**23 Des 2026 (lanjutan): skill agen dan riset aset visual** (belum di-commit)
- **Skill agen:** 15 skill umum di `skills/agen/`, termasuk `analisa-performa-apps` untuk membaca data corong yang disalin dari database aplikasi. Format datanya disempurnakan setelah riset corong selesai. Aturan baru di `AGENTS.md` §0 butir 7.
- **Riset berjalan:** aset visual (`riset/aset_visual.md`). Setelah selesai, agen kedua menulis prompt gambar transparan.

**23 Des 2026 (lanjutan): paywall arah C** (belum di-commit)
- **Prototipe:** layar "Coba Pro 14 hari", versi setelah masa coba selesai, dan halaman "Pilih paket". Panel peninjau punya pilihan paket "Masa coba selesai".
- **Koreksi fakta:** QRIS dihapus dari prototipe, `03_harga.md` §5, dan skill `harga-paywall`.
- **Cek:** tidak ada luberan di 320–430; kontras 4,5:1 lolos, terang dan gelap.
- **Dasar:** `riset/referensi_paywall.md` §5 dan `riset/revenuecat_langganan.md` §6–7.

**23 Des 2026 (lanjutan): aturan "riset dulu" dan target global** (belum di-commit)
- **Aturan tertinggi baru:** `AGENTS.md` §0, riset dulu baru membuat.
- **Target pasar diperluas ke global** (`AGENTS.md` §2). Dokumen konsep lokal belum disesuaikan; menunggu hasil riset pasar dan bahasa.
- **Layar perkenalan dan Setup** perlu ditinjau ulang dari hasil riset.
- **Riset berjalan (5 agen):** pasar global dan Google Play, bahasa per negara (2 agen), skill bahasa di GitHub, serta pelacakan dan corong konversi. Hasil di `riset/` (lokal).
- **Referensi paywall selesai:** `riset/referensi_paywall.md`; pemilik memilih arah C.
- **RevenueCat selesai:** `riset/revenuecat_langganan.md`.

**23 Des 2026: latar gradasi dan riset fakta lapangan** (belum di-commit)
- **Logo:** logo pilihan pemilik digambar ulang sebagai SVG di `desain/logo/` dan dipasang di layar pembuka prototipe (aturan butir 37).
- **Riset paywall (sedang berjalan):** `riset/revenuecat_langganan.md` dan `riset/referensi_paywall.md` (lokal).
- **Latar:** krem hampir putih dengan cahaya jingga kecil di tepi, diukur dari gambar acuan pemilik (aturan butir 35). Kontras teks 4,5:1 lolos di lebar 320–430, terang dan gelap.
- **Perkenalan:** titik progres tidak lagi tertutup tombol (butir 36).
- **Perbaikan dokumen:** baris tabel keputusan yang tersisip di atas judul `desain/00_desain_sistem.md` dikembalikan ke tabelnya.
- **Riset selesai:** isi layar prototipe diperiksa terhadap fakta. Hasil di `riset/fakta_ekspor_kasir.md`, `riset/fakta_operasional_kafe.md`, dan `riset/fakta_pengguna_perangkat.md` (lokal saja). Layar **belum** diubah dari temuan ini; menunggu persetujuan pemilik.

**20 Des 2026 (lanjutan): daftar Hitung diringkas** (belum di-commit)
- **Daftar bahan wajib:** dikelompokkan per lokasi dan bisa dilipat. Kolom cari muncul bila lebih dari 20 bahan; pencarian belum diuji di browser.
- **Tinggi layar Hitung:** 1.756 → 1.064 px.

**20 Des 2026 (lanjutan): kolom isian, carousel, daftar panjang** (belum di-commit)
- **Kolom isian:** garis pasif abu muda; aktif tetap jingga.
- **Tombol menempel:** semua halaman Setup 1–6 mengambang di bawah (Setup 3 diperbaiki). Layar Hasil 7 hari: tombol di akhir isi.
- **Bahan bocor terbesar:** jadi carousel mendatar.
- **Beranda:** hanya 5 baris bahan + "Lihat semua 15 bahan" (tinggi 2.303 → 1.583 px).
- **Aturan:** butir 11 (diperbarui), 32–34.

**20 Des 2026 (lanjutan): header, pilihan lainnya, tombol tonal, status** (belum di-commit)
- **Header:** tidak lagi menempel saat digulir. Sub halaman menyatukan tombol kembali dengan judul.
- **Setup 1:** ada pilihan "Jenis lain" dengan kolom isian.
- **Kartu pilih kolom:** dimodernkan (tabel ringkas, kolom terpilih disorot, segmen).
- **Tombol sekunder:** sempat diubah tonal jingga tanpa diminta, lalu dikembalikan ke putih dengan garis tepi abu muda.
- **Pil status:** tanpa ikon. Kata status diusulkan Aman / Selisih sedang / Selisih besar.
- **Chips:** bisa digeser dengan seret dan roda mouse.
- **Aturan:** butir 19, 20, 27–31.

**20 Des 2026 (lanjutan): semua ikon Phosphor light** (belum di-commit)
- **Ikon:** 39 ikon layar lama diganti ke Phosphor Icons bobot light (MIT), diambil dari github.com/phosphor-icons/core; id simbol (`i-*`) tetap sama.

**20 Des 2026 (lanjutan): putus baris dan ikon** (belum di-commit)
- **Putus baris:** angka dan satuan kini disatukan dengan spasi tak terputus di seluruh prototipe, dan pembagian baris diseimbangkan (`text-wrap: pretty`). "Susu kental manis putih 490 g" kini terbagi rapi di 320.
- **Ikon navbar:** diganti ke Phosphor bobot light dengan metafora modern (kisi empat kotak, daftar centang, pensil, cangkir, penggeser).
- **Pustaka ikon:** Lucide, Tabler, dan Iconoir juga dicek lisensinya.
- **Aturan:** `desain/00_aturan_tertinggi_uiux.md` §3 butir 25–26.

**20 Des 2026 (lanjutan): sudut, tombol, huruf, navbar, ikon** (belum di-commit)
- **Sudut:** satu skala sudut konsentris. Chip, tombol kecil, dan tombol segmen kini bersudut 12, wadah segmen 16; jarak chip 8.
- **Tombol:** tombol aksi dalam kartu ("Lihat kenapa", "Mulai Uji takar") pindah ke kanan.
- **Huruf:** bobot maksimal 600, label 500, isi 400. Font tetap Inter.
- **Navbar:** 5 tab ikon saja; tab kelima "Lainnya" membuka layar akun, langganan, dan pengaturan. Ikon navbar memakai Phosphor (MIT).
- **Grafik tren:** label tanggal diringkas di lebar 370 ke bawah.
- **Aturan:** `desain/00_aturan_tertinggi_uiux.md` §3 butir 21–25, tabel keputusan dan Catatan HIG (Tab bars) di `desain/00_desain_sistem.md`, `desain/01_visual_warna.md` §6.1.
- **Pengecekan:** kontras AA lolos terang/gelap; tidak ada luberan di 320/360/390/430.

**20 Des 2026: prototipe dan aturan UI/UX** (sesi agen prototipe; belum di-commit)
- **Prototipe:** dibuat di `prototipe/index.html`, lalu diperbaiki berdasarkan tinjauan pemilik:
  - tombol perkenalan di tengah, ilustrasi profesional;
  - sudut halus, bahasa ramah;
  - jarak rapat, navbar rapi, garis tepi kartu dihapus;
  - aman di lebar 320–430;
  - kartu kaca, grafik tren Beranda, teks rata;
  - bilah progres Setup dan tombol utama tetap;
  - font Inter, header menempel, chips gulir.
- **Dokumen:**
  - baru: `desain/00_aturan_tertinggi_uiux.md`;
  - diperbarui: `desain/00_desain_sistem.md` (tabel keputusan dan Catatan HIG per topik), `desain/01_visual_warna.md`, `desain/02_motion_interaksi.md` §3.17, `bahasa/00_panduan_gaya.md`, `bahasa/SKILL.md`, `AGENTS.md`, skill `ui-visual` dan `ux-interaksi`.
- **Pengecekan:** kontras AA lolos (terang/gelap × Penuh/Hemat), tidak ada luberan di 320/390/430.

**19 Des 2026**: commit `75c8d7f` (panduan bahasa) dan `fb7e822` (aturan agen, skill, desain sistem, mekanisme awal).
