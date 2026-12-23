---
name: ux-interaksi
description: Aturan alur dan interaksi Kloply: token durasi, easing dan spring, katalog 17 interaksi (pindah tab, tekan, count-up, container transform, skeleton shimmer, proses analisis impor, input hitung stok, sheet, snackbar Undo, empty state, error, onboarding dan momen Aha), haptic, reduced motion, dan anggaran performa HP murah. Pakai saat merancang alur layar, animasi, umpan balik, atau onboarding.
---

# Skill: UX dan interaksi

## Baca dulu

1. `G:/Klop/AGENTS.md`
2. **`G:/Klop/desain/04_perilaku_pengguna.md`: jawab kartu periksa §3 sebelum membuat apa pun** (keputusan pemilik, 24 Des 2026). Perilaku pengguna adalah pertimbangan utama.
2. **`G:/Klop/desain/00_aturan_tertinggi_uiux.md`: wajib paling awal.** Berisi aturan tertinggi (Apple HIG), aturan tertinggi kedua (Laws of UX, NN/g, principles.design), aturan pemilik (termasuk bingkai alur bertahap yang tetap), dan daftar periksa sebelum menyerahkan. Sebelum membuat komponen, cek "Catatan HIG per topik" di `00_desain_sistem.md`; bila topiknya belum ada, buka situs HIG, catat, lalu terapkan.
3. `G:/Klop/desain/02_motion_interaksi.md` (prinsip §1, token §2, katalog §3, larangan §4, performa §5)
3. `G:/Klop/desain/00_desain_sistem.md`
4. `G:/Klop/01_mekanisme.md` §1–3 (angka utama dan status), §7 (hitung stok, hitung buta, link), §11 (onboarding dan Aha)
5. `G:/Klop/02_rancangan_produk.md` §1 (navigasi), §4 (celah 1, 2, 11, 12, 19, 21)
6. `G:/Klop/desain/01_visual_warna.md` §6 (komponen yang dianimasikan)

**Baca juga: `G:/Klop/bahasa/SKILL.md` untuk semua teks** (langkah proses, empty state, error, snackbar, notifikasi).

## Aturan inti

