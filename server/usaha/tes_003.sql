-- Dijalankan di Postgres kosong oleh .github/workflows/usaha.yml: seluruh tes.sql di atas 001 + 002 + 003, lalu isi 003 sendiri.
\set tiga 1
\ir tes.sql
reset role;
create function public.b(n int, kunci text, c text, ke text default null, jenis text default 'batal') returns jsonb language sql as $$
  select public.k(n, jenis, c, ke) || jsonb_build_object('isi', jsonb_build_object('kunci', kunci)) $$;
create function public.hapus(n int, kunci text, c text, ke text default null, jenis text default 'pindah') returns jsonb language sql as $$
  select public.b(n, kunci, c, ke, jenis) || jsonb_build_object('isi', jsonb_build_object('kunci', kunci, 'hapus', true)) $$;
create function public.gagal(perintah text, keadaan text, nama text) returns void language plpgsql as $$
begin
  begin execute perintah; exception when others then
    if sqlstate <> keadaan then raise exception 'GAGAL: % (%: %)', nama, sqlstate, sqlerrm; end if;
    raise notice 'lolos: %', nama; return; end;
  raise exception 'GAGAL: % (tidak ditolak)', nama;
end $$;
-- Hasil periksa Google Play, seperti yang ditulis Edge Function.
create function public.tulis(usaha uuid, orang uuid, token text, paket text, keadaan text, hari numeric, lama text default null, akun text default null, untuk text default null,
  pindah boolean default false, diperiksa timestamptz default clock_timestamp()) returns text language sql as $$
  select public.langganan_tulis(usaha, orang, encode(sha256(convert_to(token, 'UTF8')), 'hex'), case when lama is not null then array[encode(sha256(convert_to(lama, 'UTF8')), 'hex')] end,
    akun, untuk, 'kloply_' || paket, 'monthly', paket, keadaan, now() + hari * interval '1 day', diperiksa, pindah) $$;
\set A '''b1000000-0000-0000-0000-000000000000'''
\set B '''b2000000-0000-0000-0000-000000000000'''
\set ibu '''40000000-0000-0000-0000-000000000000'''
\set dewi '''50000000-0000-0000-0000-000000000000'''
\set tamu '''60000000-0000-0000-0000-000000000000'''
\set D1 '''c1000000-0000-0000-0000-000000000000'''
\set D2 '''c2000000-0000-0000-0000-000000000000'''
\set D3 '''c3000000-0000-0000-0000-000000000000'''
insert into auth.users values (:ibu), (:dewi), (:tamu);

-- Memasang 003 tidak mengubah apa pun selama batas langganan mati.
set role authenticated;
select set_config('tes.saya', :ibu, false);
select public.usaha_buat(:A, 'Kopi Ibu', :D1, 'Pusat');
select public.cabang_tambah(:A, :D2, 'Timur');
select public.gagal(format('select public.cabang_tambah(%L, %L, %L)', :A, :D2, 'Timur'), '23505', 'cabang yang dikirim ulang dijawab 23505');
select public.cabang_tambah(:A, :D3, 'Barat');
select public.gagal(format('select public.cabang_tambah(%L, %L, %L)', :A, :D3, 'Barat'), '23505', 'kiriman ulang tetap 23505 walau batasnya sudah penuh');
select public.tolak(format('select public.cabang_tambah(%L, %L, %L)', :A, :D3, 'Barat'), 'cabang sudah ada', 'pesannya beda dari nama kembar');
select public.gagal(format('select public.cabang_tambah(%L, %L, %L)', :A, gen_random_uuid(), 'Keempat'), 'P0001', 'melewati batas bukan 23505');
select public.tolak(format('select public.cabang_tambah(%L, %L, %L)', :A, gen_random_uuid(), 'Keempat'), 'batas cabang', 'melewati batas menyebut batas cabang');
select public.cek((select not berlaku and paket = 'gratis' and keadaan = 'gratis' and batas_cabang = 3 and cardinality(cabang_aktif) = 3 and uji_sampai is null from public.langganan_baca(:A)),
  'batas langganan mati sejak dipasang');
