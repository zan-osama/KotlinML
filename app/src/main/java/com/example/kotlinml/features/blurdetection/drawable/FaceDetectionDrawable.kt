package com.example.kotlinml.features.blurdetection.drawable

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.drawable.Drawable
import com.example.kotlinml.features.blurdetection.BlurDetectionViewModel

class FaceDetectionDrawable(private val blurDetectionViewModel: BlurDetectionViewModel) : Drawable() {
    private val boundingRectPaint = Paint().apply {
        style = Paint.Style.STROKE
        color = Color.YELLOW
        strokeWidth = 5F
        alpha = 200
    }

    private val contentRectPaint = Paint().apply {
        style = Paint.Style.FILL
        color = Color.YELLOW
        alpha = 255
    }

    private val contentTextPaint = Paint().apply {
        color = Color.DKGRAY
        alpha = 255
        textSize = 36F
    }

    private val contentPadding = 25
    private var textWidth = contentTextPaint.measureText(blurDetectionViewModel.qrContent).toInt()

    private val faceRect = blurDetectionViewModel.boundingRect

    override fun draw(canvas: Canvas) {
        canvas.drawRect(faceRect, boundingRectPaint)
        canvas.drawRect(
            Rect(
                faceRect.left,
                faceRect.bottom + contentPadding / 2,
                faceRect.left + textWidth + contentPadding * 2,
                faceRect.bottom + contentTextPaint.textSize.toInt() + contentPadding
            ),
            contentRectPaint
        )

        canvas.drawText(
            blurDetectionViewModel.qrContent,
            (blurDetectionViewModel.boundingRect.left + contentPadding).toFloat(),
            (blurDetectionViewModel.boundingRect.bottom + contentPadding*2).toFloat(),
            contentTextPaint
        )
    }

    override fun setAlpha(alpha: Int) {
        boundingRectPaint.alpha = alpha
        contentRectPaint.alpha = alpha
        contentTextPaint.alpha = alpha
    }

    override fun setColorFilter(colorFiter: ColorFilter?) {
        boundingRectPaint.colorFilter = colorFilter
        contentRectPaint.colorFilter = colorFilter
        contentTextPaint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    private fun drawLeftEye(canvas: Canvas) {
//        val leftEyePointF = cameraViewModel.leftEyePointF
//        val rect = RectF(leftEyePointF?.y)
//        return canvas.drawRect(
//            ,
//            contentRectPaint
//        )
    }
}