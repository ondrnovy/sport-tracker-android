package com.ondrnovy.sporttracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room representation of a locally stored performance. Every row in this table is, by
 * definition, [com.ondrnovy.sporttracker.domain.model.StorageType.LOCAL], so the storage
 * type is not persisted here – it is assigned during mapping.
 */
@Entity(tableName = "performances")
data class PerformanceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val place: String,
    val durationSeconds: Long,
    val createdAt: Long,
)
