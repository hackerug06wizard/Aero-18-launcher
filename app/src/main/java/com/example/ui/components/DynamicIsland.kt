package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BatteryTelemetry
import com.example.model.DynamicIslandActivity
import com.example.system.SystemMediaHelper
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.PureOledBlack
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.VioletIndigo
import com.example.viewmodel.DynamicIslandUiState
import java.util.Locale

@Composable
fun DynamicIslandBar(
    islandState: DynamicIslandUiState,
    battery: BatteryTelemetry,
    torchOn: Boolean,
    focusModeName: String,
    ecoBatteryMode: Boolean,
    alwaysVisible: Boolean,
    hapticsEnabled: Boolean,
    onToggleExpand: () -> Unit,
    onSelectMode: (DynamicIslandActivity) -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaPrevious: () -> Unit,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit,
    onTimerPreset: (Int) -> Unit,
    onToggleTorch: () -> Unit,
    onCycleFocus: () -> Unit,
    onToggleEco: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasActiveLiveEvent = islandState.timerRunning ||
        islandState.mediaPlaying ||
        torchOn ||
        battery.isCharging ||
        focusModeName != "Off" ||
        islandState.statusBanner != null

    if (!alwaysVisible && !hasActiveLiveEvent && !islandState.expanded) {
        Spacer(modifier = modifier.height(36.dp))
        return
    }

    val haptics = LocalHapticFeedback.current
    val expanded = islandState.expanded

    val targetWidth by animateDpAsState(
        targetValue = if (expanded) 360.dp else if (hasActiveLiveEvent) 224.dp else 142.dp,
        animationSpec = if (ecoBatteryMode) {
            spring(stiffness = Spring.StiffnessMedium)
        } else {
            spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
        },
        label = "island_width"
    )
    val targetCorner by animateDpAsState(
        targetValue = if (expanded) 32.dp else 22.dp,
        label = "island_corner"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = targetWidth)
                .fillMaxWidth()
                .clip(RoundedCornerShape(targetCorner))
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = if (expanded) 0.16f else 0.12f),
                    shape = RoundedCornerShape(targetCorner)
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleExpand()
                }
                .testTag("dynamic_island_pill"),
            color = PureOledBlack,
            shape = RoundedCornerShape(targetCorner),
            shadowElevation = if (expanded) 16.dp else 6.dp
        ) {
            AnimatedContent(
                targetState = expanded,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "island_content"
            ) { isExpanded ->
                if (!isExpanded) {
                    CompactDynamicIslandContent(
                        islandState = islandState,
                        battery = battery,
                        torchOn = torchOn,
                        focusModeName = focusModeName,
                        ecoBatteryMode = ecoBatteryMode
                    )
                } else {
                    ExpandedDynamicIslandContent(
                        islandState = islandState,
                        battery = battery,
                        torchOn = torchOn,
                        focusModeName = focusModeName,
                        ecoBatteryMode = ecoBatteryMode,
                        onCollapse = onToggleExpand,
                        onSelectMode = onSelectMode,
                        onMediaPlayPause = onMediaPlayPause,
                        onMediaNext = onMediaNext,
                        onMediaPrevious = onMediaPrevious,
                        onTimerToggle = onTimerToggle,
                        onTimerReset = onTimerReset,
                        onTimerPreset = onTimerPreset,
                        onToggleTorch = onToggleTorch,
                        onCycleFocus = onCycleFocus,
                        onToggleEco = onToggleEco
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactDynamicIslandContent(
    islandState: DynamicIslandUiState,
    battery: BatteryTelemetry,
    torchOn: Boolean,
    focusModeName: String,
    ecoBatteryMode: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        when {
            islandState.statusBanner != null -> {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = CyanGlow,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = islandState.statusBanner,
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(EmeraldGreen)
                )
            }
            islandState.timerRunning -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.HourglassTop,
                        contentDescription = "Active Timer",
                        tint = CoralOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Timer",
                        color = Color.White.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Text(
                    text = formatSeconds(islandState.timerRemainingSeconds),
                    color = CoralOrange,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    )
                )
            }
            torchOn -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.FlashlightOn,
                        contentDescription = "Flashlight On",
                        tint = AmberGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Flashlight",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Text(
                    text = "ON",
                    color = AmberGold,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
            islandState.mediaPlaying -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = "Now Playing",
                        tint = CyanGlow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = islandState.mediaTitle,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 100.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = "Audio Active",
                    tint = CyanGlow,
                    modifier = Modifier.size(18.dp)
                )
            }
            battery.isCharging -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.BatteryChargingFull,
                        contentDescription = "Charging",
                        tint = EmeraldGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = battery.chargingSource,
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                }
                Text(
                    text = "${battery.levelPercent}%",
                    color = EmeraldGreen,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
            focusModeName != "Off" -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.DarkMode,
                        contentDescription = "Focus Active",
                        tint = VioletIndigo,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = focusModeName,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(VioletIndigo)
                )
            }
            else -> {
                // Idle ultra-low-power capsule with camera lens + eco status
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF1F2A44), Color(0xFF0A0D16))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (ecoBatteryMode) {
                        Icon(
                            imageVector = Icons.Rounded.Eco,
                            contentDescription = "Eco Mode",
                            tint = EmeraldGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        text = "${battery.levelPercent}%",
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum")
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpandedDynamicIslandContent(
    islandState: DynamicIslandUiState,
    battery: BatteryTelemetry,
    torchOn: Boolean,
    focusModeName: String,
    ecoBatteryMode: Boolean,
    onCollapse: () -> Unit,
    onSelectMode: (DynamicIslandActivity) -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaPrevious: () -> Unit,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit,
    onTimerPreset: (Int) -> Unit,
    onToggleTorch: () -> Unit,
    onCycleFocus: () -> Unit,
    onToggleEco: () -> Unit
) {
    val activeTab = if (islandState.activeMode == DynamicIslandActivity.IDLE) {
        DynamicIslandActivity.MEDIA
    } else {
        islandState.activeMode
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Header row: Live Activity switcher + Collapse button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IslandModeChip(
                    icon = Icons.Rounded.MusicNote,
                    label = "Media",
                    selected = activeTab == DynamicIslandActivity.MEDIA,
                    accent = CyanGlow,
                    onClick = { onSelectMode(DynamicIslandActivity.MEDIA) }
                )
                IslandModeChip(
                    icon = Icons.Rounded.Timer,
                    label = "Timer",
                    selected = activeTab == DynamicIslandActivity.TIMER,
                    accent = CoralOrange,
                    onClick = { onSelectMode(DynamicIslandActivity.TIMER) }
                )
                IslandModeChip(
                    icon = Icons.Rounded.Bolt,
                    label = "Power",
                    selected = activeTab == DynamicIslandActivity.BATTERY,
                    accent = EmeraldGreen,
                    onClick = { onSelectMode(DynamicIslandActivity.BATTERY) }
                )
            }
            IconButton(
                onClick = onCollapse,
                modifier = Modifier.testTag("dynamic_island_close")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Collapse Dynamic Island",
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        when (activeTab) {
            DynamicIslandActivity.TIMER -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "LIVE TIMER",
                            color = CoralOrange,
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp)
                        )
                        Text(
                            text = formatSeconds(islandState.timerRemainingSeconds),
                            color = Color.White,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFeatureSettings = "tnum",
                                fontSize = 34.sp
                            )
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onTimerReset,
                            modifier = Modifier.testTag("island_timer_reset")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Reset Timer",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = onTimerToggle,
                            modifier = Modifier.testTag("island_timer_toggle")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(CoralOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (islandState.timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (islandState.timerRunning) "Pause Timer" else "Start Timer",
                                    tint = Color.Black,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(60 to "1m", 300 to "5m", 900 to "15m").forEach { (secs, label) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                                .clickable { onTimerPreset(secs) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            DynamicIslandActivity.BATTERY -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "${battery.levelPercent}% • ${battery.chargingSource}",
                            color = EmeraldGreen,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Temp ${String.format(Locale.US, "%.1f", battery.temperatureC)}°C • Health ${battery.healthLabel}",
                            color = Color.White.copy(alpha = 0.72f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (ecoBatteryMode) EmeraldGreen.copy(alpha = 0.22f)
                                else Color.White.copy(alpha = 0.12f)
                            )
                            .border(
                                1.dp,
                                if (ecoBatteryMode) EmeraldGreen else Color.White.copy(alpha = 0.15f),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { onToggleEco() }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("island_eco_toggle")
                    ) {
                        Text(
                            text = if (ecoBatteryMode) "Eco On" else "Eco Off",
                            color = if (ecoBatteryMode) EmeraldGreen else Color.White,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickIslandPillButton(
                        icon = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        label = if (torchOn) "Torch On" else "Torch",
                        active = torchOn,
                        accent = AmberGold,
                        onClick = onToggleTorch,
                        modifier = Modifier.weight(1f)
                    )
                    QuickIslandPillButton(
                        icon = Icons.Rounded.DarkMode,
                        label = "Focus: $focusModeName",
                        active = focusModeName != "Off",
                        accent = VioletIndigo,
                        onClick = onCycleFocus,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            else -> {
                val context = LocalContext.current
                var volume by remember { mutableFloatStateOf(SystemMediaHelper.getVolumeFraction(context)) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(listOf(SapphireBlue, VioletIndigo))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = islandState.mediaTitle,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = islandState.mediaArtist,
                            color = Color.White.copy(alpha = 0.65f),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1
                        )
                    }
                    IconButton(onClick = onMediaPrevious) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous Track",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onMediaPlayPause,
                        modifier = Modifier.testTag("island_media_play_pause")
                    ) {
                        Icon(
                            imageVector = if (islandState.mediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play or Pause",
                            tint = CyanGlow
                        )
                    }
                    IconButton(onClick = onMediaNext) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next Track",
                            tint = Color.White
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Slider(
                    value = volume,
                    onValueChange = {
                        volume = it
                        SystemMediaHelper.setVolumeFraction(context, it)
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = CyanGlow,
                        inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        AnimatedVisibility(visible = ecoBatteryMode) {
            Text(
                text = "Event-driven Island • 0% background polling",
                color = EmeraldGreen.copy(alpha = 0.85f),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun IslandModeChip(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) accent else Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            color = if (selected) accent else Color.White.copy(alpha = 0.85f),
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun QuickIslandPillButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .background(if (active) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.1f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) accent else Color.White,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatSeconds(totalSeconds: Int): String {
    val mins = (totalSeconds / 60).coerceAtLeast(0)
    val secs = (totalSeconds % 60).coerceAtLeast(0)
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}
