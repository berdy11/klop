-- Relay link hitung Kloply. Rancangan: server/relay/README.md
-- Server hanya menyimpan isi terenkripsi dan hash token. Tabel tidak bisa disentuh langsung dari luar.

create schema if not exists relay;
revoke all on schema relay from public;

create table relay.kiriman (
  token_hash   bytea primary key,           -- sha256 token di link karyawan
  pemilik_hash bytea not null unique,       -- sha256 token yang hanya ada di HP pemilik
  tugas        text not null check (length(tugas) between 1 and 32768),
  hasil        text check (length(hasil) between 1 and 65536),
  dibuat       timestamptz not null default now(),
  dikirim      timestamptz
);
alter table relay.kiriman enable row level security;
revoke all on relay.kiriman from public;
create index kiriman_dibuat on relay.kiriman (dibuat);

create function relay.sidik(token text) returns bytea
language sql immutable strict set search_path = ''
as $$ select pg_catalog.sha256(pg_catalog.convert_to(token, 'UTF8')) $$;

-- HP pemilik: buat link.
create function public.relay_buat(token text, token_pemilik text, tugas text) returns timestamptz
language plpgsql security definer set search_path = ''
as $$
declare batas timestamptz;
begin
  if token is null or token_pemilik is null or length(token) < 32 or length(token_pemilik) < 32
     or length(token) > 128 or length(token_pemilik) > 128 or token = token_pemilik then
    raise exception 'token tidak sah';
  end if;
  insert into relay.kiriman (token_hash, pemilik_hash, tugas)
  values (relay.sidik(token), relay.sidik(token_pemilik), relay_buat.tugas)
  returning dibuat + interval '12 hours' into batas;
  return batas;
end $$;

-- Halaman karyawan: ambil daftar bahan. Kosong bila lewat 12 jam atau sudah dikirim.
create function public.relay_buka(token text) returns table (tugas text, berlaku_sampai timestamptz)
language sql security definer stable set search_path = ''
as $$
  select k.tugas, k.dibuat + interval '12 hours'
  from relay.kiriman k
  where k.token_hash = relay.sidik(relay_buka.token)
    and k.hasil is null and k.dibuat > now() - interval '12 hours'
$$;

-- Halaman karyawan: kirim hasil. Hanya sekali; setelah itu terkunci.
-- [D] Diterima sampai 24 jam supaya hitungan yang diisi tanpa sinyal tidak hangus.
create function public.relay_kirim(token text, hasil text) returns boolean
language plpgsql security definer set search_path = ''
as $$
begin
  if relay_kirim.hasil is null then return false; end if;
  update relay.kiriman k set hasil = relay_kirim.hasil, dikirim = now()
  where k.token_hash = relay.sidik(relay_kirim.token)
    and k.hasil is null and k.dibuat > now() - interval '24 hours';
  return found;
end $$;

-- HP pemilik: ambil hasil. Tidak menghapus, supaya sinyal putus tidak menghilangkan hitungan.
create function public.relay_ambil(token_pemilik text) returns table (hasil text, dikirim timestamptz)
language sql security definer stable set search_path = ''
as $$
  select k.hasil, k.dikirim from relay.kiriman k
  where k.pemilik_hash = relay.sidik(relay_ambil.token_pemilik) and k.hasil is not null
$$;

-- HP pemilik: hasil sudah tersimpan di HP, atau link dibatalkan. Hapus dari server.
create function public.relay_hapus(token_pemilik text) returns boolean
language plpgsql security definer set search_path = ''
as $$
begin
  delete from relay.kiriman k where k.pemilik_hash = relay.sidik(relay_hapus.token_pemilik);
  return found;
end $$;

-- Dijadwalkan tiap jam. [D] Hasil yang belum diambil disimpan paling lama 7 hari.
create function relay.bersihkan() returns integer
language plpgsql set search_path = ''
as $$
declare n integer;
begin
  delete from relay.kiriman
  where (hasil is null and dibuat < now() - interval '24 hours')
     or dibuat < now() - interval '7 days';
  get diagnostics n = row_count;
  return n;
end $$;

revoke all on function relay.sidik(text), relay.bersihkan(),
  public.relay_buat(text, text, text), public.relay_buka(text), public.relay_kirim(text, text),
  public.relay_ambil(text), public.relay_hapus(text) from public;
grant execute on function
  public.relay_buat(text, text, text), public.relay_buka(text), public.relay_kirim(text, text),
  public.relay_ambil(text), public.relay_hapus(text) to anon;
