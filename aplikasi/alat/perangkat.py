"""Menjalankan aplikasi di emulator: membuka papan ketik sungguhan, memotret, merekam, dan mengukur bingkai.

Pakai: python3 perangkat.py <folder hasil> <nama>=<apk> [<nama>=<apk> ...]
Tidak mengirim apa pun ke server: layar masuk hanya dibuka dan isian emailnya disentuh.
"""
import re, subprocess, sys, time
from hp import *
from hp import HASIL, PAKET, catatan


def jalankan(n, apk):
    tulis(f"== {n}")
    adb("uninstall", PAKET, cek=False)
    adb("install", "-r", apk)
    s = adb("shell", "am", "start", "-W", "-n", f"{PAKET}/app.kloply.MainActivity")
    tulis(f"{n} mulai dingin: {re.search(r'TotalTime: (.*)', s).group(1).strip()} ms")
    time.sleep(3); potret(f"{n}_perkenalan")
    if n == "terolah":
        # Meniru yang dikerjakan Android saat HP diam: daftar profilnya dibaca, lalu kodenya diolah.
        adb("shell", "am", "broadcast", "-a", "androidx.profileinstaller.action.INSTALL_PROFILE", f"{PAKET}/androidx.profileinstaller.ProfileInstallReceiver")
        time.sleep(3); adb("shell", "am", "force-stop", PAKET)
        tulis(f"{n} olah kode: " + adb("shell", "cmd", "package", "compile", "-f", "-m", "speed-profile", PAKET).strip())
        s = adb("shell", "am", "start", "-W", "-n", f"{PAKET}/app.kloply.MainActivity")
        tulis(f"{n} mulai dingin: {re.search(r'TotalTime: (.*)', s).group(1).strip()} ms")
        time.sleep(3)

    def tab(nama, tunggu=1.0):
        ketuk(nama, persis=True, tunggu=tunggu)

    def setup():
        ketuk("Mulai"); time.sleep(1)
        geser(1500, 500); time.sleep(1)
        ketuk("Jenis lain"); time.sleep(1); tutup_papan()
        papan(n, "nama_usaha", lambda: isian(1))
        ketik("Kedai Uji"); tutup_papan(); potret(f"{n}_setup")
    coba(f"{n} setup", setup)

    def roda():
        geser(1500, 700); time.sleep(1)
        ketuk("Pilih jam", wajib=False) or ketuk("Jam hitung stok")
        time.sleep(1); potret(f"{n}_roda")
        ukur(f"{n} roda jam", lambda: [geser(1500, 1900, 120, 400) or time.sleep(1) for _ in range(4)])
        potret(f"{n}_roda_diputar")
        ketuk("Simpan")
    coba(f"{n} roda", roda)

    def beranda():
        if not ketuk("Nanti", persis=True, wajib=False, kali=1):
            geser(700, 1700); geser(700, 1700); time.sleep(1); ketuk("Kedai kopi"); ketuk("Lanjut", persis=True); time.sleep(1)
            ketuk("Nanti", persis=True)
        time.sleep(2); potret(f"{n}_beranda")
        ketuk("contoh", wajib=False, kali=1); time.sleep(1); potret(f"{n}_beranda_contoh")
        ukur(f"{n} gulir Beranda", lambda: [geser(1700, 500) or time.sleep(.6) or geser(500, 1700) or time.sleep(.6) for _ in range(4)])
        ukur(f"{n} ganti tab", lambda: [tab(t, .7) for t in ("Hitung", "Catat", "Menu", "Lainnya", "Beranda")])
        rekam(f"{n}_ganti_tab", lambda: [tab(t, .3) for t in ("Catat", "Menu")], 8)
    coba(f"{n} beranda", beranda)

    def profil(nama, aksi, detik):
        """Kode mana yang memakan waktu utas utama. Daftarnya dari yang paling berat, termasuk yang dipanggilnya."""
        p = subprocess.Popen(["adb", "shell", "simpleperf", "record", "--app", PAKET, "-e", "cpu-clock", "-f", "2000", "-g",
                              "--duration", str(detik), "-o", "/data/local/tmp/p.data"], stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
        time.sleep(2)
        aksi()
        (HASIL / f"profil_{nama}_catatan.txt").write_bytes(p.communicate(timeout=120)[0])
        (HASIL / f"profil_{nama}_utas.txt").write_text(adb("shell", "simpleperf", "report", "-i", "/data/local/tmp/p.data", "--sort", "comm", cek=False), encoding="utf-8")
        (HASIL / f"profil_{nama}_gambar.txt").write_text(
            adb("shell", "simpleperf", "report", "-i", "/data/local/tmp/p.data", "--comms", "RenderThread", "--children",
                "--sort", "symbol", "--percent-limit", "1", cek=False), encoding="utf-8")
        for jenis, tambahan in (("jumlah", ["--children"]), ("sendiri", [])):
            s = adb("shell", "simpleperf", "report", "-i", "/data/local/tmp/p.data", "--comms", PAKET[:15], *tambahan,
                    "--sort", "symbol", "--percent-limit", "0.4", cek=False)
            (HASIL / f"profil_{nama}_{jenis}.txt").write_text(s, encoding="utf-8")
        pohonnya = adb("shell", "simpleperf", "report", "-i", "/data/local/tmp/p.data", "--comms", PAKET[:15], "--children",
                       "-g", "caller", "--sort", "comm", "--percent-limit", "2", "--max-stack", "90", cek=False)
        (HASIL / f"profil_{nama}_pohon.txt").write_text(pohonnya[:3_000_000], encoding="utf-8")

    if n == "profil":
        def buka():
            adb("shell", "am", "start", "-W", "-n", f"{PAKET}/app.kloply.MainActivity")
        adb("root", cek=False); time.sleep(3); adb("wait-for-device")
        adb("shell", "am", "force-stop", PAKET); time.sleep(1)
        coba("profil buka", lambda: profil("buka", buka, 9))
        time.sleep(3)
        def lembar():
            tab("Catat"); ketuk("Belanja cepat"); time.sleep(1); geser(1700, 900); time.sleep(1)
            x = isian(1); tutup_papan()
            profil("lembar", lambda: [isian(1) or time.sleep(.6) or tutup_papan() for _ in range(3)], 16)
        coba("profil lembar", lembar)
        return

    def catat():
        tab("Catat"); potret(f"{n}_catat")
        ketuk("Catat belanja", wajib=False, kali=1) or ketuk("Belanja cepat"); time.sleep(1); potret(f"{n}_lembar_belanja")
        geser(1700, 900); time.sleep(1)
        papan(n, "total_belanja", lambda: isian(1))
        ketik("390000"); potret(f"{n}_total_terisi"); tutup_papan()
        ketuk("Tutup", persis=True)
    coba(f"{n} catat", catat)

    def menu():
        tab("Menu"); potret(f"{n}_menu")
        ukur(f"{n} gulir Menu", lambda: [geser(1700, 500) or time.sleep(.6) or geser(500, 1700) or time.sleep(.6) for _ in range(4)])
        ketuk("Cafe latte"); time.sleep(1)
        papan(n, "harga_menu", lambda: isian(0)); tutup_papan()
        ketuk("Tutup", persis=True)
    coba(f"{n} menu", menu)

    def buka_lagi(mode):
        """Aplikasi ditutup lalu dibuka lagi: berapa lama, dan apa yang terlihat selama menunggu."""
        adb("shell", "am", "force-stop", PAKET); time.sleep(1); adb("logcat", "-c")
        def buka():
            adb("shell", "am", "start", "-n", f"{PAKET}/app.kloply.MainActivity"); time.sleep(3)
        rekam(f"{n}_buka_{mode}", buka, 9)
        potret(f"{n}_buka_{mode}")
        log = adb("shell", "logcat", "-d", "-s", "ActivityTaskManager:I", "Choreographer:I", "AndroidRuntime:E")
        for b in log.splitlines():
            if "Displayed" in b or "Skipped" in b or "Relaunch" in b or "FATAL" in b:
                tulis(f"{n} buka lagi {mode}: {b.split(': ', 1)[-1].strip()}")

    def lainnya():
        tab("Lainnya"); geser(1700, 700); time.sleep(1); potret(f"{n}_lainnya")
        buka_lagi("terang")
        if n != "lama":
            tab("Lainnya"); geser(1700, 700); time.sleep(1)
            ketuk("Mode gelap"); time.sleep(1); potret(f"{n}_gelap")
            buka_lagi("gelap")
            tab("Lainnya"); geser(1700, 700); time.sleep(1); ketuk("Mode gelap"); time.sleep(1)
    coba(f"{n} lainnya", lainnya)

    def masuk():
        tab("Lainnya"); geser(700, 1700); geser(700, 1700); time.sleep(1)
        if ketuk("Belum masuk", wajib=False):
            papan(n, "masuk", lambda: isian(0)); tutup_papan()
    coba(f"{n} masuk", masuk)


adb("shell", "settings", "put", "secure", "show_ime_with_hard_keyboard", "1")
for a in sys.argv[2:]:
    n, apk = a.split("=", 1)
    coba(n, lambda: jalankan(n, apk))
(HASIL / "ukuran.txt").write_text("\n".join(catatan) + "\n", encoding="utf-8")
