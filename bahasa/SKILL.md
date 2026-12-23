---
name: bahasa-kloply
description: Wajib dibaca sebelum menulis atau mengubah teks apa pun yang dilihat pengguna Kloply (label, tombol, error, empty state, dialog, snackbar, notifikasi, kartu WA, bantuan, paywall, listing dan screenshot Play Store) dalam bahasa Indonesia atau Inggris, dan sebelum menambah string resource atau bahasa baru.
---

# bahasa-kloply

Aturan bahasa untuk aplikasi Kloply. Struktur skill ini (router singkat + file rujukan) meniru pola `alvinindra/bahasa-skills` (MIT); isinya ditulis untuk Kloply.

## Kapan dibaca

| Pekerjaan | Baca |
|---|---|
| Teks layar apa pun | 00, 01, 02 |
| Error, empty state, konfirmasi, snackbar, notifikasi, paywall | 02 (template) + 00 §8 |
| Menambah/mengubah string di kode, plural, format angka | 03 |
| Listing Play Store, screenshot, ASO, grafis promo | 04 + 00 §9 |
| Menambah bahasa baru | 03 §7 + 01 |

File:
- `00_panduan_gaya.md`: suara, sapaan, kapital, tanda baca, angka/uang/tanggal, istilah asing, kata terlarang, sumber.
- `01_glosarium_ui.md`: EN → ID untuk tombol umum dan istilah domain Kloply.
- `02_pola_kalimat.md`: template mikro-copy ID + EN.
- `03_lokalisasi_teknis.md`: resource, kunci, placeholder, plural, formatter, pseudolocale, CI.
- `04_listing_play_store.md`: judul, deskripsi, headline screenshot, aturan Google Play.

## Checklist sebelum menyerahkan teks

**Isi dan nada**
- [ ] Bicara tentang **bahan dan catatan**, bukan orang. Tidak ada nama orang di notifikasi.
- [ ] Tidak ada kata terlarang (00 §9): pencurian, maling, pelaku, kecurangan, bukti (atas orang), terbaik, #1, janji hemat Rp/%.
- [ ] Rupiah dulu, persen kemudian. Ketidakpastian disebut (Pasti / Mungkin / Cek dulu).
- [ ] Tanpa "Selamat!", tanpa tanda seru beruntun, tanpa emoji di UI dan listing.

**Kata**
- [ ] Setiap istilah ada di 01_glosarium dan dipakai persis sama. Istilah baru → tambahkan ke glosarium dulu.
- [ ] Sapaan **kamu/-mu**, tidak dicampur "Anda". Judul dan teks penjelas menyapa langsung dengan nada santai dan ramah (00 §1 butir 7, keputusan pemilik 20 Des 2026). Tombol, label tab, dan label isian tetap tanpa kata ganti.
- [ ] Santai, bukan gaul: tanpa "nggak", "gimana", singkatan chat, atau seruan. Layar uang, hapus, dan cadangan tetap datar.
- [ ] Tombol = kata kerja hasil, 1–3 kata. Bukan OK, Ya/Tidak, Submit, Klik di sini.
- [ ] Sentence case. Label tanpa titik; kalimat utuh pakai titik.
- [ ] Ejaan: silakan, analisis, praktik, risiko, antre, kedaluwarsa, omzet.

**Pola**
- [ ] Error = apa terjadi + cara membereskan + tombol. Tidak menyalahkan pengguna. Tidak "gagal" sebelum pasti gagal.
- [ ] Empty state: tentukan jenisnya (belum ada / tidak cocok / gagal dimuat) + satu aksi nyata.
- [ ] Hapus yang bisa diurungkan → snackbar Urungkan, bukan dialog. Dialog hanya untuk yang permanen, menyebut objek dan akibat yang diketahui.
- [ ] Notifikasi: berita dulu; versi layar kunci tanpa Rp.

**Angka**
- [ ] `Rp1.240.000`, `8%`, `2,5 kg`, `19 Des 2026`, `21.30`, spasi sebelum satuan. Lewat fungsi format, tidak ditulis manual.

**Teknis**
- [ ] String ada di resource (strings.xml / ARB), dengan komentar konteks dan batas panjang.
- [ ] Tidak menyambung potongan kalimat; placeholder bernomor.
- [ ] Jumlah memakai plural (ID cukup `other`), nol ditangani dengan `if`.
- [ ] Diuji di layar 360 dp, font 200%, dan pseudolocale.
- [ ] Versi EN ditulis bersamaan, bukan belakangan.

**Listing toko**
- [ ] Judul ≤30, deskripsi singkat ≤80 (hitung dengan `wc -m`), deskripsi panjang ≤4.000.
- [ ] Headline screenshot ≤6 kata, tanpa harga/peringkat/merek lain, versi per bahasa.
- [ ] Fitur yang disebut benar-benar ada di versi yang dirilis.

## Bila aturan bertentangan

Urutan: kebijakan Google Play / hukum → 00_panduan_gaya → 01_glosarium → 02 template → selera penulis. Keputusan baru dicatat di file yang relevan dengan label **[K]** dan tanggal, bukan hanya di kode.
