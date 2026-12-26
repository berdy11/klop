# Data usaha bersama

> Status: **terpasang di Supabase** sejak 23 Des 2026 (proyek Kloply, Singapura, paket gratis) sebagai migrasi `001_usaha`, dan `002_akun_cadangan` sejak 24 Des 2026. SQL diuji lebih dulu di Postgres sementara (`tes.sql`, GitHub Actions). Perubahan berikutnya ditulis sebagai file baru; jangan mengubah file yang sudah terpasang.
>
> `002_akun_cadangan.sql` berisi ganti nama usaha, hapus akun, jenis catatan `setelan`, dan indeks `kejadian.oleh`. Disetujui pemilik dan dipasang 24 Des 2026.
>
> **`003_batas_dan_langganan.sql` terpasang 26 Des 2026** dengan izin pemilik. Isinya pembatas permintaan, langganan, masa coba, dan kebutuhan cabang. Batas langganannya masih mati. Isi ke-24 fungsinya di server sama dengan berkasnya. Undangan, pindah bahan, catatan tim, dan mengeluarkan kepala cabang dicoba di server dengan akun buatan di dalam transaksi yang dibatalkan; tidak ada sisanya.

Dasar: keputusan pemilik 23 Des 2026 (kepala cabang memakai HP sendiri), `desain/04_banyak_cabang.md`, `01_mekanisme.md` §12, `kebijakan/google_play.md` PRV-6 dan PRV-7.

## Siapa bisa apa

| | Pemilik | Kepala cabang | Karyawan |
|---|---|---|---|
| Akun | Perlu bila mau cadangan atau lebih dari satu orang | Perlu | Tidak, cukup link hitung (`server/relay`) |
| Hitung, belanja, terbuang, pindah bahan | Semua cabang | Cabangnya | Hitung lewat link |
| Menu dan resep | Ubah | Dipakai menghitung, tidak bisa diubah | – |
| Laporan bahan | Semua cabang | Cabangnya | – |
| Harga jual, Rapor Menu, langganan, cabang, undangan | Ya | – | – |

Pembatasan ada di database (RLS dan fungsi), bukan hanya di tampilan.

## Alur

1. Tanpa akun, semua data tetap di HP dan fungsi inti berjalan.
2. Setelah pemilik masuk, HP mengirim catatannya lewat `kejadian_kirim`. Itu sekaligus menjadi cadangan.
3. Pemilik membuat undangan untuk satu cabang. Kode acak dikirim lewat WA, berlaku 3 hari [D], sekali pakai. Server hanya menyimpan hash-nya.
4. Kepala cabang masuk dengan akunnya, melihat undangan, lalu menerima.
5. Tiap HP meminta catatan "setelah nomor sekian". Nomor urut dibuat server per usaha.

Bentuk permintaannya ada di "Kontrak untuk aplikasi" di bawah.

## Cadangan dari HP

Dikerjakan `aplikasi/app/src/main/kotlin/app/kloply/` (`Sambungan.kt`, `Akun.kt`, `IsiCadangan.kt`, `Cadangan.kt`).

- Setiap bahan, menu, resep, harga jual, penjualan, belanja, hitungan, dan setelan punya kunci sendiri. Yang berubah dikirim sebagai kejadian baru dengan kunci yang sama; yang dihapus dikirim sebagai `batal`, atau dengan tanda `hapus` untuk menu dan bahan.
- Id kejadian dihitung dari HP, kunci, versi, dan isinya, jadi kiriman yang diulang tidak tercatat dua kali.
- Harga jual selalu dikirim terpisah (`harga_jual`), supaya nanti tidak terbaca kepala cabang.
- Dikirim 3 detik setelah ada perubahan [D] dan dicoba lagi tiap 60 detik bila tidak tersambung [D], selama aplikasinya terbuka.
- Isi HP hanya diganti cadangan bila HP itu masih kosong, atau bila pengguna memilihnya sendiri.
- Dua HP dengan akun yang sama saling mengambil catatan. Cara menggabungkannya: `desain/04_banyak_cabang.md`, "Rancangan data".

## Keadaan khusus

