package com.devapp.xgame.helper

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

object FileHelper {
    private const val FILENAME_FORMAT = "yyyy-MM-dd-HH-mm-ss-SSS"

    fun Context.createTempFileWithExtension(
        folder: String,
        extension: String,
        id: String? = null
    ): File? {
        return try {
            val fileDir = File(this.getExternalFilesDir(null), folder)
            if (!fileDir.exists()) {
                fileDir.mkdir()
            }
            val name = if (id == null) {
                SimpleDateFormat(FILENAME_FORMAT, Locale.US)
                    .format(System.currentTimeMillis())
            } else {
                "${id}_${extension}_${
                    SimpleDateFormat(FILENAME_FORMAT, Locale.US)
                        .format(System.currentTimeMillis())
                }"
            }
            fileDir.let { dir -> File.createTempFile(name, ".${extension}", dir) } ?: null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun deleteAllFilesInDirectory(directoryPath: String) {
        try {
            val directory = File(directoryPath)
            if (directory.isDirectory) {
                val files = directory.listFiles()
                if (files != null) {
                    for (file in files) {
                        if (file.isFile) {
                            file.delete()
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getAllFileFromFolder(directoryPath: String): List<File> {
        val rs = arrayListOf<File>()
        try {
            val directory = File(directoryPath)
            if (directory.isDirectory) {
                val files = directory.listFiles()
                if (files != null) {
                    for (file in files) {
                        if (file.isFile) {
                            rs.add(file)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return rs
    }
}