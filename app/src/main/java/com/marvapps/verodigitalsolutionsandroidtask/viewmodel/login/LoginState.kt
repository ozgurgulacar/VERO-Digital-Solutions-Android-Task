package com.marvapps.verodigitalsolutionsandroidtask.viewmodel.login

import com.marvapps.verodigitalsolutionsandroidtask.data.model.login.LoginErrorResponse
import com.marvapps.verodigitalsolutionsandroidtask.data.model.login.LoginSuccessResponse

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val dataSuccess: LoginSuccessResponse) : LoginState()
    data class Error(val dataError: LoginErrorResponse) : LoginState()
}