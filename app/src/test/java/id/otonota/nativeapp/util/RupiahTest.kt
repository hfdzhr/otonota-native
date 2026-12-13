package id.otonota.nativeapp.util

import org.junit.Assert.assertEquals
import org.junit.Test

class RupiahTest {

    @Test
    fun `formats thousands with dots`() {
        assertEquals("Rp 0", Rupiah.format(0))
        assertEquals("Rp 500", Rupiah.format(500))
        assertEquals("Rp 55.000", Rupiah.format(55_000))
        assertEquals("Rp 1.250.000", Rupiah.format(1_250_000))
    }

    @Test
    fun `formats negative amounts with a leading sign`() {
        assertEquals("-Rp 25.000", Rupiah.format(-25_000))
    }
}
