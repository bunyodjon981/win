package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClickEffectType
import com.example.data.DesktopIconConfig
import com.example.data.GalleryFilter
import com.example.data.IconPackStyle
import com.example.data.PreferencesRepository
import com.example.data.UserSettingsState
import com.example.data.WallpaperCatalog
import com.example.data.WallpaperCategory
import com.example.data.WallpaperItem
import com.example.wallpaper.WallpaperApplier
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    GALLERY,
    DESKTOP,
    ICONS,
    WINDOWS_EXE
}

data class MainUiState(
    val currentTab: AppTab = AppTab.GALLERY,
    val activeFilter: GalleryFilter = GalleryFilter.ALL,
    val searchQuery: String = "",
    val settings: UserSettingsState = UserSettingsState(),
    val filteredWallpapers: List<WallpaperItem> = WallpaperCatalog.allWallpapers,
    val selectedWallpaper: WallpaperItem = WallpaperCatalog.allWallpapers.first(),
    val previewWallpaper: WallpaperItem? = null,
    val isApplyingWallpaper: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = PreferencesRepository(application.applicationContext)

    private val currentTabFlow = MutableStateFlow(AppTab.GALLERY)
    private val activeFilterFlow = MutableStateFlow(GalleryFilter.ALL)
    private val searchQueryFlow = MutableStateFlow("")
    private val previewWallpaperFlow = MutableStateFlow<WallpaperItem?>(null)
    private val applyingFlow = MutableStateFlow(false)

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    val uiState: StateFlow<MainUiState> = combine(
        currentTabFlow,
        activeFilterFlow,
        searchQueryFlow,
        repo.settingsFlow,
        previewWallpaperFlow,
        applyingFlow
    ) { values ->
        val tab = values[0] as AppTab
        val filter = values[1] as GalleryFilter
        val query = values[2] as String
        val settings = values[3] as UserSettingsState
        val preview = values[4] as WallpaperItem?
        val applying = values[5] as Boolean

        val q = query.trim().lowercase()
        val filtered = WallpaperCatalog.allWallpapers.filter { item ->
            val matchesFilter = when (filter) {
                GalleryFilter.ALL -> true
                GalleryFilter.LIVE -> item.category == WallpaperCategory.LIVE
                GalleryFilter.STATIC -> item.category == WallpaperCategory.STATIC
                GalleryFilter.ANIMATED -> item.category == WallpaperCategory.ANIMATED
                GalleryFilter.SNOWY -> item.isSnowy
                GalleryFilter.FAVORITES -> item.id in settings.favoriteIds
            }
            val matchesQuery = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.subtitle.lowercase().contains(q) ||
                item.style.labelUz.lowercase().contains(q) ||
                item.id.toString() == q
            matchesFilter && matchesQuery
        }

        MainUiState(
            currentTab = tab,
            activeFilter = filter,
            searchQuery = query,
            settings = settings,
            filteredWallpapers = filtered,
            selectedWallpaper = WallpaperCatalog.findById(settings.selectedWallpaperId),
            previewWallpaper = preview,
            isApplyingWallpaper = applying
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    fun selectTab(tab: AppTab) {
        currentTabFlow.value = tab
    }

    fun selectFilter(filter: GalleryFilter) {
        activeFilterFlow.value = filter
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun openPreview(item: WallpaperItem) {
        previewWallpaperFlow.value = item
    }

    fun closePreview() {
        previewWallpaperFlow.value = null
    }

    fun activateInDesktopSimulator(item: WallpaperItem) {
        viewModelScope.launch {
            repo.setSelectedWallpaper(item.id)
            previewWallpaperFlow.value = null
            currentTabFlow.value = AppTab.DESKTOP
            _events.tryEmit("\"${item.title}\" ekran simulyatorida yoqildi!")
        }
    }

    fun selectWallpaper(id: Int) {
        viewModelScope.launch {
            repo.setSelectedWallpaper(id)
        }
    }

    fun setClickEffect(effect: ClickEffectType) {
        viewModelScope.launch {
            repo.setClickEffect(effect)
        }
    }

    fun setSnowOnIcons(enabled: Boolean) {
        viewModelScope.launch {
            repo.setSnowOnIcons(enabled)
        }
    }

    fun setSnowIntensity(intensity: Float) {
        viewModelScope.launch {
            repo.setSnowIntensity(intensity)
        }
    }

    fun selectIconPack(pack: IconPackStyle) {
        viewModelScope.launch {
            repo.setIconPack(pack)
            _events.tryEmit("Ikonka uslubi o'zgartirildi: ${pack.labelUz}")
        }
    }

    fun updateDesktopIcon(icon: DesktopIconConfig) {
        viewModelScope.launch {
            repo.updateDesktopIcon(icon)
            _events.tryEmit("\"${icon.title}\" ikonkasi saqlandi")
        }
    }

    fun resetDesktopIcons() {
        viewModelScope.launch {
            repo.resetDesktopIcons()
            _events.tryEmit("Barcha ikonkalar standart holatga qaytarildi")
        }
    }

    fun toggleFavorite(id: Int) {
        viewModelScope.launch {
            repo.toggleFavorite(id)
        }
    }

    fun applyAsStaticWallpaper(item: WallpaperItem) {
        viewModelScope.launch {
            applyingFlow.value = true
            repo.setSelectedWallpaper(item.id)
            val result = WallpaperApplier.applyStaticWallpaper(getApplication(), item)
            applyingFlow.value = false
            if (result.isSuccess) {
                _events.tryEmit("Fon rasmi qurilmangiz ekraniga o'rnatildi!")
            } else {
                _events.tryEmit("Fon o'rnatishda xatolik: ${result.exceptionOrNull()?.localizedMessage ?: "noma'lum"}")
            }
        }
    }

    fun applyAsLiveWallpaper(item: WallpaperItem) {
        viewModelScope.launch {
            repo.setSelectedWallpaper(item.id)
            val launched = WallpaperApplier.launchLiveWallpaperChooser(getApplication())
            if (!launched) {
                _events.tryEmit("Qurilmangizda jonli fon tanlash oynasini ochib bo'lmadi")
            }
        }
    }
}
