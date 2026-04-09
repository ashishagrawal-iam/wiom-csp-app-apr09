package com.wiom.csp.feature.home.mock


import com.wiom.csp.core.model.AssuranceChipData
import com.wiom.csp.core.model.BannerData
import com.wiom.csp.core.model.BannerSeverity
import com.wiom.csp.core.model.BatchBlockData
import com.wiom.csp.core.model.BatchItemData
import com.wiom.csp.core.model.ChipValueType
import com.wiom.csp.core.model.ExecutionMode
import com.wiom.csp.core.model.ExecutorInfo
import com.wiom.csp.core.model.IncidentBlockData
import com.wiom.csp.core.model.ProofStepInfo
import com.wiom.csp.core.model.SlotInfo
import com.wiom.csp.core.model.TaskDetail
import com.wiom.csp.core.model.TimelineEventInfo
import com.wiom.csp.core.model.TimerState

/** Mock data for Phase 1 visual verification. Replaced by API in later phases. */
object MockData {

    val chips = listOf(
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
            primaryValue = "₹9,000",
        ),
        AssuranceChipData(
            id = "exposure",
            labelKey = "chip.exposure.label",
            iconName = "location_on",
            valueType = ChipValueType.STATE,
            stateType = "AT_RISK",
        ),
    )

    val tasks = listOf(
        // Install: AWAITING_SLOT_PROPOSAL
        TaskDetail(
            id = "INS-1041",
            taskType = "INSTALL",
            currentState = "AWAITING_SLOT_PROPOSAL",
            typeIconName = "home",
            typeLabelHi = "इंस्टॉल",
            locality = "Sector 8",
            reasonTimerDisplay = "समय भेजें · 3 दिन बाकी",
            timerState = TimerState.URGENT,
            ctaLabelKey = "cta.schedule",
            executionMode = ExecutionMode.ACTION_SHEET,
            serviceAddress = "H.No. 101, Sector 8, Gurugram, 122001",
            nearestConnection = "Sector 8, ~250m",
            assignmentSource = "NEW",
            deadlineDisplay = "3 दिन बाकी",
            exitAvailable = true,
            timeline = listOf(
                TimelineEventInfo("9 Apr, 9:00 AM", "नया अनुरोध मिला"),
                TimelineEventInfo("9 Apr, 9:01 AM", "CSP को दिया गया"),
            ),
        ),
        // Install: SLOT_CONFIRMED
        TaskDetail(
            id = "INS-1042",
            taskType = "INSTALL",
            currentState = "SLOT_CONFIRMED",
            typeIconName = "home",
            typeLabelHi = "इंस्टॉल",
            locality = "Sector 12",
            reasonTimerDisplay = "कल 3-5 PM · व्यक्ति चुनें",
            timerState = TimerState.NORMAL,
            ctaLabelKey = "cta.assign",
            executionMode = ExecutionMode.ACTION_SHEET,
            serviceAddress = "H.No. 55, Sector 12, Gurugram, 122002",
            nearestConnection = "Sector 12, ~150m",
            assignmentSource = "NEW",
            slot1 = SlotInfo("शनिवार, 12 Apr", "3-5 PM", "CONFIRMED"),
            slot2 = SlotInfo("रविवार, 13 Apr", "10-12 PM", "EXPIRED"),
            deadlineDisplay = "4 दिन बाकी",
            exitAvailable = true,
        ),
        // Install: SCHEDULED (slot day)
        TaskDetail(
            id = "INS-1043",
            taskType = "INSTALL",
            currentState = "SCHEDULED",
            typeIconName = "home",
            typeLabelHi = "इंस्टॉल",
            locality = "Sector 15",
            reasonTimerDisplay = "आज 3-5 PM · शुरू करें",
            timerState = TimerState.NORMAL,
            ctaLabelKey = "cta.start_work",
            executionMode = ExecutionMode.DIRECT,
            serviceAddress = "H.No. 12, Sector 15, Gurugram, 122003",
            nearestConnection = "Sector 15, ~100m",
            assignmentSource = "NEW",
            slot1 = SlotInfo("आज", "3-5 PM", "CONFIRMED"),
            executor = ExecutorInfo("self", "अन्नू (स्वयं)", isSelf = true),
            deadlineDisplay = "आज तक",
            maskedCallAvailable = true,
            isSlotDay = true,
            exitAvailable = true,
        ),
        // Install: AWAITING_CUSTOMER_SELECTION — passive
        TaskDetail(
            id = "INS-1044",
            taskType = "INSTALL",
            currentState = "AWAITING_CUSTOMER_SELECTION",
            typeIconName = "home",
            typeLabelHi = "इंस्टॉल",
            locality = "Sector 5",
            reasonTimerDisplay = "ग्राहक चुन रहा है",
            timerState = TimerState.NORMAL,
            isPassive = true,
            serviceAddress = "H.No. 77, Sector 5, Gurugram, 122004",
            assignmentSource = "NEW",
            deadlineDisplay = "5 दिन बाकी",
        ),
        // Restore: RESPOND_NOW
        TaskDetail(
            id = "RST-2087",
            taskType = "RESTORE",
            currentState = "RESPOND_NOW",
            typeIconName = "build",
            typeLabelHi = "रिस्टोर",
            locality = "Sector 5",
            reasonTimerDisplay = "ग्राहक का नेट बंद · 12 मि. देरी",
            timerState = TimerState.OVERDUE,
            ctaLabelKey = "cta.start_work",
            executionMode = ExecutionMode.DIRECT,
            serviceAddress = "H.No. 89, Sector 5, Gurugram, 122002",
            issueType = "SERVICE_ISSUE",
            statusLabel = "जवाब बाकी",
            deadlineDisplay = "18 मिनट बाकी",
        ),
        // Restore: WORKING
        TaskDetail(
            id = "RST-2088",
            taskType = "RESTORE",
            currentState = "WORKING",
            typeIconName = "build",
            typeLabelHi = "रिस्टोर",
            locality = "Sector 3",
            reasonTimerDisplay = "3 घंटे 20 मिनट बाकी",
            timerState = TimerState.URGENT,
            ctaLabelKey = "cta.resolve",
            executionMode = ExecutionMode.DRILLDOWN_REQUIRED,
            serviceAddress = "H.No. 45, Sector 3, Gurugram, 122003",
            issueType = "SERVICE_ISSUE",
            statusLabel = "काम चल रहा है",
            deadlineDisplay = "3 घंटे 20 मिनट बाकी",
            maskedCallAvailable = true,
            proofSteps = listOf(
                ProofStepInfo(id = "device_event", labelKey = "proof.device_event", result = "PENDING", isAutomatic = true),
                ProofStepInfo(id = "system_check", labelKey = "proof.system_check", result = "PENDING", actionLabelKey = "proof.run_check"),
            ),
            resolveEnabled = false,
            executor = ExecutorInfo("self", "अन्नू (स्वयं)", isSelf = true),
            diagnoseAvailable = true,
            timeline = listOf(
                TimelineEventInfo("10 Apr, 2:00 PM", "नया restore task मिला"),
                TimelineEventInfo("10 Apr, 2:05 PM", "शुरू किया"),
            ),
        ),
        // Restore: ESCALATED_CSP_ACTIVE
        TaskDetail(
            id = "RST-2089",
            taskType = "RESTORE",
            currentState = "ESCALATED_CSP_ACTIVE",
            typeIconName = "build",
            typeLabelHi = "रिस्टोर",
            locality = "Sector 11",
            reasonTimerDisplay = "⚠ ग्राहक का नेट बंद · 45 मि. बाकी",
            timerState = TimerState.URGENT,
            ctaLabelKey = "cta.resolve",
            executionMode = ExecutionMode.DRILLDOWN_REQUIRED,
            serviceAddress = "H.No. 12, Sector 11, Gurugram, 122004",
            issueType = "INSTALLATION_DEFECT",
            statusLabel = "Escalated",
            escalationTier = 1,
            deadlineDisplay = "45 मिनट बाकी",
            maskedCallAvailable = true,
            proofSteps = listOf(
                ProofStepInfo(id = "device_event", labelKey = "proof.device_event", result = "PENDING", isAutomatic = true),
                ProofStepInfo(id = "system_check", labelKey = "proof.system_check", result = "FAIL", actionLabelKey = "proof.run_check"),
                ProofStepInfo(id = "customer_confirm", labelKey = "proof.customer_confirm", result = "PENDING", actionLabelKey = "proof.request_confirm"),
            ),
            resolveEnabled = false,
            executor = ExecutorInfo("self", "अन्नू (स्वयं)", isSelf = true),
            diagnoseAvailable = true,
        ),
        // Restore: VERIFICATION_PENDING — passive
        TaskDetail(
            id = "RST-2090",
            taskType = "RESTORE",
            currentState = "VERIFICATION_PENDING",
            typeIconName = "build",
            typeLabelHi = "रिस्टोर",
            locality = "Sector 9",
            reasonTimerDisplay = "जाँच हो रही है",
            timerState = TimerState.NORMAL,
            isPassive = true,
            serviceAddress = "H.No. 33, Sector 9, Gurugram, 122005",
            statusLabel = "जाँच हो रही है",
        ),
        // Restore: RESOLVED — auto-dismiss
        TaskDetail(
            id = "RST-2091",
            taskType = "RESTORE",
            currentState = "RESOLVED",
            typeIconName = "build",
            typeLabelHi = "रिस्टोर",
            locality = "Sector 5",
            reasonTimerDisplay = "✓ ठीक हो गया",
            timerState = TimerState.NORMAL,
            isPassive = true,
            autoDismiss = true,
            dismissAfterSeconds = 5,
            serviceAddress = "H.No. 89, Sector 5, Gurugram, 122002",
            statusLabel = "ठीक हो गया",
        ),
        // NetBox: PICKUP_OVERDUE
        TaskDetail(
            id = "NBX-301",
            taskType = "NETBOX",
            currentState = "PICKUP_OVERDUE",
            typeIconName = "router",
            typeLabelHi = "नेटबॉक्स",
            locality = "Sector 7",
            reasonTimerDisplay = "नेटबॉक्स पिकअप बाकी · 2 घंटे देरी",
            timerState = TimerState.OVERDUE,
            ctaLabelKey = "cta.details",
            executionMode = ExecutionMode.DRILLDOWN_REQUIRED,
        ),
    )

    /** Mock executors for Install action sheets */
    val mockInstallExecutors = listOf(
        ExecutorInfo("self", "अन्नू (स्वयं)", isSelf = true),
        ExecutorInfo("tech1", "राजेश"),
        ExecutorInfo("tech2", "सुनील"),
    )

    /** Mock executors for Restore action sheets */
    val mockRestoreExecutors = listOf(
        ExecutorInfo("self", "अन्नू (स्वयं)", isSelf = true),
        ExecutorInfo("tech1", "राजेश"),
    )

    val batches = listOf(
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
        // NetBox return batch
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

    val incident = IncidentBlockData(
        id = "INC-501",
        titleKey = "incident.networkIssue",
        affectedCount = 12,
        statusKey = "incident.status.open",
        ctaLabelKey = "incident.viewStatus",
    )

    val banner = BannerData(
        type = "capability_reset",
        severity = BannerSeverity.WARNING,
        textHi = "सेवा गुणवत्ता समीक्षा में — काम कम हो सकता है",
        textEn = "Quality under review — work may reduce",
        dismissible = true,
    )
}
