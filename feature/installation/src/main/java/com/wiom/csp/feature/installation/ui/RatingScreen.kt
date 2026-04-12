package com.wiom.csp.feature.installation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import com.wiom.csp.core.common.theme.WiomColors
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wiom.csp.feature.installation.viewmodel.InstallationViewModel

/**
 * Step 8 of the installation flow — Customer Rating (agent rates experience).
 *
 * Mirrors Flutter [InstallationRatingView]:
 *  - 5-star rating widget; tapping a star sets the rating.
 *  - "Go to Home" CTA is disabled until at least 1 star is selected.
 *  - On submit emits [InstallationEvent.NavigateToInstallationComplete].
 *
 * "Skip" in the AppBar submits 5 stars silently to unblock the agent.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatingScreen(
    viewModel: InstallationViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isLoading = uiState.isSubmitting

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Installation — Step 9 of 9", fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        viewModel.skipStep(InstallationEvent.NavigateToInstallationComplete)
                    }) { Text("Skip") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
            )
        },
        bottomBar = {
            if (uiState.rating > 0) {
                Button(
                    onClick = { viewModel.submitRating() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                        .height(54.dp),
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 3.dp,
                            color = Color.White,
                        )
                    } else {
                        Text(
                            text = "Go to Home",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Rate the Experience",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "How was the customer's overall installation experience?",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "⭐ = Poor  ·  ⭐⭐⭐⭐⭐ = Excellent",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(40.dp))

            // 5-star row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(5) { index ->
                    val starNumber = index + 1
                    IconButton(
                        onClick = { viewModel.updateRating(starNumber) },
                        modifier = Modifier.size(56.dp),
                        enabled = !isLoading,
                    ) {
                        Icon(
                            imageVector = if (starNumber <= uiState.rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = "$starNumber star",
                            modifier = Modifier.size(48.dp),
                            tint = if (starNumber <= uiState.rating) WiomColors.brandPrimary else MaterialTheme.colorScheme.outline,
                        )
                    }
                }
            }

            if (uiState.rating > 0) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = ratingLabel(uiState.rating),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

private fun ratingLabel(stars: Int): String = when (stars) {
    1    -> "Poor"
    2    -> "Below average"
    3    -> "Average"
    4    -> "Good"
    5    -> "Excellent!"
    else -> ""
}
