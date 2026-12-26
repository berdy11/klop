"""Alat bersama untuk uji di emulator: menyentuh layar lewat uiautomator, memotret, merekam, dan mengukur."""
import os, re, statistics, subprocess, sys, time
import xml.etree.ElementTree as ET
from pathlib import Path

HASIL = Path(sys.argv[1]); HASIL.mkdir(parents=True, exist_ok=True)
PAKET = os.environ.get("KLOPLY_PAKET", "app.kloply.uji")
catatan = []


def adb(*a, cek=True, biner=False):
    r = subprocess.run(["adb", *a], capture_output=True, timeout=120)
    if cek and r.returncode:
        raise RuntimeError(f"adb {a}: {r.stderr.decode(errors='replace')}")
    return r.stdout if biner else r.stdout.decode(errors="replace")


def pasang(apk):
    """Dipasang dari awal dalam bahasa Indonesia: emulatornya berbahasa Inggris, dan aplikasinya mengikuti bahasa HP."""
    adb("uninstall", PAKET, cek=False); adb("install", "-r", apk)
    if int(adb("shell", "getprop", "ro.build.version.sdk")) >= 33:
        adb("shell", "cmd", "locale", "set-app-locales", PAKET, "--locales", "id")
        return
    folder = f"/data/data/{PAKET}"
    isi = "<map><string name=\"bahasa\">id</string></map>"
    adb("root", cek=False); time.sleep(4); adb("wait-for-device")
    adb("shell", f"mkdir -p {folder}/shared_prefs && echo '{isi}' > {folder}/shared_prefs/setelan.xml && chown -R $(stat -c %U:%G {folder}) {folder}/shared_prefs "
        f"&& chmod 771 {folder}/shared_prefs && chmod 660 {folder}/shared_prefs/setelan.xml && restorecon -R {folder}")


def tulis(s):
    print(s, flush=True); catatan.append(s)


def pohon():
    for _ in range(4):
        # Yang lama dibuang dulu: kalau layarnya tidak pernah diam, dump gagal dan isi lama terbaca seolah-olah baru.
        adb("shell", "rm", "-f", "/sdcard/p.xml", cek=False)
        kata = adb("shell", "uiautomator", "dump", "/sdcard/p.xml", cek=False)
        s = adb("exec-out", "cat", "/sdcard/p.xml", cek=False)
        if "<hierarchy" in s:
            return ET.fromstring(s[s.index("<?xml"):])
        print("uiautomator:", kata.strip()[:200], flush=True); time.sleep(1)
    raise RuntimeError("uiautomator gagal")


def kotak(n):
    x0, y0, x1, y1 = map(int, re.findall(r"-?\d+", n.get("bounds")))
    return x0, y0, x1, y1


def cari(teks, kelas=None, persis=False):
    ada = []
    for n in pohon().iter("node"):
        if kelas and kelas not in n.get("class", ""):
            continue
        isi = (n.get("text") or "", n.get("content-desc") or "")
        k = kotak(n)
        # Di Android 9, yang belum tergulir ke layar tetap disebut, dengan letak 0,0,0,0.
        if k[2] > k[0] and k[3] > k[1] and (teks in isi if persis else any(teks in s for s in isi)):
            ada.append(k)
    # Nama tab dicari di bilah bawah, jadi yang terbawah yang dipakai.
    return max(ada, key=lambda k: k[1]) if ada and persis else ada[0] if ada else None


