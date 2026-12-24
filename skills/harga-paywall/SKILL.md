---
name: harga-paywall
description: Aturan paket dan harga Kloply (Gratis 15 bahan, Pro Rp39.000, Usaha Rp89.000), uji coba 14 hari, paywall lembut, halaman Gratis vs Pro, Google Play Billing, dan logika uang ditemukan vs biaya. Pakai saat mengubah harga, merancang layar paywall/langganan, menulis teks penawaran, atau menentukan fitur mana yang dibatasi.
---

# Skill: harga dan paywall

## Baca dulu

1. `G:/Klop/AGENTS.md`
2. `G:/Klop/03_harga.md` (keputusan final v1.0)
3. `G:/Klop/ilmu/03_harga_riset.md` (data dan sumber harga)
4. `G:/Klop/02_rancangan_produk.md` §4 celah 17 dan 18, §5 metode bayar
5. `G:/Klop/catatan_backend_awal.md` (verifikasi langganan di server)
6. `G:/Klop/skills/ui-visual/SKILL.md` dan `G:/Klop/skills/ux-interaksi/SKILL.md` untuk layar paywall

**Baca juga: `G:/Klop/bahasa/SKILL.md` untuk semua teks** (nama paket, tombol, penjelasan, notifikasi masa uji).

## Aturan inti

- **Harga dihitung per outlet**, bukan per omzet. Alasannya ada di dokumen lokal pemilik (`03_harga.md`), yang tidak ikut repo publik.
- **Paket (`03_harga.md` §2):**
  - Gratis selamanya: 1 outlet, semua fungsi inti cek selisih, 15 bahan pantauan, riwayat 3 bulan.
  - Pro: Rp39.000/bulan atau Rp349.000/tahun.
  - Usaha: Rp89.000/bulan atau Rp799.000/tahun, sampai 3 outlet.
  - Uji coba Pro 14 hari tanpa kartu.
- **Fungsi inti tidak pernah dikunci.** Yang dibatasi hanya volume dan fitur yang butuh server (link hitung karyawan).
- **Paywall lembut [D] (perlu disetujui pemilik):** muncul saat pengguna menyentuh batas (bahan ke-16, link karyawan, Rapor Menu), bukan saat membuka aplikasi. Selalu bisa ditutup, tanpa hitung mundur, tanpa menghapus data.
- **Satu halaman jujur "Gratis vs Pro".** Tanpa sales.
- **Jangan menyandingkan angka bahan hilang dengan harga Pro.** Temuan itu berasal dari fungsi gratis dan bisa terbaca sebagai janji hemat.
- **Bentuk paywall (dipilih pemilik, 24 Des 2026; menggantikan layar linimasa 23 Des):** lembar singkat dari bawah, dengan tabel perbandingan di dalamnya.
  - Judul dan butir pertama mengikuti fitur yang baru diketuk (link hitung, Rapor Menu, bahan ke-16).
  - "Bandingkan Gratis dan Pro" membuka tabel di lembar yang sama; dari situ bisa ke halaman "Pilih paket".
  - Belum pernah coba: harga hanya keterangan. Setelah masa coba dimulai, pengguna langsung dibawa ke fitur yang tadi diketuk.
  - Setelah masa coba: pilihan bulanan (terpilih) dan tahunan; nominal tertulis di tombol; "diperpanjang otomatis" dan cara berhenti di dekat tombol; ada "Pulihkan pembelian".
  - Harga harus terlihat tanpa menggulir, juga di layar 320×640.
  - Halaman "Pilih paket" berisi Gratis, Pro, dan Usaha. Uji coba hanya untuk Pro.
  - Uji coba diatur aplikasi, bukan uji coba bawaan Google Play.
- **Pembayaran hanya lewat Google Play Billing.** Untuk langganan, sebut hanya: kartu, e-wallet, pulsa operator tertentu, atau saldo Google Play. **QRIS, tunai, dan rekening virtual tidak bisa untuk langganan** (https://support.google.com/googleplay/answer/2651410?hl=id&co=GENIE.CountryCode%3DID, dibuka 23 Des 2026).
- **Perubahan harga atau batas paket** butuh data di `ilmu/03_harga_riset.md` dan persetujuan pemilik.

## Checklist selesai

- [ ] Angka sama persis dengan `03_harga.md`; bila berubah, `03_harga.md` diperbarui lebih dulu.
- [ ] Tidak ada fungsi inti yang terkunci.
- [ ] Paywall bisa ditutup dan tidak muncul di awal sesi.
- [ ] Hitungan baru diberi tanda (perkiraan) atau sumber.
- [ ] Hal yang belum pasti (`03_harga.md` §7, misalnya status PPN) tetap tercatat.
- [ ] Teks lolos `bahasa/SKILL.md`.

## Larangan

- Pembayaran di luar Google Play Billing untuk fitur digital.
- Dark pattern: hitung mundur palsu, tombol tutup tersembunyi, "harga coret" palsu, uji coba yang otomatis menagih tanpa pemberitahuan jelas.
- Mengunci impor, resep, hitung stok, penyebab, atau kartu WA di balik bayar.
- Klaim "hemat Rp…" atau persentase penghematan.
- Kartu Pro bergradien holografis, sparkle, atau istilah "Upgrade/Premium" di UI.
