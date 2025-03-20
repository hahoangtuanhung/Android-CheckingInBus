package com.devapp.xgame.helper

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

object PlayerInstance {
    var player: ExoPlayer? = null
        private set

    fun initPlayer(context: Context) {
        player = ExoPlayer.Builder(context).build()
        player?.playWhenReady = true
    }

    fun play(url: String) {
        val uri = Uri.parse(url)
        val mediaItem = MediaItem.fromUri(uri)
        player?.setMediaItem(mediaItem)
        player?.prepare()
        player?.play()
    }

    var mediaItems = mutableListOf<MediaItem>()
    fun play(context: Context, url: String) {
        val uri = Uri.parse(url)
        val mediaItem = MediaItem.fromUri(uri)
//        mediaItems.add(mediaItem)
        val player = ExoPlayer.Builder(context).build()
        player.playWhenReady = true
//        player.setMediaItems(mediaItems)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.repeatMode = Player.REPEAT_MODE_ONE
        player.play()
    }

    fun pause() {
        player?.pause()
    }

    fun stop() {
        player?.stop()
    }

    fun getCurrentPosition(): Long? {
        return player?.currentPosition
    }

    fun seekNext(timeMs: Int) {
        player?.run {
            if (currentPosition + timeMs <= duration) {
                seekTo(currentPosition + timeMs)
            } else {
                seekTo(duration)
            }
        }
    }

    fun seekToTime(timeMs: Long) {
        player?.seekTo(timeMs)
    }

    fun getLoopState(): Boolean {
        return player?.repeatMode == Player.REPEAT_MODE_ONE
    }

    fun seekBack(timeMs: Int) {
        player?.run {
            if (currentPosition - timeMs > 0) {
                seekTo(currentPosition - timeMs)
            } else {
                seekTo(0)
            }
        }
    }

    fun setLoop(isLoop: Boolean) {
        player?.repeatMode = if (isLoop) {
            Player.REPEAT_MODE_ONE
        } else {
            Player.REPEAT_MODE_OFF
        }
    }

    fun releasePlayer() {
        player?.release()
    }
}