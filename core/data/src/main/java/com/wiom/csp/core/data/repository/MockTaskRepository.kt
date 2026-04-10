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
import com.wiom.csp.core.model.EarningsBucket
import com.wiom.csp.core.model.EarningsData
import com.wiom.csp.core.model.ExecutionMode
import com.wiom.csp.core.model.ExecutorInfo
import com.wiom.csp.core.model.ExposureData
import com.wiom.csp.core.model.IncidentBlockData
import com.wiom.csp.core.model.P15Window
import com.wiom.csp.core.model.ProofStepInfo
import com.wiom.csp.core.model.QualityData
import com.wiom.csp.core.model.QualityDomain
import com.wiom.csp.core.model.SlotInfo
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.core.model.TaskFeedData
import com.wiom.csp.core.model.TillDateData
import com.wiom.csp.core.model.TimelineEventInfo
import com.wiom.csp.core.model.TimerState
import com.wiom.csp.core.model.ZoneData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mock implementation of TaskRepository.
 * Returns hardcoded data simulating server responses (Hindi strings = server-sent).
 * Will be replaced by RealTaskRepository when backend is ready.
 */
@Singleton
class MockTaskRepository @Inject constructor() : TaskRepository {

    override fun getTaskFeed(): Flow<Result<TaskFeedData>> = flow {
        emit(Result.success(buildTaskFeed()))
    }

    override fun getAssuranceData(): Flow<Result<AssuranceData>> = flow {
        emit(Result.success(buildAssuranceData()))
    }

    // ── Task feed data ──

    private fun buildTaskFeed() = TaskFeedData(
        cspName = "Rajesh Kumar",
        roleLabel = "\u090F\u0921\u092E\u093F\u0928",
        cspId = "CSP-1042",
        tasks = tasks,
        batches = batches,
        incidents = listOf(incident),
        banner = banner,
        installExecutors = installExecutors,
        restoreExecutors = restoreExecutors,
    )

    // ── Assurance data ──

