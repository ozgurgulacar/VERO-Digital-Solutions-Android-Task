package com.marvapps.verodigitalsolutionsandroidtask.data.model.login

data class LoginErrorResponse(
    val error: LoginError,
    val debug: LoginDebug
)

data class LoginError(
    val code: Int,
    val message: String
)

data class LoginDebug(
    val source: String,
    val stages: LoginStages
)

data class LoginStages(
    val success: List<String>,
    val failure: List<String>
)
