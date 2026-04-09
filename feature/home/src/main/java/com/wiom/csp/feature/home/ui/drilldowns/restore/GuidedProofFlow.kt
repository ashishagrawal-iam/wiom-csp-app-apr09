package com.wiom.csp.feature.home.ui.drilldowns.restore

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * Guided Proof Flow — ONE step at a time, NOT a checklist.
 * Per Visual Spec Section 3.3:
 * 1. Device Event = auto, always running in background
 * 2. System Check = shown as ONE active action
 * 3. Customer Confirm = appears ONLY after System Check fails
 *
 * At ANY point: if Device Event passes -> Resolve enables immediately.
 */
@Composable
fun GuidedProofFlow(
    proofSteps: List<ProofStep>,
    onStepAction: (ProofStep) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Always show completed/pending steps
        proofSteps.forEach { step ->
            ProofStepResult(step = step)
            Spacer(Modifier.height(WiomSpacing.sm))

            // Show action button for the FIRST non-completed, non-automatic step
            // that has an action label — this is the ONE active step
            if (step.result == ProofResult.PENDING && !step.isAutomatic && step.actionLabelKey != null) {
                val isCurrentActiveStep = isActiveStep(step, proofSteps)
                if (isCurrentActiveStep) {
                    OutlinedButton(
                        onClick = { onStepAction(step) },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = WiomColors.brandPrimary,
                        ),
                        border = ButtonDefaults.outlinedButtonBorder(true),
                        shape = RoundedCornerShape(WiomRadius.cta),
                        modifier = Modifier.padding(vertical = WiomSpacing.xs),
                    ) {
                        Text(
                            text = "▶ ${WiomLabels.get(step.actionLabelKey)}",
                            style = WiomTextStyle.ctaSecondary,
                            color = WiomColors.brandPrimary,
                        )
                    }
                    Spacer(Modifier.height(WiomSpacing.sm))
                }
            }
        }
    }
}

/**
 * Determines if a step is the current active step.
 * A step is active if it's the first PENDING non-automatic step,
 * AND all preceding non-automatic steps have completed (PASS or FAIL).
 */
private fun isActiveStep(step: ProofStep, allSteps: List<ProofStep>): Boolean {
    val nonAutoSteps = allSteps.filter { !it.isAutomatic }
    val stepIndex = nonAutoSteps.indexOf(step)
    if (stepIndex < 0) return false

    // All preceding non-auto steps must be completed
    for (i in 0 until stepIndex) {
        if (nonAutoSteps[i].result == ProofResult.PENDING) return false
    }
    return step.result == ProofResult.PENDING
}
