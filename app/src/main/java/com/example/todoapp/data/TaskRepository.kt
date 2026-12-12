package com.example.todoapp.data

import android.content.Context
import android.content.SharedPreferences
import com.example.todoapp.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Stockage local des tâches.
 *
 * Les tâches sont sérialisées en JSON dans des SharedPreferences : aucune base de
 * données ni dépendance supplémentaire n'est nécessaire pour ce projet.
 */
class TaskRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _tasks = MutableStateFlow(loadTasks())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    init {
        // Au tout premier lancement, on affiche quelques tâches d'exemple.
        if (!prefs.getBoolean(KEY_SEEDED, false)) {
            prefs.edit().putBoolean(KEY_SEEDED, true).apply()
            if (_tasks.value.isEmpty()) {
                replaceAll(demoTasks())
            }
        }
    }

    fun task(id: String): Task? = _tasks.value.firstOrNull { it.id == id }

    @Synchronized
    fun add(task: Task) {
        replaceAll(_tasks.value + task)
    }

    @Synchronized
    fun update(task: Task) {
        replaceAll(_tasks.value.map { current -> if (current.id == task.id) task else current })
    }

    @Synchronized
    fun delete(id: String) {
        replaceAll(_tasks.value.filterNot { it.id == id })
    }

    @Synchronized
    fun toggleCompleted(id: String) {
        replaceAll(
            _tasks.value.map { task ->
                if (task.id == id) {
                    task.copy(
                        status = if (task.isCompleted) TaskStatus.A_FAIRE else TaskStatus.TERMINE
                    )
                } else {
                    task
                }
            }
        )
    }

    private fun replaceAll(newTasks: List<Task>) {
        val sorted = newTasks.sortedWith(
            compareBy<Task>({ it.isCompleted }, { it.dueAt }, { it.title.lowercase() })
        )
        _tasks.value = sorted
        persist(sorted)
    }

    private fun persist(tasks: List<Task>) {
        val array = JSONArray()
        tasks.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_TASKS, array.toString()).apply()
    }

    private fun loadTasks(): List<Task> {
        val raw = prefs.getString(KEY_TASKS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    array.optJSONObject(index)?.toTask()?.let(::add)
                }
            }.sortedWith(compareBy<Task>({ it.isCompleted }, { it.dueAt }))
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun Task.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("description", description)
        put("dueAt", dueAt)
        put("status", status.name)
    }

    private fun JSONObject.toTask(): Task? = try {
        Task(
            id = getString("id"),
            title = getString("title"),
            description = optString("description", ""),
            dueAt = optLong("dueAt", System.currentTimeMillis()),
            status = TaskStatus.entries.firstOrNull { it.name == optString("status") }
                ?: TaskStatus.A_FAIRE
        )
    } catch (_: Exception) {
        null
    }

    private fun demoTasks(): List<Task> = listOf(
        Task(
            title = "Préparer la présentation",
            description = "Finaliser les slides et relire les notes avant la réunion.",
            dueAt = DateUtils.todayAt(9, 0),
            status = TaskStatus.EN_COURS
        ),
        Task(
            title = "Réviser le cours d'Android",
            description = "Revoir les chapitres sur Compose, les ViewModels et le cycle de vie.",
            dueAt = DateUtils.tomorrowAt(20, 0)
        ),
        Task(
            title = "Faire les courses",
            description = "Lait, pain, fruits et café.",
            dueAt = DateUtils.todayAt(18, 30),
            status = TaskStatus.TERMINE
        )
    )

    private companion object {
        const val PREFS_NAME = "todo_app_prefs"
        const val KEY_TASKS = "tasks"
        const val KEY_SEEDED = "seeded"
    }
}