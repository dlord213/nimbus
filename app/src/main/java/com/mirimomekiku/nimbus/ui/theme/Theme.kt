package com.mirimomekiku.nimbus.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.mirimomekiku.nimbus.core.data.model.ColorPackSetting

data class NimbusColorPalette(
    val wiiBlue: Color,
    val wiiBlueLight: Color,
    val wiiBlueDeep: Color,
    val wiiBlueGlow: Color,
    val wiiPanelLight: Color,
    val wiiShellLight: Color,
    val wiiCardLight: Color,
    val wiiCardBorder: Color,
    val wiiNavy: Color,
    val wiiNavyMid: Color,
    val wiiNavyCard: Color,
    val wiiNavyBorder: Color,
    val wiiTextPrimary: Color,
    val wiiTextSecondary: Color,
    val wiiTextLight: Color,
    val wiiTextDim: Color,
    val technoWhiteShell: Color,
    val technoPureWhite: Color,
    val technoSlateText: Color,
    val technoSkyAccent: Color,
    val technoShadow: Color
)

val TechnoZenWhitePalette = NimbusColorPalette(
    wiiBlue = Color(0xFF00ADEF),
    wiiBlueLight = Color(0xFF4DD2FF),
    wiiBlueDeep = Color(0xFF0076B5),
    wiiBlueGlow = Color(0x3300ADEF),
    wiiPanelLight = Color(0xFFF5F8FC),
    wiiShellLight = Color(0xFFEEF2F7),
    wiiCardLight = Color(0xFFFFFFFF),
    wiiCardBorder = Color(0xFFDDE3EA),
    wiiNavy = Color(0xFF001A3D),
    wiiNavyMid = Color(0xFF002D5C),
    wiiNavyCard = Color(0xFF0A2447),
    wiiNavyBorder = Color(0xFF1A3A6B),
    wiiTextPrimary = Color(0xFF1A2340),
    wiiTextSecondary = Color(0xFF78909C),
    wiiTextLight = Color(0xFFFFFFFF),
    wiiTextDim = Color(0xFFB0BEC5),
    technoWhiteShell = Color(0xFFF3F4F7),
    technoPureWhite = Color(0xFFFFFFFF),
    technoSlateText = Color(0xFF2C3E50),
    technoSkyAccent = Color(0xFF00ADEF),
    technoShadow = Color(0x1F000000)
)

val AeroTurquoisePalette = NimbusColorPalette(
    wiiBlue = Color(0xFF00B7C3),
    wiiBlueLight = Color(0xFF00E5FF),
    wiiBlueDeep = Color(0xFF00838F),
    wiiBlueGlow = Color(0x3300B7C3),
    wiiPanelLight = Color(0xFFE0F2F1),
    wiiShellLight = Color(0xFFB2DFDB),
    wiiCardLight = Color(0xFFFFFFFF),
    wiiCardBorder = Color(0xFF80CBC4),
    wiiNavy = Color(0xFF00302F),
    wiiNavyMid = Color(0xFF004D40),
    wiiNavyCard = Color(0xFF003730),
    wiiNavyBorder = Color(0xFF005B50),
    wiiTextPrimary = Color(0xFF004D40),
    wiiTextSecondary = Color(0xFF00796B),
    wiiTextLight = Color(0xFFFFFFFF),
    wiiTextDim = Color(0xFF80CBC4),
    technoWhiteShell = Color(0xFFB2DFDB),
    technoPureWhite = Color(0xFFFFFFFF),
    technoSlateText = Color(0xFF004D40),
    technoSkyAccent = Color(0xFF00B7C3),
    technoShadow = Color(0x1F000000)
)

val MidnightSlatePalette = NimbusColorPalette(
    wiiBlue = Color(0xFF29B6F6),
    wiiBlueLight = Color(0xFF81D4FA),
    wiiBlueDeep = Color(0xFF0288D1),
    wiiBlueGlow = Color(0x3329B6F6),
    wiiPanelLight = Color(0xFF151D2A),
    wiiShellLight = Color(0xFF0E131C),
    wiiCardLight = Color(0xFF1E293B),
    wiiCardBorder = Color(0xFF334155),
    wiiNavy = Color(0xFF0E131C),
    wiiNavyMid = Color(0xFF151D2A),
    wiiNavyCard = Color(0xFF1E293B),
    wiiNavyBorder = Color(0xFF334155),
    wiiTextPrimary = Color(0xFFF1F5F9),
    wiiTextSecondary = Color(0xFF94A3B8),
    wiiTextLight = Color(0xFFFFFFFF),
    wiiTextDim = Color(0xFF64748B),
    technoWhiteShell = Color(0xFF0E131C),
    technoPureWhite = Color(0xFF1E293B),
    technoSlateText = Color(0xFFF1F5F9),
    technoSkyAccent = Color(0xFF29B6F6),
    technoShadow = Color(0x3D000000)
)

val LocalNimbusColors = staticCompositionLocalOf { TechnoZenWhitePalette }

object NimbusTheme {
    val colors: NimbusColorPalette
        @Composable
        get() = LocalNimbusColors.current
}

@Composable
fun NimbusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorPack: ColorPackSetting = ColorPackSetting.TECHNO_ZEN,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val activePalette = when {
        darkTheme || colorPack == ColorPackSetting.MIDNIGHT_SLATE -> MidnightSlatePalette
        colorPack == ColorPackSetting.AERO_TURQUOISE -> AeroTurquoisePalette
        else -> TechnoZenWhitePalette
    }

    val colorScheme = when {
        darkTheme || colorPack == ColorPackSetting.MIDNIGHT_SLATE -> darkColorScheme(
            primary = activePalette.wiiBlue,
            secondary = activePalette.wiiBlueLight,
            background = activePalette.wiiNavy,
            surface = activePalette.wiiNavyCard
        )
        else -> lightColorScheme(
            primary = activePalette.wiiBlue,
            secondary = activePalette.wiiBlueLight,
            background = activePalette.wiiPanelLight,
            surface = activePalette.wiiCardLight
        )
    }

    CompositionLocalProvider(
        LocalNimbusColors provides activePalette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}