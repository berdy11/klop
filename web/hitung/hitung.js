import { SERVER } from './setelan.js';
import { acak, bacaLink, bukaTugas, kirimHasil } from './relay.js';
import { angka, bacaAngka, duaDesimal, jam, menit, pecahan, waktu } from './angka.js';

const JAM = 3600_000;
const COBA_LAGI = 15_000; // [D]
const layar = document.getElementById('layar');
const lembar = document.getElementById('lembar');
const link = bacaLink(location.hash);
const tempat = link && 'hitung:' + link.token;

/** Yang tersimpan di HP ini: { tugas, sampai, pengirim, nama, isi, ubah, terkirim, antre }. Kunci sandinya tidak ikut disimpan. */
let S = null;
let posisi = 0;
let membetulkan = false;
let mengirim = false;
/** Yang sudah terkirim sedang dibetulkan; selain itu, daftar yang sudah dikirim tidak dibuka lagi lewat tombol kembali. */
let memperbaiki = false;

// ---------- Alat kecil ----------

/** Semua teks dipasang sebagai teks, bukan HTML: nama bahan dari luar tidak bisa menjadi kode. */
function h(tag, sifat, ...anak) {
  const e = document.createElement(tag);
  for (const [k, v] of Object.entries(sifat ?? {})) {
    if (v === null || v === undefined || v === false) continue;
    if (k.startsWith('on')) e.addEventListener(k.slice(2), v);
    else e.setAttribute(k, v === true ? '' : v);
  }
  e.append(...anak.flat().filter(x => x !== null && x !== undefined));
  return e;
}

const JALUR = {
  tutup: 'M6 6l12 12M18 6L6 18', kembali: 'M19 12H5M11 6l-6 6 6 6', bawah: 'M6 9l6 6 6-6', kanan: 'M9 6l6 6-6 6',
  tambah: 'M12 5v14M5 12h14', kurang: 'M5 12h14', centang: 'M5 12.5l4.5 4.5L19 7.5', jeda: 'M12 7v5l3 2M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18',
};
function ikon(nama, kelas) {
  const s = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
  s.setAttribute('viewBox', '0 0 24 24');
  s.setAttribute('aria-hidden', 'true');
  if (kelas) s.setAttribute('class', kelas);
  const p = document.createElementNS('http://www.w3.org/2000/svg', 'path');
  p.setAttribute('d', JALUR[nama]);
  s.append(p);
  return s;
}

const tombol = (teks, aksi, utama) => h('button', { type: 'button', class: 'tombol' + (utama ? ' utama' : ''), onclick: aksi }, teks);
const kemasan = b => b.isi ? `${b.kemasan} ${b.isi}`.replaceAll(' ', '\u00A0') : b.kemasan;
const sebut = (x, b) => `${angka(x)}\u00A0${b.kemasan}`;
const terisi = () => S.isi.filter(x => x !== null).length;

function simpan() {
  try {
    localStorage.setItem(tempat, JSON.stringify(S));
  } catch {
    // Mode samaran atau penyimpanan penuh: hitungan tetap jalan selama halamannya terbuka.
  }
}

function baca() {
  try {
    const kini = Date.now();
    for (const k of Object.keys(localStorage)) {
      // Dua belas jam setelah linknya habis tidak ada lagi yang bisa dikirim.
      if (k.startsWith('hitung:') && !(JSON.parse(localStorage.getItem(k)).sampai + 12 * JAM > kini)) localStorage.removeItem(k);
    }
    return JSON.parse(localStorage.getItem(tempat));
  } catch {
    return null;
  }
}

let jamPesan;
function kabari(teks, aksi) {
  const wadah = document.getElementById('pesan');
  clearTimeout(jamPesan);
  wadah.replaceChildren(h('div', null, h('span', null, teks), aksi && h('button', { type: 'button', onclick: () => { wadah.replaceChildren(); aksi(); } }, 'Urungkan')));
  jamPesan = setTimeout(() => wadah.replaceChildren(), aksi ? 10_000 : 4000);
}

function bukaLembar(judul, ket, ...isi) {
  lembar.replaceChildren(
    h('div', { class: 'kepala' },
      h('div', null, h('h2', { id: 'lembarJudul' }, judul), ket && h('p', { class: 'kecil' }, ket)),
      h('button', { type: 'button', class: 'ikon', 'aria-label': 'Tutup', onclick: () => lembar.close() }, ikon('tutup'))),
    h('div', { class: 'isi-lembar' }, ...isi));
  lembar.showModal();
}
lembar.addEventListener('click', e => { if (e.target === lembar) lembar.close(); });

