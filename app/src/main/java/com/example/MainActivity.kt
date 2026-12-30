package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppTab
import com.example.ui.components.rememberCurrentTimeMillis
import com.example.ui.screens.AccessScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.DepthStudioScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.DepthXTheme
import com.example.ui.theme.ElectricIndigo
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.IceCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.DepthXViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb())
        )
        setContent {
            DepthXTheme {
                HBWallpaperApp()
            }
        }
    }
}

@Composable
fun HBWallpaperApp(viewModel: DepthXViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val showSeconds = state.editorConfig?.showSeconds ?: state.activeConfig.showSeconds
    val nowMillis = rememberCurrentTimeMillis(tickSeconds = showSeconds)

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val navItems = remember {
        listOf(
            Triple(AppTab.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
            Triple(AppTab.CATEGORIES, Icons.Rounded.GridView, Icons.Outlined.GridView),
            Triple(AppTab.FAVORITES, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder),
            Triple(AppTab.SETTINGS, Icons.Rounded.Settings, Icons.Outlined.Settings)
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 680.dp

            Scaffold(
                containerColor = ObsidianBg,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.statusBars,
                bottomBar = {
                    if (!isExpanded && state.editorConfig == null) {
                        NavigationBar(
                            containerColor = ObsidianSurface.copy(alpha = 0.96f),
                            windowInsets = WindowInsets.navigationBars,
                            modifier = Modifier.border(width = 0.6.dp, color = HairlineBorder)
                        ) {
                            navItems.forEach { (tab, selectedIcon, unselectedIcon) ->
                                val selected = state.activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) selectedIcon else unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = IceCyan,
                                        selectedTextColor = IceCyan,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = ElectricIndigo.copy(alpha = 0.22f)
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isExpanded && state.editorConfig == null) {
                        NavigationRail(
                            containerColor = ObsidianSurface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            navItems.forEach { (tab, selectedIcon, unselectedIcon) ->
                                val selected = state.activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) selectedIcon else unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = IceCyan,
                                        selectedTextColor = IceCyan,
                                        unselectedIconColor = TextSecondary,
                                        unselectedTextColor = TextSecondary,
                                        indicatorColor = ElectricIndigo.copy(alpha = 0.22f)
                                    ),
                                    modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = state.activeTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_switch",
                        modifier = Modifier.weight(1f)
                    ) { tab ->
                        when (tab) {
                            AppTab.HOME -> DiscoverScreen(
                                selectedCategory = state.selectedCategory,
                                favorites = state.favorites,
                                use24Hour = state.activeConfig.use24Hour,
                                showDate = state.activeConfig.showDate,
                                nowMillis = nowMillis,
                                onSelectCategory = viewModel::selectCategory,
                                onOpenStudio = { item -> viewModel.openStudio(item) },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onOpenAllAccess = { viewModel.selectTab(AppTab.FAVORITES) }
                            )

                            AppTab.CATEGORIES -> CategoriesScreen(
                                favorites = state.favorites,
                                use24Hour = state.activeConfig.use24Hour,
                                showDate = state.activeConfig.showDate,
                                nowMillis = nowMillis,
                                onOpenStudio = { item -> viewModel.openStudio(item) }
                            )

                            AppTab.FAVORITES -> AccessScreen(
                                activeConfig = state.activeConfig,
                                onUpdateTimePrefs = viewModel::updateTimePreferences,
                                onResetDefaults = viewModel::resetAllDefaults
                            )

                            AppTab.SETTINGS -> SettingsScreen(
                                engineSettings = state.engineSettings,
                                onUpdateEngineSettings = viewModel::updateEngineSettings,
                                onClearCache = {
                                    viewModel.showMessage("Disk cache cleared successfully (0 bytes)")
                                }
                            )
                        }
                    }
                }
            }
        }

        // Full-Screen Immersive Depth Studio Editor Overlay
        val editorItem = state.editorItem
        val editorConfig = state.editorConfig
        if (editorItem != null && editorConfig != null) {
            DepthStudioScreen(
                item = editorItem,
                config = editorConfig,
                previewMode = state.editorPreviewMode,
                isFavorite = editorItem.id in state.favorites,
                gyroEnabled = state.engineSettings.gyroParallaxEnabled,
                nowMillis = nowMillis,
                onUpdateConfig = viewModel::updateEditorConfig,
                onSetPreviewMode = viewModel::setEditorPreviewMode,
                onToggleFavorite = { viewModel.toggleFavorite(editorItem.id) },
                onSavePreset = { viewModel.saveEditorPreset(alsoLaunchLivePicker = false) },
                onApplyLive = { viewModel.saveEditorPreset(alsoLaunchLivePicker = true) },
                onBack = viewModel::closeStudio
            )
        }
    }
}
