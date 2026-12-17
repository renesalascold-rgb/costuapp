package com.rene.costup

import android.os.Build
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
        // Las barras de la app ya son de color sólido: sin el velo que Android pone abajo.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) window.isNavigationBarContrastEnforced = false
        val app = AppContainer.get(this)
        // Un momento más, para que el hilo termine de dibujar el gancho y el catálogo salga con sus medidas.
        val start = SystemClock.uptimeMillis()
        splash.setKeepOnScreenCondition {
            val waited = SystemClock.uptimeMillis() - start
            waited < 450 || (app.people.value == null && waited < 2000)
        }
        setContent { CostupRoot(app) }
    }
}
