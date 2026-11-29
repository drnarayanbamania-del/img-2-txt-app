package com.handwritingtotext.aitricker.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.handwritingtotext.aitricker.core.network.model.OcrStatusResponse
import com.handwritingtotext.aitricker.data.db.ScanEntity
import com.handwritingtotext.aitricker.data.repository.ScanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val status: OcrStatusResponse? = null,
    val scans: List<ScanEntity> = emptyList(),
    val isBusy: Boolean = false,
    val lastText: String? = null,
    val error: String? = null,
)

class HomeViewModel(private val scans: ScanRepository) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            scans.observeScans().collect { list -> _state.update { it.copy(scans = list) } }
        }
        refreshStatus()
    }

    fun refreshStatus() {
        viewModelScope.launch {
            runCatching { scans.status() }
                .onSuccess { status -> _state.update { it.copy(status = status) } }
                .onFailure { error -> _state.update { it.copy(error = error.friendlyMessage()) } }
        }
    }

    fun recognize(uri: Uri) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true, error = null) }
            runCatching { scans.recognize(uri) }
                .onSuccess { scan ->
                    _state.update { it.copy(isBusy = false, lastText = scan.extractedText) }
                }
                .onFailure { error ->
                    _state.update { it.copy(isBusy = false, error = error.friendlyMessage()) }
                }
        }
    }

    fun dismissError() = _state.update { it.copy(error = null) }

    private fun Throwable.friendlyMessage(): String =
        message?.takeIf { it.isNotBlank() } ?: "Something went wrong. Check your connection."
}
