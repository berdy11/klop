-- Dijalankan di Postgres kosong oleh .github/workflows/usaha.yml, bukan di proyek Supabase.
\set ON_ERROR_STOP on
-- Dengan -v tiga=1, seluruh tes ini diulang di atas 003 (dipanggil tes_003.sql).
select format('create role %I nologin', r) from unnest(array['anon', 'authenticated', 'service_role']) r where not exists (select from pg_roles where rolname = r) \gexec
create schema auth; grant usage on schema auth to anon, authenticated;
create table auth.users (id uuid primary key);
create function auth.uid() returns uuid language sql stable as $$ select nullif(current_setting('tes.saya', true), '')::uuid $$;
\ir 001_usaha.sql
\ir 002_akun_cadangan.sql
\if :{?tiga}
\ir 003_batas_dan_langganan.sql
\endif
create function public.cek(benar boolean, nama text) returns void language plpgsql as $$
begin if benar is not true then raise exception 'GAGAL: %', nama; end if; raise notice 'lolos: %', nama; end $$;
create function public.tolak(perintah text, pesan text, nama text) returns void language plpgsql as $$
begin
  begin execute perintah; exception when others then
    if sqlerrm not like '%' || pesan || '%' then raise exception 'GAGAL: % (pesan lain: %)', nama, sqlerrm; end if;
    raise notice 'lolos: %', nama; return; end;
  raise exception 'GAGAL: % (tidak ditolak)', nama;
end $$;
create function public.k(n int, jenis text, c text default null, ke text default null) returns jsonb language sql as $$
  select jsonb_build_object('id', format('00000000-0000-0000-0000-%s', lpad(n::text, 12, '0')), 'jenis', jenis, 'terjadi', now(), 'isi', jsonb_build_object('n', n),
    'cabang_id', format('c%s000000-0000-0000-0000-000000000000', c), 'cabang_ke', case when ke is not null then format('c%s000000-0000-0000-0000-000000000000', ke) end)
    || case when c is null then '{"cabang_id":null}'::jsonb else '{}'::jsonb end $$;
\set U '''a1000000-0000-0000-0000-000000000000'''
\set V '''a2000000-0000-0000-0000-000000000000'''
\set C1 '''c1000000-0000-0000-0000-000000000000'''
\set C2 '''c2000000-0000-0000-0000-000000000000'''
\set C3 '''c3000000-0000-0000-0000-000000000000'''
\set C9 '''c9000000-0000-0000-0000-000000000000'''
\set pemilik '''10000000-0000-0000-0000-000000000000'''
\set rina '''20000000-0000-0000-0000-000000000000'''
\set asing '''30000000-0000-0000-0000-000000000000'''
insert into auth.users values (:pemilik), (:rina), (:asing);

set role authenticated;
select set_config('tes.saya', :pemilik, false);
select public.usaha_buat(:U, 'Kedai Teduh', :C1, 'Dago');
select public.cabang_tambah(:U, :C2, 'Buah Batu');
select public.tolak(format('select public.cabang_tambah(%L, %L, %L)', :U, :C3, ' dago '), 'cabang_nama', 'nama cabang kembar ditolak');
select public.cabang_tambah(:U, :C3, 'Antapani');
select public.tolak(format('select public.cabang_tambah(%L, %L, %L)', :U, gen_random_uuid(), 'Keempat'), 'batas cabang', 'batas cabang dijaga');
select public.cek(public.kejadian_kirim(:U, jsonb_build_array(k(1, 'bahan'), k(2, 'resep'), k(3, 'harga_jual'), k(4, 'belanja', '1'), k(5, 'belanja', '2'), k(6, 'pindah', '1', '2'), k(7, 'pindah', '1', '3'))) = 7, 'pemilik mengirim tujuh catatan');
select public.cek(public.kejadian_kirim(:U, jsonb_build_array(k(4, 'belanja', '1'))) = 7, 'kiriman ulang tidak dobel');
select public.usaha_nama(:U, ' Kedai Senja ');
select public.cek((select nama from public.usaha) = 'Kedai Senja', 'nama usaha bisa diganti');
select public.undangan_buat(:U, :C2, 'Rina', repeat('r', 40)) > now() as undangan;
select public.tolak(format('select public.undangan_buat(%L, %L, %L, %L)', :U, :C2, 'Rina', 'pendek'), 'kode tidak sah', 'kode pendek ditolak');

