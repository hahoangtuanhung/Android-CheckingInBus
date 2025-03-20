package com.devapp.xgame.helper

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.devapp.xgame.BuildConfig
import java.io.File

class ShareHelper(private val context: Context) {

    fun shareFile(file: File) {
        val videoUri = FileProvider.getUriForFile(
            context,
            BuildConfig.CONTENT_PROVIDER_AUTHORITY,
            file
        )

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, videoUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(
            Intent.createChooser(shareIntent, "Share file using")
        )
    }
}

