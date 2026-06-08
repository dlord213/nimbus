package com.mirimomekiku.nimbus.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "imported_games")
data class ImportedGameEntity(
    @PrimaryKey val id: String, // Generates custom UUID for shortcuts, maps package details for apps
    val packageName: String,
    val customTitle: String? = null,
    val customIconPath: String? = null,
    val isEmulatorShortcut: Boolean = false,
    val targetEmulatorPackage: String? = null,
    val romFilePath: String? = null, // Path parameters directly parsed for deep-linked ISO targets
    val addedTimestamp: Long,
    val displayOrderWeight: Int = 0
)
