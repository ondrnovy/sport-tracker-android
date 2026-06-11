package com.ondrnovy.sporttracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room representation of a locally stored activity. Every row in this table is, by
 * definition, [com.ondrnovy.sporttracker.domain.model.StorageType.LOCAL], so the storage
 * type is not persisted here – it is assigned during mapping.
 */
@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey val id: String,
    val name: String,
    val place: String,
    val durationSeconds: Long,
    val date: Long,
    val createdAt: Long,
)
