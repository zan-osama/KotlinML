package com.example.kotlinml.features.blurdetection

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.ImageFormat
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.YuvImage
import android.media.Image
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageCapture
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import com.example.kotlinml.helper.ImageHelper
import com.example.kotlinml.features.imageanalyzer.ImageAnalyzerActivity
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.io.File
import java.io.FileOutputStream
import java.util.Random
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import androidx.core.graphics.createBitmap
import com.example.kotlinml.databinding.ActivityBlurDetectionBinding
import com.example.kotlinml.extension.toBitmap
import com.example.kotlinml.extension.toGrayscale
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfDouble
import org.opencv.imgproc.Imgproc
import java.io.ByteArrayOutputStream

class BlurDetectionActivity : AppCompatActivity() {
    private val blurThreshold: Int = 100

    private var imageCapture: ImageCapture? = null

    private lateinit var viewBinding: ActivityBlurDetectionBinding
    private lateinit var cameraExecutor: ExecutorService
    private lateinit var faceDetection: FaceDetector
    private lateinit var cameraController: LifecycleCameraController

    private val capturedImageData by lazy {
        ImageHelper.createImageFile(
            context = this,
            appName = "KotlinML",
            fileName = "Camera Capture ${Random().nextInt(10)}",
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isOpenCvInitialized()
        enableEdgeToEdge()
        viewBinding = ActivityBlurDetectionBinding.inflate(layoutInflater)
        setContentView(viewBinding.root)
        startCamera()
        viewBinding.tvImageBlur.setBackgroundColor(resources.getColor(android.R.color.white))
        viewBinding.tvImageBlur.setTextColor(resources.getColor(android.R.color.black))
        cameraExecutor = Executors.newSingleThreadExecutor()
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
        imageCapture = null
        faceDetection.close()
    }

    private val getContent =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) {
            Log.d("debug ==>", "result uri $it")
            if (it != null) {
                navigateToImageAnalyzer(it.path.orEmpty())
            }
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

    @OptIn(ExperimentalGetImage::class)
    private fun startCamera() {
        cameraController = LifecycleCameraController(baseContext)

        val previewView: PreviewView = viewBinding.viewFinder

        val realTimeOpts = FaceDetectorOptions.Builder()
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
            .build()

        faceDetection = FaceDetection.getClient(realTimeOpts)

        viewBinding.ivGallery.setOnClickListener {
            getContent.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        cameraController.setImageAnalysisAnalyzer(this.mainExecutor
        ) { imageProxy ->
            val mediaImage = imageProxy.image
            if (mediaImage != null) {

                val desiredRect = Rect( (mediaImage.width / 2) - 100, (mediaImage.height / 2) - 100, (mediaImage.width / 2) + 100, (mediaImage.height / 2) + 100)

                val fullBitmap = mediaImage.toBitmap()
                val croppedBitmap = Bitmap.createBitmap(fullBitmap, desiredRect.left, desiredRect.top, desiredRect.width(), desiredRect.height())

                val grayscale = croppedBitmap.toGrayscale()

                val mat = Mat()
                Utils.bitmapToMat(grayscale, mat)

                val laplacian = Mat()
                Imgproc.Laplacian(mat, laplacian, CvType.CV_64F)

                val mean = MatOfDouble()
                val stddev = MatOfDouble()
                Core.meanStdDev(laplacian, mean, stddev)

                val variance = stddev.get(0, 0)[0] * stddev.get(0, 0)[0]

                viewBinding.apply {
                    if (variance < blurThreshold) {
                        Log.d("Debug ==>", "BLUR detected! Variance: $variance")
                        imageCaptureButton.visibility = View.GONE
                        tvImageBlur.visibility = View.VISIBLE
                    } else {
                        Log.d("Debug ==>", "Image is sharp. Variance: $variance")
                        imageCaptureButton.visibility = View.VISIBLE
                        tvImageBlur.visibility = View.GONE
                    }
                }

            }
            imageProxy.close()
        }

        val cameraSelector = CameraSelector.Builder()
            .requireLensFacing(CameraSelector.LENS_FACING_BACK)
            .build()

        cameraController.cameraSelector = cameraSelector

        cameraController.bindToLifecycle(this)
        previewView.controller = cameraController
    }

    fun capturePreviewWithOverlay(previewView: PreviewView): Bitmap {
        val bitmap = createBitmap(previewView.width, previewView.height)

        val canvas = Canvas(bitmap)
        previewView.draw(canvas)

        return bitmap
    }

    private fun saveBitmapToFile(bitmap: Bitmap, file: File) {
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        Log.d("debug ==>", "image saved ${file.path}")
        val intent = Intent(this@BlurDetectionActivity, ImageAnalyzerActivity::class.java)
        intent.putExtra(CAMERA_EXTRA, file.path)
        startActivity(intent)
    }

    private fun navigateToImageAnalyzer(filePath: String) {
        Log.d("debug ==>", "image saved $filePath")
        val intent = Intent(this@BlurDetectionActivity, ImageAnalyzerActivity::class.java)
        intent.putExtra(CAMERA_EXTRA, filePath)
        startActivity(intent)
    }

    companion object {
        const val CAMERA_EXTRA = "camera"
    }
}