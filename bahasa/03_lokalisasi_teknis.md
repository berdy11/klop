# Kloply: lokalisasi teknis

Status: **v0.1, 19 Des 2026**. Platform belum diputuskan (Flutter atau Jetpack Compose, lihat desain/00_brief_desain). Aturan di sini berlaku untuk keduanya; contoh diberikan untuk `strings.xml` (Android) dan ARB (Flutter).

Label: **[S]** bersumber (kode sumber di 00_panduan_gaya §11), **[K]** keputusan Kloply.

---

## 1. Semua teks di resource

1. **Tidak ada string yang ditulis langsung di kode UI.** Termasuk label aksesibilitas (`contentDescription` / `semanticsLabel`), teks notifikasi, teks kartu WA, nama kanal notifikasi, dan teks yang dirender ke gambar. [S: AND-l10n "don't hardcode any strings"; teks di gambar juga masuk strings.xml dan gambarnya dibuat ulang setelah diterjemahkan]
2. **Bahasa sumber = Indonesia** (pengguna utama). [K]
   - Android: `res/values/strings.xml` berisi **Indonesia** dan harus lengkap. File default yang kurang satu string membuat aplikasi tertutup paksa di locale lain. [S: AND-l10n]
   - Inggris di `res/values-en/strings.xml`. Setiap teks baru wajib langsung punya versi Inggrisnya; `TerjemahanTest` gagal kalau ada yang kurang atau isiannya berbeda.
   - Bahasa yang dipakai ditentukan `BahasaHp.kt`: pilihan di Lainnya, lalu bahasa HP. HP berbahasa daerah Indonesia memakai Indonesia, bahasa lain memakai Inggris (sejalan dengan keputusan pemilik, 26 Des 2026, bahwa Inggris menjadi bahasa bawaan). Teks di luar layar (notifikasi) diambil lewat `teksBerbahasa()`.
   - Satuan disimpan sebagai kode berbahasa Indonesia dan diterjemahkan saat ditampilkan (`satuanTampil()`). Angka yang diketik dibaca menurut bahasa aplikasi: `1.250` seribu dua ratus lima puluh dalam bahasa Indonesia, satu seperempat dalam bahasa Inggris. File kasir tetap memakai pengenalannya sendiri.
   - Halaman karyawan (`web/hitung`) memakai bahasa aplikasi pembuat linknya (`web/hitung/bahasa-hitung.js`).
   - Catatan locale Indonesia di Android: Java `Locale` secara historis mengubah kode `id` menjadi `in`. Karena default = Indonesia, masalah ini tidak muncul untuk teks Indonesia. Bila suatu saat default diganti ke Inggris, sediakan `values-in` **dan** `values-id`. [S: hasil pencarian AOSP/OpenJDK JDK-6457127; tidak ada halaman resmi Android yang menegaskannya]
   - Flutter: `lib/l10n/app_id.arb` sebagai `template-arb-file`, ditambah `app_en.arb`. [S: FL-i18n]
3. **Data bukan teks UI.** Nama menu, nama bahan, dan nama outlet dari pengguna/kasir tidak pernah diterjemahkan. Resep contoh bawaan **adalah** konten yang dilokalkan (file terpisah per bahasa). [K]
4. Kalimat tetap ("Selisih adalah petunjuk…") punya satu kunci dan tidak disalin ke kunci lain. [K]

## 2. Penamaan kunci

Format: `layar_komponen_maksud` dalam snake_case (ARB: camelCase dari pola yang sama). [K]

| Bagian | Contoh |
|---|---|
| layar | `home`, `count`, `log`, `menu`, `import`, `paywall`, `settings`, `notif`, `common` |
| komponen | `title`, `body`, `button`, `chip`, `snackbar`, `dialog`, `empty`, `error`, `label`, `a11y` |
| maksud | `start`, `delete_recipe`, `format_unknown` |

Contoh: `count_button_start`, `import_error_format_unknown_title`, `import_error_format_unknown_body`, `home_empty_no_report_title`, `common_button_undo`, `notif_weekly_public_title`.

