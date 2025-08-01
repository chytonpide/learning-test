package com.chytonpide.transaction

import jakarta.persistence.EntityManager
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Repository
import java.util.*

@Repository
open class JpaTestHogeRepository : TestHogeRepository {

    @Autowired
    private lateinit var entityManager: EntityManager

    override fun nextId(): TestHogeId {
        return TestHogeId(UUID.randomUUID().toString().uppercase())
    }

    override fun save(testHoge: TestHoge) {
        entityManager.persist(testHoge)
    }

    override fun findAll(): List<TestHoge> {
        val query = entityManager.createQuery(
            "select m from TestHoge m",
            TestHoge::class.java
        )
        return query.resultList as List<TestHoge>
    }

    override fun findById(id: TestHogeId): TestHoge? {
        val query = entityManager.createQuery(
            "select m from TestHoge m where m.id = :id",
            TestHoge::class.java
        )
        query.setParameter("id", id)
        query.setMaxResults(1)
        if (query.resultList.isNotEmpty()) {
            return query.resultList[0]
        } else {
            return null
        }
    }

    override fun deleteAll(): List<TestHoge> {
        val query = entityManager.createQuery(
            "select m from TestHoge m",
            TestHoge::class.java
        )
        val resultList = query.resultList as List<TestHoge>
        resultList.forEach {
            entityManager.remove(it)
        }
        return resultList
    }
}