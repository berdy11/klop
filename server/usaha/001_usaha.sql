-- Data usaha Kloply yang dipakai bersama oleh pemilik dan kepala cabang. Rancangan: server/usaha/README.md
-- Semua perubahan lewat fungsi; tabel hanya bisa dibaca, dan pembacaannya dibatasi RLS.
-- Data kerja berupa kejadian yang hanya bertambah. HP tetap sumber pertama; server menyamakan antar-HP.

create schema if not exists inti;
revoke all on schema inti from public;

create table public.usaha (
  id           uuid primary key,
  nama         text not null check (length(btrim(nama)) between 1 and 80),
  pemilik      uuid not null references auth.users (id) on delete cascade,
  batas_cabang smallint not null default 3 check (batas_cabang between 1 and 100), -- diubah server saat langganan diverifikasi
  urut         bigint not null default 0,
  dibuat       timestamptz not null default now()
);
create index usaha_pemilik on public.usaha (pemilik);

create table public.cabang (
  id       uuid primary key,
  usaha_id uuid not null references public.usaha (id) on delete cascade,
  nama     text not null check (length(btrim(nama)) between 1 and 60),
  ditutup  timestamptz,
  dibuat   timestamptz not null default now(),
  unique (usaha_id, id)
);
create unique index cabang_nama on public.cabang (usaha_id, lower(btrim(nama))) where ditutup is null;

-- Pemilik tidak ditulis di sini; ia dikenali dari usaha.pemilik. Satu orang memegang satu cabang per usaha.
create table public.anggota (
  usaha_id  uuid not null,
  cabang_id uuid not null,
  orang     uuid not null references auth.users (id) on delete cascade,
  panggilan text not null check (length(btrim(panggilan)) between 1 and 40),
  masuk     timestamptz not null default now(),
  primary key (usaha_id, orang),
  foreign key (usaha_id, cabang_id) references public.cabang (usaha_id, id) on delete cascade
);
create index anggota_orang on public.anggota (orang);
create index anggota_cabang on public.anggota (usaha_id, cabang_id);

create table inti.undangan (
  kode_hash bytea primary key,
  usaha_id  uuid not null,
  cabang_id uuid not null,
  panggilan text not null check (length(btrim(panggilan)) between 1 and 40),
  berlaku   timestamptz not null,
  unique (usaha_id, cabang_id),
  foreign key (usaha_id, cabang_id) references public.cabang (usaha_id, id) on delete cascade
);
alter table inti.undangan enable row level security;
revoke all on inti.undangan from public;

create table public.kejadian (
  id        uuid primary key,                -- dibuat di HP, jadi kiriman ulang tidak tercatat dua kali
  usaha_id  uuid not null references public.usaha (id) on delete cascade,
  cabang_id uuid,                            -- kosong = berlaku untuk semua cabang (bahan, menu, resep)
  cabang_ke uuid,                            -- hanya untuk pindah bahan
  jenis     text not null check (jenis in ('bahan', 'menu', 'resep', 'harga_jual', 'penjualan', 'belanja', 'terbuang', 'dikeluarkan', 'hitung', 'retur', 'pindah', 'terima', 'batal')),
  isi       jsonb not null check (jsonb_typeof(isi) = 'object' and pg_column_size(isi) <= 65536),
  terjadi   timestamptz not null,            -- jam di HP
  oleh      uuid references auth.users (id) on delete set null,
  urut      bigint not null,                 -- nomor urut per usaha; HP meminta "setelah nomor sekian"
  diterima  timestamptz not null default now(),
  unique (usaha_id, urut),
  foreign key (usaha_id, cabang_id) references public.cabang (usaha_id, id),
  foreign key (usaha_id, cabang_ke) references public.cabang (usaha_id, id),
  check ((jenis in ('bahan', 'menu', 'resep', 'harga_jual')) or cabang_id is not null),
  check ((jenis in ('pindah', 'terima')) = (cabang_ke is not null)),
  check (cabang_ke is distinct from cabang_id)
);
create index kejadian_cabang on public.kejadian (usaha_id, cabang_id, urut);
create index kejadian_ke on public.kejadian (usaha_id, cabang_ke, urut) where cabang_ke is not null;

create function inti.pemilik(u uuid) returns boolean
language sql stable security definer set search_path = ''
as $$ select exists (select from public.usaha where id = u and pemilik = (select auth.uid())) $$;

