---
name: backend-data
description: Aturan data dan backend Kloply: offline-first, data sebagai event append-only, data bersama pemilik dan kepala cabang, satu relay kecil untuk link hitung karyawan, verifikasi langganan Google Play, Supabase, UU PDP, dan larangan menyimpan rahasia di repo. Pakai saat merancang skema data, sinkronisasi, cadangan, server, atau menyentuh kunci dan kredensial.
---

# Skill: backend dan data

> **Status:** proyek Supabase "Kloply" (Singapura, gratis) sudah berjalan sejak Des 2026. Akun, cadangan, dan link hitung menyala; langganan dan cabang belum. Rinciannya di `server/usaha/README.md`, `server/relay/README.md`, `server/langganan/README.md`, `server/baca/README.md`, dan `server/email/README.md`. Berkas SQL yang sudah terpasang tidak diubah: perubahan ditulis sebagai berkas baru, dan dipasang hanya dengan izin pemilik.

## Baca dulu

1. `G:/Klop/AGENTS.md`
2. `G:/Klop/01_mekanisme.md` §7 (hitung buta, link hitung 12 jam, persetujuan), §9 (jejak bukti, revisi tercatat, UU PDP), §12 (offline, append-only, cadangan Drive, relay)
3. `G:/Klop/catatan_backend_awal.md` (perkiraan volume, batas Supabase gratis, keputusan sementara)
4. `G:/Klop/02_rancangan_produk.md` §4 celah 13, 14, 20, 21, 22
5. `G:/Klop/03_harga.md` §5 dan `G:/Klop/skills/harga-paywall/SKILL.md` bila menyentuh langganan

## Aturan inti (dari dokumen)

- **Offline-first.** Semua fungsi inti berjalan tanpa internet. Data utama (resep, penjualan, hitung stok, riwayat) ada di HP pengguna.
- **Event append-only.** Data disimpan sebagai rangkaian kejadian yang hanya bertambah, tidak pernah ditimpa. Revisi adalah kejadian baru dengan siapa, kapan, dan dari mana.
- **Tidak ada perubahan diam-diam** pada angka. Hasil hitung terkunci setelah dikirim.
- **Cadangan = data bersama di server**, hanya bagi yang masuk dengan akun. Tanpa akun, data tetap di HP dan aplikasi mengingatkan risikonya.
- **Server hanya untuk empat hal:**
  1. relay link hitung karyawan (berlaku 12 jam, dihapus setelah diterima pemilik);
  2. verifikasi langganan Google Play.
  3. data usaha yang dipakai bersama pemilik dan kepala cabang (`server/usaha/`).
  4. perantara AI (OpenAI) untuk laporan penjualan yang tidak dikenali HP, hanya bagi yang masuk dan menyetujuinya (`server/baca/`; keputusan pemilik, 26 Des 2026). Isinya tidak disimpan, dan setiap angka dicocokkan dengan laporan aslinya di HP sebelum ditampilkan.
- **Data usaha hanya disimpan di server bila pengguna masuk dengan akun,** dibatasi per cabang oleh database, dan terhapus saat akun dihapus. Keputusan pemilik, 23 Des 2026; menggantikan "tidak disimpan permanen di server".
- **Server memakai Supabase** (keputusan pemilik, 23 Des 2026). Batas paket gratis wajib dicek ulang di https://supabase.com/pricing sebelum dipakai. Risiko jeda otomatis setelah 1 minggu tidak aktif: pindah ke Pro sebelum ada pelanggan berbayar.
- **UU PDP:** data minimal, hanya nama panggilan, bisa dihapus. Mode per shift tanpa nama sebagai bawaan.
- **Tanpa akun wajib** untuk pemilik maupun karyawan (link hitung tanpa akun).

## Checklist selesai

- [ ] Perkiraan ukuran data dan biaya dihitung ulang dan diberi tanda (perkiraan).
- [ ] Batas layanan pihak ketiga dicek di halaman resmi dengan tanggal akses.
- [ ] Alur saat offline, saat relay mati, dan saat proyek server dijeda sudah ditulis.
- [ ] Data yang keluar dari HP didaftar satu per satu beserta masa simpannya.
- [ ] Tidak ada kunci, token, keystore, atau `.env` bernilai asli di folder proyek; hanya contoh berisi placeholder.
- [ ] Keputusan baru ditandai [D] (perlu disetujui pemilik).

## Larangan

- Menyimpan rahasia atau kredensial di repo, di dokumen, atau di kode.
- Mengirim data usaha ke server sebelum pengguna masuk dengan akun, atau menyimpannya setelah akun dihapus.
- Menimpa atau menghapus kejadian lama untuk "membetulkan" angka.
- Fitur yang wajib online untuk fungsi inti.
- Menambah layanan pihak ketiga (analitik, iklan, pelacak) tanpa alasan tertulis dan persetujuan pemilik.
- Integrasi API kasir di tahap awal.
