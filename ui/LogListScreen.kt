package com.example.exam26a.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.exam26a.data.Rental
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogListScreen(
    viewModel: MainViewModel,
    onLogClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onAnalyticsClick: () -> Unit
) {
    val uiState by viewModel.listUiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val wsMessage by viewModel.wsMessages.collectAsState(initial = null)

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(wsMessage) {
        wsMessage?.let { rental ->
            snackbarHostState.showSnackbar("New Rental: ${rental.category} - ${rental.amount}")
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Rental List") },
                actions = {
                    IconButton(onClick = onAnalyticsClick) {
                        Icon(Icons.Default.Info, contentDescription = "Analytics")
                    }
                    IconButton(onClick = { viewModel.refreshRentals() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Add Rental")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (val state = uiState) {
                is ListUiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is ListUiState.Success -> {
                    if (state.rentals.isEmpty()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No rentals found")
                            Button(onClick = { viewModel.refreshRentals() }) {
                                Text("Retry")
                            }
                        }
                    } else {
                        LazyColumn {
                            items(state.rentals) { rental ->
                                RentalItem(rental = rental, onClick = { onLogClick(rental.id) })
                            }
                        }
                    }
                }
                is ListUiState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Error: ${state.message}")
                        Button(onClick = { viewModel.refreshRentals() }) {
                            Text("Retry")
                        }
                    }
                }
            }

            if (isRefreshing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter))
            }
        }
    }
}

@Composable
fun RentalItem(rental: Rental, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = rental.category, style = MaterialTheme.typography.titleMedium)
                Text(text = "$${rental.amount}", style = MaterialTheme.typography.titleLarge)
            }
            Text(text = "Date: ${rental.date}", style = MaterialTheme.typography.bodySmall)
            Text(text = "Type: ${rental.type}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
