package com.joseact.metronomo.ui

/**
 * Contiene los valores relacionados con el metrónomo que controlará la vista.
 */
data class EstadoMetronomo(val bpm: Float = BPM_POR_DEFECTO, val estaSonando: Boolean = false, val pulsosPorCompas: Int = 4) {
    companion object {
        const val BPM_POR_DEFECTO = 120f
        const val BPM_MINIMO = 40f
        const val BPM_MAXIMO = 240f
    }
}