| Keadaan | Yang terjadi |
|---|---|
| Tanpa sinyal | Catatan menunggu di HP, lalu terkirim. Kiriman ulang tidak tercatat dua kali |
| Dua HP mencatat bersamaan | Keduanya masuk; tidak ada yang tertimpa |
| Salah catat | Catatan `batal`, bukan mengubah catatan lama |
| Kepala cabang dikeluarkan | Akses server langsung hilang; aplikasinya wajib menghapus salinan di HP itu saat tersambung |
| Kepala cabang pindah cabang | HP mengambil ulang dari nomor 0 |
| Cabang ditutup | Tidak menerima catatan baru; catatan lama tetap ada |
| Akun pemilik dihapus | Semua datanya di server ikut terhapus; catatan di HP tetap ada |
| Server dijeda atau rusak | Aplikasi tetap berjalan; catatan menunggu di HP dan keadaannya tertulis di Lainnya |
| Sesi berakhir | Cadangan berhenti, pengguna diminta masuk lagi, catatan di HP tetap ada |

## 003: pembatas, langganan, dan cabang

Pembatas per akun [D]. Yang melewati dijawab HTTP 429 dan dicoba lagi oleh aplikasi; panggilan yang gagal tidak terhitung. `usaha_hapus` dan `akun_hapus` tidak pernah dibatasi.

| Yang dihitung | Batas | Alasan |
|---|---|---|
| Panggilan `kejadian_kirim` | 3.000 per jam | HP mengirim paling cepat sekali tiap 3 detik, jadi cukup untuk dua HP |
| Catatan yang dikirim | 100.000 per hari | Seminggu tanpa sinyal hanya ratusan; riwayat tiga tahun puluhan ribu (perkiraan) |
| Besar catatan | 50 MB per hari | Lebih besar dari satu panggilan terbesar (32 MB), jadi antrean apa pun akhirnya terkirim |
| Mengatur usaha, cabang, undangan, anggota | 120 per jam | Jauh di atas pemakaian tangan |
| Melihat dan menerima undangan | 60 per jam | Hanya butuh dua panggilan |
| Membaca paket dan masa coba | 120 per jam | Juga membatasi pemeriksaan ke Google Play |
| Membuat usaha | 20 per hari | Kiriman ulang yang ditolak tidak terhitung |

**Batas langganan mati sejak dipasang.** Selama mati, semua usaha tetap boleh tiga cabang. Pemilik menyalakannya lewat SQL Editor saat paket berbayar dibuka:

```sql
update inti.setelan set langganan_berlaku = true;
```

- Gratis dan Pro satu cabang, Usaha sampai tiga. Batas 15 bahan dan riwayat 3 bulan diurus aplikasi, bukan server.
- **Masa coba** 14 hari dianggap Pro. Awalnya dicatat sekali per akun pemilik dan tetap ada walau usahanya dihapus dan dibuat lagi. HP yang tadinya tanpa akun mengirim awal masa cobanya sendiri, dan yang lebih dulu yang dipakai. Batasnya: menghapus akun ikut menghapus catatan ini, jadi akun baru mendapat masa coba baru.
- **Paket habis:** tidak ada yang dihapus. Cabang di luar batas hanya bisa dibaca. Yang tetap aktif adalah pilihan terakhir pemilik; tanpa pilihan, cabang tertua. Bahan, menu, dan resep bersama tetap bisa diubah. Pilihannya belum dibatasi, jadi bisa diganti kapan saja [D].
- Catatan cabang terkunci yang dibuat sebelum paket habis tetapi belum terkirim menunggu di HP sampai cabangnya aktif lagi, karena jam HP tidak bisa dipercaya.

## Kontrak untuk aplikasi

Semua `POST /rest/v1/rpc/<nama>` dengan sesi pengguna, kecuali yang ditulis GET. Galat selalu berbentuk `{"code", "message"}`; yang bertanda P0001 dibedakan dari `message`.

| Fungsi | Isian | Jawaban |
|---|---|---|
| `langganan_baca` (pemilik) | `usaha` | satu baris: `berlaku`, `paket` (`gratis`, `pro`, `usaha`), `keadaan` (`gratis`, `uji`, `aktif`, `tenggang`, `berhenti`, `ditahan`, `jeda`, `tertunda`, `habis`), `berakhir`, `batas_cabang`, `cabang_aktif` (daftar id), `uji_sampai`, `produk`, `paket_dasar`. Bila `berlaku` false, aplikasi tidak membatasi apa pun |
| `uji_mulai` (pemilik) | `mulai` (boleh kosong) | akhir masa coba |
| `cabang_aktif` (pemilik dan kepala cabang) | `usaha` | daftar id cabang yang menerima catatan |
| `cabang_pilih` (pemilik) | `usaha`, `cabang` | kosong |
| `cabang_tambah` (pemilik) | `usaha`, `id`, `nama` | kosong. 409 `23505` "cabang sudah ada": id itu sudah dibuat, anggap berhasil. 409 `23505` lain (menyebut `cabang_nama`): namanya kembar. 400 "batas cabang" |
| `kejadian_kirim` | `usaha`, `daftar` | nomor urut terakhir. 400 "cabang dikunci", "cabang sudah ditutup", "bukan cabangmu", "hanya pemilik yang mengubah menu", "tidak punya akses" |

