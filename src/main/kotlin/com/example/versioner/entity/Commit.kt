package com.example.versioner.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import java.time.LocalDateTime

@Entity
data class Commit(
    @Id
    val hash: String,
    val author: String,
    val timestamp: LocalDateTime,
    val message: String
)