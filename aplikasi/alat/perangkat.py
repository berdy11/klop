"""Menjalankan aplikasi di emulator: membuka papan ketik sungguhan, memotret, merekam, dan mengukur bingkai.

Pakai: python3 perangkat.py <folder hasil> <nama>=<apk> [<nama>=<apk> ...]
Tidak mengirim apa pun ke server: layar masuk hanya dibuka dan isian emailnya disentuh.
"""
import re, statistics, subprocess, sys, time
import xml.etree.ElementTree as ET
from pathlib import Path

HASIL = Path(sys.argv[1]); HASIL.mkdir(parents=True, exist_ok=True)
PAKET = "app.kloply.uji"
catatan = []


def adb(*a, cek=True, biner=False):
    r = subprocess.run(["adb", *a], capture_output=True, timeout=120)
    if cek and r.returncode:
        raise RuntimeError(f"adb {a}: {r.stderr.decode(errors='replace')}")
    return r.stdout if biner else r.stdout.decode(errors="replace")


def tulis(s):
    print(s, flush=True); catatan.append(s)


def pohon():
    for _ in range(4):
        adb("shell", "uiautomator", "dump", "/sdcard/p.xml", cek=False)
        s = adb("exec-out", "cat", "/sdcard/p.xml", cek=False)
        if "<hierarchy" in s:
            return ET.fromstring(s[s.index("<?xml"):])
        time.sleep(1)
    raise RuntimeError("uiautomator gagal")


def kotak(n):
    x0, y0, x1, y1 = map(int, re.findall(r"-?\d+", n.get("bounds")))
    return x0, y0, x1, y1


def cari(teks, kelas=None):
    for n in pohon().iter("node"):
        if kelas and kelas not in n.get("class", ""):
            continue
        if teks in (n.get("text") or "") or teks in (n.get("content-desc") or ""):
            return kotak(n)
    return None


