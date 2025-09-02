package com.example.versioner.repository

import com.example.versioner.entity.File
import org.springframework.data.jpa.repository.JpaRepository

interface FileRepository : JpaRepository<File, String>
