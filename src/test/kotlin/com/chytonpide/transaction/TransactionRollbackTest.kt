package com.chytonpide.transaction

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.TestInstance
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.jdbc.Sql
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionTemplate
import kotlin.test.Test


@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Sql(
    scripts = ["classpath:sql/schema.sql"]
)
open class TransactionRollbackTest(
    @Autowired private val testHogeRepository: TestHogeRepository,
    @Autowired private val transactionTemplate: TransactionTemplate
) {

    private lateinit var innerService: InnerService
    private lateinit var outerService: OuterService


    // 헬퍼 : 새 트랜잭션 안에서 확인
    private fun <T> inNewTx(block: () -> T): T =
        transactionTemplate.execute { block() }!!

    @BeforeEach
    fun setup() {
        innerService = InnerService(testHogeRepository)
        outerService = OuterService(innerService, testHogeRepository)
        inNewTx { testHogeRepository.deleteAll() }
    }


    @Transactional
    @Test
    open fun saveAndFind() {
        // given
        val id = TestHogeId("innerId")
        val testHoge = TestHoge(id, "inner")

        // when
        testHogeRepository.save(testHoge)

        // then
        val loaded = testHogeRepository.findById(testHoge.id)
        assert(loaded == testHoge)
    }

}
