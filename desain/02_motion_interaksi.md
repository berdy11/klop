# Kloply: motion dan interaksi

Status: **v0.1 (19 Des 2026)**. Dokumen ini untuk agen desain, UI, dan engineering. Platform (Flutter atau Compose) belum diputuskan, jadi semua token ditulis netral, lalu diberi catatan implementasi untuk keduanya.

Bacaan dasar: `00_brief_desain.md`, `../01_mekanisme.md` (bagian 1–3, 7, 10, 11), `../02_rancangan_produk.md` (bagian 1, navigasi).

Arti label:
- **[S]** = diambil dari sumber resmi atau teknis (daftar di bagian 6).
- **[D]** = keputusan desain Kloply. Angkanya milik kita, bukan standar.

---

## 1. Prinsip motion Kloply

Pengguna Kloply membuka aplikasi untuk melihat **uang yang hilang**. Gerak di layar ikut membentuk rasa: panik atau tenang, dituduh atau dibantu. Lima prinsip ini berlaku di semua layar.

1. **Gerak menjelaskan, bukan menghias.** Setiap animasi harus menjawab satu pertanyaan: *apa yang berubah, dari mana, ke mana?* Kalau tidak menjawab apa pun, hapus. Apple HIG: *"Don't add motion for the sake of adding motion."* [S]

2. **Tenang di depan angka uang.** Angka kerugian tidak dirayakan, tidak digetarkan, tidak berkedip merah, dan tidak memantul (tanpa *overshoot*). Gerak yang memantul cocok untuk tombol, bukan untuk "Rp hilang". Karena itu Kloply memakai skema **Standard** Material 3, bukan Expressive. M3 sendiri menyebut Standard untuk produk utilitarian dan Expressive sebagai skema yang *"overshoots the final values to add bounce"*. [S] Pilihan skemanya [D].

3. **Jujur soal proses.** Loading menampilkan langkah yang benar-benar sedang dikerjakan, dengan angka nyata ("Mencocokkan menu 34/52"). Tidak ada progres palsu, tidak ada jeda buatan supaya terlihat "sedang berpikir", dan tidak ada spinner untuk kerja yang selesai di bawah 1 detik. NN/g: di bawah 1 detik, indikator justru terasa seperti kedipan. [S]

4. **Cepat untuk yang sering, lebih leluasa untuk yang jarang.** Hitung stok bisa berarti 50–100 ketukan per sesi, jadi setiap animasinya ≤150 ms dan tidak pernah menahan input. Laporan mingguan muncul sekali seminggu, jadi boleh sampai 500–600 ms. Apple HIG: *"generally avoid adding motion to UI interactions that occur frequently."* [S]

5. **Selalu bisa dipotong dan dimatikan.** Semua gerak spasial memakai spring supaya bisa diinterupsi tanpa patah. Spring menjaga kecepatan tetap kontinu saat target berubah. [S] Tidak ada animasi yang harus ditunggu selesai sebelum pengguna bisa mengetuk. Setiap animasi punya versi *reduced motion* yang informasinya setara. Status tidak pernah disampaikan hanya lewat gerak.

---

## 2. Token motion

### 2.1 Durasi (untuk tween/kurva)

| Token Kloply | ms | Padanan M3 [S] | Dipakai untuk |
|---|---|---|---|
| `dur.instant` | 0 | — | Versi reduced motion, perubahan nilai saat mengetik |
| `dur.xs` | 100 | short2 | Feedback tekan, ganti digit, warna ikon |
| `dur.s` | 150 | short3 | Fade kecil, chip terpilih, snackbar masuk |
| `dur.m` | 250 | medium1 | Isi tab berganti, kartu masuk, progres bar |
| `dur.l` | 350 | medium3 | Sheet bawah, grafik per batang, perubahan posisi titik Rapor |
| `dur.xl` | 500 | long2 | Container transform layar penuh, count-up angka utama |

**Batas keras [D]:**
- Aksi yang sering dilakukan (tab, tekan, hitung stok): **≤ 250 ms**.
- Satu "koreografi" utuh, misalnya laporan baru masuk lengkap dengan grafik: **≤ 900 ms total** dari frame pertama sampai diam.
- Tidak ada animasi UI di atas 600 ms kecuali indikator proses yang memang menunggu kerja nyata.

### 2.2 Easing (kurva cubic-bezier)

Nilai dari dokumentasi Material Components Android. [S]

| Token Kloply | cubic-bezier | Nama M3 | Kapan |
|---|---|---|---|
| `ease.standard` | (0.2, 0, 0, 1) | Standard | Elemen yang mulai dan berakhir di layar (pindah, ubah ukuran) |
| `ease.enter` | (0, 0, 0, 1) | Standard decelerate | Elemen kecil masuk layar, count-up angka |
| `ease.exit` | (0.3, 0, 1, 1) | Standard accelerate | Elemen keluar layar (snackbar, sheet ditutup) |
| `ease.enterEmph` | (0.05, 0.7, 0.1, 1) | Emphasized decelerate | Hanya untuk layar penuh yang masuk (detail bahan) |
| `ease.exitEmph` | (0.3, 0, 0.8, 0.15) | Emphasized accelerate | Pasangan `enterEmph` saat keluar |
| `ease.linear` | (0, 0, 1, 1) | Linear | Hanya shimmer dan indikator putar. Jangan dipakai untuk benda yang bergerak |

### 2.3 Spring

Kloply memakai skema **Standard** M3. Nilai dari MDC-Android (`motionSpring*`). [S]

| Token Kloply | damping ratio | stiffness | Kurva pengganti untuk web/tween (M3, Standard) [S] | Dipakai untuk |
|---|---|---|---|---|
| `spring.fast.spatial` | 0.9 | 1400 | (0.27, 1.06, 0.18, 1.00), 350 ms | Indikator tab, tombol, chip, pantulan balik setelah tekan |
| `spring.default.spatial` | 0.9 | 700 | (0.27, 1.06, 0.18, 1.00), 500 ms | Sheet bawah, kartu bergeser, titik Rapor pindah posisi |
| `spring.slow.spatial` | 0.9 | 300 | (0.27, 1.06, 0.18, 1.00), 750 ms | Layar penuh (container transform), jarang dipakai |
| `spring.fast.effects` | 1.0 | 3800 | (0.31, 0.94, 0.34, 1.00), 150 ms | Warna dan opacity komponen kecil |
| `spring.default.effects` | 1.0 | 1600 | (0.34, 0.80, 0.34, 1.00), 200 ms | Warna status bahan, scrim sheet |
| `spring.slow.effects` | 1.0 | 800 | (0.34, 0.88, 0.34, 1.00), 300 ms | Isi layar penuh yang diganti |

