package com.wiom.csp.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wiom.csp.core.common.composables.AssuranceStrip
import com.wiom.csp.core.common.composables.BatchBlockCard
import com.wiom.csp.core.common.composables.EmptyNoTasks
import com.wiom.csp.core.common.composables.IncidentBlockCard
import com.wiom.csp.core.common.composables.ShimmerLoading
import com.wiom.csp.core.common.composables.TaskCard
import com.wiom.csp.core.common.composables.WiomBanner
import com.wiom.csp.core.common.composables.WiomDrawerContent
import com.wiom.csp.core.common.composables.WiomHeader
import com.wiom.csp.core.common.composables.WiomToast
import com.wiom.csp.core.common.composables.EmptyError
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomElevation
import com.wiom.csp.core.model.AssuranceChipData
import com.wiom.csp.feature.home.mock.MockDrilldownData
import com.wiom.csp.feature.home.viewmodel.HomeViewModel
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedChip by viewModel.selectedChip.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    when (val state = uiState) {
        is HomeUiState.Loading -> ShimmerLoading()
        is HomeUiState.Error -> EmptyError(onRetry = viewModel::onRetry)
        is HomeUiState.Success -> {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet {
                        WiomDrawerContent(
                            cspName = state.cspName,
                            cspId = state.cspId,
                            roleLabel = state.roleLabel,
                            onItemClick = { /* Connected in later phases */ },
                        )
                    }
                },
            ) {
                Scaffold(
                    containerColor = WiomColors.bgScreen,
                ) { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Fixed: Header (never scrolls)
                            WiomHeader(
                                cspName = state.cspName,
                                roleLabel = state.roleLabel,
                                unreadCount = 3,
                                onMenuClick = {
                                    scope.launch { drawerState.open() }
                                },
                            )

                            // Fixed: Assurance Strip — sticky above feed (§1)
                            AssuranceStrip(
                                chips = state.chips,
                                onChipClick = { chip -> viewModel.onChipClick(chip) },
                            )

                            // Scrollable: Banner + Task feed
                            Box(modifier = Modifier.weight(1f)) {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(WiomColors.bgScreen),
                                ) {
                                    // Banner (max 1)
                                    if (state.banner != null && state.showBanner) {
                                        item {
                                            WiomBanner(
                                                banner = state.banner,
                                                onDismiss = viewModel::onDismissBanner,
                                            )
                                        }
                                    }

                                    // Task feed — server-ordered: individual, batch, incident
                                    val hasFeedContent = state.tasks.isNotEmpty() ||
                                        state.batches.isNotEmpty() || state.incidents.isNotEmpty()

                                    if (!hasFeedContent) {
                                        item { EmptyNoTasks() }
                                    } else {
                                        // Individual task cards (§3)
                                        items(
                                            items = state.tasks,
                                            key = { it.id },
                                        ) { card ->
                                            Spacer(Modifier.height(WiomElevation.interCardGap))
                                            TaskCard(
                                                card = card,
                                                onCtaClick = viewModel::onCtaClick,
                                                onCardBodyClick = viewModel::onCardBodyClick,
                                            )
                                        }

                                        // Batch block cards (§4)
                                        items(
                                            items = state.batches,
                                            key = { it.id },
                                        ) { batch ->
                                            Spacer(Modifier.height(WiomElevation.interCardGap))
                                            BatchBlockCard(
                                                batch = batch,
                                                onItemCtaClick = { /* Connected in later phases */ },
                                            )
                                        }

                                        // Incident block cards (§5)
                                        items(
                                            items = state.incidents,
                                            key = { it.id },
                                        ) { incident ->
                                            Spacer(Modifier.height(WiomElevation.interCardGap))
                                            IncidentBlockCard(
                                                incident = incident,
                                                onCtaClick = { /* Connected in later phases */ },
                                            )
                                        }

                                        item {
                                            Spacer(Modifier.height(WiomElevation.interCardGap))
                                        }
                                    }
                                }

                                // Toast overlay — respects navigation bar
                                WiomToast(
                                    message = state.toastMessage,
                                    onDismiss = viewModel::onDismissToast,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .windowInsetsPadding(WindowInsets.navigationBars),
                                )
                            }
                        }
                    }
                }
            // Chip drilldowns — shown as bottom sheet when chip is tapped
            val chip = selectedChip
            if (chip != null) {
                when (chip.id) {
                    "connections" -> ConnectionsDrilldown(
                        groups = MockDrilldownData.connectionGroups,
                        activeCount = 45,
                        totalCount = 51,
                        onDismiss = viewModel::onDismissDrilldown,
                    )
                    "earnings" -> EarningsDrilldown(
                        data = MockDrilldownData.earningsData,
                        onDismiss = viewModel::onDismissDrilldown,
                    )
                    "quality" -> QualityDrilldown(
                        data = MockDrilldownData.qualityData,
                        onDismiss = viewModel::onDismissDrilldown,
                    )
                    "exposure" -> ExposureDrilldown(
                        data = MockDrilldownData.exposureData,
                        onDismiss = viewModel::onDismissDrilldown,
                    )
                }
            }
            }
        }
    }
}
