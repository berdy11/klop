#!/bin/sh
# Merender gambar toko dari HTML ke desain/toko/hasil/ dengan Chrome yang terpasang.
# Pakai: sh desain/toko/rakit.sh   (CHROME=... bila Chrome ada di tempat lain)
set -eu
cd "$(dirname "$0")"
CHROME="${CHROME:-/c/Program Files/Google/Chrome/Application/chrome.exe}"
asal="file:///$(pwd -W 2>/dev/null || pwd)"
mkdir -p hasil
render() { # <halaman> <lebar> <tinggi> <keluar>
  "$CHROME" --headless=new --disable-gpu --allow-file-access-from-files --hide-scrollbars --force-device-scale-factor=1 \
    --window-size="$2,$3" --virtual-time-budget=4000 --screenshot="$(pwd -W 2>/dev/null || pwd)/hasil/$4" "$asal/$1" 2>/dev/null
}
for n in 1 2 3 4 5 6 7 8; do render "gambar.html?n=$n" 1080 1920 "id-$n.png"; done
render grafis-fitur.html 1024 500 grafis-fitur.png
render ikon.html 512 512 ikon.png
# Play meminta ikon PNG 32 bit, sedangkan Chrome menyimpan gambar tanpa bagian bening sebagai 24 bit.
powershell -NoProfile -Command "Add-Type -A System.Drawing; \$p='$(pwd -W)/hasil/ikon.png'; \$a=[Drawing.Image]::FromFile(\$p); \$b=New-Object Drawing.Bitmap 512,512,([Drawing.Imaging.PixelFormat]::Format32bppArgb); \$g=[Drawing.Graphics]::FromImage(\$b); \$g.DrawImage(\$a,0,0,512,512); \$g.Dispose(); \$a.Dispose(); \$b.Save(\$p,[Drawing.Imaging.ImageFormat]::Png)"
