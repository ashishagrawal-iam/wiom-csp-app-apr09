package com.wiom.csp.feature.home.ui.drilldowns.install

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomComponent
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * Exit Reason Sheet — ACTION_SHEET (Section 4.2).
 * 4 radio options. No free text. REQUIRES_ONLINE.
 * Confirm required before submission.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExitReasonSheet(
    onDismiss: () -> Unit,
    onConfirm: (ExitReason) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedReason by remember { mutableStateOf<ExitReason?>(null) }

    val reasons = listOf(
        ExitReason.LOCATION_UNREACHABLE to "exit.LOCATION_UNREACHABLE",
        ExitReason.CAPACITY_FULL to "exit.CAPACITY_FULL",
        ExitReason.CUSTOMER_CANCELLED to "exit.CUSTOMER_CANCELLED",
        ExitReason.TECHNICIAN_UNAVAILABLE to "exit.TECHNICIAN_UNAVAILABLE",
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WiomColors.dialogBg,
        shape = RoundedCornerShape(topStart = WiomRadius.dialog, topEnd = WiomRadius.dialog),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WiomSpacing.lg, vertical = WiomSpacing.md),
        ) {
            // Title
            Text(
                text = WiomLabels.get("exit.title"),
                style = WiomTextStyle.batchCount,
                color = WiomColors.textPrimary,
            )

            Spacer(Modifier.height(WiomSpacing.lg))

            // 4 radio options
            reasons.forEach { (reason, labelKey) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { selectedReason = reason },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = selectedReason == reason,
                        onClick = { selectedReason = reason },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = WiomColors.brandPrimary,
                        ),
                    )
                    Spacer(Modifier.width(WiomSpacing.sm))
                    Text(
                        text = WiomLabels.get(labelKey),
                        style = WiomTextStyle.body,
                        color = WiomColors.textPrimary,
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Confirm CTA — disabled until selected
            Button(
                onClick = { selectedReason?.let { onConfirm(it) } },
                enabled = selectedReason != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WiomColors.brandPrimary,
                    contentColor = WiomColors.textOnBrand,
                    disabledContainerColor = WiomColors.bgDisabled,
                    disabledContentColor = WiomColors.textHint,
                ),
                shape = RoundedCornerShape(WiomRadius.cta),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(WiomComponent.ctaHeight),
            ) {
                Text(
                    text = WiomLabels.get("cta.confirm_exit"),
                    style = WiomTextStyle.cta,
                )
            }

            Spacer(Modifier.height(WiomSpacing.lg))
        }
    }
}
