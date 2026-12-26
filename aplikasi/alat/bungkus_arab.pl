#!/usr/bin/perl
# Membungkus isian teks (%1$s) di values-ar dengan U+2068 dan U+2069 (First Strong Isolate, Unicode TR9), supaya nama berhuruf Latin,
# uang, dan tanda kurang tidak mengacak urutan kalimat Arab. Aman dijalankan berulang kali; jalankan setelah menerjemahkan teks baru.
# Pakai: perl aplikasi/alat/bungkus_arab.pl [berkas]
use strict; use warnings; use utf8;
my $f = shift || 'aplikasi/app/src/main/res/values-ar/strings.xml';
open my $h, '<:raw:encoding(UTF-8)', $f or die "$f: $!\n"; my $s = do { local $/; <$h> }; close $h;
$s =~ s/\\u2068|\\u2069|\x{2068}|\x{2069}//g;
my $n = ($s =~ s/(%\d+\$s)/\\u2068$1\\u2069/g) || 0;
open $h, '>:raw:encoding(UTF-8)', $f or die "$f: $!\n"; print $h $s; close $h;
print "$n isian dibungkus\n";