select public.cek((select id from public.cabang where usaha_id = :A order by dibuat limit 1) = :D1, 'cabang pertama adalah yang tertua');

-- Kepala cabang, setelan cabang, dan pindah bahan.
select public.undangan_buat(:A, :D2, 'Dewi', repeat('d', 40)) > now() as undangan;
select set_config('tes.saya', :dewi, false);
select public.cek((select nama_usaha from public.undangan_lihat(repeat('d', 40))) = 'Kopi Ibu' and public.undangan_terima(repeat('d', 40)) = :A, 'undangan lewat pintu baru');
select public.cek(public.kejadian_kirim(:A, jsonb_build_array(b(101, 'setelan:tim:1', '2', null, 'setelan'))) = 1, 'kepala cabang menulis setelan cabangnya');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(b(102, 'setelan:tim:2', '1', null, 'setelan'))), 'bukan cabangmu', 'setelan cabang lain ditolak');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(b(102, 'setelan:usaha', null, null, 'setelan'))), 'hanya pemilik', 'setelan bersama hanya ditulis pemilik');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(b(102, 'harga_jual:menu:1', '2', null, 'harga_jual'))), 'hanya pemilik', 'harga jual tetap hanya ditulis pemilik');
select public.cek(public.kejadian_kirim(:A, jsonb_build_array(b(103, 'pindah:1', '2', '3', 'pindah'), b(104, 'pindah:1', '2', '3'))) = 3, 'cabang asal menghapus pindahannya');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(b(105, 'pindah:9', '1', '2'))), 'bukan cabangmu', 'cabang tujuan tidak bisa menghapus catatan cabang asal');
select public.cek(public.kejadian_kirim(:A, jsonb_build_array(b(105, 'terima:9', '1', '2', 'terima'), b(106, 'terima:9', '1', '2'))) = 5, 'cabang tujuan menghapus penerimaannya');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(b(107, 'terima:8', '2', '3'))), 'bukan cabangmu', 'penerimaan cabang lain tidak bisa dihapus');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(b(107, 'belanja:1', '2', '3'))), 'batal tidak sah', 'dua cabang hanya untuk pindah bahan');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(b(107, 'belanja:1', '2', '3', 'belanja'))), 'kejadian_check1', 'jenis lain tidak boleh menyebut cabang tujuan');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(b(107, 'pindah:7', '2', null, 'pindah'))), 'kejadian_check1', 'pindah tetap harus menyebut tujuan');
select public.cek(public.kejadian_kirim(:A, jsonb_build_array(b(108, 'belanja:1', '2'))) = 6, 'batal biasa tetap satu cabang');

-- Yang memuat harga jual tidak sampai ke kepala cabang, termasuk bentuk lama dari APK sebelumnya. Harga beli bahan sampai.
select set_config('tes.saya', :ibu, false);
select public.cek(public.kejadian_kirim(:A, jsonb_build_array(
  k(110, 'bahan') || '{"isi": {"kunci": "bahan:1", "data": {"nama": "Susu", "harga": 18500}}}', k(111, 'menu') || '{"isi": {"kunci": "menu:1", "data": {"nama": "Kopi susu"}}}',
  b(112, 'harga_jual:menu:1', null, null, 'harga_jual'), b(113, 'harga_jual:promo:1', '2', null, 'harga_jual'), b(114, 'setelan:promo:1', null, null, 'setelan'),
  b(115, 'setelan:antar:1', '2', null, 'setelan'), b(116, 'setelan:ubah:1', null, null, 'setelan'), b(117, 'setelan:usaha', null, null, 'setelan'),
  b(118, 'setelan:ubah:2', '2', null, 'setelan'), b(119, 'setelan:rutin:2', '1', null, 'setelan'), k(120, 'belanja', '2') || '{"isi": {"kunci": "belanja:3", "data": {"nilai_rp": 111000}}}')) = 17,
  'pemilik menulis setelan bersama dan setelan cabang');
