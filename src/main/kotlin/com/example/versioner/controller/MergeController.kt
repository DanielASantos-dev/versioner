package com.example.versioner.controller

import com.example.versioner.dto.MergeBranchesRequest
import com.example.versioner.entity.Commit
import com.example.versioner.service.MergeService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/merge")
class MergeController(
    private val mergeService: MergeService
) {
    @PostMapping("/branches")
    fun mergeBranches(@RequestBody request: MergeBranchesRequest): Commit {
        return mergeService.mergeBranches(
            targetBranchName = request.targetBranchName,
            sourceBranchName = request.sourceBranchName,
            author = request.author,
            message = request.message,
            conflictResolutions = request.conflictResolutions
        )
    }
}
