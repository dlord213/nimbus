package com.mirimomekiku.nimbus.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mirimomekiku.nimbus.ui.components.GameItemContainer

// ────────── Color palette ──────────
private val WiiBlue        = Color(0xFF00ADEF)
private val WiiBlueLight   = Color(0xFF4DD2FF)
private val WiiDark        = Color(0xFF1A2340)
private val WiiPanelBg     = Color(0xFFF5F8FC)
private val WiiSidebarBg   = Color(0xFF002D5C)
private val StepDot        = Color(0xFFCFD8DC)
private val StepDotActive  = Color(0xFF00ADEF)

@Composable
fun OnboardingScreen(
    onSetupComplete: (username: String, avatarPreset: String, uiScale: Float) -> Unit
) {
    var setupStep by remember { mutableIntStateOf(1) }
    val totalSteps = 3
    var selectedUiScale by remember { mutableFloatStateOf(1.0f) }
    var username by remember { mutableStateOf("Player 1") }
    var selectedPreset by remember { mutableStateOf("preset_1") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF001A3D), Color(0xFF00366B), Color(0xFF002D5C))
                )
            )
    ) {
        // ── Background decoration bubbles ──
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset((-80).dp, (-80).dp)
                .background(WiiBlue.copy(alpha = 0.08f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.BottomEnd)
                .offset(60.dp, 60.dp)
                .background(WiiBlueLight.copy(alpha = 0.06f), CircleShape)
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // ── Top bar ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(WiiSidebarBg.copy(alpha = 0.6f))
                    .padding(horizontal = 28.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(WiiBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🌀", fontSize = 18.sp)
                    }
                    Column {
                        Text(
                            text = "Nimbus Launcher",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Console Setup Wizard",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 10.sp
                        )
                    }
                }

                // Step indicator dots
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..totalSteps).forEach { step ->
                        Box(
                            modifier = Modifier
                                .size(if (step == setupStep) 28.dp else 10.dp, 10.dp)
                                .background(
                                    if (step == setupStep) StepDotActive else if (step < setupStep) StepDotActive.copy(alpha = 0.5f) else StepDot,
                                    RoundedCornerShape(5.dp)
                                )
                        )
                    }
                }
            }

            // ── Main content area ──
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                // Left sidebar with step list
                Column(
                    modifier = Modifier
                        .width(220.dp)
                        .fillMaxHeight()
                        .background(WiiSidebarBg.copy(alpha = 0.45f))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "SETUP STEPS",
                        color = WiiBlue,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    SidebarStep(
                        number = 1,
                        label = "Display & Scale",
                        sublabel = "Adjust UI size",
                        isActive = setupStep == 1,
                        isDone = setupStep > 1
                    )
                    SidebarStep(
                        number = 2,
                        label = "Profile Setup",
                        sublabel = "Choose name & avatar",
                        isActive = setupStep == 2,
                        isDone = setupStep > 2
                    )
                    SidebarStep(
                        number = 3,
                        label = "Confirm",
                        sublabel = "Review & start",
                        isActive = setupStep == 3,
                        isDone = false
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    // Fun info badge
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(WiiBlue.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .border(1.dp, WiiBlue.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("💡 Tip", color = WiiBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "You can change these settings anytime from System Settings.",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 9.sp,
                                lineHeight = 13.sp
                            )
                        }
                    }
                }

                // Right content panel
                AnimatedContent(
                    targetState = setupStep,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally(tween(300)) { it / 3 } + fadeIn(tween(300))) togetherWith
                                (slideOutHorizontally(tween(220)) { -it / 3 } + fadeOut(tween(220)))
                        } else {
                            (slideInHorizontally(tween(300)) { -it / 3 } + fadeIn(tween(300))) togetherWith
                                (slideOutHorizontally(tween(220)) { it / 3 } + fadeOut(tween(220)))
                        }
                    },
                    label = "OnboardingStep",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) { step ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(WiiPanelBg),
                        contentAlignment = Alignment.Center
                    ) {
                        when (step) {
                            1 -> StepOneContent(
                                selectedUiScale = selectedUiScale,
                                onScaleSelected = { selectedUiScale = it },
                                onNext = { setupStep = 2 }
                            )
                            2 -> StepTwoContent(
                                username = username,
                                selectedPreset = selectedPreset,
                                onUsernameChange = { username = it },
                                onPresetChange = { selectedPreset = it },
                                onBack = { setupStep = 1 },
                                onNext = { setupStep = 3 }
                            )
                            3 -> StepThreeContent(
                                username = username,
                                selectedPreset = selectedPreset,
                                selectedUiScale = selectedUiScale,
                                onBack = { setupStep = 2 },
                                onFinish = { onSetupComplete(username, selectedPreset, selectedUiScale) }
                            )
                        }
                    }
                }
            }

            // ── Bottom bar with blue accent ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(listOf(WiiBlue, WiiBlueLight, WiiBlue))
                    )
            )
        }
    }
}

