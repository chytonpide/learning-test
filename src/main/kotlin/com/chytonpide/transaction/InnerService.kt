package com.chytonpide.transaction

import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronizationManager


open class InnerService(
    private val testHogeRepository: TestHogeRepository
) {

    @Transactional(propagation = Propagation.REQUIRED) // default
    open fun innerMethodWithRequired() {
        println("inner transaction: current-transaction-name:${TransactionSynchronizationManager.getCurrentTransactionName()}")

        val testHoge = TestHoge(TestHogeId("innerId"), "inner")
        testHogeRepository.save(testHoge)
        println("inner transaction: repository.save() called")


        throw RuntimeException("InnerServiceException")
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    open fun innerMethodWithRequiresNew() {
        println("inner transaction: new-transaction")

        val testHoge = TestHoge(TestHogeId("innerId"), "inner")
        testHogeRepository.save(testHoge)

        // 예외 발생!
        throw RuntimeException("InnerServiceException")
    }
}