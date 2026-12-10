package com.gongtao.yunyin.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "yunyin_settings")

data class AppSettings(
    val loggedIn: Boolean = false,
    val nickname: String = "龚涛2024110509",
    val autoPlayNext: Boolean = true,
    val highQuality: Boolean = false,
    val notification: Boolean = true,
    val darkMode: Boolean = false,
    val sleepMinutes: Int = 0,
    val searchHistory: List<String> = emptyList()
)

/** 使用 Jetpack DataStore 保存登录状态、设置项与搜索历史，退出应用后仍然保留。 */
class UserPreferences(context: Context) {

    private val dataStore = context.applicationContext.settingsDataStore

    val settingsFlow: Flow<AppSettings> = dataStore.data.map { prefs ->
        AppSettings(
            loggedIn = prefs[KEY_LOGGED_IN] ?: false,
            nickname = prefs[KEY_NICKNAME] ?: "龚涛2024110509",
            autoPlayNext = prefs[KEY_AUTO_PLAY] ?: true,
            highQuality = prefs[KEY_HIGH_QUALITY] ?: false,
            notification = prefs[KEY_NOTIFICATION] ?: true,
            darkMode = prefs[KEY_DARK_MODE] ?: false,
            sleepMinutes = prefs[KEY_SLEEP_MINUTES] ?: 0,
            searchHistory = prefs[KEY_SEARCH_HISTORY]?.split("||")?.filter { it.isNotBlank() } ?: emptyList()
        )
    }

    suspend fun setLoggedIn(value: Boolean) = dataStore.edit { it[KEY_LOGGED_IN] = value }

    suspend fun setNickname(value: String) = dataStore.edit { it[KEY_NICKNAME] = value }

    suspend fun setAutoPlayNext(value: Boolean) = dataStore.edit { it[KEY_AUTO_PLAY] = value }

    suspend fun setHighQuality(value: Boolean) = dataStore.edit { it[KEY_HIGH_QUALITY] = value }

    suspend fun setNotification(value: Boolean) = dataStore.edit { it[KEY_NOTIFICATION] = value }

    suspend fun setDarkMode(value: Boolean) = dataStore.edit { it[KEY_DARK_MODE] = value }

    suspend fun setSleepMinutes(value: Int) = dataStore.edit { it[KEY_SLEEP_MINUTES] = value }

    /** 新关键词置顶、去重，最多保留 8 条。 */
    suspend fun addSearchHistory(keyword: String) {
        val word = keyword.trim()
        if (word.isEmpty()) return
        dataStore.edit { prefs ->
            val old = prefs[KEY_SEARCH_HISTORY]?.split("||")?.filter { it.isNotBlank() } ?: emptyList()
            prefs[KEY_SEARCH_HISTORY] = (listOf(word) + old.filter { it != word }).distinct().take(8).joinToString("||")
        }
    }

    suspend fun clearSearchHistory() = dataStore.edit { it.remove(KEY_SEARCH_HISTORY) }

    private companion object {
        val KEY_LOGGED_IN = booleanPreferencesKey("logged_in")
        val KEY_NICKNAME = stringPreferencesKey("nickname")
        val KEY_AUTO_PLAY = booleanPreferencesKey("auto_play_next")
        val KEY_HIGH_QUALITY = booleanPreferencesKey("high_quality")
        val KEY_NOTIFICATION = booleanPreferencesKey("notification")
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        val KEY_SLEEP_MINUTES = intPreferencesKey("sleep_minutes")
        val KEY_SEARCH_HISTORY = stringPreferencesKey("search_history")
    }
}
