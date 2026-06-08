package com.mirimomekiku.nimbus.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Rocket
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.mirimomekiku.nimbus.core.data.model.ControllerLayoutSetting
import com.mirimomekiku.nimbus.core.data.model.DrawerStyleSetting
import com.mirimomekiku.nimbus.core.data.model.IconShapeSetting
import com.mirimomekiku.nimbus.core.data.model.LauncherSettings
import com.mirimomekiku.nimbus.core.input.triggerNavigationVibration
import com.mirimomekiku.nimbus.data.local.CollectionFolderEntity
import com.mirimomekiku.nimbus.domain.model.GameApp
import com.mirimomekiku.nimbus.presentation.LauncherViewModel
import com.mirimomekiku.nimbus.ui.components.AppImportDialog
import com.mirimomekiku.nimbus.ui.components.ControllerInputLegend
import com.mirimomekiku.nimbus.ui.components.FolderCard
import com.mirimomekiku.nimbus.ui.components.FolderDetailBottomSheet
import com.mirimomekiku.nimbus.ui.components.GameItemContainer
import com.mirimomekiku.nimbus.ui.components.TopShelfComponent
import com.mirimomekiku.nimbus.ui.components.getLauncherShape
import com.mirimomekiku.nimbus.ui.components.glossyPlasticEffect
import com.mirimomekiku.nimbus.ui.theme.TechnoPureWhite
import com.mirimomekiku.nimbus.ui.theme.TechnoShadow
import com.mirimomekiku.nimbus.ui.theme.TechnoSkyAccent
import com.mirimomekiku.nimbus.ui.theme.TechnoSlateText
import com.mirimomekiku.nimbus.ui.theme.WiiBlue
import com.mirimomekiku.nimbus.ui.theme.WiiBlueLight
import com.mirimomekiku.nimbus.ui.theme.WiiCardBorder
import com.mirimomekiku.nimbus.ui.theme.WiiNavy
import com.mirimomekiku.nimbus.ui.theme.WiiNavyCard
import com.mirimomekiku.nimbus.ui.theme.WiiNavyMid
import com.mirimomekiku.nimbus.ui.theme.WiiTextDim
import com.mirimomekiku.nimbus.ui.theme.WiiTextLight
import com.mirimomekiku.nimbus.ui.theme.WiiTextPrimary
import com.mirimomekiku.nimbus.ui.theme.WiiTextSecondary
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

sealed interface GridItem {
    val itemId: String
    data class Game(val game: GameApp) : GridItem {
        override val itemId: String = "game_${game.id}"
    }
    data class Folder(val folder: CollectionFolderEntity, val games: List<GameApp>) : GridItem {
        override val itemId: String = "folder_${folder.folderId}"
    }
    data class Placeholder(val index: Int) : GridItem {
        override val itemId: String = "placeholder_$index"
    }
}

