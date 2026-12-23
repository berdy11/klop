# Ilmu dasar: Menu Engineering (untuk fitur Rapor Menu)

Status: riset sumber, 19 Des 2026. Dokumen ini hanya memuat apa yang bisa ditelusuri ke sumber. Bagian yang merupakan turunan logika (bukan kutipan sumber) ditandai **[turunan]**. Bagian yang tidak ditemukan di sumber dikumpulkan di bagian 7.

Sumber lengkap ada di `referensi/INDEX_menu_engineering.md`. Singkatan yang dipakai:

| Kode | Sumber | File |
|---|---|---|
| **K&S** | Kasavana & Smith, *Menu Engineering: A Practical Guide to Menu Analysis* (1982; ed. revisi 1990) | sitasi saja, buku berhak cipta, tidak diunduh |
| **LQA** | LeBruto, Quain & Ashley (1995), "Menu Engineering: A Model Including Labor", *FIU Hospitality Review* 13(1): 41–49 | `ME_LeBruto_Quain_Ashley_1995_Menu_Engineering_Labor.pdf` |
| **TB** | Taylor & Brown (2007), "Menu Analysis: A Review of Techniques and Approaches", *FIU Hospitality Review* 25(2): 74–82 | `ME_Taylor_Brown_2007_Menu_Analysis_Review.pdf` |
| **HOR** | Horton (2001), "Labor and menu category: Effects on analysis", *FIU Hospitality Review* 19(2): 35–46 | `ME_Horton_2001_Labor_Menu_Category.pdf` |
| **KOT** | Kotschevar (1987), "Menu Analysis: Review and Evaluation", *FIU Hospitality Review* 5(2) | `ME_Kotschevar_1987_Menu_Analysis_Review.pdf` |
| **BC** | BC Cook Articulation Committee (2015), *Basic Kitchen and Food Service Management*, BCcampus, CC BY 4.0, bab "The Principles of Menu Engineering" hlm. 81–92 | `ME_BCcampus_2015_Basic_Kitchen_Food_Service_Mgmt_CCBY.pdf` |
| **HAN** | Hanafiah, Husna & Asty (2022), "Analisis Rekayasa Menu ... Sejalan Coffeehouse Kabupaten Solok", *Ranah Pariwisata* 2(2) | `ME_Hanafiah_dkk_2022_Rekayasa_Menu_Sejalan_Coffeehouse.pdf` |

Catatan jujur soal sumber primer: buku K&S tidak tersedia secara legal dalam bentuk terbuka, jadi isi K&S di sini **direkonstruksi dari sumber sekunder yang mengutipnya** (terutama LQA, yang merujuk K&S ed. revisi 1990, dan TB). KOT merujuk K&S 1982 hlm. 142–158 sebagai lokasi metode matriksnya. Nomor halaman di dalam buku K&S untuk tiap langkah tidak bisa diverifikasi.

---

## 1. Asal-usul dan posisi metode

- **Miller (1980; dikutip TB sebagai 1987 ed. 2)**: matriks pertama, sumbu *food cost* dan volume. Kuadran: Winners, Marginals, Losers (TB hlm. 75; KOT tabel 4). TB mencatat Miller awalnya tidak mendefinisikan garis batas volume; modifikasi belakangan memakai batas ala K&S (TB hlm. 75).
- **Kasavana & Smith (1982)**: mengganti *food cost* dengan **contribution margin (CM)** dalam rupiah, berangkat dari matriks portofolio Boston Consulting Group. Fokusnya uang yang masuk ke laci, bukan persen (TB hlm. 74, 76; LQA hlm. 41). Kuadran: **Star, Plowhorse, Puzzle, Dog**.
- **Pavesic (1983, *Int. J. Hospitality Management* 2(3); 1985, *Cornell Quarterly*, "Prime Numbers")**: Cost/Margin Analysis. Sumbu *food cost %* dan **weighted contribution margin** (CM × jumlah terjual). Kuadran: Prime, Standard, Sleeper, Problem (TB hlm. 77–78). Pavesic juga memperkenalkan **profit factor** = CM item ÷ rata-rata CM (LQA hlm. 45, merujuk Pavesic 1985). Kedua artikel Pavesic berbayar; di sini hanya sitasi sekunder.

