package id.otonota.nativeapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import id.otonota.nativeapp.R
import id.otonota.nativeapp.ui.theme.CarbonCopy
import id.otonota.nativeapp.ui.theme.Hairline
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.OtoType

@Composable
fun ReceiptSheetCard(
    previewText: String?,
    itemCount: Int,
    modifier: Modifier = Modifier,
) {
    val paperShape = RoundedCornerShape(16.dp)
    CouponCard(modifier = modifier) {
        CouponHead(
            title = stringResource(R.string.receipt_preview_title),
            stamp = pluralStringResource(
                R.plurals.receipt_item_count,
                itemCount,
                itemCount,
            ),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                .clip(paperShape)
                .background(CarbonCopy, paperShape)
                .border(1.dp, Hairline, paperShape),
        ) {
            PerforationRule(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            if (previewText == null) {
                ReceiptEmptyHint()
            } else {
                Text(
                    text = previewText,
                    style = OtoType.Receipt,
                    color = Ink,
                    softWrap = false,
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
            PerforationRule(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
        }
    }
}
