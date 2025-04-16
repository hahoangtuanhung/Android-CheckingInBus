package com.devapp.xgame.presentation.screen.main.ghibli

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.FragmentPermissionBinding

class PermissionFragment : BaseFragment<FragmentPermissionBinding>(FragmentPermissionBinding::inflate) {
    private lateinit var permissionLauncher: ActivityResultLauncher<String>

    private val permissions = arrayOf(
        Manifest.permission.CAMERA,
        Manifest.permission.READ_EXTERNAL_STORAGE
    )
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                updateSwitchStates()
                binding.btnContinuePermission.isEnabled = hasPermissions()
            } else {
                Toast.makeText(requireContext(), "Permission denied", Toast.LENGTH_SHORT).show()
                updateSwitchStates()
            }
        }
    }

    override fun FragmentPermissionBinding.initView() {
        updateSwitchStates()
        btnContinuePermission.isEnabled = hasPermissions()

        // Nếu đã có đầy đủ quyền, tự động chuyển qua Gallery
        if (hasPermissions()) {
            val bundle = Bundle().apply {
                putString("YOUR_STYLE", arguments?.getString("YOUR_STYLE"))
            }
            navController.navigate(R.id.galleryFragment, bundle)
        }
    }

    override fun FragmentPermissionBinding.initListener() {
        switchCamera.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked && !isPermissionGranted(Manifest.permission.CAMERA)) {
                requestPermission(Manifest.permission.CAMERA)
            }
        }

        switchPhotos.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked && !isPermissionGranted(Manifest.permission.READ_EXTERNAL_STORAGE)) {
                requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }

        btnContinuePermission.setSingleClick {
            if (hasPermissions()) {
                val bundle = Bundle().apply {
                    putString("YOUR_STYLE", arguments?.getString("YOUR_STYLE"))
                }
                navController.navigate(R.id.galleryFragment, bundle)
            } else {
                Toast.makeText(requireContext(), "Please grant all permissions", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun initObserver() {}

    private fun isPermissionGranted(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasPermissions(): Boolean {
        return isPermissionGranted(Manifest.permission.CAMERA) &&
                isPermissionGranted(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

    private fun requestPermission(permission: String) {
        Toast.makeText(requireContext(), "Requesting permission...", Toast.LENGTH_SHORT).show()
        permissionLauncher.launch(permission)
    }

    private fun updateSwitchStates() {
        binding.switchCamera.isChecked = isPermissionGranted(Manifest.permission.CAMERA)
        binding.switchPhotos.isChecked = isPermissionGranted(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
}
