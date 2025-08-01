package com.chytonpide.transaction


import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronizationManager

@Service
open class OuterService(
    private val innerService: InnerService,
    private val testHogeRepository: TestHogeRepository,
) {

    @Transactional
    open fun outerMethodWithInnerRequired(outerHoge: TestHoge, innerHoge: TestHoge, shouldInnerServiceThrowException: Boolean) {
        println("outer transaction: started, name:${TransactionSynchronizationManager.getCurrentTransactionName()}")

        testHogeRepository.save(outerHoge)
        println("outer transaction: repository.save(hogeToSave) called")


        innerService.innerMethodWithRequired(innerHoge, shouldInnerServiceThrowException)
        println("outer transaction: end")
    }

    @Transactional
    open fun outerMethodCatchingExceptionWithInnerRequiresNew(outerHoge: TestHoge, innerHoge: TestHoge, shouldInnerServiceThrowException: Boolean) {
        println("outer transaction: started, name:${TransactionSynchronizationManager.getCurrentTransactionName()}")

        val testHoge = TestHoge(TestHogeId("outerId"), "outer")
        testHogeRepository.save(testHoge)
        println("outer transaction: repository.save() called")

        try {
            innerService.innerMethodWithRequiresNew(innerHoge, shouldInnerServiceThrowException)
        } catch (e: Exception) {
            println("outer transaction:: inner service exception catch: ${e.message}")
        }

        println("outer transaction: end")
    }

    @Transactional
    open fun outerMethodCatchingExceptionWithInnerRequired(outerHoge: TestHoge, innerHoge: TestHoge, shouldInnerServiceThrowException: Boolean) {
        println("outer transaction: started, name:${TransactionSynchronizationManager.getCurrentTransactionName()}")

        testHogeRepository.save(outerHoge)
        println("outer transaction: repository.save() called")

        try {
            innerService.innerMethodWithRequired(innerHoge, shouldInnerServiceThrowException)
        } catch (e: Exception) {
            println("outer transaction: inner service exception catch: ${e.message}")
        }
        println("outer transaction: end, roll-back")
    }
}