// ---------- Papan ketik ----------

const PERKIRAAN = .5; // [D] bagian layar yang tertutup papan ketik, bila browsernya tidak memberi tahu
const akar = document.documentElement;
const pandang = window.visualViewport;
let papan = 0, penuh = 0, lebar = 0, duga = false, jamDuga;

const diketik = () => document.activeElement?.matches('input') ? document.activeElement : null;

/**
 * Chrome Android mengecilkan halamannya, Safari iPhone hanya mengecilkan bidang pandangnya,
 * dan browser di dalam aplikasi lain bisa menutup halaman tanpa memberi tahu. Sumbernya di server/relay/README.md.
 */
function ukurPapan() {
  if (pandang?.scale > 1.01) return; // Halamannya sedang dibesarkan dengan dua jari.
  const tinggi = akar.clientHeight, tampak = pandang?.height ?? innerHeight;
  if (akar.clientWidth !== lebar) { lebar = akar.clientWidth; penuh = 0; }
  penuh = Math.max(penuh, tampak);
  const terbuka = penuh - tampak > 100; // [D] lebih dari bilah alamat yang muncul dan hilang
  if (terbuka || !diketik()) duga = false;
  papan = terbuka ? Math.max(0, Math.round(tinggi - (pandang?.offsetTop ?? 0) - tampak)) : duga ? Math.round(tinggi * PERKIRAAN) : 0;
  akar.style.setProperty('--papan', `${papan}px`);
  akar.classList.toggle('duga', duga);
  if (!terbuka && !duga) akar.classList.remove('sempit');
}

/** Isian yang sedang diketik berhenti 32 piksel di atas papan ketik atau tombol bawah (desain/00_aturan_tertinggi_uiux.md butir 72 dan 88). */
function perlihatkan() {
  const e = diketik();
  if (!e) return;
  if (lembar.open) { e.scrollIntoView({ block: 'nearest' }); return; }
  const kaki = layar.querySelector('.kaki'), kotak = (e.closest('.jumlah') ?? e).getBoundingClientRect();
  const dasar = akar.clientHeight - papan;
  const sempit = dasar - kaki.offsetHeight < kotak.height + 48;
  akar.classList.toggle('sempit', sempit);
  // Pudaran di atas tombol setinggi 24, jadi 8 lagi menjadi 32.
  const lebih = kotak.bottom - Math.min(dasar - 32, sempit ? Infinity : kaki.getBoundingClientRect().top - 8);
  if (lebih > 0) scrollBy(0, lebih);
}

function papanBerubah() {
  ukurPapan();
  perlihatkan();
}
ukurPapan();
(pandang ?? window).addEventListener('resize', papanBerubah);
pandang?.addEventListener('scroll', ukurPapan);
document.addEventListener('focusin', () => {
  if (!diketik()) return;
  clearTimeout(jamDuga);
  perlihatkan();
  // Papan ketik yang memberi tahu sudah terbuka sebelum ini; sisanya diperkirakan.
  jamDuga = setTimeout(() => { duga = matchMedia('(pointer: coarse)').matches; papanBerubah(); }, 700);
});
// Ditunda, supaya tombol yang sedang diketuk tidak bergeser sebelum jarinya diangkat.
document.addEventListener('focusout', () => { clearTimeout(jamDuga); jamDuga = setTimeout(ukurPapan, 300); });

// ---------- Perpindahan layar ----------

const LAYAR = { mulai: layarMulai, isi: layarIsi, kirim: layarKirim, selesai: layarSelesai };
let kini = '';

function tampil(nama) {
  kini = nama;
  if (lembar.open) lembar.close();
  document.getElementById('pesan').replaceChildren();
  layar.replaceChildren(...[LAYAR[nama]()].flat());
  ukurPapan();
  scrollTo(0, 0);
  layar.querySelector('h1')?.focus({ preventScroll: true });
}

