package com.example.kotlinml.extension

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.util.Log
import androidx.core.graphics.createBitmap
import com.example.kotlinml.features.blurdetection.BlurDetectionActivity.Companion.CAMERA_EXTRA
import com.example.kotlinml.features.imageanalyzer.ImageAnalyzerActivity
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


fun Bitmap.toGrayscale(): Bitmap {
    val width = this.width
    val height = this.height
    val bmpGrayscale = createBitmap(width, height)
    val canvas = Canvas(bmpGrayscale)
    val paint = Paint()
    val colorMatrix = ColorMatrix()
    colorMatrix.setSaturation(0f)
    val colorFilter = ColorMatrixColorFilter(colorMatrix)
    paint.colorFilter = colorFilter
    canvas.drawBitmap(this, 0f, 0f, paint)
    return bmpGrayscale
}

suspend fun Bitmap.saveBitmapToFile(file: File) {
    withContext(Dispatchers.IO) {
        FileOutputStream(file).use { out ->
            this@saveBitmapToFile.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
    }
}