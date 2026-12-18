package com.example.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DeepCobalt
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGridLine
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun CyberpunkCanvasBackground(
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack)
    ) {
        val width = size.width
        val height = size.height

        // Top-right cosmic cyan nebula glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonCyan.copy(alpha = 0.14f),
                    ElectricBlue.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = Offset(width * 0.88f, height * 0.08f),
                radius = width * 0.95f
            ),
            radius = width * 0.95f,
            center = Offset(width * 0.88f, height * 0.08f)
        )

        // Bottom-left deep cobalt nebula haze
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ElectricBlue.copy(alpha = 0.12f),
                    DeepCobalt.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = Offset(width * 0.12f, height * 0.88f),
                radius = width * 0.85f
            ),
            radius = width * 0.85f,
            center = Offset(width * 0.12f, height * 0.88f)
        )

        // Subtle cyberpunk telemetry grid
        val stepPx = 42.dp.toPx()
        val lineColor = NeonGridLine.copy(alpha = 0.28f)
        var x = 0f
        while (x <= width) {
            drawLine(
                color = lineColor,
                start = Offset(x, 0f),
                end = Offset(x, height),
                strokeWidth = 1f
            )
            x += stepPx
        }
        var y = 0f
        while (y <= height) {
            drawLine(
                color = lineColor,
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 1f
            )
            y += stepPx
        }

        // Faint horizon accent gradient line
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    NeonCyan.copy(alpha = 0.22f),
                    ElectricBlue.copy(alpha = 0.16f),
                    Color.Transparent
                )
            ),
            start = Offset(0f, height * 0.001f),
            end = Offset(width, height * 0.001f),
            strokeWidth = 2f
        )
    }
}

@Composable
fun UriImageThumbnail(
    uri: Uri,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var bitmap by remember(uri) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(uri) {
        bitmap = withContext(Dispatchers.IO) {
            decodeSampledBitmap(context, uri, reqSizePx = 280)
        }
    }

    if (bitmap != null) {
        Image(
            bitmap = bitmap!!,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.BrokenImage,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun decodeSampledBitmap(
    context: Context,
    uri: Uri,
    reqSizePx: Int
): ImageBitmap? {
    return try {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        var sampleSize = 1
        val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
        if (maxDim > reqSizePx) {
            val halfDim = maxDim / 2
            while (halfDim / sampleSize >= reqSizePx) {
                sampleSize *= 2
            }
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)?.asImageBitmap()
        }
    } catch (_: Exception) {
        null
    }
}
