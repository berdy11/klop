# Kloply: gerak aksi, suara, dan getar

Status: **v0.2, 24 Des 2026** (dipasang di aplikasi Android, §10). Hasil riset atas permintaan pemilik: efek saat menghapus atau menambah, mirip checkout toko online, dengan suara yang bisa dimatikan. Resep di §3 adalah usulan [D] (perlu disetujui pemilik).

Melengkapi `02_motion_interaksi.md` (token, larangan, tingkat perangkat). Bila bertentangan, lihat §6.

**Label:** [S] tertulis di sumber, dengan nomor di §9. [D] keputusan desain. (perkiraan) hitungan sendiri. Isi sumber diringkas, bukan disalin.

---

## 1. Kesimpulan

1. **Efek hapus dan tambah layak dibuat**, asal singkat, menunjukkan apa yang berubah, dan tidak menahan ketukan berikutnya [S1, S4].
2. **Item terbang hanya untuk aksi yang jarang** dan hanya bila tujuannya terlihat di layar. Untuk aksi berulang cukup sorotan [D, berdasar S1, S4].
3. **Suara desis untuk hapus punya dasar:** Material memberi contoh "a swiping sound when dismissing cards" [S12].
4. **Desis dibuat seperti geseran kertas, bukan suara mulut.** Microsoft menghindari suara manusia untuk bunyi antarmuka [S14].
5. **Hitung stok tanpa suara.** Material menyebut aksi yang sering dilakukan sebagai tempat yang tidak cocok untuk suara [S11].
6. **Hapus selalu bisa diurungkan.** Efek tidak menggantikan tombol Urungkan [S6, S7].

## 2. Bukti per topik

### 2.1 Gerak

| Temuan | Sumber | Akibatnya di Kloply |
|---|---|---|
| Umpan balik sebaiknya singkat dan tepat; hindari gerak tambahan pada interaksi yang sering; pengguna tidak perlu menunggu gerak selesai | S1 | Data berubah saat ditekan, gerak menyusul |
| Umpan balik sederhana sekitar 100 ms; perubahan besar 200–300 ms; 500 ms mulai terasa lambat; keluar lebih cepat daripada masuk; makin sering, makin pendek | S4 | Hapus 220 ms, tambah 250 ms |
| Gerak membantu pengguna menyadari perubahan pada penghitung keranjang yang kecil dan jauh dari tombol; bila terlewat, barang ditambahkan dua kali | S5 | Penghitung bergerak bila letaknya jauh dari tombol |
| Konfirmasi keranjang yang cepat hilang menyulitkan pemeriksaan; penghitung yang menetap lebih jelas; gerak jangan berlebihan | S8 | Hasil tambah tetap terlihat di daftar |
| Elemen mengikuti jari; ikon muncul saat digeser; ada tanda saat ambang terlewati | S13 | Pola geser untuk hapus |
| Setelah urungkan, hasilnya harus terlihat | S6 | Item kembali ke tempat asal dan disorot; gulir ke sana bila di luar layar |
| Dialog konfirmasi untuk tindakan serius; terlalu sering membuat orang asal menekan | S7 | Hapus biasa: Urungkan. Hapus akun atau cabang: konfirmasi |

**Pola hapus yang ditimbang** (pilihan akhirnya [D]):

| Pola | Penilaian | Keputusan |
|---|---|---|
| Baris mengecil, memudar, lalu tetangga merapat | Jelas dan murah digambar | **Pola utama** |
| Geser untuk hapus | Cepat, tetapi tersembunyi; wajib ada tombol pengganti | Tambahan di daftar catatan |
| Terbang ke tempat sampah | Butuh tempat sampah yang terlihat; Kloply tidak punya | Tidak dipakai |
| Larut jadi partikel | Berat di HP murah; partikel dilarang di `02` §4 butir 1 | Tidak dipakai |

### 2.2 Alat di Compose dan web

- **Daftar:** `Modifier.animateItem()` mengurus muncul, hilang, dan perpindahan. Wajib memakai `key`. Tersedia sejak foundation 1.7.0 [S17, S18].
- **Geser:** `SwipeToDismissBox`, dipasangkan dengan `animateItem` untuk merapatkan daftar [S19].
- **Muncul dan hilang:** `AnimatedVisibility` membuang elemen setelah selesai. Alpha 0 saja menyisakan elemen yang masih terbaca pembaca layar [S20].
- **Kinerja:** gerakkan lewat `graphicsLayer` supaya tidak menghitung ulang tata letak [S20].
- **Terbang ke penghitung:** gambar satu salinan kecil di lapisan atas. Shared element lebih cocok untuk pindah layar dan tidak bekerja lintas `ModalBottomSheet` [S21].
- **Web:** `element.animate(keyframes, opsi)` mengembalikan objek `Animation` [S22].

### 2.3 Suara

