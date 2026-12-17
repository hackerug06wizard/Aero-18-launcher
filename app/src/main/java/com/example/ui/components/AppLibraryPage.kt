package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.AppCategory
import com.example.model.InstalledApp
import com.example.model.IphoneIconType
import com.example.model.LauncherSettings
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.FrostedGlassDark
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.TitaniumSurface

@Composable
fun AppLibraryPage(
    categorizedApps: Map<AppCategory, List<InstalledApp>>,
    allApps: List<InstalledApp>,
    settings: LauncherSettings,
    customIconOverrides: Map<String, IphoneIconType> = emptyMap(),
    getIcon: (String) -> ImageBitmap?,
    onLaunchApp: (InstalledApp) -> Unit,
    onAddAppToHome: (String) -> Unit,
    onChangeIconClick: ((InstalledApp) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var listMode by remember { mutableStateOf(false) }
    var expandedCategory by remember { mutableStateOf<Pair<AppCategory, List<InstalledApp>>?>(null) }

    val filteredApps = remember(query, allApps) {
        if (query.isBlank()) allApps
        else allApps.filter { it.label.contains(query, ignoreCase = true) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 10.dp)
            .testTag("app_library_page")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("App Library", color = Color.White.copy(alpha = 0.6f)) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.7f))
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear Search", tint = Color.White)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = FrostedGlassDark,
                    unfocusedContainerColor = FrostedGlassDark,
                    focusedBorderColor = CyanGlow.copy(alpha = 0.5f),
                    unfocusedBorderColor = GlassBorderDark,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("app_library_search_input")
            )

            IconButton(
                onClick = { listMode = !listMode },
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(FrostedGlassDark)
                    .border(1.dp, GlassBorderDark, RoundedCornerShape(16.dp))
                    .testTag("app_library_view_toggle")
            ) {
                Icon(
                    imageVector = if (listMode) Icons.Rounded.GridView else Icons.Rounded.ViewList,
                    contentDescription = if (listMode) "Switch to Categories" else "Switch to A-Z List",
                    tint = Color.White
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        if (listMode || query.isNotBlank()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .background(FrostedGlassDark)
                            .border(1.dp, GlassBorderDark, RoundedCornerShape(18.dp))
                            .clickable { onLaunchApp(app) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            val iphoneIcon = resolveIphoneIconType(app, customIconOverrides, settings.useIphoneIcons)
                            val bmp = getIcon(app.packageName)
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF171B26)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (iphoneIcon != null) {
                                    IphoneSquircleIcon(
                                        type = iphoneIcon,
                                        iconStyle = settings.iconStyle,
                                        tintHex = settings.tintColorHex,
                                        size = 42.dp
                                    )
                                } else if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = app.label,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(Icons.Rounded.Apps, contentDescription = null, tint = Color.White)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = app.label,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = app.category.title,
                                    color = Color.White.copy(alpha = 0.55f),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                        Text(
                            text = "+ Home",
                            color = CyanGlow,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onAddAppToHome(app.packageName) }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        } else {
            val categoryEntries = categorizedApps.entries.toList()
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(categoryEntries, key = { it.key.name }) { (category, apps) ->
                    CategoryFolderCard(
                        category = category,
                        apps = apps,
                        settings = settings,
                        customIconOverrides = customIconOverrides,
                        getIcon = getIcon,
                        onLaunchApp = onLaunchApp,
                        onExpandCategory = { expandedCategory = category to apps }
                    )
                }
            }
        }
    }

    expandedCategory?.let { (category, apps) ->
        Dialog(onDismissRequest = { expandedCategory = null }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = TitaniumSurface.copy(alpha = 0.96f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, GlassBorderDark, RoundedCornerShape(28.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = category.title,
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge
                        )
                        IconButton(onClick = { expandedCategory = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.height(300.dp),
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
                                    expandedCategory = null
                                    onLaunchApp(app)
                                },
                                onEnterEditMode = {},
                                onToggleDockPin = {},
                                onOpenAppInfo = {},
                                onChangeIconClick = onChangeIconClick?.let { cb ->
                                    {
                                        expandedCategory = null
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
}

@Composable
private fun CategoryFolderCard(
    category: AppCategory,
    apps: List<InstalledApp>,
    settings: LauncherSettings,
    customIconOverrides: Map<String, IphoneIconType>,
    getIcon: (String) -> ImageBitmap?,
    onLaunchApp: (InstalledApp) -> Unit,
    onExpandCategory: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(156.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(FrostedGlassDark)
                .border(1.dp, GlassBorderDark, RoundedCornerShape(26.dp))
                .clickable(onClick = onExpandCategory)
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                for (row in 0..1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (col in 0..1) {
                            val idx = row * 2 + col
                            if (idx == 3 && apps.size > 4) {
                                // 4th quadrant shows mini-cluster badge
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(SapphireBlue.copy(alpha = 0.22f))
                                        .clickable(onClick = onExpandCategory),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "+${apps.size - 3}",
                                        color = CyanGlow,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            } else {
                                val app = apps.getOrNull(idx)
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (app != null) Color(0xFF171B26)
                                            else Color.Transparent
                                        )
                                        .then(
                                            if (app != null) Modifier.clickable { onLaunchApp(app) }
                                            else Modifier
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (app != null) {
                                        val iphoneIcon = resolveIphoneIconType(
                                            app = app,
                                            customOverrides = customIconOverrides,
                                            useIphoneIcons = settings.useIphoneIcons
                                        )
                                        if (iphoneIcon != null) {
                                            IphoneSquircleIcon(
                                                type = iphoneIcon,
                                                iconStyle = settings.iconStyle,
                                                tintHex = settings.tintColorHex,
                                                size = 56.dp
                                            )
                                        } else {
                                            val bmp = getIcon(app.packageName)
                                            if (bmp != null) {
                                                Image(
                                                    bitmap = bmp,
                                                    contentDescription = app.label,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.Apps,
                                                    contentDescription = app.label,
                                                    tint = Color.White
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
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = category.title,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
