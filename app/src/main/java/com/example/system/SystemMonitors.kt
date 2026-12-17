package com.example.system

import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.view.KeyEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.BatteryTelemetry
import com.example.model.ConnectivitySnapshot

/**
 * Zero-battery-drain event-driven battery monitor.
 * Registers BroadcastReceivers ONLY between ON_START and ON_STOP, with zero polling loops.
 */
@Composable
fun rememberBatteryTelemetry(): State<BatteryTelemetry> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state = remember { mutableStateOf(readStickyBattery(context)) }

    DisposableEffect(context, lifecycleOwner) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent != null && intent.action == Intent.ACTION_BATTERY_CHANGED) {
                    state.value = parseBatteryIntent(context, intent)
                } else {
                    state.value = readStickyBattery(context)
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        }
        var registered = false

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    state.value = readStickyBattery(context)
                    if (!registered) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
                        } else {
                            context.registerReceiver(receiver, filter)
                        }
                        registered = true
                    }
                }
                Lifecycle.Event.ON_STOP -> {
                    if (registered) {
                        runCatching { context.unregisterReceiver(receiver) }
                        registered = false
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (registered) {
                runCatching { context.unregisterReceiver(receiver) }
            }
        }
    }
    return state
}

private fun readStickyBattery(context: Context): BatteryTelemetry {
    val sticky = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    return if (sticky != null) parseBatteryIntent(context, sticky) else BatteryTelemetry()
}

private fun parseBatteryIntent(context: Context, intent: Intent): BatteryTelemetry {
    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 85)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
    val pct = ((level * 100f) / scale).toInt().coerceIn(0, 100)
    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
    val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
        status == BatteryManager.BATTERY_STATUS_FULL
    val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
    val source = when (plugged) {
        BatteryManager.BATTERY_PLUGGED_AC -> "Fast AC"
        BatteryManager.BATTERY_PLUGGED_USB -> "USB-C"
        BatteryManager.BATTERY_PLUGGED_WIRELESS -> "MagSafe / Wireless"
        else -> if (isCharging) "Charging" else "Battery"
    }
    val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 295)
    val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4120)
    val healthInt = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)
    val healthLabel = when (healthInt) {
        BatteryManager.BATTERY_HEALTH_GOOD -> "Optimal"
        BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Warm"
        BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
        BatteryManager.BATTERY_HEALTH_DEAD -> "Service"
        else -> "Normal"
    }
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    return BatteryTelemetry(
        levelPercent = pct,
        isCharging = isCharging,
        chargingSource = source,
        temperatureC = tempTenths / 10f,
        healthLabel = healthLabel,
        voltageMv = voltage,
        systemPowerSave = pm?.isPowerSaveMode == true
    )
}

/**
 * Event-driven minute clock using Android's system ACTION_TIME_TICK.
 * Zero background coroutines or per-second wakeups.
 */
@Composable
fun rememberSystemClockMillis(): State<Long> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val timeMillis = remember { mutableLongStateOf(System.currentTimeMillis()) }

    DisposableEffect(context, lifecycleOwner) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                timeMillis.longValue = System.currentTimeMillis()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
        }
        var registered = false

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    timeMillis.longValue = System.currentTimeMillis()
                    if (!registered) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
                        } else {
                            context.registerReceiver(receiver, filter)
                        }
                        registered = true
                    }
                }
                Lifecycle.Event.ON_STOP -> {
                    if (registered) {
                        runCatching { context.unregisterReceiver(receiver) }
                        registered = false
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (registered) {
                runCatching { context.unregisterReceiver(receiver) }
            }
        }
    }
    return timeMillis
}

/**
 * Lifecycle-aware flashlight state & toggle via CameraManager.
 */
@Composable
fun rememberTorchState(): Pair<Boolean, (Boolean) -> Boolean> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val torchOn = remember { mutableStateOf(false) }
    val cameraManager = remember(context) {
        context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    }
    val rearFlashId = remember(cameraManager) {
        runCatching {
            cameraManager?.cameraIdList?.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true &&
                    chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
            } ?: cameraManager?.cameraIdList?.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    DisposableEffect(cameraManager, lifecycleOwner) {
        val callback = object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                if (cameraId == rearFlashId) {
                    torchOn.value = enabled
                }
            }
        }
        var registered = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    if (cameraManager != null && !registered) {
                        runCatching {
                            cameraManager.registerTorchCallback(callback, Handler(Looper.getMainLooper()))
                            registered = true
                        }
                    }
                }
                Lifecycle.Event.ON_STOP -> {
                    if (cameraManager != null && registered) {
                        runCatching { cameraManager.unregisterTorchCallback(callback) }
                        registered = false
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (cameraManager != null && registered) {
                runCatching { cameraManager.unregisterTorchCallback(callback) }
            }
        }
    }

    val toggle: (Boolean) -> Boolean = { enable ->
        val id = rearFlashId
        if (cameraManager != null && id != null) {
            val result = runCatching {
                cameraManager.setTorchMode(id, enable)
                true
            }.getOrDefault(false)
            if (result) torchOn.value = enable
            result
        } else {
            false
        }
    }

    return torchOn.value to toggle
}

/**
 * Passive connectivity snapshot using NetworkCallback only while started.
 */
@Composable
fun rememberConnectivitySnapshot(): State<ConnectivitySnapshot> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snapshot = remember { mutableStateOf(readConnectivity(context)) }

    DisposableEffect(context, lifecycleOwner) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                snapshot.value = readConnectivity(context)
            }

            override fun onLost(network: Network) {
                snapshot.value = readConnectivity(context)
            }

            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                snapshot.value = readConnectivity(context)
            }
        }
        var registered = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    snapshot.value = readConnectivity(context)
                    if (cm != null && !registered) {
                        runCatching {
                            cm.registerDefaultNetworkCallback(callback)
                            registered = true
                        }
                    }
                }
                Lifecycle.Event.ON_STOP -> {
                    if (cm != null && registered) {
                        runCatching { cm.unregisterNetworkCallback(callback) }
                        registered = false
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (cm != null && registered) {
                runCatching { cm.unregisterNetworkCallback(callback) }
            }
        }
    }
    return snapshot
}

private fun readConnectivity(context: Context): ConnectivitySnapshot {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val caps = runCatching { cm?.getNetworkCapabilities(cm.activeNetwork) }.getOrNull()
    val hasWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    val hasCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
    val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    val btEnabled = if (PermissionAndDeviceHelper.hasBluetoothConnectPermission(context)) {
        runCatching { btManager?.adapter?.isEnabled == true }.getOrDefault(false)
    } else {
        false
    }
    return ConnectivitySnapshot(
        hasWifi = hasWifi,
        hasCellular = hasCellular,
        bluetoothEnabled = btEnabled
    )
}

object SystemMediaHelper {
    fun getVolumeFraction(context: Context): Float {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 0.5f
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        return (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }

    fun setVolumeFraction(context: Context, fraction: Float) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * max).toInt().coerceIn(0, max)
        runCatching { am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0) }
    }

    fun isMusicActive(context: Context): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return am.isMusicActive
    }

    fun dispatchMediaKey(context: Context, keyCode: Int) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        }
    }
}
