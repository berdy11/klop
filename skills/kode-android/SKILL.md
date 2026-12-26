---
name: kode-android
description: Cara merakit, menguji, dan mengubah aplikasi Android Kloply (Kotlin dan Compose di `aplikasi/`), termasuk halaman link hitung di `web/`. Berisi alur GitHub Actions, cara membaca hasil uji emulator, dan jebakan yang pernah terjadi di papan ketik, TalkBack, basis data HP, dan APK. Pakai sebelum menulis atau mengubah kode, tes, atau alur rakitan.
---

# Skill: kode Android

## Baca dulu

1. `G:/Klop/AGENTS.md` dan `G:/Klop/PROGRES.md`
2. Skill bidangnya: `ui-visual` dan `ux-interaksi` untuk layar, `mekanisme-rumus` untuk hitungan, `backend-data` untuk data, `bahasa/SKILL.md` untuk teks
3. `G:/Klop/aplikasi/catatan_pustaka.md` sebelum menambah pustaka

## Merakit dan menguji

- **Komputer pemilik tidak punya alat Android, Java, Node, atau Python.** Semuanya dirakit di GitHub Actions. Pakai cabang untuk mencoba, lalu gabungkan ke `main` setelah lolos.

| Alur | Isinya |
|---|---|
| `aplikasi.yml` | Tes mesin hitung, tes dan potret layar, lint, APK. Nomor versi = nomor rakitan |
| `fitur.yml` | Delapan emulator (Android 8, 9, 13, 16, dan rakitan rilis): fitur inti dan semua isian. Sekitar 45 menit. Bisa disaring: `gh workflow run fitur.yml --ref <cabang> -f hanya="promo\|rutin"` |
| `perangkat.yml` | Kelancaran gerak |
| `relay.yml`, `usaha.yml` | Server link hitung; akun dan cadangan |
| `ponsel.yml`, `iphone.yml` | Halaman karyawan di Chrome Android dan di simulator iPhone |

- **Uji yang disaring tidak menggantikan uji lengkap.** Di putaran lengkap datanya sudah lain, misalnya kartu "Penjualan" di Beranda hilang setelah laporan pertama ada. Untuk meniru keadaan itu, sertakan "catatan tim" di saringannya.
- **Emulator bukan satu-satunya bukti** (perintah pemilik, 26 Des 2026). Baca `skills/agen/uji-tanpa-bergantung-emulator/SKILL.md` sebelum menulis "selesai".
- **Emulator kadang mati sendiri** (`bad color buffer handle`). Bila catatannya menulis "emulator mati", ulangi. Bila "emulator masih hidup", periksa gambar `gagal_*` di hasilnya.
- Uji isian memakai layar 720 × 1280 dan penggambar `swangle_indirect`; penggambar biasa mati di layar sekecil itu.
- Alur iPhone yang berstatus "cancelled" berarti tidak kebagian mesin; ulangi.
- **Potret layar dilihat dengan mata** sebelum diserahkan: 320 dan 360 dp, gelap, dan huruf 200%.

## Menyamakan dengan prototipe

- Potret prototipe dan potret layar aplikasi disandingkan satu per satu, lalu dibandingkan juga angkanya: tiap potret punya `<nama>.txt` berisi letak, ukuran, ketebalan, tinggi baris, dan warna tiap tulisan. Mata sering melewatkan beda 400 dan 500.
- **Huruf memakai satu berkas per ketebalan** (`res/font/inter_*`). Huruf variabel tampil tebal di Robolectric, tetapi rata tipis di sebagian HP.
- Tinggi baris memakai `LineHeightStyle(Center, Trim.None)` di `gaya()` supaya sama dengan CSS. Kartu WhatsApp (`KartuWa.kt`) sengaja memakai bawaan lama, karena gambarnya sudah disetujui dan ukurannya tetap.
- Nama baris yang membuka sesuatu, sakelar, dan tombol tulisan memakai `HurufKloply.label`; judul di dalam kartu memakai `judul`. Jangan memakai `isi` atau `kecil` untuk itu.
- Kartu yang bergeser bisa berhenti di balik bilah tab, lalu ketukan di tes mengenai tab. Gulir ke tulisannya sendiri, atau panggil aksinya dengan `performSemanticsAction`.
- `clip()` pada wadah memotong gambar yang sengaja keluar sedikit, misalnya titik di ujung grafik. Untuk area tanpa kartu yang bisa diketuk, pakai `tekan(sumber)` tanpa `clip`.

## Git

