package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DepthMaskShapeType
import com.example.model.DepthWallpaperItem
import com.example.model.WallpaperCatalog
import com.example.ui.components.AllAccessFreeBadge
import com.example.ui.components.DepthClockPreview
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceCyan
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CreateScreen(
    customPhotoUri: String?,
    favorites: Set<String>,
    use24Hour: Boolean,
    showDate: Boolean,
    nowMillis: Long,
    onCustomPhotoSelected: (String, DepthMaskShapeType) -> Unit,
    onOpenStudio: (DepthWallpaperItem, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val customShapes = remember {
        listOf(
            DepthMaskShapeType.CENTER_DOME,
            DepthMaskShapeType.MOUNTAIN_RIDGE,
            DepthMaskShapeType.ARCH_PORTAL,
            DepthMaskShapeType.HORIZON_CURVE,
            DepthMaskShapeType.SOFT_BOTTOM
        )
    }
    var selectedMask by remember { mutableStateOf(DepthMaskShapeType.CENTER_DOME) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onCustomPhotoSelected(uri.toString(), selectedMask)
        }
    }

    val favoriteItems = remember(favorites) {
        WallpaperCatalog.items.filter { it.id in favorites }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Photo Depth Studio",
                    style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                )
                Text(
                    text = "Turn any photo into a live depth clock",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
            }
            AllAccessFreeBadge(compact = true)
        }

        // Photo Picker Hero Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            ElectricIndigo.copy(alpha = 0.20f),
                            SoftViolet.copy(alpha = 0.14f),
                            ObsidianSurfaceElevated
                        )
                    )
                )
                .border(1.dp, ElectricIndigo.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
                .padding(22.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(IceCyan.copy(alpha = 0.14f))
                        .border(1.dp, IceCyan.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddPhotoAlternate,
                        contentDescription = null,
                        tint = IceCyan,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Import From Gallery",
                    style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Zero-permission Android Photo Picker. Pick a portrait, skyline, or pet photo and tuck the clock behind your subject.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = IceCyan,
                        contentColor = OnAccentDark
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("pick_photo_button")
                ) {
                    Icon(imageVector = Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (customPhotoUri.isNullOrBlank()) "Choose Your Photo" else "Pick Another Photo",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                if (!customPhotoUri.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, HairlineBorder, CircleShape)
                            .clickable {
                                onOpenStudio(WallpaperCatalog.customPhotoItem(), customPhotoUri)
                            }
                            .testTag("edit_saved_photo_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Resume Last Photo Design",
                            style = MaterialTheme.typography.labelLarge.copy(color = Color.White)
                        )
                    }
                }
            }
        }

        // Depth Mask Silhouette Selector
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Layers,
                    contentDescription = null,
                    tint = ElectricIndigo,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Starting Depth Mask",
                    style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(customShapes) { shape ->
                    val selected = selectedMask == shape
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) ElectricIndigo.copy(alpha = 0.24f) else ObsidianSurface
                            )
                            .border(
                                1.dp,
                                if (selected) ElectricIndigo else HairlineBorder,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { selectedMask = shape }
                            .padding(horizontal = 16.dp)
                            .testTag("mask_preset_${shape.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = shape.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (selected) Color.White else TextSecondary,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }

        // Saved Favorites Quick Remix Strip
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Quick Remix Favorites",
                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
            )
            if (favoriteItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(ObsidianSurface)
                        .border(1.dp, HairlineBorder, RoundedCornerShape(18.dp))
                        .padding(18.dp)
                ) {
                    Text(
                        text = "Favorite wallpapers from Discover to remix them quickly here.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(favoriteItems, key = { it.id }) { item ->
                        val cfg = remember(item.id, use24Hour, showDate) {
                            WallpaperCatalog.defaultCustomizationFor(
                                item = item,
                                use24Hour = use24Hour,
                                showSeconds = false,
                                showDate = showDate
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(126.dp)
                                .aspectRatio(9f / 16f)
                                .clip(RoundedCornerShape(18.dp))
                                .border(1.dp, HairlineBorder, RoundedCornerShape(18.dp))
                                .clickable { onOpenStudio(item, null) }
                                .testTag("quick_remix_${item.id}")
                        ) {
                            DepthClockPreview(
                                item = item,
                                config = cfg,
                                nowMillis = nowMillis,
                                compactThumbnail = true,
                                animateLive = false,
                                modifier = Modifier.fillMaxSize()
                            )
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
