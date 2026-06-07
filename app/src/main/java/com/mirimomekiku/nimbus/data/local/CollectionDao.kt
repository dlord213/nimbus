package com.mirimomekiku.nimbus.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolder(folder: CollectionFolderEntity)

    @Query("DELETE FROM app_collections WHERE folderId = :folderId")
    suspend fun deleteFolder(folderId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJunction(junction: CollectionJunctionEntity)

    @Query("DELETE FROM collection_game_cross_ref WHERE folderId = :folderId AND packageName = :packageName")
    suspend fun deleteJunction(folderId: String, packageName: String)

    @Query("DELETE FROM collection_game_cross_ref WHERE folderId = :folderId")
    suspend fun deleteJunctionsForFolder(folderId: String)

    @Query("SELECT * FROM app_collections")
    fun getAllFolders(): Flow<List<CollectionFolderEntity>>

    @Query("SELECT * FROM collection_game_cross_ref WHERE folderId = :folderId")
    fun getJunctionsForFolder(folderId: String): Flow<List<CollectionJunctionEntity>>

    @Query("SELECT * FROM collection_game_cross_ref")
    fun getAllJunctions(): Flow<List<CollectionJunctionEntity>>
}
