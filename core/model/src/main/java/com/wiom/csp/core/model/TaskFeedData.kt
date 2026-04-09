package com.wiom.csp.core.model

/**
 * Response data classes for the TaskRepository.
 * All referenced types (TaskDetail, AssuranceChipData, etc.) already live in core/model.
 */

data class TaskFeedData(
    val cspName: String,
    val roleLabel: String,
    val cspId: String,
    val tasks: List<TaskDetail>,
    val batches: List<BatchBlockData>,
    val incidents: List<IncidentBlockData>,
    val banner: BannerData?,
    val installExecutors: List<ExecutorInfo>,
    val restoreExecutors: List<ExecutorInfo>,
)

data class AssuranceData(
    val chips: List<AssuranceChipData>,
    val connectionGroups: List<ConnectionGroup>,
    val earningsData: EarningsData,
    val qualityData: QualityData,
    val exposureData: ExposureData,
)