select set_config('tes.saya', :asing, false);
select public.cek((select count(*) from public.usaha) + (select count(*) from public.cabang) + (select count(*) from public.anggota) + (select count(*) from public.kejadian) = 0, 'orang luar tidak melihat apa pun');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :U, jsonb_build_array(k(20, 'belanja', '1'))), 'tidak punya akses', 'orang luar tidak bisa mengirim');
select public.tolak(format('select public.usaha_hapus(%L)', :U), 'bukan pemilik', 'orang luar tidak bisa menghapus');
select public.tolak(format('select public.usaha_nama(%L, %L)', :U, 'X'), 'bukan pemilik', 'orang luar tidak bisa mengganti nama');
select public.tolak('select public.undangan_terima(repeat(''x'', 40))', 'undangan tidak berlaku', 'kode tebakan ditolak');
select public.usaha_buat(:V, 'Usaha lain', :C9, 'Pusat');
select public.cek(public.kejadian_kirim(:V, jsonb_build_array(k(22, 'belanja', '9'))) = 1, 'nomor urut terpisah per usaha');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :V, jsonb_build_array(k(21, 'belanja', '1'))), 'foreign key', 'cabang usaha lain ditolak');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :V, jsonb_build_array(k(4, 'belanja', '9'))), 'id sudah dipakai', 'id milik usaha lain ditolak');

select set_config('tes.saya', :rina, false);
select public.cek((select nama_cabang from public.undangan_lihat(repeat('r', 40))) = 'Buah Batu', 'undangan bisa dilihat dulu');
select public.cek(public.undangan_terima(repeat('r', 40)) = :U, 'undangan diterima');
select public.tolak('select public.undangan_terima(repeat(''r'', 40))', 'undangan tidak berlaku', 'undangan hanya sekali pakai');
select public.cek((select array_agg(urut order by urut) from public.kejadian) = array[1, 2, 5, 6]::bigint[], 'kepala cabang melihat cabangnya, resep bersama, dan kiriman masuk; bukan harga jual');
select public.cek((select count(*) from public.usaha) = 1 and (select count(*) from public.cabang) = 3, 'kepala cabang melihat nama cabang');
select public.cek(public.kejadian_kirim(:U, jsonb_build_array(k(8, 'hitung', '2'), k(9, 'terima', '1', '2'), k(10, 'pindah', '2', '3'))) = 10, 'kepala cabang mencatat cabangnya');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :U, jsonb_build_array(k(11, 'belanja', '1'))), 'bukan cabangmu', 'cabang lain ditolak');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :U, jsonb_build_array(k(11, 'pindah', '1', '2'))), 'bukan cabangmu', 'mengirim atas nama cabang lain ditolak');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :U, jsonb_build_array(k(11, 'terima', '1', '3'))), 'bukan cabangmu', 'menerima untuk cabang lain ditolak');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :U, jsonb_build_array(k(11, 'resep', '2'))), 'hanya pemilik', 'resep hanya diubah pemilik');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :U, jsonb_build_array(k(12, 'hitung', '2'), k(13, 'belanja', '1'))), 'bukan cabangmu', 'kiriman campuran ditolak');
select public.cek((select max(urut) from public.kejadian) = 10 and not exists (select from public.kejadian where isi ->> 'n' = '12'), 'kiriman yang ditolak tidak tersimpan sebagian');
select public.tolak(format('select public.undangan_buat(%L, %L, %L, %L)', :U, :C2, 'X', repeat('z', 40)), 'bukan pemilik', 'kepala cabang tidak bisa mengundang');
select public.tolak(format('select public.cabang_ubah(%L, %L, %L, false)', :U, :C2, 'X'), 'bukan pemilik', 'kepala cabang tidak bisa mengubah cabang');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :U, jsonb_build_array(k(23, 'setelan'))), 'hanya pemilik', 'kepala cabang tidak bisa mengubah setelan');
select public.tolak('update public.kejadian set isi = ''{}''', 'permission denied', 'catatan tidak bisa diubah');
select public.tolak('delete from public.kejadian', 'permission denied', 'catatan tidak bisa dihapus');
select public.tolak('update public.usaha set batas_cabang = 99', 'permission denied', 'batas cabang tidak bisa diubah');
select public.tolak('select * from inti.undangan', 'permission denied', 'daftar undangan tertutup');

