package org.unicounter.app

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import java.io.File
import java.math.BigInteger
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ru-rRU-w393dp-h850dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    private fun capture(name: String) {
        val folder = System.getenv("UNICOUNTER_SCREENSHOTS") ?: return
        ui.waitForIdle()
        val bitmap = ui.runOnIdle {
            val view = ui.activity.window.decorView
            Bitmap.createBitmap(view.width / 2, view.height / 2, Bitmap.Config.ARGB_8888).also {
                val canvas = Canvas(it).apply { scale(.5f, .5f) }
                view.draw(canvas)
                val dialog = ShadowDialog.getLatestDialog()?.takeIf { it.isShowing }?.window?.decorView
                if (dialog != null) {
                    canvas.drawColor(0x99000000.toInt())
                    canvas.translate((view.width - dialog.width) / 2f, (view.height - dialog.height) / 2f)
                    dialog.draw(canvas)
                }
            }
        }
        File(folder, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun tap(text: String) = ui.onNodeWithText(text).performClick()
    private fun icon(text: String) = ui.onNodeWithContentDescription(text).performClick()
    private fun fill(label: String, text: String) =
        ui.onNode(hasText(label) and hasSetTextAction()).performTextReplacement(text)

    @Test fun createCountCustomizeAndReopen() {
        capture("welcome")
        tap("Создать проект")
        capture("project-form")
        fill("Название проекта", "Тренировка")
        capture("project-name")
        icon("Спорт")
        capture("new-project")
        tap("Создать")
        capture("empty-project")
        tap("Добавить счётчик")
        capture("counter-form")
        fill("Название счётчика", "Отжимания")
        capture("new-counter")
        tap("Создать")
        capture("zero")
        icon("+1")
        capture("one")
        icon("+1")
        capture("two")
        icon("-1")
        ui.onAllNodesWithText("1").assertCountEquals(2)
        icon("Настройки: Отжимания")
        capture("settings")
        ui.onNodeWithText("Условия формата").performScrollTo()
        capture("steps")
        ui.onNodeWithText("Добавить шаг").performClick()
        fill("Шаг", "5")
        capture("step-dialog")
        tap("Применить")
        ui.onNodeWithText("Кнопка сброса").performScrollTo().performClick()
        ui.onNodeWithText("Условия формата").performScrollTo().performClick()
        ui.onNodeWithText("Добавить условие").performScrollTo()
        capture("conditions")
        ui.onNodeWithText("Добавить условие").performClick()
        fill("Порог", "5")
        icon("Мандарин")
        capture("condition-dialog")
        tap("Применить")
        ui.onNodeWithText("Добавить условие").performScrollTo()
        capture("ready")
        tap("Готово")
        capture("before")
        icon("+5")
        ui.onNodeWithText("6").assertIsDisplayed()
        capture("custom")
        icon("+5")
        ui.onNodeWithText("11").assertIsDisplayed()
        capture("eleven")
        icon("Сброс")
        ui.onNodeWithText("0").assertIsDisplayed()
        capture("reset")
        icon("+5")
        capture("five")
        icon("Назад")
        capture("projects")
        tap("Тренировка")
        ui.onNodeWithText("5").assertIsDisplayed()
        val counter = ProjectStore(ui.activity).projects.single().counters.single()
        assertEquals(BigInteger.valueOf(5), counter.value)
        assertEquals(Palette.ORANGE, counter.activeColor())
        assertTrue(counter.reset.enabled)
    }

    @Test fun rapidTapsAreSavedAndTwoCountersRemainIndependent() {
        val store = ProjectStore(ui.activity)
        val a = Counter(name = "Отжимания")
        val b = Counter(name = "Приседания")
        val p = Project(name = "Спорт", counters = listOf(a, b))
        store.put(p)
        repeat(50) { store.change(p.id, a.id, a.steps.last()) }
        val items = ProjectStore(ui.activity).projects.single().counters
        assertEquals(BigInteger.valueOf(50), items.first().value)
        assertEquals(BigInteger.ZERO, items.last().value)
    }

    @Test fun restoreProjectAndCounterSettingsThenDelete() {
        tap("Создать проект")
        fill("Название проекта", "Привычки")
        icon("Сирень")
        icon("Сердце")
        tap("Создать")
        tap("Добавить счётчик")
        fill("Название счётчика", "Чтение")
        tap("Внешний вид")
        tap("С засечками")
        tap("Значок проекта")
        icon("Книга")
        ui.onNodeWithText("Верхний предел").performScrollTo().performClick()
        fill("Максимум", "20")
        ui.onNodeWithText("Кнопка сброса").performScrollTo().performClick()
        ui.onNode(hasText("Максимум") and hasClickAction() and !hasSetTextAction()).performScrollTo().performClick()
        ui.activityRule.scenario.recreate()
        tap("Создать")
        icon("Сброс")
        ui.onNodeWithContentDescription("+1").assertIsNotEnabled()
        ui.activityRule.scenario.recreate()
        val saved = ProjectStore(ui.activity).projects.single()
        assertEquals(Palette.LILAC, saved.palette)
        assertEquals(Picture.HEART, saved.picture)
        val count = saved.counters.single()
        assertEquals(Picture.BOOK, count.picture)
        assertEquals(Face.SERIF, count.face)
        assertEquals(BigInteger.valueOf(20), count.value)
        icon("Настройки: Чтение")
        ui.onNodeWithText("Удалить счётчик").performScrollTo().performClick()
        tap("Удалить")
        ui.onNodeWithText("Пока нет счётчиков").assertIsDisplayed()
        icon("Настройки проекта")
        ui.onNodeWithText("Удалить проект").performScrollTo().performClick()
        tap("Удалить")
        ui.onNodeWithText("Пока нет проектов").assertIsDisplayed()
        assertTrue(ProjectStore(ui.activity).projects.isEmpty())
    }

    @Config(qualifiers = "ru-rRU-w360dp-h800dp-xxhdpi")
    @Test fun severalCountersOnSmallDisplay() {
        val store = ProjectStore(ui.activity)
        val counters = listOf(
            Counter(name = "Стаканы воды", value = 5.toBigInteger(), maximum = 8.toBigInteger(), picture = Picture.DROP),
            Counter(name = "Страницы", value = 42.toBigInteger(), picture = Picture.BOOK,
                rulesEnabled = true, rules = listOf(org.unicounter.app.Rule(40.toBigInteger(), color = Palette.LIME))),
            Counter(name = "Тренировки", value = 3.toBigInteger(), picture = Picture.SPORT, reset = Reset(true)),
            Counter(name = "Чашки кофе", value = 2.toBigInteger(), picture = Picture.COFFEE)
        )
        store.put(Project(name = "Мой день", palette = Palette.SKY, picture = Picture.BOLT, counters = counters))
        store.put(Project(name = "Тренировка", picture = Picture.SPORT, counters = counters.take(2)))
        store.put(Project(name = "Настольные игры", palette = Palette.LILAC, picture = Picture.GAME, counters = counters.take(3)))
        ui.activityRule.scenario.recreate()
        capture("list")
        tap("Мой день")
        capture("counters")
        ui.onNodeWithText("Страницы").assertIsDisplayed()
        icon("Настройки проекта")
        capture("small")
        fill("Название проекта", "Привычки")
        tap("Готово")
        icon("Назад")
        tap("Привычки")
        ui.onNodeWithText("Страницы").assertIsDisplayed()
    }
}
