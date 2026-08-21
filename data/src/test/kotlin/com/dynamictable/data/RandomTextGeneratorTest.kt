package com.dynamictable.data

import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RandomTextGeneratorTest {

    private lateinit var generator: RandomTextGenerator

    @Before
    fun setup() {
        generator = RandomTextGenerator()
    }

    @Test
    fun `generate returns non-empty string`() {
        val result = generator.generate()
        assertTrue("Result should not be empty", result.isNotEmpty())
    }

    @Test
    fun `generate returns string with length in range 3 to 7`() {
        repeat(100) {
            val result = generator.generate()
            assertTrue(
                "Length ${result.length} should be between 3 and 7",
                result.length in 3..7
            )
        }
    }

    @Test
    fun `generate returns string containing only letters`() {
        repeat(100) {
            val result = generator.generate()
            assertTrue(
                "Result '$result' should contain only letters",
                result.all { it.isLetter() }
            )
        }
    }

    @Test
    fun `generate produces different values across calls`() {
        val results = mutableSetOf<String>()
        repeat(50) {
            results.add(generator.generate())
        }
        // With 50 calls and random generation, we should get at least some variety
        assertTrue(
            "Should produce at least 10 different values in 50 calls, got ${results.size}",
            results.size >= 10
        )
    }

    @Test
    fun `generate never returns null`() {
        repeat(100) {
            val result = generator.generate()
            assertTrue("Result should never be null", result.isNotEmpty())
        }
    }

    @Test
    fun `consecutive calls produce different results most of the time`() {
        var differentCount = 0
        repeat(50) {
            val first = generator.generate()
            val second = generator.generate()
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
