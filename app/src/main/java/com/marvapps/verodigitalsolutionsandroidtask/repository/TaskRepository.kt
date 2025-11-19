package com.marvapps.verodigitalsolutionsandroidtask.repository

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.marvapps.verodigitalsolutionsandroidtask.data.local.preferences.PreferenceKey
import com.marvapps.verodigitalsolutionsandroidtask.data.local.preferences.Preferences
import com.marvapps.verodigitalsolutionsandroidtask.data.model.task.DebugInfo
import com.marvapps.verodigitalsolutionsandroidtask.data.model.task.ErrorDetail
import com.marvapps.verodigitalsolutionsandroidtask.data.model.task.Stages
import com.marvapps.verodigitalsolutionsandroidtask.data.model.task.TaskErrorResponse
import com.marvapps.verodigitalsolutionsandroidtask.data.remote.api.RetrofitInstance
import com.marvapps.verodigitalsolutionsandroidtask.viewmodel.home.HomeState


class TaskRepository {
    private val api = RetrofitInstance.api
    private val gson: Gson = Gson()

    suspend fun getAllTasks(context: Context): HomeState {
        return try {
            val prefs = Preferences(context.applicationContext)
            val token = prefs.getString(PreferenceKey.ACCESS_TOKEN)

            if (token.isNullOrEmpty()) {
                return HomeState.Error(
                    TaskErrorResponse(
                        error = ErrorDetail(
                            code = 401,
                            message = "Access token not found"
                        ),
                        debug = DebugInfo(
                            source = "TaskRepository",
                            stages = Stages(success = emptyList(), failure = emptyList())
                        )
                    )
                )
            }

            val response = api.getTasks(authorization = "Bearer $token")

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    HomeState.Success(body)
                } else {
                    HomeState.Error(
                        TaskErrorResponse(
                            error = ErrorDetail(
                                code = response.code(),
                                message = "Empty response body"
                            ),
                            debug = DebugInfo(
                                source = "TaskRepository",
                                stages = Stages(success = emptyList(), failure = emptyList())
                            )
                        )
                    )
                }
            } else {
                val rawError = response.errorBody()?.string()
                val parsedError = try {
                    gson.fromJson(rawError, TaskErrorResponse::class.java)
                } catch (ex: Exception) {
                    TaskErrorResponse(
                        error = ErrorDetail(
                            code = response.code(),
                            message = "Unexpected error format: ${response.message()}"
                        ),
                        debug = DebugInfo(
                            source = "TaskRepository",
                            stages = Stages(success = emptyList(), failure = emptyList())
                        )
                    )
                }
                HomeState.Error(parsedError)
            }

        } catch (ex: Exception) {
            val error = TaskErrorResponse(
                error = ErrorDetail(
                    code = -1,
                    message = ex.localizedMessage ?: "Unknown network error"
                ),
                debug = DebugInfo(
                    source = "TaskRepository (Exception)",
                    stages = Stages(success = emptyList(), failure = emptyList())
                )
            )
            HomeState.Error(error)
        }
    }
}
