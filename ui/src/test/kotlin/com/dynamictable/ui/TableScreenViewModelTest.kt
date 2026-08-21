package com.dynamictable.ui

import com.dynamictable.domain.FakeTableRepository
import com.dynamictable.domain.GenerateRandomTextsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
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
    private lateinit var fakeRepository: FakeTableRepository
    private lateinit var useCase: GenerateRandomTextsUseCase
    private lateinit var viewModel: TableScreenViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeTableRepository(
            valuesToReturn = (1..6000).map { "Value$it" }
        )
        useCase = GenerateRandomTextsUseCase(fakeRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is loading`() = runTest(testDispatcher) {
        viewModel = TableScreenViewModel(rows = 1, columns = 1, generateRandomTexts = useCase)
        assertTrue(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `after loading completes state has one cell at 0,0 not highlighted`() = runTest(testDispatcher) {
        viewModel = TableScreenViewModel(rows = 1, columns = 1, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        val cellId = CellId(0, 0)
        val cellState = viewModel.getCellState(cellId)

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Value1", cellState?.value)
        assertFalse(cellState?.highlighted ?: true)
    }

    @Test
    fun `1x1 table creates single cell at 0,0`() = runTest(testDispatcher) {
        viewModel = TableScreenViewModel(rows = 1, columns = 1, generateRandomTexts = useCase)
        val viewModel = TableScreenViewModel(rows = 1, columns = 1, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        assertEquals(1, viewModel.uiState.value.cellStates.size)
        assertTrue(viewModel.getCellState(CellId(0, 0)) != null)
    }

    @Test
    fun `6x1000 table creates 6000 cells`() = runTest(testDispatcher) {
        val viewModel = TableScreenViewModel(rows = 6, columns = 1000, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        assertEquals(6000, viewModel.uiState.value.cellStates.size)
    }

    @Test
    fun `row-major mapping for 3x4 table`() = runTest(testDispatcher) {
        val viewModel = TableScreenViewModel(rows = 3, columns = 4, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        // Check that all expected cells exist
        assertEquals(12, viewModel.uiState.value.cellStates.size)
        
        // Verify row-major order: index 0 -> (0,0), index 1 -> (0,1), index 4 -> (1,0), etc.
        assertTrue(viewModel.getCellState(CellId(0, 0)) != null) // index 0
        assertTrue(viewModel.getCellState(CellId(0, 1)) != null) // index 1
        assertTrue(viewModel.getCellState(CellId(0, 3)) != null) // index 3
        assertTrue(viewModel.getCellState(CellId(1, 0)) != null) // index 4
        assertTrue(viewModel.getCellState(CellId(2, 3)) != null) // index 11
    }

    @Test
    fun `row-major mapping for 6x1000 table boundary cells`() = runTest(testDispatcher) {
        val viewModel = TableScreenViewModel(rows = 6, columns = 1000, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        // First cell: index 0 -> row 0, col 0
        assertTrue(viewModel.getCellState(CellId(0, 0)) != null)
        
        // Last cell of first row: index 999 -> row 0, col 999
        assertTrue(viewModel.getCellState(CellId(0, 999)) != null)
        
        // First cell of second row: index 1000 -> row 1, col 0
        assertTrue(viewModel.getCellState(CellId(1, 0)) != null)
        
        // Last cell: index 5999 -> row 5, col 999
        assertTrue(viewModel.getCellState(CellId(5, 999)) != null)
    }

    @Test
    fun `toggling one cell among hundreds does not affect others`() = runTest(testDispatcher) {
        val viewModel = TableScreenViewModel(rows = 10, columns = 10, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        val targetCell = CellId(5, 5)
        val otherCell1 = CellId(0, 0)
        val otherCell2 = CellId(9, 9)
        
        // Store original states
        val originalTarget = viewModel.getCellState(targetCell)
        val originalOther1 = viewModel.getCellState(otherCell1)
        val originalOther2 = viewModel.getCellState(otherCell2)
        
        // Toggle target cell
        viewModel.onCellClick(targetCell)
        
        // Target should be highlighted
        assertTrue(viewModel.getCellState(targetCell)?.highlighted ?: false)
        
        // Others should remain unchanged
        assertEquals(originalOther1?.highlighted, viewModel.getCellState(otherCell1)?.highlighted)
        assertEquals(originalOther2?.highlighted, viewModel.getCellState(otherCell2)?.highlighted)
        assertEquals(originalOther1?.value, viewModel.getCellState(otherCell1)?.value)
        assertEquals(originalOther2?.value, viewModel.getCellState(otherCell2)?.value)
    }

    @Test
    fun `editing one cell among hundreds does not affect others`() = runTest(testDispatcher) {
        val viewModel = TableScreenViewModel(rows = 10, columns = 10, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        val targetCell = CellId(3, 7)
        val otherCell1 = CellId(0, 0)
        val otherCell2 = CellId(9, 9)
        
        // Store original states
        val originalOther1 = viewModel.getCellState(otherCell1)
        val originalOther2 = viewModel.getCellState(otherCell2)
        
        // Edit target cell
        viewModel.onCellEdit(targetCell, "Edited")
        
        // Target should have new value
        assertEquals("Edited", viewModel.getCellState(targetCell)?.value)
        
        // Others should remain unchanged
        assertEquals(originalOther1?.value, viewModel.getCellState(otherCell1)?.value)
        assertEquals(originalOther2?.value, viewModel.getCellState(otherCell2)?.value)
        assertEquals(originalOther1?.highlighted, viewModel.getCellState(otherCell1)?.highlighted)
        assertEquals(originalOther2?.highlighted, viewModel.getCellState(otherCell2)?.highlighted)
    }

    @Test
    fun `all cells initially not highlighted`() = runTest(testDispatcher) {
        val viewModel = TableScreenViewModel(rows = 5, columns = 5, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        viewModel.uiState.value.cellStates.values.forEach { state ->
            assertFalse("All cells should start not highlighted", state.highlighted)
        }
    }

    @Test
    fun `all cells have non-empty values`() = runTest(testDispatcher) {
        val viewModel = TableScreenViewModel(rows = 10, columns = 10, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        viewModel.uiState.value.cellStates.values.forEach { state ->
            assertTrue("All cells should have non-empty values", state.value.isNotEmpty())
        }
    }

    @Test
    fun `clicking cell toggles highlighted state`() = runTest(testDispatcher) {
        viewModel = TableScreenViewModel(rows = 1, columns = 1, generateRandomTexts = useCase)
        advanceUntilIdle()
        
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
    fun `clicking one cell does not affect other cells`() = runTest(testDispatcher) {
        viewModel = TableScreenViewModel(rows = 1, columns = 1, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        val cellId1 = CellId(0, 0)
        val cellId2 = CellId(1, 1)
        
        // Store original value of first cell
        val originalValue1 = viewModel.getCellState(cellId1)?.value
        
        // Manually add a second cell to the map
        viewModel.setCellStates(
            viewModel.uiState.value.cellStates + (cellId2 to CellState(value = "Other", highlighted = false))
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
    fun `clicking non-existent cell does nothing`() = runTest(testDispatcher) {
        viewModel = TableScreenViewModel(rows = 1, columns = 1, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        val nonExistentId = CellId(99, 99)
        val originalStates = viewModel.uiState.value.cellStates
        
        viewModel.onCellClick(nonExistentId)
        
        // State map should be unchanged
        assertEquals(originalStates, viewModel.uiState.value.cellStates)
    }

    @Test
    fun `multiple cells can be highlighted independently`() = runTest(testDispatcher) {
        viewModel = TableScreenViewModel(rows = 1, columns = 1, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        val cellId1 = CellId(0, 0)
        val cellId2 = CellId(1, 1)
        val cellId3 = CellId(2, 2)
        
        // Store original values
        val originalValue1 = viewModel.getCellState(cellId1)?.value
        
        // Add more cells
        viewModel.setCellStates(
            viewModel.uiState.value.cellStates + mapOf(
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
    fun `cell value remains unchanged when toggling highlight`() = runTest(testDispatcher) {
        viewModel = TableScreenViewModel(rows = 1, columns = 1, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        val cellId = CellId(0, 0)
        val originalValue = viewModel.getCellState(cellId)?.value
        
        viewModel.onCellClick(cellId)
        assertEquals(originalValue, viewModel.getCellState(cellId)?.value)
        
        viewModel.onCellClick(cellId)
        assertEquals(originalValue, viewModel.getCellState(cellId)?.value)
    }

    @Test
    fun `editing cell updates only target cell value`() = runTest(testDispatcher) {
        viewModel = TableScreenViewModel(rows = 1, columns = 1, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        val cellId1 = CellId(0, 0)
        val cellId2 = CellId(1, 1)
        
        // Add a second cell
        viewModel.setCellStates(
            viewModel.uiState.value.cellStates + (cellId2 to CellState(value = "Other", highlighted = false))
        )
        
        // Edit first cell
        viewModel.onCellEdit(cellId1, "Edited")
        
        // First cell should have new value, second should be unchanged
        assertEquals("Edited", viewModel.getCellState(cellId1)?.value)
        assertEquals("Other", viewModel.getCellState(cellId2)?.value)
    }

    @Test
    fun `editing cell does not affect highlight state`() = runTest(testDispatcher) {
        viewModel = TableScreenViewModel(rows = 1, columns = 1, generateRandomTexts = useCase)
        advanceUntilIdle()
        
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
    fun `editing non-existent cell does nothing`() = runTest(testDispatcher) {
        viewModel = TableScreenViewModel(rows = 1, columns = 1, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        val nonExistentId = CellId(99, 99)
        val originalStates = viewModel.uiState.value.cellStates
        
        viewModel.onCellEdit(nonExistentId, "New Value")
        
        // State map should be unchanged
        assertEquals(originalStates, viewModel.uiState.value.cellStates)
    }

    @Test
    fun `editing cell with empty string is allowed`() = runTest(testDispatcher) {
        viewModel = TableScreenViewModel(rows = 1, columns = 1, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        val cellId = CellId(0, 0)
        
        viewModel.onCellEdit(cellId, "")
        
        assertEquals("", viewModel.getCellState(cellId)?.value)
    }

    @Test
    fun `editing one cell does not affect other cells highlight state`() = runTest(testDispatcher) {
        viewModel = TableScreenViewModel(rows = 1, columns = 1, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        val cellId1 = CellId(0, 0)
        val cellId2 = CellId(1, 1)
        
        // Add a second cell and highlight it
        viewModel.setCellStates(
            viewModel.uiState.value.cellStates + (cellId2 to CellState(value = "Other", highlighted = true))
        )
        
        // Edit first cell
        viewModel.onCellEdit(cellId1, "Edited")
        
        // Second cell should still be highlighted
        assertTrue(viewModel.getCellState(cellId2)?.highlighted ?: false)
        assertFalse(viewModel.getCellState(cellId1)?.highlighted ?: true)
    }

    @Test
    fun `multiple edits to same cell update value correctly`() = runTest(testDispatcher) {
        viewModel = TableScreenViewModel(rows = 1, columns = 1, generateRandomTexts = useCase)
        advanceUntilIdle()
        
        val cellId = CellId(0, 0)
        
        viewModel.onCellEdit(cellId, "First Edit")
        assertEquals("First Edit", viewModel.getCellState(cellId)?.value)
        
        viewModel.onCellEdit(cellId, "Second Edit")
        assertEquals("Second Edit", viewModel.getCellState(cellId)?.value)
        
        viewModel.onCellEdit(cellId, "Third Edit")
        assertEquals("Third Edit", viewModel.getCellState(cellId)?.value)
    }
}
