// Perantara tanpa akun dan database, hanya di mesin uji, supaya ketepatan AI-nya diukur dengan kode aplikasi yang sebenarnya
// (aplikasi/app/src/test/.../KetepatanTest.kt, dijalankan .github/workflows/ketepatan.yml).
import { periksaKiriman, tanyaAi } from '../supabase/functions/_shared/alur.ts';

const kunciAi = Deno.env.get('OPENAI_API_KEY') ?? '';
const model = Deno.env.get('OPENAI_MODEL') || 'gpt-5.6-luna';
let biaya = 0;

Deno.serve({ hostname: '127.0.0.1', port: 8787 }, async (req) => {
  if (req.method === 'GET') return new Response(String(biaya));
  const k = periksaKiriman(await req.json().catch(() => null));
  if (!k) return Response.json({ galat: 'isian' }, { status: 400 });
  const j = await tanyaAi(k, { kunciAi, model, ambil: fetch });
  biaya += j.biaya;
  console.log(JSON.stringify(j.isi));
  return Response.json(j.isi ?? {}, { status: j.isi ? 200 : j.kode === 200 ? 422 : 502 });
});
