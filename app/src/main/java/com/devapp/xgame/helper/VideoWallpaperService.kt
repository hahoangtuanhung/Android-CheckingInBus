package com.devapp.xgame.helper


import android.content.Context
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

class VideoWallpaperService : WallpaperService() {

    companion object {
        var videoPath: String? = null
    }

    override fun onCreateEngine(): Engine {
        return VideoEngine(this)
    }

    private inner class VideoEngine(private val context: Context) : Engine() {
        private var exoPlayer: ExoPlayer? = null

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            try {
                exoPlayer = ExoPlayer.Builder(context).build().apply {
                    videoPath?.let {
                        val mediaItem = MediaItem.fromUri(it)
                        setMediaItem(mediaItem)
                    }
                    setVideoSurface(holder.surface)
                    repeatMode = ExoPlayer.REPEAT_MODE_ALL
                    volume = 0f
                    prepare()
                    play()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        override fun onDestroy() {
            super.onDestroy()
            exoPlayer?.release()
            exoPlayer = null
        }
    }
}
