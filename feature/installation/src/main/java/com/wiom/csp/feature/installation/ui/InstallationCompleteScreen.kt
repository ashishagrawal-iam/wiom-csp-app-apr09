package com.wiom.csp.feature.installation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.wiom.csp.core.common.theme.WiomColors
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Step 9 (final) of the installation flow — Installation Complete / Thank You screen.
 *
 * Mirrors Flutter [ThanksForTheRating]:
 *  - Celebratory screen shown immediately after the rating is submitted.
 *  - Auto-navigates back to home (via [onComplete]) after a 2-second delay.
 *  - No AppBar; no back navigation — the agent cannot return to the rating step.
 *
 * In the Flutter app this used a Lottie thumbs-up animation.
 * Placeholder uses a Material icon in a coloured circle.
 */
@Composable
fun InstallationCompleteScreen(
    onComplete: () -> Unit,
) {
    // Auto-dismiss after 2 seconds — mirrors Flutter's Future.delayed(2s).
    LaunchedEffect(Unit) {
        delay(2_000)
        onComplete()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(horizontal = 32.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .background(WiomColors.statePositive, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.ThumbUp,
                    contentDescription = "Installation complete",
                    modifier = Modifier.size(72.dp),
                    tint = Color.White,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Thank You! 🎉",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Text(
                text = "For rating your experience",
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
