package com.chytonpide.transaction

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronizationManager


@Service
open class InnerService(
    private val testHogeRepository: TestHogeRepository,
) {

    @Transactional(propagation = Propagation.REQUIRED) // default
    open fun innerMethodWithRequired(innerHoge: TestHoge, shouldThrowException: Boolean) {
        println("inner transaction: current-transaction-name:${TransactionSynchronizationManager.getCurrentTransactionName()}")

        testHogeRepository.save(innerHoge)
        println("inner transaction: repository.save() called")

        if (shouldThrowException) throw RuntimeException("InnerServiceException")
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    open fun innerMethodWithRequiresNew(innerHoge: TestHoge, shouldThrowException: Boolean) {
        println("inner transaction: new-transaction")

        testHogeRepository.save(innerHoge)

        if (shouldThrowException) throw RuntimeException("InnerServiceException")
    }
}