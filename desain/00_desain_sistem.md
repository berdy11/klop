# Kloply: desain sistem (ringkasan dan keputusan)

Status: **v0.2, 20 Des 2026** (menambah keputusan pemilik soal sudut, ilustrasi, perkenalan, dan nada bahasa). Detail ada di dua dokumen sumber:
- `01_visual_warna.md`: warna, kaca, tipografi, komponen, larangan.
- `02_motion_interaksi.md`: token gerak, 17 interaksi, larangan, performa.

## Arah visual: "Jingga Senja di atas Batu Hangat"

- **Latar:** krem hampir putih `#F8F5EC` (terang) dan `#14110E` (gelap), dengan cahaya jingga kecil di tepi kiri dan kanan. Rinciannya di `00_aturan_tertinggi_uiux.md` butir 35.
- **Permukaan:** kaca beku putih dengan 3 tingkat elevasi. Kaca tidak boleh ditumpuk di atas kaca.
- **Aksen:** satu jingga, `#E8650F`. Jingga **hanya untuk aksi dan posisi**: tab aktif, tombol utama, chip terpilih, cincin progres. Jingga tidak dipakai untuk makna data, angka Rp, atau status.
  - Teks di atas jingga memakai tinta gelap `#1C1916` (kontras 5,25:1).
  - Putih di atas jingga hanya untuk ikon. Kontrasnya 3,33:1, dan angka ini sudah diverifikasi ulang dengan rumus WCAG.
- **Status:** selalu warna + bentuk + kata.
  - aman: hijau tua, ●✓
  - perhatikan: oker, ▲
  - cek: merah mawar, ◆
- **Angka "Bahan hilang"** ditulis dengan tinta netral, bukan merah. Tujuannya agar pengguna tenang, bukan panik.
- **Baris pembanding** ("Turun Rp… dari minggu lalu"): warna mengikuti arti hasilnya, bukan arah angkanya, dan berlaku juga untuk angka rupiahnya. Bahan hilang turun = hijau, naik = merah mawar, sama = netral (keputusan pemilik, 24 Des 2026). Kata "Turun" atau "Naik" selalu tertulis, supaya warna bukan satu-satunya tanda.
- **Font:** **Inter** (SIL OFL 1.1), sans serif modern; `tnum` terverifikasi. Keputusan pemilik, 20 Des 2026: ganti dari Plus Jakarta Sans ke sans serif modern. Pemilihan Inter: [D] (perlu disetujui pemilik), karena sudah tercatat di `01_visual_warna.md` §4.1 dengan angka tabular terverifikasi.
- **Ikon:** Phosphor.
- **Ukuran sentuh:** minimal 48 dp. Tombol −/+ di layar hitung stok 56 dp.
- **Sudut:** semua sudut halus, termasuk ujung isi bilah progres, batang grafik, dan ujung garis. Detail di `01_visual_warna.md` §5.
- **Gambar:** satu gambar 3D matte untuk perkenalan dan feature graphic; penjelasan fitur memakai potongan UI asli. Detail di `01_visual_warna.md` §6.10.
- **Bahasa layar:** santai dan ramah, langsung menyapa pengguna dengan "kamu". Detail di `bahasa/00_panduan_gaya.md` §1 butir 7 dan §2.
- **Yang tidak ikut dari gambar referensi:** tombol sparkle/AI di nav dan kartu premium bergradien holografis. Keduanya termasuk pola AI slop.

## Arah gerak

- Memakai skema **Standard** Material 3, bukan Expressive. Nilai data (angka, batang grafik) tidak boleh memantul melewati nilai sebenarnya.
- Batas durasi:
  - aksi yang sering: ≤250 ms;
  - satu koreografi utuh: ≤900 ms.
