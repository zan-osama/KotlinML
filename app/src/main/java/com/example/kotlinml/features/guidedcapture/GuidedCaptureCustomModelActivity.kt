package com.example.kotlinml.features.guidedcapture

import android.content.Intent
import android.graphics.Rect
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageProxy
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import com.example.kotlinml.R
import com.example.kotlinml.databinding.ActivityGuidedCaptureBinding
import com.example.kotlinml.features.blurdetection.BlurDetectionActivity.Companion.CAMERA_EXTRA
import com.example.kotlinml.features.guidedcapture.drawable.CaptureGuideDrawable
import com.example.kotlinml.features.guidedcapture.drawable.ObjectDetectionDrawable
import com.example.kotlinml.features.imageanalyzer.ImageAnalyzerActivity
import com.example.kotlinml.helper.ImageHelper
import com.google.mlkit.common.model.LocalModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.ObjectDetector
import com.google.mlkit.vision.objects.custom.CustomObjectDetectorOptions
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions
import org.opencv.android.OpenCVLoader
import java.util.Random
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.collections.first
import kotlin.collections.firstOrNull

class GuidedCaptureCustomModelActivity: AppCompatActivity() {
    private lateinit var viewBinding: ActivityGuidedCaptureBinding
    private lateinit var cameraExecutor: ExecutorService
    private lateinit var cameraController: LifecycleCameraController
    private lateinit var objectDetector: ObjectDetector

    private val localModel = LocalModel.Builder()
        .setAssetFilePath("efficientdet_lite0.tflite")
        .build()

    // Store previous bounding box and validity state for change detection
    var previousBoundingBox: Rect? = null
    var previousIsValid: Boolean? = null

    private val customObjectDetectionOptions = CustomObjectDetectorOptions.Builder(localModel)
        .setDetectorMode(CustomObjectDetectorOptions.STREAM_MODE)
        .build()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewBinding = ActivityGuidedCaptureBinding.inflate(layoutInflater)
        setContentView(viewBinding.root)
        viewBinding.tvVersion.text = this.getString(R.string.custom_model)
        initObjectDetector()
        startCamera()
        cameraExecutor = Executors.newSingleThreadExecutor()
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }

    private fun initObjectDetector() {
        objectDetector = ObjectDetection.getClient(customObjectDetectionOptions)
    }

    @OptIn(ExperimentalGetImage::class)
    private fun startCamera() {
        cameraController = LifecycleCameraController(baseContext)

        val previewView: PreviewView = viewBinding.viewFinder
        val captureGuideDrawable = CaptureGuideDrawable()
        val detectedObjectDrawable = ObjectDetectionDrawable(null)

        previewView.post {
            captureGuideDrawable.updateRegion(previewView.width, previewView.height)

            previewView.overlay.clear()
            previewView.overlay.add(captureGuideDrawable)
            previewView.overlay.add(detectedObjectDrawable)

            val rectRegion = captureGuideDrawable.getRegion().bounds

            cameraController.setImageAnalysisAnalyzer(
                this.mainExecutor,
                MlKitAnalyzer(
                    listOf(objectDetector),
                    COORDINATE_SYSTEM_VIEW_REFERENCED,
                    this.mainExecutor
                ) { result: MlKitAnalyzer.Result ->
                    val detectedObjects = result.getValue(objectDetector)
                    val shouldUpdate = previousBoundingBox != detectedObjects?.firstOrNull()?.boundingBox

                    if (!shouldUpdate) {
                        return@MlKitAnalyzer
                    }

                    if ((detectedObjects == null) ||
                        (detectedObjects.isEmpty()) ||
                        (detectedObjects.first() == null)
                    ) {
                        if (previousIsValid != false) {
                            captureGuideDrawable.setInvalid()
                            viewBinding.imageCaptureButton.visibility = View.GONE
                            previousIsValid = false
                        }
                        viewBinding.viewFinder.invalidate()
                        detectedObjectDrawable.updateObject(null)
                        previousBoundingBox = null
                        return@MlKitAnalyzer
                    }

                    val boundingBox = detectedObjects.first().boundingBox
                    val isBoundingBoxChanged = previousBoundingBox != boundingBox

                    if (isBoundingBoxChanged) {
                        val currentObject = detectedObjects.first()
                        detectedObjectDrawable.updateObject(currentObject)

                        boundingBox.let {
                            val isInside = rectRegion.contains(it)
                            val isValidChanged = previousIsValid != isInside

                            if (isBoundingBoxChanged || isValidChanged) {
                                if (isInside) {
                                    captureGuideDrawable.setValid()
                                    viewBinding.imageCaptureButton.visibility = View.VISIBLE
                                } else {
                                    captureGuideDrawable.setInvalid()
                                    viewBinding.imageCaptureButton.visibility = View.GONE
                                }
                                viewBinding.viewFinder.invalidate()
                            }

                            previousBoundingBox = Rect(it)
                            previousIsValid = isInside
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
}