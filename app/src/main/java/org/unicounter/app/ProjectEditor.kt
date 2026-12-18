package org.unicounter.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProjectEditor(original: Project?, back: () -> Unit, save: (Project) -> Unit, delete: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(original?.name.orEmpty()) }
    var palette by rememberSaveable { mutableStateOf(original?.palette ?: Palette.MINT) }
    var picture by rememberSaveable { mutableStateOf(original?.picture ?: Picture.STACK) }
    val creating = original == null
    val dirty = name != original?.name.orEmpty() || palette != (original?.palette ?: Palette.MINT) ||
        picture != (original?.picture ?: Picture.STACK)
    UniTheme(palette) {
        Editor(
            title = if (creating) "Новый проект" else "Проект",
            creating = creating, dirty = dirty,
            error = if (name.isBlank()) "Введите название проекта" else null,
            deleteText = "Удалить проект",
            deleteMessage = "Проект «${original?.name}» и все его счётчики будут удалены без возможности восстановления.",
            back = back,
            save = { save((original ?: Project()).copy(name = name.trim(), palette = palette, picture = picture)) },
            delete = delete
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                PictureTile(picture, palette, 58.dp)
                NameField(name, "Название проекта") { name = it }
            }
            FormSection("Цвет проекта") {
                PalettePicker(palette) { palette = it }
            }
            FormSection {
                Text("Значок проекта", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Note("Счётчики без своего значка используют значок проекта.")
                PicturePicker(picture) { picture = it }
            }
        }
    }
}