Aturan pakai:
- **Bergerak** (posisi, ukuran, sudut, rotasi) → spring *spatial*. Damping 0.9 hanya memberi lewat sangat kecil, hampir tak terlihat.
- **Berubah rupa** (warna, opacity) → spring *effects*. Damping 1.0, jadi tidak pernah lewat batas. M3: *"where there shouldn't be any overshoot."* [S]
- **Angka uang dan grafik nilai** → tween `ease.enter` atau spring effects. **Dilarang** memakai spring spatial, karena batang atau angka kerugian yang memantul ke atas target sama dengan menampilkan angka yang salah sesaat. [D]
- Kurva pengganti hanya untuk animasi yang tidak diinterupsi dan tidak mengikuti jari. Untuk gestur, wajib spring asli. [S]

### 2.4 Catatan implementasi

**Jetpack Compose**
- `spring(dampingRatio = 0.9f, stiffness = 1400f)` dan seterusnya. Konstanta bawaan `Spring.StiffnessMedium` bernilai 1500 dan `StiffnessMediumLow` bernilai 400 [S]. Nilainya dekat, tapi pakai token Kloply supaya Flutter dan Compose sama.
- `CubicBezierEasing(0.2f, 0f, 0f, 1f)` untuk `tween`.
- Material3 Compose punya `MotionScheme` (standard/expressive) [S]. Set ke standard di `MaterialTheme`, lalu cek versi library saat implementasi.
- Animasikan lewat `Modifier.graphicsLayer { scaleX; alpha; translationY }`, bukan dengan mengubah ukuran layout.

**Flutter**
- Spring: `SpringDescription.withDampingRatio(mass: 1, stiffness: 1400, ratio: 0.9)` dengan `AnimationController.animateWith(SpringSimulation(...))`.
- Kurva: `Cubic(0.2, 0, 0, 1)`.
- Spring Material (motion physics) **belum tersedia di Flutter** menurut halaman M3 per Mei 2025 [S]. Jadi token di atas didefinisikan sendiri.
- Untuk animasi deklaratif: implicit animations (`AnimatedContainer`, `AnimatedOpacity`, `TweenAnimationBuilder`).
- `flutter_animate` 4.5.2 menyediakan fade/scale/slide/shimmer [S]. Rilis terakhirnya sekitar dua tahun lalu, dan halamannya tidak menyebut reduced motion, jadi bungkus dengan pengecekan sendiri.
- Paket resmi `animations` menyediakan `OpenContainer` (container transform), `SharedAxisTransition`, dan `FadeThroughTransition`.

---

## 3. Katalog interaksi Kloply

Format setiap entri: **Pemicu → Animasi (properti · durasi · easing/spring) → Haptic → Reduced motion.**

Konstanta haptic memakai nama `HapticFeedbackConstants` Android [S]. Padanan di Compose: `HapticFeedbackType.*`, sebagian besar ditambahkan di Compose UI 1.8.0 [S]. Di Flutter, padanan terdekatnya adalah `HapticFeedback.selectionClick()` dan sejenisnya, karena Flutter tidak memetakan langsung ke konstanta Android [S]. Untuk `CONFIRM`/`REJECT` yang presisi, panggil lewat platform channel.

**Aturan umum haptic [D], berdasarkan prinsip Android [S]:**
- Haptic hanya untuk **konfirmasi perubahan status** dan **ambang gestur**. Tidak untuk setiap ketukan.
- Untuk event yang sering, efeknya harus sangat halus. Android: *"Given the choice of buzzy haptics or no haptics for touch feedback, choose no haptics."* [S] Jadi jangan memakai getaran `vibrate(ms)`. **Diganti 25 Des 2026:** di perangkat tanpa konstanta API 30+/34+ dipakai konstanta lama yang sepadan, bukan tanpa haptic, karena pemilik meminta getarnya terasa. Daftarnya di `03_gerak_aksi_dan_suara.md` §10, yang mendahului "di bawah API 34: tanpa haptic" di bagian lain dokumen ini.
- Selalu hormati setelan sentuhan pengguna. Jangan pakai `FLAG_IGNORE_GLOBAL_SETTING`; flag ini memang sudah tidak berlaku untuk aplikasi biasa sejak API 33. [S]
- **Tidak ada haptic yang terikat pada angka kerugian.** Getaran saat "Rp hilang" muncul terasa seperti alarm atau hukuman.

---

### 3.1 Pindah tab, bottom nav pil

- **Pemicu:** ketuk tab Beranda · Hitung · Catat · Menu.
- **Animasi:**
  - **Indikator.** Pil oranye solid di belakang ikon aktif bergeser horizontal (`translationX`) dengan `spring.fast.spatial`.
  - **Morph [D].** Selama bergerak, lebar indikator meregang sampai **+20%** sebanding kecepatannya, lalu kembali ke bentuk pil saat berhenti. Efek "cairan" ini cukup halus untuk tidak jadi pertunjukan, dan menunjukkan arah perpindahan.
  - **Ikon dan label.** Ikon tab lama berubah dari putih ke abu, ikon baru dari abu ke putih (`spring.fast.effects`). **Label selalu tampil** di keempat tab. Pengguna bukan pengguna aplikasi berat, jadi ikon tanpa label tidak cukup [D].
  - **Isi layar: fade through.** Ini pola M3 untuk berpindah tujuan bottom nav [S]. Isi lama memudar dalam 100 ms (`ease.exit`). Isi baru muncul 150 ms kemudian dengan opacity 0→1 dan scale 0.98→1 (`dur.m`, `ease.enter`). Tidak ada slide kiri-kanan, karena tab adalah tujuan setara, bukan urutan.
  - **Posisi gulir setiap tab disimpan.** Ketuk tab yang sudah aktif → gulir ke atas dengan `spring.default.spatial`.
- **Haptic:** tidak ada. Tab diketuk puluhan kali sehari, dan bottom nav sistem Android juga tidak bergetar.
- **Reduced motion:** indikator langsung pindah tanpa geser dan tanpa morph. Warna ikon berganti dalam crossfade 100 ms. Isi layar langsung diganti.
- **Catatan:** pil nav kaca adalah **satu-satunya** permukaan yang boleh memakai blur realtime secara permanen (lihat bagian 5). Indikator oranye solid, bukan kaca, supaya kontras ikon putih aman.

### 3.2 Tekan kartu dan tombol

- **Pemicu:** jari menyentuh (*press down*), bukan saat dilepas.
- **Animasi:**
  - **Kartu kaca:** scale 1→**0.98** dan *state layer* putih 8% (mode terang) atau 10% (mode gelap) di atas kaca, dalam `dur.xs` (`ease.standard`). Saat dilepas, kembali dengan `spring.fast.spatial`.
  - **Tombol solid oranye:** scale 1→**0.96**, ditambah ripple terbatas (*bounded*) yang halus.
  - **Tanpa ripple di kartu kaca [D].** Ripple yang menyebar di atas blur terlihat kotor dan memaksa redraw area blur. State layer + scale lebih bersih.
  - Jika jari mulai menggulir, efek tekan dibatalkan dalam satu frame.
  - Efek tekan harus terlihat **paling lambat 1 frame (16 ms)** setelah sentuhan.
