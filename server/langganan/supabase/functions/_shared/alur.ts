// Dua pintu langganan: "periksa" dari HP pemilik, dan "kabar" dari Google (Real-time developer notifications).
// Token pembelian tidak pernah ditulis di catatan, dan hanya hash-nya yang sampai ke database.
import { type Ambil, APLIKASI, bacaBagian, GalatGoogle, GooglePlay, TandaGoogle } from './google.ts';
import { type Hasil, petakan } from './peta.ts';

export interface Lingkungan {
  alamat: string;
  kunciPublik: string;
  kunciRahasia: string;
  google: GooglePlay;
  tanda: TandaGoogle;
  ambil: Ambil;
  jam: () => number;
}

/** Semua rahasia berasal dari Supabase, Edge Function Secrets (server/langganan/README.md). */
export function lingkungan(baca: (nama: string) => string | undefined, ambil: Ambil = fetch, jam: () => number = Date.now): Lingkungan {
  const wajib = (nama: string) => {
    const isi = baca(nama);
    if (!isi) throw new Error(`rahasia ${nama} belum diisi`);
    return isi;
  };
  return {
    alamat: wajib('SUPABASE_URL'),
    kunciPublik: JSON.parse(wajib('SUPABASE_PUBLISHABLE_KEYS')).default,
    kunciRahasia: JSON.parse(wajib('SUPABASE_SECRET_KEYS')).default,
    google: new GooglePlay(JSON.parse(wajib('GOOGLE_PLAY_AKUN_LAYANAN')), ambil, jam),
    // Boleh menyusul: selama kosong, semua pemberitahuan ditolak dan "periksa" tetap jalan.
    tanda: new TandaGoogle(baca('PUBSUB_TUJUAN') ?? '', baca('PUBSUB_AKUN_LAYANAN') ?? '', ambil, jam),
    ambil,
    jam,
  };
}

const jawab = (kode: number, isi: unknown) => Response.json(isi, { status: kode });
const galat = (kode: number, sebab: string) => jawab(kode, { galat: sebab });

async function sidik(token: string): Promise<string> {
  const h = new Uint8Array(await crypto.subtle.digest('SHA-256', new TextEncoder().encode(token)));
  return Array.from(h, (b) => b.toString(16).padStart(2, '0')).join('');
}

/** Fungsi di database. Dengan [masuk], dipanggil atas nama penggunanya; tanpa itu, memakai kunci rahasia server. */
async function rpc(l: Lingkungan, nama: string, isi: unknown, masuk?: string): Promise<{ kode: number; isi: any }> {
  const kepala: Record<string, string> = { 'Content-Type': 'application/json', apikey: masuk ? l.kunciPublik : l.kunciRahasia };
  if (masuk) kepala.Authorization = masuk;
  try {
    const j = await l.ambil(`${l.alamat}/rest/v1/rpc/${nama}`, { method: 'POST', headers: kepala, body: JSON.stringify(isi), signal: AbortSignal.timeout(10_000) });
    return { kode: j.status, isi: await j.json().catch(() => null) };
  } catch {
    return { kode: 0, isi: null };
  }
}

async function tulis(l: Lingkungan, h: Hasil, token: string, diperiksa: string, usaha: string | null, orang: string | null, pindah: boolean): Promise<string | null> {
  const j = await rpc(l, 'langganan_tulis', {
    usaha, orang, token_hash: await sidik(token), token_lama: await Promise.all(h.tokenLama.map(sidik)), akun_play: h.akun, usaha_play: h.usaha,
    produk: h.produk, paket_dasar: h.paketDasar, paket: h.paket, keadaan: h.keadaan, berakhir: h.berakhir, diperiksa, pindah,
  });
  if (j.kode === 200) return j.isi;
  console.error('langganan_tulis gagal', j.kode, j.isi?.code);
  return null;
}

