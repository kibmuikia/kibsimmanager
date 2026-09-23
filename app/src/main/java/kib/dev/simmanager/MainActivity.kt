package kib.dev.simmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import dagger.hilt.android.AndroidEntryPoint
import kib.dev.simmanager.core.ui.components.DebugStatusBarScrim
import kib.dev.simmanager.core.ui.theme.Gold500
import kib.dev.simmanager.core.ui.theme.KibSimManagerTheme
import kib.dev.simmanager.navigation.SimNavHost

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KibSimManagerTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    SimNavHost()
                    if (BuildConfig.DEBUG) {
                        DebugStatusBarScrim(color = Gold500) // fixed, ignores dark/light
                    }
                }
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun KibSimManagerApp() {
    Box(modifier = Modifier.fillMaxSize()) {
        SimNavHost()
        if (BuildConfig.DEBUG) {
            DebugStatusBarScrim(color = Gold500) // fixed, ignores dark/light
        }
    }
}
