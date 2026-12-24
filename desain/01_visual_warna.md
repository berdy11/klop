# Kloply: sistem visual, warna, dan glass

Status: **v0.2 (20 Des 2026)**. v0.2 menambah aturan sudut halus (§5), layar perkenalan (§6.9), dan ilustrasi (§6.10) atas keputusan pemilik. Dokumen ini dibuat agen desain visual. Isinya mengikuti `00_brief_desain.md`, `00_konsep.md`, dan navigasi di `02_rancangan_produk.md` §1. Semua rasio kontras di sini **dihitung**, bukan ditebak. Metodenya ada di §2.6.

Ringkasan keputusan:
- **Arah warna final: "Jingga Senja di atas Batu Hangat".** Latar netral hangat (bukan abu kebiruan), kaca frosted putih, **satu aksen jingga** yang hanya dipakai untuk *aksi dan posisi* (tab aktif, tombol utama, pilihan). Aksen tidak pernah dipakai untuk *makna data*.
- **Status memakai tiga hue yang sengaja dijauhkan dari jingga:** hijau tua (aman), oker kuning (perhatikan), merah mawar kebiruan (cek). Status selalu tampil sebagai pil berisi ikon bentuk + kata, tidak pernah warna saja.
- **Angka "Bahan hilang" ditulis dengan tinta netral, bukan merah.** Warna status hanya muncul di pil kecil di sebelahnya.
- Glass dipakai hemat, untuk 3 tingkat elevasi saja. Daftar panjang dan form hitung stok memakai permukaan solid.

---

## 1. Arah warna

### 1.1 Apakah jingga referensi cocok?

Cocok, dengan tiga syarat.

**Alasan memakai jingga:**
- Pemilik proyek menyukainya (referensi `ref_user_01_glass_orange.webp`), dan jingga dekat dengan dunia F&B: kopi susu, gula aren, api dapur. Ini alasan *asosiasi budaya dan selera*, **bukan** bukti ilmiah (lihat §1.3).
- Jingga berbeda dari hampir semua aplikasi kasir yang memakai biru atau merah. Ini alasan diferensiasi, bukan psikologi.

**Masalahnya:**
1. Hue jingga (±23°) dekat dengan kuning status (±40–45°) dan merah status (±0–10°). Kalau jingga dipakai di mana-mana, pengguna tidak bisa membedakan "ini tombol" dari "ini peringatan".
2. Putih di atas jingga terang gagal kontras untuk teks. Hasil hitung: putih di atas `#E8650F` = **3,33:1**, di atas `#F2711C` = **2,94:1**. Keduanya di bawah 4,5:1 untuk teks normal.
3. Jingga yang terlalu jenuh di layar penuh angka uang bisa terasa "alarm".

**Solusinya:**
1. **Aturan peran:** jingga = *aksi/posisi*, tidak pernah *status/data*. Jingga ada di tab aktif, tombol utama, chip terpilih, cincin progres hitung stok, dan fokus input. Jingga tidak dipakai di angka Rp, label status, atau batang "bocor".
2. **Hue status dijauhkan:** "cek" memakai merah mawar (hue ±350°, condong ke magenta), bukan merah-jingga. Jarak hue-nya ke aksen sekitar 33°, ditambah beda terang-gelap. "Perhatikan" memakai oker/kuning mustard (hue ±40–45°). Ia tidak pernah muncul sebagai isi solid besar; hanya pil bertint pucat dengan teks oker tua. Bentuknya berbeda dari tombol jingga yang solid.
3. **Teks di atas jingga = tinta gelap**, bukan putih: `#1C1916` di atas `#E8650F` = **5,25:1** (lolos AA). Putih hanya untuk **ikon** di atas jingga (3,33:1 ≥ 3:1 untuk komponen non-teks, WCAG 1.4.11).
4. Jingga hanya menempati sekitar 5–10% luas layar. Ini mengikuti pola referensi, di mana jingga hanya muncul di beberapa titik.

### 1.2 Alternatif yang ditolak: "Teal Tinta" (aksen hijau kebiruan tua #1F6F6B)

Alasan alternatif ini dipertimbangkan: biru dan hijau kebiruan sering diasosiasikan dengan kepercayaan dan kualitas. Salah satu sumber yang dikutip Elliot (2015) menyebut biru pada logo atau situs dikaitkan dengan persepsi kualitas dan dapat dipercaya. Alasan ditolak:
- **Bentrok dengan "aman" hijau.** Status aman yang paling intuitif adalah hijau. Aksen teal akan menempel ke makna "aman", sehingga tombol terlihat seperti status.
- **Generik.** Biru/teal adalah warna default aplikasi finansial dan kasir. Kloply justru perlu berbeda di Play Store.
- **Bertentangan dengan selera pemilik proyek**, tanpa bukti ilmiah kuat yang cukup untuk mengalahkannya (lihat §1.3).
- Gradien ungu-biru (seperti contoh Dribbble "Finora" yang dibuka, §8) **ditolak lebih awal** karena persis pola "AI slop" di brief.

### 1.3 Psikologi warna: apa yang terbukti, apa yang folklore

| Klaim | Status bukti | Sumber | Dipakai di Kloply? |
|---|---|---|---|
| Literatur psikologi warna masih "nascent" (tahap awal), banyak studi sampel kecil, dan efeknya mungkin dilebih-lebihkan | **Kuat (tinjauan ahli)** | Elliot & Maier 2014, *Annual Review of Psychology*; Elliot 2015, *Frontiers in Psychology* | Ya, sebagai rem: klaim warna di dokumen ini dibuat sederhana |
| Merah dalam konteks prestasi dikaitkan dengan motivasi menghindar dan kehati-hatian; ada studi yang tidak menemukan efek | **Sedang, campuran** | Elliot 2015 (merangkum Elliot dkk. 2007 dan studi yang gagal replikasi) | Ya: merah tidak dipakai sebagai warna dominan layar angka |
| Kerugian finansial yang ditampilkan merah menurunkan pengambilan risiko investor (±20% dalam studi mereka), dan efeknya melemah di budaya yang tidak memakai merah untuk rugi | **Sedang (beberapa eksperimen, satu kelompok peneliti)** | Bazley, Cronqvist & Mormann, "In the Red", *Management Science* (SMU) | Ya: merah memberi efek "takut". Karena itu angka Bahan hilang **tidak** merah, agar pemilik tidak panik dan tetap berani bertindak |
| Latar merah (vs biru/abu) mengubah kesediaan membayar lewat arousal dan agresi: naik di lelang, turun di negosiasi | **Sedang (lab + data eBay)** | Bagchi & Cheema 2013, *Journal of Consumer Research* 39(5) | Ya, sebagai alasan tambahan menghindari latar merah luas |
| Warna merah atau jingga di UI "meningkatkan nafsu makan" | **Folklore untuk UI.** Bukti yang ada menyangkut warna *makanan itu sendiri* (Spence 2015), dan ada studi yang justru menemukan piring merah *mengurangi* asupan (Genschow dkk. 2012, dikutip Elliot 2015) | Spence 2015, *Flavour* 4:21 | Tidak dipakai sebagai alasan |
| Biru atau hijau "menenangkan" | **Folklore / tidak didukung** oleh tinjauan Elliot 2015. Cahaya biru malah dikaitkan dengan kewaspadaan | Elliot 2015 | Tidak dipakai sebagai alasan. Netral hangat dipilih karena alasan keterbacaan dan "tidak alarm", bukan klaim menenangkan |
| Hijau = aman, kuning = hati-hati, merah = bahaya | **Konvensi budaya yang dipelajari** (lampu lalu lintas, rambu), bukan efek bawaan warna | — | Ya, tetapi selalu dengan ikon + kata, karena sekitar 1 dari 12 pria buta warna merah-hijau (angka umum, belum dicek ulang di sini) |