- **Haptic:** tidak ada untuk ketukan biasa. `LONG_PRESS` hanya jika tekan lama memicu aksi (mis. menu konteks bahan).
- **Reduced motion:** tanpa scale. State layer (perubahan warna, bukan gerak) tetap ada.

### 3.3 Angka utama "Bahan hilang minggu ini: Rp…" (count-up)

Ini angka paling sensitif di aplikasi.

- **Pemicu:** **hanya** saat ada laporan baru yang belum pernah dilihat, yaitu setelah hitung stok periode baru disetujui. Membuka aplikasi, berpindah tab, atau menggulir balik **tidak** memicu count-up.
- **Animasi, dengan aturan anti-drama [D]:**
  1. **Mulai dari angka periode sebelumnya, bukan dari Rp0.** Mulai dari nol membuat setiap minggu terasa seperti "kerugian baru menumpuk". Mulai dari angka lama menunjukkan perubahan yang sebenarnya.
  2. **Laporan pertama kali (belum ada periode lama):** tidak ada count-up. Angka muncul dengan fade 200 ms.
  3. **Durasi:** 500 ms (`dur.xl`) dengan `ease.enter`, jadi angka melambat menjelang akhir dan tidak berhenti mendadak.
  4. **Langkah tampilan:** dibulatkan ke Rp1.000 selama animasi. Nilai akhir tepat sampai rupiah.
  5. **Font memakai *tabular figures*** (lebar digit sama) supaya angka tidak bergoyang saat berubah.
  6. **Warna angka tetap netral** (warna teks utama), tidak memerah. Status disampaikan lewat chip terpisah di sebelahnya: ikon + label "Aman / Perhatikan / Cek", dengan crossfade warna `spring.default.effects`.
  7. Setelah angka diam, baris pembanding muncul dengan fade 150 ms: "Naik Rp120.000 dari minggu lalu" atau "Turun …". Panah ↑↓ dipakai sebagai teks, tanpa animasi.
  8. Batang pemecah "Sudah jelas sebabnya" dan "Belum jelas" tumbuh setelahnya (lihat 3.10).
- **Haptic:** tidak ada.
- **Aksesibilitas:** pembaca layar hanya membacakan **nilai akhir**. Nilai antara tidak diumumkan.
- **Reduced motion:** nilai akhir langsung tampil, crossfade 150 ms dari nilai lama.

### 3.4 Kartu bahan → detail bahan (container transform)

- **Pemicu:** ketuk kartu bahan di Beranda ("3 bahan bocor terbesar") atau di daftar.
- **Animasi:**
  - **Container transform M3** [S]: batas kartu berubah menjadi layar penuh, sudut 24→0 dp, dengan `spring.slow.spatial` (atau tween 400 ms `ease.standard` di platform tanpa spring).
  - **Isi:** konten kartu memudar dalam 30% pertama perjalanan. Konten detail muncul mulai 30% dan selesai di akhir.
  - **Nama bahan** dan **angka Rp bahan itu** dipasang sebagai *shared element*, jadi tetap terlihat sepanjang transisi dan mata tidak kehilangan pegangan.
  - **Selama transisi, wadah yang bergerak memakai permukaan solid (kaca palsu), bukan blur realtime.** Blur hanya diaktifkan lagi setelah diam.
  - **Kembali:** kebalikannya. Di Android 14+ dengan **predictive back** [S], detail mengikuti jari: scale turun sampai ~0.9 dan sudut membulat. Jika gestur dibatalkan, detail kembali penuh. Jika dilepas, detail menyusut ke kartu asalnya. Predictive back aktif secara bawaan untuk aplikasi yang ikut serta, dan animasi sistemnya tampil tanpa opsi developer sejak Android 15 [S].
- **Haptic:** tidak ada.
- **Reduced motion:** fade through 150 ms. Tanpa perubahan batas wadah.
- **Implementasi:**
  - Compose: `SharedTransitionLayout` + `Modifier.sharedBounds()` untuk wadah. Ini kasus "container transform" menurut dokumentasi resmi [S]. `sharedElement()` untuk nama dan angka. Batasan: tidak ada interop dengan `Dialog`/`ModalBottomSheet` berbasis View, dan pemotongan bentuk tidak dianimasikan otomatis [S].
  - Flutter: `OpenContainer` dari paket `animations`. Dukungan predictive back mengikuti versi Flutter yang dipakai; cek saat implementasi.

### 3.5 Skeleton shimmer saat memuat atau menghitung analisis

Dasar dari NN/g [S]:
- Skeleton hanya untuk pemuatan halaman penuh.
- Di bawah 1 detik tidak perlu indikator.
- Lebih dari 10 detik butuh indikator persen.
- Shimmer *"can potentially be distracting, annoying, or even create accessibility problems."*

Aturan Kloply [D]:
- **Kapan dipakai:** hanya dua tempat.
  - Beranda saat laporan dihitung ulang setelah data besar masuk.
  - Rapor Menu saat dihitung pertama kali.
  
  Data lokal (offline-first) harus tampil langsung tanpa skeleton.
- **Tunda 300 ms.** Jika data siap sebelum 300 ms, skeleton tidak pernah muncul. Jika sudah muncul, tampilkan **minimal 400 ms** supaya tidak berkedip.
- **Bentuk skeleton meniru tata letak asli:** blok angka besar, batang grafik, 3 baris bahan. Bukan hanya header dan latar, karena NN/g menyebut skeleton "frame-only" terasa seperti halaman rusak [S].
- **Shimmer:**
  - Satu sapuan gradien diagonal untuk **seluruh layar**, dihitung dalam koordinat layar sehingga semua blok tersapu serempak, bukan per blok.
  - Periode 1.400 ms, `ease.linear`.
  - Kontras rendah: sorotan +6% luminans di mode terang, +4% di mode gelap.
- **Batas 10 detik:** jika lewat 10 detik, shimmer berhenti dan diganti teks jujur ("Masih menghitung 214 transaksi…") serta progres persen.
- **Haptic:** tidak ada.
- **Reduced motion:** skeleton statis tanpa sapuan, ditambah teks kecil "Memuat…".

### 3.6 Proses "menganalisis" impor CSV

Ini bukan spinner. Ini daftar langkah yang sungguh dikerjakan aplikasi (lihat `01_mekanisme.md` bagian 5).

