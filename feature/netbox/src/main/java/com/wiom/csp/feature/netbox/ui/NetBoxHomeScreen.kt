package com.wiom.csp.feature.netbox.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.wiom.csp.core.common.composables.WiomBanner
import com.wiom.csp.core.common.composables.WiomToast
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomElevation
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.BannerData
import com.wiom.csp.core.model.BannerSeverity
import com.wiom.csp.feature.netbox.navigation.NetBoxRoutes
import com.wiom.csp.feature.netbox.ui.components.CarryFeeStrip
import com.wiom.csp.feature.netbox.ui.components.DeviceActionCard
import com.wiom.csp.feature.netbox.ui.components.NetBoxBottomSheet
import com.wiom.csp.feature.netbox.viewmodel.NetBoxViewModel

/**
 * Surface 1 — NetBox Home (Action Window).
 * Two channels: system (main flow cards) + user (header bottom sheet).
 * Summary bar + carry fee strip + max 10 action cards + overflow.
 */
@Composable
fun NetBoxHomeScreen(
    navController: NavController,
    viewModel: NetBoxViewModel = hiltViewModel(),
) {
    val uiState by viewModel.homeState.collectAsStateWithLifecycle()

    // Navigate back to HOME using the same drawer-style pattern.
    // Plain popBackStack fails because the drawer's popUpTo(saveState=true) removed HOME
    // from the active back stack. We must navigate forward to HOME with restoreState.
    val navigateHome: () -> Unit = {
        navController.navigate(com.wiom.csp.core.common.navigation.AppRoutes.HOME) {
            popUpTo(navController.graph.startDestinationId) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BackHandler { navigateHome() }

    NetBoxHomeContent(
        uiState = uiState,
        onBackClick = navigateHome,
        onMenuClick = { viewModel.toggleBottomSheet() },
        onCarryFeeClick = { navController.navigate(NetBoxRoutes.CARRY_FEE_DETAIL) },
        onCardClick = { deviceId -> navController.navigate(NetBoxRoutes.deviceDetail(deviceId)) },
        onReturnClick = { deviceId -> navController.navigate(NetBoxRoutes.returnFlow(deviceId)) },
        onOverflowClick = { navController.navigate(NetBoxRoutes.INVENTORY) },
        onOrderBannerClick = { navController.navigate(NetBoxRoutes.ORDER_DETAIL) },
        onDismissSheet = { viewModel.dismissBottomSheet() },
        onAcceptReturn = { navController.navigate(NetBoxRoutes.ACCEPT_RETURN) },
        onRequestNew = { navController.navigate(NetBoxRoutes.REQUEST_NEW) },
        onBatchSelect = { navController.navigate(NetBoxRoutes.BATCH_SELECT) },
        onViewInventory = { navController.navigate(NetBoxRoutes.INVENTORY) },
        onDismissToast = { viewModel.dismissToast() },
        onDebugClick = { navController.navigate(NetBoxRoutes.DEBUG) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetBoxHomeContent(
    uiState: NetBoxHomeUiState,
    onBackClick: () -> Unit = {},
    onMenuClick: () -> Unit,
    onCarryFeeClick: () -> Unit,
    onCardClick: (String) -> Unit,
    onReturnClick: (String) -> Unit,
    onOverflowClick: () -> Unit,
    onOrderBannerClick: () -> Unit,
    onDismissSheet: () -> Unit,
    onAcceptReturn: () -> Unit,
    onRequestNew: () -> Unit,
    onBatchSelect: () -> Unit,
    onViewInventory: () -> Unit,
    onDismissToast: () -> Unit,
    onDebugClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        containerColor = WiomColors.bgScreen,
        topBar = {
            TopAppBar(
                title = { Text(WiomLabels.get("menu.netbox"), style = WiomTextStyle.headerTitle, color = WiomColors.textInverse) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = WiomColors.textInverse,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WiomColors.brandSecondary),
                actions = {
                    // Debug entry — staging/debug builds
                    if (onDebugClick != null) {
                        IconButton(onClick = onDebugClick) {
                            Icon(
                                imageVector = Icons.Filled.BugReport,
                                contentDescription = "Debug",
                                tint = WiomColors.textInverse.copy(alpha = 0.7f),
                            )
                        }
                    }
                    // Header action entry: icon + label (§1.6)
                    HeaderActionEntry(onClick = onMenuClick)
                },
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        when (uiState) {
            is NetBoxHomeUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = WiomColors.brandPrimary)
                }
            }

            is NetBoxHomeUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(uiState.message, style = WiomTextStyle.body, color = WiomColors.textPrimary)
                }
            }

            is NetBoxHomeUiState.Success -> {
                Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(WiomElevation.interCardGap),
                    ) {
                        // 16dp top padding
                        item { Spacer(Modifier.height(WiomSpacing.lg)) }

                        // Order banner (if active order)
                        if (uiState.activeOrder != null) {
                            item {
                                WiomBanner(
                                    banner = BannerData(
                                        type = "order",
                                        severity = BannerSeverity.INFO,
                                        textHi = uiState.activeOrder.bannerTextHi,
                                        textEn = "",
                                        dismissible = false,
                                    ),
                                    modifier = Modifier.clickable(onClick = onOrderBannerClick),
                                )
                            }
                            item { Spacer(Modifier.height(WiomSpacing.md)) }
                        }

                        // Summary bar
                        item {
                            SummaryBar(
                                totalCount = uiState.totalDeviceCount,
                                dailyCarryFee = uiState.totalDailyCarryFee,
                                onCarryFeeClick = onCarryFeeClick,
                            )
                        }

                        // 12dp gap — NOTHING between summary and cards (Invariant 6)
                        item { Spacer(Modifier.height(WiomSpacing.md)) }

                        // Refreshing indicator (§8a.2)
                        if (uiState.isRefreshing) {
                            item {
                                Text(
                                    text = WiomLabels.get("device.refreshing"),
                                    style = WiomTextStyle.bodySmall,
                                    color = WiomColors.textHint,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = WiomSpacing.lg),
                                )
                            }
                        }

                        // Action window: max 10 cards (Invariant 2)
                        if (uiState.actionableDevices.isEmpty()) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    if (uiState.actionableCountTotal > 0) {
                                        // Server reports actionable devices but none have IDs yet (QA/data sync)
                                        Text(
                                            text = WiomLabels.format("device.actionable.count", mapOf("n" to uiState.actionableCountTotal)),
                                            style = WiomTextStyle.batchCount,
                                            color = WiomColors.textPrimary,
                                        )
                                        Text(
                                            text = WiomLabels.get("device.actionable.detailsPending"),
                                            style = WiomTextStyle.body,
                                            color = WiomColors.textSecondary,
                                        )
                                    } else {
                                        // Genuine zero-actionable state (§1.7)
                                        Text(
                                            text = WiomLabels.get("device.allClear"),
                                            style = WiomTextStyle.batchCount,
                                            color = WiomColors.textPrimary,
                                        )
                                        Text(
                                            text = WiomLabels.get("device.allClearSub"),
                                            style = WiomTextStyle.body,
                                            color = WiomColors.textSecondary,
                                        )
                                    }
                                }
                            }
                        } else {
                            val displayDevices = uiState.actionableDevices.take(10)
                            items(
                                items = displayDevices,
                                key = { it.id },
                            ) { device ->
                                DeviceActionCard(
                                    device = device,
                                    onCardClick = onCardClick,
                                    onReturnClick = onReturnClick,
                                )
                            }

                            // Overflow link (§1.5)
                            val overflow = uiState.actionableCountTotal - 10
                            if (overflow > 0) {
                                item {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(onClick = onOverflowClick)
                                            .padding(horizontal = WiomSpacing.lg, vertical = WiomSpacing.sm),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = WiomLabels.format("device.overflow", mapOf("n" to overflow)),
                                            style = WiomTextStyle.body,
                                            color = WiomColors.brandPrimary,
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.ChevronRight,
                                            contentDescription = null,
                                            tint = WiomColors.textHint,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // 16dp bottom padding
                        item { Spacer(Modifier.height(WiomSpacing.lg)) }
                    }

                    // Toast
                    if (uiState.toastMessage != null) {
                        WiomToast(
                            message = uiState.toastMessage,
                            onDismiss = onDismissToast,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }

                // Bottom sheet (§1.6)
                if (uiState.showBottomSheet) {
                    NetBoxBottomSheet(
                        deployedCount = uiState.deployedCount,
                        returnableCount = uiState.returnableCount,
                        isOwner = uiState.isOwner,
                        hasActiveOrder = uiState.hasActiveOrder,
                        onAcceptReturn = onAcceptReturn,
                        onRequestNew = onRequestNew,
                        onBatchSelect = onBatchSelect,
                        onViewInventory = onViewInventory,
                        onDismiss = onDismissSheet,
                    )
                }
            }
        }
    }
}

