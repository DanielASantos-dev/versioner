package com.example.versioner.repository

import com.example.versioner.entity.CommitParent
import org.springframework.data.jpa.repository.JpaRepository

interface CommitParentRepository : JpaRepository<CommitParent, Long> {
    fun findByCommitHash(commitHash: String): List<CommitParent>
}