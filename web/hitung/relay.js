// Sandi dan sambungan ke relay. Pasangannya di aplikasi: LinkHitung.kt. Rancangan: server/relay/README.md

const hex = b => [...b].map(x => x.toString(16).padStart(2, '0')).join('');
const dariHex = s => Uint8Array.from(s.match(/../g), x => parseInt(x, 16));
export const acak = () => hex(crypto.getRandomValues(new Uint8Array(16)));

/** Bagian setelah # berisi token (32 angka heksa) lalu kunci sandi (32 angka heksa). Browser tidak mengirimnya ke server mana pun. */
export function bacaLink(pecahan) {
  const m = /^#([0-9a-f]{32})([0-9a-f]{32})$/.exec(pecahan);
  return m && { token: m[1], kunci: m[2] };
}

const kunciAes = k => crypto.subtle.importKey('raw', dariHex(k), 'AES-GCM', false, ['encrypt', 'decrypt']);
/** [jenis] ikut disahkan, supaya daftar bahan tidak bisa dikirim balik sebagai hasil. */
const cara = (iv, jenis) => ({ name: 'AES-GCM', iv, additionalData: new TextEncoder().encode(jenis) });

export async function kunciRapat(kunci, jenis, isi) {
  const iv = crypto.getRandomValues(new Uint8Array(12));
  const rahasia = new Uint8Array(await crypto.subtle.encrypt(cara(iv, jenis), await kunciAes(kunci), new TextEncoder().encode(JSON.stringify(isi))));
  let s = '';
  for (const x of [...iv, ...rahasia]) s += String.fromCharCode(x);
  return btoa(s);
}

export async function bukaRapat(kunci, jenis, teks) {
  const b = Uint8Array.from(atob(teks), c => c.charCodeAt(0));
  const isi = await crypto.subtle.decrypt(cara(b.slice(0, 12), jenis), await kunciAes(kunci), b.slice(12));
  return JSON.parse(new TextDecoder().decode(isi));
}

/** Null berarti belum tersambung: tanpa sinyal, server sibuk, atau server sedang mati. */
async function minta(server, nama, isi) {
  const henti = new AbortController();
  const jam = setTimeout(() => henti.abort(), 20000); // [D]
  try {
    const j = await fetch(server.alamat + server.jalur + nama, {
      method: 'POST', headers: { apikey: server.kunci, 'Content-Type': 'application/json' }, body: JSON.stringify(isi), signal: henti.signal,
      credentials: 'omit', cache: 'no-store',
    });
    return j.ok ? { isi: await j.json() } : null;
  } catch {
    return null;
  } finally {
    clearTimeout(jam);
  }
}

/** { tugas, sampai }, 'putus', 'mati' (lewat waktu, dibatalkan, atau sudah disetujui), atau 'rusak' (linknya terpotong). */
export async function bukaTugas(server, link) {
  const j = await minta(server, 'relay_buka', { token: link.token });
  if (!j) return 'putus';
  if (!j.isi.length) return 'mati';
  try {
    return { tugas: await bukaRapat(link.kunci, 'tugas', j.isi[0].tugas), sampai: Date.parse(j.isi[0].berlaku_sampai) };
  } catch {
    return 'rusak';
  }
}

/** 'terima', 'habis', 'penuh', atau 'putus'. */
export async function kirimHasil(server, link, pengirim, hasil) {
  const j = await minta(server, 'relay_kirim', { token: link.token, pengirim, hasil: await kunciRapat(link.kunci, 'hasil', hasil) });
  return j ? j.isi : 'putus';
}
