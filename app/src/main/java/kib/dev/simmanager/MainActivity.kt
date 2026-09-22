package kib.dev.simmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import dagger.hilt.android.AndroidEntryPoint
import kib.dev.simmanager.core.ui.theme.KibSimManagerTheme
import kib.dev.simmanager.navigation.SimNavHost

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KibSimManagerTheme {
                KibSimManagerApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun KibSimManagerApp() {
    SimNavHost()
}
