package com.mirimomekiku.nimbus.ui.components

import android.view.KeyEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun <T> WiiUBottomSheet(
    sheetTitle: String,
    itemsList: List<T>,
    itemLabel: (T) -> String,
    onItemClick: (T) -> Unit,
    onCloseSheet: () -> Unit
) {
    // Animate in when composed
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { isVisible = true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .onKeyEvent {
                if (it.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_BACK) {
                    onCloseSheet()
                    true
                } else false
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = isVisible,
            enter = slideInVertically(
                initialOffsetY = { fullHeight -> fullHeight },
                animationSpec = tween(durationMillis = 320)
            ),
            exit = slideOutVertically(
                targetOffsetY = { fullHeight -> fullHeight },
                animationSpec = tween(durationMillis = 220)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFFF0F8FF), Color.White)
                        )
                    )
                    .border(
                        width = 2.dp,
                        brush = Brush.horizontalGradient(
                            listOf(Color(0xFF00ADEF), Color(0xFF00E5FF))
                        ),
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                    )
                    .padding(28.dp)
            ) {
                // Handle bar
                Box(
                    modifier = Modifier
                        .width(48.dp)
                        .height(4.dp)
                        .background(Color(0xFFCFD8DC), RoundedCornerShape(2.dp))
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Title row with colored left accent
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(22.dp)
                            .background(Color(0xFF00ADEF), RoundedCornerShape(2.dp))
                    )
                    Text(
                        text = sheetTitle,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1A2340)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsList.forEach { targetOption ->
                        GameItemContainer(
                            modifier = Modifier.weight(1f),
                            onExecuteLaunch = { onItemClick(targetOption) }
                        ) { isFocused ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isFocused)
                                            Brush.verticalGradient(listOf(Color(0xFFE3F2FD), Color(0xFFBBDEFB)))
                                        else
                                            Brush.verticalGradient(listOf(Color.White, Color(0xFFF5F8FA))),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .border(
                                        width = if (isFocused) 2.dp else 1.dp,
                                        color = if (isFocused) Color(0xFF00ADEF) else Color(0xFFDDE3EA),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .padding(vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = itemLabel(targetOption),
                                    color = if (isFocused) Color(0xFF0076B5) else Color(0xFF2C3E50),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                GameItemContainer(
                    onExecuteLaunch = onCloseSheet,
                    modifier = Modifier.align(Alignment.End)
                ) { isFocused ->
                    Box(
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (isFocused) Color(0xFF00ADEF) else Color(0xFFCFD8DC),
                                RoundedCornerShape(10.dp)
                            )
                            .background(
                                if (isFocused) Color(0xFFE3F2FD) else Color(0xFFF5F7FA),
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Cancel",
                            color = if (isFocused) Color(0xFF0076B5) else Color(0xFF607D8B),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
