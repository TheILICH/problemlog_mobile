package com.example.problemlog.logic

import com.example.problemlog.data.CodeforcesProblem
import com.example.problemlog.data.Problem

// tags you can browse, same names as codeforces uses
val BROWSE_TAGS = listOf(
    "dp", "greedy", "math", "graphs", "binary search",
    "strings", "data structures", "constructive algorithms"
)

enum class RatingBucket(val label: String, val range: IntRange) {
    EASY("800-1199", 800..1199),
    MEDIUM("1200-1599", 1200..1599),
    HARD("1600-1999", 1600..1999),
    EXPERT("2000+", 2000..3500)
}

fun List<CodeforcesProblem>.inBucket(bucket: RatingBucket): List<CodeforcesProblem> =
    filter { it.rating in bucket.range }

// what gets saved when user taps "Add", starts as todo with no attempts
fun CodeforcesProblem.toProblem(): Problem = Problem(
    id = id,
    title = title,
    rating = rating,
    tags = tags,
    notes = "added from codeforces"
)
