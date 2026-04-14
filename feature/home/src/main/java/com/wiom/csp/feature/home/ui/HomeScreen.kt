package com.wiom.csp.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material3.Text
import com.wiom.csp.core.common.composables.EmptyNoTasks
import com.wiom.csp.core.common.composables.ShimmerLoading
import com.wiom.csp.core.common.composables.WiomBanner
import com.wiom.csp.core.common.composables.WiomDrawerContent
import com.wiom.csp.core.common.composables.WiomHeader
import com.wiom.csp.core.common.composables.WiomToast
import com.wiom.csp.core.common.composables.EmptyError
import com.wiom.csp.feature.home.ui.feed.BatchBlockCard
import com.wiom.csp.feature.home.ui.feed.IncidentBlockCard
import com.wiom.csp.feature.home.ui.feed.TaskCard
import com.wiom.csp.feature.home.ui.strip.AssuranceStrip
import com.wiom.csp.feature.home.ui.strip.drilldowns.ConnectionsDrilldown
import com.wiom.csp.feature.home.ui.strip.drilldowns.EarningsDrilldown
import com.wiom.csp.feature.home.ui.strip.drilldowns.ExposureDrilldown
import com.wiom.csp.feature.home.ui.strip.drilldowns.QualityDrilldown
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomElevation
import com.wiom.csp.core.model.AssuranceChipData
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.feature.home.viewmodel.HomeViewModel
import kotlinx.coroutines.launch

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: androidx.navigation.NavController? = null,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val selectedChip by viewModel.selectedChip.collectAsStateWithLifecycle()
    val selectedTask by viewModel.selectedTask.collectAsStateWithLifecycle()
    val actionSheetTask by viewModel.actionSheetTask.collectAsStateWithLifecycle()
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
                            onItemClick = { item ->
                                scope.launch { drawerState.close() }
                                val route = item.route
                                if (route != null && navController != null) {
                                    // ENG-12 fix: Material 3 standard drawer navigation pattern.
                                    // Without these options, pressing back from a drawer module
                                    // (wallet/netbox) closes the app instead of returning to home.
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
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
                                onDebugClick = {
                                    navController?.navigate(com.wiom.csp.core.common.navigation.AppRoutes.HOME_DEBUG)
                                },
                            )

                            // Fixed: Assurance Strip — sticky above feed (§1)
                            AssuranceStrip(
                                chips = state.chips,
                                onChipClick = { chip -> viewModel.onChipClick(chip) },
                                onDebugClick = {
                                    navController?.navigate(com.wiom.csp.core.common.navigation.AppRoutes.ASSURANCE_DEBUG)
                                },
                            )

                            // Scrollable: Banner + Task feed with pull-to-refresh
                            androidx.compose.material3.pulltorefresh.PullToRefreshBox(
                                isRefreshing = isRefreshing,
                                onRefresh = viewModel::onPullToRefresh,
                                modifier = Modifier.weight(1f),
                            ) {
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
                                        // Individual task cards — server-ordered, generic renderer [SC INV-HF-03, INV-HF-04]
                                        items(
                                            items = state.tasks,
                                            key = { it.id },
                                        ) { card ->
                                            Spacer(Modifier.height(WiomElevation.interCardGap))
                                            TaskCard(
                                                card = card,
                                                onCardBodyClick = viewModel::onCardBodyClick,
                                                onAutoDismiss = { task -> viewModel.onCardAutoDismiss(task.id) },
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
                                                onItemCtaClick = { item ->
                                                    if (item.ctaAction == "COLLECT_RECHARGE") {
                                                        navController?.navigate(com.wiom.csp.core.common.navigation.AppRoutes.RECHARGE_GRAPH)
                                                    }
                                                },
                                                onCardClick = { clickedBatch ->
                                                    if (clickedBatch.batchType == "RECHARGE") {
                                                        navController?.navigate(com.wiom.csp.core.common.navigation.AppRoutes.RECHARGE_GRAPH)
                                                    }
                                                },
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
                            }

                        }

                        // Toast overlay — floats at bottom of screen, above nav bar
                        WiomToast(
                            message = state.toastMessage,
                            onDismiss = viewModel::onDismissToast,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .windowInsetsPadding(WindowInsets.navigationBars),
                        )
                    }
                }
            // Chip drilldowns — shown as bottom sheet when chip is tapped
            val chip = selectedChip
            if (chip != null) {
                when (chip.id) {
                    "connections" -> ConnectionsDrilldown(
                        groups = state.connectionGroups,
                        activeCount = 45,
                        totalCount = 51,
                        onDismiss = viewModel::onDismissDrilldown,
                        onConnectionRowClick = { row -> viewModel.onConnectionRowClick(row) },
                    )
                    "earnings" -> if (state.earningsData != null) EarningsDrilldown(
                        data = state.earningsData!!,
                        onDismiss = viewModel::onDismissDrilldown,
                        onCrossLinkToQuality = { viewModel.onCrossLinkToChip("quality") },
                    )
                    "quality" -> if (state.qualityData != null) QualityDrilldown(
                        data = state.qualityData!!,
                        onDismiss = viewModel::onDismissDrilldown,
                    )
                    "exposure" -> if (state.exposureData != null) ExposureDrilldown(
                        data = state.exposureData!!,
                        onDismiss = viewModel::onDismissDrilldown,
                        onCrossLinkToQuality = { viewModel.onCrossLinkToChip("quality") },
                    )
                }
            }

            // Task drilldowns — navigate to full screen (§2.11: action drilldown = full screen)
            val task = selectedTask
            if (task != null && navController != null) {
                androidx.compose.runtime.LaunchedEffect(task.id) {
                    navController.navigate(
                        com.wiom.csp.core.common.navigation.AppRoutes.taskDrilldown(task.id, task.taskType, task.currentState)
                    )
                }
            }

            // Action sheets — opened when CTA with ACTION_SHEET mode is tapped
            val sheetTask = actionSheetTask
            if (sheetTask != null) {
                ActionSheetRouter(
                    taskDetail = sheetTask,
                    installExecutors = state.installExecutors,
                    onDismiss = viewModel::onDismissActionSheet,
                    onSlotSubmitted = { viewModel.onSlotSubmitted(sheetTask.id) },
                    onExecutorAssigned = { name, isSelf -> viewModel.onExecutorAssigned(sheetTask.id, name, isSelf) },
                )
            }
            }
        }
    }
}

