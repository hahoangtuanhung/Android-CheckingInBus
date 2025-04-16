package com.devapp.xgame.presentation.screen.main.ghibli

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.FragmentCollectionBinding
import com.devapp.xgame.presentation.screen.main.ghibli.adapter.CollectionAdapter
import com.devapp.xgame.presentation.screen.main.ghibli.data.AppDatabase
import com.devapp.xgame.presentation.screen.main.ghibli.data.ImageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class CollectionFragment : BaseFragment<FragmentCollectionBinding>(FragmentCollectionBinding::inflate) {
    private lateinit var adapter: CollectionAdapter

    override fun FragmentCollectionBinding.initView() {
        val db = AppDatabase.getInstance(requireContext())

        lifecycleScope.launch {
            val images = withContext(Dispatchers.IO) { db.imageDao().getAll() }

            adapter = CollectionAdapter(
                items = images.toMutableList(),
                onDeleteClick = { imageEntity, position ->
                    showDeleteDialog(imageEntity, position)
                },
                onItemClick = { imageEntity ->
                    val bundle = Bundle().apply {
                        putString("image_path", imageEntity.filePath)
                    }
                    navController.navigate(R.id.imagePreviewFragment, bundle)
                }
            )

            recyclerView.layoutManager = LinearLayoutManager(requireContext())
            recyclerView.adapter = adapter
        }
    }

    override fun FragmentCollectionBinding.initListener() {
        icGhibliSetting.setSingleClick {
            navigateTo(R.id.settingFragment)
        }
        banner.setSingleClick {
            navigateTo(R.id.homeFragment)
        }
    }

    override fun initObserver() {}

    private fun showDeleteDialog(image: ImageEntity, position: Int) {
        AlertDialog.Builder(requireContext())
            .setTitle("Xoá ảnh")
            .setMessage("Bạn có chắc muốn xoá ảnh này?")
            .setPositiveButton("Xoá") { _, _ ->
                lifecycleScope.launch {
                    AppDatabase.getInstance(requireContext())
                        .imageDao()
                        .deleteById(image.id)

                    File(image.filePath).delete()

                    withContext(Dispatchers.Main) {
                        adapter.removeItem(position)
                        Toast.makeText(requireContext(), "Đã xoá ảnh", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Huỷ", null)
            .show()
    }
}
