package com.wiom.csp.core.common.composables

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import kotlinx.coroutines.delay

@Composable
fun WiomToast(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (message != null) {
        LaunchedEffect(message) {
            delay(2000)
            onDismiss()
        }
    }
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = WiomSpacing.lg, vertical = WiomSpacing.sm)
                .background(WiomColors.bgSecondary, RoundedCornerShape(8.dp))
                .padding(WiomSpacing.md),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = message ?: "",
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
        }
    }
}
