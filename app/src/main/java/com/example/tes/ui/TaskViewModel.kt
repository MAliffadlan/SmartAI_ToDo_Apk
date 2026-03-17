package com.example.tes.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.tes.ai.TaskAiRepository
import com.example.tes.data.Priority
import com.example.tes.data.Task
import com.example.tes.data.TaskDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(
    private val taskDao: TaskDao,
    private val aiRepository: TaskAiRepository
) : ViewModel() {

    val tasks: StateFlow<List<Task>> = taskDao.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTask(title: String) {
        viewModelScope.launch {
            // First, add the task with default values
            val newTask = Task(title = title)
            
            // Try to get AI enhancements
            val aiInfo = aiRepository.parseTask(title)
            
            val enhancedTask = newTask.copy(
                dueDate = aiInfo.dueDate,
                dueTime = aiInfo.dueTime,
                priority = aiInfo.priority
            )
            
            taskDao.insertTask(enhancedTask)
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            taskDao.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskDao.deleteTask(task)
        }
    }
}

class TaskViewModelFactory(
    private val taskDao: TaskDao,
    private val aiRepository: TaskAiRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(taskDao, aiRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
