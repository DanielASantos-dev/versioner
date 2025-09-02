package com.example.versioner.service
import com.example.versioner.entity.*
import com.example.versioner.repository.*
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
@Service
class VersioningService(
    private val branchRepository: BranchRepository,
    private val commitRepository: CommitRepository,
    private val commitParentRepository: CommitParentRepository,
    private val fileRepository: FileRepository,
    private val commitFileRepository: CommitFileRepository
) {
    @Transactional
    fun createBranch(branchName: String, baseCommitHash: String?): Branch {
        val headCommit: Commit? = baseCommitHash?.let {
            commitRepository.findById(it).orElseThrow { IllegalArgumentException("Commit base não encontrado") }
        }
        if (branchRepository.existsById(branchName)) {
            throw IllegalArgumentException("Branch já existe com este nome!")
        }
        val branch = Branch(name = branchName, headCommitHash = headCommit)
        return branchRepository.save(branch)
    }
    @Transactional
    fun saveFileIfNotExists(hash: String, seKey: String, fileSize: Long): File {
        return fileRepository.findById(hash).orElseGet {
            fileRepository.save(
                File(hash = hash, seKey = seKey, fileSize = fileSize)
            )
        }
    }
    @Transactional
    fun createCommit(
        author: String,
        message: String,
        fileBindings: List<Pair<String, String>>,
        branchName: String
    ): Commit {
        val branch = branchRepository.findById(branchName).orElseThrow {
            IllegalArgumentException("Branch não encontrada")
        }
        val parentCommit = branch.headCommitHash
        val newCommitHash = generateCommitHash(author, message, fileBindings, parentCommit?.hash)
        val newCommit = commitRepository.save(Commit(
            hash = newCommitHash,
            author = author,
            timestamp = LocalDateTime.now(),
            message = message
        ))
        if (parentCommit != null) {
            val parentRef = CommitParent(commit = newCommit, parent = parentCommit)
            commitParentRepository.save(parentRef)
        }
        fileBindings.forEach { (filePath, fileHash) ->
            val file = fileRepository.findById(fileHash)
                .orElseThrow { IllegalArgumentException("Arquivo não encontrado: $fileHash") }
            val commitFile = CommitFile(commit = newCommit, file = file, path = filePath)
            commitFileRepository.save(commitFile)
        }
        branchRepository.save(branch.copy(headCommitHash = newCommit))
        return newCommit
    }
    private fun generateCommitHash(
        author: String, message: String, files: List<Pair<String, String>>, parentHash: String?
    ): String {
        val base = "$author|$message|$parentHash|" + files.joinToString("|") { "${it.first}:${it.second}" }
        return base.hashCode().toString()
    }
}
