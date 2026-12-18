package org.unicounter.app

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        val store = ProjectStore(applicationContext)
        setContent { UniCounter(store) }
    }
}

private enum class Page { PROJECTS, COUNTERS, EDIT_PROJECT, EDIT_COUNTER }

@Composable
private fun UniCounter(store: ProjectStore) {
    var page by rememberSaveable { mutableStateOf(Page.PROJECTS) }
    var projectId by rememberSaveable { mutableStateOf<String?>(null) }
    var counterId by rememberSaveable { mutableStateOf<String?>(null) }
    val project = store.projects.find { it.id == projectId }
    val counter = project?.counters?.find { it.id == counterId }
    val projectList = rememberLazyListState()
    val counterList = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val player = remember { ChimePlayer() }
    DisposableEffect(player) { onDispose { player.release() } }
    fun play(sounds: List<Chime>) {
        if (sounds.isEmpty()) return
        scope.launch {
            for (sound in sounds) {
                player.play(sound)
                delay(240)
            }
        }
    }

    fun goHome() {
        page = Page.PROJECTS
        projectId = null
        counterId = null
    }
    fun openProject(item: Project) {
        projectId = item.id
        page = Page.COUNTERS
        counterList.requestScrollToItem(0)
    }
    BackHandler(page == Page.COUNTERS) { goHome() }

    UniTheme(project?.palette ?: Palette.MINT) {
        Surface(color = base, modifier = Modifier.fillMaxSize()) {
            Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                if (store.readFailed) {
                    Text("Не удалось прочитать проекты. Сохранённые данные не изменены.", Modifier.padding(24.dp))
                    return@Box
                }
                AnimatedContent(
                    page, modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
                    transitionSpec = {
                        val sign = if (targetState.ordinal > initialState.ordinal) 1 else -1
                        (slideInHorizontally(tween(210)) { it / 9 * sign } + fadeIn(tween(190))) togetherWith
                            fadeOut(tween(100))
                    }, label = "Экран"
                ) { screen ->
                    when (screen) {
                        Page.PROJECTS -> CollectionScreen(
                            projectList, store.projects, Project::id, false,
                            onAdd = { projectId = null; page = Page.EDIT_PROJECT },
                            header = { BrandBar() }
                        ) { item -> ProjectCard(item) { openProject(item) } }

                        Page.COUNTERS -> if (project != null) {
                            CollectionScreen(
                                counterList, project.counters, Counter::id, true,
                                onAdd = { counterId = null; page = Page.EDIT_COUNTER },
                                header = {
                                    TitleBar(project.name, ::goHome) {
                                        ActionIcon(Glyph.TUNE, "Настройки проекта") { page = Page.EDIT_PROJECT }
                                    }
                                }
                            ) { item ->
                                CounterCard(project, item, edit = {
                                    counterId = item.id
                                    page = Page.EDIT_COUNTER
                                }) { step -> play(store.change(project.id, item.id, step)) }
                            }
                        }

                        Page.EDIT_PROJECT -> ProjectEditor(
                            original = project,
                            back = { page = if (project == null) Page.PROJECTS else Page.COUNTERS },
                            save = {
                                store.put(it)
                                if (project == null) openProject(it) else page = Page.COUNTERS
                            },
                            delete = { if (project != null) store.delete(project); goHome() }
                        )

                        Page.EDIT_COUNTER -> if (project != null) {
                            CounterEditor(
                                project, counter,
                                back = { page = Page.COUNTERS },
                                save = {
                                    store.putCounter(project, it)
                                    page = Page.COUNTERS
                                    if (counter == null) counterList.requestScrollToItem(project.counters.size + 1)
                                },
                                delete = {
                                    if (counter != null) store.deleteCounter(project, counter)
                                    page = Page.COUNTERS
                                },
                                previewSound = { play(listOf(it)) }
                            )
                        }
                    }
                }
            }
        }
    }
}

private class ChimePlayer {
    private var generator: ToneGenerator? = null

    fun play(chime: Chime) {
        // Lack of an audio output must never prevent counting.
        if (generator == null) {
            generator = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 65) }.getOrNull()
        }
        val tone = when (chime) {
            Chime.BELL -> ToneGenerator.TONE_PROP_ACK
            Chime.BEEP -> ToneGenerator.TONE_PROP_BEEP
            Chime.DOUBLE -> ToneGenerator.TONE_PROP_BEEP2
        }
        generator?.startTone(tone, 210)
    }

    fun release() {
        generator?.release()
        generator = null
    }
}
