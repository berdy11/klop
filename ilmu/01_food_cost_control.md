# Ilmu dasar: food cost control (untuk memvalidasi mekanisme Kloply)

Status: catatan riset 19 Des 2026. Semua angka dan rumus di bawah diambil dari sumber yang disebut. Jika tidak ada sumbernya, ditulis terang-terangan. PDF ada di `referensi/` (lihat `referensi/INDEX.md`). Menu engineering dibahas tersendiri di `02_menu_engineering.md`.

## 0. Sumber yang dipakai

| Kode | Sumber | Lisensi |
|---|---|---|
| **[BK]** | BC Cook Articulation Committee (2015). *Basic Kitchen and Food Service Management*. BCcampus. https://opentextbc.ca/basickitchenandfoodservicemanagement/ | CC BY 4.0 |
| **[EG]** | Egan, B. (±2020, tahun tidak tercantum di PDF). *Introduction to Food Production and Service*. Penn State University, Pressbooks. https://psu.pb.unizin.org/hmd329/ . Sebagian bab adalah remix dari [BK] | CC BY 4.0 |
| **[ST]** | Stuchel, D. D. (2024). *Food & Beverage Financial Management*. Johnson & Wales University, Pressbooks. https://jwu.pressbooks.pub/foodservicefinancialsystems/ | CC BY-NC-SA 4.0 |
| **[FBG]** | USDA Food and Nutrition Service. *Food Buying Guide for Child Nutrition Programs* (Introduction; Section 1 Meats/Meat Alternates Yield Table; Section 2 Vegetables Yield Table). https://foodbuyingguide.fns.usda.gov/ | Dokumen pemerintah AS (domain publik) |
| [AH102] | Matthews, R. H. & Garrison, Y. J. (1975). *Food Yields Summarized by Different Stages of Preparation*. USDA Agriculture Handbook No. 102 | Domain publik. PDF berupa hasil pindai tanpa lapisan teks, jadi **tidak bisa dicari dan tidak dipakai untuk angka di catatan ini** |

Nomor halaman = nomor halaman cetak di buku. Pada [FBG], nomor halaman memakai format bagian (mis. 1-26).

---

## 1. Lima standar pengendalian biaya bahan

[BK] hlm. 53 menyebut biaya bahan dikendalikan lewat lima standar: *standard purchase specifications, standard recipes, standard yields, standard portion sizes, standard portion costs*.

- **Standardized recipe**: resep yang menghasilkan produk yang "close to identical in taste and yield every time it is made" ([BK] hlm. 54). Isinya: semua bahan, takaran persis, urutan kerja, serta ukuran dan jumlah porsi.
- **Standard portion**: "Only by controlling portions is it possible to control food costs" ([BK] hlm. 54). Alat: timbangan, sendok takar, scoop ukuran baku, foto plating ([BK] hlm. 55).
- **Standard portion cost** = biaya bahan resep ÷ jumlah porsi ([BK] hlm. 56–59).

Implikasi untuk Kloply: angka "seharusnya terpakai" hanya sah jika takaran resep memang dipatuhi. Karena itu fitur **Uji takar** bukan pelengkap. Fitur ini memeriksa asumsi dasar semua perhitungan.

## 2. Yield: as-purchased (AP) dan edible portion (EP)

**Definisi dan rumus resmi** ([BK] bab 12 "Yield Testing", hlm. 61–68; isi sama di [EG] bab 7):

- AP weight − waste = EP weight
- **Yield % = EP weight ÷ AP weight × 100** ([BK] hlm. 62)
- Biaya per satuan EP = harga AP per satuan ÷ yield % ([BK] hlm. 63; [EG] hlm. 122)
- **Quantity needed = (jumlah porsi × ukuran porsi) ÷ yield %** ([BK] hlm. 68; [EG] hlm. 135)
- Sisa potongan sudah dibayar: "Any waste or loss has been paid for and is still money that has been spent" ([BK] hlm. 62)

**Cara menetapkan yield standar:**

- Lakukan uji pada beberapa unit bahan yang sama lalu ambil rata-ratanya untuk mendapat "the best idea of your standard yield" ([BK] hlm. 67).
- Membandingkan yield antarpemotong menunjukkan siapa yang paling efisien ([BK] hlm. 67).
- Ada dua uji terpisah: *meat cutting yield test* (pemotongan mentah) dan *cooking loss test* (susut saat dimasak) ([BK] bab 12–13).
- USDA [FBG] Introduction hlm. I-4–I-5:
  - Yield dalam panduan adalah rata-rata hasil riset USDA, "meant to be a planning and production tool".
  - Jika hasil dapur sendiri berbeda secara konsisten, boleh dilakukan *in-house yield* dengan **minimal 6 sampel**.
  - Disarankan dua orang menakar dan menghitung secara terpisah.