```
✓ Membaca file · 1.284 baris
✓ Mengenali kolom · kasir: Moka
● Memotong di jam tutup 22.00 · 37 transaksi setelah jam tutup dipindah ke periode berikutnya
○ Membuang duplikat
○ Mencocokkan nama menu
○ Menghitung bahan seharusnya terpakai
```

- **Pemicu:** file diterima lewat tombol Bagikan Android atau pemilih file.
- **Animasi:**
  - Setiap baris punya tiga keadaan: **menunggu** (lingkaran garis, abu), **berjalan** (indikator putar kecil 16 dp), **selesai** (centang digambar dengan *path trim* 200 ms `ease.enter`, lalu teks hasil muncul dengan fade 150 ms).
  - Langkah yang bisa dihitung memakai angka nyata: "Mencocokkan nama menu · 34/52", dengan bar tipis yang mengisi sesuai nilai sebenarnya. NN/g menganjurkan hitungan langkah dan deskripsi item saat ini [S].
  - **Tidak ada jeda buatan [D].**
    - Langkah yang selesai di bawah 150 ms ditandai selesai bersamaan dalam satu frame, tanpa animasi gambar centang satu per satu.
    - Jika seluruh proses selesai di bawah 600 ms, daftar langkah tidak ditampilkan sebagai animasi. Pengguna langsung melihat ringkasan hasil dengan daftar langkah yang sudah tercentang.
  - **Langkah yang perlu keputusan pengguna** (kolom ragu, menu perlu dicocokkan) menghentikan alur di langkah itu. Baris berubah menjadi kartu pertanyaan, mengembang dengan `spring.default.spatial`.
  - **Akhir:** tombol "Lihat hasil" muncul dengan fade dan geser naik 8 dp (`dur.m`).
- **Haptic:** `CONFIRM` di akhir, **hanya jika proses berjalan > 2 detik** (pengguna mungkin sudah mengalihkan pandangan). Selain itu tidak ada.
- **Reduced motion:** daftar yang sama. Centang langsung muncul tanpa digambar, indikator putar diganti titik statis + teks "sedang berjalan".

### 3.7 Input hitung stok

Konteksnya: tangan basah, gudang redup, target < 7 menit untuk 15 bahan (`01_mekanisme.md` bagian 7). **Kecepatan input menang atas keindahan.**

- **Tombol −/+**
  - **Pemicu:** ketuk.
  - **Animasi:** tekan sesuai 3.2. Digit berganti dengan *roll* vertikal: digit lama keluar 8 dp, digit baru masuk 8 dp (100 ms, `ease.standard`). Arah gerak mengikuti nilai: **+ naik, − turun**. Di sini gerak membawa informasi.
  - **Tekan lama:** nilai berulang otomatis dengan akselerasi (interval 400 → 80 ms). Animasi roll dimatikan selama pengulangan otomatis; angka langsung berganti.
  - **Haptic:** `SEGMENT_TICK` per perubahan (API 34+). Saat tekan lama: `SEGMENT_FREQUENT_TICK`, yang menurut Android sendiri *"expected to be very soft"* [S]. Di bawah API 34: tanpa haptic.
- **Chip ¼ · ½ · ¾**
  - **Animasi:** chip terpilih terisi oranye (crossfade `spring.fast.effects`) dan ikon ✓ muncul. Chip lain kembali ke kaca.
  - **Haptic:** `SEGMENT_TICK`.
- **Sukses per bahan** (ketuk "Lanjut" atau nilai dikonfirmasi):
  - Baris bahan mendapat centang (path trim 150 ms), lalu kartu bahan berikutnya masuk dengan **shared axis X**. Ini pola M3 untuk urutan [S]: maju geser dari kanan 30 dp + fade, `dur.m`. Mundur sebaliknya.
  - Saat lokasi berganti ("Kulkas bar" → "Rak kering"), judul lokasi crossfade 150 ms.
  - **Haptic:** tidak ada per bahan. Getar 15 kali dalam 7 menit berlebihan, dan centang visual sudah cukup.
- **Progres "9 dari 15"**
  - Bar tipis mengisi ke nilai baru, `dur.m` `ease.standard`.
  - Teks berganti langsung tanpa count-up.
  - Progres tidak pernah mundur kecuali pengguna kembali ke bahan sebelumnya.
- **Hitung buta:** tidak ada angka "seharusnya" yang muncul atau dianimasikan di layar ini (`01_mekanisme.md` bagian 7).
- **Reduced motion:** tanpa roll digit, tanpa geser antar-bahan (crossfade 100 ms), centang tanpa digambar.

### 3.8 Selesai hitung dan kirim

- **Pemicu:** bahan terakhir selesai → layar ringkasan ("15 bahan · dihitung oleh Rina · 22.14") → ketuk **Kirim**.
- **Animasi:**
  1. Tombol Kirim menyusut menjadi lingkaran (lebar → tinggi, `spring.fast.spatial`) yang berisi indikator putar.
  2. **Berhasil:** indikator berubah menjadi centang yang digambar 250 ms. Teks di bawahnya fade in: "Terkirim dan terkunci. Pemilik akan meninjau."
  3. **Offline:** lingkaran berubah menjadi ikon awan + jam, dengan teks jujur: "Tersimpan di HP ini. Otomatis terkirim saat ada sinyal." Tidak berpura-pura berhasil.
  4. Layar **tidak** ditutup otomatis dengan timer. Pengguna mengetuk "Selesai".
- **Haptic:** `CONFIRM` saat berhasil terkirim **atau** tersimpan offline. Keduanya adalah keberhasilan dari sisi penghitung. `REJECT` hanya jika penyimpanan lokal gagal (sangat jarang).
- **Tanpa confetti dan tanpa animasi perayaan.** Hasil hitung bisa berarti ada uang hilang.
- **Reduced motion:** tombol berganti langsung ke status akhir (ikon statis + teks).

### 3.9 Status bahan berubah warna

- **Pemicu:** laporan dihitung ulang dan status bahan berubah (Aman ↔ Perhatikan ↔ Cek).
- **Animasi:**
  - Warna chip crossfade dengan `spring.default.effects`.
  - **Ikon status berganti bentuk** (✓ → ! → ?), crossfade + scale 0.8→1 (`dur.s`), supaya perubahan terbaca tanpa warna.
  - Label teks berganti.
  - Jika status **naik** ke Cek, baris bahan mendapat sorotan latar sekali: opacity 0 → 8% → 0 selama 600 ms. Hanya sekali, tanpa pulsa berulang dan tanpa kedip.
  - Selama masa kalibrasi tidak ada status merah, jadi tidak ada animasi ke arah merah.
- **Haptic:** tidak ada.
- **Reduced motion:** langsung berganti, tanpa sorotan (ikon + label tetap menyampaikan perubahan).

### 3.10 Grafik batang seharusnya vs sebenarnya

