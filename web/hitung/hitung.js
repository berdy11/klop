import { SERVER } from './setelan.js';
import { acak, bacaLink, bukaTugas, kirimHasil } from './relay.js';
import { angka, bacaAngka, duaDesimal, jam, menit, pecahan, waktu } from './angka.js';
import { bahasa, bahasaBrowser, isi as terjemahan, kata, pakaiBahasa, satuan as satuanTampil } from './bahasa-hitung.js';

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
  // Panah mengikuti arah baca (hitung.css, .arah).
  s.setAttribute('class', [kelas, nama === 'kembali' || nama === 'kanan' ? 'arah' : ''].join(' ').trim());
  const p = document.createElementNS('http://www.w3.org/2000/svg', 'path');
  p.setAttribute('d', JALUR[nama]);
  s.append(p);
  return s;
}

const tombol = (teks, aksi, utama) => h('button', { type: 'button', class: 'tombol' + (utama ? ' utama' : ''), onclick: aksi }, teks);
const kemasan = b => {
  const nama = satuanTampil(b.kemasan, 1);
  return b.isi ? (bahasa === 'id' || terjemahan?.sambung ? `${nama} ${b.isi}` : `${nama} (${b.isi})`).replaceAll(' ', '\u00A0') : nama;
};
const sebut = (x, b) => `${angka(x)}\u00A0${satuanTampil(b.kemasan, x)}`;
/** "3 bahan", "1 ingredient", "3 ingredients". */
// Bahasa Thai menaruh angkanya di belakang benda, dengan kata hitung.
const banyakBahan = n => bahasa === 'th' ? `${satuanTampil('bahan', n)} ${n} อย่าง` : `${n} ${satuanTampil('bahan', n)}`;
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
  wadah.replaceChildren(h('div', null, h('span', null, teks), aksi && h('button', { type: 'button', onclick: () => { wadah.replaceChildren(); aksi(); } }, kata('Urungkan', 'Undo'))));
  jamPesan = setTimeout(() => wadah.replaceChildren(), aksi ? 10_000 : 4000);
}

