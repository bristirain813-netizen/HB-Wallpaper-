package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MotionPhotosAuto
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClockCustomization
import com.example.model.ClockFillStyle
import com.example.model.ClockFontStyle
import com.example.model.DepthMaskShapeType
import com.example.model.DepthWallpaperItem
import com.example.model.PreviewMode
import com.example.model.WallpaperCatalog
import com.example.ui.components.DepthClockPreview
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceCyan
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VermilionGlow

private enum class StudioTab(val label: String, val icon: ImageVector) {
    CLOCK("Clock", Icons.Rounded.Schedule),
    DEPTH("Depth", Icons.Rounded.Layers),
    COLOR("Color", Icons.Rounded.ColorLens),
    MOTION("Motion", Icons.Rounded.MotionPhotosAuto)
}

@Composable
fun DepthStudioScreen(
    item: DepthWallpaperItem,
    config: ClockCustomization,
    previewMode: PreviewMode,
    isFavorite: Boolean,
    gyroEnabled: Boolean,
    nowMillis: Long,
    onUpdateConfig: ((ClockCustomization) -> ClockCustomization) -> Unit,
    onSetPreviewMode: (PreviewMode) -> Unit,
    onToggleFavorite: () -> Unit,
    onSavePreset: () -> Unit,
    onApplyLive: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var controlsVisible by remember { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(StudioTab.CLOCK) }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // Full-bleed live interactive 3-layer Depth Canvas
        DepthClockPreview(
            item = item,
            config = config,
            nowMillis = nowMillis,
            previewMode = previewMode,
            showChromeOverlay = !controlsVisible,
            enableGyro = gyroEnabled,
            enableDragTilt = true,
            animateLive = true,
            modifier = Modifier.fillMaxSize()
        )

        // Top Bar Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("studio_back_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.52f))
                        .border(0.8.dp, HairlineBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Preview Mode Pill
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.56f))
                    .border(0.8.dp, HairlineBorder, CircleShape)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                PreviewMode.entries.forEach { mode ->
                    val selected = previewMode == mode
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(if (selected) Color.White.copy(alpha = 0.22f) else Color.Transparent)
                            .clickable { onSetPreviewMode(mode) }
                            .padding(horizontal = 12.dp)
                            .testTag("studio_mode_${mode.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.65f),
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            )
                        )
                    }
                }
            }

            Row {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("studio_fav_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.52f))
                            .border(0.8.dp, HairlineBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) VermilionGlow else Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                IconButton(
                    onClick = { controlsVisible = !controlsVisible },
                    modifier = Modifier.testTag("studio_hide_ui_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.52f))
                            .border(0.8.dp, HairlineBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (controlsVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle UI preview",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Bottom Frosted Customization Sheet
        AnimatedVisibility(
            visible = controlsVisible,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(ObsidianSurface.copy(alpha = 0.92f))
                    .border(
                        width = 1.dp,
                        color = HairlineBorder,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                    )
                    .navigationBarsPadding()
                    .padding(top = 12.dp, bottom = 14.dp)
            ) {
                // Drag Handle Visual
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Studio Tool Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StudioTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) ElectricIndigo.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.05f)
                                )
                                .border(
                                    0.8.dp,
                                    if (selected) ElectricIndigo.copy(alpha = 0.7f) else Color.Transparent,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { activeTab = tab }
                                .testTag("studio_tab_${tab.name.lowercase()}"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = if (selected) IceCyan else TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (selected) Color.White else TextSecondary,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Dynamic Panel Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (activeTab) {
                        StudioTab.CLOCK -> ClockControlsPanel(config, onUpdateConfig)
                        StudioTab.DEPTH -> DepthControlsPanel(item, config, onUpdateConfig)
                        StudioTab.COLOR -> ColorControlsPanel(config, onUpdateConfig)
                        StudioTab.MOTION -> MotionControlsPanel(config, onUpdateConfig)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Sticky Primary CTA Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .height(52.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, HairlineBorder, CircleShape)
                            .clickable(onClick = onSavePreset)
                            .padding(horizontal = 20.dp)
                            .testTag("studio_save_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save", style = MaterialTheme.typography.labelLarge.copy(color = Color.White))
                        }
                    }

                    Button(
                        onClick = onApplyLive,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = IceCyan,
                            contentColor = OnAccentDark
                        ),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("studio_apply_live_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Wallpaper,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Apply Live", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockControlsPanel(
    config: ClockCustomization,
    onUpdateConfig: ((ClockCustomization) -> ClockCustomization) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(ClockFontStyle.entries) { font ->
            val selected = config.fontStyle == font
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) ElectricIndigo.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.06f))
                    .border(1.dp, if (selected) ElectricIndigo else HairlineBorder, RoundedCornerShape(12.dp))
                    .clickable { onUpdateConfig { it.copy(fontStyle = font) } }
                    .padding(horizontal = 14.dp)
                    .testTag("font_chip_${font.id}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = font.label,
                    fontFamily = font.fontFamily,
                    fontSize = 16.sp,
                    color = if (selected) Color.White else TextSecondary
                )
            }
        }
    }

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(ClockFillStyle.entries) { fill ->
            FilterChip(
                selected = config.fillStyle == fill,
                onClick = { onUpdateConfig { it.copy(fillStyle = fill) } },
                label = { Text(fill.label) },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.White.copy(alpha = 0.06f),
                    labelColor = TextSecondary,
                    selectedContainerColor = IceCyan.copy(alpha = 0.2f),
                    selectedLabelColor = IceCyan
                ),
                modifier = Modifier.height(48.dp)
            )
        }
    }

    StudioSliderRow(
        label = "Scale",
        value = config.clockScale,
        range = 0.7f..1.45f,
        display = "${(config.clockScale * 100).toInt()}%",
        onValueChange = { v -> onUpdateConfig { it.copy(clockScale = v) } }
    )
}

