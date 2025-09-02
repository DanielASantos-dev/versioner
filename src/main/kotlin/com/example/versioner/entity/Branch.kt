package com.example.versioner.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne

@Entity
data class Branch(
    @Id
    val name: String,
    @ManyToOne
    @JoinColumn(name = "commit_hash")
    val headCommitHash: Commit? = null,
)