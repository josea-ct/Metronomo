package com.joseact.metronomo.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.joseact.metronomo.R

@Composable
fun PantallaMetronomo(modifier: Modifier = Modifier, viewModel: MetronomoViewModel = viewModel(factory = MetronomoViewModel.Factory)) {
    val estado by viewModel.estadoUi.collectAsState()

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    )
    {
        Box(
            modifier =
                Modifier
                    .fillMaxSize(0.65f) // Valor temporal
                    .aspectRatio(400f / 600f)
        ) {
            Image(
                painter = painterResource(R.drawable.cuerpo),
                contentDescription = "Cuerpo del metrónomo",
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                Image(
                    painter = painterResource(R.drawable.aguja),
                    contentDescription = "Aguja del metrónomo",
                    modifier = Modifier.fillMaxSize()
                )

                Image(
                    painter = painterResource(R.drawable.peso_modificado),
                    contentDescription = "Peso del metrónomo",
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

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
