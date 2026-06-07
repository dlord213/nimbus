package com.mirimomekiku.nimbus.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mirimomekiku.nimbus.core.data.model.ControllerLayoutSetting
import com.mirimomekiku.nimbus.core.data.model.DrawerStyleSetting
import com.mirimomekiku.nimbus.core.data.model.IconShapeSetting
import com.mirimomekiku.nimbus.core.input.triggerNavigationVibration
import com.mirimomekiku.nimbus.presentation.LauncherViewModel
import com.mirimomekiku.nimbus.ui.components.GameItemContainer
import com.mirimomekiku.nimbus.ui.components.WiiUBottomSheet
import com.mirimomekiku.nimbus.ui.theme.*
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// ─────────────────────────────────────────────────────────────────────────────
// Enums
// ─────────────────────────────────────────────────────────────────────────────
enum class SettingsTab { SYSTEM, INTERFACE, AUDIO_HAPTICS, ABOUT }
enum class BottomSheetType { ICON_SHAPE, DRAWER_STYLE, CONTROLLER_LAYOUT, UI_SCALE }

// ─────────────────────────────────────────────────────────────────────────────
// Main Screen
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun SystemSettingsScreen(
    viewModel: LauncherViewModel,
    onBack: () -> Unit,
    onOpenImport: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    var selectedTab by remember { mutableStateOf(SettingsTab.SYSTEM) }
    var currentTime by remember { mutableStateOf("") }
    var isWifiConnected by remember { mutableStateOf(false) }
    var activeBottomSheetType by remember { mutableStateOf<BottomSheetType?>(null) }

    LaunchedEffect(Unit) {
        val timeFormatter = DateTimeFormatter.ofPattern("h:mm a")
        val cm = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        while (true) {
            currentTime = LocalDateTime.now().format(timeFormatter)
            val caps = cm.getNetworkCapabilities(cm.activeNetwork)
            isWifiConnected = caps?.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI) == true
            delay(5000)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WiiPanelLight)
        ) {
            // ── Wii Shop–style top bar ──────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(
                        Brush.horizontalGradient(listOf(WiiBlue, WiiBlueLight))
                    )
            ) {
                // Gloss overlay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.5f)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.25f), Color.Transparent)
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(Color.White.copy(alpha = 0.25f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) { Text("⚙️", fontSize = 14.sp) }
                        Text(
                            text = "System Settings",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = currentTime,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isWifiConnected) "📶" else "❌",
                            fontSize = 16.sp
                        )
                    }
                }
            }

            // ── Main split body ─────────────────────────────────────────────
            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {

                // Left sidebar — dark navy
                Column(
                    modifier = Modifier
                        .width(220.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(listOf(WiiNavy, WiiNavyMid))
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Section label
                    Text(
                        text = "SETTINGS",
                        color = WiiBlue,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp,
                        modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                    )

                    SettingsTabButton(
                        label = "System Options",
                        emoji = "💾",
                        isSelected = selectedTab == SettingsTab.SYSTEM,
                        onClick = { selectedTab = SettingsTab.SYSTEM },
                        viewModel = viewModel
                    )
                    SettingsTabButton(
                        label = "Interface & Layout",
                        emoji = "🎨",
                        isSelected = selectedTab == SettingsTab.INTERFACE,
                        onClick = { selectedTab = SettingsTab.INTERFACE },
                        viewModel = viewModel
                    )
                    SettingsTabButton(
                        label = "Audio & Haptics",
                        emoji = "🔊",
                        isSelected = selectedTab == SettingsTab.AUDIO_HAPTICS,
                        onClick = { selectedTab = SettingsTab.AUDIO_HAPTICS },
                        viewModel = viewModel
                    )
                    SettingsTabButton(
                        label = "About Launcher",
                        emoji = "ℹ️",
                        isSelected = selectedTab == SettingsTab.ABOUT,
                        onClick = { selectedTab = SettingsTab.ABOUT },
                        viewModel = viewModel
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    // Back button
                    WiiNavButton(label = "🏠  Menu", onClick = onBack, viewModel = viewModel)
                }

                // Right content area — animated crossfade between tabs
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                    },
                    label = "SettingsTab",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(28.dp)
                        .verticalScroll(rememberScrollState())
                ) { tab ->
                    when (tab) {
                        SettingsTab.SYSTEM -> SystemTab(
                            onOpenImport = onOpenImport,
                            viewModel = viewModel
                        )
                        SettingsTab.INTERFACE -> InterfaceTab(
                            settings = settings,
                            onOpenSheet = { activeBottomSheetType = it },
                            viewModel = viewModel
                        )
                        SettingsTab.AUDIO_HAPTICS -> AudioTab(
                            settings = settings,
                            viewModel = viewModel
                        )
                        SettingsTab.ABOUT -> AboutTab()
                    }
                }
            }
        }

        // Bottom sheets
        when (activeBottomSheetType) {
            BottomSheetType.ICON_SHAPE -> WiiUBottomSheet(
                sheetTitle = "Choose Icon Shape",
                itemsList = IconShapeSetting.values().toList(),
                itemLabel = { it.name },
                onItemClick = { viewModel.updateIconShape(it); activeBottomSheetType = null },
                onCloseSheet = { activeBottomSheetType = null }
            )
            BottomSheetType.DRAWER_STYLE -> WiiUBottomSheet(
                sheetTitle = "Choose Drawer Style",
                itemsList = DrawerStyleSetting.values().toList(),
                itemLabel = { it.name },
                onItemClick = { viewModel.updateDrawerStyle(it); activeBottomSheetType = null },
                onCloseSheet = { activeBottomSheetType = null }
            )
            BottomSheetType.CONTROLLER_LAYOUT -> WiiUBottomSheet(
                sheetTitle = "Choose Controller Layout",
                itemsList = ControllerLayoutSetting.values().toList(),
                itemLabel = { it.name },
                onItemClick = { viewModel.updateControllerLayout(it); activeBottomSheetType = null },
                onCloseSheet = { activeBottomSheetType = null }
            )
            BottomSheetType.UI_SCALE -> WiiUBottomSheet(
                sheetTitle = "Choose UI Scale",
                itemsList = listOf(0.8f, 1.0f, 1.2f, 1.4f),
                itemLabel = { scale -> when (scale) {
                    0.8f -> "Small (80%)"
                    1.0f -> "Default (100%)"
                    1.2f -> "Large (120%)"
                    1.4f -> "Extra Large (140%)"
                    else -> "${(scale * 100).toInt()}%"
                }},
                onItemClick = { viewModel.updateUiScale(it); activeBottomSheetType = null },
                onCloseSheet = { activeBottomSheetType = null }
            )
            null -> {}
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Tab content composables
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SystemTab(onOpenImport: () -> Unit, viewModel: LauncherViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        SectionHeader(title = "System Management", emoji = "💾")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsCard("Import Apps", "Manage whitelisted apps", "✉️", onOpenImport, viewModel, Modifier.weight(1f))
            SettingsCard("ROM Setup", "Configure emulator shortcuts", "🎮", onOpenImport, viewModel, Modifier.weight(1f))
        }
        InfoCard(
            title = "Storage & Database",
            body = "Database holds custom ROM shortcuts and app mappings. Fallback destructive migration is active on schema changes."
        )
    }
}