@Composable
private fun DepthControlsPanel(
    item: DepthWallpaperItem,
    config: ClockCustomization,
    onUpdateConfig: ((ClockCustomization) -> ClockCustomization) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "3D Depth Layer Occlusion",
            style = MaterialTheme.typography.bodyLarge.copy(color = Color.White, fontWeight = FontWeight.Medium)
        )
        Switch(
            checked = config.depthEnabled,
            onCheckedChange = { checked -> onUpdateConfig { it.copy(depthEnabled = checked) } },
            colors = SwitchDefaults.colors(checkedThumbColor = OnAccentDark, checkedTrackColor = IceCyan),
            modifier = Modifier.testTag("studio_depth_toggle")
        )
    }

    StudioSliderRow(
        label = "Clock Height",
        value = config.clockVerticalBias,
        range = 0.16f..0.52f,
        display = "${(config.clockVerticalBias * 100).toInt()}%",
        onValueChange = { v -> onUpdateConfig { it.copy(clockVerticalBias = v) } }
    )

    if (item.isCustomPhoto) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(
                listOf(
                    DepthMaskShapeType.CENTER_DOME,
                    DepthMaskShapeType.MOUNTAIN_RIDGE,
                    DepthMaskShapeType.ARCH_PORTAL,
                    DepthMaskShapeType.HORIZON_CURVE,
                    DepthMaskShapeType.SOFT_BOTTOM
                )
            ) { shape ->
                FilterChip(
                    selected = config.customMaskShape == shape,
                    onClick = { onUpdateConfig { it.copy(customMaskShape = shape) } },
                    label = { Text(shape.label) },
                    shape = CircleShape,
                    modifier = Modifier.height(48.dp)
                )
            }
        }
    } else {
        StudioSliderRow(
            label = "Mask Shift",
            value = config.maskOffset,
            range = -0.14f..0.14f,
            display = "${(config.maskOffset * 100).toInt()}",
            onValueChange = { v -> onUpdateConfig { it.copy(maskOffset = v) } }
        )
    }
}

@Composable
private fun ColorControlsPanel(
    config: ClockCustomization,
    onUpdateConfig: ((ClockCustomization) -> ClockCustomization) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(WallpaperCatalog.swatches) { (primaryHex, secondaryHex) ->
            val selected = config.primaryColorHex == primaryHex && config.secondaryColorHex == secondaryHex
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) Color.White else HairlineBorder,
                        shape = CircleShape
                    )
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(primaryHex), Color(secondaryHex))
                        )
                    )
                    .clickable {
                        onUpdateConfig {
                            it.copy(
                                primaryColorHex = primaryHex,
                                secondaryColorHex = secondaryHex
                            )
                        }
                    }
                    .testTag("color_swatch_$primaryHex")
            )
        }
    }

    StudioSliderRow(
        label = "Opacity",
        value = config.clockOpacity,
        range = 0.35f..1f,
        display = "${(config.clockOpacity * 100).toInt()}%",
        onValueChange = { v -> onUpdateConfig { it.copy(clockOpacity = v) } }
    )

    StudioSliderRow(
        label = "Backdrop Dim",
        value = config.backgroundDim,
        range = 0f..0.55f,
        display = "${(config.backgroundDim * 100).toInt()}%",
        onValueChange = { v -> onUpdateConfig { it.copy(backgroundDim = v) } }
    )
}

@Composable
private fun MotionControlsPanel(
    config: ClockCustomization,
    onUpdateConfig: ((ClockCustomization) -> ClockCustomization) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Ambient Drift Particles",
            style = MaterialTheme.typography.bodyLarge.copy(color = Color.White, fontWeight = FontWeight.Medium)
        )
        Switch(
            checked = config.ambientParticles,
            onCheckedChange = { checked -> onUpdateConfig { it.copy(ambientParticles = checked) } },
            colors = SwitchDefaults.colors(checkedThumbColor = OnAccentDark, checkedTrackColor = IceCyan),
            modifier = Modifier.testTag("studio_particles_toggle")
        )
    }

    StudioSliderRow(
        label = "3D Parallax",
        value = config.parallaxStrength,
        range = 0f..1.4f,
        display = "${(config.parallaxStrength * 100).toInt()}%",
        onValueChange = { v -> onUpdateConfig { it.copy(parallaxStrength = v) } }
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Drag preview to test depth tilt",
            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
        )
        Text(
            text = if (config.use24Hour) "24H" else "12H",
            style = MaterialTheme.typography.labelLarge.copy(color = IceCyan),
            modifier = Modifier
                .clip(CircleShape)
                .clickable { onUpdateConfig { it.copy(use24Hour = !it.use24Hour) } }
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun StudioSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    display: String,
    onValueChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary),
            modifier = Modifier.width(84.dp)
        )
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = IceCyan,
                activeTrackColor = ElectricIndigo,
                inactiveTrackColor = Color.White.copy(alpha = 0.14f)
            ),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = display,
            style = MaterialTheme.typography.labelMedium.copy(color = Color.White),
            modifier = Modifier.width(42.dp)
        )
    }
}
