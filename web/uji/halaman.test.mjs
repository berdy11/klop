// Halaman karyawan di Chrome sungguhan, dengan SQL relay sungguhan di belakang PostgREST.
// playwright-core (Apache-2.0) hanya dipakai di sini, untuk menjalankan Chrome yang sudah ada di GitHub Actions; tidak ikut ke halaman.
// Dengan KLOPLY_UJI_MESIN=webkit, pengujian yang sama memakai WebKit, mesin yang juga dipakai Safari iPhone.
import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { mkdir, readFile, readdir, writeFile } from 'node:fs/promises';
import { after, before, test } from 'node:test';
import { chromium, webkit } from 'playwright-core';
import { acak, bukaRapat, kunciRapat } from '../hitung/relay.js';
import { angka, bacaAngka, jam, pecahan, waktu } from '../hitung/angka.js';
import { LAIN, bahasaDari, pakaiBahasa, satuan } from '../hitung/bahasa-hitung.js';
import { sajikan } from './sajian.mjs';

const server = { alamat: process.env.KLOPLY_UJI_SERVER, jalur: '/rpc/', kunci: 'uji' };
const BAHAN = [
  { nama: 'Susu UHT full cream', kemasan: 'kotak', isi: '1 liter', tempat: 'Kulkas bar', wajar: 22.5 },
  { nama: 'Gula <b>aren</b> cair', kemasan: 'botol', isi: '1 liter', tempat: null, wajar: 21 },
  { nama: 'Es krim vanila', kemasan: 'bak', isi: '5 liter', tempat: 'Freezer', wajar: null },
];
const SAFARI = process.env.KLOPLY_UJI_MESIN === 'webkit';
// Dua pesan WebKit yang bukan kesalahan halaman: Safari melewati pengaturan papan ketik milik Android, dan gaya yang ditolak
// dipasang Playwright setiap kali memotret. Gaya halaman yang melanggar aturan tetap ketahuan di Chrome.
const WAJAR = SAFARI ? /interactive-widget|Refused to apply a stylesheet/ : null;
let browser, situs;

const minta = async (nama, isi) => (await fetch(server.alamat + '/rpc/' + nama, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(isi) })).json();

/** Tanpa [tambahan], isinya seperti dari aplikasi lama: tidak menyebutkan bahasa. */
async function buatLink(tambahan) {
  const l = { token: acak(), pemilik: acak(), kunci: acak() };
  await minta('relay_buat', { token: l.token, token_pemilik: l.pemilik, tugas: await kunciRapat(l.kunci, 'tugas', { versi: 1, usaha: 'Kedai Teduh', bahan: BAHAN, ...tambahan }) });
  l.alamat = `${situs.alamat}#${l.token}${l.kunci}`;
  l.ambil = async () => Promise.all((await minta('relay_ambil', { token_pemilik: l.pemilik })).map(x => bukaRapat(l.kunci, 'hasil', x.hasil)));
  return l;
}

async function buka(link, orang) {
  const konteks = orang ?? await browser.newContext({ viewport: { width: 360, height: 740 }, hasTouch: true, isMobile: true, locale: 'id-ID', timezoneId: 'Asia/Jakarta' });
  const h = await konteks.newPage();
  h.galat = [];
  h.on('pageerror', e => h.galat.push(String(e)));
  h.on('console', m => { if (m.type() === 'error' && !/Failed to load resource/.test(m.text()) && !WAJAR?.test(m.text())) h.galat.push(m.text()); });
  await h.goto(link);
  h.tekan = nama => h.getByRole('button', { name: nama, exact: true }).click();
  h.judul = teks => h.getByRole('heading', { level: 1, name: teks }).waitFor({ timeout: 8000 });
  return h;
}

before(async () => {
  situs = await sajikan(server);
  browser = SAFARI ? await webkit.launch() : await chromium.launch({ channel: 'chrome' });
});
after(async () => {
  await browser?.close();
  situs?.tutup();
});

test('angka dibaca sama seperti di aplikasi', () => {
  assert.deepEqual(['1.500', '1.5', '1,5', ',5', '', 'abc', '-1', '1.2.3', ' 12 '].map(bacaAngka), [1500, 1.5, 1.5, .5, null, null, null, null, 12]);
  assert.deepEqual([1500, 2.25, .5, 1234567.89, 0].map(angka), ['1.500', '2,25', '0,5', '1.234.567,89', '0']);
  assert.deepEqual([pecahan(2.25), pecahan(1.3), pecahan(4)], [['2', '¼'], ['1,3', null], ['4', null]]);
});

test('angka, waktu, dan satuan dalam bahasa Inggris', () => {
  const t = new Date(2026, 11, 18, 21, 5).getTime();
  pakaiBahasa('en');
  try {
    assert.deepEqual(['1,500', '1.500', '1.5', '1,5', '1,234.5', '1.234,5', '1.2.3'].map(bacaAngka), [1500, 1.5, 1.5, 1.5, 1234.5, null, null]);
    assert.deepEqual([1500, 2.25, 1234567.89, 0].map(angka), ['1,500', '2.25', '1,234,567.89', '0']);
    assert.deepEqual(pecahan(1.3), ['1.3', null]);
    assert.match(waktu(t), /^Fri Dec\u00A018, 9:05\u00A0PM\u00A0/);
    assert.match(jam(new Date(2026, 11, 18, 0, 30).getTime()), /^12:30\u00A0AM/);
    assert.deepEqual([satuan('kotak', 1), satuan('kotak', .5), satuan('jerigen', 2), satuan('constructor', 2)], ['carton', 'cartons', 'jerigen', 'constructor']);
  } finally {
    pakaiBahasa('id');
  }
  assert.equal(satuan('kotak', 1), 'kotak');
  assert.match(waktu(t), /^Jum 18\u00A0Des, 21\.05\u00A0/);
});

