package com.wiom.csp.feature.home.ui.drilldowns.restore

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wiom.csp.core.common.composables.DrilldownBlock
import com.wiom.csp.core.common.labels.WiomLabels
import com.wiom.csp.core.common.theme.WiomColors
import com.wiom.csp.core.common.theme.WiomComponent
import com.wiom.csp.core.common.theme.WiomRadius
import com.wiom.csp.core.common.theme.WiomSpacing
import com.wiom.csp.core.common.theme.WiomTextStyle
import com.wiom.csp.core.model.ProofStepInfo
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.core.model.TimerState

/**
 * Restore drilldown content — two variants:
 * - RESPOND_NOW: minimal (Status + Location + Start Work)
 * - WORKING/ESCALATED/CUSTOMER_DENIED: resolve-focused (Status + Proof + Resolve above fold)
 *
 * Per Visual Spec Sections 3.1, 3.1b.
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

    // No Scaffold, back button, or header — TaskDrilldownScreen provides ModuleHeader with title
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = WiomSpacing.lg)
            .padding(top = WiomSpacing.lg),
    ) {
            // -- Timeline always at top. Expanded if updates, collapsed if caught up. --
            if (task.timeline.isNotEmpty()) {
                RestoreTimelineSection(task = task, initiallyExpanded = task.updateCount > 0)
                Spacer(Modifier.height(WiomSpacing.lg))
            }

            when (restoreState) {
                RestoreState.RESPOND_NOW -> RespondNowContent(
                    task = task,
                    onCtaClick = onCtaClick,
                )
                RestoreState.WORKING,
                RestoreState.ESCALATED_CSP_ACTIVE,
                RestoreState.CUSTOMER_DENIED -> WorkingDrilldownContent(
                    task = task,
                    onCtaClick = onCtaClick,
                    onCallClick = onCallClick,
                    onDiagnoseClick = onDiagnoseClick,
                    onProofStepAction = onProofStepAction,
                    onAssignClick = onAssignClick,
                )
                else -> {
                    // Passive/terminal states — show basic info
                    StatusSection(task)
                    Spacer(Modifier.height(WiomSpacing.lg))
                    LocationSection(task)
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))
        }
}

/**
 * RESPOND_NOW drilldown — minimal.
 */
@Composable
private fun RespondNowContent(
    task: TaskDetail,
    onCtaClick: () -> Unit,
) {
    StatusSection(task)
    Spacer(Modifier.height(WiomSpacing.lg))
    LocationSection(task)
    Spacer(Modifier.height(WiomSpacing.lg))

    val ctaKey = task.ctaLabelKey
    if (ctaKey != null) {
        Button(
            onClick = onCtaClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = WiomColors.brandPrimary,
                contentColor = WiomColors.textOnBrand,
            ),
            shape = RoundedCornerShape(WiomRadius.cta),
            modifier = Modifier
                .fillMaxWidth()
                .height(WiomComponent.ctaHeight),
        ) {
            Text(
                text = WiomLabels.get(ctaKey),
                style = WiomTextStyle.cta,
            )
        }
    }
}

/**
 * WORKING / ESCALATED / CUSTOMER_DENIED drilldown — resolve-focused.
 */
@Composable
private fun WorkingDrilldownContent(
    task: TaskDetail,
    onCtaClick: () -> Unit,
    onCallClick: () -> Unit,
    onDiagnoseClick: () -> Unit,
    onProofStepAction: (ProofStepInfo) -> Unit,
    onAssignClick: () -> Unit,
) {
    // --- ABOVE FOLD (expanded) ---

    StatusSection(task)

    // Escalation tier badge
    if (task.escalationTier > 0) {
        Spacer(Modifier.height(WiomSpacing.xs))
        Text(
            text = WiomLabels.format("drilldown.escalation_tier", mapOf("tier" to task.escalationTier)),
            style = WiomTextStyle.bodySmall,
            color = WiomColors.stateWarning,
        )
    }

    Spacer(Modifier.height(WiomSpacing.lg))

    // Proof section (guided — ONE step at a time)
    SectionHeader(WiomLabels.get("drilldown.proof_section"))

    // Convert ProofStepInfo -> ProofStep for UI rendering
    val proofSteps = task.proofSteps.map { it.toProofStep() }
    GuidedProofFlow(
        proofSteps = proofSteps,
        onStepAction = { step ->
            // Find original ProofStepInfo by id and pass it back
            val original = task.proofSteps.firstOrNull { it.id == step.id }
            if (original != null) onProofStepAction(original)
        },
    )

    Spacer(Modifier.height(WiomSpacing.lg))

    // Resolve CTA — disabled until >=1 proof passes
    Button(
        onClick = onCtaClick,
        enabled = task.resolveEnabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = WiomColors.brandPrimary,
            contentColor = WiomColors.textOnBrand,
            disabledContainerColor = WiomColors.bgDisabled,
            disabledContentColor = WiomColors.textHint,
        ),
        shape = RoundedCornerShape(WiomRadius.cta),
        modifier = Modifier
            .fillMaxWidth()
            .height(WiomComponent.ctaHeight),
    ) {
        Text(
            text = WiomLabels.get("cta.resolve"),
            style = WiomTextStyle.cta,
        )
    }

    Spacer(Modifier.height(WiomSpacing.lg))

    // --- BELOW FOLD (collapsed sections) ---

    // Location (collapsed)
    var locationExpanded by remember { mutableStateOf(false) }
    DrilldownBlock(
        title = WiomLabels.get("drilldown.location_section"),
        expanded = locationExpanded,
        onToggle = { locationExpanded = !locationExpanded },
    ) {
        Text(
            text = task.serviceAddress,
            style = WiomTextStyle.body,
            color = WiomColors.textPrimary,
        )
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

    // Executor (collapsed)
    var executorExpanded by remember { mutableStateOf(false) }
    DrilldownBlock(
        title = WiomLabels.get("drilldown.executor_section"),
        expanded = executorExpanded,
        onToggle = { executorExpanded = !executorExpanded },
    ) {
        Text(
            text = task.executor?.name ?: WiomLabels.get("executor.not_assigned"),
            style = WiomTextStyle.body,
            color = WiomColors.textPrimary,
        )
        if (task.canReassign) {
            Spacer(Modifier.height(WiomSpacing.xs))
            Text(
                text = WiomLabels.get("executor.change"),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.brandPrimary,
                modifier = Modifier.clickable(onClick = onAssignClick),
            )
        }
    }

    // Contact (collapsed)
    var contactExpanded by remember { mutableStateOf(false) }
    DrilldownBlock(
        title = WiomLabels.get("drilldown.contact_section"),
        expanded = contactExpanded,
        onToggle = { contactExpanded = !contactExpanded },
    ) {
        if (task.maskedCallAvailable) {
            Button(
                onClick = onCallClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = WiomColors.brandPrimary,
                    contentColor = WiomColors.textOnBrand,
                ),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(WiomSpacing.xs))
                    Text(
                        text = WiomLabels.get("contact.call_label"),
                        style = WiomTextStyle.cta,
                    )
                }
            }
        } else {
            Text(
                text = WiomLabels.get("contact.not_available"),
                style = WiomTextStyle.body,
                color = WiomColors.textSecondary,
            )
        }
    }

    // Diagnose link
    if (task.diagnoseAvailable) {
        HorizontalDivider(color = WiomColors.strokePrimary, thickness = 1.dp)
        Spacer(Modifier.height(WiomSpacing.sm))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable(onClick = onDiagnoseClick),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = WiomLabels.get("diagnose.title"),
                style = WiomTextStyle.bodySmall,
                color = WiomColors.brandPrimary,
            )
        }
    }

    // Timeline is always at top now (see main RestoreDrilldownContent). No bottom section.
}

