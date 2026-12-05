package com.example.lifequest.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.example.lifequest.data.RegionCatalog
import com.example.lifequest.model.AdventureProgress
import com.example.lifequest.model.AdventureRegion
import kotlin.math.hypot
import kotlin.math.min


class AdventureMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val paint =
        Paint(Paint.ANTI_ALIAS_FLAG)

    private val regions =
        RegionCatalog.regions

    private var adventureProgress:
            AdventureProgress? = null

    private var selectedRegionId =
        RegionCatalog.STARTER_REGION_ID

    var onRegionSelected:
            ((AdventureRegion) -> Unit)? = null

    private val mapWidth = 340f
    private val mapHeight = 440f

    private val worldMap: Drawable? by lazy {

        val resourceId =
            RegionArtwork.getWorldMap(context)

        if (resourceId != 0) {

            ContextCompat.getDrawable(
                context,
                resourceId
            )

        } else {

            null
        }
    }


    init {
        isClickable = true

        contentDescription =
            "Adventure world map. " +
                    "Select a region using the map " +
                    "or the region selector below."
    }

    fun setProgress(
        progress: AdventureProgress
    ) {

        adventureProgress = progress

        invalidate()
    }

    fun selectRegion(regionId: String) {

        selectedRegionId = regionId

        invalidate()
    }

    private fun getMapScale(): Float {

        return min(
            width / mapWidth,
            height / mapHeight
        )
    }

    private fun regionX(
        region: AdventureRegion
    ): Float {

        return region.mapX * mapWidth
    }

    private fun regionY(
        region: AdventureRegion
    ): Float {

        return region.mapY * mapHeight
    }

    override fun onDraw(canvas: Canvas) {

        super.onDraw(canvas)

        val scale = getMapScale()

        if (scale <= 0f) return

        val offsetX =
            (width - mapWidth * scale) / 2f

        val offsetY =
            (height - mapHeight * scale) / 2f

        canvas.save()

        canvas.translate(offsetX, offsetY)

        canvas.scale(scale, scale)

        val background = RectF(
            0f, 0f,
            mapWidth, mapHeight
        )

        val clipPath = Path().apply {
            addRoundRect(
                background,
                12f,
                12f,
                Path.Direction.CW
            )
        }

        canvas.clipPath(clipPath)

        val mapArtwork = worldMap

        if (mapArtwork != null) {

            mapArtwork.setBounds(
                0,
                0,
                mapWidth.toInt(),
                mapHeight.toInt()
            )

            mapArtwork.draw(canvas)

            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#18151B19")

            canvas.drawRect(
                0f,
                0f,
                mapWidth,
                mapHeight,
                paint
            )

        } else {

            drawTerrain(canvas)

            drawRiver(canvas)

            drawDecorations(canvas)
        }

        drawRegionPaths(canvas)

        regions.forEach { region ->

            drawRegion(canvas, region)
        }

        canvas.restore()
    }

    private fun drawTerrain(canvas: Canvas) {

        paint.style = Paint.Style.FILL

        paint.color = Color.parseColor("#C8B58B")

        canvas.drawRect(
            0f, 0f, mapWidth, mapHeight, paint
        )

        paint.color = Color.parseColor("#A4B9B0")

        canvas.drawRect(
            0f, 0f, mapWidth, 110f, paint
        )

        paint.color = Color.parseColor("#B29D7C")

        canvas.drawRect(
            0f, 110f, mapWidth, 210f, paint
        )

        paint.color = Color.parseColor("#82966E")

        canvas.drawRect(
            0f, 210f, mapWidth, 345f, paint
        )

        paint.color = Color.parseColor("#B4BC86")

        canvas.drawRect(
            0f, 345f, mapWidth, mapHeight, paint
        )
    }

    private fun drawRiver(canvas: Canvas) {

        val river = Path().apply {

            moveTo(310f, 0f)

            cubicTo(
                260f, 85f,
                325f, 140f,
                290f, 220f
            )

            cubicTo(
                240f, 310f,
                310f, 360f,
                280f, 440f
            )
        }

        paint.color = Color.parseColor("#719BA6")

        paint.style = Paint.Style.STROKE

        paint.strokeWidth = 13f

        paint.strokeCap = Paint.Cap.ROUND

        canvas.drawPath(river, paint)

        paint.style = Paint.Style.FILL
    }

    private fun drawDecorations(
        canvas: Canvas
    ) {

        drawMountain(canvas, 28f, 32f)
        drawMountain(canvas, 68f, 48f)
        drawMountain(canvas, 125f, 22f)
        drawMountain(canvas, 280f, 65f)
        drawMountain(canvas, 310f, 105f)

        drawTree(canvas, 28f, 255f)
        drawTree(canvas, 55f, 292f)
        drawTree(canvas, 165f, 320f)
        drawTree(canvas, 275f, 250f)
        drawTree(canvas, 188f, 245f)
        drawTree(canvas, 125f, 370f)
        drawTree(canvas, 35f, 405f)
    }

    private fun drawMountain(
        canvas: Canvas,
        x: Float,
        y: Float
    ) {

        paint.style = Paint.Style.FILL

        val mountain = Path().apply {

            moveTo(x - 23f, y + 30f)

            lineTo(x, y - 15f)

            lineTo(x + 23f, y + 30f)

            close()
        }

        paint.color = Color.parseColor("#7E827A")

        canvas.drawPath(mountain, paint)

        val snow = Path().apply {

            moveTo(x - 9f, y + 3f)

            lineTo(x, y - 15f)

            lineTo(x + 10f, y + 3f)

            lineTo(x + 2f, y)

            lineTo(x - 3f, y + 5f)

            close()
        }

        paint.color = Color.parseColor("#E5E4DC")

        canvas.drawPath(snow, paint)
    }

    private fun drawTree(
        canvas: Canvas,
        x: Float,
        y: Float
    ) {

        paint.style = Paint.Style.FILL

        paint.color = Color.parseColor("#70583C")

        canvas.drawRect(
            x - 3f, y,
            x + 3f, y + 19f,
            paint
        )

        val tree = Path().apply {

            moveTo(x, y - 23f)

            lineTo(x - 13f, y + 1f)

            lineTo(x - 6f, y + 1f)

            lineTo(x - 17f, y + 14f)

            lineTo(x + 17f, y + 14f)

            lineTo(x + 6f, y + 1f)

            lineTo(x + 13f, y + 1f)

            close()
        }

        paint.color = Color.parseColor("#496B48")

        canvas.drawPath(tree, paint)
    }

    private fun drawRegionPaths(
        canvas: Canvas
    ) {

        paint.style = Paint.Style.STROKE

        paint.strokeCap = Paint.Cap.ROUND

        for (i in 0 until regions.lastIndex) {

            val first = regions[i]

            val second = regions[i + 1]

            val connected =
                adventureProgress?.isUnlocked(second) == true

            val startX = regionX(first)
            val startY = regionY(first)

            val endX = regionX(second)
            val endY = regionY(second)

            val route = Path().apply {

                moveTo(startX, startY)

                cubicTo(
                    startX,
                    (startY + endY) / 2f,
                    endX,
                    (startY + endY) / 2f,
                    endX,
                    endY
                )
            }

            // Dark outline

            paint.pathEffect = null

            paint.strokeWidth = 7f

            paint.color =
                Color.parseColor("#88202620")

            canvas.drawPath(route, paint)

            // Visible route

            paint.strokeWidth =
                if (connected) 4f else 3f

            paint.color = Color.parseColor(
                if (connected)
                    "#E8CB85"
                else
                    "#A6A08E"
            )

            paint.pathEffect = DashPathEffect(
                floatArrayOf(7f, 6f),
                0f
            )

            canvas.drawPath(route, paint)
        }

        paint.pathEffect = null

        paint.style = Paint.Style.FILL
    }

    private fun drawRegion(
        canvas: Canvas,
        region: AdventureRegion
    ) {

        val x = regionX(region)

        val y = regionY(region)

        val unlocked =
            adventureProgress?.isUnlocked(region)
                ?: (region.id ==
                        RegionCatalog.STARTER_REGION_ID)

        val conquered =
            adventureProgress?.isConquered(region) == true

        val current =
            adventureProgress?.isCurrent(region) == true

        val selected =
            selectedRegionId == region.id

        paint.style = Paint.Style.FILL

        paint.color = Color.parseColor(
            when {
                conquered -> "#293D2D"
                unlocked -> "#202A23"
                else -> "#41443F"
            }
        )

        canvas.drawCircle(
            x, y, 20f, paint
        )

        paint.style = Paint.Style.STROKE

        paint.strokeWidth = 2f

        paint.color = Color.parseColor(
            when {
                conquered -> "#85B77B"
                unlocked -> "#D4AF63"
                else -> "#92958B"
            }
        )
        canvas.drawCircle(
            x, y, 20f, paint
        )

        if (selected) {

            paint.strokeWidth = 3f

            paint.color =
                Color.parseColor("#FFF1BA")

            canvas.drawCircle(
                x, y, 26f, paint
            )
        }

        paint.style = Paint.Style.FILL

        paint.color = Color.WHITE

        paint.textAlign =
            Paint.Align.CENTER

        paint.typeface =
            Typeface.DEFAULT

        paint.textSize = 24f

        canvas.drawText(
            region.symbol,
            x,
            y + 8f,
            paint
        )

        // Region name

        paint.textSize = 10f

        paint.typeface =
            Typeface.DEFAULT_BOLD

        val labelWidth =
            paint.measureText(region.name) + 12f

        paint.color =
            Color.parseColor("#EE151B19")

        canvas.drawRoundRect(
            x - labelWidth / 2f,
            y + 25f,
            x + labelWidth / 2f,
            y + 42f,
            4f,
            4f,
            paint
        )

        paint.color =
            Color.parseColor("#F1E8D2")

        canvas.drawText(
            region.name,
            x,
            y + 37f,
            paint
        )

        // Region status badge

        paint.color = Color.parseColor(
            when {
                conquered -> "#537C49"
                unlocked -> "#95763E"
                else -> "#777365"
            }
        )

        canvas.drawCircle(
            x + 18f,
            y - 16f,
            10f,
            paint
        )

        paint.color = Color.WHITE

        paint.textSize = 11f

        val status = when {

            conquered -> "✓"

            unlocked -> "★"

            else -> "🔒"
        }

        canvas.drawText(
            status,
            x + 18f,
            y - 12f,
            paint
        )

        // Current location pointer

        if (current) {

            val pointer = Path().apply {

                moveTo(x - 7f, y - 32f)

                lineTo(x + 7f, y - 32f)

                lineTo(x, y - 23f)

                close()
            }

            paint.color =
                Color.parseColor("#FFF1BA")

            canvas.drawPath(pointer, paint)
        }
    }

    override fun onTouchEvent(
        event: MotionEvent
    ): Boolean {

        if (event.action == MotionEvent.ACTION_DOWN) {
            return true
        }

        if (event.action == MotionEvent.ACTION_UP) {

            val scale = getMapScale()

            if (scale <= 0f) return false

            val offsetX =
                (width - mapWidth * scale) / 2f

            val offsetY =
                (height - mapHeight * scale) / 2f

            val touchX =
                (event.x - offsetX) / scale

            val touchY =
                (event.y - offsetY) / scale

            val nearestRegion =
                regions.minByOrNull { region ->

                    hypot(
                        touchX - regionX(region),
                        touchY - regionY(region)
                    )
                }

            if (nearestRegion != null) {

                val distance = hypot(
                    touchX - regionX(nearestRegion),
                    touchY - regionY(nearestRegion)
                )

                if (distance <= 32f) {

                    selectRegion(nearestRegion.id)

                    onRegionSelected?.invoke(
                        nearestRegion
                    )

                    performClick()
                }
            }

            return true
        }

        return true
    }

    override fun performClick(): Boolean {

        super.performClick()

        return true
    }
}