Aturan:
- **Kunci menyebut maksud, bukan isi teks** (`common_button_cancel`, bukan `batal`). [K]
- **Satu kunci per konteks**, meskipun teksnya sama. "Hapus" di dialog resep dan "Hapus" di daftar belanja boleh memakai dua kunci bila konteksnya berbeda, supaya bahasa lain bisa berbeda. Tombol yang benar-benar umum memakai `common_*`. [K]
- Setiap kunci punya **komentar konteks**: di mana muncul, jenis komponen, batas panjang. [S: AND-l10n, contoh "button that can fit 30 chars"; ARB `@key.description`]

```xml
<!-- Tombol utama di layar Hitung, kosong. Maks 18 karakter. -->
<string name="count_button_start">Mulai hitung</string>
```

```json
"countButtonStart": "Mulai hitung",
"@countButtonStart": { "description": "Tombol utama layar Hitung saat kosong. Maks 18 karakter." }
```

## 3. Placeholder dan larangan menyambung string

1. **Jangan pernah menyambung potongan kalimat** (`"Bahan hilang " + rp + " minggu ini"`). Urutan kata berbeda per bahasa; penerjemah tidak bisa menyusun ulang potongan. Pseudolocale menampilkan string sambungan sebagai beberapa kurung terpisah. [S: AND-pseudo]
2. **Satu kalimat = satu string dengan placeholder bernomor.** [S: AND-str]
   - Android: `%1$s`, `%2$d`. Bungkus dengan `<xliff:g>` beserta `id` dan `example`. [S: AND-l10n]
   - ARB: `{nama}` dengan `placeholders` bertipe. [S: FL-i18n]
3. **Angka uang, tanggal, persen diformat dulu di kode** dengan formatter locale, lalu dimasukkan sebagai string (`%1$s`). Jangan menaruh "Rp" di string resource. [K]
4. Teks tebal di tengah kalimat: pakai `<annotation>` (Android) atau placeholder yang dibungkus, bukan dua string. [S: AND-str]
5. Escape di `strings.xml`: `\'` untuk apostrof (EN: "don\'t"), `\"`, `\@`, `\?`, `\n`. [S: AND-str]

```xml
<string name="home_lost_title">Bahan hilang minggu ini: <xliff:g id="amount" example="Rp184.000">%1$s</xliff:g></string>
<string name="status_watch_body"><xliff:g id="ingredient" example="Gula aren">%1$s</xliff:g> keluar <xliff:g id="qty" example="1,2 kg">%2$s</xliff:g> lebih banyak dari catatan (<xliff:g id="amount" example="Rp96.000">%3$s</xliff:g>).</string>
```

## 4. Format angka, uang, tanggal per locale

**Selalu memakai formatter locale; jangan menulis pemisah manual.** [K]

| Kebutuhan | Kotlin (Compose) | Dart (Flutter, `intl`) |
|---|---|---|
| Rupiah | `NumberFormat.getCurrencyInstance(locale)` dengan `currency = IDR`, `maximumFractionDigits = 0` | `NumberFormat.currency(locale: 'id', symbol: 'Rp', decimalDigits: 0)` |
| Angka | `NumberFormat.getNumberInstance(locale)` | `NumberFormat.decimalPattern('id')` |
| Persen | `NumberFormat.getPercentInstance(locale)` | `NumberFormat.percentPattern('id')` |
| Tanggal ringkas | `DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)` atau pola skeleton `d MMM y` via `DateFormat.getBestDateTimePattern` | `DateFormat.yMMMd('id')` |
| Jam | skeleton `Hm` | `DateFormat.Hm('id')` |

Wajib diuji (unit test snapshot) karena keluaran ICU bisa berbeda antar versi Android/`intl`: [K]

