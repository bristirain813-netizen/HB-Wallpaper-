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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.sp
import com.example.model.DepthWallpaperItem
import com.example.model.WallpaperCatalog
import com.example.model.WallpaperCategory
import com.example.ui.components.DepthClockPreview
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceCyan
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CategoriesScreen(
    favorites: Set<String>,
    use24Hour: Boolean,
    showDate: Boolean,
    nowMillis: Long,
    onOpenStudio: (DepthWallpaperItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf<WallpaperCategory?>(null) }

    val allItems = WallpaperCatalog.items
    val filteredItems = remember(searchQuery, selectedTag, selectedCategory) {
        allItems.filter { item ->
            val matchQuery = searchQuery.isBlank() ||
                    item.title.contains(searchQuery, ignoreCase = true) ||
                    item.subtitle.contains(searchQuery, ignoreCase = true)
            val matchTag = selectedTag == null ||
                    item.title.contains(selectedTag!!, ignoreCase = true) ||
                    item.subtitle.contains(selectedTag!!, ignoreCase = true)
            val matchCat = selectedCategory == null || selectedCategory in item.categories
            matchQuery && matchTag && matchCat
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 158.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Search Bar Header
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Explore Categories",
                        style = MaterialTheme.typography.headlineLarge.copy(color = TextPrimary)
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(ElectricIndigo.copy(alpha = 0.22f))
                            .border(1.dp, ElectricIndigo.copy(alpha = 0.5f), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "100% Free 4K",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = IceCyan,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search Naruto, Gojo, 4K, AMOLED...", color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = IceCyan) },
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ObsidianSurface,
                        unfocusedContainerColor = ObsidianSurface,
                        focusedBorderColor = IceCyan,
                        unfocusedBorderColor = HairlineBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("wallpaper_search_input")
                )

                // Tag Suggestions
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(WallpaperCatalog.searchTags) { tag ->
                        val selected = selectedTag == tag
                        Box(
                            modifier = Modifier
                                .height(38.dp)
                                .clip(CircleShape)
                                .background(if (selected) ElectricIndigo else ObsidianSurfaceElevated)
                                .border(1.dp, if (selected) IceCyan else HairlineBorder, CircleShape)
                                .clickable {
                                    selectedTag = if (selected) null else tag
                                }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (selected) Color.White else TextSecondary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                    }
                }

                // Category Cards Grid / Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(WallpaperCategory.entries.filter { it != WallpaperCategory.FAVORITES }) { cat ->
                        val selected = selectedCategory == cat
                        Box(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) IceCyan.copy(alpha = 0.25f) else ObsidianSurface)
                                .border(1.dp, if (selected) IceCyan else HairlineBorder, RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedCategory = if (selected) null else cat
                                }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = if (selected) IceCyan else TextPrimary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }
        }

        // Filtered Results Header
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filteredItems.size} Wallpapers Available",
                    style = MaterialTheme.typography.titleMedium.copy(color = TextSecondary)
                )
                if (selectedTag != null || selectedCategory != null || searchQuery.isNotBlank()) {
                    Text(
                        text = "Reset Filters",
                        style = MaterialTheme.typography.labelMedium.copy(color = IceCyan),
                        modifier = Modifier.clickable {
                            searchQuery = ""
                            selectedTag = null
                            selectedCategory = null
                        }
                    )
                }
            }
        }

        items(filteredItems, key = { it.id }) { item ->
            CategoryWallpaperCard(
                item = item,
                use24Hour = use24Hour,
                showDate = showDate,
                nowMillis = nowMillis,
                onClick = { onOpenStudio(item) }
            )
        }
    }
}

@Composable
private fun CategoryWallpaperCard(
    item: DepthWallpaperItem,
    use24Hour: Boolean,
    showDate: Boolean,
    nowMillis: Long,
    onClick: () -> Unit
) {
    val previewConfig = remember(item.id) {
        WallpaperCatalog.defaultCustomizationFor(item, use24Hour, false, showDate)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(9f / 15.5f)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, HairlineBorder, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("cat_card_${item.id}")
    ) {
        DepthClockPreview(
            item = item,
            config = previewConfig,
            nowMillis = nowMillis,
            compactThumbnail = true,
            animateLive = false,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                maxLines = 1
            )
            Text(
                text = item.resolution,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = IceCyan,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}
