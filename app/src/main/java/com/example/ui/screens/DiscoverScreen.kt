package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.ui.components.AllAccessFreeBadge
import com.example.ui.components.DepthClockPreview
import com.example.ui.components.LiveBadge
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceCyan
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OnAccentDark
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VermilionGlow

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DiscoverScreen(
    selectedCategory: WallpaperCategory,
    favorites: Set<String>,
    use24Hour: Boolean,
    showDate: Boolean,
    nowMillis: Long,
    onSelectCategory: (WallpaperCategory) -> Unit,
    onOpenStudio: (DepthWallpaperItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenAllAccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val featuredItems = remember { WallpaperCatalog.items.filter { it.featured } }
    val filteredItems = remember(selectedCategory, favorites) {
        when (selectedCategory) {
            WallpaperCategory.ALL -> WallpaperCatalog.items
            WallpaperCategory.FAVORITES -> WallpaperCatalog.items.filter { it.id in favorites }
            else -> WallpaperCatalog.items.filter { selectedCategory in it.categories }
        }
    }
    val pagerState = rememberPagerState(pageCount = { featuredItems.size })

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 158.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand Header
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Depth",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "X",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                brush = Brush.linearGradient(colors = listOf(IceCyan, ElectricIndigo)),
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Text(
                        text = "Live Clock Wallpapers",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenAllAccess)
                        .padding(horizontal = 2.dp, vertical = 10.dp)
                        .testTag("all_access_header_badge"),
                    contentAlignment = Alignment.Center
                ) {
                    AllAccessFreeBadge(compact = true)
                }
            }
        }

        // Featured Interactive Depth Hero Carousel
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(end = 28.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("featured_carousel")
                ) { page ->
                    val item = featuredItems[page]
                    val previewConfig = remember(item.id, use24Hour, showDate) {
                        WallpaperCatalog.defaultCustomizationFor(
                            item = item,
                            use24Hour = use24Hour,
                            showSeconds = false,
                            showDate = showDate
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(312.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .border(1.dp, HairlineBorder, RoundedCornerShape(26.dp))
                            .clickable { onOpenStudio(item) }
                            .testTag("featured_card_${item.id}")
                    ) {
                        DepthClockPreview(
                            item = item,
                            config = previewConfig,
                            nowMillis = nowMillis,
                            enableGyro = false,
                            enableDragTilt = false,
                            compactThumbnail = false,
                            animateLive = true,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Bottom Scrim + Title + Customize CTA
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                                    )
                                )
                        )

                        LiveBadge(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                        )

                        IconButton(
                            onClick = { onToggleFavorite(item.id) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .testTag("hero_fav_${item.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .border(0.8.dp, HairlineBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (item.id in favorites) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favorite ${item.title}",
                                    tint = if (item.id in favorites) VermilionGlow else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleLarge.copy(color = Color.White)
                                )
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.72f))
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { onOpenStudio(item) },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = IceCyan,
                                    contentColor = OnAccentDark
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("hero_customize_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Style", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Page Indicator Dots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(featuredItems.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .height(5.dp)
                                .width(if (active) 20.dp else 5.dp)
                                .clip(CircleShape)
                                .background(if (active) IceCyan else Color.White.copy(alpha = 0.25f))
                        )
                    }
                }
            }
        }

        // Category Filter Chips
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Collection",
                        style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = IceCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${filteredItems.size} Unlocked",
                            style = MaterialTheme.typography.labelMedium.copy(color = IceCyan)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(WallpaperCategory.entries) { category ->
                        val selected = selectedCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(category) },
                            label = {
                                Text(
                                    text = category.label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    )
                                )
                            },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ObsidianSurfaceElevated,
                                labelColor = TextSecondary,
                                selectedContainerColor = ElectricIndigo.copy(alpha = 0.22f),
                                selectedLabelColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = HairlineBorder,
                                selectedBorderColor = ElectricIndigo.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("chip_cat_${category.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (filteredItems.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 42.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No favorites saved yet",
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap the heart icon on any live clock wallpaper to keep it here.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                }
            }
        } else {
            items(filteredItems, key = { it.id }) { item ->
                WallpaperGalleryCard(
                    item = item,
                    isFavorite = item.id in favorites,
                    use24Hour = use24Hour,
                    showDate = showDate,
                    nowMillis = nowMillis,
                    onClick = { onOpenStudio(item) },
                    onToggleFavorite = { onToggleFavorite(item.id) }
                )
            }
        }
    }
}

@Composable
private fun WallpaperGalleryCard(
    item: DepthWallpaperItem,
    isFavorite: Boolean,
    use24Hour: Boolean,
    showDate: Boolean,
    nowMillis: Long,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val previewConfig = remember(item.id, use24Hour, showDate) {
        WallpaperCatalog.defaultCustomizationFor(
            item = item,
            use24Hour = use24Hour,
            showSeconds = false,
            showDate = showDate
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(9f / 15.5f)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, HairlineBorder, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("gallery_card_${item.id}")
    ) {
        DepthClockPreview(
            item = item,
            config = previewConfig,
            nowMillis = nowMillis,
            compactThumbnail = true,
            animateLive = true,
            modifier = Modifier.fillMaxSize()
        )

        LiveBadge(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        )

        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(2.dp)
                .testTag("card_fav_${item.id}")
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.48f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorite ${item.title}",
                    tint = if (isFavorite) VermilionGlow else Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 12.dp, vertical = 12.dp)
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
                text = item.subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White.copy(alpha = 0.72f),
                    letterSpacing = 0.2.sp
                ),
                maxLines = 1
            )
        }
    }
}
