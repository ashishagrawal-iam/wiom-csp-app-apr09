package com.wiom.csp.core.data.repository

import com.wiom.csp.core.model.AssuranceChipData
import com.wiom.csp.core.model.AssuranceData
import com.wiom.csp.core.model.BannerData
import com.wiom.csp.core.model.BannerSeverity
import com.wiom.csp.core.model.BatchBlockData
import com.wiom.csp.core.model.BatchItemData
import com.wiom.csp.core.model.ChipValueType
import com.wiom.csp.core.model.ConnectionGroup
import com.wiom.csp.core.model.ConnectionRow
import com.wiom.csp.core.model.BonusWindow
import com.wiom.csp.core.model.CarryFeeLineItem
import com.wiom.csp.core.model.EarningsData
import com.wiom.csp.core.model.MonthlyEarning
import com.wiom.csp.core.model.ExecutionMode
import com.wiom.csp.core.model.ExecutorInfo
import com.wiom.csp.core.model.ExposureData
import com.wiom.csp.core.model.IncidentBlockData
import com.wiom.csp.core.model.P15Window
import com.wiom.csp.core.model.ProofStepInfo
import com.wiom.csp.core.model.QualityData
import com.wiom.csp.core.model.QualityMetric
import com.wiom.csp.core.model.RecoveryProgress
import com.wiom.csp.core.model.QualityDomain
import com.wiom.csp.core.model.SlotInfo
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.core.model.TaskFeedData
import com.wiom.csp.core.model.TimelineEventInfo
import com.wiom.csp.core.model.TimerState
import com.wiom.csp.core.model.ZoneData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mock implementation of TaskRepository.
 * Returns hardcoded data simulating server responses (Hindi strings = server-sent).
 * Will be replaced by RealTaskRepository when backend is ready.
 */
@Singleton
class MockTaskRepository @Inject constructor() : TaskRepository {

    // ── Debug panel state flows ──

    private var homeDebugConfig = HomeDebugConfig()
    private var assuranceDebugConfig = AssuranceDebugConfig()
    private var restoreDebugConfig = RestoreDebugConfig()

    // by lazy: ensures `tasks`, `batches`, `incident`, `chips`, etc. (declared later in this file)
    // are initialized before buildTaskFeed()/buildAssuranceData() reads them.
    private val taskFeedFlow by lazy { MutableStateFlow(buildTaskFeed()) }
    private val assuranceFlow by lazy { MutableStateFlow(buildAssuranceData()) }

    override fun getTaskFeed(): Flow<Result<TaskFeedData>> =
        taskFeedFlow.map { Result.success(it) }

    override fun getAssuranceData(): Flow<Result<AssuranceData>> =
        assuranceFlow.map { Result.success(it) }

    // ── Debug override methods ──

    fun debugOverrideHome(config: HomeDebugConfig) {
        homeDebugConfig = config
        taskFeedFlow.value = buildTaskFeed(config)
    }

    fun debugOverrideAssurance(config: AssuranceDebugConfig) {
        assuranceDebugConfig = config
        assuranceFlow.value = buildAssuranceData(config)
    }

    fun debugOverrideRestore(config: RestoreDebugConfig) {
        restoreDebugConfig = config
        // Rebuild the feed with the restore task modified
        val currentFeed = taskFeedFlow.value
        val restoreTask = buildRestoreTask(config)
        val updatedTasks = currentFeed.tasks.map {
            if (it.taskType == "RESTORE") restoreTask else it
        }.let { tasks ->
            if (tasks.none { it.taskType == "RESTORE" }) tasks + restoreTask else tasks
        }
        taskFeedFlow.value = currentFeed.copy(tasks = updatedTasks)
    }

    fun triggerHomeEvent(event: HomeDebugEvent) {
        val current = taskFeedFlow.value
        taskFeedFlow.value = when (event) {
            is HomeDebugEvent.AddRestoreTask -> {
                val newTask = TaskDetail(
                    id = "RST-${(2000..9999).random()}",
                    taskType = "RESTORE",
                    currentState = "RESPOND_NOW",
                    typeIconName = "build",
                    typeLabelHi = "\u0930\u093F\u0938\u094D\u091F\u094B\u0930",
                    locality = "Sector ${(1..15).random()}",
                    reasonTimerDisplay = "New restore task · just now",
                    timerState = TimerState.URGENT,
                    accent = "warning",
                    updateCount = 1,
                    executionMode = ExecutionMode.DIRECT,
                    ctaLabelKey = "cta.start_work",
                    ctaLabelDisplay = "\u0936\u0941\u0930\u0942 \u0915\u0930\u0947\u0902",
                    ctaAction = "START_WORK",
                    drilldownAvailable = true,
                    serviceAddress = "H.No. ${(1..200).random()}, Sector ${(1..15).random()}",
                    issueType = "SERVICE_ISSUE",
                    customerPhone = "98XX XXX ${(100..999).random()}",
                    maskedCallAvailable = true,
                    statusLabel = "Net down",
                    deadlineDisplay = "30 min",
                )
                current.copy(tasks = listOf(newTask) + current.tasks)
            }
            is HomeDebugEvent.RemoveTopTask -> {
                current.copy(tasks = current.tasks.drop(1))
            }
            is HomeDebugEvent.BannerAppearsMidSession -> {
                current.copy(banner = BannerData(
                    id = "BNR-DEBUG",
                    type = "system_notice",
                    severity = BannerSeverity.CRITICAL,
                    textHi = "System alert — debug triggered",
                    textEn = "System alert — debug triggered",
                    dismissible = true,
                ))
            }
            is HomeDebugEvent.IncidentEscalates -> {
                val escalated = IncidentBlockData(
                    id = "INC-ESC",
                    titleKey = "incident.escalated",
                    titleDisplay = "Incident ESCALATED — critical",
                    affectedCount = 25,
                    statusKey = "incident.status.escalated",
                    statusDisplay = "Escalated",
                    ctaLabelKey = "incident.viewStatus",
                    ctaAction = "VIEW_INCIDENT_STATUS",
                )
                current.copy(incidents = listOf(escalated) + current.incidents)
            }
            is HomeDebugEvent.PullToRefreshSimulation -> {
                // Re-emit current state to simulate refresh
                current.copy()
            }
        }
    }

