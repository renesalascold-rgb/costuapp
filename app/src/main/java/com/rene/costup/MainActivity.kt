package com.rene.costup

import android.os.Bundle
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
        // El hilo termina de dibujar el gancho (menos de un segundo) y la pantalla se desvanece.
        splash.setOnExitAnimationListener { s ->
            val left = s.iconAnimationStartMillis + s.iconAnimationDurationMillis - System.currentTimeMillis()
            s.view.animate().alpha(0f).setStartDelay(left.coerceIn(0L, 700L)).setDuration(160L).withEndAction { s.remove() }.start()
        }
        val app = AppContainer.get(this)
        setContent { CostupRoot(app) }
    }
}
