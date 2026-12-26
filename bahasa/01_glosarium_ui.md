# Kloply: glosarium UI (EN → ID)

Status: **v0.1, 19 Des 2026**. Aturan: **satu konsep = satu kata di semua layar.** Kata baru masuk ke sini dulu, baru ke resource.

Kode sumber (rincian di 00_panduan_gaya §11):
- **BS** = bahasa-skills (bahasa-website / padanan-istilah)
- **MS** = Microsoft Indonesian Style Guide
- **KON** = 00_konsep.md / 01_mekanisme.md
- **K** = keputusan Kloply
- **[umum]** = lazim di Android/aplikasi Indonesia, tidak diverifikasi ke glosarium resmi

Kolom "Hindari" berisi bentuk yang tidak boleh muncul di UI Kloply, walaupun mungkin benar di produk lain.

## A. Akun, akses, sistem

| # | EN | ID dipakai | Hindari | Catatan / sumber |
|---|---|---|---|---|
| 1 | Log in / Sign in | **Masuk** | Login, Log in, Sign in | BS |
| 2 | Sign up / Register | **Daftar** | Sign up, Registrasi | BS. Kloply di awal tanpa akun; dipakai saat langganan/cadangan |
| 3 | Log out / Sign out | **Keluar** | Logout, Log out | BS |
| 4 | Sign in with Google | **Masuk dengan Google** | Login via Google | BS |
| 5 | Account | **Akun** | Account | BS (LAZIM) |
| 6 | Password | **Kata sandi** | Password, sandi lewat | BS |
| 7 | Username | **Nama pengguna** | Username | BS |
| 8 | Nickname | **Nama panggilan** | Nickname, alias | KON (UU PDP: hanya nama panggilan) |
| 9 | Profile | **Profil** | Profile | [umum] |
| 10 | Settings | **Pengaturan** | Setelan, Setting | BS |
| 11 | Permission | **Izin** | Permission, akses | [umum] |
| 12 | Allow | **Izinkan** | Allow, Boleh | [umum] |
| 13 | Deny / Don't allow | **Jangan izinkan** | Tolak (terlalu keras) | [umum] |
| 14 | Notifications | **Notifikasi** | Pemberitahuan (boleh di teks panjang, tidak di label) | K |
| 15 | Language | **Bahasa** | — | [umum] |
| 16 | Dark mode / Light mode | **Mode gelap / Mode terang** | Dark mode, Tema gelap | K |
| 16a | Sound effects | **Suara** | Sound, Efek suara, Bunyi | K, `desain/03` §10 |
| 16b | Haptics / Vibration | **Getaran** | Haptic, Getar (di label) | K |
| 16c | Appearance and sound | **Tampilan dan suara** | Tema, Appearance | K. Judul kelompok di Lainnya |
| 17 | Reduce motion | **Kurangi animasi** | Reduce motion | K, 00_desain_sistem |
| 18 | Glass effect | **Efek kaca** | Glassmorphism, Efek blur | K, 00_desain_sistem |
| 19 | Help | **Bantuan** | Help, Pusat bantuan (boleh untuk halaman penuh) | [umum] |
| 20 | Send feedback / Report a problem | **Kirim masalah ke WA** | Feedback, Lapor bug | KON (02 celah #19) |
| 21 | About | **Tentang Kloply** | About | [umum] |
| 22 | Privacy policy | **Kebijakan privasi** | Privacy policy | [umum] |
| 23 | Terms of service | **Ketentuan layanan** | Syarat & ketentuan berlaku, ToS | K |
| 24 | Version | **Versi** | — | [umum] |
| 25 | Offline | **Tanpa internet** | Luring, Offline | K. "Luring" benar (BS) tetapi jarang dipahami pemilik kafe |
| 26 | Online | **Terhubung** | Daring, Online | K |
| 27 | No connection | **Tidak ada koneksi internet** | Jaringan error | K |
| 28 | Sync / Syncing | **Sinkronkan / Menyinkronkan…** | Sync, Sinkronisasi (sebagai tombol) | K |
| 29 | Backup | **Cadangan** (benda), **Cadangkan** (tombol) | Backup | K |
| 30 | Restore | **Pulihkan** | Restore, Kembalikan | [umum] |
| 31 | Update (app) | **Perbarui** (tombol), **Pembaruan** (benda) | Update, Upgrade | BS |
| 32 | Storage | **Penyimpanan** | Storage, Memori | MS |
| 33 | Device | **HP** (teks santai), **Perangkat** (pengaturan teknis) | Gawai, Device | K. BS: "perangkat"; "gawai" ditolak |
| 34 | Email | **Email** | Surel, E-mail | K. "Surel" (BS: TUMBUH) jarang dipakai pengguna |
| 35 | Link | **Link** | Tautan | K. Pengguna terbiasa "link" dari WA; BS mencatat "tautan" LAZIM, Kloply menyimpang dengan sengaja |
| 36 | Share | **Bagikan** | Share | [umum] |
| 37 | Copy / Copied | **Salin / Disalin** | Copy, Tersalin | [umum] |
| 38 | Camera | **Kamera** | — | — |
| 39 | Photo | **Foto** | Gambar (untuk foto nota) | K |
| 40 | Scan | **Pindai** | Scan | BS. Jarang dipakai; OCR ditulis "Baca foto" |

## B. Aksi umum (tombol)

| # | EN | ID dipakai | Hindari | Catatan / sumber |
|---|---|---|---|---|
| 41 | Save | **Simpan** | Save, Simpan data | BS |
| 42 | Save changes | **Simpan perubahan** | — | BS |
| 43 | Cancel | **Batal** | Cancel, Batalkan (untuk tombol dialog) | BS. "Batalkan" hanya untuk membatalkan sesuatu yang sedang berjalan: "Batalkan impor" |
| 44 | Delete | **Hapus** | Delete, Buang | BS |
| 45 | Remove (from list) | **Keluarkan** / **Hapus dari daftar** | Remove | K. Beda dengan menghapus data |
| 46 | Edit | **Ubah** | Edit, Sunting | BS ("pilih satu"). K memilih "Ubah" |
| 47 | Add | **Tambah** | Add, Tambahkan (di tombol) | [umum]. Tombol: "Tambah bahan" |
| 48 | Create / New | **Buat** / **Baru** | Create, New | [umum] |
| 49 | Undo | **Urungkan** | Undo, Batalkan | K |
| 50 | Redo | **Ulangi** | Redo | [umum]; jarang dipakai |
| 51 | Retry / Try again | **Coba lagi** | Retry, Ulangi | BS |
| 52 | Next | **Lanjut** | Next, Berikutnya (boleh untuk navigasi halaman data) | BS |
| 53 | Back | **Kembali** | Back | BS |
| 54 | Done | **Selesai** | Done | [umum] |
| 55 | Continue | **Lanjutkan** | Continue | K. "Lanjut" = langkah berikut di alur; "Lanjutkan" = meneruskan yang terhenti |
| 56 | Skip | **Lewati** | Skip | [umum] |
| 57 | Close | **Tutup** | Close | [umum] |
| 58 | Confirm | **Pakai kata kerja hasil** ("Setujui hitungan") | Konfirmasi, OK | BS: tombol menyebut hasil |
| 59 | Submit | **Kirim** atau kata kerja hasil | Submit | BS |
| 60 | Send | **Kirim** | Send | BS |
| 61 | Search | **Cari** | Search | BS |
| 62 | Filter | **Saring** (tombol), **Filter** (chip/label) | — | K. Keduanya lazim; label chip "Filter" lebih cepat dikenali |
| 63 | Clear filters | **Hapus filter** | Reset filter | BS |
| 64 | Sort | **Urutkan** | Sort | [umum] |
| 65 | Select / Select all | **Pilih / Pilih semua** | Select | [umum] |
| 66 | Upload | **Unggah** | Upload | BS |
| 67 | Download | **Unduh** | Download | BS |
| 68 | Import | **Impor** | Import | [umum] |
| 69 | Export | **Ekspor** | Export | [umum] |
| 70 | Open | **Buka** | Open | [umum] |
| 71 | View details / See more | **Lihat detail** / **Lihat semua** | Selengkapnya (boleh untuk teks terpotong) | BS ("Lihat detail paket") |
| 72 | Learn more | **Pelajari** / sebut topiknya ("Cara hitung selisih") | Learn more, Klik di sini | BS: link menyebut tujuannya |
| 73 | Refresh | **Muat ulang** | Refresh | [umum] |
| 74 | Show / Hide | **Tampilkan / Sembunyikan** | Show, Hide | [umum] |
| 75 | Enable / Disable | **Aktifkan / Matikan** | Nonaktifkan (boleh), Disable | K |
| 76 | Turn on / Turn off (toggle label) | label tanpa kata kerja: "Efek kaca" + sakelar | "Aktifkan efek kaca" di samping sakelar | K |
| 77 | Approve | **Setujui** | Approve, ACC | K (hitung karyawan) |
| 78 | Reject | **Minta hitung ulang** | Tolak | K. Tidak menuduh penghitung |
| 79 | Got it | **Mengerti** | Oke, Siap, Got it | K |
| 80 | Allow later / Not now | **Nanti saja** | Tidak, Lain kali | [umum] |
| 81 | Start | **Mulai** | Start | [umum] |
| 82 | Pause | **Jeda** | Pause | KON (mode jeda) |
| 83 | Resume | **Lanjutkan** | Resume | K |
| 84 | Print | **Cetak** | Print | [umum] |
| 85 | Optional | **(opsional)** di belakang label | tanda bintang pada wajib saja | BS-ux |
| 86 | Required | (tidak ditulis; yang opsional yang ditandai) | * Wajib | BS-ux |

## C. Status dan umpan balik

| # | EN | ID dipakai | Hindari | Catatan / sumber |
|---|---|---|---|---|
| 87 | Loading… | **Memuat…** (atau langkah nyata: "Membaca 412 baris…") | Loading, Mohon tunggu | K, 00_desain_sistem (bukan spinner palsu) |
| 88 | Saved | **Tersimpan** | Berhasil disimpan! | K |
| 89 | Deleted | **Dihapus** | Terhapus (boleh), Berhasil dihapus | K |
| 90 | Success | (sebut hasilnya: "412 penjualan masuk") | Sukses!, Berhasil! | BS: hasil + detail kunci |
| 91 | Failed | **Gagal** + sebab | Error, Gagal total | MS ("Gagal…", "Tidak dapat…") |
| 92 | Error (sebagai kata benda di UI) | (hindari; jelaskan masalahnya) | Error, Galat, Terjadi kesalahan (sendirian) | BS |
| 93 | Warning | (pakai status Kloply: Selisih sedang) | Peringatan!, Awas | K |
| 94 | Pending | **Menunggu** | Pending | K ("Menunggu disetujui") |
| 95 | In progress | **Sedang berjalan** | On progress, Proses | K |
| 96 | Draft | **Draf** | Draft | [umum] |
| 97 | Empty | **Belum ada …** | Kosong, Tidak ada data | BS (tiga jenis empty state) |
| 98 | No results | **Tidak ada … yang cocok** | Data tidak ditemukan | BS |
| 99 | Expired | **Kedaluwarsa** / **Sudah tidak berlaku** | Kadaluarsa, Expired | KBBI: "kedaluwarsa". Untuk link: "Link sudah tidak berlaku" |
| 100 | Today / Yesterday / This week | **Hari ini / Kemarin / Minggu ini** | — | [umum] |
| 101 | Last week | **Minggu lalu** | Pekan lalu (boleh di teks panjang) | K |

## D. Langganan dan pembayaran

| # | EN | ID dipakai | Hindari | Catatan / sumber |
|---|---|---|---|---|
| 102 | Free (plan) | **Gratis** | Free, Basic | 03_harga |
| 103 | Pro / Business (plans) | **Pro / Usaha** | Premium, Bisnis | 03_harga |
| 104 | Subscription | **Langganan** | Subscription | [umum] |
| 105 | Subscribe | **Langganan Pro** (tombol menyebut paket + harga bila ada ruang) | Upgrade, Beli sekarang | BS (tombol bayar menyebut nominal) |
| 106 | Free trial | **Coba Pro gratis 14 hari** | Trial, Uji coba gratis! | 03_harga |
| 107 | Restore purchases | **Pulihkan langganan** | Restore purchase | K |
| 108 | Manage subscription | **Atur langganan** | Manage | K |
| 109 | Cancel subscription | **Berhenti langganan** | Unsubscribe, Batalkan langganan (boleh) | K |
| 110 | per month / per year | **/bulan**, **/tahun** (Rp39.000/bulan) | /bln, per bln | K |

## E. Istilah domain Kloply (wajib sama dengan 00_konsep §6 dan 01_mekanisme)

| # | EN (istilah teknis) | ID dipakai | EN UI (locale en) | Hindari di UI | Catatan |
|---|---|---|---|---|---|
| 111 | Variance | **Selisih** | Gap | variance, deviasi | KON |
| 112 | Shrinkage / loss | **Bocor** (kata kerja/sifat), **Bahan hilang** (angka utama) | Stock lost | susut (kecuali konteks hasil bersih), kerugian | KON. Angka utama: "Bahan hilang minggu ini" |
| 113 | Explained loss | **Sudah jelas sebabnya** | Cause known | — | KON 01 §1 |
| 114 | Unexplained variance | **Belum jelas** (sebabnya) | Cause unknown | tak terjelaskan, misterius | KON |
| 115 | Theoretical usage | **Seharusnya terpakai** | Should have used | pemakaian teoretis | KON |
| 116 | Actual usage | **Sebenarnya terpakai** | Actually used | pemakaian aktual | KON |
| 117 | Recorded (POS) | **Tercatat** | Recorded | — | — |
| 118 | Stock count / stock opname | **Hitung stok** | Stock count | stok opname, SO, inventarisasi | KON |
| 119 | Opening / closing stock | **Stok awal / stok akhir** | Opening / closing stock | saldo awal | KON |
| 120 | Purchases / receiving | **Belanja masuk** (daftar), **Belanja** (tab/aksi) | Purchases | pembelian, PO, receiving | KON |
| 121 | Waste / spoilage | **Terbuang** (basi / tumpah / gagal) | Wasted | waste, sampah | KON |
| 122 | Staff meal / promo / tester | **Makan karyawan / Promo / Tester** → "Dikeluarkan dari biaya" | Staff meal / Promo / Tester | — | KON 01 §2 |
| 123 | Standard recipe | **Resep** (benda), **Takaran** (jumlah per porsi) | Recipe / Portion | standar resep, BOM | KON |
| 124 | Yield | **Hasil bersih** | Usable part | yield, rendemen | KON |
| 125 | Yield test | **Timbang sekali** | Weigh once | yield test | KON 01 §4 |
| 126 | Portion test | **Uji takar** (nama fitur, U kapital) | Portion check | uji porsi, test takar | KON 02 §5 |
| 127 | COGS / HPP | **Modal per porsi** + "HPP" kecil di sebelahnya | Cost per serving | COGS, harga pokok penjualan | KON |
| 128 | Food cost % | **Porsi modal dari harga jual** | Cost share of price | food cost | KON. Label sempit: "Modal/harga" |
| 129 | Contribution margin | **Untung per porsi** | Profit per serving | CM, margin kontribusi | KON 01 §10 |
| 130 | Menu engineering | **Rapor Menu** | Menu report card | menu engineering | KON |
| 131 | Star | **Andalan** | Winner | Bintang | KON |
| 132 | Plowhorse | **Laris, untung tipis** | Popular, thin profit | Kuda bajak | KON |
| 133 | Puzzle | **Untung besar, kurang laku** | High profit, slow seller | Teka-teki | KON |
| 134 | Dog | **Kurang laku, untung kecil** | Slow seller, low profit | Anjing, Menu gagal | KON |
| 135 | Menu group | **Kelompok menu** | Menu group | kategori (bentrok dengan kategori Rapor) | K |
| 136 | Ingredient | **Bahan** | Ingredient | item, SKU, barang | K |
| 137 | Tracked ingredient | **Bahan pantauan** | Tracked ingredient | — | 03_harga |
| 138 | Semi-finished item | **Bahan setengah jadi** | Prep item | — | KON |
| 139 | Pack size / unit | **Kemasan** / **Satuan** | Pack / Unit | UOM | KON 01 §4 |
| 140 | Kitchen measure | **Satuan dapur** (sdm, gelas, centong) | Kitchen measure | — | KON |
| 141 | Sales | **Penjualan** | Sales | omset (ejaan) | — |
| 142 | Revenue | **Omzet** | Revenue | omset | KBBI: "omzet" |
| 143 | POS | **Kasir** / **aplikasi kasir** | POS app | POS, mesin kasir | K |
| 144 | End-of-day recap (manual) | **Rekap tutup toko** | End-of-day recap | closing | KON |
| 145 | Cut-off time | **Jam hitung** | Count time | cut-off | K. Satu jam tetap tiap periode |
| 146 | Period | **Periode** | Period | — | — |
| 147 | Void | **Void** (dengan bantuan "transaksi dibatalkan setelah dicatat") | Void | Batal (bentrok dengan tombol Batal) | K |
| 148 | Refund | **Refund** (bantuan: "pengembalian dana") | Refund | — | K. Istilah kasir Indonesia; BS menyarankan "pengembalian dana" untuk teks umum |
| 149 | Variant | **Varian** | Variant | — | — |
| 150 | Modifier / add-on | **Tambahan** (extra shot, less sugar) | Add-on | modifier | K |
| 151 | Bundle | **Paket** | Bundle | combo | KON |
| 152 | Needs matching | **Perlu dicocokkan** | Needs matching | unmapped | KON |
| 153 | Ignore (consignment item) | **Abaikan** | Ignore | — | KON |
| 154 | Blind count | **Tanpa melihat stok catatan** (bukan "hitung buta") | Blind count | — | KON |
| 155 | Count link | **Link hitung** | Count link | — | KON |
| 156 | Awaiting approval | **Menunggu disetujui** | Awaiting approval | pending | KON |
| 157 | Spot check | **Cek silang** | Spot check | audit | KON |
| 158 | Calibration period | **Masa kalibrasi** | Learning period | — | KON |
| 159 | Default threshold | **Batas awal, bukan standar** | Starting limit, not a standard | — | KON 01 §3 |
| 160 | Rp threshold | **Batas Rp** | Amount limit | — | KON |
| 161 | Status: ok / watch / check | **Aman / Selisih sedang / Selisih besar** ([D] usulan 20 Des 2026, perlu disetujui pemilik; sebelumnya Aman / Perhatikan / Cek) | OK / Medium gap / Big gap | Bahaya, Kritis, Merah | KON, 00_desain_sistem |
| 162 | Confidence: certain / likely / verify | **Pasti / Mungkin / Cek dulu** | Sure / Likely / Verify first | — | KON |
| 163 | Possible cause | **Kemungkinan sebabnya** | Possible cause | penyebab (tanpa "kemungkinan") | KON |
| 164 | Coverage | **Bahan yang dihitung = X% biaya bahan** | Counted = X% of ingredient cost | coverage | KON 01 §2 |
| 165 | Audit trail | **Riwayat perubahan** (siapa, kapan, dari mana) | History | audit trail, log | KON |
| 166 | Revision | **Revisi** | Edit history | — | — |
| 167 | Team note | **Catatan tim** | Team note | — | KON |
| 168 | Owner version / Team version | **Versi Pemilik / Versi Tim** | Owner / Team version | — | KON |
| 169 | WA report card | **Kartu WA** · tombol **Kirim ke WA** | Share to WhatsApp | — | KON. "WhatsApp" ditulis penuh hanya di teks izin/bantuan |
| 170 | Price alert | **Peringatan harga** | Price alert | — | KON |
| 171 | Supplier | **Pemasok** | Supplier | vendor | K (selaras 01_mekanisme "retur ke pemasok") |
| 172 | Return to supplier | **Retur ke pemasok** | Return to supplier | — | KON |
| 173 | Transfer between branches | **Pindah bahan** (dari cabang, ke cabang) | Move stock (from a branch, to a branch) | mutasi | KON; [D] 23 Des 2026: "cabang" menggantikan "outlet" |
| 174 | Outlet | **Outlet** | Outlet | cabang (boleh di teks bantuan) | 03_harga |
| 175 | Matched (brand word) | **klop** ("Minggu ini 92% klop") | 92% matched | — | KON |
| 176 | Simulation | **Simulasi** | Simulation | saran (untuk angka harga) | KON 01 §10 |
| 177 | Safe sales floor | **Batas aman penjualan** | Break-even sales | — | KON |
| 178 | Borderline | **Nyaris {kelompok}** bila sedikit lagi naik, **Rawan turun** bila sedikit lagi turun (bukan "di perbatasan") | Borderline | — | KON |
| 179 | Report period | **Periode laporan** · **Laporan terbaru** · **Laporan sebelumnya** · **{n} laporan terakhir** | Report period | "minggu lalu", "{n} minggu" (hitung stok tidak selalu seminggu sekali) | [D] 24 Des 2026 |
| 180 | Counted by (unit) | **Dihitung per** {pak, kotak, kg} | Counted by | satuan hitung | [D] 24 Des 2026 |
| 181 | Start / stop counting an ingredient | **{bahan} ikut dihitung** / **{bahan} tidak dihitung lagi** | Counting / no longer counted | "dihapus" (bahannya tetap ada di resep) | [D] 24 Des 2026 |
| 182 | Team card heading | **Yang perlu kita cek bareng** (kartu WA Versi Tim) | Let's check these together | "Bahan bocor", nama orang, rupiah | [D] 24 Des 2026, dari prototipe |
| 183 | Provisional figures | **Angka sementara** (kartu WA, bila catatan penjualan atau resepnya belum lengkap) | Provisional | "estimasi", "draf" | [D] 24 Des 2026 |
| 184 | Copy link | **Salin link** · **Link disalin** | Copy link | "tautan", "copy" | [D] 24 Des 2026, dari prototipe |
| 185 | Request a recount | **Minta hitung ulang** | Ask for a recount | "tolak hitungan" (menuduh) | [D] 24 Des 2026, dari prototipe |
| 186 | Two counts on one link | **Ada {n} hitungan** · **Pilih yang dipakai** · **Yang berbeda** | {n} counts · Choose which to use | "konflik", "bentrok" | Pemilik memilih (24 Des 2026); katanya [D] |
| 187 | Unlikely count | **Jauh dari hitungan lalu, {angka}. Mungkin salah ketik.** | Far from the last count. Possibly a typo. | "salah", nama orang | [D] 24 Des 2026, dari prototipe |
| 188 | Nicknames | **Nama panggilan karyawan** · **Dihitung {nama}** | Staff nicknames | "akun karyawan", "pelaku" | [D] 24 Des 2026 |
| 189 | Tap to start counting (judul kartu link di WhatsApp) | **Ketuk untuk mulai hitung** · **Cukup dari HP-mu, tanpa akun dan tanpa aplikasi.** | Tap to start counting | "Klik di sini" | [D] 25 Des 2026 |
| 190 | Import sales | **Dari file kasir** · **Tempel catatan** | From a POS file · Paste notes | "Impor", "Upload" | [D] 25 Des 2026 |
| 191 | Match menu names | **Cocokkan nama menu** · **Perlu dicocokkan** · **Bukan menu** | Match menu names | "Mapping", "Unmatched" | [D] 25 Des 2026 |
| 192 | Batch recipe | **Sekali buat** · **Sekali buat jadi berapa porsi?** | Per batch | "Batch", "Adonan" untuk minuman | [D] 25 Des 2026 |
| 193 | Yield | **Hasil bersih** · **Ada yang terbuang saat dikupas?** | Usable part | "Yield", "Rendemen" | [D] 25 Des 2026 |
| 194 | Spoon measure | **Takaran sendok** | Spoon measure | "Konversi volume" | [D] 25 Des 2026 |
| 195 | Portion test | **Uji takar** · **Rata-rata** | Portion check | "Sampling" | [umum], disimpan sejak 25 Des 2026 |
| 196 | Count reminder | **Pengingat hitung stok** · **Waktunya hitung stok** | Count reminder | "Alarm", "Jangan lupa!" | [D] 25 Des 2026 |
| 197 | Regular purchases | **Belanja rutin** | Regular purchases | "Template belanja" | [D] 25 Des 2026 |
| 198 | Storage area | **Tempat simpan** | Storage area | "Lokasi", "Gudang" | [D] 25 Des 2026 |
| 199 | Team note | **Catatan tim** | Team note | "Memo", nama orang | [D] 25 Des 2026 |
| 200 | Change history | **Riwayat perubahan** · **{lama} menjadi {baru}** | Change history | "Audit log", "Log aktivitas" | [D] 25 Des 2026 |
| 201 | Branch manager | **Kepala cabang** · **Undang kepala cabang** · **Keluarkan** | Branch manager · Remove | "Admin", "Staf", "Hapus karyawan" | [D] 26 Des 2026 |
| 202 | Branch invitation | **Undangan cabang** · **Terima undangan** · **Punya undangan cabang?** | Branch invitation · Accept invitation | "Invite", "Kode referral", "Join" | [D] 26 Des 2026 |
| 223 | Delivery commission | **Potongan aplikasi** · **Harga yang kamu terima** | Delivery app fee | "Komisi", "Net price" | [D] 25 Des 2026 |
| 224 | Import export file | **Masukkan file ekspor** · **Ganti isi HP ini** | Restore from export | "Restore", "Impor data" | [D] 25 Des 2026 |
| 203 | Report a problem | **Kirim masalah** | Report a problem | "Tiket", "Feedback" | [D] 25 Des 2026 |
| 204 | Terms of use | **Syarat pemakaian** | Terms of use | "Ketentuan layanan", "T&C" | [D] 25 Des 2026 |
| 205 | Read from a photo | **Dari foto** · **Pilih foto** · **Ambil foto** | From a photo | "Scan", "OCR", "Pindai" | [D] 25 Des 2026 |
| 206 | Unclear number | **Angkanya kurang jelas di foto** · **Angkanya tidak terbaca di foto** · **Isi angkanya** | Number unclear in the photo | "Error", "Gagal membaca" | [D] 25 Des 2026 |
| 207 | Check the numbers | **Cek angkanya** · **Sudah benar** · **Betulkan** · **Lihat fotonya** | Check the numbers | "Validasi", "Konfirmasi" | [D] 25 Des 2026 |
| 208 | Made in-house | **Buatan sendiri** · **Dibuat sendiri? Isi resepnya** | Made in-house | "Produksi", "Prep", "Sub-resep" | [D] 25 Des 2026 |
| 209 | Batch recipe | **Resep sekali masak** · **Modal sekali masak** | Batch recipe | "Batch", "Resep produksi" | [D] 25 Des 2026 |
| 210 | Batch yield | **Sekali masak jadi berapa {satuan}?** | How much does one batch make? | "Yield", "Hasil batch" | [D] 25 Des 2026 |
| 211 | Turn back into a bought item | **Ternyata dibeli** | Actually bought | "Nonaktifkan resep" | [D] 25 Des 2026 |
| 212 | Raw stock inside prepared items | **Termasuk {jumlah} di {wadah}** · **Stok awal di {wadah}** | Includes {amount} in {item} | "WIP", "Barang dalam proses" | [D] 25 Des 2026 |
| 213 | Continue from the opener | **Ketuk untuk lanjut** | Tap to continue | "Skip", "Mulai" | [D] 25 Des 2026 |
| 214 | Name and hour can wait | **Nama dan jam di bawah ini boleh diisi nanti.** | You can fill in the name and time later. | "Opsional" | [D] 25 Des 2026 |
| 215 | Fill in what was skipped | **Lengkapi usahamu** · **Tidak usah** | Complete your business details · No thanks | "Lengkapi profil", "Nanti saja" bila tidak ditanyakan lagi | [D] 25 Des 2026 |
| 216 | Correct a staff count | **Betulkan** · **Pakai angka ini** | Fix the number · Use this number | "Edit", "Koreksi" | [D] 26 Des 2026 |
| 217 | Add up two partial counts | **Dijumlah: 16 botol** | Added up: 16 bottles | "Total gabungan" | [D] 26 Des 2026 |
| 218 | Offer an account | **Simpan cadangan catatanmu** | Back up your records | "Daftar sekarang", "Buat akun" sebagai judul | [D] 26 Des 2026 |
| 219 | Change email | **Ganti email** · **Kode dari email lama** | Change email · Code from your old email | "Verifikasi", "OTP" | [D] 26 Des 2026 |
| 220 | Staff count notification | **Kabari hitungan karyawan** | Staff count alerts | "Push notification" | [D] 26 Des 2026 |
| 221 | App language | **Bahasa** (baris di Lainnya) · pilihannya ditulis dalam bahasanya sendiri: **Bahasa Indonesia** · **English** | Language | "Bahasa aplikasi", bendera negara | [D] 26 Des 2026 |
| 222 | Units | **kotak** · **botol** · **pak** · **kaleng** · **bak** · **porsi** · **potong** · **lembar** | carton · bottle · pack · can · tub · serving · piece · sheet | Daftar lengkapnya di `aplikasi/mesin`, `Bahasa.kt`. Yang disimpan selalu kode Indonesianya | [D] 26 Des 2026 |
| 230 | Branch | **Cabang** · **Tambah cabang** · **Nama cabang** | Branch · Add a branch · Branch name | "Outlet", "Store", "Unit" | [D] 26 Des 2026 |
| 231 | Switch branch | **Pilih cabang** · **Sekarang di cabang Dago** | Choose a branch · You are in the Dago branch | "Switch", "Beralih outlet" | [D] 26 Des 2026 |
| 232 | Close a branch | **Tutup cabang ini** · **Cabang ini tidak bisa dibuka lagi** | Close this branch · You can’t reopen this branch | "Nonaktifkan", "Arsipkan", "Hapus cabang" | [D] 26 Des 2026 |
| 233 | All branches | **Semua cabang** · **Baru 2 dari 3 cabang yang dihitung** | All branches · Only 2 of 3 branches counted | "Konsolidasi", "Peringkat cabang", "Cabang terburuk" | [D] 26 Des 2026 |
| 234 | Transfer stock | **Pindah bahan** · **Dari cabang** · **Ke cabang** | Move ingredients · From branch · To branch | "Transfer stok", "Mutasi" | [D] 26 Des 2026 |
| 235 | Transfer status | **Di jalan** · **Sudah sampai** · **Sampai 5 dari 6** · **Tidak sampai** | On the way · Arrived · 5 of 6 arrived · Did not arrive | "In transit", "Pending", "Hilang" | [D] 26 Des 2026 |
| 236 | Mark as received | **Tandai sudah sampai** · **Ternyata belum sampai** | Mark as arrived · It hasn't arrived after all | "Konfirmasi penerimaan" | [D] 26 Des 2026 |
| 237 | Short on arrival | **Kurang 1 kotak di jalan** | 1 box short on the way | "Hilang di jalan", "Diambil" | [D] 26 Des 2026 |
| 238 | Possible unrecorded transfer | **Mungkin ada bahan yang pindah** · **Bukan pindah bahan** | Some ingredients may have been moved · Not a move | "Anomali", "Terdeteksi" | [D] 26 Des 2026 |
| 239 | Moved in / out (report) | **Dari cabang lain** · **Ke cabang lain** | From other branches · To other branches | "Transfer masuk", "Transfer keluar" | [D] 26 Des 2026 |
| 245 | Incoming stock (branch manager) | **Menuju cabangmu** · **Catatan lainnya** | On the way to you · Other moves | "Kiriman masuk", "Inbound" | [D] 26 Des 2026 |
| 246 | Marked by the other branch | **Dago yang menandai kalau bahannya sudah sampai** · **Dago sudah menandainya sampai** | Dago will mark it when it arrives · Dago has marked this as arrived | "Menunggu konfirmasi", nama orang | [D] 26 Des 2026 |
| 247 | Read a report with an online AI | **Baca lewat internet** · **Baca laporan lewat internet** (setelan) | Read online | "AI" di tombol, "Scan pintar", "OCR" | [D] 26 Des 2026. Lembar persetujuannya tetap menyebut AI dari OpenAI |
| 248 | Number not found in the report | **Angka ini tidak ketemu di laporanmu** | This number isn't in your report | "Tidak valid", "Error" | [D] 26 Des 2026 |

## F. Navigasi (tab bawah)

| EN | ID | Hindari |
|---|---|---|
| Home | **Beranda** | Dasbor, Home |
| Count | **Hitung** | Stok, Opname |
| Log | **Catat** | Input, Transaksi |
| Menu | **Menu** | Produk |
