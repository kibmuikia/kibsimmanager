// sim/presentation/dashboard/DashboardScreen.kt
package kib.dev.simmanager.sim.presentation.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kib.dev.simmanager.core.ui.theme.*
import kib.dev.simmanager.sim.data.datasource.SampleSimData
import kib.dev.simmanager.sim.data.model.SimCardUiModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun DashboardScreen(
    onOpenSimContacts: (Int) -> Unit,
    onOpenCopyWizard: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is DashboardEvent.NavigateToContacts -> onOpenSimContacts(event.subId)
                DashboardEvent.NavigateToCopyWizard -> onOpenCopyWizard()
                DashboardEvent.NavigateToSettings -> onOpenSettings()
            }
        }
    }

    DashboardContent(
        uiState = uiState,
        onViewContacts = viewModel::onViewContacts,
        onCopyContacts = viewModel::onCopyContacts,
        onOpenSettings = viewModel::onOpenSettings,
        onRetry = viewModel::loadSimCards,
        onLoadSampleData = viewModel::loadSampleData,
        onDismissSampleData = viewModel::dismissSampleData,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardContent(
    uiState: DashboardUiState,
    onViewContacts: (Int) -> Unit,
    onCopyContacts: () -> Unit,
    onOpenSettings: () -> Unit,
    onRetry: () -> Unit,
    onLoadSampleData: () -> Unit,
    onDismissSampleData: () -> Unit,
) {
    Scaffold(
        containerColor = Navy500,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "KIB SIM MANAGER",
                            style = MaterialTheme.typography.labelSmall,
                            color = Gold500,
                        )
                        Text(
                            "My Contacts",
                            style = MaterialTheme.typography.titleLarge,
                            color = NeutralWhite,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = NeutralWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Navy500),
            )
        },
    ) { padding ->
        when (uiState) {
            is DashboardUiState.Loading -> LoadingState(Modifier.padding(padding))

            is DashboardUiState.Empty -> EmptyState(
                modifier = Modifier.padding(padding),
                canOfferSampleData = uiState.canOfferSampleData,
                onLoadSampleData = onLoadSampleData,
            )

            is DashboardUiState.Error -> ErrorState(
                modifier = Modifier.padding(padding),
                message = uiState.message,
                canOfferSampleData = uiState.canOfferSampleData,
                onRetry = onRetry,
                onLoadSampleData = onLoadSampleData,
            )

            is DashboardUiState.Success -> SuccessState(
                modifier = Modifier.padding(padding),
                simCards = uiState.simCards,
                isSampleData = uiState.isSampleData,
                onViewContacts = onViewContacts,
                onCopyContacts = onCopyContacts,
                onDismissSampleData = onDismissSampleData,
            )
        }
    }
}

@Composable
private fun SuccessState(
    simCards: List<SimCardUiModel>,
    isSampleData: Boolean,
    onViewContacts: (Int) -> Unit,
    onCopyContacts: () -> Unit,
    onDismissSampleData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                AnimatedVisibility(visible = isSampleData) {
                    SampleDataBanner(onDismiss = onDismissSampleData)
                }
            }

            item {
                Text(
                    "SIM Phonebooks",
                    style = MaterialTheme.typography.headlineLarge,
                    color = NeutralWhite,
                )
            }

            if (simCards.size > 1) {
                item {
                    Text(
                        "You have ${simCards.size} SIM cards in this phone.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Navy200,
                    )
                }
            }

            items(simCards, key = { it.subId }) { sim ->
                SimCard(sim = sim, onViewContacts = { onViewContacts(sim.subId) })
            }

            item {
                Button(
                    onClick = onCopyContacts,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RegalShapes.large,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Gold500,
                        contentColor = Ink500,
                    ),
                ) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Copy Contacts to SIM", fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun SampleDataBanner(onDismiss: () -> Unit) {
    Surface(
        color = Navy400,
        shape = RegalShapes.medium,
        border = androidx.compose.foundation.BorderStroke(1.dp, Gold500),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = Gold400, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "Showing sample data — no SIM contacts were found.",
                style = MaterialTheme.typography.bodyMedium,
                color = NeutralWhite,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onDismiss) {
                Text("Dismiss", color = Gold400)
            }
        }
    }
}

