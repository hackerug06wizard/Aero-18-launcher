package com.example.model

import androidx.compose.runtime.Immutable

enum class AppCategory(val title: String) {
    SOCIAL("Social"),
    PRODUCTIVITY("Productivity & Finance"),
    ENTERTAINMENT("Entertainment"),
    CREATIVITY("Creativity & Photo"),
    UTILITIES("Utilities & System"),
    GAMES("Games"),
    OTHER("Other")
}

@Immutable
data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val isSystemApp: Boolean
) {
    val componentKey: String get() = "$packageName/$activityName"
}

enum class WidgetType(
    val displayName: String,
    val description: String,
    val defaultSize: WidgetSize
) {
    CLOCK_WORLD("World Clock", "Clean iOS 18 clock & date", WidgetSize.SMALL_2X2),
    WEATHER_ATMOSPHERE("Weather", "Atmospheric forecast & UV index", WidgetSize.MEDIUM_4X2),
    BATTERY_VITALS("Battery Vitals", "Live level, thermal & zero-drain status", WidgetSize.SMALL_2X2),
    CALENDAR_UP_NEXT("Calendar & Agenda", "Today's date & quick reminders", WidgetSize.MEDIUM_4X2),
    ACTIVITY_RINGS("Activity & Hydration", "Move, Focus & Water daily rings", WidgetSize.SMALL_2X2),
    PHOTO_MEMORY("Photos Frame", "Featured memory via Photo Picker", WidgetSize.SMALL_2X2),
    QUICK_NOTES("Quick Notes", "Tap-to-check sticky reminders", WidgetSize.MEDIUM_4X2),
    SMART_CONTROLS("Control Shortcuts", "One-tap Torch, Wi-Fi, BT & Camera", WidgetSize.MEDIUM_4X2)
}

enum class WidgetSize(val label: String, val columnSpan: Int) {
    SMALL_2X2("Small", 2),
    MEDIUM_4X2("Medium", 4),
    LARGE_4X4("Large", 4)
}

@Immutable
data class WidgetItem(
    val id: String,
    val type: WidgetType,
    val size: WidgetSize,
    val pageIndex: Int
)

@Immutable
data class AppFolder(
    val id: String,
    val name: String,
    val pageIndex: Int,
    val appPackages: List<String>
)

@Immutable
data class QuickNote(
    val id: String,
    val text: String,
    val done: Boolean
)

enum class IconStyleMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    TINTED("Tinted"),
    LARGE_NO_LABELS("Large")
}

enum class WallpaperPreset(val label: String) {
    TITANIUM("Desert Titanium"),
    AURORA("Bioluminescent"),
    SUNSET("Liquid Sunset"),
    OLED_BLACK("OLED Zero-Drain"),
    CUSTOM_PHOTO("My Photo")
}

enum class DynamicIslandActivity {
    IDLE,
    MEDIA,
    TIMER,
    BATTERY,
    FLASHLIGHT,
    FOCUS
}

enum class NavigationMode(val label: String) {
    IPHONE_GESTURES("iPhone Gestures"),
    ANDROID_STANDARD("Android System")
}

enum class IphoneIconType(val label: String) {
    ORIGINAL_ANDROID("Original"),
    PHONE("Phone"),
    MESSAGES("Messages"),
    SAFARI("Safari"),
    CAMERA("Camera"),
    PHOTOS("Photos"),
    SETTINGS("Settings"),
    CLOCK("Clock"),
    CALENDAR("Calendar"),
    NOTES("Notes"),
    MAIL("Mail"),
    MAPS("Maps"),
    MUSIC("Music"),
    CALCULATOR("Calculator"),
    FILES("Files"),
    CONTACTS("Contacts"),
    APP_STORE("App Store"),
    WEATHER("Weather"),
    WALLET("Wallet")
}

@Immutable
data class LauncherSettings(
    val iconStyle: IconStyleMode = IconStyleMode.DARK,
    val useIphoneIcons: Boolean = true,
    val tintColorHex: Long = 0xFF5AC8FA,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.TITANIUM,
    val customWallpaperUri: String? = null,
    val widgetPhotoUri: String? = null,
    val ecoBatteryMode: Boolean = true,
    val dynamicIslandAlwaysShow: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val navigationMode: NavigationMode = NavigationMode.IPHONE_GESTURES,
    val focusModeName: String = "Off",
    val weatherCity: String = "",
    val weatherTempC: Int? = null,
    val weatherHighC: Int? = null,
    val weatherLowC: Int? = null,
    val weatherCondition: String = "",
    val moveMinutes: Int = 0,
    val focusSessions: Int = 0,
    val waterGlasses: Int = 0
)

@Immutable
data class BatteryTelemetry(
    val levelPercent: Int = 85,
    val isCharging: Boolean = false,
    val chargingSource: String = "Battery",
    val temperatureC: Float = 29.5f,
    val healthLabel: String = "Good",
    val voltageMv: Int = 4120,
    val systemPowerSave: Boolean = false
)

@Immutable
data class ConnectivitySnapshot(
    val hasWifi: Boolean = true,
    val hasCellular: Boolean = false,
    val bluetoothEnabled: Boolean = false
)
