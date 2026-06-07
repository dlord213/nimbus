package com.mirimomekiku.nimbus.data.local

import androidx.room.Entity

@Entity(
    tableName = "user_game_playtime",
    primaryKeys = ["userId", "gameId"]
)
data class UserGamePlaytimeEntity(
    val userId: String,
    val gameId: String,
    val playTimeMinutes: Long = 0,
    val lastPlayedTimestamp: Long = System.currentTimeMillis()
)
