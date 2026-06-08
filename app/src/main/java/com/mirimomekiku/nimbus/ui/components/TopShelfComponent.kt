package com.mirimomekiku.nimbus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mirimomekiku.nimbus.core.data.model.LauncherSettings
import com.mirimomekiku.nimbus.domain.model.GameApp
import com.mirimomekiku.nimbus.presentation.LauncherViewModel
import com.mirimomekiku.nimbus.ui.screens.GameCard
import com.mirimomekiku.nimbus.ui.theme.WiiBlue
import com.mirimomekiku.nimbus.ui.theme.WiiNavyMid
import com.mirimomekiku.nimbus.ui.theme.WiiTextLight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.AccessTime

@Composable
fun TopShelfComponent(
    viewModel: LauncherViewModel,
    settings: LauncherSettings,
    onGameClick: (GameApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val favoriteGames by viewModel.favoriteGames.collectAsState()
    val recentGames   by viewModel.recentGames.collectAsState()

    if (favoriteGames.isEmpty() && recentGames.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (favoriteGames.isNotEmpty()) {
            ShelfRow(
                label = "Favorites",
                icon = Icons.Rounded.Star,
                accentColor = WiiBlue,
                games = favoriteGames,
                settings = settings,
                viewModel = viewModel,
                onGameClick = onGameClick
            )
        }
        if (recentGames.isNotEmpty()) {
            ShelfRow(
                label = "Recently Played",
                icon = Icons.Rounded.AccessTime,
                accentColor = Color(0xFF9B87F5),
                games = recentGames,
                settings = settings,
                viewModel = viewModel,
                onGameClick = onGameClick
            )
        }
    }
}

@Composable
private fun ShelfRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    games: List<GameApp>,
    settings: LauncherSettings,
    viewModel: LauncherViewModel,
    onGameClick: (GameApp) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Navy pill section header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .shadow(2.dp, RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(listOf(WiiNavyMid, WiiNavyMid.copy(alpha = 0.85f))),
                        RoundedCornerShape(12.dp)
                    )
                    .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = label.uppercase(),
                        color = WiiTextLight,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            // Accent line extending to the right
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(accentColor.copy(alpha = 0.4f), Color.Transparent)
                        )
                    )
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 4.dp, horizontal = 2.dp)
        ) {
            items(games, key = { it.id }) { game ->
                GameCard(
                    game = game,
                    settings = settings,
                    viewModel = viewModel,
                    onClick = { onGameClick(game) },
                    onLongClick = { viewModel.toggleFavoriteGame(game.id) }
                )
            }
        }
    }
}

