package org.unicounter.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BrandMark(size: Dp) {
    Box(Modifier.size(size).background(Color.Black, RoundedCornerShape(size * .28f))) {
        Image(painterResource(R.drawable.galaxy), null, Modifier.fillMaxSize().scale(1.16f))
    }
}

@Composable
fun CounterArtwork() {
    val accent = accentColor
    Canvas(Modifier.widthIn(max = 350.dp).fillMaxWidth().aspectRatio(1.68f)) {
        scale(size.width / 340, pivot = Offset.Zero) {
            val center = Offset(170f, 102f)
            drawCircle(
                Brush.radialGradient(listOf(accent.copy(.14f), Color.Transparent), center, 150f),
                150f, center
            )
            rotate(-17f, center) {
                for (i in 0..1) {
                    val rx = 142f - i * 22f
                    val ry = 62f - i * 13f
                    drawOval(accent.copy(.17f - i * .06f), center - Offset(rx, ry),
                        Size(rx * 2, ry * 2), style = Stroke(1f))
                    for (n in 0..5) {
                        val t = (n * 60 + i * 32 + 11) * PI / 180
                        val point = center + Offset(rx * cos(t).toFloat(), ry * sin(t).toFloat())
                        drawCircle(accent.copy(if (n % 2 == 0) .85f else .45f), if (i == 0) 2.4f else 1.6f, point)
                    }
                }
            }
            tile(Offset(130f, 83f), 94f, -15f, false, Color(0xFFA8B5EA), Color(0xFF586699))
            tile(Offset(202f, 114f), 109f, 12f, true, accent, Color(0xFF17453D))
            sparkle(Offset(65f, 54f), 9f, accent)
            sparkle(Offset(263f, 29f), 6f, Color.White)
            sparkle(Offset(281f, 150f), 11f, accent)
            sparkle(Offset(108f, 168f), 6f, Color(0xFFADBEFF))
            sparkle(Offset(48f, 119f), 4f, Color.White.copy(.65f))
            sparkle(Offset(298f, 100f), 4f, Color.White.copy(.65f))
        }
    }
}

private fun DrawScope.tile(center: Offset, side: Float, angle: Float, plus: Boolean, tint: Color, edge: Color) {
    rotate(angle, center) {
        val corner = center - Offset(side / 2, side / 2)
        val radius = CornerRadius(side * .26f)
        val square = Size(side, side)
        drawRoundRect(Color(0x55000000), corner + Offset(1f, 13f), square, radius)
        drawRoundRect(lerp(edge, tint, .24f), corner + Offset(0f, 7f), square, radius)
        drawRoundRect(Brush.linearGradient(
            listOf(lerp(tint, Color.White, .38f), tint, lerp(tint, edge, .23f)),
            corner, corner + Offset(side, side)
        ), corner, square, radius)
        drawRoundRect(Color.White.copy(.33f), corner, square, radius, style = Stroke(1.5f))
        val arm = side * .20f
        val ink = if (plus) Color(0xFF0F2529) else Color(0xFF29324D)
        drawLine(ink, center - Offset(arm, 0f), center + Offset(arm, 0f), 10f, StrokeCap.Round)
        if (plus) drawLine(ink, center - Offset(0f, arm), center + Offset(0f, arm), 10f, StrokeCap.Round)
    }
}

private fun DrawScope.sparkle(point: Offset, r: Float, color: Color) {
    drawLine(color, point - Offset(r, 0f), point + Offset(r, 0f), 2.5f, StrokeCap.Round)
    drawLine(color, point - Offset(0f, r), point + Offset(0f, r), 2.5f, StrokeCap.Round)
}
