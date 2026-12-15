package com.example.traffic_rules.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: AuthRequest): AuthResponse

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: AuthRequest): AuthResponse

    @DELETE("api/v1/auth/account")
    suspend fun deleteAccount()

    @GET("api/v1/theory")
    suspend fun getTheory(): List<TheoryDto>

    @GET("api/v1/questions")
    suspend fun getQuestions(@Query("ticketNumber") ticketNumber: Int? = null): List<QuestionDto>

    @GET("api/v1/results")
    suspend fun getResults(): List<TestResultDto>

    @POST("api/v1/results")
    suspend fun postTestResult(@Body result: TestResultDto): TestResultDto
}
