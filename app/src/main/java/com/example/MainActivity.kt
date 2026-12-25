package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import com.example.ui.ChristmasAppScreen
import com.example.ui.theme.NeemaChristmasTheme
import com.example.ui.theme.NightSkyDeep
import com.example.ui.theme.NightSkyNav

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(NightSkyDeep.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(NightSkyNav.toArgb())
        )
        setContent {
            NeemaChristmasTheme {
                ChristmasAppScreen()
            }
        }
    }
}
