// Menyimpan halaman ini di HP, supaya tetap terbuka tanpa sinyal setelah dibuka sekali. Tidak menyimpan isi hitungan.
const NAMA = 'hitung-__VERSI__';
const BERKAS = ['./', 'hitung.css', 'hitung.js', 'relay.js', 'angka.js', 'setelan.js', 'ikon.svg'];

self.addEventListener('install', e => e.waitUntil(caches.open(NAMA).then(c => c.addAll(BERKAS)).then(() => self.skipWaiting())));
self.addEventListener('activate', e => e.waitUntil(
  caches.keys().then(k => Promise.all(k.filter(x => x !== NAMA).map(x => caches.delete(x)))).then(() => self.clients.claim()),
));
self.addEventListener('fetch', e => {
  if (e.request.method !== 'GET' || new URL(e.request.url).origin !== location.origin) return;
  const jaringan = fetch(e.request);
  // Sinyal yang lambat tidak menahan halaman: setelah 3 detik [D] dipakai salinan di HP.
  const batas = new Promise((_, gagal) => setTimeout(gagal, 3000));
  e.respondWith(Promise.race([jaringan, batas]).catch(async () =>
    // /1, /2, dan /3 adalah halaman yang sama dengan ./ (web/rakit.sh).
    await caches.match(e.request.mode === 'navigate' ? './' : e.request, { ignoreSearch: true }) ?? jaringan));
});
