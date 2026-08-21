package com.dynamictable.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dynamictable.domain.GenerateRandomTextsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CellId(val row: Int, val column: Int)

data class CellState(
    val value: String,
    val highlighted: Boolean = false
)

data class TableUiState(
    val cellStates: Map<CellId, CellState> = emptyMap(),
    val isLoading: Boolean = true
)

class TableScreenViewModel(
    private val rows: Int = 1,
    private val columns: Int = 1,
    private val generateRandomTexts: GenerateRandomTextsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TableUiState())
    val uiState: StateFlow<TableUiState> = _uiState.asStateFlow()

    // Deprecated: kept for backward compatibility with tests
    val cellStates: StateFlow<Map<CellId, CellState>> = MutableStateFlow(emptyMap())

    init {
        generateInitialCellStates()
    }

    private fun generateInitialCellStates() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            val count = rows * columns
            val values = generateRandomTexts.exec(count)
            
            val cellStatesMap = values.mapIndexed { index, value ->
                val row = index / columns
                val column = index % columns
                CellId(row, column) to CellState(value = value, highlighted = false)
            }.toMap()
            
            _uiState.value = TableUiState(
                cellStates = cellStatesMap,
                isLoading = false
            )
        }
    }

    fun onCellClick(id: CellId) {
        val currentState = _uiState.value.cellStates[id] ?: return
        val updatedCellStates = _uiState.value.cellStates + (id to currentState.copy(
            highlighted = !currentState.highlighted
        ))
        _uiState.value = _uiState.value.copy(cellStates = updatedCellStates)
    }

    fun onCellEdit(id: CellId, newValue: String) {
        val currentState = _uiState.value.cellStates[id] ?: return
        val updatedCellStates = _uiState.value.cellStates + (id to currentState.copy(
            value = newValue
        ))
        _uiState.value = _uiState.value.copy(cellStates = updatedCellStates)
    }

    fun getCellState(id: CellId): CellState? {
        return _uiState.value.cellStates[id]
    }

    // For testing: allows adding cells to the state
    internal fun setCellStates(states: Map<CellId, CellState>) {
        _uiState.value = _uiState.value.copy(cellStates = states, isLoading = false)
    }
}
