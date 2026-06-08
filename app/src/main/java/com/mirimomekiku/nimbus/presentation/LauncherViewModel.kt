package com.mirimomekiku.nimbus.presentation

import android.content.Context
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mirimomekiku.nimbus.core.data.model.ControllerLayoutSetting
import com.mirimomekiku.nimbus.core.data.model.DrawerStyleSetting
import com.mirimomekiku.nimbus.core.data.model.IconShapeSetting
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import dagger.hilt.android.qualifiers.ApplicationContext
import com.mirimomekiku.nimbus.core.data.model.ColorPackSetting
import com.mirimomekiku.nimbus.core.data.model.LauncherSettings
import com.mirimomekiku.nimbus.core.data.repository.PreferencesRepository
import com.mirimomekiku.nimbus.core.sound.AudioManager
import com.mirimomekiku.nimbus.data.local.ImportDao
import com.mirimomekiku.nimbus.data.local.ImportedGameEntity
import com.mirimomekiku.nimbus.domain.model.GameApp
import com.mirimomekiku.nimbus.domain.usecase.GameFetchUseCase
import com.mirimomekiku.nimbus.presentation.manager.launchGame
import com.mirimomekiku.nimbus.ui.components.ImportableApp
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import com.mirimomekiku.nimbus.data.local.UserProfileDao
import com.mirimomekiku.nimbus.data.local.UserProfileEntity
import com.mirimomekiku.nimbus.data.local.UserGamePlaytimeEntity
import com.mirimomekiku.nimbus.data.local.GameAchievementSummaryEntity
import com.mirimomekiku.nimbus.core.data.repository.RetroAchievementsRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import com.mirimomekiku.nimbus.data.local.CollectionDao
import com.mirimomekiku.nimbus.data.local.CollectionFolderEntity
import com.mirimomekiku.nimbus.data.local.CollectionJunctionEntity
import javax.inject.Inject
import kotlinx.coroutines.flow.first

