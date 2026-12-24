-- Pembersih relay, tiap jam tepat di awal jam. Terpisah dari 001 karena pg_cron tidak ada di Postgres untuk pengujian.
-- Cara: https://supabase.com/docs/guides/cron/quickstart (dibuka 24 Des 2026).
create extension if not exists pg_cron;
select cron.schedule('relay-bersih', '0 * * * *', 'select relay.bersihkan()');
-- Catatan jalannya jadwal tidak dibersihkan sendiri oleh pg_cron.
select cron.schedule('relay-catatan-jadwal', '30 0 * * *', $$delete from cron.job_run_details where end_time < now() - interval '7 days'$$);
