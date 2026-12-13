package id.otonota.nativeapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.CartLine
import id.otonota.nativeapp.ui.theme.Canvas
import id.otonota.nativeapp.ui.theme.GreenLight
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkHint
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OutlineSoft
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Surface
import id.otonota.nativeapp.ui.theme.SurfaceVariant
import id.otonota.nativeapp.util.Rupiah

/**
 * Live receipt preview ("Daftar Struk Belanja"). This is what the operator reads
 * before printing, so quantities are adjusted here, not on a separate cart page.
 */
@Composable
fun ReceiptSheetCard(
    lines: List<CartLine>,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val topShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, topShape)
                .clip(topShape)
                .background(Surface, topShape)
                .border(1.6.dp, OutlineSoft, topShape),
        ) {
            ReceiptHeader(itemCount = lines.sumOf { it.quantity })

            if (lines.isEmpty()) {
                EmptyReceipt()
            } else {
                lines.forEachIndexed { index, line ->
                    ReceiptLineRow(
                        line = line,
                        onIncrement = { onIncrement(line.item.id) },
                        onDecrement = { onDecrement(line.item.id) },
                    )
                    if (index != lines.lastIndex) {
                        Spacer(
                            Modifier
                                .fillMaxWidth()
                                .height(1.5.dp)
                                .background(OutlineSoft),
                        )
                    }
                }
            }
        }
        ReceiptEdge(color = Surface)
    }
}

@Composable
private fun ReceiptHeader(itemCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceVariant)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Canvas),
            contentAlignment = Alignment.Center,
        ) {
            OtoIcon(
                glyph = OtoGlyph.Receipt,
                modifier = Modifier.size(20.dp),
                tint = Ink,
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = stringResource(R.string.receipt_header),
            style = OtoType.Label,
            color = Ink,
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(Surface)
                .padding(horizontal = 10.dp, vertical = 5.dp),
        ) {
            Text(
                text = pluralStringResource(R.plurals.receipt_item_count, itemCount, itemCount),
                style = OtoType.Caption,
                color = InkMuted,
            )
        }
    }
}

@Composable
private fun ReceiptLineRow(
    line: CartLine,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                text = line.item.name,
                style = OtoType.Body,
                color = Ink,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = Rupiah.format(line.subtotal),
                style = OtoType.Body.copy(fontWeight = FontWeight.Black),
                color = Ink,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.receipt_unit_price, Rupiah.format(line.item.price)),
                style = OtoType.Caption,
                color = InkMuted,
                modifier = Modifier.weight(1f),
            )
            QuantityStepper(
                quantity = line.quantity,
                onIncrement = onIncrement,
                onDecrement = onDecrement,
            )
        }
    }
}

@Composable
private fun QuantityStepper(
    quantity: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        StepperButton(
            glyph = OtoGlyph.Minus,
            background = OutlineSoft,
            tint = Ink,
            onClick = onDecrement,
        )
        Text(
            text = quantity.toString(),
            style = OtoType.Body.copy(fontWeight = FontWeight.Black, fontSize = 18.sp),
            color = Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(36.dp),
        )
        StepperButton(
            glyph = OtoGlyph.Plus,
            background = GreenLight,
            tint = Ink,
            onClick = onIncrement,
        )
    }
}

@Composable
private fun StepperButton(
    glyph: OtoGlyph,
    background: Color,
    tint: Color,
    onClick: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        OtoIcon(
            glyph = glyph,
            modifier = Modifier.size(20.dp),
            tint = tint,
            strokeWidth = 2.4.dp,
        )
    }
}

@Composable
private fun EmptyReceipt() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        OtoIcon(
            glyph = OtoGlyph.AddHint,
            modifier = Modifier.size(48.dp),
            tint = InkHint,
            strokeWidth = 2.4.dp,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.receipt_empty_title),
            style = OtoType.Body,
            color = Ink,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.receipt_empty_body),
            style = OtoType.Caption,
            color = InkMuted,
            textAlign = TextAlign.Center,
        )
    }
}