@Composable
private fun SidebarStep(
    number: Int,
    label: String,
    sublabel: String,
    isActive: Boolean,
    isDone: Boolean
) {
    val bgColor = when {
        isActive -> WiiBlue.copy(alpha = 0.2f)
        isDone -> Color.White.copy(alpha = 0.05f)
        else -> Color.Transparent
    }
    val borderColor = when {
        isActive -> WiiBlue
        isDone -> WiiBlue.copy(alpha = 0.4f)
        else -> Color.Transparent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor, RoundedCornerShape(10.dp))
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(
                    if (isDone) WiiBlue.copy(alpha = 0.7f) else if (isActive) WiiBlue else Color.White.copy(alpha = 0.1f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isDone) "✓" else number.toString(),
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black
            )
        }
        Column {
            Text(
                text = label,
                color = if (isActive) Color.White else Color.White.copy(alpha = 0.6f),
                fontSize = 11.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
            )
            Text(
                text = sublabel,
                color = Color.White.copy(alpha = 0.35f),
                fontSize = 9.sp
            )
        }
    }
}

@Composable
private fun StepCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth(0.8f)
            .shadow(16.dp, RoundedCornerShape(24.dp))
            .background(Color.White, RoundedCornerShape(24.dp))
            .border(
                1.dp,
                Brush.linearGradient(listOf(WiiBlue.copy(alpha = 0.4f), WiiBlueLight.copy(alpha = 0.2f))),
                RoundedCornerShape(24.dp)
            )
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        content = content
    )
}

@Composable
private fun StepHeading(title: String, subtitle: String, emoji: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(
                    Brush.linearGradient(listOf(Color(0xFFE3F2FD), Color(0xFFBBDEFB))),
                    CircleShape
                )
                .border(2.dp, WiiBlue.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 28.sp)
        }
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = WiiDark
        )
        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = Color(0xFF78909C),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun WiiNextButton(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    GameItemContainer(
        modifier = Modifier.fillMaxWidth(),
        onExecuteLaunch = onClick
    ) { isFocused ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(
                    if (enabled) Brush.horizontalGradient(listOf(WiiBlue, WiiBlueLight))
                    else Brush.horizontalGradient(listOf(Color.LightGray, Color.LightGray)),
                    RoundedCornerShape(14.dp)
                )
                .border(
                    if (isFocused) 2.dp else 0.dp,
                    Color.White.copy(alpha = 0.7f),
                    RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(label, color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp)
        }
    }
}

