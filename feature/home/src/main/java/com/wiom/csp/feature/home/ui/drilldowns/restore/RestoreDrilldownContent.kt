package com.wiom.csp.feature.home.ui.drilldowns.restore

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomComponent
import com.wiom.csp.core.common.theme.WiomElevation
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.ProofStepInfo
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.core.model.TimerState
import com.wiom.csp.feature.home.ui.components.TimeSliderWidget
import com.wiom.csp.feature.home.ui.components.WarningDot

/**
 * Restore drilldown — state-driven layout per Visual Spec v1.1 Section 3.
 *
 * Two main variants:
 * 1. RESPOND_NOW (Section 3.1 minimal): Status + Location + Start Work CTA
 * 2. WORKING/ESCALATED/CUSTOMER_DENIED (Section 3.1b resolve-focused):
 *    Status + Proof + Resolve above fold, rest collapsed below
 *
 * Terminal states (PLATFORM_TAKEOVER, VERIFICATION_PENDING, RESOLVED, RECLASSIFIED):
 *    Read-only status + details, no CTAs
 *
 * Delegation states (DELEGATED_*):
 *    Executor info + Change executor + Contact
 */
@Composable
fun RestoreDrilldownContent(
    task: TaskDetail,
    onBackClick: () -> Unit,
    onCtaClick: () -> Unit,
    onCallClick: () -> Unit,
    onDiagnoseClick: () -> Unit,
    onProofStepAction: (ProofStepInfo) -> Unit,
    onAssignClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val restoreState = RestoreState.fromString(task.currentState)
    val showTimer = restoreState in timerStates

    Column(modifier = modifier.fillMaxSize()) {
        // 1. App bar (fixed)
        RestoreAppBar(
            task = task,
            onBackClick = onBackClick,
            onDiagnoseClick = onDiagnoseClick,
        )

        // 2. Timer slider (fixed, conditional — Section 2.8)
        if (showTimer) {
            TimeSliderWidget(
                deadlineDisplay = task.deadlineDisplay.ifEmpty { task.reasonTimerDisplay },
                timerState = task.timerState,
                statusLabel = task.statusLabel,
            )
        }

        // 3. Scrollable content — variant per state
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = WiomSpacing.lg),
            contentPadding = PaddingValues(
                top = WiomSpacing.lg,
                bottom = 80.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(WiomSpacing.md),
        ) {
            when (restoreState) {
                // Section 3.1 — Minimal: Status + Location + Start Work
                RestoreState.RESPOND_NOW -> respondNowItems(task)

                // Section 3.1b — Resolve-focused
                RestoreState.WORKING,
                RestoreState.ESCALATED_CSP_ACTIVE,
                RestoreState.CUSTOMER_DENIED -> resolveFocusedItems(
                    task = task,
                    onProofStepAction = onProofStepAction,
                    onAssignClick = onAssignClick,
                    onCallClick = onCallClick,
                    onDiagnoseClick = onDiagnoseClick,
                )

                // Terminal: Platform takeover — read-only
                RestoreState.ESCALATED_PLATFORM_TAKEOVER -> terminalItems(task)

                // Terminal: Verification pending — status + proof status
                RestoreState.VERIFICATION_PENDING -> verificationItems(task)

                // Terminal: Resolved — completion summary
                RestoreState.RESOLVED -> resolvedItems(task)

                // Terminal: Reclassified — reclassification summary
                RestoreState.RECLASSIFIED -> terminalItems(task)

                // Delegation states — executor focus
                RestoreState.DELEGATED_NOT_STARTED,
                RestoreState.DELEGATED_IN_PROGRESS,
                RestoreState.DELEGATED_OVERDUE -> delegatedItems(
                    task = task,
                    onAssignClick = onAssignClick,
                    onCallClick = onCallClick,
                )
            }
        }

        // 4. Fixed bottom CTAs
        RestoreActionButtons(
            task = task,
            restoreState = restoreState,
            onCtaClick = onCtaClick,
            onCallClick = onCallClick,
        )
    }
}

