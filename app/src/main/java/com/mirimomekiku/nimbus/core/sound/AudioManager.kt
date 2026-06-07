package com.mirimomekiku.nimbus.core.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.mirimomekiku.nimbus.R
import com.mirimomekiku.nimbus.core.data.model.LauncherSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private var mediaPlayer: MediaPlayer? = null
    private var hoverSoundId: Int = -1
    private var preferences: LauncherSettings? = null

    init {
        try {
            hoverSoundId = soundPool.load(context, R.raw.navigation_tick, 1)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun initialize(settings: LauncherSettings) {
        this.preferences = settings
        updateAudioState(settings)
    }

    fun updateAudioState(settings: LauncherSettings) {
        this.preferences = settings
        if (settings.audioEnabled) {
            startAmbientMusic()
        } else {
            stopAmbientMusic()
        }
    }

    private fun startAmbientMusic() {
        if (mediaPlayer == null) {
            try {
                mediaPlayer = MediaPlayer.create(context, R.raw.ambient_loop).apply {
                    isLooping = true
                    setVolume(0.4f, 0.4f)
                    start()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else if (!mediaPlayer!!.isPlaying) {
            try {
                mediaPlayer?.start()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun stopAmbientMusic() {
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun playHoverSound() {
        if (preferences?.audioEnabled == true && hoverSoundId != -1) {
            try {
                soundPool.play(hoverSoundId, 0.7f, 0.7f, 1, 0, 1.0f)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun release() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            mediaPlayer = null
        }
        try {
            soundPool.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
