// Menyajikan halaman untuk emulator, dengan satu link palsu yang dijawab dari sini. Tidak menghubungi server sungguhan.
// node web/uji/ponsel.mjs → menulis alamat yang dibuka di Chrome emulator (ponsel.py) dan Safari iPhone (iphone/),
// lalu setiap kiriman yang diterima.
import { createServer } from 'node:http';
import { acak, bukaRapat, kunciRapat } from '../hitung/relay.js';
import { sajikan } from './sajian.mjs';

const kunci = acak();
const tugas = await kunciRapat(kunci, 'tugas', { versi: 1, usaha: 'Kedai Teduh', bahan: [
  { nama: 'Susu UHT full cream', kemasan: 'kotak', isi: '1 liter', tempat: 'Kulkas bar', wajar: 22.5 },
  { nama: 'Gula aren cair', kemasan: 'botol', isi: '1 liter', tempat: 'Rak kering', wajar: 21 },
] });
createServer(async (minta, jawab) => {
  let isi = '';
  for await (const x of minta) isi += x;
  const kiriman = minta.method === 'POST' && minta.url.endsWith('relay_kirim');
  if (kiriman) console.log(JSON.stringify(await bukaRapat(kunci, 'hasil', JSON.parse(isi).hasil)));
  jawab.writeHead(200, { 'Access-Control-Allow-Origin': '*', 'Access-Control-Allow-Headers': 'apikey, content-type', 'Content-Type': 'application/json' });
  jawab.end(kiriman ? '"terima"' : minta.method === 'POST' ? JSON.stringify([{ tugas, berlaku_sampai: new Date(Date.now() + 12 * 3600_000) }]) : '');
}).listen(3000, '127.0.0.1');
const situs = await sajikan({ alamat: 'http://localhost:3000', jalur: '/rpc/', kunci: 'uji' }, 8080);
console.log(`${situs.alamat}#${acak()}${kunci}`);