**Angka yield yang ADA di sumber** (relevan untuk bahan umum):

| Bahan (bentuk beli → bentuk pakai) | Yield | Sumber |
|---|---|---|
| Ayam utuh tanpa leher & jeroan → daging matang tanpa tulang, **dengan kulit** | 0,44 (44%) | [FBG] Section 1, entri "Chicken, Whole", hlm. 1-26/1-27 |
| Ayam utuh tanpa leher & jeroan → daging matang tanpa tulang, tanpa kulit | 0,36 (36%) | idem |
| Paha ayam fillet → mentah siap masak (trimmed) | 0,88 | [FBG] Section 1, entri "Chicken Parts, Thighs (boneless, without skin)" |
| Bawang bombai (onion, mature, fresh) → mentah siap masak | 0,88 | [FBG] Section 2, entri "Onions, Mature" (±hlm. 2-27) |
| Wortel tanpa daun → dikupas & dirapikan | 0,83 | [FBG] Section 2, entri "Carrots" (±hlm. 2-15) |
| Kentang → dikupas siap masak | 0,81 | [FBG] Section 2, entri "Potatoes" |
| Kubis hijau utuh → siap masak/saji mentah | 0,87 | [FBG] Section 2, entri "Cabbage, Green" |
| Timun → dikupas, diiris | 0,84 | [FBG] Section 2, entri "Cucumbers" |
| Kentang → roasted (dikupas) 75%; french fries 56%; buncis 80%; wortel 80% | contoh form | [BK] hlm. 56, Figure 8 "Portion control record" (contoh, bukan tabel standar) |

Catatan: angka USDA berlaku untuk varietas, ukuran, dan cara potong di AS. Itu sebabnya USDA sendiri menyediakan prosedur *in-house yield*.

## 3. Inventory control

**Dua sistem pencatatan** ([BK] hlm. 37–39; [EG] hlm. 183–188; [ST] hlm. 61–62):

- **Perpetual inventory**: saldo berjalan (masuk, keluar, saldo).
  - Usaha kecil biasanya hanya menerapkannya untuk bahan mahal karena biaya pencatatannya besar ([BK] hlm. 38; [EG] hlm. 186).
  - Sistem POS bisa memotong stok per penjualan memakai resep. Hasilnya perpetual inventory "of most inventory items" ([EG] hlm. 188–189).
- **Physical inventory**: semua barang di gudang dihitung berkala.
  - "To be an effective control, physical inventory should be taken at least monthly" ([BK] hlm. 38; [EG] hlm. 187).
  - Hitung fisik dipakai untuk menguji akurasi perpetual. Contoh: tercatat 20 tenderloin, terhitung 15, berarti ada masalah kontrol yang harus dicari sebabnya ([BK] hlm. 39; [EG] hlm. 188).
  - [ST] hlm. 62: perpetual pun tetap dihitung fisik minimal setahun sekali.
- **Form hitung**:
  - Bisa disusun alfabetis atau menurut urutan rak di gudang ([BK] hlm. 38; [EG] hlm. 187).
  - Contoh form memuat hitungan pecahan, misalnya "4 1/3" dan "3 5/6" kaleng ([EG] Tabel 10.6, hlm. 187).
- **Penghitung dua orang**: satu menyebut nama barang, ukuran kemasan, dan jumlah. Yang kedua mengulang lalu mencatat ([ST] hlm. 61).
- **Hari hitung yang sama**: jika dilakukan pada tanggal yang sama setiap bulan, angkanya bisa dipakai untuk biaya bulanan yang akurat ([BK] hlm. 39; [EG] hlm. 188).

**ABC analysis** ([EG] hlm. 186–187, satu-satunya sumber di set ini yang menyebut ABC):

> "A" items are the most expensive, perhaps top 20%, "B" items in the middle 50%, and the least expensive, perhaps 30%, "C" items.

- Item A diprioritaskan dan bisa dihitung **mingguan atau bahkan harian**.
- Item B dan C cukup bulanan dan mungkin tidak dilacak secara perpetual.
- Catatan: pembagian 20/50/30 di [EG] memakai kata "perhaps", jadi ini contoh, bukan aturan baku.

**Bahan setengah jadi** ([EG] hlm. 190–191; [BK] hlm. 41): saus dan kaldu buatan sendiri harus dihitung biayanya dan dimasukkan ke lembar inventory bersama bahan beli, agar nilai semua persediaan yang belum terjual tercermin.

**Inventory turnover** = cost of food ÷ rata-rata nilai persediaan ([BK] hlm. 41; [EG] hlm. 193). Untuk Kloply ini belum diperlukan.

## 4. Penilaian persediaan (valuation)

Pilihan metode ([BK] hlm. 39–41; [EG] hlm. 189–190; [ST] hlm. 65–69):