// States that show the timer — per Section 2.8
private val timerStates = setOf(
    RestoreState.RESPOND_NOW,
    RestoreState.WORKING,
    RestoreState.ESCALATED_CSP_ACTIVE,
    RestoreState.CUSTOMER_DENIED,
    RestoreState.DELEGATED_NOT_STARTED,
    RestoreState.DELEGATED_IN_PROGRESS,
    RestoreState.DELEGATED_OVERDUE,
)

// ══════════════════════════════════════════════════════════════
// LazyColumn Item Builders — one per drilldown variant
// ══════════════════════════════════════════════════════════════

/** Section 3.1 — RESPOND_NOW minimal: Status + Location only. INV-21. */
private fun LazyListScope.respondNowItems(task: TaskDetail) {
    item(key = "status") { StatusSection(task) }
    item(key = "location") { LocationCard(task) }
}

/** Section 3.1b — Resolve-focused: [Timeline] + Status + Proof above fold, rest collapsed. */
private fun LazyListScope.resolveFocusedItems(
    task: TaskDetail,
    onProofStepAction: (ProofStepInfo) -> Unit,
    onAssignClick: () -> Unit,
    onCallClick: () -> Unit,
    onDiagnoseClick: () -> Unit,
) {
    // Timeline at top when updates exist (Section 3 timeline positioning)
    if (task.timeline.isNotEmpty() && task.updateCount > 0) {
        item(key = "timeline_top") {
            TimelineSection(task = task, initiallyExpanded = true)
        }
    }

    // Above fold — expanded
    item(key = "status") { StatusSection(task) }
    item(key = "proof") {
        ProofSectionCard(task = task, onProofStepAction = onProofStepAction)
    }

    // Below fold — collapsed sections
    item(key = "location_section") {
        CollapsibleSection(title = WiomLabels.get("drilldown.location_section")) {
            LocationContent(task)
        }
    }

    if (task.executor != null || task.executorName != null || task.canReassign) {
        item(key = "executor_section") {
            CollapsibleSection(title = WiomLabels.get("drilldown.executor_section")) {
                ExecutorContent(task = task, onAssignClick = onAssignClick)
            }
        }
    }

    // INV-5: Call only from WORKING onward, drilldown only (Section 2.9)
    if (task.maskedCallAvailable) {
        item(key = "contact_section") {
            CollapsibleSection(title = WiomLabels.get("drilldown.contact_section")) {
                ContactContent(onCallClick = onCallClick)
            }
        }
    }

    // INV-22: Diagnose always below Resolve, below Contact (Section 3.6)
    if (task.diagnoseAvailable) {
        item(key = "diagnose_link") { DiagnoseLink(onDiagnoseClick = onDiagnoseClick) }
    }

    // Timeline at bottom when no updates
    if (task.timeline.isNotEmpty() && task.updateCount == 0) {
        item(key = "timeline_bottom") {
            TimelineSection(task = task, initiallyExpanded = false)
        }
    }
}

/** Terminal states — read-only status + timeline. No CTAs. */
private fun LazyListScope.terminalItems(task: TaskDetail) {
    item(key = "status") { StatusSection(task) }
    if (task.timeline.isNotEmpty()) {
        item(key = "timeline") {
            TimelineSection(task = task, initiallyExpanded = true)
        }
    }
}

/** VERIFICATION_PENDING — status + read-only proof status + timeline. No CTAs. */
private fun LazyListScope.verificationItems(task: TaskDetail) {
    item(key = "status") { StatusSection(task) }
    if (task.proofSteps.isNotEmpty()) {
        item(key = "proof_status") { ProofStatusCard(task) }
    }
    if (task.timeline.isNotEmpty()) {
        item(key = "timeline") {
            TimelineSection(task = task, initiallyExpanded = false)
        }
    }
}

/** RESOLVED — completion summary: status + proof results + location + timeline. */
private fun LazyListScope.resolvedItems(task: TaskDetail) {
    item(key = "status") { StatusSection(task) }
    if (task.proofSteps.isNotEmpty()) {
        item(key = "proof_status") { ProofStatusCard(task) }
    }
    item(key = "location") { LocationCard(task) }
    if (task.timeline.isNotEmpty()) {
        item(key = "timeline") {
            TimelineSection(task = task, initiallyExpanded = true)
        }
    }
}

