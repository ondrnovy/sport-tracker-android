package com.ondrnovy.sporttracker.domain.validation

import javax.inject.Inject
import kotlin.time.Duration

/** Pure, framework-free validation of the add-performance form. */
class ValidatePerformanceInput @Inject constructor() {

    operator fun invoke(
        name: String,
        place: String,
        duration: Duration,
    ): PerformanceFormErrors = PerformanceFormErrors(
        name = FieldError.REQUIRED.takeIf { name.isBlank() },
        place = FieldError.REQUIRED.takeIf { place.isBlank() },
        duration = FieldError.MUST_BE_POSITIVE.takeIf { duration <= Duration.ZERO },
    )
}
