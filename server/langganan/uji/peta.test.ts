import assert from 'node:assert/strict';
import { type Pembelian, petakan } from '../supabase/functions/_shared/peta.ts';

const kini = new Date('2026-12-26T00:00:00Z');
const nanti = '2027-01-25T00:00:00Z', tadi = '2026-12-25T00:00:00Z';
const beli = (keadaan: string, isi: Partial<Pembelian> = {}, produk = 'kloply_pro'): Pembelian => ({
  subscriptionState: `SUBSCRIPTION_STATE_${keadaan}`,
  lineItems: [{ productId: produk, expiryTime: nanti, offerDetails: { basePlanId: 'monthly' } }],
  ...isi,
});

for (const [google, kami] of [['ACTIVE', 'aktif'], ['IN_GRACE_PERIOD', 'tenggang'], ['CANCELED', 'berhenti'], ['ON_HOLD', 'ditahan'], ['PAUSED', 'jeda'],
  ['PENDING', 'tertunda'], ['PENDING_PURCHASE_CANCELED', 'habis'], ['EXPIRED', 'habis']]) {
  Deno.test(`${google} menjadi ${kami}`, () => {
    const h = petakan(beli(google), kini)!;
    assert.equal(h.keadaan, kami);
    assert.deepEqual([h.produk, h.paketDasar, h.paket, h.berakhir], ['kloply_pro', 'monthly', 'pro', nanti]);
  });
}

Deno.test('pembayaran pertama yang tertunda belum punya tanggal berakhir', () => {
  assert.equal(petakan({ subscriptionState: 'SUBSCRIPTION_STATE_PENDING', lineItems: [{ productId: 'kloply_pro' }] }, kini)!.berakhir, null);
});

Deno.test('keadaan baru dari Google menjadi galat, bukan dianggap habis', () => {
  assert.throws(() => petakan(beli('UNSPECIFIED'), kini), /belum dikenal/);
  assert.throws(() => petakan({}, kini), /belum dikenal/);
});

Deno.test('produk lain diabaikan', () => {
  assert.equal(petakan(beli('ACTIVE', {}, 'produk_lain'), kini), null);
  assert.equal(petakan(beli('ACTIVE', {}, 'toString'), kini), null);
  assert.equal(petakan({ subscriptionState: 'SUBSCRIPTION_STATE_ACTIVE' }, kini), null);
});

Deno.test('paket Usaha dikenali dari ID produknya', () => assert.equal(petakan(beli('ACTIVE', {}, 'kloply_business'), kini)!.paket, 'usaha'));

Deno.test('saat berganti paket, butir yang masih berlaku yang dipakai', () => {
  const dua = (a: string | undefined, b: string | undefined) => petakan({
    subscriptionState: 'SUBSCRIPTION_STATE_ACTIVE',
    lineItems: [{ productId: 'kloply_business', expiryTime: a }, { productId: 'kloply_pro', expiryTime: b }],
  }, kini)!.paket;
  assert.equal(dua(tadi, nanti), 'pro');
  assert.equal(dua(nanti, undefined), 'usaha');
  assert.equal(dua(nanti, nanti), 'usaha');
});

Deno.test('hanya yang sudah dibayar dan belum diakui yang perlu diakui', () => {
  const tunggu = { acknowledgementState: 'ACKNOWLEDGEMENT_STATE_PENDING' };
  assert.equal(petakan(beli('ACTIVE', tunggu), kini)!.perluDiakui, true);
  assert.equal(petakan(beli('CANCELED', tunggu), kini)!.perluDiakui, true);
  assert.equal(petakan(beli('PENDING', tunggu), kini)!.perluDiakui, false);
  assert.equal(petakan(beli('EXPIRED', tunggu), kini)!.perluDiakui, false);
  assert.equal(petakan(beli('ACTIVE', { acknowledgementState: 'ACKNOWLEDGEMENT_STATE_ACKNOWLEDGED' }), kini)!.perluDiakui, false);
});

Deno.test('tanda akun, usaha, dan token lama', () => {
  const a = petakan(beli('ACTIVE', { linkedPurchaseToken: 'lama', externalAccountIdentifiers: { obfuscatedExternalAccountId: 'akun', obfuscatedExternalProfileId: 'usaha' } }), kini)!;
  assert.deepEqual([a.akun, a.usaha, a.tokenLama], ['akun', 'usaha', ['lama']]);
  const luar = { expiredPurchaseToken: 'habis', expiredExternalAccountIdentifiers: { obfuscatedExternalAccountId: 'dulu' } };
  const b = petakan(beli('ACTIVE', { outOfAppPurchaseContext: luar }), kini)!;
  assert.deepEqual([b.akun, b.usaha, b.tokenLama], ['dulu', null, ['habis']]);
  const c = petakan(beli('ACTIVE'), kini)!;
  assert.deepEqual([c.akun, c.usaha, c.tokenLama], [null, null, []]);
});
