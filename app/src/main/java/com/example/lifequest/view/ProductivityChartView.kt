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
import kotlin.math.ceil

class ProductivityChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint =
        Paint(Paint.ANTI_ALIAS_FLAG)

    private var entries:
            List<ChartEntry> = emptyList()

    private val gold =
        Color.parseColor("#D4AF63")

    private val green =
        Color.parseColor("#85B77B")

    private val secondary =
        Color.parseColor("#A9B6A6")

    private val gridColor =
        Color.parseColor("#49554C")

    private val density =
        resources.displayMetrics.density

    fun setEntries(data: List<ChartEntry>) {

        entries = data

        contentDescription =
            if (data.isEmpty()) {

                "No activity data"

            } else {

                data.joinToString(", ") {
                    "${it.label}: ${it.value} completions"
                }
            }

        invalidate()
    }

    override fun onDraw(canvas: Canvas) {

        super.onDraw(canvas)

        if (
            entries.isEmpty() ||
            entries.all { it.value == 0 }
        ) {

            paint.color = secondary

            paint.textSize = 14f * density

            paint.textAlign = Paint.Align.CENTER

            canvas.drawText(
                "No completed quests in this period",
                width / 2f,
                height / 2f,
                paint
            )

            return
        }

        val left = 32f * density

        val right = width - 8f * density

        val top = 22f * density

        val bottom = height - 30f * density

        val chartWidth = right - left

        val chartHeight = bottom - top

        if (chartWidth <= 0f || chartHeight <= 0f) {
            return
        }

        val maximum =
            entries.maxOf {
                it.value
            }.coerceAtLeast(1)

        val step =
            ceil(maximum / 4.0)
                .toInt()
                .coerceAtLeast(1)

        val axisMaximum = step * 4

        paint.textSize = 10f * density

        paint.typeface = Typeface.DEFAULT

        paint.strokeWidth = density

        for (i in 0..4) {

            val value = i * step

            val y =
                bottom -
                        chartHeight * value / axisMaximum

            paint.color = gridColor

            canvas.drawLine(
                left,
                y,
                right,
                y,
                paint
            )

            paint.color = secondary

            paint.textAlign = Paint.Align.RIGHT

            canvas.drawText(
                value.toString(),
                left - 5f * density,
                y + 3f * density,
                paint
            )
        }

        val slotWidth =
            chartWidth / entries.size

        val barWidth =
            slotWidth * 0.65f

        val labelInterval =
            ceil(entries.size / 7.0)
                .toInt()
                .coerceAtLeast(1)

        entries.forEachIndexed { index, entry ->

            val x =
                left + slotWidth * (index + 0.5f)

            val barHeight =
                chartHeight *
                        entry.value / axisMaximum

            val barTop =
                bottom - barHeight

            paint.color =
                if (entry.value == maximum) {
                    gold
                } else {
                    green
                }

            val bar = RectF(
                x - barWidth / 2,
                barTop,
                x + barWidth / 2,
                bottom
            )

            canvas.drawRoundRect(
                bar,
                3f * density,
                3f * density,
                paint
            )

            paint.textAlign = Paint.Align.CENTER

            paint.textSize = 10f * density

            if (
                entry.value > 0 &&
                entries.size <= 12
            ) {

                paint.color = secondary

                canvas.drawText(
                    entry.value.toString(),
                    x,
                    barTop - 4f * density,
                    paint
                )
            }

            if (index % labelInterval == 0) {

                paint.color = secondary

                canvas.drawText(
                    entry.label,
                    x,
                    bottom + 18f * density,
                    paint
                )
            }
        }
    }
}