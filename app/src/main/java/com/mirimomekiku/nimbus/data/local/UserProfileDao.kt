package com.mirimomekiku.nimbus.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {

    // User Profiles
    @Query("SELECT * FROM user_profiles ORDER BY dateCreated ASC")
    fun getAllProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfileById(id: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfileEntity)

    @Delete
    suspend fun deleteProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profiles WHERE id = :id")
    suspend fun deleteProfileById(id: String)

    // User Playtimes
    @Query("SELECT * FROM user_game_playtime WHERE userId = :userId")
    fun getPlaytimesForUser(userId: String): Flow<List<UserGamePlaytimeEntity>>

    @Query("SELECT * FROM user_game_playtime WHERE userId = :userId AND gameId = :gameId LIMIT 1")
    suspend fun getPlaytimeForUserAndGame(userId: String, gameId: String): UserGamePlaytimeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaytime(playtime: UserGamePlaytimeEntity)

    // Game Achievements Cache
    @Query("SELECT * FROM game_achievements WHERE userId = :userId")
    fun getAchievementsForUser(userId: String): Flow<List<GameAchievementSummaryEntity>>

    @Query("SELECT * FROM game_achievements WHERE userId = :userId AND shortcutId = :shortcutId LIMIT 1")
    suspend fun getAchievementsForUserAndGame(userId: String, shortcutId: String): GameAchievementSummaryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievementSummary(summary: GameAchievementSummaryEntity)
}
