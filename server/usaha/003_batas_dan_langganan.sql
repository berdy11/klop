-- Pembatas permintaan, langganan, masa coba, dan kebutuhan cabang. Dipasang setelah 001 dan 002; penjelasannya di server/usaha/README.md.
-- Batas langganan MATI sejak dipasang (inti.setelan), jadi memasang file ini tidak mengubah hak siapa pun.

create table inti.setelan (
  satu              boolean primary key default true check (satu),
  langganan_berlaku boolean not null default false -- dinyalakan pemilik saat paket berbayar dibuka
);
insert into inti.setelan default values;

---------------------------------------------------------------------------------------------------------------------------
-- 1. Pembatas permintaan per akun
---------------------------------------------------------------------------------------------------------------------------
create table inti.pakai (
  orang  uuid not null references auth.users (id) on delete cascade,
  hal    text not null,
  mulai  timestamptz not null, -- awal jendela waktunya
  banyak bigint not null,
  primary key (orang, hal, mulai)
);

-- Kode PT429 dijawab PostgREST sebagai HTTP 429; aplikasi menunggu lalu mencoba lagi. Panggilan yang gagal dibatalkan
-- seluruhnya, jadi tidak ikut terhitung dan HP yang mengulang tidak makin lama tertahan.
create function inti.jaga(apa text, tambah bigint, batas bigint, jendela interval) returns void
language plpgsql set search_path = ''
as $$
declare n bigint;
begin
  insert into inti.pakai as p (orang, hal, mulai, banyak)
  select u.id, apa, date_bin(jendela, now(), timestamptz '2026-01-01 00:00:00+00'), tambah from auth.users u where u.id = (select auth.uid())
  on conflict (orang, hal, mulai) do update set banyak = p.banyak + excluded.banyak
  returning p.banyak into n;
  if n > batas then raise sqlstate 'PT429' using message = 'terlalu sering'; end if;
end $$;

-- Penghitung lama dan undangan yang sudah lewat. Dijadwalkan di akhir file.
create function inti.bersihkan() returns void
language sql set search_path = ''
as $$
  delete from inti.pakai where mulai < now() - interval '2 days';
  delete from inti.undangan where berlaku < now();
$$;

-- Isi fungsi 001 dan 002 tidak berubah: dipindah ke skema tertutup, lalu dipanggil lewat pintu yang menghitung permintaan.
alter function public.usaha_buat(uuid, text, uuid, text) set schema inti;
alter function public.usaha_nama(uuid, text) set schema inti;
alter function public.cabang_ubah(uuid, uuid, text, boolean) set schema inti;
alter function public.undangan_buat(uuid, uuid, text, text) set schema inti;
alter function public.undangan_batal(uuid, uuid) set schema inti;
alter function public.undangan_lihat(text) set schema inti;
alter function public.undangan_terima(text) set schema inti;
alter function public.anggota_keluar(uuid, uuid) set schema inti;
revoke all on function inti.usaha_buat(uuid, text, uuid, text), inti.usaha_nama(uuid, text), inti.cabang_ubah(uuid, uuid, text, boolean),
  inti.undangan_buat(uuid, uuid, text, text), inti.undangan_batal(uuid, uuid), inti.undangan_lihat(text), inti.undangan_terima(text),
  inti.anggota_keluar(uuid, uuid) from public, authenticated;

-- [D] 20 usaha baru per hari: satu orang jarang membuat lebih dari beberapa, dan kiriman ulang yang ditolak tidak terhitung.
create function public.usaha_buat(id uuid, nama text, cabang_id uuid, cabang_nama text) returns void
language plpgsql security definer set search_path = ''
as $$ begin
  perform inti.jaga('usaha', 1, 20, '1 day');
  perform inti.usaha_buat(id, nama, cabang_id, cabang_nama);
end $$;

