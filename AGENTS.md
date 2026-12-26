# AGENTS.md: aturan wajib untuk semua agen di proyek Kloply

Kloply adalah aplikasi Android untuk kafe dan resto kecil. Kloply menghitung selisih stok bahan dalam rupiah (seharusnya terpakai vs sebenarnya terpakai) dan menunjukkan kemungkinan sebabnya tanpa menuduh. Ringkasan proyek ada di `README.md`.

**Setiap agen wajib membaca file ini sampai habis sebelum mengerjakan apa pun.**

**Sisa pekerjaan:** setelah membaca file ini, baca **`PROGRES.md`**. Isinya hanya yang belum selesai dan yang menunggu pemilik. Aturannya (keputusan pemilik, 25 Des 2026):
- Kerjakan satu butir sampai tuntas. Bila ada yang tersisa, tertunda, atau baru ditemukan, langsung tulis satu baris di sana. Konteks agen terbatas dan pemilik tidak bisa membaca ulang riwayat, jadi yang tidak tertulis dianggap hilang.
- Yang sudah selesai **dihapus**, bukan dicoret, dan tidak ada log. Riwayatnya ada di `git log`.
- **Setiap kali percakapan dipadatkan (compacted) atau dilanjutkan, baca ulang** `PROGRES.md` dan `SKILL.md` yang terkait pekerjaannya sebelum meneruskan. Ringkasan percakapan bukan penggantinya.
- Cara lengkapnya: `skills/agen/catat-sisa-kerja/SKILL.md`.

Setelah itu, cari jenis pekerjaanmu di Peta Skill (§3), buka `SKILL.md` yang ditunjuk, lalu baca semua dokumen di kolom "Wajib dibaca" sebelum menulis atau mengubah file.

**Pekerjaan UI/UX** (layar, komponen, alur, prototipe, teks UI, aset toko): baca **`desain/00_aturan_tertinggi_uiux.md` paling awal**, sebelum skill apa pun. Isinya:
- aturan tertinggi untuk UI, yaitu Apple Human Interface Guidelines; aturan per topiknya disimpan di `desain/00_desain_sistem.md` bagian "Catatan HIG per topik": cek di sana dulu; bila topiknya belum ada, buka situs HIG, catat di tabel itu, lalu terapkan;
- aturan tertinggi kedua untuk UX, yaitu Laws of UX, Nielsen Norman Group, dan principles.design;
- semua aturan tampilan yang ditetapkan pemilik.

Keputusan pemilik, 20 Des 2026.

