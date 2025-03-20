package com.devapp.xgame.presentation.screen.main.sprankemerge

import android.annotation.SuppressLint
import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Surface
import android.view.TextureView
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.FragmentSprankeMergeResultBinding
import com.devapp.xgame.helper.VideoWallpaperService
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.utils.iaa.utils.Placement
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import java.io.File

class SprankeMergeResultFragment :
    BaseFragment<FragmentSprankeMergeResultBinding>(FragmentSprankeMergeResultBinding::inflate) {
    private var player: ExoPlayer? = null
    private var isDestroyView = false
    private var isFullScreen = false
    private var originVideoWidth = 0
    private var originVideoHeight = 0
    private val wallpaperLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            binding.btnSetWallpaper.isEnabled = true
            if (result.resultCode == Activity.RESULT_OK) {
                activity?.let {
                    Toast.makeText(it, "Success", Toast.LENGTH_SHORT).show()
                }
            }
            PreferenceHelper.getInstance()
                .setValue("${Placement.ADS_SPACE_HOME.txt}_show_time", 0L)
            (activity as? MainActivity)?.showNativeAd()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = context?.let { ExoPlayer.Builder(it).build() }
        player?.playWhenReady = true
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun FragmentSprankeMergeResultBinding.initView() {
        (activity as? MainActivity)?.showNativeAd()
        isDestroyView = false
        isFullScreen = false
        btnSetWallpaper.isEnabled = true
        cardVideo.post {
            originVideoWidth = cardVideo.width
            originVideoHeight = cardVideo.height
            cardVideo.setOnTouchListener { _, _ ->
                return@setOnTouchListener true
            }
        }
        videoView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(
                surfaceTexture: android.graphics.SurfaceTexture, width: Int, height: Int
            ) {
                val surface = Surface(surfaceTexture)
                player?.setVideoSurface(surface)

                context?.let { context ->
                    val file =
                        File(
                            "${context.getExternalFilesDir(null)}/${Constants.FOLDER_VIDEO_SPRANKE_MERGE}",
                            "${mainViewModel.urlSprankeMerge}.${Constants.MP4_EXTENSION}"
                        )
                    val url = if (file.exists()) {
                        file.absolutePath
                    } else {
                        "https://dataresources.online/upload/project/AndroidSpanky/${mainViewModel.urlSprankeMerge}.mp4"
                    }
                    play(url)
                }
            }

            override fun onSurfaceTextureSizeChanged(
                surfaceTexture: android.graphics.SurfaceTexture, width: Int, height: Int
            ) {

            }

            override fun onSurfaceTextureDestroyed(surfaceTexture: android.graphics.SurfaceTexture): Boolean {
                return true
            }

            override fun onSurfaceTextureUpdated(surfaceTexture: android.graphics.SurfaceTexture) {
            }
        }

    }

    override fun FragmentSprankeMergeResultBinding.initListener() {
        imgHome.setSingleClick {
            player?.release()
            navigateTo(R.id.homeFakeCallFragment)
        }

        btnSetWallpaper.setSingleClick {
            btnSetWallpaper.isEnabled = false
            context?.let { context ->
                val file =
                    File(
                        "${context.getExternalFilesDir(null)}/${Constants.FOLDER_VIDEO_SPRANKE_MERGE}",
                        "${mainViewModel.urlSprankeMerge}.${Constants.MP4_EXTENSION}"
                    )
                val url = if (file.exists()) {
                    file.absolutePath
                } else {
                    return@let
                }
                setVideoWallpaper(context, url)
            }
        }

        btnCreateMore.setSingleClick {
            onBack()
        }

        btnZoom.setSingleClick {
            toggleFullScreen()
        }
    }

    private fun setVideoWallpaper(context: Context, videoUrl: String) {
        try {
            resetWallpaper(context)
            VideoWallpaperService.videoPath = videoUrl
            val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(context, VideoWallpaperService::class.java)
                )
            }
            wallpaperLauncher.launch(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun resetWallpaper(context: Context) {
        val wallpaperManager = WallpaperManager.getInstance(context)
        wallpaperManager.clear()
    }

    private fun toggleFullScreen() {
        try {
            val params = binding.cardVideo.layoutParams as ViewGroup.LayoutParams
            if (isFullScreen) {
                params.width = originVideoWidth
                params.height = originVideoHeight
                binding.btnZoom.setImageResource(R.drawable.ic_zoom_in)
            } else {
                params.width = ViewGroup.LayoutParams.MATCH_PARENT
                params.height = ViewGroup.LayoutParams.MATCH_PARENT
                binding.btnZoom.setImageResource(R.drawable.ic_zoom_out)
            }
            binding.cardVideo.layoutParams = params
            isFullScreen = !isFullScreen
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun initObserver() {

    }

    private fun play(url: String) {
        try {
            val uri = Uri.parse(url)
            val mediaItem = MediaItem.fromUri(uri)
            player?.setMediaItem(mediaItem)
            player?.prepare()
            player?.play()
            player?.repeatMode = Player.REPEAT_MODE_ONE
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onPause() {
        player?.pause()
        super.onPause()
    }

    override fun onBack() {
        player?.release()
        super.onBack()
    }

    override fun onResume() {
        super.onResume()
        player?.play()
        logEvent(Constants.Event.SPRANKE_MERGE_RESULT_SCREEN)
    }

    override fun onDestroyView() {
        isDestroyView = true
        player?.release()
        super.onDestroyView()
    }

}
