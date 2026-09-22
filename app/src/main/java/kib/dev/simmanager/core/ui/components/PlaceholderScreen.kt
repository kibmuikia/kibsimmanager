package kib.dev.simmanager.core.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * A generic placeholder screen to use during development.
 *
 * Usage:
 * ```
 * composable(route = "contactlist") {
 *     PlaceholderScreen(name = "Contact List")
 * }
 * ```
 */
@Composable
fun PlaceholderScreen(
    name: String,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = description ?: "This screen is under development",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Preview(
    name = "Placeholder Screen - Light",
    showBackground = true,
    showSystemUi = true,
)
@Composable
private fun PlaceholderScreenLightPreview() {
    MaterialTheme {
        PlaceholderScreen(
            name = "Contact List",
        )
    }
}

@Preview(
    name = "Placeholder Screen - Dark",
    showBackground = true,
    showSystemUi = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES,
)
@Composable
private fun PlaceholderScreenDarkPreview() {
    MaterialTheme {
        PlaceholderScreen(
            name = "SIM Details",
            description = "SIM information and settings",
        )
    }
}

@Preview(
    name = "Placeholder Screen - Custom Description",
    showBackground = true,
)
@Composable
private fun PlaceholderScreenCustomPreview() {
    MaterialTheme {
        PlaceholderScreen(
            name = "Settings",
            description = "Configure app preferences and permissions",
        )
    }
}
