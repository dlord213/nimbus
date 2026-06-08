package com.mirimomekiku.nimbus.ui.components

import android.view.KeyEvent
import android.view.SoundEffectConstants
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalView

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GameItemContainer(
    modifier: Modifier = Modifier,
    onExecuteLaunch: () -> Unit,
    onFocusGained: () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    onKeyEvent: ((androidx.compose.ui.input.key.KeyEvent) -> Boolean)? = null,
    content: @Composable (Boolean) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val scope = rememberCoroutineScope()
    val flashAlpha = remember { Animatable(0f) }

    val triggerClick = {
        scope.launch {
            flashAlpha.snapTo(0.75f)
            flashAlpha.animateTo(0f, animationSpec = tween(220))
        }
        onExecuteLaunch()
    }

    // Play a soft focus transition sound
    LaunchedEffect(isFocused) {
        if (isFocused) {
            view.playSoundEffect(SoundEffectConstants.NAVIGATION_RIGHT)
        }
    }

    Box(
        modifier = modifier
            .onFocusChanged { focusState ->
                isFocused = focusState.isFocused
                if (focusState.isFocused) {
                    onFocusGained()
                }
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    view.playSoundEffect(SoundEffectConstants.CLICK)
                    triggerClick()
                },
                onLongClick = onLongClick
            )
            .focusable()
            .onKeyEvent { keyEvent ->
                if (onKeyEvent != null && onKeyEvent(keyEvent)) {
                    true
                } else if (keyEvent.type == KeyEventType.KeyDown &&
                    (keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_BUTTON_A
                            || keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_ENTER)
                ) {
                    view.playSoundEffect(SoundEffectConstants.CLICK)
                    triggerClick()
                    true
                } else if (keyEvent.type == KeyEventType.KeyDown &&
                    (keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_BUTTON_Y
                            || keyEvent.nativeKeyEvent.keyCode == KeyEvent.KEYCODE_Y)
                ) {
                    if (onLongClick != null) {
                        view.playSoundEffect(SoundEffectConstants.CLICK)
                        onLongClick()
                        true
                    } else {
                        false
                    }
                } else {
                    false
                }
            },
        contentAlignment = Alignment.Center
    ) {
        content(isFocused)

        if (flashAlpha.value > 0f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        color = Color.White.copy(alpha = flashAlpha.value),
                        shape = RoundedCornerShape(16.dp)
                    )
            )
        }
    }
}