select public.cek((select count(*) from public.kejadian where usaha_id = :A) = 17, 'pemilik membaca semuanya');
select set_config('tes.saya', :dewi, false);
select public.cek((select array_agg(isi ->> 'kunci' order by urut) from public.kejadian where urut > 6) = array['bahan:1', 'menu:1', 'setelan:usaha', 'setelan:ubah:2', 'belanja:3'],
  'kepala cabang tidak menerima harga jual, promo, potongan antar, dan jejak pembetulan bersama');
select public.cek((select isi -> 'data' ->> 'harga' from public.kejadian where isi ->> 'kunci' = 'bahan:1') = '18500', 'kepala cabang menerima harga beli bahan');
select public.cek(public.cabang_aktif(:A) = array[:D1, :D2, :D3]::uuid[], 'kepala cabang tahu cabang yang aktif');

-- Bentuk yang dikirim aplikasi (kesepakatan 26 Des 2026): pindah dan terima dihapus dengan jenis aslinya dan "hapus": true, bukan "batal".
select set_config('tes.saya', :dewi, false);
select public.cek(public.kejadian_kirim(:A, jsonb_build_array(hapus(121, 'pindah:1', '2', '3'), hapus(122, 'terima:9', '1', '2', 'terima'))) = 19, 'pindah dan terima dihapus dengan jenis aslinya');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(hapus(123, 'pindah:9', '1', '2'))), 'bukan cabangmu', 'cabang tujuan tidak menghapus "pindah" cabang asal');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(hapus(123, 'terima:8', '2', '3', 'terima'))), 'bukan cabangmu', 'cabang asal tidak menghapus "terima" cabang tujuan');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(b(123, u || ':1', '2', null, 'harga_jual'))), 'hanya pemilik', 'kepala cabang tidak mengirim ' || u)
  from unnest(array['harga_jual:promo', 'harga_jual:antar', 'harga_jual:ubah']) u;
select set_config('tes.saya', :ibu, false);
select public.cek(public.kejadian_kirim(:A, jsonb_build_array(b(123, 'harga_jual:promo:2', null, null, 'harga_jual'), b(124, 'harga_jual:antar:usaha', null, null, 'harga_jual'),
  b(125, 'harga_jual:ubah:3', null, null, 'harga_jual'), b(126, 'harga_jual:ubah:4', '2', null, 'harga_jual'), hapus(127, 'harga_jual:promo:2', null, null, 'harga_jual'),
  hapus(128, 'pindah:5', '1', '2'))) = 25, 'pemilik mengirim promo, pesan antar, dan jejak perubahan penjualan');
select public.cek((select count(*) from public.kejadian where isi ->> 'kunci' ~ '^harga_jual:(promo|antar|ubah):') = 6, 'pemilik membacanya kembali');
select set_config('tes.saya', :dewi, false);
select public.cek((select array_agg(isi ->> 'kunci' order by urut) from public.kejadian where urut > 17) = array['pindah:1', 'terima:9', 'pindah:5'],
  'kepala cabang menerima penghapusan pindah yang menyangkut cabangnya, tanpa satu pun yang memuat harga jual');
select public.cek(not exists (select from public.kejadian where jenis = 'harga_jual'), 'tidak ada jenis harga_jual di HP kepala cabang');
select public.cek(public.kejadian_kirim(:A, jsonb_build_array(b(129, 'setelan:tim:7', '2', null, 'setelan'), b(140, 'setelan:rutin:7', '2', null, 'setelan'), b(141, 'setelan:ubah:7', '2', null, 'setelan'))) = 28,
  'kepala cabang mengirim catatan tim, belanja rutin, dan jejak perubahannya sendiri');
