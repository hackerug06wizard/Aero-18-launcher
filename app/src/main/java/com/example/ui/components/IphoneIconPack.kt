package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.IconStyleMode
import com.example.model.InstalledApp
import com.example.model.IphoneIconType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun resolveIphoneIconType(
    app: InstalledApp,
    customOverrides: Map<String, IphoneIconType>,
    useIphoneIcons: Boolean
): IphoneIconType? {
    val override = customOverrides[app.packageName]
    if (override == IphoneIconType.ORIGINAL_ANDROID) return null
    if (override != null) return override
    if (!useIphoneIcons) return null

    val key = "${app.packageName} ${app.label}".lowercase()
    return when {
        key.containsAny("dialer", "phone", "telecom") -> IphoneIconType.PHONE
        key.containsAny("messaging", "mms", "messages", "sms", "whatsapp", "telegram") -> IphoneIconType.MESSAGES
        key.containsAny("chrome", "browser", "firefox", "safari", "edge", "opera") -> IphoneIconType.SAFARI
        key.containsAny("camera") -> IphoneIconType.CAMERA
        key.containsAny("photos", "gallery") -> IphoneIconType.PHOTOS
        key.containsAny("settings", "config") -> IphoneIconType.SETTINGS
        key.containsAny("deskclock", "clock", "alarm", "timer") -> IphoneIconType.CLOCK
        key.containsAny("calendar") -> IphoneIconType.CALENDAR
        key.containsAny("notes", "keep", "memo") -> IphoneIconType.NOTES
        key.containsAny("gmail", "mail", "outlook", "email") -> IphoneIconType.MAIL
        key.containsAny("maps", "navigation", "waze") -> IphoneIconType.MAPS
        key.containsAny("music", "spotify", "ytmusic", "youtube", "audio") -> IphoneIconType.MUSIC
        key.containsAny("calculator", "calc") -> IphoneIconType.CALCULATOR
        key.containsAny("files", "documentsui", "drive", "explorer") -> IphoneIconType.FILES
        key.containsAny("contacts", "people") -> IphoneIconType.CONTACTS
        key.containsAny("vending", "play store", "app store") -> IphoneIconType.APP_STORE
        key.containsAny("weather") -> IphoneIconType.WEATHER
        key.containsAny("wallet", "pay", "bank") -> IphoneIconType.WALLET
        else -> null
    }
}

private fun String.containsAny(vararg tokens: String): Boolean = tokens.any { this.contains(it) }

