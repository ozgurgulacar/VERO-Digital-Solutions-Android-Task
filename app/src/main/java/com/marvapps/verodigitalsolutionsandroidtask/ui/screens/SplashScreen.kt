package com.marvapps.verodigitalsolutionsandroidtask.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.marvapps.verodigitalsolutionsandroidtask.R
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.marvapps.verodigitalsolutionsandroidtask.data.local.preferences.Preferences
import com.marvapps.verodigitalsolutionsandroidtask.navigation.ScreenNames
import com.marvapps.verodigitalsolutionsandroidtask.viewmodel.splash.SplashViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavHostController,splashViewModel: SplashViewModel = viewModel()) {

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val prefs = Preferences(context)
        val navigationName = splashViewModel.navigate(prefs)
        delay(500)
        navController.navigate(navigationName) {
            popUpTo(ScreenNames.Splash) { inclusive = true }
        }
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1E88E5)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.splash_text),
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
