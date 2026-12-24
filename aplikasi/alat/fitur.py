"""Menjalankan fitur Kloply di emulator dan memeriksa yang tidak bisa diperiksa tes layar: getar, bunyi, dan pemasangan ulang.

Pakai: python3 fitur.py <folder hasil> <apk>
"""
import re, sys, time
from hp import *
from hp import HASIL, PAKET, catatan

APK = sys.argv[2]
VERSI = int(adb("shell", "getprop", "ro.build.version.sdk"))
gagal = []


def periksa(judul, benar, rinci=""):
    tulis(f"{'LOLOS' if benar else 'GAGAL'} {judul}" + (f": {rinci}" if rinci else ""))
    if not benar:
        gagal.append(judul)


def bagian(judul, f):
    sebelum = len(catatan)
    coba(judul, f)
    if any(c.startswith(f"GAGAL {judul}") for c in catatan[sebelum:]):
        gagal.append(judul)


def getaran():
    """Banyaknya getar yang tercatat sistem atas nama Kloply."""
    s = adb("shell", "dumpsys", "vibrator_manager" if VERSI >= 31 else "vibrator", cek=False)
    (HASIL / "getar.txt").write_text(s, encoding="utf-8")
    return len([b for b in s.splitlines() if PAKET in b])


def bunyi():
    """Banyaknya bunyi yang benar-benar diputar lewat pemutar milik Kloply."""
    s = adb("shell", "dumpsys", "audio", cek=False)
    (HASIL / "bunyi.txt").write_text(s, encoding="utf-8")
    uid = re.search(r"userId=(\d+)", adb("shell", "dumpsys", "package", PAKET, cek=False)) or re.search(r"uid=(\d+)", adb("shell", "dumpsys", "package", PAKET))
    milik = set(re.findall(rf"new player piid:(\d+) uid/pid:{uid.group(1)}/", s))
    # Android 14 menulis "event:started", yang sebelumnya "state:started".
    return len([1 for p in re.findall(r"player piid:(\d+) (?:event|state):started", s) if p in milik])


def terasa(judul, aksi, bersuara=True):
    g, b = getaran(), bunyi()
    aksi(); time.sleep(.8)
    g, b = getaran() - g, bunyi() - b
    periksa(f"{judul}: getar", g > 0, f"{g}")
    if bersuara:
        periksa(f"{judul}: bunyi", b > 0, f"{b}")


def tab(nama, tunggu=1.0):
    ketuk(nama, persis=True, tunggu=tunggu)


def buka():
    adb("shell", "am", "start", "-W", "-n", f"{PAKET}/app.kloply.MainActivity"); time.sleep(3)


def siapkan():
    adb("uninstall", PAKET, cek=False); adb("install", "-r", APK); buka()
    ketuk("Mulai"); time.sleep(1); ketuk("Kedai kopi"); time.sleep(1); geser(1500, 500); time.sleep(1)
    isian(0); ketik("Kedai Uji"); tutup_papan()
    geser(1500, 700); time.sleep(1); ketuk("Pilih jam", wajib=False) or ketuk("Jam hitung stok"); time.sleep(1); ketuk("Simpan")
    ketuk("Lanjut", persis=True); time.sleep(1); potret("setup")
    ketuk("Nanti", persis=True); time.sleep(2); potret("beranda")


def umpan():
    for k in ("haptic_feedback_enabled", "vibrate_on"):
        adb("shell", "settings", "put", "system", k, "1", cek=False)
    tab("Lainnya"); geser(1700, 700); time.sleep(1); potret("lainnya")
    terasa("sakelar Efek kaca", lambda: ketuk("Efek kaca"))
    ketuk("Efek kaca")
    tab("Catat"); ketuk("Catat belanja", wajib=False, kali=1) or ketuk("Belanja cepat"); time.sleep(1); potret("belanja")
    terasa("tombol tambah", lambda: ketuk("Tambah 1", wajib=False, kali=1) or ketuk("Tambah"), bersuara=False)
    ketuk("Tutup", persis=True, wajib=False)


def pasangUlang():
    """APK dengan kunci yang sama bisa dipasang di atasnya, dan catatannya tetap ada."""
    adb("install", "-r", APK); buka()
    periksa("catatan tetap ada setelah dipasang ulang", cari("Kedai Uji") is not None)
    potret("dipasang_ulang")


adb("shell", "settings", "put", "secure", "show_ime_with_hard_keyboard", "1")
bagian("siapkan", siapkan)
bagian("umpan", umpan)
bagian("pasang ulang", pasangUlang)
(HASIL / "hasil.txt").write_text("\n".join(catatan) + "\n", encoding="utf-8")
sys.exit(1 if gagal else 0)
