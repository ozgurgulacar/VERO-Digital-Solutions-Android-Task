package com.marvapps.verodigitalsolutionsandroidtask.repository

import android.content.Context
import com.google.gson.Gson
import com.marvapps.verodigitalsolutionsandroidtask.data.local.preferences.PreferenceKey
import com.marvapps.verodigitalsolutionsandroidtask.data.local.preferences.Preferences
import com.marvapps.verodigitalsolutionsandroidtask.data.model.login.LoginDebug
import com.marvapps.verodigitalsolutionsandroidtask.data.model.login.LoginError
import com.marvapps.verodigitalsolutionsandroidtask.data.model.login.LoginErrorResponse
import com.marvapps.verodigitalsolutionsandroidtask.data.model.login.LoginRequest
import com.marvapps.verodigitalsolutionsandroidtask.data.model.login.LoginStages
import com.marvapps.verodigitalsolutionsandroidtask.data.remote.api.RetrofitInstance
import com.marvapps.verodigitalsolutionsandroidtask.viewmodel.login.LoginState
class LoginRepository() {

    private val gson: Gson = Gson()
    private val api = RetrofitInstance.api

    suspend fun login(username: String, password: String,context: Context): LoginState {

        return try {
            val prefs = Preferences(context.applicationContext)
            val authHeader = "Basic QVBJX0V4cGxvcmVyOjEyMzQ1NmlzQUxhbWVQYXNz"
            val request = LoginRequest(username, password)

            val response = api.login(authHeader, request)

            if (response.isSuccessful) {
                val successBody = response.body()

                return if (successBody != null) {
                    prefs.setString(PreferenceKey.ACCESS_TOKEN, successBody.oauth.access_token)
                    prefs.setString(PreferenceKey.REFRESH_TOKEN, successBody.oauth.refresh_token)
                    prefs.setBoolean(PreferenceKey.IS_LOGGED_IN, true)
                    LoginState.Success(successBody)
                } else {
                    val error = LoginErrorResponse(
                        error = LoginError(
                            code = response.code(),
                            message = "Empty response body"
                        ),
                        debug = LoginDebug(
                            source = "LoginRepository",
                            stages = LoginStages(emptyList(), emptyList())
                        )
                    )
                    LoginState.Error(error)
                }
            }

            val rawError = response.errorBody()?.string()

            val parsedError = try {
                gson.fromJson(rawError, LoginErrorResponse::class.java)
            } catch (ex: Exception) {
                val error = LoginErrorResponse(
                    error = LoginError(
                        code = response.code(),
                        message = "Unexpected error format: ${response.message()}"
                    ),
                    debug = LoginDebug(
                        source = "LoginRepository",
                        stages = LoginStages(emptyList(), emptyList())
                    )
                )
                error
            }

            LoginState.Error(parsedError)

        } catch (ex: Exception) {
            val error = LoginErrorResponse(
                error = LoginError(
                    code = -1,
                    message = ex.localizedMessage ?: "Unknown network error"
                ),
                debug = LoginDebug(
                    source = "LoginRepository (Exception)",
                    stages = LoginStages(emptyList(), emptyList())
                )
            )
            LoginState.Error(error)
        }
    }
}