## 2. Langkah perhitungan Kasavana & Smith

Semua langkah dilakukan **per kelompok menu** ("menu class"/"category"), bukan seluruh menu sekaligus (LQA hlm. 41; BC hlm. 89; HOR hlm. 38).

| Langkah | Rumus | Sumber |
|---|---|---|
| 1. Hitung terjual per item dalam satu periode | jumlah porsi per item (dari POS) | BC hlm. 87 |
| 2. **Menu mix %** | terjual item ÷ total terjual di kelompok × 100% | LQA hlm. 41; BC hlm. 89 |
| 3. **Ambang popularitas** | (100% ÷ n) × 70%, n = jumlah item di kelompok | LQA hlm. 41 (contoh n=8 → 8,75%); BC hlm. 89 (n=7 → ≈10%); HOR hlm. 38 |
| 4. Klasifikasi popularitas | menu mix % ≥ ambang → **tinggi**, di bawah → **rendah** | LQA hlm. 41–42; HOR hlm. 35 ("at, or above, 70 percent") |
| 5. **Contribution margin per item** | harga jual − *food cost* (biaya bahan standar dari resep) | LQA hlm. 41; BC hlm. 86, 89 ("standard food cost") |
| 6. **Rata-rata CM tertimbang (ACM)** | Σ(CM item × terjual) ÷ Σ terjual | LQA hlm. 42–43 ($1.049,40 ÷ 1.220 = $0,86); BC hlm. 88–89 ($415,25 ÷ 50 = $8,31) |
| 7. Klasifikasi CM | CM item ≥ ACM → **tinggi**, di bawah → **rendah** | BC hlm. 89 ("equal to or higher than the ACM"); LQA hlm. 42 ("greater than") |
| 8. Masukkan ke matriks 2×2 | lihat tabel di bawah | LQA hlm. 42; TB hlm. 76 |

Catatan:
- **Ambang 70% bukan 70% dari total**, melainkan 70% dari bagian rata yang didapat tiap item kalau semua item sama laku. Arti praktisnya: item disebut populer kalau lakunya minimal 70% dari "jatah rata".
- **Asal angka 70%** tidak dijelaskan dalam sumber terbuka yang dibaca. Tidak ada sumber yang ditemukan memberi pembuktian empiris untuk angka ini (lihat bagian 7).
- **Tanda batas (≥ atau >)** tidak seragam. BC memakai "equal to or higher" untuk CM, LQA memakai "greater than". **[turunan]** Kloply sebaiknya memakai ≥ untuk keduanya dan menyebutnya di layar bantuan.
- **Rata-rata tertimbang vs rata-rata biasa.** LQA dan BC memakai rata-rata tertimbang. HOR (hlm. 38) menulis "Average (sales price − variable cost)" tanpa menyebut bobot, jadi ada praktik yang memakai rata-rata sederhana. **[turunan]** Kloply memakai versi tertimbang karena itulah yang tertulis eksplisit dari K&S lewat LQA.
- **Peringatan hitung.** KOT (1987, tabel 2–3) membandingkan **jumlah porsi** (mis. 16) dengan ambang **persen** (17,5%). Ini salah satuan. Dengan data KOT sendiri (total 69 porsi), udang = 16/69 = 23,2%, yang berada **di atas** ambang 17,5%, jadi seharusnya Plowhorse, bukan Dog. Implementasi harus membandingkan persen dengan persen, atau jumlah porsi dengan 0,7 × (total ÷ n).

### Matriks dan arti asli

| | CM ≥ ACM | CM < ACM |
|---|---|---|
| **Popularitas tinggi** | **Star**: laku dan untung per porsi di atas rata-rata kelompok | **Plowhorse**: laku, tapi untung per porsi di bawah rata-rata kelompok |
| **Popularitas rendah** | **Puzzle**: untung per porsi di atas rata-rata, tapi kurang laku | **Dog**: kurang laku dan untung per porsi di bawah rata-rata |

(LQA hlm. 42, 45; TB hlm. 76; BC hlm. 90.) Semua kata "tinggi/rendah" bersifat **relatif terhadap kelompoknya sendiri dalam periode itu**, bukan ukuran absolut.