-- [D] 120 perubahan usaha, cabang, undangan, dan anggota per jam: dua per menit terus-menerus, jauh di atas pemakaian tangan.
create function public.usaha_nama(usaha uuid, nama text) returns void
language plpgsql security definer set search_path = ''
as $$ begin
  perform inti.jaga('atur', 1, 120, '1 hour');
  perform inti.usaha_nama(usaha, nama);
end $$;

create function public.cabang_ubah(usaha uuid, cabang uuid, nama text, tutup boolean) returns void
language plpgsql security definer set search_path = ''
as $$ begin
  perform inti.jaga('atur', 1, 120, '1 hour');
  perform inti.cabang_ubah(usaha, cabang, nama, tutup);
end $$;

create function public.undangan_buat(usaha uuid, cabang uuid, panggilan text, kode text) returns timestamptz
language plpgsql security definer set search_path = ''
as $$ begin
  perform inti.jaga('atur', 1, 120, '1 hour');
  return inti.undangan_buat(usaha, cabang, panggilan, kode);
end $$;

create function public.undangan_batal(usaha uuid, cabang uuid) returns boolean
language plpgsql security definer set search_path = ''
as $$ begin
  perform inti.jaga('atur', 1, 120, '1 hour');
  return inti.undangan_batal(usaha, cabang);
end $$;

create function public.anggota_keluar(usaha uuid, orang uuid) returns boolean
language plpgsql security definer set search_path = ''
as $$ begin
  perform inti.jaga('atur', 1, 120, '1 hour');
  return inti.anggota_keluar(usaha, orang);
end $$;

-- [D] 60 per jam: menerima undangan hanya butuh dua panggilan. Tebakan sudah dicegah oleh kodenya yang acak dan panjang.
create function public.undangan_lihat(kode text) returns table (nama_usaha text, nama_cabang text, panggilan text)
language plpgsql security definer set search_path = ''
as $$ begin
  perform inti.jaga('undangan', 1, 60, '1 hour');
  return query select x.* from inti.undangan_lihat(kode) x;
end $$;

create function public.undangan_terima(kode text) returns uuid
language plpgsql security definer set search_path = ''
as $$ begin
  perform inti.jaga('undangan', 1, 60, '1 hour');
  return inti.undangan_terima(kode);
end $$;

---------------------------------------------------------------------------------------------------------------------------
-- 2. Langganan dan masa coba
---------------------------------------------------------------------------------------------------------------------------
-- Hasil periksa ke Google Play, satu per usaha. Token pembeliannya hanya disimpan sebagai hash, dan tidak ada yang terbaca dari luar.
create table inti.langganan (
  usaha_id    uuid primary key references public.usaha (id) on delete cascade,
  token_hash  bytea not null unique,
  produk      text not null,
  paket_dasar text,
  paket       text not null check (paket in ('pro', 'usaha')),
  keadaan     text not null check (keadaan in ('aktif', 'tenggang', 'berhenti', 'ditahan', 'jeda', 'tertunda', 'habis')),
  berakhir    timestamptz, -- kosong selama pembayaran pertama masih tertunda
  diperiksa   timestamptz not null
);

-- Awal masa coba, sekali per akun pemilik. Tetap ada walau usahanya dihapus, dan terhapus bersama akunnya.
create table inti.uji_coba (
  orang uuid primary key references auth.users (id) on delete cascade,
  mulai timestamptz not null
);

alter table inti.setelan enable row level security;
alter table inti.pakai enable row level security;
alter table inti.langganan enable row level security;
alter table inti.uji_coba enable row level security;
revoke all on inti.setelan, inti.pakai, inti.langganan, inti.uji_coba from public, anon, authenticated;

-- Cabang yang dipilih pemilik supaya tetap bisa dicatat bila paketnya tidak cukup untuk semua cabang. Yang terbaru didahulukan.
alter table public.cabang add column dipilih timestamptz;

