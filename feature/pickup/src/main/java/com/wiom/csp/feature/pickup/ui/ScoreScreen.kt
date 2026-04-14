package com.wiom.csp.feature.pickup.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.*
import com.wiom.csp.feature.pickup.viewmodel.PickupViewModel

@Composable
fun ScoreScreen(
    viewModel: PickupViewModel,
    onComplete: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(WiomComponent.headerHeight)
                    .padding(horizontal = WiomSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onComplete) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = WiomColors.textPrimary)
                }
                Spacer(Modifier.width(WiomSpacing.sm))
                Text(
                    text = WiomLabels.get(if (state.isSuccess) "pickup.score.successTitle" else "pickup.score.failureTitle"),
                    style = WiomTextStyle.batchCount,
                    color = WiomColors.textPrimary,
                )
            }
        },
        bottomBar = {
            Surface(
                shadowElevation = 8.dp,
                color = WiomColors.bgSurface,
            ) {
                Button(
                    onClick = onComplete,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = WiomSpacing.xl, vertical = WiomSpacing.md)
                        .height(WiomComponent.ctaHeight),
                    shape = RoundedCornerShape(WiomRadius.cta),
                    colors = ButtonDefaults.buttonColors(containerColor = WiomColors.brandPrimary),
                ) {
                    Text(WiomLabels.get("pickup.score.seeOtherWork"), style = WiomTextStyle.cta, color = WiomColors.textOnBrand)
                }
            }
        },
        containerColor = WiomColors.bgScreen,
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WiomSpacing.lg),
        ) {
            Spacer(Modifier.height(WiomSpacing.lg))

            // Score boxes
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = WiomColors.bgSecondary.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(WiomRadius.cta),
            ) {
                Column(modifier = Modifier.padding(WiomSpacing.lg)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(WiomSpacing.sm),
                    ) {
                        ScoreBox(
                            label = WiomLabels.get("pickup.score.totalBalls"),
                            value = state.scoreBalls.toString(),
                            isHighlighted = false,
                            modifier = Modifier.weight(1f),
                        )
                        ScoreBox(
                            label = WiomLabels.get("pickup.score.totalRuns"),
                            value = state.scoreRuns.toString(),
                            isHighlighted = false,
                            modifier = Modifier.weight(1f),
                        )
                        ScoreBox(
                            label = WiomLabels.get("pickup.score.strikeRate"),
                            value = "${state.strikeRate}%",
                            isHighlighted = true,
                            isGood = state.strikeRate >= 90,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(Modifier.height(WiomSpacing.lg))

                    // Progress bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(WiomSpacing.sm)
                                .clip(RoundedCornerShape(WiomSpacing.xs))
                                .background(WiomColors.bgDisabled),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(state.strikeRate / 100f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(WiomSpacing.xs))
                                    .background(if (state.strikeRate >= 90) WiomColors.statePositive else WiomColors.stateWarning),
                            )
                        }
                        Spacer(Modifier.width(WiomSpacing.md))
                        // Trophy
                        Icon(
                            Icons.Filled.EmojiEvents,
                            contentDescription = "Trophy",
                            tint = if (state.strikeRate >= 90) WiomColors.stateWarning else WiomColors.bgDisabled,
                            modifier = Modifier.size(40.dp),
                        )
                    }

                    Spacer(Modifier.height(WiomSpacing.md))

                    // Info message
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = WiomColors.textSecondary, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(WiomSpacing.sm))
                        Text(
                            text = WiomLabels.get("pickup.score.catchRateInfo"),
                            style = WiomTextStyle.bodySmall,
                            color = WiomColors.textSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreBox(
    label: String,
    value: String,
    isHighlighted: Boolean,
    isGood: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val bgColor = when {
        isHighlighted && isGood -> WiomColors.bgPositive
        isHighlighted && !isGood -> WiomColors.bgWarning
        else -> WiomColors.bgSurface
    }
    val borderColor = when {
        isHighlighted && isGood -> WiomColors.statePositive.copy(alpha = 0.3f)
        isHighlighted && !isGood -> WiomColors.stateNegative.copy(alpha = 0.3f)
        else -> WiomColors.strokePrimary
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(WiomRadius.card))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(WiomRadius.card))
            .padding(WiomSpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, style = WiomTextStyle.bodySmall, color = WiomColors.textSecondary)
        Spacer(Modifier.height(WiomSpacing.xs))
        Text(value, style = WiomTextStyle.batchCount, color = WiomColors.textPrimary)
    }
}
