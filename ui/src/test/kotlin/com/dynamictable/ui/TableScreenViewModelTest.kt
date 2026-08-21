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

        assertEquals("Sample", cellState?.value)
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
        assertEquals("Sample", viewModel.getCellState(cellId1)?.value)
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
}
