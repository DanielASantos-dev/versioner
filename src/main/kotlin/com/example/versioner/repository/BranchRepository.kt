package com.example.versioner.repository

import com.example.versioner.entity.Branch
import com.example.versioner.entity.CommitFile
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface BranchRepository : JpaRepository<Branch, String>
