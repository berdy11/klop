"""Menjalankan fitur Kloply di emulator dan memeriksa yang tidak bisa diperiksa tes layar: getar, bunyi, dan pemasangan ulang.

Pakai: python3 fitur.py <folder hasil> <apk> <inti|isian>
"isian" menyentuh setiap isian di layar kecil dengan papan ketik terbuka; "inti" selebihnya. KLOPLY_HANYA menyaring uji isian
menurut namanya, misalnya "promo|rutin", supaya satu perbaikan bisa dicoba cepat.
"""
import os, re, struct, sys, time
from hp import *
from hp import HASIL, LAYAR, PAKET, catatan
from foto_uji import ISI

APK = sys.argv[2]
BAGIAN = sys.argv[3]
HANYA = os.environ.get("KLOPLY_HANYA", "")
LANGGANAN = os.environ.get("KLOPLY_LANGGANAN") == "1"
VERSI = int(adb("shell", "getprop", "ro.build.version.sdk"))
gagal = []
MOTOR = True


def periksa(judul, benar, rinci=""):
    tulis(f"{'LOLOS' if benar else 'GAGAL'} {judul}" + (f": {rinci}" if rinci else ""))
    if not benar:
        gagal.append(judul); simpanGagal(judul)


def bagian(judul, f):
    sebelum = len(catatan)
    coba(judul, f)
    if any(c.startswith(f"GAGAL {judul}") for c in catatan[sebelum:]):
        gagal.append(judul)


def getaran():
    """Banyaknya getar yang tercatat sistem atas nama Kloply."""
    s = adb("shell", "dumpsys", "vibrator_manager" if VERSI >= 31 else "vibrator", cek=False)
    (HASIL / "getar.txt").write_text(s, encoding="utf-8")
    # Getar yang ditolak sistem juga tercatat, dengan status "ignored".
    return len([b for b in s.splitlines() if PAKET in b and "ignored" not in b.lower()])


def bunyi():
    """Banyaknya bunyi yang benar-benar diputar lewat pemutar milik Kloply."""
    s = adb("shell", "dumpsys", "audio", cek=False)
    (HASIL / "bunyi.txt").write_text(s, encoding="utf-8")
    uid = re.search(r"userId=(\d+)", adb("shell", "dumpsys", "package", PAKET, cek=False)) or re.search(r"uid=(\d+)", adb("shell", "dumpsys", "package", PAKET))
    milik = set(re.findall(rf"new player piid:(\d+) uid/pid:{uid.group(1)}/", s))
    # Android 14 menulis "event:started", yang sebelumnya "state:started".
    return len([1 for p in re.findall(r"player piid:(\d+) (?:event|state):started", s) if p in milik])


def getarSentuhan(nyala):
    adb("shell", "settings", "put", "system", "haptic_feedback_enabled", "1" if nyala else "0"); time.sleep(1)


def keSakelar():
    """Lainnya, digulir sampai sakelar Efek kaca bisa diketuk. Daftarnya bisa bertambah panjang, dan menu bawah menutupi baris terakhir."""
    tab("Lainnya")
    for _ in range(6):
        k = cari("Efek kaca")
        if k and k[3] < 2000 * LAYAR[1] / 2400:
            return
        geser(1700, 1200, 600); time.sleep(1)
    raise RuntimeError("sakelar Efek kaca tidak tercapai")


def getarSendiri():
    """HP yang getar sentuhannya mati: diam sampai pengguna menyalakan Getaran di Kloply (laporan pemilik, 25 Des 2026)."""
    getarSentuhan(False)
    tab("Beranda"); keSakelar(); potret("getar_ikut_hp")
    g = getaran(); ketuk("Efek kaca"); ketuk("Efek kaca"); time.sleep(.8)
    periksa("getar mengikuti HP yang mati", getaran() == g, f"{getaran() - g}")
    terasa("sakelar Getaran dinyalakan", lambda: ketuk("Getaran"), bersuara=False); potret("getar_dinyalakan")
    terasa("sakelar setelah Getaran dinyalakan", lambda: ketuk("Efek kaca"), bersuara=False)
    ketuk("Efek kaca")
    # Getaran dimatikan: bunyinya tetap ada (laporan pemilik, 26 Des 2026).
    ketuk("Getaran"); time.sleep(1); g, b = getaran(), bunyi()
    ketuk("Efek kaca"); time.sleep(.8); potret("getar_dimatikan")
    periksa("tanpa getar tetap berbunyi", getaran() == g and bunyi() > b, f"getar {getaran() - g}, bunyi {bunyi() - b}")
    ketuk("Efek kaca"); ketuk("Getaran"); getarSentuhan(True)


def terasa(judul, aksi, bersuara=True):
    g, b = getaran(), bunyi()
    aksi(); time.sleep(.8)
    g, b = getaran() - g, bunyi() - b
    if MOTOR:
        periksa(f"{judul}: getar", g > 0, f"{g}")
    else:
        # Emulator Android 9 tidak punya motor getar; Kloply menyembunyikan sakelarnya di HP seperti itu.
        tulis(f"DILEWATI {judul}: getar, perangkatnya tanpa motor getar")
    if bersuara and VERSI < 28:
        # PlaybackActivityMonitor.playerEvent di Android 8 membuang kabar dari SoundPool sebelum mencatatnya.
        tulis(f"DILEWATI {judul}: bunyi, Android 8 tidak mencatatnya")
    elif bersuara:
        periksa(f"{judul}: bunyi", b > 0, f"{b}")


def tab(nama, tunggu=1.0):
    ketuk(nama, persis=True, tunggu=tunggu)


def buka():
    adb("shell", "am", "start", "-W", "-n", f"{PAKET}/app.kloply.MainActivity"); time.sleep(3)


def lanjut():
    """Ketukan pertama bisa mengenai isi di belakang papan ketik yang sedang menutup."""
    for _ in range(3):
        time.sleep(1); ketuk("Lanjut", persis=True); time.sleep(1)
        if cari("Nanti"):
            return
        ketuk("Tutup", wajib=False, kali=1)


