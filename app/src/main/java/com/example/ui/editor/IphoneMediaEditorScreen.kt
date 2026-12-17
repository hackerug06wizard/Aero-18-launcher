package com.example.ui.editor

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.ColorMatrix as AndroidColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.FilterVintage
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CrimsonRed
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.PureOledBlack
import com.example.ui.theme.SapphireBlue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class EditorTab(val label: String) {
    ADJUST("Adjust"),
    FILTERS("Filters"),
    CROP("Crop"),
    MARKUP("Markup")
}

enum class AdjustParam(val label: String) {
    EXPOSURE("Exposure"),
    BRILLIANCE("Brilliance"),
    CONTRAST("Contrast"),
    SATURATION("Saturation"),
    WARMTH("Warmth"),
    BRIGHTNESS("Brightness")
}

enum class IphoneFilterPreset(
    val displayName: String,
    val contrast: Float,
    val saturation: Float,
    val brightnessOffset: Float,
    val warmth: Float
) {
    ORIGINAL("Original", 1f, 1f, 0f, 0f),
    VIVID("Vivid", 1.16f, 1.38f, 8f, 0f),
    VIVID_WARM("Vivid Warm", 1.14f, 1.3f, 6f, 22f),
    VIVID_COOL("Vivid Cool", 1.14f, 1.25f, 4f, -22f),
    DRAMATIC("Dramatic", 1.32f, 0.85f, -10f, 0f),
    MONO("Mono", 1.12f, 0f, 4f, 0f),
    SILVERTONE("Silvertone", 1.22f, 0f, 12f, 6f),
    NOIR("Noir", 1.45f, 0f, -14f, 0f)
}

enum class CropAspectPreset(val label: String, val ratio: Float?) {
    FREE("Original", null),
    SQUARE("1:1", 1f),
    PORTRAIT("9:16", 9f / 16f),
    LANDSCAPE("16:9", 16f / 9f),
    FOUR_THREE("4:3", 4f / 3f)
}

data class MarkupStroke(
    val points: List<Offset>,
    val color: Color,
    val strokeWidthPx: Float
)

