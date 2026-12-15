package id.otonota.nativeapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.hintText
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.Hairline
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkHint
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoType

/**
 * A ruled field: an uppercase micro-label over a value sitting on a single rule,
 * the way a field is set on a printed coupon. No filled box, no floating label.
 *
 * [mono] switches the value to the measurement voice — used for the plate number
 * and anything else that will be printed verbatim.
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
    mono: Boolean = false,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    trailing: (@Composable () -> Unit)? = null,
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
    val valueStyle = if (mono) OtoType.Field else OtoType.BodyStrong.copy(fontSize = 17.sp)

    Column(modifier) {
        Text(
            text = label.uppercase(),
            style = OtoType.Label,
            color = if (focused) BrandDeep else InkMuted,
            modifier = Modifier.semantics { hideFromAccessibility() },
        )
        Spacer(Modifier.height(4.dp))
        BasicTextField(
            state = fieldState,
            inputTransformation = inputTransformation,
            outputTransformation = outputTransformation,
            enabled = enabled,
            lineLimits = TextFieldLineLimits.SingleLine,
            textStyle = valueStyle.copy(color = Ink),
            cursorBrush = SolidColor(BrandDeep),
            interactionSource = interactionSource,
            keyboardOptions = KeyboardOptions(
                capitalization = capitalization,
                keyboardType = keyboardType,
                imeAction = imeAction,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .semantics { hintText = label },
            decorator = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (fieldState.text.isEmpty() && placeholder.isNotEmpty()) {
                            Text(
                                text = placeholder,
                                style = valueStyle,
                                color = InkHint,
                            )
                        }
                        innerTextField()
                    }
                    if (trailing != null) {
                        trailing()
                    }
                }
            },
        )
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (focused) 2.dp else 1.5.dp)
                .background(if (focused) BrandDeep else Hairline),
        )
    }
}
