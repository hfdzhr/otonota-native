package id.otonota.nativeapp.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.ServiceCategory
import id.otonota.nativeapp.ui.theme.CategoryBattery
import id.otonota.nativeapp.ui.theme.CategoryOil
import id.otonota.nativeapp.ui.theme.CategoryOnSite
import id.otonota.nativeapp.ui.theme.CategoryService
import id.otonota.nativeapp.ui.theme.CategoryTire
import id.otonota.nativeapp.ui.theme.CategoryWash
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Surface
import id.otonota.nativeapp.ui.theme.SurfaceVariant
import id.otonota.nativeapp.util.Rupiah

/** Category -> accent colour and glyph. The mapping is the scannability layer. */
data class ServiceVisual(val accent: Color, val glyph: OtoGlyph)

fun serviceVisual(category: ServiceCategory): ServiceVisual = when (category) {
    ServiceCategory.OIL -> ServiceVisual(CategoryOil, OtoGlyph.CategoryOil)
    ServiceCategory.TIRE -> ServiceVisual(CategoryTire, OtoGlyph.CategoryTire)
    ServiceCategory.BATTERY -> ServiceVisual(CategoryBattery, OtoGlyph.CategoryBattery)
    ServiceCategory.WASH -> ServiceVisual(CategoryWash, OtoGlyph.CategoryWash)
    ServiceCategory.ON_SITE -> ServiceVisual(CategoryOnSite, OtoGlyph.CategoryOnSite)
    ServiceCategory.SERVICE -> ServiceVisual(CategoryService, OtoGlyph.CategoryService)
    ServiceCategory.OTHER -> ServiceVisual(Ink, OtoGlyph.CategoryOther)
}

/**
 * One tappable catalog entry. A tap adds the item to the receipt immediately —
 * there is no selected state, because the operator must not have to confirm a
 * selection on top of the tap.
 */
@Composable
fun ServiceTile(
    item: CatalogItem,
    quantity: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visual = serviceVisual(item.category)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(16.dp)
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        label = "service-tile-scale",
    )

    Box(
        modifier = modifier
            .height(96.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(3.dp, shape)
            .clip(shape)
            .background(if (pressed) SurfaceVariant else Surface, shape)
            .border(2.dp, visual.accent, shape)
            .clickable(interactionSource = interactionSource, indication = null) {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(visual.accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                OtoIcon(
                    glyph = visual.glyph,
                    modifier = Modifier.size(26.dp),
                    tint = visual.accent,
                    strokeWidth = 2.dp,
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = OtoType.Body,
                    color = Ink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = Rupiah.format(item.price),
                    style = OtoType.Body.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                    color = InkMuted,
                    maxLines = 1,
                )
            }
            if (quantity > 0) {
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Ink),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = quantity.toString(),
                        style = OtoType.Label,
                        color = Surface,
                    )
                }
            }
        }
    }
}
