package com.example.versioner.dto

data class CreateBranchRequest(
    val branchName: String,
    val baseCommitHash: String? = null
)

data class UploadFileRequest(
    val hash: String,
    val seKey: String,
    val fileSize: Long
)

data class CreateCommitRequest(
    val author: String,
    val message: String,
    val branchName: String,
    val files: List<FileBindingDTO>
)
data class FileBindingDTO(
    val filePath: String,
    val fileHash: String
)

data class ConflictResolutionEntry(
    val filePath: String,
    val resolvedFileHash: String
)

data class MergeBranchesRequest(
    val targetBranchName: String,
    val sourceBranchName: String,
    val author: String,
    val message: String,
    val conflictResolutions: List<ConflictResolutionEntry> = emptyList()
)