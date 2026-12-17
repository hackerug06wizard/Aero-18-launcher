package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.AppFolder
import com.example.model.IconStyleMode
import com.example.model.InstalledApp
import com.example.model.IphoneIconType
import com.example.model.LauncherSettings
import com.example.model.WallpaperPreset
import com.example.model.WidgetSize
import com.example.model.WidgetType
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.FrostedGlassDark
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.IconTintPresets
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.TitaniumSurface

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CustomizeLauncherSheet(
    settings: LauncherSettings,
    isDefaultLauncher: Boolean,
    onDismiss: () -> Unit,
    onSelectIconStyle: (IconStyleMode) -> Unit,
    onToggleUseIphoneIcons: () -> Unit,
    onSelectTintColor: (Long) -> Unit,
    onSelectWallpaper: (WallpaperPreset) -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onToggleEcoMode: () -> Unit,
    onToggleDynamicIslandAlwaysShow: () -> Unit,
    onToggleHaptics: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onOpenPermissionsAndNav: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TitaniumSurface,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Customize Aero 18", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            // Icon Style (iOS 18)
            Text("App Icon Style", style = MaterialTheme.typography.titleMedium, color = CyanGlow)
            SettingToggleRow(
                title = "iPhone App Icons",
                subtitle = "Use authentic iOS squircle icon pack",
                checked = settings.useIphoneIcons,
                accent = CyanGlow,
                onCheckedChange = onToggleUseIphoneIcons
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconStyleMode.entries.forEach { mode ->
                    val selected = settings.iconStyle == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) SapphireBlue else Color.White.copy(alpha = 0.08f))
                            .clickable { onSelectIconStyle(mode) }
                            .padding(vertical = 10.dp)
                            .testTag("icon_style_${mode.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            // Tint Color Swatches
            Text("Tinted Glass Hue", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.72f))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconTintPresets.forEach { hex ->
                    val selected = settings.tintColorHex == hex && settings.iconStyle == IconStyleMode.TINTED
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                shape = CircleShape
                            )
                            .clickable { onSelectTintColor(hex) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color.Black, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Wallpapers
            Text("Wallpaper Studio", style = MaterialTheme.typography.titleMedium, color = CyanGlow)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WallpaperPreset.entries.filter { it != WallpaperPreset.CUSTOM_PHOTO }.forEach { preset ->
                    val selected = settings.wallpaperPreset == preset
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) SapphireBlue else Color.White.copy(alpha = 0.08f))
                            .border(1.dp, if (selected) CyanGlow else GlassBorderDark, RoundedCornerShape(16.dp))
                            .clickable { onSelectWallpaper(preset) }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(preset.label, color = Color.White, style = MaterialTheme.typography.labelMedium)
                    }
                }
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (settings.wallpaperPreset == WallpaperPreset.CUSTOM_PHOTO) SapphireBlue
                            else Color.White.copy(alpha = 0.08f)
                        )
                        .border(1.dp, GlassBorderDark, RoundedCornerShape(16.dp))
                        .clickable(onClick = onPickCustomWallpaper)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pick Photo", color = Color.White, style = MaterialTheme.typography.labelMedium)
                }
            }

            // Battery & Island Preferences
            SettingToggleRow(
                title = "Zero-Drain Eco Battery Engine",
                subtitle = "Pure OLED optimization & reduced motion",
                checked = settings.ecoBatteryMode,
                accent = EmeraldGreen,
                onCheckedChange = onToggleEcoMode
            )
            SettingToggleRow(
                title = "Always Show Dynamic Island",
                subtitle = "Keep compact pill visible when idle",
                checked = settings.dynamicIslandAlwaysShow,
                accent = CyanGlow,
                onCheckedChange = onToggleDynamicIslandAlwaysShow
            )
            SettingToggleRow(
                title = "Haptic Touch Feedback",
                subtitle = "Subtle vibration on long-press & island tap",
                checked = settings.hapticsEnabled,
                accent = SapphireBlue,
                onCheckedChange = onToggleHaptics
            )

            OutlinedButton(
                onClick = {
                    onDismiss()
                    onOpenPermissionsAndNav()
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("iPhone Navigation & Permissions Hub", color = CyanGlow)
            }

            Button(
                onClick = onSetDefaultLauncher,
                colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Text(
                    text = if (isDefaultLauncher) "Aero 18 is Default Home" else "Set Aero 18 as Default Home Launcher",
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(FrostedGlassDark)
            .border(1.dp, GlassBorderDark, RoundedCornerShape(18.dp))
            .clickable(onClick = onCheckedChange)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, color = accent.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall)
        }
        Switch(checked = checked, onCheckedChange = { onCheckedChange() })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetGallerySheet(
    targetPageIndex: Int,
    onDismiss: () -> Unit,
    onAddWidget: (WidgetType, WidgetSize, Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedSize by remember { mutableStateOf(WidgetSize.MEDIUM_4X2) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = TitaniumSurface,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Widget Gallery", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WidgetSize.entries.forEach { size ->
                    val active = selectedSize == size
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) SapphireBlue else Color.White.copy(alpha = 0.08f))
                            .clickable { selectedSize = size }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(size.label, color = Color.White, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier.height(380.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(WidgetType.entries) { type ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(FrostedGlassDark)
                            .border(1.dp, GlassBorderDark, RoundedCornerShape(20.dp))
                            .clickable {
                                onAddWidget(type, selectedSize, targetPageIndex)
                                onDismiss()
                            }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Widgets, contentDescription = null, tint = CyanGlow)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(type.displayName, color = Color.White, style = MaterialTheme.typography.titleMedium)
                                Text(type.description, color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Icon(Icons.Rounded.Add, contentDescription = "Add ${type.displayName}", tint = CyanGlow)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun FolderDetailDialog(
    folder: AppFolder,
    appMap: Map<String, InstalledApp>,
    settings: LauncherSettings,
    customIconOverrides: Map<String, IphoneIconType> = emptyMap(),
    getIcon: (String) -> ImageBitmap?,
    onDismiss: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onRemoveFromFolder: (String) -> Unit,
    onChangeIconClick: ((InstalledApp) -> Unit)? = null
) {
    val apps = folder.appPackages.mapNotNull { appMap[it] }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = TitaniumSurface.copy(alpha = 0.96f),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GlassBorderDark, RoundedCornerShape(30.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(folder.name, color = Color.White, style = MaterialTheme.typography.headlineMedium)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Folder", tint = Color.White)
                    }
                }
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.height(260.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(apps, key = { it.packageName }) { app ->
                        AppIconItem(
                            app = app,
                            iconBitmap = getIcon(app.packageName),
                            settings = settings,
                            customIconOverrides = customIconOverrides,
                            isEditMode = false,
                            showLabel = true,
                            onLaunch = {
                                onDismiss()
                                onLaunchApp(app)
                            },
                            onEnterEditMode = {},
                            onRemoveFromHome = { onRemoveFromFolder(app.packageName) },
                            onToggleDockPin = {},
                            onOpenAppInfo = {},
                            onChangeIconClick = onChangeIconClick?.let { cb ->
                                {
                                    onDismiss()
                                    cb(app)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddNoteDialog(
    onDismiss: () -> Unit,
    onAdd: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Quick Note") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Remind me to…") },
                singleLine = true
            )
        },
        confirmButton = {
            Button(onClick = {
                onAdd(text)
                onDismiss()
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AppIconPickerDialog(
    app: InstalledApp,
    settings: LauncherSettings,
    currentOverride: IphoneIconType?,
    onDismiss: () -> Unit,
    onSelectIcon: (IphoneIconType?) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = TitaniumSurface.copy(alpha = 0.98f),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GlassBorderDark, RoundedCornerShape(28.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Change Icon", color = Color.White, style = MaterialTheme.typography.titleLarge)
                        Text(app.label, color = CyanGlow, style = MaterialTheme.typography.labelSmall)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.height(320.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(IphoneIconType.entries) { iconType ->
                        val selected = currentOverride == iconType
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) SapphireBlue.copy(alpha = 0.25f)
                                    else Color.White.copy(alpha = 0.05f)
                                )
                                .clickable {
                                    onSelectIcon(iconType)
                                    onDismiss()
                                }
                                .padding(6.dp)
                        ) {
                            if (iconType == IphoneIconType.ORIGINAL_ANDROID) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Orig", color = Color.White, style = MaterialTheme.typography.labelSmall)
                                }
                            } else {
                                IphoneSquircleIcon(
                                    type = iconType,
                                    iconStyle = settings.iconStyle,
                                    tintHex = settings.tintColorHex,
                                    size = 48.dp,
                                    modifier = Modifier.clip(RoundedCornerShape(12.dp))
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = iconType.label,
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherEditorDialog(
    initialCity: String,
    onDismiss: () -> Unit,
    onUseCurrentLocation: () -> Unit,
    onFetchCityWeather: (String) -> Unit
) {
    var city by remember { mutableStateOf(initialCity) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Live Weather Forecast") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("Enter City Name") },
                    singleLine = true
                )
                OutlinedButton(
                    onClick = {
                        onUseCurrentLocation()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Use Current Location (Coarse)")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onFetchCityWeather(city)
                onDismiss()
            }) { Text("Fetch Live") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
