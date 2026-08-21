package com.dynamictable.data

import com.dynamictable.domain.TableRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RandomTableRepository(
    private val randomTextGenerator: RandomTextGenerator = RandomTextGenerator()
) : TableRepository {
    override suspend fun generateCellValues(count: Int): List<String> = withContext(Dispatchers.Default) {
        (1..count).map { randomTextGenerator.generate() }
    }
}