@Composable
fun IphoneMediaEditorScreen(
    mediaUri: Uri,
    isVideo: Boolean,
    initialFilterName: String = "Original",
    onCancel: () -> Unit,
    onSavedSuccess: (Uri, String) -> Unit
) {
    BackHandler(onBack = onCancel)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var activeTab by remember { mutableStateOf(if (isVideo) EditorTab.CROP else EditorTab.ADJUST) }
    var activeAdjustParam by remember { mutableStateOf(AdjustParam.EXPOSURE) }

    // Adjust Values (-100f..100f)
    var exposure by remember { mutableFloatStateOf(0f) }
    var brilliance by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(0f) }
    var saturation by remember { mutableFloatStateOf(0f) }
    var warmth by remember { mutableFloatStateOf(0f) }
    var brightness by remember { mutableFloatStateOf(0f) }

    var selectedFilter by remember {
        mutableStateOf(
            IphoneFilterPreset.entries.firstOrNull { it.displayName == initialFilterName }
                ?: IphoneFilterPreset.ORIGINAL
        )
    }

    // Crop & Geometry
    var rotationDegrees by remember { mutableIntStateOf(0) }
    var flippedHorizontal by remember { mutableStateOf(false) }
    var cropAspect by remember { mutableStateOf(CropAspectPreset.FREE) }

    // Markup
    val markupStrokes = remember { mutableStateListOf<MarkupStroke>() }
    var currentStrokePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var markupColor by remember { mutableStateOf(AmberGold) }
    var canvasBoxSize by remember { mutableStateOf(IntSize(1, 1)) }

    // Photo Bitmap loading
    var sourceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var previewImageBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var saveStatusMsg by remember { mutableStateOf<String?>(null) }

    // Video State
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var videoPlaying by remember { mutableStateOf(true) }
    var videoMuted by remember { mutableStateOf(false) }
    var videoDurationMs by remember { mutableIntStateOf(0) }
    var trimStartMs by remember { mutableFloatStateOf(0f) }
    var trimEndMs by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(mediaUri, isVideo) {
        if (!isVideo) {
            val bmp = withContext(Dispatchers.IO) { decodeBitmapFromUri(context, mediaUri) }
            sourceBitmap = bmp
            previewImageBitmap = bmp?.asImageBitmap()
        }
    }

    // Keep trimmed video looping cleanly within trim range
    LaunchedEffect(videoPlaying, videoDurationMs, trimStartMs, trimEndMs, videoViewRef) {
        if (!isVideo || !videoPlaying || videoDurationMs <= 0) return@LaunchedEffect
        val startMs = (trimStartMs * videoDurationMs).toInt()
        val endMs = (trimEndMs * videoDurationMs).toInt().coerceAtLeast(startMs + 500)
        while (videoPlaying) {
            delay(200L)
            val vv = videoViewRef ?: break
            val pos = runCatching { vv.currentPosition }.getOrDefault(0)
            if (pos >= endMs || pos < startMs) {
                runCatching { vv.seekTo(startMs) }
            }
        }
    }

    val composeColorMatrix = remember(
        exposure, brilliance, contrast, saturation, warmth, brightness, selectedFilter
    ) {
        buildComposeColorMatrix(
            exposure = exposure,
            brilliance = brilliance,
            contrast = contrast,
            saturation = saturation,
            warmth = warmth,
            brightness = brightness,
            filter = selectedFilter
        )
    }

    fun revertAll() {
        exposure = 0f
        brilliance = 0f
        contrast = 0f
        saturation = 0f
        warmth = 0f
        brightness = 0f
        selectedFilter = IphoneFilterPreset.ORIGINAL
        rotationDegrees = 0
        flippedHorizontal = false
        cropAspect = CropAspectPreset.FREE
        markupStrokes.clear()
        trimStartMs = 0f
        trimEndMs = 1f
        saveStatusMsg = "Reverted to Original"
    }

    fun applyAutoEnhance() {
        exposure = 12f
        brilliance = 22f
        contrast = 14f
        saturation = 18f
        warmth = 6f
        brightness = 4f
        saveStatusMsg = "Auto Enhanced"
    }

    fun saveEditedMedia() {
        if (isSaving) return
        isSaving = true
        scope.launch {
            if (!isVideo) {
                val src = sourceBitmap
                if (src == null) {
                    isSaving = false
                    saveStatusMsg = "Unable to load photo"
                    return@launch
                }
                val saved = withContext(Dispatchers.IO) {
                    exportEditedBitmapToGallery(
                        context = context,
                        source = src,
                        colorMatrixArray = buildAndroidColorMatrixArray(
                            exposure, brilliance, contrast, saturation, warmth, brightness, selectedFilter
                        ),
                        rotationDegrees = rotationDegrees,
                        flipHorizontal = flippedHorizontal,
                        cropAspect = cropAspect.ratio,
                        markupStrokes = markupStrokes.toList(),
                        previewSize = canvasBoxSize
                    )
                }
                isSaving = false
                if (saved != null) {
                    onSavedSuccess(saved, "Saved Edited Photo")
                } else {
                    saveStatusMsg = "Save failed"
                }
            } else {
                val startMs = (trimStartMs * videoDurationMs).toLong()
                val endMs = (trimEndMs * videoDurationMs).toLong()
                val trimmedUri = withContext(Dispatchers.IO) {
                    trimAndSaveVideoToGallery(context, mediaUri, startMs, endMs)
                }
                isSaving = false
                if (trimmedUri != null) {
                    onSavedSuccess(trimmedUri, "Saved Edited Video")
                } else {
                    onSavedSuccess(mediaUri, "Video Kept in Gallery")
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
            .testTag("iphone_media_editor")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar (Cancel | Revert / Auto | Done)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Cancel",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onCancel)
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("editor_cancel_btn")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (!isVideo) {
                        IconButton(onClick = { applyAutoEnhance() }) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = "Auto Enhance", tint = AmberGold)
                        }
                    }
                    Text(
                        text = "Revert",
                        color = CrimsonRed,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { revertAll() }
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(AmberGold)
                        .clickable(enabled = !isSaving) { saveEditedMedia() }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("editor_done_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.Black, strokeWidth = 2.dp)
                    } else {
                        Text("Done", color = Color.Black, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }

            // Center Media Preview Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isVideo) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(cropAspect.ratio ?: (9f / 16f))
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFF0A0D14))
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                VideoView(ctx).apply {
                                    setVideoURI(mediaUri)
                                    setOnPreparedListener { mp ->
                                        mp.isLooping = true
                                        mp.setVolume(if (videoMuted) 0f else 1f, if (videoMuted) 0f else 1f)
                                        videoDurationMs = mp.duration.coerceAtLeast(1000)
                                        start()
                                    }
                                    videoViewRef = this
                                }
                            },
                            update = { vv ->
                                if (videoPlaying && !vv.isPlaying) vv.start()
                                else if (!videoPlaying && vv.isPlaying) vv.pause()
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    rotationZ = rotationDegrees.toFloat()
                                    scaleX = if (flippedHorizontal) -1f else 1f
                                }
                        )

                        // Video filter tint preview overlay
                        val tintOverlay = when (selectedFilter) {
                            IphoneFilterPreset.VIVID -> Color(0x1600A8FF)
                            IphoneFilterPreset.VIVID_WARM -> Color(0x22FF9F0A)
                            IphoneFilterPreset.VIVID_COOL -> Color(0x225AC8FA)
                            IphoneFilterPreset.DRAMATIC -> Color(0x2E000000)
                            IphoneFilterPreset.MONO, IphoneFilterPreset.SILVERTONE, IphoneFilterPreset.NOIR -> Color(0x44101014)
                            else -> Color.Transparent
                        }
                        if (tintOverlay != Color.Transparent) {
                            Box(modifier = Modifier.fillMaxSize().background(tintOverlay))
                        }

                        // Video Play/Pause & Mute controls
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(12.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.Black.copy(alpha = 0.6f))
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { videoPlaying = !videoPlaying }) {
                                Icon(
                                    imageVector = if (videoPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (videoPlaying) "Pause" else "Play",
                                    tint = Color.White
                                )
                            }
                            IconButton(onClick = { videoMuted = !videoMuted }) {
                                Icon(
                                    imageVector = if (videoMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                    contentDescription = "Toggle Audio",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                } else {
                    val bmp = previewImageBitmap
                    if (bmp == null) {
                        CircularProgressIndicator(color = CyanGlow)
                    } else {
                        Box(
                            modifier = Modifier
                                .then(
                                    if (cropAspect.ratio != null) Modifier.aspectRatio(cropAspect.ratio!!)
                                    else Modifier.fillMaxWidth()
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .onSizeChanged { canvasBoxSize = it }
                                .pointerInput(activeTab, markupColor) {
                                    if (activeTab != EditorTab.MARKUP) return@pointerInput
                                    detectDragGestures(
                                        onDragStart = { start ->
                                            currentStrokePoints = listOf(start)
                                        },
                                        onDrag = { change, _ ->
                                            change.consume()
                                            currentStrokePoints = currentStrokePoints + change.position
                                        },
                                        onDragEnd = {
                                            if (currentStrokePoints.size > 1) {
                                                markupStrokes.add(
                                                    MarkupStroke(
                                                        points = currentStrokePoints,
                                                        color = markupColor,
                                                        strokeWidthPx = 8f
                                                    )
                                                )
                                            }
                                            currentStrokePoints = emptyList()
                                        }
                                    )
                                }
                        ) {
                            Image(
                                bitmap = bmp,
                                contentDescription = "Editing Photo",
                                contentScale = if (cropAspect.ratio != null) ContentScale.Crop else ContentScale.Fit,
                                colorFilter = ColorFilter.colorMatrix(composeColorMatrix),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        rotationZ = rotationDegrees.toFloat()
                                        scaleX = if (flippedHorizontal) -1f else 1f
                                    }
                            )

                            // Markup Canvas Overlay
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val allStrokes = markupStrokes + if (currentStrokePoints.size > 1) {
                                    listOf(MarkupStroke(currentStrokePoints, markupColor, 8f))
                                } else emptyList()

                                allStrokes.forEach { stroke ->
                                    val path = Path().apply {
                                        stroke.points.forEachIndexed { idx, pt ->
                                            if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                                        }
                                    }
                                    drawPath(
                                        path = path,
                                        color = stroke.color,
                                        style = Stroke(
                                            width = stroke.strokeWidthPx,
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (saveStatusMsg != null) {
                Text(
                    text = saveStatusMsg ?: "",
                    color = EmeraldGreen,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(vertical = 2.dp)
                )
            }

            // Bottom Editor Tool Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0E1118))
                    .padding(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when {
                    isVideo && activeTab == EditorTab.CROP -> {
                        val durSec = (videoDurationMs / 1000f).coerceAtLeast(1f)
                        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "TRIM: ${String.format(Locale.US, "%.1fs", trimStartMs * durSec)} – ${String.format(Locale.US, "%.1fs", trimEndMs * durSec)}",
                                    color = AmberGold,
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Row {
                                    IconButton(onClick = { rotationDegrees = (rotationDegrees + 90) % 360 }) {
                                        Icon(Icons.Rounded.RotateRight, contentDescription = "Rotate 90", tint = Color.White)
                                    }
                                }
                            }
                            RangeSlider(
                                value = trimStartMs..trimEndMs,
                                onValueChange = { range ->
                                    if (range.endInclusive - range.start >= 0.08f) {
                                        trimStartMs = range.start
                                        trimEndMs = range.endInclusive
                                    }
                                },
                                colors = SliderDefaults.colors(
                                    thumbColor = AmberGold,
                                    activeTrackColor = AmberGold,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                                )
                            )
                        }
                    }

                    activeTab == EditorTab.ADJUST && !isVideo -> {
                        val currentVal = when (activeAdjustParam) {
                            AdjustParam.EXPOSURE -> exposure
                            AdjustParam.BRILLIANCE -> brilliance
                            AdjustParam.CONTRAST -> contrast
                            AdjustParam.SATURATION -> saturation
                            AdjustParam.WARMTH -> warmth
                            AdjustParam.BRIGHTNESS -> brightness
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(AdjustParam.entries) { param ->
                                val selected = activeAdjustParam == param
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) AmberGold.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.06f))
                                        .clickable { activeAdjustParam = param }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = param.label,
                                        color = if (selected) AmberGold else Color.White,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${currentVal.roundToInt()}",
                                color = AmberGold,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.width(38.dp)
                            )
                            Slider(
                                value = currentVal,
                                valueRange = -100f..100f,
                                onValueChange = { v ->
                                    when (activeAdjustParam) {
                                        AdjustParam.EXPOSURE -> exposure = v
                                        AdjustParam.BRILLIANCE -> brilliance = v
                                        AdjustParam.CONTRAST -> contrast = v
                                        AdjustParam.SATURATION -> saturation = v
                                        AdjustParam.WARMTH -> warmth = v
                                        AdjustParam.BRIGHTNESS -> brightness = v
                                    }
                                },
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = AmberGold,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    activeTab == EditorTab.FILTERS -> {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(IphoneFilterPreset.entries) { filter ->
                                val selected = selectedFilter == filter
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (selected) AmberGold else Color.White.copy(alpha = 0.1f))
                                        .clickable { selectedFilter = filter }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = filter.displayName,
                                        color = if (selected) Color.Black else Color.White,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                }
                            }
                        }
                    }

                    activeTab == EditorTab.CROP -> {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                IconButton(onClick = { rotationDegrees = (rotationDegrees + 90) % 360 }) {
                                    Icon(Icons.Rounded.RotateRight, contentDescription = "Rotate 90°", tint = Color.White)
                                }
                                IconButton(onClick = { flippedHorizontal = !flippedHorizontal }) {
                                    Icon(Icons.Rounded.Flip, contentDescription = "Flip Horizontal", tint = if (flippedHorizontal) AmberGold else Color.White)
                                }
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(CropAspectPreset.entries) { preset ->
                                    val selected = cropAspect == preset
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (selected) AmberGold else Color.White.copy(alpha = 0.1f))
                                            .clickable { cropAspect = preset }
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = preset.label,
                                            color = if (selected) Color.Black else Color.White,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    activeTab == EditorTab.MARKUP -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf(AmberGold, CrimsonRed, CyanGlow, EmeraldGreen, Color.White, Color.Black).forEach { col ->
                                    val selected = markupColor == col
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(col)
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) SapphireBlue else Color.White.copy(alpha = 0.35f),
                                                shape = CircleShape
                                            )
                                            .clickable { markupColor = col }
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    if (markupStrokes.isNotEmpty()) {
                                        markupStrokes.removeAt(markupStrokes.lastIndex)
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.Undo, contentDescription = "Undo Stroke", tint = Color.White)
                            }
                        }
                    }
                }

                // Bottom Tab Switcher (Adjust | Filters | Crop | Markup)
                val availableTabs = if (isVideo) listOf(EditorTab.CROP, EditorTab.FILTERS) else EditorTab.entries
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    availableTabs.forEach { tab ->
                        val selected = activeTab == tab
                        val icon = when (tab) {
                            EditorTab.ADJUST -> Icons.Rounded.Tune
                            EditorTab.FILTERS -> Icons.Rounded.FilterVintage
                            EditorTab.CROP -> if (isVideo) Icons.Rounded.VideoLibrary else Icons.Rounded.Crop
                            EditorTab.MARKUP -> Icons.Rounded.Draw
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { activeTab = tab }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = if (selected) AmberGold else Color.White.copy(alpha = 0.65f),
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = if (isVideo && tab == EditorTab.CROP) "Trim" else tab.label,
                                color = if (selected) AmberGold else Color.White.copy(alpha = 0.65f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun buildAndroidColorMatrixArray(
    exposure: Float,
    brilliance: Float,
    contrast: Float,
    saturation: Float,
    warmth: Float,
    brightness: Float,
    filter: IphoneFilterPreset
): FloatArray {
    val combinedContrast = (1f + contrast / 100f) * filter.contrast
    val combinedSaturation = (1f + saturation / 100f) * filter.saturation
    val combinedBrightness = (exposure * 0.9f + brilliance * 0.55f + brightness * 0.8f + filter.brightnessOffset)
    val totalWarmth = warmth + filter.warmth

    val cm = AndroidColorMatrix()
    cm.setSaturation(combinedSaturation.coerceAtLeast(0f))

    val t = (1f - combinedContrast) * 128f + combinedBrightness
    val contrastAndWarmth = AndroidColorMatrix(
        floatArrayOf(
            combinedContrast + (totalWarmth / 400f), 0f, 0f, 0f, t,
            0f, combinedContrast, 0f, 0f, t,
            0f, 0f, combinedContrast - (totalWarmth / 400f), 0f, t,
            0f, 0f, 0f, 1f, 0f
        )
    )
    cm.postConcat(contrastAndWarmth)
    return cm.array
}

private fun buildComposeColorMatrix(
    exposure: Float,
    brilliance: Float,
    contrast: Float,
    saturation: Float,
    warmth: Float,
    brightness: Float,
    filter: IphoneFilterPreset
): ColorMatrix {
    val arr = buildAndroidColorMatrixArray(
        exposure, brilliance, contrast, saturation, warmth, brightness, filter
    )
    return ColorMatrix(arr)
}

private fun decodeBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return runCatching {
        val optsBounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, optsBounds) }
        val maxDim = maxOf(optsBounds.outWidth, optsBounds.outHeight).coerceAtLeast(1)
        val sample = (maxDim / 1920).coerceAtLeast(1)
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
    }.getOrNull()
}

private fun exportEditedBitmapToGallery(
    context: Context,
    source: Bitmap,
    colorMatrixArray: FloatArray,
    rotationDegrees: Int,
    flipHorizontal: Boolean,
    cropAspect: Float?,
    markupStrokes: List<MarkupStroke>,
    previewSize: IntSize
): Uri? {
    return runCatching {
        val transform = Matrix().apply {
            if (rotationDegrees != 0) postRotate(rotationDegrees.toFloat())
            if (flipHorizontal) postScale(-1f, 1f)
        }
        val transformed = Bitmap.createBitmap(source, 0, 0, source.width, source.height, transform, true)

        val cropped = if (cropAspect != null) {
            val targetRatio = cropAspect
            val currentRatio = transformed.width.toFloat() / transformed.height.toFloat()
            if (currentRatio > targetRatio) {
                val newW = (transformed.height * targetRatio).toInt().coerceIn(1, transformed.width)
                val x = (transformed.width - newW) / 2
                Bitmap.createBitmap(transformed, x, 0, newW, transformed.height)
            } else {
                val newH = (transformed.width / targetRatio).toInt().coerceIn(1, transformed.height)
                val y = (transformed.height - newH) / 2
                Bitmap.createBitmap(transformed, 0, y, transformed.width, newH)
            }
        } else transformed

        val result = Bitmap.createBitmap(cropped.width, cropped.height, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(result)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(AndroidColorMatrix(colorMatrixArray))
        }
        canvas.drawBitmap(cropped, 0f, 0f, paint)

        // Composite Markup Strokes
        if (markupStrokes.isNotEmpty() && previewSize.width > 0 && previewSize.height > 0) {
            val sx = result.width.toFloat() / previewSize.width.toFloat()
            val sy = result.height.toFloat() / previewSize.height.toFloat()
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            markupStrokes.forEach { stroke ->
                strokePaint.color = stroke.color.toArgb()
                strokePaint.strokeWidth = stroke.strokeWidthPx * maxOf(sx, sy)
                val path = AndroidPath()
                stroke.points.forEachIndexed { idx, pt ->
                    val px = pt.x * sx
                    val py = pt.y * sy
                    if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                canvas.drawPath(path, strokePaint)
            }
        }

        val name = "AERO18_EDIT_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Aero18")
            }
        }
        val outUri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return@runCatching null
        context.contentResolver.openOutputStream(outUri)?.use { out ->
            result.compress(Bitmap.CompressFormat.JPEG, 94, out)
        }
        outUri
    }.getOrNull()
}

