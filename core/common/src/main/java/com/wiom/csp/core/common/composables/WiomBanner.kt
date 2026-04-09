package com.wiom.csp.core.common.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomComponent
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.BannerData
import com.wiom.csp.core.model.BannerSeverity

@Composable
fun WiomBanner(
    banner: BannerData,
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val (bg, textColor, iconColor, icon) = when (banner.severity) {
        BannerSeverity.WARNING -> BannerStyle(WiomColors.bgWarning, WiomColors.stateWarning, WiomColors.stateWarning, Icons.Filled.Warning)
        BannerSeverity.INFO -> BannerStyle(WiomColors.bgInfo, WiomColors.stateInfo, WiomColors.stateInfo, Icons.Filled.Info)
        BannerSeverity.CRITICAL -> BannerStyle(WiomColors.bgNegative, WiomColors.stateNegative, WiomColors.stateNegative, Icons.Filled.Error)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = WiomComponent.bannerHorizontalMargin, vertical = WiomComponent.bannerTopMargin)
            .heightIn(min = WiomComponent.bannerMinHeight)
            .background(bg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Left accent stripe
        Box(
            modifier = Modifier
                .width(WiomComponent.bannerAccentWidth)
                .height(WiomComponent.bannerMinHeight)
                .background(iconColor),
        )

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier
                .padding(start = WiomSpacing.sm)
                .size(WiomComponent.bannerIconSize),
        )

        Text(
            text = banner.textHi,
            style = WiomTextStyle.bannerText,
            color = textColor,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = WiomSpacing.sm),
        )

        if (banner.dismissible) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Dismiss",
                tint = textColor,
                modifier = Modifier
                    .size(WiomComponent.bannerDismissSize)
                    .padding(end = WiomSpacing.sm)
                    .clickable(onClick = onDismiss),
            )
        }
    }
}

private data class BannerStyle(
    val bg: Color,
    val textColor: Color,
    val iconColor: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)
