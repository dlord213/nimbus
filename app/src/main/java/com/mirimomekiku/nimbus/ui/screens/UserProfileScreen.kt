package com.mirimomekiku.nimbus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Rocket
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mirimomekiku.nimbus.data.local.GameAchievementSummaryEntity
import com.mirimomekiku.nimbus.data.local.UserProfileEntity
import com.mirimomekiku.nimbus.presentation.LauncherViewModel
import com.mirimomekiku.nimbus.ui.components.ControllerInputLegend
import com.mirimomekiku.nimbus.ui.components.GameItemContainer
import com.mirimomekiku.nimbus.ui.theme.WiiBlue
import com.mirimomekiku.nimbus.ui.theme.WiiBlueLight
import com.mirimomekiku.nimbus.ui.theme.WiiCardBorder
import com.mirimomekiku.nimbus.ui.theme.WiiGold
import com.mirimomekiku.nimbus.ui.theme.WiiNavy
import com.mirimomekiku.nimbus.ui.theme.WiiNavyCard
import com.mirimomekiku.nimbus.ui.theme.WiiNavyMid
import com.mirimomekiku.nimbus.ui.theme.WiiTextDim
import com.mirimomekiku.nimbus.ui.theme.WiiTextLight
import com.mirimomekiku.nimbus.ui.theme.WiiTextPrimary
import com.mirimomekiku.nimbus.ui.theme.WiiTextSecondary
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

enum class ProfileTab { TROPHIES, SETTINGS }

