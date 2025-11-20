package com.marvapps.verodigitalsolutionsandroidtask.repository

import android.content.Context
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.google.gson.Gson
import com.marvapps.verodigitalsolutionsandroidtask.data.local.db.dao.TaskDao
import com.marvapps.verodigitalsolutionsandroidtask.data.local.db.entity.TaskEntity
import com.marvapps.verodigitalsolutionsandroidtask.data.local.preferences.PreferenceKey
import com.marvapps.verodigitalsolutionsandroidtask.data.local.preferences.Preferences
import com.marvapps.verodigitalsolutionsandroidtask.data.model.refresh.RefreshRequest
import com.marvapps.verodigitalsolutionsandroidtask.data.model.task.DebugInfo
import com.marvapps.verodigitalsolutionsandroidtask.data.model.task.ErrorDetail
import com.marvapps.verodigitalsolutionsandroidtask.data.model.task.Stages
import com.marvapps.verodigitalsolutionsandroidtask.data.model.task.TaskErrorResponse
import com.marvapps.verodigitalsolutionsandroidtask.data.remote.api.RetrofitInstance
import com.marvapps.verodigitalsolutionsandroidtask.util.isInternetAvailable
import com.marvapps.verodigitalsolutionsandroidtask.viewmodel.home.HomeState
import kotlinx.coroutines.flow.Flow


class TaskRepository(private val taskDao: TaskDao) {
    private val api = RetrofitInstance.api
    private val gson: Gson = Gson()


    fun getTasksPaging(): Flow<PagingData<TaskEntity>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { taskDao.getTasksPaging() }
        ).flow
    }

    suspend fun refreshToken(prefs: Preferences, tryCount: Int, context: Context) {
        try {
            if (!context.isInternetAvailable()) {
                return
            }

            if (tryCount == 3) {
                prefs.setString(PreferenceKey.ACCESS_TOKEN, "")
                prefs.setString(PreferenceKey.REFRESH_TOKEN, "")
                prefs.setBoolean(PreferenceKey.IS_LOGGED_IN, false)
                return
            }
            val refreshToken = prefs.getString(PreferenceKey.REFRESH_TOKEN)

            if (refreshToken.isNullOrEmpty()) {
                prefs.setString(PreferenceKey.ACCESS_TOKEN, "")
                prefs.setString(PreferenceKey.REFRESH_TOKEN, "")
                prefs.setBoolean(PreferenceKey.IS_LOGGED_IN, false)
                return
            }
            val authHeader = "Basic QVBJX0V4cGxvcmVyOjEyMzQ1NmlzQUxhbWVQYXNz"
            val request = RefreshRequest(refreshToken)
            val response = api.refresh(authHeader, request)
            if (response.isSuccessful) {
                val successBody = response.body()
                if (successBody != null) {
                    prefs.setString(PreferenceKey.ACCESS_TOKEN, successBody.oauth.access_token)
                    prefs.setString(PreferenceKey.REFRESH_TOKEN, successBody.oauth.refresh_token)
                    return
                } else {
                    refreshToken(prefs, tryCount + 1, context)
                }
            } else {
                refreshToken(prefs, tryCount + 1, context)
            }
        } catch (ex: Exception) {
        }
    }


    fun getTasksPagingFiltered(query: String): Flow<PagingData<TaskEntity>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = { taskDao.getTasksPagingFiltered(query) }
        ).flow
    }

    suspend fun getAllTasksFromApi(context: Context): HomeState {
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
                    val taskEntities = body
                        .filter { it.task != null }
                        .map { task ->
                            TaskEntity(
                                task = task.task!!,
                                title = task.title,
                                description = task.description,
                                sort = task.sort,
                                wageType = task.wageType,
                                businessUnitKey = task.BusinessUnitKey,
                                businessUnit = task.businessUnit,
                                parentTaskID = task.parentTaskID,
                                preplanningBoardQuickSelect = task.preplanningBoardQuickSelect,
                                colorCode = task.colorCode,
                                workingTime = task.workingTime,
                                isAvailableInTimeTrackingKioskMode = task.isAvailableInTimeTrackingKioskMode,
                                isAbstract = task.isAbstract,
                                externalId = task.externalId
                            )
                        }
                    taskDao.syncTasks(taskEntities)

                    HomeState.Success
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
                if (response.code() == 401){
                    refreshToken(prefs,1,context)
                    return getAllTasksFromApi(context)
                }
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
