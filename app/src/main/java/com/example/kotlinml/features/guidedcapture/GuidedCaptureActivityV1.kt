package com.example.kotlinml.features.guidedcapture

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED
import androidx.camera.core.ImageCapture
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import com.example.kotlinml.R
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import com.example.kotlinml.databinding.ActivityGuidedCaptureBinding
import com.example.kotlinml.features.blurdetection.BlurDetectionActivity.Companion.CAMERA_EXTRA
import com.example.kotlinml.features.guidedcapture.drawable.CaptureGuideDrawable
import com.example.kotlinml.features.guidedcapture.drawable.ObjectDetectionDrawable
import com.example.kotlinml.features.imageanalyzer.ImageAnalyzerActivity
import com.example.kotlinml.helper.ImageHelper
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.ObjectDetector
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions
import org.opencv.android.OpenCVLoader
import java.util.Random

class GuidedCaptureActivityV1 : AppCompatActivity() {
    private val blurThreshold: Int = 100

    private val capturedImageData by lazy {
        ImageHelper.createImageFile(
            context = this,
            appName = "KotlinML",
            fileName = "Camera Capture ${Random().nextInt(10)}",
        )
    }
    private var imageCapture: ImageCapture? = null

    private lateinit var viewBinding: ActivityGuidedCaptureBinding
    private lateinit var cameraExecutor: ExecutorService
    private lateinit var cameraController: LifecycleCameraController
    private lateinit var objectDetector: ObjectDetector


    private val objectDetectorOption by lazy {
        ObjectDetectorOptions.Builder()
            .setDetectorMode(ObjectDetectorOptions.STREAM_MODE)
            .build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isOpenCvInitialized()
        enableEdgeToEdge()
        viewBinding = ActivityGuidedCaptureBinding.inflate(layoutInflater)
        setContentView(viewBinding.root)
        viewBinding.tvVersion.text = this.getString(R.string.guided_capture_v1)
        initObjectDetector()
        startCamera()
        cameraExecutor = Executors.newSingleThreadExecutor()
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
        imageCapture = null
    }

    private fun initObjectDetector() {
        objectDetector = ObjectDetection.getClient(objectDetectorOption)
    }

    @OptIn(ExperimentalGetImage::class)
    private fun startCamera() {
        cameraController = LifecycleCameraController(baseContext)

        val previewView: PreviewView = viewBinding.viewFinder
        val captureGuideDrawable = CaptureGuideDrawable()

        previewView.post {
            captureGuideDrawable.updateRegion(previewView.width, previewView.height)

            previewView.overlay.clear()
            previewView.overlay.add(captureGuideDrawable)

            val rectRegion = captureGuideDrawable.getRegion().bounds

            cameraController.setImageAnalysisAnalyzer(
                this.mainExecutor,
                MlKitAnalyzer(
                    listOf(objectDetector),
                    COORDINATE_SYSTEM_VIEW_REFERENCED,
                    this.mainExecutor
                ) { result: MlKitAnalyzer.Result ->
                    val detectedObjects = result.getValue(objectDetector)

                    previewView.overlay.clear()
                    previewView.overlay.add(captureGuideDrawable)

                    if ((detectedObjects == null) ||
                        (detectedObjects.isEmpty()) ||
                        (detectedObjects.first() == null)
                    ) {
                        previewView.overlay.add(captureGuideDrawable)
                        captureGuideDrawable.setInvalid()
                        return@MlKitAnalyzer
                    }

                    val detectedObjectDrawable = ObjectDetectionDrawable(detectedObjects.first())
                    previewView.overlay.add(detectedObjectDrawable)

                    val boundingBox = detectedObjects.firstOrNull()?.boundingBox

                    boundingBox?.let {
                        val isInside = rectRegion.contains(it)

                        if (isInside) {
                            captureGuideDrawable.setValid()
                            viewBinding.imageCaptureButton.visibility = View.VISIBLE
                        } else {
                            captureGuideDrawable.setInvalid()
                            viewBinding.imageCaptureButton.visibility = View.GONE
                        }
                    }
                })
        }

        val cameraSelector = CameraSelector.Builder()
            .requireLensFacing(CameraSelector.LENS_FACING_BACK)
            .build()

        cameraController.cameraSelector = cameraSelector

        cameraController.bindToLifecycle(this)
        previewView.controller = cameraController
    }

    private fun isOpenCvInitialized() {
        if (OpenCVLoader.initLocal()) {
            Log.i("Debug ==>", "OpenCV loaded successfully");
        } else {
            Log.e("Debug ==>", "OpenCV initialization failed!");
            (Toast.makeText(this, "OpenCV initialization failed!", Toast.LENGTH_LONG)).show();
            return;
        }
    }

    private fun navigateToImageAnalyzer(filePath: String) {
        Log.d("debug ==>", "image saved $filePath")
        val intent = Intent(this@GuidedCaptureActivityV1, ImageAnalyzerActivity::class.java)
        intent.putExtra(CAMERA_EXTRA, filePath)
        startActivity(intent)
    }
}