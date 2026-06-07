package com.mirimomekiku.nimbus.presentation.manager

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.mirimomekiku.nimbus.data.local.ImportedGameEntity
import com.mirimomekiku.nimbus.domain.model.GameApp

fun launchGameIntent(context: Context, game: ImportedGameEntity) {
    try {
        if (game.isEmulatorShortcut && !game.romFilePath.isNullOrEmpty()) {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setClassName(game.targetEmulatorPackage!!, game.packageName)
                data = Uri.parse(game.romFilePath)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                // Explicitly add common emulator launcher extras
                putExtra("rom", game.romFilePath)
            }
            context.startActivity(intent)
        } else {
            val launchIntent =
                context.packageManager.getLaunchIntentForPackage(game.packageName)
            if (launchIntent != null) {
                context.startActivity(launchIntent)
            } else {
                Toast.makeText(context, "Execution target structurally missing", Toast.LENGTH_SHORT).show()
            }
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Target emulation sandbox missing", Toast.LENGTH_SHORT).show()
    }
}

fun launchGame(context: Context, game: GameApp) {
    try {
        if (game.isEmulatorShortcut && !game.romFilePath.isNullOrEmpty()) {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setClassName(game.targetEmulatorPackage!!, game.packageName)
                data = Uri.parse(game.romFilePath)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                // Explicitly add common emulator launcher extras
                putExtra("rom", game.romFilePath)
            }
            context.startActivity(intent)
        } else {
            val launchIntent =
                context.packageManager.getLaunchIntentForPackage(game.packageName)
            if (launchIntent != null) {
                context.startActivity(launchIntent)
            } else {
                Toast.makeText(context, "Execution target structurally missing", Toast.LENGTH_SHORT).show()
            }
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Target emulation sandbox missing", Toast.LENGTH_SHORT).show()
    }
}
