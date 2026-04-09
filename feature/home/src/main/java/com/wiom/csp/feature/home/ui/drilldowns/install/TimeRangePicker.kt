package com.wiom.csp.feature.home.ui.drilldowns.install

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * Time range picker trigger for Slot Proposal Sheet.
 * Shows selected range or placeholder. Tap opens time range picker.
 */
@Composable
fun TimeRangePicker(
    selectedRange: String,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(WiomRadius.card),
        color = WiomColors.inputFieldBg,
        border = BorderStroke(1.dp, WiomColors.inputFieldBorder),
    ) {
        Row(
            modifier = Modifier.padding(WiomSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = WiomColors.textSecondary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(WiomSpacing.sm))
            Text(
                text = selectedRange.ifEmpty { placeholder },
                style = WiomTextStyle.body,
                color = if (selectedRange.isEmpty()) WiomColors.textHint else WiomColors.textPrimary,
            )
        }
    }
}
