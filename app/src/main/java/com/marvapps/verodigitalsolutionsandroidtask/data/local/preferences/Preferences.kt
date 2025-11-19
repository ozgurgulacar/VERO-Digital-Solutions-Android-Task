package com.marvapps.verodigitalsolutionsandroidtask.data.local.preferences

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class Preferences(context: Context) {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences = EncryptedSharedPreferences.create(
        context,
        "secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )


    fun setString(key: PreferenceKey, value: String) {
        sharedPreferences.edit().putString(key.key, value).apply()
    }

    fun getString(key: PreferenceKey): String? {
        return sharedPreferences.getString(key.key, null)
    }

    fun setBoolean(key: PreferenceKey, value: Boolean) {
        sharedPreferences.edit().putBoolean(key.key, value).apply()
    }

    fun getBoolean(key: PreferenceKey): Boolean {
        return sharedPreferences.getBoolean(key.key, false)
    }

    fun setInt(key: PreferenceKey, value: Int) {
        sharedPreferences.edit().putInt(key.key, value).apply()
    }

    fun getInt(key: PreferenceKey): Int {
        return sharedPreferences.getInt(key.key, 0)
    }

    fun remove(key: PreferenceKey) {
        sharedPreferences.edit().remove(key.key).apply()
    }

    fun clearAll() {
        sharedPreferences.edit().clear().apply()
    }
}
