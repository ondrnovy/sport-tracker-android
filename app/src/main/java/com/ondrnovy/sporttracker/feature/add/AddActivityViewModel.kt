package com.ondrnovy.sporttracker.feature.add

import com.ondrnovy.sporttracker.core.mvi.MviViewModel
import com.ondrnovy.sporttracker.domain.model.Activity
import com.ondrnovy.sporttracker.domain.usecase.AddActivityUseCase
import com.ondrnovy.sporttracker.domain.usecase.IsRemoteAvailableUseCase
import com.ondrnovy.sporttracker.domain.validation.ValidateActivityInput
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

@HiltViewModel
class AddActivityViewModel @Inject constructor(
    private val addActivity: AddActivityUseCase,
    private val validateInput: ValidateActivityInput,
    isRemoteAvailable: IsRemoteAvailableUseCase,
) : MviViewModel<AddActivityState, AddActivityEvent, AddActivityEffect>(
    AddActivityState(isRemoteAvailable = isRemoteAvailable()),
) {

    override suspend fun handleEvent(event: AddActivityEvent) {
        when (event) {
            is AddActivityEvent.NameChanged ->
                setState { copy(name = event.value, errors = errors.copy(name = null)) }

            is AddActivityEvent.PlaceChanged ->
                setState { copy(place = event.value, errors = errors.copy(place = null)) }

            is AddActivityEvent.HoursChanged ->
                setState { copy(hours = boundDurationField(event.value, MAX_HOURS), errors = errors.copy(duration = null)) }

            is AddActivityEvent.MinutesChanged ->
                setState { copy(minutes = boundDurationField(event.value, MAX_MINUTES), errors = errors.copy(duration = null)) }

            is AddActivityEvent.DateChanged ->
                setState { copy(date = event.millis) }

            is AddActivityEvent.StorageTypeChanged ->
                setState { copy(storageType = event.value) }

            AddActivityEvent.SaveClicked -> save()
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
        val activity = Activity(
            id = UUID.randomUUID().toString(),
            name = state.name.trim(),
            place = state.place.trim(),
            duration = duration,
            date = state.date,
            storageType = state.storageType,
            createdAt = System.currentTimeMillis(),
        )
        addActivity(activity)
            .onSuccess { sendEffect(AddActivityEffect.Saved(state.storageType)) }
            .onFailure {
                setState { copy(isSaving = false) }
                sendEffect(AddActivityEffect.ShowMessage(it.userMessage()))
            }
    }
}

private const val MAX_HOURS = 23
private const val MAX_MINUTES = 59

private fun AddActivityState.toDuration(): Duration =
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
    message ?: "Couldn't save the activity. Please try again."
