package com.mirimomekiku.nimbus.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface RetroAchievementsApi {
    @GET("API_GetUserSummary.php")
    suspend fun getUserSummary(
        @Query("z") apiKey: String,
        @Query("u") targetUser: String,
        @Query("y") authKey: String
    ): Map<String, Any?>

    @GET("API_GetGameInfoAndUserProgress.php")
    suspend fun getGameProgress(
        @Query("z") apiKey: String,
        @Query("u") targetUser: String,
        @Query("g") gameId: Int,
        @Query("y") authKey: String
    ): Map<String, Any?>
}
