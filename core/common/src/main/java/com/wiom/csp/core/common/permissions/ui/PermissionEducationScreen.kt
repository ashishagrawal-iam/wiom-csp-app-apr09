package com.wiom.csp.core.common.permissions.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.permissions.PermissionType
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * Full-screen education UI shown when a permission is permanently denied.
 * Explains step-by-step how to enable the permission from Settings,
 * with a CTA to open the app's Settings page.
 */
@Composable
fun PermissionEducationScreen(
    permissionType: PermissionType,
    onOpenSettings: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WiomColors.bgScreen),
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WiomColors.brandSecondary)
                .padding(horizontal = WiomSpacing.sm, vertical = WiomSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = WiomColors.textInverse,
                )
            }
            Text(
                text = WiomLabels.get("permission.education.header"),
                style = WiomTextStyle.headerTitle,
                color = WiomColors.textInverse,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WiomSpacing.lg)
                .padding(top = WiomSpacing.lg * 2, bottom = WiomSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Permission icon
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(WiomColors.brandTint, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = iconForType(permissionType),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = WiomColors.brandPrimary,
                )
            }

            Spacer(modifier = Modifier.height(WiomSpacing.lg))

            Text(
                text = titleForType(permissionType),
                style = WiomTextStyle.headerTitle,
                color = WiomColors.textPrimary,
            )

            Spacer(modifier = Modifier.height(WiomSpacing.sm))

            Text(
                text = descriptionForType(permissionType),
                style = WiomTextStyle.body,
                color = WiomColors.textSecondary,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(WiomSpacing.lg * 2))

            // Step-by-step instructions
            val steps = stepsForType(permissionType)
            steps.forEachIndexed { index, step ->
                StepRow(stepNumber = index + 1, text = step)
                if (index < steps.lastIndex) {
                    Spacer(modifier = Modifier.height(WiomSpacing.md))
                }
            }

            Spacer(modifier = Modifier.height(WiomSpacing.lg * 3))

            // Open Settings CTA
            Button(
                onClick = onOpenSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(WiomSpacing.lg * 3 + WiomSpacing.sm),
                shape = RoundedCornerShape(WiomRadius.cta),
                colors = ButtonDefaults.buttonColors(
                    containerColor = WiomColors.brandPrimary,
                    contentColor = WiomColors.textInverse,
                ),
            ) {
                Text(
                    text = WiomLabels.get("permission.open_settings"),
                    style = WiomTextStyle.cta,
                )
            }

            Spacer(modifier = Modifier.height(WiomSpacing.lg))
        }
    }
}

@Composable
private fun StepRow(stepNumber: Int, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(WiomColors.brandPrimary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "$stepNumber",
                color = WiomColors.textInverse,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.width(WiomSpacing.md))
        Text(
            text = text,
            style = WiomTextStyle.body,
            color = WiomColors.textPrimary,
            modifier = Modifier.weight(1f),
        )
    }
}

private fun iconForType(type: PermissionType): ImageVector = when (type) {
    PermissionType.NOTIFICATION -> Icons.Filled.Notifications
    PermissionType.LOCATION -> Icons.Filled.LocationOn
    PermissionType.BATTERY_OPTIMIZATION -> Icons.Filled.BatteryChargingFull
    PermissionType.DISPLAY_OVER_OTHER_APP -> Icons.Filled.Layers
    PermissionType.XIAOMI_PERMISSIONS -> Icons.Filled.PhoneAndroid
}

private fun stepsForType(type: PermissionType): List<String> = when (type) {
    PermissionType.NOTIFICATION -> listOf(
        WiomLabels.get("permission.notification.step1"),
        WiomLabels.get("permission.notification.step2"),
        WiomLabels.get("permission.notification.step3"),
    )
    PermissionType.LOCATION -> listOf(
        WiomLabels.get("permission.location.step1"),
        WiomLabels.get("permission.location.step2"),
        WiomLabels.get("permission.location.step3"),
    )
    PermissionType.BATTERY_OPTIMIZATION -> listOf(
        WiomLabels.get("permission.battery.step1"),
        WiomLabels.get("permission.battery.step2"),
        WiomLabels.get("permission.battery.step3"),
    )
    PermissionType.DISPLAY_OVER_OTHER_APP -> listOf(
        WiomLabels.get("permission.overlay.step1"),
        WiomLabels.get("permission.overlay.step2"),
        WiomLabels.get("permission.overlay.step3"),
    )
    PermissionType.XIAOMI_PERMISSIONS -> listOf(
        WiomLabels.get("permission.xiaomi.step1"),
        WiomLabels.get("permission.xiaomi.step2"),
        WiomLabels.get("permission.xiaomi.step3"),
    )
}
