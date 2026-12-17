package com.rene.costup

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.rene.costup.ui.CostupRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Un momento más, para que el hilo termine de dibujar el gancho. Cargar la app tarda casi lo mismo.
        val until = SystemClock.uptimeMillis() + 450
        splash.setKeepOnScreenCondition { SystemClock.uptimeMillis() < until }
        val app = AppContainer.get(this)
        setContent { CostupRoot(app) }
    }
}
