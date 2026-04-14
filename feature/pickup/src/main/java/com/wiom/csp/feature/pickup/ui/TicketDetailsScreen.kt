package com.wiom.csp.feature.pickup.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketDetailsScreen(
    viewModel: PickupViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    var showConfirmSheet by remember { mutableStateOf(false) }
    var showWhatHappenedSheet by remember { mutableStateOf(false) }
    var showReasonSheet by remember { mutableStateOf(false) }
    var isExpanded by remember { mutableStateOf(false) }
    var commentText by remember { mutableStateOf("") }

    // Check verification status on entry
    LaunchedEffect(state.verificationStatus) {
        viewModel.checkVerification()
    }

    Scaffold(
        topBar = {
            // Dark app bar matching Partner app
            Column {
                Surface(
                    color = WiomColors.brandSecondary,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = WiomSpacing.sm, vertical = WiomSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = WiomColors.textInverse,
                            )
                        }
                        // Warning dot
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(WiomColors.stateWarning),
                        )
                        Spacer(Modifier.width(WiomSpacing.md))
                        Text(
                            text = WiomLabels.get("pickup.title"),
                            style = WiomTextStyle.headerTitle,
                            color = WiomColors.textInverse,
                        )
                        Spacer(Modifier.width(WiomSpacing.md))
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(WiomColors.textInverse),
                        )
                        Spacer(Modifier.width(WiomSpacing.md))
                        Text(
                            text = state.deviceId,
                            style = WiomTextStyle.body,
                            color = WiomColors.textInverse.copy(alpha = 0.8f),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Time slider bar
                Surface(
                    color = WiomColors.bgSecondary,
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = WiomSpacing.xl, vertical = WiomSpacing.sm)) {
                        // Progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(WiomRadius.card))
                                .background(WiomColors.bgDisabled),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.65f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(WiomRadius.card))
                                    .background(WiomColors.statePositive),
                            )
                        }
                        Spacer(Modifier.height(WiomSpacing.xs))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(state.createdAt, style = WiomTextStyle.bodySmall, color = WiomColors.textSecondary)
                            Text(
                                WiomLabels.get("pickup.timer.pickupBefore"),
                                style = WiomTextStyle.bodySmall,
                                color = WiomColors.textSecondary,
                            )
                        }
                    }
                }
            }
        },
        containerColor = WiomColors.bgSurface,
    ) { paddingValues ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = WiomColors.brandPrimary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                // Scrollable body
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = WiomSpacing.xl, vertical = WiomSpacing.md),
                ) {
                    // Customer info card (expandable)
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = WiomColors.bgSurface),
                            shape = RoundedCornerShape(WiomRadius.card),
                            border = androidx.compose.foundation.BorderStroke(WiomElevation.cardBorderWidth, WiomColors.strokePrimary),
                        ) {
                            Column(modifier = Modifier.padding(WiomSpacing.lg)) {
                                // Customer name + call
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Filled.Person, contentDescription = null, tint = WiomColors.textSecondary, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(WiomSpacing.sm))
                                        Text(state.customerName, style = WiomTextStyle.batchCount, color = WiomColors.textPrimary)
                                    }
                                    IconButton(onClick = { /* mock call */ }) {
                                        Icon(Icons.Filled.Call, contentDescription = "Call", tint = WiomColors.brandPrimary)
                                    }
                                }

                                if (isExpanded) {
                                    HorizontalDivider(color = WiomColors.strokePrimary, modifier = Modifier.padding(vertical = WiomSpacing.sm))
                                    // Address
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = WiomColors.textSecondary, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(WiomSpacing.sm))
                                        Text(state.customerAddress, style = WiomTextStyle.body, color = WiomColors.textSecondary)
                                    }
                                    Spacer(Modifier.height(WiomSpacing.sm))
                                    // Ticket ID
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.ConfirmationNumber, contentDescription = null, tint = WiomColors.textSecondary, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(WiomSpacing.sm))
                                        Text(state.ticketId, style = WiomTextStyle.body, color = WiomColors.textSecondary)
                                    }
                                    Spacer(Modifier.height(WiomSpacing.sm))
                                    // Device ID
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Router, contentDescription = null, tint = WiomColors.statePositive, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(WiomSpacing.sm))
                                        Text(state.deviceId, style = WiomTextStyle.body, color = WiomColors.textSecondary)
                                    }
                                }

                                // Expand/Collapse toggle
                                Spacer(Modifier.height(WiomSpacing.sm))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { isExpanded = !isExpanded },
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = WiomLabels.get(if (isExpanded) "pickup.details.lessInfo" else "pickup.details.moreInfo"),
                                        style = WiomTextStyle.bodySmall,
                                        color = WiomColors.brandPrimary,
                                    )
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = null,
                                        tint = WiomColors.brandPrimary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Assignee row
                    item {
                        Spacer(Modifier.height(WiomSpacing.md))
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.PersonPin, contentDescription = null, tint = WiomColors.textSecondary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(WiomSpacing.sm))
                            Text(state.assigneeName, style = WiomTextStyle.body, color = WiomColors.textSecondary, modifier = Modifier.weight(1f))
                        }
                    }

                    // Comments section
                    item {
                        Spacer(Modifier.height(WiomSpacing.lg))
                        Text(WiomLabels.get("pickup.comments"), style = WiomTextStyle.batchCount, color = WiomColors.textPrimary)
                        HorizontalDivider(color = WiomColors.strokePrimary, modifier = Modifier.padding(vertical = WiomSpacing.sm))
                    }

                    items(state.comments) { comment ->
                        Row(modifier = Modifier.padding(vertical = WiomSpacing.xs)) {
                            // Avatar
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (comment.isMe) WiomColors.bgSurface else WiomColors.brandPrimary)
                                    .border(1.dp, WiomColors.strokePrimary, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = if (comment.isMe) WiomColors.textSecondary else WiomColors.textInverse,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Spacer(Modifier.width(WiomSpacing.md))
                            Column {
                                Text(comment.author, style = WiomTextStyle.cardIdentity, color = WiomColors.brandPrimary)
                                Spacer(Modifier.height(2.dp))
                                Text(comment.text, style = WiomTextStyle.body, color = WiomColors.textPrimary)
                                Text(comment.timestamp, style = WiomTextStyle.bodySmall, color = WiomColors.textHint)
                            }
                        }
                    }

                    // Comment input
                    item {
                        Spacer(Modifier.height(WiomSpacing.sm))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(45.dp)
                                .border(WiomElevation.cardBorderWidth, WiomColors.strokeSecondary, RoundedCornerShape(WiomRadius.card))
                                .padding(horizontal = WiomSpacing.md, vertical = WiomSpacing.xxs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextField(
                                value = commentText,
                                onValueChange = { commentText = it },
                                placeholder = { Text(WiomLabels.get("pickup.comments.placeholder"), style = WiomTextStyle.body, color = WiomColors.textHint) },
                                modifier = Modifier.weight(1f),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = WiomColors.bgSurface,
                                    unfocusedContainerColor = WiomColors.bgSurface,
                                    focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                                    unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                                ),
                                textStyle = WiomTextStyle.body,
                                singleLine = true,
                            )
                            IconButton(
                                onClick = {
                                    if (commentText.isNotBlank()) {
                                        viewModel.addComment(commentText)
                                        commentText = ""
                                    }
                                },
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send",
                                    tint = if (commentText.isNotBlank()) WiomColors.brandPrimary else WiomColors.strokePrimary,
                                )
                            }
                        }
                        Spacer(Modifier.height(WiomSpacing.lg))
                    }
                }

                // Bottom buttons
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = WiomSpacing.xl, vertical = WiomSpacing.sm),
                ) {
                    if (state.isInProgress) {
                        // Resolve button
                        Button(
                            onClick = { showConfirmSheet = true },
                            modifier = Modifier.fillMaxWidth().height(WiomComponent.ctaHeight),
                            shape = RoundedCornerShape(WiomRadius.cta),
                            colors = ButtonDefaults.buttonColors(containerColor = WiomColors.brandPrimary),
                        ) {
                            Text(WiomLabels.get("pickup.cta.resolve"), style = WiomTextStyle.cta, color = WiomColors.textOnBrand)
                        }
                        Spacer(Modifier.height(WiomSpacing.sm))
                        // Secondary: Customer wants to recharge
                        OutlinedButton(
                            onClick = { /* mock toast */ },
                            modifier = Modifier.fillMaxWidth().height(WiomComponent.ctaHeight),
                            shape = RoundedCornerShape(WiomRadius.cta),
                            border = androidx.compose.foundation.BorderStroke(1.dp, WiomColors.brandPrimary),
                        ) {
                            Text(WiomLabels.get("pickup.cta.customerRecharge"), style = WiomTextStyle.cta, color = WiomColors.brandPrimary)
                        }
                    } else {
                        Button(
                            onClick = { /* mock send to team */ },
                            modifier = Modifier.fillMaxWidth().height(WiomComponent.ctaHeight),
                            shape = RoundedCornerShape(WiomRadius.cta),
                            colors = ButtonDefaults.buttonColors(containerColor = WiomColors.brandPrimary),
                        ) {
                            Text(WiomLabels.get("pickup.cta.sendToTeam"), style = WiomTextStyle.cta, color = WiomColors.textOnBrand)
                        }
                    }
                }
            }
        }
    }

    // Bottom sheet: "Did you pick up the device?"
    if (showConfirmSheet) {
        ModalBottomSheet(
            onDismissRequest = { showConfirmSheet = false },
            containerColor = WiomColors.dialogBg,
            shape = RoundedCornerShape(topStart = WiomRadius.dialog, topEnd = WiomRadius.dialog),
        ) {
            Column(modifier = Modifier.padding(horizontal = WiomSpacing.xl)) {
                Text(
                    text = WiomLabels.get("pickup.confirm.title"),
                    style = WiomTextStyle.chipValue,  // t2_24Bold equivalent
                    color = WiomColors.textPrimary,
                )
                Spacer(Modifier.height(WiomSpacing.xl))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(WiomSpacing.lg)) {
                    // No button
                    OutlinedButton(
                        onClick = {
                            showConfirmSheet = false
                            showWhatHappenedSheet = true
                        },
                        modifier = Modifier.weight(1f).height(72.dp),
                        shape = RoundedCornerShape(WiomRadius.cta),
                        border = androidx.compose.foundation.BorderStroke(1.dp, WiomColors.strokeFocus),
                    ) {
                        Text(WiomLabels.get("pickup.confirm.no"), style = WiomTextStyle.cta, color = WiomColors.brandPrimary)
                    }
                    // Yes button
                    OutlinedButton(
                        onClick = {
                            showConfirmSheet = false
                            viewModel.onDevicePickedYes()
                        },
                        modifier = Modifier.weight(1f).height(72.dp),
                        shape = RoundedCornerShape(WiomRadius.cta),
                        border = androidx.compose.foundation.BorderStroke(1.dp, WiomColors.strokeFocus),
                    ) {
                        Text(WiomLabels.get("pickup.confirm.yes"), style = WiomTextStyle.cta, color = WiomColors.brandPrimary)
                    }
                }
                Spacer(Modifier.height(WiomComponent.ctaHeight))
            }
        }
    }

    // Bottom sheet: "What happened?"
    if (showWhatHappenedSheet) {
        ModalBottomSheet(
            onDismissRequest = { showWhatHappenedSheet = false },
            containerColor = WiomColors.dialogBg,
            shape = RoundedCornerShape(topStart = WiomRadius.dialog, topEnd = WiomRadius.dialog),
        ) {
            Column(modifier = Modifier.padding(horizontal = WiomSpacing.xl, vertical = WiomSpacing.xl)) {
                Text(
                    text = WiomLabels.get("pickup.whatHappened.title"),
                    style = WiomTextStyle.cta,
                    color = WiomColors.textPrimary,
                )
                Spacer(Modifier.height(WiomSpacing.xl))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(WiomSpacing.lg)) {
                    // Still working
                    OutlinedButton(
                        onClick = { showWhatHappenedSheet = false },
                        modifier = Modifier.weight(1f).height(120.dp),
                        shape = RoundedCornerShape(WiomRadius.card),
                        border = androidx.compose.foundation.BorderStroke(2.dp, WiomColors.brandPrimary),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Schedule, contentDescription = null, tint = WiomColors.brandPrimary, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(WiomSpacing.sm))
                            Text(
                                WiomLabels.get("pickup.whatHappened.stillWorking"),
                                style = WiomTextStyle.cardIdentity,
                                color = WiomColors.textPrimary,
                                maxLines = 2,
                            )
                        }
                    }
                    // Could not pick
                    OutlinedButton(
                        onClick = {
                            showWhatHappenedSheet = false
                            showReasonSheet = true
                        },
                        modifier = Modifier.weight(1f).height(120.dp),
                        shape = RoundedCornerShape(WiomRadius.card),
                        border = androidx.compose.foundation.BorderStroke(2.dp, WiomColors.brandPrimary),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = WiomColors.brandPrimary, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(WiomSpacing.sm))
                            Text(
                                WiomLabels.get("pickup.whatHappened.couldNotPick"),
                                style = WiomTextStyle.cardIdentity,
                                color = WiomColors.textPrimary,
                                maxLines = 2,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(WiomSpacing.xl))
            }
        }
    }

    // Bottom sheet: Cancellation reason
    if (showReasonSheet) {
        var reason by remember { mutableStateOf("") }
        var showError by remember { mutableStateOf(false) }

        ModalBottomSheet(
            onDismissRequest = { showReasonSheet = false },
            containerColor = WiomColors.dialogBg,
            shape = RoundedCornerShape(topStart = WiomRadius.dialog, topEnd = WiomRadius.dialog),
        ) {
            Column(modifier = Modifier.padding(horizontal = WiomSpacing.xl, vertical = WiomSpacing.xl)) {
                Text(
                    WiomLabels.get("pickup.whatHappened.whyNotPicked"),
                    style = WiomTextStyle.batchCount,
                    color = WiomColors.textPrimary,
                )
                Spacer(Modifier.height(WiomSpacing.xl))
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it; showError = false },
                    label = { Text(WiomLabels.get("pickup.whatHappened.reasonLabel")) },
                    isError = showError,
                    supportingText = if (showError) {{ Text(WiomLabels.get("pickup.whatHappened.reasonRequired"), color = WiomColors.stateNegative) }} else null,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4,
                )
                Spacer(Modifier.height(WiomSpacing.xl))
                Button(
                    onClick = {
                        if (reason.isBlank()) {
                            showError = true
                        } else {
                            viewModel.onCancellationReasonSubmitted(reason)
                            showReasonSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(WiomComponent.ctaHeight),
                    shape = RoundedCornerShape(WiomRadius.cta),
                    colors = ButtonDefaults.buttonColors(containerColor = WiomColors.brandPrimary),
                ) {
                    Text(WiomLabels.get("pickup.submit"), style = WiomTextStyle.cta, color = WiomColors.textOnBrand)
                }
                Spacer(Modifier.height(WiomSpacing.xl))
            }
        }
    }
}
