package com.example.viewmodel

import android.app.Application
import android.view.KeyEvent
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.LauncherPersistedState
import com.example.data.LauncherPreferencesRepository
import com.example.model.AppCategory
import com.example.model.AppFolder
import com.example.model.DynamicIslandActivity
import com.example.model.IconStyleMode
import com.example.model.InstalledApp
import com.example.model.IphoneIconType
import com.example.model.LauncherSettings
import com.example.model.NavigationMode
import com.example.model.QuickNote
import com.example.model.WallpaperPreset
import com.example.model.WidgetItem
import com.example.model.WidgetSize
import com.example.model.WidgetType
import com.example.system.AeroNavigationService
import com.example.system.PermissionAndDeviceHelper
import com.example.system.PermissionSummary
import com.example.system.SystemMediaHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

@Immutable
data class DynamicIslandUiState(
    val expanded: Boolean = false,
    val activeMode: DynamicIslandActivity = DynamicIslandActivity.IDLE,
    val timerTotalSeconds: Int = 300,
    val timerRemainingSeconds: Int = 300,
    val timerRunning: Boolean = false,
    val mediaPlaying: Boolean = false,
    val mediaTitle: String = "No Media Playing",
    val mediaArtist: String = "System Audio",
    val statusBanner: String? = null
)

