package com.marvapps.verodigitalsolutionsandroidtask.viewmodel.home

import com.marvapps.verodigitalsolutionsandroidtask.data.model.task.TaskErrorResponse

sealed class HomeState {
    object Idle : HomeState()
    object Loading : HomeState()
    object Success : HomeState()
    data class Error(val dataError: TaskErrorResponse) : HomeState()
}