package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Report
import com.example.data.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CitizenViewModel @Inject constructor(
    private val reportRepository: ReportRepository
) : ViewModel() {

    fun submitReport() {
        viewModelScope.launch {
            val report = Report(
                citizenId = "current_user",
                latitude = 34.0,
                longitude = -118.0,
                category = com.example.data.model.WasteCategory.RECYCLABLE,
                aiConfidence = 0.94f
            )
            reportRepository.submitReport(report)
        }
    }
}
