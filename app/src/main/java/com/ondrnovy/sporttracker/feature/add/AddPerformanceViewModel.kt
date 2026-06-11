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
                setState { copy(hours = boundDurationField(event.value, MAX_HOURS), errors = errors.copy(duration = null)) }

            is AddPerformanceEvent.MinutesChanged ->
                setState { copy(minutes = boundDurationField(event.value, MAX_MINUTES), errors = errors.copy(duration = null)) }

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

private const val MAX_HOURS = 23
private const val MAX_MINUTES = 59

private fun AddPerformanceState.toDuration(): Duration =
    (hours.toLongOrNull() ?: 0L).hours + (minutes.toLongOrNull() ?: 0L).minutes

/**
 * Keeps a duration sub-field within a valid range as the user types, so an invalid value
 * (e.g. 75 minutes) can never reach the state. Non-digits are dropped, an empty field is
 * preserved so it can be cleared, and anything above [max] is clamped down to it.
 */
internal fun boundDurationField(input: String, max: Int): String {
    val digits = input.filter { it.isDigit() }
    if (digits.isEmpty()) return ""
    val value = digits.toLongOrNull() ?: return ""
    return value.coerceIn(0, max.toLong()).toString()
}

private fun Throwable.userMessage(): String =
    message ?: "Couldn't save the performance. Please try again."
