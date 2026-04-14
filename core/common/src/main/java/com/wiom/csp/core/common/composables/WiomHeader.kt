package com.wiom.csp.core.common.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomComponent
import com.wiom.csp.core.common.theme.WiomTextStyle

@Composable
fun WiomHeader(
    cspName: String,
    roleLabel: String,
    unreadCount: Int = 0,
    onMenuClick: () -> Unit,
    onBellClick: () -> Unit = {},
    onDebugClick: (() -> Unit)? = null,
    menuA11yLabel: String = "मेनू खोलें",
    bellA11yLabel: String = "सूचनाएं",
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(WiomComponent.headerHeight)
            .background(WiomColors.brandSecondary),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Hamburger
        Icon(
            imageVector = Icons.Filled.Menu,
            contentDescription = null,
            tint = WiomColors.textInverse,
            modifier = Modifier
                .padding(start = WiomComponent.headerIconMargin)
                .size(24.dp)
                .clip(CircleShape)
                .clickable(onClick = onMenuClick)
                .semantics { contentDescription = menuA11yLabel },
        )

        // CSP Name + Role
        Text(
            text = cspName,
            style = WiomTextStyle.headerTitle,
            color = WiomColors.textInverse,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(start = 12.dp)
                .widthIn(max = WiomComponent.headerNameMaxWidth),
        )
        if (roleLabel.isNotEmpty()) {
            Text(
                text = " · $roleLabel",
                color = WiomColors.textInverse.copy(alpha = 0.6f),
                fontSize = 12.sp,
                maxLines = 1,
            )
        }

        Spacer(Modifier.weight(1f))

        // Debug icon (staging/debug builds only — wired via onDebugClick)
        if (onDebugClick != null) {
            Icon(
                imageVector = Icons.Filled.BugReport,
                contentDescription = "Debug",
                tint = WiomColors.textInverse.copy(alpha = 0.7f),
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onDebugClick),
            )
        }

        // Bell
        Box(
            modifier = Modifier
                .padding(end = WiomComponent.headerIconMargin)
                .size(24.dp)
                .clip(CircleShape)
                .clickable(onClick = onBellClick)
                .semantics { contentDescription = bellA11yLabel },
        ) {
            Icon(
                imageVector = Icons.Filled.Notifications,
                contentDescription = null,
                tint = WiomColors.textInverse,
                modifier = Modifier.size(24.dp),
            )
            if (unreadCount > 0) {
                val badgeText = if (unreadCount > 9) "9+" else unreadCount.toString()
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(WiomComponent.badgeSize)
                        .background(WiomColors.stateNegative, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeText,
                        color = WiomColors.textInverse,
                        fontSize = 10.sp,
                        lineHeight = 10.sp,
                    )
                }
            }
        }
    }
}
