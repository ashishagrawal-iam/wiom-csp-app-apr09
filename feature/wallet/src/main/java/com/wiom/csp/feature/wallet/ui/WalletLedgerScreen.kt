package com.wiom.csp.feature.wallet.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.wiom.csp.core.common.composables.ModuleHeader
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.feature.wallet.ui.components.ShimmerCard
import com.wiom.csp.feature.wallet.ui.components.TransactionDivider
import com.wiom.csp.feature.wallet.ui.components.TransactionRow
import com.wiom.csp.feature.wallet.ui.components.WalletSecondaryCta
import com.wiom.csp.feature.wallet.viewmodel.LedgerUiState
import com.wiom.csp.feature.wallet.viewmodel.WalletViewModel

@Composable
fun WalletLedgerScreen(
    navController: NavController,
    viewModel: WalletViewModel = hiltViewModel(),
) {
    val ledgerState by viewModel.ledgerState.collectAsStateWithLifecycle()
    val currentFilter by viewModel.ledgerFilter.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadLedger()
    }

    Scaffold(
        topBar = {
            ModuleHeader(
                title = WiomLabels.get("ledger.screen.title"),
                onBackClick = { navController.popBackStack() },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(WiomColors.bgScreen),
        ) {
            // Filter chips row
            val filters = listOf("all" to "ledger.filter.all", "credit" to "ledger.filter.credit", "debit" to "ledger.filter.debit", "withdraw" to "ledger.filter.withdraw")

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = WiomSpacing.lg, vertical = WiomSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm),
            ) {
                items(filters) { (value, key) ->
                    FilterChip(
                        selected = currentFilter == value,
                        onClick = { viewModel.setLedgerFilter(value) },
                        label = {
                            Text(
                                text = WiomLabels.get(key),
                                style = WiomTextStyle.chipLabel,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WiomColors.brandPrimary,
                            selectedLabelColor = WiomColors.textOnBrand,
                            containerColor = WiomColors.bgSurface,
                            labelColor = WiomColors.textPrimary,
                        ),
                        shape = RoundedCornerShape(WiomRadius.chip),
                    )
                }
            }

            when (val state = ledgerState) {
                is LedgerUiState.Loading -> {
                    Column(modifier = Modifier.padding(WiomSpacing.lg)) {
                        repeat(5) {
                            ShimmerCard()
                            Spacer(Modifier.height(WiomSpacing.sm))
                        }
                    }
                }

                is LedgerUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(WiomSpacing.lg),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(Modifier.height(48.dp))
                        Text(
                            text = WiomLabels.get("error.screen.title"),
                            style = WiomTextStyle.cardIdentity,
                            color = WiomColors.textPrimary,
                        )
                        Spacer(Modifier.height(WiomSpacing.lg))
                        WalletSecondaryCta(
                            text = WiomLabels.get("error.cta.retry"),
                            onClick = { viewModel.loadLedger() },
                        )
                    }
                }

                is LedgerUiState.Empty -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(WiomSpacing.lg),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = WiomLabels.get("ledger.empty.none"),
                            style = WiomTextStyle.body,
                            color = WiomColors.textSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                is LedgerUiState.Loaded -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = WiomSpacing.lg),
                    ) {
                        var lastDateGroup: String? = null

                        items(state.data.entries, key = { it.id }) { entry ->
                            // Date group header
                            val dateGroup = entry.dateGroupLabel
                            if (dateGroup != null && dateGroup != lastDateGroup) {
                                lastDateGroup = dateGroup
                                Text(
                                    text = dateGroup,
                                    style = WiomTextStyle.body.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                                    color = WiomColors.textPrimary,
                                    modifier = Modifier.padding(top = WiomSpacing.md, bottom = WiomSpacing.sm),
                                )
                            }

                            TransactionRow(
                                entry = entry,
                                onTap = { viewModel.toggleLedgerEntryExpansion(entry.id) },
                            )
                            TransactionDivider()
                        }

                        // Pagination
                        if (state.data.hasMore) {
                            item {
                                if (state.loadingMore) {
                                    Text(
                                        text = WiomLabels.get("ledger.loading.more"),
                                        style = WiomTextStyle.bodySmall,
                                        color = WiomColors.textSecondary,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(WiomSpacing.lg),
                                        textAlign = TextAlign.Center,
                                    )
                                } else {
                                    WalletSecondaryCta(
                                        text = WiomLabels.get("ledger.cta.viewAll"),
                                        onClick = { viewModel.loadMoreLedger() },
                                        modifier = Modifier.padding(vertical = WiomSpacing.lg),
                                    )
                                }
                            }
                        }

                        item { Spacer(Modifier.height(WiomSpacing.lg)) }
                    }
                }
            }
        }
    }
}
