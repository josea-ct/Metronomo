package com.joseact.metronomo.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.joseact.metronomo.R
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.ui.graphics.ColorFilter

@Composable
fun PantallaMetronomo(modifier: Modifier = Modifier, viewModel: MetronomoViewModel = viewModel(factory = MetronomoViewModel.Factory)) {
    val estado by viewModel.estadoUi.collectAsState()

    val anguloAguja = remember { Animatable(0f) }

    val opcionesCompases = listOf(-1, 3, 4)

    // Comprobamos si el sistema está en modo oscuro para aplicar el tinte blanco
    val estaModoNoche = isSystemInDarkTheme()
    val tinteOscuro = if (estaModoNoche) ColorFilter.tint(Color.White) else null

    // Lanza una co-rutina hija que escucha los pulsos y reinicia el bloque si cambia el estado de
    // estaSonando
    LaunchedEffect(estado.estaSonando) {
        if (estado.estaSonando) {
            viewModel.pulsos.collectLatest { numeroPulso ->
                // Los pulsos pares se mueve a la izquierda y los impares a la derecha
                val destino = if (numeroPulso % 2L == 1L) 30f else -30f
                val duracionMs = (60_000f / estado.bpm).toInt()

                anguloAguja.animateTo(
                    targetValue = destino,
                    animationSpec = tween (
                        durationMillis = duracionMs,
                        easing = FastOutSlowInEasing
                    )
                )



            }
        } else {
            anguloAguja.animateTo(
                targetValue = 0f,
                animationSpec = tween(250)
            )
        }
    }

    Column(
        modifier = modifier.fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(0.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    )
    {

        SingleChoiceSegmentedButtonRow {
            opcionesCompases.forEachIndexed { index, compas ->
                SegmentedButton(
                    selected = estado.pulsosPorCompas == compas,
                    onClick = { viewModel.cambiarCompas(compas) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = opcionesCompases.size
                    ),
                    icon = {}
                ) {
                    if (compas == -1) Text("Sin acento") else Text("$compas/4")
                }
            }
        }

        Box(
            modifier =
                Modifier
                    .fillMaxSize(1f) // Valor temporal
                    .aspectRatio(400f / 600f),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.cuerpo_2),
                contentDescription = "Cuerpo del metrónomo",
                colorFilter = tinteOscuro,
                modifier = Modifier.fillMaxSize()
            )

            Text(
                text = estado.bpm.toInt().toString(),
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 60.dp) // Ajusta según la altura de la base en cuerpo_2
            )

            Box(
                // Marcamos el punto desde el cual pivota la aguja (0.5f, 0.95f)
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = anguloAguja.value
                            transformOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 0.95f)
                        }
            ) {
                Image(
                    painter = painterResource(R.drawable.aguja_2),
                    contentDescription = "Aguja del metrónomo",
                    colorFilter = tinteOscuro,
                    modifier = Modifier.fillMaxSize()
                )

                Image(
                    painter = painterResource(R.drawable.peso_2),
                    contentDescription = "Peso del metrónomo",
                    colorFilter = tinteOscuro,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }


        Row (
            modifier = Modifier.fillMaxWidth().padding(
                horizontal = 25.dp,
                vertical = 10.dp
            )
        ){
            Button(onClick = { viewModel.decrementarBpmEnUno() }) {
                Text("−", fontSize = 30.sp)
            }

            Slider(
                value = estado.bpm,
                onValueChange = { nuevoValor -> viewModel.cambiarBpm(nuevoValor) },
                valueRange = EstadoMetronomo.BPM_MINIMO..EstadoMetronomo.BPM_MAXIMO,
                modifier = Modifier.padding(horizontal = 10.dp).weight(1f)
            )

            Button(onClick = { viewModel.incrementarBpmEnUno() }) {
                Text("+", fontSize = 30.sp)
            }
        }

        Button(
            onClick = { viewModel.alternarPlayPausa() },
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            contentPadding = PaddingValues(0.dp)
        ) {
            Icon(
                imageVector = if (estado.estaSonando) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (estado.estaSonando) "Pausar" else "Reproducir",
                modifier = Modifier
                    .size(32.dp)
            )
        }

    }

}