| Temuan | Sumber | Akibatnya di Kloply |
|---|---|---|
| Suara tidak cocok untuk aksi yang sering, keadaan yang butuh privasi, dan pengguna yang tidak mau diganggu | S11 | Tanpa suara di Hitung, papan ketik, tab, dan chip |
| Nada naik memberi kesan mulai atau positif; nada turun memberi kesan selesai atau tertutup; bunyi tanpa nada cocok untuk gerakan | S12 | Tambah naik, hapus desis turun |
| Bunyi antarmuka: di bawah 1 detik, lembut, sekitar 600 Hz–2 kHz, tepi halus, satu keluarga | S14 | Semua bunyi di bawah 300 ms |
| Bunyi yang sama jangan lebih dari dua kali berturut-turut; untuk rangkaian kejadian, bunyikan yang pertama saja | S14 | Pembatas di §4 |
| Suara tidak boleh menjadi satu-satunya tanda | S14, S25 | Selalu ada teks atau perubahan di layar |
| Kekerasan suara adalah penyebab utama rasa terganggu; nada minimal 82,5 ms; tinggi nada paling atas 5 kHz | S15 | Volume rendah, nada tidak terlalu pendek |
| Bunyi pada tombol grafis disukai peserta dan tidak menaikkan rasa terganggu | S16 | Mendukung ide suara, dengan batas di bawah |
| Mode senyap berarti efek suara ikut diam | S2 | Wajib ikut mode senyap |

**Batas bukti S16:** eksperimen tahun 1994 di komputer meja, dibaca dari ringkasan penulisnya sendiri. Belum tentu berlaku di HP dan di kafe.

**Android**
- `SoundPool` untuk bunyi pendek dengan jeda rendah; volume 0,0–1,0 [S23].
- `USAGE_ASSISTANCE_SONIFICATION` dan `CONTENT_TYPE_SONIFICATION` memang untuk bunyi antarmuka [S24].
- Kode sumber Android memasukkan aliran suara sistem ke daftar bawaan yang terpengaruh mode dering [S28]. Perilaku tiap merek HP bisa berbeda, jadi `getRingerMode()` tetap diperiksa sendiri.

**Web:** suara baru boleh berjalan setelah pengguna mengetuk [S26]. Halaman web tidak bisa kami pastikan membaca mode senyap HP, jadi uji mode senyap dilakukan di aplikasi Android.

### 2.4 Getar

- Pakai konstanta sesuai arti aksinya; hindari getaran panjang; bila hanya bisa getar kasar, lebih baik tanpa getar [S9].
- Aksi penting boleh lebih kuat daripada aksi sering, dan aksi yang sama selalu bergetar sama [S9].
- Getar harus bisa dimatikan dan selaras dengan gerak serta suara [S3].
- `CONFIRM` dan `REJECT` butuh API 30; `GESTURE_THRESHOLD_ACTIVATE` dan `SEGMENT_TICK` butuh API 34 [S10]. Kloply mendukung mulai API 26; di bawahnya dipakai konstanta lama yang sepadan (§10, keputusan 25 Des 2026).
- Compose menyediakan `HapticFeedbackType.Confirm`, `Reject`, dan `GestureThresholdActivate` sejak ui 1.8.0 [S29].

### 2.5 Aksesibilitas

- **WCAG 2.3.3 (AAA):** gerak yang dipicu interaksi bisa dimatikan. Perubahan warna dan opacity bukan gerak [S30].
- **WCAG 1.4.2:** suara otomatis lebih dari 3 detik harus bisa dihentikan [S31]. Bunyi Kloply jauh lebih pendek, tetapi suara lain tetap bisa menutupi pembaca layar.
- **WCAG 2.2.2:** gerak otomatis lebih dari 5 detik harus bisa dijeda [S32]. Tidak ada resep di sini yang berulang.
- **WCAG 2.5.7:** aksi dengan menyeret perlu cara lain, dan cara lain itu tidak boleh hanya berupa geseran [S33]. Jadi geser untuk hapus selalu ditemani tombol Hapus.
- **WCAG 4.1.3:** pesan status dibacakan tanpa memindahkan fokus; contohnya jumlah isi keranjang [S34].

---

## 3. Resep per aksi

Semua angka [D] kecuali disebut lain. Durasi dan kurva memakai token `02_motion_interaksi.md` §2, yang nilainya cocok dengan token Material [S35].

**Kurva:** standar `(0.2,0,0,1)` · masuk `(0,0,0,1)` · keluar `(0.3,0,1,1)`.

