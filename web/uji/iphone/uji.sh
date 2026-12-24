# Satu iPhone di simulator, dipanggil iphone.yml dari akar repo: sh uji.sh <nama> <saringan jq untuk memilih dari hp.json>
hasil="$PWD/hasil/$1"; mkdir -p "$hasil"
jq -c "$2" hp.json
udid=$(jq -r "$2 | .udid" hp.json)
xcrun simctl boot "$udid"; xcrun simctl bootstatus "$udid" -b >/dev/null
# Perkenalan papan ketik iOS menutupi hurufnya saat pertama dibuka.
xcrun simctl spawn "$udid" defaults write com.apple.keyboard.preferences DidShowContinuousPathIntroduction -bool true
KLOPLY_CATAT=1 node web/uji/ponsel.mjs >"$hasil/server.txt" 2>&1 &
server=$!
until [ -s "$hasil/server.txt" ]; do sleep 1; done
kode=0
TEST_RUNNER_ALAMAT="$(head -1 "$hasil/server.txt")" TEST_RUNNER_HASIL="$hasil" xcodebuild test -project web/uji/iphone/Halaman.xcodeproj \
  -scheme Halaman -destination "id=$udid" >"$hasil/xcode.txt" 2>&1 || kode=1
grep -E "^(LOLOS|GAGAL|CATATAN)|error:|\*\* TEST" "$hasil/xcode.txt"
echo "Yang diterima server uji:"; tail -n +2 "$hasil/server.txt" | cut -c1-220
grep -q '^{"versi":1,"nama":"Rani","jumlah":\[12,3\]' "$hasil/server.txt" || { echo "GAGAL kiriman tidak sama"; kode=1; }
kill $server
xcrun simctl shutdown "$udid"
exit $kode
