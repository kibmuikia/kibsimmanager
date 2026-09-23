package kib.dev.simmanager.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity

/**
 * Debug-only status bar scrim. Fixed gold fill, independent of light/dark
 * theme, so the debug build is identifiable from the top of the screen down
 * — not just from the app icon.
 */
@Composable
fun DebugStatusBarScrim(color: Color) {
    val statusBarInsets = WindowInsets.statusBars
    val density = LocalDensity.current
    val heightDp = with(density) { statusBarInsets.getTop(density).toDp() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heightDp)
            .background(color)
    )
}
