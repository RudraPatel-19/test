package org.civicloop.app.ui.report.confirmation

import org.civicloop.app.data.report.LocalReportEntity

sealed interface ReportConfirmationUiState {

    data object Loading : ReportConfirmationUiState

    data class Submitted(
        val report: LocalReportEntity,
        val formattedDate: String,
        val isCopied: Boolean = false
    ) : ReportConfirmationUiState

    data class PendingSync(
        val report: LocalReportEntity,
        val formattedDate: String,
        val isCopied: Boolean = false
    ) : ReportConfirmationUiState

    data class Error(
        val message: String
    ) : ReportConfirmationUiState
}