@Composable
private fun InterfaceTab(
    settings: com.mirimomekiku.nimbus.core.data.model.LauncherSettings,
    onOpenSheet: (BottomSheetType) -> Unit,
    viewModel: LauncherViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        SectionHeader(title = "Interface & Layout", emoji = "🎨")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsCard("Icon Shape",        settings.iconShape.name,               "📐", { onOpenSheet(BottomSheetType.ICON_SHAPE) },        viewModel, Modifier.weight(1f))
            SettingsCard("Drawer Style",      settings.drawerStyle.name,             "📱", { onOpenSheet(BottomSheetType.DRAWER_STYLE) },      viewModel, Modifier.weight(1f))
            SettingsCard("Controller Layout", settings.controllerLayout.name,        "🎮", { onOpenSheet(BottomSheetType.CONTROLLER_LAYOUT) }, viewModel, Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val scaleLabel = when (settings.uiScale) {
                0.8f -> "Small (80%)"; 1.0f -> "Default (100%)"; 1.2f -> "Large (120%)"; 1.4f -> "Extra Large (140%)"
                else -> "${(settings.uiScale * 100).toInt()}%"
            }
            SettingsCard("UI Scale",    scaleLabel,                           "🔍", { onOpenSheet(BottomSheetType.UI_SCALE) }, viewModel, Modifier.weight(1f))
            SettingsCard("Dark Mode",   if (settings.darkMode) "ON" else "OFF", "🌙", { viewModel.toggleDarkMode() },           viewModel, Modifier.weight(1f))
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun AudioTab(
    settings: com.mirimomekiku.nimbus.core.data.model.LauncherSettings,
    viewModel: LauncherViewModel
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        SectionHeader(title = "Audio & Haptics", emoji = "🔊")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsCard(
                title = "Ambient Sound",
                subtitle = if (settings.audioEnabled) "ENABLED" else "DISABLED",
                icon = "🔊",
                onClick = { viewModel.updateAudioEnabled(!settings.audioEnabled) },
                viewModel = viewModel,
                modifier = Modifier.weight(1f)
            )
            SettingsCard(
                title = "Haptic Vibration",
                subtitle = if (settings.vibrateEnabled) "ENABLED" else "DISABLED",
                icon = "📳",
                onClick = { viewModel.updateVibrateEnabled(!settings.vibrateEnabled) },
                viewModel = viewModel,
                modifier = Modifier.weight(1f)
            )
        }
        InfoCard(
            title = "Engine Properties",
            body = "Audio manager uses Android SoundPool for 16-bit PCM hover ticks and MediaPlayer for background loops. Haptics emit a 12ms soft vibration pulse."
        )
    }
}

