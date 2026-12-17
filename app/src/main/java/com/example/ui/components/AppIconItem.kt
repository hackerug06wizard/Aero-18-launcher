package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppFolder
import com.example.model.IconStyleMode
import com.example.model.InstalledApp
import com.example.model.IphoneIconType
import com.example.model.LauncherSettings
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.FrostedGlassDark
import com.example.ui.theme.GlassBorderDark

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconItem(
    app: InstalledApp,
    iconBitmap: ImageBitmap?,
    settings: LauncherSettings,
    customIconOverrides: Map<String, IphoneIconType> = emptyMap(),
    isEditMode: Boolean,
    showLabel: Boolean,
    isInDock: Boolean = false,
    onLaunch: () -> Unit,
    onEnterEditMode: () -> Unit,
    onRemoveFromHome: (() -> Unit)? = null,
    onToggleDockPin: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onChangeIconClick: (() -> Unit)? = null,
    onAddToFolder: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var showMenu by remember { mutableStateOf(false) }

    val iconSize = if (settings.iconStyle == IconStyleMode.LARGE_NO_LABELS && !isInDock) 64.dp else 56.dp
    val cornerRadius = if (settings.iconStyle == IconStyleMode.LARGE_NO_LABELS) 18.dp else 15.dp

    val jiggleAngle = if (isEditMode && !settings.ecoBatteryMode) {
        val transition = rememberInfiniteTransition(label = "jiggle")
        val angle by transition.animateFloat(
            initialValue = -1.6f,
            targetValue = 1.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 150),
                repeatMode = RepeatMode.Reverse
            ),
            label = "jiggle_deg"
        )
        angle
    } else 0f

    val containerBg = when (settings.iconStyle) {
        IconStyleMode.LIGHT -> Color(0xFFF6F8FC)
        IconStyleMode.DARK, IconStyleMode.LARGE_NO_LABELS -> Color(0xFF171B26)
        IconStyleMode.TINTED -> Color(0xFF12151E)
    }

    val tintFilter = if (settings.iconStyle == IconStyleMode.TINTED) {
        ColorFilter.tint(Color(settings.tintColorHex), BlendMode.SrcAtop)
    } else null

    val resolvedIphoneIcon = resolveIphoneIconType(
        app = app,
        customOverrides = customIconOverrides,
        useIphoneIcons = settings.useIphoneIcons
    )

    Box(
        modifier = modifier
            .graphicsLayer { rotationZ = jiggleAngle }
            .minimumInteractiveComponentSize()
            .testTag("app_icon_${app.packageName}"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .combinedClickable(
                    onClick = {
                        if (isEditMode) {
                            showMenu = true
                        } else {
                            onLaunch()
                        }
                    },
                    onLongClick = {
                        if (settings.hapticsEnabled) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                        if (!isEditMode) {
                            onEnterEditMode()
                        }
                        showMenu = true
                    }
                )
                .padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(containerBg)
                    .border(
                        width = 0.8.dp,
                        color = if (settings.iconStyle == IconStyleMode.TINTED) {
                            Color(settings.tintColorHex).copy(alpha = 0.45f)
                        } else {
                            Color.White.copy(alpha = 0.16f)
                        },
                        shape = RoundedCornerShape(cornerRadius)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (resolvedIphoneIcon != null) {
                    IphoneSquircleIcon(
                        type = resolvedIphoneIcon,
                        iconStyle = settings.iconStyle,
                        tintHex = settings.tintColorHex,
                        size = iconSize
                    )
                } else if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap,
                        contentDescription = app.label,
                        contentScale = ContentScale.Crop,
                        colorFilter = tintFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (settings.iconStyle == IconStyleMode.TINTED) 6.dp else 0.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = app.label,
                        tint = if (settings.iconStyle == IconStyleMode.TINTED) Color(settings.tintColorHex) else Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            if (showLabel && settings.iconStyle != IconStyleMode.LARGE_NO_LABELS) {
                Spacer(Modifier.height(5.dp))
                Text(
                    text = app.label,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(68.dp)
                )
            }
        }

        if (isEditMode && onRemoveFromHome != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onRemoveFromHome),
                contentAlignment = Alignment.TopStart
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(CrimsonRed)
                        .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Remove ${app.label}",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {
            DropdownMenuItem(
                text = { Text("Open ${app.label}") },
                onClick = {
                    showMenu = false
                    onLaunch()
                }
            )
            if (onChangeIconClick != null) {
                DropdownMenuItem(
                    text = { Text("Change iPhone Icon") },
                    onClick = {
                        showMenu = false
                        onChangeIconClick()
                    }
                )
            }
            DropdownMenuItem(
                text = { Text(if (isInDock) "Unpin from Dock" else "Pin to Dock") },
                onClick = {
                    showMenu = false
                    onToggleDockPin()
                }
            )
            if (onAddToFolder != null) {
                DropdownMenuItem(
                    text = { Text("Add to Folder") },
                    onClick = {
                        showMenu = false
                        onAddToFolder()
                    }
                )
            }
            if (onRemoveFromHome != null) {
                DropdownMenuItem(
                    text = { Text("Remove from Home") },
                    onClick = {
                        showMenu = false
                        onRemoveFromHome()
                    }
                )
            }
            DropdownMenuItem(
                text = { Text("App Info") },
                onClick = {
                    showMenu = false
                    onOpenAppInfo()
                }
            )
        }
    }
}

@Composable
fun FolderIconItem(
    folder: AppFolder,
    appMap: Map<String, InstalledApp>,
    getIcon: (String) -> ImageBitmap?,
    settings: LauncherSettings,
    customIconOverrides: Map<String, IphoneIconType> = emptyMap(),
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconSize = if (settings.iconStyle == IconStyleMode.LARGE_NO_LABELS) 64.dp else 56.dp
    val previewApps = folder.appPackages.mapNotNull { appMap[it] }.take(4)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .testTag("folder_${folder.id}")
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(RoundedCornerShape(16.dp))
                .background(FrostedGlassDark)
                .border(1.dp, GlassBorderDark, RoundedCornerShape(16.dp))
                .padding(6.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (row in 0..1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (col in 0..1) {
                            val idx = row * 2 + col
                            val app = previewApps.getOrNull(idx)
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                            ) {
                                if (app != null) {
                                    val iphoneIcon = resolveIphoneIconType(app, customIconOverrides, settings.useIphoneIcons)
                                    if (iphoneIcon != null) {
                                        IphoneSquircleIcon(
                                            type = iphoneIcon,
                                            iconStyle = settings.iconStyle,
                                            tintHex = settings.tintColorHex,
                                            size = 20.dp
                                        )
                                    } else {
                                        val bmp = getIcon(app.packageName)
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp,
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (settings.iconStyle != IconStyleMode.LARGE_NO_LABELS) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = folder.name,
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(68.dp)
            )
        }
    }
}
