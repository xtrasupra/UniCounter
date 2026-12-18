package org.unicounter.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Original 24-unit line icons shared between project art, controls and pickers.
enum class Glyph(val path: String) {
    PLUS("M5 12H19M12 5V19"),
    MINUS("M5 12H19"),
    RESET("M4 10A8.3 8.3 0 1 1 5.5 17M4 4V10H10"),
    UP("M5 11L12 4L19 11M12 4V20"),
    DOWN("M5 13L12 20L19 13M12 4V20"),
    NEXT("M10 6L16 12L10 18"),
    PREV("M14 6L8 12L14 18"),
    BACK("M10 5L3 12L10 19M3 12H21"),
    CLOSE("M6 6L18 18M6 18L18 6"),
    CHECK("M4 12L9 17L20 6"),
    INFO("M21 12A9 9 0 1 1 3 12A9 9 0 1 1 21 12M12 11V16M12 7.7V7.9"),
    EDIT("M4 15L15.5 3.5Q17 2 18.5 3.5L20.5 5.5Q22 7 20.5 8.5L9 20L3 21ZM14 5L19 10"),
    TUNE("M3 7H6M11 7H21M3 17H13M18 17H21M11 7A2.5 2.5 0 1 1 6 7A2.5 2.5 0 1 1 11 7M18 17A2.5 2.5 0 1 1 13 17A2.5 2.5 0 1 1 18 17"),
    TRASH("M3 6H21M5 6L6 19Q6 21 8 21H16Q18 21 18 19L19 6M9 6V3H15V6M10 10V17M14 10V17"),
    SOUND("M3 9H7L12 5V19L7 15H3ZM16 9Q19 12 16 15M19 6Q24 12 19 18"),
    STACK("M12 3L22 8L12 13L2 8ZM2 12L12 17L22 12M2 16L12 21L22 16"),
    SPORT("M2 10V14M5 7V17M8 5V19M8 12H16M16 5V19M19 7V17M22 10V14"),
    DROP("M12 2C10 6 5 10 5 14A7 7 0 1 0 19 14C19 10 14 6 12 2ZM8.5 14Q8.5 17 11.5 17.5"),
    BOOK("M12 6Q7 3 2 5V19Q7 17 12 20Q17 17 22 19V5Q17 3 12 6V20"),
    STAR("M12 2L15.1 8.4L22 9.4L17 14.3L18.2 21.3L12 18L5.8 21.3L7 14.3L2 9.4L8.9 8.4Z"),
    HEART("M12 21L4 13C-2 6 7 0 12 6C17 0 26 6 20 13Z"),
    COFFEE("M3 9H17V14Q17 20 11 20H9Q3 20 3 14ZM17 10H19C23 10 23 16 17 16M6 3V5M10 3V5M14 3V5"),
    LEAF("M5 18C-3 3 15 7 20 2C23 18 14 22 5 18ZM3 21L15 10"),
    GAME("M9 6H15Q20 5 21 11L22 17Q21 22 16 17L15 16H9L8 17Q3 22 2 17L3 11Q4 5 9 6ZM6 11H10M8 9V13M15 12V12.2M18 10V10.2"),
    TARGET("M21 12A9 9 0 1 1 3 12A9 9 0 1 1 21 12M17 12A5 5 0 1 1 7 12A5 5 0 1 1 17 12M12 12V12.1"),
    BOLT("M14 2L4 14H11L10 22L20 10H13Z"),
    MUSIC("M9 17V6L20 3V14M9 17A3.5 3 0 1 1 2 17A3.5 3 0 1 1 9 17M20 14A3.5 3 0 1 1 13 14A3.5 3 0 1 1 20 14")
}

val Picture.glyph get() = Glyph.valueOf(name)
val Symbol.glyph get() = Glyph.valueOf(name)

@Composable
fun IconArt(
    glyph: Glyph,
    label: String? = null,
    color: Color = LocalContentColor.current,
    size: Dp = 24.dp,
    stroke: Float = 1.8f
) {
    val path = remember(glyph) { PathParser().parsePathString(glyph.path).toPath() }
    Canvas(Modifier.size(size).semantics { if (label != null) contentDescription = label }) {
        scale(this.size.width / 24f, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            drawPath(path, color, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
