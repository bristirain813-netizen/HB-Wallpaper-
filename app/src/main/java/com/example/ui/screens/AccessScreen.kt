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
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClockCustomization
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.EmeraldUnlock
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceCyan
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AccessScreen(
    activeConfig: ClockCustomization,
    onUpdateTimePrefs: (use24Hour: Boolean, showSeconds: Boolean, showDate: Boolean) -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unlockedPerks = listOf(
        "All 8 Depth Photo & Animated Live Scenes",
        "All 6 Pro Clock Fonts & 4 Fill Styles",
        "Custom Photo Depth Masking Studio",
        "Real-Time Gyroscope 3D Parallax Engine",
        "Always-On Display & Still Export",
        "Zero Subscription · Zero Ads · Forever Free"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "DepthX Pass",
            style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
        )

        // All-Time Free Pass Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            ChampagneGold.copy(alpha = 0.18f),
                            EmeraldUnlock.copy(alpha = 0.14f),
                            ObsidianSurfaceElevated
                        )
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            ChampagneGold.copy(alpha = 0.65f),
                            EmeraldUnlock.copy(alpha = 0.45f)
                        )
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(22.dp)
                .testTag("all_free_pass_card")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(ChampagneGold.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "ALL ACCESS UNLOCKED",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ChampagneGold,
                                    letterSpacing = 1.2.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "Free Forever",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(EmeraldUnlock.copy(alpha = 0.18f))
                            .border(1.dp, EmeraldUnlock.copy(alpha = 0.55f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "ACTIVE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = EmeraldUnlock,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Text(
                    text = "Every subscription feature in DepthX is unlocked for all users permanently. No account, no trials, no hidden locks.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.78f))
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    unlockedPerks.forEach { perk ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = EmeraldUnlock,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = perk,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }
        }

        // Default Clock Preferences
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
                text = "Clock Format Defaults",
                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
            )
            PrefSwitchRow(
                icon = Icons.Rounded.Schedule,
                title = "24-Hour Time",
                checked = activeConfig.use24Hour,
                onCheckedChange = {
                    onUpdateTimePrefs(it, activeConfig.showSeconds, activeConfig.showDate)
                },
                testTag = "pref_24h"
            )
            PrefSwitchRow(
                icon = Icons.Rounded.Timer,
                title = "Show Seconds",
                checked = activeConfig.showSeconds,
                onCheckedChange = {
                    onUpdateTimePrefs(activeConfig.use24Hour, it, activeConfig.showDate)
                },
                testTag = "pref_seconds"
            )
            PrefSwitchRow(
                icon = Icons.Rounded.CalendarToday,
                title = "Show Date Above Clock",
                checked = activeConfig.showDate,
                onCheckedChange = {
                    onUpdateTimePrefs(activeConfig.use24Hour, activeConfig.showSeconds, it)
                },
                testTag = "pref_date"
            )
        }

        OutlinedButton(
            onClick = onResetDefaults,
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("reset_defaults_btn")
        ) {
            Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Reset Studio Defaults",
                style = MaterialTheme.typography.labelLarge.copy(color = TextSecondary)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun PrefSwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) IceCyan else TextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary)
            )
        }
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
