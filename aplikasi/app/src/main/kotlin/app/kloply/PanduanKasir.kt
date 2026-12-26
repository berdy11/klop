package app.kloply

/**
 * Cara mengeluarkan laporan penjualan per menu dari satu aplikasi kasir. Nama menu dan tombolnya disalin dari pusat bantuan
 * tiap kasir (riset/fakta_ekspor_kasir.md §9), jadi tidak diterjemahkan. Yang langkahnya tidak ditemukan tidak ditulis di sini.
 */
enum class PanduanKasir(
    val nama: String,
    /** Yang dibuka di browser. Null: langsung dari aplikasi kasirnya di HP. */
    val web: String?,
    val menu: String,
    val tombol: String,
    /** Negara tempat kasir ini terutama dipakai. Null: di banyak negara. */
    val negara: String? = null,
    /** Filenya menyusul lewat email, tidak langsung terunduh. */
    val menyusul: Boolean = false,
    val paket: String? = null,
    /** Laporan terpisah untuk tambahan menu, bila tidak ikut di laporan ini. */
    val tambahan: String? = null,
) {
    MOKA("Moka", "Moka Back Office", "Reports > Sales > Item Sales", "Export", "ID", tambahan = "Modifier Sales"),
    MAJOO("majoo", "dashboard majoo", "Penjualan > Laporan > Laporan Produk > Penjualan Produk", "Ekspor Laporan", "ID", menyusul = true, tambahan = "Penjualan Ekstra"),
    PAWOON("Pawoon", "dashboard Pawoon", "Laporan Penjualan Produk", "Ekspor", "ID"),
    QASIR("Qasir", "dashboard Qasir", "Laporan > Penjualan Per Produk", "Export Laporan", "ID", paket = "Qasir Pro", tambahan = "Opsi Tambahan"),
    KASIR_PINTAR("Kasir Pintar", null, "Laporan > Laporan Penjualan per Barang", "Export laporan", "ID"),
    ISELLER("iSeller", "iSeller", "Reports > Product Sales Report", "Export", "ID"),
    LOYVERSE("Loyverse", "Loyverse Back Office", "Reports > Sales by item", "Export", paket = "Unlimited Sales History", tambahan = "Sales by modifier"),
    SQUARE("Square", "Square Dashboard", "Reports > Custom > Custom Item report", "Export", "US", tambahan = "Modifier sales"),
    TOAST("Toast", "Toast Web", "Reports > Menus > Product mix", "Export", "US"),
    ;

    companion object {
        /** Kasir di negara pengguna lebih dulu; kasir Indonesia tidak ditawarkan di negara lain. */
        fun untuk(negara: String?): List<PanduanKasir> =
            entries.filter { it.negara == negara } + entries.filter { it.negara != negara && (it.negara == null || it.negara != "ID" && negara != "ID") }
    }
}
