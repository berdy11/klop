-- Seluruh tes 001 + 002 + 003, lalu isi 004. Dijalankan di Postgres kosong oleh .github/workflows/usaha.yml.
\ir tes_003.sql
reset role;
\ir 004_bantuan_baca.sql
update inti.setelan set langganan_berlaku = false;
insert into auth.users values ('90000000-0000-0000-0000-000000000000'), ('91000000-0000-0000-0000-000000000000');
set role authenticated;
select set_config('tes.saya', '90000000-0000-0000-0000-000000000000', false);
select public.cek(public.baca_mulai(true) = 'boleh', 'foto boleh selama batas langganan mati');
select public.cek((select count(*) from generate_series(1, 9) where public.baca_mulai(false) = 'boleh') = 9, 'sepuluh bacaan sehari');
select public.gagal('select public.baca_mulai(false)', 'PT429', 'yang kesebelas ditolak');
select public.gagal('select public.baca_catat(1)', '42501', 'pengguna tidak bisa menulis biaya');
select public.gagal('select * from inti.baca', '42501', 'catatan biaya tidak terbaca pengguna');
reset role;
update inti.setelan set langganan_berlaku = true;
set role authenticated;
select set_config('tes.saya', '91000000-0000-0000-0000-000000000000', false);
select public.cek(public.baca_mulai(true) = 'pro', 'foto hanya untuk paket berbayar');
select public.cek(public.baca_mulai(false) = 'boleh', 'file tetap boleh di paket gratis');
reset role;
set role service_role;
select public.baca_catat(200000);
select public.baca_catat(130000);
reset role;
select public.cek((select banyak = 2 and biaya = 330000 from inti.baca), 'biaya hari ini dijumlahkan');
set role authenticated;
select public.cek(public.baca_mulai(false) = 'penuh', 'berhenti saat belanja hari ini habis');
select set_config('tes.saya', '', false);
select public.tolak('select public.baca_mulai(false)', 'belum masuk', 'tanpa akun ditolak');
reset role;
