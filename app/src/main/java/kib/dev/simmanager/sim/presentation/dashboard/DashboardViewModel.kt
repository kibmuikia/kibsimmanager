package kib.dev.simmanager.sim.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kib.dev.simmanager.BuildConfig
import kib.dev.simmanager.sim.data.datasource.SampleSimData
import kib.dev.simmanager.sim.data.model.mappers.toUiModels
import kib.dev.simmanager.sim.domain.usecase.GetSimCardsUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getSimCardsUseCase: GetSimCardsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val _events = Channel<DashboardEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /** True only when the debug affordance is legitimately available. */
    val sampleDataAvailable: Boolean get() = BuildConfig.DEBUG

    init {
        loadSimCards()
    }

    fun loadSimCards() {
        viewModelScope.launch {
            _uiState.value = DashboardUiState.Loading
            runCatching { getSimCardsUseCase().toUiModels() }
                .onSuccess { cards ->
                    _uiState.value = if (cards.isEmpty()) {
                        DashboardUiState.Empty(canOfferSampleData = sampleDataAvailable)
                    } else {
                        DashboardUiState.Success(simCards = cards, isSampleData = false)
                    }
                }
                .onFailure { e ->
                    _uiState.value = DashboardUiState.Error(
                        message = e.message ?: "Couldn't read your SIM cards.",
                        canOfferSampleData = sampleDataAvailable,
                    )
                }
        }
    }

    /** Explicit, user-triggered, debug-only — never auto-invoked. */
    fun loadSampleData() {
        if (!sampleDataAvailable) return
        _uiState.value = DashboardUiState.Success(
            simCards = SampleSimData.simCards,
            isSampleData = true,
        )
    }

    fun dismissSampleData() = loadSimCards()

    fun onViewContacts(subId: Int) {
        viewModelScope.launch { _events.send(DashboardEvent.NavigateToContacts(subId)) }
    }

    fun onCopyContacts() {
        viewModelScope.launch { _events.send(DashboardEvent.NavigateToCopyWizard) }
    }

    fun onOpenSettings() {
        viewModelScope.launch { _events.send(DashboardEvent.NavigateToSettings) }
    }
}
