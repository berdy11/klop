# Relay link hitung

> Status: SQL, halaman karyawan, dan aplikasinya selesai dan lolos tes di GitHub Actions (24 Des 2026). **SQL sudah terpasang** di proyek Supabase Kloply dengan izin pemilik (25 Des 2026); kedua filenya tidak diubah lagi, dan perubahan berikutnya memakai file baru. **Halamannya aktif di `go.kloply.cloud`** dan aplikasinya sudah menampilkan link hitung (25 Des 2026), dan pemilik sudah mencobanya lewat WhatsApp. Rancangannya [D] (perlu disetujui pemilik), kecuali yang disebut sebagai keputusan pemilik.

Dasar: `01_mekanisme.md` §7 (link tanpa akun, 12 jam, bisa diisi offline, hitung buta), §9 (nama panggilan saja), §12; `skills/backend-data/SKILL.md`. Keputusan pemilik, 24 Des 2026 (`desain/03_audit_bagaimana_jika.md`): link hitung tidak mewajibkan akun, dan kalau dua orang mengisi link yang sama, keduanya ditampilkan lalu pemilik memilih.

| Bagian | Letak |
|---|---|
| Tabel, fungsi, pembatas | `001_relay.sql` |
| Jadwal bersih-bersih (pg_cron) | `002_jadwal.sql` |
| Tes SQL | `tes.sql` |
| Halaman karyawan | `web/hitung/`, dirakit `web/rakit.sh` |
| Tes halaman di Chrome | `web/uji/` |
| Sisi aplikasi | `LinkHitung.kt`, `LayarSetuju.kt`, `LembarLink.kt` |
| Tes bersama: link dari aplikasi, diisi kode halaman, diambil aplikasi | `LinkHitungTest.kt`, dijalankan `.github/workflows/relay.yml` |

## Alur

1. HP pemilik membuat dua token acak dan satu kunci sandi, menyandikan daftar bahan, lalu memanggil `relay_buat`. Ini baru terjadi saat "Kirim ke WA" atau "Salin link" diketuk.
2. Link yang dibagikan berisi token karyawan dan kunci di belakang tanda `#`. Browser tidak pernah mengirim bagian itu ke server.
3. Halaman karyawan memanggil `relay_buka`, membuka sandinya di HP karyawan, lalu mengirim hasil tersandi lewat `relay_kirim`. Angkanya masih bisa dibetulkan dan dikirim lagi; yang lama tertimpa. Orang lain di link yang sama menjadi kiriman terpisah, paling banyak lima [D].
4. HP pemilik memanggil `relay_ambil` saat aplikasinya dibuka dan setiap menit selama terlihat [D]. Mengambil tidak menghapus apa pun.
5. Pemilik menyetujui, minta hitung ulang, atau membatalkan: HP pemilik memanggil `relay_hapus`. Tanpa sinyal, penghapusannya dicoba lagi nanti.

Siapa pun yang memegang link bisa mengisi hitungan. Karena itu hasilnya selalu berstatus "Menunggu disetujui" dan tidak masuk laporan sebelum disetujui.

## Bentuk isi

Sandinya AES-GCM 128 bit, ditulis sebagai base64 dari 12 byte acak, isi tersandi, dan tandanya. Kata `tugas` atau `hasil` ikut dikunci supaya keduanya tidak bisa ditukar.

- **Tugas:** `{versi: 1, bahasa, usaha, bahan: [{nama, kemasan, isi, tempat, wajar}]}`. `wajar` adalah tiga kali hitungan lalu, hanya untuk menanyakan "Cek lagi angkanya"; angka lalunya sendiri tidak ditampilkan ke karyawan [D]. `bahasa` (`id` atau `en`) adalah bahasa aplikasi pemilik dan dipakai halaman karyawan; link dari APK lama tidak memuatnya dan tetap berbahasa Indonesia. Sebelum isinya terbaca (linknya mati, terpotong, atau belum ada sinyal), dipakai bahasa browsernya.
- **Hasil:** `{versi: 1, nama, jumlah: [angka atau null], jeda}`. Urutannya sama dengan daftar bahan; null berarti belum dihitung, bukan 0. `jeda` adalah jarak dari angka terakhir diisi sampai terkirim, supaya jam HP karyawan yang salah tidak berpengaruh.

## Data yang keluar dari HP

| Data | Bentuk di server | Lama simpan |
|---|---|---|
| Nama usaha, nama bahan, kemasan, tempat | tersandi, tidak terbaca server | sampai disetujui atau dibatalkan; bila tidak ada yang mengisi, 24 jam |
| Jumlah hitungan, nama panggilan | tersandi, tidak terbaca server | sampai disetujui atau dibatalkan, paling lama 7 hari [D] |
| Token karyawan, pemilik, dan pengirim | hash SHA-256 | sama dengan barisnya |
| Waktu dibuat dan dikirim | terbaca | sama dengan barisnya |
| Alamat IP, untuk pembatas | hash bergaram; garamnya diganti setiap jam | paling lama sekitar satu jam |

