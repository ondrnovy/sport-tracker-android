package com.ondrnovy.sporttracker.feature.list

import androidx.annotation.StringRes
import com.ondrnovy.sporttracker.core.mvi.UiEffect
import com.ondrnovy.sporttracker.core.mvi.UiEvent
import com.ondrnovy.sporttracker.core.mvi.UiState
import com.ondrnovy.sporttracker.domain.model.Activity
import com.ondrnovy.sporttracker.domain.model.StorageFilter

data class ActivityListState(
    val isLoading: Boolean = true,
    val filter: StorageFilter = StorageFilter.ALL,
    val activities: List<Activity> = emptyList(),
    val isRemoteAvailable: Boolean = true,
) : UiState {
    val isEmpty: Boolean get() = !isLoading && activities.isEmpty()
}

sealed interface ActivityListEvent : UiEvent {
    data class FilterSelected(val filter: StorageFilter) : ActivityListEvent
    data class DeleteRequested(val activity: Activity) : ActivityListEvent
}

sealed interface ActivityListEffect : UiEffect {
    data class ShowMessage(@StringRes val messageResId: Int) : ActivityListEffect
}
