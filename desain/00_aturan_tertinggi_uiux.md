# Kloply: aturan tertinggi UI dan UX

Status: **v1.0, 20 Des 2026.** Ditetapkan pemilik proyek di chat. Dokumen ini **wajib dibaca pertama kali** oleh setiap agen sebelum mengerjakan apa pun yang menyentuh tampilan atau interaksi: layar, komponen, alur, prototipe, teks UI, aset toko. Setelah itu baru baca skill dan dokumen desain lain (lihat `AGENTS.md` §3).

Label: **[S]** bersumber (URL dibuka 20 Des 2026), **[K]** keputusan pemilik/Kloply.

---

> **Yang pertama dari semuanya: pikirkan perilaku pengguna** (keputusan pemilik, 24 Des 2026). Sebelum membuat apa pun, buka `desain/04_perilaku_pengguna.md` dan jawab kartu periksanya (§3) secara tertulis: malas, ingin cepat, tangan kanan dan jempol, mudah terputus, salah tekan, tidak membaca, dan seterusnya. Sertakan jawabannya di serah terima. Desain yang belum bisa menjawab berapa ketukan, apa yang terjadi bila terputus, dan bagaimana memperbaiki salah tekan, belum siap dibuat.

> **Sebelum aturan apa pun di dokumen ini: riset dulu, baru membuat** (`AGENTS.md` §0, keputusan pemilik 23 Des 2026). Layar, alur, teks, dan isi contoh harus punya dasar riset yang bisa ditunjuk.

## 0. Urutan rujukan

| Tingkat | Rujukan | Dipakai untuk |
|---|---|---|
| **Tertinggi** | Apple Human Interface Guidelines, https://developer.apple.com/design/human-interface-guidelines/ | Semua keputusan **UI**: tata letak, hierarki, tipografi, material/kaca, warna, aksesibilitas, adaptasi ukuran layar |
| **Tertinggi kedua** | Laws of UX https://lawsofux.com/ · Nielsen Norman Group https://www.nngroup.com/ (terutama 10 Usability Heuristics) · Design Principles https://principles.design/ | Semua keputusan **UX**: alur, beban pikir, umpan balik, kesalahan, pilihan, urutan langkah |
| Berikutnya | `desain/00_desain_sistem.md`, `01_visual_warna.md`, `02_motion_interaksi.md`, `bahasa/` | Token, komponen, gerak, dan kata khusus Kloply |

Catatan penerapan [K, perlu disetujui pemilik]: Kloply adalah aplikasi **Android**. Prinsip HIG (hierarki, kejelasan, material, aksesibilitas, adaptasi) dipakai sebagai standar mutu. Hal yang khas platform, seperti gestur kembali, bilah sistem, dan pemilih berkas, tetap mengikuti perilaku Android agar terasa wajar bagi pengguna (Hukum Jakob). Bila HIG dan dokumen Kloply bertentangan, ikuti HIG dan catat perbedaannya di `00_desain_sistem.md`.

---

## 1. Aturan UI dari HIG: alur "cek simpanan → buka HIG → catat → terapkan" [K]

Aturan HIG **tidak ditulis di sini**. Aturan itu disimpan per topik di **`desain/00_desain_sistem.md`, bagian "Catatan HIG per topik"**. Keputusan pemilik, 20 Des 2026: agen yang akan membuat apa pun (kartu, grafik, tombol, sheet, nav, daftar) wajib mengikuti alur ini:

1. Cek tabel "Catatan HIG per topik" di `00_desain_sistem.md`.
2. **Topik sudah ada:** pakai aturan dari tabel. Situs HIG tidak perlu dibuka.
3. **Topik belum ada:** buka https://developer.apple.com/design/human-interface-guidelines/ pada halaman topik itu, baca aturannya, lalu **tambahkan barisnya ke tabel** (topik, URL, tanggal, aturan inti, penerapan di Kloply).
4. Terapkan aturannya.

Begitu seterusnya. Setiap topik cukup dibuka sekali; agen berikutnya tinggal membaca simpanan. Topik yang sudah tersimpan per 20 Des 2026: Layout, Typography, Materials, Accessibility, Charts, Scroll views.

## 2. Aturan UX dari rujukan tertinggi kedua [S]