| Metode | Catatan sumber |
|---|---|
| Actual purchase price (harga ditulis per kemasan) | Repot, hanya praktis untuk bahan mahal ([ST] hlm. 65–66) |
| **Latest / last purchase price** | "Most commonly, the last price paid for the product is used" ([BK] hlm. 39; [EG] hlm. 189). "Frequently used … due to its convenience" ([ST] hlm. 69) |
| FIFO | Mengasumsikan rotasi stok benar, butuh catatan per kedatangan ([BK] hlm. 40; [EG] hlm. 190) |
| LIFO | "Not often used in the Food & Beverage industry" karena mutu dan sifat mudah rusak ([ST] hlm. 67) |
| **Weighted average** | Pencatatan sederhana, tetapi tidak menunjukkan stok lama atau baru yang dipakai dulu ([ST] hlm. 68) |

Aturan kunci: "Once a method is adopted, the same method must be used consistently or the statistical data generated will be invalid" ([EG] hlm. 190; [BK] hlm. 41). [ST] hlm. 65 menyarankan berkonsultasi dengan akuntan untuk keperluan pajak dan laporan resmi.

## 5. Cost of food: consumed vs sold

**Rumus dasar** ([BK] hlm. 73; [EG] hlm. 256; [ST] hlm. 63):

> cost of food = opening inventory + purchases − closing inventory

[EG] hlm. 256 menyebut hasil rumus ini **Cost of Goods Consumed**. **Cost of Goods Sold** didapat setelah dikurangi pemakaian yang tidak menghasilkan penjualan ([EG] hlm. 256–257):

> Beginning Inventory + Purchases + Transfers In − Transfers Out − Ending Inventory − Employee meals = Cost of Goods Sold

Rumus net food cost [BK] hlm. 74:

> net food cost = basic food cost − (employee meal cost + promotional expenses + transferred out food costs) + transferred in food costs

Rincian penyesuaian:

- **Makan karyawan**: dikurangkan dan "might better be considered a labour cost" ([BK] hlm. 73).
- **Promosi** (2 for 1, kupon, comp): dikurangkan **sebesar biaya bahannya, bukan harga menu** ([BK] hlm. 73–74). Dicatat sebagai beban jenis lain.
- **Transfer**: transfer antar-outlet, serta food ke beverage atau sebaliknya ([EG] hlm. 255).
- **Penyesuaian lain**: retur ke pemasok dan potongan harga ([EG] hlm. 255).

Ketiga sumber **tidak** menjadikan **spoilage/waste** sebagai pengurang biaya. Spoilage dan theft tetap menjadi bagian dari biaya ([EG] hlm. 253; [ST] hlm. 70).

**Inventory padding** ([EG] hlm. 257–258): stok akhir yang dibesarkan akan menurunkan food cost. Godaan ini muncul pada orang yang bonusnya bergantung pada angka itu. Caranya antara lain entri fiktif, mengubah jumlah atau harga, menghitung barang basi, dan memindah barang antar-outlet.

**Food cost %** = cost of food sold ÷ food sales ([BK] hlm. 74; [EG] hlm. 258).

**Kontrol harian** ([BK] hlm. 77–79): daily food cost = directs + stores (barang langsung pakai + barang keluar gudang). Satu hari yang buruk belum tentu masalah karena barang yang dibeli hari itu bisa dipakai 2–3 hari. Yang diperhatikan adalah perubahan pola.

## 6. Actual vs standard (theoretical) food cost dan variance

- **Standard / attainable cost** = Σ (jumlah item terjual × biaya per porsi dari standardized recipe) ([EG] hlm. 262–263). Contoh: total standard cost $340,50.
- Standard cost mengasumsikan resep diikuti persis. Kenyataannya bahan bervariasi dan ada kesalahan: "inaccurate yields, peeling waste, cutting technique, burned or dropped ingredients" ([EG] hlm. 263).
- **Operational efficiency ratio** = Actual F&B cost ÷ Standard F&B cost × 100. Contoh: $391,60 ÷ $340,50 = 115%, yang memicu investigasi menyeluruh ([EG] hlm. 264).
- **Rasio di bawah 100%** bisa karena harga turun, tetapi juga bisa karena "inferior products or smaller portion sizes", yang berisiko bagi tamu ([EG] hlm. 264).
- **Sumber variance**: harga beli, yield aktual vs harapan, jumlah yang dipakai, dan perubahan *menu mix* ([EG] hlm. 264).
- **Toleransi**: "As a rule of thumb, a 10% variance may be acceptable. However, no established guideline exi[s]ts for defining the 'right' degree of variance" ([EG] hlm. 264).
  - Batas yang wajar bergantung pada jenis usaha dan nilai bahannya (contoh tenderloin vs timun).
  - Usaha yang memakai bahan siap pakai (pre-cut, pre-portioned) seharusnya punya variance kecil. Usaha yang memakai bahan segar harus mengelola yield AP/EP, sehingga biayanya lebih bervariasi.