test('setiap alamat kartu punya gambar dan bahasanya sendiri', async () => {
  execFileSync('sh', ['../rakit.sh'], { env: { ...process.env, KLOPLY_SERVER_KUNCI: 'sb_publishable_uji' } });
  const baca = nama => readFile(new URL(`../keluar/${nama}.html`, import.meta.url), 'utf8');
  const og = (isi, apa) => [...isi.matchAll(new RegExp(`og:${apa}" content="([^"]+)`, 'g'))].map(m => m[1]);
  // Tidak ada kalimat Indonesia yang tertinggal di bahasa lain. "Ketik" dan "bahan" juga kata Melayu.
  const indonesia = /tanpa akun\b|Ketuk|Hitung stok|Membuka daftar|Undangan|lang="id"/;
  const kepala = isi => isi.slice(0, isi.indexOf('<div id="pesan"'));
  const bahasa = ['id', 'en', 'es', 'pt', 'ms', 'vi', 'th', 'tr', 'ar'], judul = new Set(), undangan = new Set();
  // Urutannya sama dengan Bahasa.kt, yang memilih alamatnya.
  const kotlin = await readFile(new URL('../../aplikasi/mesin/src/main/kotlin/app/kloply/mesin/Bahasa.kt', import.meta.url), 'utf8');
  assert.deepEqual([...kotlin.matchAll(/^    ([A-Z]{2})\("/gm)].map(m => m[1].toLowerCase()), bahasa);
  assert.equal(await baca('index').then(x => og(x, 'title')[0]), 'Ketuk untuk mulai hitung');
  for (const [ke, b] of bahasa.entries()) {
    for (const n of [1, 2, 3]) {
      const isi = await baca(ke * 3 + n);
      assert.deepEqual(og(isi, 'image'), [`https://go.kloply.cloud/kartu-${n}.jpg`]);
      assert.match(isi, new RegExp(`<html lang="${b}"${b === 'ar' ? ' dir="rtl"' : ''}>`));
      (b === 'id' ? assert.match : assert.doesNotMatch)(kepala(isi), indonesia, b);
      judul.add(og(isi, 'title')[0]);
    }
    const j = await baca(ke ? `join-${ke + 1}` : 'join');
    assert.match(j, new RegExp(`<html lang="${b}"`));
    (b === 'id' ? assert.match : assert.doesNotMatch)(kepala(j), indonesia, b);
    assert.ok(og(j, 'title')[0].includes('Kloply') && og(j, 'description')[0], b);
    undangan.add(og(j, 'title')[0]);
  }
  assert.deepEqual([judul.size, undangan.size], [9, 9]);
  await assert.rejects(baca('28'));
  await assert.rejects(baca('join-10'));
  for (const n of [1, 2, 3]) {
    const gambar = await readFile(new URL(`../keluar/kartu-${n}.jpg`, import.meta.url));
    assert.equal(gambar.readUInt16BE(0), 0xFFD8);
    // Batas Meta 600 KB; beberapa sumber lain menyebut 300 KB (server/relay/README.md).
    assert.ok(gambar.length < 300_000, `kartu-${n}.jpg ${gambar.length} byte`);
  }
});

// Selama tanggal atau emailnya kosong, halamannya belum terbit; tesnya tetap memeriksa isinya dengan isian contoh.
async function rakitNaskah() {
  await mkdir('potret', { recursive: true });
  const isi = await readFile(new URL('../identitas.properties', import.meta.url), 'utf8');
  await writeFile('potret/identitas', isi.replace(/^berlaku=[ \t]*\r?$/m, 'berlaku=1 Januari 2027').replace(/^kontak=[ \t]*\r?$/m, 'kontak=bantuan@contoh.test'));
  execFileSync('sh', ['../rakit.sh'], { env: { ...process.env, KLOPLY_SERVER_KUNCI: 'sb_publishable_uji', IDENTITAS: 'uji/potret/identitas' } });
}

test('identitas yang tersimpan lengkap, dan sama di kedua bahasa', async () => {
  await rakitNaskah();
  for (const n of ['privacy', 'terms']) {
    const isi = await readFile(new URL(`../keluar/${n}.html`, import.meta.url), 'utf8');
    assert.ok(!isi.includes('__'), n);
    const [id, en] = isi.split('<article id="en"');
    // Bagian, daftar, dan alineanya berpasangan, supaya tidak ada yang hanya ditulis di satu bahasa.
    const susunan = x => (x.match(/<(h1|h2|li|p)\b/g) ?? []).join();
    assert.equal(susunan(id), susunan(en), n);
    assert.ok(!/href="[^"]*#en"/.test(id.replace(/<a class="ganti"[^>]*>/, '')) && !/href="[^"]*#id"/.test(en.replace(/<a class="ganti"[^>]*>/, '')), n);
  }
});

test('tidak ada tautan mati di halaman kebijakan', async () => {
  await rakitNaskah();
  const konteks = await browser.newContext();
  let banyak = 0;
  for (const n of ['privacy', 'terms', 'delete-account']) for (const bahasa of ['id', 'en']) {
    const h = await buka(`${situs.alamat}${n}#${bahasa}`, konteks);
    // Tautan pertama bisa milik bahasa yang disembunyikan, jadi cukup ada.
    await h.waitForSelector('a', { state: 'attached' });
    const tautan = await h.$$eval('a', a => a.map(x => ({ tulis: x.getAttribute('href'), penuh: x.href })));
    for (const { tulis, penuh } of tautan) {
      banyak++;
      // Alamat emailnya baru diisi rakit.sh, jadi diperiksa di hasil rakitannya, di bawah.
      if (tulis.startsWith('mailto:')) continue;
      const u = new URL(penuh);
      assert.equal(u.origin + '/', situs.alamat, `${n}: ${tulis}`);
      const nama = u.pathname.slice(1);
      const isi = await readFile(new URL(`../keluar/${nama}.html`, import.meta.url), 'utf8');
      // Halaman hapus akun ditulis oleh hapus.js, dan memilih bahasanya dari # yang sama.
      if (u.hash) assert.ok(nama === 'delete-account' ? /^#(id|en)$/.test(u.hash) : isi.includes(`id="${u.hash.slice(1)}"`), `${n}: ${tulis}`);
    }
    await h.close();
  }
  await konteks.close();
  for (const n of ['privacy', 'terms', 'delete-account']) {
    const surat = [...(await readFile(new URL(`../keluar/${n}.html`, import.meta.url), 'utf8')).matchAll(/mailto:([^"]*)/g)].map(m => m[1]);
    assert.ok(surat.length > 0 && surat.every(x => /^[^@\s]+@[^@\s]+\.[a-z]+$/.test(x)), n);
  }
  assert.ok(banyak >= 18, String(banyak));
});

test('kebijakan privasi hanya terbit dengan nama pengembang dan kontak', async () => {
  const rakit = async isi => {
    await writeFile('potret/identitas', isi);
    execFileSync('sh', ['../rakit.sh'], { env: { ...process.env, KLOPLY_SERVER_KUNCI: 'sb_publishable_uji', IDENTITAS: 'uji/potret/identitas' } });
    return readdir(new URL('../keluar/', import.meta.url));
  };
  await mkdir('potret', { recursive: true });
  const naskah = ['privacy.html', 'terms.html', 'delete-account.html'];
  const baca = n => readFile(new URL('../keluar/' + n, import.meta.url), 'utf8');
  const kosong = await rakit('pengembang=\nkontak=a@b.c\nberlaku=\n');
  for (const n of [...naskah, 'hapus.js', 'bahasa.js']) assert.ok(!kosong.includes(n), n);
  const lengkap = await rakit('pengembang=Uji & <b>Coba</b> | \\1\r\nbadan=PT Uji Coba\r\nkontak=uji@contoh.com\r\nberlaku=1 Januari 2027\r\n');
  for (const n of ['hapus.js', 'bahasa.js']) assert.ok(lengkap.includes(n), n);
  for (const n of naskah) {
    assert.ok(lengkap.includes(n), n);
    const isi = await baca(n);
    assert.ok(!isi.includes('__'), n);
    assert.ok(isi.includes('uji@contoh.com') && isi.includes('Kloply'), n);
    assert.ok(isi.includes('Uji &amp; &lt;b>Coba&lt;/b> | \\1'), n);
    if (n !== 'delete-account.html') assert.ok(isi.includes('PT Uji Coba') && isi.includes('sejak 1 Januari 2027<') && isi.includes('since 1 January 2027<'), n);
  }
  // Pengembang perorangan tidak punya nama badan.
  await rakit('pengembang=Budi\nkontak=uji@contoh.com\nberlaku=1 April 2027\n');
  assert.ok((await baca('privacy.html')).includes('dikelola oleh Budi, dengan nama pengembang Budi'));
});

/** Server akun palsu: yang dicatat hanya jalur dan isinya. */
async function halamanHapus(jawab, locale = 'id-ID') {
  const konteks = await browser.newContext({ locale, viewport: { width: 360, height: 740 }, hasTouch: true, isMobile: true });
  const kiriman = [];
  await konteks.route(server.alamat + '/**', r => {
    const jalur = r.request().url().slice(server.alamat.length);
    kiriman.push({ jalur, isi: r.request().postDataJSON(), masuk: r.request().headers().authorization ?? null });
    const [status, isi] = jawab(jalur) ?? [200, {}];
    return r.fulfill({ status, headers: { 'Access-Control-Allow-Origin': '*' }, contentType: 'application/json', body: isi === null ? '' : JSON.stringify(isi) });
  });
  const h = await buka(situs.alamat + 'delete-account', konteks);
  return { h, kiriman };
}

test('hapus akun lewat halaman web, tanpa aplikasi', async () => {
  const { h, kiriman } = await halamanHapus(j => j.endsWith('/verify') ? [200, { access_token: 'tanda' }] : j.endsWith('akun_hapus') ? [204, null] : null);
  await h.judul('Hapus akun Kloply');
  await h.screenshot({ path: 'potret/hapus-akun.png', fullPage: true });
  await h.getByLabel('Email akunmu').fill('salah');
  await h.tekan('Kirim kode');
  await h.getByText('Tulis email lengkapnya').waitFor();
  assert.equal(kiriman.length, 0);
  await h.getByLabel('Email akunmu').fill('uji@contoh.com');
  await h.tekan('Kirim kode');
  await h.judul('Tulis kodenya');
  await h.getByLabel('Kode').fill('123 456');
  await h.tekan('Lanjut');
  await h.judul('Hapus akun uji@contoh.com?');
  // Sampai di sini belum ada yang dihapus.
  assert.ok(!kiriman.some(k => k.jalur.includes('akun_hapus')));
  await h.screenshot({ path: 'potret/hapus-akun-pasti.png', fullPage: true });
  await h.tekan('Hapus akun');
  await h.judul('Akunmu sudah dihapus');
  assert.deepEqual(kiriman, [
    { jalur: '/auth/v1/otp', isi: { email: 'uji@contoh.com', create_user: false }, masuk: null },
    { jalur: '/auth/v1/verify', isi: { type: 'email', email: 'uji@contoh.com', token: '123456' }, masuk: null },
    { jalur: '/rpc/akun_hapus', isi: {}, masuk: 'Bearer tanda' },
  ]);
  assert.deepEqual(h.galat, []);
});

test('hapus akun dalam bahasa Inggris, dan bahasanya bisa diganti di tengah jalan', async () => {
  const { h, kiriman } = await halamanHapus(j => j.endsWith('/verify') ? [200, { access_token: 'tanda' }] : j.endsWith('akun_hapus') ? [204, null] : null, 'en-US');
  await h.judul('Delete your Kloply account');
  await h.screenshot({ path: 'potret/hapus-akun-en.png', fullPage: true });
  await h.getByLabel('Your account email').fill('uji@contoh.com');
  await h.getByRole('link', { name: 'Baca dalam bahasa Indonesia' }).click();
  await h.judul('Hapus akun Kloply');
  assert.equal(await h.getByLabel('Email akunmu').inputValue(), 'uji@contoh.com');
  assert.equal(await h.title(), 'Hapus akun · Kloply');
  await h.getByRole('link', { name: 'Read in English' }).click();
  await h.tekan('Send code');
  await h.judul('Enter the code');
  await h.getByLabel('Code').fill('123456');
  await h.tekan('Continue');
  await h.judul('Delete the account uji@contoh.com?');
  await h.getByRole('link', { name: 'Baca dalam bahasa Indonesia' }).click();
  await h.judul('Hapus akun uji@contoh.com?');
  assert.ok(!kiriman.some(k => k.jalur.includes('akun_hapus')));
  await h.tekan('Hapus akun');
  await h.judul('Akunmu sudah dihapus');
  assert.equal(kiriman.filter(k => k.jalur.includes('akun_hapus')).length, 1);
  assert.deepEqual(h.galat, []);
});

test('hapus akun: batal, email tidak dikenal, kode salah, dan tanpa sinyal', async () => {
  let galat = [422, { error_code: 'otp_disabled' }];
  const { h, kiriman } = await halamanHapus(j => j.endsWith('/logout?scope=local') ? [204, null] : galat ?? (j.endsWith('/verify') ? [200, { access_token: 'tanda' }] : null));
  await h.getByLabel('Email akunmu').fill('uji@contoh.com');
  await h.tekan('Kirim kode');
  await h.getByText('Tidak ada akun Kloply dengan email ini.').waitFor();
  galat = [429, {}];
  await h.tekan('Kirim kode');
  await h.getByText('Terlalu sering mencoba.').waitFor();
  galat = null;
  await h.context().setOffline(true);
  await h.unrouteAll();
  await h.context().unrouteAll();
  await h.tekan('Kirim kode');
  await h.getByText('Belum tersambung.').waitFor();
  assert.ok(!kiriman.some(k => k.jalur.includes('akun_hapus')));
  await h.context().close();

  const b = await halamanHapus(j => j.endsWith('/verify') ? (galat ?? [200, { access_token: 'tanda' }]) : null);
  await b.h.getByLabel('Email akunmu').fill('uji@contoh.com');
  await b.h.tekan('Kirim kode');
  await b.h.judul('Tulis kodenya');
  galat = [403, { error_code: 'otp_expired' }];
  await b.h.getByLabel('Kode').fill('000000');
  await b.h.tekan('Lanjut');
  await b.h.getByText('Kodenya salah atau sudah tidak berlaku.').waitFor();
  galat = null;
  await b.h.tekan('Lanjut');
  await b.h.judul('Hapus akun uji@contoh.com?');
  await b.h.tekan('Batal');
  await b.h.judul('Tidak jadi dihapus');
  assert.ok(!b.kiriman.some(k => k.jalur.includes('akun_hapus')));
});

test('kebijakan privasi dan syarat terbaca di layar kecil, dalam bahasa browsernya', async () => {
  const JUDUL = { privacy: { id: 'Kebijakan privasi Kloply', en: 'Kloply privacy policy' }, terms: { id: 'Syarat pemakaian Kloply', en: 'Kloply terms of use' } };
  for (const [locale, bahasa, lain, pindah] of [['id-ID', 'id', 'en', 'Read in English'], ['fr-FR', 'en', 'id', 'Baca dalam bahasa Indonesia']]) {
    const konteks = await browser.newContext({ viewport: { width: 320, height: 640 }, hasTouch: true, isMobile: true, locale });
    for (const [n, judul] of Object.entries(JUDUL)) {
      const h = await buka(situs.alamat + n, konteks);
      await h.judul(judul[bahasa]);
      assert.equal(await h.getByRole('heading', { level: 1 }).count(), 1, 'hanya satu bahasa yang tampil');
      assert.ok(await h.evaluate(() => document.documentElement.scrollWidth <= innerWidth), n + ' melebar ke samping');
      await h.screenshot({ path: `potret/${n}-${bahasa}.png`, fullPage: true });
      await h.getByRole('link', { name: pindah }).click();
      await h.judul(judul[lain]);
      assert.equal(await h.getByRole('heading', { level: 1 }).count(), 1);
      assert.equal(await h.evaluate(() => `${document.documentElement.lang} ${scrollY}`), lain + ' 0');
      assert.ok((await h.title()).endsWith(' · Kloply'));
      assert.deepEqual(h.galat, []);
    }
    await konteks.close();
  }
  // Tanpa JavaScript, keduanya tetap terbaca.
  const polos = await browser.newContext({ javaScriptEnabled: false, locale: 'id-ID' });
  const h = await polos.newPage();
  await h.goto(situs.alamat + 'privacy');
  for (const j of Object.values(JUDUL.privacy)) assert.ok(await h.getByRole('heading', { level: 1, name: j }).isVisible(), j);
  await polos.close();
});

test('nol dan angka yang terlalu kecil ditanya lagi, tanpa menahan', async () => {
  const [susu, gula, es] = BAHAN;
  const l = await buatLink({ bahan: [{ ...susu, sedikit: 1.88 }, { ...gula, sedikit: 0 }, { ...es, sedikit: null }] });
  const h = await buka(l.alamat);
  await h.tekan('Mulai hitung');
  await h.tekan('Tambah satu');
  await h.getByText('Yakin 1 kotak? Cek lagi angkanya, ya.').waitFor();
  // Yang ketukannya sudah cukup tidak ditanya lagi.
  await h.tekan('Tambah satu');
  await h.waitForTimeout(900);
  assert.equal(await h.locator('.petunjuk.awas').count(), 0);
  await h.tekan('Stoknya habis');
  await h.getByText('Yakin habis? Kalau belum dihitung, hapus angkanya.').waitFor();
  await h.tekan('Lanjut');
  // Hitungan lalunya memang nol.
  await h.tekan('Stoknya habis');
  await h.waitForTimeout(900);
  assert.equal(await h.locator('.petunjuk.awas').count(), 0);
  await h.tekan('Lanjut');
  // Pertama kali dihitung.
  await h.tekan('Stoknya habis');
  await h.getByText('Yakin habis? Kalau belum dihitung, hapus angkanya.').waitFor();
  await h.tekan('Selesai');
  await h.judul('Hitungan siap dikirim');
  assert.deepEqual(await h.locator('.baris').evaluateAll(x => x.map(e => [e.querySelector('.isi-baris > span').firstChild.textContent, !!e.querySelector('.awas')])),
    [[susu.nama, true], [es.nama, true], [gula.nama, false]]);
  await h.tekan('Kirim hitungan');
  await h.getByText('Terkirim, terima kasih').waitFor();
  assert.deepEqual(h.galat, []);
  await h.context().close();
});

test('menghitung tanpa sinyal, halamannya dimuat ulang, lalu terkirim sendiri', async () => {
  const l = await buatLink();
  // Lewat alamat kartu kedua, yang tidak disimpan terpisah di HP.
  const h = await buka(l.alamat.replace('/#', '/2#'));
  await h.judul('Yuk, hitung 3 bahan');
  await h.evaluate(() => navigator.serviceWorker.ready);
  await h.getByLabel('Nama panggilanmu').fill('Dimas');
  await h.context().setOffline(true);
  await h.tekan('Mulai hitung');
  await h.tekan('Tambah satu');
  await h.tekan('Tambah satu');
  await h.tekan('Tambah seperempat');
  await h.reload();
  await h.judul('1 dari 3 bahan sudah diisi');
  await h.tekan('Lanjutkan hitungan');
  await h.judul('Gula <b>aren</b> cair');
  await h.getByLabel('Jumlah Gula').fill('90');
  await h.getByText('Yakin 90').waitFor();
  assert.ok(!(await h.locator('main').innerText()).includes('21'), 'angka hitungan lalu tidak terlihat');
  await h.getByLabel('Jumlah Gula').fill('9');
  await h.getByLabel('Jumlah Gula').press('Enter');
  await h.judul('Es krim vanila');
  await h.tekan('Selesai');
  await h.getByText('2 dari 3 bahan sudah dihitung').waitFor();
  await h.tekan('Kirim hitungan');
  await h.judul('Tersimpan di HP ini');
  assert.deepEqual(await l.ambil(), []);
  await h.context().setOffline(false);
  await h.judul('Terkirim, terima kasih');
  const [hasil] = await l.ambil();
  assert.equal(hasil.nama, 'Dimas');
  assert.deepEqual(hasil.jumlah, [2.25, 9, null]);
  assert.ok(hasil.jeda >= 0 && hasil.jeda < 60_000);
  assert.deepEqual(h.galat, []);
});

test('perbaikan menimpa kiriman sendiri, orang lain tidak tertimpa, dan berhenti setelah disetujui', async () => {
  const l = await buatLink();
  const h = await buka(l.alamat);
  await h.tekan('Mulai hitung');
  await h.tekan('Tambah satu');
  const utama = nama => h.getByRole('button', { name: nama, exact: true }).evaluate(t => t.classList.contains('utama'));
  assert.equal(await utama('Lanjut'), true);
  await h.tekan('Lanjut');
  assert.equal(await utama('Lewati dulu'), false);
  await h.tekan('Lewati dulu');
  assert.equal(await utama('Selesai'), true);
  await h.tekan('Selesai');
  await h.tekan('Kirim hitungan');
  await h.judul('Terkirim, terima kasih');
  await h.tekan('Ada yang salah? Betulkan');
  await h.getByRole('button', { name: /Susu UHT/ }).click();
  await h.tekan('Tambah satu');
  await h.tekan('Simpan');
  await h.tekan('Kirim hitungan');
  await h.judul('Terkirim, terima kasih');
  assert.deepEqual((await l.ambil()).map(x => x.jumlah), [[2, null, null]]);
  await h.goBack();
  await h.judul(/Terkirim|Sudah terkirim/);

  const lain = await buka(l.alamat);
  await lain.tekan('Mulai hitung');
  await lain.tekan('Stoknya habis');
  await lain.tekan('Lanjut');
  await lain.tekan('Lewati dulu');
  await lain.tekan('Selesai');
  await lain.tekan('Kirim hitungan');
  await lain.judul('Terkirim, terima kasih');
  assert.deepEqual((await l.ambil()).map(x => x.jumlah), [[2, null, null], [0, null, null]]);

  await minta('relay_hapus', { token_pemilik: l.pemilik });
  await lain.tekan('Ada yang salah? Betulkan');
  await lain.tekan('Kirim hitungan');
  await lain.judul('Perbaikannya tidak terkirim');
  const baru = await buka(l.alamat);
  await baru.judul('Link ini sudah tidak berlaku');
  assert.deepEqual([...h.galat, ...lain.galat, ...baru.galat], []);
});

test('link terpotong dan kunci yang salah dijelaskan', async () => {
  const l = await buatLink();
  await (await buka(l.alamat.slice(0, -3))).judul('Link ini tidak lengkap');
  await (await buka(l.alamat.slice(0, -32) + acak())).judul('Link ini tidak lengkap');
});

test('belum pernah dibuka dan tidak ada sinyal: coba lagi sendiri', async () => {
  const l = await buatLink();
  const konteks = await browser.newContext({ locale: 'id-ID' });
  await konteks.route(server.alamat + '/**', r => r.abort());
  const h = await buka(l.alamat, konteks);
  await h.judul('Belum tersambung');
  await konteks.unroute(server.alamat + '/**');
  await h.tekan('Coba lagi');
  await h.judul('Yuk, hitung 3 bahan');
});

test('tidak ada yang keluar layar di 320 dan 800 piksel, juga dengan huruf 200%', async () => {
  const l = await buatLink();
  for (const [nama, width, huruf] of [["320", 320, 100], ["800", 800, 100], ["320-huruf-200", 320, 200]]) {
    const h = await buka(l.alamat, await browser.newContext({ viewport: { width, height: 640 } }));
    await h.evaluate(p => { document.documentElement.style.fontSize = p; }, `${huruf}%`);
    const muat = async layar => assert.deepEqual(await h.evaluate(() => [...document.querySelectorAll("body, main *:not(input):not(.tampil):not(.tampil *)")]
      .filter(e => e.scrollWidth > e.clientWidth + 1 && getComputedStyle(e).display !== "inline").map(e => e.className || e.tagName)), [], `${layar} di ${nama}`);
    await h.judul('Yuk, hitung 3 bahan');
    await muat('mulai');
    await h.screenshot({ path: `potret/mulai-${nama}.png` });
    await h.tekan('Mulai hitung');
    await h.getByLabel('Jumlah Susu').fill('1.234.567,25');
    await muat('isi');
    await h.screenshot({ path: `potret/isi-${nama}.png` });
    await h.tekan('Lanjut');
    await h.tekan('Lewati dulu');
    await h.tekan('Selesai');
    await muat('kirim');
    await h.screenshot({ path: `potret/kirim-${nama}.png` });
  }
});

/** Isiannya benar-benar terlihat di atas [batas], tidak di belakang tombol atau pudarannya. */
async function terlihat(h, isian, batas, apa) {
  const k = await isian.evaluate(e => {
    const r = (e.closest('.jumlah') ?? e).getBoundingClientRect(), x = r.left + r.width / 2;
    const kena = y => { const p = document.elementFromPoint(x, y); return p === e || e.closest('.jumlah')?.contains(p) || !!p?.closest('dialog')?.contains(e); };
    return { atas: r.top, bawah: r.bottom, kena: kena(r.top + 4) && kena(r.bottom - 4) };
  });
  assert.ok(k.atas >= 0 && k.bawah <= batas + 1 && k.kena, `${apa}: ${JSON.stringify(k)}, batas ${batas}`);
}
const bawahnya = (h, nama) => h.getByRole('button', { name: nama, exact: true }).evaluate(e => e.getBoundingClientRect().bottom);

test('papan ketik Android: isian dan tombolnya tetap terlihat', async () => {
  const l = await buatLink();
  for (const [lebar, penuh, sisa] of [[360, 740, 440], [360, 640, 350], [320, 568, 300], [740, 360, 160]]) {
    const h = await buka(l.alamat), apa = `${lebar}x${sisa}`;
    await h.setViewportSize({ width: lebar, height: penuh });
    await h.judul('Yuk, hitung 3 bahan');
    const nama = h.getByLabel('Nama panggilanmu');
    await nama.tap();
    await h.setViewportSize({ width: lebar, height: sisa });
    await h.waitForTimeout(900);
    await terlihat(h, nama, sisa, `nama di ${apa}`);
    if (sisa >= 300) assert.ok(await bawahnya(h, 'Mulai hitung') <= sisa, `tombol di ${apa}`);
    if (lebar === 360) await h.screenshot({ path: `potret/papan-nama-${apa}.png` });
    await h.setViewportSize({ width: lebar, height: penuh });
    await h.tekan('Mulai hitung');
    const jumlah = h.getByLabel('Jumlah Susu');
    await h.locator('.jumlah').tap();
    await h.setViewportSize({ width: lebar, height: sisa });
    await h.waitForTimeout(900);
    await terlihat(h, jumlah, sisa, `jumlah di ${apa}`);
    if (lebar === 360) await h.screenshot({ path: `potret/papan-jumlah-${apa}.png` });
    await jumlah.press('Enter');
    await h.judul('Gula <b>aren</b> cair');
    await terlihat(h, h.getByLabel('Jumlah Gula'), sisa, `bahan berikutnya di ${apa}`);
    assert.deepEqual(h.galat, []);
    await h.context().close();
  }
});

test('papan ketik iPhone: hanya bidang pandangnya yang mengecil', async () => {
  const l = await buatLink();
  const konteks = await browser.newContext({ viewport: { width: 390, height: 664 }, hasTouch: true, isMobile: true });
  await konteks.addInitScript(() => {
    const v = Object.assign(new EventTarget(), { height: 664, width: 390, offsetTop: 0, offsetLeft: 0, scale: 1 });
    Object.defineProperty(window, 'visualViewport', { value: v });
    window.papanUji = tinggi => { v.height = tinggi; v.dispatchEvent(new Event('resize')); };
  });
  const h = await buka(l.alamat, konteks);
  await h.judul('Yuk, hitung 3 bahan');
  const nama = h.getByLabel('Nama panggilanmu');
  await nama.tap();
  await h.evaluate(() => papanUji(330));
  await terlihat(h, nama, 330, 'nama');
  assert.ok(await bawahnya(h, 'Mulai hitung') <= 330, 'tombolnya ikut naik');
  await h.screenshot({ path: 'potret/papan-iphone.png' });
  await h.evaluate(() => papanUji(664));
  assert.ok(await bawahnya(h, 'Mulai hitung') > 600, 'tombolnya turun lagi setelah papan ketik ditutup');
  await h.tekan('Mulai hitung');
  await h.tekan('Di tempat lain');
  const banyak = h.getByLabel('Jumlah di sana');
  await banyak.tap();
  await h.evaluate(() => papanUji(330));
  await terlihat(h, banyak, 330, 'isian di lembar');
  assert.deepEqual(h.galat, []);
});

test('papan ketik yang tidak memberi tahu: isiannya naik ke paruh atas', async () => {
  const l = await buatLink();
  const h = await buka(l.alamat, await browser.newContext({ viewport: { width: 360, height: 560 }, hasTouch: true, isMobile: true }));
  await h.judul('Yuk, hitung 3 bahan');
  const nama = h.getByLabel('Nama panggilanmu');
  await nama.tap();
  await h.waitForTimeout(900);
  await terlihat(h, nama, 560 * .5, 'nama');
  await h.tekan('Mulai hitung');
  await h.waitForTimeout(400);
  assert.equal(await h.evaluate(() => document.documentElement.style.getPropertyValue('--papan')), '0px');
  assert.deepEqual(h.galat, []);
});

/** Chrome di HP berbahasa [locale]; ukurannya HP kecil. */
const hp = (locale, width = 360) => browser.newContext({ viewport: { width, height: width === 360 ? 740 : 568 }, hasTouch: true, isMobile: true, locale, timezoneId: 'Asia/Jakarta' });
const INDONESIA = /\b(dari|bahan|hitung|kotak|botol|tersimpan|kirim|yang|sampai|tanpa|dalam|belum|satu|angka|pemilik)\b/i;

test('link dari aplikasi berbahasa Inggris: seluruh halamannya Inggris, apa pun bahasa HP karyawannya', async () => {
  const bahan = [
    { nama: 'Full cream milk', kemasan: 'kotak', isi: '1 L', tempat: 'Bar fridge', wajar: 22.5 },
    { nama: 'Palm sugar syrup', kemasan: 'botol', isi: '1 L', tempat: null, wajar: 21 },
    { nama: 'Vanilla ice cream', kemasan: 'bak', isi: '5 L', tempat: 'Freezer', wajar: null },
  ];
  const l = await buatLink({ bahasa: 'en', usaha: 'Shade Coffee', bahan });
  for (const [width, huruf] of [[360, 100], [320, 100], [320, 200]]) {
    const h = await buka(l.alamat, await hp('id-ID', width)), nama = `${width}${huruf === 200 ? '-huruf-200' : ''}`;
    await h.evaluate(p => { document.documentElement.style.fontSize = p; }, `${huruf}%`);
    const cek = async layar => {
      const [teks, lebar] = await h.evaluate(() => [
        document.title + ' ' + document.body.innerText + ' ' + [...document.querySelectorAll('[aria-label],[placeholder]')].map(e => `${e.ariaLabel} ${e.placeholder}`).join(' '),
        [...document.querySelectorAll('body, main *:not(input):not(.tampil):not(.tampil *)')].filter(e => e.scrollWidth > e.clientWidth + 1 && getComputedStyle(e).display !== 'inline').map(e => e.className || e.tagName),
      ]);
      assert.equal(INDONESIA.exec(teks)?.[0], undefined, `${layar} di ${nama}`);
      assert.deepEqual(lebar, [], `${layar} di ${nama}`);
      await h.screenshot({ path: `potret/en-${layar}-${nama}.png` });
    };
    await h.judul("Let's count 3 ingredients");
    assert.equal(await h.evaluate(() => document.documentElement.lang), 'en');
    await cek('mulai');
    await h.tekan('Start counting');
    const jumlah = h.getByLabel('Amount of Full cream milk in cartons');
    await jumlah.fill('1,234.5');
    await h.getByText('Is 1,234.5\u00A0cartons right?').waitFor();
    await cek('isi-janggal');
    await jumlah.fill('1.5');
    await h.getByText('= 1.5\u00A0cartons').waitFor();
    await h.tekan('In another spot');
    await h.getByLabel('Where').fill('storeroom');
    await h.getByLabel('Amount there').fill('2');
    await cek('lembar');
    await h.tekan('Add');
    await h.getByText('1.5 here + 2 in storeroom = 3.5\u00A0cartons').waitFor();
    await cek('isi');
    await h.tekan('Next');
    await h.tekan('Add one');
    await h.tekan('Next');
    await h.tekan('Done');
    await h.judul('Ready to send');
    await h.getByText('2 of 3 ingredients counted').waitFor();
    await h.getByText('1 ingredient not counted yet.').waitFor();
    await cek('kirim');
    await h.tekan('Send count');
    await h.judul('Sent, thank you');
    await cek('selesai');
    await h.reload();
    await h.judul(/^Sent at \d+:\d\d\s[AP]M\sWIB$/);
    assert.deepEqual(h.galat, []);
    await h.context().close();
  }
  assert.deepEqual((await l.ambil()).map(x => x.jumlah), Array(3).fill([3.5, 1, null]));
});

test('link dari aplikasi lama tetap berbahasa Indonesia di HP berbahasa Inggris', async () => {
  const h = await buka((await buatLink()).alamat, await hp('en-US'));
  await h.judul('Yuk, hitung 3 bahan');
  assert.equal(await h.evaluate(() => document.documentElement.lang), 'id');
  await h.tekan('Mulai hitung');
  await h.getByLabel('Jumlah Susu').fill('1.500');
  await h.getByText('Yakin 1.500').waitFor();
  assert.deepEqual(h.galat, []);
});

test('sebelum isi linknya terbaca, halamannya mengikuti bahasa HP', async () => {
  const l = await buatLink({ bahasa: 'en' });
  const terpotong = l.alamat.slice(0, -3);
  const en = await buka(terpotong, await hp('de-DE', 320));
  await en.judul('This link is incomplete');
  assert.match(decodeURIComponent(await en.getByRole('link', { name: 'Ask for a new link on WhatsApp' }).getAttribute('href')), /Could you send a new one\?$/);
  await en.screenshot({ path: 'potret/en-terpotong-320.png' });
  await (await buka(terpotong, await hp('id-ID'))).judul('Link ini tidak lengkap');
});

const ANDROID = 'Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/140.0.0.0 Mobile Safari/537.36';
const KODE = 'a'.repeat(8) + '0123456789abcdef'.repeat(2).slice(8);

/** Papan klipnya ditiru, karena tidak semua mesin memberi izin membacanya. */
async function halamanUndangan({ hash = '#' + KODE, locale = 'id-ID', userAgent = ANDROID, viewport = { width: 360, height: 740 }, huruf } = {}) {
  const konteks = await browser.newContext({ viewport, hasTouch: true, isMobile: true, locale, userAgent });
  await konteks.addInitScript(() => Object.defineProperty(navigator, 'clipboard', { value: { writeText: async x => { if (window.tolakSalin) throw Error(); window.tersalin = x; } } }));
  const minta = [];
  konteks.on('request', r => minta.push(r.url()));
  const h = await buka(situs.alamat + 'join' + hash, konteks);
  if (huruf) await h.evaluate(x => { document.documentElement.style.fontSize = x; }, huruf);
  return { h, minta };
}

test('undangan cabang: kodenya sampai ke aplikasi, tidak ke server mana pun', async () => {
  const { h, minta } = await halamanUndangan();
  await h.judul('Kamu diajak jadi kepala cabang');
  assert.equal(await h.getByRole('link', { name: 'Buka di Kloply' }).getAttribute('href'), `kloply://join/${KODE}`);
  await h.tekan('Salin kode');
  await h.getByText('Kode disalin').waitFor();
  assert.equal(await h.evaluate(() => window.tersalin), KODE);
  await h.evaluate(() => { window.tolakSalin = true; });
  await h.tekan('Salin kode');
  await h.getByText('Belum tersalin').waitFor();
  assert.equal(await h.evaluate(() => String(getSelection()).trim()), KODE);
  assert.ok(minta.length > 0);
  // Browser tidak pernah mengirim bagian setelah #; yang dicek adalah kode halamannya sendiri.
  for (const x of minta) assert.ok(new URL(x).origin === new URL(situs.alamat).origin && !new URL(x).pathname.includes(KODE), x);
  assert.equal(await h.evaluate(() => localStorage.length), 0);
  // Link kedua di halaman yang sama.
  await h.evaluate(() => { location.hash = 'b'.repeat(32); });
  await h.getByText('b'.repeat(32)).waitFor();
  assert.deepEqual(h.galat, []);
});

test('undangan cabang: bahasa HP, link terpotong, dan HP yang bukan Android', async () => {
  const inggris = await halamanUndangan({ locale: 'en-US' });
  await inggris.h.judul('You’re invited to run a branch');
  assert.equal(await inggris.h.evaluate(() => document.documentElement.lang), 'en');
  const rusak = await halamanUndangan({ hash: '#' + KODE.slice(0, 20) });
  await rusak.h.judul('Link undangannya terpotong');
  assert.equal(await rusak.h.getByRole('link').count(), 0);
  const iphone = await halamanUndangan({ userAgent: 'Mozilla/5.0 (iPhone; CPU iPhone OS 18_0 like Mac OS X) AppleWebKit/605.1.15 Version/18.0 Mobile/15E148 Safari/604.1' });
  await iphone.h.getByText('Kloply baru ada untuk HP Android').waitFor();
  assert.equal(await iphone.h.getByRole('link').count(), 0);
});

test('undangan cabang: rapi di 320 dan 800 piksel, juga dengan huruf 200%', async () => {
  await mkdir('potret', { recursive: true });
  for (const [nama, viewport, huruf, locale] of [
    ['360', { width: 360, height: 740 }, null, 'id-ID'], ['320', { width: 320, height: 568 }, null, 'en-US'],
    ['320-huruf-200', { width: 320, height: 640 }, '200%', 'id-ID'], ['800', { width: 800, height: 1000 }, null, 'id-ID'],
  ]) {
    const { h } = await halamanUndangan({ viewport, huruf, locale });
    await h.locator('.kaki .utama').waitFor();
    assert.ok(await h.evaluate(() => document.documentElement.scrollWidth <= innerWidth), `meluber di ${nama}`);
    await h.screenshot({ path: `potret/undangan-${nama}.png`, fullPage: true });
    assert.deepEqual(h.galat, []);
    await h.context().close();
  }
});

const KATA_LAIN = { es: ['Vamos a contar 3 insumos', 'Empezar a contar'], ar: ['لنجرد', 'ابدأ الجرد'] };
test('tujuh bahasa lain: isinya lengkap, dan tidak ada kunci yang tertinggal', async () => {
  const halaman = await readFile(new URL('../hitung/hitung.js', import.meta.url), 'utf8');
  const kunci = new Set([...halaman.matchAll(/kata\((?:`(?:\$\{[^}]*\}|[^`])*`|'[^']*'),\s*('[^']*'|"[^"]*")/g)].map(m => m[1].slice(1, -1)));
  assert.ok(kunci.size > 70, String(kunci.size));
  const isian = s => (s.match(/\{\w+\}/g) ?? []).sort().join();
  const satuanId = Object.keys((await import('../hitung/teks-es.js')).default.satuan).sort();
  const t = new Date(2026, 11, 18, 21, 5).getTime();
  try {
    for (const b of LAIN) {
      const { teks, satuan: daftar, hari, bulan } = (await import(`../hitung/teks-${b}.js`)).default;
      assert.deepEqual(Object.keys(teks).sort(), [...kunci].sort(), b);
      for (const [k, v] of Object.entries(teks)) assert.equal(isian(v), isian(k), `${b}: ${k}`);
      assert.deepEqual([Object.keys(daftar).sort(), hari.length, bulan.length], [satuanId, 7, 12], b);
      await pakaiBahasa(b);
      assert.doesNotMatch(waktu(t), /[{}]|undefined/, b);
      for (const x of [0, .5, 1, 2, 5, 11, 1234.5]) assert.equal(bacaAngka(angka(x)), x, `${b} ${x}`);
      assert.equal(bacaAngka('١٢'), 12);
    }
    await pakaiBahasa('tr');
    assert.match(waktu(t), /^18\u00A0Ara Cum 21:05\u00A0/);
    await pakaiBahasa('es', ',');
    assert.equal(angka(1500.5), '1.500,5');
  } finally {
    await pakaiBahasa('id');
  }
  assert.deepEqual([['in-ID'], ['jv-ID', 'en-US'], ['pt-PT'], ['zh-CN', 'vi-VN'], ['ja-JP'], [], ['ban-ID'], ['fr-MA'], ['zh-Hans-MY'], ['fr-FR', 'en-GB']].map(bahasaDari), ['id', 'id', 'pt', 'vi', 'en', 'en', 'id', 'ar', 'ms', 'en']);
});

test('tujuh bahasa lain di layar 320: tidak ada yang keluar layar, dan Arab dari kanan', async () => {
  for (const b of LAIN) {
    const h = await buka((await buatLink({ bahasa: b, usaha: 'Shade Coffee' })).alamat, await hp('ja-JP', 320));
    const cek = async layar => {
      await h.screenshot({ path: `potret/${b}-${layar}-320.png` });
      const lebar = await h.evaluate(() => [...document.querySelectorAll('body, main *:not(input):not(.tampil):not(.tampil *)')].filter(e => e.scrollWidth > e.clientWidth + 1 && getComputedStyle(e).display !== 'inline').map(e => e.className || e.tagName));
      assert.deepEqual(lebar, [], `${layar} ${b}`);
    };
    await h.locator(`html[lang=${b}] .kaki button`).waitFor();
    assert.equal(await h.evaluate(() => document.documentElement.dir), b === 'ar' ? 'rtl' : 'ltr');
    for (const x of KATA_LAIN[b] ?? []) await h.getByText(x).first().waitFor();
    await cek('mulai');
    await h.locator('.kaki button').click();
    await h.locator('.jumlah input').fill('2');
    await cek('isi');
    assert.deepEqual(h.galat, [], b);
    await h.context().close();
  }
});

test('undangan cabang dalam tujuh bahasa lain', async () => {
  for (const [locale, b] of [['es-MX', 'es'], ['pt-PT', 'pt'], ['ms-MY', 'ms'], ['vi-VN', 'vi'], ['th-TH', 'th'], ['tr-TR', 'tr'], ['ar-SA', 'ar'], ['ja-JP', 'en']]) {
    const { h } = await halamanUndangan({ locale, viewport: { width: 320, height: 568 } });
    await h.locator(`html[lang=${b}] h1`).waitFor();
    assert.equal(await h.evaluate(() => document.documentElement.scrollWidth <= innerWidth), true, b);
    await h.screenshot({ path: `potret/undangan-${b}-320.png` });
    await h.context().close();
  }
});
