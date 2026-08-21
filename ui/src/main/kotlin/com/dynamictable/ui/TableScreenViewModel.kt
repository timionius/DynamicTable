package com.dynamictable.ui

import androidx.lifecycle.ViewModel
import com.dynamictable.domain.RandomTextGeneratorUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CellId(val row: Int, val column: Int)

data class CellState(
    val value: String,
    val highlighted: Boolean = false
)

class TableScreenViewModel(
    private val randomTextGenerator: RandomTextGeneratorUseCase = RandomTextGeneratorUseCase()
) : ViewModel() {

    private val _cellStates = MutableStateFlow<Map<CellId, CellState>>(
        mapOf(CellId(0, 0) to CellState(value = randomTextGenerator.exec(), highlighted = false))
    )
    val cellStates: StateFlow<Map<CellId, CellState>> = _cellStates.asStateFlow()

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
