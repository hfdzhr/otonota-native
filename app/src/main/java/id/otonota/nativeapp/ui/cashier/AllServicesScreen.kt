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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.otonota.nativeapp.R
import id.otonota.nativeapp.domain.CartLine
import id.otonota.nativeapp.domain.SampleCatalog
import id.otonota.nativeapp.store.DefaultCatalog
import id.otonota.nativeapp.ui.components.CatalogListRow
import id.otonota.nativeapp.ui.components.CouponCard
import id.otonota.nativeapp.ui.components.CouponEmptyHint
import id.otonota.nativeapp.ui.components.OtoActionStripButton
import id.otonota.nativeapp.ui.components.OtoButton
import id.otonota.nativeapp.ui.components.OtoButtonStyle
import id.otonota.nativeapp.ui.components.OtoGlyph
import id.otonota.nativeapp.ui.components.OtoIconButton
import id.otonota.nativeapp.ui.components.OtoTextButton
import id.otonota.nativeapp.ui.components.OtoTextField
import id.otonota.nativeapp.ui.components.SecondaryTopBar
import id.otonota.nativeapp.ui.theme.BrandDeep
import id.otonota.nativeapp.ui.theme.Carbon
import id.otonota.nativeapp.ui.theme.Ground
import id.otonota.nativeapp.ui.theme.InkMuted
import id.otonota.nativeapp.ui.theme.OtoNotaTheme
import id.otonota.nativeapp.ui.theme.OtoType
import id.otonota.nativeapp.ui.theme.Paper
import id.otonota.nativeapp.ui.theme.SupportWash
import id.otonota.nativeapp.ui.theme.otoShadow
import id.otonota.nativeapp.util.Rupiah

@Composable
fun AllServicesRoute(
    viewModel: CashierViewModel,
    onDone: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    CollectCashierErrors(viewModel = viewModel, snackbarHostState = snackbarHostState)

    val finish: () -> Unit = {
        if (state.isManagingCatalog) {
            viewModel.toggleManageCatalog()
        }
        if (state.catalogSearchQuery.isNotEmpty()) {
            viewModel.updateCatalogSearchQuery("")
        }
        onDone()
    }

    AllServicesScreen(
        state = state,
        actions = viewModel.toActions(),
        onDone = finish,
        snackbarHostState = snackbarHostState,
    )
}

@Composable
fun AllServicesScreen(
    state: CashierUiState,
    actions: CashierActions,
    onDone: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Box(modifier = Modifier.fillMaxSize().background(Ground)) {
        Scaffold(
            containerColor = Ground,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                SecondaryTopBar(
                    title = stringResource(R.string.cashier_all_services),
                    onBack = onDone,
                    trailing = {
                        if (state.catalog.isNotEmpty() || state.isManagingCatalog) {
                            OtoTextButton(
                                label = stringResource(
                                    if (state.isManagingCatalog) {
                                        R.string.all_services_manage_done
                                    } else {
                                        R.string.all_services_manage
                                    },
                                ),
                                onClick = actions.onToggleManageCatalog,
                            )
                        }
                    },
                )
            },
            bottomBar = {
                AllServicesFooter(
                    itemCount = state.itemCount,
                    total = state.total,
                    onDone = onDone,
                    modifier = Modifier
                        .imePadding()
                        .navigationBarsPadding(),
                )
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                AllServicesTools(
                    searchQuery = state.catalogSearchQuery,
                    onSearchChange = actions.onCatalogSearchChange,
                    onCreateEntry = { actions.onOpenAddCatalogItem(state.catalogSearchQuery) },
                )
                val visible = state.filteredCatalog
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    if (visible.isEmpty()) {
                        item {
                            CouponCard {
                                CouponEmptyHint(
                                    title = stringResource(
                                        if (state.catalog.isEmpty()) {
                                            R.string.catalog_empty_title
                                        } else {
                                            R.string.all_services_empty_search_title
                                        },
                                    ),
                                    body = stringResource(
                                        if (state.catalog.isEmpty()) {
                                            R.string.catalog_empty_hint
                                        } else {
                                            R.string.all_services_empty_search_hint
                                        },
                                    ),
                                )
                            }
                        }
                    } else {
                        items(visible, key = { it.id }) { item ->
                            val line = state.lineOf(item.id)
                            CatalogListRow(
                                item = item,
                                quantity = line?.quantity ?: 0,
                                unitPrice = line?.unitPrice ?: item.price,
                                isManaging = state.isManagingCatalog,
                                onAdd = { actions.onAddItem(item) },
                                onIncrement = { actions.onIncrement(item.id) },
                                onDecrement = { actions.onDecrement(item.id) },
                                onEditPrice = { actions.onOpenLinePriceEditor(item.id) },
                                onEditCatalogItem = { actions.onOpenEditCatalogItem(item) },
                                onDeleteCatalogItem = { actions.onRequestDeleteCatalogItem(item) },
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
private fun AllServicesTools(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onCreateEntry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .otoShadow(elevation = 2.dp)
            .background(Paper),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OtoTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                label = stringResource(R.string.all_services_search_label),
                placeholder = stringResource(R.string.all_services_search_hint),
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Search,
                trailing = if (searchQuery.isNotEmpty()) {
                    {
                        OtoIconButton(
                            glyph = OtoGlyph.Close,
                            contentDescription = stringResource(R.string.all_services_search_clear),
                            onClick = { onSearchChange("") },
                            size = 48.dp,
                            tint = InkMuted,
                            background = Paper,
                            elevation = 0.dp,
                        )
                    }
                } else {
                    null
                },
            )
            OtoActionStripButton(
                label = stringResource(R.string.all_services_create_entry),
                glyph = OtoGlyph.Plus,
                onClick = onCreateEntry,
                background = SupportWash,
                elevation = 1.dp,
            )
        }
    }
}

@Composable
private fun AllServicesFooter(
    itemCount: Int,
    total: Long,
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.all_services_selected_summary, itemCount),
                    style = OtoType.Meta.copy(fontSize = 12.sp),
                    color = InkMuted,
                )
                Text(
                    text = Rupiah.format(total),
                    style = OtoType.Amount.copy(
                        fontSize = TextUnit.Unspecified,
                        lineHeight = TextUnit.Unspecified,
                    ),
                    color = Carbon,
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = 16.sp,
                        maxFontSize = 22.sp,
                        stepSize = 1.sp,
                    ),
                )
            }
            Spacer(Modifier.width(10.dp))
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

@Preview(name = "Semua layanan", showBackground = true, widthDp = 392, heightDp = 860)
@Composable
private fun AllServicesPreview() {
    val catalog = SampleCatalog.items
    OtoNotaTheme {
        AllServicesScreen(
            state = CashierUiState(
                catalog = catalog,
                cashierPickIds = DefaultCatalog.defaultCashierPickIds,
                lines = listOf(CartLine(catalog[0], 2), CartLine(catalog[5], 1)),
            ),
            actions = CashierActions(),
            onDone = {},
        )
    }
}
