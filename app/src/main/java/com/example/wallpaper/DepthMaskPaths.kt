package com.example.wallpaper

import android.graphics.Path as AndroidPath
import androidx.compose.ui.graphics.Path as ComposePath
import com.example.model.DepthMaskShapeType

/**
 * Generates normalized silhouette paths matched to the subject contours of
 * each built-in DepthX artwork and generic mask shapes for custom photos.
 */
object DepthMaskPaths {

    fun buildAndroidPath(
        shape: DepthMaskShapeType,
        width: Float,
        height: Float,
        offsetYFraction: Float = 0f
    ): AndroidPath {
        val path = AndroidPath()
        val oy = offsetYFraction * height
        fun px(x: Float) = x * width
        fun py(y: Float) = (y * height + oy).coerceIn(0f, height * 1.15f)

        when (shape) {
            DepthMaskShapeType.ALPINE_PEAK -> {
                // Matched precisely to img_wp_alpine jagged snow peak at (0.525, 0.495)
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.625f))
                path.lineTo(px(0.08f), py(0.675f))
                path.lineTo(px(0.16f), py(0.635f))
                path.lineTo(px(0.24f), py(0.575f))
                path.lineTo(px(0.305f), py(0.558f))
                path.lineTo(px(0.37f), py(0.585f))
                path.lineTo(px(0.42f), py(0.545f))
                path.lineTo(px(0.49f), py(0.502f))
                path.lineTo(px(0.535f), py(0.493f))
                path.lineTo(px(0.575f), py(0.515f))
                path.lineTo(px(0.645f), py(0.568f))
                path.lineTo(px(0.74f), py(0.618f))
                path.lineTo(px(0.82f), py(0.606f))
                path.lineTo(px(0.90f), py(0.642f))
                path.lineTo(px(1.0f), py(0.615f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.ASTRONAUT_HELMET -> {
                // Matched cleanly to img_wp_astronaut dome crown centered at (0.49, 0.456)
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.88f))
                path.quadTo(px(0.09f), py(0.81f), px(0.23f), py(0.78f))
                path.cubicTo(px(0.17f), py(0.60f), px(0.26f), py(0.458f), px(0.49f), py(0.456f))
                path.cubicTo(px(0.72f), py(0.454f), px(0.83f), py(0.60f), px(0.77f), py(0.78f))
                path.quadTo(px(0.91f), py(0.82f), width, py(0.89f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.KYOTO_RIDGES -> {
                // Matched to img_wp_kyoto forested mountain skyline
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.392f))
                path.cubicTo(px(0.12f), py(0.388f), px(0.18f), py(0.432f), px(0.30f), py(0.440f))
                path.quadTo(px(0.41f), py(0.460f), px(0.49f), py(0.435f))
                path.cubicTo(px(0.58f), py(0.430f), px(0.67f), py(0.402f), px(0.79f), py(0.425f))
                path.cubicTo(px(0.88f), py(0.412f), px(0.95f), py(0.395f), width, py(0.398f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.GLASS_MONOLITH -> {
                // Matched to img_wp_monolith floating ring & sculpted smoked glass wave
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.69f))
                path.cubicTo(px(0.16f), py(0.61f), px(0.25f), py(0.63f), px(0.31f), py(0.58f))
                path.cubicTo(px(0.32f), py(0.465f), px(0.56f), py(0.455f), px(0.60f), py(0.54f))
                path.cubicTo(px(0.65f), py(0.43f), px(0.80f), py(0.365f), px(0.93f), py(0.372f))
                path.quadTo(px(0.98f), py(0.376f), width, py(0.39f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.HORIZON_CURVE -> {
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.52f))
                path.quadTo(px(0.5f), py(0.43f), width, py(0.52f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.ARCH_PORTAL -> {
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.65f))
                path.quadTo(px(0.12f), py(0.64f), px(0.18f), py(0.58f))
                path.cubicTo(px(0.20f), py(0.36f), px(0.80f), py(0.36f), px(0.82f), py(0.58f))
                path.quadTo(px(0.88f), py(0.64f), width, py(0.65f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.CENTER_DOME -> {
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.76f))
                path.cubicTo(px(0.16f), py(0.74f), px(0.22f), py(0.42f), px(0.50f), py(0.42f))
                path.cubicTo(px(0.78f), py(0.42f), px(0.84f), py(0.74f), width, py(0.76f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.MOUNTAIN_RIDGE -> {
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.64f))
                path.lineTo(px(0.18f), py(0.55f))
                path.lineTo(px(0.35f), py(0.60f))
                path.lineTo(px(0.53f), py(0.46f))
                path.lineTo(px(0.71f), py(0.59f))
                path.lineTo(px(0.86f), py(0.53f))
                path.lineTo(width, py(0.62f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.SOFT_BOTTOM -> {
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.50f))
                path.lineTo(width, py(0.50f))
                path.lineTo(width, height)
                path.close()
            }
        }
        return path
    }

    fun buildComposePath(
        shape: DepthMaskShapeType,
        width: Float,
        height: Float,
        offsetYFraction: Float = 0f
    ): ComposePath {
        val path = ComposePath()
        val oy = offsetYFraction * height
        fun px(x: Float) = x * width
        fun py(y: Float) = (y * height + oy).coerceIn(0f, height * 1.15f)

        when (shape) {
            DepthMaskShapeType.ALPINE_PEAK -> {
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.625f))
                path.lineTo(px(0.08f), py(0.675f))
                path.lineTo(px(0.16f), py(0.635f))
                path.lineTo(px(0.24f), py(0.575f))
                path.lineTo(px(0.305f), py(0.558f))
                path.lineTo(px(0.37f), py(0.585f))
                path.lineTo(px(0.42f), py(0.545f))
                path.lineTo(px(0.49f), py(0.502f))
                path.lineTo(px(0.535f), py(0.493f))
                path.lineTo(px(0.575f), py(0.515f))
                path.lineTo(px(0.645f), py(0.568f))
                path.lineTo(px(0.74f), py(0.618f))
                path.lineTo(px(0.82f), py(0.606f))
                path.lineTo(px(0.90f), py(0.642f))
                path.lineTo(px(1.0f), py(0.615f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.ASTRONAUT_HELMET -> {
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.88f))
                path.quadraticTo(px(0.09f), py(0.81f), px(0.23f), py(0.78f))
                path.cubicTo(px(0.17f), py(0.60f), px(0.26f), py(0.458f), px(0.49f), py(0.456f))
                path.cubicTo(px(0.72f), py(0.454f), px(0.83f), py(0.60f), px(0.77f), py(0.78f))
                path.quadraticTo(px(0.91f), py(0.82f), width, py(0.89f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.KYOTO_RIDGES -> {
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.392f))
                path.cubicTo(px(0.12f), py(0.388f), px(0.18f), py(0.432f), px(0.30f), py(0.440f))
                path.quadraticTo(px(0.41f), py(0.460f), px(0.49f), py(0.435f))
                path.cubicTo(px(0.58f), py(0.430f), px(0.67f), py(0.402f), px(0.79f), py(0.425f))
                path.cubicTo(px(0.88f), py(0.412f), px(0.95f), py(0.395f), width, py(0.398f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.GLASS_MONOLITH -> {
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.69f))
                path.cubicTo(px(0.16f), py(0.61f), px(0.25f), py(0.63f), px(0.31f), py(0.58f))
                path.cubicTo(px(0.32f), py(0.465f), px(0.56f), py(0.455f), px(0.60f), py(0.54f))
                path.cubicTo(px(0.65f), py(0.43f), px(0.80f), py(0.365f), px(0.93f), py(0.372f))
                path.quadraticTo(px(0.98f), py(0.376f), width, py(0.39f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.HORIZON_CURVE -> {
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.52f))
                path.quadraticTo(px(0.5f), py(0.43f), width, py(0.52f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.ARCH_PORTAL -> {
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.65f))
                path.quadraticTo(px(0.12f), py(0.64f), px(0.18f), py(0.58f))
                path.cubicTo(px(0.20f), py(0.36f), px(0.80f), py(0.36f), px(0.82f), py(0.58f))
                path.quadraticTo(px(0.88f), py(0.64f), width, py(0.65f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.CENTER_DOME -> {
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.76f))
                path.cubicTo(px(0.16f), py(0.74f), px(0.22f), py(0.42f), px(0.50f), py(0.42f))
                path.cubicTo(px(0.78f), py(0.42f), px(0.84f), py(0.74f), width, py(0.76f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.MOUNTAIN_RIDGE -> {
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.64f))
                path.lineTo(px(0.18f), py(0.55f))
                path.lineTo(px(0.35f), py(0.60f))
                path.lineTo(px(0.53f), py(0.46f))
                path.lineTo(px(0.71f), py(0.59f))
                path.lineTo(px(0.86f), py(0.53f))
                path.lineTo(width, py(0.62f))
                path.lineTo(width, height)
                path.close()
            }

            DepthMaskShapeType.SOFT_BOTTOM -> {
                path.moveTo(0f, height)
                path.lineTo(0f, py(0.50f))
                path.lineTo(width, py(0.50f))
                path.lineTo(width, height)
                path.close()
            }
        }
        return path
    }
}
