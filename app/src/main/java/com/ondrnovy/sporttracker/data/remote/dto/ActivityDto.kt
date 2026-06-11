package com.ondrnovy.sporttracker.data.remote.dto

/**
 * Firestore document shape. All properties carry defaults so Firestore can instantiate
 * the class through its no-arg constructor when deserialising snapshots.
 */
data class ActivityDto(
    val id: String = "",
    val name: String = "",
    val place: String = "",
    val durationSeconds: Long = 0L,
    val date: Long = 0L,
    val createdAt: Long = 0L,
)
