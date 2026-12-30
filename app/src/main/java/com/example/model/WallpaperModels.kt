package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.FontRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.example.R
import com.example.ui.theme.BebasNeueFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SyneFontFamily

enum class ClockFontStyle(
    val id: String,
    val label: String,
    @param:FontRes val fontRes: Int,
    val fontFamily: FontFamily,
    val sizeMultiplier: Float = 1f,
    val letterSpacingSp: Float = -2f,
    val lineHeightFactor: Float = 0.92f
) {
    OUTFIT("outfit", "Outfit", R.font.outfit, OutfitFontFamily, 1.0f, -3f, 0.92f),
    BEBAS("bebas", "Poster", R.font.bebas_neue, BebasNeueFontFamily, 1.24f, 1.5f, 0.88f),
    PLAYFAIR("playfair", "Editorial", R.font.playfair_display, PlayfairDisplayFontFamily, 0.96f, -1.5f, 0.95f),
    SYNE("syne", "Avant", R.font.syne, SyneFontFamily, 0.86f, -2.5f, 0.94f),
    SPACE("space", "Neo", R.font.space_grotesk, SpaceGroteskFontFamily, 0.96f, -3.5f, 0.92f),
    MONO("mono", "Chrono", R.font.jetbrains_mono, JetBrainsMonoFontFamily, 0.84f, -2.0f, 0.96f);

    companion object {
        fun fromId(id: String): ClockFontStyle = entries.firstOrNull { it.id == id } ?: BEBAS
    }
}

enum class ClockFillStyle(val id: String, val label: String) {
    SOLID("solid", "Solid"),
    GLASS("glass", "Glass"),
    OUTLINE("outline", "Outline"),
    GRADIENT("gradient", "Duo-Tone");

    companion object {
        fun fromId(id: String): ClockFillStyle = entries.firstOrNull { it.id == id } ?: SOLID
    }
}

enum class DepthMaskShapeType(val id: String, val label: String) {
    ALPINE_PEAK("alpine_peak", "Alpine Peak"),
    ASTRONAUT_HELMET("astronaut_helmet", "Helmet Dome"),
    KYOTO_RIDGES("kyoto_ridges", "Pine Ridge"),
    GLASS_MONOLITH("glass_monolith", "Glass Wave"),
    HORIZON_CURVE("horizon_curve", "Horizon"),
    ARCH_PORTAL("arch_portal", "Arch"),
    CENTER_DOME("center_dome", "Dome"),
    MOUNTAIN_RIDGE("mountain_ridge", "Peaks"),
    SOFT_BOTTOM("soft_bottom", "Soft Fade");

    companion object {
        fun fromId(id: String): DepthMaskShapeType = entries.firstOrNull { it.id == id } ?: HORIZON_CURVE
    }
}

enum class ProceduralSceneType(val id: String) {
    NONE("none"),
    AURORA_FLOW("aurora_flow"),
    CHRONO_RINGS("chrono_rings"),
    SOLAR_ECLIPSE("solar_eclipse"),
    OBSIDIAN_HORIZON("obsidian_horizon");

    companion object {
        fun fromId(id: String): ProceduralSceneType = entries.firstOrNull { it.id == id } ?: NONE
    }
}

enum class WallpaperCategory(val label: String) {
    ALL("All"),
    NARUTO("Naruto"),
    GOJO("Gojo"),
    ATTITUDE("Attitude"),
    DARK_NEON("Dark/Neon"),
    AMOLED_4K("Amoled 4K"),
    FAVORITES("Favorites")
}

enum class PreviewMode(val label: String) {
    LOCK("Lock"),
    HOME("Home"),
    AOD("AOD")
}

enum class AppTab(val label: String) {
    HOME("Home"),
    CATEGORIES("Categories"),
    FAVORITES("Favorites"),
    SETTINGS("Settings")
}

data class AnimeWallpaper(
    val id: String,
    val title: String,
    val character: String,
    @DrawableRes val drawableRes: Int
)

