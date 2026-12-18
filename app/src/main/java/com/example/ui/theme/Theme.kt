package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val NebulaDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = VoidBlack,
    primaryContainer = Color(0xFF00324B),
    onPrimaryContainer = NeonCyanSoft,
    secondary = ElectricBlue,
    onSecondary = VoidBlack,
    secondaryContainer = Color(0xFF0B2545),
    onSecondaryContainer = IceWhite,
    tertiary = CyberSuccess,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = IceWhite,
    surface = ObsidianSurface,
    onSurface = IceWhite,
    surfaceVariant = CyberSlate,
    onSurfaceVariant = MistBlue,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = CyberSlate,
    surfaceContainerHigh = CyberSlateHigh,
    outline = NeonOutline,
    outlineVariant = NeonGridLine,
    error = CyberAlert,
    onError = VoidBlack,
    errorContainer = CyberAlertSurface,
    onErrorContainer = Color(0xFFFFB4C6)
)

val NebulaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NebulaAiTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = NebulaDarkColorScheme,
        typography = NebulaTypography,
        shapes = NebulaShapes,
        content = content
    )
}
