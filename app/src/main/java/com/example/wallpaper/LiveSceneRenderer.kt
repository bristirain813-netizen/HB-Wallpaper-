package com.example.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import androidx.core.content.res.ResourcesCompat
import com.example.model.ClockCustomization
import com.example.model.ClockFillStyle
import com.example.model.ClockFontStyle
import com.example.model.DepthMaskShapeType
import com.example.model.DepthWallpaperItem
import com.example.model.ProceduralSceneType
import com.example.model.WallpaperCatalog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared native Canvas renderer used by both DepthXWallpaperService (live OS wallpaper)
 * and WallpaperApplyHelper (static high-res bitmap export).
 */
class LiveSceneRenderer(private val context: Context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
    }
    private val strokeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        style = Paint.Style.STROKE
    }
    private val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.14f
    }
    private val destRect = RectF()

    private val typefaceCache = mutableMapOf<Int, Typeface?>()
    private var cachedBitmapKey: String? = null
    private var cachedBitmap: Bitmap? = null

    private data class Particle(val x: Float, val y: Float, val speed: Float, val radius: Float, val alpha: Float, val phase: Float)

    private val particles = List(28) { idx ->
        val seed = (idx + 1) * 37
        Particle(
            x = ((seed * 73) % 1000) / 1000f,
            y = ((seed * 41) % 1000) / 1000f,
            speed = 0.008f + ((seed * 19) % 100) / 5500f,
            radius = 1.2f + ((seed * 29) % 100) / 42f,
            alpha = 0.22f + ((seed * 53) % 100) / 160f,
            phase = ((seed * 17) % 360) * (PI.toFloat() / 180f)
        )
    }

    fun release() {
        cachedBitmap?.recycle()
        cachedBitmap = null
        cachedBitmapKey = null
    }

    private fun getTypeface(fontStyle: ClockFontStyle): Typeface {
        val cached = typefaceCache[fontStyle.fontRes]
        if (cached != null) return cached
        val loaded = runCatching { ResourcesCompat.getFont(context, fontStyle.fontRes) }.getOrNull()
            ?: Typeface.DEFAULT_BOLD
        typefaceCache[fontStyle.fontRes] = loaded
        return loaded
    }

    private fun getBitmapFor(
        item: DepthWallpaperItem,
        customUri: String?,
        targetW: Int,
        targetH: Int
    ): Bitmap? {
        val key = if (item.isCustomPhoto && !customUri.isNullOrBlank()) {
            "uri:$customUri"
        } else if (item.imageRes != null) {
            "res:${item.imageRes}"
        } else {
            return null
        }

        if (key == cachedBitmapKey && cachedBitmap != null && cachedBitmap?.isRecycled == false) {
            return cachedBitmap
        }

        cachedBitmap?.recycle()
        cachedBitmap = null
        cachedBitmapKey = key

        val decoded = runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            if (item.isCustomPhoto && !customUri.isNullOrBlank()) {
                val uri = Uri.parse(customUri)
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                val sample = calculateInSampleSize(bounds, targetW.coerceAtLeast(720), targetH.coerceAtLeast(1280))
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, opts)
                }
            } else {
                val resId = item.imageRes ?: return@runCatching null
                BitmapFactory.decodeResource(context.resources, resId, bounds)
                val sample = calculateInSampleSize(bounds, targetW.coerceAtLeast(720), targetH.coerceAtLeast(1280))
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                BitmapFactory.decodeResource(context.resources, resId, opts)
            }
        }.getOrNull()

        cachedBitmap = decoded
        return decoded
    }

    private fun calculateInSampleSize(opts: BitmapFactory.Options, reqW: Int, reqH: Int): Int {
        val (h, w) = opts.outHeight to opts.outWidth
        var sample = 1
        if (h > reqH || w > reqW) {
            val halfH = h / 2
            val halfW = w / 2
            while (halfH / sample >= reqH && halfW / sample >= reqW) {
                sample *= 2
            }
        }
        return sample
    }

    fun drawFrame(
        canvas: Canvas,
        width: Float,
        height: Float,
        config: ClockCustomization,
        timeSeconds: Float,
        tiltX: Float,
        tiltY: Float,
        nowMillis: Long = System.currentTimeMillis(),
        batteryDimFactor: Float = 1f
    ) {
        val item = WallpaperCatalog.findById(config.wallpaperId)
        val maskShape = if (item.isCustomPhoto) config.customMaskShape else item.defaultMaskShape
        val maxShift = width * 0.032f * config.parallaxStrength

        // LAYER 1: Background Artwork or Procedural Live Scene
        canvas.drawColor(Color.parseColor("#09090D"))

        val bgBitmap = getBitmapFor(item, config.customPhotoUri, width.toInt(), height.toInt())
        if (bgBitmap != null) {
            drawBitmapCenterCrop(canvas, bgBitmap, width, height, tiltX * maxShift * 0.55f, tiltY * maxShift * 0.55f, 1.07f)
        } else {
            drawProceduralBackground(canvas, width, height, item.proceduralScene, timeSeconds, tiltX * maxShift, tiltY * maxShift)
        }

        // Subtle background dim scrim for readability
        if (config.backgroundDim > 0.005f) {
            paint.shader = null
            paint.style = Paint.Style.FILL
            paint.color = Color.argb((config.backgroundDim.coerceIn(0f, 0.7f) * 255).toInt(), 6, 8, 14)
            canvas.drawRect(0f, 0f, width, height, paint)
        }

        // Ambient drifting bokeh / star dust particles (behind clock)
        if (config.ambientParticles) {
            drawParticles(canvas, width, height, timeSeconds, tiltX * maxShift * 0.4f, tiltY * maxShift * 0.4f, config.secondaryColorHex.toInt())
        }

        // LAYER 2: Live Depth Clock Typography & Date
        drawClockLayer(canvas, width, height, config, nowMillis, tiltX * maxShift * 0.15f, tiltY * maxShift * 0.15f)

        // LAYER 3: Foreground Depth Silhouette Cutout (occluding lower edge of clock!)
        if (config.depthEnabled) {
            canvas.save()
            val fgPath = DepthMaskPaths.buildAndroidPath(maskShape, width, height, config.maskOffset)
            canvas.clipPath(fgPath)

            if (bgBitmap != null) {
                drawBitmapCenterCrop(canvas, bgBitmap, width, height, tiltX * maxShift * 1.05f, tiltY * maxShift * 1.05f, 1.09f)
            } else {
                drawProceduralForeground(canvas, width, height, item.proceduralScene, timeSeconds, tiltX * maxShift, tiltY * maxShift)
            }
            canvas.restore()

            // Crisp soft rim highlight along silhouette edge
            if (item.proceduralScene != ProceduralSceneType.NONE && item.proceduralScene != ProceduralSceneType.CHRONO_RINGS) {
                paint.shader = null
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2.2f
                paint.color = Color.argb(60, 220, 240, 255)
                canvas.drawPath(fgPath, paint)
                paint.style = Paint.Style.FILL
            }
        }

        // Optional low-battery or AOD dim overlay
        if (batteryDimFactor < 0.99f) {
            paint.shader = null
            paint.style = Paint.Style.FILL
            paint.color = Color.argb(((1f - batteryDimFactor).coerceIn(0f, 0.85f) * 255).toInt(), 0, 0, 0)
            canvas.drawRect(0f, 0f, width, height, paint)
        }
    }

    private fun drawBitmapCenterCrop(
        canvas: Canvas,
        bitmap: Bitmap,
        viewW: Float,
        viewH: Float,
        shiftX: Float,
        shiftY: Float,
        overscanScale: Float
    ) {
        val bw = bitmap.width.toFloat()
        val bh = bitmap.height.toFloat()
        if (bw <= 0f || bh <= 0f) return
        val baseScale = maxOf(viewW / bw, viewH / bh) * overscanScale
        val drawW = bw * baseScale
        val drawH = bh * baseScale
        val left = (viewW - drawW) / 2f + shiftX
        val top = (viewH - drawH) / 2f + shiftY
        destRect.set(left, top, left + drawW, top + drawH)
        paint.shader = null
        paint.alpha = 255
        canvas.drawBitmap(bitmap, null, destRect, paint)
    }

    private fun drawClockLayer(
        canvas: Canvas,
        width: Float,
        height: Float,
        config: ClockCustomization,
        nowMillis: Long,
        shiftX: Float,
        shiftY: Float
    ) {
        val date = Date(nowMillis)
        val pattern = if (config.use24Hour) {
            if (config.showSeconds) "HH:mm:ss" else "HH:mm"
        } else {
            if (config.showSeconds) "hh:mm:ss" else "h:mm"
        }
        val timeText = SimpleDateFormat(pattern, Locale.getDefault()).format(date)
        val dateText = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(date).uppercase(Locale.getDefault())

        val typeface = getTypeface(config.fontStyle)
        val baseSize = width * (if (config.showSeconds) 0.19f else 0.285f) * config.fontStyle.sizeMultiplier * config.clockScale
        val centerX = width * 0.5f + shiftX
        val centerY = height * config.clockVerticalBias + shiftY

        textPaint.typeface = typeface
        textPaint.textSize = baseSize
        strokeTextPaint.typeface = typeface
        strokeTextPaint.textSize = baseSize

        val primaryColor = config.primaryColorHex.toInt()
        val secondaryColor = config.secondaryColorHex.toInt()
        val alphaInt = (config.clockOpacity.coerceIn(0.25f, 1f) * 255).toInt()

        // Optional date above clock
        if (config.showDate) {
            datePaint.typeface = getTypeface(ClockFontStyle.SPACE)
            datePaint.textSize = width * 0.038f
            datePaint.color = Color.argb((alphaInt * 0.85f).toInt(), 240, 244, 255)
            val dateY = centerY - baseSize * 0.78f
            canvas.drawText(dateText, centerX, dateY, datePaint)
        }

        val fontMetrics = textPaint.fontMetrics
        val baseline = centerY - (fontMetrics.ascent + fontMetrics.descent) / 2f

        when (config.fillStyle) {
            ClockFillStyle.SOLID -> {
                textPaint.shader = null
                textPaint.style = Paint.Style.FILL
                textPaint.color = applyAlpha(primaryColor, alphaInt)
                textPaint.setShadowLayer(24f, 0f, 8f, Color.argb(90, 0, 0, 0))
                canvas.drawText(timeText, centerX, baseline, textPaint)
                textPaint.clearShadowLayer()
            }

            ClockFillStyle.GLASS -> {
                textPaint.shader = LinearGradient(
                    centerX,
                    baseline - baseSize,
                    centerX,
                    baseline + baseSize * 0.2f,
                    intArrayOf(
                        applyAlpha(primaryColor, (alphaInt * 0.92f).toInt()),
                        applyAlpha(primaryColor, (alphaInt * 0.28f).toInt())
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
                textPaint.style = Paint.Style.FILL
                canvas.drawText(timeText, centerX, baseline, textPaint)
                textPaint.shader = null

                strokeTextPaint.strokeWidth = 2.4f
                strokeTextPaint.color = applyAlpha(primaryColor, (alphaInt * 0.65f).toInt())
                canvas.drawText(timeText, centerX, baseline, strokeTextPaint)
            }

            ClockFillStyle.OUTLINE -> {
                strokeTextPaint.strokeWidth = (width * 0.0085f).coerceAtLeast(3f)
                strokeTextPaint.color = applyAlpha(primaryColor, alphaInt)
                strokeTextPaint.setShadowLayer(18f, 0f, 0f, applyAlpha(secondaryColor, 140))
                canvas.drawText(timeText, centerX, baseline, strokeTextPaint)
                strokeTextPaint.clearShadowLayer()
            }

            ClockFillStyle.GRADIENT -> {
                textPaint.shader = LinearGradient(
                    centerX,
                    baseline - baseSize * 0.9f,
                    centerX,
                    baseline + baseSize * 0.1f,
                    intArrayOf(
                        applyAlpha(primaryColor, alphaInt),
                        applyAlpha(secondaryColor, (alphaInt * 0.88f).toInt())
                    ),
                    null,
                    Shader.TileMode.CLAMP
                )
                textPaint.style = Paint.Style.FILL
                textPaint.setShadowLayer(20f, 0f, 8f, Color.argb(80, 0, 0, 0))
                canvas.drawText(timeText, centerX, baseline, textPaint)
                textPaint.shader = null
                textPaint.clearShadowLayer()
            }
        }
    }

    private fun drawParticles(
        canvas: Canvas,
        width: Float,
        height: Float,
        time: Float,
        shiftX: Float,
        shiftY: Float,
        tintColor: Int
    ) {
        paint.shader = null
        paint.style = Paint.Style.FILL
        val r = Color.red(tintColor)
        val g = Color.green(tintColor)
        val b = Color.blue(tintColor)
        particles.forEach { p ->
            val py = ((p.y - time * p.speed) % 1f + 1f) % 1f
            val px = p.x + sin(time * 0.6f + p.phase) * 0.015f
            val twinkle = 0.6f + 0.4f * sin(time * 1.9f + p.phase)
            paint.color = Color.argb((p.alpha * twinkle * 255).toInt().coerceIn(0, 255), r, g, b)
            canvas.drawCircle(px * width + shiftX, py * height + shiftY, p.radius * (width / 420f), paint)
        }
    }

    private fun drawProceduralBackground(
        canvas: Canvas,
        w: Float,
        h: Float,
        scene: ProceduralSceneType,
        time: Float,
        shiftX: Float,
        shiftY: Float
    ) {
        when (scene) {
            ProceduralSceneType.AURORA_FLOW -> {
                paint.shader = LinearGradient(
                    0f, 0f, 0f, h,
                    intArrayOf(Color.parseColor("#040812"), Color.parseColor("#091B29"), Color.parseColor("#04070D")),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, paint)

                val cx1 = w * (0.28f + 0.14f * sin(time * 0.45f)) + shiftX * 0.4f
                val cy1 = h * (0.34f + 0.05f * cos(time * 0.3f)) + shiftY * 0.4f
                paint.shader = RadialGradient(
                    cx1, cy1, w * 0.72f,
                    intArrayOf(Color.argb(150, 52, 211, 153), Color.argb(0, 52, 211, 153)),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, paint)

                val cx2 = w * (0.76f + 0.12f * cos(time * 0.38f)) - shiftX * 0.3f
                val cy2 = h * (0.46f + 0.06f * sin(time * 0.25f))
                paint.shader = RadialGradient(
                    cx2, cy2, w * 0.65f,
                    intArrayOf(Color.argb(145, 99, 102, 241), Color.argb(0, 99, 102, 241)),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, paint)
                paint.shader = null
            }

            ProceduralSceneType.CHRONO_RINGS -> {
                paint.shader = RadialGradient(
                    w * 0.5f + shiftX * 0.3f, h * 0.52f + shiftY * 0.3f, h * 0.62f,
                    intArrayOf(Color.parseColor("#181D36"), Color.parseColor("#08090F")),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, paint)
                paint.shader = null

                val cx = w * 0.5f + shiftX * 0.6f
                val cy = h * 0.58f + shiftY * 0.6f
                paint.style = Paint.Style.STROKE
                listOf(0.26f to 1.0f, 0.39f to -0.6f, 0.52f to 0.35f).forEachIndexed { i, (rf, speed) ->
                    val rad = w * rf
                    paint.strokeWidth = 2f + i * 1.4f
                    paint.color = Color.argb(75 - i * 16, 124, 158, 255)
                    canvas.drawCircle(cx, cy, rad, paint)

                    val angle = time * speed * 0.7f
                    val ox = cx + cos(angle) * rad
                    val oy = cy + sin(angle) * rad
                    paint.style = Paint.Style.FILL
                    paint.color = Color.parseColor("#5EEAD4")
                    canvas.drawCircle(ox, oy, 7f, paint)
                    paint.style = Paint.Style.STROKE
                }
                paint.style = Paint.Style.FILL
            }

            ProceduralSceneType.SOLAR_ECLIPSE -> {
                paint.shader = LinearGradient(
                    0f, 0f, 0f, h,
                    intArrayOf(Color.parseColor("#070609"), Color.parseColor("#1C130C"), Color.parseColor("#060507")),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, paint)

                val cx = w * 0.5f + shiftX * 0.35f
                val cy = h * 0.54f + shiftY * 0.35f
                val pulse = 1f + 0.04f * sin(time * 1.1f)
                paint.shader = RadialGradient(
                    cx, cy, w * 0.60f * pulse,
                    intArrayOf(Color.argb(230, 243, 201, 105), Color.argb(120, 234, 88, 12), Color.argb(0, 0, 0, 0)),
                    floatArrayOf(0.28f, 0.52f, 1f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, w * 0.60f * pulse, paint)
                paint.shader = null
            }

            ProceduralSceneType.OBSIDIAN_HORIZON, ProceduralSceneType.NONE -> {
                paint.shader = LinearGradient(
                    0f, 0f, 0f, h,
                    intArrayOf(Color.parseColor("#0E1124"), Color.parseColor("#3B1D36"), Color.parseColor("#A1404B"), Color.parseColor("#0D0A10")),
                    floatArrayOf(0f, 0.34f, 0.56f, 0.85f),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, paint)
                paint.shader = null

                val sx = w * 0.5f + shiftX * 0.25f
                val sy = h * 0.52f + shiftY * 0.25f
                paint.shader = RadialGradient(
                    sx, sy, w * 0.5f,
                    intArrayOf(Color.argb(170, 253, 186, 116), Color.argb(0, 251, 113, 133)),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(sx, sy, w * 0.5f, paint)
                paint.shader = null
            }
        }
    }

    private fun drawProceduralForeground(
        canvas: Canvas,
        w: Float,
        h: Float,
        scene: ProceduralSceneType,
        time: Float,
        shiftX: Float,
        shiftY: Float
    ) {
        when (scene) {
            ProceduralSceneType.AURORA_FLOW -> {
                paint.shader = LinearGradient(
                    0f, h * 0.45f, 0f, h,
                    intArrayOf(Color.parseColor("#0A1624"), Color.parseColor("#03060B")),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, paint)
                paint.shader = null
            }

            ProceduralSceneType.CHRONO_RINGS -> {
                paint.shader = LinearGradient(
                    0f, h * 0.42f, 0f, h,
                    intArrayOf(Color.parseColor("#111626"), Color.parseColor("#07080E")),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, paint)
                paint.shader = null
            }

            ProceduralSceneType.SOLAR_ECLIPSE -> {
                paint.shader = null
                paint.color = Color.parseColor("#050406")
                canvas.drawRect(0f, 0f, w, h, paint)
            }

            ProceduralSceneType.OBSIDIAN_HORIZON, ProceduralSceneType.NONE -> {
                paint.shader = LinearGradient(
                    0f, h * 0.46f, 0f, h,
                    intArrayOf(Color.parseColor("#1B1220"), Color.parseColor("#09070C")),
                    null, Shader.TileMode.CLAMP
                )
                canvas.drawRect(0f, 0f, w, h, paint)
                paint.shader = null
            }
        }
    }

    private fun applyAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }
}
