package com.example.kotlinml.helper

import android.app.Activity
import android.content.Context
import android.content.Context.CAMERA_SERVICE
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Rect
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import androidx.exifinterface.media.ExifInterface
import android.os.Build
import android.os.Environment
import android.util.Log
import android.util.SparseIntArray
import android.view.Surface
import android.view.View
import androidx.annotation.RequiresApi
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.PreviewView
import com.example.kotlinml.extension.removeBlankSpace
import com.example.kotlinml.extension.toBitmap
import com.example.kotlinml.extension.toGrayscale
import com.example.kotlinml.features.guidedcapture.drawable.ObjectDetectionDrawable
import com.google.mlkit.vision.common.InputImage
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.MatOfDouble
import org.opencv.imgproc.Imgproc
import java.io.*
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.min

object ImageHelper {

    const val FILES = "/files/"
    private const val TAG = "CompressorHelper"
    private const val IMAGE_COMPRESSION_QUALITY = 95
    private const val MAXIMUM_IMAGE_SIZE = 400.0
    private const val MAXIMUM_IMAGE_HEIGHT: Int = 1000
    private const val MAXIMUM_IMAGE_WIDTH: Int = 1000
    private const val EOF = -1
    private const val DEFAULT_BUFFER_SIZE = 1024 * 4

    fun isFileExist(path: String): Boolean {
        return try {
            val file = File(path)
            file.exists() && file.isDirectory.not()
        } catch (e: Exception) {
            false
        }
    }


    fun createImageFile(context: Context, appName: String, fileName: String): CapturedImageData {
        val imageName = createImageName(fileName)
        val cacheImageFile =
            File(getCachedDir(context)?.path + File.separator + imageName + ".jpeg")
        val storageImageFile =
            File(getStorageDir(context, appName).path + File.separator + imageName + ".jpeg")
        return CapturedImageData(
            cacheImagePath = cacheImageFile.absolutePath,
            cacheImageFile = cacheImageFile,
            storageImagePath = storageImageFile.absolutePath,
            storageImageFile = storageImageFile,
            config = CapturedImageData.Config(
                quality = IMAGE_COMPRESSION_QUALITY,
                maxSizeInKb = MAXIMUM_IMAGE_SIZE,
                resize = CapturedImageData.Config.Size(
                    width = MAXIMUM_IMAGE_WIDTH,
                    height = MAXIMUM_IMAGE_HEIGHT
                )
            )
        )
    }

    private fun createImageName(
        name: String,
    ): String {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmssSSS", Locale.US).format(Date())
        val imageName = name.plus("_img_$timestamp")
            .removeBlankSpace()
        return imageName
    }

    private fun getCachedDir(context: Context): File? {
        val state: String? = Environment.getExternalStorageState()

        if (state == null || state.startsWith(Environment.MEDIA_MOUNTED)) {
            val file: File? = context.externalCacheDir
            if (file != null) {
                return file
            }
        }

        val file: File? = context.cacheDir
        if (file != null) {
            return file
        }

        return null
    }

    private fun getStorageDir(context: Context, appName: String): File {
        var dir: File
        dir = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
                    .toString() + File.separator + appName + File.separator + ".nomedia"
            )
        } else {
            File(
                Environment.getExternalStorageDirectory()
                    .toString() + File.separator + appName + File.separator + ".nomedia"
            )
        }
        if (!dir.exists()) {
            val success = dir.mkdirs()
            if (!success) dir = getCachedDir(context)!!
        }
        return dir
    }

    fun rotateImageIfRequired(img: Bitmap, path: String): Bitmap {
        val ei = ExifInterface(path)
        val orientation = ei.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_UNDEFINED
        )

        return when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> rotateImage(img, 90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> rotateImage(img, 180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> rotateImage(img, 270f)
            else -> img
        }
    }

    private fun rotateImage(img: Bitmap, degree: Float): Bitmap {
        val matrix = Matrix()
        matrix.postRotate(degree)
        return Bitmap.createBitmap(img, 0, 0, img.width, img.height, matrix, true)
    }

    fun transformBoundingBox(
        boundingBox: Rect,
        imageWidth: Int,
        imageHeight: Int,
        rotationDegrees: Int,
        previewView: PreviewView
    ): Rect {
        // Get previewView dimensions
        val previewWidth = previewView.width.toFloat()
        val previewHeight = previewView.height.toFloat()

        // Calculate scale factors
        val scaleX = previewWidth / imageWidth.toFloat()
        val scaleY = previewHeight / imageHeight.toFloat()
        val scale = min(scaleX, scaleY) // Maintain aspect ratio

        // Adjust for rotation
        var left = boundingBox.left.toFloat()
        var top = boundingBox.top.toFloat()
        var right = boundingBox.right.toFloat()
        var bottom = boundingBox.bottom.toFloat()

        when (rotationDegrees) {
            90 -> {
                val tempLeft = left
                left = bottom
                bottom = imageWidth - tempLeft
                val tempRight = right
                right = top
                top = imageWidth - tempRight
            }
            180 -> {
                left = imageWidth - right
                right = imageWidth - left
                top = imageHeight - bottom
                bottom = imageHeight - top
            }
            270 -> {
                val tempLeft = left
                left = imageHeight - bottom
                bottom = tempLeft
                val tempRight = right
                right = imageHeight - top
                top = tempRight
            }
        }

        // Apply scaling
        left *= scale
        top *= scale
        right *= scale
        bottom *= scale

        // Center the bounding box if the preview is letterboxed
        val offsetX = (previewWidth - imageWidth * scale) / 2
        val offsetY = (previewHeight - imageHeight * scale) / 2
        left += offsetX
        right += offsetX
        top += offsetY
        bottom += offsetY

        return Rect(left.toInt(), top.toInt(), right.toInt(), bottom.toInt())
    }
}





