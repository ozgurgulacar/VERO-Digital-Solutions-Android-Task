package com.marvapps.verodigitalsolutionsandroidtask.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.marvapps.verodigitalsolutionsandroidtask.ui.screens.HomeScreen
import com.marvapps.verodigitalsolutionsandroidtask.ui.screens.LoginScreen
import com.marvapps.verodigitalsolutionsandroidtask.ui.screens.QrScannerScreen
import com.marvapps.verodigitalsolutionsandroidtask.ui.screens.SplashScreen

@Composable
fun AppNavigationHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = ScreenNames.Splash) {
        composable(ScreenNames.Login) {
            LoginScreen(navController = navController)
        }
        composable(ScreenNames.Home) {
            HomeScreen(navController = navController)
        }
        composable(ScreenNames.Splash) {
            SplashScreen(navController = navController)
        }
        composable(ScreenNames.QrScanner) {
            QrScannerScreen(navController = navController)
        }
    }
}