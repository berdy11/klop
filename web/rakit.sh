#!/bin/sh
# Menyiapkan halaman hitung untuk dipasang: mengisi kunci publik server dan nomor versi.
# Pakai: KLOPLY_SERVER_KUNCI=... sh web/rakit.sh   → hasilnya di web/keluar
set -eu
cd "$(dirname "$0")"
# Spasi, baris baru, dan tanda kutip yang ikut tersalin dibuang. Isi kuncinya tidak pernah ditulis di catatan rakitan.
kunci=$(printf %s "${KLOPLY_SERVER_KUNCI:-}" | tr -d "[:space:]\"'")
tolak() { echo "KLOPLY_SERVER_KUNCI $1" >&2; exit 1; }
case "$kunci" in
  sb_publishable_?*) ;;
  "") tolak "kosong. Tambahkan variabel dengan nama persis itu, untuk Production." ;;
  sb_secret_*) tolak "berisi kunci RAHASIA. Hapus dari sini, ganti kunci itu di Supabase, lalu pakai yang berawalan sb_publishable_." ;;
  eyJ*) tolak "berisi kunci model lama. Hapus dari sini, lalu pakai yang berawalan sb_publishable_." ;;
  *) tolak "bukan kunci publik. Awalannya harus sb_publishable_." ;;
esac
rm -rf keluar
cp -R hitung keluar
versi=$(cat hitung/*.* | sha256sum | cut -c1-12)
# Alamat /1, /2, dan /3 membuka halaman yang sama; bedanya hanya gambar kartunya di WhatsApp (LinkHitung.kt, KARTU).
# /4, /5, dan /6 gambarnya sama, tetapi tulisan kartunya berbahasa Inggris. Yang mengganti bahasa halamannya isi linknya (bahasa-hitung.js).
for n in 1 2 3; do
  sed "s|kartu-1\.jpg|kartu-$n.jpg|" hitung/index.html > "keluar/$n.html"
  sed 's|<html lang="id">|<html lang="en">|
    s|Hitung stok dari HP sendiri, tanpa akun dan tanpa aplikasi\.|Count stock on your own phone, no account and no app.|
    s|Ketuk untuk mulai hitung|Tap to start counting|
    s|Cukup dari HP-mu, tanpa akun dan tanpa aplikasi\.|Right on your phone, no account and no app.|
    s|Hitung stok · Kloply|Stock count · Kloply|
    s|Membuka daftar bahan…|Opening the ingredient list…|' "keluar/$n.html" > "keluar/$((n + 3)).html"
done
sed -i "s|__KLOPLY_SERVER_KUNCI__|$kunci|" keluar/setelan.js
sed -i "s|__VERSI__|$versi|" keluar/sw.js

# Kebijakan privasi, syarat, dan hapus akun hanya terbit kalau nama pengembang dan kontaknya sudah diisi.
isi() { sed -n "s/^$1=[[:space:]]*//p" "${IDENTITAS:-identitas.properties}" | tr -d "\r" | sed 's/&/\&amp;/g; s/</\&lt;/g; s/"/\&quot;/g; s/[&|\\]/\\&/g'; }
pengembang=$(isi pengembang); badan=$(isi badan); kontak=$(isi kontak); berlaku=$(isi berlaku)
# Bulan yang ejaannya sama di kedua bahasa (April, September, November) tidak perlu diganti.
berlaku_en=$(printf %s "$berlaku" | sed 's/Januari/January/; s/Februari/February/; s/Maret/March/; s/Mei/May/; s/Juni/June/; s/Juli/July/; s/Agustus/August/; s/Oktober/October/; s/Desember/December/')
naskah="keluar/privacy.html keluar/terms.html keluar/delete-account.html"
if [ -n "$pengembang" ] && [ -n "$kontak" ] && [ -n "$berlaku" ]; then
  sed -i "s|__PENGEMBANG__|$pengembang|g; s|__BADAN__|${badan:-$pengembang}|g; s|__BERLAKU_EN__|$berlaku_en|g; s|__KONTAK__|$kontak|g; s|__BERLAKU__|$berlaku|g" $naskah
else
  rm -f $naskah keluar/hapus.js keluar/bahasa.js
  echo "Kebijakan privasi, syarat, dan hapus akun belum diterbitkan: isi web/identitas.properties"
fi

# Gambar di email (server/email) boleh disimpan lama. Isinya tidak pernah diganti; gambar baru memakai nama baru.
printf "\n/mail/*\n  ! Cache-Control\n  Cache-Control: public, max-age=31536000, immutable\n" >> keluar/_headers
echo "web/keluar siap, versi $versi"