@Composable
fun UserProfileScreen(
    viewModel: LauncherViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeProfile by viewModel.activeProfile.collectAsState()
    val allAchievements by viewModel.activeAchievements.collectAsState()
    val settings by viewModel.settings.collectAsState()
    var selectedTab by remember { mutableStateOf(ProfileTab.TROPHIES) }

    var timeString by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            timeString = LocalDateTime.now().format(DateTimeFormatter.ofPattern("h:mm a"))
            kotlinx.coroutines.delay(1000)
        }
    }

    if (activeProfile == null) return
    val profile = activeProfile!!

    val bgBrush = if (settings.darkMode) {
        Brush.verticalGradient(listOf(WiiNavy, WiiNavyMid, WiiNavy))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFE8F4FF), Color(0xFFF5F9FF), Color(0xFFEEF5FF)))
    }
    val panelBg = if (settings.darkMode) WiiNavyCard else Color.White
    val textPrimary = if (settings.darkMode) WiiTextLight else WiiTextPrimary
    val textSecondary = if (settings.darkMode) WiiTextDim else WiiTextSecondary

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Header bar ──────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(
                        Brush.horizontalGradient(listOf(WiiNavy, WiiNavyMid))
                    )
            ) {
                // Gloss
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.45f)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.12f), Color.Transparent)
                            )
                        )
                )
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Title + tabs
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "User Profile",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        // Pill tabs
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ProfileTabChip(
                                label = "Trophies",
                                icon = Icons.Rounded.EmojiEvents,
                                isSelected = selectedTab == ProfileTab.TROPHIES,
                                onClick = { selectedTab = ProfileTab.TROPHIES },
                                viewModel = viewModel
                            )
                            ProfileTabChip(
                                label = "Settings",
                                icon = Icons.Rounded.Settings,
                                isSelected = selectedTab == ProfileTab.SETTINGS,
                                onClick = { selectedTab = ProfileTab.SETTINGS },
                                viewModel = viewModel
                            )
                        }
                    }
                    // Clock + Wifi
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(timeString, color = WiiBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = WiiBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Top blue accent line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Brush.horizontalGradient(listOf(WiiBlue, WiiBlueLight, WiiBlue)))
            )

            // ── Main body ───────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Left sidebar
                Column(
                    modifier = Modifier
                        .width(210.dp)
                        .fillMaxHeight()
                        .shadow(6.dp, RoundedCornerShape(20.dp))
                        .background(panelBg, RoundedCornerShape(20.dp))
                        .border(1.dp, WiiCardBorder, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Avatar with glowing ring
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(WiiBlue.copy(alpha = 0.3f), Color.Transparent)
                                ),
                                CircleShape
                            )
                            .padding(6.dp)
                    ) {
                        AvatarImage(preset = profile.localAvatarPreset, size = 98.dp)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = profile.username,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = textPrimary
                        )
                        Text(
                            text = "@${profile.username.lowercase()}",
                            fontSize = 11.sp,
                            color = textSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val hasRA = !profile.raUsername.isNullOrBlank() && !profile.raApiKey.isNullOrBlank()
                        Box(
                            modifier = Modifier
                                .background(
                                    if (hasRA)
                                        Brush.horizontalGradient(listOf(Color(0xFFFFF9C4), Color(0xFFFBC02D)))
                                    else
                                        Brush.horizontalGradient(listOf(Color(0xFFE0E0E0), Color(0xFFBDBDBD))),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = if (hasRA) Color(0xFF6D4C00) else Color(0xFF757575),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (hasRA) "${allAchievements.sumOf { it.earnedAchievementsCount }} Trophies" else "No RA",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (hasRA) Color(0xFF6D4C00) else Color(0xFF757575)
                                )
                            }
                        }
                    }
                }

                // Right panel
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .shadow(4.dp, RoundedCornerShape(20.dp))
                        .background(panelBg, RoundedCornerShape(20.dp))
                        .border(1.dp, WiiCardBorder, RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    when (selectedTab) {
                        ProfileTab.TROPHIES -> TrophiesPanel(profile, allAchievements, onSwitchToSettings = { selectedTab = ProfileTab.SETTINGS }, textPrimary, textSecondary)
                        ProfileTab.SETTINGS -> ProfileSettingsTab(profile, viewModel, textPrimary, textSecondary)
                    }
                }
            }

            // ── Bottom action bar ───────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(WiiCardBorder)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (settings.darkMode) WiiNavyMid else Color.White)
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WiiBottomButton(onClick = { selectedTab = ProfileTab.SETTINGS }, viewModel = viewModel) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = WiiTextPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text("Edit Profile", fontWeight = FontWeight.Bold, color = WiiTextPrimary, fontSize = 13.sp)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ControllerInputLegend(layout = settings.controllerLayout)
                    WiiBottomButton(onClick = onClose, viewModel = viewModel) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                tint = WiiTextPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text("Back", fontWeight = FontWeight.Bold, color = WiiTextPrimary, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Trophies panel
// ─────────────────────────────────────────────────────────────────────────────
@Composable
private fun TrophiesPanel(
    profile: UserProfileEntity,
    allAchievements: List<GameAchievementSummaryEntity>,
    onSwitchToSettings: () -> Unit,
    textPrimary: Color,
    textSecondary: Color
) {
    val hasRA = !profile.raUsername.isNullOrBlank() && !profile.raApiKey.isNullOrBlank()

    if (!hasRA) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                tint = WiiBlue,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No RetroAchievements Account",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = textPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Head to Settings → RetroAchievements to enter your username and API key.",
                fontSize = 12.sp,
                color = textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 320.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .background(WiiBlue, RoundedCornerShape(12.dp))
                    .clickable { onSwitchToSettings() }
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text("Configure Settings", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.width(3.dp).height(18.dp).background(WiiBlue, RoundedCornerShape(2.dp)))
                Text(
                    text = "${profile.username}'s Trophies",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = textPrimary
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (allAchievements.isEmpty()) {
                    Text(
                        text = "No trophies synced yet. Play some RetroAchievements games!",
                        color = textSecondary,
                        fontSize = 12.sp
                    )
                } else {
                    allAchievements.forEach { summary ->
                        val title = when (summary.shortcutId) {
                            "animal_crossing" -> "Animal Crossing: Back to Basics"
                            "elden_ring"      -> "ELDEN RING"
                            "smash_bros"      -> "Super Smash Bros. Ultimate"
                            "mario_wonder"    -> "Super Mario Bros. Wonder"
                            "endless_ocean"   -> "Endless Ocean™ Luminous"
                            "mario_luigi"     -> "Mario & Luigi: Brothership"
                            else              -> summary.shortcutId
                        }
                        TrophyGameCard(title = title, achievements = summary)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Tab chip (header pill)
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun ProfileTabChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    viewModel: LauncherViewModel
) {
    val settings by viewModel.settings.collectAsState()
    GameItemContainer(
        onExecuteLaunch = onClick,
        onFocusGained = { if (settings.audioEnabled) viewModel.audioManager.playHoverSound() }
    ) { isFocused ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .background(
                    if (isSelected) WiiBlue else Color.White.copy(alpha = 0.15f),
                    RoundedCornerShape(20.dp)
                )
                .border(
                    if (isFocused && !isSelected) 1.dp else 0.dp,
                    Color.White.copy(alpha = 0.5f),
                    RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 14.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 12.sp
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Avatar
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun AvatarImage(preset: String, size: Dp, modifier: Modifier = Modifier) {
    val (icon, bg) = when (preset) {
        "preset_1" -> Pair(Icons.Rounded.Rocket, Brush.linearGradient(listOf(Color(0xFFE0F7FA), Color(0xFF00ACC1))))
        "preset_2" -> Pair(Icons.Rounded.AutoFixHigh, Brush.linearGradient(listOf(Color(0xFFEDE7F6), Color(0xFF5E35B1))))
        "preset_3" -> Pair(Icons.Rounded.Public, Brush.linearGradient(listOf(Color(0xFFE8F5E9), Color(0xFF43A047))))
        "preset_4" -> Pair(Icons.Rounded.Pets, Brush.linearGradient(listOf(Color(0xFFFFF3E0), Color(0xFFFB8C00))))
        "preset_5" -> Pair(Icons.Rounded.SentimentSatisfied, Brush.linearGradient(listOf(Color(0xFFFBE9E7), Color(0xFFE53935))))
        "preset_6" -> Pair(Icons.Rounded.Star, Brush.linearGradient(listOf(Color(0xFFFFFDE7), Color(0xFFFDD835))))
        else       -> Pair(Icons.Rounded.Person, Brush.linearGradient(listOf(Color.LightGray, Color.DarkGray)))
    }
    Box(
        modifier = modifier
            .size(size)
            .shadow(8.dp, RoundedCornerShape(20.dp))
            .background(bg, RoundedCornerShape(20.dp))
            .border(2.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Trophy game card
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun TrophyGameCard(title: String, achievements: GameAchievementSummaryEntity) {
    val total = achievements.totalAchievementsCount
    val earned = achievements.earnedAchievementsCount
    val percentage = if (total > 0) earned.toFloat() / total else 0f
    val isComplete = percentage >= 1f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(16.dp))
            .background(Color.White, RoundedCornerShape(16.dp))
            .border(
                1.dp,
                if (isComplete) WiiGold.copy(alpha = 0.5f) else WiiCardBorder,
                RoundedCornerShape(16.dp)
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Trophy badge
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(
                        if (isComplete)
                            Brush.linearGradient(listOf(Color(0xFFFFF9C4), WiiGold))
                        else
                            Brush.linearGradient(listOf(Color(0xFFE3F2FD), WiiBlueLight)),
                        CircleShape
                    )
                    .border(2.dp, if (isComplete) WiiGold.copy(alpha = 0.6f) else WiiBlue.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isComplete) Icons.Rounded.EmojiEvents else Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = if (isComplete) Color(0xFFD4AF37) else WiiBlue,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = WiiTextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                // Progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .background(Color(0xFFECEFF1), RoundedCornerShape(4.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(percentage)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    if (isComplete) listOf(WiiGold, Color(0xFFFFEB3B))
                                    else listOf(WiiBlue, WiiBlueLight)
                                ),
                                RoundedCornerShape(4.dp)
                            )
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$earned / $total  •  ${(percentage * 100).toInt()}%",
                    fontSize = 10.sp,
                    color = WiiTextSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Profile settings tab
// ─────────────────────────────────────────────────────────────────────────────
@Composable
fun ProfileSettingsTab(
    profile: UserProfileEntity,
    viewModel: LauncherViewModel,
    textPrimary: Color,
    textSecondary: Color
) {
    var username by remember { mutableStateOf(profile.username) }
    var selectedPreset by remember { mutableStateOf(profile.localAvatarPreset) }
    var raUser by remember { mutableStateOf(profile.raUsername ?: "") }
    var raKey  by remember { mutableStateOf(profile.raApiKey  ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.width(3.dp).height(18.dp).background(WiiBlue, RoundedCornerShape(2.dp)))
            Text("Edit Profile Settings", fontSize = 15.sp, fontWeight = FontWeight.Black, color = textPrimary)
        }

        ProfileField(label = "USERNAME") {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Enter username", color = WiiTextDim) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WiiBlue,
                    unfocusedBorderColor = WiiCardBorder,
                    focusedLabelColor = WiiBlue
                ),
                shape = RoundedCornerShape(12.dp)
            )
        }

        ProfileField(label = "AVATAR") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("preset_1","preset_2","preset_3","preset_4","preset_5","preset_6").forEach { preset ->
                    Box(
                        modifier = Modifier
                            .clickable { selectedPreset = preset }
                            .border(
                                if (selectedPreset == preset) 3.dp else 1.dp,
                                if (selectedPreset == preset) WiiBlue else Color.Transparent,
                                RoundedCornerShape(16.dp)
                            )
                    ) {
                        AvatarImage(preset = preset, size = 42.dp)
                    }
                }
            }
        }

        ProfileField(label = "RETROACHIEVEMENTS USERNAME") {
            OutlinedTextField(
                value = raUser,
                onValueChange = { raUser = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("e.g. palm_tree_99", color = WiiTextDim) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WiiBlue,
                    unfocusedBorderColor = WiiCardBorder
                ),
                shape = RoundedCornerShape(12.dp)
            )
        }

        ProfileField(label = "RETROACHIEVEMENTS API KEY") {
            OutlinedTextField(
                value = raKey,
                onValueChange = { raKey = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("32-character API key", color = WiiTextDim) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WiiBlue,
                    unfocusedBorderColor = WiiCardBorder
                ),
                shape = RoundedCornerShape(12.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(WiiBlue, WiiBlueLight)),
                    RoundedCornerShape(14.dp)
                )
                .clickable {
                    viewModel.updateProfile(
                        profile.copy(
                            username = username,
                            localAvatarPreset = selectedPreset,
                            raUsername = raUser.ifBlank { null },
                            raApiKey = raKey.ifBlank { null }
                        )
                    )
                }
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Save,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Text("Save Changes", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun ProfileField(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(
            text = label,
            color = WiiBlue,
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )
        content()
    }
}
