package com.mirimomekiku.nimbus.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import com.mirimomekiku.nimbus.ui.theme.TechnoPureWhite
import com.mirimomekiku.nimbus.ui.theme.TechnoShadow
import com.mirimomekiku.nimbus.ui.theme.TechnoSkyAccent
import com.mirimomekiku.nimbus.ui.theme.TechnoSlateText
import com.mirimomekiku.nimbus.ui.theme.TechnoWhiteShell

data class ImportableApp(
    val title: String,
    val packageName: String,
    val icon: Drawable,
    val isImported: Boolean
)

@Composable
fun AppImportDialog(
    installedApps: List<ImportableApp>,
    onToggleImport: (String, Boolean) -> Unit,
    onAddEmulatorShortcut: (title: String, romPath: String, targetPkg: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .fillMaxHeight(0.85f)
                .shadow(24.dp, shape = RoundedCornerShape(28.dp), ambientColor = TechnoShadow)
                .border(2.dp, TechnoPureWhite.copy(alpha = 0.8f), RoundedCornerShape(28.dp)),
            shape = RoundedCornerShape(28.dp),
            color = TechnoWhiteShell
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Import Configurations",
                            color = TechnoSlateText,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Whitelist system applications or map deep-linked ROM shortcuts",
                            color = TechnoSlateText.copy(alpha = 0.7f),
                            fontSize = 13.sp
                        )
                    }

                    // Done Button
                    GameItemContainer(
                        onExecuteLaunch = onDismiss,
                        onFocusGained = {}
                    ) { isFocused ->
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFocused) TechnoSkyAccent else TechnoPureWhite,
                                contentColor = if (isFocused) TechnoPureWhite else TechnoSlateText
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .border(
                                    width = 1.dp,
                                    color = if (isFocused) TechnoSkyAccent else TechnoSlateText.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .shadow(2.dp, RoundedCornerShape(14.dp))
                        ) {
                            Text("Close", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tab Row for switching modes
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = TechnoSkyAccent,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = TechnoSkyAccent
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Whitelist Apps", fontWeight = FontWeight.Bold, fontSize = 14.sp) },
                        selectedContentColor = TechnoSkyAccent,
                        unselectedContentColor = TechnoSlateText.copy(alpha = 0.6f)
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Create ROM Shortcut", fontWeight = FontWeight.Bold, fontSize = 14.sp) },
                        selectedContentColor = TechnoSkyAccent,
                        unselectedContentColor = TechnoSlateText.copy(alpha = 0.6f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Tab Content
                if (selectedTab == 0) {
                    AppWhitelistTab(
                        installedApps = installedApps,
                        onToggleImport = onToggleImport
                    )
                } else {
                    RomShortcutTab(
                        onAddEmulatorShortcut = { title, rom, pkg ->
                            onAddEmulatorShortcut(title, rom, pkg)
                            selectedTab = 0
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AppWhitelistTab(
    installedApps: List<ImportableApp>,
    onToggleImport: (String, Boolean) -> Unit
) {
    if (installedApps.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No installed apps found", color = TechnoSlateText, fontSize = 16.sp)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(installedApps, key = { it.packageName }) { app ->
                GameItemContainer(
                    modifier = Modifier.fillMaxWidth(),
                    onExecuteLaunch = {
                        onToggleImport(app.packageName, !app.isImported)
                    },
                    onFocusGained = {}
                ) { isFocused ->
                    val cardBg = if (isFocused) TechnoPureWhite else TechnoPureWhite.copy(alpha = 0.6f)
                    val borderStroke = if (isFocused) {
                        Modifier.border(2.dp, TechnoSkyAccent, RoundedCornerShape(16.dp))
                    } else {
                        Modifier.border(1.dp, TechnoPureWhite, RoundedCornerShape(16.dp))
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(borderStroke)
                            .shadow(if (isFocused) 6.dp else 1.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val bitmap = remember(app.icon) { app.icon.toBitmap().asImageBitmap() }
                            Image(
                                bitmap = bitmap,
                                contentDescription = app.title,
                                modifier = Modifier.size(40.dp)
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.title,
                                    color = TechnoSlateText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = app.packageName,
                                    color = TechnoSlateText.copy(alpha = 0.5f),
                                    fontSize = 12.sp
                                )
                            }

                            Checkbox(
                                checked = app.isImported,
                                onCheckedChange = { checked ->
                                    onToggleImport(app.packageName, checked)
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = TechnoSkyAccent,
                                    checkmarkColor = TechnoPureWhite
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RomShortcutTab(
    onAddEmulatorShortcut: (title: String, romPath: String, targetPkg: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var romPath by remember { mutableStateOf("") }
    var targetPkg by remember { mutableStateOf("") }

    val isFormValid = title.isNotEmpty() && romPath.isNotEmpty() && targetPkg.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TechnoPureWhite.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Game Title") },
            placeholder = { Text("e.g. Super Mario World") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TechnoSkyAccent,
                focusedLabelColor = TechnoSkyAccent,
                cursorColor = TechnoSkyAccent
            )
        )

        OutlinedTextField(
            value = romPath,
            onValueChange = { romPath = it },
            label = { Text("ROM File Path") },
            placeholder = { Text("e.g. /storage/emulated/0/Roms/snes/smw.sfc") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TechnoSkyAccent,
                focusedLabelColor = TechnoSkyAccent,
                cursorColor = TechnoSkyAccent
            )
        )

        OutlinedTextField(
            value = targetPkg,
            onValueChange = { targetPkg = it },
            label = { Text("Target Emulator Package Name") },
            placeholder = { Text("e.g. com.snes9xex.snes9x") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TechnoSkyAccent,
                focusedLabelColor = TechnoSkyAccent,
                cursorColor = TechnoSkyAccent
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        GameItemContainer(
            modifier = Modifier.align(Alignment.End),
            onExecuteLaunch = {
                if (isFormValid) {
                    onAddEmulatorShortcut(title, romPath, targetPkg)
                }
            },
            onFocusGained = {}
        ) { isFocused ->
            Button(
                onClick = {
                    if (isFormValid) {
                        onAddEmulatorShortcut(title, romPath, targetPkg)
                    }
                },
                enabled = isFormValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFocused) TechnoSkyAccent else TechnoPureWhite,
                    contentColor = if (isFocused) TechnoPureWhite else TechnoSlateText,
                    disabledContainerColor = TechnoPureWhite.copy(alpha = 0.3f),
                    disabledContentColor = TechnoSlateText.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .border(
                        width = 1.dp,
                        color = if (isFocused) TechnoSkyAccent else TechnoSlateText.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .shadow(if (isFocused) 6.dp else 1.dp, RoundedCornerShape(14.dp))
            ) {
                Text("Create ROM Shortcut", fontWeight = FontWeight.Bold)
            }
        }
    }
}
