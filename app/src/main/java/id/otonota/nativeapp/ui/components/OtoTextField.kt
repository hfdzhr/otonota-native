package id.otonota.nativeapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.insert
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.hintText
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import id.otonota.nativeapp.ui.theme.Brand
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.Ground
import id.otonota.nativeapp.ui.theme.Hairline
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkHint
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.otoShadow

/** Formats plain digit strings with dot thousands separators on screen only. */
val RupiahOutputTransformation = OutputTransformation {
    val digits = asCharSequence().toString()
    if (digits.length > 3 && digits.all { it.isDigit() }) {
        var offset = 0
        for (i in 1 until digits.length) {
            if ((digits.length - i) % 3 == 0) {
                insert(i + offset, ".")
                offset++
            }
        }
    }
}

/**
 * Pill-shaped input field with floating shadow & orange rim on focus,
 * matching the Warm Pill-Floating Craft design system.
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
    leadingGlyph: OtoGlyph? = null,
    leadingBadge: String? = null,
    prefixText: String? = null,
    highContrastBorder: Boolean = false,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val fieldState = rememberTextFieldState(initialText = value)
    val onTextChange by rememberUpdatedState(onValueChange)
    val latestValue by rememberUpdatedState(value)
    val pendingEchoes = remember { ArrayDeque<String>() }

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
    val valueStyle = if (mono) OtoType.Field else OtoType.BodyStrong
    val pillShape = RoundedCornerShape(50)

    val containerColor = when {
        focused || highContrastBorder -> Paper
        else -> Ground
    }
    val borderColor = when {
        focused -> Brand
        highContrastBorder -> Ink
        else -> Hairline
    }
    val borderWidth = if (focused) 2.dp else 1.5.dp

    Column(modifier) {
        Text(
            text = label,
            style = OtoType.Label,
            color = if (focused) BrandDeep else Ink,
            modifier = Modifier
                .padding(start = 6.dp)
                .semantics { hideFromAccessibility() },
        )
        Spacer(Modifier.height(6.dp))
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
                        .heightIn(min = 54.dp)
                        .otoShadow(shape = pillShape, elevation = if (focused) 6.dp else 0.dp)
                        .clip(pillShape)
                        .background(containerColor, pillShape)
                        .border(borderWidth, borderColor, pillShape)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (leadingBadge != null) {
                        val badgeShape = RoundedCornerShape(50)
                        Box(
                            modifier = Modifier
                                .clip(badgeShape)
                                .background(Ink, badgeShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = leadingBadge,
                                style = OtoType.Stamp,
                                color = Paper,
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                    } else if (leadingGlyph != null) {
                        OtoIcon(
                            glyph = leadingGlyph,
                            modifier = Modifier.size(20.dp),
                            tint = if (focused) BrandDeep else InkMuted,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    if (prefixText != null) {
                        Text(
                            text = prefixText,
                            style = OtoType.BodyStrong,
                            color = InkMuted,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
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
    }
}
