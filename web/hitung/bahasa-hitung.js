// Bahasa halaman ini mengikuti aplikasi yang membuat linknya, bukan alamatnya. Sebelum isi linknya terbaca, dipakai bahasa browsernya.
// Indonesia dan Inggris ada di hitung.js; bahasa lain di teks-<kode>.js, dan hanya yang dipakai yang diunduh.

export const LAIN = ['es', 'pt', 'ms', 'vi', 'th', 'tr', 'ar'];

/** Kode bahasa yang sedang dipakai. */
export let bahasa = 'id';
/** Isi teks-<kode>.js; null untuk Indonesia dan Inggris. */
export let isi = null;
/** "," atau "." di depan pecahan. */
export let desimal = ',';

/** [tanda]: pemisah pecahan dari aplikasi pemiliknya, karena menurut negara dan bukan bahasa. Tanpa itu, kebiasaan bahasanya. */
export async function pakaiBahasa(b, tanda) {
  let baru = null;
  if (LAIN.includes(b)) {
    // Berkasnya gagal diunduh: lebih baik Inggris daripada halaman kosong.
    try { baru = (await import(`./teks-${b}.js`)).default; } catch { b = 'en'; }
  } else if (b !== 'id') b = 'en';
  bahasa = b;
  isi = baru;
  desimal = tanda === ',' || tanda === '.' ? tanda : baru?.desimal ?? (b === 'id' ? ',' : '.');
}

/** Bahasa negara, untuk yang bahasanya belum ada. Sama dengan BAHASA_NEGARA di PilihBahasa.kt. */
const NEGARA = Object.fromEntries(Object.entries({
  id: 'id', es: 'es mx ar bo cl co cr cu do ec gq gt hn ni pa pe pr py sv uy ve', pt: 'br pt ao cv gw mz st', ms: 'my bn', vi: 'vn', th: 'th', tr: 'tr',
  ar: 'ae bh dj dz eg iq jo kw lb ly ma mr om ps qa sa sd sy tn ye',
}).flatMap(([b, n]) => n.split(' ').map(x => [x, b])));

/** Sama dengan aplikasi/mesin: PilihBahasa.kt, tanpa kerabat bahasanya. Browser tidak tahu kartu SIM-nya, jadi negaranya dari wilayah HP. */
export function bahasaDari(daftar) {
  for (const x of daftar) {
    const [kode, ...sisa] = String(x).toLowerCase().split('-');
    if (kode === 'in' || kode === 'id' || kode === 'jv' || kode === 'su') return 'id';
    if (kode === 'en' || LAIN.includes(kode)) return kode;
    if (sisa.includes('id')) return 'id';
  }
  for (const x of daftar) {
    const wilayah = String(x).toLowerCase().split('-').slice(1).find(s => Object.hasOwn(NEGARA, s));
    if (wilayah) return NEGARA[wilayah];
  }
  return 'en';
}
export const bahasaBrowser = () => bahasaDari(navigator.languages?.length ? navigator.languages : [navigator.language ?? '']);

/** Isian di kalimat Arab dibungkus, supaya nama berhuruf Latin tidak mengacak urutannya (Unicode TR9). */
const isian = x => bahasa === 'ar' ? `\u2068${x}\u2069` : x;

/** [en] juga kunci untuk bahasa lain; {nama} di dalamnya diisi dari [nilai]. */
export const kata = (id, en, nilai = {}) => bahasa === 'id' ? id
  : (isi?.teks[en] ?? en).replace(/\{(\w+)\}/g, (_, k) => isian(nilai[k]));

/** Satuan dikirim sebagai kode berbahasa Indonesia; yang diterjemahkan hanya tampilannya. Sama dengan aplikasi/mesin: Bahasa.kt. */
const SATUAN_EN = {
  gram: ['g', 'g'], ml: ['ml', 'ml'], kg: ['kg', 'kg'], liter: ['L', 'L'],
  pak: ['pack', 'packs'], botol: ['bottle', 'bottles'], kotak: ['carton', 'cartons'], butir: ['pc', 'pcs'], buah: ['pc', 'pcs'],
  potong: ['piece', 'pieces'], lembar: ['sheet', 'sheets'], ikat: ['bunch', 'bunches'], set: ['set', 'sets'],
  bak: ['tub', 'tubs'], kaleng: ['can', 'cans'], porsi: ['serving', 'servings'],
  bahan: ['ingredient', 'ingredients'], 'sendok teh': ['teaspoon', 'teaspoons'], 'sendok makan': ['tablespoon', 'tablespoons'],
  centong: ['ladle', 'ladles'], gelas: ['cup', 'cups'],
};

/** Urutan bentuk di daftar satuan, sama dengan `bentuk` di Bahasa.kt. */
function bentuk(x) {
  if (bahasa === 'pt') return x < 2 ? 0 : 1;
  if (bahasa === 'ar') return x % 1 ? 0 : x % 100 >= 3 && x % 100 <= 10 ? 1 : x % 100 >= 11 ? 2 : 0;
  return x === 1 ? 0 : 1;
}

/** Satuan buatan sendiri tampil seperti yang ditulis pemiliknya. */
export function satuan(kode, banyak = 2) {
  const daftar = bahasa === 'en' ? SATUAN_EN : isi?.satuan;
  if (!daftar || !Object.hasOwn(daftar, kode)) return kode;
  return daftar[kode][bentuk(banyak)] ?? daftar[kode][0];
}