@Composable
private fun SimCard(sim: SimCardUiModel, onViewContacts: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        color = Navy600,
        shape = RegalShapes.large,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    Icon(
                        Icons.Filled.SimCard,
                        contentDescription = null,
                        tint = Gold500,
                        modifier = Modifier.size(36.dp),
                    )
                    if (sim.isActive) {
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .size(10.dp)
                                .background(FeedbackSuccess, shape = androidx.compose.foundation.shape.CircleShape)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(sim.carrierName, style = MaterialTheme.typography.titleLarge, color = NeutralWhite)
                    Text(
                        if (sim.isPrimary) "Primary SIM" else if (sim.isActive) "Active" else "Inactive",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (sim.isPrimary) FeedbackSuccess else Navy200,
                    )
                }
                if (sim.supportsContacts) {
                    Text(
                        "${sim.percentFull}% full",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (sim.percentFull > 60) Gold500 else FeedbackSuccess,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            if (sim.supportsContacts) {
                Spacer(Modifier.height(16.dp))
                Text(
                    "${sim.contactsSaved} of ${sim.contactsCapacity} contacts saved",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Navy200,
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { sim.percentFull / 100f },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RegalShapes.small),
                    color = if (sim.percentFull > 60) Gold500 else FeedbackSuccess,
                    trackColor = Navy400,
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onViewContacts,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RegalShapes.large,
                    colors = if (sim.isPrimary) {
                        ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = Ink500)
                    } else {
                        ButtonDefaults.buttonColors(containerColor = Navy500, contentColor = NeutralWhite)
                    },
                ) {
                    Text("View Contacts (${sim.contactsSaved})", fontWeight = FontWeight.Medium)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            } else {
                Spacer(Modifier.height(16.dp))
                Surface(color = Navy500, shape = RegalShapes.medium) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = Navy200, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            sim.unsupportedReason ?: "This SIM doesn't support saved contacts.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Navy200,
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            TechnicalDetailsRow(expanded = expanded, onToggle = { expanded = !expanded })
            AnimatedVisibility(visible = expanded) {
                TechnicalDetailsPanel(sim.technical)
            }
        }
    }
}

@Composable
private fun TechnicalDetailsRow(expanded: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Tune, contentDescription = null, tint = Navy300, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("Technical Details", style = MaterialTheme.typography.bodyMedium, color = Navy300, modifier = Modifier.weight(1f))
        Icon(
            if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = Navy300,
        )
    }
}

@Composable
private fun TechnicalDetailsPanel(details: SimCardUiModel.TechnicalDetails) {
    Column(Modifier.padding(top = 8.dp)) {
        DetailLine("Subscription ID", details.subscriptionId.toString())
        DetailLine("Elementary file", details.elementaryFileType)
        DetailLine("Max name length", "${details.maxNameLength} chars")
        DetailLine("Max number length", "${details.maxNumberLength} chars")
        DetailLine("Writable", if (details.isWritable) "Yes" else "No")
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Navy300)
        Text(value, style = MaterialTheme.typography.labelSmall, color = Navy200)
    }
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Gold500)
    }
}

@Composable
private fun EmptyState(
    canOfferSampleData: Boolean,
    onLoadSampleData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Filled.SimCard, contentDescription = null, tint = Navy300, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(16.dp))
        Text("No SIM cards found", style = MaterialTheme.typography.titleLarge, color = NeutralWhite)
        Spacer(Modifier.height(8.dp))
        Text(
            "We couldn't find any SIM cards in this device.",
            style = MaterialTheme.typography.bodyMedium,
            color = Navy200,
        )
        if (canOfferSampleData) {
            Spacer(Modifier.height(20.dp))
            OutlinedButton(onClick = onLoadSampleData) {
                Text("Load Sample Data (debug)", color = Gold400)
            }
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    canOfferSampleData: Boolean,
    onRetry: () -> Unit,
    onLoadSampleData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = FeedbackDanger, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(16.dp))
        Text("Something went wrong", style = MaterialTheme.typography.titleLarge, color = NeutralWhite)
        Spacer(Modifier.height(8.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = Navy200)
        Spacer(Modifier.height(20.dp))
        Row {
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = Ink500)) {
                Text("Retry")
            }
            if (canOfferSampleData) {
                Spacer(Modifier.width(12.dp))
                OutlinedButton(onClick = onLoadSampleData) {
                    Text("Load Sample Data", color = Gold400)
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14213D)
@Composable
private fun DashboardPreview() {
    KibSimManagerTheme {
        DashboardContent(
            uiState = DashboardUiState.Success(SampleSimData.simCards, isSampleData = true),
            onViewContacts = {}, onCopyContacts = {}, onOpenSettings = {},
            onRetry = {}, onLoadSampleData = {}, onDismissSampleData = {},
        )
    }
}