Format mengikuti konvensi AGENTS.md (https://agents.md/) dan Agent Skills (https://agentskills.io/specification). `CLAUDE.md` hanya mengimpor file ini dan `PROGRES.md`, jadi keduanya ikut terbaca lagi setelah percakapan dipadatkan.

## 0. Aturan tertinggi: riset dulu, baru membuat

Keputusan pemilik, 23 Des 2026. Berlaku untuk semua pekerjaan: konsep, fitur, UI, UX, bahasa, frontend, harga, dan aset toko.

1. **Jangan membuat atau memutuskan apa pun yang tidak didasarkan pada hasil riset.** Ini mencegah hal yang tidak relevan, seperti layar perkenalan dan Setup awal yang isinya dikarang (kolom "Qty2", QRIS untuk langganan, "ketuk Bagikan" di semua kasir).
2. **Urutannya:**
   - cari dulu di `ilmu/`, `riset/`, `desain/`, dan `bahasa/`;
   - bila belum ada, lakukan riset menurut `skills/riset-sumber/SKILL.md` dan simpan hasilnya;
   - tulis keputusan dengan rujukan ke hasil riset itu;
   - baru membuat.
3. **Isi contoh juga termasuk:** nama kolom, harga, takaran, jam, jumlah, durasi, dan alur harus mencerminkan keadaan nyata dan cocok antar layar.
4. **Bila buktinya tidak ditemukan,** tulis "belum ada bukti", tandai sebagai dugaan, dan minta keputusan pemilik sebelum membuatnya. Jangan menutup kekosongan dengan karangan.
5. **Instruksi langsung pemilik tetap dijalankan.** Bila riset bertentangan dengan instruksi itu, sampaikan faktanya.
6. **Setiap serah terima menyebut dasar risetnya** (file dan bagian), serta apa yang masih dugaan.
7. **Tugas agen disimpan sebagai skill.** Setiap tugas agen yang bisa dipakai ulang ditulis atau diperbarui di `skills/agen/<nama>/SKILL.md`, dengan isi umum supaya bisa dipakai di proyek aplikasi lain. Jangan memasukkan data atau keputusan bisnis Kloply ke sana. Keputusan pemilik, 23 Des 2026.
8. **Pikirkan perilaku pengguna sebelum membuat apa pun.** Jawab kartu periksa di `desain/04_perilaku_pengguna.md` §3 secara tertulis (malas, ingin cepat, mudah, tangan kanan dan jempol, terputus, salah tekan, tidak membaca, kondisi buruk), lalu sertakan jawabannya di serah terima. Ini pertimbangan utama setiap agen. Keputusan pemilik, 24 Des 2026.

**Kebijakan Google Play:** aturan bertanda WAJIB di `kebijakan/google_play.md` berlaku untuk semua layar, kode, dan listing. Bila bertentangan dengan aturan desain, laporkan ke pemilik. Keputusan pemilik, 23 Des 2026.

## 1. Aturan mutlak

Aturan ini berlaku untuk semua jenis pekerjaan. Skill boleh menambah aturan, tetapi tidak boleh melonggarkannya.

1. **Setiap rumus dan angka harus bersumber, atau dikalibrasi pengguna.**
   - Beri label **[S]** (sesuai sumber, sebut rujukan dan halamannya) atau **[D]** (keputusan desain Kloply, bukan standar).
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
   - Server hanya untuk yang benar-benar tidak bisa dikerjakan di HP: relay link hitung, verifikasi langganan, data bersama dan cadangan milik pengguna yang masuk dengan akun (keputusan pemilik, 23 Des 2026; `server/usaha/README.md`), serta membaca laporan yang tidak dikenali HP dengan AI setelah pengguna menyetujuinya (keputusan pemilik, 26 Des 2026; `server/baca/README.md`).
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
    - Repo `github.com/berdy11/klop` bersifat **publik**. Yang boleh masuk hanya:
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
| Nama dan target pasar | **Kloply**, satu aplikasi universal. Keputusan pemilik, 23 Des 2026; menggantikan nama "Klop" dan rencana aplikasi global terpisah. ID paket `app.kloply`. Folder `G:\Klop`, repo `berdy11/klop`, dan catatan lama tetap memakai nama lama | Instruksi pemilik |
| Alamat web dan nama yang tampil sama di semua negara (domain, link yang dibagikan, ID toko) | Netral bahasa: bukan kata Indonesia, dan bahasa halamannya tidak ditulis di alamat. Teks di dalam halaman yang diterjemahkan | Instruksi pemilik, 25 Des 2026 (target Kloply global) |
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
| Teks UI, istilah, tombol, notifikasi, terjemahan, lokalisasi | `bahasa/SKILL.md` (skill `bahasa-kloply`) | `bahasa/00_panduan_gaya.md` dan file lain yang ditunjuk skill itu |
| Merancang, menulis kode, atau merilis aplikasi Android (layar beli, izin, privasi, akun, listing) | Skill bidangnya + `skills/agen/riset-kebijakan-google-play/SKILL.md` saat meninjau ulang | `kebijakan/google_play.md` |
| Menulis atau menguji kode aplikasi (Kotlin, Compose, tes, alur rakitan, APK, halaman web) | `skills/kode-android/SKILL.md` + skill bidangnya | `kebijakan/google_play.md`; `aplikasi/catatan_pustaka.md` bila menambah pustaka |
| Mengubah atau meminta persetujuan aturan sementara `[D]` di aplikasi | Skill bidangnya | `desain/05_aturan_sementara.md` |
| **Semua pekerjaan:** awal sesi, setelah percakapan dipadatkan, dan sebelum menyerahkan | `skills/agen/catat-sisa-kerja/SKILL.md` | `PROGRES.md` |
| Memahami perilaku pengguna sebelum membuat layar, alur, atau fitur | `skills/agen/riset-perilaku-pengguna/SKILL.md` | `desain/04_perilaku_pengguna.md` |
| Mengaudit kenyamanan jempol, salah tekan, dan salah simpan sebelum dipindahkan ke kode | `skills/agen/audit-jempol-dan-simulasi/SKILL.md` | `desain/00_aturan_tertinggi_uiux.md` butir 82–86 |
| Menyatakan perbaikan aplikasi selesai, atau mencari penyebab keluhan yang tidak terlihat di emulator | `skills/agen/uji-tanpa-bergantung-emulator/SKILL.md` | `skills/kode-android/SKILL.md` |
| Membaca data corong yang disalin pemilik dan menentukan perbaikan aplikasi | `skills/agen/analisa-performa-apps/SKILL.md` | Rencana event di dokumen lokal pemilik |
| Email otomatis (kode masuk, pemberitahuan akun), SMTP, domain pengirim | `skills/agen/templat-email/SKILL.md` + `bahasa/SKILL.md` | `server/email/README.md` |
| Meluncurkan agen riset, ilustrasi, atau prompt gambar | `skills/agen/README.md`, lalu skill yang ditunjuk | `skills/agen/agen-riset-dasar/SKILL.md` |

Bila pekerjaanmu tidak ada di tabel, baca `README.md` dan dokumen bidang yang paling dekat, lalu usulkan skill baru di `skills/README.md` sebagai [D] (perlu disetujui pemilik).

## 4. Urutan kerja proyek

1. Konsep dan mekanisme: v0.2 selesai, tinggal uji lapangan.
2. UI/UX dan aplikasi satu usaha: selesai dan lolos uji mesin.
3. Cabang, langganan, dan rilis: lihat `PROGRES.md`.

Pemilik meminta kode aplikasi dimulai pada 23 Des 2026. Platform: **Kotlin + Jetpack Compose** di folder `aplikasi/`, dirakit dan diuji oleh GitHub Actions (`.github/workflows/`). Server memakai **Supabase** (instruksi pemilik, 23 Des 2026), dengan batas di `skills/backend-data/SKILL.md`. Paywall tetap menunggu perintah pemilik.

## 5. Selesai berarti

- Semua angka baru berlabel [S] dengan rujukan, [D], atau (perkiraan).
- URL yang disebut sudah dibuka, dengan tanggal akses.
- Perbedaan dengan dokumen lain sudah dicatat dan diputuskan (§1.8).
- Hal yang butuh keputusan pemilik disebut di laporan akhir, bukan disembunyikan.
- Tidak ada file rahasia, tidak ada file dari sumber ilegal.
- `PROGRES.md` sudah diperbarui: yang selesai dihapus, yang tersisa ditulis (daftar periksa di `skills/agen/catat-sisa-kerja/SKILL.md`).
