package com.wiom.csp.core.common.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val WiomLightColorScheme = lightColorScheme(
    primary = WiomColors.brandPrimary,
    onPrimary = WiomColors.textOnBrand,
    secondary = WiomColors.brandSecondary,
    onSecondary = WiomColors.textInverse,
    background = WiomColors.bgScreen,
    onBackground = WiomColors.textPrimary,
    surface = WiomColors.bgSurface,
    onSurface = WiomColors.textPrimary,
    error = WiomColors.stateNegative,
    onError = WiomColors.textInverse,
    outline = WiomColors.strokePrimary,
)

@Composable
fun WiomCspTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WiomLightColorScheme,
        content = content,
    )
}
