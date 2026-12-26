#!/usr/bin/perl
# Memeriksa berkas terjemahan terhadap teks Indonesia, tanpa merakit aplikasi.
# Pakai: perl aplikasi/alat/cek_terjemahan.pl <es|pt|ms|vi|th|tr|ar|en> [folder res]
# Keluar 1 bila ada kunci yang kurang atau berlebih, isian (%1$s) yang berbeda, jumlah butir daftar yang berbeda, XML rusak, atau tanda petik yang belum di-escape.
use strict; use warnings; use utf8; use open qw(:std :utf8);
my ($b, $res) = @ARGV; die "bahasa?\n" unless $b; $res ||= 'aplikasi/app/src/main/res';
my %JAMAK = (en=>'one other', es=>'one many other', pt=>'one many other', ms=>'other', vi=>'other', th=>'other', tr=>'one other', ar=>'zero one two few many other');
my $salah = 0; sub lapor { print "@_\n"; $salah++ }
sub muat {
  my $f = shift; open my $h, '<:encoding(UTF-8)', $f or die "$f: $!\n"; local $/; my $s = <$h>; $s =~ s/<!--.*?-->//gs; my (%i, %bilangan);
  while ($s =~ m{<(string|plurals|string-array)\s+([^>]*)>(.*?)</\1>}gs) {
    my ($t, $a, $isi) = ($1, $2, $3); next if $a =~ /translatable="false"/; my ($n) = $a =~ /name="([^"]+)"/;
    lapor("$f: kunci ganda $n") if $i{"$t $n"};
    if ($t eq 'string') { $i{"$t $n"} = [$isi] }
    else { while ($isi =~ m{<item(?:\s+quantity="(\w+)")?>(.*?)</item>}gs) { push @{$i{"$t $n"}}, $2; push @{$bilangan{$n}}, $1 if $1 } }
  }
  lapor("$f: tag tidak seimbang") if (() = $s =~ /<string[ >]/g) != (() = $s =~ m{</string>}g) or (() = $s =~ /<item[ >]/g) != (() = $s =~ m{</item>}g);
  return (\%i, \%bilangan);
}
sub isian { join ' ', sort($_[0] =~ /%(?:\d+\$)?[-,.0-9]*[a-z%]/g) }
my ($id) = muat("$res/values/strings.xml"); my ($t, $bil) = muat("$res/values-$b/strings.xml");
for (sort keys %$id) { lapor("KURANG $_") unless $t->{$_} } for (sort keys %$t) { lapor("LEBIH $_") unless $id->{$_} }
for my $k (sort keys %$t) { my $a = $id->{$k} or next; my $c = $t->{$k};
  if ($k =~ /^plurals (.*)/) { my $u = isian($a->[-1]); lapor("ISIAN $k: '$u' vs '" . isian($c->[-1]) . "'") if $u ne isian($c->[-1]);
    lapor("JAMAK $k: " . join(' ', @{$bil->{$1} || []}) . " (harus: $JAMAK{$b})") if join(' ', sort @{$bil->{$1} || []}) ne join(' ', sort split ' ', $JAMAK{$b}); }
  else { lapor("JUMLAH BUTIR $k") if @$a != @$c; for my $n (0 .. $#$a) { next unless defined $c->[$n]; lapor("ISIAN $k: '" . isian($a->[$n]) . "' vs '" . isian($c->[$n]) . "'") if isian($a->[$n]) ne isian($c->[$n]) } }
  for (@$c) { lapor("PETIK $k: $_") if /(?<!\\)'/ and !/^".*"$/s; lapor("AMP $k: $_") if /&(?!amp;|lt;|gt;|quot;|apos;|#)/; lapor("KOSONG $k") if /^\s*$/ }
}
print scalar(keys %$t), " teks diperiksa, $salah masalah\n"; exit($salah ? 1 : 0);
