---
name: riset-perilaku-pengguna
description: Agen untuk meriset dan menerapkan perilaku pengguna sebelum membuat apa pun - cara memegang HP, jempol, malas, terburu-buru, lupa, terputus, salah tekan, takut salah, mengetik angka, lingkungan, dan kepercayaan. Berisi temuan yang sudah bersumber dan kartu periksa. Pakai sebelum merancang layar, alur, komponen, teks, atau menilai kenyamanan aplikasi.
---

# Skill: riset perilaku pengguna

Baca dulu `../agen-riset-dasar/SKILL.md`.

**Aturan inti:** jawab kartu periksa sebelum membuat. Layar mengikuti perilaku orang, bukan sebaliknya.

## Isian

| Isian | Contoh isi |
|---|---|
| `<PENGGUNA>` | Peran, usia, seberapa sering memakai |
| `<TEMPAT>` | Tempat kerja, cahaya, sinyal, tangan bebas atau tidak |
| `<TUGAS>` | 3 tugas yang paling sering |
| `<LAYAR>` | Berkas desain atau kode yang diperiksa |
| `<HASIL>` | Satu file temuan |

## Kartu periksa sebelum membuat

Jawab tertulis, satu baris per nomor.

1. **Siapa?** Peran apa, pertama kali atau sudah ke-50 kali?
2. **Di mana dan sedang apa?** Duduk, berdiri, berjalan, membawa barang?
3. **Tangan mana?** Bisa dengan satu jempol, kanan maupun kiri? Kalau basah?
4. **Seberapa terburu?** Bisa dipahami dalam sekali lirik?
5. **Berapa ketukan dan ketikan?** Tulis angkanya. Mana yang bisa dihapus?
6. **Kalau malas?** Apa hasilnya bila semua isian bawaan diterima begitu saja?
7. **Kalau tidak membaca?** Masih benar dari judul, angka, dan tombol saja?
8. **Kalau harus mengingat?** Apa yang bisa ditampilkan?
9. **Kalau terputus?** Apa yang tersimpan, dan di mana ia kembali?
10. **Kalau salah?** Salah tekan atau salah paham? Bisa diurungkan?
11. **Kalau kondisinya buruk?** Tanpa sinyal, HP murah, huruf 200%, silau, bising?
12. **Kenapa ia percaya?** Apa yang sudah ia dapat sebelum akun, izin, atau uang diminta?
13. **Kalau sering dipakai?** Apa jalan pintasnya?
14. **Apa buktinya?** Temuan mana yang dipakai, apa yang masih dugaan?

Bila nomor 5, 9, atau 10 belum terjawab, jangan mulai membuat.

## Temuan umum yang sudah bersumber

Dibuka 24 Des 2026. Umumnya bukan dari negara atau pengguna targetmu, jadi uji lagi.

