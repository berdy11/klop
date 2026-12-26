// Menyajikan web/hitung seperti nanti di hosting: aturan keamanan dari _headers ikut dipasang.
import { createServer } from 'node:http';
import { readFile } from 'node:fs/promises';

const AKAR = new URL('../hitung/', import.meta.url);
const JENIS = { html: 'text/html; charset=utf-8', js: 'text/javascript; charset=utf-8', css: 'text/css; charset=utf-8', svg: 'image/svg+xml', jpg: 'image/jpeg' };

/** [tambahan]: kode uji yang ikut dimuat di halaman, lewat setelan.js. */
export async function sajikan(server, port = 0, tambahan = '') {
  const aturan = Object.fromEntries((await readFile(new URL('_headers', AKAR), 'utf8')).split('\n').slice(1).filter(x => x.includes(':'))
    .map(x => [x.slice(0, x.indexOf(':')).trim(), x.slice(x.indexOf(':') + 1).trim()]));
  aturan['Content-Security-Policy'] = aturan['Content-Security-Policy'].replace(/https:\/\/\S+\.supabase\.co/, server.alamat);
  const s = createServer(async (minta, jawab) => {
    // Seperti hasil web/rakit.sh: /1 sampai /27 adalah halaman yang sama, begitu juga /join-2 sampai /join-9.
    // Alamat tanpa akhiran, misalnya /privacy, membuka file .html-nya, sama seperti di Cloudflare Pages.
    const nama = new URL(minta.url, 'http://x').pathname.slice(1).replace(/^\d*$/, 'index.html').replace(/^join-\d$/, 'join.html').replace(/^[^.]+$/, '$&.html');
    try {
      const isi = nama === 'setelan.js' ? `export const SERVER = ${JSON.stringify(server)};\n${tambahan}` : await readFile(new URL(nama, AKAR));
      jawab.writeHead(200, { ...aturan, 'Content-Type': JENIS[nama.split('.').pop()] ?? 'text/plain' }).end(isi);
    } catch {
      jawab.writeHead(404).end();
    }
  });
  await new Promise(r => s.listen(port, '127.0.0.1', r));
  return { alamat: `http://localhost:${s.address().port}/`, tutup: () => { s.close(); s.closeAllConnections(); } };
}