/** DELEGATED_* — executor focus + contact + location + timeline. */
private fun LazyListScope.delegatedItems(
    task: TaskDetail,
    onAssignClick: () -> Unit,
    onCallClick: () -> Unit,
) {
    // Timeline at top when updates exist
    if (task.timeline.isNotEmpty() && task.updateCount > 0) {
        item(key = "timeline_top") {
            TimelineSection(task = task, initiallyExpanded = true)
        }
    }

    item(key = "status") { StatusSection(task) }

    // Executor — expanded (primary focus for delegation)
    item(key = "executor") {
        ExecutorCard(task = task, onAssignClick = onAssignClick)
    }

    if (task.maskedCallAvailable) {
        item(key = "contact_section") {
            CollapsibleSection(title = WiomLabels.get("drilldown.contact_section")) {
                ContactContent(onCallClick = onCallClick)
            }
        }
    }

    item(key = "location_section") {
        CollapsibleSection(title = WiomLabels.get("drilldown.location_section")) {
            LocationContent(task)
        }
    }

    // Timeline at bottom when no updates
    if (task.timeline.isNotEmpty() && task.updateCount == 0) {
        item(key = "timeline_bottom") {
            TimelineSection(task = task, initiallyExpanded = false)
        }
    }
}

// ══════════════════════════════════════════════════════════════
// App Bar
// ══════════════════════════════════════════════════════════════