@Immutable
data class LauncherUiState(
    val isLoading: Boolean = true,
    val installedApps: List<InstalledApp> = emptyList(),
    val categorizedApps: Map<AppCategory, List<InstalledApp>> = emptyMap(),
    val appMap: Map<String, InstalledApp> = emptyMap(),
    val settings: LauncherSettings = LauncherSettings(),
    val dockPackages: List<String> = emptyList(),
    val homeAppPages: List<List<String>> = listOf(emptyList(), emptyList()),
    val widgets: List<WidgetItem> = emptyList(),
    val folders: List<AppFolder> = emptyList(),
    val notes: List<QuickNote> = emptyList(),
    val recentApps: List<InstalledApp> = emptyList(),
    val customAppIcons: Map<String, IphoneIconType> = emptyMap(),
    val isEditMode: Boolean = false,
    val searchQuery: String = "",
    val mathResult: String? = null,
    val dynamicIsland: DynamicIslandUiState = DynamicIslandUiState(),
    val isDefaultLauncher: Boolean = false,
    val permissions: PermissionSummary = PermissionSummary(
        isDefaultHome = false,
        accessibilityNavEnabled = false,
        notificationsGranted = true,
        bluetoothConnectGranted = true,
        coarseLocationGranted = false,
        activityRecognitionGranted = true,
        writeSettingsGranted = false
    )
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    val appRepository = AppRepository(application.applicationContext)
    private val prefsRepo = LauncherPreferencesRepository(application.applicationContext)

    private val installedAppsFlow = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val isLoadingFlow = MutableStateFlow(true)
    private val isEditModeFlow = MutableStateFlow(false)
    private val searchQueryFlow = MutableStateFlow("")
    private val dynamicIslandFlow = MutableStateFlow(DynamicIslandUiState())
    private val permissionsFlow = MutableStateFlow(readPermissionsSummary())

    private var timerJob: Job? = null
    private var bannerJob: Job? = null

    val uiState: StateFlow<LauncherUiState> = combine(
        installedAppsFlow,
        prefsRepo.stateFlow,
        isLoadingFlow,
        isEditModeFlow,
        searchQueryFlow,
        dynamicIslandFlow,
        permissionsFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val apps = values[0] as List<InstalledApp>
        val persisted = values[1] as LauncherPersistedState
        val loading = values[2] as Boolean
        val editMode = values[3] as Boolean
        val query = values[4] as String
        val island = values[5] as DynamicIslandUiState
        val perms = values[6] as PermissionSummary

        val appMap = apps.associateBy { it.packageName }
        val categorized = apps.groupBy { it.category }
            .toSortedMap(compareBy { it.ordinal })

        LauncherUiState(
            isLoading = loading,
            installedApps = apps,
            categorizedApps = categorized,
            appMap = appMap,
            settings = persisted.settings,
            dockPackages = persisted.dockPackages.filter { appMap.containsKey(it) },
            homeAppPages = persisted.homeAppPages.ifEmpty { listOf(emptyList()) }
                .map { page -> page.filter { appMap.containsKey(it) } },
            widgets = persisted.widgets,
            folders = persisted.folders,
            notes = persisted.notes,
            recentApps = persisted.recentPackages.mapNotNull { appMap[it] },
            customAppIcons = persisted.customAppIcons,
            isEditMode = editMode,
            searchQuery = query,
            mathResult = evaluateQuickMath(query),
            dynamicIsland = island,
            isDefaultLauncher = perms.isDefaultHome,
            permissions = perms
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LauncherUiState()
    )

    init {
        refreshInstalledApps()
        refreshDefaultLauncherStatus()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = appRepository.loadInstalledApps()
            installedAppsFlow.value = apps
            isLoadingFlow.value = false
            val persisted = prefsRepo.stateFlow.first()
            if (!persisted.initialized && apps.isNotEmpty()) {
                seedInitialLayout(apps)
            }
        }
    }

    fun refreshDefaultLauncherStatus() {
        permissionsFlow.value = readPermissionsSummary()
    }

    private fun readPermissionsSummary(): PermissionSummary {
        val ctx = getApplication<Application>()
        return PermissionSummary(
            isDefaultHome = appRepository.isDefaultLauncher(),
            accessibilityNavEnabled = AeroNavigationService.isEnabledInSettings(ctx),
            notificationsGranted = PermissionAndDeviceHelper.hasNotificationsPermission(ctx),
            bluetoothConnectGranted = PermissionAndDeviceHelper.hasBluetoothConnectPermission(ctx),
            coarseLocationGranted = PermissionAndDeviceHelper.hasCoarseLocationPermission(ctx),
            activityRecognitionGranted = PermissionAndDeviceHelper.hasActivityRecognitionPermission(ctx),
            writeSettingsGranted = PermissionAndDeviceHelper.canWriteSystemSettings(ctx)
        )
    }

    fun getAppIcon(packageName: String): ImageBitmap? = appRepository.getCachedIcon(packageName)

    private suspend fun seedInitialLayout(apps: List<InstalledApp>) {
        val dock = pickPreferredDockApps(apps)
        val remaining = apps.map { it.packageName }.filterNot { dock.contains(it) }
        val page0Apps = remaining.take(8)
        val afterPage0 = remaining.drop(8)
        val page1Apps = afterPage0.take(8)
        val folderApps = afterPage0.drop(8).take(9)

        val folders = if (folderApps.isNotEmpty()) {
            listOf(
                AppFolder(
                    id = "folder_utilities",
                    name = "Extras",
                    pageIndex = 1,
                    appPackages = folderApps
                )
            )
        } else emptyList()

        val defaultWidgets = listOf(
            WidgetItem(id = "w_weather_0", type = WidgetType.WEATHER_ATMOSPHERE, size = WidgetSize.MEDIUM_4X2, pageIndex = 0),
            WidgetItem(id = "w_clock_0", type = WidgetType.CLOCK_WORLD, size = WidgetSize.SMALL_2X2, pageIndex = 0),
            WidgetItem(id = "w_battery_0", type = WidgetType.BATTERY_VITALS, size = WidgetSize.SMALL_2X2, pageIndex = 0),
            WidgetItem(id = "w_calendar_1", type = WidgetType.CALENDAR_UP_NEXT, size = WidgetSize.MEDIUM_4X2, pageIndex = 1),
            WidgetItem(id = "w_activity_1", type = WidgetType.ACTIVITY_RINGS, size = WidgetSize.SMALL_2X2, pageIndex = 1),
            WidgetItem(id = "w_photo_1", type = WidgetType.PHOTO_MEMORY, size = WidgetSize.SMALL_2X2, pageIndex = 1),
            // Today View (-1) widgets
            WidgetItem(id = "w_controls_today", type = WidgetType.SMART_CONTROLS, size = WidgetSize.MEDIUM_4X2, pageIndex = -1),
            WidgetItem(id = "w_notes_today", type = WidgetType.QUICK_NOTES, size = WidgetSize.MEDIUM_4X2, pageIndex = -1)
        )

        prefsRepo.saveInitialLayout(
            dock = dock,
            pages = listOf(page0Apps, page1Apps),
            widgets = defaultWidgets,
            folders = folders,
            notes = emptyList()
        )
    }

    private fun pickPreferredDockApps(apps: List<InstalledApp>): List<String> {
        val buckets = listOf(
            listOf("dialer", "phone", "contacts"),
            listOf("messaging", "mms", "messages", "whatsapp", "chat"),
            listOf("chrome", "browser", "firefox", "webview"),
            listOf("camera", "photos", "gallery", "settings")
        )
        val chosen = mutableListOf<String>()
        buckets.forEach { keywords ->
            val match = apps.firstOrNull { app ->
                !chosen.contains(app.packageName) &&
                    keywords.any { kw ->
                        app.packageName.lowercase().contains(kw) || app.label.lowercase().contains(kw)
                    }
            }
            if (match != null) chosen.add(match.packageName)
        }
        for (app in apps) {
            if (chosen.size >= 4) break
            if (!chosen.contains(app.packageName)) chosen.add(app.packageName)
        }
        return chosen.take(4)
    }

    fun launchApp(app: InstalledApp) {
        val launched = appRepository.launchApp(app)
        if (launched) {
            showIslandBanner("Opened ${app.label}")
            recordRecentApp(app.packageName)
        }
    }

    private fun recordRecentApp(packageName: String) {
        val current = uiState.value.recentApps.map { it.packageName }
        val updated = (listOf(packageName) + current.filterNot { it == packageName }).take(8)
        viewModelScope.launch { prefsRepo.saveRecentPackages(updated) }
    }

    fun dismissRecentApp(packageName: String) {
        val updated = uiState.value.recentApps.map { it.packageName }.filterNot { it == packageName }
        viewModelScope.launch { prefsRepo.saveRecentPackages(updated) }
    }

    fun clearAllRecents() {
        viewModelScope.launch { prefsRepo.saveRecentPackages(emptyList()) }
    }

    fun setEditMode(enabled: Boolean) {
        isEditModeFlow.value = enabled
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    // --- Dynamic Island Controls ---

    fun toggleDynamicIslandExpanded() {
        dynamicIslandFlow.update { it.copy(expanded = !it.expanded) }
    }

    fun setDynamicIslandExpanded(expanded: Boolean) {
        dynamicIslandFlow.update { it.copy(expanded = expanded) }
    }

    fun selectIslandMode(mode: DynamicIslandActivity) {
        dynamicIslandFlow.update { it.copy(activeMode = mode, expanded = true) }
    }

    fun showIslandBanner(message: String) {
        bannerJob?.cancel()
        dynamicIslandFlow.update { it.copy(statusBanner = message) }
        bannerJob = viewModelScope.launch {
            delay(2200L)
            dynamicIslandFlow.update { it.copy(statusBanner = null) }
        }
    }

    fun setTimerPreset(seconds: Int) {
        timerJob?.cancel()
        dynamicIslandFlow.update {
            it.copy(
                activeMode = DynamicIslandActivity.TIMER,
                timerTotalSeconds = seconds,
                timerRemainingSeconds = seconds,
                timerRunning = true
            )
        }
        startTimerLoop()
    }

    fun toggleTimerRunning() {
        val currentlyRunning = dynamicIslandFlow.value.timerRunning
        if (currentlyRunning) {
            timerJob?.cancel()
            dynamicIslandFlow.update { it.copy(timerRunning = false) }
        } else {
            val remaining = dynamicIslandFlow.value.timerRemainingSeconds
            val total = dynamicIslandFlow.value.timerTotalSeconds.coerceAtLeast(60)
            val nextRemaining = if (remaining <= 0) total else remaining
            dynamicIslandFlow.update {
                it.copy(
                    activeMode = DynamicIslandActivity.TIMER,
                    timerRemainingSeconds = nextRemaining,
                    timerRunning = true
                )
            }
            startTimerLoop()
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        dynamicIslandFlow.update {
            it.copy(
                timerRunning = false,
                timerRemainingSeconds = it.timerTotalSeconds
            )
        }
    }

    private fun startTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = dynamicIslandFlow.value
                if (!current.timerRunning) break
                val next = (current.timerRemainingSeconds - 1).coerceAtLeast(0)
                if (next == 0) {
                    PermissionAndDeviceHelper.postTimerFinishedNotification(getApplication())
                    dynamicIslandFlow.update {
                        it.copy(
                            timerRemainingSeconds = 0,
                            timerRunning = false,
                            expanded = true,
                            statusBanner = "Timer Finished"
                        )
                    }
                    break
                } else {
                    dynamicIslandFlow.update { it.copy(timerRemainingSeconds = next) }
                }
            }
        }
    }

    fun dispatchMediaPlayPause() {
        SystemMediaHelper.dispatchMediaKey(getApplication(), KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        dynamicIslandFlow.update {
            it.copy(
                activeMode = DynamicIslandActivity.MEDIA,
                mediaPlaying = !it.mediaPlaying
            )
        }
    }

    fun dispatchMediaNext() {
        SystemMediaHelper.dispatchMediaKey(getApplication(), KeyEvent.KEYCODE_MEDIA_NEXT)
        dynamicIslandFlow.update {
            it.copy(
                activeMode = DynamicIslandActivity.MEDIA,
                mediaPlaying = true,
                statusBanner = "Next Track"
            )
        }
    }

    fun dispatchMediaPrevious() {
        SystemMediaHelper.dispatchMediaKey(getApplication(), KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        dynamicIslandFlow.update {
            it.copy(
                activeMode = DynamicIslandActivity.MEDIA,
                mediaPlaying = true,
                statusBanner = "Previous Track"
            )
        }
    }

    // --- Customization & Layout Persistence ---

    fun updateIconStyle(style: IconStyleMode) {
        viewModelScope.launch { prefsRepo.updateSettings { it.copy(iconStyle = style) } }
    }

    fun updateTintColor(hex: Long) {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(tintColorHex = hex, iconStyle = IconStyleMode.TINTED) }
        }
    }

    fun updateWallpaperPreset(preset: WallpaperPreset) {
        viewModelScope.launch { prefsRepo.updateSettings { it.copy(wallpaperPreset = preset) } }
    }

    fun setCustomWallpaperUri(uri: String) {
        viewModelScope.launch {
            prefsRepo.updateSettings {
                it.copy(wallpaperPreset = WallpaperPreset.CUSTOM_PHOTO, customWallpaperUri = uri)
            }
        }
        showIslandBanner("Wallpaper Updated")
    }

    fun setWidgetPhotoUri(uri: String) {
        viewModelScope.launch { prefsRepo.updateSettings { it.copy(widgetPhotoUri = uri) } }
        showIslandBanner("Memory Photo Updated")
    }

    fun toggleEcoBatteryMode() {
        viewModelScope.launch {
            prefsRepo.updateSettings { next ->
                val enabled = !next.ecoBatteryMode
                showIslandBanner(if (enabled) "Zero-Drain Eco On" else "Standard Motion")
                next.copy(ecoBatteryMode = enabled)
            }
        }
    }

    fun toggleDynamicIslandAlwaysShow() {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(dynamicIslandAlwaysShow = !it.dynamicIslandAlwaysShow) }
        }
    }

    fun toggleHaptics() {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(hapticsEnabled = !it.hapticsEnabled) }
        }
    }

    fun setNavigationMode(mode: NavigationMode) {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(navigationMode = mode) }
        }
        showIslandBanner(mode.label)
    }

    fun toggleUseIphoneIcons() {
        viewModelScope.launch {
            prefsRepo.updateSettings { it.copy(useIphoneIcons = !it.useIphoneIcons) }
        }
    }

    fun setCustomAppIcon(packageName: String, iconType: IphoneIconType?) {
        val updated = uiState.value.customAppIcons.toMutableMap()
        if (iconType == null) {
            updated.remove(packageName)
        } else {
            updated[packageName] = iconType
        }
        viewModelScope.launch { prefsRepo.saveCustomAppIcons(updated) }
        showIslandBanner("Icon Updated")
    }

    fun syncWeatherWithCoarseLocation() {
        viewModelScope.launch {
            val locPair = PermissionAndDeviceHelper.fetchCoarseLocation(getApplication())
            if (locPair == null) {
                showIslandBanner("Location unavailable")
                return@launch
            }
            val (loc, cityLabel) = locPair
            val live = PermissionAndDeviceHelper.fetchLiveWeatherByCoords(
                lat = loc.latitude,
                lon = loc.longitude,
                cityLabel = cityLabel ?: "Current Location"
            )
            if (live != null) {
                prefsRepo.updateSettings {
                    it.copy(
                        weatherCity = live.city,
                        weatherTempC = live.tempC,
                        weatherHighC = live.highC,
                        weatherLowC = live.lowC,
                        weatherCondition = live.condition
                    )
                }
                showIslandBanner("${live.city}: ${live.tempC}°C")
            } else {
                prefsRepo.updateSettings { it.copy(weatherCity = cityLabel ?: "Current Location") }
                showIslandBanner("Weather offline")
            }
        }
    }

    fun fetchWeatherForCity(cityQuery: String) {
        viewModelScope.launch {
            val live = PermissionAndDeviceHelper.fetchLiveWeatherByCity(cityQuery)
            if (live != null) {
                prefsRepo.updateSettings {
                    it.copy(
                        weatherCity = live.city,
                        weatherTempC = live.tempC,
                        weatherHighC = live.highC,
                        weatherLowC = live.lowC,
                        weatherCondition = live.condition
                    )
                }
                showIslandBanner("${live.city}: ${live.tempC}°C")
            } else {
                showIslandBanner("City not found")
            }
        }
    }

    fun cycleFocusMode() {
        val modes = listOf("Off", "Work", "Sleep", "Personal")
        viewModelScope.launch {
            prefsRepo.updateSettings { current ->
                val nextIdx = (modes.indexOf(current.focusModeName) + 1) % modes.size
                val mode = modes[nextIdx]
                if (mode != "Off") {
                    dynamicIslandFlow.update { it.copy(activeMode = DynamicIslandActivity.FOCUS) }
                    showIslandBanner("Focus: $mode")
                } else {
                    dynamicIslandFlow.update { it.copy(activeMode = DynamicIslandActivity.IDLE) }
                    showIslandBanner("Focus Off")
                }
                current.copy(focusModeName = mode)
            }
        }
    }


    fun logWaterGlass() {
        viewModelScope.launch {
            prefsRepo.updateSettings {
                val next = if (it.waterGlasses >= 8) 0 else it.waterGlasses + 1
                it.copy(waterGlasses = next)
            }
        }
    }

    fun logMoveMinutes() {
        viewModelScope.launch {
            prefsRepo.updateSettings {
                val next = if (it.moveMinutes >= 60) 10 else it.moveMinutes + 10
                it.copy(moveMinutes = next)
            }
        }
    }

    fun addWidget(type: WidgetType, size: WidgetSize, pageIndex: Int) {
        val current = uiState.value.widgets
        val widget = WidgetItem(
            id = "w_${UUID.randomUUID().toString().take(8)}",
            type = type,
            size = size,
            pageIndex = pageIndex
        )
        viewModelScope.launch { prefsRepo.saveWidgets(current + widget) }
        showIslandBanner("Added ${type.displayName}")
    }

    fun removeWidget(widgetId: String) {
        val next = uiState.value.widgets.filterNot { it.id == widgetId }
        viewModelScope.launch { prefsRepo.saveWidgets(next) }
    }

    fun cycleWidgetSize(widgetId: String) {
        val next = uiState.value.widgets.map { w ->
            if (w.id == widgetId) {
                val sizes = WidgetSize.entries
                val nextSize = sizes[(sizes.indexOf(w.size) + 1) % sizes.size]
                w.copy(size = nextSize)
            } else w
        }
        viewModelScope.launch { prefsRepo.saveWidgets(next) }
    }

    fun addAppToPage(packageName: String, pageIndex: Int) {
        val pages = uiState.value.homeAppPages.toMutableList()
        while (pages.size <= pageIndex) pages.add(emptyList())
        val target = pages[pageIndex].toMutableList()
        if (!target.contains(packageName)) {
            target.add(packageName)
            pages[pageIndex] = target
            viewModelScope.launch { prefsRepo.savePages(pages) }
            showIslandBanner("Added to Home")
        }
    }

    fun removeAppFromPage(packageName: String, pageIndex: Int) {
        val pages = uiState.value.homeAppPages.toMutableList()
        if (pageIndex in pages.indices) {
            pages[pageIndex] = pages[pageIndex].filterNot { it == packageName }
            viewModelScope.launch { prefsRepo.savePages(pages) }
        }
    }

    fun toggleDockPin(packageName: String) {
        val dock = uiState.value.dockPackages.toMutableList()
        if (dock.contains(packageName)) {
            if (dock.size > 1) {
                dock.remove(packageName)
            }
        } else {
            if (dock.size >= 5) {
                dock.removeAt(0)
            }
            dock.add(packageName)
        }
        viewModelScope.launch { prefsRepo.saveDock(dock) }
    }

    fun createOrAddFolder(folderName: String, pageIndex: Int, packageName: String) {
        val folders = uiState.value.folders.toMutableList()
        val existingIdx = folders.indexOfFirst { it.pageIndex == pageIndex && it.name.equals(folderName, ignoreCase = true) }
        if (existingIdx >= 0) {
            val f = folders[existingIdx]
            if (!f.appPackages.contains(packageName)) {
                folders[existingIdx] = f.copy(appPackages = f.appPackages + packageName)
            }
        } else {
            folders.add(
                AppFolder(
                    id = "f_${UUID.randomUUID().toString().take(8)}",
                    name = folderName.ifBlank { "Folder" },
                    pageIndex = pageIndex,
                    appPackages = listOf(packageName)
                )
            )
        }
        viewModelScope.launch { prefsRepo.saveFolders(folders) }
    }

    fun removeAppFromFolder(folderId: String, packageName: String) {
        val next = uiState.value.folders.mapNotNull { folder ->
            if (folder.id == folderId) {
                val updated = folder.appPackages.filterNot { it == packageName }
                if (updated.isEmpty()) null else folder.copy(appPackages = updated)
            } else folder
        }
        viewModelScope.launch { prefsRepo.saveFolders(next) }
    }

    fun addQuickNote(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val note = QuickNote(id = "note_${System.currentTimeMillis()}", text = trimmed, done = false)
        viewModelScope.launch { prefsRepo.saveNotes(listOf(note) + uiState.value.notes) }
    }

    fun toggleNoteDone(noteId: String) {
        val next = uiState.value.notes.map { if (it.id == noteId) it.copy(done = !it.done) else it }
        viewModelScope.launch { prefsRepo.saveNotes(next) }
    }

    fun deleteNote(noteId: String) {
        val next = uiState.value.notes.filterNot { it.id == noteId }
        viewModelScope.launch { prefsRepo.saveNotes(next) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        bannerJob?.cancel()
    }

    private fun evaluateQuickMath(raw: String): String? {
        val expr = raw.trim().replace(" ", "")
        if (expr.isEmpty() || !expr.any { it in listOf('+', '-', '*', '/') }) return null
        if (!expr.all { it.isDigit() || it in listOf('+', '-', '*', '/', '.', '(', ')') }) return null
        return runCatching {
            val res = SimpleMathParser(expr).parse()
            if (res.isNaN() || res.isInfinite()) null
            else if (res % 1.0 == 0.0) res.toLong().toString()
            else String.format(java.util.Locale.US, "%.4f", res).trimEnd('0').trimEnd('.')
        }.getOrNull()
    }

    private class SimpleMathParser(private val s: String) {
        private var pos = -1
        private var ch = 0

        fun nextChar() {
            ch = if (++pos < s.length) s[pos].code else -1
        }

        fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            if (pos < s.length) throw IllegalArgumentException("Unexpected")
            return x
        }

        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                when {
                    eat('+'.code) -> x += parseTerm()
                    eat('-'.code) -> x -= parseTerm()
                    else -> return x
                }
            }
        }

        fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                when {
                    eat('*'.code) -> x *= parseFactor()
                    eat('/'.code) -> x /= parseFactor()
                    else -> return x
                }
            }
        }

        fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()
            val x: Double
            val startPos = pos
            if (eat('('.code)) {
                x = parseExpression()
                eat(')'.code)
            } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                x = s.substring(startPos, pos).toDouble()
            } else {
                throw IllegalArgumentException("Unexpected")
            }
            return x
        }
    }
}