-- Tanda akun yang dititipkan aplikasi ke Google Play (setObfuscatedAccountId): sha256 dari id akun, 64 huruf.
create function inti.tanda_akun(orang uuid) returns text
language sql immutable set search_path = ''
as $$ select encode(sha256(convert_to(orang::text, 'UTF8')), 'hex') $$;

create function inti.batas_paket(paket text) returns smallint
language sql immutable set search_path = ''
as $$ select (case when paket = 'usaha' then 3 else 1 end)::smallint $$;

-- "berhenti" berarti sudah dibatalkan, tetapi masa yang dibayar belum habis. Selain itu diberi kelonggaran satu hari, karena Google Play
-- bisa menunggu sampai 24 jam untuk menagih ulang (developer.android.com/google/play/billing/lifecycle/subscriptions, dibuka 26 Des 2026).
create function inti.berhak(keadaan text, berakhir timestamptz) returns boolean
language sql stable set search_path = ''
as $$ select coalesce(case when keadaan = 'berhenti' then berakhir > now()
  else keadaan in ('aktif', 'tenggang') and berakhir > now() - interval '1 day' end, false) $$;

create function inti.paket(u uuid, out paket text, out keadaan text, out berakhir timestamptz, out uji_sampai timestamptz, out produk text, out paket_dasar text)
language plpgsql stable set search_path = ''
as $$
declare l inti.langganan;
begin
  select x.* into l from inti.langganan x where x.usaha_id = u;
  select x.mulai + interval '14 days' into uji_sampai from inti.uji_coba x join public.usaha s on s.pemilik = x.orang where s.id = u;
  berakhir := l.berakhir; produk := l.produk; paket_dasar := l.paket_dasar;
  if inti.berhak(l.keadaan, l.berakhir) then paket := l.paket; keadaan := l.keadaan;
  elsif uji_sampai > now() then paket := 'pro'; keadaan := 'uji';
  else
    paket := 'gratis';
    keadaan := case when l.usaha_id is null then 'gratis' when l.keadaan in ('aktif', 'tenggang', 'berhenti') then 'habis' else l.keadaan end;
  end if;
end $$;

-- Selama batas langganan mati, yang berlaku tetap kolom usaha.batas_cabang.
create function inti.batas_cabang(u uuid) returns smallint
language sql stable set search_path = ''
as $$ select case when s.langganan_berlaku then inti.batas_paket((inti.paket(u)).paket)
  else (select x.batas_cabang from public.usaha x where x.id = u) end from inti.setelan s $$;

-- Cabang terbuka yang hanya bisa dibaca. Tanpa pilihan pemilik, cabang tertua yang tetap aktif.
create function inti.cabang_terkunci(u uuid) returns uuid[]
language sql stable set search_path = ''
as $$ select case when s.langganan_berlaku then array(select c.id from public.cabang c where c.usaha_id = u and c.ditutup is null
  order by c.dipilih desc nulls last, c.dibuat, c.id offset inti.batas_cabang(u)) else '{}' end from inti.setelan s $$;

create function inti.cabang_aktif(u uuid) returns uuid[]
language sql stable set search_path = ''
as $$ select array(select c.id from public.cabang c where c.usaha_id = u and c.ditutup is null and c.id <> all (inti.cabang_terkunci(u)) order by c.dibuat, c.id) $$;

-- Pemilik membaca paketnya. [D] 120 per jam: cukup untuk membuka aplikasi dua kali per menit; sekaligus membatasi pemeriksaan ke Google Play.
create function public.langganan_baca(usaha uuid) returns table (berlaku boolean, paket text, keadaan text, berakhir timestamptz, batas_cabang smallint,
  cabang_aktif uuid[], uji_sampai timestamptz, produk text, paket_dasar text)
language plpgsql security definer set search_path = ''
as $$
begin
  perform inti.jaga('langganan', 1, 120, '1 hour');
  if not inti.pemilik(usaha) then raise exception 'bukan pemilik'; end if;
  return query select s.langganan_berlaku, p.paket, p.keadaan, p.berakhir, inti.batas_cabang(usaha), inti.cabang_aktif(usaha), p.uji_sampai, p.produk, p.paket_dasar
    from inti.setelan s cross join inti.paket(usaha) p;
