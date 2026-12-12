package com.example.todoapp.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoapp.ui.screens.TaskDetailScreen
import com.example.todoapp.ui.screens.TaskFormScreen
import com.example.todoapp.ui.screens.TodoListScreen

private enum class Route { LIST, DETAIL, FORM }

/**
 * Racine de l'application. La navigation entre les trois écrans est gérée avec
 * un simple état sauvegardé (pas besoin de Navigation Compose ici).
 */
@Composable
fun TodoApp(viewModel: TodoViewModel = viewModel()) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()

    var route by rememberSaveable { mutableStateOf(Route.LIST.name) }
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }

    BackHandler(enabled = route != Route.LIST.name) {
        when (route) {
            Route.FORM.name -> {
                route = if (selectedId != null) Route.DETAIL.name else Route.LIST.name
            }
            else -> {
                route = Route.LIST.name
                selectedId = null
            }
        }
    }

    when (route) {
        Route.DETAIL.name -> {
            val task = tasks.firstOrNull { it.id == selectedId }
            if (task == null) {
                LaunchedEffect(Unit) {
                    selectedId = null
                    route = Route.LIST.name
                }
            } else {
                TaskDetailScreen(
                    task = task,
                    onBack = {
                        route = Route.LIST.name
                        selectedId = null
                    },
                    onEdit = { route = Route.FORM.name },
                    onDelete = {
                        viewModel.deleteTask(task.id)
                        selectedId = null
                        route = Route.LIST.name
                    },
                    onToggleCompleted = { viewModel.toggleTask(task.id) }
                )
            }
        }

        Route.FORM.name -> {
            val initialTask = selectedId?.let { id -> tasks.firstOrNull { it.id == id } }
            TaskFormScreen(
                initialTask = initialTask,
                onBack = {
                    route = if (initialTask != null) Route.DETAIL.name else Route.LIST.name
                },
                onSave = { task ->
                    viewModel.saveTask(task)
                    selectedId = task.id
                    route = Route.DETAIL.name
                }
            )
        }

        else -> {
            TodoListScreen(
                tasks = tasks,
                onTaskClick = { id ->
                    selectedId = id
                    route = Route.DETAIL.name
                },
                onAddQuickTask = { title -> viewModel.addQuickTask(title) },
                onCreateTask = {
                    selectedId = null
                    route = Route.FORM.name
                },
                onToggleTask = { id -> viewModel.toggleTask(id) },
                onDeleteTask = { id -> viewModel.deleteTask(id) }
            )
        }
    }
}
