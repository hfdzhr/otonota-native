package id.otonota.nativeapp.util

/**
 * Turns free typing into an Indonesian plate number ("B 1234 XYZ"): uppercase,
 * letters and digits only, one area code, then the number, then the series.
 * The quote-mark suffix that some plates carry is intentionally dropped because
 * the printer's 32-column layout has no space for it.
 */
object PlateNumberFormatter {

    private const val MAX_LENGTH = 9
    private val validPlate = Regex("^[A-Z]{1,2}\\s[0-9]{1,4}(\\s[A-Z]{1,3})?$")

    fun isValid(value: String): Boolean = value.isEmpty() || validPlate.matches(value)

    fun format(raw: String): String {
        val cleaned = raw.uppercase().filter { it.isLetterOrDigit() }.take(MAX_LENGTH)
        val area = cleaned.takeWhile { it.isLetter() }.take(2)
        val rest = cleaned.drop(area.length)
        val numbers = rest.takeWhile { it.isDigit() }
        val series = rest.drop(numbers.length).takeWhile { it.isLetter() }

        return buildString {
            append(area)
            if (numbers.isNotEmpty()) {
                append(' ')
                append(numbers)
            }
            if (series.isNotEmpty()) {
                append(' ')
                append(series)
            }
        }
    }
}
