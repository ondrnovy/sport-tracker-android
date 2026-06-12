package com.ondrnovy.sporttracker.feature.add

import androidx.annotation.StringRes
import com.ondrnovy.sporttracker.core.mvi.UiEffect
import com.ondrnovy.sporttracker.core.mvi.UiEvent
import com.ondrnovy.sporttracker.core.mvi.UiState
import com.ondrnovy.sporttracker.core.ui.util.todayUtcMillis
import com.ondrnovy.sporttracker.domain.model.StorageType
import com.ondrnovy.sporttracker.domain.validation.ActivityFormErrors

data class AddActivityState(
    val name: String = "",
    val place: String = "",
    val hours: String = "",
    val minutes: String = "",
    val date: Long = todayUtcMillis(),
    val storageType: StorageType = StorageType.LOCAL,
    val errors: ActivityFormErrors = ActivityFormErrors(),
    val isSaving: Boolean = false,
    val isRemoteAvailable: Boolean = true,
) : UiState

sealed interface AddActivityEvent : UiEvent {
    data class NameChanged(val value: String) : AddActivityEvent
    data class PlaceChanged(val value: String) : AddActivityEvent
    data class HoursChanged(val value: String) : AddActivityEvent
    data class MinutesChanged(val value: String) : AddActivityEvent
    data class DateChanged(val millis: Long) : AddActivityEvent
    data class StorageTypeChanged(val value: StorageType) : AddActivityEvent
    data object SaveClicked : AddActivityEvent
}

sealed interface AddActivityEffect : UiEffect {
    /** Save succeeded – the screen should navigate back to the list. */
    data class Saved(val storageType: StorageType) : AddActivityEffect
    data class ShowMessage(@StringRes val messageResId: Int) : AddActivityEffect
}
