package com.example.lifequest.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import com.example.lifequest.model.ChartEntry
import kotlin.math.min

class CategoryChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint =
        Paint(Paint.ANTI_ALIAS_FLAG)

    private var entries:
            List<ChartEntry> = emptyList()

    private val density =
        resources.displayMetrics.density

    companion object {

        fun getCategoryColor(label: String): Int {

            return Color.parseColor(
                when (label.lowercase()) {

                    "strength" -> "#C85555"

                    "knowledge" -> "#6495C9"

                    "discipline" -> "#D4AF63"

                    "endurance" -> "#85B77B"

                    "vitality" -> "#EC9AB5"

                    "creativity" -> "#A78BFA"

                    else -> "#A9B6A6"
                }
            )
        }
    }

    fun setEntries(data: List<ChartEntry>) {

        entries = data.filter {
            it.value > 0
        }

        contentDescription =
            if (entries.isEmpty()) {

                "No category data"

            } else {

                entries.joinToString(", ") {
                    "${it.label}: ${it.value} quests"
                }
            }

        invalidate()
    }

    override fun onDraw(canvas: Canvas) {

        super.onDraw(canvas)

        val centerX = width / 2f

        val centerY = height / 2f

        val radius =
            min(width, height) * 0.36f

        if (radius <= 0f) return

        val total =
            entries.sumOf {
                it.value
            }

        val bounds = RectF(
            centerX - radius,
            centerY - radius,
            centerX + radius,
            centerY + radius
        )

        paint.style = Paint.Style.STROKE

        paint.strokeWidth = radius * 0.38f

        paint.strokeCap = Paint.Cap.BUTT

        if (total == 0) {

            paint.color =
                Color.parseColor("#344238")

            canvas.drawCircle(
                centerX,
                centerY,
                radius,
                paint
            )

        } else {

            var startAngle = -90f

            entries.forEach { entry ->

                val sweep =
                    entry.value * 360f / total

                paint.color =
                    getCategoryColor(entry.label)

                canvas.drawArc(
                    bounds,
                    startAngle,
                    sweep,
                    false,
                    paint
                )

                startAngle += sweep
            }
        }

        paint.style = Paint.Style.FILL

        paint.color =
            Color.parseColor("#F1E8D2")

        paint.typeface = Typeface.DEFAULT_BOLD

        paint.textAlign = Paint.Align.CENTER

        paint.textSize = 28f * density

        canvas.drawText(
            total.toString(),
            centerX,
            centerY + 5f * density,
            paint
        )

        paint.color =
            Color.parseColor("#A9B6A6")

        paint.typeface = Typeface.DEFAULT

        paint.textSize = 12f * density

        canvas.drawText(
            "Quests",
            centerX,
            centerY + 24f * density,
            paint
        )
    }
}