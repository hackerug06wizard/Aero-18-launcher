package com.example.ui.camera

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.PureOledBlack
import com.example.ui.theme.SapphireBlue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

enum class IphoneCameraMode(val label: String) {
    VIDEO("VIDEO"),
    PHOTO("PHOTO"),
    PORTRAIT("PORTRAIT"),
    PANO("PANO")
}

enum class IphoneFlashMode(val label: String) {
    AUTO("AUTO"),
    ON("ON"),
    OFF("OFF")
}

enum class CameraPhotoStyle(val label: String, val filterName: String) {
    STANDARD("Standard", "Original"),
    VIVID("Vivid", "Vivid"),
    WARM("Warm", "Vivid Warm"),
    COOL("Cool", "Vivid Cool"),
    MONO("Mono", "Mono")
}

enum class CameraAspectRatio(val label: String, val ratio: Float) {
    FOUR_THREE("4:3", 3f / 4f),
    SIXTEEN_NINE("16:9", 9f / 16f),
    SQUARE("1:1", 1f)
}

@Composable
fun IphoneCameraScreen(
    lastCapturedUri: Uri?,
    onClose: () -> Unit,
    onMediaCaptured: (uri: Uri, isVideo: Boolean, defaultFilter: String) -> Unit,
    onOpenGalleryPicker: (Uri, Boolean) -> Unit
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasCameraPermission = result[Manifest.permission.CAMERA] == true || hasCameraPermission
        hasAudioPermission = result[Manifest.permission.RECORD_AUDIO] == true || hasAudioPermission
    }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri).orEmpty()
            onOpenGalleryPicker(uri, mime.startsWith("video"))
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            cameraPermissionLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            )
        }
    }

    var mode by remember { mutableStateOf(IphoneCameraMode.PHOTO) }
    var flashMode by remember { mutableStateOf(IphoneFlashMode.AUTO) }
    var photoStyle by remember { mutableStateOf(CameraPhotoStyle.STANDARD) }
    var aspectRatio by remember { mutableStateOf(CameraAspectRatio.FOUR_THREE) }
    var showGrid by remember { mutableStateOf(true) }
    var timerSeconds by remember { mutableIntStateOf(0) }
    var countdownRemaining by remember { mutableIntStateOf(0) }
    var useFrontCamera by remember { mutableStateOf(false) }

    var zoomRatio by remember { mutableFloatStateOf(1f) }
    var minZoom by remember { mutableFloatStateOf(1f) }
    var maxZoom by remember { mutableFloatStateOf(5f) }
    var exposureFraction by remember { mutableFloatStateOf(0.5f) }
    var focusPoint by remember { mutableStateOf<Offset?>(null) }

    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }

    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Recording duration counter (only active while recording!)
    LaunchedEffect(isRecording) {
        if (!isRecording) {
            recordingSeconds = 0
            return@LaunchedEffect
        }
        while (isRecording) {
            delay(1000L)
            recordingSeconds += 1
        }
    }

    // Clear focus ring after 1.6s
    LaunchedEffect(focusPoint) {
        if (focusPoint != null) {
            delay(1600L)
            focusPoint = null
        }
    }

    // Bind CameraX whenever lens or mode changes
    DisposableEffect(hasCameraPermission, useFrontCamera, mode, previewViewRef) {
        if (!hasCameraPermission || previewViewRef == null) {
            return@DisposableEffect onDispose {}
        }
        val executor = ContextCompat.getMainExecutor(context)
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            runCatching {
                val provider = cameraProviderFuture.get()
                val selector = if (useFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                val preview = Preview.Builder().build().apply {
                    surfaceProvider = previewViewRef?.surfaceProvider
                }
                val imgCap = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()
                val recorder = Recorder.Builder()
                    .setQualitySelector(QualitySelector.from(Quality.HD))
                    .build()
                val vidCap = VideoCapture.withOutput(recorder)

                provider.unbindAll()
                val camera = if (mode == IphoneCameraMode.VIDEO) {
                    provider.bindToLifecycle(lifecycleOwner, selector, preview, vidCap)
                } else {
                    provider.bindToLifecycle(lifecycleOwner, selector, preview, imgCap)
                }
                boundCamera = camera
                imageCapture = imgCap
                videoCapture = vidCap
                val zoomState = camera.cameraInfo.zoomState.value
                minZoom = zoomState?.minZoomRatio ?: 1f
                maxZoom = (zoomState?.maxZoomRatio ?: 5f).coerceAtMost(8f)
                zoomRatio = zoomState?.zoomRatio ?: 1f
                errorMessage = null
            }.onFailure { err ->
                errorMessage = err.localizedMessage ?: "Camera unavailable"
            }
        }
        cameraProviderFuture.addListener(listener, executor)
        onDispose {
            runCatching { activeRecording?.stop() }
        }
    }

    // Apply flash & torch
    LaunchedEffect(flashMode, mode, boundCamera, imageCapture) {
        imageCapture?.flashMode = when (flashMode) {
            IphoneFlashMode.AUTO -> ImageCapture.FLASH_MODE_AUTO
            IphoneFlashMode.ON -> ImageCapture.FLASH_MODE_ON
            IphoneFlashMode.OFF -> ImageCapture.FLASH_MODE_OFF
        }
        if (mode == IphoneCameraMode.VIDEO) {
            runCatching {
                boundCamera?.cameraControl?.enableTorch(flashMode == IphoneFlashMode.ON)
            }
        } else {
            runCatching { boundCamera?.cameraControl?.enableTorch(false) }
        }
    }

    fun takePhotoNow() {
        val cap = imageCapture ?: return
        val name = "AERO18_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Aero18")
            }
        }
        val outputOptions = ImageCapture.OutputFileOptions.Builder(
            context.contentResolver,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        ).build()

        cap.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    val savedUri = outputFileResults.savedUri
                    if (savedUri != null) {
                        onMediaCaptured(savedUri, false, photoStyle.filterName)
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    errorMessage = exception.localizedMessage ?: "Failed to save photo"
                }
            }
        )
    }

    @SuppressLint("MissingPermission")
    fun toggleVideoRecording() {
        val vidCap = videoCapture ?: return
        if (isRecording) {
            activeRecording?.stop()
            activeRecording = null
            isRecording = false
            return
        }
        val name = "AERO18_VID_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.mp4"
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, name)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/Aero18")
            }
        }
        val mediaStoreOptions = MediaStoreOutputOptions.Builder(
            context.contentResolver,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        ).setContentValues(values).build()

        var pending = vidCap.output.prepareRecording(context, mediaStoreOptions)
        if (hasAudioPermission) {
            pending = pending.withAudioEnabled()
        }
        isRecording = true
        activeRecording = pending.start(ContextCompat.getMainExecutor(context)) { event ->
            if (event is VideoRecordEvent.Finalize) {
                isRecording = false
                activeRecording = null
                if (!event.hasError()) {
                    onMediaCaptured(event.outputResults.outputUri, true, photoStyle.filterName)
                } else {
                    errorMessage = "Video error (${event.error})"
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureOledBlack)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("iphone_camera_screen")
    ) {
        if (!hasCameraPermission) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    tint = AmberGold,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Camera Permission Needed",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Grant Camera & Microphone access to capture photos and videos with iPhone Camera features.",
                    color = Color.White.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {
                        cameraPermissionLauncher.launch(
                            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SapphireBlue)
                ) {
                    Text("Allow Camera & Mic")
                }
                Spacer(Modifier.height(10.dp))
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close Camera", tint = Color.White)
                }
            }
            return@Box
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top iPhone Camera Controls Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = {
                    val entries = IphoneFlashMode.entries
                    flashMode = entries[(entries.indexOf(flashMode) + 1) % entries.size]
                }) {
                    Icon(
                        imageVector = when (flashMode) {
                            IphoneFlashMode.AUTO -> Icons.Rounded.FlashAuto
                            IphoneFlashMode.ON -> Icons.Rounded.FlashOn
                            IphoneFlashMode.OFF -> Icons.Rounded.FlashOff
                        },
                        contentDescription = "Flash ${flashMode.label}",
                        tint = if (flashMode == IphoneFlashMode.ON) AmberGold else Color.White
                    )
                }

                // Dynamic Island Recording / Style Pill
                if (isRecording) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(CrimsonRed)
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = String.format(Locale.US, "%02d:%02d", recordingSeconds / 60, recordingSeconds % 60),
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum")
                        )
                    }
                } else {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TopCameraChip(
                            label = aspectRatio.label,
                            active = aspectRatio != CameraAspectRatio.FOUR_THREE,
                            onClick = {
                                val next = (CameraAspectRatio.entries.indexOf(aspectRatio) + 1) % CameraAspectRatio.entries.size
                                aspectRatio = CameraAspectRatio.entries[next]
                            }
                        )
                        TopCameraChip(
                            label = if (timerSeconds == 0) "Timer" else "${timerSeconds}s",
                            active = timerSeconds > 0,
                            onClick = {
                                timerSeconds = when (timerSeconds) {
                                    0 -> 3
                                    3 -> 10
                                    else -> 0
                                }
                            }
                        )
                        TopCameraChip(
                            label = photoStyle.label,
                            active = photoStyle != CameraPhotoStyle.STANDARD,
                            onClick = {
                                val next = (CameraPhotoStyle.entries.indexOf(photoStyle) + 1) % CameraPhotoStyle.entries.size
                                photoStyle = CameraPhotoStyle.entries[next]
                            }
                        )
                    }
                }

                Row {
                    IconButton(onClick = { showGrid = !showGrid }) {
                        Icon(
                            imageVector = Icons.Rounded.GridOn,
                            contentDescription = "Toggle Grid",
                            tint = if (showGrid) AmberGold else Color.White.copy(alpha = 0.7f)
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("camera_close_btn")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close Camera", tint = Color.White)
                    }
                }
            }

            // Viewfinder
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(aspectRatio.ratio)
                        .clip(RoundedCornerShape(16.dp))
                        .pointerInput(boundCamera) {
                            detectTransformGestures { _, _, zoom, _ ->
                                val cam = boundCamera ?: return@detectTransformGestures
                                val nextZoom = (zoomRatio * zoom).coerceIn(minZoom, maxZoom)
                                zoomRatio = nextZoom
                                cam.cameraControl.setZoomRatio(nextZoom)
                            }
                        }
                ) {
                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                layoutParams = ViewGroup.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                                setOnTouchListener { view, event ->
                                    if (event.action == MotionEvent.ACTION_UP) {
                                        val factory = meteringPointFactory
                                        val point = factory.createPoint(event.x, event.y)
                                        val action = FocusMeteringAction.Builder(point)
                                            .setAutoCancelDuration(3, TimeUnit.SECONDS)
                                            .build()
                                        boundCamera?.cameraControl?.startFocusAndMetering(action)
                                        focusPoint = Offset(event.x, event.y)
                                        view.performClick()
                                    }
                                    true
                                }
                                previewViewRef = this
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Photographic Style subtle tint preview
                    val styleOverlay = when (photoStyle) {
                        CameraPhotoStyle.STANDARD -> Color.Transparent
                        CameraPhotoStyle.VIVID -> Color(0x1400A8FF)
                        CameraPhotoStyle.WARM -> Color(0x1EFF9F0A)
                        CameraPhotoStyle.COOL -> Color(0x1E5AC8FA)
                        CameraPhotoStyle.MONO -> Color(0x4D101216)
                    }
                    if (styleOverlay != Color.Transparent) {
                        Box(modifier = Modifier.fillMaxSize().background(styleOverlay))
                    }

                    // 3x3 Rule of Thirds Grid
                    if (showGrid) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val colW = size.width / 3f
                            val rowH = size.height / 3f
                            val lineColor = Color.White.copy(alpha = 0.28f)
                            drawLine(lineColor, Offset(colW, 0f), Offset(colW, size.height), 1.dp.toPx())
                            drawLine(lineColor, Offset(colW * 2, 0f), Offset(colW * 2, size.height), 1.dp.toPx())
                            drawLine(lineColor, Offset(0f, rowH), Offset(size.width, rowH), 1.dp.toPx())
                            drawLine(lineColor, Offset(0f, rowH * 2), Offset(size.width, rowH * 2), 1.dp.toPx())
                        }
                    }

                    // Mode Guidance Badges (Portrait Depth / Panorama Horizon)
                    if (mode == IphoneCameraMode.PORTRAIT) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 12.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = AmberGold, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("f/1.8 Portrait Depth", color = AmberGold, style = MaterialTheme.typography.labelSmall)
                        }
                    } else if (mode == IphoneCameraMode.PANO) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .fillMaxWidth()
                                .height(46.dp)
                                .background(Color.Black.copy(alpha = 0.4f))
                                .border(1.dp, AmberGold.copy(alpha = 0.6f))
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Keep arrow centered while panning →", color = AmberGold, style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    // Tap-to-Focus yellow iPhone square + Exposure slider
                    focusPoint?.let { pt ->
                        Row(
                            modifier = Modifier.offset {
                                IntOffset((pt.x - 36.dp.toPx()).roundToInt(), (pt.y - 36.dp.toPx()).roundToInt())
                            },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .border(1.5.dp, AmberGold)
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Rounded.WbSunny, contentDescription = "Exposure", tint = AmberGold, modifier = Modifier.size(16.dp))
                        }
                    }

                    // Optical Zoom Pills (0.5x, 1x, 2x, 5x)
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(0.5f to ".5", 1f to "1x", 2f to "2x", 5f to "5x").forEach { (target, label) ->
                            val clamped = target.coerceIn(minZoom, maxZoom)
                            val active = kotlin.math.abs(zoomRatio - clamped) < 0.25f
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (active) Color.White.copy(alpha = 0.24f) else Color.Transparent)
                                    .clickable {
                                        zoomRatio = clamped
                                        boundCamera?.cameraControl?.setZoomRatio(clamped)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) AmberGold else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Timer Countdown Overlay
                    androidx.compose.animation.AnimatedVisibility(
                        visible = countdownRemaining > 0,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Text(
                            text = "$countdownRemaining",
                            color = Color.White,
                            fontSize = 72.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Exposure Quick Bar when focus is active or error banner
            if (errorMessage != null) {
                Text(
                    text = errorMessage ?: "",
                    color = CrimsonRed,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 4.dp)
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 36.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.WbSunny, contentDescription = "Exposure", tint = AmberGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Slider(
                        value = exposureFraction,
                        onValueChange = { frac ->
                            exposureFraction = frac
                            val state = boundCamera?.cameraInfo?.exposureState
                            if (state != null && state.isExposureCompensationSupported) {
                                val range = state.exposureCompensationRange
                                val idx = (range.lower + frac * (range.upper - range.lower)).roundToInt()
                                boundCamera?.cameraControl?.setExposureCompensationIndex(idx)
                            }
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = AmberGold,
                            activeTrackColor = AmberGold,
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.weight(1f).height(26.dp)
                    )
                }
            }

            // Mode Switcher Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IphoneCameraMode.entries.forEach { m ->
                    val selected = mode == m
                    Text(
                        text = m.label,
                        color = if (selected) AmberGold else Color.White.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            letterSpacing = 0.8.sp
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(enabled = !isRecording) { mode = m }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }

            // Bottom Shutter Row (Thumbnail | Shutter | Flip)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Last Photo / Gallery Picker
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                        .clickable {
                            if (lastCapturedUri != null) {
                                val mime = context.contentResolver.getType(lastCapturedUri).orEmpty()
                                onOpenGalleryPicker(lastCapturedUri, mime.startsWith("video"))
                            } else {
                                mediaPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            }
                        }
                        .testTag("camera_gallery_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    if (lastCapturedUri != null) {
                        AsyncImage(
                            model = lastCapturedUri,
                            contentDescription = "Edit Last Capture",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = "Pick Photo or Video",
                            tint = Color.White
                        )
                    }
                }

                // iPhone Shutter Button
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(CircleShape)
                        .border(4.dp, Color.White, CircleShape)
                        .clickable {
                            if (mode == IphoneCameraMode.VIDEO) {
                                toggleVideoRecording()
                            } else if (timerSeconds > 0 && countdownRemaining == 0) {
                                scope.launch {
                                    for (s in timerSeconds downTo 1) {
                                        countdownRemaining = s
                                        delay(1000L)
                                    }
                                    countdownRemaining = 0
                                    takePhotoNow()
                                }
                            } else {
                                takePhotoNow()
                            }
                        }
                        .padding(7.dp)
                        .testTag("camera_shutter_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    val innerShape = if (isRecording) RoundedCornerShape(8.dp) else CircleShape
                    val innerSize = if (isRecording) 30.dp else 62.dp
                    val innerColor = if (mode == IphoneCameraMode.VIDEO) CrimsonRed else Color.White
                    Box(
                        modifier = Modifier
                            .size(innerSize)
                            .clip(innerShape)
                            .background(innerColor)
                    )
                }

                // Flip Camera Button
                IconButton(
                    onClick = { if (!isRecording) useFrontCamera = !useFrontCamera },
                    modifier = Modifier.testTag("camera_flip_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cameraswitch,
                            contentDescription = "Switch Camera",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopCameraChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) AmberGold.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.12f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (active) AmberGold else Color.White,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
