package com.joseact.metronomo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PantallaMetronomo(modifier: Modifier = Modifier, viewModel: MetronomoViewModel = viewModel(factory = MetronomoViewModel.Factory)) {
    val estado by viewModel.estadoUi.collectAsState()

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    )
    {
        Text(estado.bpm.toInt().toString(), fontSize = 64.sp)

        Slider(
            value = estado.bpm,
            onValueChange = { nuevoValor -> viewModel.cambiarBpm(nuevoValor) },
            valueRange = EstadoMetronomo.BPM_MINIMO..EstadoMetronomo.BPM_MAXIMO,
            modifier = Modifier.padding(horizontal = 32.dp)
        )

        Button(onClick = { viewModel.alternarPlayPausa() }) {
            Text(if (estado.estaSonando) "Pausa" else "Play")
        }
    }

}