| Aksi | Gerak | Bunyi | Getar | Animasi dikurangi | Dasar |
|---|---|---|---|---|---|
| **Hapus** | Item: opacity 1→0 dan skala 1→0,94, 140 ms, keluar. Tetangga merapat mulai 60 ms, 160 ms, standar. Total 220 ms. Snackbar "Urungkan" muncul bersamaan | `hapus`: desis turun, 220 ms | Tidak ada | Item memudar 100 ms, daftar langsung merapat | [D]; S4, S12, S6 |
| **Geser untuk hapus** | Item mengikuti jari 1:1; ikon hapus muncul; latar menguat lewat ambang 40% lebar. Dilepas: keluar 150 ms, lalu merapat 160 ms | `hapus` saat dilepas lewat ambang | `GESTURE_THRESHOLD_ACTIVATE` di ambang | Mengikuti jari tetap; setelah dilepas langsung hilang | [D]; S10, S13, S33 |
| **Urungkan** | Ruang terbuka 160 ms, standar; item muncul opacity 0→1 dan skala 0,94→1, 180 ms, masuk; latar disorot 600 ms | `urungkan`: desis naik, 180 ms | Tidak ada | Item langsung kembali, sorotan warna tetap | [D]; S6 |
| **Tambah** (biasa) | Ruang terbuka 160 ms; item muncul opacity 0→1 dan naik 8 dp, 200 ms, masuk, mulai 50 ms. Latar jingga muda memudar 600 ms. Total gerak 250 ms | `tambah`: nada naik pendek, 130 ms | Tidak ada | Item langsung muncul, sorotan warna tetap | [D]; S4, S12 |
| **Tambah dengan terbang** (jarang, tujuan terlihat) | Satu salinan kecil 28 dp bergerak dari tombol ke penghitung, 320 ms, standar, skala 1→0,5; memudar di 80 ms terakhir. Saat tiba, penghitung skala 1→1,12→1, 160 ms | `tambah` saat ditekan | Tidak ada | Tanpa salinan; angka penghitung berganti memudar 100 ms | [D]; S5 |
| **Penghitung naik atau turun** | Angka lama keluar 8 dp, angka baru masuk 8 dp, 100 ms, standar. Bukan untuk rupiah | Tidak ada | Mengikuti `02` §3.7 | Langsung berganti | `02` §3.7 |
| **Simpan** (formulir) | Centang digambar 150 ms, masuk; teks "Tersimpan" memudar masuk 150 ms | `simpan`: satu nada, 180 ms | Tidak ada | Centang dan teks langsung tampil | [D]; S4 |
| **Setujui hitungan** | Tombol berganti menjadi centang 200 ms; status berganti memudar 200 ms | `setujui`: dua nada naik, 260 ms | `CONFIRM` | Status langsung berganti | [D]; S10, S12 |
| **Kirim** | Mengikuti `02` §3.8; centang 250 ms setelah **benar-benar** terkirim | `kirim`: desis naik, 280 ms, saat terkirim | `CONFIRM` | Ikon dan teks akhir langsung tampil | [D]; `02` §3.8 |
| **Salah isi** (saat Simpan ditekan) | Hanya kolom itu: geser 4 dp, 2 kali, total 200 ms; garis dan teks penjelas muncul 150 ms | `salah`: dua nada turun pelan, 270 ms, sekali per tekanan | `REJECT` | Tanpa geser; garis dan teks tetap | `02` §3.16; S10 |
| **Ganti cabang yang dilihat** | Isi lama memudar 100 ms, isi baru memudar masuk 200 ms. Tanpa angka berputar | Tidak ada | Tidak ada | Langsung berganti | [D]; `02` §3.1 |
| **Pindahkan bahan antar cabang** | Baris bergeser 24 dp ke arah cabang tujuan sambil memudar 200 ms, keluar; jumlah kedua cabang berganti memudar 150 ms | `kirim` | `CONFIRM` | Jumlah berganti memudar | [D] |
| **Tarik untuk segarkan** | Mengikuti `02` §3.12 | Tidak ada | `GESTURE_THRESHOLD_ACTIVATE` | Mengikuti `02` §3.12 | `02` §3.12; S10 |

### 3.1 Resep bunyi

Dibuat dengan kode, tanpa aset orang lain. Bentuk gelombang: naik (`a`), tahan (`h`), lalu turun sampai `d`. Waktu dalam ms.

| Bunyi | Jenis | Frekuensi | a / h / d | Volume (`v`) | Puncak terukur | Terdengar kira-kira |
|---|---|---|---|---|---|---|
| `hapus` | Derau putih, bandpass Q 0,9 | 3200→1400 Hz | 15 / 70 / 220 | 0,22 | −15,6 dBFS | 160 ms (diganti, lihat §6) |
| `urungkan` | Derau putih, bandpass Q 0,9 | 1200→2600 Hz | 60 / 20 / 180 | 0,18 | −19,3 dBFS | 143 ms |
| `kirim` | Derau putih, bandpass Q 0,9 | 900→2800 Hz | 90 / 40 / 280 | 0,20 | −18,2 dBFS | 223 ms |
| `tambah` | Sinus | 620→930 Hz | 6 / 30 / 130 | 0,10 | −20,0 dBFS | 97 ms |
| `simpan` | Sinus | 880 Hz | 8 / 30 / 180 | 0,10 | −20,0 dBFS | 130 ms |
| `setujui` | Sinus, dua nada | 660 Hz, lalu 990 Hz mulai 100 ms | 8 / 40 / 130, lalu 8 / 50 / 220 | 0,11 | −18,9 dBFS | 262 ms |
| `salah` | Segitiga, dua nada | 740 Hz, lalu 622 Hz mulai 110 ms | 10 / 40 / 120, lalu 10 / 50 / 160 | 0,09 | −21,0 dBFS | 234 ms |