    private fun buildAssuranceData() = AssuranceData(
        chips = chips,
        connectionGroups = connectionGroups,
        earningsData = earningsData,
        qualityData = qualityData,
        exposureData = exposureData,
    )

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
            stateType = "COMPLIANT",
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
            stateType = "AT_RISK",
        ),
    )

    // ── Tasks ──

    private val tasks = listOf(
        // ── Install tasks ──
        TaskDetail(
            id = "INS-1041",
            taskType = "INSTALL",
            currentState = "AWAITING_SLOT_PROPOSAL",
            typeIconName = "home",
            typeLabelHi = "\u0907\u0902\u0938\u094D\u091F\u0949\u0932",
            locality = "Sector 8",
            reasonTimerDisplay = "\u0938\u092E\u092F \u0924\u092F \u0915\u0930\u0947\u0902 \u00B7 3 \u0926\u093F\u0928 \u092C\u093E\u0915\u0940",
            timerState = TimerState.URGENT,
            updateCount = 2,
            lastUpdateTime = "9:01 AM",
            executionMode = ExecutionMode.ACTION_SHEET,
            ctaLabelKey = "cta.schedule",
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
        TaskDetail(
            id = "INS-1042",
            taskType = "INSTALL",
            currentState = "SLOT_CONFIRMED",
            typeIconName = "home",
            typeLabelHi = "\u0907\u0902\u0938\u094D\u091F\u0949\u0932",
            locality = "Sector 12",
            reasonTimerDisplay = "\u0935\u094D\u092F\u0915\u094D\u0924\u093F \u091A\u0941\u0928\u0947\u0902 \u00B7 \u0915\u0932 3-5 PM",
            timerState = TimerState.NORMAL,
            updateCount = 1,
            lastUpdateTime = "11:30 AM",
            executionMode = ExecutionMode.ACTION_SHEET,
            ctaLabelKey = "cta.assign",
            serviceAddress = "H.No. 55, Sector 12, Gurugram, 122002",
            nearestConnection = "Sector 12, ~150m",
            assignmentSource = "NEW",
            slot1 = SlotInfo("\u0936\u0928\u093F\u0935\u093E\u0930, 12 Apr", "3-5 PM", "CONFIRMED"),
            slot2 = SlotInfo("\u0930\u0935\u093F\u0935\u093E\u0930, 13 Apr", "10-12 PM", "EXPIRED"),
            deadlineDisplay = "4 \u0926\u093F\u0928 \u092C\u093E\u0915\u0940",
            exitAvailable = true,
            timeline = listOf(
                TimelineEventInfo("9 Apr, 10:00 AM", "\u0928\u092F\u093E \u0905\u0928\u0941\u0930\u094B\u0927 \u092E\u093F\u0932\u093E"),
                TimelineEventInfo("10 Apr, 11:30 AM", "\u0917\u094D\u0930\u093E\u0939\u0915 \u0928\u0947 \u0938\u092E\u092F \u091A\u0941\u0928\u093E"),
            ),
        ),
        TaskDetail(
            id = "INS-1043",
            taskType = "INSTALL",
            currentState = "SCHEDULED",
            typeIconName = "home",
            typeLabelHi = "\u0907\u0902\u0938\u094D\u091F\u0949\u0932",
            locality = "Sector 15",
            reasonTimerDisplay = "\u0906\u091C \u0932\u0917\u093E\u0928\u093E \u0939\u0948 \u00B7 3-5 PM",
            timerState = TimerState.NORMAL,
            executionMode = ExecutionMode.DIRECT,
            ctaLabelKey = "cta.start_work",
            serviceAddress = "H.No. 12, Sector 15, Gurugram, 122003",
            nearestConnection = "Sector 15, ~100m",
            assignmentSource = "NEW",
            slot1 = SlotInfo("\u0906\u091C", "3-5 PM", "CONFIRMED"),
            executor = ExecutorInfo("self", "\u0905\u0928\u094D\u0928\u0942 (\u0938\u094D\u0935\u092F\u0902)", isSelf = true),
            deadlineDisplay = "\u0906\u091C \u0924\u0915",
            maskedCallAvailable = true,
            isSlotDay = true,
            exitAvailable = true,
            timeline = listOf(
                TimelineEventInfo("8 Apr, 9:00 AM", "\u0928\u092F\u093E \u0905\u0928\u0941\u0930\u094B\u0927 \u092E\u093F\u0932\u093E"),
                TimelineEventInfo("8 Apr, 2:00 PM", "\u0917\u094D\u0930\u093E\u0939\u0915 \u0928\u0947 \u0938\u092E\u092F \u091A\u0941\u0928\u093E"),
                TimelineEventInfo("9 Apr, 10:00 AM", "\u0935\u094D\u092F\u0915\u094D\u0924\u093F \u0924\u092F \u0915\u093F\u092F\u093E"),
                TimelineEventInfo("10 Apr, 9:00 AM", "\u0906\u091C \u0915\u093E \u0915\u093E\u092E"),
            ),
        ),
        TaskDetail(
            id = "INS-1044",
            taskType = "INSTALL",
            currentState = "AWAITING_CUSTOMER_SELECTION",
            typeIconName = "home",
            typeLabelHi = "\u0907\u0902\u0938\u094D\u091F\u0949\u0932",
            locality = "Sector 5",
            reasonTimerDisplay = "\u0917\u094D\u0930\u093E\u0939\u0915 \u091A\u0941\u0928 \u0930\u0939\u093E \u0939\u0948",
            timerState = TimerState.NORMAL,
            serviceAddress = "H.No. 77, Sector 5, Gurugram, 122004",
            assignmentSource = "NEW",
            deadlineDisplay = "5 \u0926\u093F\u0928 \u092C\u093E\u0915\u0940",
            timeline = listOf(
                TimelineEventInfo("9 Apr, 11:00 AM", "\u0928\u092F\u093E \u0905\u0928\u0941\u0930\u094B\u0927 \u092E\u093F\u0932\u093E"),
                TimelineEventInfo("9 Apr, 3:00 PM", "\u0938\u092E\u092F \u092D\u0947\u091C\u093E"),
                TimelineEventInfo("9 Apr, 4:00 PM", "\u0917\u094D\u0930\u093E\u0939\u0915 \u091A\u0941\u0928 \u0930\u0939\u093E \u0939\u0948"),
            ),
        ),
        // ── Install delegation: assigned to executor ──
        TaskDetail(
            id = "INS-1045",
            taskType = "INSTALL",
            currentState = "DELEGATED_IN_PROGRESS",
            typeIconName = "home",
            typeLabelHi = "\u0907\u0902\u0938\u094D\u091F\u0949\u0932",
            locality = "Sector 3",
            reasonTimerDisplay = "\u0930\u093E\u091C\u0947\u0936 \u0915\u0930 \u0930\u0939\u093E \u0939\u0948 \u00B7 2 \u0918\u0902\u091F\u0947 \u092C\u093E\u0915\u0940",
            timerState = TimerState.NORMAL,
            updateCount = 3,
            lastUpdateTime = "1:45 PM",
            executorName = "\u0930\u093E\u091C\u0947\u0936",
            serviceAddress = "H.No. 88, Sector 3, Gurugram, 122003",
            nearestConnection = "Sector 3, ~200m",
            executor = ExecutorInfo("tech1", "\u0930\u093E\u091C\u0947\u0936"),
            canReassign = true,
            deadlineDisplay = "2 \u0918\u0902\u091F\u0947 \u092C\u093E\u0915\u0940",
            timeline = listOf(
                TimelineEventInfo("10 Apr, 10:00 AM", "\u0928\u092F\u093E \u0905\u0928\u0941\u0930\u094B\u0927 \u092E\u093F\u0932\u093E"),
                TimelineEventInfo("10 Apr, 11:00 AM", "\u0917\u094D\u0930\u093E\u0939\u0915 \u0928\u0947 \u0938\u092E\u092F \u091A\u0941\u0928\u093E"),
                TimelineEventInfo("10 Apr, 12:30 PM", "\u0930\u093E\u091C\u0947\u0936 \u0915\u094B \u0926\u093F\u092F\u093E"),
                TimelineEventInfo("10 Apr, 1:45 PM", "\u0930\u093E\u091C\u0947\u0936 \u0928\u0947 \u0936\u0941\u0930\u0942 \u0915\u093F\u092F\u093E"),
            ),
        ),
        // ── Restore tasks ──
        TaskDetail(
            id = "RST-2087",
            taskType = "RESTORE",
            currentState = "RESPOND_NOW",
            typeIconName = "build",
            typeLabelHi = "\u0930\u093F\u0938\u094D\u091F\u094B\u0930",
            locality = "Sector 5",
            reasonTimerDisplay = "\u0917\u094D\u0930\u093E\u0939\u0915 \u0915\u093E \u0928\u0947\u091F \u092C\u0902\u0926 \u00B7 12 \u092E\u093F. \u0926\u0947\u0930\u0940",
            timerState = TimerState.OVERDUE,
            updateCount = 1,
            lastUpdateTime = "2:10 PM",
            executionMode = ExecutionMode.DIRECT,
            ctaLabelKey = "cta.start_work",
            serviceAddress = "H.No. 89, Sector 5, Gurugram, 122002",
            issueType = "SERVICE_ISSUE",
            statusLabel = "\u091C\u0935\u093E\u092C \u092C\u093E\u0915\u0940",
            deadlineDisplay = "18 \u092E\u093F\u0928\u091F \u092C\u093E\u0915\u0940",
            timeline = listOf(
                TimelineEventInfo("10 Apr, 2:10 PM", "\u0928\u092F\u093E restore task \u092E\u093F\u0932\u093E"),
            ),
        ),
        TaskDetail(
            id = "RST-2088",
            taskType = "RESTORE",
            currentState = "WORKING",
            typeIconName = "build",
            typeLabelHi = "\u0930\u093F\u0938\u094D\u091F\u094B\u0930",
            locality = "Sector 3",
            reasonTimerDisplay = "\u0928\u0947\u091F \u092C\u0902\u0926 \u00B7 3 \u0918\u0902\u091F\u0947 20 \u092E\u093F\u0928\u091F \u092C\u093E\u0915\u0940",
            timerState = TimerState.URGENT,
            updateCount = 2,
            lastUpdateTime = "2:05 PM",
            executionMode = ExecutionMode.DRILLDOWN_REQUIRED,
            ctaLabelKey = "cta.resolve",
            serviceAddress = "H.No. 45, Sector 3, Gurugram, 122003",
            issueType = "SERVICE_ISSUE",
            statusLabel = "\u0915\u093E\u092E \u091A\u0932 \u0930\u0939\u093E \u0939\u0948",
            deadlineDisplay = "3 \u0918\u0902\u091F\u0947 20 \u092E\u093F\u0928\u091F \u092C\u093E\u0915\u0940",
            maskedCallAvailable = true,
            proofSteps = listOf(
                ProofStepInfo(id = "device_event", labelKey = "proof.device_event", result = "PENDING", isAutomatic = true),
                ProofStepInfo(id = "system_check", labelKey = "proof.system_check", result = "PENDING", actionLabelKey = "proof.run_check"),
            ),
            resolveEnabled = false,
            executor = ExecutorInfo("self", "\u0905\u0928\u094D\u0928\u0942 (\u0938\u094D\u0935\u092F\u0902)", isSelf = true),
            diagnoseAvailable = true,
            timeline = listOf(
                TimelineEventInfo("10 Apr, 2:00 PM", "\u0928\u092F\u093E restore task \u092E\u093F\u0932\u093E"),
                TimelineEventInfo("10 Apr, 2:05 PM", "\u0936\u0941\u0930\u0942 \u0915\u093F\u092F\u093E"),
            ),
        ),
        // ── Restore delegation: executor overdue ──
        TaskDetail(
            id = "RST-2089",
            taskType = "RESTORE",
            currentState = "DELEGATED_OVERDUE",
            typeIconName = "build",
            typeLabelHi = "\u0930\u093F\u0938\u094D\u091F\u094B\u0930",
            locality = "Sector 11",
            reasonTimerDisplay = "\u0930\u093E\u091C\u0947\u0936 \u0938\u0947 \u0928\u0939\u0940\u0902 \u0939\u0941\u0906 \u00B7 30 \u092E\u093F. \u0926\u0947\u0930\u0940",
            timerState = TimerState.OVERDUE,
            updateCount = 4,
            lastUpdateTime = "1:30 PM",
            executorName = "\u0930\u093E\u091C\u0947\u0936",
            serviceAddress = "H.No. 12, Sector 11, Gurugram, 122004",
            issueType = "INSTALLATION_DEFECT",
            executor = ExecutorInfo("tech1", "\u0930\u093E\u091C\u0947\u0936"),
            canReassign = true,
            deadlineDisplay = "30 \u092E\u093F\u0928\u091F \u0926\u0947\u0930\u0940",
            timeline = listOf(
                TimelineEventInfo("10 Apr, 11:00 AM", "\u0928\u092F\u093E restore task \u092E\u093F\u0932\u093E"),
                TimelineEventInfo("10 Apr, 11:15 AM", "\u0930\u093E\u091C\u0947\u0936 \u0915\u094B \u0926\u093F\u092F\u093E"),
                TimelineEventInfo("10 Apr, 12:00 PM", "\u0930\u093E\u091C\u0947\u0936 \u0928\u0947 \u0936\u0941\u0930\u0942 \u0915\u093F\u092F\u093E"),
                TimelineEventInfo("10 Apr, 1:00 PM", "SLA \u091F\u0942\u091F\u093E"),
                TimelineEventInfo("10 Apr, 1:30 PM", "\u0930\u093E\u091C\u0947\u0936 \u0938\u0947 \u0928\u0939\u0940\u0902 \u0939\u0941\u0906"),
            ),
        ),
        // ── Verification pending ──
        TaskDetail(
            id = "RST-2090",
            taskType = "RESTORE",
            currentState = "VERIFICATION_PENDING",
            typeIconName = "build",
            typeLabelHi = "\u0930\u093F\u0938\u094D\u091F\u094B\u0930",
            locality = "Sector 9",
            reasonTimerDisplay = "\u091C\u093E\u0901\u091A \u0939\u094B \u0930\u0939\u0940 \u0939\u0948",
            timerState = TimerState.NORMAL,
            updateCount = 4,
            lastUpdateTime = "2:15 PM",
            serviceAddress = "H.No. 33, Sector 9, Gurugram, 122005",
            statusLabel = "\u091C\u093E\u0901\u091A \u0939\u094B \u0930\u0939\u0940 \u0939\u0948",
            timeline = listOf(
                TimelineEventInfo("10 Apr, 11:00 AM", "\u0928\u092F\u093E restore task \u092E\u093F\u0932\u093E"),
                TimelineEventInfo("10 Apr, 11:30 AM", "\u0936\u0941\u0930\u0942 \u0915\u093F\u092F\u093E"),
                TimelineEventInfo("10 Apr, 1:00 PM", "\u0920\u0940\u0915 \u0915\u093F\u092F\u093E"),
                TimelineEventInfo("10 Apr, 2:00 PM", "\u091C\u093E\u0901\u091A \u092D\u0947\u091C\u0940"),
                TimelineEventInfo("10 Apr, 2:15 PM", "\u0938\u093F\u0938\u094D\u091F\u092E \u091C\u093E\u0901\u091A \u0915\u0930 \u0930\u0939\u093E \u0939\u0948"),
            ),
        ),
        // ── Resolved — stays until CSP acknowledges (no auto-dismiss) ──
        TaskDetail(
            id = "RST-2091",
            taskType = "RESTORE",
            currentState = "RESOLVED",
            typeIconName = "build",
            typeLabelHi = "\u0930\u093F\u0938\u094D\u091F\u094B\u0930",
            locality = "Sector 5",
            reasonTimerDisplay = "\u2713 \u0920\u0940\u0915 \u0939\u094B \u0917\u092F\u093E",
            timerState = TimerState.NORMAL,
            updateCount = 5,
            lastUpdateTime = "2:20 PM",
            serviceAddress = "H.No. 89, Sector 5, Gurugram, 122002",
            statusLabel = "\u0920\u0940\u0915 \u0939\u094B \u0917\u092F\u093E",
            timeline = listOf(
                TimelineEventInfo("10 Apr, 10:00 AM", "\u0928\u092F\u093E restore task \u092E\u093F\u0932\u093E"),
                TimelineEventInfo("10 Apr, 10:15 AM", "\u0936\u0941\u0930\u0942 \u0915\u093F\u092F\u093E"),
                TimelineEventInfo("10 Apr, 11:00 AM", "\u0920\u0940\u0915 \u0915\u093F\u092F\u093E"),
                TimelineEventInfo("10 Apr, 11:30 AM", "\u091C\u093E\u0901\u091A \u092D\u0947\u091C\u0940"),
                TimelineEventInfo("10 Apr, 2:00 PM", "\u0938\u093F\u0938\u094D\u091F\u092E \u0928\u0947 \u092A\u0941\u0937\u094D\u091F\u093F \u0915\u0940"),
                TimelineEventInfo("10 Apr, 2:20 PM", "\u0920\u0940\u0915 \u0939\u094B \u0917\u092F\u093E"),
            ),
        ),
        // ── NetBox ──
        TaskDetail(
            id = "NBX-301",
            taskType = "NETBOX",
            currentState = "PICKUP_OVERDUE",
            typeIconName = "router",
            typeLabelHi = "\u0928\u0947\u091F\u092C\u0949\u0915\u094D\u0938",
            locality = "Sector 7",
            reasonTimerDisplay = "\u0928\u0947\u091F\u092C\u0949\u0915\u094D\u0938 \u092A\u093F\u0915\u0905\u092A \u092C\u093E\u0915\u0940 \u00B7 2 \u0918\u0902\u091F\u0947 \u0926\u0947\u0930\u0940",
            timerState = TimerState.OVERDUE,
            updateCount = 1,
            lastUpdateTime = "12:00 PM",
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
            titleKey = "batch.recharge.title",
            count = 4,
            earliestDeadline = "2:30 PM",
            items = listOf(
                BatchItemData(id = "RCH-101", locality = "Sector 5", deadline = "2:30 PM", ctaLabelKey = "cta.collect"),
                BatchItemData(id = "RCH-102", locality = "Sector 8", deadline = "3:00 PM", ctaLabelKey = "cta.collect"),
                BatchItemData(id = "RCH-103", locality = "Sector 12", deadline = "4:15 PM", ctaLabelKey = "cta.collect"),
                BatchItemData(id = "RCH-104", locality = "Sector 3", deadline = "5:00 PM", ctaLabelKey = "cta.collect"),
            ),
        ),
        BatchBlockData(
            id = "BATCH-NBX-RTN-01",
            titleKey = "batch.netbox.return.title",
            count = 3,
            earliestDeadline = "Tomorrow",
            items = listOf(
                BatchItemData(id = "NBX-401", locality = "Sector 2", deadline = "Tomorrow", ctaLabelKey = "cta.confirm_return"),
                BatchItemData(id = "NBX-402", locality = "Sector 9", deadline = "Tomorrow", ctaLabelKey = "cta.confirm_return"),
                BatchItemData(id = "NBX-403", locality = "Sector 11", deadline = "Day after", ctaLabelKey = "cta.confirm_return"),
            ),
        ),
    )

    // ── Incident ──

    private val incident = IncidentBlockData(
        id = "INC-501",
        titleKey = "incident.networkIssue",
        affectedCount = 12,
        statusKey = "incident.status.open",
        ctaLabelKey = "incident.viewStatus",
    )

    // ── Banner ──

    private val banner = BannerData(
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
                    hasActiveTask = i <= 3,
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

    private val earningsData = EarningsData(
        compState = "COMP_STATE_FULL",
        earned = EarningsBucket(
            labelKey = "drill.earnings.earned",
            amount = "\u20B99,000",
            details = listOf("30 recharges \u00D7 \u20B9300", "Last recharge: 2 hours ago"),
        ),
        bonus = EarningsBucket(
            labelKey = "drill.earnings.bonus",
            stateLabel = "Good \u00B7 \u2713",
            details = listOf(
                "Tier: Good",
                "Rate: \u20B915 per recharge",
                "Eligibility: \u2713 Quality Compliant \u00B7 \u2713 SS Compliant",
                "Band: Good \u226595% \u00B7 VG \u226598% \u00B7 EXC \u226599%",
                "Last evaluated: Mar 15. Next: Apr 15.",
            ),
        ),
        adjustments = EarningsBucket(
            labelKey = "drill.earnings.adjustments",
            amount = "-\u20B9200",
            details = listOf(
                "Carry fee: NBX-301 \u00D7 3 days \u00D7 \u20B950/day = \u20B9150",
                "Late penalty: RST-2087 = \u20B950",
            ),
        ),
        tillDate = TillDateData(
            labelKey = "drill.earnings.tillDate",
            details = listOf(
                "Cumulative base: \u20B954,000",
                "Cumulative bonus: \u20B98,100",
                "Cumulative fees: -\u20B91,200",
                "Net: \u20B960,900",
                "Months active: 6",
            ),
        ),
    )

    private val qualityData = QualityData(
        compositeState = "AT_RISK",
        stateWordHi = "\u0927\u094D\u092F\u093E\u0928 \u0926\u0947\u0902",
        bonusTier = "Good",
        gateStatus = "\u2713 Eligible",
        lastEvaluated = "Mar 15",
        nextEvaluation = "Apr 15",
        domains = listOf(
            QualityDomain(name = "Installation Integrity", state = "COMPLIANT", stateLabelHi = "\u0920\u0940\u0915 \u0939\u0948", metric = "Success rate: 98%", threshold = "Threshold: \u226595%"),
            QualityDomain(name = "Service Stability", state = "AT_RISK", stateLabelHi = "\u0927\u094D\u092F\u093E\u0928 \u0926\u0947\u0902", metric = "Uptime: 93%", threshold = "Threshold: \u226595%", gap = "2% below"),
            QualityDomain(name = "Service Resolution", state = "COMPLIANT", stateLabelHi = "\u0920\u0940\u0915 \u0939\u0948", metric = "Avg resolution: 42 min", threshold = "Threshold: \u226460 min"),
            QualityDomain(name = "Complaint Experience", state = "COMPLIANT", stateLabelHi = "\u0920\u0940\u0915 \u0939\u0948", metric = "Repeat rate: 3%", threshold = "Threshold: \u22645%"),
        ),
        p15Window = P15Window(stateChange = "State changed: AT_RISK (was COMPLIANT)", countdownHours = 18, messageHi = "\u0905\u092D\u0940 \u0938\u0941\u0927\u093E\u0930\u0947\u0902"),
    )

    private val exposureData = ExposureData(
        stateWordHi = "\u0905\u091A\u094D\u091B\u093E",
        zones = listOf(
            ZoneData(
                name = "Dwarka South",
                eligibility = "AUTHORIZED",
                eligibilityLabelHi = "\u2713 Eligible",
                loadRatio = 0.86f,
                capacityLabel = "Filling up",
                activeCount = 43,
                pendingCount = 3,
                cap = 50,
                capFloor = 30,
                calibratedDate = "Mar 20",
                capChange = "\u2191 Cap increased by +5",
                classification = "ZC-A",
            ),
        ),
    )
}