select set_config('tes.saya', :pemilik, false);
select public.cek((select count(*) from public.kejadian) = 10, 'pemilik melihat semua catatan');
select public.cek(public.anggota_keluar(:U, :rina), 'pemilik mengeluarkan kepala cabang');
select set_config('tes.saya', :rina, false);
select public.cek((select count(*) from public.kejadian) + (select count(*) from public.cabang) = 0, 'akses langsung hilang setelah dikeluarkan');
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :U, jsonb_build_array(k(14, 'hitung', '2'))), 'tidak punya akses', 'kiriman setelah dikeluarkan ditolak');

select set_config('tes.saya', :pemilik, false);
select public.undangan_buat(:U, :C3, 'Rina', repeat('s', 40)) > now() as undangan;
reset role; update inti.undangan set berlaku = now() - interval '1 minute'; set role authenticated;
select set_config('tes.saya', :rina, false);
select public.tolak('select public.undangan_terima(repeat(''s'', 40))', 'undangan tidak berlaku', 'undangan kedaluwarsa ditolak');
select set_config('tes.saya', :pemilik, false);
select public.cabang_ubah(:U, :C3, 'Antapani', true);
select public.tolak(format('select public.kejadian_kirim(%L, %L)', :U, jsonb_build_array(k(15, 'belanja', '3'))), 'cabang sudah ditutup', 'cabang tutup tidak menerima catatan');
select public.cek(exists (select from public.kejadian where cabang_ke = :C3), 'catatan cabang tutup tetap ada');
select public.cek(public.usaha_hapus(:U), 'pemilik menghapus usahanya');
reset role;
select public.cek((select count(*) from public.kejadian) = 1 and (select count(*) from public.cabang where usaha_id = :U) = 0 and (select count(*) from public.usaha) = 1, 'semua data usaha terhapus, usaha lain utuh');

-- Rina pernah mencatat di usaha orang lain, lalu menghapus akunnya.
set role authenticated;
select set_config('tes.saya', :asing, false);
select public.cek(public.kejadian_kirim(:V, jsonb_build_array(k(24, 'setelan'))) = 2, 'setelan ikut dicadangkan');
select public.undangan_buat(:V, :C9, 'Rina', repeat('t', 40)) > now() as undangan;
select set_config('tes.saya', :rina, false);
select public.cek(public.undangan_terima(repeat('t', 40)) = :V, 'undangan usaha lain diterima');
select public.cek(public.kejadian_kirim(:V, jsonb_build_array(k(25, 'terbuang', '9'))) = 3, 'kepala cabang mencatat di usaha lain');
select public.akun_hapus();
reset role;
select public.cek((select count(*) from auth.users) = 2 and (select count(*) from public.anggota) = 0, 'akun kepala cabang terhapus');
select public.cek((select oleh is null from public.kejadian where urut = 3), 'catatannya di usaha orang lain tetap ada tanpa namanya');
set role authenticated;
select set_config('tes.saya', '', false);
select public.tolak('select public.akun_hapus()', 'belum masuk', 'hapus akun harus masuk dulu');
select set_config('tes.saya', :asing, false);
select public.akun_hapus();
reset role;
select public.cek((select count(*) from auth.users) = 1 and (select count(*) from public.usaha) + (select count(*) from public.kejadian) = 0, 'menghapus akun ikut menghapus usahanya');
set role anon;
select public.tolak('select * from public.kejadian', 'permission denied', 'tanpa akun tidak bisa membaca');
select public.tolak('select public.undangan_lihat(''x'')', 'permission denied', 'tanpa akun tidak bisa melihat undangan');