    fun triggerAssuranceEvent(event: AssuranceDebugEvent) {
        val current = assuranceFlow.value
        assuranceFlow.value = when (event) {
            is AssuranceDebugEvent.QualityDegrades -> {
                current.copy(
                    chips = current.chips.map {
                        if (it.id == "quality") it.copy(stateType = "AT_RISK", failingMetricCount = 3) else it
                    },
                    qualityData = current.qualityData.copy(compositeState = "AT_RISK", failingMetricCount = 3),
                )
            }
            is AssuranceDebugEvent.NewRechargeCollected -> {
                val earnings = current.earningsData
                val newBase = earnings.baseTotalPaise + 30000L
                current.copy(
                    earningsData = earnings.copy(
                        baseTotalPaise = newBase,
                        baseTotalDisplay = "\u20B9${newBase / 100}",
                        rechargeCount = earnings.rechargeCount + 1,
                    ),
                    chips = current.chips.map {
                        if (it.id == "earnings") it.copy(primaryValue = "\u20B9${newBase / 100}") else it
                    },
                )
            }
            is AssuranceDebugEvent.ConnectionAdded -> {
                current.copy(
                    chips = current.chips.map {
                        if (it.id == "connections") {
                            val newCount = (it.primaryValue.toIntOrNull() ?: 45) + 1
                            it.copy(primaryValue = "$newCount")
                        } else it
                    },
                    exposureData = current.exposureData.copy(
                        zones = current.exposureData.zones.map {
                            it.copy(activeCount = it.activeCount + 1, connectionChangeCount = it.connectionChangeCount + 1)
                        },
                    ),
                )
            }
            is AssuranceDebugEvent.P15WindowStarts -> {
                current.copy(
                    qualityData = current.qualityData.copy(
                        p15Window = P15Window(
                            stateChange = "P15 window started — debug trigger",
                            failingMetricCount = 2,
                            messageHi = "P15 recovery window active",
                        ),
                    ),
                )
            }
        }
    }

    fun triggerRestoreEvent(event: RestoreDebugEvent) {
        val current = taskFeedFlow.value
        val restoreIdx = current.tasks.indexOfFirst { it.taskType == "RESTORE" }
        if (restoreIdx < 0) return
        val restoreTask = current.tasks[restoreIdx]

        val updatedTask = when (event) {
            is RestoreDebugEvent.CustomerDeniedService -> restoreTask.copy(
                currentState = "CUSTOMER_DENIED",
                statusLabel = "Customer denied service",
                reasonTimerDisplay = "Customer denied · deferred",
            )
            is RestoreDebugEvent.AutoResolve -> restoreTask.copy(
                currentState = "RESOLVED",
                statusLabel = "Resolved",
                reasonTimerDisplay = "Auto-resolved via verification",
            )
            is RestoreDebugEvent.BackendReassigns -> restoreTask.copy(
                executor = ExecutorInfo("tech_new", "Sunil (reassigned)"),
                reasonTimerDisplay = "Reassigned to Sunil",
            )
            is RestoreDebugEvent.TimerEscalatesToOverdue -> restoreTask.copy(
                timerState = TimerState.OVERDUE,
                accent = "negative",
                reasonTimerDisplay = "OVERDUE · escalated",
                escalationTier = restoreTask.escalationTier + 1,
            )
            is RestoreDebugEvent.ReclassificationConfirmed -> restoreTask.copy(
                currentState = "RECLASSIFIED",
                statusLabel = "Reclassified by backend",
                reasonTimerDisplay = "Reclassified · equipment failure",
                issueType = "EQUIPMENT_FAILURE",
            )
            is RestoreDebugEvent.ProofStepAutoCompletes -> {
                val updatedSteps = restoreTask.proofSteps.toMutableList()
                val pendingIdx = updatedSteps.indexOfFirst { it.result == "PENDING" }
                if (pendingIdx >= 0) {
                    updatedSteps[pendingIdx] = updatedSteps[pendingIdx].copy(result = "PASS")
                }
                restoreTask.copy(proofSteps = updatedSteps)
            }
        }
        val updatedTasks = current.tasks.toMutableList().apply { set(restoreIdx, updatedTask) }
        taskFeedFlow.value = current.copy(tasks = updatedTasks)
    }

    // ── Configurable builders ──

    private fun buildRestoreTask(config: RestoreDebugConfig = RestoreDebugConfig()) = TaskDetail(
        id = "RST-2087",
        taskType = "RESTORE",
        currentState = config.cardState,
        typeIconName = "build",
        typeLabelHi = "\u0930\u093F\u0938\u094D\u091F\u094B\u0930",
        locality = "Sector 5",
        reasonTimerDisplay = when (config.timerState) {
            "OVERDUE" -> "OVERDUE · 12 min late"
            "URGENT" -> "Urgent · 5 min remaining"
            else -> "Normal · 30 min remaining"
        },
        timerState = when (config.timerState) {
            "OVERDUE" -> TimerState.OVERDUE
            "URGENT" -> TimerState.URGENT
            else -> TimerState.NORMAL
        },
        accent = when (config.timerState) {
            "OVERDUE" -> "negative"
            "URGENT" -> "warning"
            else -> "default"
        },
        updateCount = 1,
        lastUpdateTime = "2:10 PM",
        executionMode = when (config.cardState) {
            "RESPOND_NOW" -> ExecutionMode.DIRECT
            "WORKING", "ESCALATED" -> ExecutionMode.DRILLDOWN_REQUIRED
            else -> ExecutionMode.DRILLDOWN_REQUIRED
        },
        ctaLabelKey = when (config.cardState) {
            "RESPOND_NOW" -> "cta.start_work"
            "WORKING" -> "cta.resolve"
            else -> null
        },
        ctaLabelDisplay = when (config.cardState) {
            "RESPOND_NOW" -> "\u0936\u0941\u0930\u0942 \u0915\u0930\u0947\u0902"
            "WORKING" -> "Resolve"
            else -> null
        },
        ctaAction = when (config.cardState) {
            "RESPOND_NOW" -> "START_WORK"
            "WORKING" -> "RESOLVE"
            else -> null
        },
        isPassive = config.cardState in listOf("RESOLVED", "RECLASSIFIED", "EXPIRED", "DEFERRED", "CANCELLED"),
        drilldownAvailable = config.cardState !in listOf("CANCELLED", "EXPIRED"),
        serviceAddress = "H.No. 89, Sector 5, Gurugram, 122002",
        issueType = config.issueType,
        customerPhone = if (config.customerPhoneAvailable) "98XX XXX 432" else "",
        maskedCallAvailable = config.maskedCallAvailable,
        statusLabel = when (config.cardState) {
            "AWAITING_DETAILS" -> "Awaiting details"
            "RESPOND_NOW" -> "Net down — respond now"
            "WORKING" -> "Work in progress"
            "VERIFICATION_PENDING" -> "Verification pending"
            "RESOLVED" -> "Resolved"
            "RECLASSIFIED" -> "Reclassified"
            "EXPIRED" -> "Expired"
            "DEFERRED" -> "Deferred"
            "CANCELLED" -> "Cancelled"
            "ESCALATED" -> "Escalated (Tier ${config.escalationTier})"
            else -> config.cardState
        },
        deadlineDisplay = "18 min remaining",
        executor = when (config.executor) {
            "SELF" -> ExecutorInfo("self", "Annu (self)", isSelf = true)
            else -> ExecutorInfo("tech1", "Rajesh")
        },
        canReassign = config.canReassign,
        escalationTier = config.escalationTier,
        diagnoseAvailable = config.diagnoseAvailable,
        proofSteps = buildProofSteps(config.proofStepsConfig),
        resolveEnabled = config.proofStepsConfig in listOf("1_AUTO_0_MANUAL", "1_AUTO_2_MANUAL_PASS"),
        timeline = listOf(
            TimelineEventInfo("10 Apr, 2:10 PM", "New restore task received"),
            TimelineEventInfo("10 Apr, 2:12 PM", "Assigned to ${if (config.executor == "SELF") "self" else "Rajesh"}"),
        ),
    )

