// Undangan kepala cabang (aplikasi: Undangan.kt). Kodenya dibaca dari bagian setelah # dan hanya diteruskan ke aplikasi:
// halaman ini tidak menghubungi server mana pun dan tidak menyimpan apa pun.

// Nama tombolnya di aplikasi: kenal_undangan di strings.xml dan terjemahan_undangan_en.xml.
const TEKS = {
  id: {
    judul: 'Undangan cabang · Kloply', awal: 'Kamu diajak memegang satu cabang',
    isi: 'Buka undangannya di aplikasi Kloply. Kamu bisa melihat siapa yang mengajak sebelum menerimanya.',
    buka: 'Buka di Kloply', salin: 'Salin kode', disalin: 'Kode disalin', gagalSalin: 'Belum tersalin. Tahan kodenya untuk menyalin sendiri.',
    belum: 'Belum ada Kloply di HP ini?', belumIsi: 'Pasang Kloply, lalu buka link ini lagi. Atau salin kodenya, dan di layar pertama Kloply pilih “Punya undangan cabang?”.',
    kode: 'Kode undangan', batas: 'Berlaku 3 hari sejak dibuat, untuk satu orang. Jangan teruskan ke orang lain.',
    diam: 'Tidak terbuka? Kloply mungkin belum terpasang di HP ini.',
    lain: 'Kloply baru ada untuk HP Android. Buka link ini dari HP Android-mu.',
    rusak: 'Link undangannya terpotong', rusakIsi: 'Buka lagi dari pesan aslinya, atau minta pemilik usaha mengirim ulang.',
  },
  en: {
    judul: 'Branch invitation · Kloply', awal: 'You’re invited to run a branch',
    isi: 'Open the invitation in the Kloply app. You’ll see who invited you before you accept.',
    buka: 'Open in Kloply', salin: 'Copy code', disalin: 'Code copied', gagalSalin: 'Not copied. Press and hold the code to copy it yourself.',
    belum: 'Don’t have Kloply on this phone?', belumIsi: 'Install Kloply, then open this link again. Or copy the code and choose “Have a branch invitation?” on Kloply’s first screen.',
    kode: 'Invitation code', batas: 'Valid for 3 days from when it was made, for one person. Don’t forward it.',
    diam: 'Didn’t open? Kloply may not be installed on this phone.',
    lain: 'Kloply is only available for Android phones. Open this link on your Android phone.',
    rusak: 'This invitation link is cut off', rusakIsi: 'Open it again from the original message, or ask the business owner to resend it.',
  },
};
const bahasa = /^(id|in|ms|jv|su)\b/i.test(navigator.languages?.[0] ?? navigator.language) ? 'id' : 'en';
const t = TEKS[bahasa];
const layar = document.getElementById('layar');
const pesan = document.getElementById('pesan');

/** Semua teks dipasang sebagai teks, bukan HTML. */
function h(tag, sifat, ...anak) {
  const e = document.createElement(tag);
  for (const [k, v] of Object.entries(sifat ?? {})) k.startsWith('on') ? e.addEventListener(k.slice(2), v) : e.setAttribute(k, v);
  e.append(...anak);
  return e;
}

let jamPesan;
function kabari(teks) {
  clearTimeout(jamPesan);
  pesan.replaceChildren(h('div', null, h('span', null, teks)));
  jamPesan = setTimeout(() => pesan.replaceChildren(), 6000);
}

async function salin(kode) {
  try {
    await navigator.clipboard.writeText(kode);
    kabari(t.disalin);
  } catch {
    getSelection().selectAllChildren(document.getElementById('kode'));
    kabari(t.gagalSalin);
  }
}

/** Kalau aplikasinya terbuka, halaman ini tersembunyi sebelum waktunya habis. */
function tungguTerbuka() {
  const batal = new AbortController();
  const jam = setTimeout(() => { batal.abort(); kabari(t.diam); }, 2500); // [D]
  document.addEventListener('visibilitychange', () => { clearTimeout(jam); batal.abort(); }, { signal: batal.signal });
}

function tampilkan() {
  const kode = /^#([0-9a-f]{32})$/i.exec(location.hash)?.[1].toLowerCase();
  const android = /Android/i.test(navigator.userAgent);
  document.documentElement.lang = bahasa;
  document.title = t.judul;
  const judul = h('h1', { tabindex: '-1' }, kode ? t.awal : t.rusak);
  if (!kode) return layar.replaceChildren(h('div', { class: 'kosong' }, judul, h('p', { class: 'kecil' }, t.rusakIsi)));
  layar.replaceChildren(
    h('div', { class: 'undangan' },
      judul, h('p', null, android ? t.isi : t.lain),
      h('div', { class: 'info tumpuk' }, h('p', { class: 'ket' }, t.kode), h('p', { id: 'kode', class: 'kode' }, kode)),
      h('p', { class: 'kecil' }, t.batas),
      ...(android ? [h('h2', null, t.belum), h('p', { class: 'kecil' }, t.belumIsi)] : [])),
    h('div', { class: 'kaki' },
      ...(android ? [h('a', { class: 'tombol utama', href: `kloply://join/${kode}`, onclick: tungguTerbuka }, t.buka)] : []),
      h('button', { type: 'button', class: 'tombol', onclick: () => salin(kode) }, t.salin)),
  );
}

// Link kedua yang dibuka di halaman yang sama hanya mengganti bagian setelah #.
addEventListener('hashchange', tampilkan);
tampilkan();
