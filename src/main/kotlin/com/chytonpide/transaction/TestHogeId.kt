package com.chytonpide.transaction

import jakarta.persistence.Column
import jakarta.persistence.Embeddable

@Embeddable
data class TestHogeId(@Column(name = "id") val id: String) {
}