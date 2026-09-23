package kib.dev.simmanager.sim.presentation.dashboard

import kib.dev.simmanager.sim.data.model.SimCardUiModel

sealed interface DashboardUiState {
    data object Loading : DashboardUiState

    data class Success(
        val simCards: List<SimCardUiModel>,
        val isSampleData: Boolean = false,
    ) : DashboardUiState

    data class Empty(val canOfferSampleData: Boolean) : DashboardUiState

    data class Error(val message: String, val canOfferSampleData: Boolean) : DashboardUiState
}

/** One-shot UI events distinct from state (nav, snackbars). */
sealed interface DashboardEvent {
    data class NavigateToContacts(val subId: Int) : DashboardEvent
    data object NavigateToCopyWizard : DashboardEvent
    data object NavigateToSettings : DashboardEvent
}
