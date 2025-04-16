package com.devapp.xgame.presentation.screen.main.ghibli

import android.content.Context
import android.net.Uri
import android.util.Base64
import java.io.File

object FileUtils {

    fun uriToFile(context: Context, uri: Uri): File {
        val inputStream = context.contentResolver.openInputStream(uri)!!
        val file = File(context.cacheDir, "temp_image.jpg")
        file.outputStream().use { inputStream.copyTo(it) }
        return file
    }

    fun encodeImageToBase64(context: Context, uri: Uri): String {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return ""
        val bytes = inputStream.readBytes()
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
}
