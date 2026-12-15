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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.ServiceCategory
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.BrandWash
import id.otonota.nativeapp.ui.theme.Carbon
import id.otonota.nativeapp.ui.theme.Hairline
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.StampRed
import id.otonota.nativeapp.util.Rupiah

/**
 * Category -> glyph. Shape carries the category instead of per-category colour
 * fills so the counter interface keeps one calm palette.
 */
fun categoryGlyph(category: ServiceCategory): OtoGlyph = when (category) {
    ServiceCategory.OIL -> OtoGlyph.CategoryOil
    ServiceCategory.TIRE -> OtoGlyph.CategoryTire
    ServiceCategory.BATTERY -> OtoGlyph.CategoryBattery
    ServiceCategory.WASH -> OtoGlyph.CategoryWash
    ServiceCategory.ON_SITE -> OtoGlyph.CategoryOnSite
    ServiceCategory.SERVICE -> OtoGlyph.CategoryService
    ServiceCategory.OTHER -> OtoGlyph.CategoryOther
}

@Composable
fun CategoryIconBox(
    category: ServiceCategory,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val iconSize = size * 0.52f
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .background(BrandWash, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center,
    ) {
        OtoIcon(
            glyph = categoryGlyph(category),
            modifier = Modifier.size(iconSize),
            tint = BrandDeep,
            strokeWidth = 1.9.dp,
        )
    }
}

/**
 * Shared add / stepper control. Tapping the service name or price does not
 * change the receipt; only these explicit controls mutate quantity.
 */
@Composable
fun ServiceQuantityControls(
    itemName: String,
    quantity: Int,
    onAdd: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
    fullWidthAddButton: Boolean = true,
) {
    val haptics = LocalHapticFeedback.current
    if (quantity <= 0) {
        val addShape = RoundedCornerShape(6.dp)
        val addDesc = stringResource(R.string.service_add_desc, itemName)
        Row(
            modifier = modifier
                .then(if (fullWidthAddButton) Modifier.fillMaxWidth() else Modifier.widthIn(min = 130.dp))
                .heightIn(min = 48.dp)
                .clip(addShape)
                .background(BrandWash, addShape)
                .border(1.dp, BrandDeep, addShape)
                .semantics { contentDescription = addDesc }
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onAdd()
                }
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OtoIcon(
                glyph = OtoGlyph.Plus,
                modifier = Modifier.size(16.dp),
                tint = BrandDeep,
                strokeWidth = 2.2.dp,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.service_add_button),
                style = OtoType.Button.copy(fontSize = 14.sp),
                color = BrandDeep,
            )
        }
    } else {
        val decreaseDesc = stringResource(R.string.catalog_quantity_decrease_desc, itemName)
        val increaseDesc = stringResource(R.string.catalog_quantity_increase_desc, itemName)
        val qtyDesc = stringResource(R.string.service_quantity_desc, itemName, quantity)
        Row(
            modifier = modifier.heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            OtoIconButton(
                glyph = OtoGlyph.Minus,
                contentDescription = decreaseDesc,
                onClick = onDecrement,
                size = 48.dp,
                tint = Ink,
                background = Paper,
                border = Hairline,
            )
            Text(
                text = quantity.toString(),
                style = OtoType.Figure.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                color = Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .then(if (fullWidthAddButton) Modifier.weight(1f) else Modifier.widthIn(min = 36.dp))
                    .semantics { contentDescription = qtyDesc },
            )
            OtoIconButton(
                glyph = OtoGlyph.Plus,
                contentDescription = increaseDesc,
                onClick = onIncrement,
                size = 48.dp,
                tint = BrandDeep,
                background = BrandWash,
                border = BrandDeep,
            )
        }
    }
}

/**
 * Two-column Pilihan Kasir card. Displays icon, full untruncated name, unit
 * price, and explicit Tambah or − / qty / + controls (plus "Ubah harga" when
 * selected). The card container itself is intentionally not clickable.
 */