- **Gerak menjelaskan, bukan menghias.** Setiap animasi menjawab: apa yang berubah, dari mana, ke mana.
- **Skema Standard M3**, bukan Expressive. Gerak spasial memakai spring (bisa diinterupsi); warna/opacity memakai spring effects (damping 1.0).
- **Angka uang dan nilai grafik tidak boleh memantul** (tanpa overshoot). Pakai tween `ease.enter` atau spring effects.
- **Batas durasi:** aksi sering ≤250 ms (input hitung ≤150 ms); satu koreografi ≤900 ms; tidak ada animasi UI >600 ms kecuali proses nyata.
- **Count-up "Bahan hilang"** dimulai dari angka periode lalu, sekali per laporan baru, tanpa haptic.
- **Jujur soal proses:** langkah nyata dengan angka nyata ("Mencocokkan menu 34/52"). Tanpa spinner untuk kerja <1 detik.
- **Tombol yang menunggu hasil** (server, layanan lain, kerja >1 detik): spinner di kiri dan label proses nyata, ukuran tetap, tekanan kedua diabaikan, pesan setelah 10 detik, pulih bila gagal. Cek **semua** tombol di layar. Rincian: `desain/00_aturan_tertinggi_uiux.md` butir 61.
- **Tombol belum siap:** Setup dan formulir dimulai tanpa pilihan bawaan; tombol abu sampai lengkap, dengan satu kalimat tentang yang kurang; bila ditekan, tunjukkan isiannya. Langkah yang boleh dilewati tetap aktif. Butir 62.
- **Waktu:** ikut zona waktu HP (WIB, WITA, WIT), tanpa detik, tanpa izin lokasi. Butir 63.
- **Bilah atas:** layar dengan tombol kembali memakai bilah yang menempel; tab utama ikut tergulir. Butir 64.
- **Daftar:** uji setiap layar dengan 100 baris. Butir 65.
- **Shimmer hanya di 2 tempat** (Beranda saat hitung ulang, Rapor Menu pertama kali), tunda 300 ms, tampil minimal 400 ms, satu sapuan per layar, berhenti di 10 detik dan diganti teks + persen. Data lokal tampil langsung.
- **Haptic** hanya untuk konfirmasi perubahan status dan ambang gestur. Fallback tanpa haptic, bukan `vibrate(ms)`. Tidak ada haptic pada angka kerugian. Hormati setelan sistem.
- **Reduced motion:** baca `ANIMATOR_DURATION_SCALE` / `MediaQueryData.disableAnimations`, plus setelan "Kurangi animasi" dan "Efek kaca" di aplikasi. Setiap animasi punya versi setara tanpa gerak.
- **Tidak memblokir input.** Pengguna selalu bisa mengetuk berikutnya.
- **Hitung stok:** solid, kontras tinggi, angka stok catatan tidak ditampilkan ke penghitung, validasi lembut tanpa dialog blokir, target <7 menit untuk 15 bahan.
- **Error impor:** tampil di langkah tempat terjadinya, warna oker untuk yang bisa diperbaiki, satu tombol perbaikan, tanpa shake layar.
- **Empty state:** ikon garis + satu kalimat + satu tombol tindakan.
- **Onboarding:** 6 langkah `01_mekanisme.md` §11, tanpa akun/KTP/rekening; Aha #1 tanpa hitung stok; tanpa confetti dan lencana.
- **Semua perubahan keadaan bergerak** (`02_motion_interaksi.md` §3.18): sakelar, segmen, navbar, buka-tutup, sheet, dan kartu gulir. Cek dengan mengukur posisi per ±50 ms, bukan hanya membaca kode.
- **Slider mengalir, tidak melompat per langkah.** Tombol geser mengejar jari per bingkai; yang dibulatkan hanya angka yang tampil (misal ke Rp100). Papan ketik tetap berpindah per langkah. Berlaku untuk semua isian geser baru.
- **Grafik balon** (Rapor Menu): bergerak sejak awal, memantul, tidak pernah bertumpuk, dan berhenti saat sheet terbuka atau di luar layar. Tombol "Hentikan gerakan"/"Gerakkan" selalu terlihat. Bila animasi dikurangi, awalnya diam (butir 67).
- **Layar sempit:** ikuti butir 66. Angka dengan satuan, harga, dan tombol tidak pecah baris; yang pindah adalah seluruh kelompoknya.
- **Efek aksi (hapus, tambah, simpan, setujui, kirim, salah isi):** pakai resep `desain/03_gerak_aksi_dan_suara.md` dan butir 69. Jangan membuat bunyi atau gerak baru di luar tabelnya. Bunyi dan getar bisa dimatikan.
- **Rentang waktu:** ikuti butir 70: pilihan siap pakai, kalender, dan panah maju mundur.
- **Performa:** animasikan hanya translation/scale/rotation/alpha; turun tingkat otomatis bila >5% frame lewat 16 ms.

## Checklist selesai

- [ ] Setiap interaksi ditulis dalam format: Pemicu → Animasi (properti · durasi · easing/spring) → Haptic → Reduced motion.
- [ ] Hanya token motion yang ada yang dipakai; nilai baru ditandai [D] (perlu disetujui pemilik).
- [ ] Diperiksa terhadap 16 larangan di `02_motion_interaksi.md` §4.
- [ ] Perilaku di tingkat perangkat Penuh / Hemat / Minimal ditulis.
- [ ] Alur diuji untuk satu tangan, tangan basah, lampu redup, dan sinyal hilang.
- [ ] Semua teks lolos `bahasa/SKILL.md`.
- [ ] Setiap tombol sudah digolongkan: langsung jadi, menunggu, atau belum siap; keadaan gagal dan sinyal lambat sudah dicoba.
- [ ] Setiap layar dicoba dengan 100 baris dan digulir sampai habis.
- [ ] Setiap jumlah bisa diketik dengan papan angka; "+" dan "−" bukan satu-satunya cara (butir 72).
- [ ] Sakelar di kanan dan seluruh barisnya bisa diketuk (butir 73).
- [ ] Keadaan kosong, sebagian terisi, gagal baca, dan keluar di tengah sudah dirancang (`desain/00_aturan_tertinggi_uiux.md` butir 56).

## Larangan

- Confetti, partikel, suara "tada", lencana berkilau.
- Angka kerugian memerah, berkedip, bergetar, berdenyut, atau memantul; count-up dari Rp0 setiap buka aplikasi.
- Parallax, blob latar bergerak (balon Rapor Menu adalah pengecualian atas permintaan pemilik), animasi radius blur, kaca bertumpuk.
- Shimmer dekoratif, spinner palsu, jeda buatan.
- Animasi masuk per item saat menggulir; shake seluruh layar.
- Lottie/Rive untuk hal yang bisa digambar kode, terutama di Beranda dan Hitung.
- Notifikasi lebih dari 3 kali per minggu atau berisi promo.
