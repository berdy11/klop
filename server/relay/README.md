# Relay link hitung

> Status: rancangan [D] (perlu disetujui pemilik). SQL diuji di Postgres sementara; belum dipasang di Supabase.

Dasar: `01_mekanisme.md` §7 (link tanpa akun, 12 jam, hasil terkunci, bisa diisi offline), §9 (nama panggilan saja), §12; `skills/backend-data/SKILL.md`.

## Alur

1. HP pemilik membuat dua token acak dan satu kunci enkripsi, mengenkripsi daftar bahan, lalu memanggil `relay_buat`.
2. Link yang dibagikan lewat WA berisi token karyawan dan kunci di belakang tanda `#`. Bagian itu tidak dikirim browser ke server.
3. Halaman karyawan memanggil `relay_buka`, membuka enkripsi di HP karyawan, lalu mengirim hasil terenkripsi lewat `relay_kirim`. Hanya bisa sekali.
4. HP pemilik memanggil `relay_ambil`, menyimpan hasilnya, lalu memanggil `relay_hapus`.

Siapa pun yang memegang link bisa mengisi hitungan. Karena itu hasil tetap berstatus "Menunggu disetujui".

## Data yang keluar dari HP

| Data | Bentuk di server | Lama simpan |
|---|---|---|
| Nama usaha, nama bahan, satuan, lokasi | terenkripsi, tidak terbaca server | sampai diterima pemilik; bila tidak dikirim, 24 jam |
| Jumlah hitungan, nama panggilan, jam | terenkripsi, tidak terbaca server | sampai diterima pemilik, paling lama 7 hari [D] |
| Token karyawan dan pemilik | hash SHA-256 | sama dengan barisnya |
| Waktu dibuat dan dikirim | terbaca | sama dengan barisnya |

Angka "seharusnya" tidak pernah ikut dikirim (hitung buta). Alamat IP bisa tercatat di log Supabase; lama simpannya belum dicek.

## Keadaan gagal

- **Tanpa sinyal di HP karyawan:** hasil disimpan di browser dan dikirim saat tersambung. Diterima sampai 24 jam sejak link dibuat [D].
- **Relay mati atau proyek dijeda:** pemilik tetap bisa menghitung di HP sendiri. Aplikasi menawarkan itu, bukan layar buntu.
- **HP pemilik tidak dibuka lebih dari 7 hari:** hasil terhapus dan perlu dihitung ulang.

## Belum selesai

- Pembatas permintaan per alamat, supaya tabel tidak bisa dibanjiri orang luar. Wajib ada sebelum rilis.
- Jadwal `relay.bersihkan()` tiap jam (pg_cron), dipasang bersama proyek Supabase.
- Tempat menaruh halaman web karyawan.
