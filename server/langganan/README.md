# Verifikasi langganan Google Play

> Status: kode dan tesnya selesai (26 Des 2026). **Belum dipasang**: menunggu izin pemilik dan produknya di Google Play. `server/usaha/003_batas_dan_langganan.sql` sudah terpasang. Tidak ada kunci di repo.

| Bagian | Letak |
|---|---|
| Pintu untuk aplikasi | `supabase/functions/langganan-periksa` |
| Pintu untuk pemberitahuan Google (RTDN) | `supabase/functions/langganan-kabar` |
| Alur keduanya | `_shared/alur.ts` |
| Google Play API dan tanda Pub/Sub | `_shared/google.ts`, dengan WebCrypto bawaan, tanpa pustaka |
| Keadaan Google menjadi paket Kloply | `_shared/peta.ts`, tanpa jaringan |
| Penyimpanan, paket, masa coba | `server/usaha/003_batas_dan_langganan.sql` |
| Tes | `uji/`, dijalankan Deno di `.github/workflows/usaha.yml` dengan Google tiruan dan database sungguhan |

## Alur

1. Aplikasi membeli lewat Play Billing dengan dua tanda: `setObfuscatedAccountId(sha256 hex dari id akun)` dan `setObfuscatedProfileId(id usaha)`. Id akun ditulis huruf kecil dengan tanda hubung, seperti dari Supabase. Batasnya 64 karakter, tanpa data pribadi [L7].
2. Aplikasi mengirim token pembeliannya ke `langganan-periksa`. Kepemilikan usaha diperiksa dulu, baru Google Play ditanya (`purchases.subscriptionsv2.get` [L1]).
3. Hasilnya disimpan, lalu pembeliannya diakui. Tanpa pengakuan dalam tiga hari, Google mengembalikan uangnya [L3].
4. Perpanjangan, pembatalan, dan gagal bayar dikabarkan Google ke `langganan-kabar`. Isi kabarnya tidak dipercaya begitu saja; keadaan terbarunya selalu ditanyakan lagi ke Google [L4].

Token tidak pernah ditulis di catatan, dan database hanya menyimpan hash-nya.

## Produk [D] (perlu disetujui pemilik)

ID tidak bisa diganti atau dipakai ulang setelah dibuat [L8].

| Paket | ID produk | Paket dasar | Cabang |
|---|---|---|---|
| Pro | `kloply_pro` | `monthly`, `yearly` | 1 |
| Usaha | `kloply_business` | `monthly`, `yearly` | sampai 3 |

Jangan memasang uji coba gratis di Play Console. Masa coba 14 hari diatur aplikasi tanpa kartu, dan awalnya dicatat server (`uji_mulai`, lihat `server/usaha/README.md`).

## Keadaan

| Dari Google | Di Kloply | Paketnya terbuka |
|---|---|---|
| `ACTIVE` | `aktif` | ya, ditambah satu hari karena Google bisa menagih ulang sampai 24 jam [L3] |
| `IN_GRACE_PERIOD` | `tenggang` | ya; tanggal berakhirnya sudah diundur Google [L3] |
| `CANCELED` | `berhenti` | ya, tepat sampai tanggal berakhir |
| `ON_HOLD` | `ditahan` | tidak |
| `PAUSED` | `jeda` | tidak |
| `PENDING` | `tertunda` | tidak |
| `EXPIRED`, `PENDING_PURCHASE_CANCELED` | `habis` | tidak |

Keadaan yang belum dikenal dijawab sebagai gangguan dan diulang, supaya langganan tidak diputus karena salah baca.

## Satu token, satu usaha

- Token yang sudah dipakai akun lain ditolak (`akun_lain`), begitu juga pembelian yang tanda akunnya milik akun lain. Bila akun pembelinya sudah dihapus, langganannya boleh dipakai akun barunya.
- Pemilik dua usaha mendapat `usaha_lain` dan bisa memindahkannya dengan `pindah: true`. Langganan tidak pernah pindah sendiri.
- Ganti paket menghasilkan token baru yang menyebut token lamanya; yang lama dilepas [L2]. Selama pembayarannya tertunda, paket lama tetap berjalan.

## Kontrak `langganan-periksa`

`POST {alamat Supabase}/functions/v1/langganan-periksa` dengan `Authorization: Bearer <sesi>` dan `apikey`.

Isi: `{"usaha": "<uuid>", "purchaseToken": "<token>", "pindah": false}`

Jawaban 200: `{"hasil": "tersimpan" | "diabaikan", "diakui": true | false, "langganan": {…} | null}`. `langganan` sama dengan satu baris `langganan_baca`. `diabaikan` berarti usaha itu sudah punya langganan yang lebih baru atau lebih tinggi. Bila `diakui` false, kirim lagi nanti.

