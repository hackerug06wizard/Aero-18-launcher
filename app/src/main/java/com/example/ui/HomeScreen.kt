package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppFolder
import com.example.model.DynamicIslandActivity
import com.example.model.InstalledApp
import com.example.model.IphoneIconType
import com.example.model.LauncherSettings
import com.example.model.NavigationMode
import com.example.model.WallpaperPreset
import com.example.system.AeroNavigationService
import com.example.system.PermissionAndDeviceHelper
import com.example.system.rememberBatteryTelemetry
import com.example.system.rememberConnectivitySnapshot
import com.example.system.rememberDeviceStepsCount
import com.example.system.rememberSystemClockMillis
import com.example.system.rememberTorchState
import com.example.ui.camera.IphoneCameraScreen
import com.example.ui.components.AddNoteDialog
import com.example.ui.components.AppIconItem
import com.example.ui.components.AppIconPickerDialog
import com.example.ui.components.AppLibraryPage
import com.example.ui.components.AppSwitcherOverlay
import com.example.ui.components.ControlCenterSheet
import com.example.ui.components.CustomizeLauncherSheet
import com.example.ui.components.DynamicIslandBar
import com.example.ui.components.FolderDetailDialog
import com.example.ui.components.FolderIconItem
import com.example.ui.components.IphoneHomeIndicatorBar
import com.example.ui.components.LauncherWidgetCard
import com.example.ui.components.LockScreenOverlay
import com.example.ui.components.PermissionsAndNavigationSheet
import com.example.ui.components.SpotlightSearchOverlay
import com.example.ui.components.TodayViewPage
import com.example.ui.components.WeatherEditorDialog
import com.example.ui.components.WidgetGallerySheet
import com.example.ui.components.resolveIphoneIconType
import com.example.ui.editor.IphoneMediaEditorScreen
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.FrostedGlassDark
import com.example.ui.theme.GlassBorderDark
import com.example.ui.theme.PureOledBlack
import com.example.ui.theme.SapphireBlue
import com.example.viewmodel.LauncherViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun Aero18HomeScreen(viewModel: LauncherViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val battery by rememberBatteryTelemetry()
    val connectivity by rememberConnectivitySnapshot()
    val timeMillis by rememberSystemClockMillis()
    val deviceSteps by rememberDeviceStepsCount(uiState.permissions.activityRecognitionGranted)
    val (torchOn, setTorch) = rememberTorchState()

    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()

    var showControlCenter by remember { mutableStateOf(false) }
    var showSpotlight by remember { mutableStateOf(false) }
    var showLockScreen by remember { mutableStateOf(false) }
    var showAppSwitcher by remember { mutableStateOf(false) }
    var showCustomizeSheet by remember { mutableStateOf(false) }
    var showPermissionsSheet by remember { mutableStateOf(false) }
    var showWidgetGallery by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showWeatherDialog by remember { mutableStateOf(false) }
    var showCamera by remember { mutableStateOf(false) }
    var editorState by remember { mutableStateOf<Triple<Uri, Boolean, String>?>(null) }
    var lastCapturedUri by remember { mutableStateOf<Uri?>(null) }
    var appForIconPicker by remember { mutableStateOf<InstalledApp?>(null) }
    var activeFolder by remember { mutableStateOf<AppFolder?>(null) }

    // Switch system bar appearance when NavigationMode changes
    LaunchedEffect(uiState.settings.navigationMode, activity) {
        PermissionAndDeviceHelper.applyIphoneSystemNavigationBars(
            activity = activity,
            useIphoneGestures = uiState.settings.navigationMode == NavigationMode.IPHONE_GESTURES
        )
    }

    // --- Contextual Runtime Permission Launchers ---
    val notificationsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshDefaultLauncherStatus()
        viewModel.showIslandBanner(if (granted) "Timer Alerts On" else "Alerts Disabled")
    }

    val bluetoothPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshDefaultLauncherStatus()
        viewModel.showIslandBanner(if (granted) "Bluetooth Access On" else "Bluetooth Denied")
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshDefaultLauncherStatus()
        if (granted) {
            viewModel.syncWeatherWithCoarseLocation()
        } else {
            viewModel.showIslandBanner("Location Denied")
        }
    }

    val activityPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshDefaultLauncherStatus()
        viewModel.showIslandBanner(if (granted) "Step Sensor On" else "Step Sensor Off")
    }

    val requestNotificationsIfNeeded: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !uiState.permissions.notificationsGranted
        ) {
            notificationsPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val requestBluetoothIfNeeded: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !uiState.permissions.bluetoothConnectGranted
        ) {
            bluetoothPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
        }
    }

    val requestLocationAndSyncWeather: () -> Unit = {
        if (uiState.permissions.coarseLocationGranted) {
            viewModel.syncWeatherWithCoarseLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    val requestStepsIfNeeded: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            !uiState.permissions.activityRecognitionGranted
        ) {
            activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
        }
    }

    // Zero-permission Photo Picker for Wallpaper and Memory Widget
    val wallpaperPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.setCustomWallpaperUri(uri.toString())
        }
    }

    val widgetPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.setWidgetPhotoUri(uri.toString())
        }
    }

    val mediaEditPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri).orEmpty()
            editorState = Triple(uri, mime.startsWith("video"), "Original")
        }
    }

    val openCameraAction: () -> Unit = {
        showLockScreen = false
        showControlCenter = false
        showSpotlight = false
        showCamera = true
    }

    val launchAppOrIphoneFeature: (InstalledApp) -> Unit = { app ->
        val resolved = resolveIphoneIconType(
            app = app,
            customOverrides = uiState.customAppIcons,
            useIphoneIcons = uiState.settings.useIphoneIcons
        )
        val isCameraApp = resolved == IphoneIconType.CAMERA ||
            app.packageName.contains("camera", ignoreCase = true) ||
            app.label.equals("Camera", ignoreCase = true)
        if (isCameraApp) {
            openCameraAction()
        } else {
            viewModel.launchApp(app)
        }
    }

    val toggleTorchAction: () -> Unit = {
        val ok = setTorch(!torchOn)
        if (!ok) {
            viewModel.showIslandBanner("Flash unavailable on device")
        } else {
            viewModel.showIslandBanner(if (!torchOn) "Flashlight On" else "Flashlight Off")
        }
    }

    // Pager: 0 = Today View, 1..homePageCount = Home Pages, last = App Library
    val homePageCount = uiState.homeAppPages.size.coerceAtLeast(1)
    val totalPages = 1 + homePageCount + 1
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { totalPages })

    BackHandler(enabled = uiState.isEditMode || pagerState.currentPage != 1) {
        if (uiState.isEditMode) {
            viewModel.setEditMode(false)
        } else {
            scope.launch { pagerState.animateScrollToPage(1) }
        }
    }

    val currentHomePageIndex = (pagerState.currentPage - 1).coerceIn(0, homePageCount - 1)
    val isOnTodayPage = pagerState.currentPage == 0
    val isOnAppLibrary = pagerState.currentPage == totalPages - 1
    val useIphoneNav = uiState.settings.navigationMode == NavigationMode.IPHONE_GESTURES

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureOledBlack)
            .pointerInput(Unit) {
                var dragSum = 0f
                var startX = 0f
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        dragSum = 0f
                        startX = offset.x
                    },
                    onVerticalDrag = { _, dragAmount ->
                        dragSum += dragAmount
                        if (dragSum > 110f && !showSpotlight && !showControlCenter && !showLockScreen && !showAppSwitcher && !showCamera && editorState == null) {
                            dragSum = 0f
                            // Top-right swipe down opens Control Center (authentic iPhone gesture); elsewhere opens Spotlight!
                            if (startX > size.width * 0.62f) {
                                showControlCenter = true
                            } else {
                                showSpotlight = true
                            }
                        }
                    }
                )
            }
    ) {
        // Wallpaper Layer
        WallpaperBackdrop(settings = uiState.settings)

        // Foreground Launcher Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .then(if (!useIphoneNav) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Status Bar + Dynamic Island Row
            TopIslandHeader(
                timeMillis = timeMillis,
                batteryLevel = battery.levelPercent,
                isCharging = battery.isCharging,
                hasWifi = connectivity.hasWifi,
                uiState = uiState,
                battery = battery,
                torchOn = torchOn,
                onToggleIslandExpand = viewModel::toggleDynamicIslandExpanded,
                onSelectIslandMode = viewModel::selectIslandMode,
                onMediaPlayPause = viewModel::dispatchMediaPlayPause,
                onMediaNext = viewModel::dispatchMediaNext,
                onMediaPrevious = viewModel::dispatchMediaPrevious,
                onTimerToggle = {
                    requestNotificationsIfNeeded()
                    viewModel.toggleTimerRunning()
                },
                onTimerReset = viewModel::resetTimer,
                onTimerPreset = { secs ->
                    requestNotificationsIfNeeded()
                    viewModel.setTimerPreset(secs)
                },
                onToggleTorch = toggleTorchAction,
                onCycleFocus = viewModel::cycleFocusMode,
                onToggleEco = viewModel::toggleEcoBatteryMode,
                onOpenControlCenter = { showControlCenter = true }
            )

            // Edit Mode Toolbar
            AnimatedVisibility(visible = uiState.isEditMode) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EditPillButton(
                            icon = Icons.Rounded.Add,
                            label = "Widget",
                            onClick = { showWidgetGallery = true },
                            testTag = "edit_add_widget_btn"
                        )
                        EditPillButton(
                            icon = Icons.Rounded.Tune,
                            label = "Style",
                            onClick = { showCustomizeSheet = true },
                            testTag = "edit_customize_btn"
                        )
                        EditPillButton(
                            icon = Icons.Rounded.Gesture,
                            label = "Nav",
                            onClick = { showPermissionsSheet = true },
                            testTag = "edit_nav_permissions_btn"
                        )
                    }
                    EditPillButton(
                        icon = Icons.Rounded.Check,
                        label = "Done",
                        accent = SapphireBlue,
                        onClick = { viewModel.setEditMode(false) },
                        testTag = "edit_done_btn"
                    )
                }
            }

            // Main Horizontal Pager (Today View | Home Pages | App Library)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = CyanGlow,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        when {
                            page == 0 -> {
                                val todayWidgets = remember(uiState.widgets) {
                                    uiState.widgets.filter { it.pageIndex == -1 }
                                }
                                TodayViewPage(
                                    widgets = todayWidgets,
                                    settings = uiState.settings,
                                    battery = battery,
                                    connectivity = connectivity,
                                    timeMillis = timeMillis,
                                    notes = uiState.notes,
                                    deviceSteps = deviceSteps,
                                    activityPermissionGranted = uiState.permissions.activityRecognitionGranted,
                                    torchOn = torchOn,
                                    isEditMode = uiState.isEditMode,
                                    onOpenSearch = { showSpotlight = true },
                                    onOpenAddWidget = { showWidgetGallery = true },
                                    onOpenCustomize = { showCustomizeSheet = true },
                                    onToggleEcoMode = viewModel::toggleEcoBatteryMode,
                                    onRemoveWidget = viewModel::removeWidget,
                                    onCycleWidgetSize = viewModel::cycleWidgetSize,
                                    onOpenWeatherEditor = { showWeatherDialog = true },
                                    onOpenNoteDialog = { showAddNoteDialog = true },
                                    onToggleNote = viewModel::toggleNoteDone,
                                    onPickWidgetPhoto = {
                                        val existingUri = uiState.settings.widgetPhotoUri
                                        if (existingUri != null) {
                                            editorState = Triple(Uri.parse(existingUri), false, "Original")
                                        } else {
                                            widgetPhotoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                    },
                                    onLogMove = viewModel::logMoveMinutes,
                                    onLogWater = viewModel::logWaterGlass,
                                    onRequestStepsPermission = requestStepsIfNeeded,
                                    onToggleTorch = toggleTorchAction,
                                    onOpenSystemAction = viewModel.appRepository::openSystemAction,
                                    onOpenCamera = openCameraAction,
                                    onOpenBatteryIsland = {
                                        viewModel.selectIslandMode(DynamicIslandActivity.BATTERY)
                                    }
                                )
                            }

                            page in 1..homePageCount -> {
                                val homeIdx = page - 1
                                val pageApps = remember(uiState.homeAppPages, uiState.appMap, homeIdx) {
                                    uiState.homeAppPages.getOrElse(homeIdx) { emptyList() }
                                        .mapNotNull { uiState.appMap[it] }
                                }
                                val pageWidgets = remember(uiState.widgets, homeIdx) {
                                    uiState.widgets.filter { it.pageIndex == homeIdx }
                                }
                                val pageFolders = remember(uiState.folders, homeIdx) {
                                    uiState.folders.filter { it.pageIndex == homeIdx }
                                }

                                HomeGridPage(
                                    homePageIndex = homeIdx,
                                    widgets = pageWidgets,
                                    folders = pageFolders,
                                    apps = pageApps,
                                    appMap = uiState.appMap,
                                    settings = uiState.settings,
                                    customIconOverrides = uiState.customAppIcons,
                                    battery = battery,
                                    connectivity = connectivity,
                                    timeMillis = timeMillis,
                                    notes = uiState.notes,
                                    deviceSteps = deviceSteps,
                                    activityPermissionGranted = uiState.permissions.activityRecognitionGranted,
                                    torchOn = torchOn,
                                    isEditMode = uiState.isEditMode,
                                    getIcon = viewModel::getAppIcon,
                                    onTapEmptySpace = {
                                        if (uiState.isEditMode) viewModel.setEditMode(false)
                                    },
                                    onLongPressEmptySpace = {
                                        viewModel.setEditMode(!uiState.isEditMode)
                                    },
                                    onLaunchApp = launchAppOrIphoneFeature,
                                    onEnterEditMode = { viewModel.setEditMode(true) },
                                    onRemoveApp = { pkg -> viewModel.removeAppFromPage(pkg, homeIdx) },
                                    onToggleDockPin = viewModel::toggleDockPin,
                                    onOpenAppInfo = viewModel.appRepository::openAppInfo,
                                    onChangeIconClick = { app -> appForIconPicker = app },
                                    onAddToFolder = { pkg ->
                                        viewModel.createOrAddFolder("Favorites", homeIdx, pkg)
                                        viewModel.removeAppFromPage(pkg, homeIdx)
                                    },
                                    onOpenFolder = { folder -> activeFolder = folder },
                                    onRemoveWidget = viewModel::removeWidget,
                                    onCycleWidgetSize = viewModel::cycleWidgetSize,
                                    onOpenWeatherEditor = { showWeatherDialog = true },
                                    onOpenNoteDialog = { showAddNoteDialog = true },
                                    onToggleNote = viewModel::toggleNoteDone,
                                    onPickWidgetPhoto = {
                                        val existingUri = uiState.settings.widgetPhotoUri
                                        if (existingUri != null) {
                                            editorState = Triple(Uri.parse(existingUri), false, "Original")
                                        } else {
                                            widgetPhotoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                    },
                                    onLogMove = viewModel::logMoveMinutes,
                                    onLogWater = viewModel::logWaterGlass,
                                    onRequestStepsPermission = requestStepsIfNeeded,
                                    onToggleTorch = toggleTorchAction,
                                    onOpenSystemAction = viewModel.appRepository::openSystemAction,
                                    onOpenCamera = openCameraAction,
                                    onOpenBatteryIsland = {
                                        viewModel.selectIslandMode(DynamicIslandActivity.BATTERY)
                                    }
                                )
                            }

                            else -> {
                                AppLibraryPage(
                                    categorizedApps = uiState.categorizedApps,
                                    allApps = uiState.installedApps,
                                    settings = uiState.settings,
                                    customIconOverrides = uiState.customAppIcons,
                                    getIcon = viewModel::getAppIcon,
                                    onLaunchApp = launchAppOrIphoneFeature,
                                    onAddAppToHome = { pkg ->
                                        viewModel.addAppToPage(pkg, 0)
                                    },
                                    onChangeIconClick = { app -> appForIconPicker = app }
                                )
                            }
                        }
                    }
                }
            }

            // Page Dots + Search Pill (shown on Home Pages)
            if (!isOnAppLibrary && !isOnTodayPage) {
                PageIndicatorAndSearchPill(
                    totalPages = totalPages,
                    currentPage = pagerState.currentPage,
                    onSelectPage = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
                    onOpenSearch = { showSpotlight = true },
                    onOpenPermissionsHub = { showPermissionsSheet = true },
                    showSetupBadge = !uiState.isDefaultLauncher || !uiState.permissions.accessibilityNavEnabled
                )
            }

            if (!isOnAppLibrary) {
                GlassDockBar(
                    dockApps = uiState.dockPackages.mapNotNull { uiState.appMap[it] },
                    settings = uiState.settings,
                    customIconOverrides = uiState.customAppIcons,
                    isEditMode = uiState.isEditMode,
                    getIcon = viewModel::getAppIcon,
                    onLaunchApp = launchAppOrIphoneFeature,
                    onEnterEditMode = { viewModel.setEditMode(true) },
                    onToggleDockPin = viewModel::toggleDockPin,
                    onOpenAppInfo = viewModel.appRepository::openAppInfo,
                    onChangeIconClick = { app -> appForIconPicker = app },
                    onOpenAppLibrary = {
                        scope.launch { pagerState.animateScrollToPage(totalPages - 1) }
                    }
                )
            }

            // iPhone Bottom Home Indicator Gesture Bar (replaces Android nav bar inside launcher!)
            if (useIphoneNav) {
                IphoneHomeIndicatorBar(
                    hapticsEnabled = uiState.settings.hapticsEnabled,
                    onSwipeUp = {
                        if (pagerState.currentPage != 1) {
                            scope.launch { pagerState.animateScrollToPage(1) }
                        } else {
                            showAppSwitcher = true
                        }
                    },
                    onSwipeLeft = {
                        val next = (pagerState.currentPage + 1).coerceAtMost(totalPages - 1)
                        scope.launch { pagerState.animateScrollToPage(next) }
                    },
                    onSwipeRight = {
                        val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                        scope.launch { pagerState.animateScrollToPage(prev) }
                    },
                    onTapPill = {
                        showAppSwitcher = true
                    },
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }

        // Control Center Overlay (with iPhone left-edge swipe back!)
        AnimatedVisibility(
            visible = showControlCenter,
            enter = slideInVertically { -it / 3 } + fadeIn(),
            exit = slideOutVertically { -it / 3 } + fadeOut()
        ) {
            EdgeSwipeBackContainer(
                enabled = useIphoneNav,
                onSwipeBack = { showControlCenter = false }
            ) {
                ControlCenterSheet(
                    settings = uiState.settings,
                    battery = battery,
                    connectivity = connectivity,
                    islandState = uiState.dynamicIsland,
                    torchOn = torchOn,
                    isDefaultLauncher = uiState.isDefaultLauncher,
                    permissions = uiState.permissions,
                    onDismiss = { showControlCenter = false },
                    onToggleTorch = toggleTorchAction,
                    onCycleFocus = viewModel::cycleFocusMode,
                    onToggleEco = viewModel::toggleEcoBatteryMode,
                    onMediaPlayPause = viewModel::dispatchMediaPlayPause,
                    onMediaNext = viewModel::dispatchMediaNext,
                    onMediaPrevious = viewModel::dispatchMediaPrevious,
                    onOpenTimerIsland = {
                        requestNotificationsIfNeeded()
                        viewModel.selectIslandMode(DynamicIslandActivity.TIMER)
                    },
                    onOpenLockScreen = {
                        showControlCenter = false
                        showLockScreen = true
                    },
                    onOpenCustomize = { showCustomizeSheet = true },
                    onOpenCamera = openCameraAction,
                    onOpenSystemAction = viewModel.appRepository::openSystemAction,
                    onRequestBluetoothPermission = requestBluetoothIfNeeded,
                    onRequestWriteSettings = { PermissionAndDeviceHelper.openWriteSettingsScreen(context) },
                    onOpenPermissionsAndNav = { showPermissionsSheet = true },
                    onSetDefaultLauncher = viewModel.appRepository::openHomeLauncherPicker
                )
            }
        }

        // Spotlight Search Overlay
        AnimatedVisibility(
            visible = showSpotlight,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            EdgeSwipeBackContainer(
                enabled = useIphoneNav,
                onSwipeBack = {
                    showSpotlight = false
                    viewModel.updateSearchQuery("")
                }
            ) {
                SpotlightSearchOverlay(
                    query = uiState.searchQuery,
                    mathResult = uiState.mathResult,
                    allApps = uiState.installedApps,
                    settings = uiState.settings,
                    customIconOverrides = uiState.customAppIcons,
                    getIcon = viewModel::getAppIcon,
                    onQueryChange = viewModel::updateSearchQuery,
                    onLaunchApp = launchAppOrIphoneFeature,
                    onToggleTorch = toggleTorchAction,
                    onOpenCamera = openCameraAction,
                    onOpenMediaEditor = {
                        mediaEditPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                        )
                    },
                    onOpenCustomize = { showCustomizeSheet = true },
                    onDismiss = {
                        showSpotlight = false
                        viewModel.updateSearchQuery("")
                    }
                )
            }
        }

        // iOS 18 App Switcher Overlay
        AnimatedVisibility(
            visible = showAppSwitcher,
            enter = slideInVertically { it / 4 } + fadeIn(),
            exit = slideOutVertically { it / 4 } + fadeOut()
        ) {
            AppSwitcherOverlay(
                recentApps = uiState.recentApps,
                accessibilityNavEnabled = uiState.permissions.accessibilityNavEnabled,
                hapticsEnabled = uiState.settings.hapticsEnabled,
                getIcon = viewModel::getAppIcon,
                onLaunchApp = launchAppOrIphoneFeature,
                onDismissAppCard = viewModel::dismissRecentApp,
                onClearAll = viewModel::clearAllRecents,
                onTriggerSystemRecents = {
                    if (!AeroNavigationService.performRecents()) {
                        showAppSwitcher = false
                        showPermissionsSheet = true
                        viewModel.showIslandBanner("Enable iPhone System Nav")
                    }
                },
                onTriggerSystemLock = {
                    if (!AeroNavigationService.performLockScreen()) {
                        showAppSwitcher = false
                        showLockScreen = true
                    }
                },
                onOpenPermissionsHub = {
                    showAppSwitcher = false
                    showPermissionsSheet = true
                },
                onDismiss = { showAppSwitcher = false }
            )
        }

        // Lock Screen Overlay
        AnimatedVisibility(
            visible = showLockScreen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            LockScreenOverlay(
                timeMillis = timeMillis,
                battery = battery,
                settings = uiState.settings,
                torchOn = torchOn,
                onToggleTorch = toggleTorchAction,
                onOpenCamera = openCameraAction,
                onUnlock = { showLockScreen = false }
            )
        }

        // iPhone Pro Camera Screen
        AnimatedVisibility(
            visible = showCamera,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            IphoneCameraScreen(
                lastCapturedUri = lastCapturedUri,
                onClose = { showCamera = false },
                onMediaCaptured = { uri, isVideo, defaultFilter ->
                    lastCapturedUri = uri
                    showCamera = false
                    editorState = Triple(uri, isVideo, defaultFilter)
                },
                onOpenGalleryPicker = { uri, isVideo ->
                    showCamera = false
                    editorState = Triple(uri, isVideo, "Original")
                }
            )
        }

        // iPhone Photo & Video Editor Screen (opens right after capture or gallery selection!)
        AnimatedVisibility(
            visible = editorState != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            editorState?.let { (mediaUri, isVideo, filterName) ->
                IphoneMediaEditorScreen(
                    mediaUri = mediaUri,
                    isVideo = isVideo,
                    initialFilterName = filterName,
                    onCancel = { editorState = null },
                    onSavedSuccess = { savedUri, message ->
                        lastCapturedUri = savedUri
                        if (!isVideo) {
                            viewModel.setWidgetPhotoUri(savedUri.toString())
                        }
                        editorState = null
                        viewModel.showIslandBanner(message)
                    }
                )
            }
        }
    }

    // Modal Sheets & Dialogs
    if (showCustomizeSheet) {
        CustomizeLauncherSheet(
            settings = uiState.settings,
            isDefaultLauncher = uiState.isDefaultLauncher,
            onDismiss = { showCustomizeSheet = false },
            onSelectIconStyle = viewModel::updateIconStyle,
            onToggleUseIphoneIcons = viewModel::toggleUseIphoneIcons,
            onSelectTintColor = viewModel::updateTintColor,
            onSelectWallpaper = viewModel::updateWallpaperPreset,
            onPickCustomWallpaper = {
                wallpaperPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onToggleEcoMode = viewModel::toggleEcoBatteryMode,
            onToggleDynamicIslandAlwaysShow = viewModel::toggleDynamicIslandAlwaysShow,
            onToggleHaptics = viewModel::toggleHaptics,
            onSetDefaultLauncher = viewModel.appRepository::openHomeLauncherPicker,
            onOpenPermissionsAndNav = { showPermissionsSheet = true }
        )
    }

    if (showPermissionsSheet) {
        PermissionsAndNavigationSheet(
            navigationMode = uiState.settings.navigationMode,
            permissions = uiState.permissions,
            onDismiss = { showPermissionsSheet = false },
            onSelectNavigationMode = viewModel::setNavigationMode,
            onRequestDefaultHome = viewModel.appRepository::openHomeLauncherPicker,
            onRequestAccessibilityNav = { AeroNavigationService.openAccessibilitySettings(context) },
            onRequestNotifications = requestNotificationsIfNeeded,
            onRequestBluetooth = requestBluetoothIfNeeded,
            onRequestLocation = requestLocationAndSyncWeather,
            onRequestActivityRecognition = requestStepsIfNeeded,
            onRequestWriteSettings = { PermissionAndDeviceHelper.openWriteSettingsScreen(context) },
            onOpenAndroidGestureSettings = { PermissionAndDeviceHelper.openSystemNavigationSettings(context) }
        )
    }

    if (showWidgetGallery) {
        WidgetGallerySheet(
            targetPageIndex = if (isOnTodayPage) -1 else currentHomePageIndex,
            onDismiss = { showWidgetGallery = false },
            onAddWidget = viewModel::addWidget
        )
    }

    activeFolder?.let { folder ->
        val freshFolder = uiState.folders.firstOrNull { it.id == folder.id }
        if (freshFolder == null) {
            activeFolder = null
        } else {
            FolderDetailDialog(
                folder = freshFolder,
                appMap = uiState.appMap,
                settings = uiState.settings,
                customIconOverrides = uiState.customAppIcons,
                getIcon = viewModel::getAppIcon,
                onDismiss = { activeFolder = null },
                onLaunchApp = launchAppOrIphoneFeature,
                onRemoveFromFolder = { pkg -> viewModel.removeAppFromFolder(freshFolder.id, pkg) },
                onChangeIconClick = { app -> appForIconPicker = app }
            )
        }
    }

    appForIconPicker?.let { targetApp ->
        AppIconPickerDialog(
            app = targetApp,
            settings = uiState.settings,
            currentOverride = uiState.customAppIcons[targetApp.packageName],
            onDismiss = { appForIconPicker = null },
            onSelectIcon = { iconType ->
                viewModel.setCustomAppIcon(targetApp.packageName, iconType)
            }
        )
    }

    if (showAddNoteDialog) {
        AddNoteDialog(
            onDismiss = { showAddNoteDialog = false },
            onAdd = viewModel::addQuickNote
        )
    }

    if (showWeatherDialog) {
        WeatherEditorDialog(
            initialCity = uiState.settings.weatherCity,
            onDismiss = { showWeatherDialog = false },
            onUseCurrentLocation = requestLocationAndSyncWeather,
            onFetchCityWeather = viewModel::fetchWeatherForCity
        )
    }
}