- **Tabel penyebab** ([EG] hlm. 265):
  - *Potentially unmanageable*: kenaikan harga bahan, pergeseran selera tamu ke menu berbiaya tinggi, kerugian penyimpanan (kulkas rusak), dan peralihan ke bahan siap pakai.
  - *Potentially manageable*: revenue theft, prosedur pembelian, penyimpanan, pengeluaran, dan produksi yang tidak dipatuhi, prosedur perhitungan biaya yang salah, teknik menjual, dan **portion control**.
- **Diagram [EG] Fig. 12.2** (hlm. 266):
  - Selisih antara standard cost dan catatan pembelian/permintaan barang mengarah ke inefisiensi, harga, atau menu mix.
  - Selisih antara catatan itu dan actual cost (hasil hitung stok) mengarah ke masalah inventory (waste) atau theft.
- **Frekuensi pemantauan**: "monitor food & beverage costs at regular intervals (daily or weekly)" lalu bandingkan dengan standard cost ([EG] hlm. 260).

## 7. Waste, makan karyawan, dan kecurangan

- **Daftar periksa saat food cost tinggi** ([EG] hlm. 35): harga jual, cara beli, *excessive waste*, pemanfaatan sisa, *over-portioning*, *theft*.
- **Pilferage dan waste**: dengan memantau inventory, kemungkinan pilferage dan waste bisa terlihat ([BK] hlm. 34). Harga yang ditempel di barang "may help to remind staff that waste is costly" ([BK] hlm. 37; [EG] hlm. 183).
- **Makan karyawan**: [ST] bab 7 menjelaskan beberapa cara mencatatnya.
  - Menghitung jumlah karyawan yang makan dikali biaya.
  - Mencatat di POS memakai *employee meal menu* dengan nilai biaya bahan.
  - Detailnya ada di [ST] hlm. 99–107.
- **Bar** ([EG] hlm. 47):
  - Bartender bisa sengaja *under pour* untuk menimbun stok, lalu menjual minuman tanpa di-ring dan mengantongi uangnya.
  - Bisa juga *over pour* demi tip.
  - **Penting untuk Kloply:** pola under-pour + penjualan tak tercatat bisa membuat selisih stok mendekati nol. Pemakaian berlebih (penjualan tak tercatat) tertutup oleh pemakaian kurang (takaran pelit). Hitung stok saja tidak bisa mendeteksinya. Yang bisa mendeteksi adalah pemeriksaan takaran langsung.

## 8. Patokan persentase biaya (hanya sebagai konteks)

[ST] hlm. 189–191 mencantumkan rata-rata food cost:

- Fine dining 28–32%
- Casual 28–35%
- Quick casual 28–33%
- Beverage cost 15–25%

Penulisnya sendiri memberi disclaimer bahwa ini rata-rata umum. Daftar rujukannya berupa blog vendor dan bahkan keluaran "Gemini". **Jangan dipakai sebagai standar di aplikasi.**

---

## 9. Yang TIDAK ditemukan di sumber

1. **Susut wajar (shrinkage/variance yang dapat diterima) per kategori bahan.** Tidak ada satu pun sumber yang memberi angka per kategori (cairan, kopi, daging, roti, sayur). Satu-satunya angka adalah "10% rule of thumb" untuk keseluruhan, dan itu pun diikuti pernyataan bahwa tidak ada pedoman baku ([EG] hlm. 264). Blog vendor (Toast, Restaurant365) memakai contoh 1–3%, tetapi itu ilustrasi, bukan standar.
2. **Yield bahan khas Indonesia**: bawang merah, bawang putih lokal, cabai, ayam kampung/broiler potong 8–10, gula aren, santan, daun-daunan. Tidak ada di [FBG]. [AH102] mungkin memuat sebagian, tetapi PDF-nya hasil pindai tanpa teks.
3. **Nilai gram untuk satuan dapur Indonesia** (sendok makan, centong, gelas belimbing). [FBG] memakai cup/ounce AS.
4. **Perlakuan void/refund dalam perhitungan theoretical usage.** Tidak dibahas di sumber mana pun.
5. **"Hitung buta" (blind count)** sebagai istilah dan prosedur. Tidak ditemukan. Yang ada: hitung dua orang ([ST] hlm. 61) dan peringatan inventory padding ([EG] hlm. 257).
6. **Ambang warna (hijau/kuning/merah), masa kalibrasi 2 minggu, ambang peringatan harga naik 10%.** Ketiganya keputusan desain dan tidak ada di sumber.
7. **Angka pour cost bar yang bersumber kuat.** Hanya ada di blog vendor dan [ST] (yang sumbernya lemah).
8. **Teks asli Dopson & Hayes, Ninemeier, dan Kasavana & Smith.** Tidak diunduh karena berhak cipta. Lihat daftar sitasi di `referensi/INDEX.md`.

