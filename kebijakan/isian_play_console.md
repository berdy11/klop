# Isian Play Console untuk Kloply

Status: **draf v0.2, 26 Des 2026**, [D] (perlu disetujui pemilik). Jawabannya diambil dari kode dan server yang sekarang; yang ditandai **[AHLI]** sebaiknya dicek orang hukum atau pajak. Pertanyaan di dalam Play Console bisa berubah kata-katanya, jadi cocokkan lagi saat mengisi. Aturan rujukannya di `google_play.md`.

Yang harus ada dulu sebelum formulir ini bisa dikirim: aplikasi yang dibuat di akun organisasi pemilik (§0), halaman privasi yang sudah terbit, dan kunci unggah.

## 0. Akun organisasi: yang masih harus diklik pemilik

Akunnya milik PT Vitalog Digital Nusantara dan berjenis organisasi, jadi uji 12 penguji selama 14 hari **tidak berlaku** (`google_play.md` §12). Yang tampil ke umum: nama PT, nomor D-U-N-S, alamat PT, email, dan telepon pengembang.

1. **Manage account → Account details:** pastikan jenisnya Organization, dan nama pengembangnya persis "Vitalog Digital Nusantara". Halaman privasi memakai nama itu.
2. **Halaman yang sama, Contact details:** email dan telepon pengembang sudah terverifikasi dengan kode 6 angka. Urutannya identitas, lalu situs, baru telepon. Kalau ada tugas yang belum selesai, tulisannya muncul di beranda Play Console.
3. **Account details → About you:** nyatakan status pedagang, paling lambat 1 Feb 2027 (AKN-4). **[AHLI]** Kalau pedagang, setiap aplikasi juga dikonfirmasi di Monitor and improve → Policy and programs → App content, dengan tautan syarat `https://go.kloply.cloud/terms`.
4. **Buat aplikasi Kloply** dan daftarkan nama paket `app.kloply` (AKN-5).
5. **Store settings Kloply:** isi email bantuan khusus Kloply.
6. **Profil pembayaran penjual**, hanya kalau langganan mulai dijual.
7. **Test and release → Production:** pastikan bisa dibuka tanpa meminta akses produksi. Kalau diminta, jenis akunnya perlu dicek lagi.


## 1. Halaman toko

| Kolom | Isi |
|---|---|
| Nama, deskripsi singkat, deskripsi panjang | `bahasa/04_listing_play_store.md` §1–§3 untuk Indonesia, §4 untuk Inggris |
| Ikon, grafis fitur, delapan screenshot | `desain/toko/hasil/` |
| Teks alternatif | `bahasa/04_listing_play_store.md` §6 |
| Kategori | Bisnis [D] |
| Bahasa bawaan (default language) | Inggris (Amerika Serikat), diatur pemilik sendiri (keputusan pemilik, 26 Des 2026). Tambahkan terjemahan Indonesia supaya pengguna Indonesia tetap melihat listing berbahasa Indonesia |
| Negara | Indonesia dan Amerika Serikat di putaran pertama (keputusan pemilik, 26 Des 2026), setelah APK yang mendukung dolar dan satuan Amerika lolos uji. Sampai APK itu ada, pilih Indonesia saja |
| Email dan situs | Email kontak dari `web/identitas.properties` (`support@kloply.cloud`). Jangan memakai alamat usaha lain (keputusan pemilik, 26 Des 2026); situs `https://go.kloply.cloud/privacy` |

## 2. Konten aplikasi (AKN-6)

| Formulir | Jawaban | Dasar |
|---|---|---|
| Kebijakan privasi | `https://go.kloply.cloud/privacy` | PRV-1 |
| Hapus akun | `https://go.kloply.cloud/delete-account` | PRV-6 |
| Syarat pemakaian (diminta bila status pedagang) | `https://go.kloply.cloud/terms` | AKN-4 |
| Iklan | Tidak ada | Tidak ada SDK iklan |
| Target usia | 18 tahun ke atas saja | AKN-8; penggunanya pemilik usaha |
| Fitur keuangan | Tidak menyediakan fitur keuangan. Kloply hanya mencatat stok dan harga; tidak ada pembayaran, pinjaman, atau dompet | AKN-6 |
| Kesehatan, berita, pemerintah | Tidak | – |
| Rating konten | Kategori alat atau produktivitas. Tidak ada kekerasan, seksualitas, judi, zat terlarang, atau pembelian acak. Tidak ada obrolan atau konten yang tampil untuk umum | – |

## 3. Akses aplikasi (AKN-7)

Semua fungsi bisa dibuka tanpa akun. Yang butuh masuk hanya cadangan. Petunjuk untuk peninjau, dalam bahasa Inggris:

