package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "jonli_fon_prefs")

data class UserSettingsState(
    val selectedWallpaperId: Int = 1,
    val clickEffect: ClickEffectType = ClickEffectType.RIPPLE_WAVE,
    val snowOnIcons: Boolean = true,
    val snowIntensity: Float = 0.75f,
    val iconPack: IconPackStyle = IconPackStyle.AERO_GLASS,
    val favoriteIds: Set<Int> = setOf(1, 2, 102, 202),
    val desktopIcons: List<DesktopIconConfig> = WallpaperCatalog.defaultDesktopIcons
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val SELECTED_WALLPAPER_ID = intPreferencesKey("selected_wallpaper_id")
        val CLICK_EFFECT = stringPreferencesKey("click_effect")
        val SNOW_ON_ICONS = booleanPreferencesKey("snow_on_icons")
        val SNOW_INTENSITY = floatPreferencesKey("snow_intensity")
        val ICON_PACK = stringPreferencesKey("icon_pack")
        val FAVORITES = stringSetPreferencesKey("favorites")
        val CUSTOM_ICONS = stringPreferencesKey("custom_icons")
    }

    val settingsFlow: Flow<UserSettingsState> = context.dataStore.data.map { prefs ->
        val wallpaperId = prefs[Keys.SELECTED_WALLPAPER_ID] ?: 1
        val clickEffectName = prefs[Keys.CLICK_EFFECT] ?: ClickEffectType.RIPPLE_WAVE.name
        val clickEffect = runCatching { ClickEffectType.valueOf(clickEffectName) }
            .getOrDefault(ClickEffectType.RIPPLE_WAVE)
        val snowOnIcons = prefs[Keys.SNOW_ON_ICONS] ?: true
        val snowIntensity = prefs[Keys.SNOW_INTENSITY] ?: 0.75f
        val iconPackName = prefs[Keys.ICON_PACK] ?: IconPackStyle.AERO_GLASS.name
        val iconPack = runCatching { IconPackStyle.valueOf(iconPackName) }
            .getOrDefault(IconPackStyle.AERO_GLASS)
        val favorites = prefs[Keys.FAVORITES]
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: setOf(1, 2, 102, 202)
        val icons = decodeIcons(prefs[Keys.CUSTOM_ICONS])

        UserSettingsState(
            selectedWallpaperId = wallpaperId,
            clickEffect = clickEffect,
            snowOnIcons = snowOnIcons,
            snowIntensity = snowIntensity,
            iconPack = iconPack,
            favoriteIds = favorites,
            desktopIcons = icons
        )
    }

    suspend fun setSelectedWallpaper(id: Int) {
        context.dataStore.edit { it[Keys.SELECTED_WALLPAPER_ID] = id }
    }

    suspend fun setClickEffect(effect: ClickEffectType) {
        context.dataStore.edit { it[Keys.CLICK_EFFECT] = effect.name }
    }

    suspend fun setSnowOnIcons(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SNOW_ON_ICONS] = enabled }
    }

    suspend fun setSnowIntensity(intensity: Float) {
        context.dataStore.edit { it[Keys.SNOW_INTENSITY] = intensity.coerceIn(0.2f, 1.5f) }
    }

    suspend fun setIconPack(pack: IconPackStyle) {
        context.dataStore.edit { it[Keys.ICON_PACK] = pack.name }
    }

    suspend fun toggleFavorite(id: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES]?.toMutableSet() ?: mutableSetOf("1", "2", "102", "202")
            val key = id.toString()
            if (!current.add(key)) {
                current.remove(key)
            }
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun updateDesktopIcon(updated: DesktopIconConfig) {
        context.dataStore.edit { prefs ->
            val current = decodeIcons(prefs[Keys.CUSTOM_ICONS]).map {
                if (it.id == updated.id) updated else it
            }
            prefs[Keys.CUSTOM_ICONS] = encodeIcons(current)
        }
    }

    suspend fun resetDesktopIcons() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.CUSTOM_ICONS)
            prefs[Keys.ICON_PACK] = IconPackStyle.AERO_GLASS.name
        }
    }

    private fun encodeIcons(list: List<DesktopIconConfig>): String {
        return list.joinToString("||") { item ->
            val safeTitle = item.title.replace("||", " ").replace("::", " ")
            "${item.id}::${safeTitle}::${item.glyph.name}::${item.customColorArgb}::${item.shape.name}::${item.snowCapEnabled}"
        }
    }

    private fun decodeIcons(raw: String?): List<DesktopIconConfig> {
        if (raw.isNullOrBlank()) return WallpaperCatalog.defaultDesktopIcons
        val parsed = raw.split("||").mapNotNull { entry ->
            val parts = entry.split("::")
            if (parts.size < 6) return@mapNotNull null
            val glyph = runCatching { IconGlyph.valueOf(parts[2]) }.getOrNull() ?: return@mapNotNull null
            val color = parts[3].toLongOrNull() ?: return@mapNotNull null
            val shape = runCatching { IconShape.valueOf(parts[4]) }.getOrNull() ?: return@mapNotNull null
            val snowCap = parts[5].toBooleanStrictOrNull() ?: true
            DesktopIconConfig(
                id = parts[0],
                title = parts[1],
                glyph = glyph,
                customColorArgb = color,
                shape = shape,
                snowCapEnabled = snowCap
            )
        }
        return if (parsed.size == WallpaperCatalog.defaultDesktopIcons.size) {
            parsed
        } else {
            WallpaperCatalog.defaultDesktopIcons
        }
    }
}