- **Pemicu:** laporan baru pertama kali dilihat (aturan sama dengan 3.3). Saat kembali ke tab, grafik ditampilkan statis.
- **Animasi:**
  - Sumbu, garis dasar, dan label tampil **sejak awal** tanpa animasi. Kerangka acuan tidak boleh ikut bergerak.
  - **Urutan [D]:** batang **Seharusnya** tumbuh dulu (acuannya), lalu **Sebenarnya**, lalu segmen **Terbuang tercatat**.
  - Setiap batang tumbuh dari garis dasar (`scaleY` 0→1 berjangkar di bawah), 350 ms `ease.enter`, jeda antar-batang 60 ms.
  - **Tanpa overshoot.** Batang tidak boleh sesaat melewati nilainya.
  - Label selisih ("+1,2 kg · Rp84.000") muncul dengan fade 150 ms setelah batang terakhir diam.
  - Total ≤ 600 ms.
- **Interaksi:** ketuk batang → tooltip kaca kecil muncul dengan fade + scale 0.95→1 (`dur.s`).
- **Haptic:** tidak ada.
- **Reduced motion:** grafik tampil utuh dengan fade 150 ms.

### 3.11 Rapor Menu: kuadran muncul

- **Pemicu:** membuka kartu Rapor Menu setelah syarat tampil terpenuhi (`01_mekanisme.md` bagian 10).
- **Animasi:**
  - **Garis ambang** (popularitas 70% dan acuan CM) dan label empat kuadran (Andalan, Laris untung tipis, Untung besar kurang laku, Kurang laku untung kecil) tampil dulu dengan fade 150 ms.
  - Titik menu muncul **di posisi akhirnya**, dengan fade + scale 0.6→1. Jeda antar-titik 20 ms, total ≤ 400 ms.
  - **Titik tidak terbang dari tengah [D].** Gerak dari tengah memberi kesan nilai berubah, padahal tidak.
  - **Ganti periode** (item sama, nilai baru): titik **bergerak** ke posisi baru dengan `spring.default.spatial`. Di sini gerak bermakna, karena menunjukkan menu naik atau turun kelas. Titik yang pindah kuadran mendapat label kecil "pindah ke Andalan".
  - **Ganti kelompok** (kopi → non-kopi): itemnya berbeda, jadi pakai fade through, bukan gerak.
  - Item "nyaris" atau "rawan turun": ditandai di daftar, bukan di balon.
- **Haptic:** tidak ada. Memilih titik dengan ketukan memakai `SEGMENT_TICK` hanya saat menggeser pilihan antar-titik dengan jari.
- **Reduced motion:** titik langsung di posisi. Ganti periode memakai crossfade.

### 3.12 Pull-to-refresh

Karena aplikasi offline-first, "refresh" berarti menarik hasil link hitung karyawan dan menghitung ulang, bukan mengunduh ulang semuanya.

- **Pemicu:** tarik layar Beranda atau Hitung ke bawah.
- **Animasi:**
  - Lingkaran kaca kecil turun mengikuti jari. Busur oranye di dalamnya terisi **sebanding jarak tarik** (determinate), sehingga pengguna tahu kapan cukup.
  - Lewat ambang: busur penuh. Dilepas: busur berputar (indeterminate) sampai selesai.
  - **Hasil:** "2 hitungan baru masuk" atau "Sudah terbaru · 22.14", berupa teks di bawah header selama 2 detik lalu memudar.
- **Haptic:** `GESTURE_THRESHOLD_ACTIVATE` saat ambang terlewati, `GESTURE_THRESHOLD_DEACTIVATE` jika jari mundur. Konstanta ini memang dibuat untuk pull-to-refresh [S]. Hanya API 34+; di bawahnya tanpa haptic.
- **Reduced motion:** tanpa putaran. Busur statis + teks "Memperbarui…".
- **Implementasi:** Compose `PullToRefreshBox`; Flutter `RefreshIndicator` dengan indikator kustom.

### 3.13 Sheet bawah

- **Pemicu:** aksi sekunder (pilih satuan, catat terbuang, filter, konfirmasi impor).
- **Animasi:**
  - Masuk: geser naik dengan `spring.default.spatial`. Scrim gelap memudar dengan `spring.default.effects` (opacity 0 → 32%).
  - Tarik ke bawah: sheet mengikuti jari 1:1. Dilepas dengan kecepatan tinggi atau lewat 40% tinggi → tutup. Di bawah itu → kembali dengan spring.
  - Tutup: `ease.exit`, 200 ms.
  - **Predictive back:** sheet turun sebanding progres gestur kembali.
  - **Blur latar:** jika perangkat lolos syarat blur (bagian 5), lapisan blur dipasang dengan radius tetap dan **hanya opacity-nya** yang dianimasikan. **Radius blur tidak pernah dianimasikan.**
- **Haptic:** tidak ada.
- **Reduced motion:** fade 150 ms tanpa geser. Gestur tarik tetap bekerja, karena geraknya dikendalikan pengguna sendiri. WCAG membebaskan gerak yang dikendalikan pengguna [S].

### 3.14 Snackbar dengan Undo

- **Pemicu:** aksi yang bisa dibatalkan (hapus catatan terbuang, abaikan menu, hapus belanja).
- **Animasi:**
  - Muncul di atas pil nav dengan fade + geser naik 8 dp (`dur.s`, `ease.enter`). Keluar dengan fade (`dur.s`, `ease.exit`). Fade adalah mode bawaan Snackbar MDC [S].
  - Item yang dihapus menyusut tingginya (`spring.default.spatial`). Tetangganya merapat.
  - **Undo:** item kembali ke posisi asalnya dengan gerak kebalikan.
- **Durasi tampil [D]:**
  - Dengan Undo: **6 detik**.
  - Info saja: **4 detik**.
  - Saat aksesibilitas aktif: gunakan `AccessibilityManager.getRecommendedTimeoutMillis()` (API 29+).
  - Timer dijeda selama jari menyentuh snackbar.
- **Satu aksi saja**, berupa teks: "Urungkan".
- **Haptic:** tidak ada.
- **Reduced motion:** fade saja, tanpa geser. Item langsung hilang dan kembali.

### 3.15 Empty state

- **Contoh:** "Belum ada hitung stok minggu ini." + tombol "Mulai hitung 5 bahan".
- **Animasi:** gambar kecil diam (`00_aturan_tertinggi_uiux.md` butir 57) + satu kalimat + satu tombol, muncul dengan fade 200 ms. **Tanpa loop, tanpa maskot bergoyang.**
- **Haptic:** tidak ada.
- **Reduced motion:** langsung tampil.

### 3.16 Error impor

