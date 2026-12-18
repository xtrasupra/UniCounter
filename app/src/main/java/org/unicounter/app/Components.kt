package org.unicounter.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val base = Color(0xFF0E1015)
val panel = Color(0xFF1A1D25)
val raised = Color(0xFF262A35)
val paper = Color(0xFFF4F6FC)
val muted = Color(0xFFA3AABB)
val subtle = Color(0xFF373C48)
val danger = Color(0xFFFF9099)
val ink = Color(0xFF0C1920)
val accentColor @Composable get() = MaterialTheme.colorScheme.primary

private val condensed by lazy {
    FontFamily(androidx.compose.ui.text.font.Typeface(
        android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.NORMAL)
    ))
}

val Face.family: FontFamily get() = when (this) {
    Face.SERIF -> FontFamily.Serif
    Face.MONO -> FontFamily.Monospace
    Face.CONDENSED -> condensed
    Face.DEFAULT -> FontFamily.SansSerif
}

@Composable
fun UniTheme(palette: Palette, content: @Composable () -> Unit) {
    val tint by animateColorAsState(Color(palette.accent), label = "Акцент")
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = tint, onPrimary = ink, background = base, onBackground = paper,
            surface = panel, onSurface = paper, surfaceVariant = raised, onSurfaceVariant = muted,
            surfaceContainerHigh = raised, surfaceContainer = panel, outline = subtle, outlineVariant = subtle,
            secondary = tint, secondaryContainer = lerp(panel, tint, .18f), onSecondaryContainer = tint,
            error = danger, onError = ink
        ), content = content
    )
}

@Composable
fun ActionIcon(glyph: Glyph, label: String, tint: Color = paper, onClick: () -> Unit) {
    IconButton(onClick = onClick) { IconArt(glyph, label, tint) }
}

@Composable
fun PictureTile(picture: Picture, palette: Palette, size: Dp = 54.dp) {
    val color = Color(palette.accent)
    Box(
        Modifier.size(size).background(color.copy(.13f), RoundedCornerShape(size * .31f)),
        contentAlignment = Alignment.Center
    ) {
        IconArt(picture.glyph, color = color, size = size * .53f)
    }
}

@Composable
fun TitleBar(title: String, onBack: () -> Unit, close: Boolean = false, action: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp).heightIn(min = 64.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActionIcon(if (close) Glyph.CLOSE else Glyph.BACK, if (close) "Закрыть" else "Назад", onClick = onBack)
        Text(title, Modifier.weight(1f).padding(horizontal = 6.dp), fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        action()
    }
}

@Composable
fun SectionTitle(text: String, count: Int? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text, fontSize = 31.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold,
            letterSpacing = (-.8).sp, modifier = Modifier.weight(1f, fill = false))
        if (count != null) {
            Text(count.toString(), Modifier.background(raised, CircleShape)
                .padding(horizontal = 11.dp, vertical = 4.dp), color = muted,
                fontSize = 15.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun AddButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick, modifier.heightIn(min = 56.dp),
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
    ) {
        IconArt(Glyph.PLUS, stroke = 2.3f)
        Spacer(Modifier.width(9.dp))
        Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ConfirmDialog(
    title: String, description: String, confirm: String, onDismiss: () -> Unit, onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) }, text = { Text(description) },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirm, color = danger) } }
    )
}