select public.tolak(format('select public.langganan_baca(%L)', :A), 'bukan pemilik', 'kepala cabang tidak membaca langganan');
select public.tolak(format('select public.cabang_pilih(%L, %L)', :A, :D2), 'bukan pemilik', 'kepala cabang tidak memilih cabang aktif');
select public.cek((select count(*) from public.anggota) = 1 and (select panggilan from public.anggota) = 'Dewi', 'kepala cabang hanya melihat dirinya di daftar anggota');

-- Mengambil "setelah nomor sekian": berurutan, dibatasi, dan tidak ada yang terlewat di antara halaman.
select public.cek((select array_agg(urut) from (select urut from public.kejadian where usaha_id = :A and urut > 0 order by urut limit 4) x) = array[1, 2, 3, 4]::bigint[]
  and (select min(urut) from public.kejadian where usaha_id = :A and urut > 4) = 5, 'halaman berikutnya menyambung');

-- Yang tidak punya hak.
select set_config('tes.saya', :tamu, false);
select public.cek((select count(*) from public.anggota) + (select count(*) from public.kejadian) + (select count(*) from public.usaha) = 0, 'orang luar tidak melihat apa pun setelah 003');
select public.tolak(format('select public.langganan_baca(%L)', :A), 'bukan pemilik', 'orang luar tidak membaca langganan');
select public.tolak(format('select public.cabang_aktif(%L)', :A), 'tidak punya akses', 'orang luar tidak melihat cabang aktif');
select public.tolak(format('select public.cabang_pilih(%L, %L)', :A, :D2), 'bukan pemilik', 'orang luar tidak memilih cabang');
select public.tolak('select * from inti.' || t, 'permission denied', 'tabel tertutup: ' || t) from unnest(array['setelan', 'pakai', 'langganan', 'uji_coba']) t;
select public.tolak('update inti.setelan set langganan_berlaku = true', 'permission denied', 'batas langganan tidak bisa dinyalakan dari luar');
select public.tolak(format('select public.tulis(%L, %L, ''t'', ''usaha'', ''aktif'', 30)', :A, :ibu), 'permission denied', 'hasil langganan tidak bisa ditulis pengguna');
select public.tolak('select inti.jaga(''x'', 1, 1, ''1 day'')', 'permission denied', 'penghitung tidak bisa dipanggil langsung');
select public.tolak(format('select inti.usaha_nama(%L, %L)', :A, 'X'), 'permission denied', 'pintu lama tidak bisa dipanggil langsung');
set role anon;
select public.tolak(format('select public.' || f, :A), 'permission denied', 'tanpa akun: ' || f) from unnest(array['langganan_baca(%L)', 'cabang_aktif(%L)', 'cabang_pilih(%1$L, %1$L)', 'usaha_nama(%L, ''x'')',
  'kejadian_kirim(%L, ''[]'')', 'undangan_batal(%1$L, %1$L)', 'anggota_keluar(%1$L, %1$L)', 'cabang_tambah(%1$L, %1$L, ''x'')', 'uji_mulai()', 'usaha_buat(%1$L, ''x'', %1$L, ''x'')',
  'undangan_buat(%1$L, %1$L, ''x'', ''x'')', 'undangan_terima(''x'')', 'cabang_ubah(%1$L, %1$L, ''x'', true)']) f;
select public.tolak('select * from inti.langganan', 'permission denied', 'tanpa akun: tabel langganan');
reset role;
select public.cek(not exists (select from pg_proc p join pg_namespace s on s.oid = p.pronamespace where s.nspname = 'inti' and p.proname not in ('pemilik', 'cabangku')
  and (has_function_privilege('authenticated', p.oid, 'execute') or has_function_privilege('anon', p.oid, 'execute'))), 'semua fungsi di skema inti tertutup, kecuali dua yang dipakai RLS');

