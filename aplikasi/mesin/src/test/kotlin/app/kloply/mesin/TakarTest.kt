package app.kloply.mesin

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TakarTest {
    @Test fun rataRataSatuAngkaDiBelakangKoma() {
        assertEquals(163.3, rataTakar(listOf(160.0, 165.0, 165.0)))
        assertNull(rataTakar(emptyList()))
    }

    @Test fun salahKetikDitanyakan() {
        assertEquals(1, sampelJauh(listOf(170.0, 1700.0, 165.0)))
        assertEquals(0, sampelJauh(listOf(16.0, 160.0, 165.0, 158.0)))
        assertNull(sampelJauh(listOf(150.0, 170.0, 165.0)))
        assertNull(sampelJauh(listOf(150.0, 1500.0)))
    }
}
