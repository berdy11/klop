-- Relay link hitung Kloply. Rancangan: server/relay/README.md
-- Server hanya menyimpan isi terenkripsi dan hash token. Tabel tidak bisa disentuh langsung dari luar.

create schema if not exists relay;
revoke all on schema relay from public;

create table relay.link (
  token_hash   bytea primary key,           -- sha256 token di link karyawan
  pemilik_hash bytea not null unique,       -- sha256 token yang hanya ada di HP pemilik
  tugas        text not null check (length(tugas) between 1 and 65536),
  dibuat       timestamptz not null default now()
);
create index link_dibuat on relay.link (dibuat);

-- Satu baris per orang. Dua orang yang mengisi link yang sama tidak saling menimpa.
create table relay.hasil (
  token_hash    bytea not null references relay.link on delete cascade,
  pengirim_hash bytea not null,             -- sha256 tanda acak yang dibuat halaman karyawan
  hasil         text not null check (length(hasil) between 1 and 32768),
  dikirim       timestamptz not null default now(),
  primary key (token_hash, pengirim_hash)
);

-- Pembatas permintaan. Alamat IP tidak disimpan: hanya hash bergaram, dan garamnya diganti tiap jam.
create table relay.pakai (
  alamat bytea not null,
  jam    timestamptz not null,
  banyak integer not null,
  primary key (alamat, jam)
);
create table relay.garam (
  satu boolean primary key default true check (satu),
  isi  text not null default gen_random_uuid()::text
);
insert into relay.garam default values;

alter table relay.link enable row level security;
alter table relay.hasil enable row level security;
alter table relay.pakai enable row level security;
alter table relay.garam enable row level security;
revoke all on all tables in schema relay from public;

create function relay.sidik(token text) returns bytea
language sql immutable strict set search_path = ''
as $$ select pg_catalog.sha256(pg_catalog.convert_to(token, 'UTF8')) $$;

-- Dipanggil sebelum menulis. PostgREST mengubah kode PT429 dan PT503 menjadi status HTTP yang sama.
create function relay.jaga(apa text, batas integer) returns void
language plpgsql set search_path = ''
as $$
declare
  kepala jsonb := coalesce(nullif(current_setting('request.headers', true), ''), '{}')::jsonb;
  asal   text := coalesce(kepala ->> 'cf-connecting-ip', split_part(kepala ->> 'x-forwarded-for', ',', 1), '');
  n      integer;
begin
  -- [D] Relay paling banyak memakai 200 MB, supaya data usaha di database yang sama tetap punya tempat.
  if pg_total_relation_size('relay.link') + pg_total_relation_size('relay.hasil') > 200 * 1024 * 1024 then
    raise sqlstate 'PT503' using message = 'relay penuh';
  end if;
  insert into relay.pakai as p (alamat, jam, banyak)
  select relay.sidik(apa || ' ' || asal || ' ' || g.isi), date_trunc('hour', now()), 1 from relay.garam g
  on conflict (alamat, jam) do update set banyak = p.banyak + 1
  returning p.banyak into n;
  if n > batas then
    raise sqlstate 'PT429' using message = 'terlalu sering';
  end if;
end $$;

-- HP pemilik: buat link. Permintaan yang diulang karena jawabannya hilang menghasilkan link yang sama.
create function public.relay_buat(token text, token_pemilik text, tugas text) returns timestamptz
language plpgsql security definer set search_path = ''
as $$
declare batas timestamptz;
begin
  if token is null or token_pemilik is null or length(token) not between 32 and 128
     or length(token_pemilik) not between 32 and 128 or token = token_pemilik then
    raise exception 'token tidak sah';
  end if;
  perform relay.jaga('buat', 60); -- [D] per alamat per jam; satu alamat bisa dipakai banyak HP operator seluler
  insert into relay.link (token_hash, pemilik_hash, tugas)
  values (relay.sidik(token), relay.sidik(token_pemilik), relay_buat.tugas)
  on conflict do nothing;
  select l.dibuat + interval '12 hours' into batas from relay.link l
  where l.token_hash = relay.sidik(relay_buat.token) and l.pemilik_hash = relay.sidik(relay_buat.token_pemilik);
  if batas is null then raise exception 'token sudah dipakai'; end if;
  return batas;