end $$;

-- Masa coba dihitung sekali per akun. HP yang tadinya tanpa akun mengirim awal masa cobanya sendiri, dan yang lebih dulu yang dipakai.
-- Jam yang tidak masuk akal (di masa depan, atau sebelum Kloply ada) dianggap sekarang.
create function public.uji_mulai(mulai timestamptz default null) returns timestamptz
language plpgsql security definer set search_path = ''
as $$
declare awal timestamptz := case when uji_mulai.mulai between timestamptz '2026-12-01 00:00:00+00' and now() then uji_mulai.mulai else now() end;
begin
  if auth.uid() is null then raise exception 'belum masuk'; end if;
  perform inti.jaga('langganan', 1, 120, '1 hour');
  insert into inti.uji_coba as u (orang, mulai) values (auth.uid(), awal)
  on conflict (orang) do update set mulai = least(u.mulai, excluded.mulai) returning u.mulai into awal;
  return awal + interval '14 days';
end $$;

-- Dipakai kepala cabang juga: cabang yang masih menerima catatan.
create function public.cabang_aktif(usaha uuid) returns uuid[]
language plpgsql stable security definer set search_path = ''
as $$
begin
  if not inti.pemilik(usaha) and inti.cabangku(usaha) is null then raise exception 'tidak punya akses'; end if;
  return inti.cabang_aktif(usaha);
end $$;

create function public.cabang_pilih(usaha uuid, cabang uuid) returns void
language plpgsql security definer set search_path = ''
as $$
begin
  perform inti.jaga('atur', 1, 120, '1 hour');
  if not inti.pemilik(usaha) then raise exception 'bukan pemilik'; end if;
  update public.cabang c set dipilih = now() where c.usaha_id = usaha and c.id = cabang and c.ditutup is null;
  if not found then raise exception 'cabang tidak ada'; end if;
end $$;

-- Hanya dipanggil Edge Function (server/langganan) setelah menanyai Google Play. "usaha" dan "orang" kosong untuk pemberitahuan dari Google.
-- Hash token dikirim sebagai hex. Jawabannya: 'tersimpan', 'diabaikan' (sudah ada yang lebih baru atau lebih tinggi), 'bukan pemilik',
-- 'akun lain', 'usaha lain' (langganannya dipakai usaha lain milik orang yang sama; kirim pindah = true), atau 'tidak dikenal'.
create function public.langganan_tulis(usaha uuid, orang uuid, token_hash text, token_lama text[], akun_play text, usaha_play text, produk text,
  paket_dasar text, paket text, keadaan text, berakhir timestamptz, diperiksa timestamptz, pindah boolean default false) returns text
language plpgsql security definer set search_path = ''
as $$
#variable_conflict use_column
declare
  h bytea := decode(langganan_tulis.token_hash, 'hex');
  dulu bytea[] := array(select decode(x, 'hex') from unnest(coalesce(langganan_tulis.token_lama, '{}')) x);
  tujuan uuid := langganan_tulis.usaha;
  untuk uuid := case when langganan_tulis.usaha_play ~* '^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$' then langganan_tulis.usaha_play::uuid end;
  milik uuid; pegang uuid; lama inti.langganan;
  baru_berhak boolean := inti.berhak(langganan_tulis.keadaan, langganan_tulis.berakhir);
