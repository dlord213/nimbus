package com.mirimomekiku.nimbus.data.local

import androidx.room.Entity

@Entity(
    tableName = "game_achievements",
    primaryKeys = ["userId", "shortcutId"]
)
data class GameAchievementSummaryEntity(
    val userId: String,
    val shortcutId: String,
    val retroAchievementsGameId: Int?,
    val earnedAchievementsCount: Int,
    val totalAchievementsCount: Int,
    val progressPercentage: Float,
    val lastSyncTimestamp: Long = System.currentTimeMillis()
)