### Ekstensi resmi yang relevan: profit factor (Pavesic, lewat LQA)

Profit factor = CM item ÷ ACM × 100%. Nilai ≥ 100% berarti CM tinggi. LQA (hlm. 45–46) menunjukkan bahwa mengabaikan profit factor bisa menyesatkan. Dalam contoh kantin sekolah, hamburger (98,8%) dan grilled cheese (51,2%) sama-sama Plowhorse. Hamburger cukup naik sedikit untuk menjadi Star, sedangkan grilled cheese harus naik sangat banyak dan bisa kehilangan popularitas sehingga malah menjadi Dog.

## 3. Saran tindakan per kategori menurut sumber

| Kategori | Kasavana & Smith (via LQA hlm. 42, 45) | BC hlm. 91–92 (open textbook) | Tabel keputusan TB hlm. 79 |
|---|---|---|---|
| **Star** | Uji elastisitas harga dengan **menaikkan** harga | Jaga spesifikasi resep dengan ketat, letakkan di posisi menonjol, sarankan oleh pelayan, uji kenaikan harga sedikit | Pertahankan apa adanya |
| **Plowhorse** | Naikkan harga sampai CM melewati ACM, **asalkan** permintaan tidak jatuh di bawah ambang popularitas | Naikkan harga hati-hati dan bertahap, kurangi biaya pendamping atau porsi, pindahkan ke posisi kurang menonjol; CM rendah bisa dibenarkan bila tenaga kerjanya sangat ringan | Kurangi biaya lewat resep; naikkan harga; biarkan; hapus |
| **Puzzle** | Upaya pemasaran: **turunkan** harga atau tonjolkan di menu | Ubah posisi di menu, sarankan oleh pelayan, turunkan harga sedikit atau tambah nilai; hati-hati jangan sampai berubah jadi Plowhorse | Promosi lewat iklan/posisi menu; turunkan harga; biarkan; hapus |
| **Dog** | Gilir dengan item serupa, atau **hapus** | Kandidat jelas untuk dihapus; kecuali memakai sisa bahan dan tenaga kerjanya ringan | Hapus |

Hal penting: **tidak ada sumber yang memberi rumus untuk memprediksi dampak perubahan harga pada penjualan.** K&S (via LQA) bilang "uji", BC bilang "hati-hati dan bertahap", dan LQA menekankan risiko kehilangan popularitas. BC (hlm. 88) memang memberi contoh angka konkret ("menambah $0,50 akan membuat CM di atas atau dekat $8,31"), tetapi itu hitungan CM dengan asumsi penjualan tetap, bukan prediksi permintaan.

## 4. Kondisi pakai

- **Per kelompok yang sebanding.** BC (hlm. 88): membandingkan dessert dengan lobster tidak berguna. Bayou & Bennett (1992, via TB hlm. 80) meminta analisis per kelompok menu dan per waktu makan. Kelompok sangat menentukan hasil: di HOR (hlm. 39), mengganti pengelompokan dari "seluruh menu" menjadi tiga kelompok mengubah klasifikasi **32 dari 52 item (61,5%)**. HOR juga menunjukkan bahwa kelompok sebaiknya mengikuti apa yang benar-benar dianggap pelanggan sebagai pengganti satu sama lain (hlm. 39, 42).
- **Periode.** Sumber tidak menetapkan panjang minimum. Contoh periode yang dipakai: HOR satu bulan data POS makan siang dan malam (hlm. 37); HAN enam bulan (Jan–Jun 2022); BC menyebut POS bisa menghasilkan data per shift, hari, minggu, atau bulan (hlm. 87), tetapi itu soal ketersediaan data, bukan syarat analisis.
- **Biaya yang dipakai.** K&S memakai harga jual − *food cost*. LQA (hlm. 46, 48) menyebut ini cacat: **semua biaya variabel sejati** harus dimasukkan, misalnya *paper goods* (kemasan). Tenaga kerja sulit dialokasikan; LQA mengusulkan label tinggi/rendah berdasarkan penilaian manajer (hlm. 47). HOR menemukan bahwa memasukkan tenaga kerja hanya mengubah 6 dari 52 item (hlm. 39). BC memakai **standard food cost** (biaya resep, kondisi ideal) dan mengingatkan biaya aktual bisa lebih tinggi (hlm. 89).
- **Setelah perubahan menu, analisis ulang.** TB (hlm. 75) untuk Miller; Hayes & Huffman (via TB hlm. 79) mengingatkan perubahan kecil bisa menggeser peringkat terus-menerus.
- **Contoh lokal.** HAN menerapkan metode ini di kafe kecil di Solok: 60 item dalam 6 kelompok (espresso-based, signature, smoothies, squash & frappe, snack, makanan utama), dengan ambang (1/N) × 70% per kelompok. Di kelompok 4 item, ambangnya ≈18% dan keempat item bisa sekaligus "populer". Hasilnya 22 Star, 19 Plowhorse, 13 Puzzle, 6 Dog.

