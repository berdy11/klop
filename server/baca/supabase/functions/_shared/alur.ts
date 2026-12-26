// Dari HP ke OpenAI dan kembali. Isi kirimannya tidak pernah disimpan atau ditulis di catatan server; hanya biayanya yang dicatat.
import { type Jenis, petunjuk, SKEMA, type Tempat } from './petunjuk.ts';

export type Ambil = typeof fetch;

export interface Lingkungan {
  alamat: string;
  kunciPublik: string;
  kunciRahasia: string;
  /** Kosong sampai pemilik menempelkannya; selama itu bantuannya menjawab "belum_siap". */
  kunciAi: string;
  model: string;
  ambil: Ambil;
}

/** Dolar per sejuta token = sepersejuta dolar per token. Dibaca 26 Des 2026: https://developers.openai.com/api/docs/pricing */
const TARIF: Record<string, { masuk: number; keluar: number }> = {
  'gpt-5.6-luna': { masuk: 0.2, keluar: 1.2 },
  'gpt-6-luna': { masuk: 0.1, keluar: 0.5 },
};
const MODEL = 'gpt-5.6-luna';

// Batas kiriman [D]. HP sudah memotongnya lebih dulu; ini menahan kiriman yang bukan dari aplikasi.
const BATAS_ISI = 60_000;
const BATAS_GAMBAR = 4_000_000;
const BATAS_JAWABAN = 16_000;
/** Edge Function dihentikan Supabase setelah 150 detik. */
const TUNGGU_AI = 120_000;

/** Semua rahasia berasal dari Supabase, Edge Function Secrets (server/baca/README.md). */
export function lingkungan(baca: (nama: string) => string | undefined, ambil: Ambil = fetch): Lingkungan {
  const wajib = (nama: string) => {
    const isi = baca(nama);
    if (!isi) throw new Error(`rahasia ${nama} belum diisi`);
    return isi;
  };
  const model = baca('OPENAI_MODEL') || MODEL;
  if (!(model in TARIF)) throw new Error('OPENAI_MODEL belum ada tarifnya di alur.ts');
  return {
    alamat: wajib('SUPABASE_URL'),
    kunciPublik: JSON.parse(wajib('SUPABASE_PUBLISHABLE_KEYS')).default,
    kunciRahasia: JSON.parse(wajib('SUPABASE_SECRET_KEYS')).default,
    kunciAi: (baca('OPENAI_API_KEY') ?? '').trim(),
    model,
    ambil,
  };
}

const jawab = (kode: number, isi: unknown) => Response.json(isi, { status: kode });
const galat = (kode: number, sebab: string) => jawab(kode, { galat: sebab });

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

export interface Kiriman {
  jenis: Jenis;
  hari: string;
  isi: string;
  /** JPEG, base64. Hanya untuk foto. */
  gambar?: string;
  /** Tidak ada dari aplikasi versi lama: Indonesia. */
  tempat?: Tempat;
}

/** Hanya kode dua dan tiga huruf yang diteruskan, supaya tidak ada tulisan lain yang masuk ke petunjuknya. */
function tempat(k: any): { tempat?: Tempat } {
  if (typeof k.negara !== 'string' || !/^[A-Z]{2}$/.test(k.negara) || typeof k.mata_uang !== 'string' || !/^[A-Z]{3}$/.test(k.mata_uang)) return {};
  return { tempat: { negara: k.negara, mataUang: k.mata_uang, bulanDulu: typeof k.bulan_dulu === 'boolean' ? k.bulan_dulu : null } };
}

export function periksaKiriman(k: any): Kiriman | null {
  if (typeof k !== 'object' || k === null || !['tabel', 'catatan', 'foto'].includes(k.jenis)) return null;
  if (typeof k.hari !== 'string' || !/^\d{4}-\d{2}-\d{2}$/.test(k.hari)) return null;
  if (k.jenis === 'foto') {
    if (typeof k.gambar !== 'string' || k.gambar.length > BATAS_GAMBAR || !/^\/9j\/[A-Za-z0-9+/]+={0,2}$/.test(k.gambar)) return null;
    return { jenis: k.jenis, hari: k.hari, isi: '', gambar: k.gambar, ...tempat(k) };
  }
  if (typeof k.isi !== 'string' || !k.isi.trim() || k.isi.length > BATAS_ISI) return null;
  return { jenis: k.jenis, hari: k.hari, isi: k.isi, ...tempat(k) };
}

