package com.wiom.csp.feature.policies.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wiom.csp.core.common.composables.ModuleHeader
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomTextStyle

@Composable
fun PoliciesHomeScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            ModuleHeader(title = WiomLabels.get("policies.title"), onBackClick = onBack)
        },
        containerColor = WiomColors.bgScreen,
    ) { paddingValues ->
        Box(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = WiomLabels.get("policies.comingSoon"),
                style = WiomTextStyle.body,
                color = WiomColors.textSecondary,
            )
        }
    }
}