> No sign-in is needed. Tap "Mulai", choose any business type, type any business name, pick a stock count time, then tap "Nanti" to skip the remaining setup steps. All five tabs work offline. Signing in (Lainnya > Cadangan otomatis) is optional and only adds a cloud backup.

**Belum beres:** masuk dengan email memakai kode sekali pakai, sedangkan AKN-7 meminta akun peninjau tanpa kode. Jalan keluarnya tombol Google (menunggu pengaturan Google Cloud oleh pemilik), karena peninjau bisa memakai akun Google miliknya.

## 4. Data safety (PRV-3)

Dasar: halaman bantuan Google tentang Data safety, https://support.google.com/googleplay/android-developer/answer/10787469 (dibuka 25 Des 2026). "Dikumpulkan" berarti keluar dari HP. Penyedia yang memproses atas nama pengembang tidak dihitung sebagai "dibagikan". Data yang disandikan ujung ke ujung tidak perlu dinyatakan.

| Pertanyaan | Jawaban |
|---|---|
| Apakah aplikasi mengumpulkan data? | Ya, hanya kalau pengguna memilih masuk. Laporan hanya dikirim kalau pengguna juga menyetujui Baca laporan lewat internet |
| Apakah data dibagikan ke pihak lain? | Tidak. Supabase, Resend, OpenAI, dan Cloudflare memproses atas nama Kloply |
| Apakah semua data dikirim terenkripsi? | Ya, lewat HTTPS |
| Bisa meminta data dihapus? | Ya, di aplikasi dan di web |

| Jenis data Google | Isinya di Kloply | Wajib? | Tujuan |
|---|---|---|---|
| Personal info: Email address | Email untuk masuk | Pilihan | Account management |
| Personal info: User IDs | Nomor akun di server | Pilihan | Account management |
| Personal info: Name | Nama usaha, kalau berisi nama orang **[AHLI]** | Pilihan | App functionality |
| Financial info: Other financial info | Penjualan, harga, dan belanja usaha di cadangan **[AHLI]** | Pilihan | App functionality |
| App activity: Other user-generated content | Catatan stok, resep, dan catatan tim di cadangan; catatan penjualan yang dibaca lewat internet | Pilihan | App functionality |
| Files and docs | Isi laporan kasir yang tidak dikenali HP, dibaca OpenAI setelah disetujui; tidak disimpan di server Kloply | Pilihan | App functionality |
| Photos and videos: Photos | Foto laporan, dengan syarat yang sama | Pilihan | App functionality |

Laporan yang dibaca lewat internet **tidak** dijawab "processed ephemerally", karena OpenAI bisa menyimpannya sampai 30 hari untuk mencegah penyalahgunaan (https://developers.openai.com/api/docs/guides/your-data, dibuka 26 Des 2026).

**Tidak dinyatakan, dengan alasannya:**
- File dan foto laporan yang dikenali HP, dan foto di Catatan tim: hanya diproses atau disimpan di HP.
- Nama panggilan dan angka dari link hitung: disandikan di HP karyawan, dan server tidak memegang kuncinya. Pengecekan hitungan masuk saat aplikasi tertutup hanya mengirim tanda link milik pemilik, tanpa data usaha, dan hanya kalau dinyalakan.
- Alamat IP, tipe HP, dan perkiraan kota dari IP: tercatat di log dan sesi masuk Supabase, paling lama 7 hari untuk log dan selama masuk untuk sesi (`google_play.md` §13). Kloply tidak memakainya untuk mengetahui lokasi. Google menganggap data yang keluar dari HP sebagai dikumpulkan, jadi pertimbangkan menyatakan **Approximate location** dan **Device or other IDs** bila ragu. **[AHLI]**
- Lokasi, kontak, kalender, daftar aplikasi, data kerusakan, dan pelacak: tidak diambil.

Isi ulang formulir ini kalau ada pustaka baru, corong analitik, atau fitur berikut:

| Fitur yang menyusul | Yang ditambahkan |
|---|---|
| Langganan | Financial info: Purchase history, untuk App functionality |
| Kepala cabang | Personal info: Name (nama panggilan kepala cabang). Catatan terlihat orang yang diundang pemilik; Google tidak menghitung perpindahan yang dimulai pengguna sebagai "dibagikan" **[cek lagi saat mengisi]** |
| Tombol Google | Personal info: Name, dan alamat foto profil |


## 5. Pengujian tertutup

Tidak wajib untuk akun organisasi. Syarat minimal 12 penguji selama 14 hari hanya untuk akun **pribadi** yang dibuat setelah 13 Nov 2023 (AKN-1, https://support.google.com/googleplay/android-developer/answer/14151465, dibuka 26 Des 2026).

Uji tertutup tetap disarankan [D], digabung dengan uji lapangan di kafe. Jumlah orang dan lamanya bebas. Data safety juga harus diisi untuk uji tertutup (PRV-3).
