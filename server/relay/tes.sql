-- Dijalankan di Postgres kosong oleh .github/workflows/relay.yml, bukan di proyek Supabase.
\set ON_ERROR_STOP on
create role anon nologin;
create role authenticated nologin;
\ir 001_relay.sql
create function pg_temp.cek(benar boolean, nama text) returns void language plpgsql as $$
begin if benar is not true then raise exception 'GAGAL: %', nama; end if; raise notice 'lolos: %', nama; end $$;
\set k 'karyawan-0123456789-0123456789-0123456789'
\set p 'pemilik-0123456789-0123456789-0123456789'
\set d 'dimas-0123456789-0123456789-0123456789-01'
\set r 'rina-0123456789-0123456789-0123456789-012'

set role anon;
select pg_temp.cek(public.relay_buat(:'k', :'p', 'sandi-tugas') = now() + interval '12 hours', 'link berlaku 12 jam');
reset role;
select l.dibuat + interval '12 hours' as batas from relay.link l \gset
set role anon;
select pg_temp.cek(public.relay_buat(:'k', :'p', 'sandi-tugas') = :'batas', 'permintaan yang diulang menghasilkan link yang sama');
select pg_temp.cek((select tugas from public.relay_buka(:'k')) = 'sandi-tugas', 'karyawan membuka tugas');
select pg_temp.cek(not exists (select from public.relay_buka(:'p')), 'token pemilik tidak membuka tugas');
select pg_temp.cek(not exists (select from public.relay_ambil(:'p')), 'belum ada hasil');
select pg_temp.cek(public.relay_kirim(:'k', :'d', 'hasil-dimas') = 'terima', 'hasil terkirim');
select pg_temp.cek(public.relay_kirim(:'k', :'d', 'hasil-dimas-2') = 'terima', 'pengirim yang sama membetulkan');
select pg_temp.cek((select string_agg(hasil, ',') from public.relay_ambil(:'p')) = 'hasil-dimas-2', 'hanya yang terbaru yang tersimpan');
select pg_temp.cek(public.relay_kirim(:'k', :'r', 'hasil-rina') = 'terima', 'orang kedua tidak menimpa');
select pg_temp.cek((select count(distinct pengirim) from public.relay_ambil(:'p')) = 2, 'pemilik melihat keduanya');
select pg_temp.cek(not exists (select from public.relay_ambil(:'k')), 'karyawan tidak bisa membaca hasil');
select pg_temp.cek(public.relay_kirim(:'k', repeat('a', 32) || g, 'x') = 'terima', 'orang ke-' || g) from generate_series(3, 5) g;
select pg_temp.cek(public.relay_kirim(:'k', repeat('b', 32), 'x') = 'penuh', 'orang keenam ditolak');
select pg_temp.cek(public.relay_kirim(:'k', :'d', 'hasil-dimas-3') = 'terima', 'yang sudah ikut tetap bisa membetulkan');
select pg_temp.cek(not public.relay_hapus(:'k'), 'karyawan tidak bisa menghapus');
select pg_temp.cek(public.relay_hapus(:'p'), 'pemilik menghapus setelah menyetujui');
select pg_temp.cek(not exists (select from public.relay_ambil(:'p')), 'hasil sudah tidak ada');
select pg_temp.cek(not exists (select from public.relay_buka(:'k')), 'link mati setelah dihapus');
select pg_temp.cek(public.relay_kirim(:'k', :'d', 'x') = 'habis', 'kiriman ke link yang dihapus ditolak');

do $$ begin perform * from relay.link; raise exception 'GAGAL: tabel terbaca';
exception when insufficient_privilege then raise notice 'lolos: tabel tertutup'; end $$;
do $$ begin perform relay.bersihkan(); raise exception 'GAGAL: pembersih terbuka';
exception when insufficient_privilege then raise notice 'lolos: pembersih tertutup'; end $$;
do $$ begin perform public.relay_buat('pendek', repeat('p', 40), 'x'); raise exception 'GAGAL: token pendek diterima';
exception when raise_exception then if sqlerrm like 'GAGAL%' then raise; end if; raise notice 'lolos: token pendek ditolak'; end $$;
do $$ begin perform public.relay_buat(repeat('a', 40), repeat('b', 40), repeat('x', 65537)); raise exception 'GAGAL: isi besar diterima';
exception when check_violation then raise notice 'lolos: isi terlalu besar ditolak'; end $$;
select public.relay_buat(repeat('c', 40), repeat('d', 40), 'x');
do $$ begin perform public.relay_buat(repeat('c', 40), repeat('e', 40), 'x'); raise exception 'GAGAL: link orang lain terambil';
exception when raise_exception then if sqlerrm like 'GAGAL%' then raise; end if; raise notice 'lolos: token yang sudah dipakai ditolak'; end $$;

-- Pembatas: dihitung per alamat, dan alamatnya sendiri tidak tersimpan.
select set_config('request.headers', '{"cf-connecting-ip":"203.0.113.7","x-forwarded-for":"10.0.0.1"}', false);
do $$ declare i integer; begin
  for i in 1..60 loop perform public.relay_buat(repeat('f', 40) || i, repeat('g', 40) || i, 'x'); end loop;
  begin
    perform public.relay_buat(repeat('f', 40) || 61, repeat('g', 40) || 61, 'x');
    raise exception 'GAGAL: permintaan ke-61 diterima';
  exception when sqlstate 'PT429' then raise notice 'lolos: permintaan ke-61 ditolak'; end;
end $$;
select set_config('request.headers', '{"cf-connecting-ip":"203.0.113.8"}', false);
select pg_temp.cek(public.relay_buat(repeat('h', 40), repeat('i', 40), 'x') is not null, 'alamat lain tidak ikut terhenti');

reset role;
select pg_temp.cek(not exists (select from relay.pakai where alamat = sha256('203.0.113.7')), 'alamat tidak bisa dicocokkan tanpa garam');
truncate relay.link cascade;
insert into relay.link (token_hash, pemilik_hash, tugas, dibuat) values
  (relay.sidik('jam13'), relay.sidik('p13'), 'x', now() - interval '13 hours'),
  (relay.sidik('jam25'), relay.sidik('p25'), 'x', now() - interval '25 hours'),
  (relay.sidik('hari6'), relay.sidik('p6'), 'x', now() - interval '6 days'),
  (relay.sidik('hari8'), relay.sidik('p8'), 'x', now() - interval '8 days');
insert into relay.hasil (token_hash, pengirim_hash, hasil) values (relay.sidik('hari6'), 'a', 'h'), (relay.sidik('hari8'), 'a', 'h');
insert into relay.pakai values ('lama', date_trunc('hour', now()) - interval '1 hour', 9);
create temp table garam_lama as select isi from relay.garam;
select pg_temp.cek(not exists (select from public.relay_buka('jam13')), 'link mati setelah 12 jam');
select pg_temp.cek(public.relay_kirim('jam25', :'d', 'h') = 'habis', 'kiriman setelah 24 jam ditolak');
select pg_temp.cek(public.relay_kirim('jam13', :'d', 'h') = 'terima', 'kiriman tanpa sinyal masih diterima');
select pg_temp.cek(relay.bersihkan() = 2, 'pembersih menghapus dua yang lewat batas');
select pg_temp.cek((select count(*) from relay.link) = 2, 'dua yang belum lewat batas tetap ada');
select pg_temp.cek(not exists (select from relay.pakai where alamat = 'lama'), 'hitungan pembatas yang lama terhapus');
select pg_temp.cek((select isi from relay.garam) <> (select isi from garam_lama), 'garam diganti');