function bukaLembar(judul, ket, ...isi) {
  lembar.replaceChildren(
    h('div', { class: 'kepala' },
      h('div', null, h('h2', { id: 'lembarJudul' }, judul), ket && h('p', { class: 'kecil' }, ket)),
      h('button', { type: 'button', class: 'ikon', 'aria-label': kata('Tutup', 'Close'), onclick: () => lembar.close() }, ikon('tutup'))),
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

/** [b]: bahasa aplikasi pembuat linknya. Link dari aplikasi lama tidak menyebutkannya, dan aplikasi itu hanya berbahasa Indonesia. */
async function pasangBahasa(b, desimal) {
  await pakaiBahasa(b, desimal);
  akar.lang = bahasa;
  akar.dir = bahasa === 'ar' ? 'rtl' : 'ltr';
  document.title = kata('Hitung stok · Kloply', 'Stock count · Kloply');
}
const bahasaTugas = t => pasangBahasa(t.bahasa ?? 'id', t.desimal);

function sampaikan(judul, ket, ...tombolnya) {
  layar.replaceChildren(
    h('div', { class: 'kosong' }, h('h1', { tabindex: -1 }, judul), h('p', { class: 'kecil' }, ket)),
    h('div', { class: 'kaki' }, ...tombolnya));
}

const mintaBaru = () => h('a', {
  class: 'tombol utama', rel: 'noreferrer', href: 'https://wa.me/?text=' + encodeURIComponent(kata('Halo, link hitung stoknya sudah tidak berlaku. Boleh kirim link yang baru?', 'Hi, the stock count link no longer works. Could you send a new one?')),
}, kata('Minta link baru lewat WA', 'Ask for a new link on WhatsApp'));

// ---------- Mulai ----------

async function mulai() {
  await pasangBahasa(bahasaBrowser());
  if (!link) {
    sampaikan(kata('Link ini tidak lengkap', 'This link is incomplete'), kata('Buka lagi pesan WhatsApp-nya, lalu ketuk linknya langsung. Kalau tetap begini, minta link yang baru, ya.', 'Go back to the WhatsApp message and tap the link itself. If you still see this, ask for a new link.'), mintaBaru());
    return;
  }
  S = baca();
  if (S) {
    await bahasaTugas(S.tugas);
    ke(S.antre ? 'selesai' : 'mulai', true);
    if (S.antre) coba();
    return;
  }
  layar.replaceChildren(h('div', { class: 'kosong' }, h('p', { class: 'kecil' }, kata('Membuka daftar bahan…', 'Opening the ingredient list…'))));
  const j = await bukaTugas(SERVER, link);
  if (j === 'putus') {
    sampaikan(kata('Belum tersambung', 'Not connected yet'), kata('Link ini perlu dibuka sekali saat ada sinyal. Setelah itu kamu bisa menghitung tanpa internet.', 'Open this link once while you have a signal. After that you can count without internet.'), tombol(kata('Coba lagi', 'Try again'), mulai, true));
    addEventListener('online', mulai, { once: true });
  } else if (j === 'mati') {
    sampaikan(kata('Link ini sudah tidak berlaku', 'This link no longer works'), kata('Link hitung berlaku 12 jam. Bisa juga hitungannya sudah diterima, atau linknya dibatalkan. Kalau masih perlu menghitung, minta link yang baru, ya.', 'Count links work for 12 hours. The count may also have been accepted already, or the link was canceled. If you still need to count, ask for a new link.'), mintaBaru());
  } else if (j === 'rusak') {
    sampaikan(kata('Link ini tidak lengkap', 'This link is incomplete'), kata('Buka lagi pesan WhatsApp-nya, lalu ketuk linknya langsung. Kalau tetap begini, minta link yang baru, ya.', 'Go back to the WhatsApp message and tap the link itself. If you still see this, ask for a new link.'), mintaBaru());
  } else {
    S = { ...j, pengirim: acak(), nama: '', isi: j.tugas.bahan.map(() => null), ubah: 0, terkirim: 0, antre: false };
    simpan();
    await bahasaTugas(S.tugas);
    ke('mulai', true);
  }
}

function layarMulai() {
  const n = S.isi.length, k = terisi();
  const [judul, ket, aksi] = S.terkirim
    ? [kata(`Sudah terkirim jam ${jam(S.terkirim)}`, 'Sent at {jam}', { jam: jam(S.terkirim) }),
      kata('Ada yang salah? Betulkan angkanya, lalu kirim lagi. Pemilik melihat yang terbaru.', 'Something wrong? Fix the number and send again. The owner sees the latest one.'), kata('Kirim perbaikan', 'Send a fix')]
    : k ? [kata(`${k} dari ${n} bahan sudah diisi`, '{k} of {n} filled in', { k, n: banyakBahan(n) }),
      kata('Isianmu masih tersimpan di HP ini. Tinggal lanjutkan.', 'Your numbers are still saved on this phone. Just carry on.'), kata('Lanjutkan hitungan', 'Continue counting')]
      : [kata(`Yuk, hitung ${n} bahan`, "Let's count {n}", { n: banyakBahan(n) }),
        kata(`Cuma sekitar ${menit(n)} menit. Hitung yang ada di rak dan kulkas, termasuk kemasan yang sudah dibuka. Setelah halaman ini terbuka, kamu bisa menghitung tanpa sinyal.`,
          "It only takes about {menit} min. Count what's on the shelves and in the fridge, opened packs too. Once this page is open, you can count without a signal.", { menit: menit(n) }),
        kata('Mulai hitung', 'Start counting')];
  return [
    h('p', { class: 'info ket' }, kata(`Tanpa akun dan tanpa aplikasi · berlaku sampai ${waktu(S.sampai)}`, 'No account, no app · valid until {waktu}', { waktu: waktu(S.sampai) })),
    h('div', { class: 'tumpuk' },
      h('p', { class: 'ket atas24' }, S.tugas.usaha ? kata(`${S.tugas.usaha} mengajakmu menghitung stok`, '{usaha} is asking you to count stock', { usaha: S.tugas.usaha })
        : kata('Kamu diajak menghitung stok', "You're invited to count stock")),
      h('h1', { tabindex: -1 }, judul), h('p', { class: 'kecil' }, ket)),
    h('div', { class: 'atas24' },
      h('label', { for: 'nama' }, kata('Nama panggilanmu (boleh dikosongkan)', 'Your nickname (optional)')),
      h('input', {
        id: 'nama', class: 'isian', value: S.nama, placeholder: kata('Contoh: Rina', 'Example: Rina'), maxlength: 30, autocomplete: 'nickname', autocorrect: 'off', spellcheck: 'false', enterkeyhint: 'done',
        oninput: e => { S.nama = e.target.value; simpan(); }, onkeydown: e => { if (e.key === 'Enter') e.target.blur(); },
      }),
      h('p', { class: 'ket atas8' }, kata('Hanya nama panggilan yang disimpan, dan bisa dihapus pemilik kapan saja.', 'Only the nickname is saved, and the owner can delete it anytime.'))),
    h('p', { class: 'kecil atas24' }, kata('Hasilnya dilihat per bahan, bukan per orang. Selisih adalah petunjuk untuk diperiksa, bukan bukti untuk memotong gaji.', "Results are shown per ingredient, not per person. A gap is a lead to check, not proof to dock anyone's pay.")),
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
  const kurang = h('button', { type: 'button', class: 'bulat', 'aria-label': kata('Kurangi satu', 'Take away one') }, ikon('kurang'));
  const tambah = h('button', { type: 'button', class: 'bulat', 'aria-label': kata('Tambah satu', 'Add one') }, ikon('tambah'));
  const mundur = tombol(kata('Sebelumnya', 'Previous'), () => pindah(posisi - 1));
  const lanjut = tombol('', maju_, true);
  let catatan = null, salah = false, ketukan = 0, ditahan = false, berhenti = false, ditanya, jedaTanya;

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
    // Menambah satu per satu selalu melewati angka kecil, jadi yang terlalu sedikit baru ditanya setelah ketukannya berhenti (700 ms, [D]).
    if (ditanya !== `${posisi} ${x}`) {
      ditanya = `${posisi} ${x}`;
      berhenti = false;
      clearTimeout(jedaTanya);
      jedaTanya = setTimeout(() => { berhenti = true; if (judul.isConnected) segar(document.activeElement === isian); }, 700);
    }
    nomor.textContent = kata(`${posisi + 1} dari ${bahan.length}`, '{i} of {banyak}', { i: posisi + 1, banyak: bahan.length });
    rak.textContent = b.tempat ?? '';
    rak.hidden = !b.tempat;
    maju.value = posisi + 1;
    judul.textContent = b.nama;
    dalam.textContent = kata(`dalam ${kemasan(b)} · hitung yang ada di semua tempat`, "by the {kemasan} · count every spot it's kept in", { kemasan: kemasan(b) });
    const [u, s] = x === null ? ['–', null] : pecahan(x);
    utuh.textContent = u;
    sisa.textContent = s ? `+ ${s}` : '';
    satuan.textContent = satuanTampil(b.kemasan, x ?? 0);
    if (!ketik) isian.value = x === null ? '' : angka(x);
    isian.setAttribute('aria-label', kata(`Jumlah ${b.nama} dalam ${b.kemasan}`, 'Amount of {nama} in {satuan}', { nama: b.nama, satuan: satuanTampil(b.kemasan) }));
    kotak.classList.toggle('panjang', Math.max(isian.value.length, u.length) > 8);
    isian.enterKeyHint = membetulkan || akhir() ? 'done' : 'next';
    // Batasnya dari aplikasi. Angka hitungan lalu sendiri tidak ditampilkan (hitung buta, 01_mekanisme.md §7).
    const janggal = perluDicek(b, x) && (x > b.wajar || berhenti);
    petunjuk.textContent = salah ? kata('Isi dengan angka, contoh: 1,5', 'Enter a number, like {x}', { x: angka(1.5) })
      : janggal && x === 0 ? kata(...YAKIN_HABIS)
      : janggal ? kata(`Yakin ${sebut(x, b)}? Cek lagi angkanya, ya.`, 'Is {x} right? Please check the number.', { x: sebut(x, b) })
        : catatan ?? (ketukan >= 5 && !ditahan && x % 1 === 0 ? kata('Tahan tombolnya supaya lebih cepat', 'Hold the button to go faster')
          : x === null ? kata('Ketuk angka untuk mengetik', 'Tap the number to type') : x === 0 ? `${kata('Habis', 'Out')}, ${sebut(0, b)}` : x % 1 ? `= ${sebut(x, b)}` : '');
    petunjuk.classList.toggle('awas', salah || janggal);
    kurang.disabled = !x;
    mundur.disabled = posisi === 0;
    mundur.hidden = membetulkan;
    // Melewati bahan tidak terlihat sama dengan melanjutkan, sama dengan di aplikasi (desain/05_aturan_sementara.md).
    const lewati = !membetulkan && !akhir() && x === null && !isian.value.trim();
    lanjut.textContent = membetulkan ? kata('Simpan', 'Save') : akhir() ? kata('Selesai', 'Done') : lewati ? kata('Lewati dulu', 'Skip for now') : kata('Lanjut', 'Next');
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
    if (lama) kabari(kata(`${bahan[di].nama} jadi 0`, '{nama} set to 0', { nama: bahan[di].nama }), () => { S.isi[di] = lama; simpan(); if (kini === 'isi') segar(); });
  }

  function tempatLain() {
    const b = bahan[posisi], sini = S.isi[posisi] ?? 0;
    const di = h('input', { id: 'lainDi', class: 'isian', placeholder: kata('Contoh: gudang', 'Example: storeroom'), maxlength: 40, autocorrect: 'off', spellcheck: 'false', enterkeyhint: 'next' });
    const banyak = h('input', { id: 'lainBanyak', class: 'isian', placeholder: kata('Contoh: 2', 'Example: 2'), inputmode: 'decimal', autocomplete: 'off', enterkeyhint: 'done' });
    const kurangnya = h('p', { class: 'kecil tengah' }, kata('Isi jumlahnya dulu', 'Fill in the amount first'));
    const pakai = tombol(kata('Tambahkan', 'Add'), () => {
      const x = bacaAngka(banyak.value);
      if (!x) { kurangnya.classList.add('awas'); banyak.focus(); return; }
      lembar.close();
      atur(sini + x);
      catatan = kata(`${angka(sini)} di sini + ${angka(x)} di ${di.value.trim() || 'tempat lain'}`, '{sini} here + {x} in {tempat}', { sini: angka(sini), x: angka(x), tempat: di.value.trim() || kata('tempat lain', 'another spot') }) + ` = ${sebut(S.isi[posisi], b)}`;
      segar();
    }, true);
    const periksa = () => { const siap = !!bacaAngka(banyak.value); pakai.classList.toggle('belum', !siap); kurangnya.hidden = siap; };
    banyak.addEventListener('input', periksa);
    // Dicegah lebih dulu: kalau tidak, Enter yang sama ikut menekan tombol yang mendapat fokus setelah lembarnya tertutup.
    const enter = aksi => e => { if (e.key === 'Enter') { e.preventDefault(); aksi(); } };
    di.addEventListener('keydown', enter(() => banyak.focus()));
    banyak.addEventListener('keydown', enter(() => pakai.click()));
    periksa();
    bukaLembar(kata('Ada di tempat lain', 'More in another spot'), kata(`${b.nama} di sini: ${sebut(sini, b)}`, '{nama} here: {x}', { nama: b.nama, x: sebut(sini, b) }),
      h('div', null, h('label', { for: 'lainDi' }, kata('Tempatnya', 'Where')), di),
      h('div', null, h('label', { for: 'lainBanyak' }, kata(`Jumlah di sana (${b.kemasan})`, 'Amount there ({satuan})', { satuan: satuanTampil(b.kemasan) })), banyak),
      kurangnya, pakai);
  }

  const pilih = () => bukaLembar(kata('Pilih bahan', 'Choose ingredient'), kata(`${terisi()} dari ${bahan.length} bahan sudah dihitung`, '{k} of {n} counted', { k: terisi(), n: banyakBahan(bahan.length) }),
    h('div', null, bahan.map((b, i) => baris(b, i, () => { lembar.close(); pindah(i); }))));

  const cepat = [
    ['¼', .25, kata('Tambah seperempat', 'Add a quarter')], ['½', .5, kata('Tambah setengah', 'Add a half')], ['¾', .75, kata('Tambah tiga perempat', 'Add three quarters')],
    [kata('Utuh', 'Full'), 1, kata('Utuh, tambah satu', 'Full, add one')],
  ];
  const hasil = [
    h('div', { class: 'bilah' },
      h('button', { type: 'button', class: 'ikon', 'aria-label': kata('Simpan dan tutup', 'Save and close'), onclick: () => history.back() }, ikon(membetulkan ? 'kembali' : 'tutup')),
      h('button', { type: 'button', class: 'pilih-bahan', disabled: membetulkan, 'aria-haspopup': 'dialog', onclick: pilih },
        h('span', null, nomor, membetulkan ? null : ikon('bawah', 'panah')), rak)),
    maju,
    h('div', { class: 'hitung' },
      h('div', null, judul, dalam),
      h('div', null, petunjuk,
        h('div', { class: 'langkah' }, kurang, kotak, tambah),
        h('div', { class: 'grid4' }, cepat.map(([t, x, nama]) => h('button', { type: 'button', class: 'pilihan', 'aria-label': nama, onclick: () => atur((S.isi[posisi] ?? 0) + x) }, t))),
        h('div', { class: 'grid2' },
          h('button', { type: 'button', class: 'pilihan', onclick: habis }, kata('Stoknya habis', "It's out of stock")),
          h('button', { type: 'button', class: 'pilihan', onclick: tempatLain }, kata('Di tempat lain', 'In another spot'))))),
    h('div', { class: 'kaki' }, h('div', { class: 'dua' }, mundur, lanjut)),
  ];
  segar();
  return hasil;
}

/** Batasnya dari aplikasi (Hitungan.kt), tanpa angka hitungan lalunya. Aplikasi lama tidak mengirim `sedikit`, jadi nol tidak ditanya. */
const perluDicek = (b, x) => x !== null && ((!!b.wajar && x > b.wajar) || (b.sedikit === null ? x === 0 : x < b.sedikit));
const YAKIN_HABIS = ['Yakin habis? Kalau belum dihitung, hapus angkanya.', "Really out? If you haven't counted it, clear the number."];

const baris = (b, i, aksi, panah) => h('button', { type: 'button', class: 'baris', onclick: aksi },
  h('span', { class: 'isi-baris' },
    h('span', null, b.nama, b.tempat && !panah ? h('span', { class: 'ket blok' }, b.tempat) : null,
      panah && perluDicek(b, S.isi[i]) ? h('span', { class: 'kecil blok awas' }, S.isi[i] === 0 ? kata(...YAKIN_HABIS) : kata('Angkanya jauh dari biasanya. Cek lagi, ya.', 'Far from the usual amount. Please check it.')) : null),
    S.isi[i] === null ? h('span', { class: 'belum-isi' }, kata('Belum dihitung', 'Not counted yet')) : h('span', { class: 'angka' }, sebut(S.isi[i], b))),
  panah ? ikon('kanan', 'panah') : null);

// ---------- Periksa dan kirim ----------

function layarKirim() {
  const n = S.isi.length, k = n - terisi();
  // Yang belum dihitung di atas, lalu yang angkanya perlu dicek.
  const giliran = i => S.isi[i] === null ? 0 : perluDicek(S.tugas.bahan[i], S.isi[i]) ? 1 : 2;
  const urut = S.tugas.bahan.map((b, i) => i).sort((a, b) => giliran(a) - giliran(b) || a - b);
  const kurang = h('p', { class: 'kecil tengah' }, kata('Hitung minimal satu bahan dulu', 'Count at least one ingredient first'));
  kurang.hidden = k < n;
  const kirim = tombol(kata('Kirim hitungan', 'Send count'), () => {
    if (k === n) return kurang.classList.add('awas');
    if (mengirim) return;
    kirim.prepend(h('span', { class: 'putar' }));
    S.antre = true;
    simpan();
    coba();
  }, true);
  kirim.classList.toggle('belum', k === n);
  return [
    h('div', { class: 'bilah' }, h('button', { type: 'button', class: 'ikon', 'aria-label': kata('Kembali', 'Back'), onclick: () => history.back() }, ikon('kembali')),
      h('h1', { tabindex: -1 }, kata('Hitungan siap dikirim', 'Ready to send'))),
    h('p', { class: 'angka atas8' }, kata(`${n - k} dari ${n} bahan sudah dihitung`, '{k} of {n} counted', { k: n - k, n: banyakBahan(n) })),
    h('p', { class: 'kecil atas4' }, k ? kata(`${k} bahan belum dihitung. Ketuk untuk mengisi, atau kirim dulu. Yang kosong tidak dianggap 0.`,
      "{n} not counted yet. Tap to fill in, or send now. Blanks don't count as 0.", { n: banyakBahan(k) }) : kata('Ketuk bahan kalau ada yang mau dibetulkan.', 'Tap an ingredient to fix its number.')),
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
  const k = S.isi.length - terisi(), sisa = k ? ' ' + kata(`${k} bahan yang belum dihitung tidak ikut dibandingkan.`, '{n} not counted, so left out of the comparison.', { n: banyakBahan(k) }) : '';
  const gambar = (nama, tunda) => h('div', { class: 'bulatan' + (tunda ? ' tunda' : '') }, ikon(nama));
  const isi = (g, judul, ket) => h('div', { class: 'kosong', role: 'status' }, g, h('h1', { tabindex: -1 }, judul), h('p', { class: 'kecil' }, ket));
  if (S.antre) {
    return [isi(gambar('jeda', true), kata('Tersimpan di HP ini', 'Saved on this phone'), kata('Biarkan halaman ini terbuka sampai terkirim. Hitunganmu dikirim sendiri begitu ada sinyal.', "Keep this page open until it's sent. Your count goes out by itself once there's a signal.") + sisa),
      h('div', { class: 'kaki' }, tombol(kata('Kirim sekarang', 'Send now'), coba))];
  }
  if (S.ditolak) {
    const [judul, ket] = S.terkirim ? [kata('Perbaikannya tidak terkirim', "The fix wasn't sent"), kata('Hitunganmu yang sebelumnya sudah diterima pemilik, jadi tidak bisa diubah dari sini lagi. Kabari pemiliknya angka mana yang salah, ya.', "The owner has already accepted your earlier count, so it can't be changed from here. Let them know which number is wrong.")]
      : S.ditolak === 'penuh' ? [kata('Hitunganmu belum terkirim', "Your count hasn't been sent"), kata('Link ini sudah diisi lima orang. Angkamu masih tersimpan di halaman ini. Minta link yang baru, atau bacakan angkanya ke pemilik.', 'Five people have already used this link. Your numbers are still saved on this page. Ask for a new link, or read them out to the owner.')]
        : [kata('Hitunganmu belum terkirim', "Your count hasn't been sent"), kata('Link ini sudah tidak berlaku. Angkamu masih tersimpan di halaman ini. Minta link yang baru, atau bacakan angkanya ke pemilik.', 'This link no longer works. Your numbers are still saved on this page. Ask for a new link, or read them out to the owner.')];
    return [isi(gambar('jeda', true), judul, ket), h('div', { class: 'kaki' }, S.terkirim ? null : mintaBaru(), tombol(kata('Lihat angkaku', 'See the numbers'), betulkan))];
  }
  return [isi(gambar('centang'), kata('Terkirim, terima kasih', 'Sent, thank you'), kata('Pemilik akan meninjau hasilnya. Halaman ini sudah boleh ditutup.', 'The owner will look at the result. You can close this page now.') + sisa),
    h('div', { class: 'kaki' }, tombol(kata('Ada yang salah? Betulkan', 'Something wrong? Fix it'), betulkan))];
}

if ('serviceWorker' in navigator) navigator.serviceWorker.register('sw.js').catch(() => {});
// Link lain yang dibuka di tab yang sama hanya mengganti bagian setelah #.
addEventListener('hashchange', () => location.reload());
mulai();
