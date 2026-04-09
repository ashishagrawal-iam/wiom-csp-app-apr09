package com.wiom.csp.feature.home.mock

import com.wiom.csp.core.model.ConnectionGroup
import com.wiom.csp.core.model.ConnectionRow
import com.wiom.csp.core.model.EarningsBucket
import com.wiom.csp.core.model.EarningsData
import com.wiom.csp.core.model.ExposureData
import com.wiom.csp.core.model.P15Window
import com.wiom.csp.core.model.QualityData
import com.wiom.csp.core.model.QualityDomain
import com.wiom.csp.core.model.TillDateData
import com.wiom.csp.core.model.ZoneData

object MockDrilldownData {

    val connectionGroups = listOf(
        ConnectionGroup(
            name = "Active",
            count = 45,
            actionHint = "3 recharge pending",
            connections = (1..20).map { i ->
                ConnectionRow(
                    id = "CN-${4000 + i}",
                    locality = "सेक्टर ${i % 15 + 1}",
                    statusDetail = when {
                        i <= 3 -> "⚡ Recharge pending"
                        i <= 5 -> "⚠ ${6 - i} दिन बाकी"
                        else -> "✅ ${i + 10} दिन बाकी"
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
                ConnectionRow("CN-4051", "सेक्टर 3", "⚡ Recharge instruction pending", "info"),
                ConnectionRow("CN-4052", "सेक्टर 7", "Expired — awaiting customer", "secondary"),
                ConnectionRow("CN-4053", "सेक्टर 11", "Expired — awaiting customer", "secondary"),
            ),
        ),
        ConnectionGroup(
            name = "Deactivating",
            count = 1,
            connections = listOf(
                ConnectionRow("CN-4061", "सेक्टर 2", "Deactivation in progress", "secondary"),
            ),
        ),
        ConnectionGroup(
            name = "Install pending",
            count = 2,
            connections = listOf(
                ConnectionRow("CN-4071", "सेक्टर 8", "Install pending", "secondary"),
                ConnectionRow("CN-4072", "सेक्टर 12", "Install pending", "secondary"),
            ),
        ),
    )

    val earningsData = EarningsData(
        compState = "COMP_STATE_FULL",
        earned = EarningsBucket(
            labelKey = "drill.earnings.earned",
            amount = "₹9,000",
            details = listOf(
                "30 recharges × ₹300",
                "Last recharge: 2 hours ago",
            ),
        ),
        bonus = EarningsBucket(
            labelKey = "drill.earnings.bonus",
            stateLabel = "Good · ✓",
            details = listOf(
                "Tier: Good",
                "Rate: ₹15 per recharge",
                "Eligibility: ✓ Quality Compliant · ✓ SS Compliant",
                "Band: Good ≥95% · VG ≥98% · EXC ≥99%",
                "Last evaluated: Mar 15. Next: Apr 15.",
            ),
        ),
        adjustments = EarningsBucket(
            labelKey = "drill.earnings.adjustments",
            amount = "-₹200",
            details = listOf(
                "Carry fee: NBX-301 × 3 days × ₹50/day = ₹150",
                "Late penalty: RST-2087 = ₹50",
            ),
        ),
        tillDate = TillDateData(
            labelKey = "drill.earnings.tillDate",
            details = listOf(
                "Cumulative base: ₹54,000",
                "Cumulative bonus: ₹8,100",
                "Cumulative fees: -₹1,200",
                "Net: ₹60,900",
                "Months active: 6",
            ),
        ),
    )

    val qualityData = QualityData(
        compositeState = "AT_RISK",
        stateWordHi = "ध्यान दें",
        bonusTier = "Good",
        gateStatus = "✓ Eligible",
        lastEvaluated = "Mar 15",
        nextEvaluation = "Apr 15",
        domains = listOf(
            QualityDomain(
                name = "Installation Integrity",
                state = "COMPLIANT",
                stateLabelHi = "ठीक है",
                metric = "Success rate: 98%",
                threshold = "Threshold: ≥95%",
            ),
            QualityDomain(
                name = "Service Stability",
                state = "AT_RISK",
                stateLabelHi = "ध्यान दें",
                metric = "Uptime: 93%",
                threshold = "Threshold: ≥95%",
                gap = "2% below",
            ),
            QualityDomain(
                name = "Service Resolution",
                state = "COMPLIANT",
                stateLabelHi = "ठीक है",
                metric = "Avg resolution: 42 min",
                threshold = "Threshold: ≤60 min",
            ),
            QualityDomain(
                name = "Complaint Experience",
                state = "COMPLIANT",
                stateLabelHi = "ठीक है",
                metric = "Repeat rate: 3%",
                threshold = "Threshold: ≤5%",
            ),
        ),
        p15Window = P15Window(
            stateChange = "State changed: AT_RISK (was COMPLIANT)",
            countdownHours = 18,
            messageHi = "अभी सुधारें",
        ),
    )

    val exposureData = ExposureData(
        stateWordHi = "अच्छा",
        zones = listOf(
            ZoneData(
                name = "Dwarka South",
                eligibility = "AUTHORIZED",
                eligibilityLabelHi = "✓ Eligible",
                loadRatio = 0.86f,
                capacityLabel = "Filling up",
                activeCount = 43,
                pendingCount = 3,
                cap = 50,
                capFloor = 30,
                calibratedDate = "Mar 20",
                capChange = "↑ Cap increased by +5",
                classification = "ZC-A",
            ),
        ),
    )
}