    private fun buildProofSteps(config: String): List<ProofStepInfo> = when (config) {
        "ZERO_STEPS" -> emptyList()
        "1_AUTO_0_MANUAL" -> listOf(
            ProofStepInfo(id = "auto_check", labelKey = "proof.auto_check", result = "PASS", isAutomatic = true),
        )
        "1_AUTO_2_MANUAL_PENDING" -> listOf(
            ProofStepInfo(id = "auto_check", labelKey = "proof.auto_check", result = "PASS", isAutomatic = true),
            ProofStepInfo(id = "system_check", labelKey = "proof.system_check", result = "PENDING", isAutomatic = false, actionLabelKey = "proof.run_check"),
            ProofStepInfo(id = "customer_confirm", labelKey = "proof.customer_confirm", result = "PENDING", isAutomatic = false, actionLabelKey = "proof.request_confirm"),
        )
        "1_AUTO_2_MANUAL_PASS" -> listOf(
            ProofStepInfo(id = "auto_check", labelKey = "proof.auto_check", result = "PASS", isAutomatic = true),
            ProofStepInfo(id = "system_check", labelKey = "proof.system_check", result = "PASS", isAutomatic = false, actionLabelKey = "proof.run_check"),
            ProofStepInfo(id = "customer_confirm", labelKey = "proof.customer_confirm", result = "PASS", isAutomatic = false, actionLabelKey = "proof.request_confirm"),
        )
        "1_AUTO_2_MANUAL_1_FAIL" -> listOf(
            ProofStepInfo(id = "auto_check", labelKey = "proof.auto_check", result = "PASS", isAutomatic = true),
            ProofStepInfo(id = "system_check", labelKey = "proof.system_check", result = "FAIL", isAutomatic = false, actionLabelKey = "proof.run_check"),
            ProofStepInfo(id = "customer_confirm", labelKey = "proof.customer_confirm", result = "PENDING", isAutomatic = false, actionLabelKey = "proof.request_confirm"),
        )
        else -> emptyList()
    }

    // ── Task feed data ──

    private fun buildTaskFeed(config: HomeDebugConfig = HomeDebugConfig()) : TaskFeedData {
        val baseTasks = when (config.taskFeedComposition) {
            "INSTALL_ONLY" -> tasks.filter { it.taskType == "INSTALL" }
            "RESTORE_ONLY" -> tasks.filter { it.taskType == "RESTORE" }
            "NETBOX_ONLY" -> tasks.filter { it.taskType == "NETBOX" }
            "EMPTY" -> emptyList()
            else -> tasks // ALL_TYPES
        }
        // Replicate to desired count
        val countedTasks = when {
            config.taskCount == 0 -> emptyList()
            baseTasks.isEmpty() -> emptyList()
            config.taskCount <= baseTasks.size -> baseTasks.take(config.taskCount)
            else -> {
                val result = mutableListOf<TaskDetail>()
                var idx = 0
                repeat(config.taskCount) {
                    val template = baseTasks[idx % baseTasks.size]
                    result.add(template.copy(id = "${template.id}-${it}"))
                    idx++
                }
                result
            }
        }

        val configBatches = when (config.batchBlock) {
            "NONE" -> emptyList()
            "RECHARGE_ONLY" -> batches.filter { it.batchType == "RECHARGE" }.map { adjustBatchCount(it, config.batchItemCount) }
            "NETBOX_RETURN_ONLY" -> batches.filter { it.batchType == "NETBOX_RETURN" }.map { adjustBatchCount(it, config.batchItemCount) }
            else -> batches.map { adjustBatchCount(it, config.batchItemCount) }
        }

        val configIncidents = when (config.incidentBlock) {
            "NONE" -> emptyList()
            "RESOLVED" -> listOf(incident.copy(statusKey = "incident.status.resolved", statusDisplay = "Resolved"))
            "MULTIPLE" -> listOf(
                incident,
                incident.copy(id = "INC-502", titleDisplay = "Second incident — ${config.incidentSeverity}", affectedCount = 5),
                incident.copy(id = "INC-503", titleDisplay = "Third incident — ${config.incidentSeverity}", affectedCount = 2),
            )
            else -> listOf(incident)
        }

        val configBanner = when (config.bannerSeverity) {
            "NONE" -> null
            "CRITICAL" -> BannerData(type = config.bannerType, severity = BannerSeverity.CRITICAL, textHi = "Critical: ${config.bannerType}", textEn = "Critical alert", dismissible = config.bannerDismissible)
            "INFO" -> BannerData(type = config.bannerType, severity = BannerSeverity.INFO, textHi = "Info: ${config.bannerType}", textEn = "Info notice", dismissible = config.bannerDismissible)
            else -> BannerData(type = config.bannerType, severity = BannerSeverity.WARNING, textHi = "Warning: ${config.bannerType}", textEn = "Warning", dismissible = config.bannerDismissible)
        }

        val (cspName, roleLabel) = when (config.cspProfile) {
            "NEW_CSP" -> "Naya CSP" to "New"
            "VETERAN" -> "Rajesh Kumar (Veteran)" to "Senior Admin"
            else -> "Rajesh Kumar" to "\u090F\u0921\u092E\u093F\u0928"
        }

        return TaskFeedData(
            cspName = cspName,
            roleLabel = roleLabel,
            cspId = "CSP-1042",
            tasks = countedTasks,
            batches = configBatches,
            incidents = configIncidents,
            banner = configBanner,
            installExecutors = installExecutors,
            restoreExecutors = restoreExecutors,
        )
    }

