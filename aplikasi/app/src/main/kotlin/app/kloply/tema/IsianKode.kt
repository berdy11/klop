package app.kloply.tema

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp

private const val PANJANG_KODE = 6

/** Setengah nada di atas nada pertama: tangga nada pentatonik, jadi urutan apa pun tetap enak didengar [D]. */
private val NADA_KODE = listOf(0, 2, 4, 7, 9, 12)
private val SudutKode = RoundedCornerShape(14.dp)

/** Enam kotak di atas satu isian asli, jadi sekali tempel mengisi semuanya (butir 60). Ketikannya selalu di ujung. */
@Composable
fun IsianKode(kode: String, onUbah: (String) -> Unit, nama: String, onSelesai: () -> Unit, modifier: Modifier = Modifier) {
    var fokus by remember { mutableStateOf(false) }
    val umpan = Kloply.umpan
    // Nadanya naik di setiap kotak; yang ditempel sekaligus cukup berbunyi sekali.
    var sebelum by remember { mutableIntStateOf(kode.length) }
    LaunchedEffect(kode.length) {
        if (kode.length > sebelum) umpan(Bunyi.ANGKA, NADA_KODE[(kode.length - 1).coerceIn(NADA_KODE.indices)])
        if (kode.length < sebelum) umpan(Bunyi.ANGKA_HAPUS)
        sebelum = kode.length
    }
    BasicTextField(
        TextFieldValue(kode, TextRange(kode.length)), { onUbah(it.text) },
        modifier.fillMaxWidth().onFocusChanged { fokus = it.isFocused }.semantics {
            contentDescription = nama
            contentType = ContentType.SmsOtpCode
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onSelesai() }),
        decorationBox = { asli ->
            Box {
                Row(Modifier.clearAndSetSemantics {}, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(PANJANG_KODE) { i -> KotakKode(kode.getOrNull(i), fokus && i == minOf(kode.length, PANJANG_KODE - 1), Modifier.weight(1f)) }
                }
                Box(Modifier.matchParentSize().alpha(0f)) { asli() }
            }
        },
    )
}

@Composable
private fun KotakKode(angka: Char?, kini: Boolean, modifier: Modifier) {
    val w = Kloply.warna
    // Berhenti di akhirnya bila animasi dikurangi.
    val skala by animateFloatAsState(if (angka == null) 0.86f else 1f, tween(180), label = "kode")
    Box(
        modifier
            .heightIn(min = 56.dp)
            .background(if (angka == null) w.kartu else w.aksenPucat, SudutKode)
            .border(if (kini) 2.dp else 1.dp, if (kini || angka != null) w.aksen else w.garisIsian, SudutKode),
        contentAlignment = Alignment.Center,
    ) {
        Text(angka?.toString().orEmpty(), Modifier.graphicsLayer { scaleX = skala; scaleY = skala }, style = HurufKloply.angkaKode, color = w.teks, maxLines = 1)
    }
}
