package com.dynamictable.domain

interface TableRepository {
    suspend fun generateCellValues(count: Int): List<String>
}
