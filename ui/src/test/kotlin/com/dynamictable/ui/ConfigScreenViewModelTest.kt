package com.dynamictable.ui

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ConfigScreenViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: ConfigScreenViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = ConfigScreenViewModel(SavedStateHandle())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `valid boundary values 1,1 should navigate`() = runTest {
        viewModel.onRowsChanged("1")
        viewModel.onColumnsChanged("1")
        viewModel.onBuildTableClicked()

        val event = viewModel.navigationEvent.value
        assertNotNull(event)
        assertEquals(
            ConfigNavigationEvent.NavigateToTable(1, 1),
            event
        )
        assertNull(viewModel.uiState.value.rowsError)
        assertNull(viewModel.uiState.value.columnsError)
    }

    @Test
    fun `valid boundary values 1000,6 should navigate`() = runTest {
        viewModel.onRowsChanged("1000")
        viewModel.onColumnsChanged("6")
        viewModel.onBuildTableClicked()

        val event = viewModel.navigationEvent.value
        assertNotNull(event)
        assertEquals(
            ConfigNavigationEvent.NavigateToTable(1000, 6),
            event
        )
        assertNull(viewModel.uiState.value.rowsError)
        assertNull(viewModel.uiState.value.columnsError)
    }

    @Test
    fun `rows over limit should show error`() = runTest {
        viewModel.onRowsChanged("1001")
        viewModel.onColumnsChanged("3")
        viewModel.onBuildTableClicked()

        assertNull(viewModel.navigationEvent.value)
        assertEquals("Rows must be at most 1000", viewModel.uiState.value.rowsError)
        assertNull(viewModel.uiState.value.columnsError)
    }

    @Test
    fun `columns over limit should show error`() = runTest {
        viewModel.onRowsChanged("100")
        viewModel.onColumnsChanged("7")
        viewModel.onBuildTableClicked()

        assertNull(viewModel.navigationEvent.value)
        assertNull(viewModel.uiState.value.rowsError)
        assertEquals("Columns must be at most 6", viewModel.uiState.value.columnsError)
    }

    @Test
    fun `zero rows should show error`() = runTest {
        viewModel.onRowsChanged("0")
        viewModel.onColumnsChanged("3")
        viewModel.onBuildTableClicked()

        assertNull(viewModel.navigationEvent.value)
        assertEquals("Rows must be at least 1", viewModel.uiState.value.rowsError)
        assertNull(viewModel.uiState.value.columnsError)
    }

    @Test
    fun `negative rows should show error`() = runTest {
        viewModel.onRowsChanged("-5")
        viewModel.onColumnsChanged("3")
        viewModel.onBuildTableClicked()

        assertNull(viewModel.navigationEvent.value)
        assertEquals("Rows must be at least 1", viewModel.uiState.value.rowsError)
        assertNull(viewModel.uiState.value.columnsError)
    }

    @Test
    fun `zero columns should show error`() = runTest {
        viewModel.onRowsChanged("100")
        viewModel.onColumnsChanged("0")
        viewModel.onBuildTableClicked()

        assertNull(viewModel.navigationEvent.value)
        assertNull(viewModel.uiState.value.rowsError)
        assertEquals("Columns must be at least 1", viewModel.uiState.value.columnsError)
    }

    @Test
    fun `negative columns should show error`() = runTest {
        viewModel.onRowsChanged("100")
        viewModel.onColumnsChanged("-2")
        viewModel.onBuildTableClicked()

        assertNull(viewModel.navigationEvent.value)
        assertNull(viewModel.uiState.value.rowsError)
        assertEquals("Columns must be at least 1", viewModel.uiState.value.columnsError)
    }

    @Test
    fun `non-numeric rows should show error and not crash`() = runTest {
        viewModel.onRowsChanged("abc")
        viewModel.onColumnsChanged("3")
        viewModel.onBuildTableClicked()

        assertNull(viewModel.navigationEvent.value)
        assertEquals("Rows must be a valid number", viewModel.uiState.value.rowsError)
        assertNull(viewModel.uiState.value.columnsError)
    }

    @Test
    fun `non-numeric columns should show error and not crash`() = runTest {
        viewModel.onRowsChanged("100")
        viewModel.onColumnsChanged("xyz")
        viewModel.onBuildTableClicked()

        assertNull(viewModel.navigationEvent.value)
        assertNull(viewModel.uiState.value.rowsError)
        assertEquals("Columns must be a valid number", viewModel.uiState.value.columnsError)
    }

    @Test
    fun `empty rows should show error`() = runTest {
        viewModel.onRowsChanged("")
        viewModel.onColumnsChanged("3")
        viewModel.onBuildTableClicked()

        assertNull(viewModel.navigationEvent.value)
        assertEquals("Rows cannot be empty", viewModel.uiState.value.rowsError)
        assertNull(viewModel.uiState.value.columnsError)
    }

    @Test
    fun `empty columns should show error`() = runTest {
        viewModel.onRowsChanged("100")
        viewModel.onColumnsChanged("")
        viewModel.onBuildTableClicked()

        assertNull(viewModel.navigationEvent.value)
        assertNull(viewModel.uiState.value.rowsError)
        assertEquals("Columns cannot be empty", viewModel.uiState.value.columnsError)
    }

    @Test
    fun `both fields invalid should show both errors`() = runTest {
        viewModel.onRowsChanged("abc")
        viewModel.onColumnsChanged("xyz")
        viewModel.onBuildTableClicked()

        assertNull(viewModel.navigationEvent.value)
        assertEquals("Rows must be a valid number", viewModel.uiState.value.rowsError)
        assertEquals("Columns must be a valid number", viewModel.uiState.value.columnsError)
    }

    @Test
    fun `changing input clears error`() = runTest {
        viewModel.onRowsChanged("abc")
        viewModel.onBuildTableClicked()
        assertEquals("Rows must be a valid number", viewModel.uiState.value.rowsError)

        viewModel.onRowsChanged("100")
        assertNull(viewModel.uiState.value.rowsError)
    }

    @Test
    fun `state survives through SavedStateHandle`() = runTest {
        val savedStateHandle = SavedStateHandle()
        val viewModel1 = ConfigScreenViewModel(savedStateHandle)
        
        viewModel1.onRowsChanged("42")
        viewModel1.onColumnsChanged("5")

        // Simulate process death and recreation
        val viewModel2 = ConfigScreenViewModel(savedStateHandle)
        
        assertEquals("42", viewModel2.uiState.value.rows)
        assertEquals("5", viewModel2.uiState.value.columns)
    }
}
