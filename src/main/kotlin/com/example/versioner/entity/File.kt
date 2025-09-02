package com.example.versioner.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id

@Entity
data class File(
    @Id val hash: String,
    val seKey: String,
    val fileSize: Long
)
