package kib.dev.simmanager.sim.presentation.permission

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class PermissionUiState(
    val isRationaleSheetVisible: Boolean = false,
    val wasDenied: Boolean = false,
    val permanentlyDenied: Boolean = false
)

/**
 * Tracks the state of the permission-gate screen only — no SIM data lives here.
 * `permanentlyDenied` flips true after the OS reports "don't ask again"
 * (i.e. shouldShowRequestPermissionRationale() returns false post-denial),
 * which is what decides whether the sheet offers "Open Settings" vs "Try Again".
 */
@HiltViewModel
class PermissionViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(PermissionUiState())
    val uiState: StateFlow<PermissionUiState> = _uiState

    fun onRationaleSheetToggled(visible: Boolean) {
        _uiState.update { it.copy(isRationaleSheetVisible = visible) }
    }

    fun onPermissionDenied(permanently: Boolean) {
        _uiState.update {
            it.copy(
                wasDenied = true,
                permanentlyDenied = permanently,
                isRationaleSheetVisible = permanently || it.isRationaleSheetVisible
            )
        }
    }

    fun onPermissionGranted() {
        _uiState.update { it.copy(wasDenied = false, permanentlyDenied = false) }
    }
}