- **Pemicu:** file tidak terbaca, kolom tidak dikenali, total menyimpang, data duplikat penuh.
- **Animasi:**
  - Error tampil **di langkah tempat ia terjadi** pada daftar 3.6. Ikon baris berganti menjadi "!" (crossfade `dur.s`). Baris mengembang (`spring.default.spatial`) menjadi kartu penjelasan:
    - apa yang terjadi;
    - kenapa;
    - satu tombol perbaikan ("Pilih kolom tanggal", "Coba file lain").
  - Langkah setelahnya tetap abu (belum jalan). Langkah sebelumnya tetap tercentang. Pengguna melihat bahwa sebagian sudah benar.
  - **Tanpa getar layar (shake).** Error impor sering bukan salah pengguna, jadi jangan diperlakukan sebagai penolakan.
  - Warna: **kuning/oranye-tanah untuk kesalahan yang bisa diperbaiki**, bukan merah.
- **Haptic:** tidak ada.
  - Pengecualian: validasi isian yang salah ketik (mis. harga kosong saat disimpan) memakai `REJECT` + garis bawah kolom berwarna + teks. Shake 4 dp × 2 siklus, 200 ms, hanya pada kolom itu.
- **Reduced motion:** tanpa pengembangan baris dan tanpa shake. Kartu penjelasan langsung tampil.

### 3.17 Onboarding dan momen Aha

> **Bingkai alur tetap (keputusan pemilik, 20 Des 2026).** Berlaku di Setup 1–6 dan Hitung (perkenalan menjadi satu layar sejak 23 Des 2026):
> - Bilah progres atau titik langkah, label "n dari N", dan tombol kembali di atas **tidak ikut berpindah halaman**.
> - Lebar progres bergeser halus ke nilai baru (450 ms, easing standar). Bilah tidak dimuat ulang.
> - **Hanya isi yang berganti.** Isi lama memudar keluar 120 ms sambil bergeser 16 dp; isi baru masuk 220 ms (easing decelerate).
> - Tombol utama menempel di bawah layar (sticky) dengan pita gradien tipis di atasnya.
> - Bila reduced motion aktif, semua perubahan langsung, tanpa geser.
> Dasar: HIG Layout (konsistensi), Laws of UX Goal-Gradient Effect, dan NN/g heuristik 1 (status sistem terlihat).

- **Langkah onboarding** (6 langkah, `01_mekanisme.md` bagian 11):
  - **Shared axis X** antar-langkah [S]: maju dari kanan, mundur dari kiri, `dur.m`.
  - Indikator titik langkah: titik aktif memanjang menjadi pil (`spring.fast.spatial`).
- **Aha #1, layar "seharusnya terpakai, HPP, margin":**
  - Daftar menu (dimulai dari yang paling laris) masuk dengan fade + naik 8 dp. Jeda antar-baris 30 ms, **hanya 6 baris pertama** yang dianimasikan, total ≤ 300 ms. Baris di bawah lipatan tampil statis.
  - Angka HPP per menu **tidak** count-up. Angkanya banyak, dan count-up massal terasa seperti mesin slot.
  - Kalimat inti muncul terakhir dengan fade: "Dari 7 hari penjualan, kopi susu seharusnya memakai 14,2 L susu."
- **Aha #2, Tantangan hitung 5 bahan malam ini:**
  - Kartu tantangan muncul seperti kartu biasa.
  - Saat malam pertama selesai: centang tenang + teks "1 dari 2 malam selesai. Besok jam 22.00 lagi."
  - Tanpa confetti, tanpa lencana berkilau.
- **Haptic:** `CONFIRM` saat impor pertama selesai (sama dengan 3.6) dan saat tantangan malam selesai (sama dengan 3.8).
- **Reduced motion:** crossfade antar-langkah, daftar tampil statis.

---

### 3.18 Kontrol, navbar, buka-tutup, dan kartu gulir

Permintaan pemilik 23 Des 2026. Nilai di bawah [D], memakai token §2; dipasang di prototipe, belum di aplikasi Android.

| Unsur | Gerakan | Reduced motion |
|---|---|---|
| Sakelar | Bulatan bergeser 350 ms (`spring.fast.spatial`), melebar saat ditekan; jingga memudar masuk 200 ms | Langsung pindah, jingga memudar 150 ms |
| Segmen | Satu penanda bergeser ke pilihan baru, 350 ms; warna teks 200 ms | Langsung pindah |
| Navbar | Penanda bergeser dan meregang; ikon garis dan ikon isi berganti memudar. Navbar turun di layar tanpa tab dan naik saat kembali | Langsung |
| Buka-tutup | Tinggi mengalir 350 ms, isi memudar, panah berputar | Langsung |
| Sheet dan modal | Sheet naik 500 ms, isinya menyusul 50 ms per bagian; layar di belakang mengecil ke 96,5% | Memudar 150 ms |
| Slider | Tombol geser mengejar jari per bingkai, tanpa lompatan per langkah; membesar 12% saat dipegang | Langsung mengikuti jari |
| Balon Rapor Menu | Gelembung melayang 18 px/detik, memantul antar gelembung dan dinding, penyok sebentar saat bertabrakan, bisa dilempar. Berhenti saat sheet terbuka atau di luar layar | Awalnya diam; tombol "Gerakkan" tetap ada |
| Kartu gulir (mendatar dan tegak) | Kartu di tepi mengecil ke 95% dan memudar ke 80%, mengikuti posisi jari | Diam |
| Pilihan harga, tab paket, periode Rapor | Isi memudar atau bergeser 16 px, 200–300 ms | Langsung |