def isian(ke=0):
    """Isian ke-n di layar. Namanya tidak dipakai: uiautomator tidak selalu menyebutkannya."""
    ada = [kotak(n) for n in pohon().iter("node") if "EditText" in n.get("class", "")]
    if not -len(ada) <= ke < len(ada):
        raise RuntimeError(f"isian ke-{ke} tidak ada, hanya {len(ada)}")
    x0, y0, x1, y1 = ada[ke]
    adb("shell", "input", "tap", str((x0 + x1) // 2), str((y0 + y1) // 2)); time.sleep(1)


def ketik(s):
    adb("shell", "input", "text", s.replace(" ", "%s")); time.sleep(.5)


def ketuk(teks, kelas=None, wajib=True, tunggu=1.0, persis=False, kali=4):
    for _ in range(kali):
        k = cari(teks, kelas, persis)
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
    ui, rinci = [], []
    for jendela, blok in enumerate(s.split("---PROFILEDATA---")[1::2]):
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
                # Bagian mana yang lama: masukan, animasi, tata letak, atau gambar.
                titik = [int(v[k]) for k in ("HandleInputStart", "AnimationStart", "PerformTraversalsStart", "DrawStart", "SyncQueued")]
                rinci.append((ui[-1], f"j{jendela} " + "/".join(f"{(b - a) / 1e6:.0f}" for a, b in zip(titik, titik[1:]))))
    if ui:
        ui.sort()
        lewat = sum(1 for x in ui if x > 16.7)
        tulis(f"{judul}: {len(ui)} bingkai, tengah {statistics.median(ui):.1f} ms, p90 {ui[int(len(ui) * .9)]:.1f} ms, terlama {ui[-1]:.1f} ms, lewat 16,7 ms: {lewat}")
        if lewat > 2:
            rinci.sort(reverse=True)
            tulis("    jendela masukan/animasi/tata letak/gambar: " + ", ".join(r for _, r in rinci[:8]))
    else:
        tulis(f"{judul}: tidak ada bingkai")


def rekam(nama, aksi, detik=5):
    p = subprocess.Popen(["adb", "shell", "screenrecord", "--time-limit", str(detik), "--size", "540x1200", f"/sdcard/{nama}.mp4"])
    time.sleep(1)
    aksi()
    p.wait(timeout=60)
    time.sleep(1)
    adb("pull", f"/sdcard/{nama}.mp4", str(HASIL / f"{nama}.mp4"), cek=False)


def ukuranLayar():
    return tuple(map(int, re.findall(r"(\d+)x(\d+)", adb("shell", "wm", "size"))[-1]))


def geser(y0, y1, ms=250, x=540):
    """Letaknya untuk layar 1080 x 2400, disesuaikan dengan layar yang dipakai."""
    l, t = LAYAR
    y0, y1, x = round(y0 * t / 2400), round(y1 * t / 2400), round(x * l / 1080)
    adb("shell", "input", "swipe", str(x), str(y0), str(x), str(y1), str(ms))


LAYAR = ukuranLayar()


def tutup_papan():
    """Di emulator yang lambat papan ketiknya bisa baru tercatat terbuka sedetik kemudian, jadi dilihat dua kali."""
    for _ in range(2):
        if "mInputShown=true" in adb("shell", "dumpsys", "input_method"):
            adb("shell", "input", "keyevent", "4")
        time.sleep(1)


def papan(n, nama, ketukan):
    """Papan ketik muncul lalu hilang tiga kali, diukur; lalu dipotret saat terbuka."""
    def buka():
        ketukan(); time.sleep(1.2); tutup_papan()

    # Kali pertama ikut menanggung papan ketiknya yang baru dimuat; yang berikutnya murni kerja Kloply.
    ukur(f"{n} papan ketik {nama}, pertama", buka)
    ukur(f"{n} papan ketik {nama}, berikutnya", lambda: [buka() for _ in range(3)])
    rekam(f"{n}_{nama}", ketukan, 4)
    potret(f"{n}_{nama}")


def simpanGagal(judul):
    """Potret dan isi layar saat gagal, supaya sebabnya bisa dibaca belakangan."""
    nama = "gagal_" + re.sub(r"\W+", "_", judul)
    potret(nama)
    try:
        (HASIL / f"{nama}.xml").write_text(ET.tostring(pohon(), encoding="unicode"), encoding="utf-8")
    except Exception:
        pass


def coba(judul, f):
    try:
        f()
    except Exception as e:  # satu bagian yang gagal tidak menghentikan yang lain
        tulis(f"GAGAL {judul}: {e}")
        simpanGagal(judul)

