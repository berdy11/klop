# Kloply: panduan gaya bahasa (ID + EN)

Status: **v0.2, 20 Des 2026** (v0.1: 19 Des 2026; v0.2 mengubah nada menjadi santai dan menyapa langsung, atas keputusan pemilik, §1 butir 7 dan §2). Berlaku untuk semua teks yang dilihat pengguna: layar aplikasi, notifikasi, kartu WA, email, bantuan, dan listing Play Store.

Label di dokumen ini:
- **[S]** = aturan bersumber (rujukan di §11).
- **[K]** = keputusan Kloply. Boleh diubah, tetapi harus diubah di sini dulu, lalu di semua layar.

---

## 1. Suara dan nada

**Persona [K]:** teman yang paham dapur. Tiga kata sifat untuk menguji setiap kalimat (cara ini dari [BS-ux]):

| Sifat | Artinya | Bukan |
|---|---|---|
| **Tenang** | Angka disampaikan apa adanya, tanpa drama | panik, alarm, huruf kapital semua, tanda seru beruntun |
| **Jujur** | Ketidakpastian disebut; batas kemampuan diakui | "pasti", "akurat 100%", janji hemat |
| **Tidak menuduh** | Bicara tentang bahan dan catatan, bukan orang | "pelaku", "siapa yang ambil", "kasir nakal" |

Aturan nada:
1. **Rupiah dulu, baru persen.** "Rp184.000 (8%)", bukan "8% (Rp184.000)". [K, dari 00_konsep §6]
2. **Bahan, bukan orang.** "Gula aren keluar 1,2 kg lebih banyak dari catatan", bukan "Ada yang mengambil gula aren". [K, 01_mekanisme §9]
3. **Kemungkinan, bukan vonis.** Pakai "mungkin", "coba cek", "kemungkinan sebabnya". Label keyakinan: *Pasti / Mungkin / Cek dulu*. [K]
4. **Satu permintaan maaf cukup**, hanya untuk kegagalan sistem. Jangan meminta maaf atas angka. [S: BS-ux]
5. **Tanpa "Selamat!"** di notifikasi rutin. Tanpa confetti verbal ("Hore!", "Mantap!"). [S: BS-web]
6. **Uang dan data = nada paling datar.** Di layar bayar, hapus, dan pulihkan cadangan: kalimat pendek, tanpa canda. [S: BS-web]
7. **Santai dan ramah, seolah langsung menyapa pengguna** (keputusan pemilik, 20 Des 2026; menggantikan "baku ringan" di v0.1). Tulis seperti teman yang bicara langsung ke pemilik kafe, bukan seperti surat kantor. [K, pemilik]
   - **Boleh:** kata sambung lisan yang jelas maknanya: *biar, cuma, bareng, gampang, saja, kok, ya, yuk*. Contoh: "Tulis saja seperti di nota belanja. Harga per gram biar Kloply yang hitung."
   - **Judul dan teks penjelas boleh menyapa langsung:** "Halo, Kedai Teduh", "Selamat datang di Kloply", "Kamu catat penjualan di mana?", "Yuk, hitung 15 bahan".
   - **Tetap tidak dipakai:** singkatan chat dan bahasa gaul yang mengaburkan arti ("nggak", "gimana", "gak", "bgt", "wkwk"), serta seruan ("Hore!", "Mantap!"). Santai tidak sama dengan asal. [K]
   - **Nada datar tetap berlaku** di layar uang, hapus, dan cadangan (butir 6). Di sana ramahnya cukup lewat sapaan "kamu", tanpa "yuk" atau "kok".
   - "Nombok", "klop", "laris" boleh karena bermakna jelas dan bernada positif/netral. ("klop" berlabel *cak* = cakapan di KBBI, artinya "pas, cocok"; dipakai karena memang nama merek.) [S: KBBI; K]

## 2. Sapaan: **kamu** (keputusan)

**Keputusan [K]: aplikasi dan listing berbahasa Indonesia memakai "kamu" (dan "-mu").**

**Pembaruan pemilik, 20 Des 2026:** sapaan tidak lagi dihemat di judul layar dan teks penjelas. Layar menyapa pengguna secara langsung ("Halo, Kedai Teduh", "Kamu catat penjualan di mana?"). Yang tetap tanpa kata ganti: **tombol, label tab, label kolom isian, dan pil status**, karena harus pendek (≤3 kata, §6). Butir "hemat sapaan" di bawah dibaca sesuai pembaruan ini.

