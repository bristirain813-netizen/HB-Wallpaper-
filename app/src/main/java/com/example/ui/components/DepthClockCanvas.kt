package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.ClockCustomization
import com.example.model.ClockFillStyle
import com.example.model.ClockFontStyle
import com.example.model.DepthMaskShapeType
import com.example.model.DepthWallpaperItem
import com.example.model.PreviewMode
import com.example.model.ProceduralSceneType
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.wallpaper.DepthMaskPaths
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class DepthMaskComposeShape(
    private val maskShape: DepthMaskShapeType,
    private val offsetYFraction: Float
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = DepthMaskPaths.buildComposePath(
            shape = maskShape,
            width = size.width,
            height = size.height,
            offsetYFraction = offsetYFraction
        )
        return Outline.Generic(path)
    }
}

@Composable
fun rememberParallaxTilt(enabled: Boolean): Pair<State<Float>, State<Float>> {
    val context = LocalContext.current
    val tiltX = remember { mutableFloatStateOf(0f) }
    val tiltY = remember { mutableFloatStateOf(0f) }

    DisposableEffect(enabled, context) {
        if (!enabled) {
            tiltX.floatValue = 0f
            tiltY.floatValue = 0f
            return@DisposableEffect onDispose {}
        }
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sm?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            ?: sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (sm == null || sensor == null) {
            return@DisposableEffect onDispose {}
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event ?: return
                val (tx, ty) = when (event.sensor.type) {
                    Sensor.TYPE_GAME_ROTATION_VECTOR, Sensor.TYPE_ROTATION_VECTOR -> {
                        val x = ((event.values.getOrNull(1) ?: 0f).coerceIn(-0.42f, 0.42f)) / 0.42f
                        val y = ((event.values.getOrNull(0) ?: 0f).coerceIn(-0.42f, 0.42f)) / 0.42f
                        x to y
                    }
                    else -> {
                        val x = (-event.values[0] / 7f).coerceIn(-1f, 1f)
                        val y = ((event.values[1] - 4.5f) / 7f).coerceIn(-1f, 1f)
                        x to y
                    }
                }
                tiltX.floatValue += (tx - tiltX.floatValue) * 0.16f
                tiltY.floatValue += (ty - tiltY.floatValue) * 0.16f
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm.unregisterListener(listener) }
    }

    return tiltX to tiltY
}

@Composable
fun rememberCurrentTimeMillis(tickSeconds: Boolean): Long {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(tickSeconds) {
        while (true) {
            now = System.currentTimeMillis()
            delay(if (tickSeconds) 1000L else 10_000L)
        }
    }
    return now
}

/**
 * Interactive 3-Layer Depth Sandwich live clock preview:
 * Layer 1: Background image or animated procedural Canvas
 * Layer 2: Customized live clock typography (with 4 fill styles)
 * Layer 3: Silhouette-masked foreground cutout occluding bottom edge of clock
 */
