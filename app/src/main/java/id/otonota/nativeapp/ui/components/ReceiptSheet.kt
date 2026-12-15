package id.otonota.nativeapp.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import id.otonota.nativeapp.R
import id.otonota.nativeapp.ui.theme.Carbon
import id.otonota.nativeapp.ui.theme.CarbonCopy
import id.otonota.nativeapp.ui.theme.CarbonCopyEdge
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Support

/**
 * Coupon 03 — the carbon copy.
 *
 * The text inside is not an illustration of the receipt: it is the exact string
 * `EscPosReceiptBuilder` will lay out at 32 columns, monospaced. If the item is
 * wrong here, it is wrong on the paper, and the operator can see that before
 * pressing the stamp.
 */
@Composable
fun ReceiptSheetCard(
    previewText: String?,
    itemCount: Int,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        PerforationRule(modifier = Modifier.padding(horizontal = 2.dp))
        CouponCard(background = CarbonCopy, borderColor = CarbonCopyEdge) {
            CouponHead(
                title = stringResource(R.string.receipt_header),
                number = "03",
                tabColor = Support,
                tabTextColor = Ink,
                titleColor = Ink,
                ruleColor = Support,
                trailing = {
                    Text(
                        text = pluralStringResource(
                            R.plurals.receipt_item_count,
                            itemCount,
                            itemCount,
                        ),
                        style = OtoType.Meta,
                        color = Carbon,
                        modifier = Modifier.padding(end = 12.dp),
                    )
                },
            )
            if (previewText == null) {
                ReceiptEmptyHint()
            } else {
                Text(
                    text = previewText,
                    style = OtoType.Receipt,
                    color = Carbon,
                    softWrap = false,
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                )
            }
        }
        PerforationRule(modifier = Modifier.padding(horizontal = 2.dp))
    }
}
