// Aturan angka dan waktu yang sama dengan aplikasi (aplikasi/mesin: Hitungan.kt, Format.kt, Waktu.kt).
// Bila pecahannya memakai titik, koma dan titiknya bertukar: "1,500" seribu lima ratus dan "1.500" satu setengah.
import { bahasa, desimal, isi } from './bahasa-hitung.js';

const RIBUAN = /^[1-9]\d{0,2}(\.\d{3})+(,\d+)?$/;
const RIBUAN_EN = /^[1-9]\d{0,2}(,\d{3})+(\.\d+)?$/;
const ANGKA = /^(\d+([.,]\d*)?|[.,]\d+)$/;
export const duaDesimal = x => Math.round((x + Number.EPSILON) * 100) / 100;

/** "1.500" seribu lima ratus; "1.5" dan "1,5" satu setengah. Null bila kosong atau bukan angka. */
export function bacaAngka(teks) {
  const titik = desimal === '.';
  const t = teks.replace(/\s/g, '').replace(/[\u0660-\u0669\u06F0-\u06F9\u0E50-\u0E59]/g, c => String((c.charCodeAt(0) - (c > '\u0E00' ? 0x0E50 : c > '\u06EF' ? 0x06F0 : 0x0660)) % 10));
  const b = titik && RIBUAN_EN.test(t) ? t.replaceAll(',', '') : !titik && RIBUAN.test(t) ? t.replaceAll('.', '').replace(',', '.') : ANGKA.test(t) ? t.replace(',', '.') : null;
  const x = b === null ? NaN : Number(b);
  return Number.isFinite(x) ? duaDesimal(x) : null;
}

export function angka(x) {
  const [utuh, sisa] = String(duaDesimal(x)).split('.');
  return utuh.replace(/\B(?=(\d{3})+$)/g, desimal === '.' ? ',' : '.') + (sisa ? desimal + sisa : '');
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
const HARI_EN = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'];
const BULAN_EN = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];
const dua = n => String(n).padStart(2, '0');

export function jam(ms) {
  const t = new Date(ms), m = -t.getTimezoneOffset();
  const zona = { 420: 'WIB', 480: 'WITA', 540: 'WIT' }[m] ?? 'GMT' + (m < 0 ? '−' : '+') + Math.floor(Math.abs(m) / 60) + (m % 60 ? (bahasa === 'id' ? '.' : ':') + dua(Math.abs(m) % 60) : '');
  const g = t.getHours(), menit = dua(t.getMinutes());
  if (bahasa !== 'id' && (isi?.jam12 ?? true)) {
    const j = `${(g + 11) % 12 + 1}:${menit}`, s = (isi?.siang ?? ['AM', 'PM'])[g < 12 ? 0 : 1];
    return `${isi?.siangDulu ? `${s}\u00A0${j}` : `${j}\u00A0${s}`}\u00A0${zona}`;
  }
  if (isi) return `${isi.dua ? dua(g) : g}:${menit}\u00A0${isi.buntut ? isi.buntut + '\u00A0' : ''}${zona}`;
  return `${dua(t.getHours())}.${dua(t.getMinutes())}\u00A0${zona}`;
}

export function waktu(ms) {
  const t = new Date(ms);
  if (isi) {
    const b = isi.bulan[t.getMonth()], d = t.getDate();
    return isi.waktu.replace(/\{d\}(.*)\{b\}/, (_, x) => `${d}${x.replaceAll(' ', '\u00A0')}${b}`).replace('{h}', isi.hari[t.getDay()]).replace('{j}', jam(ms));
  }
  if (bahasa === 'en') return `${HARI_EN[t.getDay()]} ${BULAN_EN[t.getMonth()]}\u00A0${t.getDate()}, ${jam(ms)}`;
  return `${HARI[t.getDay()]} ${t.getDate()}\u00A0${BULAN[t.getMonth()]}, ${jam(ms)}`;
}