---

## 10. Audit mekanisme Kloply (`01_mekanisme.md` v0.1)

Status: **SESUAI SUMBER** · **PERLU DIUBAH** · **TIDAK ADA SUMBER**.

### 10.1 Rumus inti (§2)

| Butir | Status | Catatan dan usulan |
|---|---|---|
| Seharusnya terpakai = Σ(porsi × takaran) + modifier | **SESUAI SUMBER, dengan syarat** | Ini standard/attainable cost dalam satuan fisik ([EG] hlm. 262–263). **Syarat:** takaran harus dalam satuan beli (AP). Jika resep ditulis dalam berat bersih (EP), konversikan: takaran AP = takaran EP ÷ yield ([BK] hlm. 68). Tanpa konversi ini, setiap bahan ber-yield < 100% akan selalu tampak "bocor" sebesar (1 − yield). |
| Sebenarnya terpakai = Stok awal + Belanja − Stok akhir | **SESUAI SUMBER**, perlu dilengkapi | Sama dengan cost of goods consumed ([BK] hlm. 73; [EG] hlm. 256). **Tambahkan:** (a) transfer masuk/keluar antar-outlet untuk paket Usaha ([EG] hlm. 255–256); (b) retur ke pemasok ([EG] hlm. 255). **Tambahkan juga aturan cut-off:** hitung stok dilakukan pada titik waktu yang sama dengan batas data penjualan (mis. setelah tutup toko). Penjualan yang diimpor harus berhenti tepat di titik itu. Sumber menekankan hitung pada hari yang sama tiap periode ([BK] hlm. 39). |
| Tercatat terbuang (basi, tumpah, makan karyawan, tester/promo) dikurangkan dari selisih | **PERLU DIUBAH** | Sumber mengurangkan **makan karyawan dan promosi** dari cost of food sold dan mencatatnya sebagai beban lain ([BK] hlm. 73–74; [EG] hlm. 257). **Spoilage tidak dikurangkan**, tetap merupakan biaya/kerugian ([EG] hlm. 253; [ST] hlm. 70). **Usulan:** pecah tampilan menjadi tiga. (1) *Dipakai untuk usaha* (makan karyawan, tester/promo): sah, tidak disebut bocor, dinilai dengan **biaya bahan, bukan harga menu** ([BK] hlm. 73–74). (2) *Terbuang tercatat* (basi, tumpah, gagal): tetap dihitung sebagai **uang hilang** dalam angka Rp mingguan, tetapi berlabel "sudah jelas sebabnya". (3) *Tak tercatat*: bagian yang perlu diperiksa. Kalimat "yang tercatat di sini tidak dihitung sebagai bocor" diganti dengan "tidak dihitung sebagai selisih tak terjelaskan". Tambahkan penanda jika catatan terbuang melonjak (analog inventory padding, [EG] hlm. 257). |
| Selisih = Sebenarnya − Seharusnya − Tercatat | **SESUAI** (setelah perubahan di atas) | Struktur cocok dengan diagram variance [EG] Fig. 12.2. |
| Bocor = bagian selisih yang melebihi susut wajar | **TIDAK ADA SUMBER** untuk batasnya | Sumber memperlakukan seluruh variance sebagai bahan investigasi. Batasnya ditetapkan manajer dan "no established guideline exists" ([EG] hlm. 264). **Usulan aman:** tampilkan seluruh selisih tak tercatat dalam Rp, lalu beri status berdasarkan **toleransi hasil kalibrasi usaha sendiri** (lihat 10.2). |
| Rp = selisih × harga satuan, metode? | **PERLU DIUBAH (tetapkan satu metode)** | Sumber mengenal actual, latest price, FIFO, LIFO, dan weighted average. Yang paling umum dan praktis adalah latest price ([BK] hlm. 39; [ST] hlm. 69). Syarat mutlaknya konsisten ([EG] hlm. 190). **Usulan:** **rata-rata tertimbang periodik** = (nilai stok awal + nilai belanja periode) ÷ (qty stok awal + qty belanja). Alasannya: semua inputnya sudah ada di Kloply, tidak perlu lacak per kedatangan seperti FIFO, dan lebih tahan terhadap lonjakan harga sesaat (cabai, telur) dibanding harga terakhir ([ST] hlm. 68). **Buang LIFO** karena jarang dipakai di F&B ([ST] hlm. 67). Catatan di luar sumber unduhan, belum diverifikasi dari teks: IAS 2/PSAK 14 tidak mengizinkan LIFO. Kloply bukan alat akuntansi pajak, jadi beri catatan "untuk laporan pajak, ikuti akuntanmu" ([ST] hlm. 65). |
| % = selisih ÷ seharusnya | **SESUAI SUMBER** | Setara dengan operational efficiency ratio − 100% ([EG] hlm. 264). |
| Selisih berbasis jumlah fisik, bukan Rp | **SESUAI** (keunggulan) | Karena selisih dihitung dalam qty lalu dikali satu harga, *price variance* tidak tercampur dengan *usage variance* (sumber variance dipisah di [EG] hlm. 264). Kenaikan harga ditangani terpisah oleh fitur "Peringatan harga". |