@Composable
fun ServicePickCard(
    item: CatalogItem,
    quantity: Int,
    unitPrice: Long,
    onAdd: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onEditPrice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val selected = quantity > 0
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Paper, shape)
            .border(1.dp, if (selected) BrandDeep else Hairline, shape)
            .padding(12.dp),
    ) {
        CategoryIconBox(category = item.category, size = 44.dp)
        Spacer(Modifier.height(10.dp))
        Text(
            text = item.name,
            style = OtoType.BodyStrong,
            color = Ink,
        )
        Spacer(Modifier.weight(1f))
        Spacer(Modifier.height(10.dp))
        Text(
            text = Rupiah.format(unitPrice),
            style = OtoType.Figure.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
            color = Carbon,
            maxLines = 1,
        )
        Spacer(Modifier.height(10.dp))
        ServiceQuantityControls(
            itemName = item.name,
            quantity = quantity,
            onAdd = onAdd,
            onIncrement = onIncrement,
            onDecrement = onDecrement,
            fullWidthAddButton = true,
        )
        if (selected) {
            OtoTextButton(
                label = stringResource(R.string.line_price_edit_action),
                onClick = onEditPrice,
                contentDescription = stringResource(R.string.line_price_edit_desc, item.name),
                modifier = Modifier.align(Alignment.End),
            )
        }
    }
}

/**
 * Shared row header used by one-column catalog rows and pick-management rows.
 */
@Composable
fun CatalogItemHeader(
    item: CatalogItem,
    unitPrice: Long,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    badgeColor: Color = InkMuted,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryIconBox(category = item.category, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = item.name,
                style = OtoType.BodyStrong,
                color = Ink,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = Rupiah.format(unitPrice),
                    style = OtoType.Figure.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                    color = Carbon,
                    maxLines = 1,
                )
                if (badgeText != null) {
                    Text(
                        text = badgeText,
                        style = OtoType.Meta.copy(fontSize = 13.sp),
                        color = badgeColor,
                    )
                }
            }
        }
    }
}

/**
 * One-column catalog row used on the Semua layanan screen (and for unpinned
 * selected services shown on the cashier screen).
 */
@Composable
fun CatalogListRow(
    item: CatalogItem,
    quantity: Int,
    unitPrice: Long,
    onAdd: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onEditPrice: () -> Unit,
    modifier: Modifier = Modifier,
    isManaging: Boolean = false,
    onEditCatalogItem: (() -> Unit)? = null,
    onDeleteCatalogItem: (() -> Unit)? = null,
) {
    val selected = quantity > 0
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Paper, shape)
            .border(1.dp, if (selected && !isManaging) BrandDeep else Hairline, shape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CatalogItemHeader(
            item = item,
            unitPrice = unitPrice,
        )
        if (isManaging) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OtoButton(
                    label = stringResource(R.string.all_services_edit_action),
                    onClick = { onEditCatalogItem?.invoke() },
                    style = OtoButtonStyle.Outlined,
                    height = 48.dp,
                )
                Spacer(Modifier.width(8.dp))
                OtoIconButton(
                    glyph = OtoGlyph.Trash,
                    contentDescription = stringResource(R.string.catalog_delete_action_desc, item.name),
                    onClick = { onDeleteCatalogItem?.invoke() },
                    size = 48.dp,
                    tint = StampRed,
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (selected) {
                    OtoTextButton(
                        label = stringResource(R.string.line_price_edit_action),
                        onClick = onEditPrice,
                        contentDescription = stringResource(R.string.line_price_edit_desc, item.name),
                    )
                }
                Spacer(Modifier.weight(1f))
                ServiceQuantityControls(
                    itemName = item.name,
                    quantity = quantity,
                    onAdd = onAdd,
                    onIncrement = onIncrement,
                    onDecrement = onDecrement,
                    fullWidthAddButton = false,
                )
            }
        }
    }
}
