package com.example.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * A three-plane physical card edge tuned for the pale, cool neumorphic UI.
 *
 * The face stays clean while two offset chassis planes create the visible
 * stacked-card edge. A bright upper bevel and a soft lower shadow keep the
 * control looking like a tactile object rather than a flat Material card.
 */
@Composable
fun Modifier.physicalDepth(
    shape: Shape,
    depth: Dp = 6.dp
): Modifier {
    val scheme = MaterialTheme.colorScheme
    val isLight = scheme.background.luminance() > 0.5f
    val rearPlane = if (isLight) Color(0xFFB7C5DB).copy(alpha = 0.72f)
        else Color(0xFF070C18).copy(alpha = 0.92f)
    val middlePlane = if (isLight) Color(0xFFD2DDEE).copy(alpha = 0.92f)
        else Color(0xFF26364F).copy(alpha = 0.88f)
    val bevel = if (isLight) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.98f),
                scheme.surfaceBright.copy(alpha = 0.72f),
                scheme.outlineVariant.copy(alpha = 0.58f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF8EA4C4).copy(alpha = 0.34f),
                Color(0xFF536782).copy(alpha = 0.12f),
                Color(0xFF050A14).copy(alpha = 0.72f)
            )
        )
    }

    return this
        .drawWithContent {
            val depthPx = depth.toPx()
            val faceHeight = (size.height - depthPx).coerceAtLeast(0f)
            val faceOutline = shape.createOutline(
                size = Size(size.width, faceHeight),
                layoutDirection = layoutDirection,
                density = this
            )

            translate(top = depthPx) {
                drawPhysicalOutline(faceOutline, rearPlane)
            }
            translate(top = depthPx * 0.48f) {
                drawPhysicalOutline(faceOutline, middlePlane)
            }

            drawContent()

            drawPhysicalOutline(
                faceOutline,
                bevel,
                Stroke(width = if (isLight) 1.15.dp.toPx() else 1.dp.toPx())
            )
            if (isLight) {
                drawPhysicalOutline(
                    faceOutline,
                    Color.White.copy(alpha = 0.48f),
                    Stroke(width = 0.55.dp.toPx())
                )
            }
        }
        .padding(bottom = depth)
        .shadow(
            elevation = if (isLight) 15.dp else 16.dp,
            shape = shape,
            clip = false,
            ambientColor = if (isLight) Color(0xFF9EACC3).copy(alpha = 0.24f)
                else Color.Black.copy(alpha = 0.32f),
            spotColor = if (isLight) Color(0xFF8F9FB9).copy(alpha = 0.32f)
                else Color.Black.copy(alpha = 0.52f)
        )
}

private fun DrawScope.drawPhysicalOutline(
    outline: Outline,
    color: Color,
    style: DrawStyle = androidx.compose.ui.graphics.drawscope.Fill
) {
    when (outline) {
        is Outline.Generic -> drawPath(outline.path, color, style = style)
        is Outline.Rectangle -> drawRect(
            color,
            topLeft = outline.rect.topLeft,
            size = outline.rect.size,
            style = style
        )
        is Outline.Rounded -> drawRoundRect(
            color,
            topLeft = Offset(outline.roundRect.left, outline.roundRect.top),
            size = Size(outline.roundRect.width, outline.roundRect.height),
            cornerRadius = outline.roundRect.topLeftCornerRadius,
            style = style
        )
    }
}

private fun DrawScope.drawPhysicalOutline(
    outline: Outline,
    brush: Brush,
    style: DrawStyle
) {
    when (outline) {
        is Outline.Generic -> drawPath(outline.path, brush, style = style)
        is Outline.Rectangle -> drawRect(
            brush,
            topLeft = outline.rect.topLeft,
            size = outline.rect.size,
            style = style
        )
        is Outline.Rounded -> drawRoundRect(
            brush = brush,
            topLeft = Offset(outline.roundRect.left, outline.roundRect.top),
            size = Size(outline.roundRect.width, outline.roundRect.height),
            cornerRadius = outline.roundRect.topLeftCornerRadius,
            style = style
        )
    }
}
