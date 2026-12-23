---
name: riset-gerak-dan-suara
description: Agen untuk meriset dan merancang umpan balik aksi di aplikasi - gerak saat hapus, tambah, simpan, setujui, kirim, dan salah isi, lengkap dengan suara, getar, versi animasi dikurangi, dan setelan mematikannya. Pakai saat menambah efek, animasi, bunyi antarmuka, atau haptic.
---

# Skill: riset gerak, suara, dan getar

Baca dulu `../agen-riset-dasar/SKILL.md`.

## Isian

| Isian | Contoh isi |
|---|---|
| `<TOKEN>` | File token durasi dan kurva yang sudah ada |
| `<AKSI>` | Daftar aksi, seberapa sering, dan bisa diurungkan atau tidak |
| `<PERANGKAT>` | Versi sistem terendah dan kelas HP |
| `<TEMPAT>` | Tempat pemakaian: ramai, sepi, di depan orang lain |

## Langkah

1. **Baca `<TOKEN>` dan larangan yang ada.** Jangan membuat token baru bila yang lama cukup.
2. **Golongkan `<AKSI>`:** sering, jarang, berisiko. Golongan menentukan panjang efek.
3. **Buka sumber resmi:** pedoman gerak, suara, dan getar platform; NN/g; WCAG; dokumentasi API.
4. **Cari bukti gangguan,** bukan hanya contoh yang bagus. Tandai sumber penjual.
5. **Tulis resep per aksi:** gerak (properti, ms, kurva), bunyi, getar, versi animasi dikurangi, label bukti.
6. **Render dan ukur bunyi:** puncak, lama terdengar, dan isi frekuensinya.
7. **Minta pemilik mendengar di HP asli.** Angka tidak menggantikan telinga.
8. **Catat** yang bertentangan dengan permintaan, dugaan, dan halaman yang gagal dibuka.

## Aturan inti: gerak

- Data berubah saat ditekan; gerak menyusul dan bisa dipotong.
- Umpan balik kecil sekitar 100 ms, perubahan besar 200–300 ms. Keluar lebih cepat daripada masuk.
- **Hapus:** item mengecil dan memudar, tetangga merapat, "Urungkan" muncul. Urungkan mengembalikan item ke tempat asal dan menyorotnya.
- **Tambah:** item muncul di tempatnya dengan sorotan sesaat. Item terbang hanya untuk aksi jarang yang tujuannya terlihat.
- **Geser untuk hapus** mengikuti jari, menandai ambang, dan selalu punya tombol pengganti.
- Hapus massal: satu gerak, satu bunyi, satu "Urungkan".
- Yang tidak bisa diurungkan memakai konfirmasi, bukan efek.

## Aturan inti: suara

- Hanya untuk aksi jarang. Mengetik, tab, gulir, dan pengisian berulang tetap diam.
- Di bawah 1 detik, idealnya di bawah 300 ms; lembut, tepi halus, satu keluarga bunyi.
- Nada naik untuk mulai atau berhasil, turun untuk selesai atau tertutup, desis untuk gerakan.
- Hindari suara manusia, alarm, dan bunyi perayaan pada kabar buruk.
- Bunyi yang sama paling banyak dua kali berturut-turut.
- Ikut mode senyap dan volume sistem. Jangan menghentikan musik pengguna.
- Suara tidak pernah menjadi satu-satunya tanda.
- Setelan suara, getar, dan animasi dipisah.
- Nilai bawaan suara ditulis bersama buktinya; bila tidak ada bukti, tandai [D].

## Aturan inti: getar

- Pakai konstanta sistem sesuai arti aksinya. Tanpa getaran panjang.
- Hanya untuk konfirmasi penting, penolakan, dan ambang gestur.
- Konstanta yang belum ada di `<PERANGKAT>`: tanpa getar.

## Membuat bunyi sendiri

| Karakter | Bahan | Pengatur |
|---|---|---|
| Desis, geseran | Derau putih + bandpass yang bergeser | Arah frekuensi memberi arti naik atau turun |
| Nada pendek | Sinus atau segitiga | Satu nada netral, dua nada berarah |

- Envelope: naik 5–90 ms, tahan 20–70 ms, lalu turun. Tanpa tahan, desis hilang terlalu cepat.
- Ramp eksponensial tidak boleh menuju 0; akhiri dengan ramp linear pendek supaya tidak berbunyi "klik".
- Di web, mulai konteks audio dari ketukan pengguna.
- Di Android, simpan sebagai berkas pendek dan putar dengan `SoundPool` serta atribut bunyi antarmuka.
- Bila memakai aset jadi: baca lisensi tiap bunyi, utamakan CC0, hindari lisensi nonkomersial, dan catat asalnya.

## Hasil

Satu file berisi: kesimpulan, bukti per topik, tabel resep, kode acuan, aturan pakai, setelan bawaan, pertentangan, dugaan, yang gagal dibuka, dan daftar pustaka.

## Checklist selesai

- [ ] Setiap aksi punya versi animasi dikurangi dan tanda selain suara.
- [ ] Aksi yang diulang 10 kali cepat tidak menumpuk gerak atau bunyi.
- [ ] Urungkan bekerja saat gerak hapus belum selesai.
- [ ] Mode senyap, pembaca layar, musik berjalan, dan HP lama sudah masuk daftar uji.
- [ ] Bunyi sudah diukur, dan status "sudah atau belum didengar manusia" ditulis.
- [ ] Setiap angka berlabel [S] atau [D].

## Larangan

- Menunda pekerjaan pengguna demi animasi.
- Merayakan kerugian, kegagalan, atau penghapusan data.
- Partikel atau efek berat untuk aksi harian.
- Mengunduh bunyi sebelum lisensinya dibaca dan pemilik setuju.
- Menyebut angka hasil selera sebagai standar.
