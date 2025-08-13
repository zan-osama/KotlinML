package com.example.kotlinml.features.imageanalyzer

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.kotlinml.databinding.ActivityImageAnalyzerBinding
import com.example.kotlinml.features.blurdetection.BlurDetectionActivity.Companion.CAMERA_EXTRA
import com.example.kotlinml.helper.ImageHelper.rotateImageIfRequired
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceContour
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfDouble
import org.opencv.imgproc.Imgproc
import kotlin.math.pow

class ImageAnalyzerActivity : AppCompatActivity() {

    private lateinit var viewBinding: ActivityImageAnalyzerBinding
    private lateinit var imageBitmap: Bitmap

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        isOpenCvInitialized()

        viewBinding = ActivityImageAnalyzerBinding.inflate(layoutInflater)
        setContentView(viewBinding.root)
        val imagePath = intent.getStringExtra(CAMERA_EXTRA).orEmpty()
        Log.d("debug ==>", "Image path $imagePath")
        convertImageToBitmap(imagePath)
        initViews()
    }

    private fun convertImageToBitmap(imagePath: String) {
        imageBitmap = rotateImageIfRequired(
            BitmapFactory.decodeFile(imagePath),
            path = imagePath
        )
    }

    private fun initViews() {
        with(viewBinding.imageView) {
            setImageBitmap(imageBitmap)
        }

        Log.d("debug ==>", "is image blur ${isImageBlur(imageBitmap)}")
    }

    private fun detectImage() {
        val highAccuracyOpts = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .build()

        val realTimeOpts = FaceDetectorOptions.Builder()
            .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
            .build()

        val detector = FaceDetection.getClient(highAccuracyOpts)

        val inputImage = InputImage.fromBitmap(imageBitmap, 0)

        val result = detector.process(inputImage)
            .addOnSuccessListener { faces ->
                for (face in faces) {
                    val bounds = face.boundingBox
                    val rotY = face.headEulerAngleY // Head is rotated to the right rotY degrees
                    val rotZ = face.headEulerAngleZ // Head is tilted sideways rotZ degrees

                    // If landmark detection was enabled (mouth, ears, eyes, cheeks, and
                    // nose available):
                    val leftEar = face.getLandmark(FaceLandmark.LEFT_EAR)
                    leftEar?.let {
                        val leftEarPos = leftEar.position
                    }

                    // If contour detection was enabled:
                    val leftEyeContour = face.getContour(FaceContour.LEFT_EYE)?.points
                    val upperLipBottomContour = face.getContour(FaceContour.UPPER_LIP_BOTTOM)?.points

                    // If classification was enabled:
                    if (face.smilingProbability != null) {
                        val smileProb = face.smilingProbability
                    }
                    if (face.rightEyeOpenProbability != null) {
                        val rightEyeOpenProb = face.rightEyeOpenProbability
                    }

                    // If face tracking was enabled:
                    if (face.trackingId != null) {
                        val id = face.trackingId
                    }
                }

                Log.d("debug ==>", "result $faces")
            }
            .addOnFailureListener {
                Log.d("debug ==>", "Error $it")
            }
    }

    private fun isImageBlur(bitmap: Bitmap, threshold: Double = 100.0): Boolean {
        val mat = Mat()
        Utils.bitmapToMat(bitmap, mat)

        val gray = Mat()
        Imgproc.cvtColor(mat, gray, Imgproc.COLOR_BGR2GRAY)

        val laplacian = Mat()
        Imgproc.Laplacian(gray, laplacian, CvType.CV_64F)

        val mean = MatOfDouble()
        val std = MatOfDouble()
        Core.meanStdDev(laplacian, mean, std)
        val variance = std.toArray()[0].pow(2)

        Log.d("debug ==>", "variance $variance threshold $threshold")
        return variance < threshold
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
}