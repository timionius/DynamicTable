package com.dynamictable.domain

import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RandomTextGeneratorUseCaseTest {

    private lateinit var useCase: RandomTextGeneratorUseCase

    @Before
    fun setup() {
        useCase = RandomTextGeneratorUseCase()
    }

    @Test
    fun `exec returns non-empty string`() {
        val result = useCase.exec()
        assertTrue("Result should not be empty", result.isNotEmpty())
    }

    @Test
    fun `exec returns string with length in range 3 to 7`() {
        repeat(100) {
            val result = useCase.exec()
            assertTrue(
                "Length ${result.length} should be between 3 and 7",
                result.length in 3..7
            )
        }
    }

    @Test
    fun `exec returns string containing only letters`() {
        repeat(100) {
            val result = useCase.exec()
            assertTrue(
                "Result '$result' should contain only letters",
                result.all { it.isLetter() }
            )
        }
    }

    @Test
    fun `exec produces different values across calls`() {
        val results = mutableSetOf<String>()
        repeat(50) {
            results.add(useCase.exec())
        }
        // With 50 calls and random generation, we should get at least some variety
        assertTrue(
            "Should produce at least 10 different values in 50 calls, got ${results.size}",
            results.size >= 10
        )
    }

    @Test
    fun `exec never returns null`() {
        repeat(100) {
            val result = useCase.exec()
            assertTrue("Result should never be null", result.isNotEmpty())
        }
    }

    @Test
    fun `consecutive calls produce different results most of the time`() {
        var differentCount = 0
        repeat(50) {
            val first = useCase.exec()
            val second = useCase.exec()
            if (first != second) {
                differentCount++
            }
        }
        // Most consecutive calls should produce different results
        assertTrue(
            "At least 40 out of 50 consecutive pairs should be different, got $differentCount",
            differentCount >= 40
        )
    }
}