Angka "seharusnya" tidak pernah ikut dikirim. Alamat IP juga bisa tercatat di log Supabase dan hosting; lama simpannya di `kebijakan/google_play.md` §13.

Setelah disetujui, nama panggilan hanya ada di HP pemilik. Nama itu tidak ikut cadangan akun, supaya "Hapus nama" di Lainnya benar-benar menghapusnya [D].

## Pembatas [D]

- Paling banyak 60 link dan 300 kiriman per alamat per jam. Satu alamat operator seluler bisa dipakai banyak HP, jadi batasnya longgar.
- Relay berhenti menerima link baru kalau isinya sudah 200 MB, supaya data usaha di database yang sama tetap punya tempat.
- Batas paket gratis Supabase dicek ulang 24 Des 2026 (https://supabase.com/pricing): database 500 MB, lalu lintas keluar 5 GB, dan proyek dijeda setelah satu minggu sepi. Selama dijeda, link hitung tidak jalan; paket berbayar perlu sebelum ada pelanggan (`server/usaha/README.md`).

## Keadaan gagal

- **Tanpa sinyal di HP karyawan:** hasil disimpan di browser dan dikirim sendiri saat tersambung. Diterima sampai 24 jam sejak link dibuat [D].
- **Tanpa sinyal di HP pemilik:** link belum bisa dibuat, dan aplikasinya mengatakan itu. Menghitung sendiri tetap jalan.
- **Karyawan membetulkan angka saat pemilik hendak menyetujui:** aplikasi mengambil kiriman terbaru dulu, paling lama 4 detik [D]. Kalau berubah, persetujuannya batal dan pemilik diminta mengecek lagi.
- **HP pemilik tidak dibuka lebih dari 7 hari:** hasil terhapus dan perlu dihitung ulang.

## Kartu di WhatsApp

Setiap kali link dibagikan atau disalin, gambar kartunya berganti (permintaan pemilik, 25 Des 2026).

- **Caranya:** aplikasi memakai alamat `/1`, `/2`, lalu `/3` bergiliran (`LinkHitung.bagikan`). Ketiganya halaman yang sama; `web/rakit.sh` hanya mengganti `og:image`-nya. Tiap bahasa punya tiga alamat dengan gambar yang sama (`/4` sampai `/6` Inggris, seterusnya sampai `/27`), dan undangan cabang memakai `/join`, lalu `/join-2` sampai `/join-9`. Tulisannya di `web/kartu.txt`, menurut bahasa aplikasi yang membagikannya (P39). Alamatnya hanya angka, karena bahasa tidak ditulis di alamat. Alamat tanpa angka dari APK lama tetap jalan.
- **Bukan diacak di server:** WhatsApp mengambil gambarnya saat pesannya ditulis, dan bagian setelah `#` tidak pernah dikirim. Alamat yang berbeda membuat gilirannya pasti dan tidak butuh kode di server.
- **Gambarnya** `web/hitung/kartu-1.jpg` sampai `kartu-3.jpg`, 1200×630, sekitar 60 KB, dipotret dari `desain/kartu-link/*.html` dengan Chrome, lalu disimpan sebagai JPEG mutu 90. Tanpa kata selain logo, karena dipakai di semua negara (`AGENTS.md` §2). Logonya berada di luar kotak tengah 630×630, supaya tidak terpotong separuh kalau kartunya tampil sebagai kotak kecil.
- **Syarat Meta:** di bawah 600 KB, lebar minimal 300 piksel, perbandingan paling lebar 4:1 (https://developers.facebook.com/documentation/business-messaging/whatsapp/link-previews/, dibuka 25 Des 2026). Beberapa sumber lain menyebut 300 KB, jadi tesnya memakai 300 KB [D].
- **Tombol sungguhan tidak bisa** di pesan yang dibagikan dari WhatsApp biasa. Tombol link hanya ada di WhatsApp Business Platform: pesannya dikirim dari nomor bisnis lewat server (https://developers.facebook.com/documentation/business-messaging/whatsapp/messages/interactive-cta-url-messages/), dan dikenai biaya per pesan (https://developers.facebook.com/documentation/business-messaging/whatsapp/pricing). Itu berarti Kloply harus menyimpan nomor HP karyawan, padahal sekarang hanya nama panggilan. Keduanya dibuka 25 Des 2026. Sebagai gantinya, judul kartunya "Ketuk untuk mulai hitung".

## Papan ketik di halaman karyawan

Isian yang sedang diketik tidak boleh tertutup papan ketik atau tombol bawah (temuan pemilik, 25 Des 2026; `desain/00_aturan_tertinggi_uiux.md` butir 72 dan 88). Browser memperlakukan papan ketik dengan tiga cara, dan `web/hitung/hitung.js` menangani semuanya:

| Yang terjadi | Contoh | Yang dilakukan halaman |
|---|---|---|
| Halamannya ikut mengecil | Chrome Android dengan `interactive-widget=resizes-content` | isian digulir sampai di atas tombol |
| Hanya bidang pandangnya yang mengecil | Safari iPhone | tombol dan lembar bawah dinaikkan setinggi papan ketik, lalu isian digulir |
| Tidak ada pemberitahuan | WebView Android sebelum versi 139, di aplikasi yang tidak mengurusnya sendiri | papan ketik dianggap menutup separuh layar [D], dan isian dinaikkan ke paruh atas |

Sumber, dibuka 25 Des 2026: https://developer.chrome.com/blog/viewport-resize-behavior dan https://developer.android.com/develop/ui/views/layout/webapps/understand-window-insets. Dites di `web/uji/halaman.test.mjs` (tiga cara, disimulasikan) dan `.github/workflows/ponsel.yml` (Chrome 124 di emulator dengan papan ketik sungguhan, dijalankan bila perlu). Safari iPhone diuji di `.github/workflows/iphone.yml` dengan XCUITest: diketuk, ditahan, dan diketik lewat papan ketik iOS, sampai terkirim. Jangan memakai safaridriver untuk itu, karena di simulator ketukannya terbaca sebagai tekan lama. iPhone sungguhan belum dicoba.

Teks di layar hitung tidak bisa diseleksi (`user-select: none`, kecuali isiannya): di iPhone, menahan tombol + menyeleksi teks terdekat dan memunculkan menu Salin di atas tombol (ditemukan 25 Des 2026).

## Halaman lain di alamat yang sama

`privacy.html`, `terms.html`, dan `delete-account.html` ikut terbit di `go.kloply.cloud`, tetapi hanya kalau `pengembang`, `kontak`, dan `berlaku` di `web/identitas.properties` terisi. Selama ada yang kosong, `web/rakit.sh` membuang ketiganya dan aplikasi tidak menampilkan tautannya. Tiap halaman berisi dua bahasa di satu alamat; `web/hitung/bahasa.js` memilihnya dari `#id` atau `#en`, lalu dari bahasa browser. Kalau isinya diubah, ubah kedua bahasa dan tanggalnya.

## Memasang

1. **Supabase: selesai 25 Des 2026** (migrasi `relay_001_relay` dan `relay_002_jadwal`). Sudah diuji di server: link dibuat, dibuka, diisi lewat halaman karyawan, diambil, dan dihapus; tabel dan pembersihnya tertutup dari luar; penjadwalnya berjalan. Data ujinya sudah dihapus. Peringatan Supabase bahwa lima fungsi `relay_*` bisa dipanggil tanpa masuk memang disengaja, karena karyawan tidak punya akun.
2. **Halaman: selesai 25 Des 2026, di Cloudflare Pages paket gratis** (akun pemilik, alamat `go.kloply.cloud`), disambungkan ke repo ini.
   - Langkah pemilik (https://developers.cloudflare.com/pages/get-started/git-integration/, dibuka 25 Des 2026):
     1. Buat akun Cloudflare sendiri, lalu buka Workers & Pages, Create application, tautan ke Pages di bagian bawah, Import an existing Git repository.
        **Pilih Pages, bukan Worker.** Kalau formulirnya meminta "Deploy command", itu Worker: kembali dan cari tautan Pages di paling bawah. Worker hanya bisa memakai `go.kloply.cloud` kalau seluruh domainnya dipindah ke Cloudflare (https://developers.cloudflare.com/workers/configuration/routing/custom-domains/, dibuka 25 Des 2026).
     2. Hubungkan GitHub dengan **Only select repositories**, dan pilih hanya `klop`.
     3. Nama proyek bebas, Production branch `main`, Framework preset kosong, Build command `sh web/rakit.sh`, Build output directory `web/keluar`.
     4. Environment variable `KLOPLY_SERVER_KUNCI` berisi kunci publishable Supabase. Jangan memakai kunci rahasia; perakitnya menolak kunci yang bukan publishable.
     5. Setelah jadi: Settings, Build, Build watch paths, isi Include paths `web/*`, supaya perubahan aplikasi tidak ikut merakit halaman (https://developers.cloudflare.com/pages/configuration/build-watch-paths/, dibuka 25 Des 2026).
     6. Custom domains, Set up a custom domain, `go.kloply.cloud`. **Setelah itu baru** tambahkan CNAME-nya ke alamat `.pages.dev` proyeknya di Hostinger; urutan sebaliknya bisa gagal.
   - Domain `go.kloply.cloud` (pilihan pemilik, 25 Des 2026; netral bahasa menurut `AGENTS.md` §2) lewat CNAME `go` di Hostinger, tanpa memindahkan domainnya (https://developers.cloudflare.com/pages/configuration/custom-domains/, dibuka 24 Des 2026).
   - Bukan GitHub Pages: tidak boleh dipakai untuk menjalankan usaha daring (https://docs.github.com/en/pages/getting-started-with-github-pages/github-pages-limits, dibuka 24 Des 2026).
   - Bukan Edge Functions: HTML hanya disajikan dengan domain khusus berbayar (https://supabase.com/docs/guides/functions/limits, dibuka 24 Des 2026).
3. **Aplikasi: selesai 25 Des 2026.** `HITUNG_ALAMAT` di `aplikasi/app/build.gradle.kts` berisi `https://go.kloply.cloud`. Bila dikosongkan, link hitung tidak ditampilkan.
