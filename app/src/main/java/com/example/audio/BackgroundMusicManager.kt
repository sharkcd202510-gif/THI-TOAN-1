package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.R

class BackgroundMusicManager(context: Context) {

    private val appContext = context.applicationContext
    private var mediaPlayer: MediaPlayer? = null
    private var isPreparing: Boolean = false
    private var isPrepared: Boolean = false
    private var isMuted: Boolean = false
    private var isInForeground: Boolean = false
    private var isReleased: Boolean = false

    fun setMuted(muted: Boolean) {
        isMuted = muted
        if (isMuted) {
            pauseInternal()
        } else if (isInForeground) {
            playInternal()
        }
    }

    fun onForeground() {
        isInForeground = true
        if (!isMuted) {
            playInternal()
        }
    }

    fun onBackground() {
        isInForeground = false
        pauseInternal()
    }

    fun release() {
        isReleased = true
        isPreparing = false
        isPrepared = false
        runCatching {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.stop()
            }
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    private fun prepareAsyncIfNeeded() {
        if (isReleased || isPrepared || isPreparing) return
        isPreparing = true
        runCatching {
            val player = MediaPlayer()
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            val afd = appContext.resources.openRawResourceFd(R.raw.hoc_toan)
            player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            player.isLooping = true
            player.setVolume(0.24f, 0.24f)
            player.setOnPreparedListener { readyPlayer ->
                isPreparing = false
                if (isReleased) {
                    runCatching { readyPlayer.release() }
                    return@setOnPreparedListener
                }
                isPrepared = true
                if (isInForeground && !isMuted) {
                    runCatching {
                        if (!readyPlayer.isPlaying) readyPlayer.start()
                    }
                }
            }
            player.setOnErrorListener { failedPlayer, _, _ ->
                isPreparing = false
                isPrepared = false
                runCatching { failedPlayer.release() }
                if (mediaPlayer === failedPlayer) {
                    mediaPlayer = null
                }
                true
            }
            mediaPlayer = player
            player.prepareAsync()
        }.onFailure {
            isPreparing = false
            isPrepared = false
        }
    }

    private fun playInternal() {
        if (isReleased || isMuted || !isInForeground) return
        if (!isPrepared) {
            prepareAsyncIfNeeded()
            return
        }
        val player = mediaPlayer ?: return
        runCatching {
            if (!player.isPlaying) {
                player.start()
            }
        }
    }

    private fun pauseInternal() {
        if (!isPrepared) return
        val player = mediaPlayer ?: return
        runCatching {
            if (player.isPlaying) {
                player.pause()
            }
        }
    }
}
