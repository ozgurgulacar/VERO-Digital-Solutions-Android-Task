package com.marvapps.verodigitalsolutionsandroidtask.viewmodel.login

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marvapps.verodigitalsolutionsandroidtask.data.local.preferences.Preferences
import com.marvapps.verodigitalsolutionsandroidtask.repository.LoginRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginViewModel : ViewModel() {


    private val repository = LoginRepository();
    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState = _loginState.asStateFlow()

    private val _username = mutableStateOf("")
    private val _password = mutableStateOf("")

    // Public read-only state
    val username: State<String> get() = _username
    val password: State<String> get() = _password

    fun onUsernameChange(newUsername: String) {
        _username.value = newUsername
    }

    fun onPasswordChange(newPassword: String) {
        _password.value = newPassword
    }

    fun login(context: Context) {
        if (_username.value.isNotBlank() && _password.value.isNotBlank()) {
            _loginState.value = LoginState.Loading

            viewModelScope.launch(Dispatchers.IO) {
                val result = repository.login(
                    username.value,
                    password.value,
                    context
                )

                withContext(Dispatchers.Main) {
                    _loginState.value = result
                }
            }
        }
    }
}