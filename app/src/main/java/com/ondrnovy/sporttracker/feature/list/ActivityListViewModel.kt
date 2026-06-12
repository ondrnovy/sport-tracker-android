package com.ondrnovy.sporttracker.feature.list

import androidx.lifecycle.viewModelScope
import com.ondrnovy.sporttracker.R
import com.ondrnovy.sporttracker.core.mvi.MviViewModel
import com.ondrnovy.sporttracker.domain.model.StorageFilter
import com.ondrnovy.sporttracker.domain.usecase.DeleteActivityUseCase
import com.ondrnovy.sporttracker.domain.usecase.IsRemoteAvailableUseCase
import com.ondrnovy.sporttracker.domain.usecase.ObserveActivitiesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ActivityListViewModel @Inject constructor(
    observeActivities: ObserveActivitiesUseCase,
    isRemoteAvailable: IsRemoteAvailableUseCase,
    private val deleteActivity: DeleteActivityUseCase,
) : MviViewModel<ActivityListState, ActivityListEvent, ActivityListEffect>(
    ActivityListState(isRemoteAvailable = isRemoteAvailable()),
) {

    private val filter = MutableStateFlow(StorageFilter.ALL)

    init {
        filter
            .flatMapLatest { selected -> observeActivities(selected) }
            .onEach { items ->
                setState { copy(isLoading = false, activities = items) }
            }
            .catch {
                setState { copy(isLoading = false, activities = emptyList()) }
                sendEffect(ActivityListEffect.ShowMessage(R.string.error_load_remote))
            }
            .launchIn(viewModelScope)
    }

    override suspend fun handleEvent(event: ActivityListEvent) {
        when (event) {
            is ActivityListEvent.FilterSelected -> {
                setState { copy(filter = event.filter) }
                filter.value = event.filter
            }

            is ActivityListEvent.DeleteRequested -> {
                deleteActivity(event.activity).onFailure {
                    sendEffect(ActivityListEffect.ShowMessage(R.string.error_delete))
                }
            }
        }
    }
}