Fungsi 001 dan 002 yang lain tidak berubah.

**Mengirim**
- Satu catatan yang ditolak membatalkan seluruh kirimannya. Kirim per cabang, dan pisahkan yang bersama (tanpa `cabang_id`), supaya satu cabang yang dikunci tidak menahan sisanya.
- `pindah` ditulis cabang asal dan `terima` ditulis cabang tujuan. Keduanya selalu berisi `cabang_id` asal dan `cabang_ke` tujuan.
- Menghapus keduanya memakai jenis aslinya dengan isi `{"kunci": …, "hapus": true}`, sehingga sampai ke kedua cabang. `batal` dengan `cabang_ke` juga diterima, asal kuncinya berawalan `pindah:` atau `terima:`.
- Kepala cabang boleh mengirim `setelan` hanya dengan `cabang_id` cabangnya. Pemilik boleh dengan atau tanpa `cabang_id`.
- Semua yang memuat harga jual dikirim pemilik sebagai `harga_jual`, termasuk `harga_jual:promo:…`, `harga_jual:antar:…`, dan `harga_jual:ubah:…`. Kepala cabang tidak boleh mengirim jenis ini; HP-nya melewatinya, juga harga dari file kasir.

**Mengambil**
- `GET /rest/v1/kejadian?select=urut,jenis,cabang_id,cabang_ke,isi,terjadi,oleh&usaha_id=eq.<usaha>&urut=gt.<terakhir>&order=urut&limit=500`. RLS cukup, tidak perlu fungsi khusus. Nomor urut terbit berurutan karena baris usahanya dikunci, jadi tidak ada yang menyusul di belakang. Bagi kepala cabang, nomornya bisa melompat.
- Gabungkan menurut `cabang_id` **dan** kunci. Tanpa itu, setelan atau penghapusan dari satu cabang bisa menimpa milik cabang lain.
- Harga beli bahan (`bahan`, `belanja`, `hitung`) terbaca kepala cabang karena dipakai menghitung rupiah. Harga jual tidak; promo, potongan antar, dan jejak pembetulan bersama yang dulu dikirim APK lama sebagai `setelan` juga ditutup.
- Cabang pertama: `GET /rest/v1/cabang?select=id&usaha_id=eq.<usaha>&order=dibuat&limit=1`, termasuk yang sudah ditutup.

**Anggota**
- Daftar untuk pemilik: `GET /rest/v1/anggota?select=orang,panggilan,cabang_id,masuk,cabang(nama)&usaha_id=eq.<usaha>&order=masuk`.
- Kepala cabang memeriksa dirinya **sebelum** mengambil catatan: `GET /rest/v1/anggota?select=cabang_id,panggilan,masuk&usaha_id=eq.<usaha>&orang=eq.<diri>`.
  - 200 dengan `[]`: sudah dikeluarkan, atau usahanya dihapus. Salinan di HP dihapus.
  - `cabang_id` atau `masuk` berubah: ambil ulang dari nomor 0.
  - Selain 200 (termasuk 401 dan tidak tersambung): jangan menghapus apa pun.
  - Daftar catatan yang kosong bukan tanda dikeluarkan, karena bentuknya sama dengan "tidak ada yang baru".

## Data yang disimpan

Nama usaha, cabang, dan panggilan; email di Supabase Auth; bahan, menu, resep, harga, penjualan, belanja, dan hitungan stok; jenis usaha, jam hitung, dan batas selisih. Tidak ada data pembeli. Semuanya baru dikirim setelah pengguna masuk.

Dari 003: awal masa coba, paket dan tanggal berakhirnya, hash token pembelian, dan jumlah permintaan per akun (dihapus setelah dua hari). Semuanya ikut terhapus bersama akun.

Berbeda dengan relay, isinya terbaca oleh server karena harus dibagi per cabang. Ini wajib ditulis di kebijakan privasi dan formulir Data safety.

## Hasil periksa di Supabase, 23 Des 2026

