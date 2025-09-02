package com.example.versioner.repository

import com.example.versioner.entity.Commit
import com.example.versioner.entity.CommitFile
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

interface CommitRepository : JpaRepository<Commit, String>
