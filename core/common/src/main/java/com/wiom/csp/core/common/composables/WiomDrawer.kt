package com.wiom.csp.core.common.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomComponent
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle

data class DrawerItem(
    val icon: ImageVector,
    val labelHi: String,
    val labelEn: String,
    val enabled: Boolean = true,
    val route: String? = null,
)

@Composable
fun WiomDrawerContent(
    cspName: String,
    cspId: String,
    roleLabel: String,
    onItemClick: (DrawerItem) -> Unit,
) {
    val group1 = listOf(
        DrawerItem(Icons.Filled.AccountBalanceWallet, "वॉलेट", "Wallet", enabled = true, route = "wallet_graph"),
        DrawerItem(Icons.Filled.Group, "मेरी टीम", "My team", enabled = true, route = "myteam_graph"),
//        DrawerItem(Icons.Filled.AccountBalanceWallet, "वॉलेट", "Wallet", enabled = true, route = "wallet_home"),
//        DrawerItem(Icons.Filled.Group, "मेरी टीम", "My team", enabled = false),
    )
    val group2 = listOf(
        DrawerItem(Icons.Filled.Router, "नेटबॉक्स", "NetBox", enabled = true, route = "netbox_graph"),
        DrawerItem(Icons.Filled.Shield, "सेवा स्तर", "SLA details", enabled = true, route = "sla_graph"),
    )
    val group3 = listOf(
        DrawerItem(Icons.Filled.Person, "सेटिंग्स", "Settings", enabled = true, route = "settings_graph"),
        DrawerItem(Icons.Filled.Policy, "नियम व शर्तें", "Policies", enabled = true, route = "policies_graph"),
    )
    val support = DrawerItem(Icons.AutoMirrored.Filled.HelpOutline, "मदद", "Support", enabled = true, route = "support_graph")

    Column(
        modifier = Modifier
            .width(WiomComponent.drawerWidth)
            .fillMaxHeight()
            .background(WiomColors.bgSurface),
    ) {
        // Drawer header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(WiomColors.brandSecondary)
                .padding(WiomSpacing.lg),
        ) {
            Text(
                text = cspName,
                style = WiomTextStyle.headerTitle,
                color = WiomColors.textInverse,
            )
            Text(
                text = "$cspId · $roleLabel",
                color = WiomColors.textInverse.copy(alpha = 0.6f),
                fontSize = 12.sp,
            )
        }

        // Groups
        DrawerGroup(group1, onItemClick)
        DrawerDivider()
        DrawerGroup(group2, onItemClick)
        DrawerDivider()
        DrawerGroup(group3, onItemClick)

        Spacer(Modifier.weight(1f))

        // Fixed bottom support
        DrawerDivider()
        Box(modifier = Modifier.padding(bottom = WiomSpacing.sm)) {
            DrawerRow(support, onItemClick)
        }
    }
}

@Composable
private fun DrawerGroup(items: List<DrawerItem>, onItemClick: (DrawerItem) -> Unit) {
    for (item in items) {
        DrawerRow(item, onItemClick)
    }
}

@Composable
private fun DrawerRow(item: DrawerItem, onItemClick: (DrawerItem) -> Unit) {
    val alpha = if (item.enabled) 1f else 0.4f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(WiomComponent.drawerRowHeight)
            .clickable(enabled = item.enabled) { onItemClick(item) }
            .padding(horizontal = WiomSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = WiomColors.textPrimary.copy(alpha = alpha),
            modifier = Modifier.size(WiomComponent.drawerIconSize),
        )
        Column(
            modifier = Modifier.padding(start = WiomSpacing.md),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(WiomSpacing.xxs),
        ) {
            Text(
                text = item.labelHi,
                style = WiomTextStyle.menuItem.copy(lineHeight = 22.sp),
                color = WiomColors.textPrimary.copy(alpha = alpha),
            )
            Text(
                text = item.labelEn,
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textSecondary.copy(alpha = alpha),
            )
        }
    }
}

@Composable
private fun DrawerDivider() {
    Divider(
        color = WiomColors.strokePrimary,
        thickness = 1.dp,
        modifier = Modifier.padding(vertical = WiomSpacing.sm),
    )
}
