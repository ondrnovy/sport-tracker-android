package com.ondrnovy.sporttracker.feature.list

import androidx.lifecycle.viewModelScope
import com.ondrnovy.sporttracker.core.mvi.MviViewModel
import com.ondrnovy.sporttracker.domain.model.StorageFilter
import com.ondrnovy.sporttracker.domain.usecase.DeletePerformanceUseCase
import com.ondrnovy.sporttracker.domain.usecase.IsRemoteAvailableUseCase
import com.ondrnovy.sporttracker.domain.usecase.ObservePerformancesUseCase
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
class PerformanceListViewModel @Inject constructor(
    observePerformances: ObservePerformancesUseCase,
    isRemoteAvailable: IsRemoteAvailableUseCase,
    private val deletePerformance: DeletePerformanceUseCase,
) : MviViewModel<PerformanceListState, PerformanceListEvent, PerformanceListEffect>(
    PerformanceListState(isRemoteAvailable = isRemoteAvailable()),
) {

    private val filter = MutableStateFlow(StorageFilter.ALL)

    init {
        filter
            .flatMapLatest { selected -> observePerformances(selected) }
            .onEach { items ->
                setState { copy(isLoading = false, performances = items) }
            }
            .catch {
                setState { copy(isLoading = false, performances = emptyList()) }
                sendEffect(PerformanceListEffect.ShowMessage("Couldn't load remote records."))
            }
            .launchIn(viewModelScope)
    }

    override suspend fun handleEvent(event: PerformanceListEvent) {
        when (event) {
            is PerformanceListEvent.FilterSelected -> {
                setState { copy(filter = event.filter) }
                filter.value = event.filter
            }

            is PerformanceListEvent.DeleteRequested -> {
                deletePerformance(event.performance).onFailure {
                    sendEffect(PerformanceListEffect.ShowMessage("Couldn't delete the record."))
                }
            }
        }
    }
}
