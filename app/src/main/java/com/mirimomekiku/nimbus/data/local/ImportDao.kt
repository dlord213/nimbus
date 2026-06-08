package com.mirimomekiku.nimbus.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ImportDao {
    @Query("SELECT * FROM imported_games")
    fun getAllImportedGames(): Flow<List<ImportedGameEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: ImportedGameEntity)

    @Delete
    suspend fun removeGame(game: ImportedGameEntity)

    @Query("DELETE FROM imported_games WHERE packageName = :packageName AND isEmulatorShortcut = 0")
    suspend fun removeStandardApp(packageName: String)

    @Query("DELETE FROM imported_games WHERE id = :id")
    suspend fun removeGameById(id: String)

    @Query("SELECT * FROM imported_games WHERE id = :id")
    suspend fun getGameById(id: String): ImportedGameEntity?

    @Query("UPDATE imported_games SET displayOrderWeight = :weight WHERE id = :id")
    suspend fun updateDisplayOrderWeight(id: String, weight: Int)
}
