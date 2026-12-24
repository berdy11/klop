import XCTest

/// Halaman karyawan di Safari iPhone: diketuk, ditahan, dan diketik lewat papan ketik iOS seperti oleh karyawan.
/// safaridriver tidak bisa dipakai: ketukannya di simulator terbaca sebagai tekan lama.
final class Halaman: XCTestCase {
    private let safari = XCUIApplication(bundleIdentifier: "com.apple.mobilesafari")
    private let hasil = URL(fileURLWithPath: ProcessInfo.processInfo.environment["HASIL"]!)
    private var nomor = 0

    private var web: XCUIElement { safari.webViews.firstMatch }
    private var papan: XCUIElement { safari.keyboards.firstMatch }

    private func potret(_ nama: String) {
        nomor += 1
        try? XCUIScreen.main.screenshot().pngRepresentation.write(to: hasil.appendingPathComponent("\(nomor)-\(nama).png"))
    }

    private func periksa(_ nama: String, _ benar: Bool, _ rinci: String = "") {
        print("\(benar ? "LOLOS" : "GAGAL") \(nama)\(rinci.isEmpty ? "" : ": \(rinci)")")
        XCTAssertTrue(benar, "\(nama) \(rinci)")
    }

    private func tombol(_ nama: String) -> XCUIElement { web.buttons[nama].firstMatch }

    private func tampil(_ judul: String, _ tunggu: TimeInterval = 15) -> Bool {
        web.staticTexts.matching(NSPredicate(format: "label BEGINSWITH %@", judul)).firstMatch.waitForExistence(timeout: tunggu)
    }

    /// Mengetuk isian, lalu memastikan isiannya terlihat di atas papan ketik.
    private func ketuk(_ isian: XCUIElement, _ nama: String) {
        isian.tap()
        var muncul = papan.waitForExistence(timeout: 10)
        if !muncul {
            // Di iOS 26 Safari menampilkan gelembung perkenalannya sendiri, dan ketukan pertama hanya menutupnya.
            print("CATATAN \(nama) diketuk dua kali")
            isian.tap()
            muncul = papan.waitForExistence(timeout: 20)
        }
        periksa("papan ketik muncul di \(nama)", muncul)
        let kenalan = safari.buttons["Continue"]
        if kenalan.exists { kenalan.tap() }
        Thread.sleep(forTimeInterval: 2)
        potret(nama)
        if muncul {
            periksa("\(nama) terlihat di atas papan ketik", isian.isHittable && isian.frame.maxY <= papan.frame.minY,
                    "bawah isian \(Int(isian.frame.maxY)), atas papan ketik \(Int(papan.frame.minY))")
        }
    }

    private func isi(_ e: XCUIElement) -> String { e.value as? String ?? "" }

    func testMenghitungDiSafari() throws {
        continueAfterFailure = true
        addTeardownBlock { [self] in potret("akhir"); print(web.debugDescription.prefix(6000)) }
        safari.launch()
        safari.open(URL(string: ProcessInfo.processInfo.environment["ALAMAT"]!)!)
        guard tombol("Mulai hitung").waitForExistence(timeout: 120) else { return periksa("halaman terbuka", false) }
        let petunjuk = safari.buttons["Close"].firstMatch
        if petunjuk.waitForExistence(timeout: 15) && petunjuk.isHittable { petunjuk.tap() }
        potret("buka")

        ketuk(web.textFields.firstMatch, "nama")
        safari.typeText("Rani")
        periksa("nama terketik", isi(web.textFields.firstMatch) == "Rani", isi(web.textFields.firstMatch))
        potret("nama-terisi")
        print("CATATAN tombol utama terlihat saat papan ketik terbuka: \(tombol("Mulai hitung").isHittable)")
        tombol("Mulai hitung").tap()
        periksa("sekali ketuk pindah ke bahan pertama", tampil("Susu UHT"))

        let jumlah = web.textFields.firstMatch
        tombol("Tambah satu").tap()
        periksa("tambah satu", isi(jumlah) == "1", isi(jumlah))
        tombol("Tambah satu").press(forDuration: 2)
        Thread.sleep(forTimeInterval: 1)
        potret("ditahan")
        periksa("menahan tombol tidak memunculkan menu Salin", !safari.menuItems["Copy"].exists)
        let ditahan = Int(isi(jumlah)) ?? 0
        periksa("tombol yang ditahan terus menambah", ditahan >= 4, isi(jumlah))
        Thread.sleep(forTimeInterval: 1)
        periksa("berhenti setelah dilepas", isi(jumlah) == "\(ditahan)", isi(jumlah))

        ketuk(jumlah, "jumlah")
        safari.typeText("12")
        periksa("angka lama langsung tergantikan", isi(jumlah) == "12", isi(jumlah))
        potret("jumlah-terisi")
        tombol("Lanjut").tap()
        periksa("sekali ketuk pindah ke bahan berikutnya", tampil("Gula aren"))
        potret("berikutnya")

        tombol("Di tempat lain").tap()
        periksa("lembar Di tempat lain terbuka", tampil("Ada di tempat lain"))
        ketuk(web.textFields.element(boundBy: 0), "tempatnya")
        safari.typeText("gudang")
        ketuk(web.textFields.element(boundBy: 1), "jumlah-di-sana")
        safari.typeText("3")
        potret("tempat-lain-terisi")
        tombol("Tambahkan").tap()
        Thread.sleep(forTimeInterval: 2)
        potret("setelah-ditambah")
        periksa("jumlah di tempat lain ikut", isi(jumlah) == "3", isi(jumlah))

        tombol("Selesai").tap()
        periksa("layar kirim", tampil("Hitungan siap dikirim"))
        potret("siap-kirim")
        tombol("Kirim hitungan").tap()
        periksa("terkirim", tampil("Terkirim, terima kasih", 30))
    }
}
