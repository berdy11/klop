# AGENTS.md: aturan wajib untuk semua agen di proyek Klop

Klop adalah aplikasi Android untuk kafe dan resto kecil Indonesia. Klop menghitung selisih stok bahan dalam rupiah (seharusnya terpakai vs sebenarnya terpakai) dan menunjukkan kemungkinan sebabnya tanpa menuduh. Ringkasan proyek ada di `README.md`.

**Setiap agen wajib membaca file ini sampai habis sebelum mengerjakan apa pun.** Setelah itu, cari jenis pekerjaanmu di Peta Skill (§3), buka `SKILL.md` yang ditunjuk, lalu baca semua dokumen di kolom "Wajib dibaca" sebelum menulis atau mengubah file.

Format mengikuti konvensi AGENTS.md (https://agents.md/) dan Agent Skills (https://agentskills.io/specification). `CLAUDE.md` hanya mengimpor file ini.

## 1. Aturan mutlak

Aturan ini berlaku untuk semua jenis pekerjaan. Skill boleh menambah aturan, tetapi tidak boleh melonggarkannya.

1. **Setiap rumus dan angka harus bersumber, atau dikalibrasi pengguna.**
   - Beri label **[S]** (sesuai sumber, sebut rujukan dan halamannya) atau **[D]** (keputusan desain Klop, bukan standar).
   - Angka tanpa sumber tidak boleh dikarang. Jadikan isian yang ditimbang/diisi pengguna, atau tulis "belum ada sumber".
   - Angka [D] tidak boleh disebut "standar industri", baik di dokumen maupun di layar.
   - Hitungan sendiri diberi tanda "(perkiraan)".
2. **Bahasa Indonesia yang alami.**
   - Di dokumen, istilah teknis tetap dalam bentuk aslinya (variance, yield, HPP, food cost, salt, hash).
   - Di UI, pakai kata sehari-hari sesuai kosakata `00_konsep.md` §6 dan panduan di `bahasa/`. Tidak ada istilah Inggris di UI.
   - Semua teks yang dilihat pengguna (UI, notifikasi, listing Play Store) wajib mengikuti `G:/Klop/bahasa/SKILL.md`.
3. **Tidak menuduh pengguna atau karyawan.**
   - Hasil ditampilkan per bahan, bukan per orang.
   - Kata "pencurian" tidak pernah dipakai.
   - Selisih adalah petunjuk untuk diperiksa, bukan bukti untuk memotong gaji.
   - Merah tidak mendominasi. Angka kerugian tidak dirayakan, digetarkan, atau dikedipkan.
4. **Kenyamanan pengguna di atas fitur.**
   - Fitur yang menambah ketikan harus menghemat ketikan di tempat lain.
   - Selalu ada isian bawaan; pengguna mengoreksi, bukan mengisi dari nol.
   - Pengguna: pemilik kafe 25–40 tahun yang bukan akuntan, HP Android kelas menengah ke bawah, sinyal tidak stabil, urusan lewat WhatsApp.
5. **Tanpa ketergantungan eksternal yang tidak perlu.**
   - Offline-first. Netral merek kasir. Tidak wajib akun, KTP, atau laptop.
   - Server hanya untuk yang benar-benar tidak bisa dikerjakan di HP (relay link hitung, verifikasi langganan).
   - Pustaka baru harus punya alasan tertulis dan lisensi yang cocok.
6. **Hanya sumber legal.**
   - Unduh hanya dari penerbit resmi, repositori kampus, atau situs pemerintah.
   - Buku berhak cipta cukup disitasi, tidak diunduh.
   - Dilarang memakai shadow library (libgen, z-library, anna's archive, pdfdrive, scribd, dan sejenisnya).
7. **Jangan menyimpan rahasia atau kunci di repo.** Tidak ada API key, service account, keystore, token, atau file `.env` berisi nilai asli di folder proyek. Pakai contoh berisi placeholder.
8. **Perbedaan antar-dokumen diputuskan dan dicatat, bukan didiamkan.**
   - Bila dua dokumen bertentangan, pakai urutan prioritas di §2.
   - Tulis keputusannya di bagian "Keputusan atas perbedaan" pada dokumen ringkasan bidang itu: `02_rancangan_produk.md` §5 (produk/mekanisme/harga) atau `desain/00_desain_sistem.md` (desain). Sertakan topik, keputusan, dan alasan.
   - Keputusan baru yang belum disetujui pemilik ditulis sebagai **[D] (perlu disetujui pemilik)**.
9. **Jangan mengarang aturan atau temuan.** Kutipan harus bisa dicek ke sumbernya. URL yang disebut harus benar-benar dibuka. Kalau sumber tidak bisa dibuka, tulis begitu.
10. **Batas repo publik.** Keputusan pemilik, 19 Des 2026. Berlaku tanpa perlu konfirmasi ulang.
    - Repo `github.com/berdywanda-debug/klop` bersifat **publik**. Yang boleh masuk hanya:
      - kode;
      - aturan agen: `AGENTS.md`, `CLAUDE.md`, `skills/`, `bahasa/`, `desain/`;
      - mekanisme dan ilmu dasar: `01_mekanisme.md`, `ilmu/01_*`, `ilmu/02_*`, `referensi/INDEX*.md`;
      - catatan teknis.
    - **Dokumen bisnis hanya ada di lokal** (G:\Klop) dan diblokir `.gitignore`:
      - `00_konsep.md`, `02_rancangan_produk.md`, `03_harga.md`;
      - `ilmu/03_harga_riset.md`;
      - `riset/`.

      Bahan pihak lain juga tidak boleh di-commit: PDF referensi, screenshot pesaing, gambar referensi visual.
    - Jangan menyalin isi dokumen bisnis ke file publik. Yang dimaksud: analisis pesaing, kutipan ulasan, alasan harga, positioning, strategi akuisisi, dan celah pasar.
      - Harga paket boleh muncul di kode paywall, karena memang tampil di aplikasi.
      - Dokumen publik cukup menyebut "lihat dokumen lokal pemilik".
    - Agen yang bekerja dari clone publik (CI, cloud) tidak akan menemukan dokumen bisnis.
      - Bekerjalah dari dokumen publik, dan jangan menebak isi dokumen bisnis.
      - Bila pekerjaan benar-benar butuh dokumen bisnis, berhenti dan tanyakan kepada pemilik.
    - Sebelum commit, periksa `git status`. File baru yang berisi analisis bisnis ditambahkan ke `.gitignore`, bukan di-commit.
    - Jangan mengubah repo menjadi privat atau publik, dan jangan menghapus `.gitignore`, tanpa perintah pemilik.

## 2. Urutan prioritas bila dokumen bertentangan

Dari yang paling kuat:

1. Instruksi pemilik proyek di chat sesi saat ini.
2. `AGENTS.md` ini (aturan mutlak §1).
3. Bagian "Keputusan" yang sudah dicatat: `03_harga.md` (harga), `desain/00_desain_sistem.md` (desain), `02_rancangan_produk.md` §5.
4. Dokumen bidang dengan versi terbaru:
   - mekanisme: `01_mekanisme.md` (v0.2);
   - visual dan gerak: `desain/01_visual_warna.md`, `desain/02_motion_interaksi.md`;
   - bahasa: `bahasa/` (gaya dan kata umum UI).
5. `00_konsep.md`, lalu `02_rancangan_produk.md` (draf v0.1).
6. `ilmu/` sebagai bukti. Bila mekanisme bertentangan dengan sumber di `ilmu/`, **jangan diam-diam mengikuti salah satu**: catat sebagai perbedaan dan putuskan menurut aturan §1.1.
7. `riset/brief_agen.md` dan catatan lama (`catatan_backend_awal.md`): latar belakang saja.

Perbedaan yang sudah diketahui dan keputusannya:

| Topik | Keputusan | Dasar |
|---|---|---|
| Batas paket gratis (10 bahan di `00_konsep.md` §7 draf dan `02_rancangan_produk.md` §5; 15 bahan di `03_harga.md`) | **15 bahan**, riwayat 3 bulan | `03_harga.md` v1.0 lebih baru dan final |
| Masa kalibrasi ("2 minggu" di `ilmu/01` §9; "4 periode pertama" di `01_mekanisme.md` §3) | **4 periode pertama** [D] | `01_mekanisme.md` v0.2 |
| Kapan blur sungguhan dipakai (`01_visual_warna.md` §3.3 vs `02_motion_interaksi.md` §5.2) | Ikuti tabel tingkat perangkat di `02_motion_interaksi.md` §5.2 | `desain/00_desain_sistem.md` |
| Kosakata domain (`00_konsep.md` §6) vs kata umum UI (`bahasa/01_glosarium_ui.md`) | Istilah domain (Selisih, Bocor, Hitung stok, Rapor Menu, dll.) mengikuti `00_konsep.md` §6. Kata umum UI (Masuk, Simpan, Batal, dll.) mengikuti `bahasa/`. Bila keduanya menyebut kata yang sama secara berbeda: [D] (perlu disetujui pemilik) | Aturan ini |

## 3. Peta Skill

Semua skill ada di `skills/<nama>/SKILL.md`. Satu pekerjaan bisa memakai lebih dari satu skill; baca semuanya.

| Jenis pekerjaan | Skill | Wajib dibaca (selain AGENTS.md) |
|---|---|---|
| Mengubah konsep, fitur, positioning, peta fitur, nama, target pengguna | `skills/konsep-produk/SKILL.md` | `00_konsep.md`, `02_rancangan_produk.md`, `riset/ulasan_kompetitor.md`, `03_harga.md` |
| Rumus selisih, yield, toleransi, warna status, penyebab, Rapor Menu | `skills/mekanisme-rumus/SKILL.md` | `01_mekanisme.md`, `ilmu/01_food_cost_control.md`, `ilmu/02_menu_engineering.md`, `referensi/INDEX.md`, `referensi/INDEX_menu_engineering.md` |
| Riset apa pun: sumber ilmiah, pesaing, harga, pedoman desain, kebijakan | `skills/riset-sumber/SKILL.md` | `referensi/INDEX.md`, `ilmu/` (contoh format), `riset/ulasan_kompetitor.md` |
| Warna, kaca, tipografi, ikon, komponen, kontras, tingkat perangkat | `skills/ui-visual/SKILL.md` + `bahasa/SKILL.md` | `desain/00_desain_sistem.md`, `desain/01_visual_warna.md`, `desain/00_brief_desain.md` |
| Alur, motion, haptic, reduced motion, onboarding, empty state, error | `skills/ux-interaksi/SKILL.md` + `bahasa/SKILL.md` | `desain/02_motion_interaksi.md`, `desain/00_desain_sistem.md`, `01_mekanisme.md` §7, §11 |
| Screenshot Play Store, feature graphic, ikon toko, listing | `skills/aset-play-store/SKILL.md` + `bahasa/SKILL.md` | `bahasa/04_listing_play_store.md`, `00_konsep.md` §3, `desain/01_visual_warna.md` |
| Paket, harga, paywall, uji coba, halaman Gratis vs Pro | `skills/harga-paywall/SKILL.md` + `bahasa/SKILL.md` | `03_harga.md`, `ilmu/03_harga_riset.md` |
| Penyimpanan data, cadangan, relay, langganan di server | `skills/backend-data/SKILL.md` | `01_mekanisme.md` §12, `catatan_backend_awal.md` |
| Teks UI, istilah, tombol, notifikasi, terjemahan, lokalisasi | `bahasa/SKILL.md` (skill `bahasa-klop`) | `bahasa/00_panduan_gaya.md` dan file lain yang ditunjuk skill itu |

Bila pekerjaanmu tidak ada di tabel, baca `README.md` dan dokumen bidang yang paling dekat, lalu usulkan skill baru di `skills/README.md` sebagai [D] (perlu disetujui pemilik).

## 4. Urutan kerja proyek

1. Konsep dan mekanisme (v0.2 selesai, tinggal uji lapangan).
2. UI/UX (sedang berjalan: `desain/`, `bahasa/`).
3. Backend dan paywall (belum final, dibahas nanti).

Jangan melompat ke kode aplikasi sebelum pemilik meminta. Platform (Flutter atau Jetpack Compose) belum diputuskan.

## 5. Selesai berarti

- Semua angka baru berlabel [S] dengan rujukan, [D], atau (perkiraan).
- URL yang disebut sudah dibuka, dengan tanggal akses.
- Perbedaan dengan dokumen lain sudah dicatat dan diputuskan (§1.8).
- Hal yang butuh keputusan pemilik disebut di laporan akhir, bukan disembunyikan.
- Tidak ada file rahasia, tidak ada file dari sumber ilegal.
