package com.example.problemlog.data

import com.example.problemlog.data.local.AttemptEntity
import com.example.problemlog.data.local.ProblemDao
import com.example.problemlog.data.local.toEntity
import com.example.problemlog.data.local.toProblem
import com.example.problemlog.data.remote.CfProblemset
import com.example.problemlog.data.remote.CodeforcesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException

// error with a message that can be shown to user as it is
class BrowseException(message: String) : Exception(message)

// the only class that talks to the database and the api, viewmodel never sees room or retrofit types
class ProblemRepository(
    private val dao: ProblemDao,
    private val api: CodeforcesApi
) {

    // ---------- local database ----------

    val problems: Flow<List<Problem>> = dao.observeAll()
        .map { rows -> rows.map { it.toProblem() } }

    suspend fun upsert(problem: Problem) = dao.upsertProblem(problem.toEntity())

    suspend fun delete(id: String) = dao.deleteProblem(id)

    suspend fun logAttempt(id: String, verdict: Verdict, minutes: Int) =
        dao.insertAttempt(
            AttemptEntity(
                problemId = id,
                verdict = verdict,
                minutes = minutes,
                timestamp = System.currentTimeMillis()
            )
        )

    suspend fun undoLastAttempt(id: String) = dao.deleteLastAttempt(id)

    suspend fun loadSamples() {
        val samples = sampleProblems()
        dao.insertSamplesIfEmpty(
            problems = samples.map { it.toEntity() },
            attempts = samples.flatMap { p -> p.attempts.map { it.toEntity(p.id) } }
        )
    }

    // ---------- codeforces api ----------

    // tag -> problems, so going back to a tag does not call the api again
    private val cache = mutableMapOf<String, List<CodeforcesProblem>>()

    suspend fun fetchCodeforcesProblems(tag: String): List<CodeforcesProblem> {
        cache[tag]?.let { return it }

        val response = try {
            api.getProblems(tag)
        } catch (e: IOException) {
            throw BrowseException("Could not reach Codeforces. Check internet and try again")
        } catch (e: HttpException) {
            // codeforces allows 1 request per 2 seconds, fast tapping gives errors here
            throw BrowseException("Codeforces answered with error ${e.code()}. Wait a moment and retry")
        }

        val result = response.result
        if (response.status != "OK" || result == null) {
            throw BrowseException(response.comment ?: "Codeforces returned no data")
        }

        return result.toDomain().also { cache[tag] = it }
    }
}

// api objects -> app model: join solved counts, drop unrated problems, most solved first
fun CfProblemset.toDomain(): List<CodeforcesProblem> {
    val solved = problemStatistics.associate { "${it.contestId}${it.index}" to it.solvedCount }
    return problems
        .filter { it.contestId != null && it.rating != null }
        .map { p ->
            val id = "${p.contestId}${p.index}"
            CodeforcesProblem(
                id = id,
                title = p.name,
                rating = p.rating ?: 0,
                tags = p.tags.filterNot { it.startsWith("*") },   // "*special" is not a real topic
                solvedCount = solved[id] ?: 0
            )
        }
        .sortedByDescending { it.solvedCount }
}
