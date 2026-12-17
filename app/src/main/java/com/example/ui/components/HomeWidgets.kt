package com.example.ui.components

import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.BatteryTelemetry
import com.example.model.ConnectivitySnapshot
import com.example.model.LauncherSettings
import com.example.model.QuickNote
import com.example.model.WidgetItem
import com.example.model.WidgetSize
import com.example.model.WidgetType
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.FrostedGlassDark
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.VioletIndigo
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LauncherWidgetCard(
    widget: WidgetItem,
    settings: LauncherSettings,
    battery: BatteryTelemetry,
    connectivity: ConnectivitySnapshot,
    timeMillis: Long,
    notes: List<QuickNote>,
    deviceSteps: Int,
    activityPermissionGranted: Boolean,
    torchOn: Boolean,
    isEditMode: Boolean,
    onRemove: () -> Unit,
    onCycleSize: () -> Unit,
    onOpenWeatherEditor: () -> Unit,
    onOpenNoteDialog: () -> Unit,
    onToggleNote: (String) -> Unit,
    onPickWidgetPhoto: () -> Unit,
    onLogMove: () -> Unit,
    onLogWater: () -> Unit,
    onRequestStepsPermission: () -> Unit,
    onToggleTorch: () -> Unit,
    onOpenSystemAction: (String) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenBatteryIsland: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardHeight = when (widget.size) {
        WidgetSize.SMALL_2X2 -> 158.dp
        WidgetSize.MEDIUM_4X2 -> 158.dp
        WidgetSize.LARGE_4X4 -> 244.dp
    }

    val shape = RoundedCornerShape(26.dp)
    val baseGlass = if (settings.ecoBatteryMode) {
        Color(0xD90E121B)
    } else {
        FrostedGlassDark
    }

    Box(
        modifier = modifier
            .height(cardHeight)
            .clip(shape)
            .background(baseGlass)
            .border(1.dp, GlassBorderDark, shape)
            .testTag("widget_${widget.type.name}")
    ) {
        when (widget.type) {
            WidgetType.CLOCK_WORLD -> ClockWorldWidget(timeMillis, widget.size)
            WidgetType.WEATHER_ATMOSPHERE -> WeatherWidget(settings, widget.size, onOpenWeatherEditor)
            WidgetType.BATTERY_VITALS -> BatteryVitalsWidget(battery, settings.ecoBatteryMode, onOpenBatteryIsland)
            WidgetType.CALENDAR_UP_NEXT -> CalendarWidget(timeMillis, notes, widget.size, onOpenNoteDialog)
            WidgetType.ACTIVITY_RINGS -> ActivityRingsWidget(
                settings = settings,
                deviceSteps = deviceSteps,
                activityPermissionGranted = activityPermissionGranted,
                onLogMove = onLogMove,
                onLogWater = onLogWater,
                onRequestStepsPermission = onRequestStepsPermission
            )
            WidgetType.PHOTO_MEMORY -> PhotoMemoryWidget(settings.widgetPhotoUri, onPickWidgetPhoto)
            WidgetType.QUICK_NOTES -> QuickNotesWidget(notes, onToggleNote, onOpenNoteDialog)
            WidgetType.SMART_CONTROLS -> SmartControlsWidget(
                torchOn = torchOn,
                connectivity = connectivity,
                onToggleTorch = onToggleTorch,
                onOpenWifi = { onOpenSystemAction(Settings.ACTION_WIFI_SETTINGS) },
                onOpenBluetooth = { onOpenSystemAction(Settings.ACTION_BLUETOOTH_SETTINGS) },
                onOpenCamera = onOpenCamera
            )
        }

        if (isEditMode) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onCycleSize,
                    modifier = Modifier.testTag("widget_resize_${widget.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.72f))
                            .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AspectRatio,
                            contentDescription = "Resize Widget",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("widget_remove_${widget.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(CrimsonRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Remove Widget",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClockWorldWidget(timeMillis: Long, size: WidgetSize) {
    val date = Date(timeMillis)
    val timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
    val dayText = SimpleDateFormat("EEEE", Locale.getDefault()).format(date)
    val dateText = SimpleDateFormat("MMM d", Locale.getDefault()).format(date)
    val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
    val hour = cal.get(Calendar.HOUR)
    val minute = cal.get(Calendar.MINUTE)

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = dayText.uppercase(),
                color = CyanGlow,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = timeText,
                color = Color.White,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 32.sp,
                    fontFeatureSettings = "tnum"
                )
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = dateText,
                color = Color.White.copy(alpha = 0.72f),
                style = MaterialTheme.typography.bodyMedium
            )
            if (size != WidgetSize.SMALL_2X2) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Local • Zero-Wake Tick",
                    color = EmeraldGreen.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        // Crisp static Canvas analog dial (updates once per minute)
        Canvas(modifier = Modifier.size(62.dp)) {
            val radius = this.size.minDimension / 2f
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            drawCircle(
                color = Color.White.copy(alpha = 0.1f),
                radius = radius,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.25f),
                radius = radius,
                center = center,
                style = Stroke(width = 2f)
            )
            val minuteAngle = ((minute / 60f) * 360f - 90f) * (PI / 180f)
            val hourAngle = (((hour + minute / 60f) / 12f) * 360f - 90f) * (PI / 180f)
            drawLine(
                color = Color.White,
                start = center,
                end = Offset(
                    center.x + (radius * 0.52f) * cos(hourAngle).toFloat(),
                    center.y + (radius * 0.52f) * sin(hourAngle).toFloat()
                ),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = CyanGlow,
                start = center,
                end = Offset(
                    center.x + (radius * 0.76f) * cos(minuteAngle).toFloat(),
                    center.y + (radius * 0.76f) * sin(minuteAngle).toFloat()
                ),
                strokeWidth = 3.5f,
                cap = StrokeCap.Round
            )
            drawCircle(color = AmberGold, radius = 4f, center = center)
        }
    }
}