// -- Shared sections --

@Composable
private fun StatusSection(task: TaskDetail) {
    SectionHeader(WiomLabels.get("drilldown.status_section"))
    Text(
        text = task.statusLabel,
        style = WiomTextStyle.body,
        color = WiomColors.textPrimary,
    )
    if (task.deadlineDisplay.isNotEmpty()) {
        Spacer(Modifier.height(WiomSpacing.xs))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = WiomColors.textSecondary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(WiomSpacing.xs))
            Text(
                text = task.deadlineDisplay,
                style = WiomTextStyle.body,
                color = when (task.timerState) {
                    TimerState.OVERDUE -> WiomColors.stateNegative
                    TimerState.URGENT -> WiomColors.stateWarning
                    TimerState.NORMAL -> WiomColors.textPrimary
                },
            )
        }
    }
}

@Composable
private fun LocationSection(task: TaskDetail) {
    SectionHeader(WiomLabels.get("drilldown.location_section"))
    Text(
        text = task.serviceAddress,
        style = WiomTextStyle.body,
        color = WiomColors.textPrimary,
    )
    if (task.issueType.isNotEmpty()) {
        Spacer(Modifier.height(WiomSpacing.xs))
        Text(
            // ENG-11 fix: resolve raw enum (SERVICE_ISSUE/INSTALLATION_DEFECT) via helper
            text = WiomLabels.format(
                "drilldown.issue_type",
                mapOf("type" to resolveIssueTypeLabel(task.issueType)),
            ),
            style = WiomTextStyle.bodySmall,
            color = WiomColors.textSecondary,
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(
            modifier = Modifier.width(12.dp),
            color = WiomColors.strokePrimary,
        )
        Text(
            text = " $title ",
            style = WiomTextStyle.batchCount,
            color = WiomColors.textPrimary,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = WiomColors.strokePrimary,
        )
    }
    Spacer(Modifier.height(WiomSpacing.sm))
}

/**
 * ENG-05/06 fix: Resolve raw server enum (SERVICE_ISSUE, INSTALLATION_DEFECT, etc.)
 * to a human-readable Hindi label. Prevents raw enum names from leaking to the UI.
 *
 * Label keys must exist in home_labels_hi_en.json as `issue.<ENUM_VALUE>`.
 * Missing keys fall through to WiomLabels.get() missing-key handling (loud in debug).
 */
private fun resolveIssueTypeLabel(issueType: String): String {
    if (issueType.isEmpty()) return ""
    val key = "issue." + issueType
    return WiomLabels.get(key)
}

/** Convert canonical ProofStepInfo to UI-level ProofStep */
private fun ProofStepInfo.toProofStep(): ProofStep = ProofStep(
    id = id,
    labelKey = labelKey,
    result = ProofResult.fromString(result),
    isAutomatic = isAutomatic,
    actionLabelKey = actionLabelKey,
)

/**
 * Timeline section for Restore drilldown.
 * When expanded at top: new items highlighted with brandTint. Capped at 5 visible.
 * When collapsed at bottom: plain, no highlight.
 */
@Composable
private fun RestoreTimelineSection(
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

    DrilldownBlock(
        title = headerText,
        expanded = expanded,
        onToggle = { expanded = !expanded },
    ) {
        visibleItems.forEachIndexed { index, event ->
            val isNew = initiallyExpanded && index < task.updateCount
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isNew) Modifier.background(WiomColors.bgBrandTint) else Modifier
                    )
                    .padding(vertical = WiomSpacing.xs, horizontal = WiomSpacing.xs),
            ) {
                Text(
                    text = event.timestamp,
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                    modifier = Modifier.width(120.dp),
                )
                Text(
                    text = event.description,
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textPrimary,
                )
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
