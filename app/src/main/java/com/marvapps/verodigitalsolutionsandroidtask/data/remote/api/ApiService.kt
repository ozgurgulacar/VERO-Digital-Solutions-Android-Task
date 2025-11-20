package com.marvapps.verodigitalsolutionsandroidtask.data.remote.api

import com.marvapps.verodigitalsolutionsandroidtask.data.model.login.LoginRequest
import com.marvapps.verodigitalsolutionsandroidtask.data.model.login.LoginSuccessResponse
import com.marvapps.verodigitalsolutionsandroidtask.data.model.refresh.RefreshRequest
import com.marvapps.verodigitalsolutionsandroidtask.data.model.task.TaskSuccessResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {

    @POST(ApiEndpoints.LOGIN)
    suspend fun login(
        @Header("Authorization") authorization: String,
        @Body request: LoginRequest
    ): Response<LoginSuccessResponse>

    @GET(ApiEndpoints.TASKS)
    suspend fun getTasks(
        @Header("Authorization") authorization: String,
    ): Response<List<TaskSuccessResponse>>

    @POST(ApiEndpoints.REFRESH)
    suspend fun refresh(
        @Header("Authorization") authorization: String,
        @Body request: RefreshRequest
    ): Response<LoginSuccessResponse>

}