| Masukan | Harus menjadi (`id`) | Harus menjadi (`en`) |
|---|---|---|
| 1240000 IDR | `Rp1.240.000` (formatter bawaan bisa memberi `Rp 1.240.000` dengan spasi tak-putus atau `Rp1.240.000,00`: **pangkas spasi dan desimal** di satu fungsi `formatRupiah()`) | `Rp1,240,000` [D] 26 Des 2026: "Rp" tetap dipakai selama uangnya hanya rupiah |
| −25000 IDR | `−Rp25.000` | `−Rp25,000` |
| 2,5 (kg) | `2,5 kg` | `2.5 kg` |
| 0,084 (persen) | `8%` (persen desimal 1 digit hanya di detail: `8,4%`) | `8%` |
| 19-12-2026 | `19 Des 2026` | `Dec 19, 2026` |
| 21:30 | `21.30` | `9:30 PM` |

Hanya **satu** fungsi format per jenis (`formatRupiah`, `formatQty`, `formatPercent`, `formatDate`, `formatTime`) dipakai seluruh aplikasi, termasuk kartu WA. [K]

Rupiah ringkas (`Rp125 rb`, `Rp1,2 jt`) hanya untuk sumbu grafik dan chip sempit, lewat `formatRupiahCompact()`; teksnya ("rb", "jt", "K", "M") ada di resource. [K]

## 5. Plural

**Indonesia tidak mengubah bentuk kata benda menurut jumlah**: "1 bahan", "12 bahan". Menurut data aturan plural CLDR, bahasa Indonesia hanya punya kategori `other`. [S: AND-str menjelaskan bahwa bahasa seperti Mandarin/Korea hanya memakai `other`; kategori untuk Indonesia dari CLDR, **tidak dibuka langsung**, perlu dicek di tabel CLDR saat implementasi]

Aturan [K]:
1. **Tetap pakai mekanisme plural** untuk setiap string yang berisi jumlah, karena bahasa Inggris (dan bahasa berikutnya) butuh `one`/`other`. Di file Indonesia, isi `other` saja (Android mengizinkan; selalu sertakan `%d` juga di `one` versi Inggris). [S: AND-str]
2. **Jangan memakai plural untuk logika "nol"** ("Belum ada bahan" vs "3 bahan"). Itu `if` di kode dengan dua kunci berbeda. Di Inggris `zero` diabaikan untuk angka 0. [S: AND-str]
3. **Jangan menggandakan kata benda** sebagai jamak di UI ("bahan-bahan", "menu-menu"). Angka sudah menunjukkan jumlah. [K]
4. Di ARB, pakai ICU: `{count, plural, =0{…} other{…}}` hanya bila teks nol memang kalimat yang berbeda. [S: FL-i18n]

```xml
<!-- values/strings.xml (Indonesia) -->
<plurals name="count_items_to_count">
    <item quantity="other"><xliff:g id="n" example="12">%d</xliff:g> bahan untuk dihitung</item>
</plurals>
<!-- values-en/strings.xml -->
<plurals name="count_items_to_count">
    <item quantity="one">%d ingredient to count</item>
    <item quantity="other">%d ingredients to count</item>
</plurals>
```

```json
"countItemsToCount": "{n, plural, other{{n} bahan untuk dihitung}}",
"@countItemsToCount": { "placeholders": { "n": { "type": "int" } } }
```

Pilihan non-jumlah (misalnya status) memakai `select`, bukan plural: `{status, select, aman{Aman} perhatikan{Perhatikan} other{Cek}}`. [S: FL-i18n]

## 6. Uji panjang dan pseudo-locale

1. **Aktifkan pseudolocale di build debug** (`isPseudoLocalesEnabled = true`). `en-XA` memanjangkan teks dan memberi kurung tiap string, sehingga terlihat: string hardcode (tanpa aksen), teks terpotong, dan string sambungan (kurung terpisah). [S: AND-pseudo]
2. Flutter tidak punya pseudolocale bawaan: buat `app_xa.arb` hasil skrip yang memanjangkan tiap string **+40%** dan membungkusnya `[… ]`, hanya untuk build debug. [K]
3. **Uji wajib per layar** sebelum dianggap selesai [K]:
   - Indonesia, ukuran font sistem 100% dan **200%** (aksesibilitas).
   - `en-XA` (atau `app_xa.arb`).
   - Layar 360 dp lebar (HP murah).
   - Angka panjang: `Rp12.345.678`, nama bahan 28 karakter ("Susu kental manis putih 490 g").
