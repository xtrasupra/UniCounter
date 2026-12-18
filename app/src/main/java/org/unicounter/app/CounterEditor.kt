@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package org.unicounter.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CounterEditor(
    project: Project, original: Counter?, back: () -> Unit, save: (Counter) -> Unit, delete: () -> Unit,
    previewSound: (Chime) -> Unit
) {
    val creating = original == null
    var form by rememberDraft { CounterForm(original ?: Counter(), !creating) }
    val item = form.item
    val error = form.error()
    var stepIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var ruleIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var editReset by rememberSaveable { mutableStateOf(false) }
    var appearance by rememberSaveable { mutableStateOf(false) }
    fun update(next: Counter) { form = form.copy(item = next) }

    Editor(
        title = if (creating) "Новый счётчик" else "Счётчик",
        creating = creating, dirty = form != CounterForm(original ?: Counter(id = item.id), !creating),
        error = error, deleteText = "Удалить счётчик",
        deleteMessage = "Счётчик «${original?.name}» и его настройки будут удалены.",
        back = back, save = { save(form.build()) }, delete = delete
    ) {
        NameField(item.name, "Название счётчика") { update(item.copy(name = it)) }
        FormSection {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { appearance = !appearance },
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PictureTile(item.picture ?: project.picture, project.palette, 46.dp)
                Column(Modifier.weight(1f)) {
                    Text("Внешний вид", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text(item.face.title, color = muted, fontSize = 14.sp, fontFamily = item.face.family)
                }
                IconArt(if (appearance) Glyph.MINUS else Glyph.PLUS, color = accentColor)
            }
            AnimatedVisibility(appearance) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Note("Шрифт названия и числа")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Face.entries.forEach { face ->
                            Choice(face.title, face == item.face, family = face.family) { update(item.copy(face = face)) }
                        }
                    }
                    Toggle("Значок проекта", item.picture == null) {
                        update(item.copy(picture = if (it) null else project.picture))
                    }
                    if (item.picture != null) PicturePicker(item.picture) { update(item.copy(picture = it)) }
                }
            }
        }
        FormSection("Значения и пределы") {
            if (!creating) NumberField(form.current, "Текущее значение") { form = form.copy(current = it) }
            NumberField(form.initial, "Стандартное значение") { form = form.copy(initial = it) }
            if (creating) Note("С этого числа начнётся отсчёт.")
            Toggle("Нижний предел", form.hasMin) { form = form.setBounds(min = it) }
            AnimatedVisibility(form.hasMin) {
                NumberField(form.minimum, "Минимум") { form = form.copy(minimum = it) }
            }
            Toggle("Верхний предел", form.hasMax) { form = form.setBounds(max = it) }
            AnimatedVisibility(form.hasMax) {
                NumberField(form.maximum, "Максимум") { form = form.copy(maximum = it) }
            }
            if (form.editing && error == null && form.build().value != form.value) {
                Note("При сохранении значение изменится на ${form.build().value}, чтобы остаться в пределах счётчика.")
            }
        }
        FormSection("Кнопки шага") {
            item.steps.forEachIndexed { index, step ->
                SettingRow(
                    step.style.symbol.glyph, "Шаг ${step.amount.signed()}", step.enabled,
                    step.style.palette ?: project.palette,
                    toggle = { update(item.copy(steps = item.steps.replacing(index, step.copy(enabled = it)))) },
                    edit = { stepIndex = index }
                )
            }
            AddSetting("Добавить шаг") { stepIndex = item.steps.size }
        }
        FormSection {
            Toggle("Кнопка сброса", item.reset.enabled) {
                update(item.copy(reset = item.reset.copy(enabled = it)))
            }
            if (item.reset.enabled) {
                Note("Сбрасывать до значения")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Destination.entries.forEach { target ->
                        val available = when (target) {
                            Destination.MIN -> form.hasMin
                            Destination.MAX -> form.hasMax
                            Destination.DEFAULT -> true
                        }
                        Choice(target.title, target == item.reset.destination, available) {
                            update(item.copy(reset = item.reset.copy(destination = target)))
                        }
                    }
                }
                TextButton({ editReset = true }) {
                    IconArt(item.reset.style.symbol.glyph)
                    Spacer(Modifier.width(10.dp))
                    Text("Вид кнопки сброса")
                }
            }
        }
        FormSection {
            Toggle("Условия формата", item.rulesEnabled) { update(item.copy(rulesEnabled = it)) }
            if (item.rulesEnabled) {
                Note("Если подходит несколько условий, число получает цвет последнего из них. Звук играет при входе в диапазон.")
                item.rules.forEachIndexed { index, rule ->
                    val sign = if (rule.atLeast) "≥" else "≤"
                    SettingRow(
                        if (rule.chime == null) Glyph.DROP else Glyph.SOUND,
                        "$sign ${rule.threshold}", rule.enabled, rule.color,
                        toggle = { update(item.copy(rules = item.rules.replacing(index, rule.copy(enabled = it)))) },
                        edit = { ruleIndex = index }
                    )
                }
                AddSetting("Добавить условие") { ruleIndex = item.rules.size }
            } else {
                Note("Меняйте цвет числа или включайте звук при достижении заданного значения.")
            }
        }
    }

    stepIndex?.let { index ->
        StepDialog(item.steps.getOrNull(index),
            dismiss = { stepIndex = null },
            save = { update(item.copy(steps = item.steps.replacing(index, it))); stepIndex = null },
            delete = { update(item.copy(steps = item.steps.without(index))); stepIndex = null }
        )
    }
    if (editReset) {
        ResetDialog(item.reset.style, dismiss = { editReset = false }) {
            update(item.copy(reset = item.reset.copy(style = it)))
            editReset = false
        }
    }
    ruleIndex?.let { index ->
        RuleDialog(item.rules.getOrNull(index), project.palette, previewSound,
            dismiss = { ruleIndex = null },
            save = { update(item.copy(rules = item.rules.replacing(index, it))); ruleIndex = null },
            delete = { update(item.copy(rules = item.rules.without(index))); ruleIndex = null }
        )
    }
}

@Composable
private fun AddSetting(label: String, onClick: () -> Unit) {
    TextButton(onClick) {
        IconArt(Glyph.PLUS, size = 21.dp)
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 16.sp)
    }
}

@Composable
private fun SettingRow(
    glyph: Glyph, title: String, enabled: Boolean, palette: Palette?, toggle: (Boolean) -> Unit, edit: () -> Unit
) {
    val tint = palette?.let { Color(it.accent) } ?: muted
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable(onClick = edit).padding(vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(Modifier.size(40.dp).background(tint.copy(.13f), RoundedCornerShape(12.dp)), Alignment.Center) {
                IconArt(glyph, color = tint)
            }
            Text(title, Modifier.weight(1f), color = if (enabled) paper else muted, fontWeight = FontWeight.Medium)
            IconArt(Glyph.EDIT, "Изменить: $title", muted, 19.dp)
            Spacer(Modifier.width(2.dp))
        }
        Switch(enabled, toggle)
    }
}
