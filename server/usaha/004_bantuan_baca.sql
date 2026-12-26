-- Bantuan baca penjualan lewat AI (server/baca): jatah per akun dan batas belanja harian. Dipasang setelah 003.
-- Isi file, catatan, dan foto tidak pernah masuk ke database; yang dicatat hanya banyaknya bacaan dan biayanya per hari.

-- Sepersejuta dolar per hari. [D] 330000 = US$0,33, sekitar US$10 per bulan. 0 mematikan bantuannya tanpa memasang ulang apa pun.
alter table inti.setelan add column baca_harian bigint not null default 330000 check (baca_harian >= 0);

create table inti.baca (
  hari   date primary key,
  banyak integer not null,
  biaya  bigint not null -- sepersejuta dolar
);
alter table inti.baca enable row level security;
revoke all on inti.baca from public, anon, authenticated;

-- 'boleh', 'pro' (foto hanya untuk paket berbayar, dan hanya bila batas langganan menyala), atau 'penuh' (belanja hari ini habis).
-- Jatah [D] 10 per hari per akun; yang ke-11 dijawab 429.
create function public.baca_mulai(foto boolean) returns text
language plpgsql security definer set search_path = ''
as $$
begin
  if auth.uid() is null then raise exception 'belum masuk'; end if;
  if (select s.baca_harian from inti.setelan s) <= coalesce((select b.biaya from inti.baca b where b.hari = current_date), 0) then return 'penuh'; end if;
  if foto and (select s.langganan_berlaku from inti.setelan s) and not exists (
    select from public.usaha u where (u.pemilik = auth.uid() or exists (select from public.anggota a where a.usaha_id = u.id and a.orang = auth.uid()))
      and (inti.paket(u.id)).paket <> 'gratis') then return 'pro'; end if;
  perform inti.jaga('baca', 1, 10, '1 day');
  return 'boleh';
end $$;

-- Hanya dipanggil Edge Function setelah bacaannya selesai.
create function public.baca_catat(biaya bigint) returns void
language sql security definer set search_path = ''
as $$
  insert into inti.baca as b (hari, banyak, biaya) values (current_date, 1, greatest(baca_catat.biaya, 0))
  on conflict (hari) do update set banyak = b.banyak + 1, biaya = b.biaya + excluded.biaya;
$$;

revoke all on function public.baca_mulai(boolean), public.baca_catat(bigint) from public, anon, authenticated;
grant execute on function public.baca_mulai(boolean) to authenticated;
grant execute on function public.baca_catat(bigint) to service_role;
notify pgrst, 'reload schema';
