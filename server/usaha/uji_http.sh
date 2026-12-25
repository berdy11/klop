#!/bin/bash
# Kontrak HTTP yang dipakai aplikasi, lewat PostgREST sungguhan. Dijalankan .github/workflows/usaha.yml setelah uji_postgrest.sql.
set -euo pipefail
S=${KLOPLY_UJI_SERVER:?}; K=${KLOPLY_UJI_JWT:?}; ISI=$(mktemp)
acak() { cat /proc/sys/kernel/random/uuid; }
b64() { openssl base64 -A | tr '+/' '-_' | tr -d '='; }
sesi() { # orang, umur dalam detik
  local i; i="$(printf '{"alg":"HS256","typ":"JWT"}' | b64).$(printf '{"role":"authenticated","sub":"%s","exp":%s}' "$1" $(($(date +%s) + ${2:-3600})) | b64)"
  printf '%s.%s' "$i" "$(printf %s "$i" | openssl dgst -sha256 -hmac "$K" -binary | b64)"
}
kirim() { curl -sS -o "$ISI" -w '%{http_code}' -H "Authorization: Bearer $1" -H 'Content-Type: application/json' -d "$3" "$S/rpc/$2"; }
baca() { curl -sS -o "$ISI" -w '%{http_code}' -H "Authorization: Bearer $1" "$S/$2"; }
cek() { # nama, kode yang diharapkan, kode yang didapat, saringan jq yang harus benar
  if [ "$2" != "$3" ] || { [ -n "${4:-}" ] && ! jq -e "$4" "$ISI" >/dev/null; }; then echo "GAGAL: $1 ($3)"; cat "$ISI"; exit 1; fi
  echo "lolos: $1"
}
catat() { # cabang, jumlah
  jq -cn --arg u "$U" --arg c "$1" --argjson n "$2" '{usaha: $u, daftar: [range($n) | {id: ($c[0:24] + ("00000000000\(.)" | .[-12:])), jenis: "belanja",
    terjadi: "2026-12-26T00:00:00Z", cabang_id: $c, cabang_ke: null, isi: {kunci: "belanja:\(.)"}}]}'
}
P=$(acak); D=$(acak); U=$(acak); C1=$(acak); C2=$(acak)
p=$(sesi "$P"); d=$(sesi "$D"); kode=$(openssl rand -hex 32)
for o in "$P" "$D"; do kirim "$p" uji_daftar "{\"id\":\"$o\"}" >/dev/null; done

cek 'usaha dibuat' 204 "$(kirim "$p" usaha_buat "{\"id\":\"$U\",\"nama\":\"Kedai\",\"cabang_id\":\"$C1\",\"cabang_nama\":\"Pusat\"}")"
T="{\"usaha\":\"$U\",\"id\":\"$C2\",\"nama\":\"Timur\"}"
cek 'cabang ditambah' 204 "$(kirim "$p" cabang_tambah "$T")"
cek 'cabang yang sama: 409 dan 23505' 409 "$(kirim "$p" cabang_tambah "$T")" '.code == "23505" and .message == "cabang sudah ada"'
cek 'cabang ketiga' 204 "$(kirim "$p" cabang_tambah "{\"usaha\":\"$U\",\"id\":\"$(acak)\",\"nama\":\"Barat\"}")"
cek 'melewati batas: P0001' 400 "$(kirim "$p" cabang_tambah "{\"usaha\":\"$U\",\"id\":\"$(acak)\",\"nama\":\"Utara\"}")" '.code == "P0001" and .message == "batas cabang"'
cek 'undangan dibuat' 200 "$(kirim "$p" undangan_buat "{\"usaha\":\"$U\",\"cabang\":\"$C2\",\"panggilan\":\"Dewi\",\"kode\":\"$kode\"}")"
cek 'undangan dilihat' 200 "$(kirim "$d" undangan_lihat "{\"kode\":\"$kode\"}")" '.[0] == {"nama_usaha":"Kedai","nama_cabang":"Timur","panggilan":"Dewi"}'
cek 'undangan diterima' 200 "$(kirim "$d" undangan_terima "{\"kode\":\"$kode\"}")" ". == \"$U\""

