package org.unicounter.app

import android.content.Context
import androidx.core.content.edit
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

internal val codec = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

class ProjectStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("unicounter", Context.MODE_PRIVATE)
    var projects by mutableStateOf<List<Project>>(emptyList())
        private set
    var readFailed = false
        private set

    init {
        try {
            projects = codec.decodeFromString(preferences.getString("projects", null) ?: "[]")
        } catch (_: IllegalArgumentException) {
            // Don't replace a damaged or incompatible file with an empty list.
            readFailed = true
        }
    }

    private fun save(items: List<Project>) {
        check(!readFailed)
        preferences.edit { putString("projects", codec.encodeToString(items)) }
        projects = items
    }

    fun put(project: Project) = save(projects.upsert(project, Project::id))

    fun delete(project: Project) = save(projects.filterNot { it.id == project.id })

    fun putCounter(project: Project, counter: Counter) =
        put(project.copy(counters = project.counters.upsert(counter, Counter::id)))

    fun deleteCounter(project: Project, counter: Counter) =
        put(project.copy(counters = project.counters.filterNot { it.id == counter.id }))

    // Always use the most recent value, even when two taps arrive in the same frame.
    fun change(projectId: String, counterId: String, step: Step?): List<Chime> {
        val project = projects.firstOrNull { it.id == projectId } ?: return emptyList()
        val counter = project.counters.firstOrNull { it.id == counterId } ?: return emptyList()
        val next = when {
            step != null -> counter.after(step)
            counter.reset.enabled -> counter.resetValue() ?: return emptyList()
            else -> return emptyList()
        }
        if (next == counter.value) return emptyList()
        putCounter(project, counter.copy(value = next))
        return counter.soundsFor(next)
    }
}
