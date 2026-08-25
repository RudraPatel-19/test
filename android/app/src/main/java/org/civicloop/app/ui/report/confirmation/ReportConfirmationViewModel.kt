package org.civicloop.app.ui.report.confirmation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.civicloop.app.data.report.ReportRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReportConfirmationViewModel(
    private val reportId: String,
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ReportConfirmationUiState>(ReportConfirmationUiState.Loading)
    val uiState: StateFlow<ReportConfirmationUiState> = _uiState.asStateFlow()

    init {
        observeReport()
    }

    fun observeReport() {
        _uiState.value = ReportConfirmationUiState.Loading
        viewModelScope.launch {
            reportRepository.getReportById(reportId)
                .catch { e ->
                    _uiState.value = ReportConfirmationUiState.Error(
                        message = e.message ?: "Unable to load report details. Your report may still have been submitted."
                    )
                }
                .collect { report ->
                    if (report == null) {
                        _uiState.value = ReportConfirmationUiState.Error(
                            message = "Report details could not be found."
                        )
                    } else {
                        val formattedDate = formatTimestamp(report.createdAt)
                        val isOffline = report.syncStatus != "SYNCED"

                        _uiState.update { currentState ->
                            val isCopied = when (currentState) {
                                is ReportConfirmationUiState.Submitted -> currentState.isCopied
                                is ReportConfirmationUiState.PendingSync -> currentState.isCopied
                                else -> false
                            }

                            if (isOffline) {
                                ReportConfirmationUiState.PendingSync(
                                    report = report,
                                    formattedDate = formattedDate,
                                    isCopied = isCopied
                                )
                            } else {
                                ReportConfirmationUiState.Submitted(
                                    report = report,
                                    formattedDate = formattedDate,
                                    isCopied = isCopied
                                )
                            }
                        }
                    }
                }
        }
    }

    fun copyReportId(context: Context, idToCopy: String) {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val clip = ClipData.newPlainText("CivicLoop Report ID", idToCopy)
            clipboard?.setPrimaryClip(clip)

            setCopiedState(true)
            viewModelScope.launch {
                delay(2500)
                setCopiedState(false)
            }
        } catch (_: Exception) {
            // Ignored
        }
    }

    private fun setCopiedState(copied: Boolean) {
        _uiState.update { state ->
            when (state) {
                is ReportConfirmationUiState.Submitted -> state.copy(isCopied = copied)
                is ReportConfirmationUiState.PendingSync -> state.copy(isCopied = copied)
                else -> state
            }
        }
    }

    private fun formatTimestamp(timestamp: Long): String {
        return try {
            val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            sdf.format(Date(timestamp))
        } catch (_: Exception) {
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))
        }
    }
}

class ReportConfirmationViewModelFactory(
    private val reportId: String,
    private val reportRepository: ReportRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReportConfirmationViewModel::class.java)) {
            return ReportConfirmationViewModel(reportId, reportRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