### 10.2 Susut wajar per kategori dan warna status

| Butir | Status | Usulan |
|---|---|---|
| Tabel 3% / 4% / 5% / 8% / 10% | **TIDAK ADA SUMBER, hapus dari aplikasi** | Tidak ada sumber per kategori. Satu-satunya rujukan: 10% sebagai rule of thumb umum, tanpa pedoman baku ([EG] hlm. 264). |
| Pengganti | **Kalibrasi pengguna** | (1) Selama masa kalibrasi (2–4 hitungan pertama), hitung selisih% tiap bahan. Ambil median sebagai "kebiasaan dapurmu". (2) Toleransi = median kalibrasi, dengan batas atas awal 10% berlabel "angka awal umum, bukan standar" ([EG] hlm. 264). (3) Status juga ditimbang dengan **nilai Rp**, bukan hanya %, karena sumber menekankan nilai bahan (tenderloin vs timun, [EG] hlm. 264). Contoh: selisih 15% pada daun bawang senilai Rp3.000 jangan dijadikan merah. (4) Bahan siap pakai (susu UHT, sirup botolan, roti pabrik) diberi toleransi awal lebih ketat daripada bahan segar, karena variance-nya seharusnya kecil ([EG] hlm. 264–265). Ini arah kualitatif dari sumber, bukan angka. |
| Hijau/kuning/merah (≤1×, ≤2×, >2× toleransi) | **TIDAK ADA SUMBER** (keputusan desain) | Boleh dipertahankan karena dasarnya toleransi hasil kalibrasi sendiri. Jangan disebut "standar industri". |
| Masa kalibrasi tanpa label merah | **TIDAK ADA SUMBER**, tetapi konsisten dengan sumber | Sejalan dengan [BK] hlm. 79: satu periode yang buruk belum tentu masalah, yang dilihat adalah pola. |

### 10.3 Hasil bersih (yield) dan satuan (§3)

| Butir | Status | Usulan |
|---|---|---|
| Ayam utuh ±70–75% | **PERLU DIUBAH** | Tidak ditemukan sumber untuk 70–75% dalam konteks dapur. USDA: ayam utuh menjadi daging matang tanpa tulang 44% (dengan kulit) / 36% (tanpa kulit) ([FBG] Sec. 1, hlm. 1-26/1-27). Untuk ayam goreng/geprek Indonesia yang dijual **per potong dengan tulang**, yield berat tidak relevan. Gunakan **konversi hitungan**: 1 ekor = N potong (diisi pengguna: 8, 9, atau 10), dan stok ayam dihitung dalam potong. Tampilkan angka USDA hanya untuk resep yang memakai daging suwir/fillet, berlabel "acuan USDA, sebaiknya uji sendiri". |
| Bawang ±85% | **PERLU DIUBAH (beri sumber)** | Bawang bombai: 88% ([FBG] Sec. 2, "Onions, Mature"). Bawang merah dan bawang putih **tidak ada di sumber** → nilai bawaan kosong, minta Uji takar sekali. |
| Uji takar / timbang sekali | **SESUAI SUMBER**, perkuat | [BK] hlm. 67: uji beberapa unit lalu rata-ratakan. [FBG] hlm. I-5: in-house yield minimal 6 sampel, disarankan dua orang. **Usulan:** "Uji cepat" 3 sampel (perkiraan, sesuai keinginan agar mudah dipakai) dan "Uji lengkap" 6 sampel (dipakai sebagai angka resmi resep). Uji takar minuman (3 gelas buatan barista) adalah uji porsi standar ([BK] hlm. 54–55). |
| Satuan beli vs pakai | **SESUAI** | Form inventory memakai satuan beli ([EG] Tabel 10.6). Konversi diperlukan. |
| Nilai gram bawaan untuk sendok/centong/gelas | **TIDAK ADA SUMBER** | Jangan isi angka. Minta pengguna menimbang satu kali (timbang 1 sendok/centong). Simpan hasilnya per bahan, karena 1 sdm gula ≠ 1 sdm bubuk kopi. |
| Kemasan terbuka ¼ · ½ · ¾ | **SESUAI SUMBER** | Form physical inventory memuat hitungan pecahan ([EG] Tabel 10.6, hlm. 187). |
| Bahan setengah jadi dengan resep produksi | **SESUAI SUMBER** | Bahan olahan harus dihitung biayanya dan masuk lembar inventory ([EG] hlm. 190–191). **Tambahan:** resep produksi wajib mencatat **hasil batch** (yield resep, [BK] hlm. 54). Selisih bahan olahan dipecah ke bahan mentahnya secara proporsional menurut resep produksi. |
| Es batu & bahan curah murah sebagai biaya tetap | **SESUAI sebagian** | Sejalan dengan logika ABC: item C tidak perlu dilacak ketat ([EG] hlm. 187). Namun sumber tetap memasukkan semua barang ke hitung fisik bulanan ([BK] hlm. 38). **Usulan:** keluarkan dari laporan selisih, tetapi biayanya tetap masuk ke "biaya bahan bulan ini" lewat catatan belanja. |