def ketuk(teks, kelas=None, wajib=True, tunggu=1.0):
    for _ in range(4):
        k = cari(teks, kelas)
        if k:
            adb("shell", "input", "tap", str((k[0] + k[2]) // 2), str((k[1] + k[3]) // 2))
            time.sleep(tunggu)
            return k
        time.sleep(1)
    if wajib:
        raise RuntimeError(f"tidak ada di layar: {teks}")
    return None


def potret(nama):
    (HASIL / f"{nama}.png").write_bytes(adb("exec-out", "screencap", "-p", biner=True))


def ukur(judul, aksi):
    """Waktu utas utama per bingkai, tidak termasuk GPU: emulatornya tanpa kartu grafis."""
    adb("shell", "dumpsys", "gfxinfo", PAKET, "reset", cek=False)
    aksi()
    s = adb("shell", "dumpsys", "gfxinfo", PAKET, "framestats", cek=False)
    ui = []
    for blok in s.split("---PROFILEDATA---")[1::2]:
        baris = [b for b in blok.strip().splitlines() if b]
        if not baris:
            continue
        nama = baris[0].rstrip(",").split(",")
        for b in baris[1:]:
            v = dict(zip(nama, b.rstrip(",").split(",")))
            try:
                mulai, akhir = int(v["HandleInputStart"]), int(v["SyncQueued"])
            except (KeyError, ValueError):
                continue
            if v.get("Flags") == "0" and 0 < mulai < akhir:
                ui.append((akhir - mulai) / 1e6)
    if ui:
        ui.sort()
        lewat = sum(1 for x in ui if x > 16.7)
        tulis(f"{judul}: {len(ui)} bingkai, tengah {statistics.median(ui):.1f} ms, p90 {ui[int(len(ui) * .9)]:.1f} ms, terlama {ui[-1]:.1f} ms, lewat 16,7 ms: {lewat}")
    else:
        tulis(f"{judul}: tidak ada bingkai")


def rekam(nama, aksi, detik=5):
    p = subprocess.Popen(["adb", "shell", "screenrecord", "--time-limit", str(detik), "--size", "540x1200", f"/sdcard/{nama}.mp4"])
    time.sleep(1)
    aksi()
    p.wait(timeout=60)
    time.sleep(1)
    adb("pull", f"/sdcard/{nama}.mp4", str(HASIL / f"{nama}.mp4"), cek=False)


def geser(y0, y1, ms=250, x=540):
    adb("shell", "input", "swipe", str(x), str(y0), str(x), str(y1), str(ms))


def tutup_papan():
    if "mInputShown=true" in adb("shell", "dumpsys", "input_method"):
        adb("shell", "input", "keyevent", "4"); time.sleep(1)


def papan(n, nama, ketukan):
    """Papan ketik muncul lalu hilang tiga kali, diukur; lalu dipotret saat terbuka."""
    def tiga():
        for _ in range(3):
            ketukan(); time.sleep(1.2); tutup_papan()
    ukur(f"{n} papan ketik {nama}", tiga)
    rekam(f"{n}_{nama}", ketukan, 4)
    potret(f"{n}_{nama}")


def coba(judul, f):
    try:
        f()
    except Exception as e:  # satu bagian yang gagal tidak menghentikan yang lain
        tulis(f"GAGAL {judul}: {e}")
        potret("gagal_" + re.sub(r"\W+", "_", judul))


def jalankan(n, apk):
    tulis(f"== {n}")
    adb("uninstall", PAKET, cek=False)
    adb("install", "-r", apk)
    s = adb("shell", "am", "start", "-W", "-n", f"{PAKET}/app.kloply.MainActivity")
    tulis(f"{n} mulai dingin: {re.search(r'TotalTime: (.*)', s).group(1).strip()} ms")
    time.sleep(3); potret(f"{n}_perkenalan")

    def setup():
        ketuk("Mulai"); time.sleep(1)
        geser(1500, 500); time.sleep(1)
        ketuk("Jenis lain"); time.sleep(1); tutup_papan()
        potret(f"{n}_jenis_lain")
        papan(n, "nama_usaha", lambda: ketuk("Nama usaha", "EditText"))
        tutup_papan()
    coba(f"{n} setup", setup)

    def roda():
        ketuk("Jam hitung", wajib=False) or ketuk("Pilih jam")
        time.sleep(1); potret(f"{n}_roda")
        ukur(f"{n} roda jam", lambda: [geser(1900, 1500, 120, 440) or time.sleep(1) for _ in range(4)])
        adb("shell", "input", "keyevent", "4"); time.sleep(1)
    coba(f"{n} roda", roda)

    def beranda():
        ketuk("Nanti"); time.sleep(2); potret(f"{n}_beranda")
        ukur(f"{n} gulir Beranda", lambda: [geser(1700, 500) or time.sleep(.6) or geser(500, 1700) or time.sleep(.6) for _ in range(4)])
        ukur(f"{n} ganti tab", lambda: [ketuk(t, tunggu=.7) for t in ("Hitung", "Catat", "Menu", "Lainnya", "Beranda")])
    coba(f"{n} beranda", beranda)

    def catat():
        ketuk("Catat"); time.sleep(1); potret(f"{n}_catat")
        ketuk("Catat belanja", wajib=False) or ketuk("Belanja")
        time.sleep(1.5); potret(f"{n}_lembar_belanja")
    coba(f"{n} catat", catat)

    def harga():
        papan(n, "lembar", lambda: ketuk("", "EditText"))
        tutup_papan(); adb("shell", "input", "keyevent", "4"); time.sleep(1)
    coba(f"{n} lembar", harga)

    def menu():
        ketuk("Menu"); time.sleep(1); potret(f"{n}_menu")
        ukur(f"{n} gulir Menu", lambda: [geser(1700, 500) or time.sleep(.6) or geser(500, 1700) or time.sleep(.6) for _ in range(4)])
        if cari("", "EditText"):
            papan(n, "menu", lambda: ketuk("", "EditText")); tutup_papan()
    coba(f"{n} menu", menu)

    def masuk():
        ketuk("Lainnya"); time.sleep(1); potret(f"{n}_lainnya")
        if not ketuk("Masuk", wajib=False):
            return
        time.sleep(1); papan(n, "masuk", lambda: ketuk("", "EditText")); tutup_papan()
    coba(f"{n} masuk", masuk)


adb("shell", "settings", "put", "secure", "show_ime_with_hard_keyboard", "1")
for a in sys.argv[2:]:
    n, apk = a.split("=", 1)
    coba(n, lambda: jalankan(n, apk))
(HASIL / "ukuran.txt").write_text("\n".join(catatan) + "\n", encoding="utf-8")
