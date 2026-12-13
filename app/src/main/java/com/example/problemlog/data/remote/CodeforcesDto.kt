package com.example.problemlog.data.remote

// same shape as codeforces json, gson fills these by field names

// every codeforces answer: status "OK" + result, or status "FAILED" + comment
data class CfResponse<T>(
    val status: String,
    val comment: String?,
    val result: T?
)

data class CfProblemset(
    val problems: List<CfProblem>,
    val problemStatistics: List<CfProblemStat>
)

// contestId and rating can be missing, so nullable
data class CfProblem(
    val contestId: Int?,
    val index: String,
    val name: String,
    val rating: Int?,
    val tags: List<String>
)

data class CfProblemStat(
    val contestId: Int?,
    val index: String,
    val solvedCount: Int
)
