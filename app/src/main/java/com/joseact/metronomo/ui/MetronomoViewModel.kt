package com.joseact.metronomo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.joseact.metronomo.engine.MetronomoEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MetronomoViewModel (private val motor: MetronomoEngine): ViewModel() {

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY]!!
                val motor = MetronomoEngine(application)
                MetronomoViewModel(motor)
            }
        }
    }
    private val _estadoUi = MutableStateFlow(EstadoMetronomo())
    val estadoUi = _estadoUi.asStateFlow()

    val pulsos = motor.pulsos

    /**
     * Asegura que el nuevo valor del BPM quede en el rango definido en [EstadoMetronomo], valores
     * [EstadoMetronomo.BPM_MINIMO] y [EstadoMetronomo.BPM_MAXIMO]
     */
    fun cambiarBpm(nuevoBpm: Float) {
        val bpmSeguro = nuevoBpm.coerceIn(EstadoMetronomo.BPM_MINIMO, EstadoMetronomo.BPM_MAXIMO)
        _estadoUi.update { it.copy(bpm = bpmSeguro) }
        motor.actualizarBpm(bpmSeguro)
    }

    /**
     * Actualiza el valor de la variable [EstadoMetronomo.estaSonando]
     */
    fun alternarPlayPausa() {
        _estadoUi.update { it.copy(estaSonando = !it.estaSonando) }

        if (_estadoUi.value.estaSonando) {
            motor.iniciar(_estadoUi.value.bpm, _estadoUi.value.pulsosPorCompas)
        } else {
            motor.detener()
        }
    }

    override fun onCleared() {
        super.onCleared()
        motor.liberarRecursos()
    }

    fun cambiarCompas(compas: Int) {
        _estadoUi.update { it.copy(pulsosPorCompas = compas)}
        motor.iniciar(_estadoUi.value.bpm, _estadoUi.value.pulsosPorCompas)
        if (!_estadoUi.value.estaSonando) {
            _estadoUi.update { it.copy(estaSonando = true) }
        }
    }
}
