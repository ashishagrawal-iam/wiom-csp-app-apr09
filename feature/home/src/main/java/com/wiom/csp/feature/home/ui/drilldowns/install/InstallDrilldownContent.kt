package com.wiom.csp.feature.home.ui.drilldowns.install

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.core.model.TimerState

/**
 * Install drilldown content — unified for all install states.
 * Sections: Location, Scheduling, Executor, Deadline, Contact, CTA, Timeline, Exit link.
 * Per Visual Spec Section 5.
 */
@Composable
fun InstallDrilldownContent(
    task: TaskDetail,
    onBackClick: () -> Unit,
    onCtaClick: () -> Unit,
    onCallClick: () -> Unit,
    onExitClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val installState = InstallState.fromString(task.currentState)

    // No Scaffold, back button, or header — TaskDrilldownScreen provides ModuleHeader with title
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = WiomSpacing.lg)
            .padding(top = WiomSpacing.lg),
    ) {
            // -- Timeline always at top. Expanded if updates, collapsed if caught up. Highlighting conditional. --
            if (task.timeline.isNotEmpty()) {
                TimelineSection(
                    task = task,
                    initiallyExpanded = task.updateCount > 0,
                )
                Spacer(Modifier.height(WiomSpacing.lg))
            }

            // -- Location section (always visible) --
            SectionHeader(WiomLabels.get("drilldown.location_section"))
            Text(
                text = task.serviceAddress,
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )
            if (task.nearestConnection.isNotEmpty()) {
                Spacer(Modifier.height(WiomSpacing.xs))
                Text(
                    text = WiomLabels.format("drilldown.nearest_connection", mapOf("name" to task.nearestConnection)),
                    style = WiomTextStyle.bodySmall,
                    color = WiomColors.textSecondary,
                )
            }
            // Assignment source — visually neutral (all values identical styling)
            val sourceKey = when (task.assignmentSource) {
                "RETRY" -> "assignment_source.retry"
                "REALLOCATION" -> "assignment_source.reallocation"
                else -> "assignment_source.new"
            }
            Text(
                text = WiomLabels.get(sourceKey),
                style = WiomTextStyle.body,
                color = WiomColors.textSecondary,
            )

            Spacer(Modifier.height(WiomSpacing.lg))

            // -- Scheduling section (always visible) --
            SectionHeader(WiomLabels.get("drilldown.schedule_section"))

            // Status label
            val statusLabelKey = when (installState) {
                InstallState.AWAITING_SLOT_PROPOSAL -> "reason.propose_slots"
                InstallState.AWAITING_CUSTOMER_SELECTION -> "reason.awaiting_customer"
                InstallState.SLOT_CONFIRMED -> "reason.slot_confirmed"
                InstallState.SCHEDULED -> if (task.isSlotDay) "reason.scheduled_today" else "reason.scheduled"
                InstallState.NEEDS_RESCHEDULING -> "reason.reschedule"
                InstallState.SCHEDULING_FAILED -> "reason.scheduling_failed"
                InstallState.IN_PROGRESS -> "reason.in_progress"
                InstallState.INSTALL_SUBMITTED -> "reason.submitted"
                InstallState.DELEGATED_NOT_STARTED -> "reason.delegated"
                InstallState.DELEGATED_IN_PROGRESS -> "reason.delegated_working"
                InstallState.DELEGATED_OVERDUE -> "reason.delegated_overdue"
                InstallState.VERIFICATION_PENDING -> "reason.verifying"
                InstallState.RESOLVED -> "reason.resolved"
            }
            // Resolve status label. Delegation labels contain an {executor} placeholder
            // which must be substituted before passing to the status_prefix format.
            val resolvedStatus = if (statusLabelKey.startsWith("reason.delegated")) {
                WiomLabels.format(
                    statusLabelKey,
                    mapOf("executor" to (task.executorName ?: task.executor?.name ?: "")),
                )
            } else {
                WiomLabels.get(statusLabelKey)
            }
            Text(
                text = WiomLabels.format("drilldown.status_prefix", mapOf("status" to resolvedStatus)),
                style = WiomTextStyle.body,
                color = WiomColors.textPrimary,
            )

            // Slot details with badges
            task.slot1?.let { slot ->
                Spacer(Modifier.height(WiomSpacing.xs))
                val slotStatus = SlotStatus.fromString(slot.status)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = WiomLabels.format("drilldown.slot1_prefix", mapOf("detail" to "${slot.date}, ${slot.timeRange}")),
                        style = WiomTextStyle.body,
                        color = WiomColors.textPrimary,
                    )
                    Spacer(Modifier.width(WiomSpacing.sm))
                    SlotStatusBadge(status = slotStatus)
                }
            }
            task.slot2?.let { slot ->
                Spacer(Modifier.height(WiomSpacing.xs))
                val slotStatus = SlotStatus.fromString(slot.status)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = WiomLabels.format("drilldown.slot2_prefix", mapOf("detail" to "${slot.date}, ${slot.timeRange}")),
                        style = WiomTextStyle.body,
                        color = WiomColors.textPrimary,
                    )
                    Spacer(Modifier.width(WiomSpacing.sm))
                    SlotStatusBadge(status = slotStatus)
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // -- Executor section (from SLOT_CONFIRMED onward) --
            val showExecutor = installState != InstallState.AWAITING_SLOT_PROPOSAL
                && installState != InstallState.AWAITING_CUSTOMER_SELECTION
            if (showExecutor) {
                SectionHeader(WiomLabels.get("drilldown.executor_section"))
                Text(
                    text = task.executor?.name ?: WiomLabels.get("executor.not_assigned"),
                    style = WiomTextStyle.body,
                    color = WiomColors.textPrimary,
                )
                Spacer(Modifier.height(WiomSpacing.lg))
            }

            // -- Deadline section (always visible) --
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

            Spacer(Modifier.height(WiomSpacing.lg))

            // -- Contact section (always — content varies) --
            SectionHeader(WiomLabels.get("drilldown.contact_section"))
            if (task.maskedCallAvailable && task.isSlotDay) {
                MaskedCallCta(onClick = onCallClick)
            } else {
                Text(
                    text = WiomLabels.get("contact.not_yet"),
                    style = WiomTextStyle.body,
                    color = WiomColors.textSecondary,
                )
            }

            Spacer(Modifier.height(WiomSpacing.lg))

            // -- Primary CTA (states where CSP can act) --
            val isActive = installState !in listOf(
                InstallState.AWAITING_CUSTOMER_SELECTION,
                InstallState.SCHEDULING_FAILED,
                InstallState.DELEGATED_NOT_STARTED,
                InstallState.DELEGATED_IN_PROGRESS,
                InstallState.DELEGATED_OVERDUE,
                InstallState.VERIFICATION_PENDING,
                InstallState.RESOLVED,
                InstallState.IN_PROGRESS,
                InstallState.INSTALL_SUBMITTED,
            )
            val ctaKey = task.ctaLabelKey
            if (isActive && ctaKey != null) {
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

            Spacer(Modifier.height(WiomSpacing.lg))

            // Timeline is always at top now (see above). No bottom section.

            // -- Exit link (below timeline, above safe area) --
            if (task.exitAvailable) {
                HorizontalDivider(
                    color = WiomColors.strokePrimary,
                    thickness = 1.dp,
                )
                Spacer(Modifier.height(WiomSpacing.lg))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onExitClick),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = WiomLabels.get("exit.link"),
                        style = WiomTextStyle.bodySmall,
                        color = WiomColors.brandPrimary,
                    )
                }
            }

            Spacer(Modifier.height(WiomSpacing.lg))
        }
}

/**
 * Section header — divider-like row with section label.
 */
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
 * Timeline section — position and state depend on updateCount.
 * When expanded at top: new items highlighted with brandTint. Capped at 5 visible.
 * When collapsed at bottom: plain, no highlight.
 */
@Composable
private fun TimelineSection(
    task: TaskDetail,
    initiallyExpanded: Boolean,
) {
    val maxVisible = 5
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    var showAll by remember { mutableStateOf(false) }
    val headerText = if (task.updateCount > 0 && initiallyExpanded) {
        "${WiomLabels.get("scheduling_timeline")} (${task.updateCount} \u0928\u090F)"
    } else {
        WiomLabels.get("scheduling_timeline")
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
