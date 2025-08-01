package com.chytonpide.transaction


import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.support.TransactionSynchronizationManager

open class OuterService(
    private val innerService: InnerService,
    private val testHogeRepository: TestHogeRepository
) {

    @Transactional
    open fun outerMethodWithRequired() {
        println("outer transaction: started, name:${TransactionSynchronizationManager.getCurrentTransactionName()}")

        val testHoge = TestHoge(TestHogeId("outerId"), "outer")
        testHogeRepository.save(testHoge)
        println("outer transaction: repository.save() called")


        innerService.innerMethodWithRequired()
        println("outer transaction: end")
    }

    @Transactional
    open fun outerMethodWithRequiresNew() {
        println("outer transaction: started, name:${TransactionSynchronizationManager.getCurrentTransactionName()}")

        val testHoge = TestHoge(TestHogeId("outerId"), "outer")
        testHogeRepository.save(testHoge)
        println("outer transaction: repository.save() called")

        try {
            innerService.innerMethodWithRequiresNew()
        } catch (e: Exception) {
            println("outer transaction:: inner service exception catch: ${e.message}")
        }

        println("outer transaction: end")
    }

    @Transactional
    open fun outerMethodCatchingException() {
        println("outer transaction: started, name:${TransactionSynchronizationManager.getCurrentTransactionName()}")

        val testHoge = TestHoge(TestHogeId("outerId"), "outer")
        testHogeRepository.save(testHoge)
        println("outer transaction: repository.save() called")

        try {
            innerService.innerMethodWithRequired()
        } catch (e: Exception) {
            println("outer transaction: inner service exception catch: ${e.message}")
            println("outer transaction: rollback-only-status: ${TransactionSynchronizationManager.isCurrentTransactionReadOnly()}")

            val testHoge = TestHoge(TestHogeId("outerId"), "outer")
            testHogeRepository.save(testHoge)
        }
        println("outer transaction: end, roll-back")
    }
}