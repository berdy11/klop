// Google Play, Pub/Sub, dan database tiruan untuk alur.test.ts. Semua kuncinya dibuat saat tes berjalan.
import assert from 'node:assert/strict';
import { lingkungan } from '../supabase/functions/_shared/alur.ts';
import type { Pembelian } from '../supabase/functions/_shared/peta.ts';

/** Alamat PostgREST sungguhan (usaha.yml). Kosong: database-nya tiruan. */
export const SERVER = Deno.env.get('KLOPLY_UJI_SERVER');
const JWT = Deno.env.get('KLOPLY_UJI_JWT') || 'uji';
export const TUJUAN = 'https://contoh.test/kabar';
const PENGIRIM = 'kabar@contoh.test';
const RSA = { name: 'RSASSA-PKCS1-v1_5', modulusLength: 2048, publicExponent: new Uint8Array([1, 0, 1]), hash: 'SHA-256' };
const HMAC = { name: 'HMAC', hash: 'SHA-256' };

const teks = new TextEncoder();
export const base64 = (b: Uint8Array) => btoa(String.fromCharCode(...b));
const url64 = (x: unknown) => base64(x instanceof Uint8Array ? x : teks.encode(JSON.stringify(x))).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
const nanti = (detik: number) => Math.floor(Date.now() / 1000) + detik;

const google = await crypto.subtle.generateKey(RSA, true, ['sign', 'verify']) as CryptoKeyPair;
const layanan = await crypto.subtle.generateKey(RSA, true, ['sign', 'verify']) as CryptoKeyPair;
export const kunciLain = layanan.privateKey;
const jwk = { ...await crypto.subtle.exportKey('jwk', google.publicKey), kid: 'k1' };
const isiKunci = base64(new Uint8Array(await crypto.subtle.exportKey('pkcs8', layanan.privateKey))).replace(/.{64}/g, '$&\n');
const batas = (apa: string) => `-----${apa} PRIVATE KEY-----`;

/** Kepala Authorization seperti dari Pub/Sub. */
export async function tandai(klaim: Record<string, unknown> = {}, kepala: Record<string, unknown> = {}, kunci = google.privateKey) {
  const isi = `${url64({ alg: 'RS256', kid: 'k1', typ: 'JWT', ...kepala })}.${
    url64({ aud: TUJUAN, email: PENGIRIM, email_verified: true, iss: 'https://accounts.google.com', exp: nanti(3600), ...klaim })
  }`;
  return `Bearer ${isi}.${url64(new Uint8Array(await crypto.subtle.sign(RSA.name, kunci, teks.encode(isi))))}`;
}

/** Kepala Authorization seperti dari Supabase Auth. */
export async function sesi(orang: string, peran = 'authenticated') {
  const isi = `${url64({ alg: 'HS256', typ: 'JWT' })}.${url64({ role: peran, sub: orang, exp: nanti(3600) })}`;
  const kunci = await crypto.subtle.importKey('raw', teks.encode(JWT), HMAC, false, ['sign']);
  return `Bearer ${isi}.${url64(new Uint8Array(await crypto.subtle.sign('HMAC', kunci, teks.encode(isi))))}`;
}

type Database = (nama: string) => [number, unknown];

/** [beli]: jawaban Google per token, atau kode HTTP. [db] menjawab rpc bila tidak memakai server sungguhan. */
export function dunia(beli: Record<string, Pembelian | number>, db?: Database) {
  const jejak: string[] = [], tulisan: any[] = [], atur = { gagalAkui: false };

  async function izin(isi?: RequestInit) {
    const [a, b, c] = new URLSearchParams(isi!.body as URLSearchParams).get('assertion')!.split('.');
    const mentah = Uint8Array.from(atob(c.replace(/-/g, '+').replace(/_/g, '/')), (x) => x.charCodeAt(0));
    assert.ok(await crypto.subtle.verify(RSA.name, layanan.publicKey, mentah, teks.encode(`${a}.${b}`)), 'ditandatangani akun layanan');
    jejak.push('izin');
    return Response.json({ access_token: 'izin-uji', expires_in: 3600, token_type: 'Bearer' });
  }

  function play(alamat: string, isi?: RequestInit) {
    assert.equal(new Headers(isi?.headers).get('Authorization'), 'Bearer izin-uji');
    const akui = /\/subscriptions\/([^/]+)\/tokens\/([^/]+):acknowledge$/.exec(alamat);
    if (akui) {
      assert.equal(isi?.method, 'POST');
      if (atur.gagalAkui) return new Response('', { status: 500 });
      jejak.push(`akui ${akui[1]} ${akui[2]}`);
      return new Response('');
    }
    const p = beli[/\/subscriptionsv2\/tokens\/([^/]+)$/.exec(alamat)![1]] ?? 404;
    jejak.push('baca');
    return typeof p === 'number' ? new Response('', { status: p }) : Response.json(p);
  }

  async function database(nama: string, isi?: RequestInit) {
    const kepala = new Headers(isi?.headers), rahasia = kepala.get('apikey') === 'rahasia-uji', badan = isi!.body as string;
    assert.equal(rahasia, nama === 'langganan_tulis', 'kunci rahasia hanya untuk menulis langganan');
    assert.equal(rahasia, !kepala.has('Authorization'));
    assert.ok(!badan.includes('token-'), 'token mentah tidak pernah sampai ke database');
    jejak.push(nama);
    if (nama === 'langganan_tulis') tulisan.push(JSON.parse(badan));
    if (db) {
      const [kode, j] = db(nama);
      return Response.json(j, { status: kode });
    }
    // Gerbang Supabase mengubah kunci rahasia menjadi peran service_role.
    const masuk = rahasia ? await sesi(crypto.randomUUID(), 'service_role') : kepala.get('Authorization')!;
    return await fetch(`${SERVER}/rpc/${nama}`, { method: 'POST', body: badan, headers: { 'Content-Type': 'application/json', Authorization: masuk } });
  }

  const ambil = (async (masukan: string | URL | Request, isi?: RequestInit) => {
    const alamat = String(masukan);
    if (alamat === 'https://oauth2.googleapis.com/token') return await izin(isi);
    if (alamat === 'https://www.googleapis.com/oauth2/v3/certs') {
      jejak.push('kunci');
      return Response.json({ keys: [jwk] }, { headers: { 'Cache-Control': 'public, max-age=20000' } });
    }
    if (alamat.startsWith('https://androidpublisher.googleapis.com/androidpublisher/v3/applications/app.kloply/purchases/')) return play(alamat, isi);
    return await database(/^https:\/\/server\.test\/rest\/v1\/rpc\/(\w+)$/.exec(alamat)![1], isi);
  }) as typeof fetch;

  const rahasia: Record<string, string> = {
    SUPABASE_URL: 'https://server.test',
    SUPABASE_PUBLISHABLE_KEYS: '{"default":"publik-uji"}',
    SUPABASE_SECRET_KEYS: '{"default":"rahasia-uji"}',
    GOOGLE_PLAY_AKUN_LAYANAN: JSON.stringify({ client_email: 'periksa@contoh.test', private_key: `${batas('BEGIN')}\n${isiKunci}\n${batas('END')}\n` }),
    PUBSUB_TUJUAN: TUJUAN,
    PUBSUB_AKUN_LAYANAN: PENGIRIM,
  };
  return { l: lingkungan((n) => rahasia[n], ambil), rahasia, ambil, jejak, tulisan, beli, atur };
}
