# Merakit semua email Kloply dari satu rangka: perl server/email/buat.pl
# Ubah tampilan di rangka.html dan kalimat di bawah, jangan di templat/*.html.
use strict; use warnings; use FindBin;
my $d = $FindBin::Bin;
# Tempat gambar. Sementara memakai repo publik; ganti ke domain sendiri sebelum rilis, lalu rakit dan pasang ulang.
my $gambar = 'https://raw.githubusercontent.com/berdy11/klop/main/server/email/gambar';
my $hero = qq{<img src="$gambar/pembuka.png" width="180" height="154" alt="" style="display:block;border:0;margin:0 auto 20px">};
my $kode = <<'T';
<p style="margin:28px 0 0;padding:0 0 0 8px;font-size:40px;line-height:48px;font-weight:600;letter-spacing:8px;font-variant-numeric:tabular-nums;color:#1C1916">{{ .Token }}</p>
<p style="margin:16px 0 0"><span style="display:inline-block;padding:7px 16px;border-radius:999px;background-color:#FCE3D2;font-size:14px;line-height:20px;font-weight:500;color:#9A3D06">Berlaku 10 menit</span></p>
T
my $lapor = 'kabari kami lewat aplikasi: buka Lainnya, lalu Kirim masalah ke WA.';
sub tebal { qq{<strong style="font-weight:600;color:#1C1916">$_[0]</strong>} }
sub lewat { qq{<strong style="font-weight:600;color:#1C1916;text-transform:capitalize">{{ .Provider }}</strong>} }
# nama file => subjek, cuplikan di daftar email, judul, isi, kode?, catatan, gambar pembuka?
my %email = (
  'confirm-sign-up' => ['Satu langkah lagi, akun Kloply-mu jadi', 'Ketik kodenya di aplikasi sebelum 10 menit.', 'Satu langkah lagi',
    'Ketik kode ini di aplikasi, lalu kita mulai hitung stokmu.', 1, 'Bukan kamu yang mendaftar? Biarkan saja, akunnya tidak akan aktif.', 1],
  'magic-link-or-otp' => ['Kode masuk Kloply', 'Ketik kodenya di aplikasi sebelum 10 menit.', 'Ini kode masukmu',
    'Ketik di aplikasi untuk lanjut ke catatan usahamu.', 1, 'Kode ini cuma untukmu. Kami tidak pernah menanyakannya, lewat WA sekalipun.'],
  'reauthentication' => ['Ini benar kamu?', 'Ada perubahan penting di akun Kloply-mu.', 'Ini benar kamu?',
    'Ada perubahan penting di akunmu. Kalau memang kamu yang mengubah, ketik kode ini di aplikasi.', 1, 'Bukan kamu? Jangan ketik kodenya, dan jangan berikan ke siapa pun.'],
  'change-email-address' => ['Kode ganti email Kloply', 'Ketik kodenya di aplikasi kalau memang mau pindah email.', 'Pindah ke email baru',
    'Akunmu akan pindah dari ' . tebal('{{ .Email }}') . ' ke ' . tebal('{{ .NewEmail }}') . '. Kalau sudah benar, ketik kode ini di aplikasi.', 1, 'Bukan kamu yang minta? Jangan ketik kodenya, dan jangan berikan ke siapa pun.'],
  'reset-password' => ['Kloply tidak pakai kata sandi', 'Mau masuk? Cukup minta kode baru di aplikasi.', 'Tidak perlu kata sandi',
    'Ada yang minta ganti kata sandi akunmu, padahal Kloply memang tidak memakainya. Mau masuk? Cukup minta kode baru di aplikasi.', 0, 'Bukan kamu yang minta? Biarkan saja, tidak ada yang berubah di akunmu.'],
  'email-address-changed' => ['Email akun Kloply-mu sudah pindah', 'Mulai sekarang, masuk dengan email yang baru.', 'Emailmu sudah pindah',
    'Akunmu sekarang memakai ' . tebal('{{ .Email }}') . ', bukan lagi ' . tebal('{{ .OldEmail }}') . '.', 0, "Bukan kamu yang mengganti? Segera $lapor"],
  'sign-in-method-linked' => ['Cara masuk ke Kloply bertambah', 'Cek sebentar, ini benar kamu?', 'Cara masukmu bertambah',
    'Sekarang akunmu juga bisa dibuka lewat ' . lewat() . '.', 0, "Bukan kamu yang menambahkan? Segera $lapor"],
  'sign-in-method-removed' => ['Cara masuk ke Kloply berkurang', 'Cek sebentar, ini benar kamu?', 'Cara masukmu berkurang',
    'Akunmu tidak bisa lagi dibuka lewat ' . lewat() . '. Cara masuk yang lain tetap bisa.', 0, "Bukan kamu yang menghapus? Segera $lapor"],
);
open my $r, '<:raw', "$d/rangka.html" or die $!; my $rangka = do { local $/; <$r> }; $rangka =~ s/\r//g;
my $daftar = "# Subjek email\n\nDibuat oleh `buat.pl`. Salin subjek ke kolom Subject dan isi file ke kolom Body.\n\n| File | Subject |\n|---|---|\n";
for my $n (sort keys %email) {
  my ($subjek, $cuplikan, $judul, $isi, $ada, $catatan, $buka) = @{ $email{$n} };
  my %v = (SUBJEK => $subjek, CUPLIKAN => $cuplikan, JUDUL => $judul, ISI => $isi, CATATAN => $catatan, GAMBAR => $gambar,
    BLOK => $ada ? $kode : '', HERO => $buka ? $hero : '');
  (my $h = $rangka) =~ s/\[\[(\w+)\]\]/$v{$1} \/\/ die "kolom $1"/ge;
  $h =~ s/\n{2,}/\n/g;
  open my $o, '>:raw', "$d/templat/$n.html" or die $!; print $o $h; close $o;
  $daftar .= "| `$n.html` | $subjek |\n";
}
open my $o, '>:raw', "$d/templat/SUBJEK.md" or die $!; print $o $daftar;
