// Bahasa kebijakan privasi, syarat, dan hapus akun: pilihan di alamat (#id atau #en), lalu bahasa browser. Tidak menyimpan apa pun.
// Dimuat di <head> supaya bahasa yang salah tidak sempat terlihat. Tanpa JavaScript, kedua bahasa tampil berurutan.
(() => {
  const akar = document.documentElement;
  const pilih = () => {
    const b = /^#(id|en)$/.exec(location.hash)?.[1] ?? (/^(id|in|ms|jv|su)\b/i.test(navigator.languages?.[0] ?? navigator.language) ? 'id' : 'en');
    akar.lang = b;
    akar.dataset.satu = '';
    const judul = document.querySelector(`article[lang=${b}]`)?.dataset.judul;
    if (judul) document.title = judul;
  };
  pilih();
  addEventListener('DOMContentLoaded', pilih);
  addEventListener('hashchange', () => { pilih(); scrollTo(0, 0); });
})();
