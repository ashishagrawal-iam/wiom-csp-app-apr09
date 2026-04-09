package com.wiom.csp.feature.home.ui.drilldowns.install

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomComponent
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * Slot Proposal Sheet — ACTION_SHEET (Section 4.1).
 * 2 date/time slots. Submit = implicit acceptance.
 * Validation: different days, not past, within P74.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlotProposalSheet(
    onDismiss: () -> Unit,
    onSubmit: (slot1Date: String, slot1Time: String, slot2Date: String, slot2Time: String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var slot1Date by remember { mutableStateOf("") }
    var slot1Time by remember { mutableStateOf("") }
    var slot2Date by remember { mutableStateOf("") }
    var slot2Time by remember { mutableStateOf("") }

    val isValid = slot1Date.isNotEmpty() && slot1Time.isNotEmpty()
        && slot2Date.isNotEmpty() && slot2Time.isNotEmpty()
        && slot1Date != slot2Date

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
                text = WiomLabels.get("slots.title"),
                style = WiomTextStyle.batchCount,
                color = WiomColors.textPrimary,
            )

            Spacer(Modifier.height(WiomSpacing.lg))

            // Slot 1
            Text(
                text = WiomLabels.get("slots.slot1"),
                style = WiomTextStyle.cardIdentity,
                color = WiomColors.textPrimary,
            )
            Spacer(Modifier.height(WiomSpacing.sm))
            DatePickerTrigger(
                selectedDate = slot1Date,
                placeholder = WiomLabels.get("slots.date_placeholder"),
                onClick = { slot1Date = "Sat, 12 Apr" }, // Mock: server sends localized date
            )
            Spacer(Modifier.height(WiomSpacing.sm))
            TimeRangePicker(
                selectedRange = slot1Time,
                placeholder = WiomLabels.get("slots.time_placeholder"),
                onClick = { slot1Time = "3-5 PM" },
            )

            Spacer(Modifier.height(WiomSpacing.lg))

            // Slot 2
            Text(
                text = WiomLabels.get("slots.slot2"),
                style = WiomTextStyle.cardIdentity,
                color = WiomColors.textPrimary,
            )
            Spacer(Modifier.height(WiomSpacing.sm))
            DatePickerTrigger(
                selectedDate = slot2Date,
                placeholder = WiomLabels.get("slots.date_placeholder"),
                onClick = { slot2Date = "Sun, 13 Apr" }, // Mock: server sends localized date
            )
            Spacer(Modifier.height(WiomSpacing.sm))
            TimeRangePicker(
                selectedRange = slot2Time,
                placeholder = WiomLabels.get("slots.time_placeholder"),
                onClick = { slot2Time = "10-12 PM" },
            )

            Spacer(Modifier.height(WiomSpacing.lg))

            // Submit CTA — disabled until valid
            Button(
                onClick = { onSubmit(slot1Date, slot1Time, slot2Date, slot2Time) },
                enabled = isValid,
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
                    text = WiomLabels.get("cta.submit_slots"),
                    style = WiomTextStyle.cta,
                )
            }

            Spacer(Modifier.height(WiomSpacing.lg))
        }
    }
}