-- Pembatas: antrean besar lewat, yang berlebihan ditahan, dan lancar lagi di jendela berikutnya.
set role authenticated;
select set_config('tes.saya', :ibu, false);
do $$ declare p int; d jsonb; begin
  for p in 1..40 loop
    select jsonb_agg(jsonb_build_object('id', gen_random_uuid(), 'jenis', 'belanja', 'terjadi', now() - interval '7 days', 'cabang_id', 'c1000000-0000-0000-0000-000000000000', 'cabang_ke', null,
      'isi', jsonb_build_object('kunci', 'belanja:' || p || '-' || i, 'data', repeat('x', 300)))) into d from generate_series(1, 500) i;
    perform public.kejadian_kirim('b1000000-0000-0000-0000-000000000000', d);
  end loop;
end $$;
select public.cek((select urut from public.usaha where id = :A) = 20028, 'antrean 20.000 catatan terkirim tanpa ditahan');
reset role;
select public.cek((select banyak from inti.pakai where orang = :ibu and hal = 'catatan') = 20017 and (select banyak from inti.pakai where orang = :ibu and hal = 'kirim') = 42, 'yang dihitung hanya kiriman yang diterima');
update inti.pakai set banyak = 3000 where orang = :ibu and hal = 'kirim';
set role authenticated;
select public.gagal(format('select public.kejadian_kirim(%L, %L)', :A, '[]'), 'PT429', 'panggilan berlebihan dijawab 429');
select public.gagal(format('select public.kejadian_kirim(%L, %L)', :A, '[]'), 'PT429', 'yang ditolak tidak menambah hitungan');
reset role;
select public.cek((select banyak from inti.pakai where orang = :ibu and hal = 'kirim') = 3000, 'hitungannya tetap');
update inti.pakai set mulai = mulai - interval '1 hour' where orang = :ibu and hal = 'kirim';
update inti.pakai set banyak = 100000 where orang = :ibu and hal = 'catatan';
set role authenticated;
select public.gagal(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(k(130, 'belanja', '1'))), 'PT429', 'jumlah catatan per hari dibatasi');
reset role;
update inti.pakai set mulai = mulai - interval '1 day' where orang = :ibu and hal = 'catatan';
update inti.pakai set banyak = 50 * 1024 * 1024 where orang = :ibu and hal = 'isi';
set role authenticated;
select public.gagal(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(k(130, 'belanja', '1'))), 'PT429', 'besar catatan per hari dibatasi');
reset role;
update inti.pakai set mulai = mulai - interval '1 day' where orang = :ibu and hal = 'isi';
set role authenticated;
select public.cek(public.kejadian_kirim(:A, jsonb_build_array(k(130, 'belanja', '1'))) = 20029, 'lancar lagi di jendela berikutnya');
reset role;
update inti.pakai set banyak = 120 where orang = :ibu and hal = 'atur';
set role authenticated;
select public.gagal(format('select public.usaha_nama(%L, %L)', :A, 'X'), 'PT429', 'mengatur usaha dibatasi');
select public.gagal(format('select public.undangan_buat(%L, %L, %L, %L)', :A, :D3, 'X', repeat('q', 40)), 'PT429', 'membuat undangan dibatasi');
select set_config('tes.saya', :tamu, false);
do $$ begin for i in 1..60 loop perform public.undangan_lihat(repeat('z', 40)); end loop; end $$;
select public.gagal('select public.undangan_lihat(repeat(''z'', 40))', 'PT429', 'menebak undangan dibatasi');
select public.gagal('select public.undangan_terima(repeat(''z'', 40))', 'PT429', 'menerima undangan ikut dibatasi');
reset role;
update inti.pakai set mulai = mulai - interval '3 days' where orang = :ibu;
select inti.bersihkan();
select public.cek(not exists (select from inti.pakai where orang = :ibu) and exists (select from inti.pakai where orang = :tamu), 'hanya hitungan lama yang dihapus');

