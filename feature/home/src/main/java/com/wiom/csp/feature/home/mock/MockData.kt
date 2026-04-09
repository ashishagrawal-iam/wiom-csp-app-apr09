package com.wiom.csp.feature.home.mock


import com.wiom.csp.core.model.AssuranceChipData
import com.wiom.csp.core.model.BannerData
import com.wiom.csp.core.model.BannerSeverity
import com.wiom.csp.core.model.BatchBlockData
import com.wiom.csp.core.model.BatchItemData
import com.wiom.csp.core.model.ChipValueType
import com.wiom.csp.core.model.ExecutionMode
import com.wiom.csp.core.model.IncidentBlockData
import com.wiom.csp.core.model.TaskCardData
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
        TaskCardData(
            id = "INS-1042",
            taskType = "INSTALL",
            currentState = "SCHEDULED",
            typeIconName = "build",
            typeLabelHi = "इंस्टॉल",
            locality = "Sector 12",
            reasonTimerDisplay = "45 मिनट में करना है",
            timerState = TimerState.NORMAL,
            ctaLabelKey = "cta.start_work",
            executionMode = ExecutionMode.DIRECT,
        ),
        TaskCardData(
            id = "RST-2087",
            taskType = "RESTORE",
            currentState = "RESPOND_NOW",
            typeIconName = "healing",
            typeLabelHi = "रिस्टोर",
            locality = "Sector 5",
            reasonTimerDisplay = "ग्राहक का नेट बंद · 12 मि. देरी",
            timerState = TimerState.OVERDUE,
            ctaLabelKey = "cta.start_work",
            executionMode = ExecutionMode.DIRECT,

        ),
        TaskCardData(
            id = "INS-1043",
            taskType = "INSTALL",
            currentState = "AWAITING_SLOT",
            typeIconName = "build",
            typeLabelHi = "इंस्टॉल",
            locality = "Sector 8",
            reasonTimerDisplay = "समय तय करें",
            timerState = TimerState.URGENT,
            ctaLabelKey = "cta.schedule",
            executionMode = ExecutionMode.ACTION_SHEET,
        ),
        TaskCardData(
            id = "RST-2088",
            taskType = "RESTORE",
            currentState = "RESOLVED",
            typeIconName = "healing",
            typeLabelHi = "रिस्टोर",
            locality = "Sector 3",
            reasonTimerDisplay = "ठीक हो गया",
            timerState = TimerState.NORMAL,
            isPassive = true,
            autoDismiss = true,
            dismissAfterSeconds = 5,
        ),
        // NetBox individual task card — overdue pickup
        TaskCardData(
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
