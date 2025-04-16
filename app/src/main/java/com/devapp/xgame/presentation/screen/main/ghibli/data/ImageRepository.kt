package com.devapp.xgame.presentation.screen.main.ghibli.data

import android.content.Context
import android.graphics.Bitmap
import android.os.Environment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class ImageRepository(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val appContext = context.applicationContext

    suspend fun saveImage(bitmap: Bitmap): String? {
        return withContext(Dispatchers.IO) {
            try {
                val fileName = "ghibli_${System.currentTimeMillis()}.png"
                val file = File(
                    appContext.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                    fileName
                )

                val outputStream = FileOutputStream(file)
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                outputStream.flush()
                outputStream.close()

                // Save path to Room DB
                val entity = ImageEntity(
                    filePath = file.absolutePath,
                    timestamp = System.currentTimeMillis()
                )
                db.imageDao().insert(entity)

                return@withContext file.absolutePath
            } catch (e: Exception) {
                e.printStackTrace()
                return@withContext null
            }
        }
    }
}
