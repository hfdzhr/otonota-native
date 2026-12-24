package id.otonota.nativeapp.qrisvoice

import org.junit.Assert.assertEquals
import org.junit.Test

class IndonesianNumberWordsTest {

    @Test
    fun `formats zero rupiah naturally`() {
        assertEquals(
            "Pembayaran QRIS masuk, nol rupiah",
            IndonesianNumberWords.qrisPaymentAnnouncement(0L),
        )
    }

    @Test
    fun `formats units teens and tens naturally`() {
        assertEquals("satu", IndonesianNumberWords.toWords(1L))
        assertEquals("sepuluh", IndonesianNumberWords.toWords(10L))
        assertEquals("sebelas", IndonesianNumberWords.toWords(11L))
        assertEquals("lima belas", IndonesianNumberWords.toWords(15L))
        assertEquals("dua puluh", IndonesianNumberWords.toWords(20L))
        assertEquals("lima puluh lima", IndonesianNumberWords.toWords(55L))
    }

    @Test
    fun `formats hundreds and thousands with natural se prefixes`() {
        assertEquals("seratus", IndonesianNumberWords.toWords(100L))
        assertEquals("seratus lima puluh", IndonesianNumberWords.toWords(150L))
        assertEquals("dua ratus lima", IndonesianNumberWords.toWords(205L))
        assertEquals("seribu", IndonesianNumberWords.toWords(1_000L))
        assertEquals("seribu lima ratus", IndonesianNumberWords.toWords(1_500L))
        assertEquals("sebelas ribu", IndonesianNumberWords.toWords(11_000L))
    }

    @Test
    fun `formats tens of thousands hundreds of thousands and millions in full announcement`() {
        assertEquals(
            "Pembayaran QRIS masuk, lima puluh lima ribu rupiah",
            IndonesianNumberWords.qrisPaymentAnnouncement(55_000L),
        )
        assertEquals(
            "Pembayaran QRIS masuk, seratus dua puluh lima ribu rupiah",
            IndonesianNumberWords.qrisPaymentAnnouncement(125_000L),
        )
        assertEquals(
            "Pembayaran QRIS masuk, satu juta rupiah",
            IndonesianNumberWords.qrisPaymentAnnouncement(1_000_000L),
        )
        assertEquals(
            "Pembayaran QRIS masuk, dua juta tiga ratus empat puluh lima ribu enam ratus tujuh puluh delapan rupiah",
            IndonesianNumberWords.qrisPaymentAnnouncement(2_345_678L),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects negative amounts`() {
        IndonesianNumberWords.toWords(-1L)
    }
}