@Composable
private fun WiiBackButton(onClick: () -> Unit) {
    GameItemContainer(
        modifier = Modifier.fillMaxWidth(),
        onExecuteLaunch = onClick
    ) { isFocused ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(
                    if (isFocused) Color(0xFFE3F2FD) else Color(0xFFF0F4F8),
                    RoundedCornerShape(14.dp)
                )
                .border(1.dp, Color(0xFFCFD8DC), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text("← Back", color = Color(0xFF607D8B), fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

// ──────────────────────────────────────────
// Step 1 — Display & Scale
// ──────────────────────────────────────────
@Composable
private fun StepOneContent(
    selectedUiScale: Float,
    onScaleSelected: (Float) -> Unit,
    onNext: () -> Unit
) {
    StepCard {
        StepHeading(
            title = "Display & Scale",
            subtitle = "Choose how large the UI appears on your display.",
            emoji = "🖥️"
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(
                Triple("Small", 0.8f, "80%"),
                Triple("Default", 1.0f, "100% — Recommended"),
                Triple("Large", 1.2f, "120%"),
                Triple("Extra Large", 1.4f, "140%")
            ).forEach { (label, scale, description) ->
                val isSelected = selectedUiScale == scale
                GameItemContainer(
                    modifier = Modifier.fillMaxWidth(),
                    onExecuteLaunch = { onScaleSelected(scale) }
                ) { isFocused ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                when {
                                    isSelected -> Brush.horizontalGradient(listOf(Color(0xFFE3F2FD), Color(0xFFF0F9FF)))
                                    isFocused -> Brush.horizontalGradient(listOf(Color(0xFFF5F9FF), Color(0xFFEEF4FF)))
                                    else -> Brush.horizontalGradient(listOf(Color(0xFFFAFAFA), Color(0xFFFAFAFA)))
                                },
                                RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) WiiBlue else if (isFocused) WiiBlue.copy(alpha = 0.4f) else Color(0xFFE0E0E0),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = label,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) WiiBlue else WiiDark
                            )
                            Text(
                                text = description,
                                fontSize = 11.sp,
                                color = Color(0xFF90A4AE)
                            )
                        }
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(WiiBlue, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("✓", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
        }

        WiiNextButton("Next: Profile Setup →", onClick = onNext)
    }
}

// ──────────────────────────────────────────
// Step 2 — Profile Setup
// ──────────────────────────────────────────
@Composable
private fun StepTwoContent(
    username: String,
    selectedPreset: String,
    onUsernameChange: (String) -> Unit,
    onPresetChange: (String) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    StepCard {
        StepHeading(
            title = "Profile Setup",
            subtitle = "Choose your display name and pick an avatar.",
            emoji = "👤"
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "DISPLAY NAME",
                color = WiiBlue,
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            OutlinedTextField(
                value = username,
                onValueChange = onUsernameChange,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g. RetroGamer99", color = Color(0xFFB0BEC5)) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WiiBlue,
                    unfocusedBorderColor = Color(0xFFCFD8DC),
                    focusedLabelColor = WiiBlue
                ),
                shape = RoundedCornerShape(12.dp)
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "CHOOSE AVATAR",
                color = WiiBlue,
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf("preset_1", "preset_2", "preset_3", "preset_4", "preset_5", "preset_6").forEach { preset ->
                    val isSelected = selectedPreset == preset
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onPresetChange(preset) }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .border(
                                        if (isSelected) 3.dp else 1.dp,
                                        if (isSelected) WiiBlue else Color.Transparent,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .padding(if (isSelected) 2.dp else 0.dp)
                            ) {
                                OnboardingAvatarImage(preset = preset, size = 44.dp)
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(WiiBlue, CircleShape)
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.weight(1f)) {
                WiiBackButton(onClick = onBack)
            }
            Box(modifier = Modifier.weight(2f)) {
                WiiNextButton(
                    "Next: Confirm →",
                    enabled = username.isNotBlank(),
                    onClick = { if (username.isNotBlank()) onNext() }
                )
            }
        }
    }
}

// ──────────────────────────────────────────
// Step 3 — Confirm & Finish
// ──────────────────────────────────────────
@Composable
private fun StepThreeContent(
    username: String,
    selectedPreset: String,
    selectedUiScale: Float,
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    StepCard {
        StepHeading(
            title = "All Set!",
            subtitle = "Review your setup below and hit Start to enter the launcher.",
            emoji = "🎉"
        )

        // Summary card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFFE3F2FD), Color(0xFFF0F9FF))),
                    RoundedCornerShape(16.dp)
                )
                .border(1.dp, WiiBlue.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                .padding(20.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OnboardingAvatarImage(preset = selectedPreset, size = 64.dp)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = username,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = WiiDark
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(WiiBlue.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "UI: ${(selectedUiScale * 100).toInt()}%",
                                color = WiiBlue,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF4CAF50).copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Ready",
                                color = Color(0xFF388E3C),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = "RetroAchievements can be configured later in Settings.",
                        fontSize = 10.sp,
                        color = Color(0xFF90A4AE),
                        lineHeight = 14.sp
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.weight(1f)) {
                WiiBackButton(onClick = onBack)
            }
            Box(modifier = Modifier.weight(2f)) {
                WiiNextButton("🚀  Start Launcher", onClick = onFinish)
            }
        }
    }
}

@Composable
fun OnboardingAvatarImage(preset: String, size: Dp, modifier: Modifier = Modifier) {
    val (emoji, bg) = when (preset) {
        "preset_1" -> Pair("👨‍🚀", Brush.linearGradient(listOf(Color(0xFFE0F7FA), Color(0xFF00ACC1))))
        "preset_2" -> Pair("🧙‍♂️", Brush.linearGradient(listOf(Color(0xFFEDE7F6), Color(0xFF5E35B1))))
        "preset_3" -> Pair("🛸", Brush.linearGradient(listOf(Color(0xFFE8F5E9), Color(0xFF43A047))))
        "preset_4" -> Pair("🐱", Brush.linearGradient(listOf(Color(0xFFFFF3E0), Color(0xFFFB8C00))))
        "preset_5" -> Pair("🦊", Brush.linearGradient(listOf(Color(0xFFFBE9E7), Color(0xFFE53935))))
        "preset_6" -> Pair("🌟", Brush.linearGradient(listOf(Color(0xFFFFFDE7), Color(0xFFFDD835))))
        else -> Pair("👤", Brush.linearGradient(listOf(Color.LightGray, Color.DarkGray)))
    }
    Box(
        modifier = modifier
            .size(size)
            .background(bg, RoundedCornerShape(20.dp))
            .border(2.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .shadow(6.dp, RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = (size.value * 0.5f).sp)
    }
}
