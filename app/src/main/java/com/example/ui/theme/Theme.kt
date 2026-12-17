package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = SapphireBlue,
    onPrimary = Color.White,
    secondary = CyanGlow,
    onSecondary = ObsidianBlack,
    tertiary = VioletIndigo,
    background = ObsidianBlack,
    onBackground = TextPrimaryDark,
    surface = TitaniumSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = TitaniumElevated,
    onSurfaceVariant = TextSecondaryDark,
    outline = GlassBorderDark
)

private val LightColorScheme = lightColorScheme(
    primary = SapphireBlue,
    onPrimary = Color.White,
    secondary = CyanGlow,
    onSecondary = ObsidianBlack,
    tertiary = VioletIndigo,
    background = Color(0xFFF3F6FB),
    onBackground = TextPrimaryLight,
    surface = Color.White,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFE7ECF5),
    onSurfaceVariant = TextSecondaryLight,
    outline = Color(0x33000000)
)

val LauncherShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun Aero18Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    oledBlack: Boolean = false,
    content: @Composable () -> Unit
) {
    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val colorScheme = if (oledBlack && darkTheme) {
        baseScheme.copy(
            background = PureOledBlack,
            surface = Color(0xFF090B10)
        )
    } else {
        baseScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = LauncherShapes,
        content = content
    )
}
