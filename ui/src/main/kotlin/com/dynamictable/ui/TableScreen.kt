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
    val cellId = CellId(0, 0)
    val cellState = cellStates[cellId]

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
        
        if (cellState != null) {
            TableCell(
                cellId = cellId,
                value = cellState.value,
                highlighted = cellState.highlighted,
                onClick = viewModel::onCellClick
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
}
