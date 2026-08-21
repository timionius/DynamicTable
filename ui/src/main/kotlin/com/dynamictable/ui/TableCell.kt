package com.dynamictable.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

@Composable
fun TableCell(
    cellId: CellId,
    value: String,
    highlighted: Boolean,
    onClick: (CellId) -> Unit,
    onDoubleClick: (CellId) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(80.dp, 48.dp)
            .background(
                if (highlighted) Color(0xFF1B5E20)
                else Color.Black
            )
            .border(
                width = 1.dp,
                color = Color(0xFF444444)
            )
            .pointerInput(cellId) {
                detectTapGestures(
                    onTap = { onClick(cellId) },
                    onDoubleTap = { onDoubleClick(cellId) }
                )
            }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White
        )
    }
}
