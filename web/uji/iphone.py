"""Halaman karyawan di Safari iPhone (Simulator) lewat safaridriver: mengisi seperti karyawan, lalu memotret layar.

Pakai: python3 iphone.py <folder hasil> <alamat halaman>
"""
import json, subprocess, sys, time, urllib.error, urllib.request
from pathlib import Path

HASIL = Path(sys.argv[1]); HASIL.mkdir(parents=True, exist_ok=True)
ALAMAT = sys.argv[2]
gagal = []


def simctl(*a):
    return subprocess.run(["xcrun", "simctl", *a], capture_output=True, text=True, timeout=300)


def minta(cara, jalur, isi=None):
    r = urllib.request.Request("http://localhost:4444" + jalur, None if isi is None else json.dumps(isi).encode(), {"Content-Type": "application/json"}, method=cara)
    try:
        with urllib.request.urlopen(r, timeout=240) as j:
            return json.load(j)["value"]
    except urllib.error.HTTPError as e:
        raise RuntimeError(f"{cara} {jalur}: {e.read().decode()[:400]}") from None
    except TimeoutError:
        raise RuntimeError(f"{cara} {jalur}: terlalu lama") from None


def pilih():
    """iPhone berlayar terkecil dan terbaru yang tersedia di Xcode ini."""
    d = json.loads(simctl("list", "devices", "available", "-j").stdout)["devices"]
    ada = [(r.rsplit(".", 1)[-1], h["name"], h["udid"]) for r, l in d.items() if "iOS" in r for h in l if h["name"].startswith("iPhone")]
    versi = lambda s: [int(x) for x in s.replace("iOS-", "").split("-")]
    ada.sort(key=lambda x: versi(x[0]))
    print(sorted({(a, b) for a, b, _ in ada}), flush=True)
    # Layar terkecil dengan iOS 18 dulu: lebih ringan, dan masih banyak dipakai. Lalu yang terbaru.
    kecil = [x for x in ada if "SE" in x[1] and versi(x[0])[0] < 26]
    return [kecil[-1]] * bool(kecil) + [ada[-1]]


def sambung(udid):
    """Simulator di mesin GitHub kadang butuh beberapa menit sebelum Safari-nya bisa dipanggil."""
    for n in range(6):
        try:
            return Safari(udid)
        except RuntimeError as e:
            print(f"percobaan {n + 1}: {e}", flush=True)
            if n == 5: raise
            time.sleep(20)


