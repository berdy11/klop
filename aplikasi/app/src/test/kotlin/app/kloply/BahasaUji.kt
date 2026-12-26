package app.kloply

import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import app.kloply.mesin.Bahasa
import app.kloply.mesin.Negara
import app.kloply.mesin.bahasa
import app.kloply.mesin.negara
import app.kloply.mesin.tempatNegara
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement
import org.robolectric.RuntimeEnvironment

/** HP tiruan Robolectric dengan bahasa aplikasi dan negara usaha. Dipasang sebelum layarnya dibuat, dan dikembalikan sesudahnya. */
class BahasaUji(private val b: Bahasa = Bahasa.ID, private val g: Negara = Negara.INDONESIA) : TestRule {
    override fun apply(base: Statement, description: Description) = object : Statement() {
        override fun evaluate() {
            RuntimeEnvironment.setQualifiers(penanda(b))
            bahasa = b
            if (tempatNegara !is NegaraLayar) tempatNegara = NegaraLayar(g)
            negara = g
            try {
                base.evaluate()
            } finally {
                bahasa = Bahasa.ID
                negara = Negara.INDONESIA
            }
        }
    }
}

/** Nama folder resource yang sama dengan yang dipakai di HP; Arab dari ar-MA, dan susunannya dari kanan. */
fun penanda(b: Bahasa): String = when (b) {
    Bahasa.ID -> "+in-ldltr"
    Bahasa.AR -> "+ar-rMA-ldrtl"
    Bahasa.PT -> "+pt-rBR-ldltr"
    else -> "+${b.kode}-ldltr"
}

class AturanLayar(private val isi: ComposeContentTestRule, private val b: Bahasa, private val g: Negara) : ComposeContentTestRule by isi {
    override fun apply(base: Statement, description: Description) = BahasaUji(b, g).apply(isi.apply(base, description), description)
}

/** Aturan uji Compose dengan bahasa aplikasi [b] dan negara usaha [g]. */
fun aturanLayar(b: Bahasa = Bahasa.ID, g: Negara = Negara.INDONESIA): ComposeContentTestRule = AturanLayar(createComposeRule(), b, g)