    private fun adjustBatchCount(batch: BatchBlockData, targetCount: Int): BatchBlockData {
        if (targetCount <= 0) return batch.copy(items = emptyList(), count = 0)
        val items = mutableListOf<BatchItemData>()
        repeat(targetCount) { i ->
            val template = batch.items.getOrElse(i % batch.items.size) { batch.items.first() }
            items.add(template.copy(id = "${template.id}-$i"))
        }
        return batch.copy(items = items, count = targetCount, titleDisplay = "$targetCount items")
    }

    // ── Assurance data ──

    private fun buildAssuranceData(config: AssuranceDebugConfig = AssuranceDebugConfig()) : AssuranceData {
        val configChips = listOf(
            AssuranceChipData(
                id = "connections",
                labelKey = "chip.connections.label",
                iconName = "link",
                valueType = ChipValueType.NUMBER,
                primaryValue = "${config.connectionCount}",
                secondaryValue = "(${config.connectionCount + config.rechargePendingCount} total)",
            ),
            AssuranceChipData(
                id = "quality",
                labelKey = "chip.sla.label",
                iconName = "shield",
                valueType = ChipValueType.STATE,
                stateType = config.qualityState,
                failingMetricCount = config.failingMetricCount,
            ),
            AssuranceChipData(
                id = "earnings",
                labelKey = "chip.earnings.label",
                iconName = "currency_rupee",
                valueType = ChipValueType.CURRENCY,
                primaryValue = "\u20B9${config.earningsAmount}",
            ),
            AssuranceChipData(
                id = "exposure",
                labelKey = "chip.exposure.label",
                iconName = "location_on",
                valueType = ChipValueType.STATE,
                stateType = when (config.exposureEligibility) {
                    "FROZEN_QUALITY", "FROZEN_DEMAND" -> "AT_RISK"
                    "DEACTIVATED" -> "NON_COMPLIANT"
                    else -> "COMPLIANT"
                },
            ),
        )

        val amountPaise = (config.earningsAmount.toLongOrNull() ?: 9000L) * 100
        val configEarnings = earningsData.copy(
            compState = config.earningsCompState,
            baseTotalPaise = amountPaise,
            baseTotalDisplay = "\u20B9${config.earningsAmount}",
            confirmedNetPaise = amountPaise,
            confirmedNetDisplay = "\u20B9${config.earningsAmount}",
            bonusAtRisk = config.earningsCompState == "COMP_STATE_BONUS_AT_RISK",
            bonusWindows = when (config.bonusWindow) {
                "NO_WINDOW" -> emptyList()
                "CONFIRMED_GOOD" -> listOf(earningsData.bonusWindows.first().copy(status = "CONFIRMED", tierLabel = "GOOD"))
                "CONFIRMED_EXCELLENT" -> listOf(earningsData.bonusWindows.first().copy(status = "CONFIRMED", tierLabel = "EXCELLENT"))
                "OPEN_AT_RISK" -> listOf(earningsData.bonusWindows.last().copy(status = "OPEN", tierLabel = "AT_RISK"))
                "EXPIRED" -> listOf(earningsData.bonusWindows.first().copy(status = "EXPIRED"))
                else -> earningsData.bonusWindows
            },
            cumulativeNetPaise = amountPaise * 5,
            cumulativeNetDisplay = "\u20B9${(config.earningsAmount.toLongOrNull() ?: 0) * 5}",
        )

        val configQuality = qualityData.copy(
            compositeState = config.qualityState,
            failingMetricCount = config.failingMetricCount,
            domains = when (config.qualityDomains) {
                "ALL_HEALTHY" -> qualityData.domains.map { it.copy(state = "COMPLIANT", stateLabelHi = "OK") }
                "TWO_AT_RISK" -> qualityData.domains.mapIndexed { i, d -> if (i < 2) d.copy(state = "AT_RISK") else d }
                "RECOVERY_IN_PROGRESS" -> qualityData.domains.map { it.copy(state = "RECOVERY") }
                "INSUFFICIENT_DATA" -> qualityData.domains.map { it.copy(state = "INSUFFICIENT_DATA", stateLabelHi = "Insufficient data") }
                else -> qualityData.domains // ONE_AT_RISK is default
            },
            p15Window = when (config.p15Window) {
                "ACTIVE_RECOVERY" -> P15Window("Recovery window active", config.failingMetricCount, "Recovery in progress")
                "ACTIVE_GRACE" -> P15Window("Grace period active", 0, "Grace period — no action needed")
                else -> null
            },
            recovery = if (config.p15Window == "ACTIVE_RECOVERY") RecoveryProgress(1, 3, config.failingMetricCount) else null,
        )

        val configExposure = exposureData.copy(
            zones = listOf(
                ZoneData(
                    name = "Dwarka South",
                    eligibility = when (config.exposureEligibility) {
                        "FROZEN_QUALITY" -> "SUSPENDED"
                        "FROZEN_DEMAND" -> "SUSPENDED"
                        "DEACTIVATED" -> "REVOKED"
                        else -> "AUTHORIZED"
                    },
                    activeCount = config.connectionCount,
                    pendingCount = config.rechargePendingCount,
                    maxConnections = (config.connectionCount * 1.2).toInt(),
                    floorConnections = (config.connectionCount * 0.6).toInt(),
                    calibratedDate = "Mar 20",
                    capReason = when (config.exposureEligibility) {
                        "FROZEN_QUALITY" -> "QUALITY_GATE"
                        "FROZEN_DEMAND" -> "DEMAND_LOW"
                        else -> null
                    },
                    connectionChangeDirection = config.exposureTrajectory,
                    connectionChangeCount = config.exposureChangeCount,
                ),
            ),
        )

        // Build connection groups based on count
        val configConnections = listOf(
            ConnectionGroup(
                name = "Active",
                count = config.connectionCount,
                actionHint = if (config.rechargePendingCount > 0) "${config.rechargePendingCount} recharge pending" else null,
                connections = (1..minOf(config.connectionCount, 20)).map { i ->
                    ConnectionRow(
                        id = "CN-${4000 + i}",
                        locality = "Sector ${i % 15 + 1}",
                        statusDetail = if (i <= config.rechargePendingCount) "Recharge pending" else "Active",
                        statusColor = if (i <= config.rechargePendingCount) "info" else "primary",
                    )
                },
            ),
        )

        return AssuranceData(
            chips = configChips,
            connectionGroups = configConnections,
            earningsData = configEarnings,
            qualityData = configQuality,
            exposureData = configExposure,
        )
    }

