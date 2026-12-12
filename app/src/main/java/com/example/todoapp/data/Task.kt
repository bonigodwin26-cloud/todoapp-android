package com.example.todoapp.data

import java.util.UUID

/** Les trois états possibles d'une tâche. */
enum class TaskStatus(val label: String) {
    A_FAIRE("À faire"),
    EN_COURS("En cours"),
    TERMINE("Terminé")
}

/**
 * Une tâche de la liste.
 *
 * @param dueAt échéance en millisecondes (epoch).
 */
data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val dueAt: Long,
    val status: TaskStatus = TaskStatus.A_FAIRE
) {
    val isCompleted: Boolean
        get() = status == TaskStatus.TERMINE
}