@Composable
fun DepthClockPreview(
    item: DepthWallpaperItem,
    config: ClockCustomization,
    nowMillis: Long,
    modifier: Modifier = Modifier,
    previewMode: PreviewMode = PreviewMode.LOCK,
    showChromeOverlay: Boolean = false,
    enableGyro: Boolean = false,
    enableDragTilt: Boolean = false,
    compactThumbnail: Boolean = false,
    animateLive: Boolean = true
) {
    val maskShape = if (item.isCustomPhoto) config.customMaskShape else item.defaultMaskShape
    val (gyroX, gyroY) = rememberParallaxTilt(enabled = enableGyro)
    var dragTiltX by remember { mutableFloatStateOf(0f) }
    var dragTiltY by remember { mutableFloatStateOf(0f) }

    val effectiveTiltX = ((if (enableGyro) gyroX.value else 0f) + dragTiltX).coerceIn(-1f, 1f)
    val effectiveTiltY = ((if (enableGyro) gyroY.value else 0f) + dragTiltY).coerceIn(-1f, 1f)

    val phase = if (animateLive && item.isLiveAnimated) {
        val transition = rememberInfiniteTransition(label = "depthx_live_phase")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase_angle"
        ).value
    } else {
        0.9f
    }

    val previewPainter = if (LocalInspectionMode.current && item.imageRes != null) {
        painterResource(item.imageRes)
    } else {
        null
    }

    val isAod = previewMode == PreviewMode.AOD
    val dragModifier = if (enableDragTilt) {
        Modifier.pointerInput(Unit) {
            detectDragGestures(
                onDragEnd = {
                    dragTiltX = 0f
                    dragTiltY = 0f
                },
                onDragCancel = {
                    dragTiltX = 0f
                    dragTiltY = 0f
                }
            ) { change, dragAmount ->
                change.consume()
                dragTiltX = (dragTiltX + dragAmount.x / 220f).coerceIn(-1f, 1f)
                dragTiltY = (dragTiltY + dragAmount.y / 220f).coerceIn(-1f, 1f)
            }
        }
    } else {
        Modifier
    }

    BoxWithConstraints(
        modifier = modifier
            .background(ObsidianBg)
            .then(dragModifier)
    ) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val widthDp = maxWidth
        val heightDp = maxHeight
        val maxShiftPx = widthPx * 0.036f * config.parallaxStrength

        val hasImage = (item.imageRes != null) || (item.isCustomPhoto && !config.customPhotoUri.isNullOrBlank())
        val imageModel: Any? = when {
            item.isCustomPhoto && !config.customPhotoUri.isNullOrBlank() -> Uri.parse(config.customPhotoUri)
            item.imageRes != null -> item.imageRes
            else -> null
        }

        // LAYER 1: Background Image or Procedural Scene
        if (!isAod) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = if (enableGyro || enableDragTilt) 1.09f else 1.01f
                        scaleY = if (enableGyro || enableDragTilt) 1.09f else 1.01f
                        translationX = effectiveTiltX * maxShiftPx * 0.55f
                        translationY = effectiveTiltY * maxShiftPx * 0.55f
                    }
            ) {
                if (hasImage && imageModel != null) {
                    AsyncImage(
                        model = imageModel,
                        contentDescription = item.title,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    ProceduralSceneCanvas(
                        scene = item.proceduralScene,
                        phase = phase,
                        isForeground = false,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Optional Background Dim
            if (config.backgroundDim > 0.005f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = config.backgroundDim.coerceIn(0f, 0.72f)))
                )
            }

            // Ambient drifting bokeh / stardust particles
            if (config.ambientParticles && !compactThumbnail) {
                AmbientParticlesCanvas(
                    phase = phase,
                    tint = config.secondaryColor,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = effectiveTiltX * maxShiftPx * 0.4f
                            translationY = effectiveTiltY * maxShiftPx * 0.4f
                        }
                )
            }
        } else {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black))
        }

        // LAYER 2: Live Depth Clock Typography & Date
        val timePattern = if (config.use24Hour) {
            if (config.showSeconds && !compactThumbnail) "HH:mm:ss" else "HH:mm"
        } else {
            if (config.showSeconds && !compactThumbnail) "hh:mm:ss" else "h:mm"
        }
        val dateObj = remember(nowMillis / 1000L) { Date(nowMillis) }
        val timeText = remember(dateObj, timePattern) {
            SimpleDateFormat(timePattern, Locale.getDefault()).format(dateObj)
        }
        val dateText = remember(dateObj) {
            SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(dateObj).uppercase(Locale.getDefault())
        }

        val baseClockSp = (widthDp.value * (if (config.showSeconds && !compactThumbnail) 0.175f else 0.27f) *
            config.fontStyle.sizeMultiplier * config.clockScale).coerceIn(22f, 152f)
        val dateSp = (widthDp.value * 0.036f).coerceIn(8f, 16f)

        val clockCenterYOffsetDp = heightDp * (config.clockVerticalBias - 0.5f)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    translationX = effectiveTiltX * maxShiftPx * 0.14f
                    translationY = clockCenterYOffsetDp.toPx() + effectiveTiltY * maxShiftPx * 0.14f
                    alpha = if (isAod) 0.62f else config.clockOpacity
                }
        ) {
            if (config.showDate) {
                Text(
                    text = dateText,
                    style = TextStyle(
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = dateSp.sp,
                        letterSpacing = 1.8.sp,
                        color = Color.White.copy(alpha = if (isAod) 0.65f else 0.88f)
                    ),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(if (compactThumbnail) 2.dp else 4.dp))
            }

            DepthClockDigits(
                text = timeText,
                fontStyle = config.fontStyle,
                fillStyle = if (isAod) ClockFillStyle.OUTLINE else config.fillStyle,
                primaryColor = if (isAod) config.primaryColor.copy(alpha = 0.78f) else config.primaryColor,
                secondaryColor = config.secondaryColor,
                fontSizeSp = baseClockSp
            )
        }

        // LAYER 3: Foreground Depth Silhouette Cutout (occluding bottom edge of clock!)
        if (config.depthEnabled && !isAod) {
            val fgShape = remember(maskShape, config.maskOffset) {
                DepthMaskComposeShape(maskShape, config.maskOffset)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        clip = true
                        shape = fgShape
                        scaleX = if (enableGyro || enableDragTilt) 1.11f else 1.015f
                        scaleY = if (enableGyro || enableDragTilt) 1.11f else 1.015f
                        translationX = effectiveTiltX * maxShiftPx * 1.12f
                        translationY = effectiveTiltY * maxShiftPx * 1.12f
                    }
            ) {
                if (hasImage && imageModel != null) {
                    AsyncImage(
                        model = imageModel,
                        contentDescription = null,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    ProceduralSceneCanvas(
                        scene = item.proceduralScene,
                        phase = phase,
                        isForeground = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Subtle rim light highlight on procedural silhouettes
            if (!hasImage && item.proceduralScene != ProceduralSceneType.CHRONO_RINGS) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = effectiveTiltX * maxShiftPx * 1.12f
                            translationY = effectiveTiltY * maxShiftPx * 1.12f
                        }
                ) {
                    val path = DepthMaskPaths.buildComposePath(
                        shape = maskShape,
                        width = size.width,
                        height = size.height,
                        offsetYFraction = config.maskOffset
                    )
                    drawPath(
                        path = path,
                        color = Color.White.copy(alpha = 0.22f),
                        style = Stroke(width = if (compactThumbnail) 1.2f else 2.2f)
                    )
                }
            }
        }

        // Optional Home Screen Icon Mock Preview Overlay
        if (previewMode == PreviewMode.HOME && showChromeOverlay) {
            HomeScreenOverlayMock(modifier = Modifier.fillMaxSize())
        }

        // Optional Lock Screen Chrome Overlay (Padlock + Flashlight/Camera)
        if (previewMode == PreviewMode.LOCK && showChromeOverlay) {
            LockScreenOverlayChrome(modifier = Modifier.fillMaxSize())
        }

        // Bottom vignette for card readability
        if (compactThumbnail) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heightDp * 0.34f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                        )
                    )
            )
        }
    }
}

