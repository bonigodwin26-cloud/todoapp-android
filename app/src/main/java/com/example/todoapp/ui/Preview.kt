package com.example.todoapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.todoapp.data.Task
import com.example.todoapp.data.TaskStatus
import com.example.todoapp.ui.components.StatusBadge
import com.example.todoapp.ui.screens.TaskDetailScreen
import com.example.todoapp.ui.screens.TaskFormScreen
import com.example.todoapp.ui.screens.TodoListScreen
import com.example.todoapp.ui.theme.TodoAppTheme
import com.example.todoapp.util.DateUtils

private val previewTasks = listOf(
    Task(
        title = "Préparer la présentation",
        description = "Finaliser les slides et relire les notes.",
        dueAt = DateUtils.todayAt(9, 0),
        status = TaskStatus.EN_COURS
    ),
    Task(
        title = "Réviser le cours d'Android",
        description = "Compose, ViewModels et cycle de vie.",
        dueAt = DateUtils.tomorrowAt(20, 0)
    ),
    Task(
        title = "Faire les courses",
        description = "Lait, pain, fruits et café.",
        dueAt = DateUtils.todayAt(18, 30),
        status = TaskStatus.TERMINE
    )
)

@Preview(name = "Liste des tâches", showBackground = true, showSystemUi = true)
@Composable
private fun TodoListPreview() {
    TodoAppTheme {
        TodoListScreen(
            tasks = previewTasks,
            onTaskClick = {},
            onAddQuickTask = {},
            onCreateTask = {},
            onToggleTask = {},
            onDeleteTask = {}
        )
    }
}

@Preview(name = "Liste vide", showBackground = true)
@Composable
private fun TodoListEmptyPreview() {
    TodoAppTheme {
        TodoListScreen(
            tasks = emptyList(),
            onTaskClick = {},
            onAddQuickTask = {},
            onCreateTask = {},
            onToggleTask = {},
            onDeleteTask = {}
        )
    }
}

@Preview(name = "Détail de la tâche", showBackground = true)
@Composable
private fun TaskDetailPreview() {
    TodoAppTheme {
        TaskDetailScreen(
            task = previewTasks.first(),
            onBack = {},
            onEdit = {},
            onDelete = {},
            onToggleCompleted = {}
        )
    }
}

@Preview(name = "Formulaire", showBackground = true)
@Composable
private fun TaskFormPreview() {
    TodoAppTheme {
        TaskFormScreen(
            initialTask = previewTasks.first(),
            onBack = {},
            onSave = {}
        )
    }
}

@Preview(name = "Badge de statut", showBackground = true, widthDp = 220, heightDp = 160)
@Composable
private fun StatusBadgePreview() {
    TodoAppTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TaskStatus.entries.forEach { status ->
                StatusBadge(status = status)
            }
        }
    }
}
