-- Basis data sementara untuk menguji cadangan aplikasi lewat PostgREST. Dijalankan setelah tes.sql (perannya dibuat di sana) oleh .github/workflows/usaha.yml.
\set ON_ERROR_STOP on
create schema auth; grant usage on schema auth to anon, authenticated;
create table auth.users (id uuid primary key);
create function auth.uid() returns uuid language sql stable as $$ select (nullif(current_setting('request.jwt.claims', true), '')::jsonb ->> 'sub')::uuid $$;
\ir 001_usaha.sql
\ir 002_akun_cadangan.sql
\ir 003_batas_dan_langganan.sql
\ir 004_bantuan_baca.sql
-- Pengganti Supabase Auth. Hanya ada di sini.
create function public.uji_daftar(id uuid) returns void language sql security definer as $$ insert into auth.users values ($1) on conflict do nothing $$;
-- Menyalakan batas langganan, seperti yang nanti dilakukan pemilik lewat SQL Editor.
create function public.uji_batas(nyala boolean) returns void language sql security definer as $$ update inti.setelan set langganan_berlaku = $1 where satu $$;