data class DepthWallpaperItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val categories: Set<WallpaperCategory>,
    @param:DrawableRes val imageRes: Int? = null,
    val proceduralScene: ProceduralSceneType = ProceduralSceneType.NONE,
    val defaultMaskShape: DepthMaskShapeType,
    val defaultFont: ClockFontStyle,
    val defaultFill: ClockFillStyle,
    val defaultPrimaryColor: Long,
    val defaultSecondaryColor: Long,
    val defaultClockScale: Float = 1.0f,
    val defaultClockVerticalBias: Float = 0.28f,
    val defaultMaskOffset: Float = 0.0f,
    val defaultMaskFeather: Float = 0.015f,
    val isLiveAnimated: Boolean = false,
    val featured: Boolean = false,
    val isCustomPhoto: Boolean = false,
    val resolution: String = "4K UHD",
    val fileSize: String = "4.8 MB"
)

data class ClockCustomization(
    val wallpaperId: String = "naruto_1",
    val fontStyle: ClockFontStyle = ClockFontStyle.BEBAS,
    val fillStyle: ClockFillStyle = ClockFillStyle.GRADIENT,
    val primaryColorHex: Long = 0xFFFFFFFFL,
    val secondaryColorHex: Long = 0xFF93C5FDL,
    val clockOpacity: Float = 0.96f,
    val clockScale: Float = 1.08f,
    val clockVerticalBias: Float = 0.30f,
    val depthEnabled: Boolean = true,
    val maskOffset: Float = 0.0f,
    val maskFeather: Float = 0.012f,
    val backgroundDim: Float = 0.08f,
    val parallaxStrength: Float = 0.72f,
    val ambientParticles: Boolean = true,
    val use24Hour: Boolean = false,
    val showSeconds: Boolean = false,
    val showDate: Boolean = true,
    val customPhotoUri: String? = null,
    val customMaskShape: DepthMaskShapeType = DepthMaskShapeType.CENTER_DOME
) {
    val primaryColor: Color get() = Color(primaryColorHex)
    val secondaryColor: Color get() = Color(secondaryColorHex)
}

data class EngineSettings(
    val gyroParallaxEnabled: Boolean = true,
    val highRefreshRate60fps: Boolean = true,
    val batterySaverDim: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val downloadQuality4K: Boolean = true,
    val autoWallpaperChanger: Boolean = false
)

object WallpaperCatalog {
    const val CUSTOM_PHOTO_ID = "custom_photo"

    val swatches: List<Pair<Long, Long>> = listOf(
        0xFFFFFFFFL to 0xFFA5B4FCL, // Pure Ice
        0xFF5EEAD4L to 0xFF38BDF8L, // Aurora Cyan
        0xFFF3C969L to 0xFFFB923CL, // Champagne Gold
        0xFFF472B6L to 0xFFA78BFAL, // Nebula Rose
        0xFFFB7185L to 0xFFFDA4AFL, // Kyoto Vermilion
        0xFF6EE7B7L to 0xFF34D399L, // Jade Glass
        0xFFE2E8F0L to 0xFF64748BL, // Titanium
        0xFF7C9EFFL to 0xFFC4B5FDL  // Electric Indigo
    )

    val searchTags: List<String> = listOf("Naruto", "Gojo", "Itachi", "Sung Jin-Woo", "4K", "AMOLED", "Cyberpunk", "Attitude", "Minimal")