@Composable
private fun DepthClockDigits(
    text: String,
    fontStyle: ClockFontStyle,
    fillStyle: ClockFillStyle,
    primaryColor: Color,
    secondaryColor: Color,
    fontSizeSp: Float
) {
    val baseStyle = TextStyle(
        fontFamily = fontStyle.fontFamily,
        fontWeight = if (fontStyle == ClockFontStyle.BEBAS) FontWeight.Normal else FontWeight.Bold,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * fontStyle.lineHeightFactor).sp,
        letterSpacing = fontStyle.letterSpacingSp.sp,
        textAlign = TextAlign.Center
    )

    when (fillStyle) {
        ClockFillStyle.SOLID -> {
            Text(
                text = text,
                style = baseStyle.copy(color = primaryColor),
                maxLines = 1
            )
        }

        ClockFillStyle.GRADIENT -> {
            Text(
                text = text,
                style = baseStyle.copy(
                    brush = Brush.verticalGradient(
                        colors = listOf(primaryColor, secondaryColor)
                    )
                ),
                maxLines = 1
            )
        }

        ClockFillStyle.GLASS -> {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = text,
                    style = baseStyle.copy(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = 0.90f),
                                primaryColor.copy(alpha = 0.22f)
                            )
                        )
                    ),
                    maxLines = 1
                )
                Text(
                    text = text,
                    style = baseStyle.copy(
                        color = primaryColor.copy(alpha = 0.62f),
                        drawStyle = Stroke(width = 2.1f, join = StrokeJoin.Round)
                    ),
                    maxLines = 1
                )
            }
        }

        ClockFillStyle.OUTLINE -> {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = text,
                    style = baseStyle.copy(
                        color = secondaryColor.copy(alpha = 0.22f)
                    ),
                    maxLines = 1
                )
                Text(
                    text = text,
                    style = baseStyle.copy(
                        color = primaryColor,
                        drawStyle = Stroke(
                            width = (fontSizeSp * 0.036f).coerceIn(2f, 6f),
                            join = StrokeJoin.Round
                        )
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ProceduralSceneCanvas(
    scene: ProceduralSceneType,
    phase: Float,
    isForeground: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        if (isForeground) {
            when (scene) {
                ProceduralSceneType.AURORA_FLOW -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF0A1624), Color(0xFF03060B)),
                            startY = h * 0.42f,
                            endY = h
                        )
                    )
                }
                ProceduralSceneType.CHRONO_RINGS -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF101526), Color(0xFF06070D)),
                            startY = h * 0.40f,
                            endY = h
                        )
                    )
                }
                ProceduralSceneType.SOLAR_ECLIPSE -> {
                    drawRect(color = Color(0xFF050406))
                }
                else -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF1A111F), Color(0xFF07050A)),
                            startY = h * 0.44f,
                            endY = h
                        )
                    )
                }
            }
            return@Canvas
        }

        when (scene) {
            ProceduralSceneType.AURORA_FLOW -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF040812), Color(0xFF091B29), Color(0xFF04070D))
                    )
                )
                val cx1 = w * (0.28f + 0.16f * sin(phase))
                val cy1 = h * (0.34f + 0.06f * cos(phase * 2f))
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xAA34D399), Color.Transparent),
                        center = Offset(cx1, cy1),
                        radius = w * 0.78f
                    )
                )
                val cx2 = w * (0.76f + 0.14f * cos(phase))
                val cy2 = h * (0.46f + 0.06f * sin(phase))
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xAA6366F1), Color.Transparent),
                        center = Offset(cx2, cy2),
                        radius = w * 0.72f
                    )
                )
            }

            ProceduralSceneType.CHRONO_RINGS -> {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF191F38), Color(0xFF08090F)),
                        center = Offset(w * 0.5f, h * 0.54f),
                        radius = h * 0.65f
                    )
                )
                val cx = w * 0.5f
                val cy = h * 0.58f
                listOf(0.26f to 1f, 0.39f to -1f, 0.53f to 1f).forEachIndexed { idx, (rf, dir) ->
                    val radius = w * rf
                    drawCircle(
                        color = Color(0xFF7C9EFF).copy(alpha = 0.34f - idx * 0.07f),
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.5f + idx * 1.1f)
                    )
                    val ang = phase * dir * (idx + 1)
                    val ox = cx + cos(ang) * radius
                    val oy = cy + sin(ang) * radius
                    drawCircle(
                        color = Color(0xFF5EEAD4),
                        radius = 6f,
                        center = Offset(ox, oy)
                    )
                }
            }

            ProceduralSceneType.SOLAR_ECLIPSE -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF070609), Color(0xFF1F140C), Color(0xFF050406))
                    )
                )
                val cx = w * 0.5f
                val cy = h * 0.54f
                val pulse = 1f + 0.045f * sin(phase * 2f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFF3C969),
                            Color(0xBBEA580C),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = w * 0.56f * pulse
                    ),
                    radius = w * 0.56f * pulse,
                    center = Offset(cx, cy)
                )
            }

            else -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0E1124),
                            Color(0xFF3E1C38),
                            Color(0xFFA9434E),
                            Color(0xFF0D0A10)
                        )
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xAAFDBA74), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.52f),
                        radius = w * 0.52f
                    ),
                    radius = w * 0.52f,
                    center = Offset(w * 0.5f, h * 0.52f)
                )
            }
        }
    }
}

