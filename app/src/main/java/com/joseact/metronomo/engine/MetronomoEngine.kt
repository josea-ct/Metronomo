package com.joseact.metronomo.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Process
import android.os.SystemClock
import com.joseact.metronomo.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class MetronomoEngine (context: Context) {
    private val scope = CoroutineScope(Dispatchers.Default)
    private var trabajoBucle: Job? = null

    private val audioAtributes =
        AudioAttributes
        .Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

    private val soundPool =
        SoundPool
            .Builder()
            .setMaxStreams(2)
            .setAudioAttributes(audioAtributes)
            .build()

    private val sonidoNormal: Int = soundPool.load(context, R.raw.metronomo_pulso_sin_acento, 1)

    private val sonidoAcento: Int = soundPool.load(context, R.raw.metronomo_twing_fade_in, 1)

    @Volatile
    private var bpmActual: Float = 120f

    @Volatile
    private var pulsosPorCompas: Int = 4

    private val _pulsos = MutableSharedFlow<Long>(1)
    val pulsos = _pulsos.asSharedFlow()
    private var contadorPulsos = 0L
    private var compas = 0

    /**
     * Controla el bucle de sonido del metrónomo.
     * Si el metrónomo ya está activo lo reinicia con el nuevo tempo.
     * @param bpm Pulsos por minuto a los que sonará el metrónomo.
     */
    fun iniciar(bpm: Float, pulsosCompas: Int) {   // TODO: añadir parámetro de pulsosPorCompas
        detener()
        bpmActual = bpm
        pulsosPorCompas = pulsosCompas
        contadorPulsos = 0L
        compas = 0

        trabajoBucle = scope.launch {
            // Utiliza la prioridad urgente para evitar microcortes.
            Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO)

            // Usamos elapsedRealtime para evitar la acumulación de desfase al llamar a delay.
            var siguienteSonido = SystemClock.elapsedRealtime()

            while (isActive) {
                if (pulsosPorCompas == -1) {
                    reproducirClick()
                } else {
                    if (compas >= pulsosPorCompas) {
                        compas = 0
                    }

                    if (compas == 0) {
                        reproducirAcento()
                    } else {
                        reproducirClick()
                    }

                    compas++
                }

                contadorPulsos++


                _pulsos.tryEmit(contadorPulsos)

                val intervaloMs = (60_000 / bpmActual).toLong()
                siguienteSonido += intervaloMs

                val tiempoEspera = siguienteSonido - SystemClock.elapsedRealtime()

                if (tiempoEspera > 0) {
                    delay(tiempoEspera.milliseconds)
                }
            }
        }
    }

    /**
     * Actualiza el BPM
     */
    fun actualizarBpm(nuevoBpm: Float) {
        bpmActual = nuevoBpm
    }

    /**
     * Detiene el metrónomo.
     */
    fun detener() {
        trabajoBucle?.cancel()
        trabajoBucle = null
        compas = 0
    }

    /**
     * Reproduce un clikc
     */
    private fun reproducirClick() {
        soundPool.play(sonidoNormal, 0.5f, 0.5f, 1, 0, 1.0f)
    }

    private fun reproducirAcento() {
        soundPool.play(sonidoAcento,  0.5f, 0.5f, 1, 0, 1.0f)
    }

    /**
     * Detiene el metrónomo y libera recursos.
     */
    fun liberarRecursos() {
        detener()
        soundPool.release()
    }
}