@Composable
private fun EdgeSwipeBackContainer(
    enabled: Boolean,
    onSwipeBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                var startedAtLeftEdge = false
                var totalDx = 0f
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        startedAtLeftEdge = offset.x < 48.dp.toPx()
                        totalDx = 0f
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        if (startedAtLeftEdge) {
                            totalDx += dragAmount
                            if (totalDx > 72.dp.toPx()) {
                                startedAtLeftEdge = false
                                onSwipeBack()
                            }
                        }
                    }
                )
            }
    ) {
        content()
    }
}

@Composable
private fun WallpaperBackdrop(settings: LauncherSettings) {
    Box(modifier = Modifier.fillMaxSize()) {
        when (settings.wallpaperPreset) {
            WallpaperPreset.OLED_BLACK -> {
                Box(modifier = Modifier.fillMaxSize().background(PureOledBlack))
            }
            WallpaperPreset.CUSTOM_PHOTO -> {
                if (settings.customWallpaperUri != null) {
                    AsyncImage(
                        model = Uri.parse(settings.customWallpaperUri),
                        contentDescription = "Custom Wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_titanium),
                        contentDescription = "Titanium Wallpaper",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            WallpaperPreset.AURORA -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_aurora),
                    contentDescription = "Aurora Wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperPreset.SUNSET -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_sunset),
                    contentDescription = "Sunset Wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            WallpaperPreset.TITANIUM -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_titanium),
                    contentDescription = "Titanium Wallpaper",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Subtle scrim for crisp icon/widget contrast & OLED energy efficiency
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = if (settings.ecoBatteryMode) 0.42f else 0.24f),
                            Color.Black.copy(alpha = if (settings.ecoBatteryMode) 0.28f else 0.12f),
                            Color.Black.copy(alpha = if (settings.ecoBatteryMode) 0.48f else 0.30f)
                        )
                    )
                )
        )
    }
}

