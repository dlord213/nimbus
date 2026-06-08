package com.mirimomekiku.nimbus.core.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mirimomekiku.nimbus.core.data.model.ControllerLayoutSetting
import com.mirimomekiku.nimbus.core.data.model.DrawerStyleSetting
import com.mirimomekiku.nimbus.core.data.model.IconShapeSetting
import com.mirimomekiku.nimbus.core.data.model.ColorPackSetting
import com.mirimomekiku.nimbus.core.data.model.LauncherSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "launcher_settings")

@Singleton
class PreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object PreferencesKeys {
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val DRAWER_STYLE = stringPreferencesKey("drawer_style")
        val USE_MATERIAL3 = booleanPreferencesKey("use_material3")
        val AUDIO_ENABLED = booleanPreferencesKey("audio_enabled")
        val VIBRATE_ENABLED = booleanPreferencesKey("vibrate_enabled")
        val CONTROLLER_LAYOUT = stringPreferencesKey("controller_layout")
        val CUSTOM_BG_PATH = stringPreferencesKey("custom_bg_path")
        val UI_SCALE = floatPreferencesKey("ui_scale")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DEFAULT_PROFILE_ID = stringPreferencesKey("default_profile_id")
        val FAVORITES = stringSetPreferencesKey("favorite_game_ids")
        val DARK_MODE  = booleanPreferencesKey("dark_mode")
        val COLOR_PACK = stringPreferencesKey("color_pack")
    }

    val launcherSettingsFlow: Flow<LauncherSettings> = context.dataStore.data.map { preferences ->
        val iconShape = try {
            IconShapeSetting.valueOf(
                preferences[PreferencesKeys.ICON_SHAPE] ?: IconShapeSetting.ROUNDED.name
            )
        } catch (e: Exception) {
            IconShapeSetting.ROUNDED
        }
        val drawerStyle = try {
            DrawerStyleSetting.valueOf(
                preferences[PreferencesKeys.DRAWER_STYLE] ?: DrawerStyleSetting.CAROUSEL.name
            )
        } catch (e: Exception) {
            DrawerStyleSetting.CAROUSEL
        }
        val useMaterial3 = preferences[PreferencesKeys.USE_MATERIAL3] ?: false
        val audioEnabled = preferences[PreferencesKeys.AUDIO_ENABLED] ?: true
        val vibrateEnabled = preferences[PreferencesKeys.VIBRATE_ENABLED] ?: true
        val controllerLayout = try {
            ControllerLayoutSetting.valueOf(
                preferences[PreferencesKeys.CONTROLLER_LAYOUT] ?: ControllerLayoutSetting.XBOX.name
            )
        } catch (e: Exception) {
            ControllerLayoutSetting.XBOX
        }
        val customBgPath = preferences[PreferencesKeys.CUSTOM_BG_PATH]
        val uiScale = preferences[PreferencesKeys.UI_SCALE] ?: 1.0f
        val isOnboardingCompleted = preferences[PreferencesKeys.ONBOARDING_COMPLETED] ?: false
        val defaultProfileId = preferences[PreferencesKeys.DEFAULT_PROFILE_ID]
        val favoriteGameIds = preferences[PreferencesKeys.FAVORITES] ?: emptySet()
        val darkMode = preferences[PreferencesKeys.DARK_MODE] ?: false
        val colorPack = try {
            ColorPackSetting.valueOf(
                preferences[PreferencesKeys.COLOR_PACK] ?: ColorPackSetting.TECHNO_ZEN.name
            )
        } catch (e: Exception) {
            ColorPackSetting.TECHNO_ZEN
        }

        LauncherSettings(
            iconShape = iconShape,
            drawerStyle = drawerStyle,
            useMaterial3 = useMaterial3,
            audioEnabled = audioEnabled,
            vibrateEnabled = vibrateEnabled,
            controllerLayout = controllerLayout,
            customBackgroundPath = customBgPath,
            uiScale = uiScale,
            isOnboardingCompleted = isOnboardingCompleted,
            defaultProfileId = defaultProfileId,
            favoriteGameIds = favoriteGameIds,
            darkMode = darkMode,
            colorPack = colorPack
        )
    }

    suspend fun updateIconShape(setting: IconShapeSetting) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ICON_SHAPE] = setting.name
        }
    }

    suspend fun updateDrawerStyle(setting: DrawerStyleSetting) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DRAWER_STYLE] = setting.name
        }
    }

    suspend fun updateUseMaterial3(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.USE_MATERIAL3] = enabled
        }
    }

    suspend fun updateAudioEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUDIO_ENABLED] = enabled
        }
    }

    suspend fun updateVibrateEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VIBRATE_ENABLED] = enabled
        }
    }

    suspend fun updateControllerLayout(setting: ControllerLayoutSetting) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CONTROLLER_LAYOUT] = setting.name
        }
    }

    suspend fun updateCustomBackgroundPath(path: String?) {
        context.dataStore.edit { preferences ->
            if (path == null) {
                preferences.remove(PreferencesKeys.CUSTOM_BG_PATH)
            } else {
                preferences[PreferencesKeys.CUSTOM_BG_PATH] = path
            }
        }
    }

    suspend fun updateUiScale(scale: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.UI_SCALE] = scale
        }
    }

    suspend fun updateOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun updateDefaultProfileId(profileId: String?) {
        context.dataStore.edit { preferences ->
            if (profileId == null) {
                preferences.remove(PreferencesKeys.DEFAULT_PROFILE_ID)
            } else {
                preferences[PreferencesKeys.DEFAULT_PROFILE_ID] = profileId
            }
        }
    }

    suspend fun toggleFavoriteGame(gameId: String) {
        context.dataStore.edit { preferences ->
            val current = preferences[PreferencesKeys.FAVORITES] ?: emptySet()
            val next = if (current.contains(gameId)) current - gameId else current + gameId
            preferences[PreferencesKeys.FAVORITES] = next
        }
    }

    suspend fun updateDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DARK_MODE] = enabled
        }
    }

    suspend fun updateColorPack(setting: ColorPackSetting) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.COLOR_PACK] = setting.name
            preferences[PreferencesKeys.DARK_MODE] = (setting == ColorPackSetting.MIDNIGHT_SLATE)
        }
    }
}
