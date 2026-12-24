# Relay link hitung

> Status: SQL, halaman karyawan, dan aplikasinya selesai dan lolos tes di GitHub Actions (24 Des 2026). **Belum dipasang** di Supabase dan hosting; keduanya menunggu izin pemilik. Rancangannya [D] (perlu disetujui pemilik), kecuali yang disebut sebagai keputusan pemilik.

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

- **Tugas:** `{versi: 1, usaha, bahan: [{nama, kemasan, isi, tempat, wajar}]}`. `wajar` adalah tiga kali hitungan lalu, hanya untuk menanyakan "Cek lagi angkanya"; angka lalunya sendiri tidak ditampilkan ke karyawan [D].
- **Hasil:** `{versi: 1, nama, jumlah: [angka atau null], jeda}`. Urutannya sama dengan daftar bahan; null berarti belum dihitung, bukan 0. `jeda` adalah jarak dari angka terakhir diisi sampai terkirim, supaya jam HP karyawan yang salah tidak berpengaruh.

## Data yang keluar dari HP

| Data | Bentuk di server | Lama simpan |
|---|---|---|
| Nama usaha, nama bahan, kemasan, tempat | tersandi, tidak terbaca server | sampai disetujui atau dibatalkan; bila tidak ada yang mengisi, 24 jam |
| Jumlah hitungan, nama panggilan | tersandi, tidak terbaca server | sampai disetujui atau dibatalkan, paling lama 7 hari [D] |
| Token karyawan, pemilik, dan pengirim | hash SHA-256 | sama dengan barisnya |
| Waktu dibuat dan dikirim | terbaca | sama dengan barisnya |
| Alamat IP, untuk pembatas | hash bergaram; garamnya diganti setiap jam | paling lama sekitar satu jam |

Angka "seharusnya" tidak pernah ikut dikirim. Alamat IP juga bisa tercatat di log Supabase dan hosting; lama simpannya belum dicek.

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

## Memasang (menunggu izin pemilik)

1. **Supabase:** jalankan `001_relay.sql`, lalu `002_jadwal.sql`, di proyek Kloply. Setelah itu kedua file tidak diubah lagi; perubahan berikutnya memakai file baru.
2. **Halaman (usulan [D]): Cloudflare Pages, paket gratis,** disambungkan ke repo ini.
   - Perintah rakit `sh web/rakit.sh`, folder hasil `web/keluar`, dan variabel `KLOPLY_SERVER_KUNCI` berisi kunci publik (publishable), diisi pemilik sendiri.
   - Domain `hitung.kloply.cloud` lewat CNAME di Hostinger, tanpa memindahkan domainnya (https://developers.cloudflare.com/pages/configuration/custom-domains/, dibuka 24 Des 2026).
   - Bukan GitHub Pages: tidak boleh dipakai untuk menjalankan usaha daring (https://docs.github.com/en/pages/getting-started-with-github-pages/github-pages-limits, dibuka 24 Des 2026).
   - Bukan Edge Functions: HTML hanya disajikan dengan domain khusus berbayar (https://supabase.com/docs/guides/functions/limits, dibuka 24 Des 2026).
3. **Aplikasi:** isi `HITUNG_ALAMAT` di `aplikasi/app/build.gradle.kts` dengan `https://hitung.kloply.cloud`. Selama kosong, link hitung tidak ditampilkan.
