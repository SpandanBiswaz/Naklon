package com.spandan.naklon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.spandan.naklon.ui.navigation.NaklonNavGraph
import com.spandan.naklon.ui.theme.NaklonBackground
import com.spandan.naklon.ui.theme.NaklonTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(NaklonBackground.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(NaklonBackground.toArgb())
        )

        val container = (application as NaklonApplication).container
        setContent {
            NaklonTheme(darkTheme = true) {
                NaklonNavGraph(container = container)
            }
        }
    }
}