@Composable
private fun TopIslandHeader(
    timeMillis: Long,
    batteryLevel: Int,
    isCharging: Boolean,
    hasWifi: Boolean,
    uiState: com.example.viewmodel.LauncherUiState,
    battery: com.example.model.BatteryTelemetry,
    torchOn: Boolean,
    onToggleIslandExpand: () -> Unit,
    onSelectIslandMode: (DynamicIslandActivity) -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaPrevious: () -> Unit,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit,
    onTimerPreset: (Int) -> Unit,
    onToggleTorch: () -> Unit,
    onCycleFocus: () -> Unit,
    onToggleEco: () -> Unit,
    onOpenControlCenter: () -> Unit
) {
    val timeText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timeMillis))

    Box(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        if (!uiState.dynamicIsland.expanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = timeText,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    modifier = Modifier.padding(start = 4.dp)
                )

                // Control Center Quick Trigger in top-right status cluster
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenControlCenter)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("control_center_trigger"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SignalCellularAlt,
                        contentDescription = "Signal",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    if (hasWifi) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = "Wi-Fi",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.BatteryChargingFull,
                        contentDescription = "Control Center",
                        tint = if (isCharging) EmeraldGreen else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "$batteryLevel%",
                        color = if (isCharging) EmeraldGreen else Color.White,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum")
                    )
                }
            }
        }

        // Dynamic Island centered on top
        DynamicIslandBar(
            islandState = uiState.dynamicIsland,
            battery = battery,
            torchOn = torchOn,
            focusModeName = uiState.settings.focusModeName,
            ecoBatteryMode = uiState.settings.ecoBatteryMode,
            alwaysVisible = uiState.settings.dynamicIslandAlwaysShow,
            hapticsEnabled = uiState.settings.hapticsEnabled,
            onToggleExpand = onToggleIslandExpand,
            onSelectMode = onSelectIslandMode,
            onMediaPlayPause = onMediaPlayPause,
            onMediaNext = onMediaNext,
            onMediaPrevious = onMediaPrevious,
            onTimerToggle = onTimerToggle,
            onTimerReset = onTimerReset,
            onTimerPreset = onTimerPreset,
            onToggleTorch = onToggleTorch,
            onCycleFocus = onCycleFocus,
            onToggleEco = onToggleEco,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 4.dp)
        )
    }
}