Alasan:
1. **Persona.** 00_konsep menetapkan nada "teman yang paham dapur" dan sudah memakai "-mu" ("Tetap pakai kasirmu"). "Anda" membuat jarak yang tidak dicari produk ini.
2. **Pengguna.** Pemilik kafe 25–40 tahun, sering merangkap barista, mengelola usaha lewat HP dan WA. Aplikasi konsumen yang mereka pakai sehari-hari (Gojek, Tokopedia) berbahasa santai; contoh dalam [BS-ux] juga memakai "kamu" untuk produk sejenis.
3. **Pengguna kedua adalah karyawan** (link hitung). "Kamu" terasa wajar bagi barista dan kepala dapur; "Anda" terasa seperti surat dari kantor.
4. **Dua sumber mengizinkan keduanya.** [BS-web] menyatakan *kamu* dan *Anda* sama-sama sah, asal tidak dicampur. Microsoft (gaya Indonesia) memakai "Anda" untuk produk umum; itu pilihan merek mereka, bukan aturan bahasa. [S: BS-web, MS-id]

Risiko dan penangkalnya:
- Pemilik di atas 40 bisa merasa terlalu akrab → yang dijaga adalah **kejelasan dan kesopanan**, bukan jarak: tidak ada bahasa gaul, tidak ada canda di layar uang. Tombol dan label tetap tanpa kata ganti: "Simpan resep", "Mulai hitung". (Butir ini diubah sesuai pembaruan pemilik 20 Des 2026.)
- Konteks uang/data tidak berubah ke "Anda". Nada yang menjadi datar, bukan sapaannya. **Mencampur kamu/Anda dilarang.** [S: BS-web]
- Bila uji pengguna (≥8 pemilik) menunjukkan penolakan pada "kamu", ganti total ke "Anda" lewat pencarian kunci string. Lihat §10 "Belum pasti".

Bentuk:
- "kamu" ditulis kecil; "-mu" dirangkai: *resepmu, kasirmu*. "Anda" (bila kelak dipakai) selalu berhuruf kapital. [S: EYD V via BS-eyd]
- Hindari "kita" untuk tindakan pengguna ("Ayo kita hitung"): Kloply bukan ikut menghitung. "Kami" hanya untuk tim Kloply (bantuan, kebijakan privasi).
- Versi **Tim** (laporan dan link hitung karyawan) tetap "kamu", tanpa nama orang.

**Bahasa Inggris:** "you", kontraksi ringan boleh ("you're", "don't"). Hindari "my" pada label ("My recipes" → "Recipes"). [K]

## 3. Huruf kapital

- **Sentence case** untuk semua teks UI: tombol, judul layar, tab, label, judul dialog. "Mulai hitung", bukan "Mulai Hitung". Sentence case adalah gaya rumah, bukan aturan EYD; yang wajib adalah konsisten. [S: BS-eyd; K]
- Kapital tetap untuk nama diri dan nama fitur bermerek: **Kloply, Rapor Menu, Uji takar, Pro, Usaha, Gratis** (nama paket), nama hari dan bulan (*Senin, Desember*). [S: EYD V; K]
- Nama fitur Kloply hanya kata pertama yang kapital, kecuali "Rapor Menu" (nama tetap). [K]
- Tanpa HURUF KAPITAL SEMUA, termasuk di listing toko. [S: Play metadata, BS-web]
- EN: sentence case juga ("Start count", "Menu report card").

## 4. Tanda baca

