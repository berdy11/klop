"""Halaman karyawan di Chrome emulator dengan papan ketik sungguhan: menyentuh isiannya, lalu memotret layar.

Pakai: python3 ponsel.py <folder hasil> <alamat halaman>
"""
import re, subprocess, sys, time
import xml.etree.ElementTree as ET
from pathlib import Path

HASIL = Path(sys.argv[1]); HASIL.mkdir(parents=True, exist_ok=True)
gagal = []


def adb(*a, biner=False):
    r = subprocess.run(["adb", *a], capture_output=True, timeout=120)
    return r.stdout if biner else r.stdout.decode(errors="replace")


def simpul():
    for _ in range(5):
        adb("shell", "uiautomator", "dump", "/sdcard/p.xml")
        s = adb("exec-out", "cat", "/sdcard/p.xml")
        if "<hierarchy" in s:
            return list(ET.fromstring(s[s.index("<?xml"):]).iter("node"))
        time.sleep(1)
    raise RuntimeError("uiautomator gagal")


def kotak(n):
    return list(map(int, re.findall(r"-?\d+", n.get("bounds"))))


def sentuh(k):
    adb("shell", "input", "tap", str((k[0] + k[2]) // 2), str((k[1] + k[3]) // 2))


def ketuk(teks, kali=12):
    for _ in range(kali):
        for n in simpul():
            if teks in (n.get("text") or "") or teks in (n.get("content-desc") or ""):
                sentuh(kotak(n)); time.sleep(1.5)
                return
        time.sleep(1)
    potret("tidak-ketemu")
    raise RuntimeError(f"tidak ada di layar: {teks}")


def isian():
    """Isian di halaman, bukan bilah alamat Chrome."""
    return [kotak(n) for n in simpul() if "EditText" in n.get("class", "") and "url_bar" not in n.get("resource-id", "")][0]


def potret(nama):
    (HASIL / f"{nama}.png").write_bytes(adb("exec-out", "screencap", "-p", biner=True))


def papan():
    """Batas atas papan ketik di layar, atau None bila tertutup."""
    s = adb("shell", "dumpsys", "window", "InsetsStateController") + adb("shell", "dumpsys", "window")
    for m in re.finditer(r"type=ime[^\n]*?(?:frame|mFrame)=\[(\d+),(\d+)\]\[(\d+),(\d+)\][^\n]*?(?:visible|mVisible)=true", s):
        return int(m[2])
    return None


def periksa(nama):
    time.sleep(2.5)
    potret(nama)
    p, k = papan(), isian()
    tombol = [kotak(n) for n in simpul() if (n.get("text") or n.get("content-desc") or "") in ("Mulai hitung", "Lanjut", "Lewati dulu", "Selesai")]
    atas = min([p or 10**6] + [t[1] for t in tombol if t[3] > t[1]])
    print(f"{nama}: isian {k[1]}–{k[3]}, tombol {[t[1::2] for t in tombol]}, papan ketik mulai {p}", flush=True)
    if p is None:
        gagal.append(f"{nama}: papan ketik tidak terbuka")
    elif k[3] > atas:
        gagal.append(f"{nama}: isian tertutup")


for port in ("3000", "8080"):
    adb("reverse", f"tcp:{port}", f"tcp:{port}")
adb("shell", "echo 'chrome --disable-fre --no-default-browser-check --no-first-run' > /data/local/tmp/chrome-command-line")
adb("shell", "am", "set-debug-app", "--persistent", "com.android.chrome")
adb("shell", "pm", "grant", "com.android.chrome", "android.permission.POST_NOTIFICATIONS")
print(re.findall(r"versionName=\S+", adb("shell", "dumpsys", "package", "com.android.chrome"))[:1], flush=True)

for ukuran in ("1080x2400", "1080x1920"):
    adb("shell", "wm", "size", ukuran); time.sleep(3)
    adb("shell", "am", "force-stop", "com.android.chrome")
    adb("shell", f"am start -a android.intent.action.VIEW -d '{sys.argv[2]}' com.android.chrome"); time.sleep(12)
    potret(f"buka-{ukuran}")
    for _ in range(12):
        if any("Mulai hitung" in (n.get("text") or n.get("content-desc") or "") for n in simpul()):
            break
        time.sleep(2)
    sentuh(isian()); periksa(f"nama-{ukuran}")
    adb("shell", "input", "keyevent", "BACK"); time.sleep(1.5)
    ketuk("Mulai hitung")
    sentuh(isian()); periksa(f"jumlah-{ukuran}")
print("\n".join(gagal) or "semua isian terlihat")
sys.exit(1 if gagal else 0)
