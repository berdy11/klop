-- Dijalankan di Postgres kosong oleh .github/workflows/relay.yml, bukan di proyek Supabase.
\set ON_ERROR_STOP on
create role anon nologin;
\ir 001_relay.sql
create function pg_temp.cek(benar boolean, nama text) returns void language plpgsql as $$
begin if benar is not true then raise exception 'GAGAL: %', nama; end if; raise notice 'lolos: %', nama; end $$;
\set k 'karyawan-0123456789-0123456789-0123456789'
\set p 'pemilik-0123456789-0123456789-0123456789'

set role anon;
select pg_temp.cek(public.relay_buat(:'k', :'p', 'sandi-tugas') = now() + interval '12 hours', 'link berlaku 12 jam');
select pg_temp.cek((select tugas from public.relay_buka(:'k')) = 'sandi-tugas', 'karyawan membuka tugas');
select pg_temp.cek(not exists (select from public.relay_buka(:'p')), 'token pemilik tidak membuka tugas');
select pg_temp.cek(not exists (select from public.relay_ambil(:'p')), 'belum ada hasil');
select pg_temp.cek(public.relay_kirim(:'k', 'sandi-hasil'), 'hasil terkirim');
select pg_temp.cek(not public.relay_kirim(:'k', 'diubah'), 'kiriman kedua ditolak');
select pg_temp.cek(not exists (select from public.relay_buka(:'k')), 'link mati setelah dikirim');
select pg_temp.cek(not exists (select from public.relay_ambil(:'k')), 'karyawan tidak bisa membaca hasil');
select pg_temp.cek((select hasil from public.relay_ambil(:'p')) = 'sandi-hasil', 'pemilik mengambil hasil');
select pg_temp.cek(not public.relay_hapus(:'k'), 'karyawan tidak bisa menghapus');
select pg_temp.cek(public.relay_hapus(:'p'), 'pemilik menghapus setelah menerima');
select pg_temp.cek(not exists (select from public.relay_ambil(:'p')), 'hasil sudah tidak ada');

do $$ begin perform * from relay.kiriman; raise exception 'GAGAL: tabel terbaca';
exception when insufficient_privilege then raise notice 'lolos: tabel tertutup'; end $$;
do $$ begin perform relay.bersihkan(); raise exception 'GAGAL: pembersih terbuka';
exception when insufficient_privilege then raise notice 'lolos: pembersih tertutup'; end $$;
do $$ begin perform public.relay_buat('pendek', repeat('p', 40), 'x'); raise exception 'GAGAL: token pendek diterima';
exception when raise_exception then if sqlerrm like 'GAGAL%' then raise; end if; raise notice 'lolos: token pendek ditolak'; end $$;
do $$ begin perform public.relay_buat(repeat('a', 40), repeat('b', 40), repeat('x', 32769)); raise exception 'GAGAL: isi besar diterima';
exception when check_violation then raise notice 'lolos: isi terlalu besar ditolak'; end $$;

reset role;
insert into relay.kiriman (token_hash, pemilik_hash, tugas, hasil, dibuat) values
  (relay.sidik('jam13'), relay.sidik('p13'), 'x', null, now() - interval '13 hours'),
  (relay.sidik('jam25'), relay.sidik('p25'), 'x', null, now() - interval '25 hours'),
  (relay.sidik('hari6'), relay.sidik('p6'), 'x', 'h', now() - interval '6 days'),
  (relay.sidik('hari8'), relay.sidik('p8'), 'x', 'h', now() - interval '8 days');
select pg_temp.cek(not exists (select from public.relay_buka('jam13')), 'link mati setelah 12 jam');
select pg_temp.cek(not public.relay_kirim('jam25', 'h'), 'kiriman setelah 24 jam ditolak');
select pg_temp.cek(public.relay_kirim('jam13', 'h'), 'kiriman tanpa sinyal masih diterima');
select pg_temp.cek(relay.bersihkan() = 2, 'pembersih menghapus dua yang lewat batas');
select pg_temp.cek((select count(*) from relay.kiriman) = 2, 'dua yang belum lewat batas tetap ada');