Tidak dibahas sumber, **[turunan]** untuk UMKM Indonesia:
- **Menu titipan** (kue dari penitip, dsb.): CM = harga jual − setoran ke penitip. Karena resep tidak bisa diubah, letakkan di kelompok sendiri atau keluarkan dari analisis.
- **Menu musiman atau terbatas** yang tidak tersedia sepanjang periode akan tampak "kurang laku" hanya karena jarang tersedia. Keluarkan dari analisis, atau analisis hanya pada hari ia tersedia.
- **Harga berubah di tengah periode** membuat CM tidak tunggal. Pecah periode, atau pakai CM rata-rata realisasi.
- **Kanal ojol** (komisi platform) dan **PB1/pajak** mengikuti prinsip LQA "semua biaya variabel sejati". Pakai harga bersih: harga tanpa pajak, dikurangi komisi pada transaksi ojol.

## 5. Kelemahan yang diakui literatur

1. **Biaya variabel tidak lengkap**: hanya bahan; tenaga kerja dan kemasan diabaikan (LQA hlm. 45, 48; TB hlm. 78).
2. **Tidak membedakan item dalam kuadran yang sama**. Contohnya, hamburger 98,8% dan grilled cheese 51,2% sama-sama Plowhorse (LQA hlm. 45–46).
3. **Rata-rata selalu membuat sebagian item di bawah rata-rata.** Membuang yang di bawah rata-rata hanya menghasilkan rata-rata baru (BC hlm. 88; Hayes & Huffman via TB hlm. 79).
4. **CM tidak dibobot volume** dalam klasifikasi. Di bawah volume tertentu, CM tinggi tetap tidak menutup biaya (TB hlm. 77, mengutip Bayou & Bennett 1992 dan Dearden 1978). Mendorong CM juga bisa memihak item mahal yang akhirnya menurunkan permintaan (TB hlm. 77).
5. **Sangat peka terhadap pengelompokan** (HOR hlm. 39: 61,5% item berubah kelas).
6. **Metode berbeda memberi vonis berbeda.** KOT menguji Miller, K&S, Pavesic, dan Hayes-Huffman pada data yang sama. Keempatnya hanya sepakat pada satu item, dengan koefisien konkordansi Kendall W = 0,4. KOT menyimpulkan tidak ada metode terbaik dan analisis harus digabung dengan penilaian subjektif.
7. **Faktor kualitatif** (desain menu, promosi, kepuasan, suasana) tidak masuk model (TB hlm. 78, 81).
8. **Insentif manajer** yang diukur dengan *food cost %* bertentangan dengan logika CM (LQA hlm. 45).
9. BC (hlm. 88): analisis ini "must be tempered with common sense".

### Cara aman untuk UMKM **[turunan dari poin di atas]**

- Kelompokkan otomatis per jenis (minuman kopi, non-kopi, makanan berat, camilan), dan izinkan pengguna memindah item antarkelompok.
- Tampilkan **angka di belakang label**: menu mix vs ambang (dalam porsi) dan profit factor (CM ÷ rata-rata). Item dekat garis diberi tanda "di perbatasan", sesuai peringatan LQA.
- Masukkan kemasan (cup, tutup, sedotan, paper bowl) ke biaya per porsi.
- Saran tindakan berbentuk **simulasi + uji**, bukan perintah (lihat bagian 8).
- Dorong pengguna membandingkan dua periode, bukan bereaksi pada satu periode.

