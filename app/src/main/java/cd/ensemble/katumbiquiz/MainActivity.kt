package cd.ensemble.katumbiquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cd.ensemble.katumbiquiz.data.AppSettings
import cd.ensemble.katumbiquiz.ui.AppNavHost
import cd.ensemble.katumbiquiz.ui.theme.KatumbiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        // Light icons on the blue header in both themes.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        val app = application as KatumbiApp
        setContent {
            val settings by app.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
            LaunchedEffect(settings.sounds, settings.vibration) {
                app.feedback.soundsOn = settings.sounds
                app.feedback.vibrationOn = settings.vibration
            }
            KatumbiTheme(mode = settings.theme, textScale = settings.textScale) {
                AppNavHost(app)
            }
        }
    }
}
