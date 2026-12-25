package app.kloply

import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import app.kloply.mesin.Bahasa
import app.kloply.mesin.bahasa
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement
import org.robolectric.RuntimeEnvironment

/** HP tiruan Robolectric berbahasa Inggris. Bahasanya dipasang sebelum layarnya dibuat, dan dikembalikan sesudahnya. */
class BahasaUji(private val b: Bahasa = Bahasa.ID) : TestRule {
    override fun apply(base: Statement, description: Description) = object : Statement() {
        override fun evaluate() {
            RuntimeEnvironment.setQualifiers(if (b == Bahasa.ID) "+in" else "+en")
            bahasa = b
            try {
                base.evaluate()
            } finally {
                bahasa = Bahasa.ID
            }
        }
    }
}

class AturanLayar(private val isi: ComposeContentTestRule, private val b: Bahasa) : ComposeContentTestRule by isi {
    override fun apply(base: Statement, description: Description) = BahasaUji(b).apply(isi.apply(base, description), description)
}

/** Aturan uji Compose dengan bahasa aplikasi [b]. */
fun aturanLayar(b: Bahasa = Bahasa.ID): ComposeContentTestRule = AturanLayar(createComposeRule(), b)
