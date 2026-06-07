package com.mirimomekiku.nimbus.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.foundation.background

/**
 * Applies a Frutiger Aero / Wii U glossy plastic surface effect.
 * Draws a frosted top-band highlight and a soft bottom reflection
 * over the [backgroundBrush] to simulate a glossy plastic finish.
 */
fun Modifier.glossyPlasticEffect(
    backgroundBrush: Brush,
    shape: Shape
): Modifier = this
    .background(backgroundBrush, shape)
    .drawBehind {
        // Top gloss band — wide white sheen covering top ~40%
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.52f),
                    Color.White.copy(alpha = 0.18f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = size.height * 0.42f
            )
        )
        // Bottom reflection — soft narrow band at bottom edge
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.10f),
                    Color.White.copy(alpha = 0.22f)
                ),
                startY = size.height * 0.80f,
                endY = size.height
            )
        )
        // Central specular shimmer (subtle diagonal)
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                start = Offset(0f, size.height * 0.3f),
                end = Offset(size.width, size.height * 0.7f)
            )
        )
    }
