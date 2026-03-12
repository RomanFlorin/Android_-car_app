package com.example.exam26a.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogDetailScreen(
    id: Int,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.detailUiState.collectAsState()

    LaunchedEffect(id) {
        viewModel.getRentalDetail(id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rental Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (uiState is DetailUiState.Success) {
                        IconButton(onClick = { viewModel.deleteRental(id, onBack) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (val state = uiState) {
                is DetailUiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is DetailUiState.Success -> {
                    Column(modifier = Modifier.padding(16.dp)) {
                        DetailRow("ID", state.rental.id.toString())
                        DetailRow("Category", state.rental.category)
                        DetailRow("Amount", "$${state.rental.amount}")
                        DetailRow("Type", state.rental.type)
                        DetailRow("Date", state.rental.date)
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(text = "Description:", style = MaterialTheme.typography.titleMedium)
                        Text(text = state.rental.description, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                is DetailUiState.Error -> {
                    Text(
                        text = "Error: ${state.message}",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {}
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}