| Aturan | Contoh | Dasar |
|---|---|---|
| Label, tombol, tab, chip: **tanpa titik** | Simpan resep | [K] |
| Kalimat utuh (deskripsi, isi error, isi empty state): **pakai titik** | Hitung stok belum ada minggu ini. | [K] |
| Judul dialog berupa pertanyaan: pakai tanda tanya | Hapus resep Kopi susu? | [S: BS-ux] |
| Tanda seru: hampir tidak pernah. Maksimal satu, hanya untuk hasil baik yang nyata | — | [K] |
| Proses berjalan: elipsis satu karakter "…" | Membaca file… | [S: BS-ux] |
| Tanda kutip: kutip ganda lurus di resource ("), kutip tipografis di listing ("…") | — | [K] |
| Pisah rentang: en dash tanpa spasi | 10–15 bahan, Sen–Min | [K] |
| Minus angka: tanda minus "−" (U+2212), bukan strip | −3 pak | [K, sesuai 01_visual] |
| Titik dua sebelum daftar, bukan sebelum angka tunggal di label | "Stok akhir 2,5 kg" | [K] |
| "dll." pakai titik; hindari di UI, sebut saja contohnya | — | [S: KBBI/EYD] |
| Ejaan yang sering salah | **silakan** (bukan silahkan), **praktik**, **analisis**, **antre**, **kedaluwarsa**, **nomor** | [S: BS-web, KBBI] |

## 5. Angka, uang, tanggal, waktu, satuan

Semua format diambil dari locale (lihat 03_lokalisasi_teknis §4); tabel ini adalah hasil yang **harus** keluar.

| Jenis | Indonesia (`id`) | Inggris (`en`) | Dasar |
|---|---|---|---|
| Rupiah | **Rp1.240.000** (tanpa spasi, tanpa ",-", tanpa ",00") | **IDR 1,240,000** atau Rp1,240,000 [lihat catatan] | [S: EYD V/PUEBI; BS-eyd] |
| Rupiah negatif | **−Rp25.000** | −IDR 25,000 | [K] |
| Rupiah ringkas (sumbu grafik, chip sempit saja) | **Rp125 rb**, **Rp1,2 jt** | IDR 125K, IDR 1.2M | [S: BS-ux mengizinkan singkatan konsisten; K memilih "rb/jt" berspasi] |
| Desimal | koma: **2,5 kg** | titik: 2.5 kg | [S: EYD V; MS-id] |
| Ribuan (jumlah) | titik: **1.250 porsi** | koma: 1,250 servings | [S: MS-id] |
| Tahun, nomor | tanpa pemisah: 2026 | 2026 | [S: BS-eyd] |
| Persen | **8%** (tanpa spasi) | 8% | [S: EYD V] |
| Persen desimal | **8,5%** | 8.5% | [S] |
| Tanggal | **19 Des 2026** (ringkas), **19 Desember 2026** (kalimat) | Dec 19, 2026 | [S: BS-ux; K] |
| Bulan ringkas | Jan Feb Mar Apr Mei Jun Jul Agu Sep Okt Nov Des | Jan … Dec | [K, ikuti data CLDR `id`] |
| Hari ringkas | Sen Sel Rab Kam Jum Sab Min | Mon … Sun | [K] |
| Rentang periode | **12–19 Des 2026**; lintas bulan **28 Nov–5 Des** | Nov 28–Dec 5 | [K] |
| Jam | **21.30** (24 jam, titik) | 9:30 PM | [S: EYD V tanda titik waktu; K memilih titik] |
| Zona waktu | sebut hanya bila lintas lokasi/kedaluwarsa: **berlaku sampai 09.30 WIB** | until 9:30 AM (WIB) | [S: BS-ux] |
| Waktu relatif | "baru saja", "5 menit lalu", "kemarin 21.30" | "just now", "5 min ago" | [K] |

Catatan EN: listing dan app berbahasa Inggris tetap menampilkan **rupiah** selama data usaha dalam rupiah. Simbol mata uang mengikuti mata uang data, bukan bahasa. Locale `en` + mata uang IDR → "IDR 1,240,000" (format bawaan ICU bisa "IDR 1,240,000.00": desimal wajib dimatikan untuk IDR). [K]

**Satuan [S: EYD V spasi antara angka dan satuan; K pilihan simbol]**

| Satuan | Tulis | Hindari |
|---|---|---|
| gram, kilogram | 250 gram, 2,5 kg | g, gr, Kg, 250gr (satuan satu huruf ditulis lengkap; pemilik, 24 Des 2026) |
| mililiter, liter | 200 ml, 1 liter | L, ltr, lt, 1l |
| buah/butir/potong | 12 butir, 9 potong | pcs (kecuali dari data kasir) |
| kemasan | 3 pak, 2 karton, 1 ikat, 1 sak | — |
| pecahan kemasan | 3 pak + ½ | 3,5 pak (untuk kemasan terbuka) |
| satuan dapur | 1 sdm (= 12 gram), 1 centong (= 150 gram) | angka gram tebakan |
| porsi/gelas | 300 gelas, 120 porsi | cup (kecuali nama menu) |

## 6. Panjang teks

- Teks Indonesia umumnya lebih panjang dari Inggris. Kloply **tidak punya angka resmi** untuk Indonesia; patokan kerja [K]: sediakan ruang **+30%** dari teks Inggris untuk label pendek, dan uji dengan pseudolocale (03 §6).
- Tombol: 1–3 kata. [S: BS-web] Judul layar ≤24 karakter. Label tab bawah ≤8 karakter (Beranda, Hitung, Catat, Menu). [K]
- Notifikasi: judul ≤40 karakter, isi ≤90 karakter, karena dipotong di layar kunci. [K]
- Teks harus tetap bermakna bila terpotong: taruh informasi utama di depan. [S: BS-web]
- Jangan memendekkan dengan singkatan tidak lazim ("Hit. stk"). Lebih baik ganti kata. [K]

## 7. Istilah asing

Urutan keputusan [S: BS-padanan, disesuaikan K]:
1. **Glosarium Kloply (01_glosarium_ui.md) menang.** Satu konsep = satu kata, di semua layar.
2. **Padanan Indonesia yang lazim dipakai**: unduh, unggah, kata sandi, pengaturan, cadangan, impor, ekspor.
3. **Istilah asing yang sudah umum di dunia kafe/HP tetap**, tegak (tanpa miring) di UI: *outlet, barista, kasir, WA, QRIS, link, void, varian, promo, tester, Pro*. Alasan: padanan resminya justru membingungkan pemilik kafe ("tautan", "luring").
4. **Padanan kaku dilarang** walau benar menurut kamus: *luring* (pakai "tanpa internet"), *tautan* (pakai "link"), *surel* (pakai "email"), *gawai* (pakai "HP"), *peladen* (pakai "server", dan sebaiknya tidak disebut sama sekali).
5. **Jangan menerjemahkan istilah kata per kata.** Tanyakan: apakah pemilik kafe mengucapkannya? "Hitung buta" dan "di perbatasan" terdengar terjemahan. Istilah usaha yang memang dipakai boleh muncul: stok opname, HPP, omzet, balik modal. Pakai BEP/titik impas hanya untuk arti sebenarnya, yaitu [jumlah yang harus terjual agar biaya tertutup](https://ukmindonesia.id/baca-deskripsi-posts/cara-menghitung-break-even-point-bep-untuk-bisnis-kamu) (dibuka 23 Des 2026), bukan untuk batas kelompok menu. [K, pemilik 23 Des 2026]
6. **Istilah akuntansi disembunyikan**: COGS, variance, shrinkage, yield, menu engineering tidak muncul di UI. HPP boleh muncul **kecil di sebelah** "Modal per porsi". [K, 00_konsep §6]
7. Di dokumen teknis dan kode, istilah aslinya tetap (salt, hash, variance). [K, aturan proyek]
8. Jangan membuat istilah baru. Bila ragu, cek KBBI/PASTI, lalu putuskan di glosarium. [S: BS-padanan]

Urutan kata Indonesia: yang diterangkan di depan. "Laporan mingguan", bukan "mingguan laporan"; "media sosial", bukan "sosial media". [S: BS-eyd]
Kata kerja tunggal, bukan "melakukan + benda": "menghitung", bukan "melakukan penghitungan". [S: BS-eyd]

## 8. Aturan per jenis kalimat

Template lengkap ada di 02_pola_kalimat.md.

**Error** [S: BS-web, BS-ux, MS-id]
- Pola: **apa yang terjadi (bahasa awam) + cara membereskan + tombol aksi**.
- Tidak menyalahkan pengguna ("Kamu salah memasukkan…" dilarang). Tidak menampilkan kode mentah; kode boleh di baris kecil "Kode: IMP-07" untuk dikirim ke WA dukungan.
- Jangan menyebut gagal sebelum sistem memastikan gagal. "Belum terkirim" ≠ "Gagal".
- "Terjadi kesalahan" sendirian dilarang. Bila sebab tak diketahui: "Kloply belum bisa membaca file ini. Coba ekspor ulang dari kasir, lalu bagikan lagi ke Kloply."

**Empty state** [S: BS-web]
- Bedakan tiga kasus: belum ada data / pencarian kosong / data gagal dimuat.
- Selalu satu aksi nyata yang tersedia. Jangan meminta membuat data yang mungkin sudah ada.

**Konfirmasi** [S: BS-web, BS-ux]
- Judul = pertanyaan yang menyebut objeknya. Tombol = jawaban berupa kata kerja hasil ("Hapus resep", bukan "Ya/OK").
- Sebut akibat yang **diketahui** saja. Jangan menebak data lain ikut terhapus.
- Tindakan yang bisa diurungkan **tidak perlu dialog**: lakukan, lalu tampilkan snackbar "Urungkan".

**Notifikasi** [S: BS-web, BS-ux; K]
- Berita dulu, detail kemudian. Tanpa salam pembuka.
- Maksimal 3 per minggu, tanpa promo. [K, 01_mekanisme §12]
- **Layar kunci tidak menampilkan Rp atau omzet**: HP pemilik sering terlihat karyawan. Pakai versi publik notifikasi (03 §8). [K]
- Tidak ada notifikasi yang menyebut nama orang.

**Snackbar/toast**: hasil + detail kunci, hilang sendiri, maksimal satu aksi. Tidak untuk error yang butuh tindakan. [S: BS-ux, MDC Snackbar]

## 9. Kata terlarang dan penggantinya

**Daftar ini mutlak di UI, notifikasi, kartu WA, dan listing.** Boleh muncul hanya di dokumen internal.

| Jangan | Alasan | Pakai |
|---|---|---|
| pencurian, curi, mencuri, maling, nyolong, ngembat | Menuduh; bertentangan dengan prinsip "bukan alat tuduh" | bahan keluar tanpa tercatat, belum jelas sebabnya |
| pelaku, tersangka, oknum, kasir nakal, karyawan curang | Menunjuk orang | (jangan menunjuk orang) |
| kecurangan, fraud, manipulasi, sabotase | Menuduh niat | selisih belum jelas |
| bukti (sebagai klaim atas orang) | Selisih bukan bukti | petunjuk, catatan, jejak |
| hukuman, sanksi, potong gaji, ganti rugi (sebagai saran) | Kloply tidak menyarankan hukuman | — (hanya boleh di kalimat tetap "bukan bukti untuk memotong gaji") |
| kerugian besar!, bahaya, darurat, kritis | Membuat panik | bahan hilang, perlu dicek |
| boros (tentang orang) | Menilai orang | pemakaian lebih dari resep |
| pasti, 100% akurat, dijamin | Tidak jujur | — atau label keyakinan |
| hemat Rp…, untung naik X% (janji) | Belum terbukti; dilarang di listing | "lihat berapa yang hilang" |
| terbaik, #1, nomor satu, paling | Klaim tanpa bukti; dilarang Play | — |
| revolusioner, solusi terbaik untuk bisnis Anda, di era digital ini, memberdayakan, krusial | Frasa kosong / slop | detail konkret |
| Submit, OK (pada aksi berakibat), Klik di sini, Ya/Tidak | Tidak menyebut hasil | kata kerja hasil |
| silahkan, merubah, analisa, praktek, resiko, antri | Salah eja | silakan, mengubah, analisis, praktik, risiko, antre |

Kalimat tetap (tidak boleh diubah tanpa mengubah dokumen ini) [K, 01_mekanisme §9]:
- ID: "Selisih adalah petunjuk untuk diperiksa, bukan bukti untuk memotong gaji."
- EN: "A gap is a lead to check, not proof to dock anyone's pay."

## 10. Belum pasti

1. **"kamu" vs "Anda"** perlu diuji pada ≥8 pemilik kafe, termasuk yang berusia 35–40+. Keputusan sekarang: "kamu".
2. **Format jam 21.30 vs 21:30.** EYD V menerima keduanya; Kloply memilih titik. Bila keluaran `DateFormat` locale `id` di HP target memberi titik dua, pakai keluaran locale itu (jangan menimpa manual) dan perbarui dokumen ini.
3. **Rp ringkas "rb/jt"**: perlu dicek terbaca di layar kecil.
4. **Ekspansi teks +30%** adalah patokan kerja, bukan data.
5. Istilah EN untuk "Selisih" ("gap" vs "variance") belum diuji pada pengguna berbahasa Inggris.

## 11. Sumber (diakses 19 Des 2026)

| Kode | Sumber | Yang dipakai |
|---|---|---|
| BS | https://github.com/alvinindra/bahasa-skills (lisensi **MIT**, © 2026 Alvin Indra; https://raw.githubusercontent.com/alvinindra/bahasa-skills/main/LICENSE) | Struktur skill (router + referensi), prinsip umum. Isi **diringkas**, tidak disalin |
| BS-web | …/skills/bahasa-website/SKILL.md (raw) | Tombol = kata kerja hasil, pola error, 3 jenis empty state, konfirmasi hapus, notifikasi, kamu/Anda tidak dicampur, tabel istilah antarmuka (Masuk, Daftar, Keluar, Kata sandi, …) |
| BS-ux | …/skills/bahasa-website/references/ux-writing.md (raw) | Persona 3 kata sifat, satu maaf, format Rp/tanggal/jam, elipsis, toast vs dialog, izin tepat sebelum dibutuhkan |
| BS-padanan | …/skills/bahasa-inti/references/padanan-istilah.md (raw) | Tingkat LAZIM/TUMBUH/KHUSUS, daftar padanan, "jangan mengarang padanan" |
| BS-eyd | …/skills/bahasa-inti/references/ejaan-eyd.md (raw) | Rp tanpa spasi, desimal koma, ribuan titik, spasi sebelum satuan, kapital "Anda", sentence case = gaya rumah |
| BS-slop | …/skills/bahasa-inti/references/frasa-terlarang.md (raw) | Daftar frasa klise dan kosakata slop |
| MS-id | Microsoft Indonesian Localization Style Guide, https://aka.ms/indonesian-styleguide (PDF dari download.microsoft.com) | Suara "jelas, ramah, ringkas", sapaan "Anda" di produk Microsoft, desimal koma/ribuan titik, frasa standar error ("Tidak dapat…", "Gagal…") |
| KBBI | https://kbbi.kemendikdasmen.go.id/entri/klop | "klop" *a cak*: pas, cocok |
| EYD | Pencarian web: PUEBI 2015 di id.wikisource.org dan materi EYD V 2022 (Unpad) | Tanda titik pada waktu, Rp tanpa spasi. **Situs resmi ejaan.kemdikbud.go.id tidak bisa diakses** (DNS gagal) |
| Play-meta | https://support.google.com/googleplay/android-developer/answer/9898842 | Judul ≤30, larangan "#1", "best", harga/promo, emoji, kapital semua, testimoni anonim |
| Play-best | https://support.google.com/googleplay/android-developer/answer/13393723 | Deskripsi singkat ≤80, panjang ≤4.000, teks screenshot minim dan per bahasa, jangan membandingkan dengan aplikasi lain |
| AND-str | https://developer.android.com/guide/topics/resources/string-resource | Plural, format argumen, escape |
| AND-l10n | https://developer.android.com/guide/topics/resources/localization | Default resource lengkap, xliff:g, konteks untuk penerjemah |
| AND-pseudo | https://developer.android.com/guide/topics/resources/pseudolocales | en-XA / ar-XB |
| FL-i18n | https://docs.flutter.dev/ui/accessibility-and-internationalization/internationalization | ARB, ICU plural/select, format angka/tanggal |
| MDC | https://github.com/material-components/material-components-android/blob/master/docs/components/Snackbar.md | Snackbar: satu aksi (urungkan/coba lagi), teks terbaca layanan aksesibilitas |

**Tidak berhasil dibaca:** m2.material.io/design/communication/writing (halaman kosong bagi agen); glosarium Mozilla/GNOME/KDE/WordPress `id` (hanya ditemukan halaman tim Mozilla https://wiki.mozilla.org/L10n:Teams:id lewat pencarian, glosariumnya tidak dibuka). Istilah di 01_glosarium yang bersumber "[umum]" berarti dipakai luas di Android/aplikasi Indonesia, tetapi tidak diverifikasi ke glosarium resmi tersebut.
