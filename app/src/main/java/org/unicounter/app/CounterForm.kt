package org.unicounter.app

import kotlinx.serialization.Serializable

@Serializable
internal data class CounterForm(
    val item: Counter,
    val editing: Boolean,
    val minimum: String = item.minimum?.toString() ?: "0",
    val maximum: String = item.maximum?.toString() ?: "100",
    val hasMin: Boolean = item.minimum != null,
    val hasMax: Boolean = item.maximum != null,
    val initial: String = item.initial.toString(),
    val current: String = item.value.toString()
) {
    val low get() = minimum.toBigIntegerOrNull().takeIf { hasMin }
    val high get() = maximum.toBigIntegerOrNull().takeIf { hasMax }
    val start get() = initial.toBigIntegerOrNull()
    val value get() = if (editing) current.toBigIntegerOrNull() else start

    fun error(): String? {
        val min = low
        val max = high
        val default = start
        return when {
            item.name.isBlank() -> "Введите название счётчика"
            hasMin && min == null -> "Введите целое число в поле «Минимум»"
            hasMax && max == null -> "Введите целое число в поле «Максимум»"
            min != null && max != null && min > max -> "Минимум не может быть больше максимума"
            default == null -> "Введите стандартное значение"
            default.coerceIn(min, max) != default -> "Стандартное значение должно быть в пределах счётчика"
            value == null -> "Введите текущее значение"
            item.reset.enabled && item.reset.destination == Destination.MAX && max == null -> "Для сброса к максимуму задайте максимум"
            item.reset.enabled && item.reset.destination == Destination.MIN && min == null -> "Для сброса к минимуму задайте минимум"
            else -> null
        }
    }

    fun build(): Counter {
        check(error() == null)
        return item.copy(
            name = item.name.trim(), minimum = low, maximum = high,
            initial = requireNotNull(start), value = requireNotNull(value).coerceIn(low, high)
        )
    }

    fun setBounds(min: Boolean = hasMin, max: Boolean = hasMax): CounterForm {
        val reset = item.reset
        val target = when (reset.destination) {
            Destination.MIN -> if (min) Destination.MIN else Destination.DEFAULT
            Destination.MAX -> if (max) Destination.MAX else Destination.DEFAULT
            Destination.DEFAULT -> Destination.DEFAULT
        }
        return copy(hasMin = min, hasMax = max, item = item.copy(reset = reset.copy(destination = target)))
    }
}

fun <T> List<T>.replacing(index: Int, item: T): List<T> = toMutableList().apply {
    if (index == size) add(item) else set(index, item)
}

fun <T> List<T>.without(index: Int): List<T> = toMutableList().apply { removeAt(index) }
