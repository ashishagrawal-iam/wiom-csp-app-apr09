package com.wiom.csp.feature.netbox.ui

import com.wiom.csp.core.model.netbox.BucketColorType
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.feature.netbox.navigation.NetBoxRoutes
import com.wiom.csp.feature.netbox.ui.components.CompactDeviceRow
import com.wiom.csp.feature.netbox.viewmodel.NetBoxViewModel

/**
 * Surface 1b — Inventory View.
 * Explore surface: distribution, search, filter. NOT execution.
 * Entry: bottom sheet "View all" or overflow link.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    navController: NavController,
    viewModel: NetBoxViewModel = hiltViewModel(),
) {
    val uiState by viewModel.inventoryState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = WiomColors.bgScreen,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = WiomLabels.get("inventory.title"),
                        style = WiomTextStyle.headerTitle,
                        color = WiomColors.textPrimary,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = WiomLabels.get("device.carryFee.detailBack"),
                            tint = WiomColors.textPrimary,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = WiomColors.bgSurface),
            )
        },
    ) { paddingValues ->
        when (val state = uiState) {
            is InventoryUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = WiomColors.brandPrimary)
                }
            }

            is InventoryUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                ) {
                    // Distribution card (§1b.2)
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = WiomSpacing.lg, vertical = WiomSpacing.md),
                            color = WiomColors.bgSurface,
                            shape = RoundedCornerShape(WiomRadius.card),
                            border = androidx.compose.foundation.BorderStroke(1.dp, WiomColors.strokePrimary),
                        ) {
                            Column(modifier = Modifier.padding(WiomSpacing.md)) {
                                state.buckets.forEach { bucket ->
                                    val bucketColor = when (bucket.colorType) {
                                        BucketColorType.POSITIVE -> WiomColors.statePositive
                                        BucketColorType.WARNING -> WiomColors.stateWarning
                                        BucketColorType.INFO -> WiomColors.stateInfo
                                        BucketColorType.SECONDARY -> WiomColors.textSecondary
                                        BucketColorType.NEGATIVE -> WiomColors.stateNegative
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.filterInventory(bucket.filterKey) }
                                            .padding(vertical = WiomSpacing.xs),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = WiomLabels.get(bucket.labelKey),
                                            style = WiomTextStyle.body,
                                            color = WiomColors.textPrimary,
                                        )
                                        Text(
                                            text = bucket.count.toString(),
                                            style = WiomTextStyle.cardIdentity,
                                            color = bucketColor,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Filter pills (§1b.3)
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = WiomSpacing.lg, vertical = WiomSpacing.sm),
                            horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm),
                        ) {
                            FilterChip(
                                selected = state.activeFilter == null,
                                onClick = { viewModel.filterInventory(null) },
                                label = { Text(WiomLabels.get("inventory.filter.all")) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = WiomColors.brandPrimary,
                                    selectedLabelColor = WiomColors.textOnBrand,
                                    containerColor = WiomColors.bgSecondary,
                                    labelColor = WiomColors.textPrimary,
                                ),
                            )
                            state.buckets.forEach { bucket ->
                                FilterChip(
                                    selected = state.activeFilter == bucket.filterKey,
                                    onClick = { viewModel.filterInventory(bucket.filterKey) },
                                    label = { Text(WiomLabels.get(bucket.labelKey)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = WiomColors.brandPrimary,
                                        selectedLabelColor = WiomColors.textOnBrand,
                                        containerColor = WiomColors.bgSecondary,
                                        labelColor = WiomColors.textPrimary,
                                    ),
                                )
                            }
                        }
                    }

                    // Search (§1b.4)
                    item {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = { viewModel.searchInventory(it) },
                            placeholder = {
                                Text(
                                    text = WiomLabels.get("inventory.search"),
                                    style = WiomTextStyle.body,
                                    color = WiomColors.textHint,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = WiomColors.textHint,
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = WiomSpacing.lg, vertical = WiomSpacing.sm),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = WiomColors.brandPrimary,
                                unfocusedBorderColor = WiomColors.strokePrimary,
                                cursorColor = WiomColors.brandPrimary,
                                focusedContainerColor = WiomColors.inputFieldBg,
                                unfocusedContainerColor = WiomColors.inputFieldBg,
                            ),
                            shape = RoundedCornerShape(WiomRadius.card),
                            singleLine = true,
                        )
                    }

                    // Compact device rows (§1b.5)
                    items(
                        items = state.filteredDevices,
                        key = { it.id },
                    ) { device ->
                        CompactDeviceRow(
                            device = device,
                            onClick = { navController.navigate(NetBoxRoutes.deviceDetail(it)) },
                        )
                        Divider(
                            color = WiomColors.strokePrimary,
                            thickness = 1.dp,
                            modifier = Modifier.padding(horizontal = WiomSpacing.lg),
                        )
                    }
                }
            }
        }
    }
}
