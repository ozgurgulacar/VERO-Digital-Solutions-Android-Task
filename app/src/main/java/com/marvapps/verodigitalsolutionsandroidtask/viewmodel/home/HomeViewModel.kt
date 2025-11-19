package com.marvapps.verodigitalsolutionsandroidtask.viewmodel.home

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.marvapps.verodigitalsolutionsandroidtask.data.local.db.database.AppDatabase
import com.marvapps.verodigitalsolutionsandroidtask.data.local.db.entity.TaskEntity
import com.marvapps.verodigitalsolutionsandroidtask.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeViewModel(context: Context) : ViewModel() {
    private val repository: TaskRepository

    init {
        val db = AppDatabase.getInstance(context)
        val taskDao = db.taskDao()
        repository = TaskRepository(taskDao)
    }

    private val _homeState = MutableStateFlow<HomeState>(HomeState.Idle)
    val homeState = _homeState.asStateFlow()
    private val _searchQuery = mutableStateOf("")

    val searchQuery: State<String> get() = _searchQuery

    fun onSearchQueryChange(newSearchQuery: String) {
        _searchQuery.value = newSearchQuery
    }

    val tasksFlow: Flow<PagingData<TaskEntity>> =
        repository.getTasksPaging()
            .cachedIn(viewModelScope)

    fun syncTasks(context: Context) {
        _homeState.value = HomeState.Loading
        viewModelScope.launch(Dispatchers.IO) {
            val result = repository.getAllTasksFromApi(context)
            withContext(Dispatchers.Main) {
                _homeState.value = result
            }
        }
    }
}