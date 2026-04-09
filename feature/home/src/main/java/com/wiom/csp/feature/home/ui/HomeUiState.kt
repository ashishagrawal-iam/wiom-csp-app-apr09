package com.wiom.csp.feature.home.ui

import com.wiom.csp.core.model.AssuranceChipData
import com.wiom.csp.core.model.BannerData
import com.wiom.csp.core.model.BatchBlockData
import com.wiom.csp.core.model.IncidentBlockData
import com.wiom.csp.core.model.TaskDetail

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(
        val cspName: String,
        val roleLabel: String,
        val cspId: String,
        val chips: List<AssuranceChipData>,
        val tasks: List<TaskDetail>,
        val batches: List<BatchBlockData> = emptyList(),
        val incidents: List<IncidentBlockData> = emptyList(),
        val banner: BannerData?,
        val showBanner: Boolean = true,
        val toastMessage: String? = null,
    ) : HomeUiState
    data class Error(val message: String) : HomeUiState
}
