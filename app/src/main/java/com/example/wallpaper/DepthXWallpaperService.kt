package com.example.wallpaper

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import com.example.data.DepthPreferencesRepository
import com.example.model.ClockCustomization
import com.example.model.EngineSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Real Android live wallpaper service rendering the user's selected DepthX
 * clock, layered silhouette depth cutout, animated live scene, and parallax.
 */
class DepthXWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = DepthXEngine()

    inner class DepthXEngine : Engine(), SensorEventListener {

        private val handler = Handler(Looper.getMainLooper())
        private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        private val renderer = LiveSceneRenderer(applicationContext)
        private val repository = DepthPreferencesRepository(applicationContext)

        private var sensorManager: SensorManager? = null
        private var rotationSensor: Sensor? = null
        private var accelSensor: Sensor? = null

        private var visible = false
        private var config = ClockCustomization()
        private var engineSettings = EngineSettings()

        private var targetTiltX = 0f
        private var targetTiltY = 0f
        private var currentTiltX = 0f
        private var currentTiltY = 0f
        private val startRealtime = SystemClock.elapsedRealtime()

        private val drawRunnable = Runnable { drawFrame() }

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            sensorManager = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
                ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

            engineScope.launch {
                repository.activeCustomization.collectLatest { latest ->
                    config = latest
                    if (visible) scheduleNextFrame(0L)
                }
            }
            engineScope.launch {
                repository.engineSettings.collectLatest { latest ->
                    engineSettings = latest
                    updateSensorRegistration()
                }
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            updateSensorRegistration()
            if (visible) {
                scheduleNextFrame(0L)
            } else {
                handler.removeCallbacks(drawRunnable)
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder?, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            if (visible) scheduleNextFrame(0L)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder?) {
            visible = false
            handler.removeCallbacks(drawRunnable)
            unregisterSensors()
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            visible = false
            handler.removeCallbacks(drawRunnable)
            unregisterSensors()
            renderer.release()
            engineScope.cancel()
            super.onDestroy()
        }

        private fun updateSensorRegistration() {
            unregisterSensors()
            if (visible && engineSettings.gyroParallaxEnabled) {
                val sensor = rotationSensor ?: accelSensor
                if (sensor != null) {
                    sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
                }
            } else {
                targetTiltX = 0f
                targetTiltY = 0f
            }
        }

        private fun unregisterSensors() {
            sensorManager?.unregisterListener(this)
        }

        override fun onSensorChanged(event: SensorEvent?) {
            event ?: return
            when (event.sensor.type) {
                Sensor.TYPE_GAME_ROTATION_VECTOR, Sensor.TYPE_ROTATION_VECTOR -> {
                    targetTiltX = (event.values.getOrNull(1) ?: 0f).coerceIn(-0.4f, 0.4f) / 0.4f
                    targetTiltY = (event.values.getOrNull(0) ?: 0f).coerceIn(-0.4f, 0.4f) / 0.4f
                }
                Sensor.TYPE_ACCELEROMETER -> {
                    targetTiltX = (-event.values[0] / 6.5f).coerceIn(-1f, 1f)
                    targetTiltY = ((event.values[1] - 4.5f) / 6.5f).coerceIn(-1f, 1f)
                }
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

        private fun scheduleNextFrame(delayMs: Long) {
            handler.removeCallbacks(drawRunnable)
            if (visible) {
                handler.postDelayed(drawRunnable, delayMs)
            }
        }

        private fun drawFrame() {
            if (!visible) return
            val holder = surfaceHolder
            var canvas = null as android.graphics.Canvas?
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    currentTiltX += (targetTiltX - currentTiltX) * 0.14f
                    currentTiltY += (targetTiltY - currentTiltY) * 0.14f
                    val elapsedSec = (SystemClock.elapsedRealtime() - startRealtime) / 1000f
                    renderer.drawFrame(
                        canvas = canvas,
                        width = canvas.width.toFloat(),
                        height = canvas.height.toFloat(),
                        config = config,
                        timeSeconds = elapsedSec,
                        tiltX = if (engineSettings.gyroParallaxEnabled) currentTiltX else 0f,
                        tiltY = if (engineSettings.gyroParallaxEnabled) currentTiltY else 0f
                    )
                }
            } finally {
                if (canvas != null) {
                    runCatching { holder.unlockCanvasAndPost(canvas) }
                }
            }

            val intervalMs = if (engineSettings.highRefreshRate60fps) 16L else 33L
            scheduleNextFrame(intervalMs)
        }
    }
}