**Cara mengukur:** dirender dengan `OfflineAudioContext` 48 kHz pada 24 Des 2026, rata-rata 8 kali. "Terdengar" berarti di atas 5% puncak. **Belum pernah didengarkan manusia atau dicoba di pengeras suara HP.** Pemilik perlu mendengar dan memilih.

**Bila desis terasa tajam:** isinya masih banyak di atas 2 kHz, melewati rentang anjuran Microsoft [S14]. Turunkan ke 2400→1000 Hz, lalu ukur dan dengarkan ulang.

### 3.2 Kode acuan (prototipe HTML)

Nilai dan bentuk gelombangnya sama dengan yang diukur.

```js
const BUNYI = {
  // 'hapus' final memakai lowpass + highpass, lihat §6
  hapus:   [{j:'noise', f0:3200, f1:1400, t:0,   a:.015, h:.07, d:.22, v:.22}],
  urungkan:[{j:'noise', f0:1200, f1:2600, t:0,   a:.06,  h:.02, d:.18, v:.18}],
  kirim:   [{j:'noise', f0:900,  f1:2800, t:0,   a:.09,  h:.04, d:.28, v:.20}],
  tambah:  [{j:'sine',  f0:620,  f1:930,  t:0,   a:.006, h:.03, d:.13, v:.10}],
  simpan:  [{j:'sine',  f0:880,  f1:880,  t:0,   a:.008, h:.03, d:.18, v:.10}],
  setujui: [{j:'sine',  f0:660,  f1:660,  t:0,   a:.008, h:.04, d:.13, v:.11},
            {j:'sine',  f0:990,  f1:990,  t:.10, a:.008, h:.05, d:.22, v:.11}],
  salah:   [{j:'triangle', f0:740, f1:740, t:0,   a:.01, h:.04, d:.12, v:.09},
            {j:'triangle', f0:622, f1:622, t:.11, a:.01, h:.05, d:.16, v:.09}]
};
let ctx;
function bunyi(nama) {               // panggil dari dalam ketukan pengguna
  if (!suaraAktif) return;           // setelan "Suara"
  ctx = ctx || new AudioContext();
  if (ctx.state === 'suspended') ctx.resume();
  const mulai = ctx.currentTime;
  for (const s of BUNYI[nama]) {
    const T = mulai + s.t, akhir = T + s.d + .01;
    const g = new GainNode(ctx, {gain: 0}), p = g.gain;
    p.setValueAtTime(0, T);
    p.linearRampToValueAtTime(s.v, T + s.a);
    p.setValueAtTime(s.v, T + s.a + s.h);
    p.exponentialRampToValueAtTime(s.v / 100, T + s.d);  // tidak boleh ke 0
    p.linearRampToValueAtTime(0, akhir);
    g.connect(ctx.destination);
    let n;
    if (s.j === 'noise') {
      const b = ctx.createBuffer(1, Math.ceil(ctx.sampleRate * (s.d + .01)), ctx.sampleRate);
      const x = b.getChannelData(0);
      for (let i = 0; i < x.length; i++) x[i] = Math.random() * 2 - 1;
      n = new AudioBufferSourceNode(ctx, {buffer: b});
      const f = new BiquadFilterNode(ctx, {type: 'bandpass', Q: .9});
      f.frequency.setValueAtTime(s.f0, T);
      f.frequency.exponentialRampToValueAtTime(s.f1, T + s.d);
      n.connect(f).connect(g);
    } else {
      n = new OscillatorNode(ctx, {type: s.j});
      n.frequency.setValueAtTime(s.f0, T);
      n.frequency.exponentialRampToValueAtTime(s.f1, T + s.d);
      n.connect(g);
    }
    n.start(T); n.stop(akhir);
  }
}
```

Derau, bandpass, dan envelope mengikuti pola MDN [S27]. Ramp eksponensial tidak boleh menuju 0 [S36].

**Di Android [D]:** render resep yang sama menjadi berkas WAV mono, simpan di `res/raw`, lalu putar dengan `SoundPool`. Ukurannya sekitar 25 KB per bunyi (perkiraan: 0,26 detik × 48.000 × 2 byte).

### 3.3 Bila memakai aset jadi

| Sumber | Lisensi | Catatan |
|---|---|---|
| Buatan sendiri (§3.1) | Milik sendiri | **Disarankan** |
| Freesound [S37] | CC0, CC BY, atau CC BY-NC per bunyi | Pilih CC0. CC BY wajib menyebut pembuat. CC BY-NC tidak boleh untuk aplikasi berbayar |
| Pixabay [S38] | Lisensi Pixabay | Gratis tanpa menyebut pembuat; tidak boleh disebar sebagai berkas berdiri sendiri |

Tidak ada aset yang diunduh dalam riset ini.

---

## 4. Aturan pakai

**Urutan dan waktu**
1. Data berubah saat ditekan. Gerak, suara, dan getar mulai bersamaan, dan tidak ada yang ditunggu.
2. Pengecualian: "Terkirim" dan "Disetujui" yang butuh server baru berbunyi setelah berhasil.
3. Ketukan berikutnya memotong gerak yang sedang berjalan.
4. Tujuan yang tidak terlihat di layar tidak dipakai sebagai arah terbang.