@Composable
private fun WeatherWidget(
    settings: LauncherSettings,
    size: WidgetSize,
    onEdit: () -> Unit
) {
    val gradient = Brush.linearGradient(
        colors = listOf(Color(0xCC173D7A), Color(0xCC0D1B38))
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .clickable(onClick = onEdit)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        if (settings.weatherTempC == null || settings.weatherCity.isBlank()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Live Weather",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Tap to set city or use location",
                        color = CyanGlow,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.WbSunny,
                    contentDescription = "Weather",
                    tint = AmberGold,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                text = "Powered by real forecast when requested",
                color = Color.White.copy(alpha = 0.65f),
                style = MaterialTheme.typography.labelSmall
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = settings.weatherCity,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${settings.weatherTempC}°",
                        color = Color.White,
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 38.sp)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = "Weather Icon",
                        tint = AmberGold,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = settings.weatherCondition,
                        color = Color.White.copy(alpha = 0.85f),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val high = settings.weatherHighC ?: settings.weatherTempC
                val low = settings.weatherLowC ?: settings.weatherTempC
                Text(
                    text = "H:${high}°  L:${low}°",
                    color = Color.White.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.labelMedium
                )
                if (size != WidgetSize.SMALL_2X2) {
                    Text(
                        text = "Tap to update",
                        color = CyanGlow.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun BatteryVitalsWidget(
    battery: BatteryTelemetry,
    ecoMode: Boolean,
    onClick: () -> Unit
) {
    val ringColor = when {
        battery.isCharging -> EmeraldGreen
        battery.levelPercent <= 20 -> CrimsonRed
        else -> CyanGlow
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 7.dp.toPx()
                    drawArc(
                        color = Color.White.copy(alpha = 0.14f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = stroke)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = (battery.levelPercent / 100f) * 360f,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Icon(
                    imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.Eco,
                    contentDescription = "Battery Level",
                    tint = ringColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = "${battery.levelPercent}%",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
            )
        }
        Column {
            Text(
                text = if (battery.isCharging) battery.chargingSource else if (ecoMode) "Zero-Drain Eco" else "Standard Power",
                color = ringColor,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
            Text(
                text = "${String.format(Locale.US, "%.1f", battery.temperatureC)}°C • ${battery.healthLabel}",
                color = Color.White.copy(alpha = 0.68f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun CalendarWidget(
    timeMillis: Long,
    notes: List<QuickNote>,
    size: WidgetSize,
    onAddNote: () -> Unit
) {
    val date = Date(timeMillis)
    val weekday = SimpleDateFormat("EEE", Locale.getDefault()).format(date).uppercase()
    val dayNum = SimpleDateFormat("d", Locale.getDefault()).format(date)
    val month = SimpleDateFormat("MMMM", Locale.getDefault()).format(date)
    val upcoming = notes.filter { !it.done }.take(if (size == WidgetSize.LARGE_4X4) 4 else 2)

    Row(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onAddNote)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = weekday,
                color = CrimsonRed,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = dayNum,
                color = Color.White,
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 36.sp)
            )
            Text(
                text = month,
                color = Color.White.copy(alpha = 0.68f),
                style = MaterialTheme.typography.labelSmall
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (upcoming.isEmpty()) {
                Text(
                    text = "No Pending Events",
                    color = Color.White.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Tap to add reminder",
                    color = CyanGlow,
                    style = MaterialTheme.typography.labelSmall
                )
            } else {
                upcoming.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SapphireBlue.copy(alpha = 0.22f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(16.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(SapphireBlue)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = item.text,
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityRingsWidget(
    settings: LauncherSettings,
    deviceSteps: Int,
    activityPermissionGranted: Boolean,
    onLogMove: () -> Unit,
    onLogWater: () -> Unit,
    onRequestStepsPermission: () -> Unit
) {
    val moveProgress = (settings.moveMinutes / 60f).coerceIn(0f, 1f)
    val waterProgress = (settings.waterGlasses / 8f).coerceIn(0f, 1f)
    val focusProgress = (settings.focusSessions / 5f).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = if (activityPermissionGranted) onLogMove else onRequestStepsPermission)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Canvas(modifier = Modifier.size(64.dp)) {
                val stroke = 6.dp.toPx()
                val rings = listOf(
                    Triple(0f, moveProgress, CrimsonRed),
                    Triple(9.dp.toPx(), focusProgress, EmeraldGreen),
                    Triple(18.dp.toPx(), waterProgress, CyanGlow)
                )
                rings.forEach { (inset, progress, color) ->
                    val topLeft = Offset(inset + stroke / 2f, inset + stroke / 2f)
                    val arcSize = Size(
                        (this.size.width - (inset + stroke / 2f) * 2).coerceAtLeast(10f),
                        (this.size.height - (inset + stroke / 2f) * 2).coerceAtLeast(10f)
                    )
                    drawArc(
                        color = color.copy(alpha = 0.2f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke)
                    )
                    drawArc(
                        color = color,
                        startAngle = -90f,
                        sweepAngle = progress * 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (activityPermissionGranted && deviceSteps > 0) "$deviceSteps stp" else "${settings.moveMinutes}m",
                    color = CrimsonRed,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "${settings.waterGlasses}/8",
                    color = CyanGlow,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onLogWater)
                )
            }
        }
        Text(
            text = if (activityPermissionGranted) "Tap +10m • ${settings.waterGlasses} cups" else "Tap to allow Step sensor",
            color = Color.White.copy(alpha = 0.72f),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
    }
}

@Composable
private fun PhotoMemoryWidget(
    photoUri: String?,
    onPickPhoto: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onPickPhoto)
    ) {
        if (photoUri != null) {
            AsyncImage(
                model = Uri.parse(photoUri),
                contentDescription = "Featured Memory Photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                        )
                    )
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = "Pick Photo",
                    tint = CyanGlow,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Pick Photo or Edit",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
        if (photoUri != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Tap to Edit",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun QuickNotesWidget(
    notes: List<QuickNote>,
    onToggleNote: (String) -> Unit,
    onAddNote: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Notes",
                color = AmberGold,
                style = MaterialTheme.typography.titleMedium
            )
            IconButton(
                onClick = onAddNote,
                modifier = Modifier.testTag("widget_add_note_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add Note",
                    tint = AmberGold,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        if (notes.isEmpty()) {
            Text(
                text = "No notes yet — tap + to create one",
                color = Color.White.copy(alpha = 0.62f),
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                notes.take(3).forEach { note ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleNote(note.id) }
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (note.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (note.done) "Completed" else "Pending",
                            tint = if (note.done) EmeraldGreen else Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = note.text,
                            color = Color.White.copy(alpha = if (note.done) 0.45f else 0.92f),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = if (note.done) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartControlsWidget(
    torchOn: Boolean,
    connectivity: ConnectivitySnapshot,
    onToggleTorch: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenCamera: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Quick Controls",
            color = Color.White.copy(alpha = 0.8f),
            style = MaterialTheme.typography.labelMedium
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            WidgetControlTile(
                icon = if (torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                label = "Torch",
                active = torchOn,
                accent = AmberGold,
                onClick = onToggleTorch,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            WidgetControlTile(
                icon = Icons.Rounded.Wifi,
                label = "Wi-Fi",
                active = connectivity.hasWifi,
                accent = SapphireBlue,
                onClick = onOpenWifi,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            WidgetControlTile(
                icon = Icons.Rounded.Bluetooth,
                label = "BT",
                active = connectivity.bluetoothEnabled,
                accent = CyanGlow,
                onClick = onOpenBluetooth,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            WidgetControlTile(
                icon = Icons.Rounded.CameraAlt,
                label = "Camera",
                active = false,
                accent = VioletIndigo,
                onClick = onOpenCamera,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun WidgetControlTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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
            .background(if (active) accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.1f))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) accent else Color.White,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.85f),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
    }
}
