// Seluruh alur dengan Google tiruan. Bila KLOPLY_UJI_SERVER diisi (usaha.yml), database-nya PostgREST dan SQL sungguhan.
import assert from 'node:assert/strict';
import { kabar, lingkungan, periksa } from '../supabase/functions/_shared/alur.ts';
import type { Pembelian } from '../supabase/functions/_shared/peta.ts';
import { base64, dunia, kunciLain, SERVER, sesi, tandai, TUJUAN } from './dunia.ts';

const USAHA = 'b1000000-0000-0000-0000-000000000000', IBU = '40000000-0000-0000-0000-000000000000';
const SATU = { usaha: USAHA, purchaseToken: 'token-satu' };

const beli = (isi: Partial<Pembelian> = {}, hari = 30, produk = 'kloply_pro'): Pembelian => ({
  subscriptionState: 'SUBSCRIPTION_STATE_ACTIVE',
  acknowledgementState: 'ACKNOWLEDGEMENT_STATE_PENDING',
  lineItems: [{ productId: produk, expiryTime: new Date(Date.now() + hari * 864e5).toISOString(), offerDetails: { basePlanId: 'yearly' } }],
  ...isi,
});
const minta = (isi: unknown, masuk: string | null) =>
  new Request('https://contoh.test/periksa', { method: 'POST', body: JSON.stringify(isi), headers: masuk ? { Authorization: masuk } : {} });
const kiriman = (isi: unknown, masuk: string) => {
  const data = base64(new TextEncoder().encode(typeof isi === 'string' ? isi : JSON.stringify(isi)));
  return new Request(TUJUAN, { method: 'POST', headers: { Authorization: masuk }, body: JSON.stringify({ message: { data, messageId: '1' }, subscription: 'projects/x/subscriptions/y' }) });
};
const berita = (token: string, isi: object = { subscriptionNotification: { version: '1.0', notificationType: 4, purchaseToken: token } }) => ({
  version: '1.0', packageName: 'app.kloply', eventTimeMillis: '1', ...isi,
});
const db = (hasil = 'tersimpan') => (nama: string): [number, unknown] => nama === 'langganan_tulis' ? [200, hasil] : [200, [{ paket: 'pro' }]];
const galat = async (j: Response) => [j.status, (await j.json()).galat];
const mengakui = (jejak: string[]) => jejak.some((x) => x.startsWith('akui'));

Deno.test('periksa: diverifikasi, disimpan, lalu diakui', async () => {
  const d = dunia({ 'token-satu': beli({ externalAccountIdentifiers: { obfuscatedExternalAccountId: 'a', obfuscatedExternalProfileId: USAHA }, linkedPurchaseToken: 'token-lama' }) }, db());
  const j = await periksa(minta(SATU, await sesi(IBU)), d.l);
  assert.equal(j.status, 200);
  assert.deepEqual(await j.json(), { hasil: 'tersimpan', diakui: true, langganan: { paket: 'pro' } });
  assert.deepEqual(d.jejak, ['langganan_baca', 'izin', 'baca', 'langganan_tulis', 'akui kloply_pro token-satu', 'langganan_baca']);
  const [t] = d.tulisan;
  assert.deepEqual([t.usaha, t.orang, t.akun_play, t.usaha_play, t.paket, t.paket_dasar, t.keadaan, t.pindah], [USAHA, IBU, 'a', USAHA, 'pro', 'yearly', 'aktif', false]);
  assert.match(t.token_hash, /^[0-9a-f]{64}$/);
  assert.equal(t.token_lama.length, 1);
});

Deno.test('periksa: izin Google dipakai ulang, dan yang sudah diakui tidak diakui lagi', async () => {
  const d = dunia({ 'token-satu': beli({ acknowledgementState: 'ACKNOWLEDGEMENT_STATE_ACKNOWLEDGED' }) }, db());
  for (let i = 0; i < 2; i++) await (await periksa(minta(SATU, await sesi(IBU)), d.l)).body?.cancel();
  assert.equal(d.jejak.filter((x) => x === 'izin').length, 1);
  assert.ok(!mengakui(d.jejak));
});

Deno.test('periksa: gagal mengakui tetap membuka paket dan memberi tahu HP', async () => {
  const d = dunia({ 'token-satu': beli() }, db());
  d.atur.gagalAkui = true;
  const j = await periksa(minta(SATU, await sesi(IBU)), d.l);
  assert.deepEqual([j.status, (await j.json()).diakui], [200, false]);
});

Deno.test('periksa: yang tertunda atau ditolak tidak diakui', async () => {
  const kasus: [string, Pembelian, number][] = [
    ['tersimpan', beli({ subscriptionState: 'SUBSCRIPTION_STATE_PENDING' }), 200],
    ['diabaikan', beli(), 200],
    ['akun lain', beli(), 409],
    ['usaha lain', beli(), 409],
    ['bukan pemilik', beli(), 403],
  ];
  for (const [hasil, isi, kode] of kasus) {
    const d = dunia({ 'token-satu': isi }, db(hasil));
    const j = await periksa(minta(SATU, await sesi(IBU)), d.l);
    await j.body?.cancel();
    assert.equal(j.status, kode, hasil);
    assert.ok(!mengakui(d.jejak), hasil);
  }
});

