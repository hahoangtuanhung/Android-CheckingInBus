package com.devapp.xgame.presentation.screen.main.ghibli

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.FragmentImagePreviewBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ImagePreviewFragment :
    BaseFragment<FragmentImagePreviewBinding>(FragmentImagePreviewBinding::inflate) {

    private var imagePath: String? = null

    override fun FragmentImagePreviewBinding.initView() {
        imagePath = arguments?.getString("image_path")
        if (imagePath.isNullOrEmpty()) {
            Toast.makeText(requireContext(), "Không tìm thấy ảnh", Toast.LENGTH_SHORT).show()
            navController.navigateUp()
            return
        }

        val bitmap = BitmapFactory.decodeFile(imagePath)
        if (bitmap != null) {
            imgDetail.setImageBitmap(bitmap)
            btnDownload.setSingleClick {
                lifecycleScope.launch {
                    val uri = saveBitmapToGallery(bitmap)
                    Toast.makeText(
                        requireContext(),
                        if (uri != null) "Đã lưu vào thư viện!" else "Lưu thất bại",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        } else {
            Toast.makeText(requireContext(), "Không thể hiển thị ảnh", Toast.LENGTH_SHORT).show()
        }

        icBack.setOnClickListener {
            navController.navigateUp()
        }
    }

    override fun FragmentImagePreviewBinding.initListener() {
    }

    override fun initObserver() {}

    private suspend fun saveBitmapToGallery(bitmap: Bitmap): String? = withContext(Dispatchers.IO) {
        try {
            val filename = "downloaded_image_${System.currentTimeMillis()}.png"
            val resolver = requireContext().contentResolver

            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/GhibliImages"
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }

            val imageUri =
                resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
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
}