- Count-up "Bahan hilang" dimulai dari angka periode lalu, hanya sekali per laporan baru, tanpa getaran.
- Impor dan analisis ditampilkan sebagai langkah nyata, bukan spinner palsu.
- Tidak ada confetti.
- Pengaturan di dalam aplikasi: **"Kurangi animasi"** dan **"Efek kaca"**.

## Catatan HIG per topik (sumber utama aturan UI)

Bagian ini adalah **simpanan aturan Apple HIG** (https://developer.apple.com/design/human-interface-guidelines/) yang sudah dibaca agen, supaya agen berikutnya tidak perlu membuka situsnya lagi. Keputusan pemilik, 20 Des 2026.

**Alur kerja wajib (berulang setiap membuat sesuatu):**
1. Tentukan topik HIG dari yang akan dibuat (contoh: kartu → Layout + Materials; grafik → Charts; daftar gulir → Scroll views; nav bawah → Tab bars; tombol → Buttons; sheet → Sheets).
2. **Cari dulu di tabel ini.** Bila topiknya ada, pakai aturan di sini dan **jangan membuka situs HIG lagi**.
3. Bila topiknya **belum ada**, buka halaman HIG topik itu (`…/human-interface-guidelines/<topik>`), baca aturannya, lalu **tambahkan satu baris ke tabel ini**: topik, URL, tanggal dibaca, aturan inti (diringkas dengan kata sendiri, bukan disalin panjang), dan penerapannya di Kloply.
4. Baru terapkan ke desain atau kode.
5. Bila halaman HIG tidak bisa dibuka, tulis "belum bisa dibuka (tanggal)" di tabel. Jangan mengarang aturannya (`AGENTS.md` §1.9).
6. Bila HIG tidak punya halaman khusus untuk sebuah komponen (misal "kartu"), catat itu dan tulis halaman HIG umum yang dipakai sebagai gantinya.
7. Catatan yang lebih dari 12 bulan atau yang halaman HIG-nya berubah boleh dibuka ulang, lalu tanggalnya diperbarui.

| Topik | URL dan tanggal dibaca | Aturan inti dari HIG | Penerapan di Kloply |
|---|---|---|---|
| Layout | …/layout, 20 Des 2026 | Urutkan menurut pentingnya: yang terpenting di atas dan di kiri. Sejajarkan elemen agar mudah dipindai; indentasi berarti bawahan. Kelompokkan dengan ruang kosong, wadah, atau pemisah. Tampilkan bertahap. Bedakan kontrol dari konten dengan efek tepi gulir, bukan latar solid. Tata letak beradaptasi dengan lebar layar dan ukuran huruf; uji di tata letak terkecil dan terbesar | Satu angka utama di kiri atas kartu. Teks isi rata kiri dengan flex 1. Cek lebar 320–430 dp. Header menempel dengan efek tepi gulir (`00_aturan_tertinggi_uiux.md` §3) |
| Typography | …/typography, 20 Des 2026 | iOS: ukuran bawaan 17 pt, minimum 11 pt. Hindari bobot tipis (Ultralight, Thin, Light). Hierarki lewat bobot, ukuran, dan warna, dan tetap terjaga saat huruf diperbesar. Batasi jumlah jenis huruf | Inter saja. Minimum 12 sp. Bobot 400–700. Judul `text.primary` besar dan tebal; subjudul `text.secondary` lebih kecil |
| Materials | …/materials, 20 Des 2026 | Material memberi kedalaman dan hierarki. Kaca terkuat (Liquid Glass) untuk lapisan kontrol dan navigasi, dipakai secukupnya. Lapisan konten memakai material standar (blur, vibrancy). Varian bening hanya di atas latar kaya visual; latar terang perlu lapisan peredup 35%. Hormati pengaturan "kurangi transparansi" | Nav dan sheet memakai kaca terkuat. Kartu memakai kaca standar (tembus pandang, garis sorot, blur di tingkat Penuh). Tingkat Hemat lebih pekat (`01_visual_warna.md` §3) |
| Accessibility | …/accessibility, 20 Des 2026 | Kontras WCAG AA: teks sampai 17 pt 4,5:1; teks 18 pt ke atas atau tebal 3:1. Cek mode terang dan gelap. Jangan menyampaikan informasi dengan warna saja. Dukung pembesaran huruf sampai 200% | Audit kontras di terang/gelap × Penuh/Hemat. Status selalu warna, bentuk, dan kata. Uji huruf 130% (belum) |
| Charts | …/charts, 20 Des 2026 | Grafik yang baik menyorot sedikit informasi kunci. Pilih jenis tanda menurut pesannya: batang untuk membandingkan atau menjumlah per periode, garis untuk tren, titik untuk nilai individual atau pencilan. Sertakan konteks: sumbu, label, judul, dan label aksesibilitas | Tren bahan hilang mingguan memakai batang (total per minggu). Minggu ini disorot. Label tanggal di bawah. Grafik punya `aria-label` berisi semua nilai. Kuadran Rapor Menu memakai titik |
| Toggles | …/toggles, 23 Des 2026 | Untuk dua keadaan yang berlawanan. Beda nyala dan mati harus jelas dan tidak hanya lewat warna. Gaya sakelar dipakai di baris daftar | Sakelar jingga tanpa ikon, dengan kata "Aktif" (butir 50) |
| Segmented controls | …/segmented-controls, 23 Des 2026 | Pilihan yang berkaitan erat; paling banyak sekitar 5 di ponsel; lebar segmen sama; jangan campur teks dan gambar | Maksimal 3 segmen, teks saja (butir 50) |
| Scroll views | …/scroll-views, 20 Des 2026 | Tunjukkan bahwa konten bisa digulir, misalnya dengan menampilkan konten terpotong sebagian di tepi. Jangan menaruh gulir di dalam gulir dengan arah yang sama; gulir mendatar di dalam gulir tegak boleh. Efek tepi gulir memisahkan bilah atas dari konten yang tergulir di belakangnya | Chips mendatar dengan tepi memudar dan chip terakhir terlihat sebagian. Tidak ada gulir tegak di dalam gulir tegak. Header menempel dengan blur dan garis tipis |
| Buttons | …/buttons, 24 Des 2026 | Area sentuh minimal 44×44 pt. Wajib ada keadaan tekan. Tombol boleh menampilkan indikator aktivitas bila hasilnya tidak langsung, dengan label pengganti ("Checkout" menjadi "Checking out…") | Butir 61: spinner di kiri dan label proses; area sentuh 48 dp |
| Progress indicators | …/progress-indicators, 24 Des 2026 | Pakai yang terukur bila bisa. Indikator harus terus bergerak. Hindari kata samar seperti "loading". Letaknya konsisten. Bila macet, jelaskan masalah dan tindakannya | Impor memakai langkah nyata; tombol memakai spinner; pesan setelah 10 detik; tanpa kata "Memuat" di tombol |
| Toolbars | …/toolbars, 24 Des 2026 | Memuat judul dan tombol kembali atau tutup standar di tepi depan. Judul ringkas (saran di bawah 15 karakter). Kurangi latar bilah; pakai efek tepi gulir bila perlu membedakan dari isi | Butir 64: bilah sub halaman menempel, latar hanya saat isi lewat, tepi bawah memudar. Judul seperti "Hitungan siap dikirim" lebih panjang dari saran itu |
| Settings | …/settings, 24 Des 2026 | Pengaturan sesedikit mungkin, dengan bawaan yang sudah cocok untuk kebanyakan orang. Pilihan yang hanya berlaku di satu layar diletakkan di layar itu. Hormati pengaturan sistem dan hindari membuat salinannya di aplikasi. Jangan memakai pengaturan untuk meminta hal yang bisa diketahui sendiri | Tab Lainnya hanya berisi yang benar-benar berjalan, semuanya punya nilai bawaan, dan mode bawaannya mengikuti HP. **Berbeda:** "Kurangi animasi" adalah salinan pengaturan HP, tetapi diminta butir 69; di aplikasi pilihannya hanya menambah, dan tidak pernah menghidupkan gerakan yang dimatikan di HP |
| Managing accounts | …/managing-accounts, 24 Des 2026 | Minta akun hanya bila fungsi intinya memerlukan, dan jelaskan manfaatnya. Tunda permintaan masuk selama mungkin. Sebut cara masuknya dengan jelas. Bila akun bisa dibuat di aplikasi, akun juga harus bisa dihapus di aplikasi, mudah ditemukan, dan diberi tahu kapan selesai | Masuk tidak pernah menjadi syarat: ditawarkan sebagai teks kecil di perkenalan dan satu baris di Lainnya. Manfaat dan data yang dikirim tertulis di layar masuk. "Hapus akun" di bawah "Keluar" |
| Text fields | …/text-fields, 24 Des 2026 | Teks contoh membantu, tetapi hilang saat diketik; tambahkan label terpisah. Pakai papan ketik yang sesuai. Periksa isian pada saat yang tepat, misalnya email setelah pengguna selesai mengetiknya | Label "Email" selalu terlihat. Papan ketik email dan angka. Yang kurang baru disebut setelah tombol ditekan (butir 61) |
| Steppers | …/steppers, 24 Des 2026 | Tombol + dan − cocok untuk perubahan kecil beberapa ketukan. Nilai yang diubah harus jelas. Bila perubahannya bisa besar, dampingi dengan kolom isian | Tombol + dan − selalu mengapit angka yang bisa diketik. Tekan lama mengulang makin cepat (`02_motion_interaksi.md` §3), dan diberitahukan sekali setelah lima ketukan [D] |
| Search fields | …/search-fields, 24 Des 2026 | Teks contoh menjelaskan apa yang bisa dicari. Mulai mencari sejak huruf pertama. Hasil paling relevan lebih dulu | Kolom "Cari bahan" dan "Cari menu" muncul bila isinya lebih dari 20 (butir 34), menyaring langsung saat diketik, dan menulis "Tidak ada nama itu di daftar" bila kosong |
| Pickers | …/pickers, 24 Des 2026 | Pemilih cocok untuk daftar sedang sampai panjang; daftar pendek cukup menu pilihan. Tampil di dekat isiannya, tidak pindah layar | Periode laporan: pilihan siap pakai lebih dulu, kalender hanya lewat "Pilih tanggal sendiri", keduanya di lembar yang sama |
| Activity views | …/activity-views, 24 Des 2026 | Jangan membuat salinan tindakan yang sudah ada di lembar berbagi milik sistem. Judul tindakan sendiri singkat dan menyebut hasilnya | Kartu WA memakai lembar Bagikan bawaan Android, tanpa daftar aplikasi atau kontak buatan sendiri (juga saran Android, developer.android.com/develop/ui/compose/sharing/send, 24 Des 2026, dan IZN-9 di `kebijakan/google_play.md`) |
| Launching | …/launching, 25 Des 2026 | Layar peluncuran bukan tempat beriklan. Bila memang perlu layar pembuka, tampilkan di awal perkenalan, bukan setiap kali dibuka | Logo dari sistem setiap kali dibuka; pembuka dengan tulisan dan kalimat hanya untuk pengguna baru, sebelum perkenalan (butir 89) |
| Dark Mode | …/dark-mode, 24 Des 2026 | Sarannya: jangan membuat pilihan tampilan khusus aplikasi, karena pengguna harus mengatur dua tempat dan bisa mengira aplikasinya rusak. Kontras paling sedikit 4,5:1, usahakan 7:1 untuk huruf kecil. Gambar berlatar putih terang perlu dilembutkan. Periksa ikon dan ilustrasi di kedua mode | **Berbeda atas permintaan pemilik (24 Des 2026):** satu sakelar "Mode gelap", bawaan terang, pilihannya diingat. Ilustrasi berlatar tembus pandang dan sudah dilihat di kedua mode |
| Playing audio | …/playing-audio, 24 Des 2026 | Saat HP senyap, efek suara ikut diam. Suara tidak menjadi satu-satunya tanda | Rinciannya di `03_gerak_aksi_dan_suara.md`. Sakelar "Suara" di Lainnya; diam saat HP senyap atau bergetar |
| Right to left | …/right-to-left, 26 Des 2026 | Balik susunan, tombol kembali dan berikut, kemajuan, dan grafik yang menunjukkan urutan waktu. Jangan membalik logo, foto, angka, jam, dan benda nyata. Urutan digit di dalam angka tetap | Bahasa Arab: `tema/ArahBaca.kt` membalik grafik, bilah, dan panah; roda jam, nomor, dan logo tetap |
| Tab bars | …/tab-bars, 20 Des 2026 | Tab bar untuk navigasi, bukan aksi. Tetap terlihat saat pindah bagian; hanya boleh tertutup modal. Jumlah tab secukupnya; hindari tab "More" yang meluap. Jangan menyembunyikan atau menonaktifkan tombol tab. Sertakan label satu kata di setiap tab. Lebih baik ikon terisi. Badge untuk info penting | 5 tab, nav tetap tampil di layar utama. **Label ditiadakan atas keputusan pemilik** (berbeda dengan HIG; lihat tabel keputusan). Ikon aktif terisi. Badge titik pada Catat |

## Keputusan atas perbedaan antar-dokumen

**Kapan blur sungguhan dipakai.** Dokumen visual mematikan blur hanya untuk perangkat dengan RAM ≤3 GB. Dokumen gerak sudah memakai kaca palsu sejak RAM 3–5 GB.

**Keputusan: ikuti tabel tingkat perangkat di `02_motion_interaksi.md` §5.2.** Blur sungguhan hanya di tingkat **Penuh**, yaitu API ≥31, RAM ≥6 GB, bukan perangkat low-RAM, dan tidak dalam mode hemat baterai. Itu pun maksimal 2 lapis, yaitu pil nav dan sheet.

Alasannya: target pengguna kebanyakan memakai HP kelas menengah ke bawah, dan kaca palsu tampilannya hampir sama dengan biaya hampir nol. Bagian `01_visual_warna.md` §3.3 butir 3 harus dibaca sesuai keputusan ini.

**Keputusan pemilik, 20 Des 2026 (dari tinjauan prototipe).** Pemilik memberi tiga instruksi langsung. Menurut `AGENTS.md` §2, instruksi pemilik berada di atas dokumen.

| Topik | Sebelumnya | Keputusan | Dicatat di |
|---|---|---|---|
| Perkenalan dan ilustrasi | Empat kartu dengan vektor datar | Satu layar; satu gambar 3D matte, selain itu potongan UI asli (pemilik, 23 Des 2026). Menggantikan baris "Ilustrasi" dan "Tombol utama di layar perkenalan" di tabel ini | `01_visual_warna.md` §6.9, §6.10 |
| Paywall | Lembar pendek dengan harga di fitur yang disentuh | Layar "Coba Pro 14 hari" dengan linimasa bertanggal (arah C) dan halaman "Pilih paket" (arah D), dipilih pemilik 23 Des 2026 | `skills/harga-paywall/SKILL.md` |
| Latar layar | Batu hangat dengan 2 blob lembut (aprikot dan sage) | Krem hampir putih dengan cahaya jingga kecil di tepi, diukur dari gambar acuan pemilik | butir 35 |
| Garis kolom isian | Abu gelap `#8C847A` | Pasif abu muda lembut, aktif jingga; berbeda dengan WCAG 1.4.11, diputuskan pemilik | butir 32 |
| Tombol menempel | Sebagian layar Setup belum menempel | Setup 1–6, perkenalan, dan formulir langkah: selalu mengambang di bawah. Layar hasil (Hasil 7 hari): tombol di akhir isi | butir 11 |
| Kartu penting yang tinggi | Ditumpuk ke bawah | Carousel mendatar dengan intipan, maksimal 5 | butir 33 |
| Daftar panjang | Semua baris ditampilkan | Ringkasan maksimal 5 baris + Lihat semua; daftar penuh: kelompok, cari, muat bertahap | butir 34 |
| Header | Header menempel dengan blur | Header ikut tergulir tanpa latar; sub halaman: tombol kembali sebaris dengan judul, tanpa baris kosong | butir 19 |
| Pilihan "lainnya" | Daftar tertutup | Setiap daftar yang mungkin tidak lengkap punya pilihan isian sendiri | butir 27 |
| Tombol sekunder | Putih dengan garis abu gelap | Tetap putih; garis tepi abu muda yang lembut. Warna tidak diubah | butir 28 |
| Pil status | Warna, bentuk, dan kata (ikon di samping kata) | Warna dan kata saja; ikon dihapus karena dinilai AI slop | butir 29 |
| Kata status | Aman / Perhatikan / Cek | Aman / Selisih sedang / Selisih besar ([D], perlu disetujui pemilik) | butir 30 |
| Ikon | Digambar sendiri, metafora klasik (rumah, roda gigi) | Phosphor bobot light (garis tipis), metafora modern (kisi, penggeser); semua ikon prototipe sudah diganti | butir 25 |
| Putus baris | Angka dan satuan bisa terpisah; kata yatim di baris akhir | Angka+satuan disatukan spasi tak terputus; pembagian baris diseimbangkan; nama maks 2 baris | butir 26 |
| Sudut | Chip pil penuh, tombol 16, segmen 14/10 | Skala konsentris: kontrol besar 16, kontrol kecil/chip/segmen 12, wadah dalam kartu 16, kartu 24, sheet 28; jarak chip 8 | `00_aturan_tertinggi_uiux.md` §3 butir 21 |
| Tombol di dalam kartu | Rata kiri | Rata kanan, dekat ibu jari | butir 22 |
| Bobot huruf | Maksimal 600 | Maksimal 500; isi 400 | butir 46 |
| Navbar | 4 tab dengan nama | 5 tab, ikon saja (tab kelima: Lainnya). Berbeda dengan saran HIG Tab bars; diputuskan pemilik | butir 24 |
| Ikon | Digambar sendiri | Phosphor Icons (MIT); navbar sudah, layar lain bertahap | butir 25 |
| Font | Plus Jakarta Sans | Inter (sans serif modern) | `01_visual_warna.md` §4.1 |
| Header saat digulir | Ikut tergulir | Header penting menempel di atas dengan efek tepi gulir (kaca blur dan garis tipis) | `00_aturan_tertinggi_uiux.md` §3 butir 19 |
| Chips | Dibungkus atau terpotong di tepi | Satu baris, digulir mendatar, tepi memudar, tidak dipadatkan | `00_aturan_tertinggi_uiux.md` §3 butir 20 |
| Grafik Beranda | Cincin besar dengan angka besar di dalamnya | Tren 6 minggu dengan batang ramping; cincin kecil tanpa angka di dalam; teks menyebar rata | `00_aturan_tertinggi_uiux.md` §3 butir 15–18 |
| Kaca pada kartu | Kaca hanya 3 tingkat; daftar dan kartu solid | Kartu dan wadah memakai kaca (tembus pandang, garis sorot, bayangan lembut); Hemat lebih pekat; input, Hitung aktif, dan error tetap solid | `01_visual_warna.md` §3.2; `00_aturan_tertinggi_uiux.md` §3 |
| Grafik dasbor | Bilah datar | Cincin progres, bilah mini dengan ujung membulat, dan ubin angka; warna data `c1`/`c2` | `00_aturan_tertinggi_uiux.md` §3 butir 7 |
| Perataan teks | Belum diatur | Teks isi rata kiri dan mengisi ruang (flex 1); di kanan hanya nilai pendek | `00_aturan_tertinggi_uiux.md` §3 butir 1–2 |
| Alur bertahap | Seluruh layar berganti tiap langkah | Bilah progres, label, tombol kembali, dan tombol utama tetap di tempat; hanya isi yang berganti; progres bergeser halus 450 ms | `02_motion_interaksi.md` §3.17; `00_aturan_tertinggi_uiux.md` §3 butir 9–11 |
| Rujukan tertinggi | Belum ditetapkan | UI: Apple HIG. UX: Laws of UX, NN/g, principles.design | `00_aturan_tertinggi_uiux.md` §0 |
| Tombol utama di layar perkenalan | "Kembali" dan "Lanjut" bersebelahan. Di langkah 1 "Kembali" disembunyikan tetapi ruangnya tetap ada, jadi "Lanjut" tidak di tengah | Tombol utama lebar penuh dan selalu di tengah. "Kembali" pindah ke ikon kiri atas | `01_visual_warna.md` §6.9 |
| Sudut | Radius diatur per komponen, tetapi isi bilah progres dan beberapa batang masih bersudut lurus | Semua sudut halus, tanpa kecuali yang terlihat | `01_visual_warna.md` §5 |
| Ilustrasi | Belum diatur. Empty state memakai ikon garis (§7 butir 4); perkenalan memakai kartu tiruan | Ilustrasi vektor datar profesional, aturan gaya di §6.10. Empty state tetap ikon garis + kalimat + tombol | `01_visual_warna.md` §6.10 |
| Kerapatan jarak | Jarak antar blok 8–16 dp | Lega: 40 dp antar kelompok, 20 dp dalam kartu. Pemilik menilai versi rapat terasa sesak | butir 46 |
| Grafik tren | Batang per minggu | Satu garis halus dengan titik di minggu ini | butir 47 |
| Isi kartu bahan | Nama, status, rupiah, rincian, sebab, dan tombol dalam satu kartu | Empat unsur; sisanya di rincian | butir 48 |
| Cahaya latar di layar kerja | Krem polos (hasil audit) | Cahaya lembut di semua layar, supaya kaca terlihat | butir 49 |
| Navbar | Lingkaran aktif menonjol keluar pil | Pil indikator 56×32 di dalam nav, ikon tidak melompat | `01_visual_warna.md` §6.1 |
| Garis tepi kartu status | Garis 3 dp warna status di tepi kiri | Dihapus (AI slop). Status cukup pil ikon + kata | `01_visual_warna.md` §6.5, §7 butir 16–17 |
| Lebar ponsel | Prototipe hanya dicek di 390 dp | Wajib cek 320–430 dp, tidak ada yang meluber atau kata terpotong | `01_visual_warna.md` §6.8b |
| Nada bahasa | "Baku ringan", sapaan dihemat; judul tanpa kata ganti | Santai, ramah, menyapa langsung. Tombol dan label tetap pendek tanpa kata ganti. Bahasa gaul dan singkatan chat tetap tidak dipakai | `bahasa/00_panduan_gaya.md` §1, §2; `bahasa/SKILL.md` |

## Yang belum diverifikasi

- Angka tabular Inter pada file font yang benar-benar dibundel.
- Halaman Apple HIG (Layout, Typography, Materials, Accessibility) sudah bisa dibaca dan dipakai sebagai rujukan tertinggi UI (20 Des 2026). m3.material.io, Behance, dan Mobbin belum bisa dibaca agen; sebagai gantinya dipakai dokumen MDC di GitHub dan Android Developers.
- Ambang tingkat perangkat (RAM 6 GB, 5% frame lambat) adalah keputusan Kloply, bukan standar. Perlu diuji di HP murah sungguhan.
