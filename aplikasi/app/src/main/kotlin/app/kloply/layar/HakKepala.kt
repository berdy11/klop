package app.kloply.layar

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * True di HP kepala cabang: tanpa menu, resep, harga jual, Rapor Menu, dan pengaturan usaha. Sumbernya hanya [app.kloply.Usaha.kepalaCabang],
 * dipasang di AplikasiKloply. Server menolak hal yang sama (server/usaha/001_usaha.sql), jadi ini hanya merapikan layarnya.
 */
val LokalKepala = staticCompositionLocalOf { false }