**Aksi berulang**
5. Bunyi yang sama paling banyak dua kali berturut-turut [S14]; jeda 10 detik mengulang hitungannya [D].
6. Hapus banyak sekaligus: satu gerak, satu bunyi, satu "Urungkan" untuk semuanya.
7. Lebih dari 3 hapus atau tambah dalam 10 detik: durasi turun ke 120 ms dan tanpa terbang [D].

**Tanpa suara**
8. Hitung stok, papan ketik, tab, chip, slider, gulir, dan pindah layar. Pengecualian atas permintaan pemilik (24 Des 2026): angka kode masuk, sakelar, dan roda jam, lihat §10.
9. Munculnya laporan, selisih, atau angka rupiah. Kerugian tidak diberi bunyi, getar, atau gerak perayaan.
10. Saat mode senyap atau getar, saat "Suara" mati, dan saat suara sentuh sistem dimatikan [D].
11. Saat TalkBack aktif, supaya tidak menutupi ucapan [D, berdasar S31].

**Hapus**
12. "Urungkan" tampil 6 detik (`02` §3.14) dan data baru dihapus permanen setelahnya.
13. Yang tidak bisa diurungkan memakai konfirmasi, tanpa efek terbang atau bunyi `hapus`.
14. Warna geser untuk hapus mengikuti aturan warna Kloply; merah tidak mendominasi.

**Pembaca layar**
15. Umumkan hasil: "Susu dihapus. Urungkan tersedia." Fokus pindah ke item berikutnya, bukan ke awal layar [D].

## 5. Setelan dan nilai bawaan

Di Lainnya → Pengaturan → Tampilan. Tiga sakelar terpisah:

| Setelan | Bawaan yang diusulkan | Catatan |
|---|---|---|
| **Suara** | **Aktif, tetapi hanya untuk aksi jarang** di §3 [D] (perlu disetujui pemilik) | Tetap diam di mode senyap |
| **Getaran** | Aktif, ikut setelan sentuh HP | S3 meminta bisa dimatikan |
| **Kurangi animasi** | Ikut sistem (sudah ada) | Tidak mematikan suara; keduanya kebutuhan berbeda |

**Bukti tentang bawaan suara tidak searah:**
- Mendukung aktif: kode sumber Android menyetel efek suara sentuh dan getar aktif sejak awal [S39]. Merek HP bisa mengubahnya.
- Mendukung hati-hati: Microsoft menyarankan tidak memberi bunyi pada kejadian yang sering secara bawaan, supaya pengguna tidak perlu mematikannya sendiri [S14].
- **Belum ada bukti langsung** tentang suara aktif atau mati di aplikasi kerja pada HP. Rekomendasi ini jalan tengah, dan cocok dengan permintaan "bisa dimatikan".

**Pilihan lain:** mati sejak awal, lalu ditawarkan sekali di Pengaturan. Pilih ini bila uji lapangan menunjukkan pemilik kafe terganggu.

## 6. Perbedaan dengan ide pemilik dan aturan lama

| Topik | Fakta | Usulan |
|---|---|---|
| Efek mirip checkout untuk semua aksi | S1 dan S4 meminta gerak ringan pada aksi yang sering. Tidak ditemukan uji yang membuktikan item terbang lebih baik daripada sorotan | Terbang hanya untuk aksi jarang dengan tujuan terlihat |
| Bunyi "ssstt" | "Ssst" juga bisa terdengar seperti menyuruh diam (dugaan). S14 menghindari suara manusia | Desis geseran kertas yang turun |
| Suara di setiap hapus | S14 membatasi pengulangan | Paling banyak dua kali berturut-turut |
| `02` §4 butir 1 melarang partikel dan suara "tada" | Tidak bertentangan; resep ini tanpa partikel dan tanpa bunyi perayaan | Larangan tetap |
| `02` §3.14 menulis tombol "Batalkan" | `bahasa/01_glosarium_ui.md` no. 49 memakai "Urungkan" | Ikuti "Urungkan"; `02` sudah dirapikan |
| `02` §3.14 merapatkan daftar dengan `spring.default.spatial` | Di sini 160 ms supaya total 220 ms | Pilih salah satu saat resep disetujui |
### Yang sudah dipasang di prototipe (24 Des 2026)

