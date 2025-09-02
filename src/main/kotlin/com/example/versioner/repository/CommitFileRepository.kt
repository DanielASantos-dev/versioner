package com.example.versioner.repository

import com.example.versioner.entity.CommitFile
import org.springframework.data.jpa.repository.JpaRepository


interface CommitFileRepository : JpaRepository<CommitFile, Long> {
    fun findByCommitHash(commitHash: String): List<CommitFile>
}