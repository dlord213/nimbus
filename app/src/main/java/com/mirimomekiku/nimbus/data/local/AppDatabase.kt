package com.mirimomekiku.nimbus.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ImportedGameEntity::class,
        UserProfileEntity::class,
        UserGamePlaytimeEntity::class,
        GameAchievementSummaryEntity::class,
        CollectionFolderEntity::class,
        CollectionJunctionEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun importDao(): ImportDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun collectionDao(): CollectionDao
}
