package edu.virginia.cs.helloworld.network

import edu.virginia.cs.helloworld.model.ApiResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path


private const val BASE_URL = "https://ncaa-api.henrygd.me/scoreboard/"

private val retrofit = Retrofit.Builder()
    .addConverterFactory(GsonConverterFactory.create())
    .baseUrl(BASE_URL)
    .build()

interface NcaaApiService {
    @GET("basketball-{gender}/d1/{year}/{month}/{day}")
    suspend fun getGameScores(
        @Path("gender") gender: String,
        @Path("year") year: String,
        @Path("month") month: String,
        @Path("day") day: String
    ): ApiResponse
}

object NcaaApi {
    val retrofitService: NcaaApiService by lazy {
        retrofit.create(NcaaApiService::class.java)
    }
}