Kesimpulan psikologis yang dipakai: **suasana tenang dibentuk oleh netral yang lega, angka tinta (bukan merah), dan bahasa yang tidak menuduh.** Warna hanya pendukung. Klaim "warna X membuat orang merasa Y" tidak dipakai sebagai dasar keputusan.

---

## 2. Token warna

Nama token netral platform (`kategori.peran.varian`). Nilai alpha ditulis sebagai persen.

### 2.1 Mode terang

**Latar dan ambient**

| Token | Nilai | Catatan |
|---|---|---|
| `bg.base` | `#F3F1ED` | Batu hangat. Lebih hangat dari referensi (#EEF0F3) agar cocok dengan F&B dan tidak dingin |
| **Latar (berlaku sejak 23 Des 2026)** | `#F8F5EC` | Krem dengan cahaya jingga kecil di tepi; lihat `00_aturan_tertinggi_uiux.md` butir 35. Baris blob di bawah ini tidak dipakai lagi |
| `bg.blob.warm` | `#F4C7A1` @ 55% | Blob aprikot pucat, satu di kanan atas |
| `bg.blob.cool` | `#C8D1CC` @ 55% | Blob sage keabuan, satu di kiri bawah. Menggantikan lavender referensi agar tidak condong ke ungu |
| Aturan blob | Maksimal 2 blob per layar, diameter 60–90% lebar layar, blur bawaan gambar (bukan realtime) | Blob dirender sebagai **gambar statis atau radial gradient**, bukan objek yang di-blur tiap frame. Teks **tidak boleh** jatuh langsung di atas blob tanpa kaca (`text.tertiary` di atas blob = 4,15:1, gagal) |
| `bg.noise` | Tekstur noise monokrom 2–3% opacity, tile 128 px | Mencegah banding gradien di layar murah dan memberi kesan "material" |

**Kaca (glass)**

| Token | Isi | Blur (API 31+) | Border | Shadow |
|---|---|---|---|---|
| `glass.1` (kartu) | `#FFFFFF` @ 60% | 20 dp | 1 dp `#FFFFFF` @ 70% (atas-kiri) → @ 30% (bawah-kanan) | `0 4 16` `#2B2118` @ 6% |
| `glass.2` (nav, header lengket) | `#FFFFFF` @ 72% | 24 dp | 1 dp `#FFFFFF` @ 80% | `0 8 24` `#2B2118` @ 8% |
| `glass.3` (sheet, dialog) | `#FFFFFF` @ 84% | 32 dp | 1 dp `#FFFFFF` @ 90% | `0 -8 32` `#2B2118` @ 10% |
| `glass.fallback.*` | Solid `#FBFAF8` (L1), `#FDFCFB` (L2), `#FFFFFF` (L3) | — | sama | sama |

Shadow berwarna coklat tinta (`#2B2118`), bukan hitam murni, agar menyatu dengan latar hangat.

**Teks dan garis**

| Token | Nilai | Kontras terburuk (di atas kaca L1, di atas blob terburuk) |
|---|---|---|
| `text.primary` | `#1C1916` | 15,59:1 |
| `text.secondary` | `#5A534B` | 6,75:1 |
| `text.tertiary` | `#6F675E` | 4,95:1 (hanya teks ≥ 12 sp, tidak untuk angka penting) |
| `text.accent` | `#9A3D06` | 6,12:1 di bg; 5,60:1 di atas tint aksen |
| `line.divider` | `#E4E0DA` | dekoratif, tidak wajib 3:1 |
| `line.input` | `#8C847A` | 3,27:1 vs bg; 3,69:1 vs putih (lolos 1.4.11) |

**Aksen**

| Token | Nilai | Pemakaian |
|---|---|---|
| `accent.fill` | `#E8650F` | Tombol utama, lingkaran tab aktif, chip terpilih solid |
| `accent.on` (teks) | `#1C1916` | Teks di atas `accent.fill`: 5,25:1 |
| `accent.on` (ikon) | `#FFFFFF` | Ikon di atas `accent.fill`: 3,33:1 (≥ 3:1 non-teks) |
| `accent.graphic` | `#D95A0A` | Cincin progres, garis fokus, indikator: 3,44:1 vs bg |
| `accent.tint` | `#FCE3D2` | Latar chip terpilih lembut; teks di atasnya `text.accent` (5,60:1) |

**Status** (selalu pil: ikon bentuk + kata + warna)

| Status | Ikon bentuk | Teks/ikon | Latar pil | Kontras teks di pil | Teks di bg |
|---|---|---|---|---|---|
| Aman | Lingkaran berisi centang ● ✓ | `#16704D` | `#DDF1E7` | 5,15:1 | `#1A7A55` = 4,70:1 |
| Perhatikan | Segitiga tumpul berisi titik ▲ | `#7A4F00` | `#FBEBC4` | 6,04:1 | 6,32:1 |
| Cek | Belah ketupat berisi tanda seru ◆ | `#A3253C` | `#FADDE2` | 5,72:1 | `#B42A44` = 5,55:1 |

Tiga bentuk berbeda (lingkaran, segitiga, belah ketupat) agar status tetap terbaca dalam grayscale dan oleh pengguna buta warna. Kata ("Aman", "Perhatikan", "Cek dulu") selalu ditulis. Merah "cek" tidak pernah dipakai sebagai isi solid besar: maksimal pil dan garis tepi kiri 3 dp di kartu bahan.

**Grafik (kategorikal 5 warna, mode terang)**

| # | Nama | HEX | vs bg | Catatan |
|---|---|---|---|---|
| 1 | Jingga bakar | `#D9600F` | 3,31:1 | Hanya untuk seri "sebenarnya" / fokus |
| 2 | Biru tinta | `#3D5A80` | 6,26:1 | Seri "seharusnya" |
| 3 | Plum redup | `#8E5572` | 5,04:1 | |
| 4 | Pasir | `#A07A3E` | 3,48:1 | |
| 5 | Teal kelabu | `#3F7A80` | 4,32:1 | |

Semua ≥ 3:1 terhadap latar (WCAG 1.4.11). Warna status **tidak** dipakai di palet grafik. Grafik batang Beranda ("seharusnya vs sebenarnya vs tercatat buang") memakai biru tinta, jingga bakar, dan pola arsir diagonal abu `#8C847A` untuk "terbuang", sehingga terbaca tanpa warna.

### 2.2 Mode gelap

Mode gelap memakai **coklat-hitam hangat**, bukan hitam murni atau biru-navy. Ini penting untuk hitung stok malam di gudang redup: kontras tinggi tanpa silau.

| Token | Nilai | Catatan |
|---|---|---|
| `bg.base` | `#13110F` | |
| `bg.blob.warm` | `#6B2E0E` @ 30% | Bara redup |
| `bg.blob.cool` | `#14403A` @ 30% | Hijau botol redup |
| `glass.1` | tint `#24201C` @ 60% + putih 4% | Blur 20 dp. Komposit terburuk ≈ `#312720` |
| `glass.2` | tint `#2A2521` @ 70% + putih 5% | Blur 24 dp. ≈ `#362D27` |
| `glass.3` | tint `#2F2A25` @ 82% + putih 6% | Blur 32 dp. ≈ `#3B342E` |
| `glass.fallback` | `#201D1A` / `#26221E` / `#2C2723` | |
| Border kaca | `#FFFFFF` @ 10% (atas) → @ 4% | |
| Shadow | `#000000` @ 35%, `0 8 24` | Di gelap, shadow hampir tak terlihat; elevasi dibaca dari tint yang makin terang (mirip tonal elevation M3) |
| `text.primary` | `#F5F2ED` | 10,96:1 di L3 (terburuk) |
| `text.secondary` | `#BDB5AB` | 6,04:1 di L3 |
| `text.tertiary` | `#A89F94` | 4,69:1 di L3 |
| `line.input` | `#7A7268` | 3,54:1 vs fallback |
| `accent.fill` | `#FF8A3D` | Teks di atasnya `#1A1410` = 7,78:1 |
| `accent.text` | `#FF8A3D` | 5,22:1 di L3 |
| `accent.tint` | `#4A2A16`, teks `#FFB07A` | 7,19:1 |
| Aman | teks `#7FDCAE` di pil `#173A2C` | 7,60:1 (warna garis/ikon `#4CC38A`) |
| Perhatikan | teks `#F4CF6E` di pil `#3D3115` | 8,49:1 |
| Cek | teks `#FF9EAB` di pil `#45202A` | 7,19:1 |
| Grafik | `#FF8A3D`, `#86A8D8`, `#D08DB0`, `#D9B36E`, `#6FB7BC` | 6,9–9,5:1 vs bg |

Catatan hasil hitung: versi pertama kaca gelap (putih 7–14% tanpa tint, blob 45%) **gagal**. `text.tertiary #9A9187` hanya 3,18:1 di atas kaca yang menimpa blob bara. Itulah sebabnya kaca gelap wajib punya tint coklat-hitam, blob gelap dibatasi 30%, dan teks tersier gelap dinaikkan ke `#A89F94`.

### 2.3 Mode tema

- **Bawaan terang**, dan pilihan pengguna diingat: yang memilih gelap tetap gelap saat aplikasi dibuka lagi. Satu sakelar "Mode gelap" di Lainnya; tidak ada "Ikuti HP". Permintaan pemilik, 24 Des 2026, menggantikan bawaan mengikuti sistem.
- Fakta yang bertentangan: HIG Dark Mode menyarankan tidak membuat pilihan sendiri di aplikasi, karena pengguna harus mengatur dua tempat. Instruksi pemilik yang dipakai.
- Layar pembuka dan warna bilah sistem ikut pilihan ini, bukan mode HP.
- **Tidak memakai dynamic color (Material You)** untuk aksen, agar status dan aksen tidak bergeser mengikuti wallpaper dan bentrok.

### 2.4 Hubungan dengan Material 3

Token ini bisa dipetakan ke `ColorScheme` M3:
- `primary` = `accent.fill`, `onPrimary` = `accent.on`.
- `surface` / `surfaceContainerLow…High` = fallback L1–L3.
- `error` = cek.

Di mode gelap, M3 merepresentasikan elevasi lewat "tonal color overlays" (developer.android.com, Material Design 3 in Compose). Kloply meniru prinsip itu dengan tint hangat, bukan overlay primary, agar kaca gelap tidak menjadi jingga.

### 2.5 Peta pemakaian per layar (agar jingga tetap hemat)

| Layar | Elemen jingga | Elemen status |
|---|---|---|
| Beranda | Tab aktif, tombol "Kirim ke WA" | Pil status di kartu angka; pil per bahan di 3 bahan teratas |
| Hitung | Tab aktif, tombol "Mulai hitung", cincin progres | Tidak ada (status hanya muncul setelah hitung selesai) |
| Catat | Tab aktif, tombol simpan | Badge "Perlu dicocokkan" memakai oker, bukan jingga |
| Menu | Tab aktif, chip filter terpilih | Label Rapor Menu memakai ikon + teks netral, bukan warna status (Rapor Menu bukan peringatan) |

### 2.6 Metode hitung kontras

Rumus WCAG 2.x (W3C, Understanding SC 1.4.3):
- Kanal sRGB 8-bit → `c = v/255`. Jika `c ≤ 0,04045` maka `c/12,92`, selain itu `((c+0,055)/1,055)^2,4`.
- Luminans relatif `L = 0,2126 R + 0,7152 G + 0,0722 B`.
- Rasio `(L_terang + 0,05) / (L_gelap + 0,05)`, tidak dibulatkan ke atas (4,499 gagal).

Contoh hitung `text.primary #1C1916` di atas `bg.base #F3F1ED`:
- `L(#F3F1ED)` = 0,8808 dan `L(#1C1916)` ≈ 0,0100.
- Rasio = (0,8808 + 0,05) / (0,0100 + 0,05) ≈ **15,5:1**.

**Kaca dihitung sebagai skenario terburuk**, bukan di atas latar polos:
1. Blob dicampur ke bg dengan alpha-nya. Contoh: sage 55% di atas `#F3F1ED` → `#DBDFDB`, komposit yang paling gelap.
2. Isi kaca dicampur di atasnya (putih 60% → `#F1F2F1`).
3. Teks diuji terhadap komposit tersebut.

Blur tidak mengubah rata-rata warna area, sehingga komposit rata-rata ini mendekati kondisi nyata. Kondisi lokal terburuk tetap harus diuji di perangkat dengan Accessibility Scanner.

Perhitungan dijalankan dengan skrip PowerShell. Lokasinya di scratchpad sesi, bukan bagian proyek; rumusnya persis seperti di atas.

---

## 3. Aturan glass

### 3.1 Tiga tingkat elevasi

| Tingkat | Dipakai untuk | Isi | Blur |
|---|---|---|---|
| **L1: kartu** | Kartu angka Beranda, kartu status bahan, kartu ringkasan hasil hitung, kartu Rapor Menu | 60% | 20 dp |
| **L2: kontrol mengambang** | Bottom nav pil, header lengket saat menggulir, tombol mengambang | 72% | 24 dp |
| **L3: lapisan modal** | Sheet bawah, dialog konfirmasi, menu tindakan | 84% | 32 dp + scrim latar `#13110F` @ 24% |

Aturannya:
- **Tidak ada kaca di atas kaca.** Sheet L3 menutup kartu L1, tetapi isi sheet adalah permukaan solid. Pedoman Figma Resource Library menyebut "avoid stacking glass on glass".
- **Maksimal 3 area blur realtime aktif per layar** (nav + 1–2 kartu atas). Kartu lain memakai kaca palsu (§3.3) meski perangkatnya mampu.

### 3.2 Di mana kaca TIDAK dipakai

> **Pembaruan 23 Des 2026:** kepekatan kaca dan cahaya latar mengikuti `00_aturan_tertinggi_uiux.md` butir 49. Susunan kartu bahan di §6.5 mengikuti butir 48.

> **Pembaruan pemilik, 20 Des 2026:** kartu dan wadah di lapisan konten (kartu Beranda, kartu bahan, daftar dalam kartu) **memakai kaca**, bukan datar. Kaca ini berupa putih tembus pandang (terang ±56%, daftar ±70%), garis sorot 1 dp, bayangan lembut, dan blob lembut di latar. Di tingkat Penuh ditambah blur sungguhan 20 dp; di Hemat lebih pekat (±84–90%) tanpa blur. Nav dan sheet tetap kaca paling kuat (HIG Materials: kaca terkuat untuk lapisan kontrol). Tabel di bawah tetap berlaku untuk **input, layar Hitung aktif, dan pesan error**, yang tetap solid. Untuk daftar panjang, isinya diletakkan di dalam wadah kaca yang lebih pekat, bukan langsung di latar. Kontras AA sudah dicek terang/gelap × Penuh/Hemat dengan latar blob terburuk. Rujukan: `00_aturan_tertinggi_uiux.md` §3.

| Area | Permukaan | Alasan |
|---|---|---|
| Daftar panjang (daftar bahan, riwayat, transaksi impor) | Solid `surface` + pemisah tipis | Keterbacaan: NN/g menyebut teks di atas latar transparan berubah-ubah tergantung apa di belakangnya. Performa: blur di setiap baris `LazyColumn`/`ListView` saat menggulir mahal. Dokumentasi Flutter menyebut BackdropFilter "relatively expensive, especially if the filter is non-local, such as a blur" |
| Form hitung stok (layar Hitung aktif) | Solid L1 fallback, kontras dinaikkan | Tangan basah, lampu redup, fokus angka. Tidak boleh ada latar bergerak di belakang angka. Hemat baterai saat hitung 10 menit |
| Tabel resep, takaran, dan rumus yang bisa diketuk | Solid | Data padat. Figma Resource Library menyarankan glass untuk metrik utama dan permukaan solid untuk tabel data padat |
| Input teks/angka | Solid putih (terang) / `#2C2723` (gelap) dengan `line.input` | Batas input wajib 3:1 (1.4.11) dan tidak boleh tergantung latar |
| Layar impor file dan error | Solid | Pesan penting tidak boleh kalah oleh efek |

### 3.3 Fallback non-blur (kaca palsu)

Kapan blur realtime **dimatikan** dan diganti kaca palsu:
1. API < 31. `RenderEffect` baru ada sejak API 31, dan `Modifier.blur` Compose diabaikan di bawah Android 12.
2. Mode hemat baterai aktif (`PowerManager.isPowerSaveMode`). Dokumentasi AOSP menyebut sistem bisa mematikan blur jendela saat battery saving.
3. RAM ≤ 3 GB (`ActivityManager.isLowRamDevice` atau total RAM) atau benchmark startup menunjukkan frame > 16 ms.
4. Pengguna memilih "Kurangi efek transparan" di Pengaturan Kloply. Android tidak punya setelan sistem setara "Reduce Transparency" di iOS, jadi Kloply menyediakannya sendiri. NN/g menganjurkan alternatif warna solid bagi pengguna yang mengurangi transparansi.
5. "Hapus animasi" sistem aktif (`ANIMATOR_DURATION_SCALE = 0`). Ini sinyal pengguna ingin antarmuka sederhana.

Resep kaca palsu (tampilan hampir sama, biaya ≈ nol):
- Isi solid fallback (L1 `#FBFAF8` / gelap `#201D1A`) pada 94–100%.
- Gradien linear sangat halus dari kiri-atas ke kanan-bawah: putih +3% → 0%. Memberi kesan cahaya.
- Border 1 dp gradasi putih yang sama dengan versi blur.
- Noise 2% yang sama dengan latar.
- Blob tetap terlihat **di luar** kartu, karena blob hanya gambar statis.

Catatan implementasi:
- **Jetpack Compose:** pakai Haze (Chris Banes, mendukung Android API 24+). Menurut dokumentasi platform Haze:
  - Di Android 11 ke bawah, blur mati secara bawaan dan diganti scrim transparan. Disarankan memberi tint sebagai `fallbackColorEffect`.
  - Di API 31 ada biaya redraw ekstra, jadi lakukan profiling.
  - Di API 33+ semua fitur didukung.

  Jangan memakai jalur RenderScript eksperimental.
- **Flutter:** `BackdropFilter` + `ClipRRect` yang memotong tepat ke bentuk kartu. Gabungkan beberapa filter dengan `BackdropGroup` + `BackdropFilter.grouped` bila setelannya identik dan tidak bertumpuk (dokumentasi API Flutter). Fallback ditentukan di level tema lewat flag `glassMode = real | faux`.
- **Kedua platform:** blob tidak pernah di-blur realtime. Gunakan PNG/WebP pra-blur atau `RadialGradient`.

---

## 4. Tipografi

### 4.1 Pilihan font

> **Pembaruan pemilik, 20 Des 2026:** font diganti ke **sans serif modern**. Font utama sekarang **Inter** (baris kedua tabel). Inter sudah punya `tnum` terverifikasi dan sumbu `opsz`, jadi tidak perlu font cadangan untuk angka. Pilihan Inter sendiri: [D] (perlu disetujui pemilik). Plus Jakarta Sans tidak dipakai lagi. Gerbang verifikasi di bawah tetap berlaku, tetapi untuk file Inter yang dibundel.

| Font | Lisensi | Angka tabular | Catatan | Keputusan |
|---|---|---|---|---|
| **Plus Jakarta Sans** | SIL OFL 1.1 | Changelog v2.600: "Adding Tabular Figures (.tf)" | Dibuat Gumpita Rahayu (Tokotype) untuk branding "City of Collaboration" Pemprov DKI Jakarta (2020). Geometris-humanis, mirip nuansa referensi, ramah huruf Indonesia (banyak "ng", "ny", kata panjang). Variable `wght` | **Dipilih** |
| Inter | SIL OFL 1.1 | `tnum` terverifikasi, plus `zero`, `ss01` (open digits), sumbu `opsz` | Sangat terbaca, tetapi menjadi font default banyak produk sehingga kurang berkarakter | **Cadangan**, khusus angka bila tnum Plus Jakarta Sans gagal diverifikasi |
| Manrope | OFL (tidak diverifikasi detail di riset ini) | Tidak diverifikasi | — | Tidak dipilih: tidak ada keunggulan terverifikasi atas Plus Jakarta Sans |
| Geist | OFL (tidak diverifikasi detail di riset ini) | Tidak diverifikasi | Nuansa "developer tool" Vercel | Tidak dipilih: karakternya teknis, kurang hangat untuk F&B |

**Gerbang verifikasi sebelum UI dibangun:** buka file font Plus Jakarta Sans yang akan dibundel (Google Fonts atau rilis GitHub ≥ v2.600). Pastikan fitur GSUB `tnum` aktif (uji: "1.111.111" dan "8.888.888" harus sama lebar). Bila gagal, pakai Inter hanya untuk gaya angka (`num.*`). Satu keluarga variable menjaga ukuran APK.

### 4.2 Skala tipe (sp, ikut font scaling sistem)

> **Diganti 23 Des 2026:** ukuran, bobot, dan jarak yang berlaku ada di `00_aturan_tertinggi_uiux.md` butir 46. Isi di bawah tinggal sebagai latar belakang.

| Gaya | Ukuran / tinggi baris | Berat | Pakai |
|---|---|---|---|
| `num.hero` | 44/48 | Bold 700, `tnum` | Angka "Bahan hilang minggu ini" |
| `num.large` | 32/38 | SemiBold 600, `tnum` | Angka kartu ringkas, angka input hitung |
| `num.inline` | 16/24 | SemiBold 600, `tnum` | Rp dalam baris daftar |
| `title.screen` | 24/32 | SemiBold 600 | Judul layar |
| `title.card` | 18/24 | SemiBold 600 | Judul kartu, nama bahan di kartu status |
| `body` | 16/24 | Regular 400 | Isi utama |
| `body.small` | 14/20 | Regular 400 | Penjelasan, kemungkinan penyebab |
| `label` | 14/20 | Medium 500 | Tombol, chip, tab |
| `caption` | 12/16 | Medium 500 | Label kecil abu. **Batas bawah**: tidak ada teks < 12 sp |

Aturan:
- Teks di atas kaca minimal Medium 500 untuk ≤ 14 sp, karena font tipis kehilangan definisi di atas frosted (Figma Resource Library).
- Layout diuji pada font scale **200%**. Android 14 memakai font scaling non-linear sampai 200%; klaim ini belum dicek ulang di riset ini, tetapi wajib diuji. Label tidak dipotong; baris boleh membungkus jadi 2 baris. Tab nav tetap 1 baris (label pendek: Beranda, Hitung, Catat, Menu).
- Bahasa Indonesia ±20–30% lebih panjang dari Inggris (estimasi umum, bukan hasil ukur). Tombol memakai lebar fleksibel, bukan lebar tetap.

### 4.3 Angka Rp dan satuan

- Format: `Rp1.240.000` (titik ribuan, tanpa spasi setelah Rp, tanpa ",00"). Desimal hanya untuk satuan stok: `1,5 kg`.
- Di angka hero, "Rp" ditulis **55% ukuran angka**, Medium, `text.secondary`, sejajar baseline. Angkanya Bold `text.primary`. Contoh: <sub>Rp</sub>**1.240.000**.
- Satuan atau keterangan setelah angka mengikuti pola referensi ("1,250 /2,200kcal"): `12 kg` → angka `num.large`, "kg" `body.small` `text.secondary`. Pembanding ditulis "dari 15 kg".
- Angka **selalu `tnum`** di mana pun angka bisa berubah atau disejajarkan (daftar, counter, animasi hitung naik). Ini mencegah lebar angka "bergoyang" saat beranimasi.
- Angka besar di atas 1 miliar disingkat hanya di grafik (`1,2 M`). Di kartu tetap ditulis penuh.
- Negatif atau selisih ditulis dengan kata, bukan tanda merah: "kurang 9 potong", "lebih 0,4 kg". Tanda minus "−" (U+2212, bukan hyphen) hanya di tabel rumus.

---

## 5. Bentuk dan ruang

> **Diganti 23 Des 2026:** ukuran, bobot, dan jarak yang berlaku ada di `00_aturan_tertinggi_uiux.md` butir 46. Isi di bawah tinggal sebagai latar belakang.

| Hal | Nilai |
|---|---|
| Grid dasar | 4 dp. Semua spacing kelipatan 4; komponen utama kelipatan 8 |
| Spacing | `4, 8, 12, 16, 20, 24, 32, 40, 48` |
| Margin layar | 16 dp (layar ≥ 400 dp: 20 dp) |
| Jarak antar kartu | 12 dp |
| **Kerapatan** (keputusan pemilik, 20 Des 2026: "jangan terlalu renggang") [K] | Jarak antar blok di dalam layar **8–16 dp**; 24 dp hanya untuk memisahkan kelompok besar. Judul bagian: 20 dp di atas, 8 dp di bawah. Kepala layar: 8 dp ke konten pertama. Padding atas layar 36 dp (termasuk status bar), padding bawah layar bernav 104 dp. Jarak di dalam kartu: 4–12 dp. Ruang kosong besar hanya boleh di layar dengan satu tugas (pembuka, perkenalan, hitung) |
| Padding kartu | 16 dp (kartu hero 20 dp) |
| Radius | `xs 8` (input kecil, badge) · `sm 12` (baris daftar dalam kartu) · `md 16` (tombol, input) · `lg 24` (kartu, sesuai referensi) · `xl 28` (sheet atas) · `full` (pil: chip, nav, status) |
| Radius bersarang | radius dalam = radius luar − padding (kartu 24 dengan padding 12 → elemen dalam 12) |
| **Semua sudut halus** (keputusan pemilik, 20 Des 2026) [K] | Tidak ada sudut tajam yang terlihat, sekecil apa pun. Bilah progres: tinggi 6 dp, radius penuh di **jalur dan isinya** (ujung isi ikut membulat, tidak terpotong lurus). Batang grafik: radius 4 dp. Garis tepi status kartu: radius penuh. Pemisah bilah (mis. "sudah jelas / belum jelas"): tiap potongan radius penuh. Garis dan ikon: ujung (`cap`) dan sambungan (`join`) membulat. Satu-satunya pengecualian: garis pemisah 1 dp dan garis bantu grafik |
| Ukuran sentuh | **Minimal 48×48 dp** (Android accessibility guideline). Tombol −/+ di layar Hitung **56 dp**, karena tangan basah dan sibuk |
| Jarak antar target | ≥ 8 dp |
| Ikon | **Phosphor Icons** (MIT, ±1.248 ikon, 6 bobot, ada library Flutter resmi; Compose via port komunitas atau ekspor SVG → ImageVector). Bobot **Regular** untuk UI, **Fill** hanya untuk tab aktif. Ukuran 24 dp (nav, tombol), 20 dp (dalam baris), 16 dp (dalam pil) |
| Alternatif ikon | Lucide (ISC). Garisnya serupa, tetapi tidak ada paket Flutter/Compose resmi di README-nya, jadi tidak dipilih |

Gaya ikon: garis membulat, sudut bulat, **tanpa** ikon 3D, emoji, atau ikon berwarna-warni. Ikon status (lingkaran/segitiga/belah ketupat) digambar khusus agar konsisten.

---

## 6. Komponen inti

### 6.1 Bottom nav pil mengambang (4 tab)

> **Pembaruan pemilik, 20 Des 2026:**
> - Navbar berisi **5 tab ikon saja**, tinggi 56 dp, memakai ikon Phosphor.
> - Tab kelima "Lainnya" berisi akun, langganan, dan pengaturan.
> - Ukuran dan isi di bawah ini diganti oleh `00_aturan_tertinggi_uiux.md` §3 butir 21–25 (skala sudut, tombol kanan, bobot huruf, navbar, ikon).

- **Tata letak:**
  - Pil `glass.2`, tinggi 64 dp, radius penuh.
  - Jarak 16 dp dari tepi kiri, kanan, dan bawah, di atas area gesture sistem (`WindowInsets.navigationBars`).
  - Lebar = layar − 32 dp.
- **Isi:** 4 item sama lebar, yaitu Beranda, Hitung, Catat, Menu. **Tanpa tombol tengah "sparkle/AI"** seperti referensi, karena Kloply tidak punya fitur AI di nav dan tombol sparkle adalah klise (§7).
- **Item aktif** (diubah atas keputusan pemilik, 20 Des 2026: lingkaran yang menonjol keluar pil dinilai tidak rapi) [K]:
  - Pil indikator **56×32 dp di dalam nav**, radius penuh, warna `accent.tint` (`#FCE3D2` / gelap `#4A2A16`). Indikator tidak boleh menyembul keluar dari pil nav, tidak memakai bayangan atau glow.
  - Ikon Fill 24 dp warna `text.accent`, tepat di tengah pil indikator (atas 12 dp). Posisi ikon **tidak melompat** saat tab aktif berganti; hanya pil indikator yang bergeser.
  - Label di bawahnya: `caption` 12 sp, `text.primary` SemiBold, satu baris (tidak boleh turun baris).
  - Posisi indikator dihitung dari lebar tab yang sebenarnya, sehingga tetap tepat di tengah tab pada semua lebar layar.
- **Item tidak aktif:** ikon Regular `text.secondary` + label `caption` `text.secondary`. Label **selalu tampil** (bukan ikon saja), demi pengguna awam.
- **Badge:** titik oker 8 dp untuk "Perlu dicocokkan" di tab Catat. Tidak memakai angka "+99" (pelajaran dari Majoo di `02_rancangan_produk.md`).
- **Saat menggulir ke bawah:** pil tetap tampil, tidak disembunyikan, karena pengguna awam bisa kehilangan navigasi. Konten diberi padding bawah 96 dp agar tidak tertutup.
- **Gerak:** lingkaran aktif berpindah dengan shared-element. Detail animasi di dokumen motion.

### 6.2 Kartu angka "Bahan hilang"

- Permukaan `glass.1`, radius 24, padding 20. Satu-satunya kartu hero di Beranda, lebar penuh.
- **Baris 1:** label `caption` `text.secondary` "Bahan hilang minggu ini" + rentang tanggal "9–15 Des".
- **Baris 2:**
  - Angka `num.hero` dengan Rp kecil.
  - Di kanan atas: pil status ("● Aman" / "▲ Perhatikan" / "◆ Cek dulu").
- **Baris 3:** `body.small`: "3,1% dari modal bahan · turun Rp180.000 dari minggu lalu". Rupiah dulu, baru persen, sesuai `00_konsep.md` §6. Arah naik/turun memakai panah kecil netral + kata, bukan warna.
- **Baris 4:** label keyakinan bila masa kalibrasi: ikon info + "Angka awal, makin akurat setelah 3 kali hitung".
- **Ketukan:** membuka rincian rumus (sheet L3).
- Cincin progres **tidak dipakai** di kartu ini. Bahan hilang bukan target yang harus "dipenuhi", jadi cincin akan menyesatkan.

### 6.3 Chip

- Tinggi 36 dp, area sentuh 48 dp (padding transparan), radius penuh, `label` 14 sp.
- **Tidak terpilih:** isi `glass.1` atau solid `surface`, border 1 dp `line.divider`, teks `text.secondary`.
- **Terpilih (filter):** `accent.tint` + teks `text.accent` + ikon centang 16 dp di kiri. Mengikuti pola referensi chip "Lunch ✓", dengan kontras yang lolos (5,60:1).
- **Chip pilihan cepat** (satuan, alasan terbuang): sama, tetapi tanpa ikon × hapus. Ikon × hanya untuk filter yang bisa dihapus.
- Jangan mengisi chip dengan warna status.

### 6.4 Baris daftar bahan

- **Permukaan solid** (bukan kaca), tinggi minimal 64 dp, padding horizontal 16.
- **Kiri:** ikon kategori bahan 20 dp di kotak `xs` 32 dp berlatar netral (bukan foto, bukan emoji).
- **Tengah:**
  - Nama bahan `body` SemiBold.
  - Di bawahnya `caption` `text.secondary`: "terakhir dihitung Sen, 12 kg".
- **Kanan:**
  - `num.inline` Rp selisih (bila ada).
  - Pil status ukuran kecil (tinggi 24, ikon 12 + kata).
  - Chevron 16 dp `text.tertiary`.
- **Pemisah:** garis 1 dp `line.divider` mulai dari kolom teks, tidak penuh.
- **Tahan teks panjang:** nama bahan maksimal 2 baris, lalu elipsis. Kolom kanan tidak boleh menyempit di bawah 88 dp.

### 6.5 Kartu status bahan (3 bahan bocor terbesar di Beranda)

- Permukaan `glass.1` (hanya 3 kartu, bukan daftar panjang), radius 24, padding 16.
- **Tanpa garis tepi berwarna** (keputusan pemilik, 20 Des 2026; menggantikan "garis 3 dp di tepi kiri" di v0.1). Garis vertikal berwarna di sisi kartu termasuk pola AI slop (§7 butir 16). Status cukup ditunjukkan pil berisi ikon bentuk + kata di kanan atas kartu, sehingga tetap ada penanda selain warna.
- **Isi:**
  - Nama bahan `title.card`.
  - Rp hilang `num.large`.
  - Kalimat ringkas `body.small`: "Seharusnya terpakai 8,2 kg · sebenarnya 9,1 kg".
  - "Kemungkinan: takaran lebih / terbuang tidak dicatat", dengan bahasa tidak menuduh.
- **Tindakan:** tombol sekunder kecil "Lihat kenapa".
- Urutan kartu = urutan Rp terbesar. **Tidak** diurutkan berdasarkan warna, agar merah tidak selalu di atas dan mendominasi.

### 6.6 Tombol

| Jenis | Tinggi | Isi | Teks | Pakai |
|---|---|---|---|---|
| Utama | 52 dp, radius 16 | `accent.fill` solid | `label` 16 sp SemiBold `accent.on` (tinta) | Satu per layar: "Mulai hitung", "Simpan", "Kirim ke WA" |
| Sekunder | 48 dp | `glass.1` atau solid + border 1 dp `line.input` | `text.primary` | "Lihat kenapa", "Bagikan link hitung" |
| Teks | 48 dp area sentuh | transparan | `text.accent` | Tindakan ringan, "Ubah" |
| Destruktif | sama dengan sekunder | border dan teks `#A3253C` | — | "Hapus catatan". Tidak pernah tombol merah solid |

Lebar tombol utama di layar Hitung dan form: penuh (margin 16). Tombol utama tidak pernah memakai gradien.

### 6.7 Sheet bawah

- `glass.3` + scrim. Radius atas 28. Handle 32×4 dp `text.tertiary` @ 40%.
- **Isi sheet solid** bila memuat daftar atau form (lihat §3.2), sehingga kaca hanya di tepi atas dan area judul.
- Tinggi awal mengikuti isi, maksimal 90% layar. Tombol tindakan menempel di bawah dengan latar solid.
- Tutup lewat geser bawah, tombol "Tutup" teks, atau tombol back sistem.

### 6.8 Input hitung (−/angka/+ dan ¼ ½ ¾)

Ini komponen terpenting untuk barista di gudang. Permukaannya **solid**, kontras maksimal.

- **Baris atas:** nama bahan `title.card` + satuan dapur ("kg", "botol", "pak") + petunjuk `caption` "Hitung yang ada di rak & kulkas".
- **Baris tengah:**
  - **[−]** 56 dp, lingkaran, border 1,5 dp `line.input`, ikon minus 24 dp.
  - **Angka** `num.large` 32 sp, tnum, rata tengah, lebar minimal 120 dp. Mengetuk angka membuka keypad numerik sistem (`inputType=numberDecimal`; koma desimal dari locale id-ID).
  - **[+]** 56 dp. Tekan lama mengulang dengan percepatan.
- **Baris pecahan:** 4 chip `¼` `½` `¾` `Utuh`, tinggi 44 dp, area sentuh 48. Mengetuk chip **menambah** pecahan ke angka (contoh: 3 + ½ = 3,5). Chip terakhir yang dipakai disorot `accent.tint`.
- **Umpan balik:**
  - Haptic ringan tiap ketukan −/+ (`HapticFeedbackConstants.KEYBOARD_TAP` / `HapticFeedback.selectionClick`).
  - Angka berganti dengan animasi gulir vertikal 120 ms, yang dimungkinkan oleh tnum.
- **Validasi:** nilai negatif tidak bisa dibuat. Bila angka jauh di luar kebiasaan (lebih dari 3× hitung sebelumnya), muncul teks oker di bawah: "Yakin 30 kg? Minggu lalu 9 kg." Tidak muncul dialog yang memblokir.
- **Hitung buta:** angka stok sistem **tidak ditampilkan** di komponen ini (sesuai mekanisme hitung buta).
- **Navigasi:** "Lanjut ›" besar di bawah layar ke bahan berikutnya, plus indikator "4 dari 12" dengan cincin progres `accent.graphic`.

### 6.8b Semua lebar ponsel: tidak ada yang meluber

Keputusan pemilik, 20 Des 2026 [K]. Setiap layar dan sheet wajib dicek visual pada lebar **320, 360, 390, 412, dan 430 dp**, dalam mode terang dan gelap, sebelum dianggap selesai.

- **Tidak ada yang keluar layar atau keluar wadah.** Satu-satunya pengecualian adalah baris chip yang memang digulir ke samping.
- **Teks panjang turun baris di antara kata,** tidak terpotong di tengah kata. Contoh salah: "Cappuccin-o", "Sebenarny-a". Bila tidak muat, ubah tata letaknya, bukan memotong katanya.
- **Angka Rp, satuan, label tombol, pil status, chip, label tab, dan segmen** tidak boleh turun baris.
- **Baris daftar:** nama boleh dua baris. Bila nama dan angka di kanan berebut tempat, angka pindah ke baris kedua (contoh: daftar Menu, "Rp20.000 · modal Rp9.405 (47%)").
- **Dua tombol berdampingan** hanya bila keduanya muat di 320 dp; bila tidak, ditumpuk.
- **Ukuran huruf:** skala tetap mengikuti §4.2. Tidak ada teks di bawah 12 sp. Pengecualian satu-satunya: teks segmen boleh turun ke 13 sp di layar ≤340 dp.
- **Grafik dan kuadran** menghitung posisi dari lebar wadah yang sebenarnya, bukan angka lebar tetap.
- Di aplikasi: uji juga dengan ukuran huruf sistem 130% (Android "Ukuran font"). Ini belum diuji di prototipe.

### 6.9 Layar perkenalan (onboarding)

Keputusan pemilik, 23 Des 2026 [K]: **satu layar**, menggantikan empat kartu (keputusan 20 Des 2026). Dasar: `riset/aset_visual.md` §2; uji NN/g pada 70 orang menunjukkan kartu tutorial tidak menaikkan keberhasilan (https://www.nngroup.com/articles/mobile-tutorials/, dibuka 23 Des 2026).

- Susunan: gambar → judul → satu kalimat (rata tengah, lebar maks. 320 dp) → tombol "Mulai" lebar penuh yang mengambang di bawah.
- Tanpa titik langkah, "n dari N", "Lewati", dan panah kembali.
- Pesan lain muncul di tempatnya: kasir di Setup, tanpa internet saat sinyal hilang, "per bahan, bukan per orang" di layar hasil dan link karyawan.

### 6.10 Gambar dan ilustrasi

Keputusan pemilik, 23 Des 2026 [K], menggantikan aturan vektor datar 20 Des 2026.

- **Gambar terpilih (pemilik, 24 Des 2026):** grafik dua garis di papan, `desain/gambar/hero-dua-garis.webp` (1024 px, transparan). Garis atas = yang benar-benar terpakai, garis bawah = yang seharusnya, penanda gelap = selisihnya. Gambar lama (`hero-dua-wadah-v2.webp`, `hero-dua-wadah-asli.webp`, `hero-baki-asli.webp`) disimpan sebagai cadangan.
- **Ukuran di layar perkenalan:** jarak kiri-kanan gambar 48 di dalam margin layar [D], lebarnya mengikuti sisa layar (butir 74 di `00_aturan_tertinggi_uiux.md`). Di layar pendek gambar mengecil lebih dulu supaya kalimat tidak tertutup tombol.
- **Satu gambar 3D halus** hanya untuk layar perkenalan dan feature graphic Google Play: benda dapur keramik matte, paling banyak tiga benda, cahaya lembut dari kiri atas, sudut sekitar 20°, satu titik jingga, latar transparan.
- **Penjelasan fitur memakai potongan UI asli** yang digambar kode, supaya ikut bahasa, mata uang, dan mode gelap. Datanya cocok dengan layar lain.
- **Layar kosong memakai ilustrasi kecil segaya** (pemilik, 23 Des 2026); daftarnya di `00_aturan_tertinggi_uiux.md` butir 57. Ini menggantikan "satu gambar saja" di atas dan "ikon garis" di §7 butir 4.
- **Tanpa ilustrasi** di paywall, error, izin, sukses, dan jenis usaha. Cukup ikon, kalimat, dan tombol.
- **Dilarang di dalam gambar:** teks, angka, mata uang, merek, orang, tangan, dan logo buatan generator.
- **Gambar hiasan** tidak dibacakan pembaca layar.
- **Format:** WebP dengan alpha, 280 dp (840 px), induk minimal 2048 px.
- **Gambar baru dipasang hanya bila lolos** `riset/aset_visual.md` §8, paling banyak tiga putaran. Sebelum itu, atau bila gagal, layar perkenalan memakai potongan UI asli.
- **Gerak:** muncul sekali, fade + naik 8 dp, 250 ms. Tanpa loop.

---

## 7. Daftar anti AI-slop untuk Kloply

1. **Tidak ada gradien ungu-biru**, termasuk sebagai blob, tombol, atau kartu premium. Kartu "Pro" memakai kaca biasa + aksen jingga tipis, **bukan** gradien holografis pastel seperti kartu "Upgrade to Premium" di referensi.
2. **Tidak ada tombol sparkle ✦ / "AI"** di nav atau di mana pun. Kloply tidak menjual AI; fiturnya rumus yang bisa diketuk.
3. **Tidak ada emoji di UI**: tidak di status, judul, maupun notifikasi. Ikon garis saja.
4. **Tidak ada ilustrasi 3D tempelan** (mengilap, mengambang, warna-warni, atau ditempel di samping UI; pengecualian satu gambar di §6.10), maskot mengambang, atau foto stok barista tersenyum. Empty state memakai ikon garis + kalimat jelas + tombol.
5. **Tidak ada glow/neon** di sekitar angka, tombol, atau grafik. Bayangan maksimal 10% opacity.
6. **Tidak ada kartu seragam tanpa hierarki.** Beranda punya satu kartu hero, lalu kartu sekunder yang lebih kecil. Tidak boleh grid 2×2 kartu yang sama besarnya.
7. **Tidak ada kaca di semua permukaan.** Daftar, form, dan tabel solid (§3.2).
8. **Tidak ada teks di atas blob tanpa kaca** dan tidak ada teks abu terang di kaca. Semua pasangan teks lolos AA (§2).
9. **Tidak ada merah sebagai warna dominan**: tidak ada angka hero merah, banner merah penuh, atau layar "ALERT".
10. **Tidak ada angka mentah tanpa konteks**, misalnya "Rp1.240.000" tanpa "minggu ini" atau tanpa perbandingan.
11. **Tidak ada animasi tanpa fungsi**: tidak ada blob yang berdenyut terus, shimmer di konten yang sudah dimuat, atau parallax di layar hitung. Shimmer hanya untuk skeleton saat memuat. Animasi dimatikan bila "Hapus animasi" sistem aktif.
12. **Tidak ada istilah Inggris** di UI ("Dashboard", "Insight", "Upgrade"). Pakai kosakata `00_konsep.md` §6.
13. **Tidak ada copywriting AI generik** ("Unlock insights", "Supercharge your café"). Kalimatnya kalimat dapur: "Gula aren kurang 1,2 kg minggu ini."
14. **Tidak ada huruf Inter/Roboto default tanpa diatur** dan tidak ada letter-spacing lebar di judul ala template.
15. **Tidak ada border gradien pelangi**, garis tepi berwarna-warni, atau ikon duotone warna-warni.
16. **Tidak ada garis vertikal berwarna di sisi kartu** (kiri maupun kanan), termasuk sebagai penanda status. Keputusan pemilik, 20 Des 2026. Status memakai pil ikon + kata.
17. **Tidak ada indikator atau tombol yang menyembul keluar dari wadahnya** (mis. lingkaran tab aktif yang naik melewati pil nav). Keputusan pemilik, 20 Des 2026.
18. **Tidak ada dark mode biru-navy** ala template fintech. Gelapnya coklat-hitam hangat.

---

## 8. Sumber (diakses 19 Des 2026)

**Pedoman resmi dan standar**
- W3C, *Understanding Success Criterion 1.4.3: Contrast (Minimum)*, WCAG 2.2. https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html (rumus luminans, ambang 4,5:1 / 3:1, definisi teks besar).
- Android Developers, *Make apps more accessible*. https://developer.android.com/guide/topics/ui/accessibility/apps (48×48 dp, kontras 4,5:1 / 3:1).
- Android Developers, *Material Design 3 in Compose*. https://developer.android.com/develop/ui/compose/designsystems/material3 (tonal elevation, color roles, type scale, dynamic color API 31+).
- Android Developers, *RenderEffect* reference. https://developer.android.com/reference/android/graphics/RenderEffect (API 31; createRuntimeShaderEffect API 33).
- Android Developers, *Customize an image: Blur*. https://developer.android.com/develop/ui/compose/graphics/images/customize (`Modifier.blur` hanya Android 12+, diabaikan di versi lama).
- Android Open Source Project, *Window blurs*. https://source.android.com/docs/core/display/window-blurs (blur mahal, bisa dimatikan saat battery saving, perlu UI fallback lebih opak).
- Flutter API, *BackdropFilter class*. https://api.flutter.dev/flutter/widgets/BackdropFilter-class.html (biaya blur, clip, BackdropGroup).
- Apple Newsroom, *Apple introduces a delightful and elegant new software design* (9 Jun 2025). https://www.apple.com/newsroom/2025/06/apple-introduces-a-delightful-and-elegant-new-software-design/ (Liquid Glass sebagai lapisan kontrol fungsional di atas konten).
- Catatan: halaman Apple HIG *Materials* (https://developer.apple.com/design/human-interface-guidelines/materials), *Adopting Liquid Glass*, dan m3.material.io *Elevation* dirender dengan JavaScript sehingga isinya **tidak terbaca** lewat fetch. Klaim di dokumen ini tidak bersandar pada isi halaman tersebut.

**Glassmorphism dan keterbacaan**
- Megan Brown, *Glassmorphism: Definition and Best Practices*, Nielsen Norman Group, 7 Jun 2024. https://www.nngroup.com/articles/glassmorphism/
- Figma, *Glassmorphism* (Resource Library). https://www.figma.com/resource-library/glassmorphism/ (tidak menumpuk kaca, data padat di solid, bobot medium/semibold).
- Kritik keterbacaan Liquid Glass (laporan pengguna, **bukan studi terkontrol**):
  - MacRumors, 17 Sep 2025, https://www.macrumors.com/2025/09/17/ios-26-liquid-glass-critiques/
  - Apple Developer Forums thread 811219, https://developer.apple.com/forums/thread/811219
  - TechRepublic tentang beta 3, https://www.techrepublic.com/article/news-apple-ios-26-beta-3-liquid-glass/

**Performa blur Android**
- Chris Banes, *Haze*. https://chrisbanes.github.io/haze/latest/ dan *Blur: Platforms* https://chrisbanes.github.io/haze/latest/blur/platforms/ (API 24+, scrim di ≤ API 30, biaya ekstra di API 31, penuh di API 33+).

**Psikologi warna**
- Elliot, A. J. & Maier, M. A. (2014). Color psychology: Effects of perceiving color on psychological functioning in humans. *Annual Review of Psychology* 65:95–120. https://pubmed.ncbi.nlm.nih.gov/23808916/
- Elliot, A. J. (2015). Color and psychological functioning: a review of theoretical and empirical work. *Frontiers in Psychology* 6:368. https://www.frontiersin.org/articles/10.3389/fpsyg.2015.00368/full
- Bagchi, R. & Cheema, A. (2013). The Effect of Red Background Color on Willingness-to-Pay. *Journal of Consumer Research* 39(5):947–960. https://vtechworks.lib.vt.edu/items/aec365cd-1a7f-4f17-96ff-4e04ea05b9b4
- Bazley, Cronqvist & Mormann, *In the Red: The Effects of Color on Investment Behavior*. https://scholar.smu.edu/business_marketing_research/28 dan ringkasan SMU https://www.smu.edu/cox/coxtoday-magazine/2020-12-09-visual-finance-101
- Spence, C. (2015). On the psychological impact of food colour. *Flavour* 4:21. https://flavourjournal.biomedcentral.com/articles/10.1186/s13411-015-0031-3 (hanya abstrak yang terbaca; dipakai untuk menunjukkan bahwa buktinya tentang warna makanan, bukan warna UI).

**Tipografi dan ikon**
- Tokotype, *Plus Jakarta Sans* (GitHub). https://github.com/tokotype/PlusJakartaSans
- Rasmus Andersson, *Inter*. https://rsms.me/inter/
- Phosphor Icons (GitHub homepage repo). https://github.com/phosphor-icons/homepage
- Lucide (GitHub). https://github.com/lucide-icons/lucide

**Karya Dribbble yang benar-benar dibuka (di browser, 19 Des 2026)**
- Hasil pencarian "glassmorphism app": https://dribbble.com/search/glassmorphism-app. Pola dominan: kaca gelap di atas foto atau gradien, banyak teks abu kecil kontras rendah.
- *Finora: Personal Finance App with a Dark Glassmorphism UI*, Sabur Rauf. https://dribbble.com/shots/27887062-Finora-Personal-Finance-App-with-a-Dark-Glassmorphism-UI
  - Contoh lokal dengan format "Rp18.750.000" dan angka besar. Format angkanya patut ditiru.
  - Navy + gradien biru-ungu adalah contoh yang **dihindari**.
- *Aerium: Smart Home Control Mobile App Glassmorphism UI Design*, LAIN UI/UX. https://dribbble.com/shots/27005176-Aerium-Smart-Home-Control-Mobile-App-Glassmorphism-UI-Design
  - Kaca di atas foto interior memberi hierarki angka besar ("22") yang baik.
  - Label kecil di atas kaca tampak berkontras rendah.
- *Food Delivery mobile App design: Glassmorphism UI Design*, Md Jasim Islam. https://dribbble.com/shots/26455545-Food-Delivery-mobile-App-design-Glassmorphism-UI-Design
  - Latar blob pastel hangat dan nav pil gelap.
  - Teks deskripsi sangat kecil, contoh yang tidak cocok untuk tangan sibuk di dapur.
- Behance (pencarian "glassmorphism app") menolak akses (HTTP 403) dan halaman shot Dribbble tidak terbaca lewat fetch teks. Mobbin butuh akun dan tidak dibuka.