create function inti.cabangku(u uuid) returns uuid
language sql stable security definer set search_path = ''
as $$ select cabang_id from public.anggota where usaha_id = u and orang = (select auth.uid()) $$;

alter table public.usaha enable row level security;
alter table public.cabang enable row level security;
alter table public.anggota enable row level security;
alter table public.kejadian enable row level security;
revoke all on public.usaha, public.cabang, public.anggota, public.kejadian from public, anon, authenticated;
grant select on public.usaha, public.cabang, public.anggota, public.kejadian to authenticated;

create policy baca on public.usaha for select to authenticated
  using (pemilik = (select auth.uid()) or inti.cabangku(id) is not null);
-- Kepala cabang perlu nama cabang lain untuk memilih tujuan pindah bahan, tetapi tidak isi catatannya.
create policy baca on public.cabang for select to authenticated
  using (inti.pemilik(usaha_id) or inti.cabangku(usaha_id) is not null);
create policy baca on public.anggota for select to authenticated
  using (inti.pemilik(usaha_id) or orang = (select auth.uid()));
-- Harga jual hanya untuk pemilik. Bahan, menu, dan resep bersama terbaca kepala cabang karena dipakai menghitung.
create policy baca on public.kejadian for select to authenticated
  using (inti.pemilik(usaha_id) or (jenis <> 'harga_jual' and inti.cabangku(usaha_id) is not null
    and (cabang_id is null or cabang_id = inti.cabangku(usaha_id) or cabang_ke = inti.cabangku(usaha_id))));

create function public.usaha_buat(id uuid, nama text, cabang_id uuid, cabang_nama text) returns void
language plpgsql security definer set search_path = ''
as $$
begin
  if auth.uid() is null then raise exception 'belum masuk'; end if;
  insert into public.usaha (id, nama, pemilik) values (usaha_buat.id, btrim(usaha_buat.nama), auth.uid());
  insert into public.cabang (id, usaha_id, nama) values (usaha_buat.cabang_id, usaha_buat.id, btrim(usaha_buat.cabang_nama));
end $$;

create function public.cabang_tambah(usaha uuid, id uuid, nama text) returns void
language plpgsql security definer set search_path = ''
as $$
declare batas smallint;
begin
  select u.batas_cabang into batas from public.usaha u where u.id = usaha and u.pemilik = auth.uid() for update;
  if not found then raise exception 'bukan pemilik'; end if;
  if (select count(*) from public.cabang c where c.usaha_id = usaha and c.ditutup is null) >= batas then raise exception 'batas cabang'; end if;
  insert into public.cabang (id, usaha_id, nama) values (cabang_tambah.id, usaha, btrim(cabang_tambah.nama));
end $$;

create function public.cabang_ubah(usaha uuid, cabang uuid, nama text, tutup boolean) returns void
language plpgsql security definer set search_path = ''
as $$
begin
  if not inti.pemilik(usaha) then raise exception 'bukan pemilik'; end if;
  update public.cabang c set nama = btrim(cabang_ubah.nama), ditutup = case when tutup then coalesce(c.ditutup, now()) else c.ditutup end
  where c.usaha_id = usaha and c.id = cabang;
  if not found then raise exception 'cabang tidak ada'; end if;
  if tutup then
    delete from public.anggota a where a.usaha_id = usaha and a.cabang_id = cabang;
    delete from inti.undangan i where i.usaha_id = usaha and i.cabang_id = cabang;
  end if;
end $$;

-- Kode acak dibuat di HP pemilik dan dikirim lewat WA; server hanya menyimpan hash-nya. Undangan baru menggantikan yang lama.
create function public.undangan_buat(usaha uuid, cabang uuid, panggilan text, kode text) returns timestamptz
language plpgsql security definer set search_path = ''
as $$
declare b timestamptz := now() + interval '3 days'; -- [D]
begin
  if not inti.pemilik(usaha) then raise exception 'bukan pemilik'; end if;
  if kode is null or length(kode) not between 32 and 128 then raise exception 'kode tidak sah'; end if;
  if not exists (select from public.cabang c where c.usaha_id = usaha and c.id = cabang and c.ditutup is null) then raise exception 'cabang tidak ada'; end if;
  delete from inti.undangan i where i.usaha_id = usaha and i.cabang_id = cabang;
  insert into inti.undangan values (sha256(convert_to(kode, 'UTF8')), usaha, cabang, btrim(undangan_buat.panggilan), b);
  return b;
