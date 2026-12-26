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
# Alamat /1 sampai /27 membuka halaman yang sama; bedanya hanya gambar dan bahasa kartunya di WhatsApp (LinkHitung.kt, KARTU). Tiga gambar
# untuk tiap bahasa, menurut urutan kartu.txt. Begitu juga undangan: join, lalu join-2 sampai join-9. Yang mengganti bahasa halamannya isi
# linknya (bahasa-hitung.js) atau bahasa browsernya (join.js).
kepala() { # kode, judul kartu, keterangan, judul tab
  sed "s|<html lang=\"id\">|<html lang=\"$1\"$([ "$1" != ar ] || printf ' dir="rtl"')>|
    s|\(<meta property=\"og:title\" content=\"\)[^\"]*|\1$2|
    s|\(<meta property=\"og:description\" content=\"\)[^\"]*|\1$3|
    s|\(<meta name=\"description\" content=\"\)[^\"]*|\1$3|
    s|<title>.*</title>|<title>$4</title>|"
}
ke=0
tr -d '\r' < kartu.txt | grep -v '^#' > keluar/kartu.daftar
while IFS='|' read -r kode judul ket tab membuka undangan undanganKet; do
  [ -n "$undanganKet" ] || { echo "kartu.txt: baris $kode tidak lengkap" >&2; exit 1; }
  for n in 1 2 3; do
    kepala "$kode" "$judul" "$ket" "$tab" < hitung/index.html | sed "s|kartu-1\.jpg|kartu-$n.jpg|; s|Membuka daftar bahan…|$membuka|" > "keluar/$((ke * 3 + n)).html"
  done
  [ "$ke" = 0 ] || kepala "$kode" "$undangan" "$undanganKet" "$undangan" < hitung/join.html > "keluar/join-$((ke + 1)).html"
  ke=$((ke + 1))
done < keluar/kartu.daftar
rm keluar/kartu.daftar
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
