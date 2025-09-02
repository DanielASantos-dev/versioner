package com.example.versioner.entity

import jakarta.persistence.*

@Entity
data class CommitFile(
    @Id @GeneratedValue
    val id: Long = 0,
    @ManyToOne
    @JoinColumn(name = "commit_hash")
    val commit: Commit,
    @ManyToOne @JoinColumn(name = "file_hash")
    val file: File,
    val path: String
)