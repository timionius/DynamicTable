package com.dynamictable.domain

class GenerateRandomTextsUseCase(
    private val randomTextGenerator: RandomTextGeneratorUseCase = RandomTextGeneratorUseCase()
) {
    fun exec(count: Int): List<String> {
        return (1..count).map { randomTextGenerator.exec() }
    }
}
