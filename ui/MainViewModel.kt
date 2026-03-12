package com.example.exam26a.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.exam26a.data.Rental
import com.example.exam26a.data.RentalRepository
import com.example.exam26a.data.WebSocketManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface ListUiState {
    object Loading : ListUiState
    data class Success(val rentals: List<Rental>) : ListUiState
    data class Error(val message: String) : ListUiState
}

sealed interface DetailUiState {
    object Idle : DetailUiState
    object Loading : DetailUiState
    data class Success(val rental: Rental) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

class MainViewModel(
    private val repository: RentalRepository,
    private val webSocketManager: WebSocketManager
) : ViewModel() {

    private val _listUiState = MutableStateFlow<ListUiState>(ListUiState.Loading)
    val listUiState: StateFlow<ListUiState> = _listUiState.asStateFlow()

    private val _detailUiState = MutableStateFlow<DetailUiState>(DetailUiState.Idle)
    val detailUiState: StateFlow<DetailUiState> = _detailUiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage = _toastMessage.asSharedFlow()

    val wsMessages = webSocketManager.messages

    init {
        observeRentals()
        refreshRentals()
    }

    private fun observeRentals() {
        viewModelScope.launch {
            repository.rentals.collect { rentals ->
                _listUiState.value = ListUiState.Success(rentals)
            }
        }
    }

    fun refreshRentals() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                repository.refreshRentals()
            } catch (e: Exception) {
                _toastMessage.emit("Failed to fetch rentals: ${e.message}")
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun getRentalDetail(id: Int) {
        viewModelScope.launch {
            _detailUiState.value = DetailUiState.Loading
            try {
                val rental = repository.getRentalById(id)
                _detailUiState.value = DetailUiState.Success(rental)
            } catch (e: Exception) {
                _detailUiState.value = DetailUiState.Error(e.message ?: "Unknown error")
                _toastMessage.emit("Failed to fetch details: ${e.message}")
            }
        }
    }

    fun addRental(rental: Rental, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.addRental(rental)
                _toastMessage.emit("Rental added successfully")
                onSuccess()
            } catch (e: Exception) {
                _toastMessage.emit("Failed to add rental: ${e.message}")
            }
        }
    }

    fun deleteRental(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteRental(id)
                _toastMessage.emit("Rental deleted successfully")
                onSuccess()
            } catch (e: Exception) {
                _toastMessage.emit("Failed to delete rental: ${e.message}")
            }
        }
    }

    companion object {
        fun Factory(repository: RentalRepository, webSocketManager: WebSocketManager): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(repository, webSocketManager) as T
            }
        }
    }
}
