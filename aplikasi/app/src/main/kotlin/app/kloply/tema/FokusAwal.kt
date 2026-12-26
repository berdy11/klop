package app.kloply.tema

import android.os.Build
import android.view.View
import android.view.ViewGroup

/**
 * Android 8 memberi fokus ke isian pertama begitu sebuah jendela terbuka, sehingga papan ketiknya naik sendiri dan menutupi isi di
 * bawahnya. Fokus awalnya ditahan di wadah jendela; isian tetap terpilih saat disentuh. Mulai Android 9 fokus awal itu tidak ada lagi.
 * Dipanggil sebelum jendelanya pertama kali digambar, di layar dan di setiap lembar.
 */
internal fun View.tahanFokusAwal() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) return
    rootView.findViewById<ViewGroup>(android.R.id.content)?.apply {
        isFocusable = true
        isFocusableInTouchMode = true
        descendantFocusability = ViewGroup.FOCUS_BEFORE_DESCENDANTS
        defaultFocusHighlightEnabled = false
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }
}
