package org.unicounter.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.serialization.encodeToString

@Composable
internal inline fun <reified T : Any> rememberDraft(crossinline create: () -> T): MutableState<T> =
    rememberSaveable(
        stateSaver = Saver(save = { codec.encodeToString(it) }, restore = { codec.decodeFromString<T>(it) })
    ) { mutableStateOf(create()) }

@Composable
fun Editor(
    title: String, creating: Boolean, dirty: Boolean,
    error: String?, deleteText: String, deleteMessage: String,
    back: () -> Unit, save: () -> Unit, delete: () -> Unit,
    fields: @Composable ColumnScope.() -> Unit
) {
    var deleting by rememberSaveable { mutableStateOf(false) }
    var discarding by rememberSaveable { mutableStateOf(false) }
    var showError by rememberSaveable { mutableStateOf(false) }
    fun close() { if (dirty) discarding = true else back() }
    BackHandler { close() }
    Column(Modifier.fillMaxSize()) {
        TitleBar(title, ::close, close = true) {
            Button(
                onClick = { if (error == null) save() else showError = true },
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text(if (creating) "Создать" else "Готово", fontWeight = FontWeight.SemiBold) }
        }
        if (error != null && showError) {
            Text(error, Modifier.padding(horizontal = 20.dp, vertical = 8.dp), color = danger)
        }
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            fields()
            if (!creating) {
                TextButton({ deleting = true }, Modifier.align(Alignment.CenterHorizontally)) {
                    IconArt(Glyph.TRASH, color = danger, size = 19.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(deleteText, color = danger, fontSize = 15.sp)
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
    if (deleting) ConfirmDialog("$deleteText?", deleteMessage, "Удалить", { deleting = false }) {
        deleting = false
        delete()
    }
    if (discarding) ConfirmDialog(
        "Выйти без сохранения?", "Изменения будут потеряны.", "Выйти", { discarding = false }
    ) {
        discarding = false
        back()
    }
}

@Composable
fun FormSection(title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(panel, RoundedCornerShape(22.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (title != null) Text(title, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        content()
    }
}

@Composable
fun Note(text: String) {
    Text(text, fontSize = 14.sp, lineHeight = 20.sp, color = muted)
}

@Composable
fun NameField(value: String, label: String, change: (String) -> Unit) {
    OutlinedTextField(
        value, change, Modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun NumberField(value: String, label: String, change: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            val number = input.replace('−', '-').removePrefix("+")
            if (number.removePrefix("-").all { it in '0'..'9' }) change(number)
        },
        label = { Text(label) },
        trailingIcon = {
            TextButton({ change(if (value.startsWith("-")) value.drop(1) else "-$value") }) {
                Text("±", fontSize = 22.sp)
            }
        },
        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun Toggle(title: String, enabled: Boolean, change: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp)).toggleable(
            value = enabled, role = Role.Switch, onValueChange = change
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, Modifier.weight(1f), fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Switch(checked = enabled, onCheckedChange = null)
    }
}

@Composable
fun Choice(
    label: String, active: Boolean, available: Boolean = true,
    family: FontFamily? = null, onClick: () -> Unit
) {
    FilterChip(
        selected = active, onClick = onClick, enabled = available,
        label = { Text(label, fontFamily = family, fontSize = 14.sp) },
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun Swatch(value: Palette, active: Boolean, change: () -> Unit) {
    Box(
        Modifier.size(46.dp).clip(CircleShape)
            .semantics { contentDescription = value.title; selected = active }
            .clickable(onClick = change)
            .then(if (active) Modifier.border(2.dp, Color(value.accent), CircleShape) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(34.dp).background(Color(value.accent), CircleShape), contentAlignment = Alignment.Center) {
            if (active) IconArt(Glyph.CHECK, color = ink, size = 21.dp, stroke = 2.4f)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PalettePicker(selected: Palette?, change: (Palette) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        FlowRow(
            Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly,
            maxItemsInEachRow = if (maxWidth >= 276.dp) 6 else 3
        ) {
            Palette.entries.forEach { color -> Swatch(color, selected == color) { change(color) } }
        }
    }
}

@Composable
fun ArtOption(glyph: Glyph, title: String, active: Boolean, change: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        Modifier.size(46.dp).clip(shape).background(if (active) accentColor.copy(.16f) else raised)
            .then(if (active) Modifier.border(1.5.dp, accentColor, shape) else Modifier)
            .semantics { contentDescription = title; selected = active }.clickable(onClick = change),
        contentAlignment = Alignment.Center
    ) {
        IconArt(glyph, color = if (active) accentColor else paper)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PicturePicker(selected: Picture?, change: (Picture) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = when {
            maxWidth >= 288.dp -> 6
            maxWidth >= 202.dp -> 4
            else -> 3
        }
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                if (maxWidth in 288.dp..310.dp) 2.dp else 6.dp, Alignment.CenterHorizontally
            ),
            verticalArrangement = Arrangement.spacedBy(6.dp), maxItemsInEachRow = columns
        ) {
            Picture.entries.forEach { ArtOption(it.glyph, it.title, it == selected) { change(it) } }
        }
    }
}
