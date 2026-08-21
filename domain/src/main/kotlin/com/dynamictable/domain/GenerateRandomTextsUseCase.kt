package com.dynamictable.domain

class GenerateRandomTextsUseCase(
    private val tableRepository: TableRepository
) {
    suspend fun exec(count: Int): List<String> {
        return tableRepository.generateCellValues(count)
    }
}
