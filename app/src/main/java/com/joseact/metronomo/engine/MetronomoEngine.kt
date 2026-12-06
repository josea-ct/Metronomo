package com.joseact.metronomo.engine

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class MetronomoEngine {
    private val generadorTonos = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
    private val scope = CoroutineScope(Dispatchers.Default)
    private var trabajoBucle: Job? = null

    @Volatile
    private var bpmActual: Float = 120f

    fun iniciar(bpmInicial: Float) {
        detener()
        bpmActual = bpmInicial

        trabajoBucle = scope.launch {
            var siguienteSonido = SystemClock.elapsedRealtime()

            while (isActive) {
                reproducirClick()

                val intervaloMs = (60_000 / bpmActual).toLong()
                siguienteSonido += intervaloMs

                val tiempoEspera = siguienteSonido - SystemClock.elapsedRealtime()

                if (tiempoEspera > 0) {
                    delay(tiempoEspera.milliseconds)
                }
            }
        }
    }

    fun actualizarBpm(nuevoBpm: Float) {
        bpmActual = nuevoBpm
    }

    fun detener() {
        trabajoBucle?.cancel()
        trabajoBucle = null
    }

    private fun reproducirClick() {
        generadorTonos.startTone(ToneGenerator.TONE_PROP_BEEP, 40)
    }

    fun liberarRecursos() {
        detener()
        generadorTonos.release()
    }
}