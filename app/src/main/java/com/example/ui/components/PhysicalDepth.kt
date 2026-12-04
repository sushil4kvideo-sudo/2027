package com.example.ui.components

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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * Nordic tactile surface, ported from Kronos Flow Studio's neu-extruded
 * treatment: 145-degree cool surface, a soft lower-right shadow and a
 * bright upper-left bevel. Unlike the old stacked chassis implementation,
 * this does not add artificial layout height to controls.
 */
@Composable
fun Modifier.physicalDepth(
    shape: Shape,
    depth: Dp = 6.dp
): Modifier {
    val isLight = MaterialTheme.colorScheme.background.red > 0.5f
    val shadowDark = if (isLight) Color(0xFF9AAAC2) else Color.Black
    val shadowLight = if (isLight) Color.White else Color(0xFF8EA4C4)
    val shadowElevation = (depth * 0.9f).coerceIn(2.dp, 10.dp)

    val bevel = if (isLight) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.98f),
                Color.White.copy(alpha = 0.62f),
                Color(0xFF94A3B8).copy(alpha = 0.34f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF8EA4C4).copy(alpha = 0.36f),
                Color(0xFF536782).copy(alpha = 0.16f),
                Color.Black.copy(alpha = 0.62f)
            )
        )
    }

    return this
        .shadow(
            elevation = shadowElevation,
            shape = shape,
            clip = false,
            ambientColor = shadowDark.copy(alpha = if (isLight) 0.34f else 0.42f),
            spotColor = shadowDark.copy(alpha = if (isLight) 0.42f else 0.56f)
        )
        .drawWithContent {
            drawContent()
            val outline = shape.createOutline(
                size = size,
                layoutDirection = layoutDirection,
                density = this
            )

            // Paired upper-left highlight and lower-right edge, matching
            // Kronos' -6/-6 and +6/+6 neumorphic shadow directions.
            drawDepthOutline(
                outline = outline,
                color = shadowLight.copy(alpha = if (isLight) 0.30f else 0.12f),
                style = Stroke(width = (depth * 0.18f).coerceIn(0.6.dp, 1.2.dp).toPx()),
                offset = Offset(
                    x = -(depth * 0.10f).toPx(),
                    y = -(depth * 0.10f).toPx()
                )
            )
            drawDepthOutline(
                outline = outline,
                color = shadowDark.copy(alpha = if (isLight) 0.18f else 0.30f),
                style = Stroke(width = (depth * 0.18f).coerceIn(0.6.dp, 1.2.dp).toPx()),
                offset = Offset(
                    x = (depth * 0.10f).toPx(),
                    y = (depth * 0.10f).toPx()
                )
            )
            drawDepthOutline(
                outline = outline,
                brush = bevel,
                style = Stroke(width = 1.dp.toPx())
            )
        }
}

/**
 * Inset counterpart for recessed trays, matching Kronos' 5px/11px
 * inner shadows. Directional edge shading is deliberately subtle so text
 * and icons remain crisp.
 */
@Composable
fun Modifier.neuInset(
    shape: Shape,
    strength: Float = 1f
): Modifier = composed {
    val isLight = MaterialTheme.colorScheme.background.red > 0.5f
    val dark = if (isLight) Color(0xFF9AAAC2) else Color.Black
    val light = if (isLight) Color.White else Color(0xFF8EA4C4)
    val amount = strength.coerceIn(0.35f, 1.5f)

    drawWithContent {
        drawContent()
        val outline = shape.createOutline(
            size = size,
            layoutDirection = layoutDirection,
            density = this
        )
        drawDepthOutline(
            outline = outline,
            brush = Brush.linearGradient(
                colors = listOf(
                    dark.copy(alpha = 0.28f * amount),
                    dark.copy(alpha = 0.08f * amount),
                    Color.Transparent,
                    light.copy(alpha = 0.82f * amount)
                )
            ),
            style = Stroke(width = (5.dp * amount).toPx())
        )
        drawDepthOutline(
            outline = outline,
            color = light.copy(alpha = 0.72f),
            style = Stroke(width = 0.65.dp.toPx())
        )
    }
}

private fun DrawScope.drawDepthOutline(
    outline: Outline,
    color: Color,
    style: androidx.compose.ui.graphics.drawscope.DrawStyle,
    offset: Offset = Offset.Zero
) {
    when (outline) {
        is Outline.Generic -> translateDepth(offset) {
            drawPath(outline.path, color, style = style)
        }
        is Outline.Rectangle -> drawRect(
            color = color,
            topLeft = outline.rect.topLeft + offset,
            size = outline.rect.size,
            style = style
        )
        is Outline.Rounded -> drawRoundRect(
            color = color,
            topLeft = Offset(outline.roundRect.left, outline.roundRect.top) + offset,
            size = Size(outline.roundRect.width, outline.roundRect.height),
            cornerRadius = outline.roundRect.topLeftCornerRadius,
            style = style
        )
    }
}

private fun DrawScope.drawDepthOutline(
    outline: Outline,
    brush: Brush,
    style: androidx.compose.ui.graphics.drawscope.DrawStyle
) {
    when (outline) {
        is Outline.Generic -> drawPath(outline.path, brush, style = style)
        is Outline.Rectangle -> drawRect(
            brush = brush,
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

private inline fun DrawScope.translateDepth(
    offset: Offset,
    block: DrawScope.() -> Unit
) {
    drawContext.transform.translate(offset.x, offset.y)
    block()
    drawContext.transform.translate(-offset.x, -offset.y)
}
