package com.ondrnovy.sporttracker.data.remote

import com.ondrnovy.sporttracker.data.remote.dto.PerformanceDto
import com.ondrnovy.sporttracker.domain.model.Performance
import com.ondrnovy.sporttracker.domain.model.StorageType
import kotlin.time.Duration.Companion.seconds

fun PerformanceDto.toDomain(): Performance = Performance(
    id = id,
    name = name,
    place = place,
    duration = durationSeconds.seconds,
    storageType = StorageType.REMOTE,
    createdAt = createdAt,
)

fun Performance.toDto(): PerformanceDto = PerformanceDto(
    id = id,
    name = name,
    place = place,
    durationSeconds = duration.inWholeSeconds,
    createdAt = createdAt,
)
