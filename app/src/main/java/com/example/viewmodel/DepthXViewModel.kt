package com.example.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DepthPreferencesRepository
import com.example.model.AppTab
import com.example.model.ClockCustomization
import com.example.model.DepthMaskShapeType
import com.example.model.DepthWallpaperItem
import com.example.model.EngineSettings
import com.example.model.PreviewMode
import com.example.model.WallpaperCatalog
import com.example.model.WallpaperCategory
import com.example.wallpaper.WallpaperApplyHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DepthXUiState(
    val activeTab: AppTab = AppTab.HOME,
    val selectedCategory: WallpaperCategory = WallpaperCategory.ALL,
    val activeConfig: ClockCustomization = ClockCustomization(),
    val editorConfig: ClockCustomization? = null,
    val editorPreviewMode: PreviewMode = PreviewMode.LOCK,
    val livePreviewMode: PreviewMode = PreviewMode.LOCK,
    val favorites: Set<String> = setOf("alpine_peak", "astral_helmet"),
    val engineSettings: EngineSettings = EngineSettings(),
    val isApplyingStill: Boolean = false
) {
    val activeItem: DepthWallpaperItem
        get() = WallpaperCatalog.findById(activeConfig.wallpaperId)

    val editorItem: DepthWallpaperItem?
        get() = editorConfig?.let { WallpaperCatalog.findById(it.wallpaperId) }

    val filteredCatalog: List<DepthWallpaperItem>
        get() = when (selectedCategory) {
            WallpaperCategory.ALL -> WallpaperCatalog.items
            WallpaperCategory.FAVORITES -> WallpaperCatalog.items.filter { it.id in favorites }
            else -> WallpaperCatalog.items.filter { selectedCategory in it.categories }
        }
}

class DepthXViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = DepthPreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(DepthXUiState())
    val uiState: StateFlow<DepthXUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun showMessage(msg: String) {
        _messages.tryEmit(msg)
    }

    init {
        viewModelScope.launch {
            combine(
                repository.activeCustomization,
                repository.favoriteIds,
                repository.engineSettings
            ) { config, favs, settings ->
                Triple(config, favs, settings)
            }.collect { (config, favs, settings) ->
                _uiState.update { state ->
                    state.copy(
                        activeConfig = config,
                        favorites = favs,
                        engineSettings = settings
                    )
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectCategory(category: WallpaperCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun toggleFavorite(wallpaperId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(wallpaperId)
        }
    }

    fun openStudio(item: DepthWallpaperItem, overrideCustomUri: String? = null) {
        val current = _uiState.value.activeConfig
        val configToEdit = if (current.wallpaperId == item.id && overrideCustomUri == null) {
            current
        } else {
            WallpaperCatalog.defaultCustomizationFor(
                item = item,
                use24Hour = current.use24Hour,
                showSeconds = current.showSeconds,
                showDate = current.showDate,
                existingCustomUri = overrideCustomUri ?: current.customPhotoUri
            )
        }
        _uiState.update {
            it.copy(
                editorConfig = configToEdit,
                editorPreviewMode = PreviewMode.LOCK
            )
        }
    }

    fun closeStudio() {
        _uiState.update { it.copy(editorConfig = null) }
    }

    fun updateEditorConfig(transform: (ClockCustomization) -> ClockCustomization) {
        _uiState.update { state ->
            val current = state.editorConfig ?: return@update state
            state.copy(editorConfig = transform(current))
        }
    }

    fun setEditorPreviewMode(mode: PreviewMode) {
        _uiState.update { it.copy(editorPreviewMode = mode) }
    }

    fun setLivePreviewMode(mode: PreviewMode) {
        _uiState.update { it.copy(livePreviewMode = mode) }
    }

    fun onCustomPhotoSelected(uriString: String, maskShape: DepthMaskShapeType) {
        val app = getApplication<Application>()
        runCatching {
            app.contentResolver.takePersistableUriPermission(
                android.net.Uri.parse(uriString),
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        viewModelScope.launch {
            repository.saveCustomPhotoUri(uriString)
        }
        val customItem = WallpaperCatalog.customPhotoItem()
        val current = _uiState.value.activeConfig
        val customConfig = WallpaperCatalog.defaultCustomizationFor(
            item = customItem,
            use24Hour = current.use24Hour,
            showSeconds = current.showSeconds,
            showDate = current.showDate,
            existingCustomUri = uriString
        ).copy(customMaskShape = maskShape)
        _uiState.update { it.copy(editorConfig = customConfig, editorPreviewMode = PreviewMode.LOCK) }
    }

    fun saveEditorPreset(alsoLaunchLivePicker: Boolean = false) {
        val config = _uiState.value.editorConfig ?: return
        viewModelScope.launch {
            repository.saveCustomization(config)
            if (alsoLaunchLivePicker) {
                val ok = WallpaperApplyHelper.launchLiveWallpaperPicker(getApplication())
                if (ok) {
                    _messages.tryEmit("Select DepthX Live Clock and tap Set Wallpaper")
                } else {
                    _messages.tryEmit("Preset saved — live wallpaper picker unavailable on this device")
                }
            } else {
                _messages.tryEmit("Saved to your active DepthX style")
            }
        }
    }

    fun launchLiveWallpaperFromActive() {
        val ok = WallpaperApplyHelper.launchLiveWallpaperPicker(getApplication())
        if (ok) {
            _messages.tryEmit("Select DepthX Live Clock and tap Set Wallpaper")
        } else {
            _messages.tryEmit("Live wallpaper picker unavailable on this device")
        }
    }

    fun applyStillWallpaper(
        config: ClockCustomization = _uiState.value.editorConfig ?: _uiState.value.activeConfig,
        setLockScreen: Boolean = true,
        setHomeScreen: Boolean = true
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isApplyingStill = true) }
            repository.saveCustomization(config)
            val ok = WallpaperApplyHelper.applyStillWallpaper(getApplication(), config, setLockScreen, setHomeScreen)
            _uiState.update { it.copy(isApplyingStill = false) }
            val targetName = when {
                setLockScreen && setHomeScreen -> "Lock & Home Screens"
                setLockScreen -> "Lock Screen"
                else -> "Home Screen"
            }
            _messages.tryEmit(
                if (ok) "Wallpaper applied to $targetName successfully"
                else "Could not apply still wallpaper on this device"
            )
        }
    }

    fun updateEngineSettings(transform: (EngineSettings) -> EngineSettings) {
        val next = transform(_uiState.value.engineSettings)
        viewModelScope.launch {
            repository.updateEngineSettings(next)
        }
    }

    fun updateTimePreferences(use24Hour: Boolean, showSeconds: Boolean, showDate: Boolean) {
        viewModelScope.launch {
            repository.updateTimePreferences(use24Hour, showSeconds, showDate)
        }
    }

    fun resetAllDefaults() {
        viewModelScope.launch {
            repository.resetDefaults()
            _messages.tryEmit("Restored default DepthX studio settings")
        }
    }
}