    // ── Chips ──

    private val chips = listOf(
        AssuranceChipData(
            id = "connections",
            labelKey = "chip.connections.label",
            iconName = "link",
            valueType = ChipValueType.NUMBER,
            primaryValue = "45",
            secondaryValue = "(52 total)",
        ),
        AssuranceChipData(
            id = "quality",
            labelKey = "chip.sla.label",
            iconName = "shield",
            valueType = ChipValueType.STATE,
            stateType = "AT_RISK",
            failingMetricCount = 2,
        ),
        AssuranceChipData(
            id = "earnings",
            labelKey = "chip.earnings.label",
            iconName = "currency_rupee",
            valueType = ChipValueType.CURRENCY,
            primaryValue = "\u20B99,000",
        ),
        AssuranceChipData(
            id = "exposure",
            labelKey = "chip.exposure.label",
            iconName = "location_on",
            valueType = ChipValueType.STATE,
            // Aligned with exposureData.zones[0].eligibility = AUTHORIZED (happy path)
            stateType = "COMPLIANT",
        ),
    )

    // ── Tasks ──

    private val tasks = listOf(
        // 1) Install — AWAITING_SLOT_PROPOSAL → ACTION_SHEET CTA
        TaskDetail(
            id = "INS-1041",
            taskType = "INSTALL",
            currentState = "AWAITING_SLOT_PROPOSAL",
            typeIconName = "home",
            typeLabelHi = "\u0907\u0902\u0938\u094D\u091F\u0949\u0932",
            locality = "Sector 8",
            reasonTimerDisplay = "\u0938\u092E\u092F \u0924\u092F \u0915\u0930\u0947\u0902 \u00B7 3 \u0926\u093F\u0928 \u092C\u093E\u0915\u0940",
            timerState = TimerState.URGENT,
            accent = "warning",
            updateCount = 2,
            lastUpdateTime = "9:01 AM",
            executionMode = ExecutionMode.ACTION_SHEET,
            ctaLabelKey = "cta.schedule",
            ctaLabelDisplay = "\u0938\u092E\u092F \u0924\u092F \u0915\u0930\u0947\u0902",
            ctaAction = "PROPOSE_SLOT",
            isPassive = false,
            drilldownAvailable = true,
            serviceAddress = "H.No. 101, Sector 8, Gurugram, 122001",
            nearestConnection = "Sector 8, ~250m",
            assignmentSource = "NEW",
            deadlineDisplay = "3 \u0926\u093F\u0928 \u092C\u093E\u0915\u0940",
            exitAvailable = true,
            timeline = listOf(
                TimelineEventInfo("9 Apr, 9:00 AM", "\u0928\u092F\u093E \u0905\u0928\u0941\u0930\u094B\u0927 \u092E\u093F\u0932\u093E"),
                TimelineEventInfo("9 Apr, 9:01 AM", "CSP \u0915\u094B \u0926\u093F\u092F\u093E \u0917\u092F\u093E"),
            ),
        ),
        // 2) Restore — RESPOND_NOW → DIRECT CTA (L0 priority)
        TaskDetail(
            id = "RST-2087",
            taskType = "RESTORE",
            currentState = "RESPOND_NOW",
            typeIconName = "build",
            typeLabelHi = "\u0930\u093F\u0938\u094D\u091F\u094B\u0930",
            locality = "Sector 5",
            reasonTimerDisplay = "\u0917\u094D\u0930\u093E\u0939\u0915 \u0915\u093E \u0928\u0947\u091F \u092C\u0902\u0926 \u00B7 12 \u092E\u093F. \u0926\u0947\u0930\u0940",
            timerState = TimerState.OVERDUE,
            accent = "negative",
            updateCount = 1,
            lastUpdateTime = "2:10 PM",
            executionMode = ExecutionMode.DIRECT,
            ctaLabelKey = "cta.start_work",
            ctaLabelDisplay = "\u0936\u0941\u0930\u0942 \u0915\u0930\u0947\u0902",
            ctaAction = "START_WORK",
            isPassive = false,
            drilldownAvailable = true,
            serviceAddress = "H.No. 89, Sector 5, Gurugram, 122002",
            issueType = "SERVICE_ISSUE",
            customerPhone = "98XX XXX 432",
            maskedCallAvailable = true,
            statusLabel = "\u0928\u0947\u091F \u0928\u0939\u0940\u0902 \u091A\u0932 \u0930\u0939\u093E",
            deadlineDisplay = "18 \u092E\u093F\u0928\u091F \u092C\u093E\u0915\u0940",
            timeline = listOf(
                TimelineEventInfo("10 Apr, 2:10 PM", "\u0928\u092F\u093E restore task \u092E\u093F\u0932\u093E"),
            ),
        ),
        // 3) NetBox Pickup — PICKUP_OVERDUE → DRILLDOWN_REQUIRED CTA
        TaskDetail(
            id = "NBX-301",
            taskType = "NETBOX",
            currentState = "PICKUP_OVERDUE",
            typeIconName = "router",
            typeLabelHi = "\u0928\u0947\u091F\u092C\u0949\u0915\u094D\u0938",
            locality = "Sector 7",
            reasonTimerDisplay = "\u0928\u0947\u091F\u092C\u0949\u0915\u094D\u0938 \u092A\u093F\u0915\u0905\u092A \u092C\u093E\u0915\u0940 \u00B7 2 \u0918\u0902\u091F\u0947 \u0926\u0947\u0930\u0940",
            timerState = TimerState.OVERDUE,
            accent = "negative",
            updateCount = 1,
            lastUpdateTime = "12:00 PM",
            executionMode = ExecutionMode.DRILLDOWN_REQUIRED,
            ctaLabelKey = "pickup.cta.resolve",
            ctaLabelDisplay = "Resolve",
            ctaAction = "START_PICKUP",
            isPassive = false,
            drilldownAvailable = true,
            customerPhone = "99XX XXX 789",
            maskedCallAvailable = true,
            serviceAddress = "H.No. 45, Sector 7, Gurugram",
            deadlineDisplay = "\u0915\u0932",
            timeline = listOf(
                TimelineEventInfo("10 Apr, 12:00 PM", "\u0928\u0947\u091F\u092C\u0949\u0915\u094D\u0938 \u092A\u093F\u0915\u0905\u092A \u0938\u092E\u092F \u092C\u0940\u0924\u093E"),
            ),
        ),
    )

