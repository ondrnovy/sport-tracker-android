package com.ondrnovy.sporttracker.domain.validation

/** Reason a single form field failed validation. The UI maps these to localised text. */
enum class FieldError {
    REQUIRED,
    MUST_BE_POSITIVE,
}

/** Per-field validation outcome for the add-performance form. */
data class PerformanceFormErrors(
    val name: FieldError? = null,
    val place: FieldError? = null,
    val duration: FieldError? = null,
) {
    val isValid: Boolean get() = name == null && place == null && duration == null
}