@Composable
private fun RestoreAppBar(
    task: TaskDetail,
    onBackClick: () -> Unit,
    onDiagnoseClick: () -> Unit,
) {
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(WiomColors.brandSecondary)
            .padding(horizontal = WiomSpacing.sm, vertical = WiomSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = WiomColors.textInverse,
            )
        }

        WarningDot(timerState = task.timerState)
        Spacer(Modifier.width(WiomSpacing.sm))

        Box(
            modifier = Modifier
                .size(7.dp)
                .background(WiomColors.textInverse, CircleShape),
        )
        Spacer(Modifier.width(WiomSpacing.sm))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = WiomLabels.get("drilldown.title.restore"),
                style = WiomTextStyle.headerTitle,
                color = WiomColors.textInverse,
                maxLines = 1,
            )
            Text(
                text = "#${task.id}",
                style = WiomTextStyle.bodySmall,
                color = WiomColors.textInverse.copy(alpha = 0.8f),
                maxLines = 1,
            )
        }

        // 3-dot menu — diagnose option when available
        if (task.diagnoseAvailable) {
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "Menu",
                        tint = WiomColors.textInverse,
                    )
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                ) {
                    DropdownMenuItem(
                        text = { Text(WiomLabels.get("diagnose.title")) },
                        onClick = {
                            showMenu = false
                            onDiagnoseClick()
                        },
                    )
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
// Status Section — all states
// ══════════════════════════════════════════════════════════════

@Composable
private fun StatusSection(task: TaskDetail) {
    val restoreState = RestoreState.fromString(task.currentState)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(WiomRadius.card),
        border = BorderStroke(WiomElevation.cardBorderWidth, WiomColors.strokePrimary),
        colors = CardDefaults.cardColors(containerColor = WiomColors.bgSurface),
    ) {
        Column(modifier = Modifier.padding(WiomSpacing.lg)) {
            Text(
                text = WiomLabels.get("drilldown.status_section"),
                style = WiomTextStyle.cardIdentity,
                color = WiomColors.textSecondary,
            )
            Spacer(Modifier.height(WiomSpacing.sm))

            // Status label — server-sent or derived from state
            val statusText = task.statusLabel.ifEmpty {
                when (restoreState) {
                    RestoreState.RESPOND_NOW -> WiomLabels.get("status.responding")
                    RestoreState.WORKING -> WiomLabels.get("status.working")
                    RestoreState.ESCALATED_CSP_ACTIVE -> WiomLabels.get("status.escalated")
                    RestoreState.CUSTOMER_DENIED -> WiomLabels.get("reason.customer_denied")
                    RestoreState.ESCALATED_PLATFORM_TAKEOVER -> WiomLabels.get("reason.platform_takeover")
                    RestoreState.VERIFICATION_PENDING -> WiomLabels.get("reason.verifying")
                    RestoreState.RESOLVED -> WiomLabels.get("reason.resolved")
                    RestoreState.RECLASSIFIED -> WiomLabels.get("reason.reclassified")
                    RestoreState.DELEGATED_NOT_STARTED -> WiomLabels.format(
                        "reason.delegated", mapOf("name" to (task.executorName ?: "")),
                    )
                    RestoreState.DELEGATED_IN_PROGRESS -> WiomLabels.format(
                        "reason.delegated_working", mapOf("name" to (task.executorName ?: "")),
                    )
                    RestoreState.DELEGATED_OVERDUE -> WiomLabels.format(
                        "reason.delegated_overdue", mapOf("name" to (task.executorName ?: "")),
                    )
                }
            }

            // Section 2.7: escalation warning text color + Section 3.5 resolved positive
            val statusColor = when (restoreState) {
                RestoreState.RESOLVED -> WiomColors.statePositive
                RestoreState.ESCALATED_CSP_ACTIVE,
                RestoreState.CUSTOMER_DENIED -> WiomColors.stateWarning
                RestoreState.DELEGATED_OVERDUE -> WiomColors.stateNegative
                else -> WiomColors.textPrimary
            }

            Text(
                text = statusText,
                style = WiomTextStyle.batchCount,
                color = statusColor,
            )

            // Deadline display with timer state coloring
            if (task.deadlineDisplay.isNotEmpty()) {
                Spacer(Modifier.height(WiomSpacing.xs))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = timerColor(task.timerState),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(WiomSpacing.xs))
                    Text(
                        text = task.deadlineDisplay,
                        style = WiomTextStyle.body,
                        color = timerColor(task.timerState),
                    )
                }
            }

            // Escalation tier badge (Section 2.7)
            if (task.escalationTier > 0) {
                Spacer(Modifier.height(WiomSpacing.xs))
                Text(
                    text = WiomLabels.format(
                        "drilldown.escalation_tier",
                        mapOf("tier" to task.escalationTier),
                    ),
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.stateWarning,
                )
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
// Location — Card (expanded) and Content (for collapsible)
// ══════════════════════════════════════════════════════════════

/** Location as a standalone expanded card — used in RESPOND_NOW and RESOLVED. */
@Composable
private fun LocationCard(task: TaskDetail) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(WiomRadius.card),
        border = BorderStroke(WiomElevation.cardBorderWidth, WiomColors.strokePrimary),
        colors = CardDefaults.cardColors(containerColor = WiomColors.bgSurface),
    ) {
        Column(modifier = Modifier.padding(WiomSpacing.lg)) {
            Text(
                text = WiomLabels.get("drilldown.location_section"),
                style = WiomTextStyle.cardIdentity,
                color = WiomColors.textSecondary,
            )
            Spacer(Modifier.height(WiomSpacing.sm))
            LocationContent(task)
        }
    }
}

/** Location content — shared between LocationCard and CollapsibleSection. */
@Composable
private fun LocationContent(task: TaskDetail) {
    if (task.serviceAddress.isNotEmpty()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = null,
                tint = WiomColors.textSecondary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(WiomSpacing.sm))
            Text(
                text = task.serviceAddress,
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
        }
    }
    if (task.issueType.isNotEmpty()) {
        Spacer(Modifier.height(WiomSpacing.xs))
        Text(
            text = WiomLabels.format(
                "drilldown.issue_type",
                mapOf("type" to resolveIssueTypeLabel(task.issueType)),
            ),
            style = WiomTextStyle.bodySmall,
            color = WiomColors.textSecondary,
        )
    }
}

// ══════════════════════════════════════════════════════════════
// Executor — Card (expanded for delegation) and Content (collapsible)
// ══════════════════════════════════════════════════════════════