begin
  select l.usaha_id into pegang from inti.langganan l where l.token_hash = h;
  if tujuan is null then
    tujuan := coalesce(pegang,
      (select u.id from public.usaha u where u.id = untuk and inti.tanda_akun(u.pemilik) = langganan_tulis.akun_play),
      (select l.usaha_id from inti.langganan l where l.token_hash = any (dulu) limit 1));
    if tujuan is null then return 'tidak dikenal'; end if;
  end if;
  select u.pemilik into milik from public.usaha u where u.id = tujuan for update;
  if not found then return case when langganan_tulis.usaha is null then 'tidak dikenal' else 'bukan pemilik' end; end if;

  if langganan_tulis.usaha is not null then
    if milik is distinct from langganan_tulis.orang then return 'bukan pemilik'; end if;
    -- Dibeli dari akun Kloply lain. Kalau akun itu sudah dihapus, langganannya boleh dipakai lagi oleh pembelinya.
    if langganan_tulis.akun_play <> inti.tanda_akun(milik) and exists (select from auth.users u where inti.tanda_akun(u.id) = langganan_tulis.akun_play) then
      return 'akun lain';
    end if;
    if pegang <> tujuan and not exists (select from public.usaha u where u.id = pegang and u.pemilik = milik) then return 'akun lain'; end if;
    -- Tidak pernah pindah sendiri: dua HP dengan usaha berbeda bisa saling merebut langganan yang sama.
    if not coalesce(langganan_tulis.pindah, false) and (pegang <> tujuan
      or (pegang is null and untuk <> tujuan and exists (select from public.usaha u where u.id = untuk and u.pemilik = milik))) then
      return 'usaha lain';
    end if;
    delete from inti.langganan l where l.token_hash = h and l.usaha_id <> tujuan;
  end if;

  select l.* into lama from inti.langganan l where l.usaha_id = tujuan for update;
  if found then
    if lama.token_hash = h then
      if lama.diperiksa > langganan_tulis.diperiksa then return 'diabaikan'; end if;
    elsif inti.berhak(lama.keadaan, lama.berakhir) then
      -- Ganti paket yang pembayarannya masih tertunda tidak menghentikan paket yang sedang berjalan.
      if not baru_berhak then return 'diabaikan'; end if;
      if lama.token_hash <> all (dulu) and (inti.batas_paket(langganan_tulis.paket), langganan_tulis.berakhir) <= (inti.batas_paket(lama.paket), lama.berakhir) then
        return 'diabaikan';
      end if;
    elsif langganan_tulis.keadaan = 'habis' and lama.token_hash <> all (dulu) then
      return 'diabaikan';
    end if;
  end if;

  -- Token yang digantikan tidak berlaku lagi di mana pun.
  if baru_berhak then delete from inti.langganan l where l.token_hash = any (dulu) and l.usaha_id <> tujuan; end if;
  insert into inti.langganan values (tujuan, h, langganan_tulis.produk, langganan_tulis.paket_dasar, langganan_tulis.paket, langganan_tulis.keadaan,
    langganan_tulis.berakhir, langganan_tulis.diperiksa)
  on conflict (usaha_id) do update set token_hash = excluded.token_hash, produk = excluded.produk, paket_dasar = excluded.paket_dasar,
    paket = excluded.paket, keadaan = excluded.keadaan, berakhir = excluded.berakhir, diperiksa = excluded.diperiksa;
  -- Selama batas langganan mati, jatah cabang hanya bisa bertambah.
  update public.usaha u set batas_cabang = case when s.langganan_berlaku then inti.batas_cabang(tujuan)
    when baru_berhak then greatest(u.batas_cabang, inti.batas_paket(langganan_tulis.paket)) else u.batas_cabang end
  from inti.setelan s where u.id = tujuan;
  return 'tersimpan';
end $$;

