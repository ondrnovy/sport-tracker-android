package com.ondrnovy.sporttracker.feature.add

import com.ondrnovy.sporttracker.core.mvi.MviViewModel
import com.ondrnovy.sporttracker.domain.model.Performance
import com.ondrnovy.sporttracker.domain.usecase.AddPerformanceUseCase
import com.ondrnovy.sporttracker.domain.usecase.IsRemoteAvailableUseCase
import com.ondrnovy.sporttracker.domain.validation.ValidatePerformanceInput
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

@HiltViewModel
class AddPerformanceViewModel @Inject constructor(
    private val addPerformance: AddPerformanceUseCase,
    private val validateInput: ValidatePerformanceInput,
    isRemoteAvailable: IsRemoteAvailableUseCase,
) : MviViewModel<AddPerformanceState, AddPerformanceEvent, AddPerformanceEffect>(
    AddPerformanceState(isRemoteAvailable = isRemoteAvailable()),
) {

    override suspend fun handleEvent(event: AddPerformanceEvent) {
        when (event) {
            is AddPerformanceEvent.NameChanged ->
                setState { copy(name = event.value, errors = errors.copy(name = null)) }

            is AddPerformanceEvent.PlaceChanged ->
                setState { copy(place = event.value, errors = errors.copy(place = null)) }

            is AddPerformanceEvent.HoursChanged ->
                setState { copy(hours = event.value.digitsOnly(), errors = errors.copy(duration = null)) }

            is AddPerformanceEvent.MinutesChanged ->
                setState { copy(minutes = event.value.digitsOnly(), errors = errors.copy(duration = null)) }

            is AddPerformanceEvent.StorageTypeChanged ->
                setState { copy(storageType = event.value) }

            AddPerformanceEvent.SaveClicked -> save()
        }
    }

    private suspend fun save() {
        val state = currentState
        val duration = state.toDuration()
        val errors = validateInput(state.name, state.place, duration)
        if (!errors.isValid) {
            setState { copy(errors = errors) }
            return
        }

        setState { copy(isSaving = true) }
        val performance = Performance(
            id = UUID.randomUUID().toString(),
            name = state.name.trim(),
            place = state.place.trim(),
            duration = duration,
            storageType = state.storageType,
            createdAt = System.currentTimeMillis(),
        )
        addPerformance(performance)
            .onSuccess { sendEffect(AddPerformanceEffect.Saved(state.storageType)) }
            .onFailure {
                setState { copy(isSaving = false) }
                sendEffect(AddPerformanceEffect.ShowMessage(it.userMessage()))
            }
    }
}

private fun AddPerformanceState.toDuration(): Duration =
    (hours.toLongOrNull() ?: 0L).hours + (minutes.toLongOrNull() ?: 0L).minutes

private fun String.digitsOnly(): String = filter { it.isDigit() }.take(4)

private fun Throwable.userMessage(): String =
    message ?: "Couldn't save the performance. Please try again."