- Setelah commit, git kadang merapikan penyimpanannya sendiri di latar belakang. Perintah yang berjalan bersamaan bisa menulis "unknown object type". Tunggu sebentar, lalu pastikan dengan `git fsck --full`; jangan menghapus apa pun di `.git`.

## APK

- Untuk dicoba, ambil jenis rakitan `uji`, bukan debug (debug memang lambat).
- Kunci APK uji tetap, disimpan di luar repo dan sebagai rahasia GitHub. Jangan diganti, supaya APK baru bisa dipasang di atas yang lama.
- Izin rakitan rilis hanya `INTERNET`, `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`, dan `VIBRATE`. Izin baru harus lolos `kebijakan/google_play.md`.

## Papan ketik

- Setiap layar penuh yang punya isian harus menyempit dengan `papanKetik()`, `jarakBawah()`, atau `KakiLayar`. Rapor Menu pernah terlewat. Tingginya jangan dihitung dua kali.
- Jarak gulir isian (`BeriJarak` di `tema/Tema.kt`) tidak boleh melebihi ruang bawah wadahnya, 24 dp di `Lembar`. Kalau lebih, isian terakhir tidak digulir.
- Di layar di bawah 720 dp, keterangan lembar dan tombol kedua menyingkir selama papan ketik terbuka (`LokalSempit`). Jangan memindahkan judul lembar ke dalam guliran: isian di lembar lain terdorong keluar layar.
- Isian angka memilih isi lamanya saat disentuh, supaya angka baru menggantikan, bukan menyambung.
- Letak dari sistem tidak cukup untuk memeriksa isian; `isianUtuh` di `aplikasi/alat/fitur.py` membaca bingkainya dari gambar layar.
- Di Robolectric, papan ketik bisa ditiru di layar biasa dengan `ViewCompat.dispatchApplyWindowInsets` (contoh: `LayarTest.cariDiRaporNaikSaatPapanKetikTerbuka`). Di dalam lembar tidak bisa, karena jendelanya tidak pernah fokus; pakai layar yang dipendekkan (contoh: `MasukTest`).
- Link hitung di browser: tiga perilaku papan ketik ada di `server/relay/README.md`.

## Pembaca layar

- Jangan menyembunyikan isian atau tombol dengan `alpha(0f)`; TalkBack menganggapnya tidak ada.
- Kepala Beranda adalah isi pertama daftar (`KepalaBeranda.kt`), bukan lapisan di atasnya. Jangan dikembalikan.

## Data

- **Basis data HP** ada di `BasisData.kt`, sekarang versi 11. Tiap catatan, penjualan, dan hitungan punya `cabang`; `isi` di setiap buku hanya cabang yang sedang dibuka, `semua` untuk cadangan. Setiap perubahan menaikkan versinya, menambah langkah kenaikan dari semua versi lama, dan menambah tesnya di `BasisLama.kt`. Kolom baru ikut ke cadangan (`IsiCadangan.kt`) dan file ekspor (`Ekspor.kt`).
- **Angka tidak pernah berganti diam-diam.** Mengubah catatan yang sudah tersimpan selalu lewat `BukuTambahan.diubah`, dan bisa diurungkan.
- **Kosong bukan 0.** Yang belum diisi ditulis belum diisi, dan tidak ikut dihitung.
- Berkas SQL yang sudah dipasang di server tidak diubah. Perubahan ditulis sebagai berkas baru, dan dipasang hanya dengan izin pemilik.

## Kelancaran

- Latar, pudaran, dan kaca dibuat sekali lalu dipakai lagi (`drawWithCache`), bukan di setiap bingkai.
- Papan ketik dibuka setelah lembarnya selesai naik, dan layar di belakang lembar tidak ikut bergeser.

## Halaman web

- Mendorong `web/**` ke `main` langsung menerbitkannya di `go.kloply.cloud`. Coba dulu di cabang.
- Halaman privasi, syarat, dan hapus akun hanya terbit selama `web/identitas.properties` lengkap. Perbarui `berlaku` bila isinya berubah berarti.

## Checklist selesai

- [ ] Rakitan di `main` lolos, termasuk `fitur.yml` lengkap bila menyentuh layar atau data.
- [ ] Bug yang diperbaiki punya tes yang gagal sebelum diperbaiki.
- [ ] Potret layarnya sudah dilihat.
- [ ] Kartu periksa perilaku untuk layar baru ditulis di pesan commit.
- [ ] `PROGRES.md` diperbarui menurut `skills/agen/catat-sisa-kerja/SKILL.md`.
