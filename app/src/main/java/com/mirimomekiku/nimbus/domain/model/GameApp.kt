package com.mirimomekiku.nimbus.domain.model

import android.graphics.drawable.Drawable

data class GameApp(
    val id: String,
    val title: String,
    val packageName: String,
    val icon: Drawable,
    val isSystemFlaggedGame: Boolean,
    val isEmulatorShortcut: Boolean = false,
    val targetEmulatorPackage: String? = null,
    val romFilePath: String? = null,
    val customIconPath: String? = null,
    val isAutoDetectedEmulator: Boolean = false,
    val displayOrderWeight: Int = 0
)
