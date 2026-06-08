package com.mirimomekiku.nimbus.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.mirimomekiku.nimbus.domain.model.GameApp
import com.mirimomekiku.nimbus.ui.theme.KawaiiLavender
import com.mirimomekiku.nimbus.ui.theme.KawaiiMint
import com.mirimomekiku.nimbus.ui.theme.KawaiiPeach
import com.mirimomekiku.nimbus.ui.theme.KawaiiPink
import com.mirimomekiku.nimbus.ui.theme.KawaiiSky
import com.mirimomekiku.nimbus.ui.theme.WiiBlue
import com.mirimomekiku.nimbus.ui.theme.WiiNavyMid
import com.mirimomekiku.nimbus.ui.theme.WiiTextLight

// Picks a kawaii gradient based on folder name hash for subtle variety
private fun folderGradient(name: String): Brush {
    val gradients = listOf(
        Brush.linearGradient(listOf(Color(0xFFE8F4FF), KawaiiSky)),
        Brush.linearGradient(listOf(Color(0xFFFFE8EE), KawaiiPink)),
        Brush.linearGradient(listOf(Color(0xFFE8FFF7), KawaiiMint)),
        Brush.linearGradient(listOf(Color(0xFFF0EAFF), KawaiiLavender)),
        Brush.linearGradient(listOf(Color(0xFFFFF3E8), KawaiiPeach))
    )
    return gradients[Math.abs(name.hashCode()) % gradients.size]
}

@Composable
fun FolderCard(
    folderName: String,
    folderGames: List<GameApp>,
    onFolderOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    GameItemContainer(
        onExecuteLaunch = onFolderOpen,
        modifier = modifier
    ) { isFocused ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(if (isFocused) 14.dp else 3.dp, RoundedCornerShape(20.dp))
                .background(folderGradient(folderName), RoundedCornerShape(20.dp))
                .border(
                    width = if (isFocused) 2.5.dp else 1.dp,
                    color = if (isFocused) WiiBlue else Color.White.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(20.dp)
                )
        ) {
            // Gloss layer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.45f)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.45f), Color.Transparent)
                        ),
                        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Mini 2×2 game icon grid
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color.White.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (folderGames.isEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Folder,
                            contentDescription = "Empty Folder",
                            tint = Color(0xFF1A2340).copy(alpha = 0.6f),
                            modifier = Modifier.size(32.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                FolderMiniIcon(folderGames.getOrNull(0))
                                FolderMiniIcon(folderGames.getOrNull(1))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                FolderMiniIcon(folderGames.getOrNull(2))
                                FolderMiniIcon(folderGames.getOrNull(3))
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = folderName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1A2340),
                        maxLines = 1
                    )
                    // Count badge
                    Box(
                        modifier = Modifier
                            .background(
                                if (isFocused) WiiBlue else WiiNavyMid.copy(alpha = 0.6f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${folderGames.size} games",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = WiiTextLight
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderMiniIcon(game: GameApp?) {
    Box(modifier = Modifier.size(22.dp)) {
        if (game != null) {
            Image(
                bitmap = game.icon.toBitmap().asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(4.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.25f), RoundedCornerShape(4.dp))
            )
        }
    }
}
