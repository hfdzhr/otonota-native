package id.otonota.nativeapp.ui.cashier

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.CatalogItem
import id.otonota.nativeapp.domain.SampleCatalog
import id.otonota.nativeapp.store.DefaultCatalog
import id.otonota.nativeapp.ui.components.CatalogItemHeader
import id.otonota.nativeapp.ui.components.CouponCard
import id.otonota.nativeapp.ui.components.CouponEmptyHint
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoButtonStyle
import id.otonota.nativeapp.ui.components.OtoGlyph
import id.otonota.nativeapp.ui.components.OtoIconButton
import id.otonota.nativeapp.ui.components.OtoTextButton
import id.otonota.nativeapp.ui.components.SecondaryTopBar
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.Ground
import id.otonota.nativeapp.ui.theme.Ink
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoNotaTheme
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.StampRed
import id.otonota.nativeapp.ui.theme.otoShadow

@Composable
fun CashierPicksRoute(
    viewModel: CashierViewModel,
    onDone: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    CollectCashierErrors(viewModel = viewModel, snackbarHostState = snackbarHostState)

    CashierPicksScreen(
        state = state,
        actions = viewModel.toActions(),
        onDone = onDone,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun CashierPicksScreen(
    state: CashierUiState,
    actions: CashierActions,
    onDone: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val picksCount = state.cashierPicks.size
    Box(modifier = Modifier.fillMaxSize().background(Ground)) {
        Scaffold(
            containerColor = Ground,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                SecondaryTopBar(
                    title = stringResource(R.string.cashier_picks_manage_title),
                    onBack = onDone,
                )
            },
            bottomBar = {
                CashierPicksFooter(
                    onDone = onDone,
                    modifier = Modifier.navigationBarsPadding(),
                )
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                PicksToolsPanel(picksCount = picksCount)
                val ordered = state.orderedCatalogForPicks
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    if (ordered.isEmpty()) {
                        item {
                            CouponCard {
                                CouponEmptyHint(
                                    title = stringResource(R.string.catalog_empty_title),
                                    body = stringResource(R.string.catalog_empty_hint),
                                )
                            }
                        }
                    } else {
                        items(ordered, key = { it.id }) { item ->
                            val pickIndex = state.pickPositionOf(item.id)
                            CashierPickManageRow(
                                item = item,
                                pickIndex = pickIndex,
                                totalPicks = picksCount,
                                onTogglePin = { actions.onToggleCashierPick(item.id) },
                                onMoveUp = { actions.onMoveCashierPick(item.id, true) },
                                onMoveDown = { actions.onMoveCashierPick(item.id, false) },
                                onEdit = { actions.onOpenEditCatalogItem(item) },
                                onDelete = { actions.onRequestDeleteCatalogItem(item) },
                            )
                        }
                    }
                }
            }
        }

        CashierDialogs(state = state, actions = actions)
    }
}

@Composable
private fun PicksToolsPanel(picksCount: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .otoShadow(elevation = 2.dp)
            .background(Paper),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(
                    R.string.cashier_picks_counter,
                    picksCount,
                    DefaultCatalog.MAX_CASHIER_PICKS,
                ),
                style = OtoType.BodyStrong,
                color = Ink,
            )
            Text(
                text = stringResource(R.string.cashier_picks_helper),
                style = OtoType.Meta.copy(fontSize = 13.sp),
                color = InkMuted,
            )
        }
    }
}

@Composable
private fun CashierPickManageRow(
    item: CatalogItem,
    pickIndex: Int?,
    totalPicks: Int,
    onTogglePin: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val pinned = pickIndex != null
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .otoShadow(shape = shape, elevation = if (pinned) 4.dp else 1.dp)
            .clip(shape)
            .background(Paper, shape)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CatalogItemHeader(
            item = item,
            unitPrice = item.price,
            badgeText = pickIndex?.let {
                stringResource(R.string.cashier_picks_order_badge, it + 1)
            },
            badgeColor = BrandDeep,
            showCheckCircle = true,
            selected = pinned,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OtoButton(
                label = stringResource(if (pinned) R.string.cashier_picks_unpin else R.string.cashier_picks_pin),
                onClick = onTogglePin,
                style = OtoButtonStyle.Outlined,
                height = 48.dp,
                contentPadding = PaddingValues(horizontal = 12.dp),
            )
            if (pickIndex != null) {
                OtoIconButton(
                    glyph = OtoGlyph.ArrowUp,
                    contentDescription = stringResource(R.string.cashier_picks_move_up_desc, item.name),
                    onClick = onMoveUp,
                    size = 48.dp,
                    enabled = pickIndex > 0,
                )
                OtoIconButton(
                    glyph = OtoGlyph.ArrowDown,
                    contentDescription = stringResource(R.string.cashier_picks_move_down_desc, item.name),
                    onClick = onMoveDown,
                    size = 48.dp,
                    enabled = pickIndex < totalPicks - 1,
                )
            }
            Spacer(Modifier.weight(1f))
            OtoTextButton(
                label = stringResource(R.string.all_services_edit_action),
                onClick = onEdit,
                contentDescription = stringResource(R.string.all_services_edit_desc, item.name),
            )
            OtoIconButton(
                glyph = OtoGlyph.Trash,
                contentDescription = stringResource(R.string.catalog_delete_action_desc, item.name),
                onClick = onDelete,
                size = 48.dp,
                tint = StampRed,
            )
        }
    }
}

@Composable
private fun CashierPicksFooter(
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .otoShadow(elevation = 6.dp)
            .background(Paper),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(BrandDeep),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            OtoButton(
                label = stringResource(R.string.all_services_done),
                onClick = onDone,
                style = OtoButtonStyle.Stamp,
                height = 52.dp,
                modifier = Modifier.widthIn(min = 104.dp),
            )
        }
    }
}

@Preview(name = "Atur pilihan", showBackground = true, widthDp = 392, heightDp = 860)
@Composable
private fun CashierPicksPreview() {
    OtoNotaTheme {
        CashierPicksScreen(
            state = CashierUiState(
                catalog = SampleCatalog.items,
                cashierPickIds = DefaultCatalog.defaultCashierPickIds,
            ),
            actions = CashierActions(),
            onDone = {},
        )
    }
}
