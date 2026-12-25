package app.kloply

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.isRoot

/**
 * Yang dibaca TalkBack di layar yang sedang tampil: semua yang bisa ditekan atau diketik punya nama, dan bidang sentuhnya
 * minimal 48 dp (desain/00_aturan_tertinggi_uiux.md). Dipanggil bersama setiap potret, jadi setiap layar yang dipotret ikut diperiksa.
 */
fun SemanticsNodeInteractionsProvider.terbaca(layar: String) {
    val salah = ArrayList<String>()
    fun nama(n: SemanticsNode): String = (
        n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
            n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
        ).joinToString(" ").trim()

    fun telusur(n: SemanticsNode) {
        if (SemanticsProperties.HideFromAccessibility in n.config) return
        val isian = SemanticsActions.SetText in n.config
        val tekan = isian || SemanticsActions.OnClick in n.config || SemanticsActions.SetProgress in n.config
        if (tekan) {
            val rapat = n.layoutInfo.density.density
            val (l, t) = n.touchBoundsInRoot.let { it.width / rapat to it.height / rapat }
            val terpotong = n.boundsInRoot.width < n.size.width - 1 || n.boundsInRoot.height < n.size.height - 1
            val sebutan = nama(n).ifEmpty { "(tanpa nama) di ${n.boundsInRoot}" }
            if (nama(n).isEmpty()) salah += "$layar: $sebutan"
            // Android menganggap yang alpha-nya 0 tidak ada, jadi TalkBack melewatkannya walau masih bisa diketuk.
            if (n.layoutInfo.getModifierInfo().any { "alpha=0.0," in it.modifier.toString() }) salah += "$layar: \"$sebutan\" tembus pandang"
            if (!terpotong && (l < 47.5f || t < 47.5f)) salah += "$layar: \"$sebutan\" ${"%.0f×%.0f dp".format(l, t)}"
        }
        n.children.forEach(::telusur)
    }
    onAllNodes(isRoot()).fetchSemanticsNodes().forEach(::telusur)
    if (salah.isNotEmpty()) throw AssertionError(salah.joinToString("\n", "Tidak ramah TalkBack atau terlalu kecil untuk jari:\n"))
}
