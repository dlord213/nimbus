package com.mirimomekiku.nimbus.ui.theme

import androidx.compose.ui.graphics.Color

// ─── Legacy tokens (kept for build compatibility) ───────────────────────────
val Purple80         = Color(0xFFD0BCFF)
val PurpleGrey80     = Color(0xFFCCC2DC)
val Pink80           = Color(0xFFEFB8C8)
val Purple40         = Color(0xFF6650a4)
val PurpleGrey40     = Color(0xFF625b71)
val Pink40           = Color(0xFF7D5260)
val TechnoWhiteShell = Color(0xFFF3F4F7)
val TechnoPureWhite  = Color(0xFFFFFFFF)
val TechnoSlateText  = Color(0xFF2C3E50)
val TechnoSkyAccent  = Color(0xFF00A2FF)
val TechnoShadow     = Color(0x1F000000)

// ─── Wii U / Frutiger Aero palette ─────────────────────────────────────────

// Blues
val WiiBlue          = Color(0xFF00ADEF)   // Primary interactive — Wii U signature blue
val WiiBlueLight     = Color(0xFF4DD2FF)   // Highlight / hover shimmer
val WiiBlueDeep      = Color(0xFF0076B5)   // Pressed / active states
val WiiBlueGlow      = Color(0x3300ADEF)   // Focus ring glow (translucent)

// Backgrounds — Light mode (Wii U)
val WiiPanelLight    = Color(0xFFF5F8FC)   // Main content area
val WiiShellLight    = Color(0xFFEEF2F7)   // Outer shell / screen edge
val WiiCardLight     = Color(0xFFFFFFFF)   // Card / tile surfaces
val WiiCardBorder    = Color(0xFFDDE3EA)   // Card divider / border

// Backgrounds — Dark mode (GamePad)
val WiiNavy          = Color(0xFF001A3D)   // GamePad deep background
val WiiNavyMid       = Color(0xFF002D5C)   // Sidebar panels
val WiiNavyCard      = Color(0xFF0A2447)   // Dark card surface
val WiiNavyBorder    = Color(0xFF1A3A6B)   // Dark border

// Text
val WiiTextPrimary   = Color(0xFF1A2340)   // Headlines on light bg
val WiiTextSecondary = Color(0xFF78909C)   // Subtitles / captions on light bg
val WiiTextLight     = Color(0xFFFFFFFF)   // Text on dark panels
val WiiTextDim       = Color(0xFFB0BEC5)   // Muted text on dark panels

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
val GradWiiBlue      = listOf(WiiBlue, WiiBlueLight)
val GradNavy         = listOf(WiiNavy, WiiNavyMid)
val GradGold         = listOf(Color(0xFFFFF9C4), Color(0xFFFBC02D))
val GradMint         = listOf(Color(0xFFB3F0E0), KawaiiMint)
val GradPink         = listOf(Color(0xFFFFDDE6), KawaiiPink)
val GradLavender     = listOf(Color(0xFFE8E0FF), KawaiiLavender)
val GradPeach        = listOf(Color(0xFFFFE8D0), KawaiiPeach)