| Kode | `galat` | Yang dilakukan aplikasi |
|---|---|---|
| 400 | `isian` | Kesalahan aplikasi, jangan diulang |
| 401 | `masuk` | Minta masuk lagi |
| 403 | `bukan_pemilik` | Jangan diulang |
| 404 | `token_tidak_dikenal` | Tanyakan lagi `queryPurchasesAsync()` |
| 409 | `akun_lain` | Beri tahu bahwa langganannya dipakai akun Kloply lain |
| 409 | `usaha_lain` | Tawarkan memindahkan, lalu kirim `pindah: true` |
| 422 | `produk_tidak_dikenal` | Jangan diulang |
| 429 | `terlalu_sering` | Tunggu |
| 502 | `google`, `server` | Coba lagi nanti |

Penjaga gerbang Supabase juga bisa menjawab 401 dengan bentuk lain, jadi yang dilihat kodenya.

## Yang dikerjakan pemilik nanti

Kunci dan sandi ditempel sendiri di dasbor. Jangan dikirim lewat chat, dan jangan disimpan di folder proyek.

**Google Play Console**
1. Akun pengembang dan profil pembayaran, lalu unggah satu versi yang memuat Play Billing. Tanpa itu, menu produk belum terbuka [L5].
2. Monetize with Play, Products, Subscriptions: buat kedua produk di atas beserta harganya, lalu aktifkan paket dasarnya [L8].

**Google Cloud**
1. Satu proyek dengan Google Play Android Developer API dan Cloud Pub/Sub API menyala.
2. Akun layanan `play-periksa` tanpa peran apa pun di Google Cloud. Buat satu kunci JSON.
3. Di Play Console, Users and permissions, undang alamat akun layanan itu dengan izin "View financial data, orders, and cancellation survey responses" dan "Manage orders and subscriptions" [L6].
4. Akun layanan kedua, `kabar-langganan`, tanpa kunci. Hanya untuk menandatangani kiriman Pub/Sub.
5. Topik Pub/Sub: beri `google-play-developer-notifications@system.gserviceaccount.com` peran Pub/Sub Publisher [L5].
6. Langganan Push ke `https://<proyek>.supabase.co/functions/v1/langganan-kabar`, dengan autentikasi menyala memakai akun `kabar-langganan` dan audience sama dengan alamat itu. Agen layanan Pub/Sub perlu peran Service Account Token Creator pada akun itu [L9].
7. Di Play Console, Monetization setup: isi nama topiknya, pilih "Subscriptions and voided purchases only", lalu Send test notification [L5].

**Supabase**, Edge Functions, Secrets:

| Nama | Isi |
|---|---|
| `GOOGLE_PLAY_AKUN_LAYANAN` | Seluruh isi file JSON dari langkah 2, lalu hapus filenya |
| `PUBSUB_TUJUAN` | Audience dari langkah 6 |
| `PUBSUB_AKUN_LAYANAN` | Alamat email akun `kabar-langganan` |

`SUPABASE_URL`, `SUPABASE_PUBLISHABLE_KEYS`, dan `SUPABASE_SECRET_KEYS` disediakan Supabase; yang dipakai kunci bernama `default` [L10].

**Memasang (dengan izin pemilik):** 003 dulu, lalu `supabase functions deploy --workdir server/langganan --project-ref <proyek>`. `config.toml` mematikan pemeriksaan JWT hanya untuk `langganan-kabar`, karena pengirimnya Google dan tandanya diperiksa di dalam fungsi. Yang belum pernah dicoba: Google Play, Pub/Sub, dan gerbang Supabase yang sebenarnya. Uji dengan akun penguji lisensi sebelum batas langganan dinyalakan.

## Batas

- Pembelian yang dikabarkan Google sebelum usahanya dikenal dilewati; aplikasi yang mengirimnya sendiri.
- Uang yang dikembalikan tanpa mencabut langganan tidak menutup paket, karena Google tetap menyebutnya aktif.
- Keadaan hanya diperbarui saat ada kabar atau aplikasi pemilik dibuka. Bila Pub/Sub mati, paketnya dianggap habis sehari setelah tanggal berakhir yang terakhir diketahui.

## Sumber (dibuka 26 Des 2026)

- L1: https://developers.google.com/android-publisher/api-ref/rest/v3/purchases.subscriptionsv2 dan `/get`; pengakuan: https://developers.google.com/android-publisher/api-ref/rest/v3/purchases.subscriptions/acknowledge
- L2: https://developer.android.com/google/play/billing/security
- L3: https://developer.android.com/google/play/billing/lifecycle/subscriptions
- L4: https://developer.android.com/google/play/billing/rtdn-reference
- L5: https://developer.android.com/google/play/billing/getting-ready
- L6: https://developers.google.com/android-publisher/getting_started
- L7: https://developer.android.com/reference/com/android/billingclient/api/BillingFlowParams.Builder
- L8: https://support.google.com/googleplay/android-developer/answer/140504
- L9: https://docs.cloud.google.com/pubsub/docs/authenticate-push-subscriptions, https://docs.cloud.google.com/pubsub/docs/push, dan https://developers.google.com/identity/gsi/web/guides/verify-google-id-token
- L10: https://supabase.com/docs/guides/functions/secrets, https://supabase.com/docs/guides/functions/auth, dan https://supabase.com/docs/guides/api/api-keys
- Masuk sebagai akun layanan: https://developers.google.com/identity/protocols/oauth2/service-account
