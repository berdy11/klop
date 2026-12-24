# Isian Play Console untuk Kloply

Status: **draf v0.1, 25 Des 2026**, [D] (perlu disetujui pemilik). Jawabannya diambil dari kode dan server yang sekarang; yang ditandai **[AHLI]** sebaiknya dicek orang hukum atau pajak. Pertanyaan di dalam Play Console bisa berubah kata-katanya, jadi cocokkan lagi saat mengisi. Aturan rujukannya di `google_play.md`.

Yang harus ada dulu sebelum formulir ini bisa dikirim: akun pengembang (AKN-1 sampai AKN-5), identitas di `web/identitas.properties` supaya halaman privasi terbit, dan kunci unggah.

## 1. Halaman toko

| Kolom | Isi |
|---|---|
| Nama, deskripsi singkat, deskripsi panjang | `bahasa/04_listing_play_store.md` §1–§3 (Indonesia saja) |
| Ikon, grafis fitur, delapan screenshot | `desain/toko/hasil/` |
| Teks alternatif | `bahasa/04_listing_play_store.md` §6 |
| Kategori | Bisnis [D] |
| Email dan situs | Email kontak dari `web/identitas.properties`; situs `https://go.kloply.cloud/privacy` |

## 2. Konten aplikasi (AKN-6)

| Formulir | Jawaban | Dasar |
|---|---|---|
| Kebijakan privasi | `https://go.kloply.cloud/privacy` | PRV-1 |
| Hapus akun | `https://go.kloply.cloud/delete-account` | PRV-6 |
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
| Apakah aplikasi mengumpulkan data? | Ya, hanya kalau pengguna memilih masuk |
| Apakah data dibagikan ke pihak lain? | Tidak. Supabase, Resend, dan Cloudflare memproses atas nama Kloply |
| Apakah semua data dikirim terenkripsi? | Ya, lewat HTTPS |
| Bisa meminta data dihapus? | Ya, di aplikasi dan di web |

| Jenis data Google | Isinya di Kloply | Wajib? | Tujuan |
|---|---|---|---|
| Personal info: Email address | Email untuk masuk | Pilihan | Account management |
| Personal info: User IDs | Nomor akun di server | Pilihan | Account management |
| Personal info: Name | Nama usaha, kalau berisi nama orang **[AHLI]** | Pilihan | App functionality |
| Financial info: Other financial info | Penjualan, harga, dan belanja usaha di cadangan **[AHLI]** | Pilihan | App functionality |
| App activity: Other user-generated content | Catatan stok, resep, dan catatan tim di cadangan | Pilihan | App functionality |

**Tidak dinyatakan, dengan alasannya:**
- File kasir, foto laporan, dan foto di Catatan tim: hanya diproses atau disimpan di HP.
- Nama panggilan dan angka dari link hitung: disandikan di HP karyawan, dan server tidak memegang kuncinya.
- Alamat IP: hanya dalam bentuk acak untuk membatasi penyalahgunaan link, tidak dipakai untuk menebak lokasi. **[AHLI]**
- Lokasi, kontak, kalender, daftar aplikasi, data kerusakan, dan pelacak: tidak diambil.

Isi ulang formulir ini kalau ada pustaka baru, corong analitik, AI, atau langganan.

## 5. Pengujian tertutup (AKN-1)

Akun pribadi yang dibuat setelah 13 Nov 2023 butuh minimal 12 penguji yang ikut terus selama 14 hari sebelum boleh rilis. Bisa digabung dengan uji lapangan di kafe.
