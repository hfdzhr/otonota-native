package id.otonota.nativeapp.qrisvoice

/** Converts non-negative Rupiah amounts into natural Indonesian number words. */
object IndonesianNumberWords {

    private val UNITS = listOf(
        "nol",
        "satu",
        "dua",
        "tiga",
        "empat",
        "lima",
        "enam",
        "tujuh",
        "delapan",
        "sembilan",
        "sepuluh",
        "sebelas",
    )

    private val SCALES = listOf(
        1_000_000_000_000L to "triliun",
        1_000_000_000L to "miliar",
        1_000_000L to "juta",
    )

    fun toWords(amount: Long): String {
        require(amount >= 0) { "Amount cannot be negative: $amount" }
        if (amount == 0L) return UNITS[0]
        return convertPositive(amount)
    }

    fun qrisPaymentAnnouncement(amount: Long): String =
        "Pembayaran QRIS masuk, ${toWords(amount)} rupiah"

    private fun convertPositive(n: Long): String {
        if (n < 12L) return UNITS[n.toInt()]
        if (n < 20L) return "${UNITS[(n - 10L).toInt()]} belas"
        if (n < 100L) return combine("${UNITS[(n / 10L).toInt()]} puluh", n % 10L)
        if (n < 200L) return combine("seratus", n - 100L)
        if (n < 1_000L) return combine("${UNITS[(n / 100L).toInt()]} ratus", n % 100L)
        if (n < 2_000L) return combine("seribu", n - 1_000L)
        if (n < 1_000_000L) return combine("${convertPositive(n / 1_000L)} ribu", n % 1_000L)

        for ((divisor, label) in SCALES) {
            if (n >= divisor) {
                return combine("${convertPositive(n / divisor)} $label", n % divisor)
            }
        }
        return ""
    }

    private fun combine(prefix: String, remainder: Long): String =
        if (remainder == 0L) prefix else "$prefix ${convertPositive(remainder)}"
}