private fun trimAndSaveVideoToGallery(
    context: Context,
    sourceUri: Uri,
    startMs: Long,
    endMs: Long
): Uri? {
    return runCatching {
        val name = "AERO18_TRIM_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.mp4"
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, name)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/Aero18")
            }
        }
        val outUri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            ?: return@runCatching null

        val pfdOut = context.contentResolver.openFileDescriptor(outUri, "rw") ?: return@runCatching null
        val extractor = MediaExtractor()
        extractor.setDataSource(context, sourceUri, null)
        val muxer = MediaMuxer(pfdOut.fileDescriptor, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

        val trackIndexMap = HashMap<Int, Int>()
        var maxBufferSize = 1024 * 1024
        for (i in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(i)
            val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
            if (mime.startsWith("video/") || mime.startsWith("audio/")) {
                extractor.selectTrack(i)
                val muxerIdx = muxer.addTrack(format)
                trackIndexMap[i] = muxerIdx
                if (format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                    maxBufferSize = maxOf(maxBufferSize, format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE))
                }
            }
        }

        muxer.start()
        val startUs = startMs * 1000L
        val endUs = endMs * 1000L
        if (startUs > 0L) extractor.seekTo(startUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC)

        val buffer = ByteBuffer.allocate(maxBufferSize)
        val bufferInfo = android.media.MediaCodec.BufferInfo()

        while (true) {
            bufferInfo.offset = 0
            bufferInfo.size = extractor.readSampleData(buffer, 0)
            if (bufferInfo.size < 0) break
            val sampleTimeUs = extractor.sampleTime
            if (endUs > startUs && sampleTimeUs > endUs) break
            if (sampleTimeUs >= startUs) {
                bufferInfo.presentationTimeUs = sampleTimeUs - startUs
                bufferInfo.flags = extractor.sampleFlags
                val trackIdx = extractor.sampleTrackIndex
                trackIndexMap[trackIdx]?.let { muxerTrack ->
                    muxer.writeSampleData(muxerTrack, buffer, bufferInfo)
                }
            }
            extractor.advance()
        }

        muxer.stop()
        muxer.release()
        extractor.release()
        pfdOut.close()
        outUri
    }.getOrNull()
}
