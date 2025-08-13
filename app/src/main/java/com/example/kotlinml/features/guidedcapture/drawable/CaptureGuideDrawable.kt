package com.example.kotlinml.features.guidedcapture.drawable

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Region
import android.graphics.drawable.Drawable

class CaptureGuideDrawable() : Drawable() {

    private var region: Region? = null

    private val rectanglePaint = Paint().apply {
        style = Paint.Style.STROKE
        color = Color.RED
        alpha = 255
        strokeWidth = 6f
    }

    private val backgroundPaint = Paint().apply {
        style = Paint.Style.FILL
        color = Color.BLACK
        alpha = (255 * 0.7).toInt()
    }

    override fun draw(canvas: Canvas) {
        drawTransparentBackground(canvas)
        drawRectangle(canvas)
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    override fun setAlpha(alpha: Int) {
        rectanglePaint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
       rectanglePaint.colorFilter = colorFilter
    }

    fun updateRegion(width: Int, height: Int) {
        val centerX = width / 2f
        val centerY = height / 2f
        val rectWidth = width * 0.8f
        val rectHeight = height * 0.5f

        val rect = RectF(centerX - rectWidth / 2, centerY - rectHeight / 2,
            centerX + rectWidth / 2, centerY + rectHeight / 2)

        val path = Path()
        path.addRect(rect, Path.Direction.CW)

        region = Region()
        region?.setPath(path, Region(0, 0, width, height))
    }

    private fun drawRectangle(canvas: Canvas) {
        val centerX = canvas.width / 2f
        val centerY = canvas.height / 2f
        val rectWidth = canvas.width * 0.8f
        val rectHeight = canvas.height * 0.5f

        val rect = RectF(centerX - rectWidth / 2, centerY - rectHeight / 2,
            centerX + rectWidth / 2, centerY + rectHeight / 2)

        val path = Path()
        path.addRect(rect, Path.Direction.CW)
        region = Region()
        region?.setPath(path, Region(canvas.clipBounds))
        canvas.drawRect(rect, rectanglePaint)
    }

    private fun drawTransparentBackground(canvas: Canvas) {
        val centerX = canvas.width / 2f
        val centerY = canvas.height / 2f
        val rectWidth = canvas.width * 0.8f
        val rectHeight = canvas.height * 0.5f

        val rect =RectF(centerX - rectWidth / 2, centerY - rectHeight / 2,
            centerX + rectWidth / 2, centerY + rectHeight / 2)

        val path = Path()
        path.addRect(0f, 0f, canvas.width.toFloat(), canvas.height.toFloat(), Path.Direction.CW)
        path.addRect(rect, Path.Direction.CCW)

        canvas.drawPath(path, backgroundPaint)
    }

    fun getRegion(): Region {
        return region ?: Region()
    }

    fun setInvalid() {
        rectanglePaint.apply {
            color = Color.RED
            alpha = 255
        }
        invalidateSelf()
    }

    fun setValid() {
        rectanglePaint.apply {
            color = Color.GREEN
            alpha = 255
        }
        invalidateSelf()
    }
}