- **Hapus:** isi baris bergeser dan mengecil ke tombol sampahnya 200 ms, daftar merapat 180 ms mulai 170 ms (total 350 ms, lebih panjang dari usulan 220 ms), karena pemilik meminta efek yang terasa seperti checkout [D] (perlu disetujui pemilik).
- **Tambah belanja dan bahan terbuang:** terbang ke tab Catat 460 ms, lebih panjang dari usulan 320 ms, karena lintasannya melengkung dari lembar bawah [D] (perlu disetujui pemilik).
- **Urungkan, setujui, kirim, simpan resep, dan salah isi** memakai resep §3 dan §3.1.
- **Suara diperhalus.** Pemilik menilai `hapus` di §3.1 terlalu kasar (85% energinya di atas 2 kHz). Penggantinya memakai derau lewat lowpass, atau nada, dengan energi di atas 2 kHz paling banyak 5%. **Dipilih pemilik setelah mendengarkan (24 Des 2026): usapan pelan**, derau putih lewat lowpass 800→320 Hz (Q 0,3) dan highpass 180 Hz, naik 80 ms, tahan 30 ms, selesai 280 ms, volume 0,26. Yang tidak dipilih: kertas halus dan tetes lembut. `urungkan` dan `kirim` ikut diperhalus.
- Belum dipasang: geser untuk hapus, penyingkatan setelah tiga aksi beruntun, dan mode senyap (hanya bisa di aplikasi Android).

## 7. Uji sebelum dipakai

- [ ] Pemilik mendengar ketujuh bunyi di HP, bukan hanya di laptop.
- [ ] Dicoba di kafe yang ramai dan di ruangan sepi.
- [ ] Mode senyap, getar, Jangan Ganggu, musik berjalan, dan earphone.
- [ ] Hapus 10 item cepat: tidak ada gerak yang menumpuk atau bunyi beruntun.
- [ ] Urungkan saat gerak hapus belum selesai.
- [ ] "Kurangi animasi", TalkBack, dan HP tanpa motor getar.
- [ ] HP murah: tidak lebih dari 5% bingkai lewat 16 ms (`02` §5.2).

## 8. Dugaan dan yang belum ada bukti

**Dugaan [D]**
- Semua frekuensi, volume, dan bentuk gelombang di §3.1.
- Batas "3 aksi dalam 10 detik", jeda 10 detik, ambang geser 40%, dan ukuran salinan 28 dp.
- Pengguna kafe Indonesia mungkin menganggap "ssst" sebagai suruhan diam.

**Tidak ditemukan**
- Uji yang membandingkan item terbang dengan konfirmasi biasa. Hasil pencarian hanya memuat aplikasi toko Shopify, yaitu sumber penjual.
- Penelitian tentang bawaan suara di aplikasi kerja.
- Data mewakili tentang berapa banyak pengguna HP Indonesia yang memakai mode senyap.
- Pengukuran bising kafe yang bisa kami buka. Angka di hasil pencarian tidak dipakai.
- Dokumentasi resmi efek hapus di aplikasi besar seperti Gmail.

**Tidak bisa dibuka**

| Halaman | Sebab |
|---|---|
| Material 2, About sound dan Sound choreography | Isi tidak termuat |
| core.ac.uk 19562085 (bunyi tombol layar sentuh) dan 19896591 (bunyi menu HP) | 403 |
| Springer, Brewster 2002 | Diarahkan ke halaman masuk |
| PubMed 22606948 (bising restoran) | Meminta cookie |
| Android Authority, jajak pendapat mode dering | 403 |
| Kenney, Interface Sounds dan halaman lisensi | 403, jadi lisensinya tidak dinyatakan di sini |
| Forum Apple tentang bunyi Tempat Sampah | 502 |

## 9. Daftar pustaka

Semua dibuka 24 Des 2026. Sebagian dibaca lewat alat pengambil halaman yang meringkas isinya.