    // ── Executors ──

    private val installExecutors = listOf(
        ExecutorInfo("self", "\u0905\u0928\u094D\u0928\u0942 (\u0938\u094D\u0935\u092F\u0902)", isSelf = true),
        ExecutorInfo("tech1", "\u0930\u093E\u091C\u0947\u0936"),
        ExecutorInfo("tech2", "\u0938\u0941\u0928\u0940\u0932"),
    )

    private val restoreExecutors = listOf(
        ExecutorInfo("self", "\u0905\u0928\u094D\u0928\u0942 (\u0938\u094D\u0935\u092F\u0902)", isSelf = true),
        ExecutorInfo("tech1", "\u0930\u093E\u091C\u0947\u0936"),
    )

    // ── Batches ──

    private val batches = listOf(
        BatchBlockData(
            id = "BATCH-RCH-01",
            batchType = "RECHARGE",
            titleKey = "batch.recharge.title",
            titleDisplay = "4 \u0930\u093F\u091A\u093E\u0930\u094D\u091C \u092C\u093E\u0915\u0940",
            count = 4,
            earliestDeadline = "2:30 PM",
            earliestDisplay = "\u092A\u0939\u0932\u093E: 2:30 PM \u0924\u0915",
            items = listOf(
                BatchItemData(id = "RCH-101", connectionId = "CN-4031", locality = "Sector 5", deadline = "2:30 PM", ctaLabelKey = "cta.collect", ctaLabelDisplay = "\u0935\u0938\u0942\u0932 \u0915\u0930\u0947\u0902", ctaAction = "COLLECT_RECHARGE"),
                BatchItemData(id = "RCH-102", connectionId = "CN-4032", locality = "Sector 8", deadline = "3:00 PM", ctaLabelKey = "cta.collect", ctaLabelDisplay = "\u0935\u0938\u0942\u0932 \u0915\u0930\u0947\u0902", ctaAction = "COLLECT_RECHARGE"),
                BatchItemData(id = "RCH-103", connectionId = "CN-4033", locality = "Sector 12", deadline = "4:15 PM", ctaLabelKey = "cta.collect", ctaLabelDisplay = "\u0935\u0938\u0942\u0932 \u0915\u0930\u0947\u0902", ctaAction = "COLLECT_RECHARGE"),
                BatchItemData(id = "RCH-104", connectionId = "CN-4034", locality = "Sector 3", deadline = "5:00 PM", ctaLabelKey = "cta.collect", ctaLabelDisplay = "\u0935\u0938\u0942\u0932 \u0915\u0930\u0947\u0902", ctaAction = "COLLECT_RECHARGE"),
            ),
        ),
        BatchBlockData(
            id = "BATCH-NBX-RTN-01",
            batchType = "NETBOX_RETURN",
            titleKey = "batch.netbox.return.title",
            titleDisplay = "3 \u0928\u0947\u091F\u092C\u0949\u0915\u094D\u0938 \u0935\u093E\u092A\u0938\u0940",
            count = 3,
            earliestDeadline = "Tomorrow",
            earliestDisplay = "\u092A\u0939\u0932\u093E: \u0915\u0932 \u0924\u0915",
            items = listOf(
                BatchItemData(id = "NBX-401", locality = "Sector 2", deadline = "Tomorrow", ctaLabelKey = "cta.confirm_return", ctaLabelDisplay = "\u0935\u093E\u092A\u0938\u0940 \u092A\u0915\u094D\u0915\u0940 \u0915\u0930\u0947\u0902", ctaAction = "CONFIRM_RETURN"),
                BatchItemData(id = "NBX-402", locality = "Sector 9", deadline = "Tomorrow", ctaLabelKey = "cta.confirm_return", ctaLabelDisplay = "\u0935\u093E\u092A\u0938\u0940 \u092A\u0915\u094D\u0915\u0940 \u0915\u0930\u0947\u0902", ctaAction = "CONFIRM_RETURN"),
                BatchItemData(id = "NBX-403", locality = "Sector 11", deadline = "Day after", ctaLabelKey = "cta.confirm_return", ctaLabelDisplay = "\u0935\u093E\u092A\u0938\u0940 \u092A\u0915\u094D\u0915\u0940 \u0915\u0930\u0947\u0902", ctaAction = "CONFIRM_RETURN"),
            ),
        ),
    )

    // ── Incident ──

    private val incident = IncidentBlockData(
        id = "INC-501",
        titleKey = "incident.networkIssue",
        titleDisplay = "\u0907\u0932\u093E\u0915\u0947 \u092E\u0947\u0902 \u0928\u0947\u091F\u0935\u0930\u094D\u0915 \u0938\u092E\u0938\u094D\u092F\u093E",
        affectedCount = 12,
        statusKey = "incident.status.open",
        statusDisplay = "\u091A\u093E\u0932\u0942",
        ctaLabelKey = "incident.viewStatus",
        ctaAction = "VIEW_INCIDENT_STATUS",
        ctaExecutionMode = "DRILLDOWN_REQUIRED",
    )

    // ── Banner ──

