package org.unicounter.app

import java.math.BigInteger
import kotlinx.serialization.encodeToString
import org.junit.Assert.*
import org.junit.Test

class CounterTest {
    private val one = BigInteger.ONE
    private val ten = BigInteger.TEN

    @Test fun noUpperLimitOrMachineIntegerOverflow() {
        val n = ten.pow(100)
        val c = Counter(value = n)
        assertEquals(n + one, c.after(Step(one)))
        assertEquals(BigInteger.ZERO, Counter().after(Step(-one)))
        assertEquals(-n, Counter(minimum = null).after(Step(-n)))
    }

    @Test fun stepsClampAtBothEndsAndCanBeDisabled() {
        val c = Counter(value = one, minimum = -ten, maximum = ten)
        assertEquals(ten, c.after(Step(ten)))
        assertEquals(-ten, c.after(Step(-ten * ten)))
        assertEquals(one, c.after(Step(ten, enabled = false)))
    }

    @Test fun resetSupportsEachTarget() {
        val c = Counter(initial = one, minimum = -ten, maximum = ten)
        assertEquals(one, c.resetValue())
        assertEquals(ten, c.copy(reset = Reset(true, Destination.MAX)).resetValue())
        assertEquals(-ten, c.copy(reset = Reset(true, Destination.MIN)).resetValue())
    }

    @Test fun thresholdCrossingIncludesExactAndOvershotTargets() {
        val c = Counter(value = one, rulesEnabled = true, rules = listOf(
            Rule(ten, chime = Chime.DOUBLE), Rule(-one, atLeast = false, chime = Chime.BELL)
        ))
        assertEquals(listOf(Chime.DOUBLE), c.soundsFor(ten))
        assertEquals(listOf(Chime.DOUBLE), c.soundsFor(ten + one))
        assertEquals(listOf(Chime.BELL), c.soundsFor(-ten))
        assertTrue(c.copy(value = ten).soundsFor(ten + one).isEmpty())
        assertTrue(c.copy(rulesEnabled = false).soundsFor(ten).isEmpty())
    }

    @Test fun lastMatchingColorWinsIgnoringDisabledAndSoundOnlyRules() {
        val c = Counter(value = ten, rulesEnabled = true, rules = listOf(
            Rule(one, color = Palette.SKY), Rule(ten, color = Palette.ROSE),
            Rule(one, color = Palette.MINT, enabled = false),
            Rule(ten, color = null, chime = Chime.BEEP)
        ))
        assertEquals(Palette.ROSE, c.activeColor())
        assertEquals(Palette.SKY, c.copy(value = one).activeColor())
        assertNull(c.copy(value = -one).activeColor())
        assertNull(c.copy(rulesEnabled = false).activeColor())
    }

    @Test fun formValidatesAndClampsAfterChangingBounds() {
        val form = CounterForm(Counter(name = "Очки", value = ten), editing = true)
        assertNotNull(form.copy(minimum = "20", maximum = "10", hasMax = true).error())
        assertNotNull(form.copy(initial = "-").error())
        assertNotNull(form.copy(initial = "-1").error())
        assertEquals(one, form.copy(maximum = "1", hasMax = true).build().value)
        val reset = form.copy(item = form.item.copy(reset = Reset(true, Destination.MIN)))
        assertEquals(Destination.DEFAULT, reset.setBounds(min = false).item.reset.destination)
        assertEquals(ten, form.copy(initial = "10", current = "3", editing = false).build().value)
    }

    @Test fun roundTripCompleteProject() {
        val custom = ButtonStyle(Symbol.STAR, Palette.LIME, darkIcon = true)
        val c = Counter(name = "Тест", value = ten.pow(60), picture = Picture.GAME, face = Face.MONO,
            steps = (1..200).map { Step(it.toBigInteger(), custom) },
            rules = listOf(Rule(ten, false, Palette.ROSE, Chime.BELL)), rulesEnabled = true,
            reset = Reset(true, Destination.MIN, custom))
        val data = listOf(Project(name = "Матч", palette = Palette.SKY, counters = listOf(c)))
        assertEquals(data, codec.decodeFromString<List<Project>>(codec.encodeToString(data)))
    }
}
