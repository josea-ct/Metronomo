package com.joseact.metronomo

import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.joseact.metronomo.ui.PantallaMetronomo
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

        // Los botones físicos controlan el sonido
        volumeControlStream = AudioManager.STREAM_MUSIC
    }
}