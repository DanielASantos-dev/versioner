package com.example.versioner.exception

class BranchNotFoundException(message: String) : RuntimeException(message)
class CommitNotFoundException(message: String) : RuntimeException(message)
class MergeConflictException(message: String, val conflicts: List<String>) : RuntimeException(message)
class InvalidFileHashException(message: String) : RuntimeException(message)