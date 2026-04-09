package com.wiom.csp.feature.home.ui.drilldowns.restore

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * Proof step result rendering per Visual Spec Section 3.5.
 * PASS = checkmark, state.positive
 * FAIL = cross, state.negative
 * PENDING = spinner/dots, text.hint
 */
@Composable
fun ProofStepResult(
    step: ProofStep,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (step.result) {
            ProofResult.PASS -> {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = WiomColors.statePositive,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(WiomSpacing.xs))
                Text(
                    text = "${WiomLabels.get(step.labelKey)}: ${WiomLabels.get("proof.pass")}",
                    style = WiomTextStyle.body,
                    color = WiomColors.statePositive,
                )
            }
            ProofResult.FAIL -> {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = null,
                    tint = WiomColors.stateNegative,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(WiomSpacing.xs))
                Text(
                    text = "${WiomLabels.get(step.labelKey)}: ${WiomLabels.get("proof.fail")}",
                    style = WiomTextStyle.body,
                    color = WiomColors.stateNegative,
                )
            }
            ProofResult.PENDING -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    color = WiomColors.textHint,
                    strokeWidth = 2.dp,
                )
                Spacer(Modifier.width(WiomSpacing.xs))
                Text(
                    text = "${WiomLabels.get(step.labelKey)}: ${WiomLabels.get("proof.pending")}",
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textHint,
                )
            }
        }
    }
}
