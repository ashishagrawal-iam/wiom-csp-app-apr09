package com.wiom.csp.feature.netbox.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AssignmentReturn
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomComponent
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.feature.netbox.ui.SheetIconType

/**
 * NetBox bottom sheet — parallel access channel (§1.6).
 * 4 items max. Accept return elevated as primary. Icon + label + subtitle per row.
 * Matches PhonePe/GPay action sheet muscle memory.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetBoxBottomSheet(
    deployedCount: Int,
    returnableCount: Int,
    isOwner: Boolean,
    hasActiveOrder: Boolean,
    onAcceptReturn: () -> Unit,
    onRequestNew: () -> Unit,
    onBatchSelect: () -> Unit,
    onViewInventory: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WiomColors.bgSurface,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = WiomComponent.dragHandleTopMargin)
                    .size(WiomComponent.dragHandleWidth, WiomComponent.dragHandleHeight)
                    .background(
                        WiomColors.strokeSecondary,
                        RoundedCornerShape(WiomComponent.dragHandleHeight / 2),
                    ),
            )
        },
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = WiomSpacing.lg),
        ) {
            // PRIMARY block: Accept return (elevated — §1.6)
            if (deployedCount > 0) {
                SheetRow(
                    labelKey = "device.nav.acceptReturn",
                    subtitleKey = "sheet.acceptSub",
                    iconType = SheetIconType.ACCEPT_RETURN,
                    isPrimary = true,
                    onClick = {
                        onDismiss()
                        onAcceptReturn()
                    },
                )
                Divider(color = WiomColors.strokePrimary, thickness = 1.dp)
            }

            // SECONDARY block
            // Request new (if owner && no active order)
            if (isOwner && !hasActiveOrder) {
                SheetRow(
                    labelKey = "device.action.requestNew",
                    subtitleKey = "sheet.requestSub",
                    iconType = SheetIconType.REQUEST_NEW,
                    onClick = {
                        onDismiss()
                        onRequestNew()
                    },
                )
            }

            // Batch return (if returnable >= 2)
            if (returnableCount >= 2) {
                SheetRow(
                    labelKey = "device.action.batchSelect",
                    subtitleKey = "sheet.batchSub",
                    iconType = SheetIconType.BATCH_SELECT,
                    onClick = {
                        onDismiss()
                        onBatchSelect()
                    },
                )
            }

            // View all NetBox (always visible)
            SheetRow(
                labelKey = "device.nav.inventory",
                subtitleKey = "sheet.inventorySub",
                iconType = SheetIconType.INVENTORY,
                onClick = {
                    onDismiss()
                    onViewInventory()
                },
            )
        }
    }
}

/**
 * Single bottom sheet row — icon container + label + subtitle + chevron.
 * Primary rows: 72dp, tinted bg. Secondary rows: 64dp.
 */
@Composable
private fun SheetRow(
    labelKey: String,
    subtitleKey: String,
    iconType: SheetIconType,
    isPrimary: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rowHeight = if (isPrimary) 72.dp else 64.dp
    val iconContainerSize = if (isPrimary) 44.dp else 40.dp
    val rowBg = if (isPrimary) WiomColors.bgInfo.copy(alpha = 0.1f) else WiomColors.bgSurface

    val (iconBg, iconColor, icon) = when (iconType) {
        SheetIconType.ACCEPT_RETURN -> Triple(WiomColors.bgInfo, WiomColors.stateInfo, Icons.Filled.AssignmentReturn)
        SheetIconType.REQUEST_NEW -> Triple(WiomColors.bgPositive, WiomColors.statePositive, Icons.Filled.Add)
        SheetIconType.BATCH_SELECT -> Triple(WiomColors.brandTint, WiomColors.brandPrimary, Icons.Filled.Checklist)
        SheetIconType.INVENTORY -> Triple(WiomColors.bgSecondary, WiomColors.textSecondary, Icons.Filled.ViewList)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(rowHeight)
            .background(rowBg)
            .clickable(onClick = onClick)
            .padding(horizontal = WiomSpacing.xl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Icon container
        Box(
            modifier = Modifier
                .size(iconContainerSize)
                .background(iconBg, RoundedCornerShape(WiomRadius.card)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp),
            )
        }

        Spacer(Modifier.width(WiomSpacing.md))

        // Label + subtitle
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = WiomLabels.get(labelKey),
                style = WiomTextStyle.body.copy(fontWeight = androidx.compose.ui.text.font.FontWeight(500)),
                color = WiomColors.textPrimary,
            )
            Text(
                text = WiomLabels.get(subtitleKey),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textSecondary,
            )
        }

        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = WiomColors.textHint,
            modifier = Modifier.size(16.dp),
        )
    }
}