4. Tombol dan chip **tidak boleh** memakai lebar tetap untuk teks; pakai pembungkus atau 2 baris. Bila harus terpotong, potong di akhir dengan "…" dan sediakan teks penuh lewat aksesibilitas. [K]
5. Preview Compose: `@Preview(locale = "id")` dan `@Preview(locale = "en")`. [S: AND-l10n]

## 7. Alur menambah bahasa

1. Buka isu "Bahasa baru: {kode}". Tentukan pemilik bahasa (penutur asli yang paham F&B). [K]
2. Salin glosarium (01) → buat kolom bahasa baru **sebelum** menerjemahkan string. Istilah domain (Selisih, Bocor, Rapor Menu, label Rapor) diputuskan dulu. [K]
3. Tambah panduan gaya singkat untuk bahasa itu: sapaan, format angka, kata terlarang setara "pencurian". [K]
4. Buat `values-{kode}/strings.xml` atau `app_{kode}.arb`. Isi semua kunci; yang belum diterjemahkan jatuh ke default Indonesia, jadi **jangan rilis** dengan campuran. Untuk Flutter, aktifkan `untranslated-messages-file` dan buat CI gagal bila file itu tidak kosong. [S: FL-i18n; K]
5. Daftarkan locale di `locales_config.xml` (Android 13+ pilihan bahasa per aplikasi) / `supportedLocales`. [K; fitur Android per-app language disebut di dokumentasi Android, tidak dibuka di sini]
6. Jalankan uji §6 + tangkapan layar semua layar utama.
7. Lokalkan listing Play Store dan **buat ulang screenshot berteks** untuk bahasa itu. Kebijakan metadata berlaku untuk semua terjemahan. [S: Play-best]
8. Uji baca oleh 2 pengguna nyata dari pasar itu sebelum rilis.

Terjemahan mesin (Gemini di Android Studio, layanan terjemahan Play Console) boleh untuk draf pertama, **tidak boleh** langsung rilis tanpa tinjauan pemilik bahasa. [S: AND-l10n menyebut kedua layanan; K]

## 8. Notifikasi dan privasi layar kunci

- Android: set `setVisibility(VISIBILITY_PRIVATE)` dan `setPublicVersion(...)` dengan teks dari kunci `notif_*_public_*` (tanpa Rp/nama bahan). [K; API standar NotificationCompat]
- Flutter (`flutter_local_notifications`): pakai opsi visibilitas setara; bila tidak tersedia, teks notifikasi utama tidak memuat Rp. [K]
- Nama kanal notifikasi dilokalkan: "Laporan mingguan", "Pengingat hitung", "Hitungan karyawan", "Peringatan harga", "Cadangan". [K]

## 9. Pemeriksaan otomatis (CI)

| Cek | Cara |
|---|---|
| String hardcode | Lint Android `HardcodedText`; untuk Dart, aturan lint/skrip grep `Text('` dengan literal |
| Kata terlarang (00 §9) | Skrip grep pada semua file resource ID+EN; gagal bila ada: `pencurian|curi|maling|pelaku|kecurangan|fraud|silahkan|Submit|#1|terbaik` |
| Campur sapaan | Gagal bila file ID memuat `\bAnda\b` (selama keputusan masih "kamu") |
| Kunci hilang | Bandingkan kunci `values/` vs `values-en/` (atau ARB) |
| Placeholder cocok | Jumlah dan tipe `%n$` / `{x}` sama di semua bahasa |
| Panjang | Kunci berkomentar "Maks N karakter" dicek otomatis |

Ide pemeriksa ini mengikuti `periksa.py` di bahasa-skills (menandai temuan KERAS vs TINJAU); Kloply menulis skripnya sendiri, tidak menyalin. [S: BS]
