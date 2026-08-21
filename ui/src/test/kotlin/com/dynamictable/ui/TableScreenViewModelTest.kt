package com.dynamictable.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TableScreenViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: TableScreenViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = TableScreenViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has one cell at 0,0 not highlighted`() = runTest {
        val cellId = CellId(0, 0)
        val cellState = viewModel.getCellState(cellId)

        // Value is now random, so just check it exists and is not empty
        assertTrue(cellState?.value?.isNotEmpty() ?: false)
        assertFalse(cellState?.highlighted ?: true)
    }

    @Test
    fun `clicking cell toggles highlighted state`() = runTest {
        val cellId = CellId(0, 0)
        
        // Initially not highlighted
        assertFalse(viewModel.getCellState(cellId)?.highlighted ?: true)
        
        // Click once - should be highlighted
        viewModel.onCellClick(cellId)
        assertTrue(viewModel.getCellState(cellId)?.highlighted ?: false)
        
        // Click again - should not be highlighted
        viewModel.onCellClick(cellId)
        assertFalse(viewModel.getCellState(cellId)?.highlighted ?: true)
    }

    @Test
    fun `clicking one cell does not affect other cells`() = runTest {
        val cellId1 = CellId(0, 0)
        val cellId2 = CellId(1, 1)
        
        // Store original value of first cell
        val originalValue1 = viewModel.getCellState(cellId1)?.value
        
        // Manually add a second cell to the map
        viewModel.setCellStates(
            viewModel.cellStates.value + (cellId2 to CellState(value = "Other", highlighted = false))
        )
        
        // Both cells should start not highlighted
        assertFalse(viewModel.getCellState(cellId1)?.highlighted ?: true)
        assertFalse(viewModel.getCellState(cellId2)?.highlighted ?: true)
        
        // Click first cell
        viewModel.onCellClick(cellId1)
        
        // First cell should be highlighted, second should not
        assertTrue(viewModel.getCellState(cellId1)?.highlighted ?: false)
        assertFalse(viewModel.getCellState(cellId2)?.highlighted ?: true)
        
        // Values should remain unchanged
        assertEquals(originalValue1, viewModel.getCellState(cellId1)?.value)
        assertEquals("Other", viewModel.getCellState(cellId2)?.value)
    }

    @Test
    fun `clicking non-existent cell does nothing`() = runTest {
        val nonExistentId = CellId(99, 99)
        val originalStates = viewModel.cellStates.value
        
        viewModel.onCellClick(nonExistentId)
        
        // State map should be unchanged
        assertEquals(originalStates, viewModel.cellStates.value)
    }

    @Test
    fun `multiple cells can be highlighted independently`() = runTest {
        val cellId1 = CellId(0, 0)
        val cellId2 = CellId(1, 1)
        val cellId3 = CellId(2, 2)
        
        // Store original values
        val originalValue1 = viewModel.getCellState(cellId1)?.value
        
        // Add more cells
        viewModel.setCellStates(
            viewModel.cellStates.value + mapOf(
                cellId2 to CellState(value = "Cell2", highlighted = false),
                cellId3 to CellState(value = "Cell3", highlighted = false)
            )
        )
        
        // Click cells 1 and 3
        viewModel.onCellClick(cellId1)
        viewModel.onCellClick(cellId3)
        
        // Cells 1 and 3 should be highlighted, cell 2 should not
        assertTrue(viewModel.getCellState(cellId1)?.highlighted ?: false)
        assertFalse(viewModel.getCellState(cellId2)?.highlighted ?: true)
        assertTrue(viewModel.getCellState(cellId3)?.highlighted ?: false)
        
        // Original values should be preserved
        assertEquals(originalValue1, viewModel.getCellState(cellId1)?.value)
    }

    @Test
    fun `cell value remains unchanged when toggling highlight`() = runTest {
        val cellId = CellId(0, 0)
        val originalValue = viewModel.getCellState(cellId)?.value
        
        viewModel.onCellClick(cellId)
        assertEquals(originalValue, viewModel.getCellState(cellId)?.value)
        
        viewModel.onCellClick(cellId)
        assertEquals(originalValue, viewModel.getCellState(cellId)?.value)
    }

    @Test
    fun `editing cell updates only target cell value`() = runTest {
        val cellId1 = CellId(0, 0)
        val cellId2 = CellId(1, 1)
        
        // Add a second cell
        viewModel.setCellStates(
            viewModel.cellStates.value + (cellId2 to CellState(value = "Other", highlighted = false))
        )
        
        // Edit first cell
        viewModel.onCellEdit(cellId1, "Edited")
        
        // First cell should have new value, second should be unchanged
        assertEquals("Edited", viewModel.getCellState(cellId1)?.value)
        assertEquals("Other", viewModel.getCellState(cellId2)?.value)
    }

    @Test
    fun `editing cell does not affect highlight state`() = runTest {
        val cellId = CellId(0, 0)
        
        // Highlight the cell
        viewModel.onCellClick(cellId)
        assertTrue(viewModel.getCellState(cellId)?.highlighted ?: false)
        
        // Edit the cell
        viewModel.onCellEdit(cellId, "New Value")
        
        // Cell should still be highlighted
        assertTrue(viewModel.getCellState(cellId)?.highlighted ?: false)
        assertEquals("New Value", viewModel.getCellState(cellId)?.value)
    }

    @Test
    fun `editing non-existent cell does nothing`() = runTest {
        val nonExistentId = CellId(99, 99)
        val originalStates = viewModel.cellStates.value
        
        viewModel.onCellEdit(nonExistentId, "New Value")
        
        // State map should be unchanged
        assertEquals(originalStates, viewModel.cellStates.value)
    }

    @Test
    fun `editing cell with empty string is allowed`() = runTest {
        val cellId = CellId(0, 0)
        
        viewModel.onCellEdit(cellId, "")
        
        assertEquals("", viewModel.getCellState(cellId)?.value)
    }

    @Test
    fun `editing one cell does not affect other cells highlight state`() = runTest {
        val cellId1 = CellId(0, 0)
        val cellId2 = CellId(1, 1)
        
        // Add a second cell and highlight it
        viewModel.setCellStates(
            viewModel.cellStates.value + (cellId2 to CellState(value = "Other", highlighted = true))
        )
        
        // Edit first cell
        viewModel.onCellEdit(cellId1, "Edited")
        
        // Second cell should still be highlighted
        assertTrue(viewModel.getCellState(cellId2)?.highlighted ?: false)
        assertFalse(viewModel.getCellState(cellId1)?.highlighted ?: true)
    }

    @Test
    fun `multiple edits to same cell update value correctly`() = runTest {
        val cellId = CellId(0, 0)
        
        viewModel.onCellEdit(cellId, "First Edit")
        assertEquals("First Edit", viewModel.getCellState(cellId)?.value)
        
        viewModel.onCellEdit(cellId, "Second Edit")
        assertEquals("Second Edit", viewModel.getCellState(cellId)?.value)
        
        viewModel.onCellEdit(cellId, "Third Edit")
        assertEquals("Third Edit", viewModel.getCellState(cellId)?.value)
    }
}