/** Executor as a standalone expanded card — used in DELEGATED_* states. */
@Composable
private fun ExecutorCard(task: TaskDetail, onAssignClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(WiomRadius.card),
        border = BorderStroke(WiomElevation.cardBorderWidth, WiomColors.strokePrimary),
        colors = CardDefaults.cardColors(containerColor = WiomColors.bgSurface),
    ) {
        Column(modifier = Modifier.padding(WiomSpacing.lg)) {
            Text(
                text = WiomLabels.get("drilldown.executor_section"),
                style = WiomTextStyle.cardIdentity,
                color = WiomColors.textSecondary,
            )
            Spacer(Modifier.height(WiomSpacing.sm))
            ExecutorContent(task = task, onAssignClick = onAssignClick)
        }
    }
}

/** Executor content — shared between ExecutorCard and CollapsibleSection. */
@Composable
private fun ExecutorContent(task: TaskDetail, onAssignClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Person,
            contentDescription = null,
            tint = WiomColors.textSecondary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(WiomSpacing.sm))

        val executorName = task.executor?.name ?: task.executorName ?: ""
        val isSelf = task.executor?.isSelf ?: false
        Text(
            text = when {
                isSelf -> WiomLabels.get("executor.self")
                executorName.isNotEmpty() -> executorName
                else -> WiomLabels.get("executor.not_assigned")
            },
            style = WiomTextStyle.body,
            color = WiomColors.textPrimary,
            modifier = Modifier.weight(1f),
        )

        if (task.canReassign) {
            Text(
                text = WiomLabels.get("executor.change"),
                style = WiomTextStyle.ctaSecondary,
                color = WiomColors.brandPrimary,
                modifier = Modifier.clickable(onClick = onAssignClick),
            )
        }
    }
}

// ══════════════════════════════════════════════════════════════
// Contact Content
// ══════════════════════════════════════════════════════════════

@Composable
private fun ContactContent(onCallClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCallClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Call,
            contentDescription = null,
            tint = WiomColors.brandPrimary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(WiomSpacing.sm))
        Text(
            text = WiomLabels.get("contact.call_label"),
            style = WiomTextStyle.body,
            color = WiomColors.brandPrimary,
        )
    }
}

// ══════════════════════════════════════════════════════════════
// Proof Section Card — interactive (WORKING / ESCALATED / CUSTOMER_DENIED)
// ══════════════════════════════════════════════════════════════

@Composable
private fun ProofSectionCard(
    task: TaskDetail,
    onProofStepAction: (ProofStepInfo) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(WiomRadius.card),
        border = BorderStroke(WiomElevation.cardBorderWidth, WiomColors.strokePrimary),
        colors = CardDefaults.cardColors(containerColor = WiomColors.bgSurface),
    ) {
        Column(modifier = Modifier.padding(WiomSpacing.lg)) {
            Text(
                text = WiomLabels.get("drilldown.proof_section"),
                style = WiomTextStyle.cardIdentity,
                color = WiomColors.textSecondary,
            )
            Spacer(Modifier.height(WiomSpacing.md))

            val proofSteps = task.proofSteps.map { it.toProofStep() }
            GuidedProofFlow(
                proofSteps = proofSteps,
                onStepAction = { step ->
                    val original = task.proofSteps.firstOrNull { it.id == step.id }
                    if (original != null) onProofStepAction(original)
                },
            )
        }
    }
}

// ══════════════════════════════════════════════════════════════
// Proof Status Card — read-only (VERIFICATION_PENDING, RESOLVED)
// ══════════════════════════════════════════════════════════════

