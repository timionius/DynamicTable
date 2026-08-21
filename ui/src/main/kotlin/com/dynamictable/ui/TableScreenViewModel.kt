package com.dynamictable.ui

import androidx.lifecycle.ViewModel
import com.dynamictable.domain.GenerateRandomTextsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CellId(val row: Int, val column: Int)

data class CellState(
    val value: String,
    val highlighted: Boolean = false
)

class TableScreenViewModel(
    rows: Int = 1,
    columns: Int = 1,
    private val generateRandomTexts: GenerateRandomTextsUseCase = GenerateRandomTextsUseCase()
) : ViewModel() {

    private val _cellStates = MutableStateFlow<Map<CellId, CellState>>(
        generateInitialCellStates(rows, columns)
    )
    val cellStates: StateFlow<Map<CellId, CellState>> = _cellStates.asStateFlow()

    private fun generateInitialCellStates(rows: Int, columns: Int): Map<CellId, CellState> {
        val count = rows * columns
        val values = generateRandomTexts.exec(count)
        
        return values.mapIndexed { index, value ->
            val row = index / columns
            val column = index % columns
            CellId(row, column) to CellState(value = value, highlighted = false)
        }.toMap()
    }

    fun onCellClick(id: CellId) {
        val currentState = _cellStates.value[id] ?: return
        _cellStates.value = _cellStates.value + (id to currentState.copy(
            highlighted = !currentState.highlighted
        ))
    }

    fun onCellEdit(id: CellId, newValue: String) {
        val currentState = _cellStates.value[id] ?: return
        _cellStates.value = _cellStates.value + (id to currentState.copy(
            value = newValue
        ))
    }

    fun getCellState(id: CellId): CellState? {
        return _cellStates.value[id]
    }

    // For testing: allows adding cells to the state
    internal fun setCellStates(states: Map<CellId, CellState>) {
        _cellStates.value = states
    }
}