/** Tombol kembali di HP memundurkan layar, bukan menutup halamannya. */
function ke(nama, ganti) {
  history[ganti ? 'replaceState' : 'pushState']({ nama }, '');
  tampil(nama);
}
addEventListener('popstate', e => {
  if (!S) return;
  const tuju = e.state?.nama ?? 'mulai';
  membetulkan = false;
  if (tuju === 'mulai' || tuju === 'selesai') memperbaiki = false;
  tampil(S.antre || (S.terkirim && !memperbaiki && tuju !== 'mulai') ? 'selesai' : tuju);
});

function sampaikan(judul, ket, ...tombolnya) {
  layar.replaceChildren(
    h('div', { class: 'kosong' }, h('h1', { tabindex: -1 }, judul), h('p', { class: 'kecil' }, ket)),
    h('div', { class: 'kaki' }, ...tombolnya));
}

const mintaBaru = () => h('a', {
  class: 'tombol utama', rel: 'noreferrer', href: 'https://wa.me/?text=' + encodeURIComponent('Halo, link hitung stoknya sudah tidak berlaku. Boleh kirim link yang baru?'),
}, 'Minta link baru lewat WA');

// ---------- Mulai ----------

async function mulai() {
  if (!link) {
    sampaikan('Link ini tidak lengkap', 'Buka lagi pesan WhatsApp-nya, lalu ketuk linknya langsung. Kalau tetap begini, minta link yang baru, ya.', mintaBaru());
    return;
  }
  S = baca();
  if (S) {
    ke(S.antre ? 'selesai' : 'mulai', true);
    if (S.antre) coba();
    return;
  }
  layar.replaceChildren(h('div', { class: 'kosong' }, h('p', { class: 'kecil' }, 'Membuka daftar bahan…')));
  const j = await bukaTugas(SERVER, link);
  if (j === 'putus') {
    sampaikan('Belum tersambung', 'Link ini perlu dibuka sekali saat ada sinyal. Setelah itu kamu bisa menghitung tanpa internet.', tombol('Coba lagi', mulai, true));
    addEventListener('online', mulai, { once: true });
  } else if (j === 'mati') {
    sampaikan('Link ini sudah tidak berlaku', 'Link hitung berlaku 12 jam. Bisa juga hitungannya sudah diterima, atau linknya dibatalkan. Kalau masih perlu menghitung, minta link yang baru, ya.', mintaBaru());
  } else if (j === 'rusak') {
    sampaikan('Link ini tidak lengkap', 'Buka lagi pesan WhatsApp-nya, lalu ketuk linknya langsung. Kalau tetap begini, minta link yang baru, ya.', mintaBaru());
  } else {
    S = { ...j, pengirim: acak(), nama: '', isi: j.tugas.bahan.map(() => null), ubah: 0, terkirim: 0, antre: false };
    simpan();
    ke('mulai', true);
  }
}

function layarMulai() {
  const n = S.isi.length, k = terisi();
  const [judul, ket, aksi] = S.terkirim
    ? [`Sudah terkirim jam ${jam(S.terkirim)}`, 'Ada yang salah? Betulkan angkanya, lalu kirim lagi. Pemilik melihat yang terbaru.', 'Kirim perbaikan']
    : k ? [`${k} dari ${n} bahan sudah diisi`, 'Isianmu masih tersimpan di HP ini. Tinggal lanjutkan.', 'Lanjutkan hitungan']
      : [`Yuk, hitung ${n} bahan`, `Cuma sekitar ${menit(n)} menit. Hitung yang ada di rak dan kulkas, termasuk kemasan yang sudah dibuka. Setelah halaman ini terbuka, kamu bisa menghitung tanpa sinyal.`, 'Mulai hitung'];
  return [
    h('p', { class: 'info ket' }, `Tanpa akun dan tanpa aplikasi · berlaku sampai ${waktu(S.sampai)}`),
    h('div', { class: 'tumpuk' },
      h('p', { class: 'ket atas24' }, S.tugas.usaha ? `${S.tugas.usaha} mengajakmu menghitung stok` : 'Kamu diajak menghitung stok'),
      h('h1', { tabindex: -1 }, judul), h('p', { class: 'kecil' }, ket)),
    h('div', { class: 'atas24' },
      h('label', { for: 'nama' }, 'Nama panggilanmu (boleh dikosongkan)'),
      h('input', {
        id: 'nama', class: 'isian', value: S.nama, placeholder: 'Contoh: Rina', maxlength: 30, autocomplete: 'nickname', autocorrect: 'off', spellcheck: 'false', enterkeyhint: 'done',
        oninput: e => { S.nama = e.target.value; simpan(); }, onkeydown: e => { if (e.key === 'Enter') e.target.blur(); },
      }),
      h('p', { class: 'ket atas8' }, 'Hanya nama panggilan yang disimpan, dan bisa dihapus pemilik kapan saja.')),
    h('p', { class: 'kecil atas24' }, 'Hasilnya dilihat per bahan, bukan per orang. Selisih adalah petunjuk untuk diperiksa, bukan bukti untuk memotong gaji.'),
    h('div', { class: 'kaki' }, tombol(aksi, () => {
      if (S.terkirim) return betulkan();
      const kosong = S.isi.indexOf(null);
      posisi = kosong < 0 ? S.isi.length - 1 : kosong;
      ke(kosong < 0 ? 'kirim' : 'isi');
    }, true)),
  ];
}

