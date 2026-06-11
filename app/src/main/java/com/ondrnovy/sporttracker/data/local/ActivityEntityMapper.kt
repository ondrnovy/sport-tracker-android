package com.ondrnovy.sporttracker.data.local

import com.ondrnovy.sporttracker.data.local.entity.ActivityEntity
import com.ondrnovy.sporttracker.domain.model.Activity
import com.ondrnovy.sporttracker.domain.model.StorageType
import kotlin.time.Duration.Companion.seconds

fun ActivityEntity.toDomain(): Activity = Activity(
    id = id,
    name = name,
    place = place,
    duration = durationSeconds.seconds,
    date = date,
    storageType = StorageType.LOCAL,
    createdAt = createdAt,
)

fun Activity.toEntity(): ActivityEntity = ActivityEntity(
    id = id,
    name = name,
    place = place,
    durationSeconds = duration.inWholeSeconds,
    date = date,
    createdAt = createdAt,
)