    val items: List<DepthWallpaperItem> = listOf(
        DepthWallpaperItem(
            id = "naruto_1",
            title = "Sage Mode Glare",
            subtitle = "Naruto Uzumaki · Chakra rim light",
            categories = setOf(WallpaperCategory.NARUTO, WallpaperCategory.ATTITUDE, WallpaperCategory.DARK_NEON, WallpaperCategory.AMOLED_4K),
            imageRes = R.drawable.img_wp_naruto_attitude_1798670838593,
            defaultMaskShape = DepthMaskShapeType.ALPINE_PEAK,
            defaultFont = ClockFontStyle.BEBAS,
            defaultFill = ClockFillStyle.GRADIENT,
            defaultPrimaryColor = 0xFFFFFBEBL,
            defaultSecondaryColor = 0xFFFB923CL,
            defaultClockScale = 1.15f,
            defaultClockVerticalBias = 0.35f,
            defaultMaskOffset = 0.0f,
            defaultMaskFeather = 0.008f,
            isLiveAnimated = true,
            featured = true,
            resolution = "3840x2160 4K",
            fileSize = "5.2 MB"
        ),
        DepthWallpaperItem(
            id = "gojo_1",
            title = "Limitless Gaze",
            subtitle = "Gojo Satoru · Infinity aura",
            categories = setOf(WallpaperCategory.GOJO, WallpaperCategory.ATTITUDE, WallpaperCategory.DARK_NEON, WallpaperCategory.AMOLED_4K),
            imageRes = R.drawable.img_wp_gojo_attitude_1798670840008,
            defaultMaskShape = DepthMaskShapeType.CENTER_DOME,
            defaultFont = ClockFontStyle.OUTFIT,
            defaultFill = ClockFillStyle.GLASS,
            defaultPrimaryColor = 0xFFE0F2FEL,
            defaultSecondaryColor = 0xFF38BDF8L,
            defaultClockScale = 1.08f,
            defaultClockVerticalBias = 0.34f,
            defaultMaskOffset = 0.0f,
            defaultMaskFeather = 0.008f,
            isLiveAnimated = true,
            featured = true,
            resolution = "3840x2160 4K",
            fileSize = "4.9 MB"
        ),
        DepthWallpaperItem(
            id = "anime_1",
            title = "Midnight Ronin",
            subtitle = "Attitude OC · Cyber neon rain",
            categories = setOf(WallpaperCategory.ATTITUDE, WallpaperCategory.DARK_NEON, WallpaperCategory.AMOLED_4K),
            imageRes = R.drawable.img_wp_anime_attitude_1798670838221,
            defaultMaskShape = DepthMaskShapeType.ARCH_PORTAL,
            defaultFont = ClockFontStyle.SYNE,
            defaultFill = ClockFillStyle.GRADIENT,
            defaultPrimaryColor = 0xFFECFEFFL,
            defaultSecondaryColor = 0xFF5EEAD4L,
            defaultClockScale = 1.12f,
            defaultClockVerticalBias = 0.35f,
            defaultMaskOffset = 0.0f,
            defaultMaskFeather = 0.01f,
            isLiveAnimated = true,
            featured = true,
            resolution = "3840x2160 4K",
            fileSize = "5.6 MB"
        ),
        DepthWallpaperItem(
            id = "alpine_peak",
            title = "Alpine Peak",
            subtitle = "Twilight starfield depth",
            categories = setOf(WallpaperCategory.DARK_NEON, WallpaperCategory.AMOLED_4K),
            imageRes = R.drawable.img_wp_alpine_1798670172579,
            defaultMaskShape = DepthMaskShapeType.ALPINE_PEAK,
            defaultFont = ClockFontStyle.BEBAS,
            defaultFill = ClockFillStyle.GRADIENT,
            defaultPrimaryColor = 0xFFFFFFFFL,
            defaultSecondaryColor = 0xFF93C5FDL,
            defaultClockScale = 1.18f,
            defaultClockVerticalBias = 0.36f,
            defaultMaskOffset = 0.0f,
            defaultMaskFeather = 0.008f,
            isLiveAnimated = true,
            resolution = "3840x2160 4K",
            fileSize = "4.7 MB"
        ),
        DepthWallpaperItem(
            id = "astral_helmet",
            title = "Astral Odyssey",
            subtitle = "Studio visor rim light",
            categories = setOf(WallpaperCategory.DARK_NEON, WallpaperCategory.ATTITUDE),
            imageRes = R.drawable.img_wp_astronaut_1798670172347,
            defaultMaskShape = DepthMaskShapeType.ASTRONAUT_HELMET,
            defaultFont = ClockFontStyle.OUTFIT,
            defaultFill = ClockFillStyle.SOLID,
            defaultPrimaryColor = 0xFFF5F7FBL,
            defaultSecondaryColor = 0xFF5EEAD4L,
            defaultClockScale = 1.06f,
            defaultClockVerticalBias = 0.35f,
            defaultMaskOffset = 0.0f,
            defaultMaskFeather = 0.008f,
            isLiveAnimated = true,
            resolution = "3840x2160 4K",
            fileSize = "4.4 MB"
        ),
        DepthWallpaperItem(
            id = "glass_monolith",
            title = "Glass Monolith",
            subtitle = "Emerald caustic sculpture",
            categories = setOf(WallpaperCategory.DARK_NEON, WallpaperCategory.AMOLED_4K),
            imageRes = R.drawable.img_wp_monolith_1798670174082,
            defaultMaskShape = DepthMaskShapeType.GLASS_MONOLITH,
            defaultFont = ClockFontStyle.PLAYFAIR,
            defaultFill = ClockFillStyle.GLASS,
            defaultPrimaryColor = 0xFFE6FFFAL,
            defaultSecondaryColor = 0xFF5EEAD4L,
            defaultClockScale = 1.08f,
            defaultClockVerticalBias = 0.34f,
            defaultMaskOffset = 0.0f,
            defaultMaskFeather = 0.01f,
            isLiveAnimated = true,
            resolution = "3840x2160 4K",
            fileSize = "4.8 MB"
        ),
        DepthWallpaperItem(
            id = "kyoto_mist",
            title = "Kyoto Mist",
            subtitle = "Torii twilight silhouette",
            categories = setOf(WallpaperCategory.DARK_NEON),
            imageRes = R.drawable.img_wp_kyoto_1798670172546,
            defaultMaskShape = DepthMaskShapeType.KYOTO_RIDGES,
            defaultFont = ClockFontStyle.PLAYFAIR,
            defaultFill = ClockFillStyle.GRADIENT,
            defaultPrimaryColor = 0xFFFFF1F2L,
            defaultSecondaryColor = 0xFFFDA4AFL,
            defaultClockScale = 1.02f,
            defaultClockVerticalBias = 0.32f,
            defaultMaskOffset = 0.0f,
            defaultMaskFeather = 0.012f,
            isLiveAnimated = true,
            resolution = "3840x2160 4K",
            fileSize = "4.1 MB"
        )
    )

