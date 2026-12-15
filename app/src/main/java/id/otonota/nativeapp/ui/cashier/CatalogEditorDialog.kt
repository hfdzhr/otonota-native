package id.otonota.nativeapp.ui.cashier

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.ServiceCategory
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoButtonStyle
import id.otonota.nativeapp.ui.components.OtoIcon
import id.otonota.nativeapp.ui.components.OtoTextField
import id.otonota.nativeapp.ui.components.categoryGlyph
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.BrandWash
import id.otonota.nativeapp.ui.theme.Hairline
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.StampRed
import id.otonota.nativeapp.ui.theme.StampRedDeep
import id.otonota.nativeapp.ui.theme.StampRedWash
import id.otonota.nativeapp.util.Rupiah

private val CatalogNameInputTransformation = InputTransformation {
    replaceWith(asCharSequence().toString().take(CatalogEditorState.MAX_NAME_LENGTH))
}

internal val CatalogPriceInputTransformation = InputTransformation {
    val digits = asCharSequence().toString()
        .filter(Char::isDigit)
        .take(CatalogEditorState.MAX_PRICE_DIGITS)
    replaceWith(digits)
}

private fun TextFieldBuffer.replaceWith(target: String) {
    val raw = asCharSequence().toString()
    if (raw != target) {
        val prefix = raw.commonPrefixWith(target).length
        val suffix = raw.drop(prefix).commonSuffixWith(target.drop(prefix)).length
        replace(prefix, raw.length - suffix, target.substring(prefix, target.length - suffix))
    }
}

/**
 * Add or edit one service. The dialog is a leaf of ticket stock, not a floating
 * card: 4dp corners, hairline border, no shadow, and the same ruled fields the
 * cashier screen uses.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CatalogEditorDialog(
    editor: CatalogEditorState,
    onNameChange: (String) -> Unit,
    onPriceChange: (String) -> Unit,
    onCategoryChange: (ServiceCategory) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = { if (!editor.isSaving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val shape = RoundedCornerShape(4.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(shape)
                .background(Paper, shape)
                .border(1.dp, Hairline, shape)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Text(
                text = stringResource(
                    if (editor.isEditing) R.string.catalog_edit_title else R.string.catalog_add_title,
                ),
                style = OtoType.ScreenTitle,
                color = Ink,
            )

            val errors = listOfNotNull(editor.nameErrorRes, editor.priceErrorRes)
            if (errors.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                val errorShape = RoundedCornerShape(3.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(errorShape)
                        .background(StampRedWash, errorShape)
                        .border(1.5.dp, StampRed, errorShape)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    errors.forEach { errorRes ->
                        Text(
                            text = stringResource(errorRes),
                            style = OtoType.BodyStrong,
                            color = StampRedDeep,
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            OtoTextField(
                value = editor.name,
                onValueChange = onNameChange,
                label = stringResource(R.string.catalog_field_name),
                placeholder = stringResource(R.string.catalog_field_name_hint),
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
                enabled = !editor.isSaving,
                inputTransformation = CatalogNameInputTransformation,
            )
            if (editor.isNameLongForThermal) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.catalog_name_thermal_hint),
                    style = OtoType.Meta,
                    color = InkMuted,
                )
            }

            Spacer(Modifier.height(16.dp))
            OtoTextField(
                value = editor.priceInput,
                onValueChange = onPriceChange,
                label = stringResource(R.string.catalog_field_price),
                placeholder = stringResource(R.string.catalog_field_price_hint),
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
                enabled = !editor.isSaving,
                mono = true,
                inputTransformation = CatalogPriceInputTransformation,
            )
            val parsedPrice = editor.parsedPrice
            if (parsedPrice != null && parsedPrice > 0L) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = Rupiah.format(parsedPrice),
                    style = OtoType.Meta,
                    color = BrandDeep,
                )
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.catalog_field_category).uppercase(),
                style = OtoType.Label,
                color = InkMuted,
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ServiceCategory.entries.forEach { category ->
                    CategoryChip(
                        category = category,
                        selected = editor.category == category,
                        enabled = !editor.isSaving,
                        onClick = { onCategoryChange(category) },
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OtoButton(
                    label = stringResource(R.string.catalog_cancel),
                    onClick = onDismiss,
                    enabled = !editor.isSaving,
                    style = OtoButtonStyle.Outlined,
                    modifier = Modifier.weight(1f),
                )
                OtoButton(
                    label = stringResource(
                        if (editor.isEditing) R.string.catalog_save else R.string.catalog_save_and_add,
                    ),
                    onClick = onSave,
                    enabled = !editor.isSaving,
                    style = OtoButtonStyle.Primary,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun CategoryChip(
    category: ServiceCategory,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(3.dp)
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(if (selected) BrandWash else Paper, shape)
            .border(if (selected) 1.5.dp else 1.dp, if (selected) BrandDeep else Hairline, shape)
            .clickable(enabled = enabled) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OtoIcon(
            glyph = categoryGlyph(category),
            modifier = Modifier.size(17.dp),
            tint = if (selected) BrandDeep else InkMuted,
            strokeWidth = 1.8.dp,
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = stringResource(category.labelRes()),
            style = OtoType.Body,
            color = if (selected) BrandDeep else InkMuted,
        )
    }
}

@Composable
internal fun CatalogDeleteConfirmDialog(
    item: CatalogItem,
    isDeleting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!isDeleting) onDismiss() },
        shape = RoundedCornerShape(4.dp),
        containerColor = Paper,
        title = {
            Text(
                text = stringResource(R.string.catalog_delete_title),
                style = OtoType.ScreenTitle,
                color = Ink,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.catalog_delete_message, item.name),
                style = OtoType.Body,
                color = InkMuted,
            )
        },
        confirmButton = {
            OtoButton(
                label = stringResource(R.string.catalog_confirm_delete),
                onClick = onConfirm,
                enabled = !isDeleting,
                style = OtoButtonStyle.Danger,
            )
        },
        dismissButton = {
            OtoButton(
                label = stringResource(R.string.catalog_cancel_delete),
                onClick = onDismiss,
                enabled = !isDeleting,
                style = OtoButtonStyle.Outlined,
            )
        },
    )
}

@StringRes
private fun ServiceCategory.labelRes(): Int = when (this) {
    ServiceCategory.OIL -> R.string.category_oil
    ServiceCategory.TIRE -> R.string.category_tire
    ServiceCategory.BATTERY -> R.string.category_battery
    ServiceCategory.WASH -> R.string.category_wash
    ServiceCategory.ON_SITE -> R.string.category_on_site
    ServiceCategory.SERVICE -> R.string.category_service
    ServiceCategory.OTHER -> R.string.category_other
}