| Variabel | Temuan | Sumber | Terapkan |
|---|---|---|---|
| Genggaman | Satu tangan 49%, ditopang 36%, dua tangan 15% (780 pengamatan, 2013). Genggaman sering berganti | 1 | Bisa selesai dengan satu jempol; jangan mengunci satu cara pegang |
| Kanan atau kiri | Dari yang satu tangan: jempol kanan 67%, kiri 33% | 1 | Tombol utama selebar layar |
| Letak | Tengah lebih teliti (7 mm cukup) daripada sudut (sekitar 12 mm) | 2 | Aksi penting tidak kecil di sudut |
| Ukuran HP | Titik nyaman bergeser menurut ukuran layar (607 perangkat, data gim, tren lemah sampai sedang) | 3 | Uji HP kecil dan besar |
| Ukuran target | 9,2 mm sekali ketuk, 9,6 mm beruntun (20 orang tidak kidal, 2006) | 4 | Aksi beruntun paling besar |
| Batas minimal | Android 48 dp dan jarak 8 dp; WCAG 2.2 AA 24 px | 5, 6 | 48 dp adalah lantai |
| Layar basah | Air terbaca sebagai sentuhan | 7 | Aksi besar tidak dari satu sentuhan nyasar |
| Isian bawaan | Efek sedang sampai besar, d = 0,68, 73.675 peserta; sangat beragam | 8 | Bawaan harus benar; tandai bila tebakan |
| Upaya | Baca, ketik, gulir, tunggu, dan ingat adalah biaya | 9 | Hitung lalu kurangi |
| Cepat | 0,1 detik langsung; 1 detik masih fokus; 10 detik batas | 10 | Simpan lokal dulu |
| Sesi | Rata-rata 71,56 detik sekali buka (4.125 orang, 2010–2011) | 11 | Satu tugas kecil per buka |
| Ingatan | Mengenali lebih mudah daripada mengingat | 12 | Tampilkan pilihan dan nilai terakhir |
| Membaca | 79% memindai (web, 1997); panduan jarang dibaca | 13, 14 | Kata penting di depan |
| Spanduk | Yang mirip iklan dilewati | 15 | Peringatan di dekat isiannya |
| Perhatian | Terpecah menjadi 4–8 detik saat bergerak (28 orang, 2005) | 16 | Satu langkah sekali lirik |
| Terputus | Jarang, tetapi tugas bisa sampai 4 kali lebih lama | 17 | Simpan tiap perubahan; kembali ke tempat yang sama |
| Salah | Salah tekan berbeda dengan salah paham | 18 | Urungkan dan batasan; perbaiki kata |
| Konfirmasi | Terlalu sering akan diabaikan | 19 | Hanya untuk yang permanen |
| Mengetik | 36,2 kata per menit, 74% dua jempol (37.370 relawan, banyak yang muda dan dari AS) | 20 | Tugas sering tanpa keyboard |
| Angka | Tombol tambah-kurang untuk perubahan kecil, ketik untuk angka lebar | 21 | Sediakan keduanya |
| Cahaya | Terang umumnya lebih terbaca, terutama huruf kecil; ada pengecualian | 22 | Sediakan terang dan gelap |
| Huruf besar | Android 14 sampai 200% | 23 | Uji setiap layar |
| Akun | Beri manfaat dulu, baru minta (pengamatan ahli) | 24 | Tawarkan setelah hasil pertama |
| Izin | 84% diterima; ditolak 10–23% menurut jenisnya (157 orang) | 25 | Minta saat fiturnya dipakai |
| Notifikasi | Rata-rata 63,5 per hari (15 orang, 2014) | 26 | Sedikit dan bisa langsung dikerjakan |
| Kebiasaan | Orang berharap sama dengan aplikasi lain | 27 | Pakai pola umum |

**Yang saling bertentangan:**
- Ukuran target berbeda antar-sumber. Pakai lantai platform, lalu perbesar aksi beruntun.
- "Terlalu banyak pilihan" tidak selalu merugikan. Urutkan dan beri cari, jangan asal memotong.
- Bawaan mengurangi kerja, tetapi bawaan yang salah cenderung dibiarkan.
- Satu tangan umum saat mengetuk, dua jempol umum saat mengetik.

**Belum ditemukan buktinya:** tangan berminyak atau bersarung, silau matahari langsung, HP yang dipakai bergantian.

## Cara meriset

1. Baca temuan di atas dan riset proyek yang ada. Jangan mengulang.
2. Tulis `<PENGGUNA>`, `<TEMPAT>`, dan `<TUGAS>`. Tandai yang masih dugaan.
3. Cari celahnya saja: perilaku khusus negara, pekerjaan, atau usia pengguna.
4. Utamakan penelitian asli, lalu pedoman resmi platform, lalu lembaga UX, baru vendor.
5. Catat jumlah peserta, tahun, perangkat, dan negara. Tanpa itu, sebut lemah.
6. Bila PDF tidak terbaca alat web, ambil teksnya (misal `pdftotext`) dan cek angkanya di sana.
7. Periksa `<LAYAR>` dengan kartu periksa. Hitung ketukan dan ketikan dari kode, bukan dari kesan.
8. Tulis paling banyak 10 celah: layar, masalah, dasar, usulan.
9. Usulkan uji lapangan untuk yang tidak ada buktinya. Amati orang bekerja; jangan hanya bertanya.

## Yang dicari saat memeriksa layar

- Ketikan hilang saat lembar tertutup atau aplikasi mati.
- Tombol yang sama berarti beda di layar lain, atau berganti arti di tempat yang sama.
- Isian wajib yang sebenarnya bisa menyusul.
- Teks yang menjanjikan lebih mudah dari kenyataannya ("satu ketuk").
- Pilihan yang harus diketik padahal datanya sudah ada.
- Akun, izin, atau uang diminta sebelum ada manfaat.
- Ikon tanpa nama dan gestur tanpa tombol.
- Urungkan yang kecil atau cepat hilang.
- Keterangan penting dalam huruf kecil.