// ---------- Mengisi satu bahan ----------

function layarIsi() {
  const bahan = S.tugas.bahan;
  const akhir = () => posisi === bahan.length - 1;
  const nomor = h('span', { class: 'angka' }), rak = h('span', { class: 'ket' }), maju = h('progress', { max: bahan.length, 'aria-hidden': 'true' });
  const judul = h('h1', { class: 'nama', tabindex: -1 }), dalam = h('p', { class: 'kecil atas4' });
  const petunjuk = h('p', { class: 'kecil tengah petunjuk', 'aria-live': 'polite' });
  const utuh = h('b'), sisa = h('span', { class: 'angka' }), satuan = h('span', { class: 'kecil' });
  const isian = h('input', { type: 'text', inputmode: 'decimal', autocomplete: 'off' });
  const kotak = h('label', { class: 'jumlah' }, h('span', { class: 'tampil', 'aria-hidden': 'true' }, utuh, sisa, satuan), isian);
  const kurang = h('button', { type: 'button', class: 'bulat', 'aria-label': 'Kurangi satu' }, ikon('kurang'));
  const tambah = h('button', { type: 'button', class: 'bulat', 'aria-label': 'Tambah satu' }, ikon('tambah'));
  const mundur = tombol('Sebelumnya', () => pindah(posisi - 1));
  const lanjut = tombol('', maju_, true);
  let catatan = null, salah = false, ketukan = 0, ditahan = false;

  function atur(x, ketik) {
    S.isi[posisi] = x === null ? null : Math.max(0, duaDesimal(x));
    S.ubah = Date.now();
    simpan();
    salah = false;
    catatan = null;
    segar(ketik);
  }

  function segar(ketik) {
    const b = bahan[posisi], x = S.isi[posisi];
    nomor.textContent = `${posisi + 1} dari ${bahan.length}`;
    rak.textContent = b.tempat ?? '';
    rak.hidden = !b.tempat;
    maju.value = posisi + 1;
    judul.textContent = b.nama;
    dalam.textContent = `dalam ${kemasan(b)} · hitung yang ada di semua tempat`;
    const [u, s] = x === null ? ['–', null] : pecahan(x);
    utuh.textContent = u;
    sisa.textContent = s ? `+ ${s}` : '';
    satuan.textContent = b.kemasan;
    if (!ketik) isian.value = x === null ? '' : angka(x);
    isian.setAttribute('aria-label', `Jumlah ${b.nama} dalam ${b.kemasan}`);
    kotak.classList.toggle('panjang', Math.max(isian.value.length, u.length) > 8);
    isian.enterKeyHint = membetulkan || akhir() ? 'done' : 'next';
    // Batasnya dari aplikasi. Angka hitungan lalu sendiri tidak ditampilkan (hitung buta, 01_mekanisme.md §7).
    const janggal = x !== null && b.wajar && x > b.wajar;
    petunjuk.textContent = salah ? 'Isi dengan angka, contoh: 1,5'
      : janggal ? `Yakin ${sebut(x, b)}? Cek lagi angkanya, ya.`
        : catatan ?? (ketukan >= 5 && !ditahan && x % 1 === 0 ? 'Tahan tombolnya supaya lebih cepat'
          : x === null ? 'Ketuk angka untuk mengetik' : x === 0 ? `Habis, 0 ${b.kemasan}` : x % 1 ? `= ${sebut(x, b)}` : '');
    petunjuk.classList.toggle('awas', salah || janggal);
    kurang.disabled = !x;
    mundur.disabled = posisi === 0;
    mundur.hidden = membetulkan;
    // Melewati bahan tidak terlihat sama dengan melanjutkan, sama dengan di aplikasi (desain/05_aturan_sementara.md).
    const lewati = !membetulkan && !akhir() && x === null && !isian.value.trim();
    lanjut.textContent = membetulkan ? 'Simpan' : akhir() ? 'Selesai' : lewati ? 'Lewati dulu' : 'Lanjut';
    lanjut.classList.toggle('utama', !lewati);
  }

  function pindah(i) {
    const mengetik = document.activeElement === isian;
    posisi = i;
    salah = false;
    catatan = null;
    ketukan = 0;
    segar();
    // Papan ketik tetap terbuka saat pindah bahan; tanpa papan ketik, pembaca layar membacakan nama barunya.
    if (mengetik) { isian.select(); perlihatkan(); }
    else judul.focus({ preventScroll: true });
  }

  function maju_() {
    if (isian.value.trim() && bacaAngka(isian.value) === null) {
      salah = true;
      segar(true);
      isian.focus();
      return;
    }
    if (membetulkan) return history.back();
    if (akhir()) return ke('kirim');
    pindah(posisi + 1);
  }

  /** Ditahan: berulang makin cepat, 400 ke 80 ms (desain/02_motion_interaksi.md). Mengangkat jari tidak menambah satu lagi. */
  function langkah(e, arah) {
    let jeda, tunggu, ulang = false;
    const henti = () => clearTimeout(tunggu);
    const geser = () => atur((S.isi[posisi] ?? 0) + arah);
    const lagi = () => {
      ulang = ditahan = true;
      geser();
      jeda = Math.max(80, jeda * .75);
      if (!e.disabled) tunggu = setTimeout(lagi, jeda);
    };
    e.addEventListener('pointerdown', () => { henti(); ulang = false; jeda = 400; tunggu = setTimeout(lagi, 400); });
    for (const n of ['pointerup', 'pointerleave', 'pointercancel']) e.addEventListener(n, henti);
    e.addEventListener('contextmenu', x => x.preventDefault());
    e.addEventListener('click', () => {
      henti();
      if (ulang) { ulang = false; return; }
      if (arah > 0) ketukan++;
      geser();
    });
  }
  langkah(kurang, -1);
  langkah(tambah, 1);

  // Isi lama terpilih supaya langsung tergantikan, kecuali sudah ada yang diketik.
  isian.addEventListener('focus', () => { const v = isian.value; requestAnimationFrame(() => { if (isian.value === v) isian.select(); }); });
  isian.addEventListener('blur', () => segar(salah));
  // Bukan angka berarti belum dihitung, bukan angka yang lama (butir 72).
  isian.addEventListener('input', () => atur(bacaAngka(isian.value), true));
  isian.addEventListener('keydown', e => {
    if (e.key !== 'Enter') return;
    e.preventDefault();
    if (membetulkan || akhir()) isian.blur();
    maju_();
  });
  // Menekan Lanjut tidak menutup papan ketik.
  lanjut.addEventListener('pointerdown', e => { if (document.activeElement === isian) e.preventDefault(); });

  function habis() {
    const lama = S.isi[posisi], di = posisi;
    atur(0);
    if (lama) kabari(`${bahan[di].nama} jadi 0`, () => { S.isi[di] = lama; simpan(); if (kini === 'isi') segar(); });
  }

  function tempatLain() {
    const b = bahan[posisi], sini = S.isi[posisi] ?? 0;
    const di = h('input', { id: 'lainDi', class: 'isian', placeholder: 'Contoh: gudang', maxlength: 40, autocorrect: 'off', spellcheck: 'false', enterkeyhint: 'next' });
    const banyak = h('input', { id: 'lainBanyak', class: 'isian', placeholder: 'Contoh: 2', inputmode: 'decimal', autocomplete: 'off', enterkeyhint: 'done' });
    const kurangnya = h('p', { class: 'kecil tengah' }, 'Isi jumlahnya dulu');
    const pakai = tombol('Tambahkan', () => {
      const x = bacaAngka(banyak.value);
      if (!x) { kurangnya.classList.add('awas'); banyak.focus(); return; }
      lembar.close();
      atur(sini + x);
      catatan = `${angka(sini)} di sini + ${angka(x)} di ${di.value.trim() || 'tempat lain'} = ${sebut(S.isi[posisi], b)}`;
      segar();
    }, true);
    const periksa = () => { const siap = !!bacaAngka(banyak.value); pakai.classList.toggle('belum', !siap); kurangnya.hidden = siap; };
    banyak.addEventListener('input', periksa);
    // Dicegah lebih dulu: kalau tidak, Enter yang sama ikut menekan tombol yang mendapat fokus setelah lembarnya tertutup.
    const enter = aksi => e => { if (e.key === 'Enter') { e.preventDefault(); aksi(); } };
    di.addEventListener('keydown', enter(() => banyak.focus()));
    banyak.addEventListener('keydown', enter(() => pakai.click()));
    periksa();
    bukaLembar('Ada di tempat lain', `${b.nama} di sini: ${sebut(sini, b)}`,
      h('div', null, h('label', { for: 'lainDi' }, 'Tempatnya'), di),
      h('div', null, h('label', { for: 'lainBanyak' }, `Jumlah di sana (${b.kemasan})`), banyak),
      kurangnya, pakai);
  }

  const pilih = () => bukaLembar('Pilih bahan', `${terisi()} dari ${bahan.length} bahan sudah dihitung`,
    h('div', null, bahan.map((b, i) => baris(b, i, () => { lembar.close(); pindah(i); }))));

  const cepat = [['¼', .25, 'Tambah seperempat'], ['½', .5, 'Tambah setengah'], ['¾', .75, 'Tambah tiga perempat'], ['Utuh', 1, 'Utuh, tambah satu']];
  const hasil = [
    h('div', { class: 'bilah' },
      h('button', { type: 'button', class: 'ikon', 'aria-label': 'Simpan dan tutup', onclick: () => history.back() }, ikon(membetulkan ? 'kembali' : 'tutup')),
      h('button', { type: 'button', class: 'pilih-bahan', disabled: membetulkan, 'aria-haspopup': 'dialog', onclick: pilih },
        h('span', null, nomor, membetulkan ? null : ikon('bawah', 'panah')), rak)),
    maju,
    h('div', { class: 'hitung' },
      h('div', null, judul, dalam),
      h('div', null, petunjuk,
        h('div', { class: 'langkah' }, kurang, kotak, tambah),
        h('div', { class: 'grid4' }, cepat.map(([t, x, nama]) => h('button', { type: 'button', class: 'pilihan', 'aria-label': nama, onclick: () => atur((S.isi[posisi] ?? 0) + x) }, t))),
        h('div', { class: 'grid2' },
          h('button', { type: 'button', class: 'pilihan', onclick: habis }, 'Stoknya habis'),
          h('button', { type: 'button', class: 'pilihan', onclick: tempatLain }, 'Di tempat lain')))),
    h('div', { class: 'kaki' }, h('div', { class: 'dua' }, mundur, lanjut)),
  ];
  segar();
  return hasil;
}

