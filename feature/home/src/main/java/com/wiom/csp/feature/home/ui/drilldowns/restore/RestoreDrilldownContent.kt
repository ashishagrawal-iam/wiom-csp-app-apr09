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
import com.wiom.csp.core.common.composables.SectionHeader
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
                    onCallClick = onCallClick,
                )
                RestoreState.WORKING,
                RestoreState.ESCALATED_CSP_ACTIVE,
                RestoreState.CUSTOMER_DENIED,
                RestoreState.VERIFICATION_PENDING,
                RestoreState.RESOLVED -> WorkingDrilldownContent(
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
 * RESPOND_NOW drilldown — full info + assign CTA.
 * Shows: status, issue type, address, contact, deadline → then assign CTA.
 */
@Composable
private fun RespondNowContent(
    task: TaskDetail,
    onCtaClick: () -> Unit,
    onCallClick: () -> Unit,
) {
    // Status + deadline
    StatusSection(task)
    Spacer(Modifier.height(WiomSpacing.lg))

    // Location + issue type
    LocationSection(task)
    Spacer(Modifier.height(WiomSpacing.lg))

    // Contact info
    SectionHeader(WiomLabels.get("drilldown.contact_section"))
    if (task.customerPhone.isNotEmpty()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = task.customerPhone,
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
            if (task.maskedCallAvailable) {
                Spacer(Modifier.width(WiomSpacing.sm))
                Text(
                    text = WiomLabels.get("contact.call_label"),
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.brandPrimary,
                    modifier = Modifier.clickable(onClick = onCallClick),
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

    Spacer(Modifier.height(WiomSpacing.lg))

    // Assign CTA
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
            text = WiomLabels.get("cta.assign_and_start"),
            style = WiomTextStyle.cta,
        )
    }
}

/**
 * WORKING / ESCALATED / CUSTOMER_DENIED drilldown — resolve-focused.
 * Shows status, info, executor, then resolve CTA.
 * Tapping resolve triggers auto-verification (no manual proof steps).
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
    val isVerifying = task.currentState == "VERIFICATION_PENDING"
    val isResolved = task.currentState == "RESOLVED"

    // Status + deadline
    StatusSection(task)
    Spacer(Modifier.height(WiomSpacing.lg))

    if (isVerifying || isResolved) {
        // ── VERIFICATION SCREEN ──
        // Proof section (guided — ONE step at a time)
        SectionHeader(WiomLabels.get("drilldown.proof_section"))

        val proofSteps = task.proofSteps.map { it.toProofStep() }
        GuidedProofFlow(
            proofSteps = proofSteps,
            onStepAction = { step ->
                val original = task.proofSteps.firstOrNull { it.id == step.id }
                if (original != null) onProofStepAction(original)
            },
        )

        if (isResolved) {
            Spacer(Modifier.height(WiomSpacing.lg))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WiomColors.bgPositive, RoundedCornerShape(WiomRadius.chip))
                    .padding(WiomSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "\u2713 ",
                    style = WiomTextStyle.batchCount,
                    color = WiomColors.statePositive,
                )
                Text(
                    text = WiomLabels.get("restore.resolved"),
                    style = WiomTextStyle.body,
                    color = WiomColors.statePositive,
                )
            }
        }
    } else {
        // ── WORKING SCREEN — info + resolve CTA ──

        // Location + issue type
        LocationSection(task)
        Spacer(Modifier.height(WiomSpacing.lg))

        // Contact info
        SectionHeader(WiomLabels.get("drilldown.contact_section"))
        if (task.customerPhone.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = task.customerPhone,
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
                if (task.maskedCallAvailable) {
                    Spacer(Modifier.width(WiomSpacing.sm))
                    Text(
                        text = WiomLabels.get("contact.call_label"),
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.brandPrimary,
                        modifier = Modifier.clickable(onClick = onCallClick),
                    )
                }
            }
        }

        Spacer(Modifier.height(WiomSpacing.lg))

        // Executor
        SectionHeader(WiomLabels.get("drilldown.executor_section"))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = task.executor?.name ?: WiomLabels.get("executor.not_assigned"),
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
            if (task.canReassign) {
                Spacer(Modifier.width(WiomSpacing.sm))
                Text(
                    text = WiomLabels.get("executor.change"),
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.brandPrimary,
                    modifier = Modifier.clickable(onClick = onAssignClick),
                )
            }
        }

        Spacer(Modifier.height(WiomSpacing.lg))

        // Resolve CTA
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
                text = WiomLabels.get("cta.resolve"),
                style = WiomTextStyle.cta,
            )
        }
    }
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
    // Issue type — shown prominently under status
    if (task.issueType.isNotEmpty()) {
        Spacer(Modifier.height(WiomSpacing.xs))
        Text(
            text = resolveIssueTypeLabel(task.issueType),
            style = WiomTextStyle.body,
            color = WiomColors.stateWarning,
        )
    }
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
