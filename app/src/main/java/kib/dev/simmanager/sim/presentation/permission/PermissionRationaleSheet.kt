package kib.dev.simmanager.sim.presentation.permission

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * The bottom sheet is where every piece of "reassurance/technical" copy from
 * Prompt 1 lives: permission explanation, offline/zero-telemetry note, and
 * the previously-denied → Settings recovery path. None of this touches the
 * default screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionRationaleSheet(
    permanentlyDenied: Boolean,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Why we ask for this",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(20.dp))

            RationaleRow(
                icon = Icons.Outlined.Lock,
                title = "Seeing and saving contacts",
                body = "This lets the app read the names and numbers already on " +
                        "your SIM, and save any changes you make — like adding, " +
                        "editing, or removing a contact."
            )

            Spacer(Modifier.height(20.dp))

            RationaleRow(
                icon = Icons.Outlined.WifiOff,
                title = "100% offline",
                body = "Your contacts never leave your phone. Nothing is " +
                        "uploaded, tracked, or shared — the app doesn't even " +
                        "connect to the internet."
            )

            if (permanentlyDenied) {
                Spacer(Modifier.height(20.dp))

                RationaleRow(
                    icon = Icons.Outlined.Settings,
                    title = "Previously denied?",
                    body = "It looks like access was turned off before. You " +
                            "can turn it back on from your phone's settings."
                )

                Spacer(Modifier.height(20.dp))

                OutlinedButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Open Settings", style = MaterialTheme.typography.titleMedium)
                }
            } else {
                Spacer(Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun RationaleRow(
    icon: ImageVector,
    title: String,
    body: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