const baris = (b, i, aksi, panah) => h('button', { type: 'button', class: 'baris', onclick: aksi },
  h('span', { class: 'isi-baris' },
    h('span', null, b.nama, b.tempat && !panah ? h('span', { class: 'ket blok' }, b.tempat) : null),
    S.isi[i] === null ? h('span', { class: 'belum-isi' }, 'Belum dihitung') : h('span', { class: 'angka' }, sebut(S.isi[i], b))),
  panah ? ikon('kanan', 'panah') : null);

// ---------- Periksa dan kirim ----------

function layarKirim() {
  const n = S.isi.length, k = n - terisi();
  const urut = S.tugas.bahan.map((b, i) => i).sort((a, b) => (S.isi[a] !== null) - (S.isi[b] !== null) || a - b);
  const kurang = h('p', { class: 'kecil tengah' }, 'Hitung minimal satu bahan dulu');
  kurang.hidden = k < n;
  const kirim = tombol('Kirim hitungan', () => {
    if (k === n) return kurang.classList.add('awas');
    if (mengirim) return;
    kirim.prepend(h('span', { class: 'putar' }));
    S.antre = true;
    simpan();
    coba();
  }, true);
  kirim.classList.toggle('belum', k === n);
  return [
    h('div', { class: 'bilah' }, h('button', { type: 'button', class: 'ikon', 'aria-label': 'Kembali', onclick: () => history.back() }, ikon('kembali')),
      h('h1', { tabindex: -1 }, 'Hitungan siap dikirim')),
    h('p', { class: 'angka atas8' }, `${n - k} dari ${n} bahan sudah dihitung`),
    h('p', { class: 'kecil atas4' }, k ? `${k} bahan belum dihitung. Ketuk untuk mengisi, atau kirim dulu. Yang kosong tidak dianggap 0.` : 'Ketuk bahan kalau ada yang mau dibetulkan.'),
    h('div', { class: 'daftar' }, urut.map(i => baris(S.tugas.bahan[i], i, () => { posisi = i; membetulkan = true; ke('isi'); }, true))),
    h('div', { class: 'kaki' }, kurang, kirim),
  ];
}

