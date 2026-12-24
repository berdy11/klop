// Menyajikan halaman untuk emulator, dengan satu link palsu yang dijawab dari sini. Tidak menghubungi server sungguhan.
// node web/uji/ponsel.mjs → menulis alamat yang dibuka di Chrome emulator (ponsel.py) dan Safari iPhone (iphone/),
// lalu setiap kiriman yang diterima. Dengan KLOPLY_CATAT=1, setiap sentuhan yang sampai ke halaman ikut ditulis.
import { createServer } from 'node:http';
import { acak, bukaRapat, kunciRapat } from '../hitung/relay.js';
import { sajikan } from './sajian.mjs';

const kunci = acak();
const catat = `const t0 = performance.now(), v = visualViewport;
for (const n of ['touchstart', 'touchend', 'touchcancel', 'pointercancel', 'click', 'focusin', 'focusout', 'contextmenu']) addEventListener(n, e => {
  const t = e.changedTouches?.[0] ?? e, k = document.querySelector('.kaki')?.getBoundingClientRect();
  fetch('http://localhost:3000/catat', { method: 'POST', body: JSON.stringify([Math.round(performance.now() - t0), n, e.target.className || e.target.id || e.target.tagName,
    Math.round(t.clientX ?? 0), Math.round(t.clientY ?? 0), 'pandang ' + [v.height, v.offsetTop, v.pageTop, innerHeight, scrollY].map(Math.round), 'kaki ' + [k?.top, k?.bottom].map(Math.round)]) }).catch(() => {});
}, { capture: true, passive: true });`;
const tugas = await kunciRapat(kunci, 'tugas', { versi: 1, usaha: 'Kedai Teduh', bahan: [
  { nama: 'Susu UHT full cream', kemasan: 'kotak', isi: '1 liter', tempat: 'Kulkas bar', wajar: 22.5 },
  { nama: 'Gula aren cair', kemasan: 'botol', isi: '1 liter', tempat: 'Rak kering', wajar: 21 },
] });
createServer(async (minta, jawab) => {
  let isi = '';
  for await (const x of minta) isi += x;
  if (minta.url === '/catat' && isi) console.log('SENTUH ' + isi);
  const kiriman = minta.method === 'POST' && minta.url.endsWith('relay_kirim');
  if (kiriman) console.log(JSON.stringify(await bukaRapat(kunci, 'hasil', JSON.parse(isi).hasil)));
  jawab.writeHead(200, { 'Access-Control-Allow-Origin': '*', 'Access-Control-Allow-Headers': 'apikey, content-type', 'Content-Type': 'application/json' });
  jawab.end(kiriman ? '"terima"' : minta.method === 'POST' ? JSON.stringify([{ tugas, berlaku_sampai: new Date(Date.now() + 12 * 3600_000) }]) : '');
}).listen(3000, '127.0.0.1');
const situs = await sajikan({ alamat: 'http://localhost:3000', jalur: '/rpc/', kunci: 'uji' }, 8080, process.env.KLOPLY_CATAT ? catat : '');
console.log(`${situs.alamat}#${acak()}${kunci}`);
