// Menyimpan halaman ini di HP, supaya tetap terbuka tanpa sinyal setelah dibuka sekali. Tidak menyimpan isi hitungan.
const NAMA = 'hitung-__VERSI__';
const BERKAS = ['./', 'hitung.css', 'hitung.js', 'relay.js', 'angka.js', 'bahasa-hitung.js', 'teks-es.js', 'teks-pt.js', 'teks-ms.js', 'teks-vi.js', 'teks-th.js', 'teks-tr.js', 'teks-ar.js',
  'setelan.js', 'ikon.svg'];

self.addEventListener('install', e => e.waitUntil(caches.open(NAMA).then(c => c.addAll(BERKAS)).then(() => self.skipWaiting())));
self.addEventListener('activate', e => e.waitUntil(
  caches.keys().then(k => Promise.all(k.filter(x => x !== NAMA).map(x => caches.delete(x)))).then(() => self.clients.claim()),
));
self.addEventListener('fetch', e => {
  const { origin, pathname } = new URL(e.request.url);
  if (e.request.method !== 'GET' || origin !== location.origin) return;
  // Kebijakan privasi dan hapus akun selalu dari server; tanpa ini, sinyal lambat membuka halaman hitung sebagai gantinya.
  if (e.request.mode === 'navigate' && !/^\/([1-9]|1[0-9]|2[0-7])?$/.test(pathname)) return;
  const jaringan = fetch(e.request);
  // Sinyal yang lambat tidak menahan halaman: setelah 3 detik [D] dipakai salinan di HP.
  const batas = new Promise((_, gagal) => setTimeout(gagal, 3000));
  e.respondWith(Promise.race([jaringan, batas]).catch(async () =>
    // /1 sampai /27 adalah halaman yang sama dengan ./ (web/rakit.sh).
    await caches.match(e.request.mode === 'navigate' ? './' : e.request, { ignoreSearch: true }) ?? jaringan));
});