@Composable
fun IphoneSquircleIcon(
    type: IphoneIconType,
    iconStyle: IconStyleMode,
    tintHex: Long,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val tinted = iconStyle == IconStyleMode.TINTED
    val darkIcons = iconStyle == IconStyleMode.DARK || iconStyle == IconStyleMode.LARGE_NO_LABELS
    val tintColor = Color(tintHex)

    val bgBrush = when {
        tinted -> Brush.linearGradient(listOf(Color(0xFF141822), Color(0xFF0B0E15)))
        type == IphoneIconType.PHONE || type == IphoneIconType.MESSAGES ->
            Brush.verticalGradient(listOf(Color(0xFF65F07D), Color(0xFF28CD41)))
        type == IphoneIconType.MAIL || type == IphoneIconType.APP_STORE || type == IphoneIconType.WEATHER ->
            Brush.verticalGradient(listOf(Color(0xFF5AC8FA), Color(0xFF007AFF)))
        type == IphoneIconType.MUSIC ->
            Brush.verticalGradient(listOf(Color(0xFFFA586A), Color(0xFFFA233B)))
        type == IphoneIconType.SETTINGS ->
            Brush.verticalGradient(listOf(Color(0xFF9EA4B0), Color(0xFF5B616E)))
        type == IphoneIconType.CAMERA ->
            Brush.verticalGradient(listOf(Color(0xFFD6DAE2), Color(0xFF8E95A2)))
        type == IphoneIconType.CLOCK || type == IphoneIconType.CALCULATOR || type == IphoneIconType.WALLET ->
            Brush.verticalGradient(listOf(Color(0xFF242936), Color(0xFF10131A)))
        darkIcons -> Brush.verticalGradient(listOf(Color(0xFF1C212E), Color(0xFF11151E)))
        else -> Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF2F5FA)))
    }

    val glyphColor = when {
        tinted -> tintColor
        type in listOf(
            IphoneIconType.PHONE,
            IphoneIconType.MESSAGES,
            IphoneIconType.MAIL,
            IphoneIconType.APP_STORE,
            IphoneIconType.WEATHER,
            IphoneIconType.MUSIC,
            IphoneIconType.SETTINGS
        ) -> Color.White
        type == IphoneIconType.CAMERA -> Color(0xFF1A1D24)
        darkIcons -> Color.White
        else -> Color(0xFF007AFF)
    }

    Box(
        modifier = modifier
            .size(size)
            .background(bgBrush),
        contentAlignment = Alignment.Center
    ) {
        when (type) {
            IphoneIconType.PHONE -> Icon(Icons.Rounded.Call, contentDescription = null, tint = glyphColor, modifier = Modifier.size(size * 0.54f))
            IphoneIconType.MESSAGES -> Icon(Icons.Rounded.ChatBubble, contentDescription = null, tint = glyphColor, modifier = Modifier.size(size * 0.52f))
            IphoneIconType.SAFARI -> {
                val compassAccent = if (tinted) tintColor else Color(0xFF007AFF)
                Box(
                    modifier = Modifier
                        .size(size * 0.72f)
                        .clip(RoundedCornerShape(50))
                        .background(if (tinted) Color.Transparent else compassAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = if (tinted) tintColor else Color.White,
                        modifier = Modifier.size(size * 0.58f)
                    )
                }
            }
            IphoneIconType.CAMERA -> Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = glyphColor, modifier = Modifier.size(size * 0.54f))
            IphoneIconType.PHOTOS -> {
                Canvas(modifier = Modifier.size(size * 0.68f)) {
                    val colors = if (tinted) {
                        List(8) { tintColor.copy(alpha = 0.85f) }
                    } else {
                        listOf(
                            Color(0xFFFF3B30), Color(0xFFFF9500), Color(0xFFFFCC00), Color(0xFF34C759),
                            Color(0xFF5AC8FA), Color(0xFF007AFF), Color(0xFFAF52DE), Color(0xFFFF2D55)
                        )
                    }
                    val petalW = this.size.width * 0.28f
                    val petalH = this.size.height * 0.44f
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)
                    colors.forEachIndexed { idx, col ->
                        rotate(degrees = idx * 45f, pivot = center) {
                            drawRoundRect(
                                color = col.copy(alpha = 0.86f),
                                topLeft = Offset(center.x - petalW / 2f, center.y - petalH - 2f),
                                size = Size(petalW, petalH),
                                cornerRadius = CornerRadius(petalW / 2f, petalW / 2f)
                            )
                        }
                    }
                }
            }
            IphoneIconType.SETTINGS -> Icon(Icons.Rounded.Settings, contentDescription = null, tint = glyphColor, modifier = Modifier.size(size * 0.58f))
            IphoneIconType.CLOCK -> {
                Canvas(modifier = Modifier.size(size * 0.72f)) {
                    val r = this.size.minDimension / 2f
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)
                    drawCircle(color = if (tinted) Color.Transparent else Color.White, radius = r, center = center)
                    if (tinted) {
                        drawCircle(color = tintColor, radius = r, center = center, style = Stroke(2.dp.toPx()))
                    }
                    val cal = Calendar.getInstance()
                    val minAngle = ((cal.get(Calendar.MINUTE) / 60f) * 360f - 90f) * (Math.PI / 180f)
                    val hrAngle = (((cal.get(Calendar.HOUR) + cal.get(Calendar.MINUTE) / 60f) / 12f) * 360f - 90f) * (Math.PI / 180f)
                    val handColor = if (tinted) tintColor else Color(0xFF141822)
                    drawLine(
                        color = handColor,
                        start = center,
                        end = Offset(center.x + r * 0.48f * kotlin.math.cos(hrAngle).toFloat(), center.y + r * 0.48f * kotlin.math.sin(hrAngle).toFloat()),
                        strokeWidth = 2.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = handColor,
                        start = center,
                        end = Offset(center.x + r * 0.72f * kotlin.math.cos(minAngle).toFloat(), center.y + r * 0.72f * kotlin.math.sin(minAngle).toFloat()),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawCircle(color = if (tinted) tintColor else Color(0xFFFF9F0A), radius = 2.5.dp.toPx(), center = center)
                }
            }
            IphoneIconType.CALENDAR -> {
                val now = Date()
                val weekday = SimpleDateFormat("EEE", Locale.getDefault()).format(now).uppercase()
                val dayNum = SimpleDateFormat("d", Locale.getDefault()).format(now)
                Column(
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = weekday,
                        color = if (tinted) tintColor else Color(0xFFFF3B30),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = dayNum,
                        color = if (tinted) tintColor else if (darkIcons) Color.White else Color(0xFF141822),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            IphoneIconType.NOTES -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(size * 0.28f)
                            .background(if (tinted) tintColor.copy(alpha = 0.3f) else Color(0xFFFFCC00))
                    )
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background((if (tinted) tintColor else Color.Gray).copy(alpha = 0.35f))
                            )
                        }
                    }
                }
            }
            IphoneIconType.MAIL -> Icon(Icons.Rounded.Mail, contentDescription = null, tint = glyphColor, modifier = Modifier.size(size * 0.54f))
            IphoneIconType.MAPS -> Icon(Icons.Rounded.Map, contentDescription = null, tint = if (tinted) tintColor else Color(0xFF34C759), modifier = Modifier.size(size * 0.56f))
            IphoneIconType.MUSIC -> Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = glyphColor, modifier = Modifier.size(size * 0.56f))
            IphoneIconType.CALCULATOR -> Icon(Icons.Rounded.Calculate, contentDescription = null, tint = if (tinted) tintColor else Color(0xFFFF9F0A), modifier = Modifier.size(size * 0.56f))
            IphoneIconType.FILES -> Icon(Icons.Rounded.Folder, contentDescription = null, tint = if (tinted) tintColor else Color(0xFF007AFF), modifier = Modifier.size(size * 0.56f))
            IphoneIconType.CONTACTS -> Icon(Icons.Rounded.Person, contentDescription = null, tint = if (tinted) tintColor else Color(0xFF64D2FF), modifier = Modifier.size(size * 0.56f))
            IphoneIconType.APP_STORE -> Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = glyphColor, modifier = Modifier.size(size * 0.54f))
            IphoneIconType.WEATHER -> Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = if (tinted) tintColor else Color(0xFFFFD60A), modifier = Modifier.size(size * 0.56f))
            IphoneIconType.WALLET -> Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = if (tinted) tintColor else Color(0xFF30D158), modifier = Modifier.size(size * 0.54f))
            IphoneIconType.ORIGINAL_ANDROID -> Unit
        }
    }
}
