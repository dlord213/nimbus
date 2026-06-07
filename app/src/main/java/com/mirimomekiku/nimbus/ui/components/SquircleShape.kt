package com.mirimomekiku.nimbus.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.mirimomekiku.nimbus.core.data.model.IconShapeSetting

class SquircleShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path().apply {
            val w = size.width
            val h = size.height

            // Cubic bezier contour approximation for squircle shape
            moveTo(0f, h / 2f)
            cubicTo(0f, h * 0.05f, w * 0.05f, 0f, w / 2f, 0f)
            cubicTo(w * 0.95f, 0f, w, h * 0.05f, w, h / 2f)
            cubicTo(w, h * 0.95f, w * 0.95f, h, w / 2f, h)
            cubicTo(w * 0.05f, h, 0f, h * 0.95f, 0f, h / 2f)
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
fun getLauncherShape(setting: IconShapeSetting): Shape {
    return when (setting) {
        IconShapeSetting.ROUNDED -> RoundedCornerShape(16.dp)
        IconShapeSetting.SQUARE -> RoundedCornerShape(0.dp)
        IconShapeSetting.SQUIRCLE -> SquircleShape()
    }
}