-- Masa coba: sekali per akun, yang lebih dulu yang dipakai.
set role authenticated;
select set_config('tes.saya', :ibu, false);
select public.cek(public.uji_mulai() between now() + interval '13 days 23 hours' and now() + interval '14 days', 'masa coba 14 hari');
select public.cek(public.uji_mulai(now() - interval '3 days') = now() + interval '11 days', 'awal masa coba di HP yang lebih dulu dipakai') where now() - interval '3 days' > '2026-12-01';
select public.cek(public.uji_mulai(now() + interval '9 days') < now() + interval '14 days', 'awal di masa depan tidak memperpanjang');
select public.cek(public.uji_mulai('2020-01-01') > now(), 'jam HP yang rusak tidak menghabiskan masa coba');
select public.cek((select paket = 'pro' and keadaan = 'uji' and uji_sampai > now() and berakhir is null and batas_cabang = 3 from public.langganan_baca(:A)), 'masa coba dianggap Pro');
reset role;

-- Batas langganan dinyalakan.
update inti.setelan set langganan_berlaku = true;
set role authenticated;
select public.cek((select berlaku and paket = 'pro' and batas_cabang = 1 and cabang_aktif = array[:D1]::uuid[] from public.langganan_baca(:A)), 'masa coba Pro: satu cabang, yang tertua tetap aktif');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(k(131, 'belanja', '2'))), 'cabang dikunci', 'cabang lain hanya bisa dibaca');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(b(131, 'setelan:tim:9', '2', null, 'setelan'))), 'cabang dikunci', 'setelan cabang terkunci ikut ditolak');
select public.cek(public.kejadian_kirim(:A, jsonb_build_array(k(120, 'belanja', '2'))) = 20029, 'kiriman ulang ke cabang terkunci tidak ditolak');
select public.cek(public.kejadian_kirim(:A, jsonb_build_array(k(131, 'belanja', '1'), k(132, 'bahan'), k(133, 'pindah', '1', '2'))) = 20032, 'cabang aktif dan menu bersama tetap bisa dicatat');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(b(134, 'terima:5', '1', '2', 'terima'))), 'cabang dikunci', 'cabang terkunci tidak menerima bahan');
select public.cek((select count(*) from public.kejadian where cabang_id = :D2) > 0, 'catatan cabang terkunci tetap terbaca');
select public.gagal(format('select public.cabang_tambah(%L, %L, %L)', :A, :D2, 'Timur'), '23505', 'kiriman ulang cabang tetap dikenali setelah paket habis');
select public.tolak(format('select public.cabang_tambah(%L, %L, %L)', :A, gen_random_uuid(), 'Baru'), 'batas cabang', 'tidak bisa menambah cabang');
select public.cabang_pilih(:A, :D2);
select public.cek(public.cabang_aktif(:A) = array[:D2]::uuid[], 'pemilik memilih cabang yang tetap aktif');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(k(135, 'belanja', '1'))), 'cabang dikunci', 'cabang yang tidak dipilih menjadi terkunci');
select public.tolak(format('select public.cabang_pilih(%L, %L)', :A, gen_random_uuid()), 'cabang tidak ada', 'memilih cabang yang tidak ada ditolak');
select set_config('tes.saya', :dewi, false);
select public.cek(public.kejadian_kirim(:A, jsonb_build_array(k(136, 'hitung', '2'))) = 20033, 'kepala cabang yang dipilih tetap mencatat');
select set_config('tes.saya', :ibu, false);
select public.cabang_pilih(:A, :D3);
select set_config('tes.saya', :dewi, false);
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, jsonb_build_array(k(137, 'hitung', '2'))), 'cabang dikunci', 'kepala cabang terkunci mendapat pesan yang jelas');

-- Langganan dari Google Play.
set role service_role;
select public.cek(tulis(:A, :tamu, 'beli-1', 'usaha', 'aktif', 30) = 'bukan pemilik', 'langganan hanya untuk pemilik usaha');
select public.cek(tulis(:A, :ibu, 'beli-1', 'usaha', 'aktif', 30, akun => encode(sha256(convert_to(:ibu, 'UTF8')), 'hex')) = 'tersimpan', 'langganan Usaha tersimpan');
select public.cek(tulis(:A, :ibu, 'beli-1', 'usaha', 'habis', -1, diperiksa => now() - interval '1 hour') = 'diabaikan', 'hasil periksa yang lebih lama diabaikan');
reset role; set role authenticated;
select set_config('tes.saya', :ibu, false);
select public.cek((select paket = 'usaha' and keadaan = 'aktif' and berakhir > now() and batas_cabang = 3 and cardinality(cabang_aktif) = 3 and produk = 'kloply_usaha' and paket_dasar = 'monthly'
  from public.langganan_baca(:A)), 'paket Usaha membuka tiga cabang lagi');
