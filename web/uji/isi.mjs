// Mengisi satu link dengan kode sandi milik halaman karyawan. Dipakai LinkHitungTest.kt untuk memastikan aplikasi dan halaman saling mengerti.
// node web/uji/isi.mjs <alamat server> <link> <nama> <jumlah dalam JSON>  → menulis tugas yang terbaca, lalu jawaban servernya
import { acak, bacaLink, bukaTugas, kirimHasil } from '../hitung/relay.js';

const [alamat, link, nama, jumlah] = process.argv.slice(2);
const server = { alamat, jalur: '/rpc/', kunci: 'uji' };
const l = bacaLink(new URL(link).hash);
const t = await bukaTugas(server, l);
console.log(JSON.stringify(t.tugas ?? t));
console.log(await kirimHasil(server, l, acak(), { versi: 1, nama, jumlah: JSON.parse(jumlah), jeda: 60_000 }));
