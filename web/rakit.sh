#!/bin/sh
# Menyiapkan halaman hitung untuk dipasang: mengisi kunci publik server dan nomor versi.
# Pakai: KLOPLY_SERVER_KUNCI=... sh web/rakit.sh   → hasilnya di web/keluar
set -eu
cd "$(dirname "$0")"
case "${KLOPLY_SERVER_KUNCI:-}" in
  sb_publishable_*) ;;
  *) echo "KLOPLY_SERVER_KUNCI harus kunci publik (sb_publishable_...)" >&2; exit 1 ;;
esac
rm -rf keluar
cp -R hitung keluar
versi=$(cat hitung/* | sha256sum | cut -c1-12)
sed -i "s|__KLOPLY_SERVER_KUNCI__|$KLOPLY_SERVER_KUNCI|" keluar/setelan.js
sed -i "s|__VERSI__|$versi|" keluar/sw.js
echo "web/keluar siap, versi $versi"
