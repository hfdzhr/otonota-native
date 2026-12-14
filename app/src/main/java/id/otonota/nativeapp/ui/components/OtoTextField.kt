package id.otonota.nativeapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import id.otonota.nativeapp.ui.theme.Canvas
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkHint
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.Outline
import id.otonota.nativeapp.ui.theme.OtoType

/**
 * Filled input field, 56dp tall, label always above the field. Focus widens the
 * border and turns it charcoal — amber is reserved for printer status signals,
 * so it never appears here.
 */
@Composable
fun OtoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    imeAction: ImeAction = ImeAction.Next,
    enabled: Boolean = true,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
) {
    val fieldState = rememberTextFieldState(initialText = value)
    val onTextChange by rememberUpdatedState(onValueChange)
    val latestValue by rememberUpdatedState(value)
    val pendingEchoes = remember { ArrayDeque<String>() }

    // User edits remain in the same editing state, including selection and IME
    // composition. Stale recompositions echoing earlier keystrokes are ignored,
    // and only an actual external change replaces the editing state.
    LaunchedEffect(value) {
        if (fieldState.text.toString() == value) {
            pendingEchoes.clear()
        } else {
            val matchIndex = pendingEchoes.indexOf(value)
            if (matchIndex >= 0) {
                repeat(matchIndex + 1) { pendingEchoes.removeFirst() }
            } else {
                pendingEchoes.clear()
                fieldState.edit {
                    replace(0, length, value)
                    selection = TextRange(value.length)
                }
            }
        }
    }
    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString() }.collect { text ->
            if (text != latestValue) {
                pendingEchoes.addLast(text)
            }
            onTextChange(text)
        }
    }

    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = RoundedCornerShape(16.dp)

    Column(modifier) {
        Text(
            text = label,
            style = OtoType.Body.copy(fontWeight = FontWeight.SemiBold),
            color = InkMuted,
        )
        Spacer(Modifier.height(6.dp))
        BasicTextField(
            state = fieldState,
            inputTransformation = inputTransformation,
            outputTransformation = outputTransformation,
            enabled = enabled,
            lineLimits = TextFieldLineLimits.SingleLine,
            textStyle = OtoType.Body.copy(color = Ink),
            cursorBrush = SolidColor(Ink),
            interactionSource = interactionSource,
            keyboardOptions = KeyboardOptions(
                capitalization = capitalization,
                keyboardType = keyboardType,
                imeAction = imeAction,
            ),
            modifier = Modifier.fillMaxWidth(),
            decorator = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .background(Canvas, shape)
                        .border(
                            width = if (focused) 2.2.dp else 1.5.dp,
                            color = if (focused) Ink else Outline,
                            shape = shape,
                        )
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (fieldState.text.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            style = OtoType.Body.copy(fontWeight = FontWeight.SemiBold),
                            color = InkHint,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}
