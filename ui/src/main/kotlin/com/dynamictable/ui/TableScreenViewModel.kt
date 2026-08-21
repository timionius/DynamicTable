package com.dynamictable.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

data class CellId(val row: Int, val column: Int)

data class CellState(
    val value: String,
    val highlighted: Boolean = false
)

class TableScreenViewModel : ViewModel() {

    private val _cellStates = MutableStateFlow<Map<CellId, CellState>>(
        mapOf(CellId(0, 0) to CellState(value = generateRandomString(), highlighted = false))
    )
    val cellStates: StateFlow<Map<CellId, CellState>> = _cellStates.asStateFlow()

    private fun generateRandomString(): String {
        val length = Random.nextInt(3, 8) // 3 to 7 inclusive
        return (1..length)
            .map { Random.nextInt(65, 123) } // ASCII range for A-Z and a-z (with some symbols in between)
            .map { it.toChar() }
            .filter { it.isLetter() } // Filter to only letters
            .joinToString("")
            .takeIf { it.isNotEmpty() } ?: "AAA" // Fallback if filtering removes all chars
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
