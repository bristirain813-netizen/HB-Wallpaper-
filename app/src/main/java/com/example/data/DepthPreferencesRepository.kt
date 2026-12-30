package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ClockCustomization
import com.example.model.ClockFillStyle
import com.example.model.ClockFontStyle
import com.example.model.DepthMaskShapeType
import com.example.model.EngineSettings
import com.example.model.WallpaperCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.depthXDataStore: DataStore<Preferences> by preferencesDataStore(name = "depthx_preferences")

class DepthPreferencesRepository(private val context: Context) {

    private object Keys {
        val WALLPAPER_ID = stringPreferencesKey("active_wallpaper_id")
        val FONT_STYLE = stringPreferencesKey("font_style")
        val FILL_STYLE = stringPreferencesKey("fill_style")
        val PRIMARY_COLOR = longPreferencesKey("primary_color")
        val SECONDARY_COLOR = longPreferencesKey("secondary_color")
        val CLOCK_OPACITY = floatPreferencesKey("clock_opacity")
        val CLOCK_SCALE = floatPreferencesKey("clock_scale")
        val CLOCK_VERTICAL_BIAS = floatPreferencesKey("clock_vertical_bias")
        val DEPTH_ENABLED = booleanPreferencesKey("depth_enabled")
        val MASK_OFFSET = floatPreferencesKey("mask_offset")
        val MASK_FEATHER = floatPreferencesKey("mask_feather")
        val BACKGROUND_DIM = floatPreferencesKey("background_dim")
        val PARALLAX_STRENGTH = floatPreferencesKey("parallax_strength")
        val AMBIENT_PARTICLES = booleanPreferencesKey("ambient_particles")
        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val SHOW_DATE = booleanPreferencesKey("show_date")
        val CUSTOM_PHOTO_URI = stringPreferencesKey("custom_photo_uri")
        val CUSTOM_MASK_SHAPE = stringPreferencesKey("custom_mask_shape")
        val FAVORITES = stringSetPreferencesKey("favorite_ids")
        val GYRO_ENABLED = booleanPreferencesKey("gyro_enabled")
        val HIGH_FPS = booleanPreferencesKey("high_fps_60")
        val BATTERY_DIM = booleanPreferencesKey("battery_saver_dim")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    }

    val activeCustomization: Flow<ClockCustomization> = context.depthXDataStore.data.map { prefs ->
        val defaultItem = WallpaperCatalog.items.first()
        ClockCustomization(
            wallpaperId = prefs[Keys.WALLPAPER_ID] ?: defaultItem.id,
            fontStyle = ClockFontStyle.fromId(prefs[Keys.FONT_STYLE] ?: defaultItem.defaultFont.id),
            fillStyle = ClockFillStyle.fromId(prefs[Keys.FILL_STYLE] ?: defaultItem.defaultFill.id),
            primaryColorHex = prefs[Keys.PRIMARY_COLOR] ?: defaultItem.defaultPrimaryColor,
            secondaryColorHex = prefs[Keys.SECONDARY_COLOR] ?: defaultItem.defaultSecondaryColor,
            clockOpacity = prefs[Keys.CLOCK_OPACITY] ?: 0.96f,
            clockScale = prefs[Keys.CLOCK_SCALE] ?: defaultItem.defaultClockScale,
            clockVerticalBias = prefs[Keys.CLOCK_VERTICAL_BIAS] ?: defaultItem.defaultClockVerticalBias,
            depthEnabled = prefs[Keys.DEPTH_ENABLED] ?: true,
            maskOffset = prefs[Keys.MASK_OFFSET] ?: defaultItem.defaultMaskOffset,
            maskFeather = prefs[Keys.MASK_FEATHER] ?: defaultItem.defaultMaskFeather,
            backgroundDim = prefs[Keys.BACKGROUND_DIM] ?: 0.06f,
            parallaxStrength = prefs[Keys.PARALLAX_STRENGTH] ?: 0.72f,
            ambientParticles = prefs[Keys.AMBIENT_PARTICLES] ?: true,
            use24Hour = prefs[Keys.USE_24_HOUR] ?: false,
            showSeconds = prefs[Keys.SHOW_SECONDS] ?: false,
            showDate = prefs[Keys.SHOW_DATE] ?: true,
            customPhotoUri = prefs[Keys.CUSTOM_PHOTO_URI],
            customMaskShape = DepthMaskShapeType.fromId(
                prefs[Keys.CUSTOM_MASK_SHAPE] ?: defaultItem.defaultMaskShape.id
            )
        )
    }

