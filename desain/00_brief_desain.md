# Brief desain sistem Kloply

Brief ini untuk agen desain dan dibuat 19 Des 2026.

## Produk

Baca `G:/Klop/00_konsep.md`, `01_mekanisme.md`, dan `02_rancangan_produk.md` (bagian navigasi).

Kloply adalah aplikasi Android untuk pemilik kafe dan resto kecil di Indonesia. Angka utamanya adalah **"Bahan hilang minggu ini: Rp…"**.

Pengguna:
- Pemilik usaha, usia 25–40, bukan akuntan.
- Barista atau kasir yang menghitung stok di dapur. Kondisinya: tangan sibuk dan basah, lampu redup di gudang atau kulkas.

Perangkat yang dipakai:
- Android kelas menengah hingga murah (RAM 3–4 GB).
- Sinyal kadang buruk.

Navigasi utama terdiri dari 4 tab bawah: **Beranda · Hitung · Catat · Menu**.

## Selera pemilik proyek

- **Glassmorphism.** Referensinya ada di `referensi_visual/ref_user_01_glass_orange.webp`.
- **Tidak flat.** Animasi harus profesional dan bermakna.
- **Bukan "AI slop".** Yang dimaksud: gradien ungu-biru generik, glow berlebihan, emoji, ilustrasi 3D tempelan, kartu seragam tanpa hierarki, dan efek yang tidak punya fungsi.

## Analisis gambar referensi

- **Latar dan panel:**
  - Latar abu terang hampir putih (#EEF0F3-an), dengan blob bulat buram warna abu-ungu (lavender keabuan) di belakang.
  - Panel kaca frosted terang: putih semi-transparan, blur latar, garis tepi putih tipis 1 px, bayangan sangat lembut. Sudut kartu sekitar 24 px, sudut chip berbentuk pil.
- **Satu aksen:** oranye (#F57C1F-an). Dipakai pada:
  - tab aktif (lingkaran oranye solid berisi ikon putih);
  - cincin progres (gradasi oranye);
  - bar makro;
  - chip terpilih;
  - tombol "Auto-Plan".
- **Tipografi:** sans-serif geometris netral. Angka besar tebal ("1,250") bersanding dengan satuan kecil abu ("/2,200kcal"). Label kecil berwarna abu.
- **Bottom nav:**
  - Pil kaca mengambang terpisah dari tepi layar.
  - Item aktif membesar menjadi lingkaran oranye yang sedikit menonjol.
  - Satu tombol tengah berikon sparkle (AI) dengan gradasi oranye pucat.
- **Komponen lain:**
  - Pemilih tanggal horizontal, hari terpilih berada di kartu kaca terangkat.
  - Chip filter dengan ikon ✓/×.
  - Daftar menu profil berupa baris kaca dengan chevron.
  - Kartu "Upgrade to Premium" dengan gradasi pastel holografis.
- **Hierarki:** angka besar → label kecil, ruang kosong lega, kontras teks sedang.

## Batasan wajib

1. **Kontras dan keterbacaan** di atas kaca harus lolos WCAG AA untuk teks: 4,5:1 untuk teks normal, 3:1 untuk teks besar dan ikon. Kaca terang sering gagal di sini.
2. **Performa blur di Android murah.**
   - `RenderEffect` hanya ada di API 31+.
   - Blur realtime berat.
   - Wajib ada fallback tanpa blur (kaca "palsu": solid semi-opak + noise/gradien halus) dan aturan kapan blur boleh dipakai.
3. **Warna status ada tiga:** hijau (aman), kuning (perhatikan), merah (cek).
   - Tidak boleh menuduh, dan merah tidak boleh mendominasi.
   - Status tidak boleh hanya dibedakan dari warna (ramah buta warna).
   - Warna status tidak boleh bentrok dengan warna aksen.
4. **Psikologi:** pengguna sedang melihat "uang hilang", jadi suasana visualnya harus tenang, jujur, dan memberi kendali, bukan panik.
5. **Mode gelap** dipertimbangkan, karena hitung stok sering dilakukan saat malam setelah tutup.
6. **Bahasa UI: Indonesia.** Format angka Rp memakai titik ribuan (Rp1.240.000). Label lebih panjang dari bahasa Inggris, jadi tata letak harus tahan teks panjang.
7. **Platform teknis belum diputuskan** (Flutter atau Jetpack Compose). Token desain harus netral platform, dengan catatan implementasi untuk keduanya.
8. **Sumber wajib nyata dan bisa dicek:**
   - pedoman resmi: Material 3, Apple HIG, WCAG;
   - artikel teknis;
   - tautan karya Dribbble, Behance, atau Mobbin yang benar-benar dibuka.

   Jangan mengarang klaim psikologi warna. Kalau buktinya lemah atau hanya folklore desain, katakan begitu.
