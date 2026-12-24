// Halaman karyawan di Chrome sungguhan, dengan SQL relay sungguhan di belakang PostgREST.
// playwright-core (Apache-2.0) hanya dipakai di sini, untuk menjalankan Chrome yang sudah ada di GitHub Actions; tidak ikut ke halaman.
import assert from 'node:assert/strict';
import { after, before, test } from 'node:test';
import { chromium } from 'playwright-core';
import { acak, bukaRapat, kunciRapat } from '../hitung/relay.js';
import { angka, bacaAngka, pecahan } from '../hitung/angka.js';
import { sajikan } from './sajian.mjs';

const server = { alamat: process.env.KLOPLY_UJI_SERVER, jalur: '/rpc/', kunci: 'uji' };
const BAHAN = [
  { nama: 'Susu UHT full cream', kemasan: 'kotak', isi: '1 liter', tempat: 'Kulkas bar', wajar: 22.5 },
  { nama: 'Gula <b>aren</b> cair', kemasan: 'botol', isi: '1 liter', tempat: null, wajar: 21 },
  { nama: 'Es krim vanila', kemasan: 'bak', isi: '5 liter', tempat: 'Freezer', wajar: null },
];
let browser, situs;

const minta = async (nama, isi) => (await fetch(server.alamat + '/rpc/' + nama, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(isi) })).json();

async function buatLink() {
  const l = { token: acak(), pemilik: acak(), kunci: acak() };
  await minta('relay_buat', { token: l.token, token_pemilik: l.pemilik, tugas: await kunciRapat(l.kunci, 'tugas', { versi: 1, usaha: 'Kedai Teduh', bahan: BAHAN }) });
  l.alamat = `${situs.alamat}#${l.token}${l.kunci}`;
  l.ambil = async () => Promise.all((await minta('relay_ambil', { token_pemilik: l.pemilik })).map(x => bukaRapat(l.kunci, 'hasil', x.hasil)));
  return l;
}

async function buka(link, orang) {
  const konteks = orang ?? await browser.newContext({ viewport: { width: 360, height: 740 }, hasTouch: true, isMobile: true, locale: 'id-ID', timezoneId: 'Asia/Jakarta' });
  const h = await konteks.newPage();
  h.galat = [];
  h.on('pageerror', e => h.galat.push(String(e)));
  h.on('console', m => { if (m.type() === 'error' && !/Failed to load resource/.test(m.text())) h.galat.push(m.text()); });
  await h.goto(link);
  h.tekan = nama => h.getByRole('button', { name: nama, exact: true }).click();
  h.judul = teks => h.getByRole('heading', { level: 1, name: teks }).waitFor({ timeout: 8000 });
  return h;
}

before(async () => {
  situs = await sajikan(server);
  browser = await chromium.launch({ channel: 'chrome' });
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

test('menghitung tanpa sinyal, halamannya dimuat ulang, lalu terkirim sendiri', async () => {
  const l = await buatLink();
  const h = await buka(l.alamat);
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
  await h.tekan('Lanjut');
  await h.tekan('Lewati dulu');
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
  const konteks = await browser.newContext();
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