- Balon bergerak terus, berbeda dari §4 butir 5. Ini permintaan langsung pemilik (23 Des 2026). Syaratnya: ada tombol "Hentikan gerakan", karena [WCAG 2.2.2](https://www.w3.org/WAI/WCAG22/Understanding/pause-stop-hide.html) meminta gerakan otomatis lebih dari 5 detik bisa dijeda.
- Kartu gulir digerakkan posisi gulir, bukan waktu, jadi tidak melanggar §4 butir 10. Latar tetap diam (§4 butir 4).
- Gerakan 350 ms pada sakelar dan segmen melewati batas 250 ms di §4 butir 7. Dipakai karena token `spring.fast.spatial` memang 350 ms dan sebagian besar jarak sudah ditempuh di awal. [D] (perlu disetujui pemilik).

## 4. Yang DILARANG

Anti AI-slop dan anti mabuk gerak. Berlaku tanpa pengecualian kecuali disebut.

1. **Confetti, kembang api, partikel, atau suara "tada"** di layar mana pun yang menampilkan atau baru saja menghasilkan angka kerugian. Ini termasuk selesai hitung stok dan laporan baru.
2. **Angka kerugian yang memerah, berkedip, bergetar, berdenyut, atau memantul.** Termasuk count-up dari Rp0 setiap kali aplikasi dibuka.
3. **Overshoot atau bounce pada nilai data** (batang grafik, angka Rp, persentase, progres). Nilai tidak boleh tampil melebihi kenyataan, walau sesaat.
4. **Parallax** pada blob latar, kartu, atau header saat menggulir. WCAG mencatat parallax sebagai pemicu pusing dan mual pada gangguan vestibular [S]. Blob latar **diam**.
5. **Blob latar yang bergerak atau "bernapas" terus-menerus.** Apple juga memperingatkan osilasi berkelanjutan, terutama di sekitar 0,2 Hz [S].
6. **Shimmer di mana-mana.** Shimmer hanya di dua tempat (3.5). Dilarang untuk tombol, kartu premium, teks judul, atau sebagai "kilau" dekoratif.
7. **Durasi > 250 ms untuk aksi yang sering** (tab, tekan, input hitung, chip). Durasi > 500 ms untuk transisi apa pun, kecuali container transform layar penuh dengan spring lambat.
8. **Animasi yang memblokir input.** Pengguna selalu bisa mengetuk berikutnya sebelum animasi selesai.
9. **Spinner palsu atau jeda buatan** supaya analisis "terlihat pintar". Begitu juga progres bar yang bergerak tanpa kaitan dengan kerja nyata.
10. **Animasi masuk per item saat menggulir daftar** (kartu muncul satu-satu saat di-scroll). Animasi masuk hanya pada render pertama layar.
11. **Animasi radius blur**, blur di atas blur (kaca bertumpuk), dan glow oranye berdenyut di sekitar tombol.
12. **Ilustrasi 3D tempelan, maskot bergoyang, emoji animasi, gradien ungu-biru generik.** Ini sesuai brief.
13. **Getaran panjang** (`vibrate(ms)`, one-shot) untuk feedback sentuh. Android menyebut ini *buzzy* dan menyarankan memilih tanpa haptic [S].
14. **Haptic pada setiap ketukan** atau pada munculnya angka kerugian.
15. **Shake seluruh layar.** Shake hanya boleh kecil, pada satu kolom isian yang salah.
16. **Lottie atau Rive untuk hal yang bisa digambar kode** (centang, busur progres, indikator). Kode lebih ringan, mengikuti token, dan otomatis ikut reduced motion.

---

## 5. Anggaran performa dan aturan perangkat murah

### 5.1 Angka dasar [S]

- 60 fps = **16 ms per frame**. Lewat 1 ms saja, frame dibuang utuh (*jank*).
- Frame > 700 ms = *frozen frame*.
- Di Flutter, build dan render masing-masing idealnya ≤ 8 ms.
- Animasikan hanya properti gambar: `translation`, `scale`, `rotation`, `alpha`. Mengubah padding, margin, atau ukuran layout per frame memicu layout ulang dan mudah membuang frame.

### 5.2 Tingkat perangkat Kloply [D]

Ditentukan sekali saat aplikasi pertama dibuka, lalu bisa diubah pengguna.

| Tingkat | Syarat | Kaca | Animasi |
|---|---|---|---|
| **Penuh** | API ≥ 31 **dan** RAM total ≥ 6 GB **dan** bukan `isLowRamDevice` | Blur realtime di pil nav dan sheet (maks 2 lapis sekaligus) | Semua |
| **Hemat** (bawaan untuk RAM 3–5 GB) | API ≥ 26, RAM 3–5 GB | **Kaca palsu**: solid semi-opak 88–92% + gradien halus + garis tepi 1 px. Tanpa blur realtime | Semua, kecuali shimmer diganti skeleton statis berdenyut opacity |
| **Minimal** | `isLowRamDevice`, mode hemat baterai aktif, atau Remove animations aktif | Kaca palsu | Versi reduced motion |

**Turun otomatis:**
- Jika dalam satu sesi lebih dari 5% frame melewati 16 ms saat animasi berjalan (diukur dengan `JankStats` atau `FrameMetrics` di Android, atau `SchedulerBinding.addTimingsCallback` di Flutter), turunkan satu tingkat untuk sisa sesi.
- Mode hemat baterai (`PowerManager.isPowerSaveMode`) → langsung ke Minimal.

### 5.3 Aturan blur

- `RenderEffect` blur hanya ada di **API 31+** [S]. Di bawahnya pakai kaca palsu, tanpa pengecualian.
- **Maksimal 2 permukaan blur realtime** di layar dalam satu waktu (pil nav + sheet). Kartu-kartu di dalam daftar **tidak pernah** blur realtime. Kartu memakai kaca palsu di semua tingkat, karena kartu ikut bergulir dan blur pada konten yang bergulir paling mahal.
- **Blur dimatikan selama permukaan itu bergerak** (container transform, sheet saat ditarik). Ganti dengan kaca palsu, lalu nyalakan lagi saat diam. Transisinya crossfade 100 ms.
- **Radius blur tidak pernah dianimasikan.** Yang dianimasikan hanya opacity lapisan.
- Flutter: `BackdropFilter` disebut *"relatively expensive, especially if the filter is non-local, such as a blur"* [S].
  - Pakai `BackdropGroup` / `backdropKey` supaya beberapa filter berbagi satu pass blur.
  - Bungkus dengan `ClipRect` sesuai area.
  - Pakai `ImageFiltered` jika hanya perlu memburamkan satu widget.
- Compose: `Modifier.blur` memburamkan konten elemen itu sendiri, bukan latar di belakangnya. Blur latar butuh `RenderEffect` pada layer konten di belakang, atau pustaka pihak ketiga. Uji di perangkat murah sebelum dipilih.

### 5.4 Aturan lain

- **Opacity:**
  - Flutter: hindari widget `Opacity` di dalam animasi. Pakai `AnimatedOpacity`/`FadeTransition`, atau gambar langsung dengan warna semi-transparan [S].
  - Compose: pakai `graphicsLayer { alpha }`.
- **Clipping:** jangan animasikan clip [S]. Untuk sudut kartu yang berubah saat container transform, animasikan bentuk latar (shape), bukan clipPath.
- **Shimmer:**
  - satu shader gradien untuk seluruh layar;
  - berhenti saat layar tidak terlihat;
  - di tingkat Hemat diganti denyut opacity skeleton 0.6↔1, periode 1.400 ms.
- **Lottie/Rive:**
  - Tidak ada di jalur utama (hitung stok, Beranda).
  - Jika kelak dipakai untuk ilustrasi onboarding, maksimal 1 di layar dan harus menghormati reduced motion. Lottie Android menampilkan frame pertama saat animasi dimatikan [S], jadi pastikan frame pertama itu layak tampil.
  - Uji Callstack di satu perangkat Android lama mencatat Rive ~60 fps vs Lottie ~17 fps [S]. Itu satu tes React Native, bukan patokan umum. Ukur sendiri bila perlu.
- **Daftar panjang** (Catat, riwayat): tanpa animasi item, kecuali tambah/hapus (`animateItem` di Compose; `AnimatedList` di Flutter).

### 5.5 Reduced motion: cara mendeteksi dan menghormati

- **Android "Remove animations"** mengatur `Settings.Global.ANIMATOR_DURATION_SCALE` = 0. Android tidak punya API reduced-motion terpisah; ini disimpulkan dari skala durasi [S, sumber komunitas].
- **Compose** menghormati skala ini sejak 1.2.0 [S, sumber komunitas]. Animasi kustom (mis. count-up dengan `Animatable`) tetap diuji dengan setelan aktif.
- **Flutter:** `MediaQueryData.disableAnimations` sesuai dengan setelan "Remove animations" di Android [S]. Semua animasi kustom dan `flutter_animate` wajib membaca nilai ini.
- **Setelan di dalam aplikasi [D]:** Pengaturan → Tampilan → **"Kurangi animasi"** (ikut sistem / aktif / nonaktif) dan **"Efek kaca"** (otomatis / hemat). Banyak pengguna tidak tahu letak setelan sistem, yang posisinya pun berbeda per merek HP.
- **Prinsip WCAG 2.3.3 (AAA):** gerak yang dipicu interaksi bisa dimatikan, kecuali esensial. Gerak gulir yang dikendalikan pengguna dikecualikan [S]. Kloply menargetkan ini walau levelnya AAA.

---

## 6. Sumber

Semua diakses **19 Desember 2026**. "Dibuka" = halaman benar-benar dimuat dan dibaca isinya.

**Pedoman resmi**
1. Material Design 3, Motion physics system: How it works (skema standard vs expressive, spring spatial/effects): https://m3.material.io/styles/motion/overview/how-it-works (dibuka lewat browser)
2. Material Design 3, Motion physics system: Specs (tabel konversi spring ke kurva): https://m3.material.io/styles/motion/overview/specs (dibuka lewat browser)
3. Material Components Android, Motion.md (easing, durasi, nilai spring, container transform / shared axis / fade through / fade): https://github.com/material-components/material-components-android/blob/master/docs/theming/Motion.md
4. Material Components Android, Snackbar.md (durasi, aksi, mode animasi fade): https://github.com/material-components/material-components-android/blob/master/docs/components/Snackbar.md
5. Apple Human Interface Guidelines, Motion: https://developer.apple.com/design/human-interface-guidelines/motion (dibuka lewat browser)
6. W3C, Understanding WCAG 2.2 SC 2.3.3 Animation from Interactions: https://www.w3.org/WAI/WCAG22/Understanding/animation-from-interactions.html

**Android dan Compose**

7. HapticFeedbackConstants: https://developer.android.com/reference/android/view/HapticFeedbackConstants
8. Haptics design principles: https://developer.android.com/develop/ui/views/haptics/haptics-principles
9. Predictive back gesture: https://developer.android.com/guide/navigation/custom-back/predictive-back-gesture
10. Compose, Customize animations (spring, tween, easing): https://developer.android.com/develop/ui/compose/animation/customize
11. Compose `Spring` constants: https://developer.android.com/reference/kotlin/androidx/compose/animation/core/Spring
12. Compose shared elements: https://developer.android.com/develop/ui/compose/animation/shared-elements
13. Compose `HapticFeedbackType`: https://developer.android.com/reference/kotlin/androidx/compose/ui/hapticfeedback/HapticFeedbackType
14. RenderEffect (API 31): https://developer.android.com/reference/android/graphics/RenderEffect
15. Slow rendering (16 ms, frozen frame 700 ms, properti yang murah dianimasikan): https://developer.android.com/topic/performance/vitals/render

**Flutter**

16. Performance best practices: https://docs.flutter.dev/perf/best-practices
17. `BackdropFilter`: https://api.flutter.dev/flutter/widgets/BackdropFilter-class.html
18. `MediaQueryData.disableAnimations`: https://api.flutter.dev/flutter/widgets/MediaQueryData/disableAnimations.html
19. `HapticFeedback`: https://api.flutter.dev/flutter/services/HapticFeedback-class.html
20. `flutter_animate` (pub.dev): https://pub.dev/packages/flutter_animate

**Riset UX dan artikel teknis**

21. NN/g, Skeleton Screens 101: https://www.nngroup.com/articles/skeleton-screens/
22. NN/g, Progress Indicators: https://www.nngroup.com/articles/progress-indicators/
23. Eevis Panula, Android Animations and Reduced Motion (DEV): https://dev.to/eevajonnapanula/android-animations-and-reduced-motion-2em2
24. Callstack, Lottie vs Rive: optimizing mobile app animation: https://callstack.com/blog/lottie-vs-rive-optimizing-mobile-app-animation

**Karya referensi (dibuka lewat browser)**

25. Dribbble, hasil pencarian "tab bar animation": https://dribbble.com/search/tab-bar-animation
26. Diana Larussa, *Tab Bar Animation — iOS Micro-interaction*: https://dribbble.com/shots/27918755-Tab-Bar-Animation-iOS-Micro-interaction
    - Pil nav mengambang dengan item aktif berupa pil gelap berisi ikon + label.
    - Ini mendukung pola indikator pil yang bergeser di 3.1.
    - Karena pratinjau berupa video, detail kurva tidak bisa dibaca.
27. Dribbble, hasil pencarian "glassmorphism app animation": https://dribbble.com/search/glassmorphism-app-animation
28. NICKELFOX, *Smart Home App: Energy Dashboard UI Animation*: https://dribbble.com/shots/27816149-Smart-Home-App-Energy-Dashboard-UI-Animation
    - Kaca terang, satu angka besar ("12.6 kWh") + delta ("−18%") + grafik batang.
    - Ini mendukung hierarki "angka besar → delta → batang" di 3.3 dan 3.10.

**Yang tidak bisa diverifikasi, dan karena itu tidak dipakai sebagai dasar**
- **Mobbin** butuh login, jadi tidak dibuka.
- **Halaman Rive dan LottieFiles** hanya terlihat di hasil pencarian, tidak dibuka.
- **Halaman spesifikasi M3 Navigation bar dan Easing tokens** tidak bisa dibaca oleh alat fetch (dirender JavaScript). Nilai easing dan durasi diambil dari Motion.md MDC (sumber 3), yang merupakan implementasi resmi M3.
- **Nilai spring skema Expressive** tidak dikutip karena tidak ditemukan di sumber resmi yang dibuka. Kloply memakai skema Standard.
- **`ValueAnimator.areAnimatorsEnabled()`** hanya terlihat di commit AOSP, bukan di halaman referensi yang dibuka. Cek ulang saat implementasi.
- **Durasi Snackbar 6/4 detik** adalah keputusan Kloply [D], bukan nilai M3.