//cameraController.setImageAnalysisAnalyzer(this.mainExecutor) { imageProxy ->
//    val mediaImage = imageProxy.image
//    val rotation = imageProxy.imageInfo.rotationDegrees
//
//    if (mediaImage != null) {
//        val inputImage = InputImage.fromMediaImage(mediaImage, rotation)
//
//        objectDetector.process(inputImage)
//            .addOnSuccessListener { objects ->
//                val boundingBox = objects.firstOrNull()?.boundingBox
//
//                if (boundingBox != null) {
//                    previewView.overlay.clear()
//                    previewView.overlay.add(ObjectDetectionDrawable(objects.first()))
//
//                    val isInside = rectRegion.contains(boundingBox)
//
//                    if (isInside) {
//                        Log.d("debug ==>", "object is inside the rect")
//                        captureGuideDrawable.setValid()
//                        viewBinding.imageCaptureButton.visibility = View.VISIBLE
//
//                        try {
//                            val fullBitmap = mediaImage.toBitmap(rotation)
//                            val safeRect = Rect(
//                                boundingBox.left.coerceIn(0, fullBitmap.width),
//                                boundingBox.top.coerceIn(0, fullBitmap.height),
//                                boundingBox.right.coerceIn(0, fullBitmap.width),
//                                boundingBox.bottom.coerceIn(0, fullBitmap.height)
//                            )
//
//                            if (safeRect.width() > 0 && safeRect.height() > 0) {
//                                val cropped = Bitmap.createBitmap(
//                                    fullBitmap,
//                                    safeRect.left,
//                                    safeRect.top,
//                                    safeRect.width(),
//                                    safeRect.height()
//                                )
//
//                                val grayscale = cropped.toGrayscale()
//
//                                val mat = Mat()
//                                Utils.bitmapToMat(grayscale, mat)
//
//                                val laplacian = Mat()
//                                Imgproc.Laplacian(mat, laplacian, CvType.CV_64F)
//
//                                val stddev = MatOfDouble()
//                                val mean = MatOfDouble()
//                                Core.meanStdDev(laplacian, mean, stddev)
//
//                                val variance = stddev[0, 0][0] * stddev[0, 0][0]
//
//                                if (variance < blurThreshold) {
//                                    Log.d("Debug ==>", "BLUR detected!")
//                                    viewBinding.imageCaptureButton.visibility =
//                                        View.GONE
//                                    viewBinding.tvImageBlur.visibility = View.VISIBLE
//
//                                    viewBinding.imageCaptureButton.setOnClickListener {}
//
//                                    captureGuideDrawable.setInvalid()
//                                } else {
//                                    viewBinding.imageCaptureButton.visibility =
//                                        View.VISIBLE
//                                    viewBinding.tvImageBlur.visibility = View.GONE
//
//                                    captureGuideDrawable.setValid()
//
//                                    viewBinding.imageCaptureButton.setOnClickListener {
//                                        val outputCaptureOptions =
//                                            ImageCapture.OutputFileOptions
//                                                .Builder(capturedImageData.storageImageFile)
//                                                .build()
//                                        cameraController.takePicture(
//                                            outputCaptureOptions,
//                                            this.mainExecutor,
//                                            object : ImageCapture.OnImageSavedCallback {
//                                                override fun onImageSaved(
//                                                    outputFileResults: ImageCapture.OutputFileResults,
//                                                ) {
//                                                    navigateToImageAnalyzer(
//                                                        outputFileResults.savedUri?.path.orEmpty()
//                                                    )
//                                                }
//
//                                                override fun onError(exception: ImageCaptureException) {
//                                                    Log.e(
//                                                        "Debug ==>",
//                                                        "Image capture error $exception"
//                                                    )
//                                                }
//                                            })
//                                    }
//                                }
//                            }
//                        } catch (e: Exception) {
//                            Log.e("Analyzer", "Bitmap processing error: ${e.message}")
//                            captureGuideDrawable.setInvalid()
//                        }
//                    } else {
//                        Log.d("debug ==>", "object is outside the rect")
//
//                        captureGuideDrawable.setInvalid()
//                        viewBinding.imageCaptureButton.visibility = View.GONE
//                        captureGuideDrawable.setInvalid()
//
//                    }
//
//                } else {
//                    captureGuideDrawable.setInvalid()
//                    Log.d("debug ==>", "no detected object")
//                    viewBinding.imageCaptureButton.visibility = View.GONE
//                }
//            }
//            .addOnFailureListener {
//                Log.d("Analyzer", "MLKit failure: $it")
//                captureGuideDrawable.setValid()
//            }
//            .addOnCompleteListener {
//                imageProxy.close()
//            }
//    } else {
//        imageProxy.close()
//    }
//}
//}