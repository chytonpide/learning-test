package com.chytonpide.transaction

import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.jdbc.Sql
import org.springframework.transaction.UnexpectedRollbackException
import org.springframework.transaction.support.TransactionTemplate
import kotlin.test.Test


@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Sql(scripts = ["classpath:sql/schema.sql"])
open class TransactionRollbackTest(
    @Autowired private val outerService: OuterService,
    @Autowired private val testHogeRepository: TestHogeRepository,
    @Autowired private val transactionTemplate: TransactionTemplate
) {
    private fun <T> inNewTx(block: () -> T): T =
        transactionTemplate.execute { block() }!!

    @BeforeEach
    fun setup() {
        inNewTx { testHogeRepository.deleteAll() }
    }

    @Test
    fun `successful transactions`() {
        val outerHoge = TestHoge(TestHogeId("outerId"), "outer")
        val innerHoge = TestHoge(TestHogeId("innerId"), "inner")
        val shouldInnerServiceThrowException = false

        outerService.outerMethodWithInnerRequired(outerHoge, innerHoge, shouldInnerServiceThrowException)

        inNewTx {
            assertNotNull(testHogeRepository.findById(outerHoge.id))
            assertNotNull(testHogeRepository.findById(innerHoge.id))
        }
    }

    @Test
    fun `outerMethodWithRequired rolls back both transactions`() {
        val outerHoge = TestHoge(TestHogeId("outerId"), "outer")
        val innerHoge = TestHoge(TestHogeId("innerId"), "inner")
        val shouldInnerServiceThrowException = true

        assertThrows<RuntimeException> {
            outerService.outerMethodWithInnerRequired(outerHoge, innerHoge, shouldInnerServiceThrowException)
        }

        inNewTx {
            assertNull(testHogeRepository.findById(outerHoge.id))
            assertNull(testHogeRepository.findById(innerHoge.id))
        }
    }

    @Test
    fun `outerMethodWithRequiresNew commits outer but rolls back inner`() {
        val outerHoge = TestHoge(TestHogeId("outerId"), "outer")
        val innerHoge = TestHoge(TestHogeId("innerId"), "inner")
        val shouldInnerServiceThrowException = true

        outerService.outerMethodCatchingExceptionWithInnerRequiresNew(outerHoge, innerHoge, shouldInnerServiceThrowException)

        inNewTx {
            assertNotNull(testHogeRepository.findById(outerHoge.id)) // commit !!
            assertNull(testHogeRepository.findById(innerHoge.id))
        }
    }

    @Test
    fun `outerMethodCatchingException still rolls back outer transaction`() {
        val outerHoge = TestHoge(TestHogeId("outerId"), "outer")
        val innerHoge = TestHoge(TestHogeId("innerId"), "inner")
        val shouldInnerServiceThrowException = true

        // innerService 에서 발생한 예외는 catch 되지만 rollback 이 일어나면서 UnexpectedRollbackException 를 던진다.
        assertThrows<UnexpectedRollbackException> {
            outerService.outerMethodCatchingExceptionWithInnerRequired(outerHoge, innerHoge, shouldInnerServiceThrowException)
        }

        inNewTx {
            assertNull(testHogeRepository.findById(outerHoge.id))
            assertNull(testHogeRepository.findById(innerHoge.id))
        }
    }

}
