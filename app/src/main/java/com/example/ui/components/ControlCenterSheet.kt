package com.example.ui.components

import android.app.Activity
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BatteryTelemetry
import com.example.model.ConnectivitySnapshot
import com.example.model.LauncherSettings
import com.example.model.NavigationMode
import com.example.system.PermissionAndDeviceHelper
import com.example.system.PermissionSummary
import com.example.system.SystemMediaHelper
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.FrostedGlassDark
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.VioletIndigo
import com.example.viewmodel.DynamicIslandUiState

@Composable
fun ControlCenterSheet(
    settings: LauncherSettings,
    battery: BatteryTelemetry,
    connectivity: ConnectivitySnapshot,
    islandState: DynamicIslandUiState,
    torchOn: Boolean,
    isDefaultLauncher: Boolean,
    permissions: PermissionSummary,
    onDismiss: () -> Unit,
    onToggleTorch: () -> Unit,
    onCycleFocus: () -> Unit,
    onToggleEco: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaPrevious: () -> Unit,
    onOpenTimerIsland: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenSystemAction: (String) -> Unit,
    onRequestBluetoothPermission: () -> Unit,
    onRequestWriteSettings: () -> Unit,
    onOpenPermissionsAndNav: () -> Unit,
    onSetDefaultLauncher: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val context = LocalContext.current
    var volume by remember { mutableFloatStateOf(SystemMediaHelper.getVolumeFraction(context)) }
    var brightness by remember {
        mutableFloatStateOf(PermissionAndDeviceHelper.getSystemBrightnessFraction(context))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE605070C))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("control_center_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Control Center",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "${battery.levelPercent}% • ${if (settings.ecoBatteryMode) "Zero-Drain Eco" else "Standard"}",
                        color = if (settings.ecoBatteryMode) EmeraldGreen else Color.White.copy(alpha = 0.68f),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("control_center_close")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Control Center", tint = Color.White)
                    }
                }
            }

            // Top Row: Connectivity Cluster + Media Card
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Connectivity 2x2
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(26.dp))
                        .background(FrostedGlassDark)
                        .border(1.dp, GlassBorderDark, RoundedCornerShape(26.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ControlCircleTile(
                            icon = Icons.Rounded.Wifi,
                            label = "Wi-Fi",
                            active = connectivity.hasWifi,
                            accent = SapphireBlue,
                            onClick = {
                                val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    Settings.Panel.ACTION_INTERNET_CONNECTIVITY
                                } else Settings.ACTION_WIFI_SETTINGS
                                onOpenSystemAction(action)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        ControlCircleTile(
                            icon = Icons.Rounded.Bluetooth,
                            label = if (permissions.bluetoothConnectGranted) "BT" else "BT Auth",
                            active = connectivity.bluetoothEnabled,
                            accent = CyanGlow,
                            onClick = {
                                if (!permissions.bluetoothConnectGranted) {
                                    onRequestBluetoothPermission()
                                } else {
                                    onOpenSystemAction(Settings.ACTION_BLUETOOTH_SETTINGS)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ControlCircleTile(
                            icon = Icons.Rounded.SignalCellularAlt,
                            label = "Cell",
                            active = connectivity.hasCellular,
                            accent = EmeraldGreen,
                            onClick = { onOpenSystemAction(Settings.ACTION_WIRELESS_SETTINGS) },
                            modifier = Modifier.weight(1f)
                        )
                        ControlCircleTile(
                            icon = Icons.Rounded.Settings,
                            label = "Settings",
                            active = false,
                            accent = Color.White,
                            onClick = { onOpenSystemAction(Settings.ACTION_SETTINGS) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Media Control Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(26.dp))
                        .background(FrostedGlassDark)
                        .border(1.dp, GlassBorderDark, RoundedCornerShape(26.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = CyanGlow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (islandState.mediaPlaying) "Playing" else "Audio",
                            color = CyanGlow,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = islandState.mediaTitle,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = islandState.mediaArtist,
                        color = Color.White.copy(alpha = 0.6f),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onMediaPrevious) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White)
                        }
                        IconButton(onClick = onMediaPlayPause) {
                            Icon(
                                imageVector = if (islandState.mediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play Pause",
                                tint = CyanGlow
                            )
                        }
                        IconButton(onClick = onMediaNext) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White)
                        }
                    }
                }
            }

            // Brightness & Volume Sliders
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(FrostedGlassDark)
                    .border(1.dp, GlassBorderDark, RoundedCornerShape(26.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Brightness6, contentDescription = "Brightness", tint = AmberGold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Slider(
                        value = brightness,
                        onValueChange = { value ->
                            brightness = value
                            PermissionAndDeviceHelper.setSystemOrWindowBrightness(context, value)
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = AmberGold,
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    if (!permissions.writeSettingsGranted) {
                        Text(
                            text = "Sys",
                            color = AmberGold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(AmberGold.copy(alpha = 0.16f))
                                .clickable(onClick = onRequestWriteSettings)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = "Volume", tint = CyanGlow, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Slider(
                        value = volume,
                        onValueChange = { value ->
                            volume = value
                            SystemMediaHelper.setVolumeFraction(context, value)
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = CyanGlow,
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Focus & Zero-Drain Eco Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ControlPillTile(
                    icon = Icons.Rounded.DarkMode,
                    title = "Focus",
                    subtitle = settings.focusModeName,
                    active = settings.focusModeName != "Off",
                    accent = VioletIndigo,
                    onClick = onCycleFocus,
                    modifier = Modifier.weight(1f)
                )
                ControlPillTile(
                    icon = Icons.Rounded.Eco,
                    title = "Eco Engine",
                    subtitle = if (settings.ecoBatteryMode) "Zero-Drain" else "Standard",
                    active = settings.ecoBatteryMode,
                    accent = EmeraldGreen,
                    onClick = onToggleEco,
                    modifier = Modifier.weight(1f)
                )
            }

            // Utility Grid Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ControlSquareTile(
                    icon = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    label = "Torch",
                    active = torchOn,
                    accent = AmberGold,
                    onClick = onToggleTorch,
                    modifier = Modifier.weight(1f)
                )
                ControlSquareTile(
                    icon = Icons.Rounded.Timer,
                    label = "Timer",
                    active = islandState.timerRunning,
                    accent = CoralOrange,
                    onClick = {
                        onDismiss()
                        onOpenTimerIsland()
                    },
                    modifier = Modifier.weight(1f)
                )
                ControlSquareTile(
                    icon = Icons.Rounded.CameraAlt,
                    label = "Camera",
                    active = false,
                    accent = CyanGlow,
                    onClick = {
                        onDismiss()
                        onOpenCamera()
                    },
                    modifier = Modifier.weight(1f)
                )
                ControlSquareTile(
                    icon = Icons.Rounded.Lock,
                    label = "Lock",
                    active = false,
                    accent = SapphireBlue,
                    onClick = {
                        onDismiss()
                        onOpenLockScreen()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Bottom Launcher Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ControlPillTile(
                    icon = Icons.Rounded.Tune,
                    title = "iPhone Nav",
                    subtitle = settings.navigationMode.label,
                    active = settings.navigationMode == NavigationMode.IPHONE_GESTURES,
                    accent = CyanGlow,
                    onClick = {
                        onDismiss()
                        onOpenPermissionsAndNav()
                    },
                    modifier = Modifier.weight(1f)
                )
                ControlPillTile(
                    icon = if (isDefaultLauncher) Icons.Rounded.BatteryChargingFull else Icons.Rounded.Home,
                    title = if (isDefaultLauncher) "Default Home" else "Set Home",
                    subtitle = if (isDefaultLauncher) "Active" else "Tap to assign",
                    active = isDefaultLauncher,
                    accent = SapphireBlue,
                    onClick = onSetDefaultLauncher,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ControlCircleTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(if (active) accent else Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active && accent == Color.White) Color.Black else Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.85f),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
    }
}

@Composable
private fun ControlPillTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(24.dp))
            .background(if (active) accent.copy(alpha = 0.25f) else FrostedGlassDark)
            .border(
                width = 1.dp,
                color = if (active) accent.copy(alpha = 0.65f) else GlassBorderDark,
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (active) accent else Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (active) Color.Black else Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1
            )
            Text(
                text = subtitle,
                color = if (active) accent else Color.White.copy(alpha = 0.65f),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ControlSquareTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(22.dp))
            .background(if (active) accent.copy(alpha = 0.28f) else FrostedGlassDark)
            .border(
                width = 1.dp,
                color = if (active) accent else GlassBorderDark,
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) accent else Color.White,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.88f),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
    }
}
