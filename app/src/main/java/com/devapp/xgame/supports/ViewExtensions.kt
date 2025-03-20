package com.devapp.xgame.supports

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.text.TextPaint
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import androidx.core.graphics.toColorInt

class ViewExtensions {
}

fun TextView.setGradientColors(vararg colors: Int) {
    val paint = this.paint
    val width = paint.measureText(this.text.toString())

    val shader = LinearGradient(
        0f, 0f, width, 0f,
        colors,
        null,
        Shader.TileMode.CLAMP
    )
    paint.shader = shader
    invalidate() // Ensure the TextView is redrawn with the gradient
}

fun TextView.setStrokeText(
    strokeColor: Int,
    strokeWidth: Float,
    textColor: Int
) {
    // Save the original TextView paint
    val textPaint = this.paint
    val originalText = this.text

    // Create a copy of TextPaint for stroke
    val strokePaint = TextPaint(textPaint)
    strokePaint.style = Paint.Style.STROKE
    strokePaint.strokeWidth = strokeWidth
    strokePaint.color = strokeColor

    // Set shadow layer if needed for better stroke visibility
    strokePaint.setShadowLayer(1f, 0f, 0f, Color.BLACK)

    // Create a Spannable to combine stroke and fill
    val spannableText = android.text.SpannableString(originalText)
    spannableText.setSpan(
        object : android.text.style.CharacterStyle() {
            override fun updateDrawState(tp: TextPaint) {
                tp.set(strokePaint)
            }
        },
        0,
        spannableText.length,
        android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
    )

    this.text = spannableText

    // Set fill color
    this.setTextColor(textColor)
}

@SuppressLint("ClickableViewAccessibility", "ObjectAnimatorBinding")
fun View.setButtonClickListener(listener: View.OnClickListener?) {
    val duration: Long = 300
    setOnTouchListener { _, motionEvent ->
        when (motionEvent.action) {
            MotionEvent.ACTION_DOWN -> {
                val colorDown = ObjectAnimator.ofArgb(
                    this,
                    "colorFilter",
                    "#202020".toColorInt(),
                    Color.TRANSPARENT
                )
                colorDown.duration = duration
                val colorChange = AnimatorSet()
                colorChange.play(colorDown)
                colorChange.addListener(object : Animator.AnimatorListener {
                    override fun onAnimationStart(animation: Animator) {}
                    override fun onAnimationEnd(animation: Animator) {
                        listener?.onClick(this@setButtonClickListener)
                    }

                    override fun onAnimationCancel(animation: Animator) {
                        listener?.onClick(this@setButtonClickListener)
                    }

                    override fun onAnimationRepeat(animation: Animator) {}
                })
                colorChange.start()
                false
            }

            else -> false
        }
    }
}

fun View.setViewSize(width: Int, height: Int) {
    val widthInPx = (width * resources.displayMetrics.density).toInt()
    val heightInPx = (height * resources.displayMetrics.density).toInt()
    val params = this.layoutParams
    params.width = widthInPx
    params.height = heightInPx
    this.layoutParams = params
}

fun View.toBitmap(): Bitmap {
    return try {
        val bitmap = Bitmap.createBitmap(this.width, this.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        this.draw(canvas)
        bitmap
    } catch (e: Exception) {
        e.printStackTrace()
        Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    }
}

fun Bitmap.cropByView(targetView: View, parentView: View): Bitmap {
    val location = IntArray(2)
    targetView.getLocationInWindow(location)
    val parentLocation = IntArray(2)
    parentView.getLocationInWindow(parentLocation)
    val x = location[0] - parentLocation[0]
    val y = location[1] - parentLocation[1]
    val width = targetView.width
    val height = targetView.height
    return try {
        Bitmap.createBitmap(this, x, y, width, height)
    } catch (e: IllegalArgumentException) {
        e.printStackTrace()
        Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
    }
}

fun createBitmapFromViewBounds(view: View, activity: Activity): Bitmap {
    val location = IntArray(2)
    view.getLocationOnScreen(location)
    val x = location[0]
    val y = location[1]
    val width = view.width
    val height = view.height

    val rootView = activity.window.decorView.rootView
    rootView.isDrawingCacheEnabled = true
    val fullBitmap = Bitmap.createBitmap(rootView.drawingCache)
    rootView.isDrawingCacheEnabled = false
    rootView.destroyDrawingCache()

    return Bitmap.createBitmap(fullBitmap, x, y, width, height)
}