/** Permintaan ke OpenAI Responses API. store: false, supaya isinya tidak disimpan sebagai riwayat percakapan. */
export function permintaan(k: Kiriman, model: string) {
  return {
    model,
    store: false,
    reasoning: { effort: k.jenis === 'tabel' ? 'low' : 'none' },
    max_output_tokens: BATAS_JAWABAN,
    text: { format: { type: 'json_schema', name: 'penjualan', strict: true, schema: SKEMA } },
    input: [
      { role: 'system', content: petunjuk(k.jenis, k.hari, k.tempat) },
      {
        role: 'user',
        content: k.gambar
          ? [{ type: 'input_text', text: 'Read this report.' }, { type: 'input_image', image_url: `data:image/jpeg;base64,${k.gambar}`, detail: 'high' }]
          : [{ type: 'input_text', text: k.isi }],
      },
    ],
  };
}

/** Bila banyak tokennya tidak disebut, dihitung semahal mungkin supaya batas hariannya tidak terlewati. */
export function biaya(j: any, model: string): number {
  const t = TARIF[model];
  const n = (x: unknown, kosong: number) => typeof x === 'number' && x >= 0 ? x : kosong;
  return Math.ceil(n(j?.usage?.input_tokens, 50_000) * t.masuk + n(j?.usage?.output_tokens, BATAS_JAWABAN) * t.keluar);
}

/** Tulisan jawabannya, atau null bila ditolak atau terpotong. Yang terpotong tidak dipakai sebagian: barisnya bisa hilang diam-diam. */
export function isiJawaban(j: any): string | null {
  if (j?.status !== 'completed' || !Array.isArray(j.output)) return null;
  const bagian = j.output.filter((o: any) => o?.type === 'message').flatMap((o: any) => o.content ?? []);
  if (bagian.some((b: any) => b?.type === 'refusal')) return null;
  return bagian.filter((b: any) => b?.type === 'output_text').map((b: any) => b.text).join('') || null;
}

/** Dipakai juga oleh uji ketepatan (uji/ketepatan.ts), yang memanggil OpenAI tanpa database. */
export async function tanyaAi(k: Kiriman, l: Pick<Lingkungan, 'kunciAi' | 'model' | 'ambil'>): Promise<{ kode: number; isi: any; biaya: number }> {
  let j: Response;
  try {
    j = await l.ambil('https://api.openai.com/v1/responses', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${l.kunciAi}` },
      body: JSON.stringify(permintaan(k, l.model)),
      signal: AbortSignal.timeout(TUNGGU_AI),
    });
  } catch {
    // Tidak dijawab, tetapi mungkin tetap ditagih.
    return { kode: 0, isi: null, biaya: biaya(null, l.model) };
  }
  const isi = await j.json().catch(() => null);
  if (!j.ok) {
    console.error('openai', j.status, isi?.error?.code ?? isi?.error?.type ?? '');
    return { kode: j.status, isi: null, biaya: 0 };
  }
  const teks = isiJawaban(isi);
  let hasil = null;
  try {
    hasil = teks && JSON.parse(teks);
  } catch { /* dianggap tidak terbaca */ }
  return { kode: 200, isi: hasil, biaya: biaya(isi, l.model) };
}

/** POST {jenis, hari, isi | gambar, negara, mata_uang, bulan_dulu} dari pengguna yang sedang masuk. */
export async function baca(req: Request, l: Lingkungan): Promise<Response> {
  if (req.method !== 'POST') return galat(405, 'isian');
  const masuk = req.headers.get('Authorization');
  if (!masuk) return galat(401, 'masuk');
  if (Number(req.headers.get('Content-Length') ?? 0) > BATAS_GAMBAR + 1_000) return galat(413, 'terlalu_besar');
  const kiriman = periksaKiriman(await req.json().catch(() => null));
  if (!kiriman) return galat(400, 'isian');
  if (!l.kunciAi) return galat(503, 'belum_siap');

  // Memeriksa sesi, jatah, paket, dan belanja hari ini, sebelum ada yang dikirim keluar.
  const izin = await rpc(l, 'baca_mulai', { foto: kiriman.jenis === 'foto' }, masuk);
  if (izin.kode === 401) return galat(401, 'masuk');
  if (izin.kode === 429) return galat(429, 'jatah');
  if (izin.kode !== 200) return galat(502, 'server');
  if (izin.isi === 'pro') return galat(403, 'pro');
  if (izin.isi !== 'boleh') return galat(503, 'penuh');

  const j = await tanyaAi(kiriman, l);
  if (j.biaya > 0) {
    const c = await rpc(l, 'baca_catat', { biaya: j.biaya });
    if (c.kode >= 300 || c.kode === 0) console.error('baca_catat gagal', c.kode);
  }
  if (j.kode !== 200) return galat(502, 'ai');
  return j.isi ? jawab(200, j.isi) : galat(422, 'tidak_terbaca');
}
