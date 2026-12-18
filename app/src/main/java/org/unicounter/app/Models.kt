@file:UseSerializers(WholeNumberSerializer::class)

package org.unicounter.app

import java.math.BigInteger
import java.util.UUID
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

// String encoding keeps every digit even for values outside the range of a Long.
object WholeNumberSerializer : KSerializer<BigInteger> {
    override val descriptor = PrimitiveSerialDescriptor("Integer", PrimitiveKind.STRING)
    override fun deserialize(decoder: Decoder) = decoder.decodeString().toBigInteger()
    override fun serialize(encoder: Encoder, value: BigInteger) = encoder.encodeString(value.toString())
}

private fun newId() = UUID.randomUUID().toString()

enum class Palette(val title: String, val accent: Long, val button: Long) {
    MINT("Мята", 0xFF69E4BD, 0xFF0B886F),
    SKY("Небо", 0xFF83C6FF, 0xFF2475C0),
    LILAC("Сирень", 0xFFC1A6FF, 0xFF8354D0),
    ROSE("Роза", 0xFFFF9DBB, 0xFFC14373),
    ORANGE("Мандарин", 0xFFFFB377, 0xFFBE5624),
    LIME("Лайм", 0xFFBDE780, 0xFF58832C)
}

enum class Picture(val title: String) {
    STACK("Слои"), SPORT("Спорт"), DROP("Вода"), BOOK("Книга"),
    STAR("Звезда"), HEART("Сердце"), COFFEE("Кофе"), LEAF("Лист"),
    GAME("Игра"), TARGET("Цель"), BOLT("Энергия"), MUSIC("Музыка")
}

enum class Face(val title: String) {
    DEFAULT("Обычный"), SERIF("С засечками"), MONO("Моно"), CONDENSED("Узкий")
}

enum class Symbol(val title: String) {
    PLUS("Плюс"), MINUS("Минус"), RESET("Сброс"), UP("Вверх"), DOWN("Вниз"),
    NEXT("Вперёд"), PREV("Назад"), CHECK("Галочка"), STAR("Звезда"), HEART("Сердце")
}

enum class Destination(val title: String) {
    MIN("Минимум"), DEFAULT("Стандарт"), MAX("Максимум")
}

enum class Chime(val title: String) { BELL("Звон"), BEEP("Сигнал"), DOUBLE("Двойной") }

@Serializable
data class ButtonStyle(
    val symbol: Symbol,
    val palette: Palette? = null,
    val darkIcon: Boolean = false
)

@Serializable
data class Step(
    val amount: BigInteger,
    val style: ButtonStyle = ButtonStyle(if (amount.signum() > 0) Symbol.PLUS else Symbol.MINUS),
    val enabled: Boolean = true
)

@Serializable
data class Reset(
    val enabled: Boolean = false,
    val destination: Destination = Destination.DEFAULT,
    val style: ButtonStyle = ButtonStyle(Symbol.RESET)
)

@Serializable
data class Rule(
    val threshold: BigInteger,
    val atLeast: Boolean = true,
    val color: Palette? = Palette.MINT,
    val chime: Chime? = null,
    val enabled: Boolean = true
) {
    fun matches(value: BigInteger) = enabled && if (atLeast) value >= threshold else value <= threshold
    fun entered(previous: BigInteger, next: BigInteger) = !matches(previous) && matches(next)
}

@Serializable
data class Counter(
    val id: String = newId(),
    val name: String = "",
    val value: BigInteger = BigInteger.ZERO,
    val minimum: BigInteger? = BigInteger.ZERO,
    val maximum: BigInteger? = null,
    val initial: BigInteger = BigInteger.ZERO,
    val face: Face = Face.DEFAULT,
    val picture: Picture? = null,
    val reset: Reset = Reset(),
    val steps: List<Step> = listOf(Step(-BigInteger.ONE), Step(BigInteger.ONE)),
    val rules: List<Rule> = emptyList(),
    val rulesEnabled: Boolean = false
) {
    fun resetValue() = when (reset.destination) {
        Destination.MIN -> minimum
        Destination.MAX -> maximum
        Destination.DEFAULT -> initial
    }

    fun limit(number: BigInteger): BigInteger = number.coerceIn(minimum, maximum)

    fun after(step: Step) = if (step.enabled) limit(value + step.amount) else value

    fun activeColor() = if (rulesEnabled) {
        rules.lastOrNull { it.color != null && it.matches(value) }?.color
    } else null

    fun soundsFor(next: BigInteger): List<Chime> = if (rulesEnabled) {
        rules.filter { it.entered(value, next) }.mapNotNull { it.chime }.distinct()
    } else emptyList()
}

@Serializable
data class Project(
    val id: String = newId(),
    val name: String = "",
    val palette: Palette = Palette.MINT,
    val picture: Picture = Picture.STACK,
    val counters: List<Counter> = emptyList()
)

fun <T> List<T>.upsert(item: T, byId: (T) -> String): List<T> {
    val index = indexOfFirst { byId(it) == byId(item) }
    return if (index < 0) this + item else toMutableList().apply { set(index, item) }
}
