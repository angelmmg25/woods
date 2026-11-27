package com.example.woods.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.woods.data.remote.Lugar
import com.example.woods.data.repository.DiaPronosticado
import com.example.woods.data.repository.PronosticoRepository
import com.google.gson.JsonParseException
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException

sealed interface EstadoPronostico {
    data object Inicial : EstadoPronostico
    data object Cargando : EstadoPronostico
    data class Disponible(val dias: List<DiaPronosticado>) : EstadoPronostico
    data object Error : EstadoPronostico
}

class PronosticoViewModel(
    private val repository: PronosticoRepository,
    private val lugar: Lugar
) : ViewModel() {
    private val estado = MutableStateFlow<EstadoPronostico>(EstadoPronostico.Inicial)
    val uiState = estado.asStateFlow()

    fun consultar() {
        if (estado.value == EstadoPronostico.Cargando) return
        estado.value = EstadoPronostico.Cargando
        viewModelScope.launch {
            estado.value = try {
                EstadoPronostico.Disponible(repository.paraLugar(lugar))
            } catch (_: IOException) {
                EstadoPronostico.Error
            } catch (_: HttpException) {
                EstadoPronostico.Error
            } catch (_: JsonParseException) {
                EstadoPronostico.Error
            }
        }
    }
}
