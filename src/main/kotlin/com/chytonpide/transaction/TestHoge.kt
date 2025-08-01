package com.chytonpide.transaction

import jakarta.persistence.*
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.LocalDateTime

@Entity
@Table(name = "test_hoge")
@EntityListeners(AuditingEntityListener::class)
class TestHoge(id: TestHogeId, name: String) {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var surrogateId: Long = 0
        private set

    @Embedded
    var id: TestHogeId = id
        private set

    @Column(name = "name")
    var name: String = name
        private set

    @Column(name = "removed")
    var removed: Boolean
        private set

    @CreatedDate
    @Column(name = "created_dtm", updatable = false)
    var createdDtm: LocalDateTime
        private set

    @LastModifiedDate
    @Column(name = "modified_dtm")
    var modifiedDtm: LocalDateTime
        private set

    init {
        this.removed = false
        this.createdDtm = LocalDateTime.now()
        this.modifiedDtm = LocalDateTime.now()
    }
}