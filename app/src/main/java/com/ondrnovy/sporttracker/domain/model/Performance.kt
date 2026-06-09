package com.ondrnovy.sporttracker.domain.model

import kotlin.time.Duration

/**
 * A single recorded sport activity. This is the model the whole app speaks in –
 * the data layer maps Room entities and Firestore documents onto it, and the UI
 * never sees anything else.
 */
data class Performance(
    val id: String,
    val name: String,
    val place: String,
    val duration: Duration,
    val storageType: StorageType,
    val createdAt: Long,
)
