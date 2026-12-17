package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.NavigationMode
import com.example.system.PermissionSummary
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.FrostedGlassDark
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.TitaniumSurface
import com.example.ui.theme.VioletIndigo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsAndNavigationSheet(
    navigationMode: NavigationMode,
    permissions: PermissionSummary,
    onDismiss: () -> Unit,
    onSelectNavigationMode: (NavigationMode) -> Unit,
    onRequestDefaultHome: () -> Unit,
    onRequestAccessibilityNav: () -> Unit,
    onRequestNotifications: () -> Unit,
    onRequestBluetooth: () -> Unit,
    onRequestLocation: () -> Unit,
    onRequestActivityRecognition: () -> Unit,
    onRequestWriteSettings: () -> Unit,
    onOpenAndroidGestureSettings: () -> Unit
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
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .testTag("permissions_nav_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("iPhone Navigation & Permissions", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("Granted only where needed • 0% background drain", style = MaterialTheme.typography.labelSmall, color = EmeraldGreen)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            // Navigation System Switcher
            Text("Navigation System", style = MaterialTheme.typography.titleMedium, color = CyanGlow)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NavigationMode.entries.forEach { mode ->
                    val active = navigationMode == mode
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (active) SapphireBlue else Color.White.copy(alpha = 0.08f))
                            .border(1.dp, if (active) CyanGlow else GlassBorderDark, RoundedCornerShape(16.dp))
                            .clickable { onSelectNavigationMode(mode) }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("nav_mode_${mode.name}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Gesture,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(mode.label, color = Color.White, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Text(
                text = "iPhone Gestures hides Android's bottom buttons inside Aero 18 and enables the bottom Home Indicator pill, left-edge swipe back, and App Switcher.",
                color = Color.White.copy(alpha = 0.68f),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(4.dp))
            Text("Essential System Access", style = MaterialTheme.typography.titleMedium, color = CyanGlow)

            PermissionActionRow(
                icon = Icons.Rounded.Home,
                title = "Default Home Launcher",
                subtitle = "Replace Android Home screen with Aero 18",
                granted = permissions.isDefaultHome,
                accent = SapphireBlue,
                onClick = onRequestDefaultHome
            )
            PermissionActionRow(
                icon = Icons.Rounded.AccessibilityNew,
                title = "System-Wide iPhone Nav Actions",
                subtitle = "Unlock System Recents, Shade & Lock Screen",
                granted = permissions.accessibilityNavEnabled,
                accent = CyanGlow,
                onClick = onRequestAccessibilityNav
            )
            PermissionActionRow(
                icon = Icons.Rounded.Gesture,
                title = "Android System Gesture Nav",
                subtitle = "Switch device bar from 3-buttons to Gestures",
                granted = false,
                actionLabel = "Open",
                accent = VioletIndigo,
                onClick = onOpenAndroidGestureSettings
            )
            PermissionActionRow(
                icon = Icons.Rounded.NotificationsActive,
                title = "Timer & Live Alerts",
                subtitle = "Notify when Dynamic Island timer ends",
                granted = permissions.notificationsGranted,
                accent = AmberGold,
                onClick = onRequestNotifications
            )
            PermissionActionRow(
                icon = Icons.Rounded.Bluetooth,
                title = "Bluetooth Status",
                subtitle = "Read live Bluetooth state in Control Center",
                granted = permissions.bluetoothConnectGranted,
                accent = CyanGlow,
                onClick = onRequestBluetooth
            )
            PermissionActionRow(
                icon = Icons.Rounded.LocationOn,
                title = "Coarse Weather Location",
                subtitle = "One-shot city name lookup (no GPS polling)",
                granted = permissions.coarseLocationGranted,
                accent = EmeraldGreen,
                onClick = onRequestLocation
            )
            PermissionActionRow(
                icon = Icons.Rounded.DirectionsWalk,
                title = "Activity Step Sensor",
                subtitle = "Read real steps for Activity Rings widget",
                granted = permissions.activityRecognitionGranted,
                accent = EmeraldGreen,
                onClick = onRequestActivityRecognition
            )
            PermissionActionRow(
                icon = Icons.Rounded.Brightness6,
                title = "System-Wide Brightness",
                subtitle = "Control device brightness from Control Center",
                granted = permissions.writeSettingsGranted,
                accent = AmberGold,
                onClick = onRequestWriteSettings
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PermissionActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    accent: Color,
    actionLabel: String = "Allow",
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .background(FrostedGlassDark)
            .border(
                1.dp,
                if (granted) EmeraldGreen.copy(alpha = 0.4f) else GlassBorderDark,
                RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(Modifier.width(8.dp))
        if (granted) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(EmeraldGreen.copy(alpha = 0.18f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Granted", tint = EmeraldGreen, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Granted", color = EmeraldGreen, style = MaterialTheme.typography.labelSmall)
            }
        } else {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(SapphireBlue)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(actionLabel, color = Color.White, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
