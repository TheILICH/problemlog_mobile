package com.example.problemlog.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// https://codeforces.com/api/problemset.problems?tags=dp
interface CodeforcesApi {

    @GET("problemset.problems")
    suspend fun getProblems(@Query("tags") tags: String): CfResponse<CfProblemset>

    companion object {
        private const val BASE_URL = "https://codeforces.com/api/"

        // one retrofit object for the whole app, created on first use
        val instance: CodeforcesApi by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(CodeforcesApi::class.java)
        }
    }
}
