package app.kloply.layar

import android.content.Context
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.dp
import app.kloply.BahasaTerpilih
import app.kloply.R
import app.kloply.SumberBahasa
import app.kloply.bacaBahasa
import app.kloply.mesin.Bahasa
import app.kloply.mesin.bahasa
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.Lembar
import app.kloply.tema.PilihanTunggal
import app.kloply.tema.SudutPilihan
import java.util.Locale

/** Nama bahasa HP dalam bahasanya sendiri, seperti di pengaturan HP: "Bahasa Indonesia (Indonesia)". */
private fun BahasaTerpilih.namaHp(): String = (hp.firstOrNull() ?: Locale.ENGLISH).let { l -> l.getDisplayName(l).replaceFirstChar { it.uppercase(l) } }

/** Namanya selalu dalam bahasanya sendiri, supaya yang salah pilih masih bisa kembali. [onPilih] null: mengikuti bahasa HP. */
@Composable
internal fun LembarBahasa(onTutup: () -> Unit, onPilih: (Bahasa?) -> Unit) {
    val konteks = LocalContext.current
    val kini = remember { bacaBahasa(konteks) }
    val ikut = stringResource(R.string.bahasa_ikut)
    val terpilih = if (kini.sumber == SumberBahasa.PILIHAN) kini.bahasa.nama else ikut
    Lembar(stringResource(R.string.lain_bahasa), stringResource(R.string.lain_bahasa_ket), onTutup) {
        PilihanTunggal(
            listOf(ikut) + Bahasa.entries.map { it.nama }, terpilih, { t -> if (t == terpilih) onTutup() else onPilih(Bahasa.entries.find { it.nama == t }) },
            Modifier.padding(top = 20.dp),
        )
        Text(stringResource(R.string.bahasa_hp, kini.namaHp()), Modifier.padding(top = 16.dp), style = HurufKloply.keterangan, color = Kloply.warna.teks2)
    }
}

/** Bola dunia dan nama bahasa yang sedang dipakai, supaya yang tidak bisa membaca layarnya tetap menemukan jalannya. */
@Composable
internal fun TombolBahasa(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val w = Kloply.warna
    val nama = stringResource(R.string.bahasa_ganti, bahasa.nama)
    Row(
        modifier.clip(SudutPilihan).clickable(onClick = onClick)
            .clearAndSetSemantics { contentDescription = nama; role = Role.Button; onClick { onClick(); true } }
            .heightIn(min = 48.dp).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(painterResource(R.drawable.ic_bahasa), null, Modifier.size(20.dp), tint = w.teks2)
        Text(bahasa.nama, style = HurufKloply.kecil, color = w.teks2)
    }
}

/**
 * Yang perlu diketahui bila bahasanya tidak sesuai atau ada yang rusak di satu merek HP. Hanya tampil dan disalin pengguna sendiri;
 * tidak pernah dikirim. Kodenya sengaja tidak diterjemahkan supaya bisa dibaca siapa pun yang membantu.
 */
internal fun infoHp(konteks: Context, versi: String): String {
    val b = bacaBahasa(konteks)
    val sumber = when (b.sumber) {
        SumberBahasa.PILIHAN -> "app"
        SumberBahasa.HP -> "phone"
        SumberBahasa.NEGARA -> "country"
        SumberBahasa.BAWAAN -> "default"
    }
    return "Kloply $versi · Android ${Build.VERSION.RELEASE} (${Build.VERSION.SDK_INT}) · ${Build.MANUFACTURER} ${Build.MODEL}\n" +
        "${b.bahasa.tag} ($sumber) · ${b.hp.joinToString(", ") { it.toLanguageTag() }} · ${b.negara ?: "-"}"
}
