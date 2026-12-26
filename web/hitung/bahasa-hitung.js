// Bahasa halaman ini mengikuti aplikasi yang membuat linknya, bukan alamatnya. Sebelum isi linknya terbaca, dipakai bahasa browsernya.

/** Dibaca langsung oleh angka.js dan kata(). */
export let inggris = false;

export function pakaiBahasa(b) {
  inggris = b === 'en';
}

export const bahasaBrowser = () => /^(id|in)\b/i.test(navigator.language ?? '') ? 'id' : 'en';

export const kata = (id, en) => inggris ? en : id;

/** Satuan dikirim sebagai kode berbahasa Indonesia; yang diterjemahkan hanya tampilannya. Sama dengan aplikasi/mesin: Bahasa.kt. */
const SATUAN_EN = {
  gram: ['g', 'g'], ml: ['ml', 'ml'], kg: ['kg', 'kg'], liter: ['L', 'L'],
  pak: ['pack', 'packs'], botol: ['bottle', 'bottles'], kotak: ['carton', 'cartons'], butir: ['pc', 'pcs'],
  potong: ['piece', 'pieces'], lembar: ['sheet', 'sheets'], ikat: ['bunch', 'bunches'], set: ['set', 'sets'],
  bak: ['tub', 'tubs'], kaleng: ['can', 'cans'], porsi: ['serving', 'servings'],
  bahan: ['ingredient', 'ingredients'], 'sendok teh': ['teaspoon', 'teaspoons'], 'sendok makan': ['tablespoon', 'tablespoons'],
  centong: ['ladle', 'ladles'], gelas: ['cup', 'cups'],
};

/** Satuan buatan sendiri tampil seperti yang ditulis pemiliknya. */
export const satuan = (kode, banyak = 2) => inggris && Object.hasOwn(SATUAN_EN, kode) ? SATUAN_EN[kode][banyak === 1 ? 0 : 1] : kode;
