package com.wiom.csp.core.common.composables

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomTextStyle

/**
 * §2.1.2 — Drawer Module Header.
 * 48dp, brand.secondary bg, back arrow + title. Consistent with Home header (§2.1).
 * Used by Wallet, NetBox, and all drawer module sub-screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModuleHeader(
    title: String,
    onBackClick: () -> Unit,
    actions: @Composable (RowScope.() -> Unit) = {},
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = WiomTextStyle.headerTitle,
                color = WiomColors.textInverse,
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = WiomColors.textInverse,
                )
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = WiomColors.brandSecondary,
        ),
    )
}
