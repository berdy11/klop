// Aturan angka dan waktu yang sama dengan aplikasi (aplikasi/mesin: Hitungan.kt, Format.kt, Waktu.kt).

const RIBUAN = /^[1-9]\d{0,2}(\.\d{3})+(,\d+)?$/;
const ANGKA = /^(\d+([.,]\d*)?|[.,]\d+)$/;
export const duaDesimal = x => Math.round((x + Number.EPSILON) * 100) / 100;

/** "1.500" seribu lima ratus; "1.5" dan "1,5" satu setengah. Null bila kosong atau bukan angka. */
export function bacaAngka(teks) {
  const t = teks.replace(/\s/g, '');
  const b = RIBUAN.test(t) ? t.replaceAll('.', '').replace(',', '.') : ANGKA.test(t) ? t.replace(',', '.') : null;
  const x = b === null ? NaN : Number(b);
  return Number.isFinite(x) ? duaDesimal(x) : null;
}

export function angka(x) {
  const [utuh, sisa] = String(duaDesimal(x)).split('.');
  return utuh.replace(/\B(?=(\d{3})+$)/g, '.') + (sisa ? ',' + sisa : '');
}

/** 2,25 menjadi ['2', '¼']; 1,3 menjadi ['1,3', null]. */
export function pecahan(x) {
  const s = { 25: '¼', 50: '½', 75: '¾' }[Math.round((x % 1) * 100)];
  return s ? [angka(Math.floor(x)), s] : [angka(x), null];
}

/** Sekitar 7 menit untuk 15 bahan (perkiraan) [D], sama dengan di aplikasi. */
export const menit = n => Math.max(1, Math.ceil(n * 7 / 15));

const HARI = ['Min', 'Sen', 'Sel', 'Rab', 'Kam', 'Jum', 'Sab'];
const BULAN = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];
const dua = n => String(n).padStart(2, '0');

export function jam(ms) {
  const t = new Date(ms), m = -t.getTimezoneOffset();
  const zona = { 420: 'WIB', 480: 'WITA', 540: 'WIT' }[m] ?? 'GMT' + (m < 0 ? '−' : '+') + Math.floor(Math.abs(m) / 60) + (m % 60 ? '.' + dua(Math.abs(m) % 60) : '');
  return `${dua(t.getHours())}.${dua(t.getMinutes())}\u00A0${zona}`;
}

export function waktu(ms) {
  const t = new Date(ms);
  return `${HARI[t.getDay()]} ${t.getDate()}\u00A0${BULAN[t.getMonth()]}, ${jam(ms)}`;
}