/** Summary bar — fleet count + carry fee strip (§1.3) */
@Composable
private fun SummaryBar(
    totalCount: Int,
    dailyCarryFee: String,
    onCarryFeeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = WiomSpacing.lg),
        color = WiomColors.bgSurface,
        shape = RoundedCornerShape(WiomRadius.card),
        border = androidx.compose.foundation.BorderStroke(1.dp, WiomColors.strokePrimary),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = WiomSpacing.md),
        ) {
            // Fleet count
            Text(
                text = WiomLabels.format("device.summary.total", mapOf("n" to totalCount)),
                style = WiomTextStyle.batchCount,
                color = WiomColors.textPrimary,
            )

            // Carry fee strip (only if > 0)
            if (dailyCarryFee != "0") {
                CarryFeeStrip(
                    dailyFee = dailyCarryFee,
                    onClick = onCarryFeeClick,
                )
            }
        }
    }
}

/**
 * Header action entry — icon (⋮) + label. §1.6.
 * Persistent in header, regardless of scroll. rgba(255,255,255,0.15) bg.
 */
@Composable
private fun HeaderActionEntry(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(32.dp)
            .background(
                WiomColors.textInverse.copy(alpha = 0.15f),
                RoundedCornerShape(8.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = WiomSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.MoreVert,
            contentDescription = null,
            tint = WiomColors.textOnBrand,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.size(WiomSpacing.xxs))
        Text(
            text = WiomLabels.get("netbox.more"),
            style = WiomTextStyle.bodySmall,
            color = WiomColors.textOnBrand,
        )
    }
}