## 6. Contoh numerik (dihitung ulang)

### 6a. Contoh dari sumber (LQA hlm. 43–44, kantin sekolah, satu kelompok, n = 8)

Total terjual 1.220. Ambang = (100% ÷ 8) × 70% = 8,75%, setara 106,75 porsi. ACM = $1.049,40 ÷ 1.220 = $0,86.

| Item | Terjual | Mix % | CM ($) | Pop. | CM | Kategori |
|---|---|---|---|---|---|---|
| Turkey sandwich | 130 | 10,66 | 1,10 | T | T | Star |
| Pizza | 300 | 24,59 | 1,06 | T | T | Star |
| Hamburger | 320 | 26,23 | 0,85 | T | R | Plowhorse (profit factor 98,8%) |
| Grilled cheese | 180 | 14,75 | 0,44 | T | R | Plowhorse (51,2%) |
| Spaghetti | 60 | 4,92 | 0,87 | R | T | Puzzle |
| Fish and chips | 90 | 7,38 | 0,90 | R | T | Puzzle |
| Bologna sandwich | 100 | 8,20 | 0,84 | R | R | Dog |
| Chicken à la king | 40 | 3,28 | 0,50 | R | R | Dog |

Saya cek ulang: Σ CM×terjual = 143,00 + 300×1,06 (318,00) + 272,00 + 79,20 + 52,20 + 81,00 + 84,00 + 20,00 = 1.049,40 ✓. Hasilnya sesuai teks LQA (hamburger dan grilled cheese adalah Plowhorse; bologna, chicken à la king, fish and chips, dan spaghetti populer-rendah). Exhibit 1 di PDF tercetak "5,92" untuk spaghetti; nilai yang benar 60/1.220 = 4,92%, seperti di Exhibit 4.

### 6b. Contoh kafe Indonesia **[angka rekaan untuk ilustrasi, hitungan diverifikasi]**

Kelompok "Minuman", 14 hari, n = 5. Biaya per porsi sudah termasuk cup dan sedotan.

| Item | Harga | Modal/porsi | CM | Terjual | Mix % | Total CM |
|---|---|---|---|---|---|---|
| Es Kopi Susu Aren | 18.000 | 7.500 | 10.500 | 300 | 42,86 | 3.150.000 |
| Es Teh Manis | 6.000 | 1.500 | 4.500 | 260 | 37,14 | 1.170.000 |
| Kopi Pandan Latte | 25.000 | 9.000 | 16.000 | 40 | 5,71 | 640.000 |
| Matcha Latte | 22.000 | 15.000 | 7.000 | 30 | 4,29 | 210.000 |
| Americano | 15.000 | 4.000 | 11.000 | 70 | 10,00 | 770.000 |
| **Total** | | | | **700** | 100 | **5.940.000** |

- Ambang popularitas = (100% ÷ 5) × 70% = **14%**, setara 0,14 × 700 = **98 porsi**.
- ACM tertimbang = 5.940.000 ÷ 700 = **Rp8.485,71**. (Rata-rata biasa Rp9.800; dalam contoh ini klasifikasinya sama, tetapi angkanya berbeda.)

| Item | Pop. | CM vs ACM (profit factor) | Kategori K&S | Label Kloply saat ini |
|---|---|---|---|---|
| Es Kopi Susu Aren | 42,86% ≥ 14% | 10.500 (123,7%) | Star | Andalan |
| Es Teh Manis | 37,14% ≥ 14% | 4.500 (53,0%) | Plowhorse | Laris tapi tipis |
| Kopi Pandan Latte | 5,71% < 14% | 16.000 (188,6%) | Puzzle | Untung tapi sepi |
| Americano | 10,00% < 14% | 11.000 (129,6%) | Puzzle | Untung tapi sepi |
| Matcha Latte | 4,29% < 14% | 7.000 (82,5%) | Dog | Pertimbangkan dicoret |

