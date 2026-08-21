package com.dynamictable.domain

import kotlin.random.Random

class RandomTextGeneratorUseCase {
    fun exec(): String {
        val length = Random.nextInt(3, 8) // 3 to 7 inclusive
        return (1..length)
            .map { Random.nextInt(65, 123) } // ASCII range for A-Z and a-z (with some symbols in between)
            .map { it.toChar() }
            .filter { it.isLetter() } // Filter to only letters
            .joinToString("")
            .takeIf { it.isNotEmpty() } ?: "AAA" // Fallback if filtering removes all chars
    }
}
