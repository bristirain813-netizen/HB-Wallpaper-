package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.model.EngineSettings
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldUnlock
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceCyan
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    engineSettings: EngineSettings,
    onUpdateEngineSettings: ((EngineSettings) -> EngineSettings) -> Unit,
    onClearCache: () -> Unit,
    modifier: Modifier = Modifier
) {
    var cacheSize by remember { mutableStateOf("48.6 MB") }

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
                    text = "HB Wallpaper Settings",
                    style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                )
                Text(
                    text = "High-HD & 4K · 100% Free",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(EmeraldUnlock.copy(alpha = 0.18f))
                    .border(1.dp, EmeraldUnlock.copy(alpha = 0.55f), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "UNLOCKED",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = EmeraldUnlock,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        // 100% Free Pass Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            ChampagneGold.copy(alpha = 0.16f),
                            EmeraldUnlock.copy(alpha = 0.14f),
                            ObsidianSurfaceElevated
                        )
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(ChampagneGold.copy(alpha = 0.6f), EmeraldUnlock.copy(alpha = 0.4f))
                    ),
                    shape = RoundedCornerShape(26.dp)
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Rounded.Verified, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "100% Free & No Paywalls",
                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                    )
                }
                Text(
                    text = "HB Wallpaper has zero subscription walls, no coin locks, and no forced ads. Enjoy unlimited 4K downloads and live lock screen previews forever.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.8f))
                )
            }
        }

        // Preferences Card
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
                text = "Download & Storage",
                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
            )

            SettingsSwitchRow(
                icon = Icons.Rounded.Download,
                title = "Ultra 4K Original Download",
                subtitle = "Save maximum resolution wallpapers to Gallery",
                checked = engineSettings.downloadQuality4K,
                onCheckedChange = { checked ->
                    onUpdateEngineSettings { it.copy(downloadQuality4K = checked) }
                },
                testTag = "setting_download_4k"
            )

            SettingsSwitchRow(
                icon = Icons.Rounded.Sync,
                title = "Auto-Wallpaper Rotation",
                subtitle = "Rotate featured anime wallpapers daily",
                checked = engineSettings.autoWallpaperChanger,
                onCheckedChange = { checked ->
                    onUpdateEngineSettings { it.copy(autoWallpaperChanger = checked) }
                },
                testTag = "setting_auto_wallpaper"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.06f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Rounded.CleaningServices, contentDescription = null, tint = IceCyan, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "Disk Cache Size", style = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary))
                        Text(text = "Current: $cacheSize", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                    }
                }
                OutlinedButton(
                    onClick = {
                        onClearCache()
                        cacheSize = "0.0 KB"
                    },
                    shape = CircleShape,
                    modifier = Modifier.testTag("clear_cache_btn")
                ) {
                    Text("Clear", style = MaterialTheme.typography.labelMedium.copy(color = Color.White))
                }
            }
        }

        // Appearance & Info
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
                text = "Appearance & About",
                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.06f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Rounded.Palette, contentDescription = null, tint = IceCyan, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "Dark AMOLED Theme", style = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary))
                    Text(text = "Optimized pure black #000000 OLED contrast", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.06f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Rounded.Info, contentDescription = null, tint = IceCyan, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "HB Wallpaper v2.4", style = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary))
                    Text(text = "Powered by Kotlin, Jetpack Compose, & Coil", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SettingsSwitchRow(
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
                Icon(imageVector = icon, contentDescription = null, tint = if (checked) IceCyan else TextSecondary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary, fontWeight = FontWeight.Medium))
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = OnAccentDark, checkedTrackColor = IceCyan),
            modifier = Modifier.testTag(testTag)
        )
    }
}
