package com.example.versioner.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne

@Entity
data class CommitParent(
    @Id
    @GeneratedValue
    val id: Long = 0,
    @ManyToOne
    @JoinColumn(name = "commit_hash")
    val commit: Commit,
    @ManyToOne
    @JoinColumn(name = "parent_hash")
    val parent: Commit
)
