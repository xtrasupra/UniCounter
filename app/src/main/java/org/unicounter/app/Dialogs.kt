@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package org.unicounter.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.math.BigInteger

@Composable
private fun SettingsDialog(
    title: String, dismiss: () -> Unit, save: () -> Unit,
    delete: (() -> Unit)? = null, error: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = dismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            Modifier.widthIn(max = 440.dp).fillMaxWidth().padding(16.dp).imePadding(),
            shape = RoundedCornerShape(26.dp), color = panel
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(title, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                Column(
                    Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) { content() }
                if (error != null) Text(error, fontSize = 14.sp, color = danger)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    if (delete != null) ActionIcon(Glyph.TRASH, "Удалить", danger, delete)
                    Spacer(Modifier.weight(1f))
                    TextButton(dismiss) { Text("Отмена") }
                    Spacer(Modifier.width(6.dp))
                    Button(save, enabled = error == null) { Text("Применить") }
                }
            }
        }
    }
}

@Composable
private fun StyleFields(style: ButtonStyle, change: (ButtonStyle) -> Unit) {
    Note("Значок")
    FlowRow(
        Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp), maxItemsInEachRow = 5
    ) {
        Symbol.entries.forEach { symbol ->
            ArtOption(symbol.glyph, symbol.title, style.symbol == symbol) { change(style.copy(symbol = symbol)) }
        }
    }
    Toggle("Тёмный значок", style.darkIcon) { change(style.copy(darkIcon = it)) }
    Toggle("Свой цвет кнопки", style.palette != null) {
        change(style.copy(palette = if (it) Palette.MINT else null))
    }
    if (style.palette != null) PalettePicker(style.palette) { change(style.copy(palette = it)) }
}

@Composable
fun ResetDialog(original: ButtonStyle, dismiss: () -> Unit, save: (ButtonStyle) -> Unit) {
    var style by rememberDraft { original }
    SettingsDialog("Кнопка сброса", dismiss, { save(style) }) {
        StyleFields(style) { style = it }
    }
}

@Composable
fun StepDialog(original: Step?, dismiss: () -> Unit, save: (Step) -> Unit, delete: () -> Unit) {
    var amount by rememberSaveable { mutableStateOf(original?.amount?.toString() ?: "1") }
    var style by rememberDraft { original?.style ?: ButtonStyle(Symbol.PLUS) }
    val number = amount.toBigIntegerOrNull()
    SettingsDialog(
        if (original == null) "Новый шаг" else "Кнопка шага", dismiss,
        save = { save(Step(requireNotNull(number), style, original?.enabled ?: true)) },
        delete = delete.takeIf { original != null },
        error = if (number == null || number == BigInteger.ZERO) "Шаг должен быть целым числом, кроме нуля." else null
    ) {
        NumberField(amount, "Шаг") { next ->
            if (next.startsWith("-") != amount.startsWith("-") && style.symbol in listOf(Symbol.PLUS, Symbol.MINUS)) {
                style = style.copy(symbol = if (next.startsWith("-")) Symbol.MINUS else Symbol.PLUS)
            }
            amount = next
        }
        Note("Отрицательный шаг уменьшает значение.")
        StyleFields(style) { style = it }
    }
}

@Composable
fun RuleDialog(
    original: Rule?, palette: Palette, preview: (Chime) -> Unit,
    dismiss: () -> Unit, save: (Rule) -> Unit, delete: () -> Unit
) {
    var rule by rememberDraft { original ?: Rule(BigInteger.TEN, color = palette) }
    var threshold by rememberSaveable { mutableStateOf(rule.threshold.toString()) }
    val number = threshold.toBigIntegerOrNull()
    SettingsDialog(
        if (original == null) "Новое условие" else "Условие", dismiss,
        save = { save(rule.copy(threshold = requireNotNull(number))) },
        delete = delete.takeIf { original != null },
        error = when {
            number == null -> "Введите целое число."
            rule.color == null && rule.chime == null -> "Выберите цвет или звук."
            else -> null
        }
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Choice("≥  Не меньше", rule.atLeast) { rule = rule.copy(atLeast = true) }
            Choice("≤  Не больше", !rule.atLeast) { rule = rule.copy(atLeast = false) }
        }
        NumberField(threshold, "Порог") { threshold = it }
        Toggle("Цвет числа", rule.color != null) {
            rule = rule.copy(color = if (it) palette else null)
        }
        if (rule.color != null) PalettePicker(rule.color) { rule = rule.copy(color = it) }
        Toggle("Звуковой сигнал", rule.chime != null) {
            rule = rule.copy(chime = if (it) Chime.BELL else null)
        }
        if (rule.chime != null) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Chime.entries.forEach { tone ->
                    Choice(tone.title, tone == rule.chime) {
                        rule = rule.copy(chime = tone)
                        preview(tone)
                    }
                }
            }
        }
    }
}