**Laws of UX** (https://lawsofux.com/) dan penerapannya di Kloply:
- **Hukum Jakob:** pengguna memakai aplikasi lain hampir sepanjang waktu, jadi pola yang sudah dikenal (nav bawah, tombol kembali, sheet) dipakai apa adanya.
- **Hukum Hick dan Choice Overload:** waktu memutuskan naik seiring jumlah pilihan. Satu tombol utama per layar; pilihan lanjutan disembunyikan.
- **Fitts's Law:** target sentuh besar dan dekat jempol. Minimal 48 dp; tombol utama di bawah.
- **Cognitive Load dan Miller's Law:** pecah informasi menjadi potongan kecil (chunking). Kartu Beranda berisi satu angka utama dan dua ubin pendukung, bukan tabel.
- **Goal-Gradient Effect:** semangat naik saat tujuan dekat, jadi progres langkah (Setup, Hitung 9/15) selalu terlihat.
- **Doherty Threshold:** respons di bawah 400 ms. Tampilkan kerangka (skeleton) atau langkah nyata saat memuat.
- **Law of Proximity dan Common Region:** jarak dan wadah menunjukkan kelompok. Jarak dalam kelompok lebih rapat daripada antar-kelompok.
- **Aesthetic-Usability Effect:** tampilan yang rapi dan enak dilihat dianggap lebih mudah dipakai. Visual mentah menurunkan kepercayaan.
- **Paradox of the Active User:** pengguna tidak membaca panduan. Isian bawaan dan contoh langsung di layar.

**Nielsen Norman Group, 10 Usability Heuristics** (https://www.nngroup.com/articles/ten-usability-heuristics/):
1. Status sistem selalu terlihat, dengan umpan balik cepat (impor bertahap, terkirim/tersimpan offline).
2. Bahasa pengguna, bukan istilah internal (lihat `bahasa/`).
3. Kendali dan kebebasan: selalu ada jalan keluar (Kembali, Urungkan, Lewati).
4. Konsisten dan mengikuti standar.
5. Cegah kesalahan (peringatan angka hitung >3×, peringatan harga).
6. Kenali, bukan mengingat: tampilkan pilihan, jangan minta pengguna mengingat.
7. Fleksibel dan efisien: tekan lama untuk cepat, belanja rutin.
8. Estetis dan minimalis: tiap elemen tambahan bersaing dengan yang penting.
9. Bantu mengenali, memahami, dan memulihkan kesalahan, dengan bahasa jelas dan jalan perbaikan.
10. Bantuan dan dokumentasi hanya bila perlu, ringkas, dan di tempatnya.

**Design Principles** (https://principles.design/): prinsip desain adalah pernyataan jelas yang membantu tim mengambil keputusan dan kompromi secara konsisten. Kloply memakai prinsipnya sendiri: tenang, jujur, tidak menuduh, rupiah dulu, hemat ketikan (`AGENTS.md` §1, `bahasa/00_panduan_gaya.md` §1). Setiap prinsip baru harus benar-benar membantu memutuskan kompromi; bila tidak, prinsip itu dibuang.

---

## 3. Aturan pemilik dari tinjauan prototipe (20 Des 2026) [K]

Semua ini wajib, dan dicek sebelum pekerjaan UI dianggap selesai.

**Teks dan perataan**
1. **Teks isi rata kiri dan mengisi ruang** (flex: 1 / `Modifier.weight(1f)` / `Expanded`). Tidak boleh ada teks yang menggantung di dekat kanan sementara area kiri kosong.
2. Yang boleh di kanan hanya nilai pendek: angka Rp, pil status, satuan, chevron. Keterangan panjang selalu di kiri, di bawah judulnya.
3. Judul dan subjudul jelas bedanya lewat ukuran, bobot, dan warna (HIG Typography, lihat "Catatan HIG per topik").
4. Teks tidak boleh bertumpuk, terpotong, atau meluber di lebar 320–430 dp (`01_visual_warna.md` §6.8b).

**Permukaan**
5. **Kartu dan wadah memakai efek kaca (glassmorphism), bukan datar:** putih tembus pandang, garis sorot tipis di tepi, bayangan lembut, dan latar blob lembut di belakangnya agar kacanya terlihat. Rinciannya di `01_visual_warna.md` §3.
6. Semua sudut halus. Tidak ada garis vertikal berwarna di sisi kartu. Tidak ada elemen yang menyembul keluar wadahnya.

**Grafik**
7. Dasbor memakai grafik yang enak dilihat dan langsung terbaca: cincin progres, bilah mini dengan ujung membulat, dan ubin angka. Tidak boleh bilah hitam tebal atau tabel mentah. Warna data memakai token grafik (`c1`, `c2`), bukan warna status.

**Jarak dan navigasi**
8. Jarak lega dan berirama: ikuti butir 46 (menggantikan "jarak rapat", keputusan pemilik 23 Des 2026). Nav bawah rapi: indikator pil di dalam nav.

**Alur bertahap** (perkenalan, Setup, Hitung)
9. **Bingkai alur tetap di tempat:** bilah progres, label langkah, tombol kembali di atas, dan tombol utama di bawah tidak ikut berpindah halaman.
10. **Hanya isinya yang berganti,** dengan transisi halus: isi lama memudar keluar 120 ms, isi baru masuk 220 ms dengan geser 16 dp. Bilah progres **bergeser halus** ke nilai baru (450 ms, easing standar), tidak dimuat ulang.
11. **Tombol utama menempel di bawah layar** (sticky). Isi yang panjang digulir di belakangnya, dengan pita gradien tipis agar tetap terbaca. **Diperbarui 20 Des 2026 (pemilik):** di **semua halaman Setup 1–6, perkenalan, dan formulir langkah**, tombol utama **selalu mengambang di bawah**, juga bila isinya panjang. Tombol pendampingnya (misal "Pilih file lain") ikut mengambang di atasnya. **Pengecualian:** layar hasil atau penjelasan setelah alur (contoh: "Hasil 7 hari penjualanmu") meletakkan tombol di akhir isi, dan tombol ikut tergulir.

**Visual dan bahasa**
12. Perkenalan hanya satu layar. Gambar mengikuti `01_visual_warna.md` §6.10: satu gambar 3D matte, selain itu potongan UI asli. **Diperbarui 23 Des 2026 (pemilik).**
13. Bahasa santai, ramah, dan langsung menyapa (`bahasa/00_panduan_gaya.md` §1).

**Komposisi, grafik, header, chips** (tinjauan kedua pemilik, 20 Des 2026)
15. **Teks menyebar rata dan memakai seluruh lebar wadah.** Nama di kiri dengan flex 1; nilai pendek (jumlah terjual, Rp) di kanan pada baris yang sama. Tombol aksi dalam baris (Cocok, Ubah, Abaikan) **membagi lebar rata** (grid 3 kolom), tidak menumpuk di satu sisi.
16. **Whitespace seimbang:** tidak ada area kosong besar di satu sisi kartu sementara sisi lain penuh. Satu angka utama per kartu, lalu grafik selebar kartu, lalu ubin pendukung.
17. **Grafik dasbor yang menarik:** bentuknya mengikuti butir 47 (garis, bukan batang). Grafik muncul sekali saat dibuka, tanpa loop.
18. **Teks di dalam atau di samping grafik kecil tidak boleh lebih besar dari teks pendukung.** Cincin kecil (36 dp) tanpa angka di dalam; angkanya ditulis di sampingnya dengan ukuran label (14–15 sp).
19. **Header ikut tergulir, tanpa latar, garis, atau blur** (pembaruan pemilik, 20 Des 2026). **Sejak 24 Des 2026 hanya untuk tab utama; sub halaman mengikuti butir 64.** Ini menggantikan aturan header tempel sebelumnya, yang menurut pemilik terlihat buruk.
    - **Sub halaman** (rincian bahan, Gratis atau Pro, kirim hitungan, dan sejenisnya): tombol kembali/tutup **sebaris dengan judul**. Tidak boleh ada baris header yang hanya berisi tombol kembali lalu ruang kosong.
    - Pil status atau aksi tambahan diletakkan di bawah judul, bukan di header kosong.
20. **Chips satu baris digulir mendatar bila tidak muat.** Chip tidak boleh diperkecil, dipadatkan, dipotong kata, atau turun baris. Tepi kanan memudar 32 dp sebagai petunjuk ada lanjutan; ada ruang 16 dp setelah chip terakhir agar bisa digulir sampai habis; snap ke awal chip. Chips pilihan yang memang sedikit (misal 4 alasan buang) boleh membungkus ke baris berikutnya. **Wajib benar-benar bisa digeser:** sentuh (Android), seret mouse, dan roda mouse (pratinjau desktop). Uji dengan menggeser, bukan hanya melihat.

**Sudut, tombol, huruf, navbar, ikon** (tinjauan ketiga pemilik, 20 Des 2026)
21. **Satu skala sudut, konsentris.** Elemen di dalam wadah memakai sudut wadah dikurangi jarak dalamnya (HIG: sudut konsentris). Skala Kloply:
    - kontrol setinggi 48 dp ke atas (tombol utama, input): **16**;
    - kontrol 32–44 dp (tombol kecil, chip, tombol segmen): **12**;
    - wadah di dalam kartu (ubin, grafik): **16**;
    - kartu: **24**;
    - sheet: **28**;
    - segmen: wadah 16, jarak dalam 4, tombol 12.

    Bentuk pil penuh hanya untuk pil status (label, bukan kontrol) dan navbar. Jarak antar-chip 8 dp ke samping maupun ke bawah, tanpa margin tambahan.
22. **Tombol aksi di dalam kartu rata kanan** (contoh: "Lihat kenapa", "Mulai Uji takar"). Posisi ini dekat ibu jari kanan dan sesuai Fitts's Law. Bila ada dua tombol, yang utama paling kanan. Pengecualian: tombol aksi baris yang membagi lebar rata (butir 15), dan tombol utama layar yang selebar layar.
23. **Huruf tidak terlalu tebal.** Bobot huruf tebal terasa "nyolot" ke pengguna. Skala bobot Inter:
    - angka besar dan judul: maksimal **600**;
    - label tegas, tombol, dan tab aktif: **500**;
    - isi: **400**;
    - 700 ke atas tidak dipakai.

    Tetap hindari bobot tipis di bawah 400 (HIG Typography).
24. **Navbar lima tab, ikon saja tanpa nama:** Beranda, Hitung, Catat, Menu, dan **Lainnya** (akun, langganan, pengaturan). Ketentuannya:
    - setiap tab wajib punya `aria-label` dan nama yang dibacakan pembaca layar;
    - ikon tab aktif versi terisi di atas pil `accent.tint`;
    - ikon tab tidak aktif versi garis.

    **Perbedaan dengan HIG:** halaman Tab bars menyarankan label pada setiap tab. Pemilik memutuskan ikon saja, jadi keputusan pemilik yang diikuti. Risikonya dicatat: ikon tanpa nama lebih sulit dikenali pengguna baru. Bila uji lapangan menunjukkan pengguna bingung, label dikembalikan.
25. **Ikon modern, ringan, dan minimalis: Phosphor Icons bobot *light*** (MIT, github.com/phosphor-icons/core). Pakai garis tipis untuk keadaan biasa dan *fill* untuk keadaan aktif, dengan ukuran 24 dp.
    - Hindari metafora lama yang terasa klasik. Contoh: Beranda memakai kisi empat kotak (`squares-four`), bukan rumah; Lainnya memakai penggeser (`sliders-horizontal`), bukan roda gigi.
    - Navbar saat ini: `squares-four`, `list-checks`, `pencil-simple-line`, `coffee`, `sliders-horizontal`.
    - Pustaka lain yang sudah dicek lisensinya (20 Des 2026): Lucide (ISC), Tabler Icons (MIT), Iconoir (MIT). Boleh dipakai bila Phosphor tidak punya ikonnya, asalkan gaya garisnya disamakan. Dalam satu layar tidak boleh mencampur dua pustaka.
    - **Semua ikon prototipe sudah Phosphor light** (39 ikon layar dan 5 ikon navbar, 20 Des 2026), diambil dari repositori resminya. Ikon baru juga wajib dari Phosphor light.
26. **Teks tidak boleh putus jelek di layar mana pun** (contoh salah: "Susu kental manis putih 490" lalu "g" sendirian di baris berikutnya).
    - **Angka dan satuannya selalu satu kesatuan:** 490 g, 1,5 L, 18 g, Rp76.000, Sab 19 Des. Di HTML pakai spasi tak terputus (`&nbsp;`, U+00A0); di Android pakai `\u00A0` di string resource.
    - **Tidak boleh ada satu kata atau satuan sendirian di baris terakhir.** Pembagian baris diseimbangkan: CSS `text-wrap: pretty`; Compose `LineBreak.Paragraph`; Flutter `TextWidthBasis`/pengukuran ulang.
    - Nama di baris daftar maksimal 2 baris, lalu elipsis. Nilai di kanan (tanggal, Rp) tidak boleh mendesak nama sampai terpotong per huruf.
    - Uji dengan nama terpanjang yang realistis (misal "Susu kental manis putih 490 g") di lebar 320, 360, 390, 412, dan 430.

**Pilihan, tombol, status, tabel** (tinjauan keempat pemilik, 20 Des 2026)
27. **Setiap daftar pilihan yang mungkin tidak lengkap wajib punya pilihan "lainnya" yang bisa diisi sendiri.**
    - Contoh: jenis usaha ("Jenis lain": tidak ada di daftar? tulis sendiri), kasir, satuan, alasan terbuang, kategori menu, dan wadah atau lokasi simpan.
    - Pilihan ini selalu paling akhir dan memakai ikon tambah. Bila dipilih, kolom isian muncul tepat di bawah daftar dan langsung siap diketik.
    - Isian sendiri disimpan dan muncul sebagai pilihan biasa di lain waktu.
28. **Tombol sekunder tetap putih (`surface`) dengan teks `text.primary`, tetapi garis tepinya lembut**: 1 dp abu muda (`#D9D3CB` terang, `#4A433C` gelap), bukan abu gelap atau hitam yang mencolok. Keputusan pemilik, 20 Des 2026.
    - **Warna tombol tidak boleh diubah tanpa diminta.** Bila pemilik hanya mengeluhkan garis tepi, yang diubah hanya garis tepinya.
    - Tombol tersier (aksi baris seperti Ubah dan Abaikan) berlatar `sunk` tanpa garis.
    - Garis tepi tegas (3:1, WCAG 1.4.11) tetap wajib untuk kolom isian.
29. **Pil status hanya berisi kata, tanpa ikon di sampingnya.** Ikon segitiga, wajik, atau titik di samping kata status adalah hiasan AI slop. Informasi tidak bergantung pada warna saja karena kata statusnya selalu tertulis (HIG Accessibility).
30. **Kata status: Aman · Selisih sedang · Selisih besar** ([D], perlu disetujui pemilik).
    - Alasannya: "Perhatikan" dan "Cek" adalah kata perintah, tidak sejajar dengan "Aman" yang menggambarkan keadaan, dan terasa menyuruh atau menegur pemilik kafe.
    - Versi baru memakai istilah domain "selisih", netral, tidak menuduh siapa pun (`AGENTS.md` §1.3), dan menggambarkan keadaan bahannya.
    - Bila disetujui, glosarium dan `00_konsep.md` §6 perlu diperbarui pemilik.
31. **Tabel pratinjau data bergaya modern:**
    - tampilkan hanya kolom yang perlu untuk keputusan (contoh: Item, Qty, Qty2; Tanggal dibuang);
    - tanpa garis grid tebal; pemisah baris 1 dp `line`;
    - kolom yang sedang dipilih disorot `accent.tint`;
    - pilihan kolom memakai kontrol segmen, bukan chip;
    - wadahnya kartu kaca putih, bukan kotak kuning peringatan.

**Kolom isian, kartu penting, daftar panjang** (tinjauan kelima pemilik, 20 Des 2026)
32. **Garis kolom isian lembut saat pasif, jingga saat aktif.**
    - Pasif: 1 dp `#CFC8BF` (terang) / `#554D45` (gelap), tidak abu gelap atau hitam.
    - Aktif atau fokus: garis 2 dp `accent` jingga, seperti sekarang.
    - **Perbedaan dengan WCAG 1.4.11** (batas komponen 3:1): garis pasif ini sekitar 1,6:1. Pemilik memilih tampilan lembut. Penggantinya: label selalu terlihat di atas kolom, contoh isian di dalam kolom, tinggi 52 dp, dan latar kolom putih yang berbeda dari kartu. Pakai kembali garis tegas bila mode kontras tinggi sistem aktif.
33. **Kartu penting yang tinggi ditampilkan sebagai carousel mendatar, bukan ditumpuk ke bawah** (contoh: Bahan bocor terbesar).
    - **Kapan:** ada 2 kartu atau lebih yang masing-masing tingginya lebih dari sekitar 150 dp dan setara pentingnya.
    - **Bentuknya:**
      - geser mendatar dengan snap ke awal kartu;
      - kartu berikutnya **mengintip 28–40 dp** sebagai petunjuk bisa digeser;
      - tinggi kartu disamakan;
      - tombol aksi di dasar kartu, rata kanan.
    - **Batas:** maksimal 5 kartu. Bisa digeser dengan sentuh, seret mouse, dan roda mouse.
    - **Daftar lengkap** tetap tersedia dalam bentuk baris ringkas (di bawahnya atau di layar sendiri).
    - **Jangan dipakai untuk:** daftar yang harus dibandingkan berurutan, atau isian formulir.
34. **Daftar panjang (data pengguna bisa ratusan baris) tidak boleh membuat layar ringkasan tergulir tanpa ujung.**
    - **Layar ringkasan** (Beranda dan sejenisnya): maksimal **5 baris**, lalu tombol "Lihat semua n bahan". Target tinggi layar ringkasan **maksimal sekitar 2 kali tinggi layar**. Saat ini Beranda 1.583 px, sekitar 1,9 layar (perkiraan) di 390×844.
    - **Layar daftar penuh:**
      - baris ringkas maksimal 72 dp, bukan kartu tinggi;
      - dikelompokkan (lokasi atau kategori), dengan judul kelompok;
      - ada **kolom cari bila lebih dari 20 item**, dan filter chips yang bisa digeser;
      - dimuat bertahap (lazy list/paging), bukan semua sekaligus.
    - **Dilarang** menumpuk kartu tinggi per item untuk data yang bisa bertambah.
    - **Uji dengan data besar:** minimal 100 bahan dan 60 menu. Catat tinggi gulir layar ringkasan sebelum menyerahkan.
    - **Contoh penerapan (layar Hitung):**
      - daftar bahan wajib dikelompokkan per lokasi;
      - setiap kelompok berupa baris lipat (nama lokasi, jumlah bahan, tanggal hitung terakhir), terlipat secara bawaan;
      - kolom cari muncul otomatis bila bahan lebih dari 20; hasil cari membuka kelompok yang cocok;
      - tinggi layar turun dari 1.756 ke 1.064 px (sekitar 1,3 layar).

**Latar gradasi** (tinjauan pemilik, 23 Des 2026)
35. **Latar layar: krem bersih, jingga hanya cahaya kecil di tepi.** Menggantikan dua blob aprikot dan sage.
    - **Diperbarui 23 Des 2026 (pemilik):** cahaya hanya di pembuka, perkenalan, masuk, dan langganan. Semua layar kerja (Setup, Beranda, Hitung, Catat, Menu, rincian, Lainnya) memakai krem polos, supaya angka menjadi pusat perhatian.
    - **Dasar:** satu warna krem hampir putih, `#F8F5EC` (terang) / `#14110E` (gelap). Dasar tidak boleh ikut peach.
    - **Cahaya utama:** tepi kanan di sekitar 63–71% tinggi layar, tepi kiri di sekitar 42–50%. Tiap cahaya terdiri dari kuning madu di atas dan jingga koral di bawah. Pusatnya di luar tepi layar, lebarnya sekitar sepertiga layar, lalu memudar.
    - **Cahaya pendamping:** kanan atas dan kiri bawah, sangat pucat.
    - **Rasio:** tengah layar tetap krem. Bila jingga terasa mendominasi, kecilkan cahayanya.
    - Posisi dan warna diukur dari piksel gambar acuan pemilik; angka persisnya keputusan desain [D].
    - **Diam:** tidak bergerak dan tidak ikut tergulir. Dibuat dengan `RadialGradient` biasa, tanpa blur realtime.
    - Bilah atas Setup dan alas tombol mengambang memakai potongan latar yang sama, supaya tidak ada batas yang terlihat.
    - Semua teks di atas latar harus lolos 4,5:1 di titik terburuk yang bisa dilewati saat digulir.
36. **Titik progres dan tombol mengambang tidak boleh bertumpuk.** Jarak minimal 16 dp; cek di lebar 320, 360, 390, dan 430.

**Logo** (keputusan pemilik, 23 Des 2026)
37. **Logo Kloply: dua bentuk yang saling mengunci**, jingga dan hitam hangat. Berkas acuan ada di `desain/logo/`:
    - `kloply-logo.svg` untuk latar terang, `kloply-logo-gelap.svg` untuk latar gelap (bagian hitam menjadi krem), `kloply-ikon-aplikasi.svg` untuk ikon aplikasi.
    - **Logo lengkap** (bentuk + tulisan "kloply") adalah logo final dari pemilik, 23 Des 2026: `kloply-logo-lengkap.svg` dan `kloply-logo-lengkap-gelap.svg`. Dipakai di email, layar masuk, dan layar pembuka. Tulisannya garis vektor hasil jiplakan gambar pemilik; jangan diketik ulang dengan font lain. "klop" jingga `#E8650F`, "ly" cokelat `#30231A` (krem `#F8F5EC` di latar gelap).
    - Ikon aplikasi tetap memakai bentuknya saja, karena tulisan tidak terbaca di ukuran kecil [D].
    - Warna: jingga `#E8650F`, hitam `#1C1916`, krem `#F8F5EC`.
    - Jangan diputar, dicerminkan, diberi gradasi, bayangan, atau garis tepi, dan jangan mengubah lebar celahnya.
    - Ruang kosong di sekelilingnya minimal seperempat lebar logo [D].
38. **Tidak ada emoji di UI; semuanya ikon modern** (pemilik, 23 Des 2026).
    - Berlaku di layar, tombol, notifikasi, sheet, link karyawan, dan listing.
    - Panah, centang, silang, dan bintang juga tidak diketik sebagai huruf; pakai ikon Phosphor dari set yang sama.
    - Tanda hitung (+, −, ×) di dalam rumus tetap boleh karena itu angka, bukan ikon.
    - Tombol masuk Google memakai logo G resmi berwarna (`kebijakan/google_play.md` UIX-12).

**Audit unslop** (disetujui pemilik, 23 Des 2026)

Diadaptasi dari unslop oleh Damir Sokolovsky (@heydamir), CC BY 4.0, https://github.com/heydamir/unslop. Bila bertentangan dengan aturan pemilik di atas (misalnya kartu kaca), aturan pemilik yang berlaku.

39. **Arah desain.** Karakter: teliti, tenang, hangat. Dunia: rak bahan dan wadah kopi di dapur kafe. Satu pusat perhatian per layar.
40. **Judul layar menyebut isi atau periode** (contoh: "Laporan 12–18 Des"). Pengecualian sejak 24 Des 2026, atas permintaan pemilik: bagian atas Beranda berisi sapaan menurut jam HP (butir 76). Judul laporannya tetap ada di bawahnya.
41. **Data yang sama tidak tampil dua kali di satu layar.** Bahan di kartu geser tidak diulang di daftar bawahnya; progres cukup satu penanda.
42. **Satu warna aksen per grafik.** Jingga untuk angka yang diperiksa ("sebenarnya", "belum jelas"); pembandingnya abu.
43. **Garis takar** adalah ciri khas: garis jingga pendek yang menandai batas "seharusnya", sama seperti pada gambar dua wadah. Hanya dipakai untuk arti itu.
44. **Nama di grafik tidak dipotong garis bantu.** Pilih sisi yang bebas; bila tidak ada, garis berhenti di belakang nama.
45. **Area sentuh tombol minimal 44 px di prototipe,** walau bentuknya lebih kecil. Di Android ikuti 48 dp. Tautan di tengah kalimat dikecualikan.

**Tenang, lega, dan berkaca** (keluhan dan keputusan pemilik, 23 Des 2026; ukuran persisnya [D])
46. **Huruf kecil, bobot ringan, ruang lega.** Hanya satu angka utama yang besar.
    - Ukuran (sp, tinggi baris): isi 15/22, kecil 14/20, keterangan 12/18, judul layar 20/28, angka utama 36/44. Bobot paling tebal 500. Keterangan yang memengaruhi angka (satuan, isi kemasan, harga, alasan, peringatan) minimal 14 sp; 12 sp hanya untuk label sumbu, pil, waktu, dan penghitung langkah (keputusan pemilik, 25 Des 2026).
    - Warna: hitam pekat hanya untuk angka dan judul; pendukung memakai `teks2` dan `teks3`.
    - Jarak: tepi 24 dp, antar kelompok 40 dp, dalam kartu 20 dp, dalam satu gagasan 4–8 dp.
    - Tidak ada kotak di dalam kotak, garis pemisah antar baris, atau ikon berkotak yang sama di setiap baris. Status hanya ditulis bila bukan "Aman".
47. **Tren mingguan memakai satu garis halus** dengan bayangan lembut dan titik di minggu ini, bukan batang berjarak lebar. Label hanya di ujung: tanggal awal dan "Minggu ini". Garis tidak boleh melewati nilai data yang sebenarnya. Batang tetap boleh untuk membandingkan jumlah, misalnya seharusnya vs sebenarnya. Dasar: HIG Charts (garis untuk tren).
48. **Susunan kartu: satu gagasan, paling banyak empat unsur.** Kartu adalah ringkasan pendek yang membuka rincian, bukan tempat semua keterangan.
    - Kartu bahan: nama satu baris, satu angka rupiah, bilah takar (abu = seharusnya, jingga = lebihnya), lalu satu baris kaki berisi jumlah di kiri dan status di kanan. Kemungkinan sebab dan tombol pindah ke rincian; seluruh kartu bisa diketuk.
    - Judul tidak berbagi baris dengan pil bila membuat judul turun baris. Baris daftar: nama dan satu keterangan di kiri, satu nilai di kanan.
    - Pilihan sejenis disusun sebagai ubin sejajar (tiga kolom), bukan chip yang turun ke beberapa baris.
    - Dasar: [NN/g, Cards](https://www.nngroup.com/articles/cards-component/) (beberapa informasi pendek tentang satu konsep, menuju rincian) dan [Uxcel, Cards](https://uxcel.com/lessons/cards-best-practices-038) (tanpa garis pemisah, ruang kosong sebagai pemisah, teks pendek). Angka "empat" adalah [D]; kedua sumber tidak memberi batas jumlah.
49. **Kaca harus terlihat.** Kartu dan daftar tembus pandang, dan latar di semua layar punya cahaya lembut di tepi. Tanpa warna di baliknya, kaca tampak seperti kartu putih biasa. Ini mengubah hasil audit yang menghapus cahaya dari layar kerja; di layar kerja cahayanya 60% (gelap 75%).
    - Isi: putih ±46–54% (terang), cokelat gelap ±42–48% (gelap). Garis sorot 1 dp, bayangan lembut hanya di luar kartu, blur 28 px di prototipe.
    - Di aplikasi Android kartunya tanpa blur langsung, karena cahaya latarnya sudah lembut; hasilnya sama dan ringan di HP lama.
    - Tetap padat: isian, Hitung aktif, pesan error, dan mode Hemat. Tidak ada kaca di atas kaca.
    - Dasar: [NN/g, Glassmorphism](https://www.nngroup.com/articles/glassmorphism/) (contoh isi 30% + blur 25 px, garis tipis, kontras wajib lolos) dan [Figma, Glassmorphism](https://www.figma.com/resource-library/glassmorphism/) (perlu warna di baliknya, jangan ditumpuk). Isi Kloply lebih pekat dari contoh itu supaya teks kecil terbaca [D].
50. **Kontrol yang aktif berwarna jingga** (permintaan pemilik 23 Des 2026; rancangan prototipe, bentuk persisnya [D] (perlu disetujui pemilik)).
    - **Dua keadaan** (nyala/mati) memakai sakelar di baris daftar, langsung berlaku tanpa tombol simpan. Nyala: jingga, bulatan putih pindah ke kanan tanpa ikon di dalamnya, kata "Aktif" jingga di bawah nama. Mati: abu bergaris, kata "Nonaktif". Tandanya tidak pernah hanya warna.
    - **Tiga pilihan atau lebih** tetap kontrol segmen. Yang terpilih: jingga muda dengan teks jingga tua dan bayangan tipis.
    - **Tombol utama** punya gradasi jingga halus dan bayangan; **tombol sekunder tetap putih** (butir 28), hanya ditambah bayangan tipis.
    - Dasar: [HIG Toggles](https://developer.apple.com/design/human-interface-guidelines/toggles), [HIG Segmented controls](https://developer.apple.com/design/human-interface-guidelines/segmented-controls), [NN/g Toggle switch](https://www.nngroup.com/articles/toggle-switch-guidelines/).
51. **Tabel perbandingan paket menonjolkan paket yang ditawarkan.** Kolomnya jingga muda dari atas ke bawah, namanya label jingga, "Ya" ditulis sebagai teks jingga (bukan centang), dan nilai tetap ditulis (Semua, Penuh). Kolom pembanding netral dan tetap terbaca, jangan disamarkan. Tanpa garis antar baris.
    - Dasar: [NN/g Comparison tables](https://www.nngroup.com/articles/comparison-tables/): centang untuk ya/tidak, teks untuk nilai lain (Kloply memakai teks untuk keduanya, permintaan pemilik), warna kolom tipis boleh selama kontrasnya cukup. Menonjolkan satu kolom adalah permintaan pemilik, bukan anjuran sumber itu.
52. **Ikon hanya bila berguna** (permintaan pemilik 23 Des 2026). Ikon dipertahankan bila ia sendiri tombolnya (kembali, tutup, hapus, tambah, navbar) atau membedakan pilihan. Ikon yang hanya mengulang teks di sebelahnya dihapus, termasuk centang di sakelar, segmen, dan tabel.
53. **Tombol Google di bawah isian email**, dipisah kata "atau", dengan logo dan teks rata tengah (permintaan pemilik 23 Des 2026). Cara masuk hanya Google dan email (keputusan pemilik 23 Des 2026). Warna logo dan tombol tetap mengikuti UIX-12 di `kebijakan/google_play.md`.
54. **Peta Rapor Menu: balon kaca dalam satu area** (pilihan pemilik 23 Des 2026). Tanpa empat potongan area.
    - Warna = kelompok, ukuran = untung total. Letak tidak punya arti, dan itu ditulis di "Cara membaca".
    - Nama selalu di dalam gelembung. Gelembung terkecil dibesarkan sedikit supaya namanya terbaca [D].
    - Paling banyak 10 gelembung [D]; sisanya menjadi "+N lagi" yang membuka daftar. 0 menu: keadaan kosong; 1–2 menu: diberi catatan bahwa perbandingan belum terbaca.
    - Warna pekat hanya bila "Efek kaca" dimatikan.
55. **Setiap perubahan keadaan punya gerakan** (permintaan pemilik 23 Des 2026). Rinciannya di `02_motion_interaksi.md` §3.18. Warna gradasi tidak bisa bertransisi langsung; pudarkan lapisannya.
56. **Kosong bukan nol, dan tidak ada jalan buntu** (dari audit bagaimana-jika, disetujui pemilik 23 Des 2026; rincian di `03_audit_bagaimana_jika.md`):
    - yang belum diisi ditulis "belum dihitung", "belum ada resep", atau "belum diisi", dan tidak ikut dihitung;
    - setiap langkah persiapan bisa ditunda dengan "Nanti" dan dilanjutkan dari tempat yang sama;
    - setiap cara input punya layarnya sendiri; hasil baca otomatis selalu dicek pengguna;
    - gagal membaca file selalu memberi jalan lain: file lain, ketik, atau nanti;
    - angka tersimpan saat diketik; keluar tidak menghapus pekerjaan;
    - pengguna baru tidak melihat angka contoh sebagai hasil usahanya;
    - hasil minus ditulis "Kurang … dari seharusnya", tanpa tanda minus dan tanpa kata bocor;
    - angka janggal ditanyakan dengan tebakan perbaikannya, dan pengguna tetap boleh menyimpan;
    - tidak ada kelompok, warna status, atau tren bila datanya belum cukup;
    - menu yang rugi disebut rugi, dan simulasinya tidak menampilkan batas aman.

57. **Ilustrasi layar kosong** (permintaan pemilik, 23 Des 2026): satu gambar 3D matte kecil, segaya dengan gambar dua wadah, di atas kalimat dan tombolnya.
    - Dipakai di: Beranda pengguna baru, hitung tanpa bahan, menu kosong, catatan kosong, Rapor yang belum cukup, semua bahan pas, link tidak berlaku, dan cabang.
    - Tidak dipakai di: error, paket, masuk, langkah persiapan, dan hitungan terkirim.
    - Tinggi 112 dp [D]; tombol utama tetap terlihat tanpa menggulir. Sebelum gambarnya jadi, prototipe memakai bentuk pengganti.

58. **Lebih dari satu cabang** mengikuti `04_banyak_cabang.md`: laporan selalu per cabang, rupiah ditemani persen, tanpa peringkat, dan yang belum dihitung tidak ditulis Rp0.
59. **Email otomatis rata tengah dan bergaya aplikasi**, bukan templat umum: ada logo, kartu, chip, dan bahasa yang sama dengan aplikasi. Permintaan pemilik 23 Des 2026. Ini pengecualian dari teks rata kiri di dalam aplikasi. Rinciannya di `server/email/README.md`.
60. **Kode masuk memakai enam kotak** (permintaan pemilik, 24 Des 2026).
    - Kotak kosong bergaris abu lembut. Kotak aktif dan terisi bergaris jingga; yang terisi berlatar jingga muda. Angkanya hitam, tebal 800, 28 sp. Kotak terisi membesar halus 180 ms, dan diam bila gerak dikurangi [D].
    - **Di baliknya hanya ada satu isian asli.** Tempel sekali mengisi semua kotak, dan isi otomatis tetap jalan. WCAG 2.2 butir 3.3.8 mencontohkan enam kolom terpisah yang hanya terisi satu saat ditempel sebagai desain yang gagal (https://www.w3.org/WAI/WCAG22/Understanding/accessible-authentication-minimum.html, dibuka 24 Des 2026).
    - Ada tombol "Tempel kode". Papan klip hanya dibaca saat tombol itu ditekan [D]. Spasi, tanda hubung, dan kalimat di sekitar kode diabaikan.
    - Di Android, jenis isi otomatis yang ada hanya untuk kode SMS (`ContentType.SmsOtpCode`); untuk kode email belum ditemukan, jadi tombol tempel wajib ada.
61. **Tombol yang menunggu hasil selalu menunjukkan prosesnya** (permintaan pemilik, 24 Des 2026).
    - Berlaku untuk semua tombol yang memanggil server, membuka layanan lain, atau bekerja lebih dari 1 detik: kirim kode, periksa kode, masuk Google, buat dan batalkan link, undangan, cabang, hapus akun, langganan, baca foto, siapkan gambar.
    - Saat ditekan: spinner 18 dp di kiri, label berganti menjadi proses nyata ("Mengirim kode…", bukan "Memuat…"). Warna, lebar, dan tinggi tombol tetap. Tekanan kedua diabaikan.
    - Lebih dari 10 detik: beri tahu sinyalnya lambat dan tidak perlu ditekan lagi. Gagal: tombol kembali seperti semula, isian tidak hilang, dan ada kalimat apa yang harus dilakukan.
    - Pekerjaan yang jumlahnya diketahui (misal impor 52 menu) memakai langkah dan angka nyata, bukan spinner.
    - **Simpan ke HP tidak memakai spinner** karena langsung jadi. Tanpa jeda buatan. Lama tunggu di prototipe hanya contoh.
    - Layar ditutup saat menunggu: hasilnya tidak boleh memindahkan pengguna ke layar lain.
    - Kirim ulang kode baru bisa ditekan setelah 60 detik, dan sisa detiknya terlihat.
    - Pembaca layar: `aria-busy` dan pengumuman status. Gerak dikurangi: spinner berdenyut pelan, bukan berhenti.
    - Dasar: HIG Buttons dan Progress indicators; NN/g (response times, progress indicators); Primer (loading, button).
62. **Tombol belum bisa dipakai sampai isiannya lengkap, dan alasannya terlihat** (permintaan pemilik, 24 Des 2026).
    - **Tidak ada pilihan yang sudah ditandai** di Setup dan di formulir: jenis usaha, cara catat, file, lama penjualan, takaran, bahan, satuan, cabang. Nama usaha dan jam hitung kosong dengan contoh di placeholder, dan **boleh dilewati**; ditanyakan sekali lagi setelah laporan pertama (keputusan pemilik, 25 Des 2026). Alasannya: pilihan bawaan yang tidak diperiksa langsung menjadi angka laporan yang salah.
    - Tombol abu dengan teks yang tetap terbaca (kontras minimal 4,5:1), bukan dipudarkan. Di atasnya ada **satu kalimat tentang satu hal yang kurang** ("Pilih jenis usahamu dulu"). Kalimat berganti mengikuti isian dan hilang saat lengkap.
    - Bila tetap ditekan: layar bergulir ke bagian yang kurang, kalimatnya disorot, dan isiannya difokuskan. Tidak diam saja.
    - Secara teknis tidak memakai `disabled`, tetapi `aria-disabled` dan `aria-describedby`, supaya tetap terbaca pembaca layar. Di Compose: `semantics { disabled() }` dengan klik yang tetap ditangani.
    - **Tetap aktif:** langkah yang boleh dilewati (harga belanja, resep kosong "Lewati dulu", menu yang belum dicocokkan), tombol Kembali dan Batal.
    - **Melewati tidak terlihat sama dengan melanjutkan:** "Lewati dulu" memakai gaya tombol kedua (keputusan pemilik, 25 Des 2026).
    - **Tetap terisi sejak awal:** saran yang berasal dari data pengguna (harga belanja terakhir setelah bahannya dipilih, pola pindah bahan), takaran contoh yang ditulis "perkiraan", sakelar, dan langganan bulanan di paywall (keputusan pemilik 23 Des 2026).
    - Pertentangan yang dicatat: GOV.UK menyarankan menghindari tombol nonaktif, dan `AGENTS.md` §1.4 meminta selalu ada isian bawaan. Permintaan pemilik yang dipakai; kekurangan tombol nonaktif ditutup dengan kalimat dan perilaku di atas.
63. **Waktu mengikuti zona waktu HP** (permintaan pemilik, 24 Des 2026).
    - Format: "Sab 26 Des, 09.30 WIB". Tanpa detik. WIB, WITA, WIT untuk Indonesia; negara lain memakai singkatan dari sistem.
    - Kejadian disimpan sebagai titik waktu UTC (`timestamptz`), lalu ditampilkan menurut HP yang membukanya. Link yang dibuat di Jakarta tampil dalam WITA di HP Makassar.
    - **Tanpa izin lokasi.** Zona waktu dan bahasa sudah tersedia dari Android (`ZoneId.systemDefault()`, bahasa aplikasi per sistem). Google Play meminta izin lokasi hanya untuk fitur yang memang membutuhkannya.
    - Jam hitung harian mengikuti zona waktu usaha [D] (perlu disetujui pemilik).
64. **Bilah atas sub halaman menempel; judul sejajar tengah dengan tombol kembali** (permintaan pemilik, 24 Des 2026). Ini memperbarui butir 19 untuk sub halaman.
    - Berlaku untuk **setiap layar yang punya tombol kembali atau tutup**, tanpa melihat panjang isinya sekarang. Tab utama tetap ikut tergulir karena navigasinya sudah ada di bawah.
    - Saat di atas: tanpa latar. Saat isi lewat di belakangnya: latar warna layar yang pekat, memudar di tepi bawah. Tanpa garis, bayangan, atau blur.
    - Titik tengah judul (atau judul dan keterangannya) sama dengan titik tengah ikon, selisih paling besar 1 px. Judul paling banyak 2 baris.
    - Tombol keputusan (Kirim hitungan, Setujui, Minta hitung ulang) mengambang di bawah, karena daftarnya bisa panjang.
    - Dasar: HIG Toolbars; NN/g Sticky Headers (kecil, pekat, gerak minimal); Android `pinnedScrollBehavior`.
65. **Setiap layar berdaftar diuji dengan 100 baris**, bukan hanya isi contoh (permintaan pemilik, 24 Des 2026).
    - Panel peninjau punya "Jumlah data: Banyak (100 baris)". Yang dicek: tombol kembali tetap bisa ditekan setelah digulir sampai habis, tombol utama terlihat, dan tidak ada yang meluber.
    - Lebih dari 20 baris: ada kolom cari. Catatan yang terus bertambah tampil sebagian (5 di layar ringkasan, 20 di layar daftar), lalu "Lihat 20 lagi".
    - Daftar yang harus diperiksa semuanya (hasil baca, resep, harga) tetap tampil penuh.
66. **Layar sempit tidak boleh merusak teks** (permintaan pemilik, 24 Des 2026).
    - Lebar terkecil yang wajib rapi: 320 dp. Dasar: [WCAG 1.4.10 Reflow](https://www.w3.org/WAI/WCAG22/Understanding/reflow.html).
    - Yang tidak boleh pecah baris: teks tombol, chip, label status, harga, serta angka dengan satuannya ("7 botol", "18 Des", "22.42 WITA").
    - Bila ruang kurang, **pindahkan seluruh kelompoknya**, jangan mengecilkan kolom nama sampai turun per kata. Contoh: di layar "Berapa yang terjual?" dan "Resep", nama di atas, isian selebar baris di bawahnya.
    - Baris terakhir tidak boleh hanya berisi satu kata sisa. Judul, nama, dan petunjuk pendek memakai `text-wrap: balance`; paragraf memakai `pretty` ([MDN](https://developer.mozilla.org/en-US/docs/Web/CSS/text-wrap)). Di Compose: `LineBreak.Heading` untuk judul dan `LineBreak.Paragraph` untuk isi ([Android](https://developer.android.com/develop/ui/compose/text/style-paragraph)).
    - Sampai 350 dp: padding layar dan kartu 16 dp, bukan 24 dan 20 [D]. Ukuran huruf tidak turun di bawah 12 sp.
    - Tombol pilihan cepat selebar isinya dan mengisi baris, bukan kolom sama lebar yang memaksa teksnya turun.
    - Cek dengan pengukuran, bukan hanya mata: jumlah baris, lebar baris terakhir, dan kotak teks yang saling menimpa, di 320 dan 360, termasuk sheet.
67. **Gerakan yang jalan sendiri: bergerak sejak awal, pengguna yang memegang tombol berhenti** (permintaan pemilik, 24 Des 2026).
    - Jangan menyuruh pengguna menggerakkan sesuatu. Kalimat seperti "Geser untuk melempar" tidak dipakai.
    - Tombolnya selalu terlihat di dekat grafik, dengan ikon dan kata: "Hentikan gerakan", lalu "Gerakkan". Dasar: [WCAG 2.2.2](https://www.w3.org/WAI/WCAG22/Understanding/pause-stop-hide.html).
    - Bila animasi dikurangi, keadaan awalnya diam, tetapi tombol "Gerakkan" tetap ada.
68. **Gelembung Rapor Menu tetap kaca, dengan tepi halus dan tanpa bayangan** (permintaan pemilik, 24 Des 2026). Melengkapi butir 54.
    - Mode "Efek kaca" aktif: badan tembus pandang, warnanya memadat ke arah tepi, kilau kecil di kiri atas, dan cahaya lembut yang menembus di kanan bawah.
    - Garis tepi 1 dp memakai warna gelembungnya sendiri yang dilemahkan. Jangan garis gelap atau hitam. **Tanpa bayangan jatuh.**
    - "Efek kaca" dimatikan: warna rata, tepi tetap halus.
    - Teks di dalamnya minimal 4,5:1 di titik terburuk sepanjang teks, bukan hanya di tengah.
69. **Aksi punya gerak, bunyi, dan getar yang singkat** (permintaan pemilik, 24 Des 2026). Resep, dasar, dan angkanya di `03_gerak_aksi_dan_suara.md`. Berlaku di semua Android yang didukung; bila HP-nya diam, Lainnya menyebut sebabnya (25 Des 2026).
    - Hapus: isi baris tersedot ke tombol sampahnya, daftar merapat, bunyi desis pendek, dan "Urungkan" langsung tersedia.
    - Tambah belanja atau bahan terbuang: catatan kecil terbang ke tab Catat, tabnya berdenyut, barisnya disorot sebentar. Terbang hanya dipakai bila tujuannya terlihat di layar.
    - Data berubah saat ditekan dan tidak menunggu gerak. Ketukan kedua pada baris yang sedang dihapus diabaikan.
    - Bunyi yang sama paling banyak dua kali berturut-turut. Tidak ada bunyi saat menghitung stok, berpindah layar, atau melihat angka kerugian.
    - Lainnya, Tampilan dan suara: sakelar "Suara", "Getaran", dan "Kurangi animasi" terpisah. Bawaan suara aktif [D] (perlu disetujui pemilik).
    - Suara tidak pernah menjadi satu-satunya tanda; hasilnya selalu tertulis juga.
70. **Rentang waktu bisa dipilih sendiri** (permintaan pemilik, 24 Des 2026).
    - Susunannya: panah mundur, tombol rentang yang menyebut tanggal dan jumlah hari, panah maju. Panah bergeser sepanjang rentangnya sendiri, supaya yang dibandingkan sama panjang [D].
    - Tombol rentang membuka pilihan siap pakai (7, 14, 28 hari terakhir, bulan ini, bulan lalu) dan "Pilih tanggal sendiri" berupa kalender. Dasar: [NN/g Date input](https://www.nngroup.com/articles/date-input/): kalender cocok untuk memilih rentang dekat hari ini, dan tanggal yang tidak masuk akal tidak ditawarkan. Di Compose: [`DateRangePicker`](https://developer.android.com/develop/ui/compose/components/datepickers).
    - Tanggal di luar data tidak bisa dipilih. Rentang data disebut di judul lembar.
    - Kurang dari 14 hari di Rapor Menu: terjual dan untung tetap tampil, pengelompokan tidak, dan alasannya ditulis. Batas 14 hari adalah aturan Kloply [D] (`01_mekanisme.md`).
    - Laporan bahan hilang hanya bisa memakai rentang **dari hitungan ke hitungan**, karena selisih butuh stok awal dan stok akhir. Rancangannya di butir 81.
71. **Ikon menu bar: garis tipis dengan satu bagian jingga** (pilihan pemilik, 24 Des 2026).
    - Kotak 24, tebal garis 1,5, bagian jingga 2. Tinggi dan lebar gambar seimbang antar ikon, sekitar 16.
    - Beranda rumah, Hitung toples berisi, Catat kertas dan pena, Menu cangkir, Lainnya penggeser. Logo tidak dipakai sebagai ikon menu (sudah dicoba dan ditolak pemilik).
    - Tanpa titik penanda di atas ikon. Yang perlu dicocokkan tampil sebagai kartu di layar Catat.
72. **Setiap jumlah bisa diketik, dan papan ketiknya papan angka** (permintaan pemilik, 24 Des 2026).
    - Tombol "+" dan "−" hanya jalan pintas untuk koreksi kecil, tidak pernah satu-satunya cara. Dasar: NN/g, Input Steppers [S].
    - Tombol ¼ ½ ¾ dan "Utuh" selalu menambah, di semua layar (keputusan pemilik, 25 Des 2026).
    - Bilangan bulat dan kode verifikasi: `inputmode="numeric"` (Compose `KeyboardType.Number`). Jumlah yang bisa pecahan: `inputmode="decimal"` (`KeyboardType.Decimal`), koma dan titik sama-sama diterima. Jangan `type="number"`. Dasar: GOV.UK Design System, Text input; MDN, inputmode [S].
    - Saat isian disentuh: kursor terlihat, isi lama terpilih sehingga angka baru langsung menggantikannya.
    - Tombol papan ketik "berikutnya" pindah ke isian angka berikutnya; di Hitung stok langsung ke bahan berikutnya tanpa menutup papan ketik. Isian terakhir memakai "selesai". Dasar: MDN, enterkeyhint [S].
    - Kosong atau bukan angka tidak pernah diam-diam menjadi angka lama; tombol simpan menyebut yang kurang (butir 62).
    - Isian yang sedang diketik dan tombol utamanya tidak boleh tertutup papan ketik (Compose `imePadding`).
    - Di layar yang tingginya di bawah 720 dp, selama papan ketik terbuka: keterangan di bawah judul lembar dan tombol kedua menyingkir, supaya isiannya tetap terlihat utuh. Judul dan tombol utama tetap. Keduanya kembali saat papan ketik ditutup. Batas 720 dp [D] (perlu disetujui pemilik).
73. **Sakelar di kanan, seluruh baris bisa diketuk** (temuan pemilik, 24 Des 2026). Tulisan di kiri, sakelar di ujung kanan, dekat jempol kanan.
74. **Atur jarak tepi, bukan mengunci ukuran isi** (koreksi pemilik, 24 Des 2026).
    - Gambar, grafik, kartu, dan isian mengisi lebar yang tersisa setelah jarak kiri-kanan. Ukuran mati dalam px tidak dipakai untuk isi.
    - Batas tinggi hanya pengaman di layar pendek supaya teks tidak tertutup tombol.
    - Setiap perubahan ukuran dilihat di 320, 390, 430, dan 600, bukan hanya di layar sempit.
75. **Satuan satu huruf ditulis lengkap** (permintaan pemilik, 24 Des 2026): gram, liter. Yang lebih dari satu huruf tetap: ml, kg.
76. **Kepala Beranda: satu bidang jingga penuh, bukan kartu** (pilihan gaya pemilik, 24 Des 2026; menggantikan tiga rancangan sebelumnya).
    - Susunan: lingkaran profil di kiri, sapaan dan nama di tengah, lonceng di kanan; lalu "Bahan hilang", angka utama, bandingannya, nama cabang, dan dua aksi ("Hitung stok", "Catat belanja").
    - Ganti cabang lewat teks "Cabang Dago ⌄", tanpa kotak putih. Tetap di Beranda setelah berganti. Satu cabang: tanpa pilihan. Kepala cabang: nama cabangnya saja. Cabang yang belum dihitung menampilkan ajakan menghitung.
    - Sapaan mengikuti jam HP: pagi 04.00–10.00, siang 10.00–14.00, sore 14.00–18.30, malam 18.30–04.00. Dasar: kebiasaan umum menurut [RRI, Rubrik Bahasa](https://rri.co.id/cek-fakta/696526/seperti-ini-penggunaan-kata-siang-malam-pagi-dan-sore-dalam-sapaan), bukan batas baku. Daftar sapaan [D] (perlu disetujui pemilik).
    - **Saat digulir, baris atas tetap di tempatnya**; sapaan berganti menjadi nama cabang dan angka. Isi di bawahnya larut, tidak pernah menimpa. Tinggi akhirnya bilah status + 12 + 44 + 12 dp: **jarak di atas dan di bawah tombol harus sama**. Dasar: [NN/g, Sticky headers](https://www.nngroup.com/articles/sticky-headers/). Di Android: `exitUntilCollapsed`.
    - **Gradasi halus:** satu rona, beda terang yang kecil, cahaya lembut dari kiri atas dengan banyak titik henti. Tidak ada lingkaran atau bentuk bertepi tegas di atasnya. Bidang yang mengecil memakai gradasi yang sama, bukan gradasi baru.
    - Angka utama tidak ditulis dua kali: bagian laporan mulai dari grafiknya.
77. **Keterangan yang opsional tidak dipajang** (permintaan pemilik, 24 Des 2026). Cara menghitung, rumus, dan penjelasan panjang dibuka lewat baris seperti "Lihat cara menghitungnya" yang memunculkan lembar.
    - Isi lembar dibagi per langkah, masing-masing dengan judul. Satu baris satu angka: tanda hitung di kiri, nama, keterangan kecil di bawah nama, angka rata kanan. Hasil tiap langkah tebal dan dipisah garis.
    - Jangan menulis rumus sebagai satu kalimat ("312 kopi susu × 150 ml + 148 latte × 200 ml + …").
78. **Riwayat dan urutan waktu memakai garis tegak** dengan titik, seperti jadwal masa coba (permintaan pemilik, 24 Des 2026). Terbaru di atas dengan titik jingga; tiap butir berisi kejadian, waktu, lalu keterangan.
79. **Catatan informasi bukan kartu** (permintaan pemilik, 24 Des 2026). Kalimat yang hanya memberi tahu ditulis langsung di latar: ikon info kecil, teks 14 sp warna `teks2`. Kartu hanya untuk isi yang berdiri sendiri atau bisa disentuh.
80. **Layar lebar dan huruf besar** (audit 24 Des 2026). Angka 600 dan 640 [D] (perlu disetujui pemilik).
    - Satu sumber jarak tepi (`--sisi`): 24 dp, 16 dp di bawah 350, dan di atas 648 isi mengalir dalam kolom 600 dp di tengah. Lembar bawah paling lebar 640 dp.
    - Ukuran benda di dalam isi memakai persen dengan batas, bukan angka mati (kartu geser 74%, batang grafik 60%).
    - Saat huruf diperbesar, baris dan tombol boleh turun baris; angka rupiah tidak boleh keluar layar.
81. **Periode laporan bahan hilang** (permintaan pemilik, 24 Des 2026) dibuka dari tulisan kecil di kanan judul "Laporan", tepat di atas grafik ("12–18 Des" dengan panah bawah). Susunan butir 70 tidak dipakai di sini: di dasbor, grafik harus paling menonjol. Ketukannya membuka lembar pilihan.
    - Periode selalu dari hitung stok ke hitung stok berikutnya, karena selisih butuh stok awal dan stok akhir (`01_mekanisme.md` §2).
    - Di kalender, mengetuk satu tanggal memilih seluruh minggunya; mengetuk minggu lain memperpanjang. Tanggal tanpa laporan tidak bisa dipilih.
    - Kepala Beranda selalu menampilkan minggu terbaru. Bila periode lama dipilih, totalnya muncul di bagian laporan dan rentangnya ditandai di grafik.
    - Di aplikasi Android (24 Des 2026, [D], perlu disetujui pemilik):
      - kata "laporan" dipakai, bukan "minggu", karena jarak hitung stok bisa 3 hari atau 10 hari;
      - bahan di periode lama membuka rincian penuh seperti laporan terbaru, bukan ringkasan pendek, karena catatannya masih bisa dibetulkan;
      - beberapa laporan digabung dengan menghitung dari stok awal pertama ke stok akhir terakhir, bukan menjumlahkan angkanya; batas rupiah untuk warna status ikut dikalikan banyaknya laporan;
      - tulisan periodenya bisa diketuk hanya bila ada dua laporan atau lebih.
82. **Tidak ada elemen bawaan peramban atau sistem lama** (permintaan pemilik, 24 Des 2026).
    - Penanda gulir berupa garis tipis 3 dp yang muncul saat digulir lalu memudar. Tidak ada jalur, panah, atau batang tebal. Isi lembar yang masih berlanjut memudar di tepi bawah.
    - Jam dipilih dengan roda gulir, tanggal dengan kalender sendiri. Tidak ada gagang ubah ukuran di isian teks, dan tidak ada cincin fokus yang muncul sendiri saat lembar dibuka.
    - **Aplikasi mengikuti prototipe** (`prototipe/index.html`), termasuk ketebalan huruf dan warnanya. Permintaan pemilik, 26 Des 2026. Lembar bawah berlatar putih polos dengan gagang tipis dan judul 16 sp. Pilihan berbentuk chip setinggi 36 dp, dengan bidang sentuh tetap 48 dp. Yang sengaja berbeda: penjelasan angka tetap minimal 14 sp (butir 46), mode tampilan tetap dua, dan pemberitahuan "Data contoh" di laporan contoh.
83. **Semua riwayat bergaris tegak** (perluasan butir 78): riwayat hitungan, catatan harian, pindah bahan, dan riwayat perubahan. Terbaru di atas dengan titik jingga. Daftar biasa (bahan, menu, cabang) tidak.
84. **Jarak tombol seragam** (permintaan pemilik, 24 Des 2026): dua tombol bertumpuk berjarak 8 dp, tombol terbawah 40 dp dari tepi layar, 28 dp di dalam lembar. Salah tekan dicegah dengan "Urungkan", bukan dengan merenggangkan tombol.
85. **Latar kepala Beranda: beberapa cahaya bertumpuk** (permintaan pemilik, 24 Des 2026), sekeluarga dengan latar pembuka: krem, kuning madu, aprikot, dan jingga. Setiap cahaya luruh mengikuti kurva lonceng supaya tidak ada tepi. Pilihan pemilik: **Madu**, dasar #FFDDB4 ke #FFCF9F; warna dan letak cahayanya ada di `prototipe/index.html` (`#kep`). Kartu WA memakai gradasi yang sama, selalu versi terang (keputusan pemilik, 24 Des 2026).
86. **Nyaman untuk jempol dan tahan salah tekan** (audit 24 Des 2026).
    - Tiga pilihan sebaris: menolak di kiri, mengubah di tengah, mengiyakan di kanan, jarak 8 dp.
    - Aksi yang dipakai bergantian diletakkan berdekatan. Di layar isi jumlah, tombol + dan Lanjut berjarak sekitar sepertiga tinggi layar.
    - Lembar yang tertutup sebelum disimpan bisa dibuka lagi dengan isinya ("Buka lagi"). Seluruh kepala lembar bisa ditarik.
    - Ketukan kedua pada tombol simpan diabaikan. Pesan bawah tidak pernah menutup tombol utama atau tersembunyi di belakang lembar.
    - Angka penting yang di bawah lipatan ditulis di tombolnya ("Simpan, Rp18.500").
    - Tidak ada baris berpanah atau tombol yang tidak bereaksi.
    - Isian hanya boleh mengubah datanya sendiri, walau pengguna sudah pindah ke isian berikutnya.
    - Di Android: gestur kembali menutup lembar dulu, dan isi mengikuti tinggi papan ketik (`imePadding`).

87. **Angka dan isian pengguna tidak boleh salah atau hilang diam-diam** (simulasi pengguna, 24 Des 2026; ambang angka di sini [D], perlu disetujui pemilik).
    - Resep disimpan per menu. Mengganti menu tidak memindahkan takaran.
    - Rekap yang ditempel: baris total, omzet, dan rupiah tidak menjadi menu. Baris yang meragukan ditandai dengan alasannya, dan baris yang tidak ikut selalu terlihat serta bisa dijadikan menu.
    - Tebakan nama menu yang belum dicek tidak ikut dihitung; masuk "Perlu dicocokkan".
    - Angka yang janggal dijawab dengan usul yang bisa diketuk ("Maksudnya 25 kg?"), tidak diubah sendiri. Ambang: isi kemasan di bawah 100 gram/ml, harga di bawah Rp500, stok mulai 100 kg/liter.
    - Penjualan disimpan per tanggal. Tanggal yang sama ditanya: ganti atau tambahkan.
    - Pilihan bahan dan menu selalu milik pengguna sendiri. Nama yang sama ditolak tanpa membedakan huruf besar.
    - Ketukan kedua yang jatuh di layar baru diabaikan sebentar.
    - Daftar pilihan panjang punya kolom cari; pilihan di lembar menampilkan beberapa dulu.
    - Penghapusan tetap terjadi walau animasinya terputus.
88. **Hasil coba di HP pemilik** (permintaan pemilik, 24 Des 2026).
    - **Mode tampilan hanya dua**, lewat sakelar "Mode gelap". Bawaannya terang dan pilihannya diingat.
    - **Isian harga menulis "Rp" dan titik ribuannya sendiri**: mengetik 3000 langsung tampil Rp3.000. Yang disimpan hanya angkanya. "38rb" yang ditempel dibaca 38.000. Isian jumlah bahan tidak memakai Rp.
    - **Tombol Keluar merah**, sama dengan tombol hapus akun, karena keduanya mengubah akun. Tombol lain tidak ikut merah.
    - **Suara** terdengar di aksi, angka kode masuk, sakelar, dan roda jam. Ada sakelar "Suara", dan selalu diam saat HP senyap (`03_gerak_aksi_dan_suara.md` §10).
    - **Papan ketik tidak menggeser apa pun selain isi dan tombol bawahnya.** Bilah tab dan pudarannya diam di belakang papan ketik. Isian yang disentuh berhenti 32 dp dari tepi, tidak tertutup pudaran.
    - **Lembar selesai naik dulu, baru papan ketiknya.** Lembar juga turun saat ditutup, tidak hilang mendadak.
    - **Kelancaran dinilai dari versi rilis**, bukan versi debug, dan diukur dengan `aplikasi/alat/perangkat.py`.
    - **Layar kosong memakai ilustrasi 3D** dari `gambar/kosong/`, tinggi 112 dp, supaya teks dan tombolnya tetap yang utama.
89. **Layar pembuka selalu membawa logo** (permintaan pemilik, 25 Des 2026).
    - Logo tampil lewat layar pembuka sistem setiap kali aplikasi dibuka dari keadaan mati, dari mana pun dibukanya. Android 13 ke atas membutuhkan `windowSplashScreenBehavior` = `icon_preferred`; tanpa itu latarnya bisa kosong. Android 8 sampai 11 memakai latar jendela berlogo.
    - Pengguna baru melihat lanjutannya sebelum perkenalan: bentuk logo mulai di tempat dan ukuran yang sama, lalu tulisannya terbuka. Tidak ada dua layar pembuka yang terlihat terpisah (`kebijakan/google_play.md` UIX-11).
    - Yang sudah memakai Kloply tidak ditahan di layar pembuka.

**Cek sebelum menyerahkan**
14. **Cek visual sebelum finalisasi.** Lihat setiap layar dan sheet yang disentuh, dengan tangkapan layar, di lebar 320, 360, 390, 412, dan 430 dp, dalam mode terang dan gelap. Jalankan juga cek kontras. Pemeriksaan kode saja tidak cukup.

---

## 4. Daftar periksa singkat

- [ ] Sudah membaca dokumen ini, lalu skill dan dokumen desain terkait.
- [ ] Topik HIG untuk komponen yang dibuat sudah ada di "Catatan HIG per topik" (`00_desain_sistem.md`); bila belum, sudah dibuka di situs HIG dan dicatat.
- [ ] Hierarki: satu hal terpenting per layar, di atas-kiri; judul vs subjudul jelas.
- [ ] Teks isi rata kiri dan mengisi lebar; hanya nilai pendek di kanan.
- [ ] Kartu/wadah kaca; nav dan sheet kaca paling kuat; Hemat lebih pekat.
- [ ] Sudut halus; tidak ada garis tepi berwarna; tidak ada yang menyembul.
- [ ] Jarak lega (butir 46): 40 dp antar kelompok, 20–24 dp di dalam kartu, 4–8 dp dalam satu gagasan.
- [ ] Isi kartu paling banyak empat unsur dan kacanya terlihat (butir 48).
- [ ] Alur bertahap: bingkai tetap, isi berganti halus, tombol utama menempel di bawah.
- [ ] Tidak ada yang meluber atau terpotong di 320–430 dp, terang dan gelap.
- [ ] Kontras AA lolos; status tidak hanya warna.
- [ ] Bilah atas sub halaman menempel, judul sejajar tengah dengan ikon (butir 64); semua daftar dicoba dengan 100 baris (butir 65).
- [ ] Tombol yang menunggu menunjukkan proses (butir 61); tombol yang belum siap menyebut yang kurang (butir 62).
- [ ] Di 320 dan 360 tidak ada satuan, harga, atau tombol yang pecah baris, dan tidak ada baris sisa satu kata (butir 66).
- [ ] Gerakan yang jalan sendiri punya tombol berhenti yang terlihat (butir 67).
- [ ] Hapus bisa diurungkan; bunyi dan getar bisa dimatikan dan tidak menjadi satu-satunya tanda (butir 69).
- [ ] Kartu periksa perilaku pengguna (`04_perilaku_pengguna.md` §3) sudah dijawab tertulis.
- [ ] Tidak ada rumus atau penjelasan panjang yang terpajang, dan catatan informasi tidak dibungkus kartu (butir 77–79).
- [ ] Tidak ada elemen bawaan lama; semua riwayat bergaris tegak; jarak tombol seragam; tidak ada tombol mati (butir 82–86).
- [ ] Isian janggal ditanyakan, tebakan tidak dihitung diam-diam, dan resep tersimpan per menu (butir 87).
- [ ] Papan ketik sungguhan sudah dicoba di isian baru: jarak tetap, tidak ada yang tertutup, tidak tersendat (butir 88).
- [ ] Jam memakai zona waktu HP, tanpa izin lokasi (butir 63).
- [ ] Chips yang tidak muat bisa digulir mendatar dengan tepi memudar.
- [ ] Grafik dasbor rapi; teks grafik tidak lebih besar dari teks pendukung.
- [ ] Tangkapan layar sudah dilihat sendiri sebelum lapor selesai.
