package com.devapp.xgame.utils.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.util.AttributeSet
import android.view.View

class FaceMeshView(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {

    private var facePoints: List<Pair<PointF, Int>> = listOf()

    private val pointPaint = Paint().apply {
        color = Color.RED
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val textPaint = Paint().apply {
        color = Color.BLACK
        textSize = 5f
        isAntiAlias = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Thiết lập tỷ lệ phóng to (ví dụ: phóng to 2.5 lần)
        val scaleFactor = 5f
        canvas.save() // Lưu trạng thái hiện tại của canvas
        // Phóng to canvas theo tỷ lệ (scaleFactor)
        canvas.scale(scaleFactor, scaleFactor)

        // Vẽ các điểm và chỉ số trên canvas
        facePoints.forEach { (point, index) ->
            canvas.drawCircle(point.x, point.y, 1f, pointPaint)
            canvas.drawText(index.toString(), point.x, point.y - 2f, textPaint)
        }

        canvas.restore() // Khôi phục lại trạng thái ban đầu của canvas
    }

    /**
     * Thiết lập danh sách điểm và chỉ số.
     * @param pointsWithIndices: Danh sách `Pair<PointF, Int>` chứa tọa độ điểm và chỉ số.
     */
    fun setFacePointsList(pointsWithIndices: List<Pair<PointF, Int>>) {
        facePoints = pointsWithIndices
        invalidate() // Yêu cầu vẽ lại
    }
}
