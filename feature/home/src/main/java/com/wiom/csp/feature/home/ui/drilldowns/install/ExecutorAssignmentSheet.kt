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
 * Executor Assignment Sheet — ACTION_SHEET (Section 4.3).
 * Self pre-selected. Team from roster. 48dp rows.
 * No technicians -> skip sheet -> auto-assign self.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExecutorAssignmentSheet(
    executors: List<ExecutorData>,
    onDismiss: () -> Unit,
    onAssign: (ExecutorData) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Pre-select self
    val selfExecutor = executors.firstOrNull { it.isSelf }
    var selected by remember { mutableStateOf(selfExecutor ?: executors.firstOrNull()) }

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
                text = WiomLabels.get("executor.title"),
                style = WiomTextStyle.batchCount,
                color = WiomColors.textPrimary,
            )

            Spacer(Modifier.height(WiomSpacing.lg))

            // Executor list — 48dp rows
            executors.forEach { executor ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { selected = executor },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = selected == executor,
                        onClick = { selected = executor },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = WiomColors.brandPrimary,
                        ),
                    )
                    Spacer(Modifier.width(WiomSpacing.sm))
                    Text(
                        text = if (executor.isSelf) {
                            "${executor.name} (${WiomLabels.get("executor.self")})"
                        } else {
                            executor.name
                        },
                        style = WiomTextStyle.body,
                        color = WiomColors.textPrimary,
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // Assign CTA — always enabled
            Button(
                onClick = { selected?.let { onAssign(it) } },
                colors = ButtonDefaults.buttonColors(
                    containerColor = WiomColors.brandPrimary,
                    contentColor = WiomColors.textOnBrand,
                ),
                shape = RoundedCornerShape(WiomRadius.cta),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(WiomComponent.ctaHeight),
            ) {
                // IMPORTANT: cta.assign = "चुनें" (the confirm button inside this sheet).
                // Do NOT use cta.assign on task card/drilldown — that should use
                // cta.assign_executor ("व्यक्ति चुनें"). Per Install Visual Spec v1.5 §10.
                // ENG-09 context.
                Text(
                    text = WiomLabels.get("cta.assign"),
                    style = WiomTextStyle.cta,
                )
            }

            Spacer(Modifier.height(WiomSpacing.lg))
        }
    }
}
