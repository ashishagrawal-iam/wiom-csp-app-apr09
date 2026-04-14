package com.wiom.csp.core.common.permissions.ui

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.permissions.PermissionType
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * Bottom sheet shown when a permission is denied (not permanently).
 * Explains why the permission is needed and offers a "Try Again" button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionRetryBottomSheet(
    permissionType: PermissionType,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WiomColors.dialogBg,
        shape = RoundedCornerShape(
            topStart = WiomRadius.dialog,
            topEnd = WiomRadius.dialog,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WiomSpacing.lg)
                .padding(bottom = WiomSpacing.lg * 2),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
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
            )

            Spacer(modifier = Modifier.height(WiomSpacing.lg * 2))

            Button(
                onClick = onRetry,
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
                    text = WiomLabels.get("permission.retry"),
                    style = WiomTextStyle.cta,
                )
            }
        }
    }
}

internal fun titleForType(type: PermissionType): String = when (type) {
    PermissionType.NOTIFICATION -> WiomLabels.get("permission.notification.title")
    PermissionType.LOCATION -> WiomLabels.get("permission.location.title")
    PermissionType.BATTERY_OPTIMIZATION -> WiomLabels.get("permission.battery.title")
    PermissionType.DISPLAY_OVER_OTHER_APP -> WiomLabels.get("permission.overlay.title")
    PermissionType.XIAOMI_PERMISSIONS -> WiomLabels.get("permission.xiaomi.title")
}

internal fun descriptionForType(type: PermissionType): String = when (type) {
    PermissionType.NOTIFICATION -> WiomLabels.get("permission.notification.desc")
    PermissionType.LOCATION -> WiomLabels.get("permission.location.desc")
    PermissionType.BATTERY_OPTIMIZATION -> WiomLabels.get("permission.battery.desc")
    PermissionType.DISPLAY_OVER_OTHER_APP -> WiomLabels.get("permission.overlay.desc")
    PermissionType.XIAOMI_PERMISSIONS -> WiomLabels.get("permission.xiaomi.desc")
}
