package com.marvapps.verodigitalsolutionsandroidtask.viewmodel.splash

import androidx.lifecycle.ViewModel
import com.marvapps.verodigitalsolutionsandroidtask.data.local.preferences.PreferenceKey
import com.marvapps.verodigitalsolutionsandroidtask.data.local.preferences.Preferences
import com.marvapps.verodigitalsolutionsandroidtask.navigation.ScreenNames

class SplashViewModel : ViewModel() {

    fun navigate (prefs: Preferences): String{
        val isLogged = prefs.getBoolean(PreferenceKey.IS_LOGGED_IN)
        if (isLogged){
            return ScreenNames.Home
        }
        return ScreenNames.Login
    }
}