package com.wiom.csp.feature.home.viewmodel

import androidx.lifecycle.ViewModel
import com.wiom.csp.core.model.AssuranceChipData
import com.wiom.csp.core.model.TaskCardData
import com.wiom.csp.feature.home.mock.MockData
import com.wiom.csp.feature.home.ui.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Phase 1: mock data. Replaced by repository in later phases.
        _uiState.value = HomeUiState.Success(
            cspName = "Rajesh Kumar",
            roleLabel = "एडमिन",
            cspId = "CSP-1042",
            chips = MockData.chips,
            tasks = MockData.tasks,
            batches = MockData.batches,
            incidents = listOf(MockData.incident),
            banner = MockData.banner,
        )
    }

    fun onCtaClick(card: TaskCardData) {
        // Phase 1: show toast feedback
        updateSuccess { it.copy(toastMessage = "${card.typeLabelHi} #${card.id} — action sent") }
    }

    fun onCardBodyClick(card: TaskCardData) {
        // Phase 1: no-op, drilldown connected in Phase 2-3
    }

    private val _selectedChip = MutableStateFlow<AssuranceChipData?>(null)
    val selectedChip: StateFlow<AssuranceChipData?> = _selectedChip.asStateFlow()

    fun onChipClick(chip: AssuranceChipData) {
        _selectedChip.value = chip
    }

    fun onDismissDrilldown() {
        _selectedChip.value = null
    }

    fun onDismissBanner() {
        updateSuccess { it.copy(showBanner = false) }
    }

    fun onDismissToast() {
        updateSuccess { it.copy(toastMessage = null) }
    }

    fun onRetry() {
        // Re-load mock data
        _uiState.value = HomeUiState.Success(
            cspName = "Rajesh Kumar",
            roleLabel = "एडमिन",
            cspId = "CSP-1042",
            chips = MockData.chips,
            tasks = MockData.tasks,
            batches = MockData.batches,
            incidents = listOf(MockData.incident),
            banner = MockData.banner,
        )
    }

    private fun updateSuccess(transform: (HomeUiState.Success) -> HomeUiState.Success) {
        _uiState.update { current ->
            if (current is HomeUiState.Success) transform(current) else current
        }
    }
}
