package com.ondrnovy.sporttracker.feature.add

import com.ondrnovy.sporttracker.core.mvi.UiEffect
import com.ondrnovy.sporttracker.core.mvi.UiEvent
import com.ondrnovy.sporttracker.core.mvi.UiState
import com.ondrnovy.sporttracker.domain.model.StorageType
import com.ondrnovy.sporttracker.domain.validation.PerformanceFormErrors

data class AddPerformanceState(
    val name: String = "",
    val place: String = "",
    val hours: String = "",
    val minutes: String = "",
    val storageType: StorageType = StorageType.LOCAL,
    val errors: PerformanceFormErrors = PerformanceFormErrors(),
    val isSaving: Boolean = false,
    val isRemoteAvailable: Boolean = true,
) : UiState

sealed interface AddPerformanceEvent : UiEvent {
    data class NameChanged(val value: String) : AddPerformanceEvent
    data class PlaceChanged(val value: String) : AddPerformanceEvent
    data class HoursChanged(val value: String) : AddPerformanceEvent
    data class MinutesChanged(val value: String) : AddPerformanceEvent
    data class StorageTypeChanged(val value: StorageType) : AddPerformanceEvent
    data object SaveClicked : AddPerformanceEvent
}

sealed interface AddPerformanceEffect : UiEffect {
    /** Save succeeded – the screen should navigate back to the list. */
    data class Saved(val storageType: StorageType) : AddPerformanceEffect
    data class ShowMessage(val text: String) : AddPerformanceEffect
}
