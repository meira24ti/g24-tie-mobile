package com.example.meira_3tie_mobile.Home.pertemuan_14

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.meira_3tie_mobile.databinding.FragmentTabCaptureBinding

class TabCaptureFragment : Fragment() {
    private var _binding: FragmentTabCaptureBinding? = null
    private val binding get() = _binding!!
    private var currentPhotoUri: Uri? = null

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = currentPhotoUri
        if (result.resultCode == Activity.RESULT_OK && uri != null) {
            _binding?.ivCapturedImage?.setImageURI(uri)
            context?.let {
                Toast.makeText(it, "Foto tersimpan di Galeri/TestCaptures", Toast.LENGTH_SHORT).show()
            }
        } else if (uri != null) {
            context?.contentResolver?.delete(uri, null, null)
        }
        currentPhotoUri = null
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) openCamera()
        else context?.let {
            Toast.makeText(it, "Izin kamera diperlukan", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabCaptureBinding.inflate(inflater, container, false)
        currentPhotoUri = savedInstanceState?.getString("currentPhotoUri")?.let(Uri::parse)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnCapture.setOnClickListener {
            if (hasCameraPermission()) openCamera()
            else permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("currentPhotoUri", currentPhotoUri?.toString())
        super.onSaveInstanceState(outState)
    }

    private fun hasCameraPermission() = ContextCompat.checkSelfPermission(
        requireContext(), Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

    private fun openCamera() {
        val uri = try {
            createGalleryPhotoUri()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Gagal menyiapkan foto: " + e.message, Toast.LENGTH_LONG).show()
            return
        }

        currentPhotoUri = uri
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, uri)
            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = ClipData.newRawUri("Foto", uri)
        }

        try {
            cameraLauncher.launch(intent)
        } catch (e: Exception) {
            requireContext().contentResolver.delete(uri, null, null)
            currentPhotoUri = null
            Toast.makeText(requireContext(), "Aplikasi kamera tidak tersedia", Toast.LENGTH_LONG).show()
        }
    }

    private fun createGalleryPhotoUri(): Uri {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "IMG_" + System.currentTimeMillis() + ".jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/TestCaptures")
        }
        return requireContext().contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
        ) ?: error("Gagal membuat URI MediaStore")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
