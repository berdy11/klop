# Email Kloply

> Status: SMTP aktif; email "Confirm sign up" masuk ke kotak masuk Gmail dengan desain dan pengirim yang benar, menurut pemilik (23 Des 2026). Belum diuji: email "Magic link or OTP", pengecekan kode, enam templat lain, hasil SPF/DKIM/DMARC di Gmail, dan Outlook. **Kedelapan templat perlu ditempel ulang** karena alamat gambarnya pindah (§2). Proyek gratis yang dibuat setelah 3 Juni 2026 tidak bisa mengubah templat sebelum SMTP sendiri terpasang [E1], jadi SMTP dikerjakan lebih dulu.

Semua email dirakit dari satu rangka. Ubah tampilan di `rangka.html` atau kalimat di `buat.pl`, lalu jalankan `perl server/email/buat.pl`. Jangan mengubah `templat/*.html` langsung. Aturan membuatnya: `skills/agen/templat-email/SKILL.md`; kalimatnya mengikuti `bahasa/SKILL.md`.

## Tampilan

Mengikuti aplikasi (permintaan pemilik, 23 Des 2026): **rata tengah**, logo di atas, kartu putih tembus dengan sudut halus, latar krem dengan gradasi jingga kecil, kode sebesar angka utama di Beranda, dan masa berlaku berbentuk chip. Gambar dua wadah hanya di email pendaftaran.

Warna: `--bg #F3F1ED`, `--t1 #1C1916`, `--t2 #5A534B`, `--accT #FCE3D2`, `--tacc #9A3D06`.

## 1. SMTP

Pilihan [D]: **Resend**. Gratis 3.000 email per bulan, paling banyak 100 per hari [E2]; ada panduan resmi untuk Supabase [E3]. Cadangan bila batas harian kurang: ZeptoMail, kredit pertama 10.000 email gratis selama 6 bulan [E4].

Pilihan lain: **email bawaan Hostinger**, karena pemilik sudah punya hosting di sana. Host `smtp.hostinger.com`, port `465`, SSL [E6]; username dan password mengikuti kotak surat yang dibuat di hPanel [perlu dicek]. Batas kirim harian untuk paket pemilik belum ditemukan di halaman resmi Hostinger; cek di hPanel.

Domain: **`kloply.cloud`** (keputusan pemilik, 23 Des 2026), terdaftar di Hostinger sampai 23 Des 2027. Perpanjangannya $25.99 per tahun [E7], dibanding $63.99 untuk `.tech` [E8].

1. Domain di Hostinger: selesai.
2. Di Resend, tambahkan domain `mail.kloply.cloud`, wilayah **Tokyo** (satu-satunya wilayah Asia [E9]; mengganti wilayah berarti menghapus dan menambah ulang domain). Subdomain memisahkan reputasi email otomatis dari email biasa. Lalu isi catatan DNS di Hostinger: **Domains → Domain portfolio → kloply.cloud → DNS / Nameservers** [E10]. Nama ditulis tanpa `kloply.cloud`:

   | Jenis | Nama | Isi | TTL |
   |---|---|---|---|
   | TXT (DKIM) | `resend._domainkey.mail` | kunci `p=...` dari Resend | bawaan |
   | CNAME | `send.mail` | `send.forge.rmta.net` | 3600 |
   | CNAME | `rsend.mail` | `rsend-apne1.forge.rmta.net` | 3600 |

   `rmta.net` adalah sistem pengiriman baru Resend (Resend Forge [E11], pola nama CNAME di [E12]). Panduan Hostinger di [E10] masih menulis versi lama (MX dan TXT); jangan dipakai bersama CNAME ini. "Enable receiving" tidak dinyalakan.

   Bila nama yang tampil di Resend berbeda, ikuti Resend. Setelah itu klik **Verify DNS Records**; bisa sampai 72 jam [E10]. **Selesai: terverifikasi 23 Des 2026.**
3. DMARC: Hostinger sudah memasang `_dmarc` berisi `v=DMARC1; p=reject` (dicek 23 Des 2026). Biarkan, jangan tambah yang kedua. Artinya email yang tidak lolos pemeriksaan ditolak, jadi domain harus terverifikasi dulu sebelum uji kirim. `kloply.cloud` sendiri juga diatur Hostinger tidak menerima atau mengirim email; ubah hanya bila nanti butuh kotak surat di sana.
4. Di Resend, buat API key yang hanya boleh mengirim dan hanya untuk domain itu.
5. Di Supabase, **Authentication → Emails → SMTP Settings**:

| Kolom | Isi |
|---|---|
| Sender email | `account@mail.kloply.cloud` (berlaku untuk semua negara; permintaan pemilik, 23 Des 2026) |
| Sender name | `Kloply` |
| Host | `smtp.resend.com` |
| Port | `465` |
| Username | `resend` |
| Password | API key dari langkah 4. **Hanya ditempel di Supabase**, tidak di repo atau chat |