@HiltViewModel
class LauncherViewModel @Inject constructor(
    private val gameFetchUseCase: GameFetchUseCase,
    private val importDao: ImportDao,
    private val packageManager: PackageManager,
    private val preferencesRepository: PreferencesRepository,
    private val userProfileDao: UserProfileDao,
    private val collectionDao: CollectionDao,
    private val retroAchievementsRepository: RetroAchievementsRepository,
    val audioManager: AudioManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val refreshTrigger = MutableStateFlow(0)

    fun refreshGames() {
        refreshTrigger.value += 1
    }

    val settings: StateFlow<LauncherSettings> = preferencesRepository.launcherSettingsFlow
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            LauncherSettings(
                iconShape = IconShapeSetting.ROUNDED,
                drawerStyle = DrawerStyleSetting.CAROUSEL,
                useMaterial3 = false,
                audioEnabled = true,
                vibrateEnabled = true,
                controllerLayout = ControllerLayoutSetting.XBOX,
                customBackgroundPath = null,
                uiScale = 1.0f,
                isOnboardingCompleted = false,
                defaultProfileId = null
            )
        )

    val games: StateFlow<List<GameApp>> = refreshTrigger
        .flatMapLatest { gameFetchUseCase.execute() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action
            if (action == Intent.ACTION_PACKAGE_ADDED || action == Intent.ACTION_PACKAGE_REMOVED) {
                refreshGames()
            }
        }
    }

    init {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addDataScheme("package")
        }
        context.registerReceiver(packageReceiver, filter)
    }

    val importableApps: StateFlow<List<ImportableApp>> = importDao.getAllImportedGames()
        .map { importedList ->
            val importedSet = importedList.filter { !it.isEmulatorShortcut }.map { it.packageName }.toSet()
            val allApps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            allApps.filter { app ->
                packageManager.getLaunchIntentForPackage(app.packageName) != null
            }.map { appInfo ->
                ImportableApp(
                    title = appInfo.loadLabel(packageManager).toString(),
                    packageName = appInfo.packageName,
                    icon = appInfo.loadIcon(packageManager),
                    isImported = importedSet.contains(appInfo.packageName)
                )
            }.sortedBy { it.title }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeProfileId = MutableStateFlow<String?>(null)
    val activeProfileId: StateFlow<String?> = _activeProfileId.asStateFlow()

    val allProfiles: StateFlow<List<UserProfileEntity>> = userProfileDao.getAllProfiles()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val folders: StateFlow<List<CollectionFolderEntity>> = collectionDao.getAllFolders()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val folderJunctions: StateFlow<List<CollectionJunctionEntity>> = collectionDao.getAllJunctions()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeProfile: StateFlow<UserProfileEntity?> = combine(
        allProfiles,
        _activeProfileId
    ) { list, id ->
        list.find { it.id == id } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activePlaytimes: StateFlow<List<UserGamePlaytimeEntity>> = activeProfile
        .flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else userProfileDao.getPlaytimesForUser(profile.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeAchievements: StateFlow<List<GameAchievementSummaryEntity>> = activeProfile
        .flatMapLatest { profile ->
            if (profile == null) flowOf(emptyList())
            else userProfileDao.getAchievementsForUser(profile.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteGames: StateFlow<List<GameApp>> = combine(
        games,
        settings
    ) { allGames, currentSettings ->
        allGames.filter { currentSettings.favoriteGameIds.contains(it.id) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentGames: StateFlow<List<GameApp>> = combine(
        games,
        activePlaytimes
    ) { allGames, playtimes ->
        val sortedPlaytimes = playtimes.sortedByDescending { it.lastPlayedTimestamp }
        sortedPlaytimes.mapNotNull { playtime ->
            allGames.find { it.id == playtime.gameId }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isImportDialogVisible = MutableStateFlow(false)
    val isImportDialogVisible: StateFlow<Boolean> = _isImportDialogVisible.asStateFlow()

    init {
        settings.onEach { latestSettings ->
            audioManager.initialize(latestSettings)
            if (_activeProfileId.value == null && latestSettings.defaultProfileId != null) {
                _activeProfileId.value = latestSettings.defaultProfileId
            }
        }.launchIn(viewModelScope)

        viewModelScope.launch {
            val list = allProfiles.first()
            if (list.isEmpty() && settings.value.isOnboardingCompleted) {
                val defaultId = UUID.randomUUID().toString()
                val defaultProfile = UserProfileEntity(
                    id = defaultId,
                    username = "PalmTree",
                    localAvatarPreset = "preset_1"
                )
                userProfileDao.insertProfile(defaultProfile)
                _activeProfileId.value = defaultId

                // Pre-populate mock playtimes & achievements matching the screenshot
                val mockGames = listOf(
                    Triple("animal_crossing", "Animal Crossing: Back to Basics", 190 * 60L),
                    Triple("elden_ring", "ELDEN RING", 3 * 60L),
                    Triple("smash_bros", "Super Smash Bros. Ultimate", 1345 * 60L),
                    Triple("mario_wonder", "Super Mario Bros. Wonder", 30 * 60L),
                    Triple("endless_ocean", "Endless Ocean™ Luminous", 10 * 60L),
                    Triple("mario_luigi", "Mario & Luigi: Brothership", 25 * 60L)
                )

                for ((gameId, gameTitle, minutes) in mockGames) {
                    userProfileDao.insertPlaytime(
                        UserGamePlaytimeEntity(
                            userId = defaultId,
                            gameId = gameId,
                            playTimeMinutes = minutes,
                            lastPlayedTimestamp = System.currentTimeMillis() - (1..10).random() * 86400000L
                        )
                    )

                    // Add achievements
                    val total = 20
                    val earned = (5..18).random()
                    userProfileDao.insertAchievementSummary(
                        GameAchievementSummaryEntity(
                            userId = defaultId,
                            shortcutId = gameId,
                            retroAchievementsGameId = (1000..9999).random(),
                            earnedAchievementsCount = earned,
                            totalAchievementsCount = total,
                            progressPercentage = earned.toFloat() / total
                        )
                    )
                }
            } else if (list.isNotEmpty() && _activeProfileId.value == null) {
                _activeProfileId.value = list.first().id
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.release()
        try {
            context.unregisterReceiver(packageReceiver)
        } catch (e: Exception) {
            // Ignore
        }
    }

    fun showImportDialog() {
        _isImportDialogVisible.value = true
    }

    fun hideImportDialog() {
        _isImportDialogVisible.value = false
    }

    fun toggleImport(packageName: String, import: Boolean) {
        viewModelScope.launch {
            if (import) {
                importDao.insertGame(
                    ImportedGameEntity(
                        id = packageName,
                        packageName = packageName,
                        addedTimestamp = System.currentTimeMillis()
                    )
                )
            } else {
                importDao.removeStandardApp(packageName)
            }
        }
    }

    fun addEmulatorShortcut(
        title: String,
        romPath: String,
        targetEmulatorPackage: String,
        customIconPath: String? = null
    ) {
        viewModelScope.launch {
            val shortcutEntity = ImportedGameEntity(
                id = UUID.randomUUID().toString(),
                packageName = targetEmulatorPackage,
                customTitle = title,
                customIconPath = customIconPath,
                isEmulatorShortcut = true,
                targetEmulatorPackage = targetEmulatorPackage,
                romFilePath = romPath,
                addedTimestamp = System.currentTimeMillis()
            )
            importDao.insertGame(shortcutEntity)
        }
    }

    fun removeGameById(id: String) {
        viewModelScope.launch {
            importDao.removeGameById(id)
        }
    }

    private var lastLaunchedGameId: String? = null
    private var lastLaunchTimestamp: Long = 0

    fun launchApp(context: Context, game: GameApp) {
        lastLaunchedGameId = game.id
        lastLaunchTimestamp = System.currentTimeMillis()
        val currentProfile = activeProfile.value
        if (currentProfile != null) {
            viewModelScope.launch {
                val existing = userProfileDao.getPlaytimeForUserAndGame(currentProfile.id, game.id)
                userProfileDao.insertPlaytime(
                    UserGamePlaytimeEntity(
                        userId = currentProfile.id,
                        gameId = game.id,
                        playTimeMinutes = existing?.playTimeMinutes ?: 0L,
                        lastPlayedTimestamp = System.currentTimeMillis()
                    )
                )
            }
        }
        launchGame(context, game)
    }

    fun onLauncherResumed() {
        val gameId = lastLaunchedGameId
        val timestamp = lastLaunchTimestamp
        val currentProfile = activeProfile.value
        if (gameId != null && timestamp > 0 && currentProfile != null) {
            val elapsedMs = System.currentTimeMillis() - timestamp
            val elapsedMinutes = elapsedMs / (60 * 1000)
            if (elapsedMinutes > 0) {
                viewModelScope.launch {
                    val existing = userProfileDao.getPlaytimeForUserAndGame(currentProfile.id, gameId)
                    val newMinutes = (existing?.playTimeMinutes ?: 0) + elapsedMinutes
                    userProfileDao.insertPlaytime(
                        UserGamePlaytimeEntity(
                            userId = currentProfile.id,
                            gameId = gameId,
                            playTimeMinutes = newMinutes,
                            lastPlayedTimestamp = System.currentTimeMillis()
                        )
                    )
                }
            }
            lastLaunchedGameId = null
            lastLaunchTimestamp = 0
        }
    }

    fun selectProfile(profileId: String) {
        _activeProfileId.value = profileId
    }

    fun createProfile(username: String, avatarPreset: String) {
        viewModelScope.launch {
            val newId = UUID.randomUUID().toString()
            val profile = UserProfileEntity(
                id = newId,
                username = username,
                localAvatarPreset = avatarPreset
            )
            userProfileDao.insertProfile(profile)
            _activeProfileId.value = newId

            // Pre-populate playtime and achievements for mock games
            val mockGames = listOf(
                Triple("animal_crossing", "Animal Crossing: Back to Basics", 50 * 60L),
                Triple("elden_ring", "ELDEN RING", 1 * 60L),
                Triple("smash_bros", "Super Smash Bros. Ultimate", 100 * 60L)
            )

            for ((gameId, gameTitle, minutes) in mockGames) {
                userProfileDao.insertPlaytime(
                    UserGamePlaytimeEntity(
                        userId = newId,
                        gameId = gameId,
                        playTimeMinutes = minutes,
                        lastPlayedTimestamp = System.currentTimeMillis()
                    )
                )
            }
            syncRetroAchievementsForProfile(newId, null, null)
        }
    }

    fun updateProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            userProfileDao.insertProfile(profile)
            syncRetroAchievementsForProfile(profile.id, profile.raUsername, profile.raApiKey)
        }
    }

    fun deleteProfile(profile: UserProfileEntity) {
        viewModelScope.launch {
            userProfileDao.deleteProfile(profile)
            if (_activeProfileId.value == profile.id) {
                val remaining = allProfiles.value.firstOrNull { it.id != profile.id }
                _activeProfileId.value = remaining?.id
            }
        }
    }

    fun syncRetroAchievementsForProfile(userId: String, raUsername: String?, raApiKey: String?) {
        viewModelScope.launch {
            val gameIds = games.value.map { it.id }
            retroAchievementsRepository.syncAchievements(userId, raUsername, raApiKey, gameIds)
        }
    }

    fun updateIconShape(setting: IconShapeSetting) {
        viewModelScope.launch {
            preferencesRepository.updateIconShape(setting)
        }
    }

    fun updateDrawerStyle(setting: DrawerStyleSetting) {
        viewModelScope.launch {
            preferencesRepository.updateDrawerStyle(setting)
        }
    }

    fun updateAudioEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateAudioEnabled(enabled)
        }
    }

    fun updateVibrateEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateVibrateEnabled(enabled)
        }
    }

    fun updateControllerLayout(setting: ControllerLayoutSetting) {
        viewModelScope.launch {
            preferencesRepository.updateControllerLayout(setting)
        }
    }

    fun updateUiScale(scale: Float) {
        viewModelScope.launch {
            preferencesRepository.updateUiScale(scale)
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            val current = settings.value.darkMode
            preferencesRepository.updateDarkMode(!current)
        }
    }

    fun updateColorPack(setting: ColorPackSetting) {
        viewModelScope.launch {
            preferencesRepository.updateColorPack(setting)
        }
    }

    fun adjustGameWeight(gameId: String, delta: Int) {
        viewModelScope.launch {
            val existing = importDao.getGameById(gameId)
            if (existing != null) {
                val newWeight = existing.displayOrderWeight + delta
                importDao.updateDisplayOrderWeight(gameId, newWeight)
            } else {
                val gameApp = games.value.find { it.id == gameId } ?: return@launch
                val newEntity = ImportedGameEntity(
                    id = gameApp.id,
                    packageName = gameApp.packageName,
                    customTitle = gameApp.title,
                    isEmulatorShortcut = gameApp.isEmulatorShortcut,
                    targetEmulatorPackage = gameApp.targetEmulatorPackage,
                    romFilePath = gameApp.romFilePath,
                    customIconPath = gameApp.customIconPath,
                    addedTimestamp = System.currentTimeMillis(),
                    displayOrderWeight = delta
                )
                importDao.insertGame(newEntity)
            }
        }
    }

    fun completeOnboarding(username: String, avatarPreset: String, uiScale: Float) {
        viewModelScope.launch {
            val newId = UUID.randomUUID().toString()
            val newProfile = UserProfileEntity(
                id = newId,
                username = username,
                localAvatarPreset = avatarPreset
            )
            userProfileDao.insertProfile(newProfile)

            // Pre-populate mock playtimes & achievements matching the screenshot
            val mockGames = listOf(
                Triple("animal_crossing", "Animal Crossing: Back to Basics", 190 * 60L),
                Triple("elden_ring", "ELDEN RING", 3 * 60L),
                Triple("smash_bros", "Super Smash Bros. Ultimate", 1345 * 60L),
                Triple("mario_wonder", "Super Mario Bros. Wonder", 30 * 60L),
                Triple("endless_ocean", "Endless Ocean™ Luminous", 10 * 60L),
                Triple("mario_luigi", "Mario & Luigi: Brothership", 25 * 60L)
            )

            for ((gameId, gameTitle, minutes) in mockGames) {
                userProfileDao.insertPlaytime(
                    UserGamePlaytimeEntity(
                        userId = newId,
                        gameId = gameId,
                        playTimeMinutes = minutes,
                        lastPlayedTimestamp = System.currentTimeMillis() - (1..10).random() * 86400000L
                    )
                )

                // Add achievements
                val total = 20
                val earned = (5..18).random()
                userProfileDao.insertAchievementSummary(
                    GameAchievementSummaryEntity(
                        userId = newId,
                        shortcutId = gameId,
                        retroAchievementsGameId = (1000..9999).random(),
                        earnedAchievementsCount = earned,
                        totalAchievementsCount = total,
                        progressPercentage = earned.toFloat() / total
                    )
                )
            }

            _activeProfileId.value = newId
            preferencesRepository.updateDefaultProfileId(newId)
            preferencesRepository.updateUiScale(uiScale)
            preferencesRepository.updateOnboardingCompleted(true)
        }
    }

    fun createCollection(name: String, colorHex: String = "#FFFFFF") {
        viewModelScope.launch {
            val folderId = UUID.randomUUID().toString()
            collectionDao.insertFolder(CollectionFolderEntity(folderId, name, colorHex))
        }
    }

    fun deleteCollection(folderId: String) {
        viewModelScope.launch {
            collectionDao.deleteJunctionsForFolder(folderId)
            collectionDao.deleteFolder(folderId)
        }
    }

    fun addGameToCollection(folderId: String, packageName: String) {
        viewModelScope.launch {
            collectionDao.insertJunction(CollectionJunctionEntity(folderId, packageName))
        }
    }

    fun removeGameFromCollection(folderId: String, packageName: String) {
        viewModelScope.launch {
            collectionDao.deleteJunction(folderId, packageName)
        }
    }

    fun toggleFavoriteGame(gameId: String) {
        viewModelScope.launch {
            preferencesRepository.toggleFavoriteGame(gameId)
        }
    }
}
