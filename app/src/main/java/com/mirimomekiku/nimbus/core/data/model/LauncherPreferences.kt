package com.mirimomekiku.nimbus.core.data.model

enum class IconShapeSetting { ROUNDED, SQUARE, SQUIRCLE }
enum class DrawerStyleSetting { GRID, LIST, CAROUSEL }
enum class ControllerLayoutSetting { XBOX, PLAYSTATION, SWITCH }
enum class ColorPackSetting { TECHNO_ZEN, AERO_TURQUOISE, MIDNIGHT_SLATE }

data class LauncherSettings(
    val iconShape: IconShapeSetting,
    val drawerStyle: DrawerStyleSetting,
    val useMaterial3: Boolean,
    val audioEnabled: Boolean,
    val vibrateEnabled: Boolean,
    val controllerLayout: ControllerLayoutSetting,
    val customBackgroundPath: String?, // Null values defaults to base Techno-Zen gradient
    val uiScale: Float = 1.0f,
    val isOnboardingCompleted: Boolean = false,
    val defaultProfileId: String? = null,
    val favoriteGameIds: Set<String> = emptySet(),
    val darkMode: Boolean = false, // Toggles between light Wii U and dark GamePad theme
    val colorPack: ColorPackSetting = ColorPackSetting.TECHNO_ZEN
)
