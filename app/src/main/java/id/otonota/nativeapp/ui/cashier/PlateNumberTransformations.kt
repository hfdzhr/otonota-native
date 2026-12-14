package id.otonota.nativeapp.ui.cashier

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.insert
import id.otonota.nativeapp.util.PlateNumberFormatter

/**
 * Keep the editable buffer compact. Formatting spaces belong to the output only,
 * so inserting or deleting a character never feeds new separators back to the IME.
 */
internal val PlateNumberInputTransformation = InputTransformation {
    val raw = asCharSequence().toString()
    val compact = PlateNumberFormatter.format(raw).replace(" ", "")
    if (raw != compact) {
        // Replace only the changed region; TextFieldBuffer adjusts selection and
        // composition against the same edit rather than resetting them to the end.
        val prefix = raw.commonPrefixWith(compact).length
        val suffix = raw.drop(prefix).commonSuffixWith(compact.drop(prefix)).length
        replace(prefix, raw.length - suffix, compact.substring(prefix, compact.length - suffix))
    }
}

/** Compose maps selection across these display-only separators automatically. */
internal val PlateNumberOutputTransformation = OutputTransformation {
    val formatted = PlateNumberFormatter.format(asCharSequence().toString())
    formatted.forEachIndexed { index, character ->
        if (character == ' ') insert(index, " ")
    }
}
