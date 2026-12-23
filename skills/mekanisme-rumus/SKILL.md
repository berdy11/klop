---
name: mekanisme-rumus
description: Aturan untuk mengubah atau menerapkan rumus Kloply: seharusnya vs sebenarnya terpakai, yield dan satuan, harga rata-rata tertimbang, toleransi dan warna status, masa kalibrasi, kemungkinan penyebab, hitung stok, dan Rapor Menu (menu engineering). Pakai saat menyentuh angka, ambang, rumus, atau logika hitung, termasuk saat menulis kode hitungnya.
---

# Skill: mekanisme dan rumus

## Baca dulu

1. `G:/Klop/AGENTS.md`
2. `G:/Klop/01_mekanisme.md` (seluruhnya; §0 daftar perubahan v0.1→v0.2)
3. `G:/Klop/ilmu/01_food_cost_control.md` (terutama §2 yield, §4 valuation, §6 variance, §9 yang TIDAK ditemukan, §10 audit)
4. `G:/Klop/ilmu/02_menu_engineering.md` (§2 langkah K&S, §4 kondisi pakai, §5 kelemahan, §7 yang tidak ditemukan, §8 audit)
5. `G:/Klop/referensi/INDEX.md` dan `G:/Klop/referensi/INDEX_menu_engineering.md`
6. PDF di `G:/Klop/referensi/` untuk mengecek halaman yang dikutip

## Aturan inti

- **Label wajib:** setiap rumus/ambang diberi [S] + kode sumber + halaman ([EG] hlm. 264, [BK] hlm. 54, dst.) atau [D]. Singkatan sumber mengikuti `01_mekanisme.md` bagian atas.
- **Rumus inti** ada di `01_mekanisme.md` §2 dan tidak diubah tanpa sumber:
  - takaran beli = takaran bersih ÷ yield;
  - sebenarnya terpakai = stok awal + belanja + transfer masuk − transfer keluar − retur − stok akhir;
  - selisih tak terjelaskan = sebenarnya − seharusnya − dikeluarkan − terbuang tercatat;
  - Rp memakai harga rata-rata tertimbang per periode.
- **Terbuang tercatat tetap uang hilang.** Yang dikeluarkan dari biaya hanya makan karyawan dan promo/tester.
- **Tidak ada tabel susut wajar per kategori.** Toleransi berasal dari kalibrasi usaha itu sendiri (4 periode pertama, median selisih %) ditambah batas Rp. Angka 10% hanya batas awal berlabel "bukan standar".
- **Yield tanpa angka karangan.** Ayam dihitung per potong; bahan lain ditimbang sekali. Angka USDA hanya pembanding berlabel sumber.
- **Cut-off:** hitung stok dan potongan data penjualan di titik yang sama. Laporan selalu menyebut cakupan ("Bahan yang dihitung = X% biaya bahan").
- **Rapor Menu dihitung per kelompok menu.** Ambang popularitas (1/n) × 70% dibandingkan dengan persentase, bukan porsi. CM = harga jual bersih − modal resep. Ambang 70% dan acuan CM tertimbang adalah satu paket. Syarat tampil (≥14 hari, semua item punya modal) adalah [D].
- **Saran tindakan berupa simulasi**, bukan perintah dan bukan janji omzet.
- **Penyebab:** maksimal 3 per bahan, bahasa awam, label keyakinan Pasti / Mungkin / Cek dulu. Batas kemampuan (takaran dikurangi + penjualan tak dicatat bisa saling menutupi) wajib diakui di layar bantuan.
- **Bila `ilmu/` dan `01_mekanisme.md` berbeda**, catat perbedaannya; jangan memilih diam-diam.

## Checklist selesai

- [ ] Setiap rumus/ambang baru berlabel [S] (dengan halaman yang sudah dicek di PDF) atau [D].
- [ ] Contoh numerik dihitung ulang dan hasilnya cocok.
- [ ] Tabel perubahan di `01_mekanisme.md` §0 dan status versi diperbarui.
- [ ] Bagian "Yang masih terbuka" (§13) diperbarui.
- [ ] Dampak ke UI (warna status, teks penyebab) disebut di laporan untuk skill `ui-visual`/`ux-interaksi`.
- [ ] Keputusan baru ditandai [D] (perlu disetujui pemilik).

## Larangan

- Mengarang angka susut, yield, toleransi, atau gram satuan dapur.
- Menyebut aturan [D] sebagai "standar industri".
- Memakai angka dari blog vendor atau lampiran Stuchel hlm. 189–191 sebagai standar.
- Mengutip Kasavana & Smith dengan nomor halaman yang tidak bisa dicek.
- Logika yang menghitung atau menampilkan selisih per orang.
- Kata "pencurian" di teks penyebab.