class Safari:
    def __init__(self, udid):
        self.udid = udid
        s = minta("POST", "/session", {"capabilities": {"alwaysMatch": {"browserName": "Safari", "platformName": "iOS", "safari:useSimulator": True, "safari:deviceUDID": udid}}})
        self.sesi = "/session/" + s["sessionId"]

    def buka(self, alamat): minta("POST", self.sesi + "/url", {"url": alamat})
    def js(self, kode, *a): return minta("POST", self.sesi + "/execute/sync", {"script": kode, "args": list(a)})
    def tutup(self): minta("DELETE", self.sesi)

    def cari(self, xpath, tunggu=20):
        akhir = time.time() + tunggu
        while True:
            ada = minta("POST", self.sesi + "/elements", {"using": "xpath", "value": xpath})
            if ada: return next(iter(ada[0].values()))
            if time.time() > akhir: raise RuntimeError(f"tidak ada di layar: {xpath}")
            time.sleep(.5)

    def ketuk(self, xpath): minta("POST", f"{self.sesi}/element/{self.cari(xpath)}/click", {}); time.sleep(1.5)
    def tombol(self, nama, lalu):
        """Mengetuk tombol sampai [lalu] tampil. Simulator di mesin Intel terlalu lambat: ketukannya terbaca sebagai tekan lama."""
        letak = f"//button[normalize-space(.)='{nama}' or @aria-label='{nama}']"
        for _ in range(2):
            self.ketuk(letak)
            try:
                return self.cari(lalu, 12)
            except RuntimeError:
                pass
        print(f"ketukan di '{nama}' tidak sampai, ditekan lewat JavaScript", flush=True)
        self.js("document.evaluate(arguments[0], document, null, 9, null).singleNodeValue.click()", letak)
        self.cari(lalu)
    def ketik(self, isi):
        minta("POST", f"{self.sesi}/element/{self.cari('//input')}/value", {"text": isi}); time.sleep(1)
        if self.js("return document.querySelector('input').value") != isi:
            print(f"'{isi}' tidak masuk lewat papan ketik simulator, diisi lewat JavaScript", flush=True)
            self.js("const i = document.querySelector('input'); i.value = arguments[0]; i.dispatchEvent(new Event('input', { bubbles: true }))", isi)
    def teks(self): return self.js("return document.body.innerText")
    def fokus(self, xpath):
        """Mengetuk isian sampai kursornya masuk. Simulatornya lambat, dan ketukan pertama bisa habis menutup gelembung petunjuk Safari."""
        for _ in range(2):
            self.ketuk(xpath)
            akhir = time.time() + 15
            while time.time() < akhir:
                if self.js("return document.activeElement.tagName") == "INPUT":
                    return self.papan()
                time.sleep(1)
        print("ketukan di isian tidak sampai, kursornya dipasang lewat JavaScript; papan ketiknya tidak ikut teruji", flush=True)
        self.js("document.querySelector('input').focus()")

    def papan(self):
        """Papan ketik layar. Simulator kadang memakai papan ketik komputer, dan menggantinya dengan Cmd+K."""
        for n in range(2):
            time.sleep(4)
            if self.js("return visualViewport.height < innerHeight - 100 || innerHeight < screen.height * .6"): return
            if n == 0:
                r = subprocess.run(["osascript", "-e", 'tell application "Simulator" to activate', "-e", 'tell application "System Events" to keystroke "k" using command down'], capture_output=True, text=True)
                print("Cmd+K:", r.returncode, r.stderr.strip()[:200], flush=True)
        print("papan ketik layar tidak muncul di simulator ini", flush=True)

    def potret(self, nama): simctl("io", self.udid, "screenshot", str(HASIL / f"{nama}.png"))

    def periksa(self, nama):
        """Isian yang sedang diketik dan tombol utamanya harus terlihat di atas papan ketik, tanpa gulir ke samping."""
        time.sleep(1.5)
        self.potret(nama)
        u = self.js("""const v = visualViewport, k = document.activeElement.getBoundingClientRect(), d = document.documentElement;
          return { tinggi: v.height, geser: v.offsetTop, penuh: innerHeight, zum: v.scale, lebar: d.scrollWidth - d.clientWidth, isian: [k.top, k.bottom], aktif: document.activeElement.tagName,
            tombol: [...document.querySelectorAll('button')].map(b => [b.innerText.trim(), b.getBoundingClientRect().top, b.getBoundingClientRect().bottom]) }""")
        print(nama, json.dumps(u, ensure_ascii=False), flush=True)
        if u["aktif"] != "INPUT": gagal.append(f"{nama}: isiannya tidak aktif")
        if u["isian"][1] > u["geser"] + u["tinggi"] + 1: gagal.append(f"{nama}: isian tertutup papan ketik")
        if u["zum"] > 1.01: gagal.append(f"{nama}: Safari memperbesar halaman ({u['zum']})")
        if u["lebar"] > 0: gagal.append(f"{nama}: halaman bisa digeser ke samping {u['lebar']} px")


driver = subprocess.Popen(["safaridriver", "-p", "4444"])
time.sleep(3)
try:
    for ios, hp, udid in pilih():
        print("==", hp, ios, flush=True)
        subprocess.run(["defaults", "write", "com.apple.iphonesimulator", "DevicePreferences", "-dict-add", udid, "<dict><key>ConnectHardwareKeyboard</key><false/></dict>"])
        simctl("boot", udid)
        subprocess.run(["open", "-a", "Simulator", "--args", "-CurrentDeviceUDID", udid])
        try:
            simctl("bootstatus", udid, "-b")
        except subprocess.TimeoutExpired:
            print("belum selesai menyala, tetap dicoba", flush=True)
        time.sleep(30)
        simctl("io", udid, "screenshot", str(HASIL / "nyala.png"))
        nama = hp.split("(")[0].strip().replace(" ", "-") + "-" + ios.split("-")[1]
        s = sambung(udid)
        try:
            s.buka(ALAMAT)
            s.cari("//button[normalize-space(.)='Mulai hitung']", 60)
            s.potret(f"{nama}-1-buka")
            s.fokus("//input"); s.periksa(f"{nama}-2-nama")
            s.ketik("Rani")
            s.tombol("Mulai hitung", "//button[normalize-space(.)='Lewati dulu']"); s.potret(f"{nama}-3-bahan")
            s.fokus("//input"); s.periksa(f"{nama}-4-jumlah")
            s.ketik("12"); s.potret(f"{nama}-5-terisi")
            print(s.teks(), flush=True)
            s.tombol("Lanjut", "//h1[contains(., 'Gula')]"); s.potret(f"{nama}-6-berikut")
            print(s.teks(), flush=True)
        except RuntimeError as e:
            gagal.append(f"{hp}: {e}"); s.potret(f"{nama}-gagal"); print(s.teks(), flush=True)
        finally:
            s.tutup(); simctl("shutdown", udid)
finally:
    driver.terminate()
print("\n".join(gagal) or "semua lancar")
sys.exit(1 if gagal else 0)