Pelajaran dari contoh ini:
- **Es Teh Manis** butuh CM ≥ 8.486 untuk lewat rata-rata, artinya harga naik sekitar Rp4.000 (+66%) menjadi ±Rp10.000. Ini tidak masuk akal untuk es teh. Kasusnya sama dengan grilled cheese di LQA. Kemungkinan lain: es teh memang bukan pembanding kopi, jadi sebaiknya masuk kelompok "non-kopi" (HOR soal pengelompokan).
- **Simulasi aritmetika** (bukan prediksi): jika Es Teh +Rp1.000, CM menjadi 5.500. Total CM es teh tidak turun selama penjualan ≥ 260 × 4.500 ÷ 5.500 = **212,7, dibulatkan 213 gelas** (boleh turun ±18%), dan masih di atas ambang 98.
- **Matcha** dengan +Rp2.000 menjadi CM 9.000. Bila penjualan tetap, ACM baru = 6.000.000 ÷ 700 = 8.571,43, jadi CM-nya di atas rata-rata dan ia menjadi Puzzle. Ini juga hanya simulasi.

## 7. Yang tidak ditemukan di sumber

- **Dasar empiris angka 70%.** Tidak ada sumber terbuka yang dibaca menjelaskan asal atau validasinya. Sebuah kursus daring (FutureLearn, tidak diunduh, tidak diverifikasi) menyebutnya berasal dari pengalaman pengembang metode; ini tidak dipakai sebagai dasar.
- **Panjang periode minimum dan jumlah transaksi minimum.** Tidak ada.
- **Syarat cakupan data** (mis. "resep mencakup 70% omzet"). Tidak ada. Metode mengasumsikan **semua** item di kelompok punya CM dan jumlah terjual.
- **Nomor halaman K&S untuk tiap langkah** (selain rujukan KOT "hlm. 142–158" untuk metodenya secara umum).
- **Rumus prediksi dampak kenaikan atau penurunan harga** terhadap penjualan. Sumber hanya bilang "uji" atau "hati-hati".
- **Penanganan paket/combo, add-on (extra shot, topping), menu titipan, menu musiman, diskon, dan komisi ojol.** Tidak dibahas. Semua aturan Kloply soal ini berstatus [turunan].
- **Teks asli Pavesic 1983/1985 dan Miller.** Berbayar atau buku; hanya dari sumber sekunder.
- Tidak ditemukan versi open access dari kritik modern (2015+) yang bisa diunduh legal. Tinjauan Raab & Mayer (2007, ABC + menu engineering) berbayar.

## 8. Audit Rapor Menu Kloply

Yang diaudit: `00_konsep.md` bagian 6 (label) dan `01_mekanisme.md` bagian 9.

### 8a. Syarat data minimal "14 hari" dan "resep mencakup 70% omzet"

- **14 hari: tidak ada dasar dari sumber.** Ini keputusan produk. **[turunan]** Angka ini masih bisa dipertahankan karena mencakup dua siklus mingguan (hari kerja dan akhir pekan), tetapi harus disebut sebagai aturan Kloply, bukan metode. Syarat tambahan yang lebih bermakna: **harga dan isi menu tidak berubah selama periode**, dan setiap kelompok punya total porsi yang cukup. Batas angka porsinya perlu diputuskan sebagai aturan produk; sumber tidak memberi angka.
- **70% omzet: tidak ada dasar, dan secara metode kurang tepat.** K&S menghitung n, ambang, dan ACM dari **seluruh item di kelompok**. Item tanpa resep yang dibuang akan mengubah n dan ACM, sehingga semua label ikut bergeser. Angka "70%" juga mudah tertukar dengan ambang 70% milik K&S.
- **Usulan:** ganti dengan aturan **per kelompok**: kelompok dianalisis hanya jika **semua item aktifnya punya modal per porsi**. Kelompok yang belum lengkap ditampilkan sebagai "Lengkapi modal 3 menu lagi untuk melihat Rapor kelompok Minuman". Jika tetap ingin syarat cakupan omzet keseluruhan, beri nama lain ("kelengkapan resep") dan anggap sebagai aturan Kloply.

### 8b. Label Indonesia

