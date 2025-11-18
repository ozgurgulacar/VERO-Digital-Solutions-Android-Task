package com.marvapps.verodigitalsolutionsandroidtask

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.marvapps.verodigitalsolutionsandroidtask.navigation.AppNavigationHost

import com.marvapps.verodigitalsolutionsandroidtask.ui.theme.VeroDigitalSolutionsAndroidTaskTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VeroDigitalSolutionsAndroidTaskTheme {
                val navController = rememberNavController()
                AppNavigationHost(navController)
            }
        }
    }
}


