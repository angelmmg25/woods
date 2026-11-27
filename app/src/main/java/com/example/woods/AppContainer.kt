package com.example.woods

import android.content.Context
import android.util.Log
import com.example.woods.data.remote.OpenMeteoApi
import com.example.woods.data.remote.UsuariosApi
import com.example.woods.data.repository.PronosticoRepository
import com.example.woods.data.repository.UsuariosRepository
import com.example.woods.data.local.WoodsDatabase
import com.example.woods.data.local.ObservationPhotoStore
import com.example.woods.data.local.ObservationLocationClient
import com.example.woods.data.repository.ObservationRepository
import com.example.woods.data.repository.SolutionRepository

class AppContainer(context: Context) {
    init {
        if (BuildConfig.DEBUG) Log.i("WoodsUsuarios", "API de Usuarios: ${BuildConfig.USUARIOS_API_URL}")
    }

    val usuariosRepository = UsuariosRepository(
        BuildConfig.USUARIOS_API_URL.takeIf { it.isNotBlank() }?.let { UsuariosApi.crear(it) }
    )
    val pronosticoRepository by lazy { PronosticoRepository(OpenMeteoApi.crear()) }
    val solutionRepository = SolutionRepository()
    private val database = WoodsDatabase.getDatabase(context.applicationContext)
    val observationLocationClient = ObservationLocationClient(context.applicationContext)
    val observationPhotoStore = ObservationPhotoStore(context.applicationContext)
    val observationRepository = ObservationRepository(database.observationDao(), observationPhotoStore)
}
