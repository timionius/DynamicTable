package com.dynamictable.domain

class FakeTableRepository(
    private val valuesToReturn: List<String> = emptyList()
) : TableRepository {
    var callCount = 0
        private set
    var lastRequestedCount: Int? = null
        private set

    override suspend fun generateCellValues(count: Int): List<String> {
        callCount++
        lastRequestedCount = count
        return valuesToReturn.take(count)
    }
}