def gulirSampai(ada):
    """Digulir sampai yang dicari di atas tombol bawah. Di layar kecil satu geseran belum tentu cukup."""
    for _ in range(8):
        k = ada()
        if k and k[3] < LAYAR[1] * .8:
            return
        geser(1500, 900); time.sleep(1)


def cobaPro():
    """Rakitan dengan langganan menyala: masa cobanya dimulai, supaya isi Pro yang diuji di bagian berikutnya terbuka. Tidak ada pembelian."""
    if not LANGGANAN:
        return
    tab("Lainnya"); gulirSampai(lambda: cari("Langganan", persis=True)); ketuk("Langganan", persis=True)
    if cari("Berakhir"):
        ketuk("Tutup", persis=True)
    else:
        potret("langganan_gratis"); ketuk("Lihat semua paket"); time.sleep(1); potret("langganan_paket")
        ketuk("Coba Pro gratis"); periksa("masa coba dimulai", cari("Pro terbuka sampai") is not None); potret("langganan_coba")
    bersih()


def keIndonesia():
    """Kartu SIM emulatornya Amerika, jadi negaranya tertebak Amerika. Diganti lewat pencariannya, seperti yang dilakukan pengguna."""
    judul = "Negara dan mata uang"
    gulirSampai(lambda: cari(judul))
    periksa("negara tertebak dari kartu SIM", cari("Amerika Serikat, $") is not None)
    ketuk(judul); time.sleep(1); potret("negara")
    # Letak baris pertamanya dibaca sebelum mengetik: di Android 9 isi layar tidak terbaca selama kursornya berkedip.
    baris = cari("Amerika Serikat", persis=True)
    isian(-1); ketik("indonesia"); tutup_papan(); potret("negara_dicari")
    adb("shell", "input", "tap", str((baris[0] + baris[2]) // 2), str((baris[1] + baris[3]) // 2)); time.sleep(1.5)
    periksa("negaranya diganti ke Indonesia", cari("Indonesia, Rp") is not None)


def siapkan(jenis="Kedai kopi", nama="Kedai Uji"):
    pasang(APK); buka()
    ketuk("Mulai"); time.sleep(1); ketuk(jenis); time.sleep(1); keIndonesia(); geser(1500, 500); time.sleep(1)
    gulirSampai(lambda: next((kotak(n) for n in pohon().iter("node") if "EditText" in n.get("class", "")), None))
    isian(0); ketik(nama); tutup_papan()
    if VERSI >= 30 and not cari(nama):
        # Papan ketik emulator kadang "membetulkan" Kedai menjadi Kendal; ketikan kedua dibiarkannya.
        isian(0); adb("shell", "input", "keyevent", "KEYCODE_MOVE_END", *["KEYCODE_DEL"] * 30); ketik(nama); tutup_papan()
        periksa("nama usaha tertulis seperti diketik", cari(nama) is not None)
    if VERSI < 30:
        # Di Android 9 isi layar tidak terbaca selama kursornya berkedip. Dibuka lagi: isiannya masih ada, tanpa kursor.
        time.sleep(1); bersih()
        periksa("papan ketik tidak naik sendiri saat dibuka lagi", "mInputShown=true" not in adb("shell", "dumpsys", "input_method"))
    geser(1500, 700); time.sleep(1); jam = "Jam hitung stok, biasanya"; gulirSampai(lambda: cari(jam)); ketuk("Pilih jam", wajib=False, persis=True, kali=1) or ketuk(jam); time.sleep(1); ketuk("Simpan")
    lanjut(); potret("setup")
    ketuk("Nanti", persis=True); time.sleep(2); potret("beranda")
    cobaPro()


def adaLogo(mentah):
    """Jingga logo (E8650F) dan warna latar di pojok atas. Gambar perkenalan tidak memakai jingga yang persis sama."""
    l, t = struct.unpack("<II", mentah[:8]); awal = len(mentah) - l * t * 4; n = 0
    for y in range(t * 2 // 5, t * 3 // 5, 6):
        for x in range(l // 8, l * 7 // 8, 6):
            p = awal + (y * l + x) * 4
            n += abs(mentah[p] - 0xE8) < 5 and abs(mentah[p + 1] - 0x65) < 5 and abs(mentah[p + 2] - 0x0F) < 8
    return n


def pembuka():
    """Logo harus terlihat setiap kali aplikasi dibuka dari keadaan mati, dari mana pun dibukanya."""
    pasang(APK)

    def buka1(judul):
        adb("shell", "am", "force-stop", PAKET); time.sleep(2)
        adb("shell", "am", "start", "-n", f"{PAKET}/app.kloply.MainActivity")
        mulai, terlihat = time.time(), []
        for i in range(14):
            n = adaLogo(adb("exec-out", "screencap", biner=True)); terlihat.append((round(time.time() - mulai, 1), n))
            if i < 6:
                potret(f"pembuka_{judul}_{i}")
        return terlihat
    baru = buka1("baru")
    periksa("logo terlihat saat pertama dibuka", sum(n > 20 for _, n in baru) >= 1, str(baru))
    time.sleep(2)
    periksa("setelah pembuka masuk ke perkenalan", cari("Mulai", persis=True) is not None)
    ketuk("Mulai"); time.sleep(1)
    lama = buka1("lagi")
    # Yang sudah memakai Kloply hanya melihat layar pembuka sistem, sependek waktu aplikasinya disiapkan.
    tulis(f"CATATAN logo saat dibuka lagi: {lama}")


def pulih():
    """Kegagalan satu bagian tidak ikut menggagalkan bagian sesudahnya."""
    bersih()
    if not cari("Beranda", persis=True):
        coba("siapkan lagi", siapkan)
    else:
        coba("masa coba", cobaPro)


def umpan():
    global MOTOR
    for k in ("haptic_feedback_enabled", "vibrate_on"):
        adb("shell", "settings", "put", "system", k, "1", cek=False)
    keSakelar(); potret("lainnya")
    MOTOR = cari("Getaran") is not None
    terasa("sakelar Efek kaca", lambda: ketuk("Efek kaca"))
    ketuk("Efek kaca")
    if MOTOR:
        getarSendiri()
    tab("Catat"); ketuk("Catat belanja", wajib=False, kali=1) or ketuk("Belanja cepat"); time.sleep(1); potret("belanja")
    terasa("tombol tambah", lambda: ketuk("Tambah 1", wajib=False, kali=1) or ketuk("Tambah"), bersuara=False)
    ketuk("Tutup", persis=True, wajib=False)


def pengingat():
    """Izin baru diminta saat dinyalakan, jadwalnya dititipkan ke sistem, dan notifikasinya membuka tab Hitung."""
    tab("Lainnya"); geser(700, 1700); time.sleep(1)
    for _ in range(4):
        # Baris di balik bilah status tetap terbaca, tetapi ketukannya mengenai bilah status.
        k = cari("Pengingat hitung stok")
        if k and k[1] > 250 * LAYAR[1] / 2400:
            break
        geser(900, 1500, 600); time.sleep(1)
    ketuk("Pengingat hitung stok"); time.sleep(2); potret("pengingat_izin")
    if VERSI >= 33:
        periksa("pengingat meminta izin", cari("Allow") is not None)
        ketuk("Allow", persis=True); time.sleep(1)
    alarm = adb("shell", "dumpsys", "alarm", cek=False)
    periksa("pengingat terjadwal", "app.kloply.PENGINGAT" in alarm)
    # Hanya sistem yang boleh memanggil penerimanya, jadi dipanggil sebagai root.
    adb("root", cek=False); time.sleep(4); adb("wait-for-device"); time.sleep(1)
    adb("shell", "input", "keyevent", "KEYCODE_HOME"); time.sleep(1)
    adb("shell", "am", "broadcast", "-a", "app.kloply.PENGINGAT", "-n", f"{PAKET}/app.kloply.PenerimaPengingat"); time.sleep(3)
    periksa("pengingat tampil", f"pkg={PAKET}" in adb("shell", "dumpsys", "notification", "--noredact", cek=False))
    adb("shell", "cmd", "statusbar", "expand-notifications"); time.sleep(2); potret("pengingat")
    ketuk("Waktunya hitung stok"); time.sleep(3); potret("pengingat_dibuka")
    periksa("pengingat membuka tab Hitung", cari("Hitung stok") is not None and cari("Mulai hitung", persis=False) is not None)


def bersih():
    """Aplikasi dibuka dari awal, supaya lembar yang tertinggal terbuka di satu bagian tidak menggagalkan bagian berikutnya."""
    adb("shell", "am", "force-stop", PAKET); buka()


def pasangUlang():
    """APK dengan kunci yang sama bisa dipasang di atasnya, dan catatannya tetap ada."""
    adb("install", "-r", APK); buka()
    periksa("catatan tetap ada setelah dipasang ulang", cari("Kedai Uji") is not None)
    potret("dipasang_ulang")


def pindahHp():
    """Ekspor disimpan sebagai file, aplikasinya dihapus seperti di HP baru, lalu filenya dimasukkan lagi."""
    tab("Catat"); ketuk("Catat belanja", wajib=False, kali=1) or ketuk("Belanja cepat"); time.sleep(1)
    periksa("papan ketik tidak naik sendiri di lembar", "mInputShown=true" not in adb("shell", "dumpsys", "input_method"))
    ketuk("Susu UHT full cream"); time.sleep(1); geser(1700, 700); time.sleep(1)
    # Letak tombolnya dibaca sebelum mengetik: di Android 9 isi layar tidak terbaca selama kursornya berkedip.
    tombol = cari("Simpan", persis=True)
    isian(-1); ketik("85000"); tutup_papan(); potret("pindah_belanja")
    adb("shell", "input", "tap", str((tombol[0] + tombol[2]) // 2), str((tombol[1] + tombol[3]) // 2)); time.sleep(3)
    periksa("belanja tersimpan", cari("85.000") is not None)
    tab("Lainnya"); [geser(1700, 500) for _ in range(3)]; time.sleep(1); potret("pindah_lainnya")
    ketuk("Ekspor data"); time.sleep(1); ketuk("Simpan di HP ini"); time.sleep(4); potret("pindah_simpan")
    ketuk("SAVE", wajib=False, kali=1) or ketuk("Save"); time.sleep(3); potret("pindah_tersimpan")
    ada = adb("shell", "ls", "/sdcard/Download", cek=False)
    periksa("file ekspor tersimpan", ".xlsx" in ada, ada.strip())
    siapkan("Kafe dan makanan", "Lain")
    tab("Lainnya"); [geser(1700, 500) for _ in range(3)]; time.sleep(1)
    ketuk("Masukkan file ekspor"); time.sleep(4); potret("pindah_pilih")
    # Tombol pratinjau di pojok berkasnya membuka file itu langsung di Kloply, sama seperti mengetuknya di WhatsApp.
    if ketuk("Preview the file", wajib=False, kali=1):
        time.sleep(3); potret("pindah_langsung")
        periksa("file ekspor yang dibuka langsung dikenali", cari("Ini file ekspor Kloply") is not None)
        bersih(); tab("Lainnya"); [geser(1700, 500) for _ in range(3)]; time.sleep(1)
        ketuk("Masukkan file ekspor"); time.sleep(4)
    kotakFile = [kotak(n) for n in pohon().iter("node") if (n.get("text") or "").startswith("Kloply ")][0]
    adb("shell", "input", "tap", str((kotakFile[0] + kotakFile[2]) // 2), str((kotakFile[1] + kotakFile[3]) // 2)); time.sleep(4); potret("pindah_cek")
    ketuk("Ganti isi HP ini", wajib=False, kali=2) or ketuk("Masukkan", persis=True); time.sleep(3); potret("pindah_jadi")
    tab("Catat"); potret("pindah_catat")
    periksa("belanjanya kembali", cari("85.000") is not None)
    tab("Lainnya"); geser(500, 1700); geser(500, 1700); time.sleep(1)
    periksa("nama usahanya kembali", cari("Kedai Uji") is not None)


def bacaFoto(cariPintu=ketuk, buka=None):
    """Dari Beranda sampai layar pemeriksaan, dengan tangkapan layar tiruan dari foto_uji.py. Hasilnya lama membaca dalam detik."""
    adb("push", str(HASIL / "laporan.png"), "/sdcard/Download/laporan.png")
    adb("shell", "am", "broadcast", "-a", "android.intent.action.MEDIA_SCANNER_SCAN_FILE", "-d", "file:///sdcard/Download/laporan.png", cek=False); time.sleep(4)
    buka() if buka else (tab("Beranda"), cariPintu("Penjualan"))
    time.sleep(1); potret("foto_pintu")
    cariPintu("Dari foto"); time.sleep(1); potret("foto_pilihan"); ketuk("Pilih foto"); time.sleep(4); potret("foto_pemilih")
    (ketuk("laporan.png", wajib=False, kali=2) or ketuk("Photo taken", wajib=False, kali=2) or ketuk("laporan"))
    mulai = time.time()
    while time.time() - mulai < 120 and not cari("Sudah benar?") and not cari("Pakai foto lain"):
        time.sleep(.5)
    potret("foto_cek")
    return time.time() - mulai


def fotoLaporan():
    """Pembaca foto yang sebenarnya."""
    tulis(f"foto terbaca dalam {bacaFoto():.0f} detik, termasuk jeda alat uji")
    # Angka yang terbaca sebagai huruf ditanyakan, tidak didiamkan.
    semua = set()
    # Separuh layar tiap kali: sekali geser penuh pernah melewati satu baris, dan di Android 8 yang terpotong tidak disebut.
    for i in range(14):
        for n in pohon().iter("node"):
            semua.add(n.get("text") or "")
        geser(1700, 1200); time.sleep(1); potret(f"foto_cek_{i}")
    ditanya = [n for n, q, _ in ISI if n in semua and f"{q} porsi" not in semua and "–" in semua]
    if ditanya:
        tulis(f"angkanya ditanyakan ke pengguna: {', '.join(ditanya)}")
    kurang = [f"{n} {q}" for n, q, _ in ISI if n not in ditanya and (n not in semua or f"{q} porsi" not in semua)]
    periksa("foto laporan terbaca", not kurang, "kurang " + ", ".join(kurang) if kurang else f"{len(ISI)} menu")
    ketuk("Kembali"); time.sleep(1); ketuk("Kembali", wajib=False, kali=1)


def tekanLama():
    """Tombol tambah yang ditahan terus menambah, lalu berhenti begitu jarinya diangkat."""
    tab("Catat"); ketuk("Catat belanja", wajib=False, kali=1) or ketuk("Belanja cepat"); time.sleep(1)
    jumlah = lambda: next(n.get("text") for n in pohon().iter("node") if "EditText" in n.get("class", ""))
    k = cari("Tambah 1") or cari("Tambah")
    x, y = str((k[0] + k[2]) // 2), str((k[1] + k[3]) // 2)
    awal, g = jumlah(), getaran()
    adb("shell", "input", "swipe", x, y, x, y, "2000"); time.sleep(.5)
    ditahan, g = jumlah(), getaran() - g
    potret("ditahan")
    periksa("tombol yang ditahan terus menambah", float(ditahan.replace(",", ".")) >= float(awal.replace(",", ".")) + 4, f"{awal} menjadi {ditahan}")
    time.sleep(1.5)
    periksa("berhenti setelah dilepas", jumlah() == ditahan, jumlah())
    if MOTOR:
        periksa("getarnya mengikuti selama ditahan", g > 1, f"{g}")
    ketuk("Tutup", persis=True, wajib=False)


def isianUtuh(k, papan):
    """Bingkai jingga isian yang disentuh terlihat di atas dan di bawahnya, dibaca dari gambar layarnya.

    Letak dari sistem tidak cukup: isian yang tinggal sepotong di balik tombol tetap dilaporkan setinggi 48 dp.
    """
    mentah = adb("exec-out", "screencap", biner=True)
    l, t = struct.unpack("<II", mentah[:8]); awal = len(mentah) - l * t * 4; x = k[2] - 26

    def jingga(y):
        p = awal + (y * l + x) * 4
        return mentah[p] - mentah[p + 2] > 110

    garis, y = [], max(0, k[1] - 40)
    while y < papan:
        mulai = y
        while y < papan and jingga(y):
            y += 1
        # Garis bingkai 2 dp; yang lebih tebal itu tombol atau pegangan kursor.
        if 0 < y - mulai <= 8:
            garis.append(mulai)
        y += 1
    atas = next((g for g in garis if abs(g - k[1]) <= 12), None)
    if atas is None:
        return False
    # Catatan beberapa baris boleh lebih tinggi daripada tempatnya, asal awal tulisannya terlihat.
    return any(g - atas >= 80 for g in garis) or k[3] - atas >= 180


def tepiPapan():
    """Letak tepi atas papan ketik di layar, atau None bila tertutup."""
    if "mInputShown=true" not in adb("shell", "dumpsys", "input_method", cek=False):
        return None
    s = adb("shell", "dumpsys", "window", "windows", cek=False)
    for blok in re.split(r"\n  Window #", s):
        if " InputMethod}" not in blok.split("\n")[0]:
            continue
        (HASIL / "jendela_papan.txt").write_text(blok, encoding="utf-8")
        bingkai = re.search(r"(?<![a-zA-Z])m?[fF]rame=\[\d+,(\d+)\]", blok)
        dalam = re.search(r"mGivenContentInsets=\[\d+,(\d+)\]", blok)
        if bingkai and dalam:
            return int(bingkai.group(1)) + int(dalam.group(1))
    return None


def papanKetikMenutupi():
    """Di HP berlayar kecil (360 x 640), isian yang sedang diketik harus terlihat utuh di atas papan ketik."""
    # Layarnya kecil sejak dinyalakan: emulatornya mati bila ukurannya diubah saat berjalan.
    if LAYAR != (720, 1280):
        raise RuntimeError(f"uji isian butuh layar 720 x 1280, bukan {LAYAR}")

    def geser(y0, y1, ms, x):
        adb("shell", "input", "swipe", str(x), str(y0), str(x), str(y1), str(ms))

    def gulirCari(teks, persis=False):
        """Digulir sampai terlihat di antara baris atas dan bilah menu, lalu diketuk."""
        for _ in range(20):
            k = cari(teks, persis=persis)
            if k and 130 < (k[1] + k[3]) // 2 < 1050:
                adb("shell", "input", "tap", str((k[0] + k[2]) // 2), str((k[1] + k[3]) // 2)); time.sleep(1.5)
                return
            geser(850, 550, 400, 360); time.sleep(.8)
        raise RuntimeError(f"tidak ketemu saat digulir: {teks}")

    def semua(nama, *jalan, mulai=bersih, turun=2):
        """Setiap isian di satu layar atau lembar disentuh satu per satu, dari atas sampai bawah."""
        if dilewati(nama):
            return
        def jalankan():
            mulai()
            for langkah in jalan:
                gulirCari(langkah) if isinstance(langkah, str) else langkah()
            sudah, salah, luput = [], [], 0
            potret("isian_" + nama.replace(" ", "_"))
            for putaran in range(turun + 1):
                ke = 0
                while True:
                    ada = [n for n in pohon().iter("node") if "EditText" in n.get("class", "") and kotak(n)[3] - kotak(n)[1] >= 40 and kotak(n)[3] < 1035]
                    if ke >= len(ada):
                        break
                    n = ada[ke]; ke += 1
                    sebut = n.get("content-desc") or n.get("hint") or f"{putaran + 1}.{ke}"
                    # Yang masih terpilih sudah diuji di putaran sebelumnya: menyentuhnya lagi tidak menggulir, mengetiknya ya (GulirIsianTest).
                    if sebut in sudah or (putaran and n.get("focused") == "true"):
                        continue
                    k = kotak(n)
                    adb("shell", "input", "tap", str((k[0] + k[2]) // 2), str((k[1] + k[3]) // 2)); time.sleep(2)
                    atas = tepiPapan()
                    if atas is None:
                        # Isian yang tinggal sepotong di tepi gulirannya tetap dilaporkan setinggi 48 dp, jadi yang tersentuh bisa judulnya.
                        luput += 1
                        continue
                    sudah.append(sebut)
                    f = next((n for n in pohon().iter("node") if n.get("focused") == "true" and "EditText" in n.get("class", "")), None)
                    letak = kotak(f) if f is not None else None
                    benar = letak is not None and 0 < letak[1] < letak[3] <= atas and isianUtuh(letak, atas)
                    if not benar:
                        salah.append(f"{sebut}: isian {letak}, papan ketik {atas}")
                    if not benar or len(sudah) == 1:
                        potret(f"ketik_{nama.replace(' ', '_')}_{len(sudah)}")
                    tutup_papan()
                if putaran < turun:
                    letak = lambda: [kotak(n) for n in pohon().iter("node") if "EditText" in n.get("class", "")]
                    sebelum = letak(); geser(800, 450, 400, 360); time.sleep(1)
                    if letak() == sebelum:
                        break  # sudah di ujung bawah
            if not sudah:
                raise RuntimeError("tidak ada isian di layar ini")
            periksa(f"semua isian terlihat di {nama}", not salah, "; ".join(salah) or f"{len(sudah)} isian" + (f", {luput} sentuhan mengenai potongannya" if luput else ""))
        bagian(f"papan ketik {nama}", jalankan)

    def di(nama):
        return lambda: tab(nama)

    def resep():
        tab("Menu"); gulirCari("Cafe latte"); ketuk("Ubah resep", tunggu=1.5)

    def lainnyaDiLembar():
        gulirCari("Lainnya", persis=True)

    def buatRutin():
        lembarBelanja(); gulirCari("Susu UHT full cream"); geser(1000, 500, 400, 360); time.sleep(1); isian(-1); ketik("85000"); tutup_papan()
        periksa("harga baru menggantikan harga lama", cari("Simpan, Rp85.000", persis=True) is not None)
        gulirCari("Tambahkan ke belanja rutin"); potret("rutin_dicentang"); ketuk("Simpan, ", tunggu=2)
        bersih(); tab("Catat")

    def buatHitungan(jumlah="Utuh"):
        tab("Hitung"); gulirCari("Mulai hitung")
        for _ in range(5):
            ketuk(jumlah); ketuk("Selesai", persis=True, wajib=False, kali=1) or ketuk("Lanjut", persis=True)
        ketuk("Kirim hitungan", tunggu=3); bersih(); tab("Hitung")

    def bahanBaru():
        """Satuannya baru ditanyakan setelah namanya ditulis."""
        tab("Hitung"); gulirCari("Tambah bahan"); isian(0); ketik("teh"); tutup_papan(); gulirCari("Satuan lain")

    def bukaLagi():
        """Papan ketik yang ditutup harus terbuka lagi saat isian yang sama disentuh."""
        for nama, ke in (("jumlah", 0), ("uang", -1)):
            bersih(); lembarBelanja()
            if ke:
                for _ in range(2):  # sekali saja kadang menyisakan isiannya di balik tombol simpan
                    geser(850, 450, 400, 360); time.sleep(1)
            isian(ke); time.sleep(1); terbuka = tepiPapan() is not None
            tutup_papan(); tertutup = tepiPapan() is None
            isian(ke); time.sleep(1.5)
            periksa(f"papan ketik terbuka lagi di isian {nama}", terbuka and tertutup and tepiPapan() is not None, f"{terbuka} {tertutup}")
            tutup_papan()

    def persiapanBaru():
        pasang(APK); buka(); ketuk("Mulai", tunggu=2)

    def bahanResep():
        resep(); gulirCari("Tambah bahan"); isian(0); ketik("teh"); tutup_papan(); gulirCari("Satuan lain")

    def bahanBuatan():
        """Resep masak bahan setengah jadi: jumlah jadinya, lalu satu bahan mentah beserta takarannya."""
        resep(); gulirCari("Espresso blend"); gulirCari("Dibuat sendiri"); potret("buatan_kosong")
        gulirCari("Tambah bahan"); gulirCari("Susu UHT full cream"); potret("buatan_berisi")

    def buatLaporan():
        """Laporan pertama butuh dua hitungan, jadi jam HP dimajukan seminggu."""
        if dilewati("hitungan lama"):
            bersih(); buatHitungan()
        adb("root", cek=False); time.sleep(4); adb("wait-for-device"); adb("shell", "settings", "put", "global", "auto_time", "0")
        kini = int(adb("shell", "date", "+%s")); adb("shell", "date", f"@{kini + 7 * 86400}"); time.sleep(2)
        bersih(); buatHitungan("Tambah setengah"); tab("Beranda"); potret("laporan_pertama")

    def rincian():
        tab("Beranda"); gulirCari("Susu UHT full cream")

    def keHarga():
        """Persiapan dilanjutkan dari langkah terakhirnya, jadi langkah yang sudah lewat tidak muncul lagi."""
        if not cari("Berapa harga belanjamu"):
            gulirCari("Lanjutkan", persis=True)
        for _ in range(3):
            if cari("Berapa harga belanjamu"):
                return
            if cari("Berapa yang terjual"):
                gulirCari("Belum pernah dicatat"); ketuk("Lanjut", persis=True, tunggu=2)
            else:
                ketuk("Simpan resep", tunggu=2)

    def isiHarga():
        """Harga belanja, harga jual, dan penjualan diisi, supaya Rapor Menu ada isinya."""
        bersih(); keHarga()
        for _ in range(12):
            for n in [n for n in pohon().iter("node") if "EditText" in n.get("class", "")]:
                k = kotak(n)
                if "Rp" in (n.get("text") or "") and not (n.get("text") or "").startswith("Contoh") or k[3] >= 1035:
                    continue
                adb("shell", "input", "tap", str((k[0] + k[2]) // 2), str((k[1] + k[3]) // 2)); time.sleep(1); ketik("60000"); tutup_papan()
                break
            else:
                geser(800, 500, 400, 360); time.sleep(1)
        potret("harga_terisi"); ketuk("Lihat hasil", tunggu=2); potret("hasil_persiapan")
        # Tombolnya di akhir isi, dan layar ini tanpa bilah menu.
        for _ in range(3):
            geser(900, 400, 400, 360); time.sleep(1)
        ketuk("Ke Beranda", persis=True, tunggu=2)
        bersih(); tab("Menu"); gulirCari("Kopi susu gula aren"); isian(0); ketik("20000"); tutup_papan(); ketuk("Simpan", persis=True, tunggu=2)
        isianPenjualan(); isian(0); ketik("12"); tutup_papan(); potret("jual_terisi"); ketuk("Simpan", tunggu=3)

    def rapor():
        tab("Menu"); gulirCari("Rapor Menu"); potret("rapor")

    def isianPenjualan():
        """Di layar 720 x 1280 kolom jumlahnya ada di bawah tombol impor dan panduannya, jadi digulir dulu."""
        bersih(); tab("Beranda"); gulirCari("Penjualan")
        for _ in range(4):
            if any("EditText" in n.get("class", "") and kotak(n)[3] < 1020 and kotak(n)[3] - kotak(n)[1] >= 40 for n in pohon().iter("node")):
                return
            geser(850, 500, 400, 360); time.sleep(1)

    def kePenjualan():
        # Kartu Penjualan di Beranda hilang setelah laporan pertama; yang di tab Catat selalu ada.
        tab("Catat"); gulirCari("Catat penjualan")

    def banyakMenu():
        """Rekap WhatsApp dengan 22 makanan yang belum ada, dijadikan menu baru sekaligus. Satu kelompok, karena "Cari menu" dihitung per kelompok."""
        nama = ["Nasi goreng kampung", "Mie ayam bakso", "Soto betawi", "Rawon", "Gado gado", "Ketoprak", "Bubur ayam", "Lontong sayur", "Rendang", "Opor bebek",
                "Gulai tunjang", "Sop buntut", "Pecel lele", "Ikan bakar", "Cah kangkung", "Capcay", "Fuyunghai", "Sapi lada hitam", "Udang asam manis", "Cumi saus padang", "Kepiting saos tiram", "Bebek betutu"]
        bersih(); kePenjualan(); gulirCari("Tempel catatan WhatsApp"); isian(0)
        # Sedikit demi sedikit: kalimat panjang sekaligus terpotong di emulator yang lambat.
        for i, n in enumerate(nama):
            ketik(f"{n} {i + 3}, ")
        for _ in range(20):
            if cari(f"{nama[-1]} {len(nama) + 2}", kelas="EditText"):
                break
            time.sleep(1)
        tutup_papan(); ketuk("Baca catatan", tunggu=4); potret("banyak_menu_cek")
        ketuk("Hari ini", wajib=False, kali=1); gulirCari("ini menu baru"); potret("banyak_menu_baru"); ketuk("Simpan", persis=True, tunggu=3); potret("banyak_menu")

    def dilewati(nama):
        return bool(HANYA) and not re.search(HANYA, nama)

    def satu(nama, menuju, ke):
        if dilewati(nama):
            return
        def jalan():
            bersih(); menuju()
            # Diutamakan isian yang benar-benar bisa disentuh, bukan yang tertutup tombol bawah. Di lembar pendek isiannya memang di bawah.
            ada = [kotak(n) for n in pohon().iter("node") if "EditText" in n.get("class", "")]
            k = ([k for k in ada if k[3] < 1020] or ada)[ke]; adb("shell", "input", "tap", str((k[0] + k[2]) // 2), str((k[1] + k[3]) // 2)); time.sleep(2.5)
            atas = tepiPapan(); potret("ketik_" + nama.replace(" ", "_"))
            n = next((n for n in pohon().iter("node") if n.get("focused") == "true" and "EditText" in n.get("class", "")), None)
            if atas is None or n is None:
                return periksa(f"isian {nama} terlihat saat mengetik", False, f"papan ketik {atas}, isian {n is not None}")
            x0, y0, x1, y1 = kotak(n)
            periksa(f"isian {nama} terlihat saat mengetik", 0 < y0 < y1 <= atas and isianUtuh(kotak(n), atas), f"isian {y0} sampai {y1}, papan ketik mulai {atas}")
            tutup_papan()
        bagian(f"papan ketik {nama}", jalan)

    def lembarBelanja():
        tab("Catat"); ketuk("Catat belanja", wajib=False, kali=1) or ketuk("Belanja cepat"); time.sleep(1)

    def totalBelanja():
        lembarBelanja(); geser(1000, 500, 400, 360); time.sleep(1)

    satu("jumlah belanja", lembarBelanja, 0)
    satu("total belanja", totalBelanja, -1)
    satu("harga menu", lambda: (tab("Menu"), gulirCari("Cafe latte")), 0)
    satu("takaran resep", lambda: (tab("Menu"), gulirCari("Cafe latte"), ketuk("Ubah resep"), geser(900, 600, 400, 360), time.sleep(1)), -1)
    satu("jumlah stok", lambda: (tab("Hitung"), gulirCari("Mulai hitung")), 0)
    satu("porsi terjual", isianPenjualan, -1)
    satu("nama usaha", lambda: (tab("Lainnya"), gulirCari("Nama usaha")), 0)
    satu("batas selisih", lambda: (tab("Lainnya"), gulirCari("Batas selisih besar")), 0)
    satu("email masuk", lambda: (tab("Lainnya"), gulirCari("Belum masuk")), 0)
    semua("jenis usaha", di("Lainnya"), "Jenis usaha", "Jenis lain")
    semua("belanja bahan lain", lembarBelanja, lainnyaDiLembar, "Satuan lain")
    semua("bahan terbuang", di("Catat"), "Tumpah", lainnyaDiLembar)
    if not dilewati("papan ketik dibuka lagi"):
        bagian("papan ketik dibuka lagi", bukaLagi)
    semua("menu baru", di("Menu"), "Tambah menu")
    semua("nama menu", di("Menu"), "Cafe latte", "Ubah nama")
    semua("harga bahan", resep, "Espresso blend", "Ada yang terbuang saat dikupas", "Satuan lain")
    semua("bahan baru di resep", bahanResep)
    semua("bahan buatan sendiri", bahanBuatan)
    semua("takaran sendok", resep, "Takaran sendok", "Espresso blend", "sendok makan")
    semua("resep sekali buat", resep, "Sekali buat banyak")
    semua("bahan baru di hitungan", bahanBaru)
    semua("tempat simpan", di("Hitung"), "Atur tempat simpan", "Di tempat lain")
    semua("stok di tempat lain", di("Hitung"), "Mulai hitung", "Di tempat lain")
    semua("tempel catatan", di("Beranda"), "Penjualan", "Tempel catatan WhatsApp")
    semua("harga di persiapan", keHarga)
    if not dilewati("pesan antar simulasi harga promo"):
        bagian("papan ketik isi harga", isiHarga)
    semua("pesan antar", rapor, "Aplikasi pesan antar")
    semua("simulasi harga", rapor, "Kopi susu gula aren")
    semua("promo", rapor, "Kopi susu gula aren", "Catat promo")
    semua("belanja rutin", buatRutin, "Belanja rutin")
    semua("hitungan lama", buatHitungan, "Stok awal")
    if not dilewati("catatan tim uji takar"):
        bagian("papan ketik buat laporan", buatLaporan)
    semua("catatan tim", rincian, "Tambah catatan")
    semua("uji takar", rincian, "Mulai Uji takar")
    # Kolom pencarian baru muncul di atas 20 menu.
    if not dilewati("cari angka di foto"):
        bagian("papan ketik menu dibuat banyak", banyakMenu)
    semua("cari menu", di("Menu"), "Makanan", turun=6)
    semua("cari di penjualan", kePenjualan, turun=1)
    # "Cari" di Rapor Menu butuh 21 menu lengkap, jadi diuji di LayarTest.
    semua("angka di foto", lambda: bacaFoto(gulirCari, kePenjualan), "Americano")
    semua("persiapan awal", "Jenis lain", mulai=persiapanBaru)


def contohLaporan():
    """Laporan contoh dibuka dan digulir sampai bawah."""
    tab("Beranda")
    for _ in range(3):
        gulirSampai(lambda: cari("Lihat contoh laporan")); time.sleep(1)
        print("tombol contoh:", cari("Lihat contoh laporan"), "layar", LAYAR, flush=True); potret("contoh_sebelum")
        ketuk("Lihat contoh laporan", wajib=False, tunggu=3)
        if cari("Data contoh"):
            break
    potret("contoh_laporan")
    periksa("laporan contoh terbuka", cari("Data contoh") is not None)
    # Di emulator yang lambat, satu dua usapan bisa hilang. Yang diuji: bagian bawahnya bisa dicapai.
    for i in range(12):
        geser(1700, 700); time.sleep(1.2)
        if cari("Selisih adalah petunjuk"):
            break
    potret("contoh_laporan_bawah")
    periksa("laporan contoh bisa digulir sampai bawah", cari("Selisih adalah petunjuk") is not None)


def siapkanTalkback():
    """Ucapannya ditulis di layar, supaya yang didengar pengguna tunanetra bisa dibaca di potretnya."""
    folder = "/data/user_de/0/com.google.android.marvin.talkback"
    isi = "<map><boolean name=\"pref_tts_overlay\" value=\"true\" /><string name=\"pref_log_level\">2</string></map>"
    adb("root", cek=False); time.sleep(4); adb("wait-for-device")
    adb("shell", f"mkdir -p {folder}/shared_prefs && echo '{isi}' > {folder}/shared_prefs/com.google.android.marvin.talkback_preferences.xml "
        f"&& chown -R $(stat -c %U:%G {folder}) {folder}/shared_prefs && chmod 771 {folder}/shared_prefs && chmod 660 {folder}/shared_prefs/* && restorecon -R {folder}", cek=False)


def ucapan():
    s = adb("logcat", "-d", cek=False)
    return [m.group(1) for m in re.finditer(r'Speaking fragment text="(.*?)", utteranceId', s)]


def tombolBerikut(papan, bergeser):
    """Lewat perangkat papan ketiknya, karena TalkBack tidak menerima tombol yang dikirim perintah input."""
    tahan = [56, 42] if bergeser else [56]
    urutan = [(k, 1) for k in tahan] + [(106, 1), (106, 0)] + [(k, 0) for k in reversed(tahan)]
    return "; ".join(f"sendevent {papan} 1 {k} {n}; sendevent {papan} 0 0 0" for k, n in urutan)


def papanKetik():
    s = adb("shell", "getevent", "-pl", cek=False)
    for blok in s.split("add device")[1:]:
        if "KEY_RIGHT " in blok and "KEY_LEFTALT" in blok:
            return re.search(r"(/dev/input/event\d+)", blok).group(1)
    return None


def talkback():
    """TalkBack sungguhan bila ada di HP uji: yang disorot dan yang diucapkan, satu tombol satu butir."""
    if "marvin.talkback" not in adb("shell", "pm", "list", "packages", cek=False):
        return tulis("TalkBack tidak ada di sistem ini, dilewati")
    layanan = "com.google.android.marvin.talkback/com.google.android.marvin.talkback.TalkBackService"
    siapkanTalkback(); adb("shell", "pm", "grant", "com.google.android.marvin.talkback", "android.permission.POST_NOTIFICATIONS", cek=False)
    bersih()
    letakTab = {t: cari(t, persis=True) for t in ("Hitung", "Catat", "Menu", "Lainnya")}
    tab("Beranda"); adb("logcat", "-G", "16M", cek=False); adb("logcat", "-c", cek=False)
    adb("shell", "settings", "put", "secure", "enabled_accessibility_services", layanan)
    adb("shell", "settings", "put", "secure", "accessibility_enabled", "1"); time.sleep(8); potret("talkback_0")
    adb("shell", "am", "start", "-n", f"{PAKET}/app.kloply.MainActivity"); time.sleep(3)
    papan = papanKetik()
    awal = len(ucapan())
    bergeser = False
    for i in range(1, 26):
        # Pintasannya berbeda menurut versi TalkBack: Alt dan panah kanan, atau ditambah Shift.
        if i == 4 and len(ucapan()) == awal:
            bergeser = True
        adb("shell", tombolBerikut(papan, bergeser)); time.sleep(1.8)
        if i % 3 == 1:
            potret(f"talkback_{i}")
    kata = ucapan()[awal:]
    (HASIL / "ucapan.txt").write_text("\n".join(kata) + "\n", encoding="utf-8")
    if len(set(kata)) < 8:
        tulis(f"DILEWATI TalkBack: sorotannya tidak bisa digerakkan di emulator ini ({len(set(kata))} ucapan)")
    else:
        tanpa = [k for k in kata if "unlabel" in k.lower() or "unlabelled" in k.lower()]
        # Kepala Beranda digambar di atas daftarnya, tetapi harus dibacakan lebih dulu.
        semuanya = ucapan()
        urut = [semuanya.index(k) if k in semuanya else None for k in ("Hitung stok", "Lanjutkan persiapan")]
        periksa("TalkBack mulai dari kepala Beranda", None not in urut and urut[0] < urut[1], str(urut))
        periksa("TalkBack mengucapkan setiap butir", not tanpa, f"{len(set(kata))} ucapan berbeda, {len(tanpa)} tanpa nama")
        # Tab lain: disentuh langsung lewat letaknya, karena membaca isi layar mematikan TalkBack sebentar.
        for nama, k in letakTab.items():
            adb("logcat", "-c", cek=False)
            adb("shell", "input", "tap", str((k[0] + k[2]) // 2), str((k[1] + k[3]) // 2)); time.sleep(3)
            for _ in range(18):
                adb("shell", tombolBerikut(papan, bergeser)); time.sleep(1.6)
            potret(f"talkback_{nama}")
            kata = ucapan()
            (HASIL / f"ucapan_{nama}.txt").write_text("\n".join(kata) + "\n", encoding="utf-8")
            tanpa = [x for x in kata if "unlabel" in x.lower()]
            periksa(f"TalkBack membacakan tab {nama}", len(set(kata)) >= 8 and not tanpa, f"{len(set(kata))} ucapan berbeda, {len(tanpa)} tanpa nama")
    s = adb("logcat", "-d", cek=False)
    (HASIL / "talkback.txt").write_text("\n".join(b for b in s.splitlines() if "alkback" in b.lower() or "Speech" in b), encoding="utf-8")
    adb("shell", "settings", "put", "secure", "enabled_accessibility_services", "''", cek=False)
    adb("shell", "settings", "put", "secure", "accessibility_enabled", "0"); time.sleep(3)


adb("shell", "settings", "put", "secure", "show_ime_with_hard_keyboard", "1")
if BAGIAN == "inti":
    bagian("pembuka", pembuka)
bagian("siapkan", siapkan)
if BAGIAN == "inti":
    bagian("umpan", umpan)
    bagian("pengingat", pengingat)
    bagian("pasang ulang", pasangUlang)
    pulih(); bagian("contoh laporan", contohLaporan)
    bersih(); bagian("pindah HP", pindahHp)
    pulih(); bagian("foto laporan", fotoLaporan)
    pulih(); bagian("tekan lama", tekanLama)
    pulih(); bagian("TalkBack", talkback)
else:
    pulih(); bagian("contoh laporan", contohLaporan)
    pulih(); bagian("papan ketik", papanKetikMenutupi)
(HASIL / "hasil.txt").write_text("\n".join(catatan) + "\n", encoding="utf-8")
sys.exit(1 if gagal else 0)
