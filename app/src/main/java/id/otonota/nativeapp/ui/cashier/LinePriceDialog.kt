package id.otonota.nativeapp.ui.cashier

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import id.otonota.nativeapp.R
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoButtonStyle
import id.otonota.nativeapp.ui.components.OtoTextField
import id.otonota.nativeapp.ui.components.RupiahOutputTransformation
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.StampRedDeep
import id.otonota.nativeapp.util.Rupiah

@Composable
internal fun LinePriceDialog(
    editor: LinePriceEditorState,
    itemName: String,
    catalogPrice: Long,
    onPriceChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = Paper,
        title = {
            Text(
                text = stringResource(R.string.line_price_title, itemName),
                style = OtoType.ScreenTitle,
                color = Ink,
            )
        },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.line_price_catalog_hint, Rupiah.format(catalogPrice)),
                    style = OtoType.Meta,
                    color = InkMuted,
                )
                Spacer(Modifier.height(16.dp))
                OtoTextField(
                    value = editor.priceInput,
                    onValueChange = onPriceChange,
                    label = stringResource(R.string.line_price_field),
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                    mono = true,
                    prefixText = "Rp",
                    inputTransformation = CatalogPriceInputTransformation,
                    outputTransformation = RupiahOutputTransformation,
                )
                editor.priceErrorRes?.let { errorRes ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(errorRes),
                        style = OtoType.Meta,
                        color = StampRedDeep,
                    )
                }
            }
        },
        confirmButton = {
            OtoButton(
                label = stringResource(R.string.line_price_save),
                onClick = onSave,
                style = OtoButtonStyle.Stamp,
            )
        },
        dismissButton = {
            OtoButton(
                label = stringResource(R.string.catalog_cancel),
                onClick = onDismiss,
                style = OtoButtonStyle.Outlined,
            )
        },
    )
}
