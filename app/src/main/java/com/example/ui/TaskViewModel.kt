package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Task
import com.example.data.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SortOption {
    DEFAULT, PRIORITY, DUE_DATE, ALPHABETICAL
}

data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val totalCount: Int = 0,
    val completedCount: Int = 0,
    val completionRate: Float = 0f,
    val currentCategory: String = "All",
    val currentSort: SortOption = SortOption.DEFAULT,
    val searchQuery: String = ""
)

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory

    private val _sortBy = MutableStateFlow(SortOption.DEFAULT)
    val sortBy: StateFlow<SortOption> = _sortBy

    // Reactive flow combining filtering, searching, and sorting
    val uiState: StateFlow<TaskUiState> = combine(
        repository.allTasks,
        _searchQuery,
        _selectedCategory,
        _sortBy
    ) { allTasks, query, category, sort ->
        val filtered = allTasks.filter { task ->
            val matchesSearch = task.title.contains(query, ignoreCase = true) || 
                                task.description.contains(query, ignoreCase = true)
            val matchesCategory = category == "All" || task.category.equals(category, ignoreCase = true)
            matchesSearch && matchesCategory
        }.let { list ->
            when (sort) {
                SortOption.DEFAULT -> list // already sorted by isCompleted, priority, createdAt in Room Dao
                SortOption.PRIORITY -> list.sortedByDescending { it.priority }
                SortOption.DUE_DATE -> list.sortedWith(compareBy { it.dueDate ?: Long.MAX_VALUE })
                SortOption.ALPHABETICAL -> list.sortedBy { it.title.lowercase() }
            }
        }

        val total = allTasks.size
        val completed = allTasks.count { it.isCompleted }
        val completionRate = if (total > 0) completed.toFloat() / total else 0f

        TaskUiState(
            tasks = filtered,
            totalCount = total,
            completedCount = completed,
            completionRate = completionRate,
            currentCategory = category,
            currentSort = sort,
            searchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TaskUiState()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: String) {
        _selectedCategory.value = category
    }

    fun setSortBy(sort: SortOption) {
        _sortBy.value = sort
    }

    fun addTask(title: String, description: String, category: String, priority: Int, dueDate: Long?) {
        viewModelScope.launch {
            repository.insert(
                Task(
                    title = title,
                    description = description,
                    category = category,
                    priority = priority,
                    dueDate = dueDate
                )
            )
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            repository.update(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.update(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.delete(task)
        }
    }

    fun clearCompleted() {
        viewModelScope.launch {
            repository.clearCompleted()
        }
    }
}

class TaskViewModelFactory(private val repository: TaskRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
