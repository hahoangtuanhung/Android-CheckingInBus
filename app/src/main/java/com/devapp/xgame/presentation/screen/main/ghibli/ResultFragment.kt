package com.devapp.xgame.presentation.screen.main.ghibli

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.Drawable
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.util.Log
import android.view.MotionEvent
import android.widget.FrameLayout
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.FragmentResultBinding
import com.devapp.xgame.presentation.screen.main.ghibli.data.AppDatabase
import com.devapp.xgame.presentation.screen.main.ghibli.data.ImageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

class ResultFragment : BaseFragment<FragmentResultBinding>(FragmentResultBinding::inflate) {

    private var imageUrl: String? = null
    private var savedBitmap: Bitmap? = null
    private var isSucess = true

    override fun FragmentResultBinding.initView() {
        val base64Image = arguments?.getString("RESULT_IMAGE")

        if (base64Image.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "No image generated", Toast.LENGTH_SHORT).show()
//            navController.navigateUp()
            isSucess = false
//            return
            btnGenerateAgain.show()
            btnDownload.hide()
            imgResult.hide()
        }
        if (isSucess == true) {
            imgError.hide()
            tvOops.hide()
            tvDescription.hide()
            btnGenerateAgain.hide()
        } else {
            btnDownload.hide()
            imgResult.hide()
        }
        val decodedBytes = Base64.decode(base64Image, Base64.DEFAULT)
        val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)

        if (bitmap == null) {
            Toast.makeText(requireContext(), "Ảnh không hợp lệ", Toast.LENGTH_SHORT).show()
            isSucess = false
            btnGenerateAgain.show()
            btnDownload.hide()
            imgResult.hide()
            return
        }

        imgResult.setImageBitmap(bitmap)
        savedBitmap = bitmap

        lifecycleScope.launch {
            val filePath = saveBitmapToExternalStorage(bitmap)
            if (filePath != null) {
                saveToRoomDatabase(filePath)
                Log.d("ResultFragment", "Ảnh đã lưu vào DB: $filePath")
            } else {
                Toast.makeText(requireContext(), "Không thể lưu ảnh", Toast.LENGTH_SHORT).show()
            }
        }

////          Xử lý kéo thanh trượt
//        val beforeImage = binding.imgBefore
//        val slider = binding.slider
//        slider.setOnTouchListener { view, event ->
//            val layoutParams = beforeImage.layoutParams as FrameLayout.LayoutParams
//            when (event.action) {
//                MotionEvent.ACTION_MOVE, MotionEvent.ACTION_DOWN -> {
//                    val newX = event.rawX.toInt() - binding.beforeAfterLayout.left
//                    val maxWidth = binding.beforeAfterLayout.width
//                    layoutParams.width = newX.coerceIn(0, maxWidth)
//                    beforeImage.layoutParams = layoutParams
//
//                    val sliderParams = slider.layoutParams as FrameLayout.LayoutParams
//                    sliderParams.marginStart = layoutParams.width
//                    slider.layoutParams = sliderParams
//                }
//            }
//            true
//        }

    }

    override fun FragmentResultBinding.initListener() {
        icBack.setSingleClick {
            navController.navigateUp()
        }
        btnGenerateAgain.setSingleClick {
            navController.navigateUp()
        }

        btnDownload.setSingleClick {
//            savedBitmap?.let { bitmap ->
//                saveBitmapToStorageAndDatabase(bitmap)
//            }
            savedBitmap?.let { bitmap ->
                lifecycleScope.launch {
                    val uri = saveBitmapToGallery(bitmap)
                    if (uri != null) {
                        Toast.makeText(requireContext(), "Đã lưu vào thư viện ảnh", Toast.LENGTH_SHORT).show()
                        // Bạn có thể insert vào Room database ở đây nếu cần
                        navigateTo(R.id.homeFragment)
                    } else {
                        Toast.makeText(requireContext(), "Lưu thất bại", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun initObserver() {}

    private fun saveImageToStorageAndDatabase(url: String) {
        Glide.with(requireContext()).asBitmap().load(url).into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    lifecycleScope.launch {
                        val filePath = saveBitmapToExternalStorage(resource)
                        if (filePath != null) {
                            saveToRoomDatabase(filePath)
                            Toast.makeText(requireContext(), "Image saved!", Toast.LENGTH_SHORT)
                                .show()
                        }
                    }
                }

                override fun onLoadCleared(placeholder: Drawable?) {}
            })
    }

    private suspend fun saveBitmapToExternalStorage(bitmap: Bitmap): String? {
        return withContext(Dispatchers.IO) {
            try {
                val fileName = "generated_${System.currentTimeMillis()}.png"
                val dir = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                file.absolutePath
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
    }
    // luu anh vao thu vien local
    private suspend fun saveBitmapToGallery(bitmap: Bitmap): String? = withContext(Dispatchers.IO) {
        try {
            val filename = "ghibli_image_${System.currentTimeMillis()}.png"
            val resolver = requireContext().contentResolver

            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/GhibliImages")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }

            val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

            imageUri?.let { uri ->
                resolver.openOutputStream(uri)?.use { outStream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outStream)
                }

                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)

                return@withContext uri.toString()
            }

            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }


    private fun saveToRoomDatabase(filePath: String) {
        val entity = ImageEntity(
            filePath = filePath, timestamp = System.currentTimeMillis()
        )
        val db = AppDatabase.getInstance(requireContext())
        lifecycleScope.launch(Dispatchers.IO) {
            db.imageDao().insert(entity)
        }
    }

    private fun saveBitmapToStorageAndDatabase(bitmap: Bitmap) {
        val filename = "ghibli_image_${System.currentTimeMillis()}.png"
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
        val byteArray = outputStream.toByteArray()
        requireContext().openFileOutput(filename, android.content.Context.MODE_PRIVATE).use {
            it.write(byteArray)
        }
        Toast.makeText(requireContext(), "Image saved successfully", Toast.LENGTH_SHORT).show()
    }
}

