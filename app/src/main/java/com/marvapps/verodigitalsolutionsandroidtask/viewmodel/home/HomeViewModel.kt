package com.marvapps.verodigitalsolutionsandroidtask.viewmodel.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.marvapps.verodigitalsolutionsandroidtask.data.local.db.database.AppDatabase
import com.marvapps.verodigitalsolutionsandroidtask.data.local.db.entity.TaskEntity
import com.marvapps.verodigitalsolutionsandroidtask.data.local.preferences.PreferenceKey
import com.marvapps.verodigitalsolutionsandroidtask.data.local.preferences.Preferences
import com.marvapps.verodigitalsolutionsandroidtask.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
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

    fun makeSuccessHomeStateStatus(){
        viewModelScope.launch {
            _homeState.value = HomeState.Loading
            delay(150)
            _homeState.value = HomeState.Success
        }
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    fun onSearchQueryChange(newSearchQuery: String) {
        _searchQuery.value = newSearchQuery
    }


    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val tasksFlow: Flow<PagingData<TaskEntity>> =
        _searchQuery
            .debounce(300)
            .distinctUntilChanged()
            .flatMapLatest { query ->
                repository.getTasksPagingFiltered(query)
            }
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

    fun logOut(context: Context) {
        val prefs = Preferences(context)
        prefs.setString(PreferenceKey.ACCESS_TOKEN, "")
        prefs.setString(PreferenceKey.REFRESH_TOKEN, "")
        prefs.setBoolean(PreferenceKey.IS_LOGGED_IN, false)
    }
}