/** Satu kiriman sampai diterima atau ditolak. Aman diulang: server menimpa kiriman dari HP yang sama. */
async function coba() {
  if (mengirim || !S?.antre) return;
  mengirim = true;
  // Jarak waktu, bukan jam HP: jam HP karyawan bisa salah.
  const j = await kirimHasil(SERVER, link, S.pengirim, { versi: 1, nama: S.nama.trim(), jumlah: S.isi, jeda: Math.max(0, Date.now() - S.ubah) });
  mengirim = false;
  if (j === 'putus') {
    setTimeout(coba, COBA_LAGI);
    if (kini !== 'selesai') ke('selesai', true);
    return;
  }
  S.antre = memperbaiki = false;
  if (j === 'terima') S.terkirim = Date.now();
  else S.ditolak = j;
  simpan();
  if (kini === 'selesai') tampil('selesai');
  else ke('selesai', true);
}
addEventListener('online', coba);
document.addEventListener('visibilitychange', () => { if (!document.hidden) coba(); });
addEventListener('beforeunload', e => { if (S?.antre) e.preventDefault(); });

function betulkan() {
  S.ditolak = undefined;
  memperbaiki = true;
  ke('kirim');
}

function layarSelesai() {
  const k = S.isi.length - terisi(), sisa = k ? ` ${k} bahan yang belum dihitung tidak ikut dibandingkan.` : '';
  const gambar = (nama, tunda) => h('div', { class: 'bulatan' + (tunda ? ' tunda' : '') }, ikon(nama));
  const isi = (g, judul, ket) => h('div', { class: 'kosong', role: 'status' }, g, h('h1', { tabindex: -1 }, judul), h('p', { class: 'kecil' }, ket));
  if (S.antre) {
    return [isi(gambar('jeda', true), 'Tersimpan di HP ini', 'Biarkan halaman ini terbuka sampai terkirim. Hitunganmu dikirim sendiri begitu ada sinyal.' + sisa),
      h('div', { class: 'kaki' }, tombol('Kirim sekarang', coba))];
  }
  if (S.ditolak) {
    const [judul, ket] = S.terkirim ? ['Perbaikannya tidak terkirim', 'Hitunganmu yang sebelumnya sudah diterima pemilik, jadi tidak bisa diubah dari sini lagi. Kabari pemiliknya angka mana yang salah, ya.']
      : S.ditolak === 'penuh' ? ['Hitunganmu belum terkirim', 'Link ini sudah diisi lima orang. Angkamu masih tersimpan di halaman ini. Minta link yang baru, atau bacakan angkanya ke pemilik.']
        : ['Hitunganmu belum terkirim', 'Link ini sudah tidak berlaku. Angkamu masih tersimpan di halaman ini. Minta link yang baru, atau bacakan angkanya ke pemilik.'];
    return [isi(gambar('jeda', true), judul, ket), h('div', { class: 'kaki' }, S.terkirim ? null : mintaBaru(), tombol('Lihat angkaku', betulkan))];
  }
  return [isi(gambar('centang'), 'Terkirim, terima kasih', 'Pemilik akan meninjau hasilnya. Halaman ini sudah boleh ditutup.' + sisa),
    h('div', { class: 'kaki' }, tombol('Ada yang salah? Betulkan', betulkan))];
}

if ('serviceWorker' in navigator) navigator.serviceWorker.register('sw.js').catch(() => {});
// Link lain yang dibuka di tab yang sama hanya mengganti bagian setelah #.
addEventListener('hashchange', () => location.reload());
mulai();
