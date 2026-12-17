package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppFolder
import com.example.model.IconStyleMode
import com.example.model.IphoneIconType
import com.example.model.LauncherSettings
import com.example.model.NavigationMode
import com.example.model.QuickNote
import com.example.model.WallpaperPreset
import com.example.model.WidgetItem
import com.example.model.WidgetSize
import com.example.model.WidgetType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(name = "aero18_prefs")

data class LauncherPersistedState(
    val settings: LauncherSettings = LauncherSettings(),
    val dockPackages: List<String> = emptyList(),
    val homeAppPages: List<List<String>> = emptyList(),
    val widgets: List<WidgetItem> = emptyList(),
    val folders: List<AppFolder> = emptyList(),
    val notes: List<QuickNote> = emptyList(),
    val recentPackages: List<String> = emptyList(),
    val customAppIcons: Map<String, IphoneIconType> = emptyMap(),
    val initialized: Boolean = false
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val INITIALIZED = booleanPreferencesKey("initialized")
        val ICON_STYLE = stringPreferencesKey("icon_style")
        val USE_IPHONE_ICONS = booleanPreferencesKey("use_iphone_icons")
        val TINT_HEX = longPreferencesKey("tint_hex")
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val WIDGET_PHOTO_URI = stringPreferencesKey("widget_photo_uri")
        val ECO_BATTERY = booleanPreferencesKey("eco_battery")
        val ISLAND_ALWAYS_SHOW = booleanPreferencesKey("island_always_show")
        val HAPTICS = booleanPreferencesKey("haptics")
        val NAVIGATION_MODE = stringPreferencesKey("navigation_mode")
        val FOCUS_MODE = stringPreferencesKey("focus_mode")
        val WEATHER_CITY = stringPreferencesKey("weather_city")
        val WEATHER_TEMP_C = intPreferencesKey("weather_temp_c")
        val WEATHER_HIGH_C = intPreferencesKey("weather_high_c")
        val WEATHER_LOW_C = intPreferencesKey("weather_low_c")
        val WEATHER_HAS_TEMP = booleanPreferencesKey("weather_has_temp")
        val WEATHER_COND = stringPreferencesKey("weather_cond")
        val MOVE_MINUTES = intPreferencesKey("move_minutes")
        val FOCUS_SESSIONS = intPreferencesKey("focus_sessions")
        val WATER_GLASSES = intPreferencesKey("water_glasses")

        val DOCK_JSON = stringPreferencesKey("dock_json")
        val PAGES_JSON = stringPreferencesKey("pages_json")
        val WIDGETS_JSON = stringPreferencesKey("widgets_json")
        val FOLDERS_JSON = stringPreferencesKey("folders_json")
        val NOTES_JSON = stringPreferencesKey("notes_json")
        val RECENTS_JSON = stringPreferencesKey("recents_json")
        val CUSTOM_ICONS_JSON = stringPreferencesKey("custom_icons_json")
    }

    val stateFlow: Flow<LauncherPersistedState> = context.launcherDataStore.data.map { prefs ->
        val hasWeatherTemp = prefs[Keys.WEATHER_HAS_TEMP] ?: false
        val settings = LauncherSettings(
            iconStyle = enumValueOrDefault(prefs[Keys.ICON_STYLE], IconStyleMode.DARK),
            useIphoneIcons = prefs[Keys.USE_IPHONE_ICONS] ?: true,
            tintColorHex = prefs[Keys.TINT_HEX] ?: 0xFF5AC8FA,
            wallpaperPreset = enumValueOrDefault(prefs[Keys.WALLPAPER_PRESET], WallpaperPreset.TITANIUM),
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI]?.ifEmpty { null },
            widgetPhotoUri = prefs[Keys.WIDGET_PHOTO_URI]?.ifEmpty { null },
            ecoBatteryMode = prefs[Keys.ECO_BATTERY] ?: true,
            dynamicIslandAlwaysShow = prefs[Keys.ISLAND_ALWAYS_SHOW] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            navigationMode = enumValueOrDefault(prefs[Keys.NAVIGATION_MODE], NavigationMode.IPHONE_GESTURES),
            focusModeName = prefs[Keys.FOCUS_MODE] ?: "Off",
            weatherCity = prefs[Keys.WEATHER_CITY] ?: "",
            weatherTempC = if (hasWeatherTemp) prefs[Keys.WEATHER_TEMP_C] else null,
            weatherHighC = if (hasWeatherTemp) prefs[Keys.WEATHER_HIGH_C] else null,
            weatherLowC = if (hasWeatherTemp) prefs[Keys.WEATHER_LOW_C] else null,
            weatherCondition = prefs[Keys.WEATHER_COND] ?: "",
            moveMinutes = prefs[Keys.MOVE_MINUTES] ?: 0,
            focusSessions = prefs[Keys.FOCUS_SESSIONS] ?: 0,
            waterGlasses = prefs[Keys.WATER_GLASSES] ?: 0
        )
        LauncherPersistedState(
            settings = settings,
            dockPackages = decodeStringList(prefs[Keys.DOCK_JSON]),
            homeAppPages = decodePages(prefs[Keys.PAGES_JSON]),
            widgets = decodeWidgets(prefs[Keys.WIDGETS_JSON]),
            folders = decodeFolders(prefs[Keys.FOLDERS_JSON]),
            notes = decodeNotes(prefs[Keys.NOTES_JSON]),
            recentPackages = decodeStringList(prefs[Keys.RECENTS_JSON]),
            customAppIcons = decodeCustomIcons(prefs[Keys.CUSTOM_ICONS_JSON]),
            initialized = prefs[Keys.INITIALIZED] ?: false
        )
    }

    suspend fun saveInitialLayout(
        dock: List<String>,
        pages: List<List<String>>,
        widgets: List<WidgetItem>,
        folders: List<AppFolder>,
        notes: List<QuickNote>
    ) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.INITIALIZED] = true
            prefs[Keys.DOCK_JSON] = encodeStringList(dock)
            prefs[Keys.PAGES_JSON] = encodePages(pages)
            prefs[Keys.WIDGETS_JSON] = encodeWidgets(widgets)
            prefs[Keys.FOLDERS_JSON] = encodeFolders(folders)
            prefs[Keys.NOTES_JSON] = encodeNotes(notes)
        }
    }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        context.launcherDataStore.edit { prefs ->
            val hasWeatherTemp = prefs[Keys.WEATHER_HAS_TEMP] ?: false
            val current = LauncherSettings(
                iconStyle = enumValueOrDefault(prefs[Keys.ICON_STYLE], IconStyleMode.DARK),
                useIphoneIcons = prefs[Keys.USE_IPHONE_ICONS] ?: true,
                tintColorHex = prefs[Keys.TINT_HEX] ?: 0xFF5AC8FA,
                wallpaperPreset = enumValueOrDefault(prefs[Keys.WALLPAPER_PRESET], WallpaperPreset.TITANIUM),
                customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI]?.ifEmpty { null },
                widgetPhotoUri = prefs[Keys.WIDGET_PHOTO_URI]?.ifEmpty { null },
                ecoBatteryMode = prefs[Keys.ECO_BATTERY] ?: true,
                dynamicIslandAlwaysShow = prefs[Keys.ISLAND_ALWAYS_SHOW] ?: true,
                hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
                navigationMode = enumValueOrDefault(prefs[Keys.NAVIGATION_MODE], NavigationMode.IPHONE_GESTURES),
                focusModeName = prefs[Keys.FOCUS_MODE] ?: "Off",
                weatherCity = prefs[Keys.WEATHER_CITY] ?: "",
                weatherTempC = if (hasWeatherTemp) prefs[Keys.WEATHER_TEMP_C] else null,
                weatherHighC = if (hasWeatherTemp) prefs[Keys.WEATHER_HIGH_C] else null,
                weatherLowC = if (hasWeatherTemp) prefs[Keys.WEATHER_LOW_C] else null,
                weatherCondition = prefs[Keys.WEATHER_COND] ?: "",
                moveMinutes = prefs[Keys.MOVE_MINUTES] ?: 0,
                focusSessions = prefs[Keys.FOCUS_SESSIONS] ?: 0,
                waterGlasses = prefs[Keys.WATER_GLASSES] ?: 0
            )
            val next = transform(current)
            prefs[Keys.ICON_STYLE] = next.iconStyle.name
            prefs[Keys.USE_IPHONE_ICONS] = next.useIphoneIcons
            prefs[Keys.TINT_HEX] = next.tintColorHex
            prefs[Keys.WALLPAPER_PRESET] = next.wallpaperPreset.name
            prefs[Keys.CUSTOM_WALLPAPER_URI] = next.customWallpaperUri.orEmpty()
            prefs[Keys.WIDGET_PHOTO_URI] = next.widgetPhotoUri.orEmpty()
            prefs[Keys.ECO_BATTERY] = next.ecoBatteryMode
            prefs[Keys.ISLAND_ALWAYS_SHOW] = next.dynamicIslandAlwaysShow
            prefs[Keys.HAPTICS] = next.hapticsEnabled
            prefs[Keys.NAVIGATION_MODE] = next.navigationMode.name
            prefs[Keys.FOCUS_MODE] = next.focusModeName
            prefs[Keys.WEATHER_CITY] = next.weatherCity
            if (next.weatherTempC != null) {
                prefs[Keys.WEATHER_HAS_TEMP] = true
                prefs[Keys.WEATHER_TEMP_C] = next.weatherTempC
                prefs[Keys.WEATHER_HIGH_C] = next.weatherHighC ?: next.weatherTempC
                prefs[Keys.WEATHER_LOW_C] = next.weatherLowC ?: next.weatherTempC
            } else {
                prefs[Keys.WEATHER_HAS_TEMP] = false
            }
            prefs[Keys.WEATHER_COND] = next.weatherCondition
            prefs[Keys.MOVE_MINUTES] = next.moveMinutes
            prefs[Keys.FOCUS_SESSIONS] = next.focusSessions
            prefs[Keys.WATER_GLASSES] = next.waterGlasses
        }
    }

    suspend fun saveCustomAppIcons(map: Map<String, IphoneIconType>) {
        context.launcherDataStore.edit { it[Keys.CUSTOM_ICONS_JSON] = encodeCustomIcons(map) }
    }

    suspend fun saveRecentPackages(recents: List<String>) {
        context.launcherDataStore.edit { it[Keys.RECENTS_JSON] = encodeStringList(recents) }
    }

    suspend fun saveDock(dock: List<String>) {
        context.launcherDataStore.edit { it[Keys.DOCK_JSON] = encodeStringList(dock) }
    }

    suspend fun savePages(pages: List<List<String>>) {
        context.launcherDataStore.edit { it[Keys.PAGES_JSON] = encodePages(pages) }
    }

    suspend fun saveWidgets(widgets: List<WidgetItem>) {
        context.launcherDataStore.edit { it[Keys.WIDGETS_JSON] = encodeWidgets(widgets) }
    }

    suspend fun saveFolders(folders: List<AppFolder>) {
        context.launcherDataStore.edit { it[Keys.FOLDERS_JSON] = encodeFolders(folders) }
    }

    suspend fun saveNotes(notes: List<QuickNote>) {
        context.launcherDataStore.edit { it[Keys.NOTES_JSON] = encodeNotes(notes) }
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }

    private fun encodeCustomIcons(map: Map<String, IphoneIconType>): String {
        val obj = JSONObject()
        map.forEach { (pkg, icon) -> obj.put(pkg, icon.name) }
        return obj.toString()
    }

    private fun decodeCustomIcons(raw: String?): Map<String, IphoneIconType> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                obj.keys().forEach { key ->
                    val type = enumValueOrDefault(obj.optString(key), IphoneIconType.ORIGINAL_ANDROID)
                    put(key, type)
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeStringList(items: List<String>): String =
        JSONArray().apply { items.forEach { put(it) } }.toString()

    private fun decodeStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx -> arr.getString(idx) }
        }.getOrDefault(emptyList())
    }

    private fun encodePages(pages: List<List<String>>): String {
        val outer = JSONArray()
        pages.forEach { page ->
            val inner = JSONArray()
            page.forEach { inner.put(it) }
            outer.put(inner)
        }
        return outer.toString()
    }

    private fun decodePages(raw: String?): List<List<String>> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val outer = JSONArray(raw)
            List(outer.length()) { i ->
                val inner = outer.getJSONArray(i)
                List(inner.length()) { j -> inner.getString(j) }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeWidgets(widgets: List<WidgetItem>): String {
        val arr = JSONArray()
        widgets.forEach { w ->
            arr.put(JSONObject().apply {
                put("id", w.id)
                put("type", w.type.name)
                put("size", w.size.name)
                put("pageIndex", w.pageIndex)
            })
        }
        return arr.toString()
    }

    private fun decodeWidgets(raw: String?): List<WidgetItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val type = enumValueOrDefault(obj.optString("type"), WidgetType.CLOCK_WORLD)
                    val size = enumValueOrDefault(obj.optString("size"), type.defaultSize)
                    add(
                        WidgetItem(
                            id = obj.getString("id"),
                            type = type,
                            size = size,
                            pageIndex = obj.optInt("pageIndex", 0)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeFolders(folders: List<AppFolder>): String {
        val arr = JSONArray()
        folders.forEach { f ->
            arr.put(JSONObject().apply {
                put("id", f.id)
                put("name", f.name)
                put("pageIndex", f.pageIndex)
                put("apps", JSONArray().apply { f.appPackages.forEach { put(it) } })
            })
        }
        return arr.toString()
    }

    private fun decodeFolders(raw: String?): List<AppFolder> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val appsArr = obj.optJSONArray("apps") ?: JSONArray()
                    val apps = List(appsArr.length()) { idx -> appsArr.getString(idx) }
                    add(
                        AppFolder(
                            id = obj.getString("id"),
                            name = obj.getString("name"),
                            pageIndex = obj.optInt("pageIndex", 0),
                            appPackages = apps
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeNotes(notes: List<QuickNote>): String {
        val arr = JSONArray()
        notes.forEach { n ->
            arr.put(JSONObject().apply {
                put("id", n.id)
                put("text", n.text)
                put("done", n.done)
            })
        }
        return arr.toString()
    }

    private fun decodeNotes(raw: String?): List<QuickNote> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        QuickNote(
                            id = obj.getString("id"),
                            text = obj.getString("text"),
                            done = obj.optBoolean("done", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
