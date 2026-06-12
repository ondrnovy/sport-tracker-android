package com.ondrnovy.sporttracker.feature.list

import androidx.lifecycle.viewModelScope
import com.ondrnovy.sporttracker.R
import com.ondrnovy.sporttracker.core.mvi.MviViewModel
import com.ondrnovy.sporttracker.domain.usecase.DeleteActivityUseCase
import com.ondrnovy.sporttracker.domain.usecase.IsRemoteAvailableUseCase
import com.ondrnovy.sporttracker.domain.usecase.ObserveActivitiesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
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

    init {
        // The data subscription is derived from the single source of truth (state.filter),
        // so there is no separate filter holder to keep in sync.
        state
            .map { it.filter }
            .distinctUntilChanged()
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
            is ActivityListEvent.FilterSelected ->
                setState { copy(filter = event.filter) }

            is ActivityListEvent.DeleteRequested -> {
                deleteActivity(event.activity).onFailure {
                    sendEffect(ActivityListEffect.ShowMessage(R.string.error_delete))
                }
            }
        }
    }
}