| Kode | Sumber |
|---|---|
| S1 | Apple HIG, Motion: https://developer.apple.com/design/human-interface-guidelines/motion |
| S2 | Apple HIG, Playing audio: https://developer.apple.com/design/human-interface-guidelines/playing-audio |
| S3 | Apple HIG, Playing haptics: https://developer.apple.com/design/human-interface-guidelines/playing-haptics |
| S4 | NN/g, Animation duration: https://www.nngroup.com/articles/animation-duration/ |
| S5 | NN/g, Animation purpose: https://www.nngroup.com/articles/animation-purpose-ux/ |
| S6 | Apple HIG, Undo and redo: https://developer.apple.com/design/human-interface-guidelines/undo-and-redo |
| S7 | NN/g, Confirmation dialogs: https://www.nngroup.com/articles/confirmation-dialog/ |
| S8 | NN/g, Cart feedback: https://www.nngroup.com/articles/cart-feedback/ |
| S9 | Android, Haptics design principles: https://developer.android.com/develop/ui/views/haptics/haptics-principles |
| S10 | Android, HapticFeedbackConstants: https://developer.android.com/reference/android/view/HapticFeedbackConstants |
| S11 | Material 2, Applying sound to UI: https://m2.material.io/design/sound/applying-sound-to-ui.html (Material 2 tidak lagi diperbarui) |
| S12 | Material 2, Sound attributes: https://m2.material.io/design/sound/sound-attributes.html |
| S13 | Material 2, Gestures: https://m2.material.io/design/interaction/gestures.html |
| S14 | Microsoft, Sound (Win32, dibuat untuk Windows 7): https://learn.microsoft.com/en-us/windows/win32/uxguide/vis-sound |
| S15 | Brewster, pedoman earcon: https://www.dcs.gla.ac.uk/~stephen/earcon_guidelines.shtml |
| S16 | Brewster, Wright, Edwards, *Parallel Earcons*, bagian 1: https://www.dcs.gla.ac.uk/~stephen/papers/IJHCS.pdf |
| S17 | Compose, Lists: https://developer.android.com/develop/ui/compose/lists |
| S18 | Compose, LazyItemScope: https://developer.android.com/reference/kotlin/androidx/compose/foundation/lazy/LazyItemScope |
| S19 | Compose, Swipe to dismiss: https://developer.android.com/develop/ui/compose/touch-input/user-interactions/swipe-to-dismiss |
| S20 | Compose, Animation quick guide: https://developer.android.com/develop/ui/compose/animation/quick-guide |
| S21 | Compose, Shared elements: https://developer.android.com/develop/ui/compose/animation/shared-elements |
| S22 | MDN, Element.animate: https://developer.mozilla.org/en-US/docs/Web/API/Element/animate |
| S23 | Android, SoundPool: https://developer.android.com/reference/android/media/SoundPool |
| S24 | Android, AudioAttributes: https://developer.android.com/reference/android/media/AudioAttributes |
| S25 | WCAG 2.2, 1.3.3: https://www.w3.org/WAI/WCAG22/Understanding/sensory-characteristics.html |
| S26 | MDN, Web Audio best practices: https://developer.mozilla.org/en-US/docs/Web/API/Web_Audio_API/Best_practices |
| S27 | MDN, Web Audio advanced techniques: https://developer.mozilla.org/en-US/docs/Web/API/Web_Audio_API/Advanced_techniques |
| S28 | AOSP, AudioService.java: https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/services/core/java/com/android/server/audio/AudioService.java; Android, AudioManager: https://developer.android.com/reference/android/media/AudioManager |
| S29 | Compose, HapticFeedbackType: https://developer.android.com/reference/kotlin/androidx/compose/ui/hapticfeedback/HapticFeedbackType |
| S30 | WCAG 2.2, 2.3.3: https://www.w3.org/WAI/WCAG22/Understanding/animation-from-interactions.html |
| S31 | WCAG 2.2, 1.4.2: https://www.w3.org/WAI/WCAG22/Understanding/audio-control.html |
| S32 | WCAG 2.2, 2.2.2: https://www.w3.org/WAI/WCAG22/Understanding/pause-stop-hide.html |
| S33 | WCAG 2.2, 2.5.7: https://www.w3.org/WAI/WCAG22/Understanding/dragging-movements.html |
| S34 | WCAG 2.2, 4.1.3: https://www.w3.org/WAI/WCAG22/Understanding/status-messages.html |
| S35 | Material Components Android, Motion.md: https://github.com/material-components/material-components-android/blob/master/docs/theming/Motion.md |
| S36 | MDN, exponentialRampToValueAtTime: https://developer.mozilla.org/en-US/docs/Web/API/AudioParam/exponentialRampToValueAtTime |
| S37 | Freesound, FAQ: https://freesound.org/help/faq/ |
| S38 | Pixabay, License summary: https://pixabay.com/service/license-summary/ |
| S39 | AOSP, SettingsProvider defaults.xml: https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/packages/SettingsProvider/res/values/defaults.xml |

---

## 10. Yang dipasang di aplikasi Android (24 Des 2026)

Kode: `aplikasi/app/src/main/kotlin/app/kloply/tema/Bunyi.kt`. Bunyinya dirakit di HP dari resep, tanpa berkas suara, lalu diputar dengan `SoundPool` [S23, S24].

**Bunyi aksi** memakai resep §3.1 yang sudah diperhalus (§6): hapus, urungkan, tambah, simpan, kirim, setujui, dan salah.

**Bunyi langkah** (permintaan pemilik: "tambahkan efek suara dibagian slider ketika ingin atur jam" dan "perkaya efek suara misal di input pin kode masuk"). Semua angka [D]:

| Bunyi | Resep | Kapan |
|---|---|---|
| Angka kode masuk | Sinus 523 Hz, 90 ms, ditambah 1046 Hz pelan 40 ms; naik 2, 4, 7, 9, lalu 12 setengah nada di kotak berikutnya | Setiap angka terisi. Ditempel sekaligus: satu bunyi |
| Angka dihapus | Sinus 440→349 Hz, 80 ms | Angka kode dihapus |
| Sakelar nyala / mati | Sinus 494→659 Hz / 587→440 Hz, 80 ms | Sakelar diketuk |
| Roda jam | **Ketuk lembut**, dipilih pemilik setelah mendengarkan tiga contoh (24 Des 2026): sinus 320→220 Hz, 35 ms, volume 0,16 | Setiap baris yang lewat, paling cepat 25 ms sekali |

Yang tidak dipilih untuk roda jam: klik kayu (sinus 1250→760 Hz, 22 ms, ditambah desis) dan gerigi halus (desis 2200→1400 Hz, 10 ms). Contohnya didengarkan di komputer; nada serendah ini memang terlalu pelan di HP pemilik, jadi ditambah nada 960→660 Hz (26 Des 2026).

