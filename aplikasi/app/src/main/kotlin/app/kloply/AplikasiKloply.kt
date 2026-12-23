package app.kloply

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.kloply.layar.LayarBeranda
import app.kloply.layar.LayarPerkenalan
import app.kloply.tema.HurufKloply
import app.kloply.tema.Kloply
import app.kloply.tema.latarCahaya

enum class Tab(@param:StringRes val nama: Int, @param:DrawableRes val ikon: Int, @param:DrawableRes val ikonIsi: Int) {
    BERANDA(R.string.tab_beranda, R.drawable.ic_beranda, R.drawable.ic_beranda_isi),
    HITUNG(R.string.tab_hitung, R.drawable.ic_hitung, R.drawable.ic_hitung_isi),
    CATAT(R.string.tab_catat, R.drawable.ic_catat, R.drawable.ic_catat_isi),
    MENU(R.string.tab_menu, R.drawable.ic_menu, R.drawable.ic_menu_isi),
    LAINNYA(R.string.tab_lainnya, R.drawable.ic_lainnya, R.drawable.ic_lainnya_isi),
}

@Composable
fun AplikasiKloply() {
    var sudahKenal by rememberSaveable { mutableStateOf(false) }
    var tab by rememberSaveable { mutableStateOf(Tab.BERANDA) }
    if (sudahKenal) KerangkaTab(tab, { tab = it }) else LayarPerkenalan(onMulai = { sudahKenal = true })
}

@Composable
fun KerangkaTab(tab: Tab, onPilih: (Tab) -> Unit) {
    val aman = WindowInsets.safeDrawing.asPaddingValues()
    val ruang = PaddingValues(
        top = aman.calculateTopPadding() + 24.dp,
        bottom = aman.calculateBottomPadding() + 120.dp,
    )
    Box(Modifier.fillMaxSize().latarCahaya()) {
        when (tab) {
            Tab.BERANDA -> LayarBeranda(Contoh.laporan, ruang)
            else -> LayarSegera(tab, Modifier.padding(ruang).padding(horizontal = 24.dp))
        }
        // Isi memudar di belakang navbar, supaya tidak bertabrakan dengan ikonnya.
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(aman.calculateBottomPadding() + 112.dp)
                .background(Brush.verticalGradient(0f to Kloply.warna.latar.copy(alpha = 0f), 0.6f to Kloply.warna.latar)),
        )
        BilahTab(tab, onPilih, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun LayarSegera(tab: Tab, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(tab.nama), style = HurufKloply.layar, color = Kloply.warna.teks)
        Text(stringResource(R.string.segera_isi), style = HurufKloply.isi, color = Kloply.warna.teks2)
    }
}

/** Ikon saja tanpa nama (aturan pemilik butir 24); namanya tetap dibacakan pembaca layar. */
@Composable
private fun BilahTab(tab: Tab, onPilih: (Tab) -> Unit, modifier: Modifier) {
    val w = Kloply.warna
    Row(
        modifier
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .shadow(if (w.gelap) 0.dp else 2.dp, CircleShape, ambientColor = w.teks2, spotColor = w.teks2)
            .background(w.kartu, CircleShape)
            .padding(6.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Tab.entries.forEach { t ->
            val aktif = t == tab
            Box(
                Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .selectable(aktif, role = Role.Tab, onClick = { onPilih(t) })
                    .background(if (aktif) w.aksenPucat else w.kartu)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(if (aktif) t.ikonIsi else t.ikon),
                    contentDescription = stringResource(t.nama),
                    modifier = Modifier.size(24.dp),
                    tint = if (aktif) w.teksAksen else w.teks3,
                )
            }
        }
    }
}