@Composable
private fun ProofStatusCard(task: TaskDetail) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(WiomRadius.card),
        border = BorderStroke(WiomElevation.cardBorderWidth, WiomColors.strokePrimary),
        colors = CardDefaults.cardColors(containerColor = WiomColors.bgSurface),
    ) {
        Column(modifier = Modifier.padding(WiomSpacing.lg)) {
            Text(
                text = WiomLabels.get("drilldown.proof_section"),
                style = WiomTextStyle.cardIdentity,
                color = WiomColors.textSecondary,
            )
            Spacer(Modifier.height(WiomSpacing.md))

            task.proofSteps.forEach { step ->
                ProofStepResult(step = step.toProofStep())
                Spacer(Modifier.height(WiomSpacing.sm))
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
// Collapsible Section — generic wrapper for below-fold content
// ══════════════════════════════════════════════════════════════

@Composable
private fun CollapsibleSection(
    title: String,
    initiallyExpanded: Boolean = false,
    content: @Composable () -> Unit,
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(WiomRadius.card),
        border = BorderStroke(WiomElevation.cardBorderWidth, WiomColors.strokePrimary),
        colors = CardDefaults.cardColors(containerColor = WiomColors.bgSurface),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded }
                    .padding(horizontal = WiomSpacing.lg, vertical = WiomSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = WiomTextStyle.cardIdentity,
                    color = WiomColors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = WiomColors.textSecondary,
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(
                        start = WiomSpacing.lg,
                        end = WiomSpacing.lg,
                        bottom = WiomSpacing.lg,
                    ),
                ) {
                    content()
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
// Diagnose Link — Section 3.6: brand.primary, bodySmall, tappable
// INV-22: Always below Resolve CTA and below Contact.
// ══════════════════════════════════════════════════════════════

@Composable
private fun DiagnoseLink(onDiagnoseClick: () -> Unit) {
    Text(
        text = WiomLabels.get("diagnose.title"),
        style = WiomTextStyle.bodySmall,
        color = WiomColors.brandPrimary,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onDiagnoseClick)
            .padding(vertical = WiomSpacing.sm),
    )
}

// ══════════════════════════════════════════════════════════════
// Timeline Section — expandable, with update highlights
// Section 3 timeline positioning: update_count > 0 -> expanded at top,
// update_count == 0 -> collapsed at bottom. 5-item cap, "aur dekhen" overflow.
// ══════════════════════════════════════════════════════════════

@Composable
private fun TimelineSection(
    task: TaskDetail,
    initiallyExpanded: Boolean,
) {
    val maxVisible = 5
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    var showAll by remember { mutableStateOf(false) }

    val headerText = if (task.updateCount > 0 && initiallyExpanded) {
        "${WiomLabels.get("event_timeline")} (${task.updateCount} \u0928\u090F)"
    } else {
        WiomLabels.get("event_timeline")
    }
    val reversedTimeline = task.timeline.reversed()
    val visibleItems = if (showAll) reversedTimeline else reversedTimeline.take(maxVisible)
    val remaining = reversedTimeline.size - maxVisible

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(WiomRadius.card),
        border = BorderStroke(WiomElevation.cardBorderWidth, WiomColors.strokePrimary),
        colors = CardDefaults.cardColors(containerColor = WiomColors.bgSurface),
    ) {
        Column(modifier = Modifier.padding(WiomSpacing.lg)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = headerText,
                    style = WiomTextStyle.cardIdentity,
                    color = WiomColors.textPrimary,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = WiomColors.textSecondary,
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = WiomSpacing.md)) {
                    visibleItems.forEachIndexed { index, event ->
                        val isNew = initiallyExpanded && index < task.updateCount
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isNew) Modifier.background(WiomColors.bgBrandTint) else Modifier,
                                )
                                .padding(vertical = WiomSpacing.xs, horizontal = WiomSpacing.xs),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        if (isNew) WiomColors.brandPrimary else WiomColors.bgSecondary,
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = if (isNew) WiomColors.textInverse else WiomColors.textSecondary,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                            Spacer(Modifier.width(WiomSpacing.sm))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = event.description,
                                    style = WiomTextStyle.bodySmall,
                                    color = WiomColors.textPrimary,
                                )
                                Text(
                                    text = event.timestamp,
                                    style = WiomTextStyle.bodySmall,
                                    color = WiomColors.textSecondary,
                                )
                            }
                        }
                    }
                    if (!showAll && remaining > 0) {
                        Text(
                            text = "\u0914\u0930 \u0926\u0947\u0916\u0947\u0902 ($remaining \u0914\u0930)",
                            style = WiomTextStyle.bodySmall,
                            color = WiomColors.brandPrimary,
                            modifier = Modifier
                                .padding(vertical = WiomSpacing.xs, horizontal = WiomSpacing.xs)
                                .clickable { showAll = true },
                        )
                    }
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
// Action Buttons — fixed at bottom
// Section 2.5: CTA/Call availability per state. INV-5: No Call in RESPOND_NOW.
// ══════════════════════════════════════════════════════════════

