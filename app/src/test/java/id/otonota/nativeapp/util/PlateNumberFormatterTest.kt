package id.otonota.nativeapp.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlateNumberFormatterTest {

    @Test
    fun `optional Nomor Polisi accepts empty and complete Indonesian formats`() {
        assertTrue(PlateNumberFormatter.isValid(""))
        assertTrue(PlateNumberFormatter.isValid("B 1"))
        assertTrue(PlateNumberFormatter.isValid("AB 1234 XYZ"))
        assertTrue(PlateNumberFormatter.isValid("B 1234"))
    }

    @Test
    fun `incomplete or malformed Nomor Polisi is rejected`() {
        listOf("B", "B 12345", "ABC 123", "B1234", "B 12 ABCD", "b 123", " B 123").forEach {
            assertFalse(it, PlateNumberFormatter.isValid(it))
        }
    }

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
