package org.unicounter.app

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigInteger
import java.math.MathContext

@Composable
fun BrandBar() {
    var about by rememberSaveable { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 10.dp).height(72.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BrandMark(40.dp)
        Text("UniCounter", Modifier.padding(start = 10.dp).weight(1f), fontSize = 21.sp,
            fontWeight = FontWeight.Bold, letterSpacing = (-.6).sp)
        ActionIcon(Glyph.INFO, "О приложении", muted) { about = true }
    }
    if (about) {
        AlertDialog(
            onDismissRequest = { about = false },
            icon = { BrandMark(72.dp) },
            title = { Text("UniCounter 1.0") },
            text = { Text("Объединяйте счётчики в проекты. Нажмите на значок настроек у счётчика, чтобы изменить шаги, пределы и условия.\n\nДанные хранятся на устройстве.\nЛицензия GNU GPL v3.") },
            confirmButton = { TextButton({ about = false }) { Text("Понятно") } }
        )
    }
}

@Composable
fun <T> CollectionScreen(
    state: LazyListState, elements: List<T>, id: (T) -> String, inProject: Boolean,
    onAdd: () -> Unit, header: @Composable () -> Unit, card: @Composable (T) -> Unit
) {
    val add = if (inProject) "Добавить счётчик" else "Создать проект"
    Column(Modifier.fillMaxSize()) {
        header()
        if (elements.isEmpty()) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CounterArtwork()
                Spacer(Modifier.height(24.dp))
                Text(if (inProject) "Пока нет счётчиков" else "Пока нет проектов",
                    fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold,
                    letterSpacing = (-.5).sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Text(if (inProject) "Добавьте первый счётчик и задайте\nподходящий шаг." else
                    "Создайте проект, чтобы собрать\nсчётчики в одном месте.",
                    color = muted, textAlign = TextAlign.Center, fontSize = 16.sp, lineHeight = 23.sp)
                Spacer(Modifier.height(26.dp))
                AddButton(add, onAdd)
                Spacer(Modifier.height(56.dp))
            }
        } else {
            LazyColumn(
                state = state, modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Box(Modifier.padding(bottom = 10.dp)) {
                        SectionTitle(if (inProject) "Счётчики" else "Проекты", elements.size)
                    }
                }
                items(elements, key = id) {
                    Box(Modifier.animateItem()) { card(it) }
                }
            }
            AddButton(add, onAdd, Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp))
        }
    }
}

private fun counterCount(n: Int): String {
    val word = when {
        n % 100 in 11..14 -> "счётчиков"
        n % 10 == 1 -> "счётчик"
        n % 10 in 2..4 -> "счётчика"
        else -> "счётчиков"
    }
    return "$n $word"
}

@Composable
fun ProjectCard(project: Project, open: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(panel)
            .clickable(onClick = open).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PictureTile(project.picture, project.palette)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(project.name, fontSize = 19.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(counterCount(project.counters.size), color = muted, fontSize = 14.sp)
        }
        IconArt(Glyph.NEXT, color = muted, size = 21.dp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CounterCard(project: Project, counter: Counter, edit: () -> Unit, change: (Step?) -> Unit) {
    val steps = counter.steps.filter { it.enabled }
    val hasReset = counter.reset.enabled
    val current by animateColorAsState(counter.activeColor()?.let { Color(it.accent) } ?: paper, label = "Цвет")
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(23.dp)).background(panel).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PictureTile(counter.picture ?: project.picture, project.palette, 40.dp)
            Text(counter.name, Modifier.weight(1f).padding(horizontal = 12.dp), fontFamily = counter.face.family,
                fontSize = 19.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold)
            ActionIcon(Glyph.TUNE, "Настройки: ${counter.name}", muted, edit)
        }

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val buttons = steps.size + if (hasReset) 1 else 0
            val digits = counter.value.toString().length
            val needed = with(androidx.compose.ui.platform.LocalDensity.current) {
                (minOf(6, digits) * 28).sp.toDp() + 16.dp
            }
            val wide = digits > 5 || maxWidth < 66.dp * buttons + needed
            FlowRow(
                Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(if (wide) Modifier.fillMaxWidth() else Modifier.weight(1f).align(Alignment.CenterVertically)) {
                    CounterValue(counter, current)
                }
                if (hasReset) CountButton(counter.reset.style, null, project.palette, counter.value != counter.resetValue()) {
                    change(null)
                }
                steps.forEach { step ->
                    CountButton(step.style, step.amount, project.palette, counter.after(step) != counter.value) {
                        change(step)
                    }
                }
            }
        }
        Bounds(counter)
    }
}

