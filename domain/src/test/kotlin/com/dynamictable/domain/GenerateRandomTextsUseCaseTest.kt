package com.dynamictable.domain

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GenerateRandomTextsUseCaseTest {

    private lateinit var fakeRepository: FakeTableRepository
    private lateinit var useCase: GenerateRandomTextsUseCase

    @Before
    fun setup() {
        fakeRepository = FakeTableRepository(
            valuesToReturn = (1..6000).map { "Value$it" }
        )
        useCase = GenerateRandomTextsUseCase(fakeRepository)
    }

    @Test
    fun `exec returns exactly count strings from repository`() = runTest {
        val result = useCase.exec(5)
        
        assertEquals(5, result.size)
        assertEquals(listOf("Value1", "Value2", "Value3", "Value4", "Value5"), result)
    }

    @Test
    fun `exec calls repository with correct count`() = runTest {
        useCase.exec(42)
        
        assertEquals(42, fakeRepository.lastRequestedCount)
        assertEquals(1, fakeRepository.callCount)
    }

    @Test
    fun `exec with count 1 returns single string`() = runTest {
        val result = useCase.exec(1)
        
        assertEquals(1, result.size)
        assertEquals("Value1", result[0])
    }

    @Test
    fun `exec with count 6000 returns 6000 strings`() = runTest {
        val result = useCase.exec(6000)
        
        assertEquals(6000, result.size)
    }

    @Test
    fun `exec with zero count returns empty list`() = runTest {
        val result = useCase.exec(0)
        
        assertEquals(0, result.size)
    }

    @Test
    fun `multiple calls to exec call repository multiple times`() = runTest {
        useCase.exec(10)
        useCase.exec(20)
        useCase.exec(30)
        
        assertEquals(3, fakeRepository.callCount)
        assertEquals(30, fakeRepository.lastRequestedCount)
    }
}