## Hasil

1. Tabel per variabel: perilaku, bukti dan angka, artinya untuk layar, contoh.
2. Kartu periksa yang sudah disesuaikan.
3. Paling banyak 10 celah beserta usulannya.
4. Pertentangan antar-sumber dan dengan aturan proyek.
5. Daftar sumber, yang tidak bisa dibuka, dan yang belum terbukti.

## Larangan

- Menggambar satu "zona jempol" sebagai kebenaran untuk semua orang.
- Memakai data negara lain seolah-olah data pengguna sendiri.
- Memakai "pengguna malas" sebagai alasan menyembunyikan informasi penting, biaya, atau cara berhenti.
- Memakai kekuatan isian bawaan untuk mengarahkan pengguna ke pilihan yang merugikannya.
- Menyebut angka studi lama tanpa tahun dan jumlah peserta.

## Sumber

1. Hoober, UXmatters, 2013: https://www.uxmatters.com/mt/archives/2013/02/how-do-users-really-hold-mobile-devices.php
2. Hoober, UXmatters, 2017: https://www.uxmatters.com/mt/archives/2017/03/design-for-fingers-touch-and-people-part-1.php
3. Mayer dkk., ISS 2019: https://www.medien.ifi.lmu.de/pubdb/publications/pub/mayer2019findingthe/mayer2019findingthe.pdf
4. Parhi, Karlson, Bederson, MobileHCI 2006: https://www.microsoft.com/en-us/research/?p=155150
5. Google, Touch target size: https://support.google.com/accessibility/android/answer/7101858?hl=en
6. W3C, WCAG 2.2 SC 2.5.8: https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum.html
7. RainCheck, ICMI 2018: https://mynkgoel.github.io/publications/raincheck
8. Jachimowicz dkk., 2019: https://www.cambridge.org/core/product/67AF6972CFB52698A60B6BD94B70C2C0/core-reader
9. NN/g, Interaction Cost: https://www.nngroup.com/articles/interaction-cost-definition/
10. NN/g, Response Times: https://www.nngroup.com/articles/response-times-3-important-limits/
11. Böhmer dkk., MobileHCI 2011: https://www.brenthecht.com/papers/bhecht_mobilehci2011_sleepbirds.pdf
12. NN/g, Recognition vs Recall: https://www.nngroup.com/articles/recognition-and-recall/
13. NN/g, How Users Read, 1997: https://www.nngroup.com/articles/how-users-read-on-the-web/
14. NN/g, Paradox of the Active User: https://www.nngroup.com/articles/paradox-of-the-active-user/
15. NN/g, Banner Blindness, 2018: https://www.nngroup.com/articles/banner-blindness-old-and-new-findings/
16. Oulasvirta dkk., CHI 2005: https://www.interruptions.net/literature/Oulasvirta-CHI05-p919-oulasvirta.pdf
17. Leiva dkk., MobileHCI 2012: https://interruptions.net/literature/Leiva-MobileHCI12.pdf
18. NN/g, Slips: https://www.nngroup.com/articles/slips/
19. NN/g, Confirmation Dialogs: https://www.nngroup.com/articles/confirmation-dialog/
20. Palin dkk., MobileHCI 2019: https://userinterfaces.aalto.fi/typing37k
21. NN/g, Input Steppers: https://www.nngroup.com/articles/input-steppers/
22. NN/g, Dark Mode: https://www.nngroup.com/articles/dark-mode/
23. Android 14 features: https://developer.android.com/about/versions/14/features
24. NN/g, Login Walls, 2014: https://www.nngroup.com/articles/login-walls/
25. Bonné dkk., SOUPS 2017: https://research.google/pubs/exploring-decision-making-with-androids-runtime-permission-dialogs-using-in-context-surveys/
26. Pielot dkk., MobileHCI 2014: https://ic.unicamp.br/~oliveira/doc/MHCI2014_An-in-situ-study-of-mobile-phone-notifications.pdf
27. Laws of UX, Jakob's Law: https://lawsofux.com/jakobs-law/