@Composable
private fun RestoreActionButtons(
    task: TaskDetail,
    restoreState: RestoreState,
    onCtaClick: () -> Unit,
    onCallClick: () -> Unit,
) {
    val ctaText = when (restoreState) {
        RestoreState.RESPOND_NOW -> WiomLabels.get("cta.start_work")
        RestoreState.WORKING,
        RestoreState.ESCALATED_CSP_ACTIVE,
        RestoreState.CUSTOMER_DENIED -> WiomLabels.get("cta.resolve")
        else -> null
    }

    // INV-8: Resolve disabled until >= 1 proof passes
    val ctaEnabled = when (restoreState) {
        RestoreState.RESPOND_NOW -> true
        RestoreState.WORKING,
        RestoreState.ESCALATED_CSP_ACTIVE,
        RestoreState.CUSTOMER_DENIED -> task.resolveEnabled
        else -> false
    }

    // Show action bar only when there's a CTA or call available
    // §2.5 + §2.9: Call only in WORKING/ESCALATED/CUSTOMER_DENIED/DELEGATED states
    val callStates = setOf(
        RestoreState.WORKING,
        RestoreState.ESCALATED_CSP_ACTIVE,
        RestoreState.CUSTOMER_DENIED,
        RestoreState.DELEGATED_NOT_STARTED,
        RestoreState.DELEGATED_IN_PROGRESS,
        RestoreState.DELEGATED_OVERDUE,
    )
    val showCallButton = task.maskedCallAvailable && restoreState in callStates
    if (ctaText != null || showCallButton) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(WiomColors.bgSurface)
                .padding(horizontal = WiomSpacing.lg, vertical = WiomSpacing.md),
        ) {
            if (ctaText != null) {
                Button(
                    onClick = onCtaClick,
                    enabled = ctaEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(WiomComponent.ctaHeight),
                    shape = RoundedCornerShape(WiomRadius.cta),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WiomColors.brandPrimary,
                        contentColor = WiomColors.textOnBrand,
                        disabledContainerColor = WiomColors.bgDisabled,
                        disabledContentColor = WiomColors.textHint,
                    ),
                ) {
                    Text(
                        text = ctaText,
                        style = WiomTextStyle.cta,
                    )
                }
            }

            // Secondary CTA — Call customer (Section 2.9: not in RESPOND_NOW)
            if (showCallButton) {
                Spacer(Modifier.height(WiomSpacing.sm))
                OutlinedButton(
                    onClick = onCallClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(WiomComponent.ctaHeight),
                    shape = RoundedCornerShape(WiomRadius.cta),
                    border = BorderStroke(WiomElevation.cardBorderWidth, WiomColors.brandPrimary),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = null,
                        tint = WiomColors.brandPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(WiomSpacing.sm))
                    Text(
                        text = WiomLabels.get("contact.call_label"),
                        style = WiomTextStyle.cta,
                        color = WiomColors.brandPrimary,
                    )
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════
// Helpers
// ══════════════════════════════════════════════════════════════

private fun timerColor(timerState: TimerState) = when (timerState) {
    TimerState.OVERDUE -> WiomColors.stateNegative
    TimerState.URGENT -> WiomColors.stateWarning
    TimerState.NORMAL -> WiomColors.textPrimary
}

private fun resolveIssueTypeLabel(issueType: String): String {
    if (issueType.isEmpty()) return ""
    val key = "issue." + issueType
    return WiomLabels.get(key)
}

private fun ProofStepInfo.toProofStep(): ProofStep = ProofStep(
    id = id,
    labelKey = labelKey,
    result = ProofResult.fromString(result),
    isAutomatic = isAutomatic,
    actionLabelKey = actionLabelKey,
)