@Composable
private fun ActionSheetRouter(
    taskDetail: TaskDetail,
    installExecutors: List<com.wiom.csp.core.model.ExecutorInfo> = emptyList(),
    onDismiss: () -> Unit,
    onSlotSubmitted: () -> Unit = {},
    onExecutorAssigned: (String, Boolean) -> Unit = { _, _ -> },  // executorName, isSelf
) {
    when {
        // Install: Slot Proposal — AWAITING_SLOT_PROPOSAL, NEEDS_RESCHEDULING (spec §4.1)
        taskDetail.taskType == "INSTALL" && taskDetail.currentState in listOf("AWAITING_SLOT_PROPOSAL", "NEEDS_RESCHEDULING") -> {
            com.wiom.csp.feature.home.ui.drilldowns.install.SlotProposalSheet(
                onDismiss = onDismiss,
                onSubmit = { _, _, _, _ -> onSlotSubmitted() },
            )
        }
        // Install: Executor Assignment — SLOT_CONFIRMED (spec §4.3)
        taskDetail.taskType == "INSTALL" && taskDetail.currentState == "SLOT_CONFIRMED" -> {
            com.wiom.csp.feature.home.ui.drilldowns.install.ExecutorAssignmentSheet(
                executors = installExecutors.map { com.wiom.csp.feature.home.ui.drilldowns.install.ExecutorData(it.id, it.name, it.isSelf) },
                onDismiss = onDismiss,
                onAssign = { executor -> onExecutorAssigned(executor.name, executor.isSelf) },
            )
        }
        // Fallback — dismiss (no matching sheet)
        else -> {
            androidx.compose.runtime.LaunchedEffect(Unit) { onDismiss() }
        }
    }
}
