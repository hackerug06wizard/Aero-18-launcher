package com.example.system

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class PermissionSummary(
    val isDefaultHome: Boolean,
    val accessibilityNavEnabled: Boolean,
    val notificationsGranted: Boolean,
    val bluetoothConnectGranted: Boolean,
    val coarseLocationGranted: Boolean,
    val activityRecognitionGranted: Boolean,
    val writeSettingsGranted: Boolean
)

object PermissionAndDeviceHelper {

    private const val TIMER_CHANNEL_ID = "aero18_timer_alerts"

    fun hasPermission(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    fun hasNotificationsPermission(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            hasPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        } else true

    fun hasBluetoothConnectPermission(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            hasPermission(context, Manifest.permission.BLUETOOTH_CONNECT)
        } else true

    fun hasCoarseLocationPermission(context: Context): Boolean =
        hasPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)

    fun hasActivityRecognitionPermission(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            hasPermission(context, Manifest.permission.ACTIVITY_RECOGNITION)
        } else true

    fun canWriteSystemSettings(context: Context): Boolean =
        Settings.System.canWrite(context)

    fun openWriteSettingsScreen(context: Context) {
        runCatching {
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun getSystemBrightnessFraction(context: Context): Float {
        return runCatching {
            val value = Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
            (value / 255f).coerceIn(0.05f, 1f)
        }.getOrDefault(0.7f)
    }

    fun setSystemOrWindowBrightness(context: Context, fraction: Float) {
        val clamped = fraction.coerceIn(0.05f, 1f)
        if (canWriteSystemSettings(context)) {
            runCatching {
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                )
                Settings.System.putInt(
                    context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS,
                    (clamped * 255f).toInt().coerceIn(12, 255)
                )
            }
        }
        (context as? Activity)?.window?.let { win ->
            val params = win.attributes
            params.screenBrightness = clamped
            win.attributes = params
        }
    }

    fun applyIphoneSystemNavigationBars(activity: Activity?, useIphoneGestures: Boolean) {
        val window = activity?.window ?: return
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (useIphoneGestures) {
            controller.hide(WindowInsetsCompat.Type.navigationBars())
        } else {
            controller.show(WindowInsetsCompat.Type.navigationBars())
        }
    }

    fun openSystemNavigationSettings(context: Context) {
        val candidates = listOf(
            "com.android.settings.SEARCH_RESULT_TRAMPOLINE",
            Settings.ACTION_DISPLAY_SETTINGS,
            Settings.ACTION_SETTINGS
        )
        for (action in candidates) {
            val launched = runCatching {
                context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                true
            }.getOrDefault(false)
            if (launched) return
        }
    }

    fun postTimerFinishedNotification(context: Context) {
        if (!hasNotificationsPermission(context)) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                TIMER_CHANNEL_ID,
                "Dynamic Island Timer",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when a Dynamic Island timer completes"
            }
            nm.createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(context, TIMER_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Dynamic Island Timer")
            .setContentText("Your timer has finished.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(1018, notification)
        }
    }

    /**
     * One-shot coarse location lookup (zero continuous GPS drain).
     */
    @Suppress("MissingPermission")
    suspend fun fetchCoarseLocation(context: Context): Pair<Location, String?>? = withContext(Dispatchers.IO) {
        if (!hasCoarseLocationPermission(context)) return@withContext null
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@withContext null
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER, LocationManager.GPS_PROVIDER)
        var bestLocation: Location? = null
        for (p in providers) {
            val loc = runCatching { lm.getLastKnownLocation(p) }.getOrNull()
            if (loc != null && (bestLocation == null || loc.time > bestLocation.time)) {
                bestLocation = loc
            }
        }
        val location = bestLocation ?: return@withContext null
        val cityName = runCatching {
            @Suppress("DEPRECATION")
            val addresses = Geocoder(context, Locale.getDefault())
                .getFromLocation(location.latitude, location.longitude, 1)
            addresses?.firstOrNull()?.let { addr ->
                addr.locality ?: addr.subAdminArea ?: addr.adminArea
            }
        }.getOrNull()
        location to cityName
    }

    data class LiveWeather(
        val city: String,
        val tempC: Int,
        val highC: Int,
        val lowC: Int,
        val condition: String
    )

    suspend fun fetchLiveWeatherByCoords(lat: Double, lon: Double, cityLabel: String): LiveWeather? =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = java.net.URL(
                    "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code&daily=temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=1"
                )
                val conn = (url.openConnection() as java.net.HttpURLConnection).apply {
                    connectTimeout = 6000
                    readTimeout = 6000
                }
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = org.json.JSONObject(body)
                val current = json.getJSONObject("current")
                val temp = kotlin.math.round(current.getDouble("temperature_2m")).toInt()
                val code = current.optInt("weather_code", 0)
                val daily = json.getJSONObject("daily")
                val high = kotlin.math.round(daily.getJSONArray("temperature_2m_max").getDouble(0)).toInt()
                val low = kotlin.math.round(daily.getJSONArray("temperature_2m_min").getDouble(0)).toInt()
                LiveWeather(
                    city = cityLabel,
                    tempC = temp,
                    highC = high,
                    lowC = low,
                    condition = wmoCodeToCondition(code)
                )
            }.getOrNull()
        }

    suspend fun fetchLiveWeatherByCity(cityQuery: String): LiveWeather? = withContext(Dispatchers.IO) {
        val clean = cityQuery.trim()
        if (clean.isEmpty()) return@withContext null
        val geo = runCatching {
            val encoded = java.net.URLEncoder.encode(clean, "UTF-8")
            val url = java.net.URL("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1&language=en&format=json")
            val conn = (url.openConnection() as java.net.HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 6000
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val results = org.json.JSONObject(body).optJSONArray("results") ?: return@runCatching null
            if (results.length() == 0) return@runCatching null
            val first = results.getJSONObject(0)
            Triple(first.getDouble("latitude"), first.getDouble("longitude"), first.optString("name", clean))
        }.getOrNull() ?: return@withContext null

        fetchLiveWeatherByCoords(geo.first, geo.second, geo.third)
    }

    private fun wmoCodeToCondition(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1, 2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> "Rain"
        71, 73, 75, 77, 85, 86 -> "Snow"
        95, 96, 99 -> "Thunderstorm"
        else -> "Clear"
    }
}

/**
 * Lifecycle-bound step sensor monitor (only active between ON_START and ON_STOP when granted).
 */
@Composable
fun rememberDeviceStepsCount(permissionGranted: Boolean): State<Int> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val stepsState = remember { mutableIntStateOf(0) }

    DisposableEffect(context, lifecycleOwner, permissionGranted) {
        if (!permissionGranted) {
            return@DisposableEffect onDispose {}
        }
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val stepSensor = sm?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (sm == null || stepSensor == null) {
            return@DisposableEffect onDispose {}
        }
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val total = event?.values?.firstOrNull()?.toInt() ?: return
                stepsState.intValue = total
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        var registered = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    if (!registered) {
                        registered = sm.registerListener(listener, stepSensor, SensorManager.SENSOR_DELAY_UI)
                    }
                }
                Lifecycle.Event.ON_STOP -> {
                    if (registered) {
                        sm.unregisterListener(listener)
                        registered = false
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (registered) sm.unregisterListener(listener)
        }
    }
    return stepsState
}
