package com.devapp.xgame.utils.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.renderscript.Allocation
import android.renderscript.Element
import android.renderscript.RenderScript
import android.renderscript.ScriptIntrinsicBlur
import android.util.AttributeSet
import android.view.View
import androidx.annotation.RequiresApi

class BlurView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private var blurRadius: Float = 16f
    private val blurPaint = Paint()
    private var renderScript: RenderScript? = null

    init {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            renderScript = RenderScript.create(context)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            applyBlurUsingRenderEffect()
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    fun applyBlurUsingRenderEffect(){
        val blurEffect = RenderEffect.createBlurEffect(
            blurRadius,
            blurRadius,
            Shader.TileMode.MIRROR
        )
        rootView.setRenderEffect(blurEffect)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            applyBlurUsingRenderEffect(canvas)
        } else {
            applyBlurUsingRenderScript(canvas)
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun applyBlurUsingRenderEffect(canvas: Canvas) {
        // Tạo hiệu ứng mờ bằng RenderEffect
        val blurEffect = RenderEffect.createBlurEffect(
            blurRadius,
            blurRadius,
            Shader.TileMode.CLAMP
        )

        setRenderEffect(blurEffect)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), blurPaint)
    }

    private fun applyBlurUsingRenderScript(canvas: Canvas) {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val bitmapCanvas = Canvas(bitmap)

        // Lưu nội dung phía dưới vào bitmap
        this.parent?.let {
            (it as View).draw(bitmapCanvas)
        }

        // Áp dụng hiệu ứng mờ với RenderScript
        val blurredBitmap = blurBitmap(bitmap)

        // Vẽ bitmap đã làm mờ lên Canvas chính
        canvas.drawBitmap(blurredBitmap, 0f, 0f, null)
    }

    private fun blurBitmap(bitmap: Bitmap): Bitmap {
        val outputBitmap = Bitmap.createBitmap(bitmap)

        val inputAllocation = Allocation.createFromBitmap(renderScript, bitmap)
        val outputAllocation = Allocation.createFromBitmap(renderScript, outputBitmap)

        val scriptIntrinsicBlur = ScriptIntrinsicBlur.create(renderScript, Element.U8_4(renderScript))
        scriptIntrinsicBlur.setRadius(blurRadius)
        scriptIntrinsicBlur.setInput(inputAllocation)
        scriptIntrinsicBlur.forEach(outputAllocation)

        outputAllocation.copyTo(outputBitmap)
        return outputBitmap
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        renderScript?.destroy() // Giải phóng RenderScript
    }
}