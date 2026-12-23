# Merakit semua email Kloply dari satu rangka: perl server/email/buat.pl
# Ubah tampilan di rangka.html dan kalimat di bawah, jangan di templat/*.html.
use strict; use warnings; use FindBin;
my $d = $FindBin::Bin;
sub kode { qq{<p style="margin:0 0 8px;font-size:14px;line-height:20px;color:#5A534B">$_[0]</p>\n<p class="kode" style="margin:0;padding:16px 20px;background:#FCE3D2;border-radius:16px;font-family:'Courier New',Courier,monospace;font-size:32px;line-height:40px;font-weight:700;letter-spacing:6px;color:#1C1916">{{ .Token }}</p>\n<p style="margin:8px 0 0;font-size:14px;line-height:20px;color:#5A534B">Berlaku 10 menit dan hanya bisa dipakai sekali.</p>} }
my $lapor = 'Buka Kloply, lalu pilih Lainnya dan Kirim masalah ke WA.';
# nama file => [subjek, cuplikan di daftar email, judul, isi, blok, catatan]
my %email = (
  'confirm-sign-up' => ['Kode untuk membuat akun Kloply', 'Masukkan kodenya di aplikasi. Berlaku 10 menit.', 'Selamat datang di Kloply',
    'Masukkan kode ini di aplikasi. Setelah itu akunmu langsung jadi, dan catatanmu punya cadangan.', kode('Kode masuk'), 'Tidak merasa mendaftar? Abaikan saja email ini. Tanpa kode ini, akunnya tidak akan aktif.'],
  'magic-link-or-otp' => ['Kode masuk Kloply', 'Masukkan kodenya di aplikasi. Berlaku 10 menit.', 'Masuk ke Kloply',
    'Masukkan kode ini di aplikasi.', kode('Kode masuk'), 'Tidak meminta kode ini? Abaikan saja. Jangan berikan kodenya ke siapa pun, termasuk yang mengaku dari Kloply.'],
  'reauthentication' => ['Kode konfirmasi Kloply', 'Masukkan kodenya di aplikasi. Berlaku 10 menit.', 'Pastikan ini kamu',
    'Ada perubahan penting di akunmu. Masukkan kode ini di aplikasi untuk melanjutkan.', kode('Kode konfirmasi'), "Bukan kamu yang mengubah? Jangan berikan kodenya ke siapa pun. $lapor"],
  'change-email-address' => ['Kode ganti email Kloply', 'Masukkan kodenya di aplikasi. Berlaku 10 menit.', 'Ganti email akunmu',
    'Email akun Kloply akan diganti dari <strong>{{ .Email }}</strong> ke <strong>{{ .NewEmail }}</strong>. Masukkan kode ini di aplikasi kalau memang benar.', kode('Kode konfirmasi'), "Bukan kamu yang meminta? Jangan berikan kodenya ke siapa pun. $lapor"],
  'reset-password' => ['Kloply tidak memakai kata sandi', 'Untuk masuk, cukup minta kode baru di aplikasi.', 'Kamu tidak butuh kata sandi',
    'Ada yang meminta ganti kata sandi untuk email ini. Akun Kloply tidak memakai kata sandi. Untuk masuk, buka aplikasinya lalu minta kode baru.', '', 'Bukan kamu yang meminta? Abaikan saja. Akunmu tidak berubah.'],
  'email-address-changed' => ['Email akun Kloply sudah diganti', 'Kalau ini bukan kamu, segera kabari kami.', 'Email akunmu sudah diganti',
    'Email akun Kloply diganti dari <strong>{{ .OldEmail }}</strong> ke <strong>{{ .Email }}</strong>. Mulai sekarang, masuk dengan email yang baru.', '', "Bukan kamu yang mengganti? $lapor"],
  'sign-in-method-linked' => ['Cara masuk baru di akun Kloply', 'Kalau ini bukan kamu, segera kabari kami.', 'Ada cara masuk baru',
    'Akunmu sekarang juga bisa dibuka lewat <strong>{{ .Provider }}</strong>.', '', "Bukan kamu yang menambahkan? $lapor"],
  'sign-in-method-removed' => ['Cara masuk dihapus dari akun Kloply', 'Kalau ini bukan kamu, segera kabari kami.', 'Satu cara masuk dihapus',
    'Akunmu tidak bisa lagi dibuka lewat <strong>{{ .Provider }}</strong>. Cara masuk yang lain tetap bisa dipakai.', '', "Bukan kamu yang menghapus? $lapor"],
);
open my $r, '<:raw', "$d/rangka.html" or die $!; my $rangka = do { local $/; <$r> }; $rangka =~ s/\r//g;
my $daftar = "# Subjek email\n\nDibuat oleh `buat.pl`. Salin subjek ke kolom Subject dan isi file ke kolom Body.\n\n| File | Subject |\n|---|---|\n";
for my $n (sort keys %email) {
  my ($subjek, $cuplikan, $judul, $isi, $blok, $catatan) = @{ $email{$n} };
  my %v = (SUBJEK => $subjek, CUPLIKAN => $cuplikan, JUDUL => $judul, ISI => $isi, CATATAN => $catatan,
    BLOK => $blok && qq{<tr><td style="padding:24px 0 0">\n$blok\n</td></tr>});
  (my $h = $rangka) =~ s/\[\[(\w+)\]\]/$v{$1} \/\/ die "kolom $1"/ge;
  $h =~ s/\n{2,}/\n/g;
  open my $o, '>:raw', "$d/templat/$n.html" or die $!; print $o $h; close $o;
  $daftar .= "| `$n.html` | $subjek |\n";
}
open my $o, '>:raw', "$d/templat/SUBJEK.md" or die $!; print $o $daftar;
