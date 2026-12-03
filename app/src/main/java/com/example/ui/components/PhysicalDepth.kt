package com.example.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A three-plane card frame: dark rear chassis, raised middle bevel and
 * foreground face. The reserved lower edge keeps the layers visible in lists.
 */
fun Modifier.physicalDepth(
    shape: Shape,
    depth: Dp = 8.dp
): Modifier = drawWithContent {
    val depthPx = depth.toPx()
    val faceHeight = (size.height - depthPx).coerceAtLeast(0f)
    val faceOutline = shape.createOutline(
        size = Size(size.width, faceHeight),
        layoutDirection = layoutDirection,
        density = this
    )

    translate(top = depthPx) {
        drawPhysicalOutline(faceOutline, Color(0xFF070C18))
    }
    translate(top = depthPx * 0.52f) {
        drawPhysicalOutline(faceOutline, Color(0xFF26364F))
    }

    drawContent()

    drawPhysicalOutline(
        faceOutline,
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF8EA4C4).copy(alpha = 0.34f),
                Color(0xFF536782).copy(alpha = 0.12f),
                Color(0xFF050A14).copy(alpha = 0.72f)
            )
        ),
        Stroke(width = 1.dp.toPx())
    )
}
    .padding(bottom = depth)
    .shadow(elevation = 16.dp, shape = shape, clip = false)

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
            color = color,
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