    val favoriteIds: Flow<Set<String>> = context.depthXDataStore.data.map { prefs ->
        prefs[Keys.FAVORITES] ?: setOf("alpine_peak", "astral_helmet")
    }

    val engineSettings: Flow<EngineSettings> = context.depthXDataStore.data.map { prefs ->
        EngineSettings(
            gyroParallaxEnabled = prefs[Keys.GYRO_ENABLED] ?: true,
            highRefreshRate60fps = prefs[Keys.HIGH_FPS] ?: true,
            batterySaverDim = prefs[Keys.BATTERY_DIM] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true
        )
    }

    suspend fun saveCustomization(config: ClockCustomization) {
        context.depthXDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_ID] = config.wallpaperId
            prefs[Keys.FONT_STYLE] = config.fontStyle.id
            prefs[Keys.FILL_STYLE] = config.fillStyle.id
            prefs[Keys.PRIMARY_COLOR] = config.primaryColorHex
            prefs[Keys.SECONDARY_COLOR] = config.secondaryColorHex
            prefs[Keys.CLOCK_OPACITY] = config.clockOpacity
            prefs[Keys.CLOCK_SCALE] = config.clockScale
            prefs[Keys.CLOCK_VERTICAL_BIAS] = config.clockVerticalBias
            prefs[Keys.DEPTH_ENABLED] = config.depthEnabled
            prefs[Keys.MASK_OFFSET] = config.maskOffset
            prefs[Keys.MASK_FEATHER] = config.maskFeather
            prefs[Keys.BACKGROUND_DIM] = config.backgroundDim
            prefs[Keys.PARALLAX_STRENGTH] = config.parallaxStrength
            prefs[Keys.AMBIENT_PARTICLES] = config.ambientParticles
            prefs[Keys.USE_24_HOUR] = config.use24Hour
            prefs[Keys.SHOW_SECONDS] = config.showSeconds
            prefs[Keys.SHOW_DATE] = config.showDate
            if (config.customPhotoUri != null) {
                prefs[Keys.CUSTOM_PHOTO_URI] = config.customPhotoUri
            }
            prefs[Keys.CUSTOM_MASK_SHAPE] = config.customMaskShape.id
        }
    }

    suspend fun saveCustomPhotoUri(uriString: String) {
        context.depthXDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_PHOTO_URI] = uriString
        }
    }

    suspend fun toggleFavorite(wallpaperId: String) {
        context.depthXDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES] ?: setOf("alpine_peak", "astral_helmet")
            prefs[Keys.FAVORITES] = if (wallpaperId in current) {
                current - wallpaperId
            } else {
                current + wallpaperId
            }
        }
    }

    suspend fun updateEngineSettings(settings: EngineSettings) {
        context.depthXDataStore.edit { prefs ->
            prefs[Keys.GYRO_ENABLED] = settings.gyroParallaxEnabled
            prefs[Keys.HIGH_FPS] = settings.highRefreshRate60fps
            prefs[Keys.BATTERY_DIM] = settings.batterySaverDim
            prefs[Keys.HAPTICS_ENABLED] = settings.hapticsEnabled
        }
    }

    suspend fun updateTimePreferences(use24Hour: Boolean, showSeconds: Boolean, showDate: Boolean) {
        context.depthXDataStore.edit { prefs ->
            prefs[Keys.USE_24_HOUR] = use24Hour
            prefs[Keys.SHOW_SECONDS] = showSeconds
            prefs[Keys.SHOW_DATE] = showDate
        }
    }

    suspend fun resetDefaults() {
        context.depthXDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
