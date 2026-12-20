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
    fun `keeps only ascii digits in typed amounts`() {
        assertEquals("100000", Rupiah.digitsOnly("Rp 100.000,-"))
        assertEquals("", Rupiah.digitsOnly("Rp -"))
        assertEquals("42", Rupiah.digitsOnly("٤4a2"))
    }

    @Test
    fun `formats negative amounts with a leading sign`() {
        assertEquals("-Rp 25.000", Rupiah.format(-25_000))
    }

    @Test
    fun `formats raw input digits with thousands dots`() {
        assertEquals("", Rupiah.formatThousands(""))
        assertEquals("500", Rupiah.formatThousands("500"))
        assertEquals("45.000", Rupiah.formatThousands("45000"))
        assertEquals("1.250.000", Rupiah.formatThousands("1250000"))
    }
}