    private val banner = BannerData(
        id = "BNR-001",
        type = "capability_reset",
        severity = BannerSeverity.WARNING,
        textHi = "\u0938\u0947\u0935\u093E \u0917\u0941\u0923\u0935\u0924\u094D\u0924\u093E \u0938\u092E\u0940\u0915\u094D\u0937\u093E \u092E\u0947\u0902 \u2014 \u0915\u093E\u092E \u0915\u092E \u0939\u094B \u0938\u0915\u0924\u093E \u0939\u0948",
        textEn = "Quality under review \u2014 work may reduce",
        dismissible = true,
    )

    // ── Drilldown data ──

    private val connectionGroups = listOf(
        ConnectionGroup(
            name = "Active",
            count = 45,
            actionHint = "3 recharge pending",
            connections = (1..20).map { i ->
                ConnectionRow(
                    id = "CN-${4000 + i}",
                    locality = "\u0938\u0947\u0915\u094D\u091F\u0930 ${i % 15 + 1}",
                    statusDetail = when {
                        i <= 3 -> "\u26A1 Recharge pending"
                        i <= 5 -> "\u26A0 ${6 - i} \u0926\u093F\u0928 \u092C\u093E\u0915\u0940"
                        else -> "\u2705 ${i + 10} \u0926\u093F\u0928 \u092C\u093E\u0915\u0940"
                    },
                    statusColor = when {
                        i <= 3 -> "info"
                        i <= 5 -> "warning"
                        else -> "primary"
                    },
                    // ENG-13 fix: chevron must be deterministic per Assurance Strip Visual Spec §289.
                    // Previously hasActiveTask=true for rows 1-3 with "Recharge pending" status,
                    // but no matching task exists in the feed (task IDs are INS-/RST-/NBX-*, not CN-*).
                    // That created a chevron with no destination — false affordance.
                    // Fix: hasActiveTask=false until there is an actual recharge task type in the feed
                    // that matches by connection ID. Re-enable when server provides matching tasks.
                    hasActiveTask = false,
                )
            },
        ),
        ConnectionGroup(
            name = "Paused",
            count = 3,
            actionHint = "1 recharge pending",
            connections = listOf(
                ConnectionRow("CN-4051", "\u0938\u0947\u0915\u094D\u091F\u0930 3", "\u26A1 Recharge instruction pending", "info"),
                ConnectionRow("CN-4052", "\u0938\u0947\u0915\u094D\u091F\u0930 7", "Expired \u2014 awaiting customer", "secondary"),
                ConnectionRow("CN-4053", "\u0938\u0947\u0915\u094D\u091F\u0930 11", "Expired \u2014 awaiting customer", "secondary"),
            ),
        ),
        ConnectionGroup(
            name = "Deactivating",
            count = 1,
            connections = listOf(
                ConnectionRow("CN-4061", "\u0938\u0947\u0915\u094D\u091F\u0930 2", "Deactivation in progress", "secondary"),
            ),
        ),
        ConnectionGroup(
            name = "Install pending",
            count = 2,
            connections = listOf(
                ConnectionRow("CN-4071", "\u0938\u0947\u0915\u094D\u091F\u0930 8", "Install pending", "secondary"),
                ConnectionRow("CN-4072", "\u0938\u0947\u0915\u094D\u091F\u0930 12", "Install pending", "secondary"),
            ),
        ),
    )

    // v1.1 earnings mock — COMP_STATE_FULL happy path with 1 confirmed + 1 open bonus window,
    // positive connection trajectory (EXPANDED), healthy network quality.
    private val earningsData = EarningsData(
        compState = "COMP_STATE_FULL",
        cycleLabel = "\u0907\u0938 \u092E\u0939\u0940\u0928\u0947 \u00B7 1\u201330 \u0905\u092A\u094D\u0930\u0948\u0932", // "इस महीने · 1–30 अप्रैल"
        // Cycle summary breakdown
        baseTotalPaise = 900000L,
        baseTotalDisplay = "\u20B99,000",
        rechargeCount = 30,
        ratePerRechargeDisplay = "\u20B9300",
        lastRechargeRelativeTime = "2 \u0918\u0902\u091F\u0947 \u092A\u0939\u0932\u0947", // "2 घंटे पहले"
        lastRechargeReferenceShort = "#91234",
        confirmedBonusTotalPaise = 50000L,
        confirmedBonusTotalDisplay = "\u20B9500",
        pickupFeeTotalPaise = 50000L,
        pickupFeeTotalDisplay = "\u20B9500",
        carryFeeTotalPaise = 25000L,
        carryFeeTotalDisplay = "\u20B9250",
        confirmedNetPaise = 975000L,
        confirmedNetDisplay = "\u20B99,750",
        // Bonus windows — one confirmed, one open
        bonusWindows = listOf(
            BonusWindow(
                startDate = "1 \u0905\u092A\u094D\u0930\u0948\u0932",
                endDate = "15 \u0905\u092A\u094D\u0930\u0948\u0932",
                rangeDisplay = "1\u201315 \u0905\u092A\u094D\u0930\u0948\u0932",
                status = "CONFIRMED",
                tierLabel = "GOOD",
                rechargeCount = 15,
                ratePerRechargeDisplay = "\u20B933",
                totalPayoutPaise = 50000L,
                totalPayoutDisplay = "\u20B9500",
            ),
            BonusWindow(
                startDate = "16 \u0905\u092A\u094D\u0930\u0948\u0932",
                endDate = "30 \u0905\u092A\u094D\u0930\u0948\u0932",
                rangeDisplay = "16\u201330 \u0905\u092A\u094D\u0930\u0948\u0932",
                status = "OPEN",
                tierLabel = "",
                rechargeCount = 0,
                ratePerRechargeDisplay = "",
                totalPayoutPaise = null,
                totalPayoutDisplay = null,
            ),
        ),
        networkQualityState = "HEALTHY",
        compositeQualityState = "COMPLIANT",
        bonusRateBasePerRecharge = "\u20B920/recharge",
        bonusRateGoodPerRecharge = "\u20B933/recharge",
        bonusRateExcellentPerRecharge = "\u20B950/recharge",
        // Not at risk in happy path
        bonusAtRisk = false,
        daysBelowThreshold = 0,
        atRiskMetric = "",
        currentWindowOpen = true,
        // Pickup block detail
        pickupCount = 5,
        pickupRateDisplay = "\u20B9100",
        lastPickupDate = "12 \u0905\u092A\u094D\u0930\u0948\u0932",
        // Carry fee breakdown
        carryFeeLineItems = listOf(
            CarryFeeLineItem(
                deviceCount = 3,
                ratePerDayDisplay = "\u20B910/day",
                days = 8,
                lineTotalDisplay = "\u20B9240",
                deviceIdsCompact = "NBX-301, NBX-302, NBX-303",
            ),
            CarryFeeLineItem(
                deviceCount = 1,
                ratePerDayDisplay = "\u20B95/day",
                days = 2,
                lineTotalDisplay = "\u20B910",
                deviceIdsCompact = "NBX-304",
            ),
        ),
        // Cumulative
        cumulativeNetPaise = 4730000L,
        cumulativeNetDisplay = "\u20B947,300",
        monthsActive = 8,
        cumulativeMonthly = listOf(
            MonthlyEarning("\u092E\u093E\u0930\u094D\u091A 2026", "\u20B99,100", true),
            MonthlyEarning("\u092B\u0930\u0935\u0930\u0940 2026", "\u20B98,750", true),
            MonthlyEarning("\u091C\u0928\u0935\u0930\u0940 2026", "\u20B97,200", true),
        ),
    )