| K&S | Label Kloply | Setia? | Catatan dan usulan |
|---|---|---|---|
| Star | **Andalan** | Ya | Cocok. |
| Plowhorse | **Laris tapi tipis** | Cukup | "Tipis" harus berarti **di bawah rata-rata kelompok**, bukan rugi. Es teh dengan margin 75% tetap bisa "tipis" dalam rupiah. Tambahkan sublabel angka: "untung/porsi Rp4.500, rata-rata kelompok Rp8.486". |
| Puzzle | **Untung tapi sepi** | Kurang | "Sepi" berlebihan: Americano 70 gelas/14 hari tidak sepi, hanya di bawah 70% jatah rata. "Untung" juga menyiratkan item lain tidak untung. Usulan: **"Untung besar, kurang laku"**. |
| Dog | **Pertimbangkan dicoret** | Sebagian | Label ini berupa perintah, bukan deskripsi. Sumber memberi dua opsi (gilir dengan item serupa atau hapus; BC: kecuali memakai sisa bahan dan tenaga ringan). Usulan: label deskriptif **"Kurang laku, untung kecil"**, dengan "pertimbangkan dicoret atau diganti" sebagai salah satu saran. Ini juga lebih sesuai nada Kloply yang tidak menghakimi. |

Tambahan wajib di semua label: frasa "dibanding menu lain di kelompok ini, periode ini". Ini sesuai sifat relatif metode (BC hlm. 88).

### 8c. Saran tindakan otomatis ("naik Rp2.000")

- **Arah tindakan didukung sumber** (bagian 3): Star diuji naik harga; Plowhorse naik harga bertahap atau dikurangi biayanya; Puzzle diberi posisi, rekomendasi, atau turun harga/tambah nilai; Dog digilir atau dihapus.
- **Angka spesifik tidak didukung sebagai prediksi.** Tidak ada sumber yang memberi model respons permintaan. BC hanya menghitung CM baru dengan asumsi penjualan tetap.
- **Wajib dibingkai sebagai simulasi**, dengan tiga angka hasil aritmetika murni:
  1. kenaikan yang dibutuhkan agar CM ≥ rata-rata kelompok (atau "tidak realistis" jika > batas kewajaran, mis. > 20% harga; batas ini aturan produk [turunan]);
  2. untung per porsi baru;
  3. **batas aman penjualan**: q × CM lama ÷ CM baru. Turun sampai angka ini, total untung item tetap sama. Cek juga apakah angka itu masih di atas ambang popularitas (syarat LQA untuk Plowhorse).
  Kalimat contoh: "Kalau Es Teh naik Rp1.000 dan penjualan tidak turun di bawah 213 gelas per 14 hari, untungmu tidak berkurang. Coba 2 minggu, lalu cek Rapor berikutnya."
- **Pembulatan** ke Rp500/Rp1.000 karena kebiasaan harga lokal [turunan].
- Untuk Plowhorse dengan profit factor rendah (mis. < 60%), jangan sarankan kenaikan harga sampai rata-rata. Sarankan cek takaran dan biaya pendamping (BC) atau pindah kelompok (HOR).

### 8d. Perubahan yang diusulkan untuk `01_mekanisme.md` bagian 9 (tidak diubah oleh dokumen ini)

1. Tulis eksplisit: ambang = (1/n) × 70% **per kelompok**; CM = harga bersih − modal resep (termasuk kemasan); ACM = **rata-rata tertimbang**; batas memakai ≥.
2. Hapus pilihan "rata-rata, atau ambang 70%" untuk popularitas. Metode asli memakai ambang 70% untuk popularitas dan rata-rata tertimbang untuk CM; ini tidak bisa dipilih salah satu.
3. Ganti syarat "70% omzet" dengan "semua item aktif di kelompok punya modal per porsi".
4. Tampilkan profit factor dan jarak ke ambang (dalam porsi); beri tanda "di perbatasan".
5. Pengelompokan default dengan kelompok yang bisa diedit; menu titipan dan musiman dikeluarkan atau diberi kelompok sendiri.
6. Ganti label Puzzle dan Dog seperti di 8b. Saran tindakan berupa simulasi + ajakan uji 2 minggu.
7. Pakai **modal resep (standar)** untuk Rapor Menu, sesuai sumber. Selisih aktual (fitur inti Kloply) ditampilkan terpisah, supaya Rapor tidak ikut berubah karena kebocoran.
8. Tambah catatan di layar: "Rapor ini membandingkan menu satu sama lain. Selalu ada yang di bawah rata-rata."