@Composable
private fun HomeGridPage(
    homePageIndex: Int,
    widgets: List<com.example.model.WidgetItem>,
    folders: List<AppFolder>,
    apps: List<InstalledApp>,
    appMap: Map<String, InstalledApp>,
    settings: LauncherSettings,
    customIconOverrides: Map<String, IphoneIconType>,
    battery: com.example.model.BatteryTelemetry,
    connectivity: com.example.model.ConnectivitySnapshot,
    timeMillis: Long,
    notes: List<com.example.model.QuickNote>,
    deviceSteps: Int,
    activityPermissionGranted: Boolean,
    torchOn: Boolean,
    isEditMode: Boolean,
    getIcon: (String) -> androidx.compose.ui.graphics.ImageBitmap?,
    onTapEmptySpace: () -> Unit,
    onLongPressEmptySpace: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onEnterEditMode: () -> Unit,
    onRemoveApp: (String) -> Unit,
    onToggleDockPin: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onChangeIconClick: (InstalledApp) -> Unit,
    onAddToFolder: (String) -> Unit,
    onOpenFolder: (AppFolder) -> Unit,
    onRemoveWidget: (String) -> Unit,
    onCycleWidgetSize: (String) -> Unit,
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
    onOpenBatteryIsland: () -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(isEditMode) {
                detectTapGestures(
                    onTap = { onTapEmptySpace() },
                    onLongPress = { onLongPressEmptySpace() }
                )
            }
            .testTag("home_page_$homePageIndex"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(
            items = widgets,
            key = { it.id },
            span = { widget -> GridItemSpan(widget.size.columnSpan) }
        ) { widget ->
            LauncherWidgetCard(
                widget = widget,
                settings = settings,
                battery = battery,
                connectivity = connectivity,
                timeMillis = timeMillis,
                notes = notes,
                deviceSteps = deviceSteps,
                activityPermissionGranted = activityPermissionGranted,
                torchOn = torchOn,
                isEditMode = isEditMode,
                onRemove = { onRemoveWidget(widget.id) },
                onCycleSize = { onCycleWidgetSize(widget.id) },
                onOpenWeatherEditor = onOpenWeatherEditor,
                onOpenNoteDialog = onOpenNoteDialog,
                onToggleNote = onToggleNote,
                onPickWidgetPhoto = onPickWidgetPhoto,
                onLogMove = onLogMove,
                onLogWater = onLogWater,
                onRequestStepsPermission = onRequestStepsPermission,
                onToggleTorch = onToggleTorch,
                onOpenSystemAction = onOpenSystemAction,
                onOpenCamera = onOpenCamera,
                onOpenBatteryIsland = onOpenBatteryIsland
            )
        }

        items(
            items = folders,
            key = { it.id }
        ) { folder ->
            FolderIconItem(
                folder = folder,
                appMap = appMap,
                getIcon = getIcon,
                settings = settings,
                customIconOverrides = customIconOverrides,
                onClick = { onOpenFolder(folder) }
            )
        }

        items(
            items = apps,
            key = { "${homePageIndex}_${it.packageName}" }
        ) { app ->
            AppIconItem(
                app = app,
                iconBitmap = getIcon(app.packageName),
                settings = settings,
                customIconOverrides = customIconOverrides,
                isEditMode = isEditMode,
                showLabel = true,
                onLaunch = { onLaunchApp(app) },
                onEnterEditMode = onEnterEditMode,
                onRemoveFromHome = { onRemoveApp(app.packageName) },
                onToggleDockPin = { onToggleDockPin(app.packageName) },
                onOpenAppInfo = { onOpenAppInfo(app.packageName) },
                onChangeIconClick = { onChangeIconClick(app) },
                onAddToFolder = { onAddToFolder(app.packageName) }
            )
        }
    }
}

