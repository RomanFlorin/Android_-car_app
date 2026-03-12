package com.example.exam26a.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.exam26a.data.Rental
import com.example.exam26a.data.RentalRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MonthlyReport(val month: String, val totalAmount: Double)
data class CategoryInsight(val category: String, val totalAmount: Double)

sealed interface AnalyticsUiState {
    object Loading : AnalyticsUiState
    data class Success(
        val reports: List<MonthlyReport>,
        val insights: List<CategoryInsight>
    ) : AnalyticsUiState
    data class Error(val message: String) : AnalyticsUiState
}

class AnalyticsViewModel(private val repository: RentalRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<AnalyticsUiState>(AnalyticsUiState.Loading)
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    init {
        observeRentals()
    }

    private fun observeRentals() {
        viewModelScope.launch {
            repository.rentals.collect { rentals ->
                if (rentals.isNotEmpty()) {
                    val reports = calculateMonthlyReports(rentals)
                    val insights = calculateCategoryInsights(rentals)
                    _uiState.value = AnalyticsUiState.Success(reports, insights)
                } else {
                    // Try to fetch if empty
                    fetchAnalytics()
                }
            }
        }
    }

    fun fetchAnalytics() {
        viewModelScope.launch {
            try {
                repository.fetchAllRentalsForAnalytics()
            } catch (e: Exception) {
                if (_uiState.value !is AnalyticsUiState.Success) {
                    _uiState.value = AnalyticsUiState.Error(e.message ?: "Unknown error")
                }
            }
        }
    }

    private fun calculateMonthlyReports(rentals: List<Rental>): List<MonthlyReport> {
        return rentals.groupBy { if (it.date.length >= 7) it.date.substring(0, 7) else "Unknown" }
            .map { (month, list) -> MonthlyReport(month, list.sumOf { it.amount }) }
            .sortedByDescending { it.totalAmount }
    }

    private fun calculateCategoryInsights(rentals: List<Rental>): List<CategoryInsight> {
        return rentals.groupBy { it.category }
            .map { (category, list) -> CategoryInsight(category, list.sumOf { it.amount }) }
            .sortedByDescending { it.totalAmount }
            .take(3)
    }

    companion object {
        fun Factory(repository: RentalRepository): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return AnalyticsViewModel(repository) as T
            }
        }
    }
}