### 10.4 Data penjualan (§4)

| Butir | Status | Usulan |
|---|---|---|
| Varian (pengali), modifier (resep mini), paket dipecah | **SESUAI** secara logika | Turunan langsung dari standard cost = Σ item terjual × resep ([EG] hlm. 262–263). Tidak ada sumber khusus untuk modifier. |
| Void dianggap tidak terjual | **TIDAK ADA SUMBER** | Tidak dibahas di sumber. Aman sebagai bawaan, **dengan tambahan:** tombol "void setelah dibuat" agar pengguna bisa memindahkan void tertentu ke *Terbuang tercatat*. Void tinggi tetap ditampilkan sebagai petunjuk. |
| Refund dipisah | **TIDAK ADA SUMBER** | Pertahankan: refund dari barang yang sudah dibuat sama dengan pemakaian tanpa pendapatan. Perlakukan sama seperti void setelah dibuat. |
| Rekap manual / OCR | Di luar cakupan sumber | Tidak ada isu metodologi. Label keyakinan rendah sudah tepat. |

### 10.5 Belanja dan terbuang (§5)

| Butir | Status | Usulan |
|---|---|---|
| Belanja cepat (qty + total Rp) | **SESUAI** | Purchases adalah komponen rumus ([BK] hlm. 73). Total Rp per belanja dibutuhkan untuk rata-rata tertimbang. |
| Peringatan harga naik >10% | **TIDAK ADA SUMBER** untuk angka 10% | Keputusan desain. Kenaikan harga memang salah satu penyebab utama variance biaya ([EG] hlm. 265). |
| Alasan terbuang: basi, tumpah/gagal, makan karyawan, tester/promo | **PERLU DIUBAH** (lihat 10.1) | Kelompokkan menjadi *Dipakai untuk usaha* (makan karyawan, tester/promo, dinilai dengan biaya bahan) dan *Terbuang* (basi, tumpah, gagal, tetap dihitung sebagai uang hilang). |

### 10.6 Hitung stok (§6)

| Butir | Status | Usulan |
|---|---|---|
| Daftar otomatis 10–15 bahan biaya terbesar (ABC/Pareto) | **SESUAI SUMBER** | Item A (paling mahal, contoh ±20% teratas) diprioritaskan dan dihitung mingguan atau harian ([EG] hlm. 186–187). Peringkat sebaiknya memakai **nilai pemakaian** (qty × harga per periode), bukan harga satuan saja. Ini interpretasi, karena [EG] hanya menulis "most expensive". |
| Cakupan laporan | **PERLU DIUBAH (tambah label)** | Sumber menyatakan hitung fisik **semua** barang minimal bulanan untuk food cost yang akurat ([BK] hlm. 38; [EG] hlm. 187). Karena Kloply hanya menghitung sebagian bahan, laporan harus menyebut cakupannya, mis. "Bahan yang dihitung = 78% biaya bahanmu". Jangan sebut angka "Bocor" sebagai total kebocoran usaha. Opsional: "Hitung lengkap bulanan" untuk pengguna yang mau. |
| Frekuensi mingguan; harian untuk bahan merah | **SESUAI SUMBER** | Item A mingguan atau harian ([EG] hlm. 187). Pemantauan "daily or weekly" ([EG] hlm. 260). |
| Urutan menurut lokasi | **SESUAI SUMBER** | Form boleh mengikuti urutan rak ([BK] hlm. 38; [EG] hlm. 187). |
| Hitung buta | **TIDAK ADA SUMBER** (istilah tidak ditemukan) | Didukung tidak langsung oleh peringatan inventory padding ([EG] hlm. 257). Pertahankan sebagai keputusan desain. |
| Hasil terkunci + jejak revisi | **SESUAI** dengan semangat sumber | Mencegah manipulasi angka stok akhir ([EG] hlm. 257–258). |
| Hitung berdua (opsional) | **SESUAI SUMBER** | Penghitungan dua orang (satu menyebut, satu mencatat) ([ST] hlm. 61). |
| Cek silang acak oleh pemilik | **SESUAI** dengan semangat sumber | Hitung fisik memverifikasi catatan ([BK] hlm. 39). |
| Target < 7 menit | Di luar cakupan sumber | Keputusan desain. |

