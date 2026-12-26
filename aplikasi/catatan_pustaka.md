# Pustaka yang ikut di dalam aplikasi

Aturan: pustaka baru harus punya alasan tertulis dan lisensi yang cocok (`AGENTS.md` §1.5). Nomor versinya ada di `gradle/libs.versions.toml`.

| Pustaka | Lisensi | Dipakai untuk | Kenapa tidak dibuat sendiri |
|---|---|---|---|
| AndroidX Core, Activity, Jetpack Compose | Apache-2.0 | Semua layar | Cara resmi membuat layar Android |
| Kotlin | Apache-2.0 | Bahasa pemrogramannya | – |
| Inter, Phosphor Icons | OFL-1.1, MIT | Huruf dan ikon | Keputusan pemilik |
| Tesseract4Android 4.9.0 (Tesseract 5.5.1, Leptonica 1.85.0, libpng 1.6.48, libjpeg 9f) | Apache-2.0, BSD 2-Clause, PNG License 2, IJG | Membaca laporan penjualan dari foto | Pembaca tulisan tidak masuk akal dibuat sendiri |
| Data bahasa `ind` dan `eng` dari tessdata_fast 4.1.0 | Apache-2.0 | Idem | – |
| Google Play Billing Library 9.2.1, hanya bila `KLOPLY_LANGGANAN=1` | Android Software Development Kit License (https://developer.android.com/studio/terms.html) | Membeli dan memeriksa langganan | Satu-satunya jalan ke pembayaran Google Play |

## Kenapa Tesseract, bukan ML Kit

- ML Kit mengirim data perangkat dan pemakaian ke Google (https://developers.google.com/ml-kit/android-data-disclosure, dibuka 25 Des 2026). Kloply berjanji foto dan catatan tidak dikirim ke mana pun, dan layanan pihak ketiga butuh persetujuan pemilik (`skills/backend-data/SKILL.md`).
- Tesseract bekerja sepenuhnya di HP dan tidak menyambung ke internet.

## Google Play Billing

Dibuka 26 Des 2026: https://developer.android.com/google/play/billing/release-notes, https://developer.android.com/google/play/billing/integrate, https://developer.android.com/google/play/billing/subscriptions.

- Langganan di aplikasi dari Play Store wajib lewat Google Play (`kebijakan/google_play.md` bagian BYR), dan pustaka ini cara resminya. 9.2.1 adalah versi terbaru, terbit 8 Des 2026.
- **Bawaannya tidak ikut dirakit.** Kodenya ada di `app/src/langganan/`, dan hanya dipakai bila `KLOPLY_LANGGANAN=1`. Tanpa itu yang dirakit `app/src/tanpaLangganan/`, jadi pustaka dan izinnya tidak ada di APK. Diperiksa di setiap rakitan ("Periksa izin APK" di `.github/workflows/aplikasi.yml`).
- Pustaka ini menambah izin `com.android.vending.BILLING` dan `ACCESS_NETWORK_STATE` (terlihat di rakitan 51840076712), dan membawa pustaka Google lain yang bisa mengirim catatan pemakaiannya ke Google. Google belum menerbitkan panduan Data safety untuk pustaka ini (https://play.google.com/sdks/details/com-android-billingclient-billing). Karena itu formulir Data safety dan kebijakan privasi wajib ditinjau ulang sebelum langganan dinyalakan.
- Harga yang tampil selalu dari Google Play, tidak pernah ditulis di kode.

## Yang dijaga

- Tesseract4Android hanya terbit di JitPack, yang merakit sendiri dari kode sumbernya. Karena itu sidik SHA-256 berkasnya dicocokkan di setiap rakitan (`periksaPustakaBaca`), dan JitPack hanya boleh dipakai untuk pustaka ini (`settings.gradle.kts`).
- Data bahasanya diambil saat merakit dan dicocokkan sidiknya (`ambilDataBaca`). Tidak disimpan di repo.
- Kode native-nya harus rata 16 KB (kebijakan TEK-3). Diperiksa di `.github/workflows/fitur.yml`.

## Ketepatannya, diukur 25 Des 2026

Diukur dengan **gambar tiruan** berisi 10 menu, bukan foto kasir sungguhan. Belum ada bukti dari foto kafe.

| Gambar | Terbaca benar |
|---|---|
| Tangkapan layar (kartu, tabel, daftar, mode gelap) | 10 dari 10 |
| Struk yang difoto agak miring | 10 dari 10 |
| Layar yang difoto agak miring dan sedikit buram | 9–10 dari 10 |
| Foto buram dan sangat miring | 0–6 dari 10, sebagian angkanya salah |

Karena itu foto dengan rata-rata keyakinan di bawah 75 ditolak, angka di bawah 85 ditandai "kurang jelas", dan hasilnya selalu dicek pengguna sebelum disimpan [D]. Batas ini perlu diukur ulang dengan foto dari kafe.