- Tanpa akun: tidak bisa membaca, menulis, atau menjalankan fungsi apa pun. Dengan akun: tidak bisa menulis langsung ke tabel.
- Peringatan "SECURITY DEFINER" pada 10 fungsi memang disengaja: fungsi itu satu-satunya jalan menulis dan masing-masing memeriksa hak pemanggil.
- `inti.undangan` tanpa aturan baca juga disengaja: tidak boleh dibaca siapa pun.
- Indeks pada `kejadian.oleh`, supaya hapus akun tetap cepat, ada di `002_akun_cadangan.sql`.

## Hasil periksa di Supabase, 24 Des 2026 (setelah 002)

- Isi ketiga fungsi di server sama dengan file di repo. Tanpa akun, tidak satu pun bisa dijalankan.
- Dicoba dengan akun buatan di dalam transaksi yang dibatalkan: membuat usaha, mengirim `setelan` dan `belanja`, mengganti nama, lalu menghapus akun. Tidak ada sisa di tabel mana pun, dan akun lain tidak tersentuh.
- Peringatan "SECURITY DEFINER" menjadi 12 fungsi; alasannya sama seperti di atas. Peringatan kata sandi bocor tidak berlaku, karena masuknya tanpa kata sandi.

## Sebelum dipakai pengguna

`001_usaha.sql`, `002_akun_cadangan.sql`, dan `003_batas_dan_langganan.sql` sudah terpasang dengan izin pemilik, dan kunci server untuk aplikasi sudah ada di GitHub. Yang tersisa:

- [ ] Paket Pro sebelum ada pelanggan: proyek gratis bisa dijeda bila sepi.
- [ ] Halaman web untuk meminta hapus akun (PRV-6): sudah dibuat, terbit setelah `web/identitas.properties` diisi pemilik.
- [ ] Pasang `server/langganan` setelah akun Google Play ada.

## Kunci server untuk aplikasi

Aplikasi memakai kunci **publik** (publishable, berawalan `sb_publishable_`). Kunci itu tetap tidak ditulis di repo. Rakitan mengambilnya dari rahasia GitHub Actions; tanpa kunci, baris akun dan cadangan tidak ditampilkan.

1. Pemilik menyalin kunci publishable dari Supabase: Project Settings, lalu API Keys.
2. Pemilik menempelkannya di GitHub: Settings, Secrets and variables, Actions, New repository secret, dengan nama `KLOPLY_SERVER_KUNCI`.
3. Jalankan ulang alur "Aplikasi Kloply". APK berikutnya sudah bisa masuk.

Jangan memakai kunci `sb_secret_` atau `service_role`; rakitannya akan menolak.

## Pengujian

`.github/workflows/usaha.yml` menjalankan `tes.sql` (001 dan 002), `tes_003.sql` (semuanya diulang di atas 003, lalu isi 003), `uji_http.sh` (kontrak HTTP), dan tes fungsi langganan. Setelah itu alurnya menjalankan kode cadangan aplikasi yang sebenarnya lewat PostgREST dan Postgres sementara (`uji_postgrest.sql`). Supabase Auth ditiru di sana.

## Pengaturan masuk

Sumber: dokumentasi Supabase [Login with Google](https://supabase.com/docs/guides/auth/social-login/auth-google), [Passwordless email](https://supabase.com/docs/guides/auth/auth-email-passwordless), dan [Custom SMTP](https://supabase.com/docs/guides/auth/auth-smtp), dibuka 23 Des 2026.

**Email (kode 6 angka, tanpa kata sandi)**

- SMTP, domain pengirim, dan templatnya sudah terpasang. Sisa ujinya di `server/email/README.md` §3.
- Akun dibuat otomatis saat kode pertama cocok, jadi daftar dan masuk memakai langkah yang sama.

**Google**

- [ ] Google Cloud: dua OAuth client ID, Web dan Android. Yang Android memakai sidik jari SHA-1 kunci penanda tangan; versi uji dan versi rilis masing-masing didaftarkan.
- [ ] Data Access: tambahkan `openid` (email dan profil sudah bawaan). Lengkapi Branding; peninjauan merek bisa beberapa hari kerja.
- [ ] Supabase: isi semua client ID di penyedia Google, yang Web paling depan.
- Aplikasi memakai client ID **Web** dan mengirim nonce. "Skip Nonce Check" tetap mati.
- Tombol Google belum ditampilkan di aplikasi sampai langkah di atas selesai.
- Client secret diisi pemilik langsung di dasbor Supabase bila diminta; jangan masuk ke repo atau chat.
