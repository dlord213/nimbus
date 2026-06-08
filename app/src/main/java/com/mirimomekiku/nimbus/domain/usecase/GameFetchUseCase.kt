package com.mirimomekiku.nimbus.domain.usecase

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.mirimomekiku.nimbus.data.local.ImportDao
import android.graphics.drawable.Drawable
import com.mirimomekiku.nimbus.domain.model.GameApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.io.File
import javax.inject.Inject

class GameFetchUseCase @Inject constructor(
    private val packageManager: PackageManager,
    private val importDao: ImportDao
) {
    private fun isEmulatorPackage(packageName: String, label: String): Boolean {
        val lowerPkg = packageName.lowercase()
        val lowerLabel = label.lowercase()
        return lowerPkg.contains("retroarch") ||
               lowerPkg.contains("dolphinemu") ||
               lowerPkg.contains("citra") ||
               lowerPkg.contains("yuzu") ||
               lowerPkg.contains("aethersx2") ||
               lowerPkg.contains("ppsspp") ||
               lowerPkg.contains("duckstation") ||
               lowerPkg.contains("mupen64") ||
               lowerPkg.contains("redream") ||
               lowerPkg.contains("pizzaboy") ||
               lowerPkg.contains("lemuroid") ||
               lowerPkg.contains("play!") ||
               lowerPkg.contains("skyline") ||
               lowerLabel.contains("emulator") ||
               lowerLabel.contains("retroarch") ||
               lowerLabel.contains("dolphin") ||
               lowerLabel.contains("ppsspp") ||
               lowerLabel.contains("citra") ||
               lowerLabel.contains("yuzu") ||
               lowerLabel.contains("aethersx2") ||
               lowerLabel.contains("duckstation") ||
               lowerLabel.contains("mupen") ||
               lowerLabel.contains("classicboy")
    }

    fun execute(): Flow<List<GameApp>> {
        return importDao.getAllImportedGames().map { importedEntities ->
            val resultList = mutableListOf<GameApp>()
            val importedPackages = importedEntities.filter { !it.isEmulatorShortcut }.map { it.packageName }.toSet()

            // 1. Gather all system flagged games and emulators
            val allApps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            allApps.forEach { appInfo ->
                val hasLaunchIntent = packageManager.getLaunchIntentForPackage(appInfo.packageName) != null
                if (!hasLaunchIntent) return@forEach

                val label = appInfo.loadLabel(packageManager).toString()
                val isSystemGame = ((appInfo.category == ApplicationInfo.CATEGORY_GAME)
                        || ((appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0))
                val isEmulator = isEmulatorPackage(appInfo.packageName, label)

                if ((isSystemGame || isEmulator) && !importedPackages.contains(appInfo.packageName)) {
                    resultList.add(
                        GameApp(
                            id = appInfo.packageName,
                            title = label,
                            packageName = appInfo.packageName,
                            icon = appInfo.loadIcon(packageManager),
                            isSystemFlaggedGame = isSystemGame,
                            isAutoDetectedEmulator = isEmulator,
                            displayOrderWeight = 0
                        )
                    )
                }
            }

            // 2. Map all Room database entities
            importedEntities.forEach { entity ->
                // Avoid duplicating
                if (resultList.any { it.id == entity.id }) {
                    return@forEach
                }
                val icon: Drawable = if (!entity.customIconPath.isNullOrEmpty() && File(entity.customIconPath).exists()) {
                    try {
                        Drawable.createFromPath(entity.customIconPath) ?: packageManager.getDefaultActivityIcon()
                    } catch (e: Exception) {
                        packageManager.getDefaultActivityIcon()
                    }
                } else {
                    try {
                        val pkgToLoad = if (entity.isEmulatorShortcut) {
                            entity.targetEmulatorPackage ?: entity.packageName
                        } else {
                            entity.packageName
                        }
                        packageManager.getApplicationIcon(pkgToLoad)
                    } catch (e: Exception) {
                        packageManager.getDefaultActivityIcon()
                    }
                }

                val title = entity.customTitle ?: try {
                    val appInfo = packageManager.getApplicationInfo(entity.packageName, 0)
                    appInfo.loadLabel(packageManager).toString()
                } catch (e: Exception) {
                    entity.packageName
                }

                resultList.add(
                    GameApp(
                        id = entity.id,
                        title = title,
                        packageName = entity.packageName,
                        icon = icon,
                        isSystemFlaggedGame = false,
                        isEmulatorShortcut = entity.isEmulatorShortcut,
                        targetEmulatorPackage = entity.targetEmulatorPackage,
                        romFilePath = entity.romFilePath,
                        customIconPath = entity.customIconPath,
                        displayOrderWeight = entity.displayOrderWeight
                    )
                )
            }

            resultList.sortedWith(
                compareBy<GameApp> { it.displayOrderWeight }
                    .thenBy { it.title }
            )
        }.flowOn(Dispatchers.IO)
    }
}
