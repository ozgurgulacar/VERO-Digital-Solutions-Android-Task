package com.marvapps.verodigitalsolutionsandroidtask.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.marvapps.verodigitalsolutionsandroidtask.R
import com.marvapps.verodigitalsolutionsandroidtask.navigation.ScreenNames
import com.marvapps.verodigitalsolutionsandroidtask.ui.components.PasswordTextField
import com.marvapps.verodigitalsolutionsandroidtask.util.isInternetAvailable
import com.marvapps.verodigitalsolutionsandroidtask.viewmodel.login.LoginState
import com.marvapps.verodigitalsolutionsandroidtask.viewmodel.login.LoginViewModel


@Composable
fun LoginScreen(
    navController: NavHostController,
    loginViewModel: LoginViewModel = viewModel()
) {

    val context = LocalContext.current
    val loginState by loginViewModel.loginState.collectAsState()
    var hasNavigated by remember { mutableStateOf(false) }

    if (loginState is LoginState.Success && !hasNavigated) {
        hasNavigated = true
        LaunchedEffect(Unit) {
            navController.navigate(ScreenNames.Home) {
                popUpTo(ScreenNames.Login) { inclusive = true }
            }
        }
    }
    if (loginState is LoginState.Error) {
        val errorMessage = (loginState as? LoginState.Error)?.dataError?.error?.message
        LaunchedEffect(errorMessage) {
            errorMessage?.let {
                Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        loginBox(loginViewModel)
        if (loginState is LoginState.Loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }

}


@Composable
fun loginBox(loginViewModel: LoginViewModel) {
    val username by loginViewModel.username
    val password by loginViewModel.password
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE3F2FD)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(Color.White, shape = RoundedCornerShape(16.dp))
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.welcome),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0D47A1),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { loginViewModel.onUsernameChange(it) },
                label = { Text(stringResource(R.string.username_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            PasswordTextField(
                password = password,
                onPasswordChange = { loginViewModel.onPasswordChange(it) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (!context.isInternetAvailable()) {
                        Toast.makeText(
                            context,
                            context.getString(R.string.no_internet),
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        loginViewModel.login(context)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = stringResource(R.string.login), fontSize = 16.sp)
            }

        }
    }
}