select public.cek((select batas_cabang from public.usaha where id = :A) = 3, 'batas_cabang ikut ditulis');
select public.cek(public.kejadian_kirim(:A, jsonb_build_array(k(138, 'belanja', '1'))) = 20034, 'cabang yang tadinya terkunci langsung bisa dicatat');
select public.usaha_buat(:B, 'Kopi Ibu 2', 'c8000000-0000-0000-0000-000000000000', 'Pusat');
set role service_role;
select public.cek(tulis(:B, :ibu, 'beli-1', 'usaha', 'aktif', 30) = 'usaha lain', 'satu langganan tidak dipakai dua usaha');
select public.cek(tulis(:B, :ibu, 'beli-9', 'pro', 'aktif', 30, untuk => :A) = 'usaha lain', 'langganan yang dibeli untuk usaha lain tidak diambil diam-diam');
select public.cek(tulis(null, null, 'beli-9', 'pro', 'aktif', 30, untuk => :A, akun => 'salah') = 'tidak dikenal', 'pemberitahuan dengan tanda akun yang salah diabaikan');
select public.cek(tulis(null, null, 'beli-9', 'pro', 'aktif', 30) = 'tidak dikenal', 'pemberitahuan tanpa pemilik diabaikan');
reset role; set role authenticated; select set_config('tes.saya', :tamu, false);
select public.usaha_buat('b3000000-0000-0000-0000-000000000000', 'Usaha tamu', 'c7000000-0000-0000-0000-000000000000', 'Pusat');
reset role; set role service_role;
select public.cek(tulis('b3000000-0000-0000-0000-000000000000', :tamu, 'beli-1', 'usaha', 'aktif', 30) = 'akun lain', 'token yang sudah dipakai akun lain ditolak');
select public.cek(tulis('b3000000-0000-0000-0000-000000000000', :tamu, 'beli-8', 'usaha', 'aktif', 30, akun => encode(sha256(convert_to(:ibu, 'UTF8')), 'hex')) = 'akun lain', 'pembelian dari akun lain ditolak');
select public.cek(tulis('b3000000-0000-0000-0000-000000000000', :tamu, 'beli-8', 'pro', 'aktif', 30, akun => repeat('0', 64)) = 'tersimpan', 'akun pembelinya sudah dihapus: boleh dipakai lagi');
-- Ganti paket, perpanjangan, dan dua pembelian.
select public.cek(tulis(:A, :ibu, 'beli-2', 'pro', 'tertunda', null, 'beli-1') = 'diabaikan', 'ganti paket yang belum dibayar tidak menghentikan yang berjalan');
select public.cek(tulis(:A, :ibu, 'beli-3', 'pro', 'aktif', 60) = 'diabaikan', 'pembelian kedua yang lebih rendah diabaikan');
select public.cek(tulis(null, null, 'beli-2', 'pro', 'aktif', 30, 'beli-1') = 'tersimpan', 'turun paket menggantikan yang lama');
select public.cek(tulis(null, null, 'beli-1', 'usaha', 'habis', -1) = 'tidak dikenal', 'pemberitahuan untuk token lama tidak mengubah apa pun');
reset role;
select public.cek((select paket from inti.paket(:A)) = 'pro' and (select batas_cabang from public.usaha where id = :A) = 1 and inti.cabang_aktif(:A) = array[:D3]::uuid[], 'turun ke Pro: cabang yang dipilih tetap aktif');
set role service_role;
select public.cek(tulis(:B, :ibu, 'beli-2', 'pro', 'aktif', 30, pindah => true) = 'tersimpan', 'pemilik memindahkan langganannya ke usaha lain');
reset role;
select public.cek(not exists (select from inti.langganan where usaha_id = :A) and exists (select from inti.langganan where usaha_id = :B), 'usaha lama melepas langganannya');
set role service_role;
select public.cek(tulis(null, null, 'beli-4', 'usaha', 'aktif', -0.5, untuk => :A, akun => encode(sha256(convert_to(:ibu, 'UTF8')), 'hex')) = 'tersimpan', 'pemberitahuan datang lebih dulu daripada aplikasi');
reset role;
select public.cek((select paket from inti.paket(:A)) = 'usaha', 'perpanjangan yang terlambat kurang dari sehari tidak mengunci');
set role service_role; select public.cek(tulis(null, null, 'beli-4', 'usaha', 'berhenti', -0.5) = 'tersimpan', 'langganan dibatalkan'); reset role;
delete from inti.uji_coba where orang = :ibu;
select public.cek((select paket = 'gratis' and keadaan = 'habis' from inti.paket(:A)), 'yang dibatalkan berakhir tepat waktu');
set role service_role; select public.cek(tulis(null, null, 'beli-4', 'usaha', 'tenggang', 3) = 'tersimpan', 'masa tenggang'); reset role;
select public.cek((select paket = 'usaha' and keadaan = 'tenggang' from inti.paket(:A)), 'masa tenggang tetap terbuka');
set role service_role; select public.cek(tulis(null, null, 'beli-4', 'usaha', 'ditahan', -1) = 'tersimpan', 'pembayaran gagal'); reset role;
select public.cek((select paket = 'gratis' and keadaan = 'ditahan' from inti.paket(:A)) and (select count(*) from public.kejadian where usaha_id = :A) = 20034, 'langganan ditahan: kembali gratis, tidak ada catatan yang hilang');
insert into inti.uji_coba values (:ibu, now() - interval '15 days');
select public.cek((select paket from inti.paket(:A)) = 'gratis', 'masa coba yang lewat tidak dihitung');