/** POST {usaha, purchaseToken, pindah?} dari pemilik yang sedang masuk. */
export async function periksa(req: Request, l: Lingkungan): Promise<Response> {
  if (req.method !== 'POST') return galat(405, 'isian');
  const isi = await req.json().catch(() => null);
  const usaha = isi?.usaha, token = isi?.purchaseToken;
  if (typeof usaha !== 'string' || !/^[0-9a-f-]{36}$/i.test(usaha) || typeof token !== 'string' || !/^[\w.~-]{10,2000}$/.test(token)) return galat(400, 'isian');
  const masuk = req.headers.get('Authorization');
  if (!masuk) return galat(401, 'masuk');

  // Sekaligus memeriksa sesi, kepemilikan, dan batas permintaan, sebelum kuota Google terpakai.
  const awal = await rpc(l, 'langganan_baca', { usaha }, masuk);
  if (awal.kode === 401) return galat(401, 'masuk');
  if (awal.kode === 429) return galat(429, 'terlalu_sering');
  if (awal.kode === 403 || awal.isi?.message === 'bukan pemilik') return galat(403, 'bukan_pemilik');
  if (awal.kode !== 200) return galat(502, 'server');
  const orang = bacaBagian(masuk.split('.')[1]).sub as string; // tandanya sudah diperiksa server di panggilan di atas

  const diperiksa = new Date(l.jam()).toISOString();
  let hasil: Hasil | null;
  try {
    hasil = petakan(await l.google.baca(token), new Date(l.jam()));
  } catch (e) {
    if (e instanceof GalatGoogle && [400, 404, 410].includes(e.kode)) return galat(404, 'token_tidak_dikenal');
    console.error(e instanceof Error ? e.message : 'galat');
    return galat(502, 'google');
  }
  if (!hasil) return galat(422, 'produk_tidak_dikenal');

  const tertulis = await tulis(l, hasil, token, diperiksa, usaha, orang, isi.pindah === true);
  switch (tertulis) {
    case null:
      return galat(502, 'server');
    case 'bukan pemilik':
    case 'tidak dikenal':
      return galat(403, 'bukan_pemilik');
    case 'akun lain':
      return galat(409, 'akun_lain');
    case 'usaha lain':
      return galat(409, 'usaha_lain');
  }
  // Diakui hanya setelah haknya tersimpan. Bila gagal, HP mengulang; pemberitahuan dari Google juga mengakuinya.
  let diakui = !hasil.perluDiakui;
  if (!diakui && tertulis === 'tersimpan') {
    diakui = await l.google.akui(token, hasil.produk).then(() => true, (e) => (console.error(e.message), false));
  }
  const akhir = await rpc(l, 'langganan_baca', { usaha }, masuk);
  return jawab(200, { hasil: tertulis, diakui, langganan: akhir.kode === 200 ? akhir.isi[0] : null });
}

/** POST dari Cloud Pub/Sub. 204 berarti selesai; kode lain membuat Pub/Sub mengirim ulang. */
export async function kabar(req: Request, l: Lingkungan): Promise<Response> {
  if (req.method !== 'POST') return galat(405, 'isian');
  const selesai = () => new Response(null, { status: 204 });
  try {
    if (!await l.tanda.sah(req.headers.get('Authorization'))) return galat(401, 'pengirim');
    let isi: any;
    try {
      isi = bacaBagian((await req.json()).message.data);
    } catch {
      return selesai(); // tidak akan pernah terbaca, jadi tidak perlu dikirim ulang
    }
    const batal = isi?.voidedPurchaseNotification;
    const token = isi?.subscriptionNotification?.purchaseToken ?? (batal?.productType === 1 ? batal.purchaseToken : null);
    if (isi?.packageName !== APLIKASI || typeof token !== 'string') return selesai();

    const diperiksa = new Date(l.jam()).toISOString();
    let hasil: Hasil | null;
    try {
      hasil = petakan(await l.google.baca(token), new Date(l.jam()));
    } catch (e) {
      if (e instanceof GalatGoogle && [400, 404, 410].includes(e.kode)) return selesai();
      throw e;
    }
    if (!hasil) return selesai();
    const tertulis = await tulis(l, hasil, token, diperiksa, null, null, false);
    if (tertulis === null) return galat(503, 'server');
    // Yang belum dikenal menunggu aplikasinya mengirim sendiri lewat "periksa".
    if (tertulis === 'tersimpan' && hasil.perluDiakui) await l.google.akui(token, hasil.produk);
    return selesai();
  } catch (e) {
    console.error(e instanceof Error ? e.message : 'galat');
    return galat(503, 'google');
  }
}
