package com.dynamictable.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ConfigUiState(
    val rows: String = "",
    val columns: String = "",
    val rowsError: String? = null,
    val columnsError: String? = null
)

sealed class ConfigNavigationEvent {
    data class NavigateToTable(val rows: Int, val columns: Int) : ConfigNavigationEvent()
}

class ConfigScreenViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val KEY_ROWS = "rows"
        private const val KEY_COLUMNS = "columns"
        private const val MIN_ROWS = 1
        private const val MAX_ROWS = 1000
        private const val MIN_COLUMNS = 1
        private const val MAX_COLUMNS = 6
    }

    private val _uiState = MutableStateFlow(
        ConfigUiState(
            rows = savedStateHandle[KEY_ROWS] ?: "",
            columns = savedStateHandle[KEY_COLUMNS] ?: ""
        )
    )
    val uiState: StateFlow<ConfigUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableStateFlow<ConfigNavigationEvent?>(null)
    val navigationEvent: StateFlow<ConfigNavigationEvent?> = _navigationEvent.asStateFlow()

    fun onRowsChanged(value: String) {
        savedStateHandle[KEY_ROWS] = value
        _uiState.value = _uiState.value.copy(
            rows = value,
            rowsError = null
        )
    }

    fun onColumnsChanged(value: String) {
        savedStateHandle[KEY_COLUMNS] = value
        _uiState.value = _uiState.value.copy(
            columns = value,
            columnsError = null
        )
    }

    fun onBuildTableClicked() {
        val rowsValue = _uiState.value.rows
        val columnsValue = _uiState.value.columns

        val rowsInt = validateRows(rowsValue)
        val columnsInt = validateColumns(columnsValue)

        if (rowsInt != null && columnsInt != null) {
            _navigationEvent.value = ConfigNavigationEvent.NavigateToTable(rowsInt, columnsInt)
        }
    }

    fun onNavigationEventConsumed() {
        _navigationEvent.value = null
    }

    private fun validateRows(value: String): Int? {
        if (value.isBlank()) {
            _uiState.value = _uiState.value.copy(rowsError = "Rows cannot be empty")
            return null
        }

        val intValue = value.toIntOrNull()
        if (intValue == null) {
            _uiState.value = _uiState.value.copy(rowsError = "Rows must be a valid number")
            return null
        }

        if (intValue < MIN_ROWS) {
            _uiState.value = _uiState.value.copy(rowsError = "Rows must be at least $MIN_ROWS")
            return null
        }

        if (intValue > MAX_ROWS) {
            _uiState.value = _uiState.value.copy(rowsError = "Rows must be at most $MAX_ROWS")
            return null
        }

        return intValue
    }

    private fun validateColumns(value: String): Int? {
        if (value.isBlank()) {
            _uiState.value = _uiState.value.copy(columnsError = "Columns cannot be empty")
            return null
        }

        val intValue = value.toIntOrNull()
        if (intValue == null) {
            _uiState.value = _uiState.value.copy(columnsError = "Columns must be a valid number")
            return null
        }

        if (intValue < MIN_COLUMNS) {
            _uiState.value = _uiState.value.copy(columnsError = "Columns must be at least $MIN_COLUMNS")
            return null
        }

        if (intValue > MAX_COLUMNS) {
            _uiState.value = _uiState.value.copy(columnsError = "Columns must be at most $MAX_COLUMNS")
            return null
        }

        return intValue
    }
}
