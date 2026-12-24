-- Cadangan dari HP dan hapus akun. Dipasang setelah 001_usaha.sql; rancangannya di server/usaha/README.md.

-- Hapus akun mengosongkan kolom "oleh" di semua catatannya; tanpa indeks ini seluruh tabel dibaca.
create index kejadian_oleh on public.kejadian (oleh);

-- Jenis baru "setelan": jenis usaha, jam hitung, dan batas selisih, supaya ikut kembali di HP baru.
alter table public.kejadian drop constraint kejadian_jenis_check, drop constraint kejadian_check;
alter table public.kejadian
  add constraint kejadian_jenis_check check (jenis in ('bahan', 'menu', 'resep', 'harga_jual', 'setelan', 'penjualan', 'belanja', 'terbuang',
    'dikeluarkan', 'hitung', 'retur', 'pindah', 'terima', 'batal')),
  add constraint kejadian_check check (jenis in ('bahan', 'menu', 'resep', 'harga_jual', 'setelan') or cabang_id is not null);

-- Sama dengan 001, ditambah: "setelan" hanya ditulis pemilik.
create or replace function public.kejadian_kirim(usaha uuid, daftar jsonb) returns bigint
language plpgsql security definer set search_path = ''
as $$
declare k jsonb; saya uuid := auth.uid(); milik boolean; cabang_saya uuid; n bigint; c uuid; ke uuid; j text; lama record;
begin
  select u.pemilik = saya, u.urut into milik, n from public.usaha u where u.id = usaha for update;
  if not found or saya is null then raise exception 'tidak punya akses'; end if;
  cabang_saya := inti.cabangku(usaha);
  if not milik and cabang_saya is null then raise exception 'tidak punya akses'; end if;
  if jsonb_typeof(daftar) is distinct from 'array' or jsonb_array_length(daftar) > 500 then raise exception 'daftar tidak sah'; end if;
  for k in select value from jsonb_array_elements(daftar) loop
    c := (k ->> 'cabang_id')::uuid; ke := (k ->> 'cabang_ke')::uuid; j := k ->> 'jenis';
    if not milik then
      if j in ('bahan', 'menu', 'resep', 'harga_jual', 'setelan') then raise exception 'hanya pemilik yang mengubah menu'; end if;
      -- "terima" ditulis cabang tujuan; selebihnya ditulis cabang itu sendiri.
      if (case when j = 'terima' then ke else c end) is distinct from cabang_saya then raise exception 'bukan cabangmu'; end if;
    end if;
    select x.usaha_id, x.oleh into lama from public.kejadian x where x.id = (k ->> 'id')::uuid;
    if found then
      if lama.usaha_id <> usaha or lama.oleh is distinct from saya then raise exception 'id sudah dipakai'; end if;
      continue;
    end if;
    if exists (select from public.cabang x where x.usaha_id = usaha and x.id in (c, ke) and x.ditutup is not null) then raise exception 'cabang sudah ditutup'; end if;
    n := n + 1;
    insert into public.kejadian (id, usaha_id, cabang_id, cabang_ke, jenis, isi, terjadi, oleh, urut)
    values ((k ->> 'id')::uuid, usaha, c, ke, j, k -> 'isi', (k ->> 'terjadi')::timestamptz, saya, n);
  end loop;
  update public.usaha u set urut = n where u.id = usaha;
  return n;
end $$;

-- Nama yang tampil saat memilih cadangan dan di undangan.
create function public.usaha_nama(usaha uuid, nama text) returns void
language plpgsql security definer set search_path = ''
as $$
begin
  update public.usaha u set nama = btrim(usaha_nama.nama) where u.id = usaha and u.pemilik = auth.uid();
  if not found then raise exception 'bukan pemilik'; end if;
end $$;

-- Hapus akun dari dalam aplikasi: semua usaha miliknya, keanggotaannya di usaha lain, lalu emailnya (kebijakan/google_play.md PRV-6).
-- Catatan yang pernah ia tulis di usaha orang lain tetap ada tanpa namanya.
create function public.akun_hapus() returns void
language plpgsql security definer set search_path = ''
as $$
begin
  if auth.uid() is null then raise exception 'belum masuk'; end if;
  delete from public.kejadian k where k.usaha_id in (select u.id from public.usaha u where u.pemilik = auth.uid());
  delete from public.usaha u where u.pemilik = auth.uid();
  delete from auth.users p where p.id = auth.uid();
end $$;

revoke all on function public.kejadian_kirim(uuid, jsonb), public.usaha_nama(uuid, text), public.akun_hapus() from public, anon;
grant execute on function public.kejadian_kirim(uuid, jsonb), public.usaha_nama(uuid, text), public.akun_hapus() to authenticated;