---------------------------------------------------------------------------------------------------------------------------
-- 3. Cabang dan catatannya
---------------------------------------------------------------------------------------------------------------------------
-- Sama dengan 001, ditambah: batas dari paket, dan panggilan ulang dengan id yang sama dijawab 23505 sebelum batasnya diperiksa.
create or replace function public.cabang_tambah(usaha uuid, id uuid, nama text) returns void
language plpgsql security definer set search_path = ''
as $$
begin
  perform inti.jaga('atur', 1, 120, '1 hour');
  perform from public.usaha u where u.id = usaha and u.pemilik = auth.uid() for update;
  if not found then raise exception 'bukan pemilik'; end if;
  if exists (select from public.cabang c where c.usaha_id = usaha and c.id = cabang_tambah.id) then
    raise unique_violation using message = 'cabang sudah ada', constraint = 'cabang_pkey';
  end if;
  if (select count(*) from public.cabang c where c.usaha_id = usaha and c.ditutup is null) >= inti.batas_cabang(usaha) then raise exception 'batas cabang'; end if;
  insert into public.cabang (id, usaha_id, nama) values (cabang_tambah.id, usaha, btrim(cabang_tambah.nama));
end $$;

-- "batal" untuk pindah bahan menyebut kedua cabangnya, supaya penghapusannya sampai ke keduanya.
alter table public.kejadian drop constraint kejadian_check1;
alter table public.kejadian add constraint kejadian_check1 check (case when jenis in ('pindah', 'terima') then cabang_ke is not null else jenis = 'batal' or cabang_ke is null end);

-- Harga jual hanya untuk pemilik. Promo, potongan pesan antar, dan jejak pembetulan dari APK lama masih dikirim sebagai "setelan"; itu juga ditutup.
alter policy baca on public.kejadian using (inti.pemilik(usaha_id) or (jenis <> 'harga_jual' and inti.cabangku(usaha_id) is not null
  and (cabang_id is null or cabang_id = inti.cabangku(usaha_id) or cabang_ke = inti.cabangku(usaha_id))
  and not (jenis = 'setelan' and (coalesce(isi ->> 'kunci', '') ~ '^setelan:(promo|antar):'
    or (cabang_id is null and coalesce(isi ->> 'kunci', '') like 'setelan:ubah:%')))));

-- Sama dengan 002, ditambah: pembatas, cabang yang dikunci, setelan cabang sendiri, dan "batal" untuk pindah bahan.
create or replace function public.kejadian_kirim(usaha uuid, daftar jsonb) returns bigint
language plpgsql security definer set search_path = ''
as $$
declare k jsonb; saya uuid := auth.uid(); milik boolean; cabang_saya uuid; n bigint; c uuid; ke uuid; j text; lama record;
  kunci text; penulis uuid; terkunci uuid[];
