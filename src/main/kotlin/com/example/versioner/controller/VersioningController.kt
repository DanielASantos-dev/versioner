package com.example.versioner.controller

import com.example.versioner.dto.CreateBranchRequest
import com.example.versioner.dto.CreateCommitRequest
import com.example.versioner.dto.UploadFileRequest
import com.example.versioner.entity.Branch
import com.example.versioner.entity.Commit
import com.example.versioner.entity.File
import com.example.versioner.service.VersioningService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/versioning")
class VersioningController(
    private val versioningService: VersioningService
) {
    @PostMapping("/branches")
    fun createBranch(@RequestBody req: CreateBranchRequest): Branch =
        versioningService.createBranch(req.branchName, req.baseCommitHash)

    @PostMapping("/files")
    fun uploadFile(@RequestBody req: UploadFileRequest): File =
        versioningService.saveFileIfNotExists(req.hash, req.seKey, req.fileSize)

    @PostMapping("/commits")
    fun createCommit(@RequestBody req: CreateCommitRequest): Commit =
        versioningService.createCommit(
            author = req.author,
            message = req.message,
            branchName = req.branchName,
            fileBindings = req.files.map { it.filePath to it.fileHash }
        )
}