Deno.test('periksa: ditolak sebelum menyentuh Google', async () => {
  const s = await sesi(IBU);
  const kasus: [unknown, string | null, (n: string) => [number, unknown], number, string][] = [
    [{ ...SATU, usaha: 'x' }, s, db(), 400, 'isian'],
    [{ usaha: USAHA }, s, db(), 400, 'isian'],
    [{ usaha: USAHA, purchaseToken: 'a/../b-panjang' }, s, db(), 400, 'isian'],
    [SATU, null, db(), 401, 'masuk'],
    [SATU, s, () => [401, { code: 'PGRST301' }], 401, 'masuk'],
    [SATU, s, () => [429, { code: 'PT429' }], 429, 'terlalu_sering'],
    [SATU, s, () => [400, { code: 'P0001', message: 'bukan pemilik' }], 403, 'bukan_pemilik'],
    [SATU, s, () => [500, {}], 502, 'server'],
  ];
  for (const [isi, masuk, server, kode, sebab] of kasus) {
    const d = dunia({ 'token-satu': beli() }, server);
    assert.deepEqual(await galat(await periksa(minta(isi, masuk), d.l)), [kode, sebab]);
    assert.ok(!d.jejak.includes('baca') && !d.jejak.includes('izin'));
  }
});

Deno.test('periksa: jawaban Google yang tidak biasa', async () => {
  const kasus: [Pembelian | number, number, string][] = [
    [404, 404, 'token_tidak_dikenal'],
    [410, 404, 'token_tidak_dikenal'],
    [403, 502, 'google'],
    [500, 502, 'google'],
    [beli({}, 30, 'lain'), 422, 'produk_tidak_dikenal'],
    [beli({ subscriptionState: 'SUBSCRIPTION_STATE_BARU' }), 502, 'google'],
  ];
  for (const [isi, kode, sebab] of kasus) {
    const d = dunia({ 'token-satu': isi }, db());
    assert.deepEqual(await galat(await periksa(minta(SATU, await sesi(IBU)), d.l)), [kode, sebab]);
    assert.equal(d.tulisan.length, 0);
  }
});

Deno.test('kabar: tanda yang palsu ditolak', async () => {
  const d = dunia({ 'token-satu': beli() }, db());
  const palsu = [
    'Bearer a.b.c',
    await tandai({ aud: 'https://lain.test' }),
    await tandai({ email: 'lain@contoh.test' }),
    await tandai({ email_verified: false }),
    await tandai({ iss: 'https://lain.test' }),
    await tandai({ exp: Math.floor(Date.now() / 1000) - 1 }),
    await tandai({}, { kid: 'k2' }),
    await tandai({}, { alg: 'HS256' }),
    await tandai({}, { alg: 'none' }),
    await tandai({}, {}, kunciLain),
    (await tandai()).replace(/\.[\w-]+$/, '.AAAA'),
  ];
  for (const [i, p] of palsu.entries()) assert.deepEqual(await galat(await kabar(kiriman(berita('token-satu'), p), d.l)), [401, 'pengirim'], `palsu ke-${i}`);
  assert.ok(!d.jejak.includes('baca'));
  assert.equal(d.jejak.filter((x) => x === 'kunci').length, 1, 'kunci Google disimpan sesuai Cache-Control');
});

Deno.test('kabar: ditolak selama rahasianya belum diisi', async () => {
  const d = dunia({ 'token-satu': beli() }, db());
  const l = lingkungan((n) => n.startsWith('PUBSUB') ? undefined : d.rahasia[n], d.ambil);
  assert.deepEqual(await galat(await kabar(kiriman(berita('token-satu'), await tandai({ aud: '', email: '' })), l)), [401, 'pengirim']);
});

Deno.test('kabar: keadaan terbaru ditanyakan ke Google, lalu diakui', async () => {
  const d = dunia({ 'token-satu': beli() }, db());
  assert.equal((await kabar(kiriman(berita('token-satu'), await tandai()), d.l)).status, 204);
  assert.deepEqual(d.jejak, ['kunci', 'izin', 'baca', 'langganan_tulis', 'akui kloply_pro token-satu']);
  assert.deepEqual([d.tulisan[0].usaha, d.tulisan[0].orang], [null, null]);

  const v = dunia({ 'token-satu': beli({ subscriptionState: 'SUBSCRIPTION_STATE_EXPIRED' }) }, db());
  const batal = berita('', { voidedPurchaseNotification: { purchaseToken: 'token-satu', productType: 1, refundType: 1 } });
  assert.equal((await kabar(kiriman(batal, await tandai({ email_verified: 'true' })), v.l)).status, 204);
  assert.equal(v.tulisan[0].keadaan, 'habis');
});

