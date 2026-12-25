// Google Play Developer API dan tanda tangan Pub/Sub, dengan WebCrypto bawaan Deno. Tanpa pustaka tambahan.
import type { Pembelian } from './peta.ts';

export const APLIKASI = 'app.kloply';
const API = `https://androidpublisher.googleapis.com/androidpublisher/v3/applications/${APLIKASI}/purchases`;
const RS256 = { name: 'RSASSA-PKCS1-v1_5', hash: 'SHA-256' };

export type Ambil = typeof fetch;
export interface AkunLayanan {
  client_email: string;
  private_key: string;
}

/** Google menolak atau tidak menjawab. [kode] 0 berarti tidak tersambung. */
export class GalatGoogle extends Error {
  constructor(readonly kode: number, apa: string) {
    super(`${apa}: ${kode}`);
  }
}

const teks = new TextEncoder();
const keBase64Url = (b: Uint8Array) => btoa(String.fromCharCode(...b)).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
const dariBase64 = (s: string) => Uint8Array.from(atob(s.replace(/-/g, '+').replace(/_/g, '/')), (c) => c.charCodeAt(0));
/** Isi satu bagian JWT, atau isi pesan Pub/Sub. */
export const bacaBagian = (s: string): Record<string, unknown> => JSON.parse(new TextDecoder().decode(dariBase64(s)));

async function minta(ambil: Ambil, apa: string, url: string, isi?: RequestInit): Promise<Response> {
  let j: Response;
  try {
    j = await ambil(url, { ...isi, signal: AbortSignal.timeout(10_000) });
  } catch {
    throw new GalatGoogle(0, apa);
  }
  if (!j.ok) {
    await j.body?.cancel();
    throw new GalatGoogle(j.status, apa);
  }
  return j;
}

/** https://developers.google.com/identity/protocols/oauth2/service-account#httprest (dibuka 26 Des 2026) */
export class GooglePlay {
  #izin?: { token: string; sampai: number };

  constructor(private readonly akun: AkunLayanan, private readonly ambil: Ambil, private readonly jam: () => number = Date.now) {}

  async #masuk(): Promise<string> {
    if (this.#izin && this.#izin.sampai > this.jam()) return this.#izin.token;
    const iat = Math.floor(this.jam() / 1000);
    const isi = [
      { alg: 'RS256', typ: 'JWT' },
      { iss: this.akun.client_email, scope: 'https://www.googleapis.com/auth/androidpublisher', aud: 'https://oauth2.googleapis.com/token', iat, exp: iat + 3600 },
    ].map((x) => keBase64Url(teks.encode(JSON.stringify(x)))).join('.');
    const kunci = await crypto.subtle.importKey('pkcs8', dariBase64(this.akun.private_key.replace(/-----[^-]+-----|\s/g, '')), RS256, false, ['sign']);
    const tanda = keBase64Url(new Uint8Array(await crypto.subtle.sign(RS256.name, kunci, teks.encode(isi))));
    const j = await minta(this.ambil, 'masuk ke Google', 'https://oauth2.googleapis.com/token', {
      method: 'POST',
      body: new URLSearchParams({ grant_type: 'urn:ietf:params:oauth:grant-type:jwt-bearer', assertion: `${isi}.${tanda}` }),
    });
    const { access_token, expires_in } = await j.json();
    this.#izin = { token: access_token, sampai: this.jam() + (expires_in - 60) * 1000 };
    return access_token;
  }

  /** purchases.subscriptionsv2.get */
  async baca(token: string): Promise<Pembelian> {
    const izin = await this.#masuk();
    const j = await minta(this.ambil, 'membaca langganan', `${API}/subscriptionsv2/tokens/${encodeURIComponent(token)}`, { headers: { Authorization: `Bearer ${izin}` } });
    return await j.json();
  }

  /** purchases.subscriptions.acknowledge. Tanpa ini, Google mengembalikan uangnya setelah tiga hari. */
  async akui(token: string, produk: string): Promise<void> {
    const izin = await this.#masuk();
    const j = await minta(this.ambil, 'mengakui langganan', `${API}/subscriptions/${encodeURIComponent(produk)}/tokens/${encodeURIComponent(token)}:acknowledge`, {
      method: 'POST',
      headers: { Authorization: `Bearer ${izin}`, 'Content-Type': 'application/json' },
      body: '{}',
    });
    await j.body?.cancel();
  }
}

/**
 * Tanda pengirim dari Pub/Sub: JWT RS256 yang ditandatangani Google.
 * https://docs.cloud.google.com/pubsub/docs/authenticate-push-subscriptions dan
 * https://developers.google.com/identity/gsi/web/guides/verify-google-id-token (dibuka 26 Des 2026).
 */
export class TandaGoogle {
  #kunci = new Map<string, JsonWebKey>();
  #sampai = 0;

  constructor(private readonly tujuan: string, private readonly email: string, private readonly ambil: Ambil, private readonly jam: () => number = Date.now) {}

  async #cari(kid: string): Promise<JsonWebKey | undefined> {
    if (this.#sampai < this.jam()) {
      const j = await minta(this.ambil, 'mengambil kunci Google', 'https://www.googleapis.com/oauth2/v3/certs');
      const umur = Number(/max-age=(\d+)/.exec(j.headers.get('Cache-Control') ?? '')?.[1] ?? 0);
      this.#kunci = new Map((await j.json()).keys.map((k: JsonWebKey & { kid: string }) => [k.kid, k]));
      this.#sampai = this.jam() + umur * 1000;
    }
    return this.#kunci.get(kid);
  }

  /** False bila tandanya tidak sah. Galat hanya bila kunci Google tidak bisa diambil. */
  async sah(kepala: string | null): Promise<boolean> {
    const bagian = /^Bearer ([\w-]+)\.([\w-]+)\.([\w-]+)$/i.exec(kepala ?? '');
    if (!bagian || !this.tujuan || !this.email) return false;
    const [, awal, isi, tanda] = bagian;
    let judul, klaim;
    try {
      judul = bacaBagian(awal);
      klaim = bacaBagian(isi);
    } catch {
      return false;
    }
    if (judul.alg !== 'RS256' || typeof judul.kid !== 'string') return false;
    const jwk = await this.#cari(judul.kid);
    if (!jwk) return false;
    const kunci = await crypto.subtle.importKey('jwk', { kty: 'RSA', n: jwk.n, e: jwk.e }, RS256, false, ['verify']);
    return await crypto.subtle.verify(RS256.name, kunci, dariBase64(tanda), teks.encode(`${awal}.${isi}`)) &&
      ['accounts.google.com', 'https://accounts.google.com'].includes(klaim.iss as string) &&
      klaim.aud === this.tujuan && klaim.email === this.email && String(klaim.email_verified) === 'true' &&
      typeof klaim.exp === 'number' && klaim.exp * 1000 > this.jam();
  }
}
