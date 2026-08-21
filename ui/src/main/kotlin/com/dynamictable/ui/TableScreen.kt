package com.dynamictable.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun TableScreen(
    rows: String,
    columns: String,
    modifier: Modifier = Modifier,
    viewModelFactory: () -> TableScreenViewModel
) {
    val viewModel: TableScreenViewModel = viewModel { viewModelFactory() }
    val uiState by viewModel.uiState.collectAsState()
    var editingCellId by remember { mutableStateOf<CellId?>(null) }
    val columnsInt = columns.toIntOrNull() ?: 1

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columnsInt),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = uiState.cellStates.entries.sortedWith(
                        compareBy({ it.key.row }, { it.key.column })
                    ),
                    key = { it.key.hashCode() }
                ) { (id, state) ->
                    TableCell(
                        cellId = id,
                        value = state.value,
                        highlighted = state.highlighted,
                        onClick = viewModel::onCellClick,
                        onDoubleClick = { editingCellId = it }
                    )
                }
            }
        }
    }

    editingCellId?.let { cellId ->
        val cellState = uiState.cellStates[cellId]
        if (cellState != null) {
            EditCellDialog(
                cellId = cellId,
                initialValue = cellState.value,
                onConfirm = { id, newValue ->
                    viewModel.onCellEdit(id, newValue)
                    editingCellId = null
                },
                onDismiss = { editingCellId = null }
            )
        }
    }
}