### 10.7 Kemungkinan penyebab (§7)

| Pola Kloply | Status | Usulan |
|---|---|---|
| Selisih stabil → takaran tidak sesuai → Uji takar | **SESUAI** | Portion control dan yield yang tidak akurat termasuk penyebab ([EG] hlm. 263, 265). |
| Lonjakan satu periode → acara, menu baru, bahan rusak | **SESUAI** | Storage losses (kulkas rusak) dan pergeseran menu mix ([EG] hlm. 265). |
| Void tinggi | Tidak ada sumber khusus | Pertahankan. |
| Bahan mudah rusak tanpa catatan buang | **SESUAI** | Spoilage tercakup dalam inventory issues ([EG] hlm. 266, Fig. 12.2). |
| Selisih negatif → belanja dobel / stok awal salah | **PERLU DITAMBAH** | Tambahkan dua sebab dari sumber. (a) **Porsi lebih kecil dari resep atau bahan diganti yang lebih murah** ([EG] hlm. 264), yang berisiko bagi pelanggan. (b) **Stok akhir terhitung lebih** (salah hitung atau mengisi angka, [EG] hlm. 257). |
| "Bahan keluar tanpa tercatat penjualannya" | **SESUAI**, sesuai nada | Revenue theft dan penjualan tak di-ring diakui sumber ([EG] hlm. 47, 265). Kata yang dipakai Kloply tetap netral. |
| **Batas kemampuan deteksi** (baru) | **PERLU DITAMBAH** | Takaran pelit yang menutupi penjualan tak tercatat bisa menghasilkan selisih mendekati nol ([EG] hlm. 47). Kloply sebaiknya menyarankan Uji takar berkala (mis. bulanan) **meskipun status hijau**, dengan kalimat yang tidak menuduh. |

### 10.8 Lain-lain

| Butir | Status | Usulan |
|---|---|---|
| Tanpa resep: rasio belanja per bahan ÷ omzet | **SESUAI sebagian** | Ini pendekatan daily food cost (directs + stores, [BK] hlm. 77). Sumber mengingatkan angka harian/pendek bisa menyesatkan karena belanja dipakai beberapa hari ([BK] hlm. 79). Beri label "kasar, belum memperhitungkan stok". |
| Rapor Menu: ambang popularitas 70% | **SESUAI SUMBER** | Item populer jika penjualannya ≥ 70% dari popularitas harapan (100% ÷ jumlah item) ([BK] hlm. 89–90; [EG] hlm. 161). Margin dibandingkan dengan rata-rata contribution margin ([BK] hlm. 88–89). Analisis paling efektif **per kategori** (minuman dengan minuman, makanan dengan makanan) ([BK] hlm. 88). Rincian dan sitasi Kasavana & Smith ada di `02_menu_engineering.md`. |
| Laporan per bahan, bukan per orang | Di luar cakupan sumber | Keputusan etika produk, tidak bertentangan dengan sumber. |
| HPP / food cost %: Rp dulu, baru % | **SESUAI** | Sumber menampilkan biaya dalam dolar dan persen sekaligus ([EG] hlm. 253, 258). |

### 10.9 Ringkasan perubahan wajib

1. Takaran resep harus dikonversi ke satuan beli memakai yield (AP = EP ÷ yield).
2. Waste tercatat tetap dihitung sebagai uang hilang. Hanya makan karyawan dan promo/tester (dinilai dengan biaya bahan) yang dipisah sebagai "dipakai untuk usaha".
3. Hapus tabel susut wajar per kategori. Ganti dengan toleransi hasil kalibrasi sendiri, ditimbang dengan nilai Rp. Angka 10% hanya sebagai batas awal umum.
4. Tetapkan metode penilaian rata-rata tertimbang periodik, konsisten, tanpa LIFO.
5. Ayam dihitung per potong. Hapus 70–75%. Bawang bombai 88% (USDA). Bawang merah/putih dikalibrasi.
6. Uji takar: cepat 3 sampel, lengkap 6 sampel.
7. Laporan menyebut cakupan biaya bahan yang dihitung.
8. Tambahkan transfer antar-outlet, retur, dan aturan cut-off waktu hitung vs data penjualan.
9. Tambahkan sebab selisih negatif (porsi kecil, stok akhir terhitung lebih) dan Uji takar berkala meskipun status hijau.