@Composable
private fun PageIndicatorAndSearchPill(
    totalPages: Int,
    currentPage: Int,
    onSelectPage: (Int) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenPermissionsHub: () -> Unit,
    showSetupBadge: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(bottom = 6.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until totalPages) {
                val active = i == currentPage
                Box(
                    modifier = Modifier
                        .size(if (active) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (active) Color.White else Color.White.copy(alpha = 0.35f))
                        .clickable { onSelectPage(i) }
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(20.dp))
                    .background(FrostedGlassDark)
                    .border(1.dp, GlassBorderDark, RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenSearch)
                    .padding(horizontal = 16.dp, vertical = 7.dp)
                    .testTag("home_search_pill"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Spotlight Search",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Search",
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.labelMedium
                )
            }

            if (showSetupBadge) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(20.dp))
                        .background(SapphireBlue.copy(alpha = 0.28f))
                        .border(1.dp, CyanGlow.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenPermissionsHub)
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("home_nav_permissions_pill"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Gesture,
                        contentDescription = "Navigation & Permissions Setup",
                        tint = CyanGlow,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Nav & Perms",
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassDockBar(
    dockApps: List<InstalledApp>,
    settings: LauncherSettings,
    customIconOverrides: Map<String, IphoneIconType>,
    isEditMode: Boolean,
    getIcon: (String) -> androidx.compose.ui.graphics.ImageBitmap?,
    onLaunchApp: (InstalledApp) -> Unit,
    onEnterEditMode: () -> Unit,
    onToggleDockPin: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onChangeIconClick: (InstalledApp) -> Unit,
    onOpenAppLibrary: () -> Unit
) {
    Row(
        modifier = Modifier
            .widthIn(max = 580.dp)
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(FrostedGlassDark)
            .border(1.dp, GlassBorderDark, RoundedCornerShape(30.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("glass_dock"),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        dockApps.forEach { app ->
            AppIconItem(
                app = app,
                iconBitmap = getIcon(app.packageName),
                settings = settings,
                customIconOverrides = customIconOverrides,
                isEditMode = isEditMode,
                showLabel = false,
                isInDock = true,
                onLaunch = { onLaunchApp(app) },
                onEnterEditMode = onEnterEditMode,
                onToggleDockPin = { onToggleDockPin(app.packageName) },
                onOpenAppInfo = { onOpenAppInfo(app.packageName) },
                onChangeIconClick = { onChangeIconClick(app) }
            )
        }

        // Quick App Library button inside Dock for instant discovery
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenAppLibrary)
                .padding(4.dp)
                .testTag("dock_app_library_btn")
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.GridView,
                    contentDescription = "Open App Library",
                    tint = CyanGlow,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
private fun EditPillButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color = Color.White.copy(alpha = 0.16f),
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .background(accent)
            .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(label, color = Color.White, style = MaterialTheme.typography.labelMedium)
    }
}