    private val qualityData = QualityData(
        compositeState = "AT_RISK",
        stateWordHi = "\u0927\u094D\u092F\u093E\u0928 \u0926\u0947\u0902",
        failingMetricCount = 2,
        eligibleBelowFloor = false,
        hasPersistentIssue = true,
        primaryFailingMetrics = listOf(
            QualityMetric(
                metricId = "QU-M-03",
                currentValue = 87.3f,
                threshold = 90f,
                trend = "DECLINING",
                durationLabel = "SUSTAINED",
                metricState = "FAIL",
                sustainedFail = true,
            ),
            QualityMetric(
                metricId = "QU-M-05",
                currentValue = 93.1f,
                threshold = 95f,
                trend = "STABLE",
                durationLabel = "RECENT",
                metricState = "FAIL",
                sustainedFail = false,
            ),
        ),
        additionalFailingCount = 0,
        domains = listOf(
            QualityDomain(
                id = "QUAL_DOMAIN_II",
                name = "Installation Integrity",
                state = "COMPLIANT",
                stateLabelHi = "\u0920\u0940\u0915 \u0939\u0948",
                passCount = 2,
                evaluatedCount = 2,
                metrics = listOf(
                    QualityMetric(metricId = "QU-M-01", currentValue = 96f, threshold = 95f, trend = "IMPROVING", metricState = "PASS"),
                    QualityMetric(metricId = "QU-M-02", currentValue = 2.1f, threshold = 5f, trend = "STABLE", metricState = "PASS"),
                ),
                // v1.3: recovered metric now lives per-domain
                recoveredMetrics = listOf(
                    QualityMetric(
                        metricId = "QU-M-01",
                        currentValue = 96f,
                        threshold = 95f,
                        trend = "IMPROVING",
                        metricState = "PASS",
                    ),
                ),
            ),
            QualityDomain(
                id = "QUAL_DOMAIN_SS",
                name = "Service Stability",
                state = "AT_RISK",
                stateLabelHi = "\u0927\u094D\u092F\u093E\u0928 \u0926\u0947\u0902",
                passCount = 1,
                evaluatedCount = 2,
                metrics = listOf(
                    QualityMetric(metricId = "QU-M-05", currentValue = 93.1f, threshold = 95f, trend = "STABLE", durationLabel = "RECENT", metricState = "FAIL"),
                    QualityMetric(metricId = "QU-M-06", currentValue = 99.2f, threshold = 95f, trend = "STABLE", metricState = "PASS"),
                ),
            ),
            QualityDomain(
                id = "QUAL_DOMAIN_SR",
                name = "Service Resolution",
                state = "AT_RISK",
                stateLabelHi = "\u0927\u094D\u092F\u093E\u0928 \u0926\u0947\u0902",
                passCount = 0,
                evaluatedCount = 1,
                unavailableCount = 1,
                metrics = listOf(
                    QualityMetric(metricId = "QU-M-03", currentValue = 87.3f, threshold = 90f, trend = "DECLINING", durationLabel = "SUSTAINED", metricState = "FAIL", sustainedFail = true),
                    QualityMetric(metricId = "QU-M-04", metricState = "INSUFFICIENT_DATA"),
                ),
            ),
            QualityDomain(
                id = "QUAL_DOMAIN_CE",
                name = "Complaint Experience",
                state = "COMPLIANT",
                stateLabelHi = "\u0920\u0940\u0915 \u0939\u0948",
                passCount = 2,
                evaluatedCount = 2,
                metrics = listOf(
                    QualityMetric(metricId = "QU-M-07", currentValue = 4.2f, threshold = 3.5f, trend = "STABLE", metricState = "PASS"),
                    QualityMetric(metricId = "QU-M-08", currentValue = 3.1f, threshold = 5f, trend = "IMPROVING", metricState = "PASS"),
                ),
            ),
        ),
        p15Window = P15Window(
            stateChange = "State changed: AT_RISK (was COMPLIANT)",
            failingMetricCount = 2,
            messageHi = "\u0905\u092D\u0940 \u0938\u0941\u0927\u093E\u0930\u0947\u0902",
        ),
        recovery = null,
    )

    // v1.1: Single-locality mock. Multi-locality deferred to v2 (see TODO_V2_Features.md EX-V2-01).
    // Dwarka South: AUTHORIZED with headroom, recent connection expansion (quality-driven).
    private val exposureData = ExposureData(
        stateWordHi = "\u092E\u093F\u0932 \u0938\u0915\u0924\u093E \u0939\u0948", // "मिल सकता है"
        zones = listOf(
            ZoneData(
                name = "Dwarka South",
                eligibility = "AUTHORIZED",
                activeCount = 43,
                pendingCount = 3,
                maxConnections = 50,
                floorConnections = 30,
                calibratedDate = "Mar 20",
                capReason = null, // AUTHORIZED with headroom — no blocked reason
                connectionChangeDirection = "EXPANDED",
                connectionChangeCount = 5,
            ),
        ),
    )
}