end $$;

create function public.undangan_batal(usaha uuid, cabang uuid) returns boolean
language plpgsql security definer set search_path = ''
as $$
begin
  if not inti.pemilik(usaha) then raise exception 'bukan pemilik'; end if;
  delete from inti.undangan i where i.usaha_id = usaha and i.cabang_id = cabang;
  return found;
end $$;

-- Dilihat sebelum menerima: siapa yang mengajak dan untuk cabang mana.
create function public.undangan_lihat(kode text) returns table (nama_usaha text, nama_cabang text, panggilan text)
language sql stable security definer set search_path = ''
as $$
  select u.nama, c.nama, i.panggilan from inti.undangan i
  join public.usaha u on u.id = i.usaha_id join public.cabang c on c.id = i.cabang_id
  where i.kode_hash = sha256(convert_to(undangan_lihat.kode, 'UTF8')) and i.berlaku > now()
$$;

create function public.undangan_terima(kode text) returns uuid
language plpgsql security definer set search_path = ''
as $$
declare i inti.undangan;
begin
  if auth.uid() is null then raise exception 'belum masuk'; end if;
  delete from inti.undangan x where x.kode_hash = sha256(convert_to(kode, 'UTF8')) and x.berlaku > now() returning x.* into i;
  if i.usaha_id is null then raise exception 'undangan tidak berlaku'; end if;
  if inti.pemilik(i.usaha_id) then raise exception 'sudah pemilik'; end if;
  insert into public.anggota (usaha_id, cabang_id, orang, panggilan) values (i.usaha_id, i.cabang_id, auth.uid(), i.panggilan)
  on conflict (usaha_id, orang) do update set cabang_id = excluded.cabang_id, panggilan = excluded.panggilan, masuk = now();
  return i.usaha_id;
end $$;

-- Pemilik mengeluarkan kepala cabang, atau kepala cabang keluar sendiri.
create function public.anggota_keluar(usaha uuid, orang uuid) returns boolean
language plpgsql security definer set search_path = ''
as $$
begin
  if not (inti.pemilik(usaha) or anggota_keluar.orang = auth.uid()) then raise exception 'bukan pemilik'; end if;
  delete from public.anggota a where a.usaha_id = usaha and a.orang = anggota_keluar.orang;
  return found;
end $$;

-- HP mengirim catatan yang tertunda. Baris usaha dikunci supaya nomor urut tidak bolong dan tidak ada yang terlewat saat HP lain mengambil.
create function public.kejadian_kirim(usaha uuid, daftar jsonb) returns bigint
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
      if j in ('bahan', 'menu', 'resep', 'harga_jual') then raise exception 'hanya pemilik yang mengubah menu'; end if;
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

-- Menghapus usaha beserta semua cabang, anggota, dan catatannya (kebijakan/google_play.md PRV-6, PRV-7).
create function public.usaha_hapus(usaha uuid) returns boolean
language plpgsql security definer set search_path = ''
as $$
begin
  if not inti.pemilik(usaha) then raise exception 'bukan pemilik'; end if;
  delete from public.kejadian k where k.usaha_id = usaha;
  delete from public.usaha u where u.id = usaha;
  return found;
end $$;

grant usage on schema inti to authenticated;
revoke all on all functions in schema inti from public;
grant execute on function inti.pemilik(uuid), inti.cabangku(uuid) to authenticated;
revoke all on function public.usaha_buat(uuid, text, uuid, text), public.cabang_tambah(uuid, uuid, text), public.cabang_ubah(uuid, uuid, text, boolean),
  public.undangan_buat(uuid, uuid, text, text), public.undangan_batal(uuid, uuid), public.undangan_lihat(text), public.undangan_terima(text),
  public.anggota_keluar(uuid, uuid), public.kejadian_kirim(uuid, jsonb), public.usaha_hapus(uuid) from public, anon;
grant execute on function public.usaha_buat(uuid, text, uuid, text), public.cabang_tambah(uuid, uuid, text), public.cabang_ubah(uuid, uuid, text, boolean),
  public.undangan_buat(uuid, uuid, text, text), public.undangan_batal(uuid, uuid), public.undangan_lihat(text), public.undangan_terima(text),
  public.anggota_keluar(uuid, uuid), public.kejadian_kirim(uuid, jsonb), public.usaha_hapus(uuid) to authenticated;
