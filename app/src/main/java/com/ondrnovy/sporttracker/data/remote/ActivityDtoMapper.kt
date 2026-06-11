package com.ondrnovy.sporttracker.data.remote

import com.ondrnovy.sporttracker.data.remote.dto.ActivityDto
import com.ondrnovy.sporttracker.domain.model.Activity
import com.ondrnovy.sporttracker.domain.model.StorageType
import kotlin.time.Duration.Companion.seconds

fun ActivityDto.toDomain(): Activity = Activity(
    id = id,
    name = name,
    place = place,
    duration = durationSeconds.seconds,
    date = date,
    storageType = StorageType.REMOTE,
    createdAt = createdAt,
)

fun Activity.toDto(): ActivityDto = ActivityDto(
    id = id,
    name = name,
    place = place,
    durationSeconds = duration.inWholeSeconds,
    date = date,
    createdAt = createdAt,
)
