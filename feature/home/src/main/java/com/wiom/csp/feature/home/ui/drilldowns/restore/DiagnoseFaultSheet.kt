package com.wiom.csp.feature.home.ui.drilldowns.restore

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomComponent
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * Diagnose Router Fault Sheet — ACTION_SHEET (Section 4.2).
 * Device ID + fault code (radio). Both required.
 * System verifies independently. Within P_SR_RECLASS_WINDOW only.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnoseFaultSheet(
    onDismiss: () -> Unit,
    onSubmit: (deviceId: String, faultCode: FaultCode) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var deviceId by remember { mutableStateOf("") }
    var selectedFault by remember { mutableStateOf<FaultCode?>(null) }

    val faultOptions = listOf(
        FaultCode.DEVICE_MALFUNCTION to "fault.DEVICE_MALFUNCTION",
        FaultCode.POWER_FAILURE to "fault.POWER_FAILURE",
        FaultCode.PHYSICAL_DAMAGE to "fault.PHYSICAL_DAMAGE",
        FaultCode.FIRMWARE_ISSUE to "fault.FIRMWARE_ISSUE",
    )

    val isValid = deviceId.isNotEmpty() && selectedFault != null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WiomColors.dialogBg,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WiomSpacing.lg, vertical = WiomSpacing.md),
        ) {
            // Title — Flutter style 24sp bold
            Text(
                text = WiomLabels.get("diagnose.title"),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = WiomColors.textPrimary,
            )

            Spacer(Modifier.height(WiomSpacing.lg))

            // Device ID input (simplified — mock sets a default)
            Text(
                text = "Device:",
                style = WiomTextStyle.cardIdentity,
                color = WiomColors.textPrimary,
            )
            Spacer(Modifier.height(WiomSpacing.sm))
            // Simplified device ID trigger — in production this would be a picker/scanner
            androidx.compose.material3.OutlinedTextField(
                value = deviceId,
                onValueChange = { deviceId = it },
                placeholder = { Text(com.wiom.csp.core.common.labels.WiomLabels.get("diagnose.device_placeholder"), color = WiomColors.textHint) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            Spacer(Modifier.height(WiomSpacing.lg))

            // Fault code radio options
            faultOptions.forEach { (fault, labelKey) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { selectedFault = fault },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = selectedFault == fault,
                        onClick = { selectedFault = fault },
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

            Spacer(Modifier.height(WiomSpacing.sm))

            // System verify note
            Text(
                text = WiomLabels.get("diagnose.system_will_verify"),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textSecondary,
            )

            Spacer(Modifier.height(WiomSpacing.lg))

            // Submit CTA — disabled until both filled
            Button(
                onClick = { selectedFault?.let { onSubmit(deviceId, it) } },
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
                    text = WiomLabels.get("cta.submit_diagnosis"),
                    style = WiomTextStyle.cta,
                )
            }

            Spacer(Modifier.height(WiomSpacing.lg))
        }
    }
}
