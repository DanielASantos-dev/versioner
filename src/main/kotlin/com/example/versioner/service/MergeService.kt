package com.example.versioner.service

import com.example.versioner.dto.ConflictResolutionEntry
import com.example.versioner.entity.Commit
import com.example.versioner.entity.CommitFile
import com.example.versioner.entity.CommitParent
import com.example.versioner.exception.BranchNotFoundException
import com.example.versioner.exception.InvalidFileHashException
import com.example.versioner.exception.MergeConflictException
import com.example.versioner.repository.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID

@Service
class MergeService(
    private val branchRepository: BranchRepository,
    private val commitRepository: CommitRepository,
    private val fileRepository: FileRepository,
    private val commitFileRepository: CommitFileRepository,
    private val commitParentRepository: CommitParentRepository
) {
    @Transactional
    fun mergeBranches(
        targetBranchName: String,
        sourceBranchName: String,
        author: String,
        message: String,
        conflictResolutions: List<ConflictResolutionEntry> = emptyList()
    ): Commit {
        if (targetBranchName == sourceBranchName) {
            throw IllegalArgumentException("Cannot merge a branch into itself.")
        }

        val targetBranch = branchRepository.findById(targetBranchName)
            .orElseThrow { BranchNotFoundException("Target branch '$targetBranchName' not found.") }
        val sourceBranch = branchRepository.findById(sourceBranchName)
            .orElseThrow { BranchNotFoundException("Source branch '$sourceBranchName' not found.") }

        val targetHeadCommit: Commit = targetBranch.headCommitHash
            ?: throw IllegalStateException("Target branch '$targetBranchName' has no commits.")
        val sourceHeadCommit: Commit = sourceBranch.headCommitHash
            ?: throw IllegalStateException("Source branch '$sourceBranchName' has no commits.")

        if (targetHeadCommit == sourceHeadCommit) {
            throw IllegalStateException("Source branch '$sourceBranchName' is already up-to-date with target branch '$targetBranchName'.")
        }

        val targetFiles = getCommitFilesMap(targetHeadCommit.hash)
        val sourceFiles = getCommitFilesMap(sourceHeadCommit.hash)

        val finalFilesForMerge = mutableMapOf<String, String>()
        val conflicts = mutableListOf<String>()
        val allFilePaths = (targetFiles.keys + sourceFiles.keys).distinct()

        for (filePath in allFilePaths) {
            val targetFileHash = targetFiles[filePath]
            val sourceFileHash = sourceFiles[filePath]
            val resolvedEntry = conflictResolutions.find { it.filePath == filePath }

            when {
                sourceFileHash == null && targetFileHash != null -> {
                    finalFilesForMerge[filePath] = targetFileHash
                }
                targetFileHash == null && sourceFileHash != null -> {
                    finalFilesForMerge[filePath] = sourceFileHash
                }
                targetFileHash != null -> {
                    if (targetFileHash == sourceFileHash) {
                        finalFilesForMerge[filePath] = targetFileHash
                    } else {
                        if (resolvedEntry != null) {
                            if (!fileRepository.existsById(resolvedEntry.resolvedFileHash)) {
                                throw InvalidFileHashException("Resolved file hash '${resolvedEntry.resolvedFileHash}' for path '$filePath' does not exist.")
                            }
                            finalFilesForMerge[filePath] = resolvedEntry.resolvedFileHash
                        } else {
                            conflicts.add(filePath)
                        }
                    }
                }
            }
        }

        if (conflicts.isNotEmpty()) {
            throw MergeConflictException("Merge conflicts detected. Please resolve them.", conflicts)
        }

        val mergeCommitHash = UUID.randomUUID().toString()
        val mergeCommit = Commit(
            hash = mergeCommitHash,
            author = author,
            message = "Merge branch '$sourceBranchName' into '$targetBranchName'\n\n$message",
            timestamp = LocalDateTime.now()
        )
        val mergeCommitSaved = commitRepository.save(mergeCommit)

        commitParentRepository.save(CommitParent(commit = mergeCommitSaved, parent = targetHeadCommit))
        commitParentRepository.save(CommitParent(commit = mergeCommitSaved, parent = sourceHeadCommit))

        finalFilesForMerge.forEach { (filePath, fileHash) ->
            val fileEntity = fileRepository.findById(fileHash)
                .orElseThrow { InvalidFileHashException("File with hash '$fileHash' not found for path '$filePath' during merge commit creation.") }
            commitFileRepository.save(CommitFile(commit = mergeCommitSaved, file = fileEntity, path = filePath))
        }

        branchRepository.save(targetBranch.copy(
            headCommitHash = mergeCommitSaved
        ))
        return mergeCommitSaved
    }

    private fun getCommitFilesMap(commitHash: String): Map<String, String> {
        return commitFileRepository.findByCommitHash(commitHash)
            .associate { it.path to it.file.hash }
    }
}
