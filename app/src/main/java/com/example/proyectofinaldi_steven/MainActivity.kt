package com.example.proyectofinaldi_steven

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.proyectofinaldi_steven.ui.CarstevenApp
import com.example.proyectofinaldi_steven.ui.theme.ProyectoFinalDI_StevenTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProyectoFinalDI_StevenTheme {
                CarstevenApp()
            }
        }
    }
}