-- Dikeluarkan: daftar anggotanya kosong tanpa galat, sama seperti catatannya.
set role authenticated;
select set_config('tes.saya', :ibu, false);
select public.cek((select count(*) from public.anggota where usaha_id = :A and orang = :dewi and cabang_id = :D2 and masuk <= now()) = 1, 'pemilik melihat panggilan, cabang, dan waktu masuk');
select public.cek(public.anggota_keluar(:A, :dewi), 'kepala cabang dikeluarkan lewat pintu baru');
select set_config('tes.saya', :dewi, false);
select public.cek((select count(*) from public.anggota where usaha_id = :A and orang = :dewi) = 0 and (select count(*) from public.kejadian where usaha_id = :A) = 0, 'yang dikeluarkan membaca daftar kosong');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :A, '[]'), 'tidak punya akses', 'kirimannya ditolak dengan pesan yang jelas');
select public.tolak(format('select public.cabang_aktif(%L)', :A), 'tidak punya akses', 'cabang aktif ikut tertutup');

-- Menghapus usaha melepas langganan dan menyimpan awal masa coba; menghapus akun menghapus semuanya.
select set_config('tes.saya', :ibu, false);
select public.cek(public.usaha_hapus(:A), 'usaha dengan langganan bisa dihapus');
reset role;
select public.cek(not exists (select from inti.langganan where usaha_id = :A) and exists (select from inti.uji_coba where orang = :ibu), 'awal masa coba tidak ikut terhapus bersama usaha');
set role authenticated;
select public.akun_hapus();
reset role;
select public.cek(not exists (select from auth.users where id = :ibu) and not exists (select from public.usaha where pemilik = :ibu) and not exists (select from inti.uji_coba where orang = :ibu)
  and not exists (select from inti.pakai where orang = :ibu) and not exists (select from inti.langganan where usaha_id = :B), 'hapus akun tidak menyisakan apa pun');