**Keras dan jalurnya** (laporan pemilik, 26 Des 2026: volume HP penuh, bunyinya tetap harus didekatkan ke telinga):
- **Jalur media, bukan jalur sistem.** Di pengaturan dasar Android, jalur sistem di pengeras suara paling keras −6 dB, sedangkan jalur media 0 dB (https://android.googlesource.com/platform/frameworks/av/+/refs/heads/main/services/audiopolicy/config/default_volume_tables.xml). Tombol volume mengatur jalur media bila tidak ada yang diputar (https://developer.android.com/media/platform/output). Pabrik HP bisa mengubah angkanya. Keduanya dibuka 26 Des 2026. Ini menggantikan `USAGE_ASSISTANCE_SONIFICATION` di §2.
- **Semua bunyi disamakan kerasnya** di atas 700 Hz, karena pengeras suara HP lemah di nada rendah [D]: hasil aksi −10 dBFS, langkah yang sering −14 dBFS (bagian 30 ms terkeras). Sebelumnya −12 sampai −28 dBFS. Angka "volume" di §3.1 kini hanya perbandingan antarnada dalam satu bunyi.
- **Hapus** sedikit dinaikkan nadanya, 800→320 menjadi 1000→420 Hz. Energi di atas 2 kHz sekitar 4%, masih di bawah batas 5%.
- **Diam selama HP memutar musik** [D] (disetujui pemilik, 26 Des 2026), karena musiknya mungkin sedang terdengar di pengeras suara kafe.
- **Tidak terikat dengan getar:** Getaran dimatikan, bunyinya tetap ada. Diuji otomatis.

**Kapan diam:** sakelar "Suara" mati, HP senyap atau bergetar, dan saat pembaca layar aktif. Bunyi aksi yang sama paling banyak dua kali berturut-turut; bunyi langkah dikecualikan karena menandai posisi.

**Perbedaan dengan bukti:** S11 dan S14 menyarankan kejadian yang sering tidak diberi bunyi secara bawaan. Pemilik memintanya, jadi dipasang dengan volume rendah dan bisa dimatikan. Tinjau lagi bila pengguna uji lapangan terganggu.

**Getar** (diganti 25 Des 2026, setelah pemilik dua kali melaporkan getarnya tidak ada): setiap aksi yang berbunyi juga bergetar. `tema/Getar.kt` menggetarkan HP sendiri dengan izin `VIBRATE`, yang diberikan saat dipasang tanpa dialog.

- **Kenapa bukan getar bawaan sistem lagi:** getar bawaan memang tidak butuh izin, tetapi ikut mati bila getar sentuhan dimatikan di HP, dan tidak dijamin terasa di HP yang tidak mengenal efeknya (https://developer.android.com/develop/ui/views/haptics/haptic-feedback dan https://developer.android.com/reference/android/os/Vibrator, dibuka 25 Des 2026).
- **Tiga keadaan:** sampai sakelar "Getaran" disentuh, Kloply mengikuti getar sentuhan HP. Dinyalakan pengguna: tetap bergetar walau getar sentuhan HP mati. Dimatikan pengguna: diam. HP yang hemat baterai menahan semua getar, dan itu disebut di Lainnya.

| Aksi | Rasa | Efek bawaan | Penggantinya bila efeknya tidak dikenal [D] |
|---|---|---|---|
| Hapus, tambah, simpan, setujui, kirim, sakelar nyala | Klik | `EFFECT_CLICK` | 40 ms |
| Urungkan, roda jam, tombol + dan −, pilihan, sakelar mati | Tik | `EFFECT_TICK` | 25 ms |
| Salah isi | Tolak | `EFFECT_DOUBLE_CLICK` | dua kali 40 ms |

- **Perbedaan dengan anjuran:** Android menyarankan lebih baik tanpa getar daripada getar kasar. Pemilik memintanya terasa, jadi di HP bermotor sederhana dipakai getar pendek [D]. Tinjau lagi setelah dirasakan di HP.
- **Yang berubah dari §3:** hapus, tambah, dan simpan di tabel itu ditulis "Tidak ada" getar. Permintaan pemilik mendahului tabel itu. Angka rupiah dan selisih tetap tidak pernah digetarkan.
- **HP yang diam disebut sebabnya** di Lainnya: mode senyap, mode getar, volume media nol, HP sedang memutar musik, getar yang mengikuti pengaturan HP, atau hemat baterai. HP tanpa motor getar tidak menampilkan sakelar Getaran.
- **Diperiksa di emulator** Android 9, 13, dan 16 (`aplikasi/alat/fitur.py`): sistem mencatat bunyi dan getarnya benar-benar diputar. Emulator Android 9 tidak punya motor getar, jadi di sana hanya bunyinya. Rasa getar dan kerasnya bunyi hanya bisa dinilai di HP sungguhan.

**Gerak yang dipasang:** pindah halaman dan tab memudar sambil bergeser sedikit, baris daftar masuk dan keluar halus, lembar naik dan turun, catatan terbang ke tab Catat, grafik Beranda tergambar satu kali, dan kalimat "yang kurang" bergoyang 4 dp. Semuanya diam saat "Kurangi animasi" aktif.
