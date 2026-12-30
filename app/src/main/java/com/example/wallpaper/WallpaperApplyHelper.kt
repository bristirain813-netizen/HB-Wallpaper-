package com.example.wallpaper

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import com.example.model.ClockCustomization
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object WallpaperApplyHelper {

    /**
     * Launches the Android system live wallpaper preview directly pointed at DepthXWallpaperService.
     */
    fun launchLiveWallpaperPicker(context: Context): Boolean {
        val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                ComponentName(context, DepthXWallpaperService::class.java)
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrElse {
            val fallback = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching {
                context.startActivity(fallback)
                true
            }.getOrDefault(false)
        }
    }

    /**
     * Renders the current customized depth clock scene to a high-res static bitmap
     * and applies it to the device home/lock screen via WallpaperManager.
     */
    suspend fun applyStillWallpaper(
        context: Context,
        config: ClockCustomization,
        setLockScreen: Boolean = true,
        setHomeScreen: Boolean = true
    ): Boolean = withContext(Dispatchers.IO) {
        val metrics = context.resources.displayMetrics
        val width = metrics.widthPixels.coerceIn(720, 1440)
        val height = metrics.heightPixels.coerceIn(1280, 3200)

        val renderer = LiveSceneRenderer(context)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)
            renderer.drawFrame(
                canvas = canvas,
                width = width.toFloat(),
                height = height.toFloat(),
                config = config,
                timeSeconds = 2.4f,
                tiltX = 0f,
                tiltY = 0f
            )
            val wm = WallpaperManager.getInstance(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                var flags = 0
                if (setHomeScreen) flags = flags or WallpaperManager.FLAG_SYSTEM
                if (setLockScreen) flags = flags or WallpaperManager.FLAG_LOCK
                if (flags == 0) flags = WallpaperManager.FLAG_SYSTEM
                wm.setBitmap(bitmap, null, true, flags)
            } else {
                wm.setBitmap(bitmap)
            }
            true
        } catch (_: Throwable) {
            false
        } finally {
            renderer.release()
            bitmap.recycle()
        }
    }
}
