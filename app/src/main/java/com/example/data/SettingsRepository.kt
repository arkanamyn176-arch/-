package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.arkanDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "arkan_time_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val DEFAULT_ENDING = booleanPreferencesKey("default_ending_enabled")
    }

    val language: Flow<AppLanguage> = context.arkanDataStore.data.map { prefs ->
        when (prefs[Keys.LANGUAGE]) {
            AppLanguage.EN.code -> AppLanguage.EN
            else -> AppLanguage.AR
        }
    }

    val defaultEndingEnabled: Flow<Boolean> = context.arkanDataStore.data.map { prefs ->
        prefs[Keys.DEFAULT_ENDING] ?: false
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.arkanDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun setDefaultEnding(enabled: Boolean) {
        context.arkanDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_ENDING] = enabled
        }
    }

    fun calculateCacheSizeBytes(): Long {
        fun dirSize(dir: java.io.File?): Long {
            if (dir == null || !dir.exists()) return 0L
            return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }
        return dirSize(context.cacheDir) + dirSize(context.externalCacheDir)
    }

    fun clearCache(): Long {
        val before = calculateCacheSizeBytes()
        context.cacheDir?.listFiles()?.forEach { child ->
            if (child.name != "thumbs") child.deleteRecursively()
        }
        context.externalCacheDir?.listFiles()?.forEach { it.deleteRecursively() }
        return before
    }
}
