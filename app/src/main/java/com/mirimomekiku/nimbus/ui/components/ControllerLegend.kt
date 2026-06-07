package com.mirimomekiku.nimbus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mirimomekiku.nimbus.core.data.model.ControllerLayoutSetting
import com.mirimomekiku.nimbus.ui.theme.WiiBlue

// ── Button colour data ──────────────────────────────────────────────────────
private data class ButtonStyle(
    val label: String,
    val badgeText: String,
    val badgeColor: Color
)

private fun acceptStyle(layout: ControllerLayoutSetting) = when (layout) {
    ControllerLayoutSetting.XBOX        -> ButtonStyle("Confirm", "A", Color(0xFF2E7D32))
    ControllerLayoutSetting.PLAYSTATION -> ButtonStyle("Select",  "✖", Color(0xFF1565C0))
    ControllerLayoutSetting.SWITCH      -> ButtonStyle("Select",  "A", Color(0xFFC62828))
}

private fun backStyle(layout: ControllerLayoutSetting) = when (layout) {
    ControllerLayoutSetting.XBOX        -> ButtonStyle("Back",   "B", Color(0xFFC62828))
    ControllerLayoutSetting.PLAYSTATION -> ButtonStyle("Return", "●", Color(0xFFC62828))
    ControllerLayoutSetting.SWITCH      -> ButtonStyle("Return", "B", Color(0xFF1565C0))
}

// ── Components ───────────────────────────────────────────────────────────────

@Composable
fun LegendTag(
    text: String,
    badgeColor: Color,
    badgeText: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .shadow(2.dp, RoundedCornerShape(20.dp))
            .background(
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.95f), Color(0xFFF0F4F8))
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Button badge circle
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(badgeColor, RoundedCornerShape(50)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = badgeText,
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Black
            )
        }
        Text(
            text = text,
            color = Color(0xFF2C3E50),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ControllerInputLegend(
    layout: ControllerLayoutSetting,
    modifier: Modifier = Modifier
) {
    val accept = acceptStyle(layout)
    val back   = backStyle(layout)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendTag(text = accept.label, badgeColor = accept.badgeColor, badgeText = accept.badgeText)
        LegendTag(text = back.label,   badgeColor = back.badgeColor,   badgeText = back.badgeText)
    }
}
