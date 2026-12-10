package com.example.bandrehearsal

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.bandrehearsal.ui.navigation.BandRehearsalApp
import com.example.bandrehearsal.ui.theme.BandRehearsalTheme

/** Única Activity do app: toda a navegação acontece em Compose (Navigation 3). */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            BandRehearsalTheme {
                BandRehearsalApp()
            }
        }
    }
}
