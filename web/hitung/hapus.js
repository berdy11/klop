// Hapus akun tanpa aplikasi (kebijakan/google_play.md PRV-6): masuk dengan kode email, lalu menghapus lewat fungsi yang sama dengan aplikasi.
import { SERVER } from './setelan.js';

const layar = document.getElementById('layar');
let email = '', akses = '';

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
  if (j.kode === 0) return 'Belum tersambung. Cek internetmu, lalu coba lagi.';
  if (j.kode === 429) return 'Terlalu sering mencoba. Tunggu beberapa menit, lalu coba lagi.';
  if (j.galat === 'otp_disabled') return 'Tidak ada akun Kloply dengan email ini.';
  if (j.galat === 'otp_expired') return 'Kodenya salah atau sudah tidak berlaku.';
  return 'Belum berhasil. Coba lagi sebentar lagi.';
}

/** Satu langkah: judul, isi, lalu tombol. [kirim] mengembalikan kalimat galat, atau null bila lanjut. */
function langkah({ judul, isi, tombol, bahaya, kirim, lain }) {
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
  layar.replaceChildren(j, borang);
  (borang.querySelector('input') ?? j).focus();
}

const isian = (nama, sifat) => h('label', null, nama, h('input', { class: 'isian', ...sifat }));

function mintaEmail() {
  akses = '';
  langkah({
    judul: 'Hapus akun Kloply', tombol: 'Kirim kode',
    isi: [
      h('p', null, 'Yang terhapus: emailmu dan semua salinan catatanmu di server Kloply. Tidak bisa dikembalikan.'),
      h('p', null, 'Yang tetap ada: catatan di HP yang masih memasang Kloply.'),
      isian('Email akunmu', { type: 'email', autocomplete: 'email', inputmode: 'email', value: email }),
    ],
    kirim: async b => {
      email = b.querySelector('input').value.trim();
      if (!/^\S+@\S+\.\S+$/.test(email)) return 'Tulis email lengkapnya, misalnya nama@contoh.com.';
      const j = await minta('/auth/v1/otp', { email, create_user: false });
      if (!j.beres) return sebab(j);
      mintaKode();
      return null;
    },
  });
}

function mintaKode() {
  langkah({
    judul: 'Tulis kodenya', tombol: 'Lanjut', lain: ['Ganti email', mintaEmail],
    isi: [h('p', null, `Kode 6 angka sudah dikirim ke ${email}. Kalau belum ada, cek folder spam.`), isian('Kode', { inputmode: 'numeric', autocomplete: 'one-time-code', maxlength: '12' })],
    kirim: async b => {
      const token = b.querySelector('input').value.replace(/\D/g, '');
      if (token.length !== 6) return 'Kodenya 6 angka.';
      const j = await minta('/auth/v1/verify', { type: 'email', email, token });
      if (!j.beres || !j.data.access_token) return sebab(j);
      akses = j.data.access_token;
      pastikan();
      return null;
    },
  });
}

function pastikan() {
  langkah({
    judul: `Hapus akun ${email}?`, tombol: 'Hapus akun', bahaya: true, lain: ['Batal', batal],
    isi: [h('p', null, 'Email dan semua catatanmu di server langsung terhapus dan tidak bisa dikembalikan.')],
    kirim: async () => {
      const j = await minta(SERVER.jalur + 'akun_hapus', {});
      if (!j.beres) return sebab(j);
      selesai('Akunmu sudah dihapus', 'Email dan semua catatanmu di server Kloply sudah tidak ada.');
      return null;
    },
  });
}

async function batal() {
  await minta('/auth/v1/logout?scope=local', {});
  selesai('Tidak jadi dihapus', 'Akun dan catatanmu tetap ada.');
}

function selesai(judul, isi) {
  akses = '';
  const j = h('h1', { tabindex: '-1' }, judul);
  layar.replaceChildren(j, h('p', null, isi));
  j.focus();
}

mintaEmail();
