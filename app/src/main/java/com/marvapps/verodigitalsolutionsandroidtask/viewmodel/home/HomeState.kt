package com.marvapps.verodigitalsolutionsandroidtask.viewmodel.home

import com.marvapps.verodigitalsolutionsandroidtask.data.model.task.TaskErrorResponse
import com.marvapps.verodigitalsolutionsandroidtask.data.model.task.TaskSuccessResponse

sealed class HomeState {
    object Idle : HomeState()
    object Loading : HomeState()
    data class Success(val dataSuccess: List<TaskSuccessResponse>) : HomeState()
    data class Error(val dataError: TaskErrorResponse) : HomeState()
}