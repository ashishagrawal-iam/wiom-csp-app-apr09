package com.wiom.csp.core.common.composables

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.theme.WiomColors

/** §2.9 — StateIcon: shape carries meaning without color alone. */
@Composable
fun StateIcon(
    stateType: String,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    val (icon, color) = when (stateType) {
        "COMPLIANT" -> Icons.Filled.Check to WiomColors.statePositive
        "AT_RISK" -> Icons.Filled.Warning to WiomColors.stateWarning
        "NON_COMPLIANT" -> Icons.Filled.Close to WiomColors.stateNegative
        "RECOVERY" -> Icons.Filled.ArrowUpward to WiomColors.stateInfo
        else -> Icons.Filled.Check to WiomColors.textHint
    }
    Icon(
        imageVector = icon,
        contentDescription = stateType,
        tint = color,
        modifier = modifier.then(Modifier.size(size)),
    )
}
