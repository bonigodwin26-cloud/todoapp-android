package com.example.todoapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.todoapp.data.Task
import com.example.todoapp.data.TaskRepository
import com.example.todoapp.util.DateUtils
import kotlinx.coroutines.flow.StateFlow

/** Fait le lien entre l'interface Compose et le dépôt de tâches. */
class TodoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TaskRepository(application)

    val tasks: StateFlow<List<Task>> = repository.tasks

    fun getTask(id: String): Task? = repository.task(id)

    /** Ajout rapide depuis l'écran principal (échéance par défaut : 18h00). */
    fun addQuickTask(title: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        repository.add(
            Task(
                title = cleanTitle,
                dueAt = DateUtils.todayAt(18, 0)
            )
        )
    }

    /** Crée la tâche si elle n'existe pas encore, sinon la met à jour. */
    fun saveTask(task: Task) {
        if (repository.task(task.id) == null) {
            repository.add(task)
        } else {
            repository.update(task)
        }
    }

    fun deleteTask(id: String) {
        repository.delete(id)
    }

    fun toggleTask(id: String) {
        repository.toggleCompleted(id)
    }
}
