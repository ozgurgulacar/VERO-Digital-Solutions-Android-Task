package com.marvapps.verodigitalsolutionsandroidtask.viewmodel.home

import android.R
import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marvapps.verodigitalsolutionsandroidtask.repository.TaskRepository
import com.marvapps.verodigitalsolutionsandroidtask.util.isInternetAvailable
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeViewModel : ViewModel() {
    private val repository = TaskRepository()

    private val _homeState = MutableStateFlow<HomeState>(HomeState.Idle)
    val homeState = _homeState.asStateFlow()
    private val _searchQuery = mutableStateOf("")

    val searchQuery: State<String> get() = _searchQuery

    fun onSearchQueryChange(newSearchQuery: String) {
        _searchQuery.value = newSearchQuery
    }

    fun getTasks(context: Context) {
        _homeState.value = HomeState.Loading
        viewModelScope.launch(Dispatchers.IO) {
            val result = repository.getAllTasks(context)
            withContext(Dispatchers.Main) {
                _homeState.value = result
            }
        }
    }
}