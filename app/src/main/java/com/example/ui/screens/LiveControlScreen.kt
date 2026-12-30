package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ClockCustomization
import com.example.model.DepthWallpaperItem
import com.example.model.EngineSettings
import com.example.model.PreviewMode
import com.example.ui.components.DepthClockPreview
import com.example.ui.components.LiveBadge
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceCyan
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun LiveControlScreen(
    activeItem: DepthWallpaperItem,
    activeConfig: ClockCustomization,
    engineSettings: EngineSettings,
    previewMode: PreviewMode,
    isApplyingStill: Boolean,
    nowMillis: Long,
    onSetPreviewMode: (PreviewMode) -> Unit,
    onOpenStudio: () -> Unit,
    onSetLiveWallpaper: () -> Unit,
    onApplyStillWallpaper: (setLock: Boolean, setHome: Boolean) -> Unit,
    onUpdateEngineSettings: ((EngineSettings) -> EngineSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Apply Anime Wallpaper",
                    style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                )
                Text(
                    text = "${activeItem.title} · ${activeConfig.fontStyle.label} · 100% Free",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
            }
            LiveBadge()
        }

        // Interactive Phone Frame Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .aspectRatio(9f / 16.5f)
                .clip(RoundedCornerShape(32.dp))
                .border(2.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(32.dp))
                .testTag("live_active_preview")
        ) {
            DepthClockPreview(
                item = activeItem,
                config = activeConfig,
                nowMillis = nowMillis,
                previewMode = previewMode,
                showChromeOverlay = true,
                enableGyro = engineSettings.gyroParallaxEnabled,
                enableDragTilt = true,
                animateLive = true,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Preview Mode Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .background(ObsidianSurface)
                .border(1.dp, HairlineBorder, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            PreviewMode.entries.forEach { mode ->
                val selected = previewMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(if (selected) ElectricIndigo.copy(alpha = 0.24f) else Color.Transparent)
                        .clickable { onSetPreviewMode(mode) }
                        .testTag("live_mode_${mode.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = if (selected) Color.White else TextSecondary,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    )
                }
            }
        }

        // Primary Wallpaper Action Buttons (Lock Screen, Home Screen, Both)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = { onApplyStillWallpaper(true, false) },
                enabled = !isApplyingStill,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = IceCyan,
                    contentColor = OnAccentDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("apply_lock_screen_btn")
            ) {
                if (isApplyingStill) {
                    CircularProgressIndicator(color = OnAccentDark, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Icon(imageVector = Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Set Lock Screen", style = MaterialTheme.typography.labelLarge)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onApplyStillWallpaper(false, true) },
                    enabled = !isApplyingStill,
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("apply_home_screen_btn")
                ) {
                    Icon(imageVector = Icons.Rounded.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp), tint = IceCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Set Home", style = MaterialTheme.typography.labelLarge.copy(color = Color.White))
                }
                OutlinedButton(
                    onClick = { onApplyStillWallpaper(true, true) },
                    enabled = !isApplyingStill,
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("apply_both_screens_btn")
                ) {
                    Icon(imageVector = Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp), tint = IceCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Set Both", style = MaterialTheme.typography.labelLarge.copy(color = Color.White))
                }
            }

            OutlinedButton(
                onClick = onOpenStudio,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("edit_active_studio_btn")
            ) {
                Icon(imageVector = Icons.Rounded.Tune, contentDescription = null, tint = IceCyan, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Customize Depth Clock & Font", style = MaterialTheme.typography.labelLarge.copy(color = Color.White))
            }
        }

        // Engine Controls Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(ObsidianSurfaceElevated)
                .border(1.dp, HairlineBorder, RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Live Engine Controls",
                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
            )
            EngineToggleRow(
                icon = Icons.Rounded.Explore,
                title = "Gyroscope Parallax",
                subtitle = "Tilt layers smoothly using motion sensors",
                checked = engineSettings.gyroParallaxEnabled,
                onCheckedChange = { checked ->
                    onUpdateEngineSettings { it.copy(gyroParallaxEnabled = checked) }
                },
                testTag = "toggle_gyro_parallax"
            )
            EngineToggleRow(
                icon = Icons.Rounded.Speed,
                title = "60 FPS Ultra-Smooth",
                subtitle = "Turn off for eco 30 FPS rendering",
                checked = engineSettings.highRefreshRate60fps,
                onCheckedChange = { checked ->
                    onUpdateEngineSettings { it.copy(highRefreshRate60fps = checked) }
                },
                testTag = "toggle_60fps"
            )
            EngineToggleRow(
                icon = Icons.Rounded.BatterySaver,
                title = "Battery Saver Dimming",
                subtitle = "Lower clock glow intensity on low battery",
                checked = engineSettings.batterySaverDim,
                onCheckedChange = { checked ->
                    onUpdateEngineSettings { it.copy(batterySaverDim = checked) }
                },
                testTag = "toggle_battery_dim"
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun EngineToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.06f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) IceCyan else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnAccentDark,
                checkedTrackColor = IceCyan
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