@Composable
private fun AboutTab() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        // Logo
        Box(
            modifier = Modifier
                .size(90.dp)
                .background(
                    Brush.radialGradient(listOf(WiiBlue.copy(alpha = 0.2f), Color.Transparent)),
                    CircleShape
                )
                .border(2.dp, WiiBlue.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) { Text("🌀", fontSize = 48.sp) }
        Text(
            text = "Nimbus Launcher",
            color = WiiTextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Black
        )
        Box(
            modifier = Modifier
                .background(WiiBlue.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text("v4.0-stable", color = WiiBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            text = "Console emulation frontend with Frutiger Aero / Wii U inspired layout engine.",
            color = WiiTextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 360.dp)
        )
        Divider(color = WiiCardBorder, modifier = Modifier.widthIn(max = 300.dp))
        Text(
            text = "Developer: Mirimomekiku\nBuilt on Android Jetpack Compose & Hilt DI",
            color = WiiTextSecondary.copy(alpha = 0.7f),
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Shared UI components
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(title: String, emoji: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(22.dp)
                .background(WiiBlue, RoundedCornerShape(2.dp))
        )
        Text(emoji, fontSize = 18.sp)
        Text(
            text = title,
            color = WiiTextPrimary,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(Color(0xFFF0F7FF), Color(0xFFF8FAFF))),
                RoundedCornerShape(16.dp)
            )
            .border(1.dp, WiiBlue.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = WiiTextPrimary)
            Text(body, fontSize = 12.sp, color = WiiTextSecondary, lineHeight = 18.sp)
        }
    }
}

@Composable
fun SettingsTabButton(
    label: String,
    emoji: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    viewModel: LauncherViewModel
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    when {
                        isSelected -> WiiBlue
                        isFocused  -> WiiBlue.copy(alpha = 0.15f)
                        else       -> Color.Transparent
                    },
                    RoundedCornerShape(12.dp)
                )
                .border(
                    width = if (isFocused && !isSelected) 1.dp else 0.dp,
                    color = WiiBlue.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = emoji, fontSize = 14.sp)
            Text(
                text = label,
                color = if (isSelected) Color.White else WiiTextDim,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun SettingsCard(
    title: String,
    subtitle: String,
    icon: String,
    onClick: () -> Unit,
    viewModel: LauncherViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = viewModel.settings.collectAsState().value
    GameItemContainer(
        onExecuteLaunch = onClick,
        onFocusGained = {
            if (settings.audioEnabled) viewModel.audioManager.playHoverSound()
            triggerNavigationVibration(context, settings.vibrateEnabled)
        },
        modifier = modifier
    ) { isFocused ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .shadow(if (isFocused) 10.dp else 2.dp, RoundedCornerShape(18.dp))
                .background(
                    if (isFocused)
                        Brush.verticalGradient(listOf(Color(0xFFE8F4FF), Color(0xFFF5F9FF)))
                    else
                        Brush.verticalGradient(listOf(Color.White, Color(0xFFF8FAFC))),
                    RoundedCornerShape(18.dp)
                )
                .border(
                    width = if (isFocused) 2.dp else 1.dp,
                    color = if (isFocused) WiiBlue else WiiCardBorder,
                    shape = RoundedCornerShape(18.dp)
                )
        ) {
            // Gloss
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.45f)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.5f), Color.Transparent)
                        ),
                        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
                    )
            )
            Column(
                modifier = Modifier.fillMaxSize().padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Icon badge circle
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            Brush.linearGradient(listOf(WiiBlue.copy(alpha = 0.15f), WiiBlueLight.copy(alpha = 0.1f))),
                            CircleShape
                        )
                        .border(1.dp, WiiBlue.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = icon, fontSize = 18.sp)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = WiiTextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = if (isFocused) WiiBlueDeep else WiiBlue,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun WiiNavButton(label: String, onClick: () -> Unit, viewModel: LauncherViewModel) {
    val context = LocalContext.current
    val settings = viewModel.settings.collectAsState().value
    GameItemContainer(
        onExecuteLaunch = onClick,
        onFocusGained = {
            if (settings.audioEnabled) viewModel.audioManager.playHoverSound()
            triggerNavigationVibration(context, settings.vibrateEnabled)
        },
        modifier = Modifier.fillMaxWidth()
    ) { isFocused ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isFocused) WiiBlue else Color.White.copy(alpha = 0.1f),
                    RoundedCornerShape(12.dp)
                )
                .border(1.dp, WiiBlue.copy(alpha = if (isFocused) 0f else 0.4f), RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}