@Composable
private fun CounterValue(counter: Counter, current: Color) {
    AnimatedContent(
        counter.value,
        transitionSpec = {
            val sign = if (targetState > initialState) 1 else -1
            (slideInVertically(tween(145)) { sign * it / 4 } + fadeIn(tween(145))) togetherWith
                (slideOutVertically(tween(120)) { -sign * it / 4 } + fadeOut(tween(100)))
        }, label = "Значение"
    ) { value ->
        val fontSize = when (value.toString().length) {
            in 1..4 -> 43
            in 5..10 -> 34
            else -> 24
        }
        Text(value.toString(), fontFamily = counter.face.family, fontWeight = FontWeight.Bold,
            fontSize = fontSize.sp, lineHeight = (fontSize + 6).sp, color = current)
    }
}

@Composable
private fun Bounds(counter: Counter) {
    val low = counter.minimum
    val high = counter.maximum
    if (low == BigInteger.ZERO && high == null) return
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (low != null && high != null && high > low) {
            val part = (counter.value - low).toBigDecimal().divide((high - low).toBigDecimal(), MathContext.DECIMAL32)
            val progress by animateFloatAsState(part.toFloat(), label = "Прогресс")
            LinearProgressIndicator(
                progress = { progress }, modifier = Modifier.fillMaxWidth().height(5.dp),
                trackColor = raised, drawStopIndicator = {}
            )
        }
        Row(Modifier.fillMaxWidth()) {
            Text(low?.toString() ?: "−∞", Modifier.weight(1f), color = muted, fontSize = 13.sp)
            Text(high?.toString() ?: "∞", Modifier.weight(1f), color = muted, fontSize = 13.sp, textAlign = TextAlign.End)
        }
    }
}

fun BigInteger.signed() = if (signum() > 0) "+$this" else toString()

@Composable
private fun CountButton(
    style: ButtonStyle, amount: BigInteger?, palette: Palette, enabled: Boolean, onClick: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) .9f else 1f, tween(90), label = "Нажатие")
    val simple = (amount == BigInteger.ONE && style.symbol == Symbol.PLUS) ||
        (amount == -BigInteger.ONE && style.symbol == Symbol.MINUS) || (amount == null && style.symbol == Symbol.RESET)
    val color = when {
        style.palette != null -> Color(if (style.darkIcon) style.palette.accent else style.palette.button)
        style.darkIcon -> Color(palette.accent)
        amount == null -> Color(0xFF424858)
        amount.signum() < 0 -> Color(0xFF394357)
        else -> Color(palette.button)
    }
    val label = amount?.signed() ?: "Сброс"
    val iconColor = (if (style.darkIcon) ink else Color.White).copy(alpha = if (enabled) 1f else .52f)
    Column(
        Modifier.size(56.dp).scale(scale).clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = if (enabled) 1f else .52f))
            .semantics { contentDescription = label }
            .clickable(source, ripple(), enabled, role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        IconArt(style.symbol.glyph, color = iconColor, size = if (simple) 28.dp else 22.dp, stroke = 2.3f)
        if (!simple) {
            Text(label, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 15.sp,
                color = iconColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
