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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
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
import id.otonota.nativeapp.ui.theme.Brand
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.BrandWash
import id.otonota.nativeapp.ui.theme.Ground
import id.otonota.nativeapp.ui.theme.Hairline
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.StampRed
import id.otonota.nativeapp.ui.theme.Support
import id.otonota.nativeapp.ui.theme.SupportWash
import id.otonota.nativeapp.ui.theme.otoShadow
import id.otonota.nativeapp.util.Rupiah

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
    size: Dp = 42.dp,
) {
    val iconSize = size * 0.52f
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(BrandWash, RoundedCornerShape(12.dp)),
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

@Composable
fun ServiceQuantityControls(
    itemName: String,
    quantity: Int,
    onAdd: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
    fullWidthAddButton: Boolean = false,
) {
    val haptics = LocalHapticFeedback.current
    if (quantity <= 0) {
        val addShape = RoundedCornerShape(50)
        val addDesc = stringResource(R.string.service_add_desc, itemName)
        Row(
            modifier = modifier
                .then(if (fullWidthAddButton) Modifier.fillMaxWidth() else Modifier.widthIn(min = 112.dp))
                .heightIn(min = 48.dp)
                .clip(addShape)
                .background(BrandWash, addShape)
                .semantics { contentDescription = addDesc }
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onAdd()
                }
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OtoIcon(
                glyph = OtoGlyph.Plus,
                modifier = Modifier.size(16.dp),
                tint = BrandDeep,
                strokeWidth = 2.4.dp,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.service_add_button),
                style = OtoType.Button.copy(fontSize = 15.sp),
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
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OtoIconButton(
                glyph = OtoGlyph.Minus,
                contentDescription = decreaseDesc,
                onClick = onDecrement,
                size = 48.dp,
                tint = Ink,
                background = SupportWash,
                borderColor = Hairline,
            )
            Text(
                text = quantity.toString(),
                style = OtoType.Figure.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                color = Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .widthIn(min = 28.dp)
                    .semantics { contentDescription = qtyDesc },
            )
            OtoIconButton(
                glyph = OtoGlyph.Plus,
                contentDescription = increaseDesc,
                onClick = onIncrement,
                size = 48.dp,
                tint = Ink,
                background = Brand,
            )
        }
    }
}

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
    CatalogListRow(
        item = item,
        quantity = quantity,
        unitPrice = unitPrice,
        onAdd = onAdd,
        onIncrement = onIncrement,
        onDecrement = onDecrement,
        onEditPrice = onEditPrice,
        modifier = modifier,
    )
}

@Composable
fun CatalogItemHeader(
    item: CatalogItem,
    unitPrice: Long,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    badgeColor: Color = BrandDeep,
    showCheckCircle: Boolean = false,
    selected: Boolean = false,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showCheckCircle) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (selected) Brand else Paper, CircleShape)
                    .border(
                        width = 2.dp,
                        color = if (selected) Brand else Support,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    OtoIcon(
                        glyph = OtoGlyph.Check,
                        modifier = Modifier.size(16.dp),
                        tint = Ink,
                        strokeWidth = 2.5.dp,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
        } else {
            CategoryIconBox(category = item.category, size = 40.dp)
            Spacer(Modifier.width(12.dp))
        }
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
                    style = OtoType.Figure,
                    color = Ink,
                    maxLines = 1,
                )
                if (badgeText != null) {
                    val badgeShape = RoundedCornerShape(50)
                    Box(
                        modifier = Modifier
                            .clip(badgeShape)
                            .background(BrandWash, badgeShape)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = badgeText,
                            style = OtoType.Stamp,
                            color = badgeColor,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Pill-card service row matching the Warm Pill-Floating Craft language:
 * unselected rows sit cleanly on soft grey with a right `+ Tambah` pill;
 * selected rows lift off the page with an orange rim and reveal `Ubah harga` + stepper.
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
    badgeText: String? = null,
    isManaging: Boolean = false,
    onEditCatalogItem: (() -> Unit)? = null,
    onDeleteCatalogItem: (() -> Unit)? = null,
) {
    val selected = quantity > 0
    val shape = RoundedCornerShape(22.dp)
    val bgColor = if (selected && !isManaging) Paper else Ground
    val borderColor = if (selected && !isManaging) Brand else Hairline
    val elevation = if (selected && !isManaging) 5.dp else 0.dp
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .otoShadow(shape = shape, elevation = elevation)
            .clip(shape)
            .background(bgColor, shape)
            .border(1.5.dp, borderColor, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!selected && !isManaging) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CatalogItemHeader(
                    item = item,
                    unitPrice = unitPrice,
                    badgeText = badgeText,
                    showCheckCircle = true,
                    selected = false,
                    modifier = Modifier.weight(1f),
                )
                ServiceQuantityControls(
                    itemName = item.name,
                    quantity = 0,
                    onAdd = onAdd,
                    onIncrement = onIncrement,
                    onDecrement = onDecrement,
                )
            }
        } else {
            CatalogItemHeader(
                item = item,
                unitPrice = unitPrice,
                badgeText = badgeText,
                showCheckCircle = !isManaging,
                selected = selected,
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
                    val editShape = RoundedCornerShape(50)
                    Row(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(editShape)
                            .background(SupportWash, editShape)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onEditPrice()
                            }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OtoIcon(
                            glyph = OtoGlyph.Edit,
                            modifier = Modifier.size(15.dp),
                            tint = Ink,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.line_price_edit_action),
                            style = OtoType.Label,
                            color = Ink,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    ServiceQuantityControls(
                        itemName = item.name,
                        quantity = quantity,
                        onAdd = onAdd,
                        onIncrement = onIncrement,
                        onDecrement = onDecrement,
                    )
                }
            }
        }
    }
}
