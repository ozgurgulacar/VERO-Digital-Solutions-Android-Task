package com.marvapps.verodigitalsolutionsandroidtask.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class HomeViewModel : ViewModel() {
    private val _searchQuery = mutableStateOf("")

    val searchQuery: State<String> get() = _searchQuery

    fun onSearchQueryChange(newSearchQuery: String) {
        _searchQuery.value = newSearchQuery
    }
}