package com.joseact.metronomo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.joseact.metronomo.ui.theme.MetronomoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MetronomoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PantallaMetronomo(Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun PantallaMetronomo(modifier: Modifier = Modifier) {

    var bpm by remember { mutableFloatStateOf(120f) }
    var estaSonando by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    )
    {
        Text(bpm.toInt().toString(), fontSize = 64.sp)

        Slider(
            value = bpm,
            onValueChange = {nuevoValor -> bpm = nuevoValor},
            valueRange = 40f..240f,
            modifier = Modifier.padding(horizontal = 32.dp)
        )

        Button(onClick = {estaSonando = !estaSonando}) {
            Text(if (estaSonando) "Pausa" else "Play")
        }
    }

}