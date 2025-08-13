package com.example.kotlinml.features.guidedcapture.drawable

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Region
import android.graphics.drawable.Drawable
import android.util.Log
import android.view.MotionEvent
import android.view.View
import kotlin.math.pow
import kotlin.math.sqrt

class PointerDrawable : Drawable() {
    private var x = -1f
    private var y = -1f
    private val paint = Paint().apply {
        color = Color.RED
        style = Paint.Style.FILL
    }
    private val radius = 50f

    override fun draw(canvas: Canvas) {
        if (x < 0 || y < 0) {
            x = bounds.centerX().toFloat()
            y = bounds.centerY().toFloat()
        }

        canvas.drawCircle(x, y, radius, paint)
    }

    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
        invalidateSelf()
    }

    fun getRegion(): Region {
        return Region((x - radius).toInt(), (y - radius).toInt(), (x + radius).toInt(), (y + radius).toInt())
    }

    fun movePointerTo(x: Float, y: Float) {
        this.x = x
        this.y = y
        invalidateSelf()
    }
    fun makeDraggable(view: View) {
        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    // Check if the touch event is within the circle
                    val distance = sqrt(
                        (event.x - x).toDouble().pow(2.0) +
                                (event.y - y).toDouble().pow(2.0)
                    )
                    distance <= radius
                }
                MotionEvent.ACTION_MOVE -> {
                    movePointerTo(event.x, event.y)
                    true
                }
                else -> false
            }
        }
    }
}