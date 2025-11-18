package com.marvapps.verodigitalsolutionsandroidtask.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class LoginViewModel : ViewModel() {

    // Private mutable state
    private val _username = mutableStateOf("")
    private val _password = mutableStateOf("")
    private val _loginSuccess = mutableStateOf(false)

    // Public read-only state
    val username: State<String> get() = _username
    val password: State<String> get() = _password
    val loginSuccess: State<Boolean> get() = _loginSuccess

    fun onUsernameChange(newUsername: String) {
        _username.value = newUsername
    }

    fun onPasswordChange(newPassword: String) {
        _password.value = newPassword
    }

    fun login() {
        if (_username.value.isNotBlank() && _password.value.isNotBlank()) {
            viewModelScope.launch {
                delay(500)
                _loginSuccess.value = true
            }
        }
    }
}