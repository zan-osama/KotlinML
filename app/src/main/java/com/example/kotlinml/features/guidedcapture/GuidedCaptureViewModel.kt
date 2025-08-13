// Code 3


//package com.example.kotlinml.features.guidedcapture
//
//import android.content.Intent
//import android.graphics.Rect
//import android.os.Bundle
//import android.util.Log
//import android.view.View
//import android.widget.Toast
//import androidx.activity.enableEdgeToEdge
//import androidx.annotation.OptIn
//import androidx.appcompat.app.AppCompatActivity
//import androidx.camera.core.CameraSelector
//import androidx.camera.core.ExperimentalGetImage
//import androidx.camera.core.ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED
//import androidx.camera.core.ImageCapture
//import androidx.camera.mlkit.vision.MlKitAnalyzer
//import androidx.camera.view.LifecycleCameraController
//import androidx.camera.view.PreviewView
//import com.example.kotlinml.R
//import java.util.concurrent.ExecutorService
//import java.util.concurrent.Executors
//import com.example.kotlinml.databinding.ActivityGuidedCaptureBinding
//import com.example.kotlinml.features.blurdetection.BlurDetectionActivity.Companion.CAMERA_EXTRA
//import com.example.kotlinml.features.guidedcapture.drawable.CaptureGuideDrawable
//import com.example.kotlinml.features.guidedcapture.drawable.ObjectDetectionDrawable
//import com.example.kotlinml.features.imageanalyzer.ImageAnalyzerActivity
//import com.example.kotlinml.helper.ImageHelper
//import com.google.mlkit.vision.objects.ObjectDetection
//import com.google.mlkit.vision.objects.ObjectDetector
//import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions
//import org.opencv.android.OpenCVLoader
//import java.util.Random
//
//class GuidedCaptureActivityV3 : AppCompatActivity() {
//    private val blurThreshold: Int = 100
//
//    private val capturedImageData by lazy {
//        ImageHelper.createImageFile(
//            context = this,
//            appName = "KotlinML",
//            fileName = "Camera Capture ${Random().nextInt(10)}",
//        )
//    }
//    private var imageCapture: ImageCapture? = null
//
//    private lateinit var viewBinding: ActivityGuidedCaptureBinding
//    private lateinit var cameraExecutor: ExecutorService
//    private lateinit var cameraController: LifecycleCameraController
//    private lateinit var objectDetector: ObjectDetector
//
//    // Store previous bounding box and validity state for change detection
//    var previousBoundingBox: Rect? = null
//    var previousIsValid: Boolean? = null
//    var detectedObjectOverlayRemoved: Boolean = true
//
//
//    private val objectDetectorOption by lazy {
//        ObjectDetectorOptions.Builder()
//            .setDetectorMode(ObjectDetectorOptions.STREAM_MODE)
//            .build()
//    }
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        isOpenCvInitialized()
//        enableEdgeToEdge()
//        viewBinding = ActivityGuidedCaptureBinding.inflate(layoutInflater)
//        setContentView(viewBinding.root)
//        viewBinding.tvVersion.text = this.getString(R.string.guided_capture_v3)
//        initObjectDetector()
//        startCamera()
//        cameraExecutor = Executors.newSingleThreadExecutor()
//    }
//
//    override fun onDestroy() {
//        super.onDestroy()
//        cameraExecutor.shutdown()
//        imageCapture = null
//    }
//
//    private fun initObjectDetector() {
//        objectDetector = ObjectDetection.getClient(objectDetectorOption)
//    }
//
//    @OptIn(ExperimentalGetImage::class)
//    private fun startCamera() {
//        cameraController = LifecycleCameraController(baseContext)
//
//        val previewView: PreviewView = viewBinding.viewFinder
//        val captureGuideDrawable = CaptureGuideDrawable()
//        val detectedObjectDrawable = ObjectDetectionDrawable(null)
//
//        previewView.post {
//            captureGuideDrawable.updateRegion(previewView.width, previewView.height)
//
//            previewView.overlay.clear()
//            previewView.overlay.add(captureGuideDrawable)
//            previewView.overlay.add(detectedObjectDrawable)
//
//            val rectRegion = captureGuideDrawable.getRegion().bounds
//
//            cameraController.setImageAnalysisAnalyzer(
//                this.mainExecutor,
//                MlKitAnalyzer(
//                    listOf(objectDetector),
//                    COORDINATE_SYSTEM_VIEW_REFERENCED,
//                    this.mainExecutor
//                ) { result: MlKitAnalyzer.Result ->
//                    val detectedObjects = result.getValue(objectDetector)
//                    val shouldUpdate = previousBoundingBox != detectedObjects?.firstOrNull()?.boundingBox
//
//                    if (!shouldUpdate) {
//                        return@MlKitAnalyzer
//                    }
//
//                    if ((detectedObjects == null) ||
//                        (detectedObjects.isEmpty()) ||
//                        (detectedObjects.first() == null)
//                    ) {
//                        Log.d("debug ==>", "update not detected object")
//                        if (previousIsValid != false) {
//                            captureGuideDrawable.setInvalid()
//                            viewBinding.viewFinder.overlay.remove(detectedObjectDrawable)
//
//                            viewBinding.imageCaptureButton.visibility = View.GONE
//                            viewBinding.viewFinder.invalidate()
//                            previousIsValid = false
//                            detectedObjectOverlayRemoved = true
//                        }
//                        viewBinding.viewFinder.invalidate()
//                        detectedObjectDrawable.updateObject(null)
//                        viewBinding.viewFinder.overlay.remove(detectedObjectDrawable)
//                        previousBoundingBox = null
//                        detectedObjectOverlayRemoved = true
//                        return@MlKitAnalyzer
//                    }
//
//                    if (detectedObjectOverlayRemoved) {
//                        Log.d("debug ==>", "add object overlay")
//                        viewBinding.viewFinder.overlay.add(detectedObjectDrawable)
//                        detectedObjectOverlayRemoved = false
//                    }
//                    Log.d("debug ==>", "update detected object")
//
//                    val boundingBox = detectedObjects.firstOrNull()?.boundingBox
//                    val isBoundingBoxChanged = previousBoundingBox != boundingBox
//
//
//                    if (isBoundingBoxChanged) {
//                        val currentObject = detectedObjects.first()
//                        detectedObjectDrawable.updateObject(currentObject)
//
//
//                        boundingBox?.let {
//                            val isInside = rectRegion.contains(it)
//                            val isValidChanged = previousIsValid != isInside
//
//                            if (isBoundingBoxChanged || isValidChanged) {
//                                if (isInside) {
//                                    captureGuideDrawable.setValid()
//                                    viewBinding.imageCaptureButton.visibility = View.VISIBLE
//                                } else {
//                                    captureGuideDrawable.setInvalid()
//                                    viewBinding.imageCaptureButton.visibility = View.GONE
//                                }
//                                viewBinding.viewFinder.invalidate()
//                            }
//
//                            previousBoundingBox = Rect(it)
//                            previousIsValid = isInside
//                        }
//                    }
//                })
//        }
//
//        val cameraSelector = CameraSelector.Builder()
//            .requireLensFacing(CameraSelector.LENS_FACING_BACK)
//            .build()
//
//        cameraController.cameraSelector = cameraSelector
//
//        cameraController.bindToLifecycle(this)
//        previewView.controller = cameraController
//    }
//
//    private fun isOpenCvInitialized() {
//        if (OpenCVLoader.initLocal()) {
//            Log.i("Debug ==>", "OpenCV loaded successfully");
//        } else {
//            Log.e("Debug ==>", "OpenCV initialization failed!");
//            (Toast.makeText(this, "OpenCV initialization failed!", Toast.LENGTH_LONG)).show();
//            return;
//        }
//    }
//
//    private fun navigateToImageAnalyzer(filePath: String) {
//        Log.d("debug ==>", "image saved $filePath")
//        val intent = Intent(this@GuidedCaptureActivityV3, ImageAnalyzerActivity::class.java)
//        intent.putExtra(CAMERA_EXTRA, filePath)
//        startActivity(intent)
//    }
//}