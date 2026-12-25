// Hapus akun tanpa aplikasi (kebijakan/google_play.md PRV-6): masuk dengan kode email, lalu menghapus lewat fungsi yang sama dengan aplikasi.
import { SERVER } from './setelan.js';

const layar = document.getElementById('layar');
let email = '', akses = '', kini;

// Bahasanya ditentukan bahasa.js. Email kodenya masih berbahasa Indonesia (server/email).
const TEKS = {
  id: {
    ganti: 'Read in English', judul: 'Hapus akun · Kloply', awal: 'Hapus akun Kloply', kirim: 'Kirim kode',
    terhapus: 'Yang terhapus: akun, usaha, dan semua catatannya di server Kloply, termasuk yang dicatat kepala cabang. Tidak bisa dikembalikan.',
    tetap: 'Yang tetap ada: catatan di HP yang masih memasang Kloply. Salinan email yang pernah kami kirim terhapus dari penyedia emailnya 30 hari setelah dikirim, dan catatan sambungan ke server paling lama 7 hari kemudian.',
    langganan: 'Kalau kamu berlangganan, hentikan dulu di Google Play. Menghapus akun tidak menghentikan tagihannya.',
    email: 'Email akunmu', emailKurang: 'Tulis email lengkapnya, misalnya nama@contoh.com.',
    bantuan: 'Tidak bisa membuka emailnya? Tulis ke ', privasi: 'Kebijakan privasi',
    kodeJudul: 'Tulis kodenya', lanjut: 'Lanjut', gantiEmail: 'Ganti email', kode: 'Kode', kodeKurang: 'Kodenya 6 angka.',
    kodeKe: e => `Kode 6 angka sudah dikirim ke ${e}. Kalau belum ada, cek folder spam.`,
    yakin: e => `Hapus akun ${e}?`, hapus: 'Hapus akun', batal: 'Batal',
    akibat: 'Akun, usaha, dan semua catatanmu di server langsung terhapus dan tidak bisa dikembalikan.',
    sudah: 'Akunmu sudah dihapus', sudahIsi: 'Akun dan semua catatanmu di server Kloply sudah tidak ada.',
    tidakJadi: 'Tidak jadi dihapus', tidakJadiIsi: 'Akun dan catatanmu tetap ada.',
    putus: 'Belum tersambung. Cek internetmu, lalu coba lagi.', sering: 'Terlalu sering mencoba. Tunggu beberapa menit, lalu coba lagi.',
    tanpaAkun: 'Tidak ada akun Kloply dengan email ini.', kodeSalah: 'Kodenya salah atau sudah tidak berlaku.', gagal: 'Belum berhasil. Coba lagi sebentar lagi.',
  },
  en: {
    ganti: 'Baca dalam bahasa Indonesia', judul: 'Delete account · Kloply', awal: 'Delete your Kloply account', kirim: 'Send code',
    terhapus: 'What’s deleted: your account, business, and all its records on Kloply’s server, including what branch heads recorded. This can’t be undone.',
    tetap: 'What stays: records on phones that still have Kloply installed. Copies of emails we sent are deleted at our email provider 30 days after sending, and server connection logs within 7 days.',
    langganan: 'If you have a subscription, cancel it in Google Play first. Deleting your account doesn’t stop the charges.',
    email: 'Your account email', emailKurang: 'Enter the full email address, for example name@example.com.',
    bantuan: 'Can’t open that inbox? Write to ', privasi: 'Privacy policy',
    kodeJudul: 'Enter the code', lanjut: 'Continue', gantiEmail: 'Change email', kode: 'Code', kodeKurang: 'The code has 6 digits.',
    kodeKe: e => `We sent a 6-digit code to ${e}. The email is in Indonesian. If it isn’t there, check your spam folder.`,
    yakin: e => `Delete the account ${e}?`, hapus: 'Delete account', batal: 'Cancel',
    akibat: 'Your account, business, and all your records on the server are deleted right away and can’t be recovered.',
    sudah: 'Your account is deleted', sudahIsi: 'Your account and all your records are gone from Kloply’s server.',
    tidakJadi: 'Nothing was deleted', tidakJadiIsi: 'Your account and records are still there.',
    putus: 'Not connected. Check your internet, then try again.', sering: 'Too many attempts. Wait a few minutes, then try again.',
    tanpaAkun: 'There’s no Kloply account with this email.', kodeSalah: 'The code is wrong or has expired.', gagal: 'That didn’t work. Try again in a moment.',
  },
};
const inggris = () => document.documentElement.lang === 'en';
const t = () => TEKS[inggris() ? 'en' : 'id'];
const pindahBahasa = () => h('a', { class: 'ganti', href: inggris() ? '#id' : '#en', lang: inggris() ? 'id' : 'en' }, t().ganti);

/** Langkah yang sedang tampil, supaya bisa ditulis ulang saat bahasanya diganti. */
function tampilkan(langkahnya) {
  kini = langkahnya;
  document.title = t().judul;
  langkahnya();
}
addEventListener('hashchange', () => {
  // Yang sudah diketik dibawa ke bahasa yang baru.
  const lama = layar.querySelector('input')?.value;
  tampilkan(kini);
  const baru = layar.querySelector('input');
  if (baru && lama) baru.value = lama;
});

