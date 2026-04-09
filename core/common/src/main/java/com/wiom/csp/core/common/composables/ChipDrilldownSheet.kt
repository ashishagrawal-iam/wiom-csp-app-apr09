package com.wiom.csp.core.common.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomComponent
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * §4 — ChipDrilldownSheet. ~85% height bottom sheet.
 * Shared container for all 4 chip drilldowns.
 * Zero CTAs — read-only everywhere.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChipDrilldownSheet(
    headerIcon: @Composable () -> Unit,
    headerLabel: String,
    headerState: String? = null,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WiomColors.bgSurface,
        shape = RoundedCornerShape(topStart = WiomRadius.dialog, topEnd = WiomRadius.dialog),
        dragHandle = {
            // Custom drag handle per spec: 36dp × 4dp, stroke.secondary, centered, 12dp from top
            Box(
                modifier = Modifier
                    .padding(top = WiomComponent.dragHandleTopMargin, bottom = WiomSpacing.sm)
                    .width(WiomComponent.dragHandleWidth)
                    .height(WiomComponent.dragHandleHeight)
                    .background(WiomColors.strokeSecondary, RoundedCornerShape(2.dp)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(horizontal = WiomSpacing.lg),
        ) {
            // Header: icon (20dp) + label + state word
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = WiomSpacing.md),
            ) {
                Box(modifier = Modifier.size(20.dp)) {
                    headerIcon()
                }
                Spacer(Modifier.width(WiomSpacing.sm))
                Text(
                    text = headerLabel,
                    style = WiomTextStyle.batchCount,
                    color = WiomColors.textPrimary,
                )
                if (!headerState.isNullOrEmpty()) {
                    Text(
                        text = " — $headerState",
                        style = WiomTextStyle.cardIdentity,
                        color = WiomColors.textSecondary,
                    )
                }
            }

            // Scrollable content — fills remaining space
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                content()
            }
        }
    }
}
