package com.ondrnovy.sporttracker.feature.list

import com.ondrnovy.sporttracker.core.mvi.UiEffect
import com.ondrnovy.sporttracker.core.mvi.UiEvent
import com.ondrnovy.sporttracker.core.mvi.UiState
import com.ondrnovy.sporttracker.domain.model.Performance
import com.ondrnovy.sporttracker.domain.model.StorageFilter

data class PerformanceListState(
    val isLoading: Boolean = true,
    val filter: StorageFilter = StorageFilter.ALL,
    val performances: List<Performance> = emptyList(),
    val isRemoteAvailable: Boolean = true,
) : UiState {
    val isEmpty: Boolean get() = !isLoading && performances.isEmpty()
}

sealed interface PerformanceListEvent : UiEvent {
    data class FilterSelected(val filter: StorageFilter) : PerformanceListEvent
    data class DeleteRequested(val performance: Performance) : PerformanceListEvent
}

sealed interface PerformanceListEffect : UiEffect {
    data class ShowMessage(val text: String) : PerformanceListEffect
}
