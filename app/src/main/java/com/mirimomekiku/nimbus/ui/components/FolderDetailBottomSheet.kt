package com.mirimomekiku.nimbus.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.mirimomekiku.nimbus.data.local.CollectionFolderEntity
import com.mirimomekiku.nimbus.domain.model.GameApp
import com.mirimomekiku.nimbus.presentation.LauncherViewModel
import com.mirimomekiku.nimbus.ui.theme.TechnoSkyAccent
import com.mirimomekiku.nimbus.ui.theme.TechnoSlateText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderDetailBottomSheet(
    folder: CollectionFolderEntity,
    viewModel: LauncherViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val games by viewModel.games.collectAsState()
    val junctions by viewModel.folderJunctions.collectAsState()

    // Whitelist management mode
    var isManagingGames by remember { mutableStateOf(false) }

    val folderGames = remember(games, junctions, folder.folderId) {
        val pkgs = junctions.filter { it.folderId == folder.folderId }.map { it.packageName }.toSet()
        games.filter { pkgs.contains(it.packageName) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFFF5F7FA),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .background(Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = folder.folderName,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TechnoSlateText
                    )
                    Text(
                        text = if (isManagingGames) "Select games to include in this folder" else "${folderGames.size} Games inside this folder",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { isManagingGames = !isManagingGames },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isManagingGames) Color.Gray else TechnoSkyAccent
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isManagingGames) "Back" else "Manage Games", fontWeight = FontWeight.Bold)
                    }

                    if (!isManagingGames) {
                        Button(
                            onClick = {
                                viewModel.deleteCollection(folder.folderId)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD32F2F)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Delete Folder", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))

            if (isManagingGames) {
                // List of all installed games with checkbox
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(games) { game ->
                        val isChecked = junctions.any { it.folderId == folder.folderId && it.packageName == game.packageName }

                        GameItemContainer(
                            onExecuteLaunch = {
                                if (isChecked) {
                                    viewModel.removeGameFromCollection(folder.folderId, game.packageName)
                                } else {
                                    viewModel.addGameToCollection(folder.folderId, game.packageName)
                                }
                            }
                        ) { isFocused ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isFocused) Color.LightGray.copy(alpha = 0.2f) else Color.Transparent,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (isFocused) TechnoSkyAccent else Color.LightGray.copy(alpha = 0.3f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    bitmap = game.icon.toBitmap().asImageBitmap(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = game.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TechnoSlateText,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        if (checked) {
                                            viewModel.addGameToCollection(folder.folderId, game.packageName)
                                        } else {
                                            viewModel.removeGameFromCollection(folder.folderId, game.packageName)
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = TechnoSkyAccent)
                                )
                            }
                        }
                    }
                }
            } else {
                if (folderGames.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No games added yet. Click 'Manage Games' to add some!",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    // Grid or horizontal scroll of games in folder
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(folderGames) { game ->
                            GameItemContainer(
                                onExecuteLaunch = {
                                    viewModel.launchApp(context, game)
                                    onDismiss()
                                }
                            ) { isFocused ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (isFocused) Color.LightGray.copy(alpha = 0.2f) else Color.Transparent,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (isFocused) TechnoSkyAccent else Color.LightGray.copy(alpha = 0.3f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        bitmap = game.icon.toBitmap().asImageBitmap(),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = game.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TechnoSlateText
                                        )
                                        Text(
                                            text = game.packageName,
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
