package com.example.woods.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.woods.data.model.Observation

@Entity(tableName = "observations")
data class ObservationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val treeId: String?,
    val notes: String,
    val photoPath: String?,
    val latitude: Double?,
    val longitude: Double?,
    val locationAccuracyMeters: Float?,
    val createdAt: Long
)

fun ObservationEntity.toModel(): Observation {
    return Observation(
        id = id,
        title = title,
        treeId = treeId,
        notes = notes,
        photoPath = photoPath,
        latitude = latitude,
        longitude = longitude,
        locationAccuracyMeters = locationAccuracyMeters,
        createdAt = createdAt
    )
}

fun Observation.toEntity(): ObservationEntity {
    return ObservationEntity(
        id = id,
        title = title,
        treeId = treeId,
        notes = notes,
        photoPath = photoPath,
        latitude = latitude,
        longitude = longitude,
        locationAccuracyMeters = locationAccuracyMeters,
        createdAt = createdAt
    )
}