end $$;

-- Halaman karyawan: ambil daftar bahan. Kosong bila lewat 12 jam, dibatalkan, atau sudah disetujui.
create function public.relay_buka(token text) returns table (tugas text, berlaku_sampai timestamptz)
language sql security definer stable set search_path = ''
as $$
  select l.tugas, l.dibuat + interval '12 hours' from relay.link l
  where l.token_hash = relay.sidik(relay_buka.token) and l.dibuat > now() - interval '12 hours'
$$;

-- Halaman karyawan: kirim hasil. Pengirim yang sama membetulkan kirimannya, pengirim lain menambah baris.
-- 'terima', 'habis' (link sudah tidak ada), atau 'penuh'.
-- [D] Diterima sampai 24 jam supaya hitungan yang diisi tanpa sinyal tidak hangus. [D] Paling banyak 5 orang per link.
create function public.relay_kirim(token text, pengirim text, hasil text) returns text
language plpgsql security definer set search_path = ''
as $$
declare link bytea;
begin
  if pengirim is null or length(pengirim) not between 32 and 128 then raise exception 'pengirim tidak sah'; end if;
  -- Dikunci supaya dua kiriman bersamaan tidak melewati batas lima orang.
  select l.token_hash into link from relay.link l
  where l.token_hash = relay.sidik(relay_kirim.token) and l.dibuat > now() - interval '24 hours'
  for update;
  if link is null then return 'habis'; end if;
  perform relay.jaga('kirim', 300); -- [D] per alamat per jam
  if (select count(*) from relay.hasil h where h.token_hash = link and h.pengirim_hash <> relay.sidik(relay_kirim.pengirim)) >= 5 then
    return 'penuh';
  end if;
  insert into relay.hasil as h (token_hash, pengirim_hash, hasil)
  values (link, relay.sidik(relay_kirim.pengirim), relay_kirim.hasil)
  on conflict (token_hash, pengirim_hash) do update set hasil = excluded.hasil, dikirim = now();
  return 'terima';
end $$;

-- HP pemilik: ambil semua hasil. Tidak menghapus, supaya sinyal putus tidak menghilangkan hitungan.
create function public.relay_ambil(token_pemilik text) returns table (pengirim text, hasil text, dikirim timestamptz)
language sql security definer stable set search_path = ''
as $$
  select encode(h.pengirim_hash, 'hex'), h.hasil, h.dikirim
  from relay.link l join relay.hasil h using (token_hash)
  where l.pemilik_hash = relay.sidik(relay_ambil.token_pemilik) order by h.dikirim
$$;

-- HP pemilik: hitungan disetujui, atau link dibatalkan. Hapus dari server.
create function public.relay_hapus(token_pemilik text) returns boolean
language plpgsql security definer set search_path = ''
as $$
begin
  delete from relay.link l where l.pemilik_hash = relay.sidik(relay_hapus.token_pemilik);
  return found;
end $$;

-- Dijadwalkan tiap jam (002_jadwal.sql). [D] Hasil yang belum diambil disimpan paling lama 7 hari sejak link dibuat.
create function relay.bersihkan() returns integer
language plpgsql set search_path = ''
as $$
declare n integer;
begin
  delete from relay.link l
  where l.dibuat < now() - interval '7 days'
     or (l.dibuat < now() - interval '24 hours' and not exists (select from relay.hasil h where h.token_hash = l.token_hash));
  get diagnostics n = row_count;
  delete from relay.pakai where jam < date_trunc('hour', now());
  update relay.garam set isi = gen_random_uuid()::text where satu;
  return n;
end $$;

revoke all on all functions in schema relay from public;
revoke all on function
  public.relay_buat(text, text, text), public.relay_buka(text), public.relay_kirim(text, text, text),
  public.relay_ambil(text), public.relay_hapus(text) from public;
grant execute on function
  public.relay_buat(text, text, text), public.relay_buka(text), public.relay_kirim(text, text, text),
  public.relay_ambil(text), public.relay_hapus(text) to anon, authenticated;
