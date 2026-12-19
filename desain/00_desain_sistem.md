# Klop: desain sistem (ringkasan dan keputusan)

Status: **v0.1, 19 Des 2026**. Detail ada di dua dokumen sumber:
- `01_visual_warna.md`: warna, kaca, tipografi, komponen, larangan.
- `02_motion_interaksi.md`: token gerak, 17 interaksi, larangan, performa.

## Arah visual: "Jingga Senja di atas Batu Hangat"

- **Latar:** batu hangat, `#F3F1ED` untuk mode terang dan `#13110F` untuk mode gelap. Di belakangnya ada maksimal 2 blob statis.
- **Permukaan:** kaca beku putih dengan 3 tingkat elevasi. Kaca tidak boleh ditumpuk di atas kaca.
- **Aksen:** satu jingga, `#E8650F`. Jingga **hanya untuk aksi dan posisi**: tab aktif, tombol utama, chip terpilih, cincin progres. Jingga tidak dipakai untuk makna data, angka Rp, atau status.
  - Teks di atas jingga memakai tinta gelap `#1C1916` (kontras 5,25:1).
  - Putih di atas jingga hanya untuk ikon. Kontrasnya 3,33:1, dan angka ini sudah diverifikasi ulang dengan rumus WCAG.
- **Status:** selalu warna + bentuk + kata.
  - aman: hijau tua, ●✓
  - perhatikan: oker, ▲
  - cek: merah mawar, ◆
- **Angka "Bahan hilang"** ditulis dengan tinta netral, bukan merah. Tujuannya agar pengguna tenang, bukan panik.
- **Font:** Plus Jakarta Sans (OFL, dibuat Tokotype di Indonesia). Angka tabular wajib dicek pada file font sebelum UI dibangun. Kalau tidak berfungsi, angka memakai Inter.
- **Ikon:** Phosphor.
- **Ukuran sentuh:** minimal 48 dp. Tombol −/+ di layar hitung stok 56 dp.
- **Yang tidak ikut dari gambar referensi:** tombol sparkle/AI di nav dan kartu premium bergradien holografis. Keduanya termasuk pola AI slop.

## Arah gerak

- Memakai skema **Standard** Material 3, bukan Expressive. Nilai data (angka, batang grafik) tidak boleh memantul melewati nilai sebenarnya.
- Batas durasi:
  - aksi yang sering: ≤250 ms;
  - satu koreografi utuh: ≤900 ms.
- Count-up "Bahan hilang" dimulai dari angka periode lalu, hanya sekali per laporan baru, tanpa getaran.
- Impor dan analisis ditampilkan sebagai langkah nyata, bukan spinner palsu.
- Tidak ada confetti.
- Pengaturan di dalam aplikasi: **"Kurangi animasi"** dan **"Efek kaca"**.

## Keputusan atas perbedaan antar-dokumen

**Kapan blur sungguhan dipakai.** Dokumen visual mematikan blur hanya untuk perangkat dengan RAM ≤3 GB. Dokumen gerak sudah memakai kaca palsu sejak RAM 3–5 GB.

**Keputusan: ikuti tabel tingkat perangkat di `02_motion_interaksi.md` §5.2.** Blur sungguhan hanya di tingkat **Penuh**, yaitu API ≥31, RAM ≥6 GB, bukan perangkat low-RAM, dan tidak dalam mode hemat baterai. Itu pun maksimal 2 lapis, yaitu pil nav dan sheet.

Alasannya: target pengguna kebanyakan memakai HP kelas menengah ke bawah, dan kaca palsu tampilannya hampir sama dengan biaya hampir nol. Bagian `01_visual_warna.md` §3.3 butir 3 harus dibaca sesuai keputusan ini.

## Yang belum diverifikasi

- Angka tabular Plus Jakarta Sans pada file font yang benar-benar dipakai.
- Halaman Apple HIG, m3.material.io, Behance, dan Mobbin tidak bisa dibaca agen. Sebagai gantinya dipakai dokumen MDC di GitHub dan Android Developers.
- Ambang tingkat perangkat (RAM 6 GB, 5% frame lambat) adalah keputusan Klop, bukan standar. Perlu diuji di HP murah sungguhan.
