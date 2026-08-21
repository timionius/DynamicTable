package com.dynamictable.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
    viewModel: TableScreenViewModel = viewModel()
) {
    val cellStates by viewModel.cellStates.collectAsState()
    var editingCellId by remember { mutableStateOf<CellId?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Screen in development",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        cellStates.forEach { (id, state) ->
            TableCell(
                cellId = id,
                value = state.value,
                highlighted = state.highlighted,
                onClick = viewModel::onCellClick,
                onDoubleClick = { editingCellId = it }
            )
        }
        
        Text(
            text = "Rows: $rows",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            text = "Columns: $columns",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 8.dp)
        )
    }

    editingCellId?.let { cellId ->
        val cellState = cellStates[cellId]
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
