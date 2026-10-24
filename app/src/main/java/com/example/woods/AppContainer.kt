package com.example.woods

import android.content.Context
import com.example.woods.data.local.WoodsDatabase
import com.example.woods.data.local.ObservationPhotoStore
import com.example.woods.data.local.ObservationLocationClient
import com.example.woods.data.repository.ObservationRepository
import com.example.woods.data.repository.SolutionRepository

class AppContainer(context: Context) {
    val solutionRepository = SolutionRepository()
    private val database = WoodsDatabase.getDatabase(context.applicationContext)
    val observationLocationClient = ObservationLocationClient(context.applicationContext)
    val observationPhotoStore = ObservationPhotoStore(context.applicationContext)
    val observationRepository = ObservationRepository(database.observationDao(), observationPhotoStore)
}