/** Semua teks dipasang sebagai teks, bukan HTML. */
function h(tag, sifat, ...anak) {
  const e = document.createElement(tag);
  for (const [k, v] of Object.entries(sifat ?? {})) k.startsWith('on') ? e.addEventListener(k.slice(2), v) : e.setAttribute(k, v);
  e.append(...anak);
  return e;
}

async function minta(jalur, isi) {
  try {
    const j = await fetch(SERVER.alamat + jalur, {
      method: 'POST', headers: { apikey: SERVER.kunci, 'Content-Type': 'application/json', ...(akses && { Authorization: `Bearer ${akses}` }) },
      body: JSON.stringify(isi), signal: AbortSignal.timeout(20_000),
    });
    const teks = await j.text();
    let data = {};
    try { data = JSON.parse(teks) ?? {}; } catch { /* fungsi tanpa hasil membalas kosong */ }
    return { beres: j.ok, kode: j.status, galat: data.error_code ?? data.code ?? '', data };
  } catch {
    return { beres: false, kode: 0, galat: '', data: {} };
  }
}

function sebab(j) {
  if (j.kode === 0) return t().putus;
  if (j.kode === 429) return t().sering;
  if (j.galat === 'otp_disabled') return t().tanpaAkun;
  if (j.galat === 'otp_expired') return t().kodeSalah;
  return t().gagal;
}

/** Satu langkah: judul, isi, lalu tombol. [kirim] mengembalikan kalimat galat, atau null bila lanjut. */
function langkah({ judul, isi, tombol, bahaya, kirim, lain, kaki = [] }) {
  const galat = h('p', { class: 'kecil awas', role: 'alert' });
  const utama = h('button', { type: 'submit', class: 'tombol ' + (bahaya ? 'bahaya' : 'utama') }, tombol);
  const borang = h('form', { novalidate: '', onsubmit: async e => {
    e.preventDefault();
    if (utama.disabled) return;
    galat.textContent = '';
    utama.disabled = true;
    const salah = await kirim(borang);
    utama.disabled = false;
    if (salah) galat.textContent = salah;
  } }, ...isi, galat, utama, ...(lain ? [h('button', { type: 'button', class: 'tombol', onclick: lain[1] }, lain[0])] : []));
  const j = h('h1', { tabindex: '-1' }, judul);
  layar.replaceChildren(pindahBahasa(), j, borang, ...kaki);
  // Tanpa menggulir: keterangan apa yang terhapus tetap terbaca dulu.
  (borang.querySelector('input') ?? j).focus({ preventScroll: true });
}

const isian = (nama, sifat) => h('label', null, nama, h('input', { class: 'isian', ...sifat }));

function mintaEmail() {
  akses = '';
  const kontak = document.body.dataset.kontak;
  langkah({
    judul: t().awal, tombol: t().kirim,
    isi: [
      h('p', null, t().terhapus),
      h('p', null, t().tetap),
      h('p', null, t().langganan),
      isian(t().email, { type: 'email', autocomplete: 'email', inputmode: 'email', value: email }),
    ],
    kaki: [
      h('p', { class: 'kecil' }, t().bantuan, h('a', { href: `mailto:${kontak}` }, kontak)),
      h('p', { class: 'kecil' }, h('a', { href: `privacy#${document.documentElement.lang}` }, t().privasi)),
    ],
    kirim: async b => {
      email = b.querySelector('input').value.trim();
      if (!/^\S+@\S+\.\S+$/.test(email)) return t().emailKurang;
      const j = await minta('/auth/v1/otp', { email, create_user: false });
      if (!j.beres) return sebab(j);
      tampilkan(mintaKode);
      return null;
    },
  });
}

function mintaKode() {
  langkah({
    judul: t().kodeJudul, tombol: t().lanjut, lain: [t().gantiEmail, () => tampilkan(mintaEmail)],
    isi: [h('p', null, t().kodeKe(email)), isian(t().kode, { inputmode: 'numeric', autocomplete: 'one-time-code', maxlength: '12' })],
    kirim: async b => {
      const token = b.querySelector('input').value.replace(/\D/g, '');
      if (token.length !== 6) return t().kodeKurang;
      const j = await minta('/auth/v1/verify', { type: 'email', email, token });
      if (!j.beres || !j.data.access_token) return sebab(j);
      akses = j.data.access_token;
      tampilkan(pastikan);
      return null;
    },
  });
}

function pastikan() {
  langkah({
    judul: t().yakin(email), tombol: t().hapus, bahaya: true, lain: [t().batal, batal],
    isi: [h('p', null, t().akibat)],
    kirim: async () => {
      const j = await minta(SERVER.jalur + 'akun_hapus', {});
      if (!j.beres) return sebab(j);
      tampilkan(() => selesai(t().sudah, t().sudahIsi));
      return null;
    },
  });
}

async function batal() {
  await minta('/auth/v1/logout?scope=local', {});
  tampilkan(() => selesai(t().tidakJadi, t().tidakJadiIsi));
}

function selesai(judul, isi) {
  akses = '';
  const j = h('h1', { tabindex: '-1' }, judul);
  layar.replaceChildren(pindahBahasa(), j, h('p', null, isi));
  j.focus();
}

tampilkan(mintaEmail);