@Composable
private fun AmbientParticlesCanvas(
    phase: Float,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val stars = remember {
        List(24) { i ->
            val s = (i + 1) * 43
            Triple(
                ((s * 67) % 1000) / 1000f,
                ((s * 31) % 1000) / 1000f,
                1.2f + ((s * 17) % 100) / 48f
            )
        }
    }
    Canvas(modifier = modifier) {
        stars.forEachIndexed { idx, (bx, by, rad) ->
            val py = ((by - (phase / (2f * PI.toFloat())) * (0.2f + (idx % 3) * 0.1f)) % 1f + 1f) % 1f
            val px = bx + sin(phase + idx * 0.9f) * 0.014f
            val alpha = 0.2f + 0.45f * (0.5f + 0.5f * sin(phase * 2f + idx))
            drawCircle(
                color = tint.copy(alpha = alpha),
                radius = rad.dp.toPx() * 0.6f,
                center = Offset(px * size.width, py * size.height)
            )
        }
    }
}

@Composable
private fun LockScreenOverlayChrome(modifier: Modifier = Modifier) {
    Box(modifier = modifier.padding(horizontal = 24.dp, vertical = 22.dp)) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.72f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 18.dp)
                .size(18.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.42f))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.FlashlightOn,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.88f),
                    modifier = Modifier.size(19.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.42f))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoCamera,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.88f),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .width(104.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.65f))
        )
    }
}

@Composable
private fun HomeScreenOverlayMock(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .padding(horizontal = 24.dp, vertical = 34.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Spacer(modifier = Modifier.weight(1f))
        repeat(2) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                repeat(4) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .alpha(0.75f)
                            .clip(RoundedCornerShape(13.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(13.dp))
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White.copy(alpha = 0.12f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(24.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            repeat(4) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Color.White.copy(alpha = 0.22f))
                )
            }
        }
    }
}
