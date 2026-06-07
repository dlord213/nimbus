package com.mirimomekiku.nimbus.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_collections")
data class CollectionFolderEntity(
    @PrimaryKey val folderId: String,
    val folderName: String,
    val accentColorHex: String = "#FFFFFF"
)

@Entity(
    tableName = "collection_game_cross_ref",
    primaryKeys = ["folderId", "packageName"]
)
data class CollectionJunctionEntity(
    val folderId: String,
    val packageName: String
)
