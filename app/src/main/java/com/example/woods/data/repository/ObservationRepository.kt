package com.example.woods.data.repository

import com.example.woods.data.local.ObservationDao
import com.example.woods.data.local.ObservationPhotoStore
import com.example.woods.data.local.toEntity
import com.example.woods.data.local.toModel
import com.example.woods.data.model.Observation
import com.example.woods.data.model.ObservationLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObservationRepository(
    private val dao: ObservationDao,
    private val photoStore: ObservationPhotoStore
) {
    fun observeForSolution(solutionId: String): Flow<List<Observation>> =
        dao.observeBySolution(solutionId).map { observations -> observations.map { it.toModel() } }

    suspend fun save(solutionId: String, title: String, notes: String, photoPath: String? = null, location: ObservationLocation? = null): Long {
        require(photoPath == null || photoStore.isReady(photoPath)) { "Photo is not available" }
        return dao.insert(Observation(
            title = title.trim(),
            treeId = solutionId,
            notes = notes.trim(),
            photoPath = photoPath,
            latitude = location?.latitude,
            longitude = location?.longitude,
            locationAccuracyMeters = location?.accuracyMeters
        ).toEntity())
    }

    suspend fun delete(solutionId: String, observationId: Long): Boolean {
        val observation = dao.findById(observationId) ?: return false
        if (observation.treeId != solutionId) return false
        val deleted = dao.deleteForSolution(observationId, solutionId) > 0
        // Only remove the attached file after the database confirms deletion.
        if (deleted) photoStore.deletePhoto(observation.photoPath)
        return deleted
    }
}
