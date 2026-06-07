package com.mirimomekiku.nimbus.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String, // Unique UUID
    val username: String,
    val localAvatarPreset: String, // e.g. "preset_1", "preset_2"
    val raUsername: String? = null,
    val raApiKey: String? = null,
    val dateCreated: Long = System.currentTimeMillis()
)
