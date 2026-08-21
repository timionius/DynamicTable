package com.dynamictable.data

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RandomTableRepositoryTest {

    private lateinit var repository: RandomTableRepository

    @Before
    fun setup() {
        repository = RandomTableRepository()
    }

    @Test
    fun `generateCellValues returns exactly count strings`() = runTest {
        val counts = listOf(1, 5, 10, 100, 1000, 6000)
        
        counts.forEach { count ->
            val result = repository.generateCellValues(count)
            assertEquals("Should return exactly $count strings", count, result.size)
        }
    }

    @Test
    fun `generateCellValues with count 1 returns single non-empty string`() = runTest {
        val result = repository.generateCellValues(1)
        
        assertEquals(1, result.size)
        assertTrue("Result should not be empty", result[0].isNotEmpty())
    }

    @Test
    fun `generateCellValues with count 6000 returns 6000 non-empty strings`() = runTest {
        val result = repository.generateCellValues(6000)
        
        assertEquals(6000, result.size)
        assertTrue("All strings should be non-empty", result.all { it.isNotEmpty() })
    }

    @Test
    fun `all returned strings are non-empty`() = runTest {
        val result = repository.generateCellValues(100)
        
        assertTrue("All strings should be non-empty", result.all { it.isNotEmpty() })
    }

    @Test
    fun `all returned strings contain only letters`() = runTest {
        val result = repository.generateCellValues(50)
        
        result.forEach { text ->
            assertTrue(
                "String '$text' should contain only letters",
                text.all { it.isLetter() }
            )
        }
    }

    @Test
    fun `all returned strings have length in range 3 to 7`() = runTest {
        val result = repository.generateCellValues(100)
        
        result.forEach { text ->
            assertTrue(
                "String '$text' length ${text.length} should be between 3 and 7",
                text.length in 3..7
            )
        }
    }

    @Test
    fun `generateCellValues with zero count returns empty list`() = runTest {
        val result = repository.generateCellValues(0)
        
        assertEquals(0, result.size)
    }

    @Test
    fun `returned strings show variety`() = runTest {
        val result = repository.generateCellValues(100)
        val uniqueStrings = result.toSet()
        
        // With 100 random strings, we should get significant variety
        assertTrue(
            "Should have at least 50 unique strings in 100 calls, got ${uniqueStrings.size}",
            uniqueStrings.size >= 50
        )
    }
}
