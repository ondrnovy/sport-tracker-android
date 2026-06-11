package com.ondrnovy.sporttracker.domain.model

import kotlin.time.Duration

/**
 * A single recorded sport activity. This is the model the whole app speaks in –
 * the data layer maps Room entities and Firestore documents onto it, and the UI
 * never sees anything else.
 */
data class Activity(
    val id: String,
    val name: String,
    val place: String,
    val duration: Duration,
    /** UTC-midnight epoch millis of the day the activity took place (user-chosen). */
    val date: Long,
    val storageType: StorageType,
    /** Epoch millis when the record was logged – used for stable ordering within a day. */
    val createdAt: Long,
)