begin
  -- [D] 3.000 panggilan per jam. Satu HP mengirim paling cepat sekali tiap 3 detik (1.200 per jam); ini cukup untuk dua HP dengan akun yang sama.
  perform inti.jaga('kirim', 1, 3000, '1 hour');
  select u.pemilik = saya, u.urut into milik, n from public.usaha u where u.id = usaha for update;
  if not found or saya is null then raise exception 'tidak punya akses'; end if;
  cabang_saya := inti.cabangku(usaha);
  if not milik and cabang_saya is null then raise exception 'tidak punya akses'; end if;
  if jsonb_typeof(daftar) is distinct from 'array' or jsonb_array_length(daftar) > 500 then raise exception 'daftar tidak sah'; end if;
  -- [D] 100.000 catatan dan 50 MB per hari. Seminggu tanpa sinyal hanya ratusan catatan, dan riwayat tiga tahun puluhan ribu (perkiraan).
  -- Satu panggilan terbesar (500 x 64 KB = 32 MB) selalu muat di hari yang baru, jadi antrean sebesar apa pun akhirnya terkirim.
  perform inti.jaga('catatan', jsonb_array_length(daftar), 100000, '1 day');
  perform inti.jaga('isi', pg_column_size(daftar), 50 * 1024 * 1024, '1 day');
  terkunci := inti.cabang_terkunci(usaha);
  for k in select value from jsonb_array_elements(daftar) loop
    c := (k ->> 'cabang_id')::uuid; ke := (k ->> 'cabang_ke')::uuid; j := k ->> 'jenis'; kunci := coalesce(k -> 'isi' ->> 'kunci', '');
    if j = 'batal' and ke is not null and kunci !~ '^(pindah|terima):' then raise exception 'batal tidak sah'; end if;
    -- "terima" dan penghapusannya ditulis cabang tujuan; selebihnya ditulis cabang itu sendiri.
    penulis := case when j = 'terima' or (j = 'batal' and ke is not null and kunci like 'terima:%') then ke else c end;
    if not milik then
      if j in ('bahan', 'menu', 'resep', 'harga_jual') or (j = 'setelan' and c is null) then raise exception 'hanya pemilik yang mengubah menu'; end if;
      if penulis is distinct from cabang_saya then raise exception 'bukan cabangmu'; end if;
    end if;
    select x.usaha_id, x.oleh into lama from public.kejadian x where x.id = (k ->> 'id')::uuid;
    if found then
      if lama.usaha_id <> usaha or lama.oleh is distinct from saya then raise exception 'id sudah dipakai'; end if;
      continue;
    end if;
    if exists (select from public.cabang x where x.usaha_id = usaha and x.id in (c, ke) and x.ditutup is not null) then raise exception 'cabang sudah ditutup'; end if;
    if penulis = any (terkunci) then raise exception 'cabang dikunci'; end if;
    n := n + 1;
    insert into public.kejadian (id, usaha_id, cabang_id, cabang_ke, jenis, isi, terjadi, oleh, urut)
    values ((k ->> 'id')::uuid, usaha, c, ke, j, k -> 'isi', (k ->> 'terjadi')::timestamptz, saya, n);
  end loop;
  update public.usaha u set urut = n where u.id = usaha;
  return n;
end $$;

---------------------------------------------------------------------------------------------------------------------------
-- 4. Hak menjalankan dan jadwal
---------------------------------------------------------------------------------------------------------------------------
revoke all on all functions in schema inti from public;
revoke all on function public.usaha_buat(uuid, text, uuid, text), public.usaha_nama(uuid, text), public.cabang_tambah(uuid, uuid, text),
  public.cabang_ubah(uuid, uuid, text, boolean), public.cabang_pilih(uuid, uuid), public.cabang_aktif(uuid), public.undangan_buat(uuid, uuid, text, text),
  public.undangan_batal(uuid, uuid), public.undangan_lihat(text), public.undangan_terima(text), public.anggota_keluar(uuid, uuid),
  public.kejadian_kirim(uuid, jsonb), public.langganan_baca(uuid), public.uji_mulai(timestamptz) from public, anon;
grant execute on function public.usaha_buat(uuid, text, uuid, text), public.usaha_nama(uuid, text), public.cabang_tambah(uuid, uuid, text),
  public.cabang_ubah(uuid, uuid, text, boolean), public.cabang_pilih(uuid, uuid), public.cabang_aktif(uuid), public.undangan_buat(uuid, uuid, text, text),
  public.undangan_batal(uuid, uuid), public.undangan_lihat(text), public.undangan_terima(text), public.anggota_keluar(uuid, uuid),
  public.kejadian_kirim(uuid, jsonb), public.langganan_baca(uuid), public.uji_mulai(timestamptz) to authenticated;
revoke all on function public.langganan_tulis(uuid, uuid, text, text[], text, text, text, text, text, text, timestamptz, timestamptz, boolean) from public, anon, authenticated;
grant execute on function public.langganan_tulis(uuid, uuid, text, text[], text, text, text, text, text, text, timestamptz, timestamptz, boolean) to service_role;

-- pg_cron sudah dipasang server/relay/002_jadwal.sql; di Postgres untuk pengujian tidak ada.
do $$ begin
  if exists (select from pg_extension where extname = 'pg_cron') then perform cron.schedule('usaha-bersih', '15 * * * *', 'select inti.bersihkan()'); end if;
end $$;
notify pgrst, 'reload schema';
