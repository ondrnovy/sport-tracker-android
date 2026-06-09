package com.ondrnovy.sporttracker.data.local

import com.ondrnovy.sporttracker.data.local.entity.PerformanceEntity
import com.ondrnovy.sporttracker.domain.model.Performance
import com.ondrnovy.sporttracker.domain.model.StorageType
import kotlin.time.Duration.Companion.seconds

fun PerformanceEntity.toDomain(): Performance = Performance(
    id = id,
    name = name,
    place = place,
    duration = durationSeconds.seconds,
    storageType = StorageType.LOCAL,
    createdAt = createdAt,
)

fun Performance.toEntity(): PerformanceEntity = PerformanceEntity(
    id = id,
    name = name,
    place = place,
    durationSeconds = duration.inWholeSeconds,
    createdAt = createdAt,
)
