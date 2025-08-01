package com.chytonpide.transaction


interface TestHogeRepository {

    fun nextId(): TestHogeId

    fun save(testHoge: TestHoge)

    fun findAll(): List<TestHoge>

    fun findById(id: TestHogeId): TestHoge?

    fun deleteAll(): List<TestHoge>
}