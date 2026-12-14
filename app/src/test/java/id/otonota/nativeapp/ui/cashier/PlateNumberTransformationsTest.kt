package id.otonota.nativeapp.ui.cashier

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.delete
import androidx.compose.ui.text.TextRange
import org.junit.Assert.assertEquals
import org.junit.Test

class PlateNumberTransformationsTest {

    @Test
    fun `typing across both boundaries keeps the cursor after the last character`() {
        val state = TextFieldState()
        val expectedDisplays = listOf(
            "B", "B 1", "B 12", "B 123", "B 1234",
            "B 1234 X", "B 1234 XY", "B 1234 XYZ",
        )
        "b1234xyz".forEachIndexed { index, character ->
            type(state, character.toString())
            assertEquals(TextRange(state.text.length), state.selection)
            assertEquals(expectedDisplays[index], displayed(state))
        }
        assertEquals("B1234XYZ", state.text.toString())
    }

    @Test
    fun `inserting a lowercase letter in the middle does not move selection to the end`() {
        val state = TextFieldState("B1234XY", TextRange(6))
        type(state, "z")
        assertEquals("B1234XZY", state.text.toString())
        assertEquals(TextRange(7), state.selection)
        assertEquals("B 1234 XZY", displayed(state))
    }

    @Test
    fun `backspace at a visual separator deletes the previous character`() {
        val state = TextFieldState("B12", TextRange(1))
        state.edit {
            delete(0, 1)
            with(PlateNumberInputTransformation) { transformInput() }
        }
        assertEquals("12", state.text.toString())
        assertEquals(TextRange(0), state.selection)
    }

    @Test
    fun `pasting formatted text keeps only editable characters and a valid selection`() {
        val state = TextFieldState()
        type(state, "b-1234-xyz!")
        assertEquals("B1234XYZ", state.text.toString())
        assertEquals(TextRange(8), state.selection)
        assertEquals("B 1234 XYZ", displayed(state))
    }

    @Test
    fun `output separators do not change the editable text`() {
        listOf(
            "" to "",
            "B" to "B",
            "B1" to "B 1",
            "AB12" to "AB 12",
            "B1234XYZ" to "B 1234 XYZ",
        ).forEach { (compact, expectedDisplay) ->
            val state = TextFieldState(compact)
            assertEquals(expectedDisplay, displayed(state))
            assertEquals(compact, state.text.toString())
        }
    }

    private fun type(state: TextFieldState, text: String) {
        state.edit {
            replace(selection.min, selection.max, text)
            with(PlateNumberInputTransformation) { transformInput() }
        }
    }

    private fun displayed(state: TextFieldState): String {
        // An output transformation edits a temporary buffer, not the real input.
        val display = TextFieldState(state.text.toString(), state.selection)
        display.edit {
            with(PlateNumberOutputTransformation) { transformOutput() }
        }
        return display.text.toString()
    }
}
