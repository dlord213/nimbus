package com.mirimomekiku.nimbus.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ─── Legacy tokens (kept for build compatibility) ───────────────────────────
val Purple80         = Color(0xFFD0BCFF)
val PurpleGrey80     = Color(0xFFCCC2DC)
val Pink80           = Color(0xFFEFB8C8)
val Purple40         = Color(0xFF6650a4)
val PurpleGrey40     = Color(0xFF625b71)
val Pink40           = Color(0xFF7D5260)

val TechnoWhiteShell: Color @Composable get() = NimbusTheme.colors.technoWhiteShell
val TechnoPureWhite: Color @Composable get() = NimbusTheme.colors.technoPureWhite
val TechnoSlateText: Color @Composable get() = NimbusTheme.colors.technoSlateText
val TechnoSkyAccent: Color @Composable get() = NimbusTheme.colors.technoSkyAccent
val TechnoShadow: Color @Composable get() = NimbusTheme.colors.technoShadow

// ─── Wii U / Frutiger Aero palette ─────────────────────────────────────────

// Blues
val WiiBlue: Color @Composable get() = NimbusTheme.colors.wiiBlue
val WiiBlueLight: Color @Composable get() = NimbusTheme.colors.wiiBlueLight
val WiiBlueDeep: Color @Composable get() = NimbusTheme.colors.wiiBlueDeep
val WiiBlueGlow: Color @Composable get() = NimbusTheme.colors.wiiBlueGlow

// Backgrounds — Light mode (Wii U)
val WiiPanelLight: Color @Composable get() = NimbusTheme.colors.wiiPanelLight
val WiiShellLight: Color @Composable get() = NimbusTheme.colors.wiiShellLight
val WiiCardLight: Color @Composable get() = NimbusTheme.colors.wiiCardLight
val WiiCardBorder: Color @Composable get() = NimbusTheme.colors.wiiCardBorder

// Backgrounds — Dark mode (GamePad)
val WiiNavy: Color @Composable get() = NimbusTheme.colors.wiiNavy
val WiiNavyMid: Color @Composable get() = NimbusTheme.colors.wiiNavyMid
val WiiNavyCard: Color @Composable get() = NimbusTheme.colors.wiiNavyCard
val WiiNavyBorder: Color @Composable get() = NimbusTheme.colors.wiiNavyBorder

// Text
val WiiTextPrimary: Color @Composable get() = NimbusTheme.colors.wiiTextPrimary
val WiiTextSecondary: Color @Composable get() = NimbusTheme.colors.wiiTextSecondary
val WiiTextLight: Color @Composable get() = NimbusTheme.colors.wiiTextLight
val WiiTextDim: Color @Composable get() = NimbusTheme.colors.wiiTextDim

// Status colours
val WiiGreen         = Color(0xFF4CAF50)
val WiiGold          = Color(0xFFFBC02D)
val WiiRed           = Color(0xFFE53935)

// Tech-kawaii accent palette (used sparingly — folder colors, badges)
val KawaiiPink       = Color(0xFFFF8FAB)   // Warm pink
val KawaiiMint       = Color(0xFF4DD9AC)   // Fresh mint green
val KawaiiLavender   = Color(0xFF9B87F5)   // Soft purple
val KawaiiPeach      = Color(0xFFFFAB76)   // Warm orange-peach
val KawaiiSky        = Color(0xFF74CCFF)   // Light sky accent

// Gradients (stored as start/end pairs for convenience)
val GradWiiBlue: List<Color> @Composable get() = listOf(WiiBlue, WiiBlueLight)
val GradNavy: List<Color> @Composable get() = listOf(WiiNavy, WiiNavyMid)
val GradGold         = listOf(Color(0xFFFFF9C4), Color(0xFFFBC02D))
val GradMint         = listOf(Color(0xFFB3F0E0), KawaiiMint)
val GradPink         = listOf(Color(0xFFFFDDE6), KawaiiPink)
val GradLavender     = listOf(Color(0xFFE8E0FF), KawaiiLavender)
val GradPeach        = listOf(Color(0xFFFFE8D0), KawaiiPeach)