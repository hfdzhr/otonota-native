package id.otonota.nativeapp.util

import org.junit.Assert.assertEquals
import org.junit.Test

class PlateNumberFormatterTest {

    @Test
    fun `splits area code, numbers and series`() {
        assertEquals("B 1234 XYZ", PlateNumberFormatter.format("b1234xyz"))
    }

    @Test
    fun `keeps partial input readable while typing`() {
        assertEquals("B", PlateNumberFormatter.format("b"))
        assertEquals("B 12", PlateNumberFormatter.format("b12"))
        assertEquals("B 1234 X", PlateNumberFormatter.format("B 1234 x"))
    }

    @Test
    fun `drops punctuation and caps the length`() {
        assertEquals("B 1234 XYZ", PlateNumberFormatter.format("B-1234-XYZ!"))
        assertEquals("B 1234 XYZ", PlateNumberFormatter.format("B 1234 XYZ"))
        assertEquals("B 1234 XYZ", PlateNumberFormatter.format("B 1234 XYZ 99"))
    }
}