Deno.test('kabar: yang tidak perlu diulang dijawab selesai, gangguan dijawab ulangi', async () => {
  const t = await tandai(), satu = berita('token-satu');
  const kasus: [unknown, Pembelian | number, string, number][] = [
    [berita('', { testNotification: { version: '1.0' } }), beli(), 'tersimpan', 204],
    ['bukan json', beli(), 'tersimpan', 204],
    [{ ...satu, packageName: 'lain' }, beli(), 'tersimpan', 204],
    [satu, 404, 'tersimpan', 204],
    [satu, beli({}, 30, 'lain'), 'tersimpan', 204],
    [satu, beli(), 'tidak dikenal', 204],
    [satu, 500, 'tersimpan', 503],
    [satu, 403, 'tersimpan', 503],
    [satu, beli({ subscriptionState: 'SUBSCRIPTION_STATE_BARU' }), 'tersimpan', 503],
  ];
  for (const [isi, jawaban, hasil, kode] of kasus) {
    const d = dunia({ 'token-satu': jawaban }, db(hasil));
    const j = await kabar(kiriman(isi, t), d.l);
    await j.body?.cancel();
    assert.equal(j.status, kode, `${JSON.stringify(isi)} ${hasil}`);
    assert.ok(!mengakui(d.jejak));
  }
  const rusak = dunia({ 'token-satu': beli() }, () => [500, {}]);
  assert.deepEqual(await galat(await kabar(kiriman(satu, t), rusak.l)), [503, 'server']);
  const macet = dunia({ 'token-satu': beli() }, db());
  macet.atur.gagalAkui = true;
  assert.deepEqual(await galat(await kabar(kiriman(satu, t), macet.l)), [503, 'google'], 'gagal mengakui diulang Pub/Sub');
});

Deno.test('rahasia yang kosong menyebut namanya', () => assert.throws(() => lingkungan(() => undefined), /SUPABASE_URL/));

Deno.test({
  name: 'dengan database sungguhan: beli, kabar perpanjangan, dan token yang dipakai orang lain',
  ignore: !SERVER,
  fn: async () => {
    const [orang, lain, usaha, usahaLain] = [0, 0, 0, 0].map(() => crypto.randomUUID());
    const panggil = async (nama: string, isi: unknown, siapa: string) => {
      const j = await fetch(`${SERVER}/rpc/${nama}`, { method: 'POST', body: JSON.stringify(isi), headers: { 'Content-Type': 'application/json', Authorization: await sesi(siapa) } });
      const t = await j.text();
      assert.ok(j.ok, `${nama}: ${t}`);
      return t ? JSON.parse(t) : null;
    };
    for (const [o, u] of [[orang, usaha], [lain, usahaLain]]) {
      await panggil('uji_daftar', { id: o }, o);
      await panggil('usaha_buat', { id: u, nama: 'Kedai', cabang_id: crypto.randomUUID(), cabang_nama: 'Pusat' }, o);
    }
    const hash = new Uint8Array(await crypto.subtle.digest('SHA-256', new TextEncoder().encode(orang)));
    const akun = Array.from(hash, (b) => b.toString(16).padStart(2, '0')).join('');
    const token = `token-${usaha}`;
    const d = dunia({ [token]: beli({ externalAccountIdentifiers: { obfuscatedExternalAccountId: akun, obfuscatedExternalProfileId: usaha } }, 30, 'kloply_business') });

    const j = await periksa(minta({ usaha, purchaseToken: token }, await sesi(orang)), d.l);
    const isi = await j.json(), l = isi.langganan;
    assert.deepEqual([j.status, isi.hasil, isi.diakui], [200, 'tersimpan', true]);
    assert.deepEqual([l.paket, l.keadaan, l.produk, l.paket_dasar, l.berlaku], ['usaha', 'aktif', 'kloply_business', 'yearly', false]);
    assert.deepEqual(await galat(await periksa(minta({ usaha: usahaLain, purchaseToken: token }, await sesi(lain)), d.l)), [409, 'akun_lain']);
    assert.deepEqual(await galat(await periksa(minta({ usaha, purchaseToken: token }, await sesi(lain)), d.l)), [403, 'bukan_pemilik']);

    d.beli[token] = beli({ subscriptionState: 'SUBSCRIPTION_STATE_ON_HOLD' }, -1, 'kloply_business');
    assert.equal((await kabar(kiriman(berita(token), await tandai()), d.l)).status, 204);
    const [ditahan] = await panggil('langganan_baca', { usaha }, orang);
    assert.deepEqual([ditahan.paket, ditahan.keadaan], ['gratis', 'ditahan']);

    // Pembelian berikutnya bisa dikabarkan Google sebelum aplikasinya dibuka.
    const baru = `token-baru-${usaha}`;
    d.beli[baru] = beli({ linkedPurchaseToken: token }, 60);
    assert.equal((await kabar(kiriman(berita(baru), await tandai()), d.l)).status, 204);
    assert.equal((await panggil('langganan_baca', { usaha }, orang))[0].paket, 'pro');
  },
});