    fun customPhotoItem(): DepthWallpaperItem = DepthWallpaperItem(
        id = CUSTOM_PHOTO_ID,
        title = "My Custom Wallpaper",
        subtitle = "Custom 4K depth mask",
        categories = setOf(WallpaperCategory.DARK_NEON, WallpaperCategory.ATTITUDE),
        imageRes = null,
        proceduralScene = ProceduralSceneType.NONE,
        defaultMaskShape = DepthMaskShapeType.CENTER_DOME,
        defaultFont = ClockFontStyle.BEBAS,
        defaultFill = ClockFillStyle.SOLID,
        defaultPrimaryColor = 0xFFFFFFFFL,
        defaultSecondaryColor = 0xFF7C9EFFL,
        defaultClockScale = 1.12f,
        defaultClockVerticalBias = 0.32f,
        defaultMaskOffset = 0.0f,
        defaultMaskFeather = 0.018f,
        isLiveAnimated = true,
        isCustomPhoto = true,
        resolution = "Original 4K",
        fileSize = "3.8 MB"
    )

    fun findById(id: String): DepthWallpaperItem {
        if (id == CUSTOM_PHOTO_ID) return customPhotoItem()
        return items.firstOrNull { it.id == id } ?: items.first()
    }

    fun defaultCustomizationFor(
        item: DepthWallpaperItem,
        use24Hour: Boolean = false,
        showSeconds: Boolean = false,
        showDate: Boolean = true,
        existingCustomUri: String? = null
    ): ClockCustomization = ClockCustomization(
        wallpaperId = item.id,
        fontStyle = item.defaultFont,
        fillStyle = item.defaultFill,
        primaryColorHex = item.defaultPrimaryColor,
        secondaryColorHex = item.defaultSecondaryColor,
        clockOpacity = 0.96f,
        clockScale = item.defaultClockScale,
        clockVerticalBias = item.defaultClockVerticalBias,
        depthEnabled = true,
        maskOffset = item.defaultMaskOffset,
        maskFeather = item.defaultMaskFeather,
        backgroundDim = if (item.proceduralScene == ProceduralSceneType.NONE) 0.06f else 0.0f,
        parallaxStrength = 0.72f,
        ambientParticles = true,
        use24Hour = use24Hour,
        showSeconds = showSeconds,
        showDate = showDate,
        customPhotoUri = if (item.isCustomPhoto) existingCustomUri else null,
        customMaskShape = item.defaultMaskShape
    )
}
