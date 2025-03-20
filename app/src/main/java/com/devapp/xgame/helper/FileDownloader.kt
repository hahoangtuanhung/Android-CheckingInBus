package com.devapp.xgame.helper

import android.annotation.SuppressLint
import android.content.Context
import com.devapp.xgame.model.FileDownload
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL

class FileDownloader(private val context: Context) {

    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    fun downloadFiles(
        directoryName: String,
        fileDownloads: List<FileDownload>,
        fileExtension: String,
        downloadOneFileSuccess: (Boolean) -> Unit
    ) {
        coroutineScope.launch {
            val downloadDir =
                File(context.getExternalFilesDir(null), directoryName)
            if (!downloadDir.exists()) {
                downloadDir.mkdir()
            }

            for (fileDownload in fileDownloads) {
                val fileName =
                    "${fileDownload.id}.${fileExtension}"
                val file = File(downloadDir, fileName)

                if (!file.exists()) {
                    val fileSize = getFileSize(fileDownload.url)
                    if (fileSize != null) {
                        if (getFreeSpaceInBytes() >= fileSize) {
                            try {
                                downloadAndSaveFile(fileDownload.url, file) {
                                    downloadOneFileSuccess.invoke(it)
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                                println("Failed to download file $fileName, skipping.")
                            }
                        } else {
                            println("Not enough space to download file $fileName")
                        }
                    } else {
                        println("Could not retrieve file size for file $fileName")
                    }
                } else {
                    println("File $fileName already exists, skipping download.")
                }
            }
        }
    }

    @SuppressLint("UsableSpace")
    private fun getFreeSpaceInBytes(): Long {
        val internalStorageDir = context.filesDir
        return internalStorageDir.usableSpace
    }

    private fun getFileSize(fileUrl: String): Long? {
        return try {
            val url = URL(fileUrl)
            val connection = url.openConnection() as HttpURLConnection?
            connection?.requestMethod = "HEAD"
            val contentLength = connection?.contentLength?.toLong()
            connection?.disconnect()
            contentLength
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private suspend fun downloadAndSaveFile(fileUrl: String, file: File, cb: (Boolean) -> Unit) {
        withContext(Dispatchers.IO) {
            var inputStream: InputStream? = null
            var outputStream: OutputStream? = null
            var connection: HttpURLConnection? = null

            try {
                val url = URL(fileUrl)
                connection = url.openConnection() as HttpURLConnection?
                connection?.connect()

                if (connection?.responseCode != HttpURLConnection.HTTP_OK) {
                    return@withContext
                }
                inputStream = connection.inputStream
                outputStream = FileOutputStream(file)
                val buffer = ByteArray(4096)
                var bytesRead: Int
                while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                    outputStream.write(buffer, 0, bytesRead)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                cb.invoke(false)
            } finally {
                cb.invoke(true)
                inputStream?.close()
                outputStream?.close()
                connection?.disconnect()
            }
        }
    }
}