cek 'pemilik mengirim 450 catatan' 200 "$(kirim "$p" kejadian_kirim "$(catat "$C2" 450)")" '. == 450'
cek 'catatan cabang lain' 200 "$(kirim "$p" kejadian_kirim "$(catat "$C1" 5)")" '. == 455'
ambil="kejadian?select=urut,jenis,cabang_id,cabang_ke,isi,terjadi,oleh&usaha_id=eq.$U&order=urut&limit=200"
cek 'halaman pertama berurutan' 200 "$(baca "$d" "$ambil&urut=gt.0")" 'length == 200 and .[0].urut == 1 and .[199].urut == 200'
cek 'halaman terakhir, tanpa cabang lain' 200 "$(baca "$d" "$ambil&urut=gt.400")" 'length == 50 and .[49].urut == 450'
cek 'tidak ada yang baru: daftar kosong' 200 "$(baca "$d" "$ambil&urut=gt.450")" '. == []'
cek 'pemilik melihat anggota beserta nama cabangnya' 200 "$(baca "$p" "anggota?select=orang,panggilan,cabang_id,masuk,cabang(nama)&usaha_id=eq.$U&order=masuk")" \
  ".[0].orang == \"$D\" and .[0].panggilan == \"Dewi\" and .[0].cabang.nama == \"Timur\" and (.[0].masuk | length) > 10"
aku="anggota?select=cabang_id,panggilan,masuk&usaha_id=eq.$U&orang=eq.$D"
cek 'kepala cabang membaca keanggotaannya' 200 "$(baca "$d" "$aku")" ".[0].cabang_id == \"$C2\""

cek 'paket terbaca' 200 "$(kirim "$p" langganan_baca "{\"usaha\":\"$U\"}")" \
  '.[0] | .berlaku == false and .paket == "gratis" and .batas_cabang == 3 and (.cabang_aktif | length) == 3 and .uji_sampai == null'
cek 'masa coba tanpa isian' 200 "$(kirim "$p" uji_mulai '{}')" 'length > 10'
cek 'masa coba dari HP' 200 "$(kirim "$p" uji_mulai "{\"mulai\":\"$(date -u -d '1 day ago' +%FT%TZ)\"}")" 'length > 10'
kirim "$p" uji_batas '{"nyala":true}' >/dev/null
cek 'cabang dikunci' 400 "$(kirim "$p" kejadian_kirim "$(catat "$C2" 451)")" '.code == "P0001" and .message == "cabang dikunci"'
cek 'kepala cabang membaca cabang aktif' 200 "$(kirim "$d" cabang_aktif "{\"usaha\":\"$U\"}")" ". == [\"$C1\"]"
kirim "$p" uji_batas '{"nyala":false}' >/dev/null

for _ in $(seq 60); do kirim "$d" undangan_lihat '{"kode":"x"}' >/dev/null; done
cek 'terlalu sering dijawab 429' 429 "$(kirim "$d" undangan_lihat '{"kode":"x"}')" '.message == "terlalu sering"'

cek 'dikeluarkan' 200 "$(kirim "$p" anggota_keluar "{\"usaha\":\"$U\",\"orang\":\"$D\"}")" '. == true'
cek 'setelah dikeluarkan: daftar kosong, bukan galat' 200 "$(baca "$d" "$aku")" '. == []'
cek 'catatannya juga kosong' 200 "$(baca "$d" "$ambil&urut=gt.0")" '. == []'
cek 'mengirim dijawab tidak punya akses' 400 "$(kirim "$d" kejadian_kirim "$(catat "$C2" 1)")" '.message == "tidak punya akses"'
cek 'sesi yang habis dijawab 401, bukan daftar kosong' 401 "$(baca "$(sesi "$D" -60)" "$aku")"
cek 'tanpa akun ditolak' 401 "$(curl -sS -o "$ISI" -w '%{http_code}' "$S/$aku")"
