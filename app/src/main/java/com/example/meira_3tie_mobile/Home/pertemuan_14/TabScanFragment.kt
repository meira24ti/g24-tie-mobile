package com.example.meira_3tie_mobile.Home.pertemuan_14

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.meira_3tie_mobile.databinding.FragmentTabScanBinding
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

class TabScanFragment : Fragment() {
    private var _binding: FragmentTabScanBinding? = null
    private val binding get() = _binding!!
    private lateinit var cameraExecutor: ExecutorService
    private var cameraProvider: ProcessCameraProvider? = null
    private var scanner: BarcodeScanner? = null
    private val processing = AtomicBoolean(false)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (_binding != null && isResumed) startCamera()
        } else context?.let {
            Toast.makeText(it, "Izin kamera diperlukan", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabScanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cameraExecutor = Executors.newSingleThreadExecutor()
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
        scanner = BarcodeScanning.getClient(options)
    }

    override fun onResume() {
        super.onResume()
        if (_binding == null || !::cameraExecutor.isInitialized) return
        if (hasCameraPermission()) startCamera()
        else permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    override fun onPause() {
        cameraProvider?.unbindAll()
        super.onPause()
    }

    private fun hasCameraPermission() = ContextCompat.checkSelfPermission(
        requireContext(), Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

    @OptIn(ExperimentalGetImage::class)
    private fun startCamera() {
        val ctx = context ?: return
        val future = ProcessCameraProvider.getInstance(ctx)
        future.addListener({
            try {
                if (_binding == null || !isResumed) return@addListener
                val provider = future.get()
                cameraProvider = provider
                val preview = Preview.Builder().build().apply {
                    setSurfaceProvider(binding.previewView.surfaceProvider)
                }
                val analyzer = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build().apply {
                        setAnalyzer(cameraExecutor) { proxy ->
                            if (!processing.compareAndSet(false, true)) {
                                proxy.close()
                                return@setAnalyzer
                            }
                            val image = proxy.image
                            val currentScanner = scanner
                            if (image == null || currentScanner == null) {
                                processing.set(false)
                                proxy.close()
                                return@setAnalyzer
                            }
                            try {
                                currentScanner.process(
                                    InputImage.fromMediaImage(image, proxy.imageInfo.rotationDegrees)
                                )
                                    .addOnSuccessListener { barcodes ->
                                        val value = barcodes.firstOrNull()?.rawValue
                                        if (value != null) {
                                            _binding?.tvScanResult?.text = "Hasil: " + value
                                        }
                                    }
                                    .addOnFailureListener { err ->
                                        Log.e("TabScan", "Gagal memindai QR", err)
                                    }
                                    .addOnCompleteListener {
                                        processing.set(false)
                                        proxy.close()
                                    }
                            } catch (e: Exception) {
                                processing.set(false)
                                proxy.close()
                                Log.e("TabScan", "Gagal memproses frame", e)
                            }
                        }
                    }

                provider.unbindAll()
                provider.bindToLifecycle(
                    this, CameraSelector.DEFAULT_BACK_CAMERA, preview, analyzer
                )
            } catch (e: Exception) {
                Log.e("TabScan", "Gagal mulai kamera", e)
                _binding?.tvScanResult?.text = "Kamera tidak dapat dibuka"
            }
        }, ContextCompat.getMainExecutor(ctx))
    }

    override fun onDestroyView() {
        cameraProvider?.unbindAll()
        cameraProvider = null
        scanner?.close()
        scanner = null
        if (::cameraExecutor.isInitialized) cameraExecutor.shutdown()
        _binding = null
        super.onDestroyView()
    }
}