@Composable
fun LauncherScreen(
    viewModel: LauncherViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val games by viewModel.games.collectAsState()
    val importableApps by viewModel.importableApps.collectAsState()
    val isImportDialogVisible by viewModel.isImportDialogVisible.collectAsState()
    val settings by viewModel.settings.collectAsState()

    val standardDensity = androidx.compose.ui.platform.LocalDensity.current
    val customDensity = remember(standardDensity, settings.uiScale) {
        androidx.compose.ui.unit.Density(
            density = standardDensity.density * settings.uiScale,
            fontScale = standardDensity.fontScale * settings.uiScale
        )
    }

    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalDensity provides customDensity
    ) {

    val folders by viewModel.folders.collectAsState()
    val junctions by viewModel.folderJunctions.collectAsState()
    var activeDetailFolder by remember { mutableStateOf<CollectionFolderEntity?>(null) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }

    var showFullSettings by remember { mutableStateOf(false) }
    var showProfileScreen by remember { mutableStateOf(false) }
    var showQuickSettings by remember { mutableStateOf(false) }
    var currentTime by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }
    var isWifiConnected by remember { mutableStateOf(false) }
    var editingGameId by remember { mutableStateOf<String?>(null) }

    val onLongClick: (GameApp) -> Unit = { game ->
        if (!game.id.startsWith("sys_") && !game.id.startsWith("placeholder_")) {
            editingGameId = game.id
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onLauncherResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        val timeFormatter = DateTimeFormatter.ofPattern("h:mm a")
        val dateFormatter = DateTimeFormatter.ofPattern("EEE MM/dd")
        val connectivityManager = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        while (true) {
            val now = LocalDateTime.now()
            currentTime = now.format(timeFormatter)
            currentDate = now.format(dateFormatter).uppercase()

            val activeNetwork = connectivityManager.activeNetwork
            val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
            isWifiConnected = capabilities?.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) == true
            delay(5000)
        }
    }

    if (!settings.isOnboardingCompleted) {
        com.mirimomekiku.nimbus.ui.screens.onboarding.OnboardingScreen(
            onSetupComplete = { username, preset, scale ->
                viewModel.completeOnboarding(username, preset, scale)
            }
        )
    } else if (showFullSettings) {
        SystemSettingsScreen(
            viewModel = viewModel,
            onBack = { showFullSettings = false },
            onOpenImport = { viewModel.showImportDialog() },
            modifier = modifier
        )
    } else if (showProfileScreen) {
        UserProfileScreen(
            viewModel = viewModel,
            onClose = { showProfileScreen = false },
            modifier = modifier
        )
    } else {
        // Assemble the grid/carousel items combining folders and games
        val displayItems = remember(games, folders, junctions) {
            val list = mutableListOf<GridItem>()

            // 1. Add all folders
            folders.forEach { folder ->
                val folderPkgs = junctions.filter { it.folderId == folder.folderId }.map { it.packageName }.toSet()
                val folderGames = games.filter { folderPkgs.contains(it.packageName) }
                list.add(GridItem.Folder(folder, folderGames))
            }

            // 2. Add games that are not in folders
            val allFolderPackages = junctions.map { it.packageName }.toSet()
            val rootGames = games.filter { !allFolderPackages.contains(it.packageName) }
            rootGames.forEach { game ->
                list.add(GridItem.Game(game))
            }

            // 3. Pad to next multiple of 4 (minimum 12)
            val targetSize = if (list.size <= 12) 12 else ((list.size + 3) / 4) * 4
            while (list.size < targetSize) {
                list.add(GridItem.Placeholder(list.size))
            }
            list
        }

        val bgBrush = if (settings.darkMode) {
            Brush.verticalGradient(listOf(WiiNavy, Color(0xFF001F4D), WiiNavy))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFEEF2F7), Color(0xFFF5F8FC), Color(0xFFEEF2F7)))
        }
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(bgBrush)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                TopShelfComponent(
                    viewModel = viewModel,
                    settings = settings,
                    onGameClick = { game ->
                        launchChannel(
                            game = game,
                            context = context,
                            games = games,
                            viewModel = viewModel,
                            showSettings = { showFullSettings = true }
                        )
                    }
                )

                // Main Discovered Apps Carousel/Grid/List
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    when (settings.drawerStyle) {
                        DrawerStyleSetting.CAROUSEL -> {
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 48.dp, vertical = 32.dp),
                                horizontalArrangement = Arrangement.spacedBy(24.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                itemsIndexed(displayItems, key = { _, item -> item.itemId }) { _, item ->
                                    when (item) {
                                        is GridItem.Game -> {
                                            GameCard(
                                                game = item.game,
                                                settings = settings,
                                                viewModel = viewModel,
                                                onClick = {
                                                    launchChannel(
                                                        game = item.game,
                                                        context = context,
                                                        games = games,
                                                        viewModel = viewModel,
                                                        showSettings = { showFullSettings = true }
                                                    )
                                                },
                                                onLongClick = { onLongClick(item.game) },
                                                isEditing = editingGameId == item.game.id,
                                                onExitEditMode = { editingGameId = null }
                                            )
                                        }
                                        is GridItem.Folder -> {
                                            Box(modifier = Modifier.size(width = 180.dp, height = 120.dp)) {
                                                FolderCard(
                                                    folderName = item.folder.folderName,
                                                    folderGames = item.games,
                                                    onFolderOpen = { activeDetailFolder = item.folder }
                                                )
                                            }
                                        }
                                        is GridItem.Placeholder -> {
                                            GameCard(
                                                game = GameApp(
                                                    id = "placeholder_${item.index}",
                                                    title = "",
                                                    packageName = "",
                                                    icon = android.graphics.drawable.ColorDrawable(0),
                                                    isSystemFlaggedGame = false,
                                                    isEmulatorShortcut = false
                                                ),
                                                settings = settings,
                                                viewModel = viewModel,
                                                onClick = {}
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        DrawerStyleSetting.GRID -> {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(4),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 48.dp, vertical = 32.dp),
                                horizontalArrangement = Arrangement.spacedBy(24.dp),
                                verticalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                itemsIndexed(displayItems, key = { _, item -> item.itemId }) { _, item ->
                                    when (item) {
                                        is GridItem.Game -> {
                                            GameCard(
                                                game = item.game,
                                                settings = settings,
                                                viewModel = viewModel,
                                                onClick = {
                                                    launchChannel(
                                                        game = item.game,
                                                        context = context,
                                                        games = games,
                                                        viewModel = viewModel,
                                                        showSettings = { showFullSettings = true }
                                                    )
                                                },
                                                onLongClick = { onLongClick(item.game) },
                                                isEditing = editingGameId == item.game.id,
                                                onExitEditMode = { editingGameId = null }
                                            )
                                        }
                                        is GridItem.Folder -> {
                                            Box(modifier = Modifier.size(width = 180.dp, height = 120.dp)) {
                                                FolderCard(
                                                    folderName = item.folder.folderName,
                                                    folderGames = item.games,
                                                    onFolderOpen = { activeDetailFolder = item.folder }
                                                )
                                            }
                                        }
                                        is GridItem.Placeholder -> {
                                            GameCard(
                                                game = GameApp(
                                                    id = "placeholder_${item.index}",
                                                    title = "",
                                                    packageName = "",
                                                    icon = android.graphics.drawable.ColorDrawable(0),
                                                    isSystemFlaggedGame = false,
                                                    isEmulatorShortcut = false
                                                ),
                                                settings = settings,
                                                viewModel = viewModel,
                                                onClick = {}
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        DrawerStyleSetting.LIST -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 48.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                itemsIndexed(displayItems, key = { _, item -> item.itemId }) { _, item ->
                                    when (item) {
                                        is GridItem.Game -> {
                                            GameRow(
                                                game = item.game,
                                                settings = settings,
                                                viewModel = viewModel,
                                                onClick = {
                                                    launchChannel(
                                                        game = item.game,
                                                        context = context,
                                                        games = games,
                                                        viewModel = viewModel,
                                                        showSettings = { showFullSettings = true }
                                                    )
                                                },
                                                onLongClick = { onLongClick(item.game) },
                                                isEditing = editingGameId == item.game.id,
                                                onExitEditMode = { editingGameId = null }
                                            )
                                        }
                                        is GridItem.Folder -> {
                                            FolderRow(
                                                folder = item.folder,
                                                gamesCount = item.games.size,
                                                onFolderOpen = { activeDetailFolder = item.folder }
                                            )
                                        }
                                        is GridItem.Placeholder -> {
                                            // Placeholders are ignored in list view
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Wii U bottom nav bar ────────────────────────────────
                val barBg = if (settings.darkMode) WiiNavyMid else Color.White
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .background(barBg)
                ) {
                    // Top blue accent line
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .background(
                                Brush.horizontalGradient(listOf(WiiBlue, WiiBlueLight, WiiBlue))
                            )
                            .align(Alignment.TopCenter)
                    )

                    // Raised central clock panel
                    Box(
                        modifier = Modifier
                            .width(190.dp)
                            .height(58.dp)
                            .align(Alignment.TopCenter)
                            .offset(y = (-20).dp)
                            .shadow(8.dp, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        if (settings.darkMode) WiiNavyCard else Color.White,
                                        if (settings.darkMode) WiiNavyMid else Color(0xFFF0F6FF)
                                    )
                                ),
                                RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
                            )
                            .border(
                                2.dp,
                                Brush.horizontalGradient(listOf(WiiBlue, WiiBlueLight)),
                                RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = currentTime,
                                color = WiiBlue,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = currentDate,
                                color = if (settings.darkMode) WiiTextDim else WiiTextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left buttons
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val activeProfile by viewModel.activeProfile.collectAsState()
                            WiiBottomButton(onClick = { showProfileScreen = true }, viewModel = viewModel, modifier = Modifier.size(44.dp)) {
                                val (icon, bg) = when (activeProfile?.localAvatarPreset) {
                                    "preset_1" -> Pair(Icons.Rounded.Rocket, Color(0xFF00ACC1))
                                    "preset_2" -> Pair(Icons.Rounded.AutoFixHigh, Color(0xFF5E35B1))
                                    "preset_3" -> Pair(Icons.Rounded.Public, Color(0xFF43A047))
                                    "preset_4" -> Pair(Icons.Rounded.Pets, Color(0xFFFB8C00))
                                    "preset_5" -> Pair(Icons.Rounded.SentimentSatisfied, Color(0xFFE53935))
                                    "preset_6" -> Pair(Icons.Rounded.Star, Color(0xFFFDD835))
                                    else -> Pair(Icons.Rounded.Person, WiiBlue)
                                }
                                Box(
                                    modifier = Modifier.size(32.dp).background(bg, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            WiiBottomButton(onClick = { showFullSettings = true }, viewModel = viewModel, modifier = Modifier.size(44.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = null,
                                    tint = WiiTextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            WiiBottomButton(
                                onClick = { viewModel.toggleDarkMode() },
                                viewModel = viewModel,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = if (settings.darkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                    contentDescription = null,
                                    tint = WiiTextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            WiiBottomButton(
                                onClick = {
                                    try {
                                        context.startActivity(
                                            android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
                                                addCategory(android.content.Intent.CATEGORY_HOME)
                                                flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                                            }
                                        )
                                    } catch (e: Exception) {}
                                },
                                viewModel = viewModel,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = null,
                                    tint = WiiTextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(190.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ControllerInputLegend(layout = settings.controllerLayout)
                            Icon(
                                imageVector = if (isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                                contentDescription = null,
                                tint = if (isWifiConnected) WiiBlue else Color(0xFFE57373),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Invisible Edge Swipe Grabber on the right edge (24.dp wide)
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(24.dp)
                    .align(Alignment.CenterEnd)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, dragAmount ->
                            if (dragAmount < -8f) {
                                showQuickSettings = true
                            }
                        }
                    }
            )

            // Edit Mode HUD
            if (editingGameId != null) {
                val editingGame = games.find { it.id == editingGameId }
                if (editingGame != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Card(
                            modifier = Modifier
                                .padding(bottom = 100.dp)
                                .width(500.dp)
                                .shadow(16.dp, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFFF9800).copy(alpha = 0.95f),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Rearranging: ${editingGame.title}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Weight: ${editingGame.displayOrderWeight}. Use D-pad (←/→ or ↑/↓) to sort. Press B or Back to finish.",
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Settings Drawer Panel
            AnimatedVisibility(
                visible = showQuickSettings,
                enter = slideInHorizontally(initialOffsetX = { it }),
                exit = slideOutHorizontally(targetOffsetX = { it }),
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                SettingsPanel(
                    settings = settings,
                    viewModel = viewModel,
                    onDismiss = { showQuickSettings = false },
                    onCreateFolderClick = {
                        showCreateFolderDialog = true
                        showQuickSettings = false
                    }
                )
            }

            if (isImportDialogVisible) {
                AppImportDialog(
                    installedApps = importableApps,
                    onToggleImport = { pkg, state -> viewModel.toggleImport(pkg, state) },
                    onAddEmulatorShortcut = { title, rom, pkg ->
                        viewModel.addEmulatorShortcut(title, rom, pkg)
                    },
                    onDismiss = { viewModel.hideImportDialog() }
                )
            }

            if (activeDetailFolder != null) {
                FolderDetailBottomSheet(
                    folder = activeDetailFolder!!,
                    viewModel = viewModel,
                    onDismiss = { activeDetailFolder = null }
                )
            }

            if (showCreateFolderDialog) {
                var folderName by remember { mutableStateOf("") }
                AlertDialog(
                    onDismissRequest = { showCreateFolderDialog = false },
                    title = { Text("Create Collection Folder", fontWeight = FontWeight.Bold) },
                    text = {
                        OutlinedTextField(
                            value = folderName,
                            onValueChange = { folderName = it },
                            label = { Text("Folder Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (folderName.isNotBlank()) {
                                    viewModel.createCollection(folderName)
                                    showCreateFolderDialog = false
                                }
                            },
                            enabled = folderName.isNotBlank()
                        ) {
                            Text("Create")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCreateFolderDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}
}

private fun launchChannel(
    game: GameApp,
    context: android.content.Context,
    games: List<GameApp>,
    viewModel: LauncherViewModel,
    showSettings: () -> Unit
) {
    when (game.id) {
        "sys_disc" -> {
            val firstRealGame = games.firstOrNull { !it.id.startsWith("sys_") }
            if (firstRealGame != null) {
                viewModel.launchApp(context, firstRealGame)
            } else {
                viewModel.showImportDialog()
            }
        }
        "sys_mii" -> {
            showSettings()
        }
        "sys_shop" -> {
            try {
                val launchIntent = context.packageManager.getLaunchIntentForPackage("com.android.vending")
                if (launchIntent != null) {
                    context.startActivity(launchIntent)
                }
            } catch (e: Exception) {}
        }
        "sys_weather" -> {
            try {
                val intent = android.content.Intent(
                    android.content.Intent.ACTION_VIEW,
                    android.net.Uri.parse("https://weather.com")
                )
                context.startActivity(intent)
            } catch (e: Exception) {}
        }
        else -> {
            if (!game.id.startsWith("placeholder_")) {
                viewModel.launchApp(context, game)
            }
        }
    }
}

@Composable
fun GameCard(
    game: GameApp,
    settings: LauncherSettings,
    viewModel: LauncherViewModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    isEditing: Boolean = false,
    onExitEditMode: () -> Unit = {}
) {
    val context = LocalContext.current
    val currentShape = getLauncherShape(settings.iconShape)

    val editModeKeyEvent = if (isEditing) { { keyEvent: androidx.compose.ui.input.key.KeyEvent ->
        if (keyEvent.type == androidx.compose.ui.input.key.KeyEventType.KeyDown) {
            when (keyEvent.nativeKeyEvent.keyCode) {
                android.view.KeyEvent.KEYCODE_DPAD_LEFT, android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                    viewModel.adjustGameWeight(game.id, -1)
                    true
                }
                android.view.KeyEvent.KEYCODE_DPAD_RIGHT, android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                    viewModel.adjustGameWeight(game.id, 1)
                    true
                }
                android.view.KeyEvent.KEYCODE_BUTTON_B, android.view.KeyEvent.KEYCODE_BACK, android.view.KeyEvent.KEYCODE_BUTTON_Y -> {
                    onExitEditMode()
                    true
                }
                else -> false
            }
        } else {
            false
        }
    } } else null

    GameItemContainer(
        onExecuteLaunch = onClick,
        onFocusGained = {
            if (settings.audioEnabled) viewModel.audioManager.playHoverSound()
            triggerNavigationVibration(context, settings.vibrateEnabled)
        },
        onLongClick = onLongClick,
        onKeyEvent = editModeKeyEvent
    ) { isFocused ->
        val scale by animateFloatAsState(
            targetValue = if (isFocused) 1.12f else 1.0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "CardScale"
        )

        val borderStroke = if (isEditing) {
            val infiniteTransition = rememberInfiniteTransition(label = "EditPulse")
            val pulseAlpha by infiniteTransition.animateFloat(
                initialValue = 0.5f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(800, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "PulseAlpha"
            )
            Modifier.border(3.5.dp, Color(0xFFFF9800).copy(alpha = pulseAlpha), currentShape)
        } else if (isFocused) {
            Modifier.border(3.dp, Color(0xFF00ADEF), currentShape)
        } else {
            Modifier.border(1.5.dp, Color.White.copy(alpha = 0.9f), currentShape)
        }

        val backgroundBrush = remember(game.id) {
            when (game.id) {
                "sys_disc" -> Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.9f), Color(0xFFECEFF1).copy(alpha = 0.9f))
                )
                "sys_mii" -> Brush.verticalGradient(
                    colors = listOf(Color(0xFFE0F7FA).copy(alpha = 0.85f), Color(0xFFB2EBF2).copy(alpha = 0.85f))
                )
                "sys_shop" -> Brush.verticalGradient(
                    colors = listOf(Color(0xFFE3F2FD).copy(alpha = 0.85f), Color(0xFFBBDEFB).copy(alpha = 0.85f))
                )
                "sys_weather" -> Brush.verticalGradient(
                    colors = listOf(Color(0xFFDCEDC8).copy(alpha = 0.85f), Color(0xFFC5E1A5).copy(alpha = 0.85f))
                )
                else -> if (game.id.startsWith("placeholder_")) {
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFECEFF1).copy(alpha = 0.6f), Color(0xFFCFD8DC).copy(alpha = 0.6f))
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.85f), Color(0xFFE0E6ED).copy(alpha = 0.85f))
                    )
                }
            }
        }

        Box(
            modifier = modifier
                .size(width = 180.dp, height = 120.dp)
                .scale(scale)
                .then(borderStroke)
                .shadow(if (isFocused) 12.dp else 2.dp, currentShape, ambientColor = TechnoShadow)
                .glossyPlasticEffect(
                    backgroundBrush = backgroundBrush,
                    shape = currentShape
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                game.id == "sys_disc" -> {
                    DiscChannelContent()
                }
                game.id == "sys_mii" -> {
                    MiiChannelContent()
                }
                game.id == "sys_shop" -> {
                    ShopChannelContent()
                }
                game.id == "sys_weather" -> {
                    WeatherChannelContent()
                }
                game.id.startsWith("placeholder_") -> {
                    Text(
                        text = "Wii",
                        color = TechnoSlateText.copy(alpha = 0.12f),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
                else -> {
                    val bitmap = remember(game.icon) { game.icon.toBitmap().asImageBitmap() }
                    
                    // Stretched background game icon (object-fit: cover)
                    Image(
                        bitmap = bitmap,
                        contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        alpha = 0.22f
                    )
                    
                    // Soft gradient overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.3f),
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.5f)
                                    )
                                )
                            )
                    )

                    // Keep the centered icon and launcher name (title)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = game.title,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(currentShape)
                        )

                        Text(
                            text = game.title,
                            color = TechnoSlateText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Indicator badge for ROM or Auto-detected emulator
                    if (game.isAutoDetectedEmulator) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp),
                            contentAlignment = Alignment.TopEnd
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF8E24AA), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "EMU",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else if (game.isEmulatorShortcut) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp),
                            contentAlignment = Alignment.TopEnd
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE65100), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "ROM",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiscChannelContent() {
    val infiniteTransition = rememberInfiniteTransition(label = "DiscRotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "DiscRotationAngle"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .rotate(rotation)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFCFD8DC), Color(0xFF90A4AE), Color(0xFFCFD8DC))
                    ),
                    shape = RoundedCornerShape(50)
                )
                .border(2.dp, Color.White, RoundedCornerShape(50)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize(0.6f)
                    .background(Color.White.copy(alpha = 0.4f), RoundedCornerShape(50))
            )
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(Color.White, RoundedCornerShape(50))
                    .border(1.dp, Color.Gray, RoundedCornerShape(50))
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Disc Channel",
            color = TechnoSlateText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun MiiChannelContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.People,
            contentDescription = null,
            tint = WiiBlue,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Mii Channel",
            color = TechnoSlateText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ShopChannelContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.ShoppingBag,
            contentDescription = null,
            tint = WiiBlue,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Play Store",
            color = TechnoSlateText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun WeatherChannelContent() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.WbCloudy,
                contentDescription = null,
                tint = WiiBlue,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "72°F",
                color = TechnoSlateText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Forecast Channel",
            color = TechnoSlateText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun GameRow(
    game: GameApp,
    settings: LauncherSettings,
    viewModel: LauncherViewModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    isEditing: Boolean = false,
    onExitEditMode: () -> Unit = {}
) {
    val context = LocalContext.current
    val currentShape = getLauncherShape(settings.iconShape)

    val editModeKeyEvent = if (isEditing) { { keyEvent: androidx.compose.ui.input.key.KeyEvent ->
        if (keyEvent.type == androidx.compose.ui.input.key.KeyEventType.KeyDown) {
            when (keyEvent.nativeKeyEvent.keyCode) {
                android.view.KeyEvent.KEYCODE_DPAD_LEFT, android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                    viewModel.adjustGameWeight(game.id, -1)
                    true
                }
                android.view.KeyEvent.KEYCODE_DPAD_RIGHT, android.view.KeyEvent.KEYCODE_DPAD_DOWN -> {
                    viewModel.adjustGameWeight(game.id, 1)
                    true
                }
                android.view.KeyEvent.KEYCODE_BUTTON_B, android.view.KeyEvent.KEYCODE_BACK, android.view.KeyEvent.KEYCODE_BUTTON_Y -> {
                    onExitEditMode()
                    true
                }
                else -> false
            }
        } else {
            false
        }
    } } else null

    GameItemContainer(
        onExecuteLaunch = onClick,
        onFocusGained = {
            if (settings.audioEnabled) viewModel.audioManager.playHoverSound()
            triggerNavigationVibration(context, settings.vibrateEnabled)
        },
        onLongClick = onLongClick,
        onKeyEvent = editModeKeyEvent
    ) { isFocused ->
        val scale by animateFloatAsState(
            targetValue = if (isFocused) 1.04f else 1.0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "RowScale"
        )

        Box(
            modifier = modifier
                .fillMaxWidth()
                .scale(scale)
                .shadow(if (isFocused) 10.dp else 2.dp, RoundedCornerShape(16.dp))
                .background(
                    if (isFocused)
                        Brush.horizontalGradient(listOf(Color(0xFFE8F4FF), Color(0xFFF5F9FF)))
                    else
                        Brush.horizontalGradient(listOf(Color.White, Color(0xFFF8FAFC))),
                    RoundedCornerShape(16.dp)
                )
                .border(
                    if (isEditing) 3.dp else if (isFocused) 2.dp else 1.dp,
                    if (isEditing) {
                        val infiniteTransition = rememberInfiniteTransition(label = "RowEditPulse")
                        val pulseAlpha by infiniteTransition.animateFloat(
                            initialValue = 0.5f,
                            targetValue = 1.0f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(800, easing = LinearEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "PulseAlpha"
                        )
                        Color(0xFFFF9800).copy(alpha = pulseAlpha)
                    } else if (isFocused) WiiBlue else WiiCardBorder,
                    RoundedCornerShape(16.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when {
                    game.id == "sys_disc" -> {
                        Icon(
                            imageVector = Icons.Rounded.Album,
                            contentDescription = null,
                            tint = WiiBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(text = "Disc Channel", color = TechnoSlateText, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    }
                    game.id == "sys_mii" -> {
                        Icon(
                            imageVector = Icons.Rounded.People,
                            contentDescription = null,
                            tint = WiiBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(text = "Mii Channel", color = TechnoSlateText, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    }
                    game.id == "sys_shop" -> {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            tint = WiiBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(text = "Play Store", color = TechnoSlateText, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    }
                    game.id == "sys_weather" -> {
                        Icon(
                            imageVector = Icons.Rounded.WbCloudy,
                            contentDescription = null,
                            tint = WiiBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(text = "Forecast Channel", color = TechnoSlateText, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    }
                    game.id.startsWith("placeholder_") -> {
                        Spacer(modifier = Modifier.width(48.dp))
                        Text(text = "Nimbus Placeholder", color = TechnoSlateText.copy(alpha = 0.3f), modifier = Modifier.weight(1f))
                    }
                    else -> {
                        val bitmap = remember(game.icon) { game.icon.toBitmap().asImageBitmap() }
                        Image(
                            bitmap = bitmap,
                            contentDescription = game.title,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(currentShape)
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = game.title,
                                color = TechnoSlateText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = game.packageName,
                                color = TechnoSlateText.copy(alpha = 0.5f),
                                fontSize = 12.sp
                            )
                        }

                        if (game.isAutoDetectedEmulator) {
                            Text(
                                text = "EMU",
                                color = Color(0xFF8E24AA),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        } else if (game.isSystemFlaggedGame) {
                            Text(
                                text = "GAME",
                                color = TechnoSkyAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        } else if (game.isEmulatorShortcut) {
                            Text(
                                text = "ROM",
                                color = Color(0xFFE65100),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WiiBottomButton(
    onClick: () -> Unit,
    viewModel: LauncherViewModel,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val settings = viewModel.settings.collectAsState().value
    GameItemContainer(
        onExecuteLaunch = onClick,
        onFocusGained = {
            if (settings.audioEnabled) viewModel.audioManager.playHoverSound()
            triggerNavigationVibration(context, settings.vibrateEnabled)
        }
    ) { isFocused ->
        val shape = RoundedCornerShape(14.dp)
        Box(
            modifier = modifier
                .height(44.dp)
                .shadow(if (isFocused) 6.dp else 1.dp, shape)
                .background(
                    if (isFocused)
                        Brush.verticalGradient(listOf(Color(0xFFE3F2FD), Color(0xFFBBDEFB)))
                    else
                        Brush.verticalGradient(listOf(Color.White, Color(0xFFF0F4F8))),
                    shape
                )
                .border(
                    if (isFocused) 2.dp else 1.dp,
                    if (isFocused) WiiBlue else WiiCardBorder,
                    shape
                ),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@Composable
fun SettingsPanel(
    settings: LauncherSettings,
    viewModel: LauncherViewModel,
    onDismiss: () -> Unit,
    onCreateFolderClick: () -> Unit
) {
    val panelShape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp)
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(320.dp)
            .shadow(20.dp, panelShape)
            .background(
                Brush.verticalGradient(listOf(WiiNavy, WiiNavyMid)),
                panelShape
            )
            .border(1.dp, WiiBlue.copy(alpha = 0.4f), panelShape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = null,
                    tint = WiiBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Quick Settings",
                    color = WiiTextLight,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            SettingCycleRow(
                label = "Icon Shape",
                valueText = settings.iconShape.name,
                onCycle = {
                    val next = when (settings.iconShape) {
                        IconShapeSetting.ROUNDED -> IconShapeSetting.SQUARE
                        IconShapeSetting.SQUARE -> IconShapeSetting.SQUIRCLE
                        IconShapeSetting.SQUIRCLE -> IconShapeSetting.ROUNDED
                    }
                    viewModel.updateIconShape(next)
                },
                viewModel = viewModel
            )

            SettingCycleRow(
                label = "Drawer Style",
                valueText = settings.drawerStyle.name,
                onCycle = {
                    val next = when (settings.drawerStyle) {
                        DrawerStyleSetting.CAROUSEL -> DrawerStyleSetting.GRID
                        DrawerStyleSetting.GRID -> DrawerStyleSetting.LIST
                        DrawerStyleSetting.LIST -> DrawerStyleSetting.CAROUSEL
                    }
                    viewModel.updateDrawerStyle(next)
                },
                viewModel = viewModel
            )

            SettingCycleRow(
                label = "Controller Prompts",
                valueText = settings.controllerLayout.name,
                onCycle = {
                    val next = when (settings.controllerLayout) {
                        ControllerLayoutSetting.XBOX -> ControllerLayoutSetting.PLAYSTATION
                        ControllerLayoutSetting.PLAYSTATION -> ControllerLayoutSetting.SWITCH
                        ControllerLayoutSetting.SWITCH -> ControllerLayoutSetting.XBOX
                    }
                    viewModel.updateControllerLayout(next)
                },
                viewModel = viewModel
            )

            SettingCycleRow(
                label = "Background Audio",
                valueText = if (settings.audioEnabled) "ON" else "OFF",
                onCycle = {
                    viewModel.updateAudioEnabled(!settings.audioEnabled)
                },
                viewModel = viewModel
            )

            SettingCycleRow(
                label = "Haptic Vibration",
                valueText = if (settings.vibrateEnabled) "ON" else "OFF",
                onCycle = {
                    viewModel.updateVibrateEnabled(!settings.vibrateEnabled)
                },
                viewModel = viewModel
            )

            val context = LocalContext.current
            GameItemContainer(
                onExecuteLaunch = onCreateFolderClick,
                onFocusGained = {
                    if (viewModel.settings.value.audioEnabled) {
                        viewModel.audioManager.playHoverSound()
                    }
                    triggerNavigationVibration(context, viewModel.settings.value.vibrateEnabled)
                }
            ) { isFocused ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = if (isFocused) TechnoSkyAccent else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .background(
                            color = if (isFocused) TechnoPureWhite else TechnoPureWhite.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Create Collection Folder", color = TechnoSlateText, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    Icon(
                        imageVector = Icons.Rounded.CreateNewFolder,
                        contentDescription = "Create Folder",
                        tint = TechnoSkyAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            GameItemContainer(onExecuteLaunch = onDismiss, onFocusGained = {}) { isFocused ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isFocused) WiiBlue else Color.White.copy(alpha = 0.1f),
                            RoundedCornerShape(14.dp)
                        )
                        .border(1.dp, WiiBlue.copy(alpha = if (isFocused) 0f else 0.5f), RoundedCornerShape(14.dp))
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text("Close", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingCycleRow(
    label: String,
    valueText: String,
    onCycle: () -> Unit,
    viewModel: LauncherViewModel
) {
    val context = LocalContext.current
    GameItemContainer(
        onExecuteLaunch = onCycle,
        onFocusGained = {
            if (viewModel.settings.value.audioEnabled) {
                viewModel.audioManager.playHoverSound()
            }
            triggerNavigationVibration(context, viewModel.settings.value.vibrateEnabled)
        }
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isFocused) WiiBlue.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.07f),
                    RoundedCornerShape(12.dp)
                )
                .border(
                    if (isFocused) 1.dp else 0.dp,
                    WiiBlue.copy(alpha = 0.5f),
                    RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = WiiTextLight, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            Text(valueText, color = WiiBlue, fontWeight = FontWeight.Black, fontSize = 13.sp)
        }
    }
}

@Composable
fun FolderRow(
    folder: CollectionFolderEntity,
    gamesCount: Int,
    onFolderOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    GameItemContainer(
        onExecuteLaunch = onFolderOpen,
        modifier = modifier
    ) { isFocused ->
        val borderStroke = if (isFocused) {
            Modifier.border(2.dp, Color(0xFF00ADEF), RoundedCornerShape(16.dp))
        } else {
            Modifier.border(1.dp, TechnoPureWhite.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .then(borderStroke)
                .shadow(if (isFocused) 8.dp else 2.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isFocused) TechnoPureWhite else TechnoPureWhite.copy(alpha = 0.6f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = null,
                    tint = WiiBlue,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = folder.folderName,
                        color = TechnoSlateText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$gamesCount items",
                        color = TechnoSlateText.copy(alpha = 0.5f),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

