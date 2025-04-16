package com.devapp.xgame.presentation.screen.main.ghibli

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.FragmentGalleryBinding
import com.devapp.xgame.presentation.screen.main.ghibli.adapter.GalleryAdapter

class GalleryFragment : BaseFragment<FragmentGalleryBinding>(FragmentGalleryBinding::inflate) {
    private val imageUris = mutableListOf<Uri>()
    private lateinit var adapter: GalleryAdapter
    private var yourStyle: String? = null
    private val sharedViewModel: SharedGhibliViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        yourStyle = arguments?.getString("YOUR_STYLE")
    }

    override fun FragmentGalleryBinding.initView() {
        adapter = GalleryAdapter { selectedImageUri ->
            val bundle = Bundle().apply {
                putString("YOUR_STYLE", yourStyle)
                putString("SELECTED_IMAGE", selectedImageUri.toString())
            }
            if (sharedViewModel.style.value=="ImageToImage"||sharedViewModel.style.value=="TextToImage") {
                navController.navigate(R.id.generateTextFragment, bundle)
            } else {
                navController.navigate(R.id.generateFragment, bundle)
            }
        }

        recyclerView.layoutManager = GridLayoutManager(requireContext(), 3)
        recyclerView.adapter = adapter
        loadGalleryImages(requireContext())
    }

    override fun FragmentGalleryBinding.initListener() {
        // Handle system back button
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    navigateBack()
                }
            }
        )

        // Handle back button in UI
        icBack.setSingleClick {
            navigateBack()
        }
    }

    private fun navigateBack() {
        val bundle = Bundle().apply {
            putString("CATEGORY", sharedViewModel.category.value)
        }
        navController.navigateUp()
        navController.navigateUp()
    }

    override fun initObserver() {}

    private fun loadGalleryImages(context: Context) {
        Log.d("GalleryFragment", "Starting to load gallery images")
        val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val cursor = context.contentResolver.query(
            uri, null, null, null,
            MediaStore.Images.Media.DATE_ADDED + " DESC"
        )

        cursor?.use {
            val index = it.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val uris = mutableListOf<Uri>()
            while (it.moveToNext()) {
                val id = it.getLong(index)
                val imageUri = ContentUris.withAppendedId(uri, id)
                uris.add(imageUri)
            }
            Log.d("GalleryFragment", "Loaded ${uris.size} images")
            adapter.submitList(uris)
        } ?: run {
            Log.e("GalleryFragment", "Failed to load images: cursor is null")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }
}