6. Matikan pelacakan klik dan buka email di Resend. Pelacakan mengubah link di email [E1].
7. Setelah aktif, batas Supabase 30 email per jam [E5]. Naikkan di **Authentication → Rate Limits** sebelum rilis.

### Hasil periksa DNS, 26 Des 2026

Dibaca dari DNS umum (1.1.1.1). **Tidak ada catatan yang kurang.**

| Pemeriksaan | Catatan | Hasil |
|---|---|---|
| DKIM | `resend._domainkey.mail` | Kunci publik ada; penandanya `mail.kloply.cloud`, sama dengan alamat pengirim |
| SPF | `send.mail` dan `rsend.mail` | CNAME ke Resend, dan di sana ada `v=spf1` beserta MX untuk email yang terpental. Pengirim amplopnya subdomain ini, jadi `mail.kloply.cloud` sendiri tidak butuh SPF |
| DMARC | `_dmarc.kloply.cloud` | `v=DMARC1; p=reject`. `_dmarc.mail` tidak ada dan tidak perlu: subdomain mengikuti aturan induknya |

Yang belum terbukti dari DNS adalah hasil di email sungguhan; itu butir kedua di §3. Laporan DMARC (`rua`) belum dipasang karena belum ada kotak surat untuk menerimanya [D].

## 2. Templat

- **Menempel ulang (26 Des 2026):** gambarnya pindah ke `https://go.kloply.cloud/mail/`. Tunggu sampai https://go.kloply.cloud/mail/kloply-1.png bisa dibuka, lalu tempel kedelapan **isi**; subjeknya tidak berubah. Sampai semuanya ditempel, `gambar/` di repo jangan dihapus, karena templat lama masih memakainya.
- Buka `salin.html` di browser: ada tombol salin subjek dan isi untuk tiap email, urut seperti di dasbor. Tempel di **Authentication → Emails**. Halaman ini dibuat ulang oleh `buat.pl`.
- **Masa berlaku kode: 600 detik** (Sign In / Providers → Email → Email OTP expiration). Emailnya menulis "10 menit" [D], jadi keduanya harus sama. Panjang kode: 6 angka.
- Nyalakan pemberitahuan keamanan: email diganti, cara masuk ditambah, dan cara masuk dihapus.
- Undangan kepala cabang dikirim lewat WA, jadi templat "Invite user" tidak dipakai.
- "Reset password" tetap diisi karena permintaannya bisa dikirim siapa saja, walau Kloply tidak memakai kata sandi.

## 3. Uji sebelum dipakai

- [ ] Kirim ke Gmail di Android (terang dan gelap), Gmail web, dan Outlook.
- [ ] Masuk ke kotak masuk, bukan spam. Di Gmail, "Tampilkan yang asli" menunjukkan SPF, DKIM, dan DMARC lolos.
- [ ] Pengguna baru dan pengguna lama sama-sama menerima kode, bukan link.
- [ ] Ganti email: alamat lama dan baru tampil di tempat yang benar.
- [ ] Kode lewat 10 menit ditolak.

## Batas saat ini

- Baru bahasa Indonesia. Bahasa lain menunggu keputusan bahasa awal; alamat pengirimnya sudah netral.
- Logo dan gambar pembuka ada di `web/hitung/mail/` (8 KB dan 72 KB) dan disimpan aplikasi email sampai setahun. Gambar baru memakai nama baru (`kloply-2.png`), diganti di `rangka.html` atau `buat.pl`. Bila gambar diblokir, nama "Kloply" tetap tampil sebagai teks.
- Di Outlook Windows, gradasi, bayangan, dan sudut halus bisa hilang; isinya tetap terbaca [perlu dicek].
- Tampilan baru diperiksa di Edge, belum di aplikasi email sungguhan.

## Sumber (dibuka 23 Des 2026)

- E1: https://supabase.com/docs/guides/auth/auth-email-templates
- E2: https://resend.com/pricing
- E3: https://resend.com/docs/send-with-supabase-smtp
- E4: https://www.zoho.com/zeptomail/pricing.html
- E5: https://supabase.com/docs/guides/auth/auth-smtp
- E6: https://www.hostinger.com/support/1575756-how-to-get-email-account-configuration-details-for-hostinger-email/
- E7: https://www.hostinger.com/tld/cloud-domain (harga situs internasional; harga rupiah di keranjang bisa berbeda)
- E8: https://www.hostinger.com/tld/tech-domain
- E9: https://resend.com/docs/dashboard/domains/regions.md
- E10: https://resend.com/docs/knowledge-base/hostinger
- E11: https://resend.com/docs/forge.md
- E12: https://resend.com/docs/dashboard/domains/custom-return-path.md
